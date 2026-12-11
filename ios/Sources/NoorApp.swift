import SwiftUI

@main
struct NoorApp: App {
    var body: some Scene {
        WindowGroup {
            MainTabView()
                .environment(\.layoutDirection, .rightToLeft)
                .preferredColorScheme(nil)
        }
    }
}

struct MainTabView: View {
    var body: some View {
        TabView {
            HomeView()
                .tabItem { Label("الرئيسية", systemImage: "house.fill") }
            QuranView()
                .tabItem { Label("القرآن", systemImage: "book.closed.fill") }
            AdhkarView()
                .tabItem { Label("الأذكار", systemImage: "sun.max.fill") }
            TasbihView()
                .tabItem { Label("التسبيح", systemImage: "circle.grid.3x3.fill") }
            PrayerView()
                .tabItem { Label("الصلاة", systemImage: "clock.fill") }
        }
        .tint(Color(red: 0.04, green: 0.40, blue: 0.31))
    }
}

struct HomeView: View {
    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 18) {
                    VStack(spacing: 8) {
                        Image(systemName: "moon.stars.fill").font(.system(size: 42))
                            .foregroundStyle(Color(red: 0.88, green: 0.72, blue: 0.40))
                        Text("نور لا ينقطع").font(.largeTitle.bold())
                        Text("صدقة جارية ونور يرافق يومك").font(.headline)
                    }
                    .frame(maxWidth: .infinity).padding(28)
                    .background(LinearGradient(colors: [Color(red: 0.02, green: 0.20, blue: 0.17), Color(red: 0.04, green: 0.40, blue: 0.31)], startPoint: .topLeading, endPoint: .bottomTrailing))
                    .foregroundStyle(.white).clipShape(RoundedRectangle(cornerRadius: 24))
                    NavigationLink { QuranView() } label: { HomeRow(icon: "book.closed.fill", title: "القرآن الكريم", detail: "قراءة سور القرآن الكريم") }
                    NavigationLink { AdhkarView() } label: { HomeRow(icon: "sun.max.fill", title: "الأذكار", detail: "أذكار الصباح والمساء") }
                    NavigationLink { TasbihView() } label: { HomeRow(icon: "circle.grid.3x3.fill", title: "المسبحة الإلكترونية", detail: "احسب تسبيحاتك") }
                    NavigationLink { PrayerView() } label: { HomeRow(icon: "clock.fill", title: "مواقيت الصلاة", detail: "مواقيت الصلاة اليومية") }
                }.padding()
            }
            .navigationTitle("نور لا ينقطع")
        }
    }
}

struct HomeRow: View {
    let icon: String
    let title: String
    let detail: String
    var body: some View {
        HStack(spacing: 14) {
            Image(systemName: icon).font(.title2).foregroundStyle(.white)
                .frame(width: 48, height: 48).background(Color(red: 0.04, green: 0.40, blue: 0.31)).clipShape(RoundedRectangle(cornerRadius: 14))
            VStack(alignment: .leading, spacing: 4) {
                Text(title).font(.headline).foregroundStyle(.primary)
                Text(detail).font(.caption).foregroundStyle(.secondary)
            }
            Spacer()
            Image(systemName: "chevron.left").foregroundStyle(.secondary)
        }
        .padding().background(.background).clipShape(RoundedRectangle(cornerRadius: 16))
        .overlay(RoundedRectangle(cornerRadius: 16).stroke(.quaternary))
    }
}

struct AdhkarView: View {
    private let items = [
        ("أذكار الصباح", "أصبحنا وأصبح الملك لله، والحمد لله، لا إله إلا الله وحده لا شريك له."),
        ("أذكار المساء", "أمسينا وأمسى الملك لله، والحمد لله، لا إله إلا الله وحده لا شريك له."),
        ("التسبيح", "سبحان الله وبحمده، سبحان الله العظيم."),
        ("الاستغفار", "أستغفر الله العظيم وأتوب إليه.")
    ]
    var body: some View {
        NavigationStack {
            List(items, id: \.0) { item in
                VStack(alignment: .leading, spacing: 10) {
                    Text(item.0).font(.headline)
                    Text(item.1).font(.title3).lineSpacing(8)
                }.padding(.vertical, 8)
            }.navigationTitle("الأذكار")
        }
    }
}

