// JunyoungJung · 2026-12-17
import XCTest

final class DrawingTests: XCTestCase {
    @MainActor func testPhoto() {
        let app = XCUIApplication()
        app.launch()
        XCTAssertTrue(app.images["boat"].waitForExistence(timeout: 4))
    }
}
