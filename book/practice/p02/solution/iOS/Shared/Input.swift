// JunyoungJung · 2026-12-17
import Foundation

let rows = ["789÷", "456×", "123−", "C0=+"]
let zeroError = "0으로 나눌 수 없어요"

func press(_ display: String, _ key: String) -> String {
    if key == "C" { return "0" }
    if display == zeroError { return display }
    let digit = key.count == 1 && "0123456789".contains(key)
    if display.hasPrefix("= ") { return digit ? key : display }
    let parts = display.components(separatedBy: " ")
    if key == "=", parts.count == 3, let a = Int64(parts[0]), let b = Int64(parts[2]) {
        let value: Int64
        switch parts[1] {
        case "+": value = a + b
        case "−": value = a - b
        case "×": value = a * b
        case "÷":
            guard b != 0 else { return zeroError }
            value = a / b
        default: return display
        }
        return "= \(value)"
    }
    if ["+", "−", "×", "÷"].contains(key) {
        return parts.count == 1 ? display + " " + key : display
    }
    guard digit else { return display }
    if parts.count == 2 { return display + " " + key }
    guard let last = parts.last, last.count < 9 else { return display }
    return last == "0" ? String(display.dropLast()) + key : display + key
}
