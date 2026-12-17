// JunyoungJung · 2026-12-17
import UIKit

typealias Stroke = [CGPoint]
let marks: [Stroke] = [
    [CGPoint(x: 184, y: 180), CGPoint(x: 226, y: 222), CGPoint(x: 296, y: 140)],
    [CGPoint(x: 540, y: 395), CGPoint(x: 620, y: 395), CGPoint(x: 620, y: 300)],
]

struct Fit {
    let scale: CGFloat
    let left: CGFloat
    let top: CGFloat

    init(_ size: CGSize) {
        scale = min(size.width / 1080, size.height / 720)
        left = (size.width - 1080 * scale) / 2
        top = (size.height - 720 * scale) / 2
    }

    func photo(_ p: CGPoint) -> CGPoint? {
        guard scale > 0 else { return nil }
        let x = (p.x - left) / scale
        let y = (p.y - top) / scale
        guard (0...1080).contains(x), (0...720).contains(y) else { return nil }
        return CGPoint(x: x, y: y)
    }
}

final class BoatView: UIView {
    let photo = UIImage(named: "atlas-boat.png")!
    var strokes: [Stroke] = [] { didSet { setNeedsDisplay() } }
    var finish: ((Stroke) -> Void)?
    private var pending: Stroke = [] { didSet { setNeedsDisplay() } }

    override func touchesBegan(_ touches: Set<UITouch>, with event: UIEvent?) {
        guard let p = touches.first?.location(in: self),
              let point = Fit(bounds.size).photo(p) else { return }
        pending = [point]
    }

    override func touchesMoved(_ touches: Set<UITouch>, with event: UIEvent?) {
        guard !pending.isEmpty, let p = touches.first?.location(in: self),
              let point = Fit(bounds.size).photo(p) else { return }
        pending.append(point)
    }

    override func touchesEnded(_ touches: Set<UITouch>, with event: UIEvent?) {
        if pending.count > 1 { finish?(pending) }
        pending = []
    }

    override func touchesCancelled(_ touches: Set<UITouch>, with event: UIEvent?) {
        pending = []
    }

    override func draw(_ rect: CGRect) {
        guard let context = UIGraphicsGetCurrentContext() else { return }
        let fit = Fit(bounds.size)
        context.saveGState()
        context.translateBy(x: fit.left, y: fit.top)
        context.scaleBy(x: fit.scale, y: fit.scale)
        let frame = CGRect(x: 0, y: 0, width: 1080, height: 720)
        context.clip(to: frame)
        photo.draw(in: frame)
        context.setLineWidth(14)
        context.setLineJoin(.round)
        context.setLineCap(.round)
        context.setStrokeColor(red: 92/255, green: 24/255, blue: 125/255, alpha: 1)
        for line in strokes + [pending] where line.count > 1 {
            context.addLines(between: line)
            context.strokePath()
        }
        let points = strokes.flatMap { $0 }
        if let first = points.first {
            var box = CGRect(origin: first, size: .zero)
            for point in points { box = box.union(CGRect(origin: point, size: .zero)) }
            context.setStrokeColor(red: 0, green: 97/255, blue: 83/255, alpha: 1)
            context.stroke(box, width: 5)
        }
        context.restoreGState()
    }
}

final class Stage: UIView {
    let canvas = BoatView()
    var compact = false { didSet { setNeedsLayout() } }
    var measured: ((Fit) -> Void)?

    override func layoutSubviews() {
        super.layoutSubviews()
        canvas.frame = compact ? bounds.insetBy(dx: bounds.width * 0.14, dy: bounds.height * 0.14) : bounds
        measured?(Fit(canvas.bounds.size))
    }
}

final class DrawingController: UIViewController {
    private let stage = Stage()
    private var canvas: BoatView { stage.canvas }
    private let status = UILabel()
    private let metrics = UILabel()
    private let mark = UIButton(configuration: .filled())
    private let undo = UIButton(configuration: .filled())
    private let resize = UIButton(configuration: .bordered())
    private var strokes: [Stroke] = [] { didSet { refresh() } }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = UIColor(red: 1, green: 251/255, blue: 242/255, alpha: 1)
        view.tintColor = UIColor(red: 0, green: 109/255, blue: 112/255, alpha: 1)
        let title = UILabel()
        title.font = .boldSystemFont(ofSize: 27)
        title.text = "획 비교 · UIKit"
        let trace = UILabel()
        trace.text = "touchesMoved → setNeedsDisplay → draw"
        trace.font = .systemFont(ofSize: 16)
        canvas.contentMode = .redraw
        canvas.backgroundColor = UIColor(red: 230/255, green: 239/255, blue: 235/255, alpha: 1)
        canvas.accessibilityIdentifier = "canvas"
        canvas.isAccessibilityElement = true
        canvas.accessibilityLabel = "배 사진"
        status.accessibilityIdentifier = "status"
        metrics.font = .monospacedDigitSystemFont(ofSize: 15, weight: .regular)
        canvas.finish = { [weak self] line in self?.strokes.append(line) }
        stage.addSubview(canvas)
        stage.measured = { [weak self] fit in
            self?.metrics.text = String(format: "원점 (%.1f, %.1f) pt  ·  배율 %.3f", fit.left, fit.top, fit.scale)
        }
        mark.setTitle("기준 획", for: .normal)
        mark.addAction(UIAction { [weak self] _ in
            guard let self, strokes.count < marks.count else { return }
            strokes.append(marks[strokes.count])
        }, for: .touchUpInside)
        undo.setTitle("되돌리기", for: .normal)
        undo.addAction(UIAction { [weak self] _ in
            _ = self?.strokes.popLast()
        }, for: .touchUpInside)
        resize.setTitle("축소", for: .normal)
        resize.addAction(UIAction { [weak self] _ in
            guard let self else { return }
            stage.compact.toggle()
            resize.setTitle(stage.compact ? "확대" : "축소", for: .normal)
        }, for: .touchUpInside)
        let row = UIStackView(arrangedSubviews: [resize, mark, undo])
        row.distribution = .fillEqually
        row.spacing = 8
        let stack = UIStackView(arrangedSubviews: [title, trace, stage, status, metrics, row])
        stack.axis = .vertical
        stack.spacing = 16
        stack.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(stack)
        let safe = view.safeAreaLayoutGuide
        NSLayoutConstraint.activate([
            stack.topAnchor.constraint(equalTo: safe.topAnchor, constant: 16),
            stack.bottomAnchor.constraint(equalTo: safe.bottomAnchor, constant: -16),
            stack.leadingAnchor.constraint(equalTo: safe.leadingAnchor, constant: 16),
            stack.trailingAnchor.constraint(equalTo: safe.trailingAnchor, constant: -16),
            row.heightAnchor.constraint(equalToConstant: 48),
        ])
        refresh()
    }

    private func refresh() {
        canvas.strokes = strokes
        if let start = strokes.first?.first {
            status.text = String(format: "%d획 · 원본 시작 (%.0f, %.0f)", strokes.count, start.x, start.y)
        } else {
            status.text = "0획 · 사진에 선을 그려 보세요"
        }
        mark.isEnabled = strokes.count < marks.count
        undo.isEnabled = !strokes.isEmpty
    }
}
