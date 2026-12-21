// 정준영 · 2026-12-18 · Chrome에서 열린 교재를 대상으로 playwright-cli run-code로 실행한다.
async page => {
  const base = new URL('.', page.url()).href
  const check = (ok, message) => { if (!ok) throw Error(message) }
  const settle = () => page.evaluate(() => new Promise(done =>
    requestAnimationFrame(() => requestAnimationFrame(() => done(true)))))
  const article = id => page.locator('article[data-book-id="' + id + '"]')
  const order = ['intro', 'path', 'p00-1']
  const results = []
  for (const [width, height] of [[1280, 800], [390, 844]]) {
    await page.setViewportSize({width, height})
    await page.goto(base + '#book/intro')
    await article('intro').waitFor()
    await settle()
    const count = await page.locator('#book-progress').getAttribute('max')
    const progress = await page.locator('#book-count').textContent()
    const state = async id => {
      const hash = id === 'path' ? '#path' : '#book/' + id
      await page.waitForFunction(hash => location.hash === hash &&
        document.querySelector('#toc-list [aria-current]')?.hash === hash, hash, {timeout: 3000})
      check(!await page.locator('#workspace-pages').isVisible(), '읽기 화면에서 중복 탭 제거')
      const bar = await page.locator('#bar').boundingBox()
      check(bar.height <= (width <= 660 ? 50 : 62), '상단에 탭 공간이 남지 않음')
      check(await page.locator('#book-count').textContent() === progress, '진도 유지')
      const title = await article(id).locator('h1').first().innerText()
      check((await page.title()).startsWith(title.trim()), '현재 제목 ' + title)
      if (id !== 'p00-1') {
        check(!await article(id).locator('.read-toggle').count(), '앞부분은 진도 제외')
        check(!await page.locator('#open-tools').isVisible(), '앞부분 학습 도구 숨김')
      }
    }
    await state('intro')
    check((await article('p00-1').locator('h1 span').first().innerText()) === '1.1', '첫 절 번호')
    check(await page.locator('#toc-list [data-chapter]').count() > 0, '목차')
    check(await page.locator('#toc-list .toc-intro').count() === 2, '서문 두 편')
    await page.mouse.move(width * .65, height * .55)
    for (const id of order.slice(1)) {
      const distance = await article(id).evaluate(a => a.getBoundingClientRect().top -
        document.querySelector('#bar').getBoundingClientRect().bottom)
      await page.mouse.wheel(0, Math.round(distance))
      await state(id)
    }
    for (const id of ['path', 'intro']) {
      const previous = new URL(page.url()).hash
      for (let i = 0; i < 25 && new URL(page.url()).hash === previous; i++) {
        await page.keyboard.press('PageUp')
        await settle()
      }
      await state(id)
    }
    await article('intro').locator('a[href="#book/path"]').click()
    await state('path')
    await page.keyboard.press('PageDown')
    await settle()
    const y = await article('path').evaluate(a => a.getBoundingClientRect().top)
    check(y < 0, '학습 경로 본문 이동')
    await page.reload()
    await article('path').waitFor()
    await settle()
    await state('path')
    check(Math.abs(await article('path').evaluate(a => a.getBoundingClientRect().top) - y) < 3, '새로고침 위치')
    if (width < 900) await page.locator('#toc-toggle').click()
    await page.locator('#toc-list a[href="#book/intro"]').click()
    await state('intro')
    if (width < 900) await page.locator('#toc-toggle').click()
    await page.locator('#toc-list a[href="#path"]').click()
    await state('path')
    check(await article('path').evaluate(a => Math.abs(a.getBoundingClientRect().top -
      document.querySelector('#bar').getBoundingClientRect().bottom) < 2), '목차 제목 이동')
    await article('path').locator('a.textlink').last().click()
    await state('p00-1')
    if (width < 900) await page.locator('#toc-toggle').click()
    await page.locator('#toc-search').click()
    await page.locator('#toc-query').fill('2장')
    const read = page.locator('#toc-list .read-toggle').first()
    const pressed = await read.getAttribute('aria-pressed')
    const before = await page.evaluate(() => window.scrollY)
    await read.click()
    check(await read.getAttribute('aria-pressed') !== pressed, '검색한 절의 읽음 전환')
    check(await page.locator('#book-count').textContent() !== progress, '읽음 수 반영')
    check(await page.evaluate(() => window.scrollY) === before && page.url().endsWith('#book/p00-1'), '검색 결과 체크 시 본문 유지')
    await read.press('Space')
    check(await read.getAttribute('aria-pressed') === pressed, '키보드로 읽음 상태 복원')
    await page.locator('#toc-search').click()
    if (width < 900) await page.locator('#toc-close').click()
    await state('p00-1')
    await page.locator('#workspace-rail a[href="#lab"]').click()
    await page.locator('#workspace-pages a[href="#quiz"]').click()
    await page.locator('#workspace-pages a[href="#quiz"][aria-current]').waitFor()
    await page.locator('#workspace-rail a[href="#book/p00-1"]').click()
    await state('p00-1')
    await page.locator('#atlas-search').click()
    await page.locator('#q').fill('이 책의 구성과 학습 경로')
    await page.locator('dialog a[href="#path"]').click()
    await state('path')
    await page.goto(base + '#book/path')
    await state('path')
    results.push({width, count, progress})
  }
  return results
}
