// 정준영 · 2026-12-21 · 본문을 스크롤하면 새 장만 펼쳐지고, 부와 장은 제목을 눌러야 접히는지 검사한다.
async page => {
  const url = new URL('./#book/p00-4', page.url()).href
  const browser = page.context().browser()
  const results = []
  for (const reducedMotion of ['no-preference', 'reduce']) {
    // 접힘 상태는 브라우저에 저장되므로 설정마다 새 저장소에서 시작한다.
    const context = await browser.newContext({viewport: {width: 1280, height: 520}, reducedMotion})
    const view = await context.newPage()
    const errors = []
    view.on('pageerror', e => errors.push(e.message))
    view.setDefaultTimeout(4000)
    const check = (ok, message) => { if (!ok) throw Error(reducedMotion + ' · ' + message) }
    try {
      await view.goto(url)
      const toc = view.locator('#toc-list')
      const here = view.locator('#toc-here')
      const link = id => toc.locator('[data-section="' + id + '"]')
      const fold = (kind, number) => toc.locator('.toc-head[data-fold="' + kind + '"][data-number="' + number + '"]')
      const expanded = async (kind, number) => await fold(kind, number).getAttribute('aria-expanded') === 'true'
      await link('p00-4').and(toc.locator('[aria-current]')).waitFor()
      const wheel = async id => {
        // 목차나 북마크를 누른 뒤에도 본문 위에서 휠을 돌린다.
        await view.mouse.move(750, 440)
        const dy = await view.locator('article[data-book-id="' + id + '"]').evaluate(node =>
          node.getBoundingClientRect().top - document.querySelector('#bar').offsetHeight)
        await view.mouse.wheel(0, Math.round(dy))
        await view.waitForFunction(id => document.querySelector('#toc-list [aria-current]')?.dataset.section === id, id)
          .catch(() => check(false, id + '까지 스크롤했지만 목차의 현재 절이 바뀌지 않음'))
        check(view.url().endsWith('#book/' + id), '목차와 주소 일치')
      }
      const settle = async () => {
        await toc.evaluate(nav => Promise.allSettled(nav.getAnimations({subtree: true}).map(a => a.finished)).then(() => true))
        await toc.locator('[inert]').waitFor({state: 'detached'})
        check(await toc.locator('[aria-current]').count() === 1, '현재 절은 하나')
      }
      const inView = () => toc.evaluate(nav => {
        const row = nav.querySelector('[aria-current]').getBoundingClientRect()
        const bounds = nav.getBoundingClientRect()
        return row.height > 0 && row.top >= bounds.top && row.bottom <= bounds.bottom
      })
      await settle()
      check(await expanded('part', 1) && await expanded('chapter', 1), '읽는 부와 장은 펼침')
      check(!await expanded('chapter', 2) && await link('p01-1').isHidden(), '다른 장은 접힘')
      check(!await toc.locator('.toc-head a, .toc-head button').count(), '부와 장의 제목 행은 버튼 하나')
      check(!await view.locator('.read-toggle, #book-progress').count(), '읽음 표시 없음')
      check(await toc.evaluate(nav => ['#toc-part-1', '#toc-chapter-1'].every(id =>
        getComputedStyle(nav.querySelector(id)).borderInlineStartWidth === '1px')), '들여쓰기 구분선')
      // 화살표는 제목 맨 앞에 있고, 구분선은 펼친 화살표의 중심 아래로 이어진다.
      check(await toc.evaluate(nav => ['#toc-part-1', '#toc-chapter-1'].every(id => {
        const list = nav.querySelector(id)
        const head = list.previousElementSibling
        const arrow = head.firstElementChild.getBoundingClientRect()
        const stem = getComputedStyle(head, '::after')
        const line = list.getBoundingClientRect().left + .5
        return head.firstElementChild.matches('svg') && Math.abs(line - (arrow.left + arrow.width / 2)) <= 1 &&
          Math.abs(line - (head.getBoundingClientRect().left + parseFloat(stem.left) + .5)) <= 1 && stem.width === '1px'
      })), '구분선이 화살표 아래에서 이어짐')
      check(await fold('chapter', 2).evaluate(head => getComputedStyle(head, '::after').content === 'none'), '접힌 제목에는 구분선 없음')

      // 북마크한 절은 목차의 제목 끝에 표시한다.
      await view.locator('#book-star').click()
      check(await link('p00-4').locator('span > .toc-bookmark:last-child').count() === 1, '북마크 표시')

      // 스크롤은 새로 들어간 장을 펼치기만 한다.
      await wheel('p00-5')
      const marker = await toc.locator('[aria-current]').evaluate(el => getComputedStyle(el, '::after').animationName)
      check((marker === 'toc-follow') === (reducedMotion === 'no-preference'), '현재 절 표시와 동작 줄이기')
      await settle()
      await wheel('p01-1')
      await settle()
      check(await expanded('chapter', 2) && await link('p01-1').isVisible(), '새로 들어간 장 펼침')
      check(await expanded('chapter', 1) && await link('p00-5').isVisible(), '지나온 장은 그대로')
      await here.waitFor({state: 'hidden'})
      check(await inView(), '장 전환 후 현재 절이 목차 안에 보임')
      await wheel('p00-5')
      await settle()
      check(await toc.locator('.toc-sections:not([hidden])').count() === 2, '되돌아가도 두 장 모두 펼침')

      // 제목을 누르면 본문 위치와 초점을 그대로 두고 목록만 접는다.
      await fold('chapter', 2).click()
      await settle()
      check(!await expanded('chapter', 2) && await link('p01-1').isHidden(), '다른 장 접기')
      check(view.url().endsWith('#book/p00-5'), '접어도 읽던 절 유지')
      check(await fold('chapter', 2).evaluate(button => button === document.activeElement), '누른 제목에 초점 유지')
      await fold('chapter', 1).click()
      await settle()
      check(await link('p00-5').isHidden(), '읽는 장 접기')
      await here.waitFor()
      await wheel('p00-4')
      check(!await expanded('chapter', 1) && await link('p00-4').isHidden(), '같은 장 안에서는 접힌 상태 유지')
      await wheel('p01-1')
      await settle()
      check(await expanded('chapter', 2) && await inView(), '접어 둔 장도 들어가면 다시 펼침')
      check(!await expanded('chapter', 1), '떠난 장은 접힌 채 유지')

      // 부를 접으면 현재 절 버튼으로 돌아온다.
      await fold('part', 1).click()
      await settle()
      check(await toc.locator('#toc-part-1').isHidden() && await toc.locator('.toc-part').nth(1).isVisible(), '부 접기')
      await here.click()
      await settle()
      check(await expanded('part', 1) && await inView(), '현재 절 버튼이 접힌 부를 펼침')
      check(await link('p01-1').evaluate(a => a === document.activeElement), '현재 절로 초점 이동')

      // 독자가 펼치거나 접은 상태는 새로고침 뒤에도 남는다.
      await fold('chapter', 3).click()
      await settle()
      check(await link('p02-1').isVisible(), '읽지 않는 장 펼치기')
      await view.reload()
      await link('p01-1').and(toc.locator('[aria-current]')).waitFor()
      check(!await expanded('chapter', 1) && await expanded('chapter', 3) && await link('p02-1').isVisible(), '새로고침 후 접힘 상태 복원')
      check(await link('p00-4').locator('.toc-bookmark').count() === 1, '새로고침 후 북마크 표시 유지')
      await view.locator('#book-star').click()
      check(await toc.locator('.toc-bookmark').count() === 2, '읽는 절 북마크')
      await view.locator('#book-star').click()
      check(await toc.locator('.toc-bookmark').count() === 1, '북마크 해제')

      // 검색 결과는 접지 않고, 검색을 끝내면 접힘 상태로 돌아온다.
      await view.locator('#toc-search').click()
      await view.locator('#toc-query').fill('Preview')
      await link('p00-4').waitFor()
      check(!await toc.locator('.toc-head').count(), '검색 결과는 접지 않음')
      await view.locator('#toc-search').click()
      await fold('chapter', 1).waitFor()
      check(!await expanded('chapter', 1) && await link('p00-4').isHidden(), '검색 후 접힘 상태 유지')

      // 펼쳐 둔 다른 장의 절을 골라도 목차는 보던 위치에 머문다.
      await link('p02-2').scrollIntoViewIfNeeded()
      const y = (await link('p02-2').boundingBox()).y
      await link('p02-2').click()
      await link('p02-2').and(toc.locator('[aria-current]')).waitFor()
      await settle()
      check(Math.abs((await link('p02-2').boundingBox()).y - y) < 2, '절을 골라도 목차 위치 유지')

      // 좁은 화면에서는 제목 행을 손가락 크기로 키우고, 접어도 목차 서랍을 닫지 않는다.
      await view.setViewportSize({width: 390, height: 844})
      await view.locator('#toc-toggle').click()
      const box = await fold('chapter', 3).boundingBox()
      check(box.height >= 44, '터치 영역 44px')
      await fold('chapter', 3).click()
      await settle()
      check(await link('p02-1').isHidden() && await view.locator('body.toc-open').count() === 1, '모바일에서 접어도 목차 유지')
      check(await toc.evaluate(nav => nav.scrollWidth <= nav.clientWidth), '목차 가로 넘침 없음')
      check(!errors.length, errors.join(' · '))
      results.push(reducedMotion)
    } finally {
      await context.close()
    }
  }
  return results
}
