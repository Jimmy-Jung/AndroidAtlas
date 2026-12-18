// 정준영 · 2026-12-18
import {book} from './book-data.js'
import {reveal} from './reading-tools.js'
import {esc} from './html.js'

const groups = [
  {title: '학습', icon: 'book', pages: [['book', book.title], ['path', '학습 경로']]},
  {title: '탐색', icon: 'map', pages: [['map', '지식맵'], ['concept', '개념 사전'], ['search', '통합 검색']]},
  {title: '실험·퀴즈', icon: 'lab', pages: [['lab', '선택 실험'], ['quiz', '이해 확인']]},
  {title: '기록', icon: 'save', pages: [['mine', '나의 학습']]}
]

function lab(main) {
  const experiments = book.sections.filter(s => s.html.includes('class="atlas-experiment'))
  main.innerHTML = `<h1 class="section-title" tabindex="-1">바꿀 곳을 고르고 결과 비교하기</h1>
    <p>먼저 결과를 예상하고 본문의 선택지를 누르세요. 직접 코드를 작성하려면 Android Studio에서 프로젝트를 여세요.</p>
    <p class="row wrap"><a class="btn" href="#book/p00-1">첫 앱 만들기 · 1.1</a>
      <a class="textlink" href="#path">프로젝트 목록</a></p>
    <div class="panel atlas-page-list">${experiments.map(s =>
      `<a class="result" href="#book/${esc(s.id)}/experiment">${esc(s.label)}　${esc(s.title)}</a>`).join('')}</div>`
}

function learningPath(main) {
  const {title, html} = book.learningPath
  main.innerHTML = `<article class="textbook reading aa-path">
    <h1 tabindex="-1">${esc(title)}</h1>${html}
  </article>`
}

export const studyNavigation = {groups, pages: {lab, path: learningPath}}

// Atlas는 장을 옮기거나 목차를 검색할 때마다 목록을 다시 그린다.
// 학습 경로는 서문과 나란히 두되 절 번호와 진도에는 포함하지 않는다.
const shelf = document.querySelector('#shelf')
new MutationObserver(() => {
  const toc = shelf.querySelector('#toc-list')
  if (!toc || toc.querySelector('a[href="#path"]')) return
  const query = shelf.querySelector('#toc-query')?.value.trim().normalize('NFC') ?? ''
  if (!book.learningPath.title.includes(query)) return
  const link = document.createElement('a')
  link.className = 'toc-intro'
  link.href = '#path'
  link.textContent = book.learningPath.title
  toc.querySelector(':scope > p')?.remove()
  toc.insertBefore(link, toc.querySelector('.toc-part'))
}).observe(shelf, {childList: true, subtree: true})

// 공통 검색의 메모·제목 검색을 유지하면서 프로젝트 번호도 같은 색인에 포함한다.
const paragraphs = new Map()
for (const section of book.sections) {
  const template = document.createElement('template')
  template.innerHTML = section.html
  paragraphs.set(section.id, [...template.content.querySelectorAll('p, li')]
    .map(node => node.textContent.trim()).filter(Boolean))
  if (/^p\d+-/.test(section.id)) {
    section.summary = section.id.split('-')[0].toUpperCase() + ' · ' + section.summary
  }
}

const firstRead = new Map([
  ['@binding', 'p04-2'], ['optional', 'p02-2'], ['@state', 'p02-3'],
  ['suspend', 'v09-2'], ['flow', 'v09-3'], ['@composable', 'v08-1']
])
const searchField = '#q, .atlas-page-search'
const results = '.atlas-search-results, .atlas-page-list, .atlas-card-grid'

function showMatches(input) {
  const query = input.value.trim().toLowerCase()
  const list = input.nextElementSibling
  if (!query || !list?.matches(results)) return
  const priority = []
  for (const link of list.querySelectorAll('a[href^="#book/"]')) {
    const id = link.hash.split('/')[1]
    if (id === firstRead.get(query) || id.startsWith(query + '-')) priority.push(link)
    const match = paragraphs.get(id)?.find(text => text.toLowerCase().includes(query))
    if (!match) continue
    const start = Math.max(0, match.toLowerCase().indexOf(query) - 26)
    const excerpt = (start ? '…' : '') + match.slice(start, start + 90) + (match.length > start + 90 ? '…' : '')
    const line = link.querySelector('p') ?? document.createElement('span')
    line.textContent = excerpt
    if (!line.parentElement) {
      line.className = 'aa-match'
      link.append(line)
    }
    link.dataset.match = match
  }
  if (priority.length) list.prepend(...priority)
}

document.addEventListener('input', ({target}) => {
  if (target.matches(searchField)) showMatches(target)
})

document.addEventListener('keydown', event => {
  if (event.isComposing || event.altKey || event.ctrlKey || event.metaKey || event.shiftKey) return
  const input = event.target.matches(searchField) ? event.target : event.target.closest(results)?.previousElementSibling
  if (!input?.matches(searchField)) return
  const links = [...input.nextElementSibling.querySelectorAll('a')]
  const index = links.indexOf(event.target)
  if (event.key === 'Enter' && event.target === input && links.length) {
    event.preventDefault()
    links[0].click()
  } else if (['ArrowDown', 'ArrowUp'].includes(event.key) && links.length) {
    event.preventDefault()
    const next = index + (event.key === 'ArrowDown' ? 1 : -1)
    const target = links[Math.min(next, links.length - 1)] ?? input
    target.focus()
  }
})

document.addEventListener('click', event => {
  const link = event.target.closest('a[data-match]')
  if (!link || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return
  const move = () => {
    const id = link.hash.split('/')[1]
    const article = document.querySelector('article[data-book-id="' + CSS.escape(id) + '"]')
    const match = [...article?.querySelectorAll('p, li') ?? []].find(p => p.textContent.trim() === link.dataset.match)
    if (match) reveal(match)
  }
  if (link.hash === location.hash) requestAnimationFrame(move)
  else window.addEventListener('hashchange', () => requestAnimationFrame(move), {once: true})
})

// 저장된 메모만 Atlas의 /memo 주소를 사용한다. 같은 절의 북마크와 이어 읽기는 건드리지 않는다.
function memoLinks() {
  if (document.body.dataset.page !== 'mine') return
  for (const group of document.querySelectorAll('.record-columns section')) {
    if (!group.querySelector('h2')?.textContent.startsWith('메모')) continue
    for (const link of group.querySelectorAll('a[href^="#book/"]:not([href$="/memo"])')) link.href = link.hash + '/memo'
  }
}
window.addEventListener('hashchange', () => requestAnimationFrame(memoLinks))
document.addEventListener('DOMContentLoaded', memoLinks)
