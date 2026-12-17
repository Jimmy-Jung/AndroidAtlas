// JunyoungJung · 2026-12-17
import SwiftUI

struct Item: Identifiable, Codable, Equatable {
    let id: Int
    let title: String
    var done = false
}

@main
struct TaskPairApp: App {
    var body: some Scene {
        WindowGroup { BoardView() }
    }
}

struct BoardView: View {
    @AppStorage("items") private var data = Data()
    @SceneStorage("draft") private var draft = ""
    @State private var pending = false
    @State private var reject = false
    @State private var error = false

    private var items: [Item] {
        (try? JSONDecoder().decode([Item].self, from: data)) ?? []
    }

    private func save(_ rows: [Item]) {
        do { data = try JSONEncoder().encode(rows) }
        catch { self.error = true }
    }

    private func check(_ id: Int) {
        if reject {
            reject = false
            return
        }
        var rows = items
        guard let index = rows.firstIndex(where: { $0.id == id }) else { return }
        rows[index].done.toggle()
        save(rows)
    }

    var body: some View {
        let rows = items
        let visible = pending ? rows.filter { !$0.done } : rows
        let title = draft.trimmingCharacters(in: .whitespacesAndNewlines)
        NavigationStack {
            List {
                Section {
                    HStack {
                        TextField("할 일 입력", text: $draft)
                        Button("추가") {
                            save(rows + [Item(id: (rows.last?.id ?? 0) + 1, title: title)])
                            draft = ""
                        }
                        .disabled(title.isEmpty)
                        .buttonStyle(.borderedProminent).accessibilityIdentifier("add")
                    }
                    HStack {
                        Button("물 주기") { draft = "물 주기" }.accessibilityIdentifier("water")
                        Button("책 읽기") { draft = "책 읽기" }
                    }.buttonStyle(.bordered)
                    Picker("목록", selection: $pending) {
                        Text("전체").tag(false)
                        Text("미완료").tag(true)
                    }.pickerStyle(.segmented)
                    Toggle("한 번 거절", isOn: $reject).accessibilityIdentifier("reject")
                }
                Section {
                    if visible.isEmpty { Text("표시할 항목이 없어요") }
                    ForEach(visible) { item in
                        HStack(spacing: 14) {
                            Button { check(item.id) } label: {
                                Image(systemName: item.done ? "checkmark.circle.fill" : "circle")
                                    .font(.title2).frame(width: 44, height: 44)
                            }
                            .accessibilityLabel("#\(item.id) 완료")
                            .accessibilityValue(item.done ? "완료" : "미완료")
                            .accessibilityIdentifier("check\(item.id)")
                            .buttonStyle(.borderless)
                            NavigationLink(value: item.id) {
                                VStack(alignment: .leading, spacing: 5) {
                                    Text(item.title).bold()
                                    Text("#\(item.id)  ·  \(item.done ? "완료" : "미완료")")
                                        .foregroundStyle(.secondary)
                                }
                            }.accessibilityIdentifier("open\(item.id)")
                        }
                    }
                } header: {
                    Text("남은 일 \(rows.filter { !$0.done }.count)개")
                        .font(.headline).foregroundStyle(.blue).accessibilityIdentifier("left")
                }
            }
            .navigationTitle("오늘 할 일")
            .navigationDestination(for: Int.self) { id in
                if let item = items.first(where: { $0.id == id }) {
                    VStack(spacing: 16) {
                        Text(item.title).font(.title)
                        Text(item.done ? "완료" : "미완료")
                    }.navigationTitle("할 일 상세  #\(id)")
                }
            }
            .alert("저장할 수 없습니다", isPresented: $error) { Button("확인") {} }
        }
    }
}
