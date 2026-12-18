// 정준영 · 2026-12-18
// 연속 읽기에서는 앞뒤 절도 DOM에 남는다. 실제로 가려지는 높이를 기준으로 이동한다.
export function readingArea() {
  const top = document.querySelector('#bar').getBoundingClientRect().bottom
  const rail = document.querySelector('#workspace-rail').getBoundingClientRect()
  return {top, bottom: rail.top > 0 ? rail.top : innerHeight}
}

document.addEventListener('keydown', event => {
  if (!['PageUp', 'PageDown'].includes(event.key) || event.defaultPrevented ||
      event.altKey || event.ctrlKey || event.metaKey || event.shiftKey ||
      !document.body.classList.contains('book-mode') ||
      document.querySelector('dialog[open], .tools-open, .toc-open') ||
      event.target.closest('input, textarea, select, [contenteditable], video, #book-tools, #shelf')) return
  const {top, bottom} = readingArea()
  const distance = Math.max(1, bottom - top - 48)
  event.preventDefault()
  window.scrollBy({top: event.key === 'PageDown' ? distance : -distance, behavior: 'instant'})
})

export function reveal(target) {
  target.tabIndex = -1
  target.focus({preventScroll: true})
  window.scrollBy({top: target.getBoundingClientRect().top - readingArea().top - 16, behavior: 'instant'})
}

function action(label, handler) {
  const button = document.createElement('button')
  button.type = 'button'
  button.textContent = label
  button.addEventListener('click', handler)
  return button
}

function overlay(title, content, extra) {
  const dialog = document.createElement('dialog')
  dialog.className = 'aa-viewer'
  dialog.setAttribute('aria-label', title)
  const header = document.createElement('header')
  const name = document.createElement('strong')
  name.textContent = title
  header.append(name, extra, action('닫기', () => dialog.close()))
  dialog.append(header, content)
  document.body.append(dialog)
  dialog.addEventListener('close', () => dialog.remove(), {once: true})
  dialog.addEventListener('keydown', event => event.stopPropagation())
  dialog.showModal()
}

export function imageViewer(image, reference = '') {
  const button = action(reference, () => {
    const frame = document.createElement('div')
    frame.className = 'aa-photo'
    frame.tabIndex = 0
    const original = new Image()
    original.src = image.dataset.shot || image.src
    original.alt = image.alt
    frame.append(original)
    const toggle = action('원본 크기', () => {
      const enlarged = frame.classList.toggle('original')
      toggle.textContent = enlarged ? '화면에 맞춤' : '원본 크기'
      frame.focus()
    })
    overlay(image.alt || '교재 그림', frame, toggle)
  })
  if (reference) {
    button.className = 'aa-reference'
    button.setAttribute('aria-haspopup', 'dialog')
    image.replaceWith(button)
    return
  }
  button.className = 'aa-zoom'
  button.setAttribute('aria-label', '확대 보기 · ' + image.alt)
  image.replaceWith(button)
  button.append(image)
}

export function codeTools(figure, name, copy) {
  const pre = figure.querySelector('pre')
  // 표시 방식만 바꾸고 코드의 텍스트 노드는 그대로 둔다.
  function wrapButton(block) {
    const button = action('줄바꿈', () => {
      button.setAttribute('aria-pressed', block.classList.toggle('aa-wrap'))
    })
    button.setAttribute('aria-pressed', block.classList.contains('aa-wrap'))
    return button
  }
  pre.classList.add('aa-wrap')
  const expand = action('넓게 보기', () => {
    const clone = pre.cloneNode(true)
    clone.tabIndex = 0
    overlay(name.title, clone, wrapButton(clone))
  })
  figure.querySelector('figcaption').replaceChildren(name, copy, wrapButton(pre), expand)
  // 바로 앞 문단에서 읽어 보라고 한 콜백은 원문을 바꾸지 않고 선언으로 연결한다.
  const prompt = figure.previousElementSibling
  if (prompt?.matches('p') && pre.closest('[data-book-id="p11-3"]')) {
    for (const token of prompt.querySelectorAll('code')) {
      if (!['onPictureInPictureModeChanged', 'onStop'].includes(token.textContent)) continue
      const declaration = [...pre.querySelectorAll('.hljs-title')].find(el => el.textContent === token.textContent)
      if (declaration) token.replaceWith(action(token.textContent, () => reveal(declaration)))
    }
  }
}

export function sectionGuide(article, tools) {
  const headings = [...article.querySelectorAll(':scope > h2, :scope > h3')]
  if (headings.length < 5 && article.querySelectorAll('pre').length < 3) return
  const list = document.createElement('nav')
  list.className = 'aa-guide'
  list.setAttribute('aria-label', '이 절에서 바로 가기')
  for (const heading of headings) {
    list.append(action(heading.textContent, () => reveal(heading)))
  }
  tools.after(list)
  const quiz = article.querySelector('.atlas-quiz')
  const answer = headings.find(h => h.textContent.startsWith('해설'))
  if (quiz && answer) {
    const jump = action('해설 표로 이동', () => reveal(answer))
    jump.className = 'aa-jump'
    quiz.after(jump)
  }
}

// Atlas가 학습 도구를 열거나 현재 절을 바꾸면 도구 본문이 새로 만들어진다.
const tools = document.querySelector('#book-tools')
new MutationObserver(() => {
  if (!tools.querySelector('[data-tab="quiz"][aria-pressed="true"]')) return
  const panel = tools.querySelector('.tool-body')
  if (!panel || panel.querySelector('.aa-jump')) return
  const article = document.querySelector('article[data-book-id="' + CSS.escape(panel.dataset.lesson) + '"]')
  const task = [...article?.querySelectorAll('h2, h3') ?? []].find(h => /^독립 (과제|검사)/.test(h.textContent))
  if (!task) return
  const jump = action(task.textContent, () => {
    if (document.body.classList.contains('tools-open')) tools.querySelector('#close-tools').click()
    reveal(task)
  })
  jump.className = 'aa-jump'
  panel.append(jump)
}).observe(tools, {childList: true})
