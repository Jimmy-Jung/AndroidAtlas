// JunyoungJung · 2026-12-17
import UIKit

final class DrawingController: UIViewController {
    override func loadView() {
        let image = UIImageView(image: UIImage(named: "atlas-boat.png"))
        image.isAccessibilityElement = true
        image.accessibilityIdentifier = "boat"
        image.contentMode = .scaleAspectFit
        image.backgroundColor = .systemBackground
        view = image
    }
}