struct TasbihView: View {
    @AppStorage("noor_tasbih_count") private var count = 0
    var body: some View {
        NavigationStack {
            VStack(spacing: 28) {
                Text("مجموع التسبيحات").font(.headline).foregroundStyle(.secondary)
                Text("\(count)").font(.system(size: 64, weight: .bold, design: .rounded)).contentTransition(.numericText())
                Button { count += 1 } label: {
                    Text("سبّح").font(.largeTitle.bold()).foregroundStyle(.white)
                        .frame(width: 190, height: 190).background(Color(red: 0.04, green: 0.40, blue: 0.31)).clipShape(Circle())
                }
                Button("إعادة التصفير") { count = 0 }.foregroundStyle(.red)
            }.frame(maxWidth: .infinity, maxHeight: .infinity).navigationTitle("المسبحة")
        }
    }
}

struct PrayerView: View {
    private let prayers = [("الفجر", "04:30"), ("الشروق", "05:50"), ("الظهر", "11:45"), ("العصر", "15:10"), ("المغرب", "17:40"), ("العشاء", "19:00")]
    var body: some View {
        NavigationStack {
            List(prayers, id: \.0) { prayer in
                HStack { Text(prayer.0).font(.headline); Spacer(); Text(prayer.1).monospacedDigit().foregroundStyle(.secondary) }
                    .padding(.vertical, 8)
            }
            .navigationTitle("مواقيت الصلاة")
            .safeAreaInset(edge: .bottom) {
                Text("المواقيت المعروضة تجريبية — سيتم ربطها بموقعك وطريقة الحساب في المرحلة التالية.")
                    .font(.caption).foregroundStyle(.secondary).padding()
            }
        }
    }
}

struct QuranView: View {
    @State private var surahs: [Surah] = []
    @State private var errorMessage: String?
    var body: some View {
        NavigationStack {
            Group {
                if let errorMessage {
                    VStack(spacing: 12) {
                        Image(systemName: "book").font(.largeTitle).foregroundStyle(.secondary)
                        Text("تعذر تحميل القرآن").font(.headline)
                        Text(errorMessage).font(.subheadline).foregroundStyle(.secondary)
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                } else if surahs.isEmpty {
                    ProgressView("جارٍ تحميل القرآن الكريم...")
                } else {
                    List(surahs) { surah in
                        NavigationLink {
                            SurahView(surah: surah)
                        } label: {
                            HStack {
                                VStack(alignment: .leading, spacing: 4) {
                                    Text(surah.name).font(.headline)
                                    Text("\(surah.ayahs.count) آية • \(surah.revelationType == "Meccan" ? "مكية" : "مدنية")").font(.caption).foregroundStyle(.secondary)
                                }
                                Spacer()
                                Text("\(surah.number)").foregroundStyle(.secondary)
                            }.padding(.vertical, 4)
                        }
                    }
                }
            }
            .navigationTitle("القرآن الكريم")
            .task { loadQuran() }
        }
    }

    private func loadQuran() {
        guard let url = Bundle.main.url(forResource: "quran_uthmani", withExtension: "json") else {
            errorMessage = "ملف القرآن غير موجود داخل التطبيق."
            return
        }
        do {
            surahs = try JSONDecoder().decode([Surah].self, from: Data(contentsOf: url))
        } catch {
            errorMessage = "حدث خطأ أثناء قراءة بيانات القرآن."
        }
    }
}

struct Surah: Decodable, Identifiable {
    let number: Int
    let name: String
    let englishName: String
    let revelationType: String
    let ayahs: [Ayah]
    var id: Int { number }
    enum CodingKeys: String, CodingKey {
        case number = "n", name, englishName = "en", revelationType = "type", ayahs
    }
}

struct Ayah: Decodable, Identifiable {
    let numberInSurah: Int
    let text: String
    let juz: Int
    let page: Int
    var id: Int { numberInSurah }
    enum CodingKeys: String, CodingKey {
        case numberInSurah = "n", text = "t", juz = "j", page = "p"
    }
}

struct SurahView: View {
    let surah: Surah
    var body: some View {
        ScrollView {
            VStack(spacing: 18) {
                Text(surah.name).font(.title.bold()).padding(.top)
                ForEach(surah.ayahs) { ayah in
                    HStack(alignment: .top, spacing: 12) {
                        Text(ayah.text).font(.system(size: 25)).lineSpacing(13).frame(maxWidth: .infinity, alignment: .trailing)
                        Text("\(ayah.numberInSurah)").font(.caption).foregroundStyle(.secondary)
                    }
                    Divider()
                }
            }.padding()
        }.navigationTitle(surah.name).navigationBarTitleDisplayMode(.inline)
    }
}
