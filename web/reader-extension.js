// 정준영 · 2026-12-18
import {book} from './book-data.js'
import {codeTools, imageViewer, readingArea, sectionGuide} from './reading-tools.js'
import {studyNavigation} from './study-navigation.js'
// Atlas가 같은 버전 주소로 묶도록 from을 써서 기본 언어부터 등록한다.
import {} from './code-block.js'
import hljs from './highlight-core.min.js'
import kotlin from './highlight-kotlin.min.js'
import swift from './highlight-swift.min.js'
import xml from './highlight-xml.min.js'
import java from './highlight-java.min.js'
import sql from './highlight-sql.min.js'

// Atlas의 Bash 규칙을 유지하면서 행 첫머리의 실행 파일도 강조한다.
hljs.getLanguage('bash').contains.unshift({
  scope: 'built_in', match: /^[ \t]*(?:[./\w-]+\/)?[\w-]+(?=\s|$)/
})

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
hljs.registerLanguage('sql', api => {
  const grammar = sql(api)
  grammar.keywords.keyword.push('pragma') // SQLite 설정 조회
  return grammar
})
// 실행 로그와 자막에서는 시각, 구간, 필드명과 값만 구분한다.
hljs.registerLanguage('atlas-output', () => ({
  contains: [
    {scope: 'meta', match: /\b(?:\d{2,}:)?\d{2}:\d{2}(?:\.\d{3})?\b/},
    {scope: 'operator', match: /-->/},
    {scope: 'attr', match: /\b[a-zA-Z_]\w*(?==)/},
    {scope: 'literal', match: /\b(?:true|false|null)\b/},
    {scope: 'number', match: /\b\d+(?:\.\d+)?(?:ms|s)?\b/}
  ]
}))

const languages = new Map([
  ['kt', 'kotlin'], ['kts', 'kotlin'], ['kotlin', 'kotlin'], ['swift', 'swift'], ['xml', 'xml'], ['java', 'java'],
  ['sql', 'sql'], ['text', 'atlas-output']
])

const captions = new Map([
  ['bash', '터미널'], ['kotlin', 'Kotlin · 직접 작성할 부분'], ['swift', 'Swift · 비교 코드'],
  ['sql', 'SQL'], ['text', '실행 기록'], ['xml', 'XML'], ['json', 'JSON'], ['java', 'Java'], ['python', 'Python']
])

function languageLabel(code) {
  const label = [...code.classList].find(name => name.startsWith('language-'))
  return label?.slice('language-'.length).toLowerCase()
}

