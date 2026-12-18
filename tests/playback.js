// 정준영 · 2026-12-18 · 로컬 교재를 연 playwright-cli 세션의 run-code --filename으로 실행한다.
async page => {
  await page.goto(new URL('#book/p00-1', page.url()).href)
  await page.reload()
  const article = page.locator('article[data-book-id="p00-1"]')
  await article.waitFor()
  const playlist = article.locator('.aa-playlist')
  if (await playlist.count() !== 1) throw Error('전체 진행 영상은 첫 단계에 한 곳만 있어야 합니다.')
  const first = playlist.locator('video')
  if (!await first.isVisible() || !await first.evaluate(v => v.paused && v.poster.endsWith('/sdk.jpg') &&
      v.preload === 'none' && !v.closest('details'))) throw Error('전체 영상의 초기 표시 상태')
  const steps = await playlist.getByRole('button').allTextContents()
  const links = await playlist.getByRole('link').evaluateAll(nodes => nodes.map(a => a.hash))
  const times = ['0:00', '0:09', '0:36', '0:46', '4:07']
  if (steps.length !== times.length || links.length !== times.length) throw Error('단계 누락')
  for (const [index, time] of times.entries()) {
    if (!steps[index].startsWith(time) || links[index] !== '#book/p00-' + (index + 1)) {
      throw Error('단계 시작 시각 또는 실습 주소 불일치 ' + steps[index])
    }
  }
  const video = playlist.locator('video')
  await playlist.getByRole('button').nth(1).click()
  if (await video.count() !== 1) throw Error('시간표에서 재생할 영상이 없습니다.')
  async function checkPlaying(id) {
    await page.waitForFunction(id => {
      const video = document.querySelector('.aa-playlist video[src="media/' + id + '.mp4"]')
      return video && !video.paused && video.currentTime > 0 &&
        video.textTracks[0]?.mode === 'showing' && video.textTracks[0].cues?.length > 0 &&
        video.querySelector('track').src.endsWith('/media/' + id + '.vtt')
    }, id, {timeout: 10000})
  }
  await checkPlaying('create')
  await video.evaluate(v => { v.playbackRate = 8 })
  await checkPlaying('avd')
  if (!await playlist.getByText(/^전체 0:2[2-9] \/ 4:26$/).count()) throw Error('2단계 두 번째 장면의 누적 재생 시각 불일치')
  await video.evaluate(v => { v.playbackRate = 8 })
  await checkPlaying('edit')
  const single = page.locator('article[data-book-id="p00-2"] .aa-film video[data-clip="create"]')
  await single.scrollIntoViewIfNeeded()
  await page.waitForFunction(() => document.querySelector('.aa-playlist video').paused)
  if (!await single.evaluate(v => v.paused && v.poster.endsWith('/template.jpg') && v.controls &&
      !v.closest('details') && !v.closest('article').querySelector('.aa-zoom, img[src$="template.jpg"]'))) {
    throw Error('프로젝트 만들기 동영상과 사진 중복')
  }
  const height = await single.evaluate(v => v.clientHeight)
  await single.focus()
  await page.keyboard.press('Space')
  await page.waitForFunction(() => {
    const v = document.querySelector('article[data-book-id="p00-2"] video[data-clip="create"]')
    return !v.paused && v.currentTime > 0 && v.nextElementSibling.textContent.length
  }, null, {timeout: 5000})
  if (await single.evaluate(v => v.clientHeight) !== height) throw Error('재생 후 영상 높이 변경')
  await playlist.getByRole('link').nth(2).click()
  await page.waitForURL('**/#book/p00-3')
  await page.locator('article[data-book-id="p00-3"] h1').waitFor()
  return steps
}
