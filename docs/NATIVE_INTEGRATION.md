# Native runtime entegrasyonu (TODO listesi)

Bu repo **native kod icermez**. `LauncherEngine` arayuzu ve `NativeBridge` (JNI imzalari) hazirdir;
asagidaki parcalar sizin tarafinizdan eklenmelidir. Kutuphane yoksa uygulama `DemoEngine` ile
sadece arayuz/akis modunda calisir (oyun baslatmaz).

## 1. En kisa yol: PojavLauncher'dan yararlanmak

PojavLauncher acik kaynaktir (LGPL-3.0). Native katmani sifirdan yazmak yerine:

- `PojavLauncherTeam/PojavLauncher` reposunu inceleyin: JNI koprusu, GLFW shim'i, renderer
  (GL4ES/Zink/...) ve LWJGL3 Android fork'u orada hazirdir.
- Kodunu kullanirsaniz **LGPL-3.0 sartlarina** uyun: lisans metni, atif ve (degistirdiyseniz)
  degisen kutuphane kodunun acik tutulmasi.
- Alternatif: bu iskeleti birakip dogrudan Pojav'i fork'layip UI/tema/FPS ayarlarini oraya
  eklemek (daha az is, ayni sonuc).

## 2. `libnova_bridge.so` (C/C++) — yazilacaklar

`NativeBridge.kt` icindeki `external` fonksiyonlarin karsiliklari:

| JNI fonksiyonu | Yapacagi is |
|---|---|
| `nativeSetupEnvironment` | `JAVA_HOME`, `LD_LIBRARY_PATH`, `HOME=gameDir`, renderer `.so` yolunu ayarlar |
| `nativeAttachSurface` | `ANativeWindow_fromSurface` -> EGL display/context; GLFW shim'inin "penceresi" |
| `nativeLaunchJvm` | `dlopen(libjli.so)` -> `JLI_Launch(argc, argv, ...)`; stdout/stderr -> `logs/nova_stdout.log` |
| `nativeSendTouch` | Dokunmayi GLFW imlec/tus/mouse-button olaylarina cevirir |
| `nativeStop` | JVM'e temiz kapanis sinyali (olmazsa `:game` sureci olur) |

Ek olarak:
- **LWJGL3 Android backend:** `org.lwjgl.glfw` cagrilarini bridge'e yonlendiren fork (Pojav'in `lwjgl3-android` benzeri).
- **Renderer .so dosyalari:** `RendererType.libName` ile eslesen kutuphaneleri `jniLibs/arm64-v8a/` icine koyun.
- **CMake/NDK:** `launcher/build.gradle.kts` icine `externalNativeBuild { cmake { path = file("src/main/cpp/CMakeLists.txt") } }` ekleyin.

## 3. Java runtime paketleri

`RuntimeManager` su dizini bekler: `<filesDir>/runtimes/jre8|jre17|jre21/` (icinde `release` dosyasi).
- arm64 Android icin derlenmis OpenJDK 8/17/21 gerekir (masaustu JDK calismaz).
- Ilk acilista indirip acmak icin `RuntimeManager.install()` doldurulmalidir (TODO). Paketleri kendi
  barindirdiginiz adresten sunun; boyutlari buyuktur (her biri onlarca MB).

## 4. Surum/kutuphane/asset indirme (`ManifestVersionResolver`)

1. `https://piston-meta.mojang.com/mc/game/version_manifest_v2.json` -> surum JSON'u
2. `libraries[]`: `rules` filtrele, `downloads.artifact` indir + SHA1 dogrula; Android icin `natives` degil,
   LWJGL'in Android fork'unu kullan.
3. `assetIndex` + `https://resources.download.minecraft.net/<ab>/<hash>`
4. Fabric: `https://meta.fabricmc.net/v2/versions/loader/<mc>/<loader>/profile/json` birlestir.
5. `resolve()` -> `ResolvedVersion(mainClass, classpath, gameArgs, assetsIndex)`.

## 5. Hesap

- Cevrimdisi hesap hazir. Microsoft girisi icin `MicrosoftAuthProvider` (device-code OAuth -> Xbox -> XSTS ->
  Minecraft services) yazilmali; token'lar `EncryptedSharedPreferences`/Keystore'da saklanmali.
- Oyunu satin almamis hesaplarla resmi sunuculara baglanilamaz; Minecraft'in EULA ve marka kurallarina uyun.
  Oyun dosyalarini kendiniz dagitmayin; launcher dosyalari Mojang'dan indirmeli.

## 6. Client modunu otomatik kurmak

Profil `FABRIC` ise `<gameDir>/mods/` icine `nova-client-*.jar` kopyalanmali (Fabric API ile birlikte).
Surum eslesmesi icin README'deki tabloya bakin. Performans icin istege bagli: Sodium, Lithium, Entity Culling.
