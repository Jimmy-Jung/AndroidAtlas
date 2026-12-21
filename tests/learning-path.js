// 정준영 · 2026-12-21 · 지식 창의 복귀 위치와 영상 하단의 숫자, 역방향 탐색을 검사한다.
async page => {
  const base = new URL('.', page.url()).href
  page.setDefaultTimeout(6000)
  const check = (ok, msg) => { if (!ok) throw Error(msg) }
  const open = async id => {
    await page.goto(base + '#book/' + id)
    const article = page.locator('article[data-book-id="' + id + '"]')
    await article.waitFor()
    return article
  }
  const cases = [
    ['p00-5', 'debug', [23.5]], ['p01-4', 'cheer', [16, 19]],
    ['p02-3', 'p02-turn', [17]], ['p03-4', 'p03-round', [30, 41]],
    ['p04-5', 'p04-compare', [35]], ['p13-4', 'p13-dialogue', [18, 9]]
  ]
  const results = []
  for (const width of [1280, 390]) {
    await page.setViewportSize({width, height: 844})
    const guide = await open('path')
    for (let index = 0; index < 14; index++) {
      const id = 'p' + String(index).padStart(2, '0') + '-1'
      await guide.locator('a[href="#book/' + id + '"]').first().click()
      await page.locator('article[data-book-id="' + id + '"] .aa-download-starter').waitFor()
      await open('path')
    }
    await guide.locator('a[href="#book/p13-4"]').first().click()
    await page.locator('article[data-book-id="p13-4"]').waitFor()
    const memo = page.locator('[data-tab="memo"]')
    if (!await memo.isVisible()) await page.locator('#open-tools').click()
    await memo.click()
    const field = page.getByRole('textbox', {name:'이 절의 메모'})
    const note = '강의 B로 옮긴 뒤 A1이 도착했다.'
    await field.fill(note)
    await page.goto(base + '#mine')
    await page.locator('a[href="#book/p13-4/memo"]').click()
    await field.waitFor()
    check(await field.inputValue() === note && await field.evaluate(f => f === document.activeElement), '메모 복귀')
    await field.fill('')
    if (await page.locator('#close-tools').isVisible()) await page.locator('#close-tools').click()
    const step = await open('p09-3')
    await step.locator('h1').scrollIntoViewIfNeeded()
    const tool = page.locator('[data-tab="basics"]')
    if (!await tool.isVisible()) await page.locator('#open-tools').click()
    await tool.click()
    const topic = page.locator('.basics-list a[href="#book/v17-4"]')
    const offset = () => step.evaluate(a => a.getBoundingClientRect().top)
    const before = await offset()
    await topic.click()
    const dialog = page.locator('.book-basics[open]')
    await dialog.locator('[data-lesson="v17-4"]').waitFor()
    await page.keyboard.press('Escape')
    await dialog.waitFor({state:'detached'})
    check(Math.abs(await offset() - before) < 2 && page.url().endsWith('#book/p09-3'), '실습 위치 복귀 ' + width)
    if (await page.locator('#close-tools').isVisible()) await page.locator('#close-tools').click()
    await page.reload()
    await step.waitFor()
    check(page.url().endsWith('#book/p09-3'), '새로고침')
    for (const [id, clip, seconds] of cases) {
      const video = (await open(id)).locator('video[data-clip="' + clip + '"]').last()
      await video.scrollIntoViewIfNeeded()
      await video.evaluate(async v => { await v.play(); v.pause() })
      for (const second of seconds) {
        await video.evaluate((v, time) => { v.currentTime = time }, second)
        await page.waitForFunction(([clip, time]) => {
          const v = document.querySelector('video[data-clip="' + clip + '"]')
          const cue = v?.textTracks[0]?.activeCues?.[0]
          return v && !v.seeking && v.readyState >= 2 && Math.abs(v.currentTime - time) < .1 &&
            cue && v.nextElementSibling.textContent === cue.text
        }, [clip, second], {timeout: 10000})
        const state = await video.evaluate(v => {
          const bar = v.parentElement.querySelector('.aa-bar').getBoundingClientRect()
          const sub = v.nextElementSibling.getBoundingClientRect()
          return {clear: sub.height > 0 && v.getBoundingClientRect().bottom <= sub.top + 1 &&
            sub.bottom <= bar.top + 1 && sub.left >= 0 && sub.right <= innerWidth + 1,
            text:v.nextElementSibling.textContent}
        })
        check(state.clear, [width, clip, second, state.text].join(' '))
        if (second === 9) check(state.text.includes('A1 수신 2') && state.text.includes('3번 없이'), '역방향 탐색')
      }
    }
    results.push({width, clips:cases.length, returnTo:'p09-3'})
  }
  return results
}
