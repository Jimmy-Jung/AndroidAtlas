// 정준영 · 2026-12-18 · 새 playwright-cli 세션에서 로컬 교재를 열고 run-code --filename으로 실행한다.
async page => {
  const base = new URL('.', page.url()).href
  const check = (value, message) => { if (!value) throw Error(message) }
  const locate = selector => page.locator(selector)
  const article = id => locate('article[data-book-id="' + id + '"]')
  const go = async path => {
    await page.goto(base + '#' + path)
    if (path.startsWith('book/')) await article(path.split('/')[1]).waitFor({timeout: 3000})
  }
  const settle = () => page.evaluate(() => new Promise(resolve => requestAnimationFrame(() => requestAnimationFrame(() => resolve(true)))))
  const size = async (width, height = 800) => {
    await page.setViewportSize({width, height})
    await settle()
  }
  await go('concept')
  const ids = await locate('.atlas-concept').evaluateAll(cards => cards.map(card => card.hash.split('/')[1]))
  await go('map')
  const mapped = await locate('.atlas-map-outline a').evaluateAll(links => links.map(a => a.hash.split('/')[1]))
  check(new Set(ids).size === ids.length && ids.length > 0 &&
    JSON.stringify([...ids].sort()) === JSON.stringify(mapped.sort()), '개념 사전과 지식맵의 절 누락 또는 중복')
  check(await locate('.atlas-map-outline > details > details').count() === 14 + 20, '실습 및 기초 지식 장 수')
  const totals = []
  for (const width of [1280, 720]) {
    await size(width)
    let blocks = 0, clips = 0, playlists = 0
    const wide = []
    for (const id of ids) {
      await go('book/' + id)
      const result = await article(id).evaluate(node => {
        if (node.querySelector('.atlas-section-actions, .atlas-article-nav, .read-toggle, .book-mark')) {
          throw Error(node.dataset.bookId + '에 절 하단 버튼이 남아 있음')
        }
        if (node.dataset.bookId.startsWith('p')) {
          const links = node.querySelectorAll('.aa-tools a[download]')
          for (const [index, variant] of ['starter', 'solution'].entries()) {
            const link = links[index]
            const label = index === 0 ? '시작 코드' : '완성 코드'
            if (links.length !== 2 || !link.href.endsWith('/' + variant + '.zip') ||
                !link.download.endsWith('-' + variant + '.zip') || link.textContent.trim() !== label + ' ZIP 다운로드' ||
                !link.querySelector('svg[aria-hidden=true]') || link.getBoundingClientRect().height < 44 ||
                link.scrollWidth > link.clientWidth + 1) {
              throw Error(node.dataset.bookId + ' ' + label + ' 다운로드 버튼 확인')
            }
          }
        }
        const videos = [...node.querySelectorAll('.aa-film video')]
        if (node.querySelector('details.aa-film, .aa-film summary, .aa-tools ~ p img[src^="assets/"]') ||
            videos.some(v => v.controls || !v.parentElement.querySelector('.aa-bar .aa-play') ||
              !v.getBoundingClientRect().height || v.autoplay ||
              !v.querySelector('track[srclang="ko"]') || v.closest('details') || v.clientWidth > node.clientWidth)) {
          throw Error(node.dataset.bookId + ' 실습 영상 표시 오류')
        }
        const pres = [...node.querySelectorAll('pre')]
        return [pres.length, pres.filter(pre => pre.scrollWidth > pre.clientWidth + 1).length,
          videos.length, node.querySelectorAll('.aa-playlist').length]
      })
      blocks += result[0]
      clips += result[2] - result[3]
      playlists += result[3]
      if (result[1]) wide.push([id, result[1]])
    }
    totals.push({width, blocks, wide, clips, playlists})
    check(clips === 74 && playlists === 14 && blocks > 300 && !wide.length, JSON.stringify(totals))
  }
  await go('search')
  const query = locate('.atlas-page-search')
  let projects = 0
  for (let i = 0; i < 14; i++) {
    const project = 'p' + String(i).padStart(2, '0')
    await query.fill(project.toUpperCase())
    const expected = ids.filter(id => id.startsWith(project + '-'))
    const results = await locate('.atlas-page-list a').evaluateAll(links => links.map(a => a.hash.split('/')[1]))
    check(expected.every((id, index) => results[index] === id), project + ' 단계 순서')
    projects += expected.length
  }
  for (const [term, id] of [['@Binding', 'p04-2'], ['Optional', 'p02-2'], ['@State', 'p02-3'], ['suspend', 'v09-2']]) {
    await go(term === 'suspend' ? 'concept' : 'search')
    await query.fill(term)
    await page.keyboard.press('ArrowDown')
    await page.keyboard.press('Enter')
    await page.waitForURL('**/#book/' + id, {timeout: 3000})
    await settle()
    check(await page.evaluate(word => document.activeElement.matches('p,li') &&
      document.activeElement.textContent.toLowerCase().includes(word.toLowerCase()), term), term + ' 일치 문단')
  }
  for (const id of ['p00-1', 'p13-4']) {
    await go('book/' + id)
    const section = article(id)
    const offset = () => section.evaluate(node => node.getBoundingClientRect().top)
    for (const large of [false, true]) {
      if (await locate('body.large-type').count() !== Number(large)) await locate('#type-size').click()
      await settle()
      const start = await offset()
      await page.keyboard.press('PageDown')
      await settle()
      const distance = start - await offset()
      check(distance > 500 && distance <= 656, id + ' 화면 사이에 빠진 문장 ' + distance)
      await page.keyboard.press('PageUp')
      await settle()
      check(Math.abs(start - await offset()) < 2, id + ' 이전 화면 복귀')
    }
    await locate('#type-size').click()
    await settle()
  }
  await go('book/p05-4')
  const image = article('p05-4').locator('.aa-reference').first()
  await image.click()
  await locate('.aa-viewer').getByText('원본 크기').click()
  await locate('.aa-photo img').evaluate(img => img.decode())
  await settle()
  check(await locate('.aa-photo img').evaluate(img => img.width === img.naturalWidth && img.width > 720), '원본 크기')
  await page.keyboard.press('Escape')
  check(await image.evaluate(img => img === document.activeElement), '그림 닫기 후 초점')
  await go('book/p04-5/quiz')
  const quiz = article('p04-5').locator('.atlas-quiz')
  check((await quiz.locator('summary').innerText()).includes('1번은 완료, 2번은 미완료') &&
    !await quiz.evaluate(n => n.open), '퀴즈 조건 또는 정답 노출')
  await go('lab')
  await locate('a[href="#book/v08-1/experiment"]').click()
  const experiment = article('v08-1').locator('.atlas-experiment')
  await experiment.locator('[data-atlas-choice]').last().click()
  const feedback = await experiment.innerText()
  check(feedback.includes('반가워 Preview') && feedback.includes('반가워 AndroidAtlas'), '두 화면의 결과')
  await size(390, 844)
  await go('book/p00-2')
  const gradle = article('p00-2').locator('.atlas-code').first()
  const wrap = gradle.getByRole('button', {name: '줄바꿈'})
  await wrap.click({timeout: 3000})
  check(await gradle.locator('pre').evaluate(pre => pre.scrollWidth > pre.clientWidth), '가로 스크롤')
  await page.keyboard.press('Enter')
  check(await gradle.locator('pre').evaluate(pre => pre.scrollWidth === pre.clientWidth), '자동 줄바꿈')
  check(!await gradle.getByRole('button', {name: '넓게 보기'}).count(), '작은 화면의 넓게 보기')
  await size(1280)
  await settle()
  check(await gradle.getByRole('button').count() === 1 &&
    await gradle.getByRole('button', {name: '복사'}).isVisible(), '짧은 예제의 복사 버튼')
  await go('book/p13-4')
  const code = article('p13-4').locator('pre').first()
  await locate('#type-size').click()
  check(await code.evaluate(n => parseInt(getComputedStyle(n).fontSize) > 14), '큰 글자')
  await article('p13-4').getByRole('button', {name: '넓게 보기'}).first().click()
  check(await locate('.atlas-code-viewer pre').textContent() === await code.textContent(), '넓게 보기 원문')
  await page.keyboard.press('Escape')
  await locate('#type-size').click()
  for (const height of [800, 1729]) {
    await size(1200, height)
    await go('book/p00-1')
    const panel = article('p00-1').locator('.aa-playlist')
    for (const paused of [false, true]) {
      await panel.locator('.aa-timeline button').first().click()
      const video = panel.locator('video')
      await page.waitForFunction(() => document.querySelector('.aa-playlist video')?.currentTime > 0, null, {timeout: 4000})
      if (paused) await video.evaluate(v => v.pause())
      await panel.locator('.aa-timeline button').nth(3).click()
      await page.waitForFunction(() => {
        const v = document.querySelector('.aa-playlist video')
        return v?.currentTime > 0 && !v.paused && v.nextElementSibling.textContent.includes('AtlasPhone')
      }, null, {timeout: 4000})
      check(new URL(page.url()).hash === '#book/p00-1', '장면 이동 후 현재 절 ' + height)
      check(await video.evaluate(v => v.textTracks.length === 1 && v.textTracks[0].activeCues.length === 1), '자막 중복')
    }
    await panel.locator('.aa-timeline a').nth(3).click()
    await page.waitForURL('**/#book/p00-4', {timeout: 3000})
    await article("p00-4").locator("h1").waitFor({timeout: 3000})
    check(await page.evaluate(() => document.activeElement.matches('h1') &&
      [...document.querySelectorAll('video')].every(v => v.paused)), '실습 이동과 재생 중단')
  }
  return {totals, projects, terms: 4, videoHeights: [800, 1729]}
}
