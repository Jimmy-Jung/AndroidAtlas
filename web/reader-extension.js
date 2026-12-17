// JunyoungJung · 2026-12-17
import {book} from './book-data.js'
import hljs from './highlight-core.min.js'
import kotlin from './highlight-kotlin.min.js'
import swift from './highlight-swift.min.js'
import xml from './highlight-xml.min.js'
import java from './highlight-java.min.js'

hljs.registerLanguage('kotlin', api => {
  const grammar = kotlin(api)
  // Compose 호출과 이름 있는 인자는 함수 선언 없이 한 줄만 인용할 때도 구분한다.
  grammar.contains.push(
    {scope: 'title.function', match: /\b(?!if\b|for\b|while\b|when\b|catch\b)[a-zA-Z_]\w*(?=\s*\()/},
    {scope: 'attr', match: /\b[a-z_]\w*(?=\s*=(?!=))/},
    {scope: 'type', match: /\b[A-Z]\w*\b/}
  )
  return grammar
})
hljs.registerLanguage('swift', swift)
hljs.registerLanguage('xml', xml)
hljs.registerLanguage('java', java)

const languages = new Map([
  ['kt', 'kotlin'], ['kts', 'kotlin'], ['kotlin', 'kotlin'], ['swift', 'swift'], ['xml', 'xml'], ['java', 'java']
])

// 기초 지식 팝업은 decorateArticle을 거치지 않는다. 두 화면이 공유하는 절을 한 번만 처리한다.
for (const section of book.sections) {
  if (!section.html.includes('<pre>')) continue
  const template = document.createElement('template')
  template.innerHTML = section.html
  for (const code of template.content.querySelectorAll('pre > code')) {
    const label = [...code.classList].find(name => name.startsWith('language-'))
    const caption = code.closest('.atlas-code')?.querySelector('figcaption')?.textContent
    const suffix = caption?.split(' · ')[0].split('.').pop()
    const language = languages.get((label?.slice('language-'.length) ?? suffix)?.toLowerCase())
    if (!language) continue
    code.classList.add('language-' + language)
    code.innerHTML = hljs.highlight(code.textContent, {language, ignoreIllegals: true}).value
  }
  section.html = template.innerHTML
}

let playing
const watch = new IntersectionObserver(entries => {
  for (const entry of entries) {
    if (!entry.isIntersecting && entry.target !== document.pictureInPictureElement) {
      entry.target.pause()
    }
  }
})

function player(clip) {
  const panel = document.createElement('details')
  panel.className = 'aa-film'
  const heading = document.createElement('summary')
  const title = document.createElement('strong')
  title.textContent = clip.title
  const time = document.createElement('span')
  time.textContent = Math.floor(clip.seconds / 60) + ':' + String(clip.seconds % 60).padStart(2, '0')
  heading.append(title, time)
  const video = document.createElement('video')
  video.controls = true
  video.playsInline = true
  video.preload = 'none'
  video.src = 'media/' + clip.id + '.mp4'
  video.dataset.clip = clip.id
  video.setAttribute('aria-label', clip.title)
  const track = document.createElement('track')
  track.kind = 'captions'
  track.label = '한국어'
  track.srclang = 'ko'
  track.src = 'media/' + clip.id + '.vtt'
  track.default = true
  video.append(track)
  const note = document.createElement('p')
  note.textContent = clip.note || (clip.id === 'launch'
    ? '가상 기기 연속 녹화 · 설치 대기 시간을 포함합니다. 인사말이 나온 뒤에는 화면 변화가 거의 없습니다.'
    : 'Studio 실습 장면을 순서대로 편집했습니다. 전체 화면으로 보면 코드가 더 잘 보입니다.')
  panel.append(heading, video, note)
  panel.addEventListener('toggle', () => {
    if (panel.open) video.preload = 'auto'
    else video.pause()
  })
  video.addEventListener('play', () => {
    if (playing && playing !== video) playing.pause()
    playing = video
    watch.observe(video)
  })
  video.addEventListener('pause', () => {
    watch.unobserve(video)
    if (playing === video) playing = null
  })
  return panel
}

function addCopyButton(figure) {
  const caption = figure.querySelector('figcaption')
  const code = figure.querySelector('pre code')
  if (!caption || !code || caption.querySelector('button')) return
  const source = caption.textContent
  const name = document.createElement('span')
  name.title = source
  const version = source.includes('/starter/') ? '시작 · ' : source.includes('/solution/') ? '완성 · ' : ''
  name.textContent = version + source.split('/').pop()
  const copy = document.createElement('button')
  copy.type = 'button'
  copy.textContent = '코드 복사'
  copy.setAttribute('aria-live', 'polite')
  copy.addEventListener('click', async () => {
    try {
      await navigator.clipboard.writeText(code.textContent)
      copy.textContent = '복사됨'
    } catch {
      const range = document.createRange()
      range.selectNodeContents(code)
      const selection = window.getSelection()
      selection.removeAllRanges()
      selection.addRange(range)
      copy.textContent = '선택됨 · 직접 복사'
    }
    setTimeout(() => { copy.textContent = '코드 복사' }, 2200)
  })
  caption.replaceChildren(name, copy)
}

export const extension = {
  decorateArticle(article, section) {
    article.querySelector(':scope > .atlas-article-nav')?.remove()
    const lesson = lessons[section.id]
    if (!lesson || article.querySelector('.aa-tools')) return
    for (const pre of article.querySelectorAll(':scope > pre:has(code.language-kotlin, code.language-bash, code.language-swift)')) {
      const figure = document.createElement('figure')
      figure.className = 'atlas-code'
      const caption = document.createElement('figcaption')
      const language = pre.querySelector('code').classList
      if (language.contains('language-bash')) caption.textContent = '터미널'
      else if (language.contains('language-swift')) caption.textContent = 'Swift · 비교 코드'
      else caption.textContent = 'Kotlin · 직접 작성할 부분'
      pre.replaceWith(figure)
      figure.append(caption, pre)
    }
    article.querySelectorAll('figure.atlas-code').forEach(addCopyButton)
    const tools = document.createElement('aside')
    tools.className = 'aa-tools'
    tools.setAttribute('aria-label', '실습 자료')
    const step = document.createElement('b')
    step.textContent = lesson.title + '  ·  ' + lesson.number + ' / ' + lesson.total
    tools.append(step)
    for (const [variant, label] of [['starter', '시작 코드'], ['solution', '완성 코드']]) {
      const link = document.createElement('a')
      link.href = lesson.download + variant + '.zip'
      link.download = lesson.folder + '-' + variant + '.zip'
      link.textContent = label + ' ↓'
      link.title = lesson.folder + ' ' + label + ' ZIP 다운로드'
      tools.append(link)
    }
    article.querySelector('h1').after(tools)
    const images = article.querySelectorAll('img[src*="assets/"]')
    // 앞 절의 사진을 내려받기 전에도 현재 절의 시작 위치가 같아야 한다.
    for (const image of images) {
      const size = lesson.dimensions[image.getAttribute('src')]
      if (size) [image.width, image.height] = size
    }
    lesson.clips.forEach((clip, index) => {
      const image = images[index]
      const anchor = image?.closest('figure, p') || image || tools
      anchor.after(player(clip))
    })
  }
}
