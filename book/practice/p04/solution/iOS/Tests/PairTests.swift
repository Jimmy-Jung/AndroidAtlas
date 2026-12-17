// JunyoungJung · 2026-12-17
import XCTest

final class PairTests: XCTestCase {
    @MainActor func testPair() {
        let app = XCUIApplication()
        func capture(_ name: String) {
            let shot = XCTAttachment(screenshot: app.screenshot())
            shot.name = name
            shot.lifetime = .keepAlways
            add(shot)
        }
        func expect(_ left: Int, _ status: String) {
            XCTAssertEqual(app.staticTexts["left"].label, "남은 일 \(left)개")
            XCTAssertEqual(app.buttons["check1"].value as? String, status)
            XCTAssertEqual(app.buttons["check2"].value as? String, "미완료")
        }
        app.launchArguments = ["-AppleLanguages", "(ko)", "-AppleLocale", "ko_KR"]
        app.launch()
        if !app.buttons["check1"].exists {
            for _ in 1...2 {
                app.buttons["water"].tap()
                app.buttons["add"].tap()
            }
        }
        if app.buttons["check1"].value as? String == "완료" { app.buttons["check1"].tap() }
        expect(2, "미완료")
        app.switches["reject"].firstMatch.coordinate(withNormalizedOffset: CGVector(dx: 0.91, dy: 0.5)).tap()
        app.buttons["check1"].tap()
        expect(2, "미완료")
        capture("rejected")
        app.buttons["check1"].tap()
        expect(1, "완료")
        capture("accepted")
        app.segmentedControls.buttons["미완료"].tap()
        XCTAssertFalse(app.buttons["check1"].exists)
        XCTAssertTrue(app.buttons["check2"].exists)
        capture("filtered")
        app.buttons["open2"].tap()
        XCTAssertTrue(app.navigationBars["할 일 상세  #2"].waitForExistence(timeout: 3))
        app.navigationBars.buttons.firstMatch.tap()
        XCTAssertFalse(app.buttons["check1"].exists)
        XCTAssertTrue(app.buttons["check2"].exists)
        app.terminate()
        app.launch()
        XCTAssertTrue(app.buttons["check1"].waitForExistence(timeout: 5))
        expect(1, "완료")
    }
}
