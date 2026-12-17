// JunyoungJung · 2026-12-17
import SwiftUI
import AVFoundation

struct Comparison: View {
    @State private var player = AVPlayer(url: Bundle.main.url(forResource: "a", withExtension: "mp4")!)

    var body: some View {
        VStack {
            Text("AVPlayer · 영상 A").font(.title)
            Video(player: player).aspectRatio(16/9, contentMode: .fit)
            Button("재생") { player.play() }
        }.padding()
    }
}
