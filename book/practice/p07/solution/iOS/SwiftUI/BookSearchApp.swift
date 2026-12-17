// JunyoungJung · 2026-12-17
import SwiftUI

private struct Page: Decodable {
    struct Book: Decodable { let title: String }
    let books: [Book]
}

@MainActor @Observable
final class SearchModel {
    enum Phase {
        case idle, waiting, found([String]), cancelled, failed(String)
    }

    private(set) var id = 0
    private(set) var query = ""
    private(set) var phase = Phase.idle
    private(set) var events: [String] = []
    private var pending: [Int: Task<Void, Never>] = [:]

    private func record(_ event: String) {
        events = Array((events + [event]).suffix(6))
    }

    func submit(_ word: String) {
        id += 1
        let number = id
        query = word
        phase = .waiting
        record("요청 #\(number) \(word)")
        let url = URL(string: "http://127.0.0.1:18075/books")!.appending(queryItems: [
            URLQueryItem(name: "q", value: word),
            URLQueryItem(name: "id", value: String(number))
        ])
        pending[number] = Task { [weak self] in
            do {
                let (data, response) = try await URLSession.shared.data(from: url)
                guard let http = response as? HTTPURLResponse else { throw URLError(.badServerResponse) }
                guard (200..<300).contains(http.statusCode) else {
                    self?.finish(number, .failed("서버 오류 · HTTP \(http.statusCode)"))
                    return
                }
                let page = try JSONDecoder().decode(Page.self, from: data)
                self?.finish(number, .found(page.books.map(\.title)))
            } catch is DecodingError {
                self?.finish(number, .failed("응답 형식을 확인하세요."))
            } catch {
                guard !Task.isCancelled else { return }
                self?.finish(number, .failed("통신 실패 · 서버 연결을 확인하세요."), event: "통신 실패")
            }
        }
    }

    private func finish(_ number: Int, _ result: Phase, event: String = "응답") {
        pending[number] = nil
        guard id == number, case .waiting = phase else {
            record("\(event) #\(number) 제외")
            return
        }
        phase = result
        record("\(event) #\(number) 표시")
    }

    func cancel() {
        guard case .waiting = phase else { return }
        phase = .cancelled
        record("취소 #\(id)")
        pending.removeValue(forKey: id)?.cancel()
    }

    func retry() {
        switch phase {
        case .failed, .cancelled: submit(query)
        default: break
        }
    }
}

struct SearchView: View {
    @State private var model = SearchModel()
    @State private var input = "Kotlin"
    @FocusState private var editing: Bool

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Text("도서 검색").font(.largeTitle.bold())
                HStack {
                    TextField("검색어", text: $input)
                        .textFieldStyle(.roundedBorder)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                        .focused($editing)
                    let word = input.trimmingCharacters(in: .whitespacesAndNewlines)
                    Button("검색") {
                        editing = false
                        model.submit(word)
                    }.buttonStyle(.borderedProminent).disabled(word.isEmpty)
                        .accessibilityIdentifier("search")
                }
                ScrollView(.horizontal) {
                    HStack {
                        ForEach(["Kotlin", "empty", "drop", "error", "A", "B"], id: \.self) { word in
                            Button(word) { input = word }.buttonStyle(.bordered).controlSize(.small)
                        }
                    }
                }
                Divider()
                if model.id > 0 {
                    Text("요청 #\(model.id) · \(model.query)").foregroundStyle(.teal)
                }
                switch model.phase {
                case .idle: Text("검색어를 골라 보세요.")
                case .waiting:
                    Text("서버 응답을 기다리는 중…")
                    Button("취소") { model.cancel() }.buttonStyle(.bordered)
                case .found(let books):
                    if books.isEmpty {
                        Text("검색 결과가 없습니다. 다른 검색어를 입력해 보세요.")
                    } else {
                        Text("검색 결과 \(books.count)권").font(.headline)
                        ForEach(books.indices, id: \.self) { index in
                            Text(books[index]).font(.title2)
                            Divider()
                        }
                    }
                case .cancelled:
                    Text("사용자가 검색을 취소했습니다.")
                    retryButton
                case .failed(let message):
                    Text(message)
                    retryButton
                }
                if !model.events.isEmpty {
                    Text("최근 기록").font(.headline)
                    ForEach(model.events, id: \.self) { event in Text(event) }
                }
            }.padding(20)
        }.tint(.teal)
    }

    private var retryButton: some View {
        Button("\(model.query) 재시도") { model.retry() }.buttonStyle(.borderedProminent)
    }
}

@main
struct BookSearchApp: App {
    var body: some Scene {
        WindowGroup { SearchView() }
    }
}
