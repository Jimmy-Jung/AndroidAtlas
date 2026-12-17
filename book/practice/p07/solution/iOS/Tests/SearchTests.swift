// JunyoungJung · 2026-12-17
import XCTest

final class SearchTests: XCTestCase {
    @MainActor func testLateEdition() {
        let app = XCUIApplication()
        app.launchArguments = ["-AppleLanguages", "(ko)", "-AppleLocale", "ko_KR"]
        app.launch()
        let search = app.buttons["search"]
        XCTAssertTrue(search.waitForExistence(timeout: 5))
        search.tap()
        Thread.sleep(forTimeInterval: 0.8)
        search.tap()
        XCTAssertTrue(app.staticTexts["응답 #2 표시"].waitForExistence(timeout: 3))
        XCTAssertTrue(app.staticTexts["응답 #1 제외"].waitForExistence(timeout: 4))
        XCTAssertTrue(app.staticTexts["코틀린 산책 · 개정판"].exists)
        XCTAssertFalse(app.staticTexts["코틀린 산책 · 초판"].exists)
        let shot = XCTAttachment(screenshot: app.screenshot())
        shot.name = "revised"
        shot.lifetime = .keepAlways
        add(shot)
    }

    @MainActor func testCancelRetryAndLateA() {
        let app = XCUIApplication()
        app.launchArguments = ["-AppleLanguages", "(ko)", "-AppleLocale", "ko_KR"]
        app.launch()
        let search = app.buttons["search"]
        app.buttons["A"].tap()
        search.tap()
        app.buttons["취소"].tap()
        XCTAssertTrue(app.staticTexts["취소 #1"].exists)
        app.buttons["B"].tap()
        app.buttons["A 재시도"].tap()
        XCTAssertTrue(app.staticTexts["Android 첫걸음"].waitForExistence(timeout: 6))
        XCTAssertTrue(app.staticTexts["요청 #2 A"].exists)
        app.buttons["A"].tap()
        search.tap()
        app.buttons["B"].tap()
        search.tap()
        XCTAssertTrue(app.staticTexts["응답 #3 제외"].waitForExistence(timeout: 5))
        XCTAssertTrue(app.staticTexts["반응형 UI"].exists)
        XCTAssertTrue(app.staticTexts["응답 #4 표시"].exists)
    }
}
