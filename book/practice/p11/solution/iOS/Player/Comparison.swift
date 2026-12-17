// JunyoungJung · 2026-12-17
import SwiftUI
import AVFoundation

// 실습 파일의 HH:MM:SS.mmm 한 줄 자막만 읽는다.
struct Cue {
    let start: Double
    let end: Double
    let text: String

    static func load() -> [Cue] {
        guard let url = Bundle.main.url(forResource: "a", withExtension: "vtt"),
              let source = try? String(contentsOf: url, encoding: .utf8) else { return [] }
        func seconds(_ stamp: String) -> Double {
            stamp.split(separator: ":").reduce(0) { $0 * 60 + (Double($1) ?? 0) }
        }
        return source.components(separatedBy: "\n\n").compactMap { block in
            let lines = block.components(separatedBy: "\n")
            let range = lines[0].components(separatedBy: " --> ")
            guard range.count == 2, lines.count >= 2 else { return nil }
            return Cue(start: seconds(range[0]), end: seconds(range[1]), text: lines[1])
        }
    }
}

struct Comparison: View {
    @State private var session = UUID()

    var body: some View {
        Session { session = UUID() }.id(session)
    }
}

private struct Session: View {
    let restart: () -> Void
    @State private var player = AVPlayer(url: Bundle.main.url(forResource: "a", withExtension: "mp4")!)
    @State private var caption = ""
    @State private var status = "준비 중"
    @State private var rows: [String] = []
    @State private var start = 0
    @State private var requested = 0
    @State private var position = 0
    @State private var since = 0
    @State private var pending = false
    @State private var seekFinished = false

    private var step: Int { rows.count / 2 }
    private var now: Int { Int(ProcessInfo.processInfo.systemUptime * 1000) }
    private var time: Int {
        let seconds = player.currentTime().seconds
        return seconds.isFinite ? Int((seconds * 1000).rounded()) : 0
    }
    private var state: String {
        switch player.timeControlStatus {
        case .playing: return "재생"
        case .paused: return "정지"
        default: return "대기"
        }
    }

    private func record(_ phase: String, _ stamp: Int) {
        let label = ["재생", "정지", "탐색"][step]
        rows.append("\(label) \(phase)  +\(stamp - start)  │  \(time) ms · \(state)")
    }

    private func request() {
        position = time
        requested = now
        if step == 0 { start = requested }
        switch step {
        case 0:
            player.play()
        case 1:
            player.pause()
            position = time
            since = now
        default:
            player.seek(to: CMTime(seconds: 30, preferredTimescale: 600),
                        toleranceBefore: .zero, toleranceAfter: .zero) { finished in
                DispatchQueue.main.async { seekFinished = finished }
            }
        }
        record("요청", requested)
        pending = true
    }

    private func sample(_ cues: [Cue]) {
        guard player.status == .readyToPlay else {
            if player.status == .failed { status = "파일을 열 수 없습니다" }
            return
        }
        let seconds = player.currentTime().seconds
        caption = cues.first { $0.start <= seconds && seconds < $0.end }?.text ?? ""
        status = state
        guard pending else { return }
        switch step {
        case 0:
            guard player.timeControlStatus == .playing, time > position else { return }
        case 1:
            if time != position {
                position = time
                since = now
            }
            guard player.timeControlStatus == .paused, now - since >= 150 else { return }
        default:
            guard seekFinished, time == 30_000, player.timeControlStatus == .paused,
                  caption == "A · 30초 · 파도" else { return }
        }
        record("확인", now)
        pending = false
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                Text("AVPlayer · 영상 A").font(.title)
                Video(player: player).aspectRatio(16/9, contentMode: .fit)
                    .overlay(alignment: .bottom) {
                        Text(caption).padding(5).foregroundStyle(.white)
                            .background(.black.opacity(0.75)).padding(8)
                    }
                Text(status)
                HStack {
                    ForEach(0..<3) { index in
                        Button(["재생", "일시정지", "30초 이동"][index], action: request)
                            .disabled(index != step || pending || caption.isEmpty)
                    }
                }.buttonStyle(.borderedProminent)
                Text("경과 시간(ms)   │   영상 위치와 상태").bold()
                ForEach(rows, id: \.self) { Text($0).monospacedDigit() }
                if pending { Text("확인 중") }
                Button("다시 시작", action: restart)
            }.padding()
        }
        .task {
            let cues = Cue.load()
            while !Task.isCancelled {
                sample(cues)
                try? await Task.sleep(for: .milliseconds(20))
            }
        }
        .onDisappear { player.pause() }
    }
}
