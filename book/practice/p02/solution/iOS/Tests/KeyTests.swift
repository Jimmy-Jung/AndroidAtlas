// JunyoungJung · 2026-12-17
import XCTest

final class KeyTests: XCTestCase {
    @MainActor func testReplay() {
        let app = XCUIApplication()
        app.launch()
        let readout = app.staticTexts["display"]
        for (keys, value) in [("12+3=", "= 15"), ("C", "0"), ("8÷0=", "0으로 나눌 수 없어요"),
                              ("C", "0"), ("11", "11"), ("C12+", "12 +"), ("3=", "= 15")] {
            for key in keys {
                app.buttons["key" + String(key)].tap()
            }
            XCTAssertEqual(readout.label, value)
            if keys == "12+3=" {
                let shot = XCTAttachment(screenshot: app.screenshot())
                shot.name = "sum"
                shot.lifetime = .keepAlways
                add(shot)
            }
        }
    }
}
