// JunyoungJung · 2026-12-17
// 로컬 교재를 연 playwright-cli 세션에서 run-code --filename으로 실행한다.
async page => {
  const sections = await page.evaluate(async () => {
    const data = await fetch('./book-data.js').then(response => response.text())
    const book = JSON.parse(data.slice('export const book = '.length))
    return book.sections.flatMap(({id, html}) => {
      const template = document.createElement('template')
      template.innerHTML = html
      const blocks = [...template.content.querySelectorAll('pre > code')].map(c => c.textContent)
      return blocks.length ? [{id, blocks}] : []
    })
  })
  if (!sections.length) throw Error('검사할 코드 블록이 없습니다.')
  const counts = {}
  for (const {id, blocks} of sections) {
    await page.goto(new URL('#book/' + id, page.url()).href)
    const article = page.locator('article[data-book-id="' + id + '"]')
    const languages = await article.evaluate((article, originals) => {
      const codes = [...article.querySelectorAll('pre > code')]
      const section = article.dataset.bookId
      if (codes.length !== originals.length) throw Error(section + ' 코드 개수 불일치')
      const write = navigator.clipboard.writeText
      try {
        return codes.map((code, i) => {
          const location = section + ' 코드 ' + (i + 1)
          if (code.textContent !== originals[i]) throw Error(location + ' 원문 불일치')
          const ink = getComputedStyle(code).color
          if (![...code.querySelectorAll('span')].some(s => getComputedStyle(s).color !== ink)) {
            throw Error(location + ' 구문 강조 누락')
          }
          if (section.startsWith('p')) {
            let copied
            navigator.clipboard.writeText = async text => { copied = text }
            code.closest('.atlas-code')?.querySelector('button')?.click()
            if (copied !== originals[i]) throw Error(location + ' 복사 불일치')
          }
          return code.className
        })
      } finally {
        navigator.clipboard.writeText = write
      }
    }, blocks)
    for (const language of languages) counts[language] = (counts[language] ?? 0) + 1
  }
  return counts
}
