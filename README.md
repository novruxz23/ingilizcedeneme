# WordCard (N♥A) — Native Android (Kotlin + Jetpack Compose)

Bu proje **HTML / WebView kullanmadan**, doğrudan saf **Kotlin + Jetpack Compose** ile yazılmış gerçek bir Android uygulamasıdır (60/120fps native akıcılık).

## GitHub Actions ile APK Alma

1. Yeni bir GitHub reposu açıp bu klasördeki **tüm dosyaları** (`.github/workflows/android-build.yml` dahil) yükleyin.
2. **Actions** sekmesinde `Build Native Android APK` otomatik başlar (başlamazsa **Run workflow** deyin).
3. Derleme bittiğinde **Artifacts** kısmından **`WordCard-Native-APK`** zip'ini indirip `app-debug.apk` dosyasını telefonunuza kurun.
