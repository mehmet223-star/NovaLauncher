# Nova Launcher + Nova Client

Android icin Minecraft Java Edition **launcher** (Kotlin + Jetpack Compose) ve oyun ici **client modu** (Fabric, Java).
Iki ayri Gradle build'i, katmanli mimari. Koyu tema, Pojav/ICE benzeri sade arayuz.

> **Durum:** Mimari + calisan arayuz iskeleti. Native JVM/renderer koprusu ve surum indirme **TODO**
> (bkz. `docs/NATIVE_INTEGRATION.md`). Kod bu ortamda derlenmedi; ilk derlemede kucuk API/mapping duzeltmeleri gerekebilir.

## Klasor agaci

```
NovaLauncher/
├─ settings.gradle.kts / build.gradle.kts      # launcher build'i (AGP 8.2, Kotlin 1.9.22)
├─ .github/workflows/build.yml                 # APK + mod jar'i GitHub Actions'ta derler
├─ docs/NATIVE_INTEGRATION.md                  # native/JNI/runtime TODO'lari
├─ launcher/                                   # ANDROID UYGULAMASI
│  └─ src/main/kotlin/dev/nova/launcher/
│     ├─ App.kt, MainActivity.kt               # AppContainer (elle DI), giris
│     ├─ core/
│     │  ├─ engine/   LauncherEngine (arayuz), PojavStyleEngine, DemoEngine,
│     │  │            NativeBridge (JNI), JvmArgsBuilder, LaunchConfig, EngineState, RendererType
│     │  ├─ launch/   LaunchValidator -> LaunchUseCase, DeviceInfo
│     │  ├─ profile/  Profile, ProfileRepository
│     │  ├─ account/  Account, AccountRepository (+ MicrosoftAuthProvider TODO)
│     │  ├─ runtime/  JavaRuntime, RuntimeManager (surum -> Java 8/17/21)
│     │  ├─ version/  VersionResolver (+ ManifestVersionResolver TODO)
│     │  ├─ log/      LogBus, LogFileTailer (":game" surec loglarini UI'a tasir)
│     │  └─ storage/  JsonStore (atomik JSON)
│     ├─ game/        GameActivity (":game" surecinde Surface + JVM thread'i)
│     └─ ui/          theme, nav, home (profil/RAM/Java/Oyna), accounts, console
└─ client/                                     # FABRIC MODU (ayri build, Loom)
   └─ src/main/java/dev/nova/client/
      ├─ NovaClient.java                       # giris: modul kaydi, tuslar, /nova, tick, HUD
      ├─ module/   Module, HudModule, ModuleManager, Category
      │  ├─ hud/       Fps, Coords, Cps, Armor, Effect, Keystrokes
      │  └─ utility/   Zoom, Fullbright, Performance
      ├─ setting/  Setting<T> (bool / number / color)
      ├─ config/   ConfigManager (JSON profilleri)
      ├─ hud/      HudRenderer (konum + olcek + cizim)
      ├─ gui/      ClickGuiScreen, HudEditorScreen (surukle-birak)
      ├─ util/     CpsTracker
      └─ mixin/    MouseMixin (CPS), GameRendererMixin (zoom FOV), SimpleOptionAccessor (fullbright)
```

## Akis: "OYNA" tusu

`HomeViewModel.play()` -> `LaunchUseCase` -> `LaunchValidator` (profil, hesap, surum bicimi, RAM siniri, Java runtime)
-> `LauncherEngine.prepare()` (surum/renderer/native kontrolu) -> `launch()` (GameActivity `:game` surecinde)
-> oyun loglari `LogFileTailer` ile konsol paneline akar. Durdur = `:game` surecini sonlandirir.

