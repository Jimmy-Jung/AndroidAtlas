// JunyoungJung · 2026-12-17
import UIKit

@main
class AppDelegate: UIResponder, UIApplicationDelegate {
    func application(_ application: UIApplication, configurationForConnecting session: UISceneSession,
                     options: UIScene.ConnectionOptions) -> UISceneConfiguration {
        let config = UISceneConfiguration(name: nil, sessionRole: session.role)
        config.delegateClass = SceneDelegate.self
        return config
    }
}

class SceneDelegate: UIResponder, UIWindowSceneDelegate {
    var window: UIWindow?
    func scene(_ scene: UIScene, willConnectTo session: UISceneSession,
               options connectionOptions: UIScene.ConnectionOptions) {
        guard let scene = scene as? UIWindowScene else { return }
        let window = UIWindow(windowScene: scene)
        window.rootViewController = CalculatorController()
        window.makeKeyAndVisible()
        self.window = window
    }
}

class CalculatorController: UIViewController {
    private let readout = UILabel()

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .systemBackground
        let stack = UIStackView()
        stack.axis = .vertical
        stack.spacing = 10
        let title = UILabel()
        title.text = "KeyCalc   /   UIKit"
        title.font = .preferredFont(forTextStyle: .headline)
        title.textColor = .systemTeal
        stack.addArrangedSubview(title)
        readout.text = "0"
        readout.accessibilityIdentifier = "display"
        readout.font = .monospacedDigitSystemFont(ofSize: 34, weight: .medium)
        readout.adjustsFontSizeToFitWidth = true
        readout.textAlignment = .right
        stack.addArrangedSubview(readout)
        for row in rows {
            let line = UIStackView()
            line.spacing = 10
            line.distribution = .fillEqually
            for key in row.map(String.init) {
                let button = UIButton(type: .system)
                button.setTitle(key, for: .normal)
                button.titleLabel?.font = .boldSystemFont(ofSize: 22)
                button.accessibilityIdentifier = "key" + key
                button.backgroundColor = key == "=" ? .systemTeal : .secondarySystemBackground
                button.tintColor = key == "=" ? .white : .label
                button.layer.cornerRadius = 16
                button.addTarget(self, action: #selector(tapped(_:)), for: .touchUpInside)
                line.addArrangedSubview(button)
            }
            stack.addArrangedSubview(line)
            let height = line.heightAnchor.constraint(equalToConstant: 66)
            height.priority = .defaultHigh
            height.isActive = true
            line.heightAnchor.constraint(greaterThanOrEqualToConstant: 44).isActive = true
        }
        stack.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(stack)
        let safe = view.safeAreaLayoutGuide
        NSLayoutConstraint.activate([
            stack.leadingAnchor.constraint(equalTo: safe.leadingAnchor, constant: 20),
            stack.trailingAnchor.constraint(equalTo: safe.trailingAnchor, constant: -20),
            stack.centerYAnchor.constraint(equalTo: safe.centerYAnchor),
            stack.heightAnchor.constraint(lessThanOrEqualTo: safe.heightAnchor)
        ])
    }

    @objc private func tapped(_ sender: UIButton) {
        guard let key = sender.currentTitle else { return }
        readout.text = press(readout.text ?? "0", key)
    }
}
