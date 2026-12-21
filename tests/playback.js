// 정준영 · 2026-12-21 · 로컬 교재를 연 playwright-cli 세션의 run-code --filename으로 실행한다.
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
  // 재생바와 자막은 교재가 영상 위에 그린다. 재생 전에는 대표 장면을 가리지 않게 자막을 숨겨 둔다.
  if (!await first.evaluate(v => !v.controls && v.parentElement.matches('.aa-player') &&
      v.textTracks.length === 1 && v.textTracks[0].mode === 'hidden' &&
      v.nextElementSibling.matches('.aa-caption[hidden]') &&
      getComputedStyle(v.parentElement.querySelector('.aa-bar')).opacity === '1')) {
    throw Error('재생 전 재생바와 자막 상태')
  }
  const steps = await playlist.locator('.aa-timeline button').allTextContents()
  const links = await playlist.getByRole('link').evaluateAll(nodes => nodes.map(a => a.hash))
  const times = ['0:00', '0:09', '0:36', '0:46', '4:07']
  if (steps.length !== times.length || links.length !== times.length) throw Error('단계 누락')
  for (const [index, time] of times.entries()) {
    if (!steps[index].startsWith(time) || links[index] !== '#book/p00-' + (index + 1)) {
      throw Error('단계 시작 시각 또는 실습 주소 불일치 ' + steps[index])
    }
  }
  const video = playlist.locator('video')
  await playlist.locator('.aa-timeline button').nth(1).click()
  if (await video.count() !== 1) throw Error('시간표에서 재생할 영상이 없습니다.')
  async function checkPlaying(id) {
    await page.waitForFunction(id => {
      const video = document.querySelector('.aa-playlist video[src="media/' + id + '.mp4"]')
      return video && !video.paused && video.currentTime > 0 &&
        video.textTracks[0]?.mode === 'hidden' && video.textTracks[0].cues?.length > 0 &&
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
  if (!await single.evaluate(v => v.paused && v.poster.endsWith('/template.jpg') && !v.controls &&
      !v.closest('details') && !v.closest('article').querySelector('.aa-zoom, img[src$="template.jpg"]'))) {
    throw Error('프로젝트 만들기 동영상과 사진 중복')
  }
  const height = await single.evaluate(v => v.clientHeight)
  const frame = single.locator('xpath=..')
  await frame.getByRole('button', {name: '재생', exact: true}).focus()
  await page.keyboard.press('Space')
  await page.waitForFunction(() => {
    const v = document.querySelector('article[data-book-id="p00-2"] video[data-clip="create"]')
    return !v.paused && v.currentTime > 0 && !v.nextElementSibling.hidden && v.nextElementSibling.textContent.length
  }, null, {timeout: 5000})
  if (await single.evaluate(v => v.clientHeight) !== height) throw Error('재생 후 영상 높이 변경')
  // 재생바와 자막은 같은 상태로 움직인다. 재생바가 보이면 자막이 그 위에, 숨으면 영상 맨 아래에 온다.
  const layout = () => frame.evaluate(node => {
    const video = node.querySelector('video').getBoundingClientRect()
    const caption = node.querySelector('.aa-caption').getBoundingClientRect()
    const bar = node.querySelector('.aa-bar')
    return {
      bar: getComputedStyle(bar).opacity === '1',
      inside: caption.height > 0 && caption.top >= video.top && caption.bottom <= video.bottom,
      above: caption.bottom <= bar.getBoundingClientRect().top,
      fromBottom: Math.round(video.bottom - caption.bottom),
    }
  })
  // 전환은 0.12초다. 0.4초 안에 자리를 잡지 못하면 독자가 느리다고 느낀다.
  const settle = async (shown, message) => {
    const started = Date.now()
    for (;;) {
      const now = await layout()
      if (now.inside && now.bar === shown && (shown ? now.above : now.fromBottom < 16)) return
      if (Date.now() - started > 400) throw Error(message + ' ' + JSON.stringify(now))
      await page.waitForTimeout(20)
    }
  }
  // 키보드 초점이 재생바에 있는 동안에는 재생 중에도 숨기지 않는다.
  await page.waitForTimeout(2800)
  await settle(true, '키보드로 조작하는 동안의 재생바')
  await page.evaluate(() => document.activeElement.blur())
  const area = await single.boundingBox()
  const center = [area.x + area.width / 2, area.y + area.height / 2]
  await page.mouse.move(...center)
  await settle(true, '재생바가 보일 때의 자막 위치')
  await page.mouse.move(2, 2)
  await settle(false, '포인터가 벗어난 뒤의 자막 위치')
  await page.mouse.move(...center)
  await settle(true, '포인터가 돌아온 뒤의 자막 위치')
  await page.waitForTimeout(2500)
  await settle(false, '조작이 멎은 뒤의 자막 위치')
  await single.click()
  await page.waitForFunction(() => document.querySelector('article[data-book-id="p00-2"] video[data-clip="create"]').paused)
  await settle(true, '일시 정지한 뒤의 자막 위치')
  if (!await frame.getByRole('button', {name: '자막'}).evaluate(button => {
    button.click()
    const hidden = !button.closest('.aa-player').querySelector('.aa-caption').getClientRects().length
    button.click()
    return hidden && button.getAttribute('aria-pressed') === 'true'
  })) throw Error('자막 끄기')
  await playlist.getByRole('link').nth(2).click()
  await page.waitForURL('**/#book/p00-3')
  await page.locator('article[data-book-id="p00-3"] h1').waitFor()
  return steps
}
