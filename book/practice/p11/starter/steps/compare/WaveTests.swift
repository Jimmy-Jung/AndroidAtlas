// JunyoungJung · 2026-12-17
import XCTest

final class WaveTests: XCTestCase {
    @MainActor func testComparison() {
        let app = XCUIApplication()
        app.launch()
        continueAfterFailure = false
        func expect(_ text: String) {
            let row = app.staticTexts.matching(NSPredicate(format: "label CONTAINS %@", text)).firstMatch
            XCTAssertTrue(row.waitForExistence(timeout: 5), text)
        }
        expect("A · 0초 · 파도")
        sleep(2)
        app.buttons["재생"].tap()
        expect("재생 확인")
        sleep(2)
        app.buttons["일시정지"].tap()
        expect("정지 확인")
        sleep(2)
        app.buttons["30초 이동"].tap()
        expect("탐색 확인")
        expect("A · 30초 · 파도")
        expect("30000 ms · 정지")
        let shot = XCTAttachment(screenshot: app.screenshot())
        shot.lifetime = .keepAlways
        add(shot)
        sleep(3)
    }
}
