import SwiftUI

@main
struct RubyMobileApp: App {
    var body: some Scene { WindowGroup { RubyRootView() } }
}

struct RubyRootView: View {
    @State private var tab = 0
    @State private var movement = true
    @State private var jump = true
    @State private var interaction = true
    @State private var sensitivity = 0.55
    @State private var preset = "Classic"
    @State private var renderer = "Automatic"

    private let red = Color(red: 0.94, green: 0.12, blue: 0.25)
    private let background = Color(red: 0.035, green: 0.04, blue: 0.06)
    private let panel = Color(red: 0.085, green: 0.09, blue: 0.12)

    var body: some View {
        ZStack {
            background.ignoresSafeArea()
            VStack(spacing: 0) {
                HStack(spacing: 8) {
                    Text("R").font(.system(size: 34, weight: .black, design: .rounded)).foregroundStyle(red)
                    Text("RUBY").font(.system(size: 22, weight: .black, design: .rounded)).tracking(3).foregroundStyle(.white)
                    Text("MOBILE").font(.system(size: 9, weight: .bold)).tracking(2).foregroundStyle(.gray)
                    Spacer()
                }.padding(.horizontal, 22).padding(.top, 12).padding(.bottom, 18)
                ScrollView {
                    VStack(alignment: .leading, spacing: 14) {
                        switch tab {
                        case 0:
                            hero("WELCOME TO RUBY", "Your Minecraft companion, built for mobile.")
                            panelCard("MOBILE BUILD · 0.1.0", "Native iOS foundation. Game installation and launching are not connected yet.")
                            panelCard("YOUR INSTANCES", "Instance management will appear here once the mobile game backend is integrated.")
                        case 1:
                            panelCard("MINECRAFT VERSIONS", "Version catalogue and installation are coming next. This screen does not install game files yet.")
                            panelCard("COMPATIBILITY", "Java runtime and renderer compatibility must be verified for each iPhone and iOS version.")
                        case 2:
                            panelCard("TOUCH CONTROLS", "Configure the mobile control layout.")
                            Toggle("Show movement pad", isOn: $movement)
                            Toggle("Show jump button", isOn: $jump)
                            Toggle("Show interaction buttons", isOn: $interaction)
                            panelCard("LOOK SENSITIVITY", "Touch sensitivity")
                            Slider(value: $sensitivity)
                            Picker("Preset", selection: $preset) {
                                Text("Classic").tag("Classic")
                                Text("Compact").tag("Compact")
                                Text("Custom").tag("Custom")
                            }.pickerStyle(.segmented)
                        default:
                            panelCard("RENDERER", "Renderer choices will only be enabled when verified as supported on this device.")
                            Picker("Renderer", selection: $renderer) {
                                Text("Automatic").tag("Automatic")
                                Text("MobileGlues (when available)").tag("MobileGlues (when available)")
                                Text("Zink (when available)").tag("Zink (when available)")
                            }.tint(red)
                            panelCard("JAVA RUNTIME", "Runtime detection and version-specific selection are not connected yet.")
                            panelCard("ABOUT", "RUBY Mobile 0.1.0 · iOS")
                        }
                    }.padding(.horizontal, 18).padding(.bottom, 22)
                }
                HStack {
                    tabButton("house.fill", "Home", 0)
                    tabButton("square.stack.3d.up", "Versions", 1)
                    tabButton("gamecontroller.fill", "Touch", 2)
                    tabButton("gearshape.fill", "Settings", 3)
                }.padding(.top, 10).padding(.bottom, 6).background(panel)
            }
        }.preferredColorScheme(.dark)
    }

    private func hero(_ title: String, _ subtitle: String) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("RUBY CLIENT").font(.caption2.weight(.heavy)).tracking(3).foregroundStyle(red)
            Text(title).font(.system(size: 27, weight: .black, design: .rounded)).foregroundStyle(.white)
            Text(subtitle).font(.subheadline).foregroundStyle(.gray)
        }.padding(20).frame(maxWidth: .infinity, alignment: .leading)
            .background(LinearGradient(colors: [Color(red: 0.24, green: 0.045, blue: 0.08), panel], startPoint: .topLeading, endPoint: .bottomTrailing))
            .clipShape(RoundedRectangle(cornerRadius: 16))
    }

    private func panelCard(_ title: String, _ body: String) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(title).font(.headline.weight(.bold)).foregroundStyle(.white)
            Text(body).font(.caption).foregroundStyle(.gray)
        }.padding(18).frame(maxWidth: .infinity, alignment: .leading)
            .background(panel).clipShape(RoundedRectangle(cornerRadius: 12))
    }

    private func tabButton(_ symbol: String, _ title: String, _ index: Int) -> some View {
        Button { tab = index } label: {
            VStack(spacing: 4) {
                Image(systemName: symbol)
                Text(title).font(.caption2.weight(.semibold))
            }.foregroundStyle(tab == index ? red : .gray).frame(maxWidth: .infinity)
        }.buttonStyle(.plain)
    }
}
