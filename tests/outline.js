// 정준영 · 2026-12-18 · 본문에서 휠을 움직일 때 목차의 절과 장 전환을 검사한다.
async page => {
  const url = new URL('./#book/p00-4', page.url()).href
  const results = []
  for (const reducedMotion of ['no-preference', 'reduce']) {
    const view = await page.context().browser().newPage({viewport: {width: 1280, height: 520}, reducedMotion})
    const errors = []
    view.on('pageerror', e => errors.push(e.message))
    view.setDefaultTimeout(4000)
    const check = (ok, message) => { if (!ok) throw Error(reducedMotion + ' · ' + message) }
    try {
      await view.goto(url)
      const toc = view.locator('#toc-list')
      await toc.locator('[data-section="p00-4"][aria-current]').waitFor()
      await view.mouse.move(750, 440)
      const wheel = async id => {
        const dy = await view.locator('article[data-book-id="' + id + '"]').evaluate(node =>
          node.getBoundingClientRect().top - document.querySelector('#bar').offsetHeight)
        await view.mouse.wheel(0, Math.round(dy))
        await view.waitForFunction(id => document.querySelector('#toc-list [aria-current]')?.dataset.section === id, id)
        check(view.url().endsWith('#book/' + id), '목차와 주소 일치')
      }
      const settle = async () => {
        await toc.evaluate(nav => Promise.allSettled(nav.getAnimations({subtree: true}).map(a => a.finished)).then(() => true))
        await toc.locator('.toc-sections[inert]').waitFor({state: 'detached'})
        check(await toc.locator('[aria-current]').count() === 1, '현재 절은 하나')
        check(await view.locator('#book-progress').evaluate(p => p.value) === 0, '읽음 수 유지')
      }
      await settle()
      await wheel('p00-5')
      const marker = await toc.locator('[aria-current]').evaluate(el => getComputedStyle(el, '::after').animationName)
      check((marker === 'toc-follow') === (reducedMotion === 'no-preference'), '현재 절 표시와 동작 줄이기')
      await settle()
      await wheel('p01-1')
      if (reducedMotion === 'reduce') check(await toc.locator('.toc-sections').count() === 1, '즉시 장 전환')
      // 전환 도중 반대 방향으로 돌아가도 지난 장의 링크가 남지 않아야 한다.
      await wheel('p00-5')
      await settle()
      check(!await toc.locator('[data-section="p01-1"]').count(), '접힌 장 정리')
      await wheel('p01-1')
      await settle()
      check(await toc.locator('.toc-sections').count() === 1, '새 장만 펼침')
      await view.locator('#toc-here').waitFor({state: 'hidden'})
      check(await toc.evaluate(nav => {
        const row = nav.querySelector('[aria-current]').getBoundingClientRect()
        const bounds = nav.getBoundingClientRect()
        return row.top >= bounds.top && row.bottom <= bounds.bottom
      }), '장 전환 후 현재 절이 목차 안에 보임')
      check(!errors.length, errors.join(' · '))
      results.push(reducedMotion)
    } finally {
      await view.close()
    }
  }
  return results
}
