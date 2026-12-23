# WordCard (N♥A) — Android APK (GitHub Actions)

Bu proje, `WordCard` uygulamasını **GitHub Actions** üzerinden otomatik olarak Android `.apk` dosyasına derlemek için hazırlandı.

## Nasıl APK Alınır? (3 Adım)

1. GitHub'da yeni bir depo (repository) oluşturun ve bu klasördeki **tüm dosyaları** (`.github/workflows/android-build.yml` dahil!) depoya yükleyin.
2. GitHub'da **Actions** sekmesine girin. `Build Android APK` iş akışı otomatik olarak başlar (başlamazsa **Run workflow** butonuna basın).
3. Derleme bittiğinde (~2-4 dakika) en alttaki **Artifacts** bölümünden **`WordCard-debug-apk`** dosyasını indirin, zip'ten çıkarıp telefonunuza `app-debug.apk` olarak kurun.

> **Not:** Web arayüzünü güncellemek istediğinizde sadece `www/index.html` dosyasını değiştirip GitHub'a göndermeniz yeterli; yeni APK otomatik derlenir.
