// JunyoungJung · 2026-12-17
import XCTest

final class DrawingTests: XCTestCase {
    @MainActor func testCompare() throws {
        let app = XCUIApplication()
        app.launchArguments = ["-AppleLanguages", "(ko)", "-AppleLocale", "ko_KR"]
        app.launch()
        func capture(_ name: String) {
            let shot = XCTAttachment(screenshot: app.screenshot())
            shot.name = name
            shot.lifetime = .keepAlways
            add(shot)
        }
        continueAfterFailure = false
        let mark = app.buttons["기준 획"]
        XCTAssertTrue(mark.waitForExistence(timeout: 4))
        let canvas = app.otherElements["canvas"]
        let start = canvas.coordinate(withNormalizedOffset: CGVector(dx: 0.25, dy: 0.5))
        start.press(forDuration: 0.2, thenDragTo: start.withOffset(CGVector(dx: 120, dy: -50)))
        XCTAssertTrue(app.staticTexts["status"].label.hasPrefix("1획"))
        app.buttons["되돌리기"].tap()
        mark.tap()
        mark.tap()
        XCTAssertEqual(app.staticTexts["status"].label, "2획 · 원본 시작 (184, 180)")
        capture("both")
        app.buttons["되돌리기"].tap()
        XCTAssertEqual(app.staticTexts["status"].label, "1획 · 원본 시작 (184, 180)")
        capture("one")
        app.buttons["축소"].tap()
        XCTAssertTrue(app.buttons["확대"].exists)
        XCTAssertEqual(app.staticTexts["status"].label, "1획 · 원본 시작 (184, 180)")
        capture("small")
        app.buttons["되돌리기"].tap()
        XCTAssertFalse(app.buttons["되돌리기"].isEnabled)
    }
}
