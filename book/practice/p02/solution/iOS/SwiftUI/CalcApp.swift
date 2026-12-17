// JunyoungJung · 2026-12-17
import SwiftUI

@main
struct CalcApp: App {
    var body: some Scene { WindowGroup { CalculatorView() } }
}

struct CalculatorView: View {
    @State private var display = "0"
    var body: some View {
        GeometryReader { area in
            ScrollView {
                VStack(spacing: 10) {
                    Text("KeyCalc   /   SwiftUI").bold().foregroundStyle(.teal)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    Text(display).font(.largeTitle.monospacedDigit())
                        .minimumScaleFactor(0.5).lineLimit(1)
                        .frame(maxWidth: .infinity, alignment: .trailing)
                        .padding(.vertical, 20).accessibilityIdentifier("display")
                    ForEach(rows, id: \.self) { row in
                        HStack(spacing: 10) {
                            ForEach(row.map(String.init), id: \.self) { key in
                                Button {
                                    display = press(display, key)
                                } label: {
                                    Text(key).font(.title2.bold())
                                        .frame(maxWidth: .infinity, minHeight: 66)
                                        .background(key == "=" ? Color.teal : Color(.secondarySystemBackground),
                                                    in: RoundedRectangle(cornerRadius: 16))
                                }
                                .foregroundStyle(key == "=" ? Color.white : Color.primary)
                                .accessibilityIdentifier("key" + key)
                            }
                        }
                    }
                }
                .padding(20).frame(minHeight: area.size.height)
            }
        }
    }
}
