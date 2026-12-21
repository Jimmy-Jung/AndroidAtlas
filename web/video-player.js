// 정준영 · 2026-12-21
// 영상의 재생바와 자막을 교재가 직접 그린다. 둘이 같은 상태를 보고 움직이므로 재생바가 나타나거나
// 사라질 때 자막이 지연 없이 함께 오르내린다. 브라우저 기본 재생바는 사라지는 시점을 알려 주지 않는다.

// 재생 중 조작이 멎은 뒤 재생바를 숨기기까지의 시간(ms)
const HIDE_AFTER = 2500

let playing
const watch = new IntersectionObserver(entries => {
  for (const entry of entries) {
    if (!entry.isIntersecting && entry.target !== document.pictureInPictureElement) {
      entry.target.pause()
    }
  }
})

export function clock(seconds) {
  const total = Math.round(seconds)
  return Math.floor(total / 60) + ':' + String(total % 60).padStart(2, '0')
}

function filled(path) {
  return `<svg aria-hidden="true" width="22" height="22" viewBox="0 0 24 24" fill="currentColor"><path d="${path}"/></svg>`
}

function outlined(path) {
  return `<svg aria-hidden="true" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor"
    stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="${path}"/></svg>`
}

// 영상, 자막, 재생바를 한 틀에 넣어 panel에 붙이고 영상을 반환한다. 자막은 영상의 다음 요소다.
export function attachVideo(panel) {
  const player = document.createElement('div')
  player.className = 'aa-player'
  const video = document.createElement('video')
  video.playsInline = true
  const caption = document.createElement('div')
  caption.className = 'aa-caption'
  caption.hidden = true
  const bar = document.createElement('div')
  bar.className = 'aa-bar'
  bar.innerHTML = `
    <button type="button" class="aa-play">${filled('M8 5v14l11-7z')}${filled('M7 5h4v14H7zm6 0h4v14h-4z')}</button>
    <span class="aa-clock"></span>
    <input type="range" class="aa-seek" min="0" step="0.1" value="0" aria-label="재생 위치">
    <button type="button" class="aa-cc" aria-pressed="true">자막</button>
    <button type="button" class="aa-full">${outlined('M4 10V4h6m4 0h6v6m0 4v6h-6m-4 0H4v-6')}${
      outlined('M10 4v6H4m10-6v6h6m0 4h-6v6m-4 0v-6H4')}</button>`
  const [play, time, seek, captions, full] = bar.children
  player.append(video, caption, bar)
  panel.append(player)

  // 끝까지 재생한 영상은 paused가 false로 남으므로 ended도 함께 본다.
  const stopped = () => video.paused || video.ended
  let touch = false
  let wasIdle = false
  let hide

  // 재생바를 보인다. 재생 중이면 조작이 멎은 뒤 다시 숨긴다.
  function wake() {
    player.classList.remove('aa-idle')
    clearTimeout(hide)
    if (!stopped()) hide = setTimeout(rest, HIDE_AFTER)
  }

  // 재생바를 숨긴다. 포인터가 재생바 위에 있거나 키보드로 조작하는 동안에는 그대로 둔다.
  function rest() {
    clearTimeout(hide)
    if (stopped() || (!touch && bar.matches(':hover')) || bar.querySelector(':focus-visible')) return
    player.classList.add('aa-idle')
  }

  function update() {
    const length = video.duration || Number(video.dataset.seconds)
    seek.max = length
    // 독자가 막대를 끌고 있는 동안에는 재생 위치로 되돌리지 않는다.
    if (!seek.matches(':active')) seek.value = video.currentTime
    seek.style.setProperty('--played', (length ? seek.value / length * 100 : 0) + '%')
    time.textContent = clock(video.currentTime) + ' / ' + clock(length)
    seek.setAttribute('aria-valuetext', time.textContent)
    play.title = stopped() ? '재생' : '일시 정지'
    play.setAttribute('aria-label', play.title)
    player.classList.toggle('aa-playing', !stopped())
  }

  function updateFull() {
    full.title = document.fullscreenElement === player ? '전체 화면 닫기' : '전체 화면'
    full.setAttribute('aria-label', full.title)
  }

  function toggle() {
    if (!stopped()) return video.pause()
    // 브라우저가 재생을 막으면 재생바가 '재생' 상태로 남아 다시 누를 수 있다.
    video.play().catch(() => {})
  }

  play.addEventListener('click', toggle)
  video.addEventListener('click', () => {
    // 터치에서는 숨은 재생바를 먼저 꺼내고, 그다음 터치부터 재생과 정지를 바꾼다.
    if (touch && wasIdle) return
    toggle()
  })
  seek.addEventListener('input', () => {
    video.currentTime = Number(seek.value)
    update()
  })
  captions.addEventListener('click', () => {
    const on = captions.getAttribute('aria-pressed') !== 'true'
    captions.setAttribute('aria-pressed', on)
    player.classList.toggle('aa-nocaption', !on)
  })
  full.addEventListener('click', () => {
    if (document.fullscreenElement === player) document.exitFullscreen()
    else if (player.requestFullscreen) player.requestFullscreen()
    else video.webkitEnterFullscreen?.()
  })
  player.addEventListener('fullscreenchange', updateFull)
  // iPhone Safari는 영상만 전체 화면으로 열 수 있다. 그동안에는 브라우저가 자막을 그리게 한다.
  video.addEventListener('webkitbeginfullscreen', () => {
    if (video.textTracks[0]) video.textTracks[0].mode = 'showing'
  })
  video.addEventListener('webkitendfullscreen', () => {
    if (video.textTracks[0]) video.textTracks[0].mode = 'hidden'
  })

  player.addEventListener('pointerdown', event => {
    touch = event.pointerType === 'touch'
    wasIdle = player.classList.contains('aa-idle')
    wake()
  })
  player.addEventListener('pointermove', wake)
  player.addEventListener('pointerleave', event => {
    if (event.pointerType !== 'touch') rest()
  })
  for (const type of ['keydown', 'focusin', 'focusout']) player.addEventListener(type, wake)

  for (const type of ['play', 'pause', 'ended', 'timeupdate', 'durationchange', 'clipchange']) {
    video.addEventListener(type, update)
  }
  video.addEventListener('play', () => {
    caption.hidden = false
    if (playing && playing !== video) playing.pause()
    playing = video
    watch.observe(video)
    wake()
  })
  for (const type of ['pause', 'ended']) video.addEventListener(type, wake)
  video.addEventListener('pause', () => {
    watch.unobserve(video)
    if (playing === video) playing = null
  })
  updateFull()
  return video
}

export function setClip(video, clip) {
  // 장면을 바꿀 때 이전 트랙의 늦은 cuechange를 새 자막과 섞지 않는다.
  const caption = video.nextElementSibling
  caption.textContent = ''
  for (const old of video.textTracks) old.mode = 'disabled'
  video.replaceChildren()
  video.parentElement.classList.toggle('aa-separated', Boolean(clip.captionSpace))
  video.dataset.clip = clip.id
  video.dataset.seconds = clip.seconds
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
  track.track.addEventListener('cuechange', () => {
    if (track.parentNode !== video) return
    caption.textContent = [...track.track.activeCues ?? []].map(cue => cue.text).join('\n')
  })
  video.append(track)
  // 자막은 교재가 그리므로 브라우저에는 내용만 불러오게 한다.
  track.track.mode = 'hidden'
  video.dispatchEvent(new Event('clipchange'))
}