Yeni bir native yigin (ornegin baska bir Pojav fork'u) icin sadece `LauncherEngine`'i uygulayip `AppContainer`'da degistirin.

## Client ozellikleri

- **HUD:** FPS, koordinat (+yon), CPS (sol|sag), zirh/el esyasi (dayaniklilik cubuklu), efektler (sure), keystrokes.
  Konum ekran orani olarak saklanir; **HUD duzenle** ekraninda surukle-birak + `+/-` olcek.
- **Utility:** Zoom (varsayilan *toggle* modu, mobil dostu), Fullbright, FPS optimizasyonu (render/simulasyon/entity mesafesi,
  parcacik, grafik modu; kapaninca eski degerler geri yuklenir).
- **ClickGUI:** `Sag Shift` veya sohbetten `/nova`. Her modulde ac/kapa, slider, renk paleti.
- **Profil:** ClickGUI altindan kaydet/yukle -> `.minecraft/config/nova/profiles/<ad>.json`.

Yeni modul eklemek: `Module`/`HudModule`'den turet, ayarlari `add(Setting...)` ile tanimla, `NovaClient`'ta `register` et.

## Kurulum

**Launcher (APK)**
1. Android Studio (Hedgehog+) ile ac **veya** GitHub'a it -> *Actions* -> `nova-launcher-debug-apk`.
2. Yerelde: `gradle wrapper && ./gradlew :launcher:assembleDebug` (Java 17).
3. Native kutuphane yoksa uygulama `DemoEngine` ile acilir (UI testi). Gercek oyun icin `docs/NATIVE_INTEGRATION.md`.

**Client modu (jar)**
1. `cd client && gradle wrapper && ./gradlew build` -> `client/build/libs/nova-client-*.jar`
2. Jar'i `<gameDir>/mods/` icine, yanina Fabric API'yi koy; profili `FABRIC` yap.

## Surum eslestirme

| Minecraft | Java | Yarn / Loader / Fabric API (client/build.gradle) | Not |
|---|---|---|---|
| **1.20.4** (varsayilan) | 17 | `1.20.4+build.3` / `0.15.6` / `0.96.4+1.20.4` | Bu kodun hedefi |
| 1.20.5 - 1.21.x | 21 | ilgili yarn/API surumu | `GameOptions`, `StatusEffect`, `Screen.render` vb. degisti |
| 1.17 - 1.20.3 | 17 | ilgili yarn/API | `mouseScrolled` imzasi 1.20.2 oncesi 3 parametreli |
| <= 1.16.5 | 8 | — | Fabric mod katmani bu kodla uyumsuz |

Surum degistirirken `client/build.gradle` ust kismindaki 4 degiskeni ve `fabric.mod.json` icindeki `minecraft` aralığini birlikte guncelleyin.
`RuntimeManager.requiredMajor()` Java surumunu otomatik secer.

## Yapilacaklar (sirayla)

1. `libnova_bridge.so` + renderer + LWJGL Android fork'u (veya Pojav'dan alin) — `docs/NATIVE_INTEGRATION.md`
2. `ManifestVersionResolver` (indirme, SHA1, classpath) ve `RuntimeManager.install`
3. Microsoft giris (`MicrosoftAuthProvider`) + guvenli token deposu
4. Profil olusturma/duzenleme ekrani, surum listesi, mod yukleyici (client jar'ini `mods/`a kopyalama)
5. GameActivity: tam ekran, ekran ustu kontrol butonlari (Zoom/ClickGUI tuslari), dokunma -> fare/klavye
6. Surum/kutuphane indirmede ilerleme gostergesi (`EngineState.Preparing.progress`)

## Lisans / hukuki

- Pojav kodu kullanirsaniz **LGPL-3.0**'a uyun (atif + acik kaynak).
- Minecraft dosyalarini dagitmayin; Mojang sunucularindan indirin. Resmi sunucular icin gecerli bir Microsoft hesabi gerekir.
- Fullbright/Zoom gibi ozellikler bazi sunucularda yasaktir; kullanim sorumlulugu oyuncudadir.
