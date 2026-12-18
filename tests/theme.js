// 정준영 · 2026-12-18 · 로컬 교재를 연 뒤 playwright-cli run-code --filename=tests/theme.js
async page => {
  const base = new URL('.', page.url()).href
  const go = async id => {
    await page.goto(base + '#book/' + id)
    const article = page.locator('article[data-book-id="' + id + '"]')
    await article.waitFor()
    return article
  }
  // 기본값과 같은 파란색을 고정해도 감지할 수 있도록 테마를 한 번 바꿔 본다.
  const verify = async () => {
    const first = await go('p00-1')
    const current = page.locator('.toc-sections [data-section="p00-1"][aria-current]')
    await current.waitFor({state: 'attached', timeout: 3000})
    const {accent, tint} = await current.evaluate(el => ({
      accent: getComputedStyle(el).color, tint: getComputedStyle(el).backgroundColor
    }))
    const film = first.locator('.aa-film').first()
    await film.locator('.aa-timeline [aria-current]').waitFor()
    const check = async (root, selector, expected = accent, property = 'color', pseudo = null) => {
      const actual = await root.locator(selector).first().evaluate(
        (el, [key, pseudo]) => getComputedStyle(el, pseudo)[key], [property, pseudo], {timeout: 3000})
      if (actual !== expected) throw Error(selector + ' ' + property + ' ' + actual + ' ≠ ' + expected)
    }
    await check(first, '.aa-download-starter', accent, 'backgroundColor')
    await check(first, '.aa-download-solution')
    await check(first, '.aa-download-solution', accent, 'borderTopColor')
    await check(film, '.aa-timeline [aria-current]')
    await check(film, '.aa-timeline [aria-current]', tint, 'backgroundColor')
    const reference = await go('p05-4')
    await check(reference, '.aa-reference')
    await reference.locator('.aa-reference').first().click()
    await check(page, '.aa-viewer button')
    await page.keyboard.press('Escape')
    const section = await go('p13-4')
    await check(section, '.aa-guide button')
    await check(section, '.aa-jump')
    await check(section, '.atlas-code figcaption button:not([aria-pressed])')
    await check(section, '.atlas-code figcaption [aria-pressed=true]', accent, 'backgroundColor')
    await check(await go('p11-3'), 'p button')
    return accent
  }
  // 전환 중인 타임라인의 중간 색상은 비교에서 제외한다.
  const style = await page.addStyleTag({content: '* { transition: none !important; }'})
  try {
    const original = await verify()
    await style.evaluate(el => el.textContent += ':root { --accent: #733c94; --tint: #f7efff; }')
    const alternate = await verify()
    if (original === alternate) throw Error('목차의 테마 변경이 반영되지 않음')
    return {original, alternate}
  } finally {
    await style.evaluate(el => el.remove())
  }
}