// 기초 지식 팝업은 decorateArticle을 거치지 않는다. 두 화면이 공유하는 절을 한 번만 처리한다.
for (const section of book.sections) {
  const lesson = lessons[section.id]
  if (!lesson && !section.html.includes('<pre>')) continue
  const template = document.createElement('template')
  template.innerHTML = section.html
  // 본문을 붙이기 전에 촬영 사진을 영상 위치로 바꿔 중복 이미지 요청을 막는다.
  if (lesson) {
    for (const image of template.content.querySelectorAll('img')) {
      const path = image.getAttribute('src')
      if (!Object.hasOwn(lesson.shots, path)) continue
      image.dataset.shot = path
      image.removeAttribute('src')
    }
  }
  for (const code of template.content.querySelectorAll('pre > code')) {
    const caption = code.closest('.atlas-code')?.querySelector('figcaption')?.textContent
    const suffix = caption?.split(' · ')[0].split('.').pop()
    const language = languages.get(languageLabel(code) ?? suffix?.toLowerCase())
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

function clock(seconds) {
  const total = Math.round(seconds)
  return Math.floor(total / 60) + ':' + String(total % 60).padStart(2, '0')
}

function film(label, seconds) {
  const panel = document.createElement('figure')
  panel.className = 'aa-film'
  const heading = document.createElement('figcaption')
  const title = document.createElement('strong')
  title.textContent = label
  const time = document.createElement('span')
  time.textContent = clock(seconds)
  heading.append(title, time)
  panel.append(heading)
  return panel
}

function projectFilm(lesson) {
  const steps = book.sections.filter(section => lessons[section.id]?.project === lesson.project)
    .sort((a, b) => lessons[a.id].number - lessons[b.id].number)
  const total = lessons[steps.at(-1).id].end
  const panel = film('전체 진행 영상', total)
  panel.classList.add('aa-playlist')
  const video = attachVideo(panel)
  const now = document.createElement('div')
  now.className = 'aa-scene'
  const label = document.createElement('span')
  label.setAttribute('aria-live', 'polite')
  const position = document.createElement('span')
  const elapsed = document.createElement('span')
  now.append(label, elapsed, position)
  const list = document.createElement('div')
  list.className = 'aa-timeline'
  const scenes = []
  let current = 0

  function select(index, play) {
    scenes[current].button.removeAttribute('aria-current')
    current = index
    const {clip, button, number} = scenes[index]
    button.setAttribute('aria-current', 'step')
    label.textContent = number + '단계 · ' + clip.title
    setClip(video, clip)
    video.nextElementSibling.hidden = !play
    elapsed.textContent = '현재 장면 0:00 / ' + clock(clip.seconds)
    position.textContent = '전체 ' + clock(clip.start) + ' / ' + clock(total)
    if (play) video.play().catch(error => {
      if (error.name !== 'AbortError' && current === index) {
        label.textContent = '영상에서 재생을 눌러 주세요. · ' + clip.title
      }
    })
  }

  for (const {id, title, label: sectionNumber} of steps) {
    const row = document.createElement('div')
    const button = document.createElement('button')
    button.type = 'button'
    const time = document.createElement('span')
    time.textContent = clock(lessons[id].start)
    button.append(time, '부터 재생 · ' + title)
    const start = scenes.length
    for (const clip of lessons[id].clips) scenes.push({clip, button, number: lessons[id].number})
    button.addEventListener('click', () => {
      select(start, true)
      const {top, bottom} = readingArea()
      const rect = video.getBoundingClientRect()
      const end = video.nextElementSibling.getBoundingClientRect().bottom
      const delta = rect.top < top ? rect.top - top : Math.min(rect.top - top, Math.max(0, end - bottom))
      if (delta) window.scrollBy({top: delta, behavior: 'instant'})
    })
    const link = document.createElement('a')
    link.href = '#book/' + id
    link.textContent = sectionNumber + '절 읽기'
    link.setAttribute('aria-label', link.textContent + ' · ' + title)
    link.addEventListener('click', () => video.pause())
    row.append(button, link)
    list.append(row)
  }
  panel.append(now, list)
  video.addEventListener('timeupdate', () => {
    const clip = scenes[current].clip
    elapsed.textContent = '현재 장면 ' + clock(video.currentTime) + ' / ' + clock(clip.seconds)
    position.textContent = '전체 ' + clock(clip.start + video.currentTime) + ' / ' + clock(total)
  })
  video.addEventListener('ended', () => {
    if (!panel.isConnected) return
    if (current + 1 < scenes.length) select(current + 1, true)
    else select(0, false)
  })
  select(0, false)
  return panel
}

function attachVideo(panel) {
  const video = document.createElement('video')
  video.controls = true
  video.playsInline = true
  const caption = document.createElement('div')
  caption.className = 'aa-caption'
  caption.hidden = true
  panel.append(video, caption)
  video.addEventListener('play', () => {
    caption.hidden = false
    if (playing && playing !== video) playing.pause()
    playing = video
    watch.observe(video)
  })
  video.addEventListener('pause', () => {
    watch.unobserve(video)
    if (playing === video) playing = null
  })
  return video
}

function setClip(video, clip) {
  // 장면을 바꿀 때 이전 트랙의 늦은 cuechange를 새 자막과 섞지 않는다.
  const caption = video.nextElementSibling
  caption.textContent = ''
  for (const old of video.textTracks) old.mode = 'disabled'
  video.replaceChildren()
  video.dataset.clip = clip.id
  video.style.aspectRatio = clip.ratio
  video.preload = clip.poster ? 'none' : 'metadata'
  if (clip.poster) video.poster = clip.poster
  else video.removeAttribute('poster')
  video.src = 'media/' + clip.id + '.mp4'
  video.setAttribute('aria-label', clip.title)
  const track = document.createElement('track')
  track.kind = 'captions'
  track.label = '한국어'
  track.srclang = 'ko'
  track.src = 'media/' + clip.id + '.vtt'
  track.default = true
  track.track.addEventListener('cuechange', () => {
    if (track.parentNode !== video) return
    caption.textContent = [...track.track.activeCues ?? []].map(cue => cue.text).join(' ')
  })
  video.append(track)
  track.track.mode = 'showing'
}

function player(clip) {
  const panel = film(clip.title, clip.seconds)
  const video = attachVideo(panel)
  setClip(video, clip)
  const note = document.createElement('p')
  note.textContent = clip.note || (clip.id === 'launch'
    ? '가상 기기 연속 녹화 · 설치 대기 시간을 포함합니다. 인사말이 나온 뒤에는 화면 변화가 거의 없습니다.'
    : 'Studio 실습 장면을 순서대로 편집했습니다. 전체 화면으로 보면 코드가 더 잘 보입니다.')
  panel.append(note)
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
  codeTools(figure, name, copy)
}

export const extension = {
  ...studyNavigation,
  decorateArticle(article, section) {
    const lesson = lessons[section.id]
    if (article.querySelector('.aa-tools')) return
    for (const code of article.querySelectorAll('pre > code')) {
      if (code.closest('.atlas-code')) continue
      const pre = code.parentElement
      const figure = document.createElement('figure')
      figure.className = 'atlas-code'
      const caption = document.createElement('figcaption')
      caption.textContent = captions.get(languageLabel(code)) ?? '코드'
      pre.replaceWith(figure)
      figure.append(caption, pre)
    }
    article.querySelectorAll('figure.atlas-code').forEach(addCopyButton)
    if (!lesson) {
      article.querySelectorAll('img').forEach(image => imageViewer(image))
      return
    }
    const tools = document.createElement('aside')
    tools.className = 'aa-tools'
    tools.setAttribute('aria-label', '실습 자료')
    const step = document.createElement('b')
    step.textContent = lesson.title + '  ·  ' + lesson.number + ' / ' + lesson.total
    tools.append(step)
    const downloads = document.createElement('div')
    downloads.className = 'aa-downloads'
    for (const [variant, label] of [['starter', '시작 코드'], ['solution', '완성 코드']]) {
      const link = document.createElement('a')
      link.href = lesson.download + variant + '.zip'
      link.download = lesson.folder + '-' + variant + '.zip'
      link.className = 'aa-download-' + variant
      link.title = lesson.folder + ' 프로젝트 전체 · ' + link.download
      link.innerHTML = `<svg aria-hidden="true" width="20" height="20" viewBox="0 0 24 24"
        fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <path d="M12 3v12m-5-5 5 5 5-5M4 15v4a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-4"/>
      </svg>`
      const text = document.createElement('span')
      const action = document.createElement('span')
      action.textContent = 'ZIP 다운로드'
      text.append(label + ' ', action)
      link.append(text)
      downloads.append(link)
    }
    tools.append(downloads)
    article.querySelector('h1').after(tools)
    sectionGuide(article, tools)
    if (lesson.number === 1 && lesson.total > 1) tools.after(projectFilm(lesson))
    for (const image of article.querySelectorAll('img[data-shot]')) {
      const path = image.dataset.shot
      const anchor = image.closest('p') || image
      const clip = lesson.clips.find(item => item.poster === path)
      if (clip) {
        const panel = player(clip)
        panel.querySelector('video').setAttribute('aria-description', image.alt)
        anchor.replaceWith(panel)
      } else if (lesson.shots[path]) {
        imageViewer(image, lesson.shots[path])
      } else {
        anchor.remove()
      }
    }
    for (const clip of lesson.clips.filter(item => item.heading)) {
      const heading = [...article.querySelectorAll('h2')].find(el => el.textContent === clip.heading)
      heading.after(player(clip))
    }
    article.querySelectorAll('img:not([data-shot])').forEach(image => imageViewer(image))
  }
}
