// JunyoungJung · 2026-12-17
import XCTest

final class WaveTests: XCTestCase {
    @MainActor func testStart() {
        let app = XCUIApplication()
        app.launch()
        XCTAssertTrue(app.buttons["재생"].waitForExistence(timeout: 5))
    }
}
