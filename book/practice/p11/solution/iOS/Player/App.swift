// JunyoungJung · 2026-12-17
import SwiftUI
import AVFoundation

@main
struct WaveApp: App {
    var body: some Scene {
        WindowGroup { Comparison() }
    }
}

struct Video: UIViewRepresentable {
    let player: AVPlayer

    final class Screen: UIView {
        override class var layerClass: AnyClass { AVPlayerLayer.self }
    }

    func makeUIView(context: Context) -> Screen { Screen() }

    func updateUIView(_ view: Screen, context: Context) {
        (view.layer as? AVPlayerLayer)?.player = player
    }
}
