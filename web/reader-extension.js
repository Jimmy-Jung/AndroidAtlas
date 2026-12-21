// 정준영 · 2026-12-21
import {book} from './book-data.js'
import hljs from './highlight-core.min.js'
import c from './highlight-c.min.js'
import cpp from './highlight-cpp.min.js'
import cmake from './highlight-cmake.min.js'
import rust from './highlight-rust.min.js'
import {linkDeclarations, imageViewer, readingArea, sectionGuide} from './reading-tools.js'
import {studyNavigation} from './study-navigation.js'
import {attachVideo, clock, setClip} from './video-player.js'

// Atlas와 같은 Highlight.js 11.11.1 모듈과 라이선스를 사용한다.
for (const [language, grammar] of Object.entries({c, cpp, cmake, rust})) {
  hljs.registerLanguage(language, grammar)
}

// 본문을 붙이기 전에 촬영 사진을 영상 위치로 바꿔 중복 이미지 요청을 막는다.
for (const section of book.sections) {
  const lesson = lessons[section.id]
  if (!lesson) continue
  const template = document.createElement('template')
  template.innerHTML = section.html
  for (const image of template.content.querySelectorAll('img')) {
    const path = image.getAttribute('src')
    if (!Object.hasOwn(lesson.shots, path)) continue
    image.dataset.shot = path
    image.removeAttribute('src')
  }
  section.html = template.innerHTML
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
      const delta = rect.top < top ? rect.top - top : Math.min(rect.top - top, Math.max(0, rect.bottom - bottom))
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

export const extension = {
  ...studyNavigation,
  codeCaption({file, language, title}) {
    if (file?.includes('/starter/')) return '시작 · ' + title
    if (file?.includes('/solution/')) return '완성 · ' + title
    return language === 'text' ? '실행 기록' : title
  },
  decorateArticle(article, section) {
    const lesson = lessons[section.id]
    if (article.querySelector('.aa-tools')) return
    if (section.id === 'p11-3') article.querySelectorAll('.atlas-code').forEach(linkDeclarations)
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
