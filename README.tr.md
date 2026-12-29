<p align="right"><a href="README.md">English</a> | Türkçe</p>

<p align="center"><img src="docs/assets/logo.svg" width="112" height="112" alt="Prosona simgesi: ses dalgasına dönüşen kiremit rengi ayracıyla ciltli bir kitap"></p>

<h1 align="center">Prosona: EPUB & TTS Reader</h1>

<p align="center">EPUB ve PDF kitaplarınızı açan ve onları 22 dilde,<br>bütünüyle telefonunuzda sesli okuyan ücretsiz bir Android okuyucu.</p>

<p align="center">
  <a href="https://github.com/order-afk/Prosona/releases/latest"><img src="docs/assets/badge-github-tr.svg" height="54" alt="APK'yı GitHub Sürümleri sayfasından indirin"></a>
  &nbsp;
  <img src="docs/assets/badge-play-status-tr.svg" height="54" alt="Google Play: kapalı test, yakında">
</p>

<p align="center">
  <a href="https://github.com/order-afk/Prosona/releases/latest"><img alt="Son sürüm" src="https://img.shields.io/github/v/release/order-afk/Prosona?style=flat&labelColor=292521&color=9D4725&label=s%C3%BCr%C3%BCm"></a>
  <a href="LICENSE"><img alt="Lisans: GPL-3.0" src="https://img.shields.io/badge/lisans-GPL--3.0-6B5B4B?style=flat&labelColor=292521"></a>
  <img alt="Android 8.0 veya üstü" src="https://img.shields.io/badge/Android-8.0%2B-6B5B4B?style=flat&labelColor=292521">
  <img alt="%100 çevrimdışı" src="https://img.shields.io/badge/%25100-%C3%A7evrimd%C4%B1%C5%9F%C4%B1-4A6636?style=flat&labelColor=292521">
  <img alt="26 arayüz dili" src="https://img.shields.io/badge/aray%C3%BCz-26_dil-6B5B4B?style=flat&labelColor=292521">
  <img alt="INTERNET izni: yok" src="https://img.shields.io/badge/INTERNET%20izni-yok-4A6636?style=flat&labelColor=292521">
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/dist/readme/tr/top-dark.webp">
    <img src="docs/screenshots/dist/readme/tr/top-light.webp" width="620" alt="İki Prosona ekranı. Şimdi: mor zeminde Ömer Seyfettin’in Seçme Hikâyeler’i, Dinle ve Oku düğmeleri. Dinle: kiremit zeminde Frankenstein ve oynatma düğmeleri">
  </picture>
</p>

## Neden Prosona?

Adı *prose* (düzyazı) ile *persona* sözcüklerinden gelir: kitabın metni, sakin bir insan sesiyle.

- **Önce sayfa gelir.** Prosona'yı hiç ses eklemeden, sade ve sessiz bir e-kitap okuyucu olarak kullanabilirsiniz.
- **Rengi kitabınız verir.** Uygulama rengini kapaktan alır; kitap değişince ekran da değişir.
- **Kolay görünümü vardır.** Az okuyan, az gören ya da küçük telefon kullananlar için kocaman düğmeler ve az yazı.
- **Ses telefonunuzda kalır.** Konuşma cihazda üretilir. Prosona `INTERNET` iznini istemediği için Android, uygulamaya
  internete ulaşabileceği bir yol vermez.
- **Ücretsizdir ve öyle kalır.** GPL-3.0 lisanslıdır; reklam, analitik, hesap ya da satın alınacak bir şey yoktur.

Prosona'nın içinde kitap bulunmaz. DRM'siz EPUB dosyalarınızı ve metin içeren PDF'lerinizi açar.
[Vikikaynak](https://tr.wikisource.org), [Project Gutenberg](https://www.gutenberg.org) ve
[Standard Ebooks](https://standardebooks.org) ücretsiz ve yasal kitaplar sunar.

## Özellikler

<table>
  <tr>
    <th width="25%">Kitaplık</th>
    <th width="25%">Sesi izlemek</th>
    <th width="25%">Kolay görünüm</th>
    <th width="25%">Yazı ve temalar</th>
  </tr>
  <tr>
    <td align="center"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/dist/readme/tr/04-library-dark.webp"><img src="docs/screenshots/dist/readme/tr/04-library-light.webp" width="210" alt="Kitaplık sekmesi: her birinin altında kendi renginde ince bir çubukla kitap kapakları"></picture></td>
    <td align="center"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/dist/readme/tr/03-sync-dark.webp"><img src="docs/screenshots/dist/readme/tr/03-sync-light.webp" width="210" alt="Takip: Kaşağı hikâyesinden bir sayfa; okunan cümle işaretli, altta tek sıra oynatma düğmesi"></picture></td>
    <td align="center"><img src="docs/screenshots/dist/readme/tr/05-easy-now.webp" width="210" alt="Kolay görünüm: üstte kitap, ortada kocaman Dinle düğmesi, altında Oku"></td>
    <td align="center"><img src="docs/screenshots/dist/readme/tr/07-themes.webp" width="210" alt="Yazı ve tema sayfası: okuma temaları, font, yazı boyutu, satır aralığı ve sayfa çevirme"></td>
  </tr>
  <tr>
    <td valign="top">Kapak ya da sırt görünümü, özel raflar, arama ve okuma durumu</td>
    <td valign="top">Okunan cümle işaretlenir, sayfa kendiliğinden döner</td>
    <td valign="top">Aynı kitaplar, büyük düğmeler; istediğiniz an geri dönersiniz</td>
    <td valign="top">On dört yazı tipi, kendi font dosyalarınız, beş okuma teması</td>
  </tr>
</table>

Aşağıdakilerin hepsi v1.9.0'da var. Son sütun, özelliğin nerede bittiğini söyler.

| Özellik | Ne yapar | Sınırlar |
|---|---|---|
| **Kitaplar** | EPUB ve PDF dosyalarını içindekiler tablosuyla açar | DRM'li dosyalar ve taranmış PDF'ler açılmaz |
| **Kitap ekleme** | Birden çok dosyayı birlikte ekler; bağladığınız klasördeki yeni kitapları da Şimdi eşitle ile alır | Tek klasör; eşitleme yalnızca ekler. Android, İndirilenler'in kendisine izin vermez ama içindeki bir klasör olur |
| **Diller** | Arayüz 26 dilde. Sesler bunların 22'sinde kitap okur: Türkçe, İngilizce, İspanyolca, Almanca, Fransızca, İtalyanca, Portekizce, Rumence, Felemenkçe, İsveççe, Danca, Fince, Lehçe, Çekçe, Macarca, Hırvatça, Ukraynaca, Rusça, Endonezce, Vietnamca, Hintçe ve Arapça. Arayüzde ayrıca Urduca, Bengalce, Nepalce ve Svahili var | Bu dört dildeki kitaplar açılır ve okunur, ama henüz sesli okunmaz |
| **Sağdan sola** | Arapça kitaplar, menüler, sayfa çevirme ve PDF'ler sağdan sola akar; Urducada da menüler öyledir | Urduca bir kitabın sayfalarını sağdan sola çevirmek için kitabın dilini Arapça yapın |
| **TalkBack** | Denetimler etiketlidir ve iki yönde de doğru sırayla okunur; etiketler %200 yazı boyutunda bölünmez | Prosona bir kitap okuyucudur, ekran okuyucu değildir |
| **Kolay görünüm** | Şimdi, Kitaplık, Günlük ve okuyucu için ayrı ekranlar. İlk açılışta sorulur; Ayarlar → Ekran düzeni ile değişir, kitap, kaldığınız yer ve ses sürer | Arama, raflar ve karakterlerin ses seçimi Tam görünümdedir |
| **Yazı tipleri** | 40 gömülü font dosyası ve telefonun Roboto'suyla 14 yazı tipi; aralarında Atkinson Hyperlegible ve OpenDyslexic var. Kendi `.ttf` ya da `.otf` dosyanızı da ekleyebilirsiniz | Dosya başına 15 MB. Hintçe, Nepalce, Bengalce, Arapça ve Urducada telefonun fontu kullanılır |
| **Renk** | Açık kitabın kapağından gelir ya da sekiz sabit renkten birini seçersiniz. Kapaksız kitaplar canlı bir kapak alır | |
| **Temalar** | Uygulama: Sistem, Kâğıt, Gece, AMOLED. Okuyucu: Otomatik, Kâğıt, Sepya, Gece, Siyah | |
| **Dinle, Takip, Oku** | Parlaklık ve sesi elinizin altında tutan, kimin konuştuğunu gösteren kapak görünümü; sesi izleyen metin; ya da ses denetimi olmayan sayfa | |
| **Tam ekran** | Takip ve Oku'da metin ekranı kaplar; bir dokunuş denetimleri metni kaydırmadan açıp kapatır | |
| **Arka planda oynatma** | Ekran kapalıyken sürer; bildirimden, kilit ekranından ve Bluetooth'tan yönetilir | |
| **Anında susma** | Atlama, Durdur ve uyku zamanlayıcısı sesi anında keser. Zamanlayıcı 5–60 dakikaya ya da bölüm sonuna kurulur | |
| **Tempo** | 0,8× ile 1,5× arası hız; Sakin, Doğal ya da Akıcı ritim | |
| **Sayılar** | Sayılar, yüzdeler, tarihler ve saatler, ana ses okumadan önce kitabın dilinde yazıya çevrilir | İngilizce sayılar yazıldığı gibi verilir; ses onları iyi okur |
| **Telaffuz** | Adlar ve terimler için bir kitaba ya da hepsine özel kurallar | |
| **Karakter sesleri** | Persona, oyun ya da romandaki konuşmacıları bulur ve her birine bir ses verir | Türkçe ve İngilizce kitaplar, yalnızca ana ses |
| **Günlük** | Okuma ve dinleme süresi, günlük hedef, seriler, yer imleri ve alıntılar; `.txt` ya da `.md` olarak dışa aktarılır | |
| **Yedekleme** | Kendinizin kaydettiği tek dosya: `.prosona.json` ya da kitap ve fontlarla birlikte `.prosona.zip` | Ses paketleri dahil değildir |

## Çevrimdışı sesler

Sesler isteğe bağlıdır. Standart APK ses içermez; GitHub'daki `-with-voice` APK'sında ve Google Play sürümünde ana ses
ile iki hafif İngilizce ses (İngiliz ve Amerikan) hazır bulunur. Prosona sesleri
[sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) ile çalıştırır.

| | Ana ses | Hafif ses (isteğe bağlı) |
|---|---|---|
| Model | Supertonic 3 | Piper |
| Diller | Tek paketle 22 dilin hepsi | Paket başına bir dil; Hırvatça dışında hepsi |
| Ses sayısı | 10 | Pakete göre değişir |
| Ne zaman okur | Normalde | Telefon çok ısındığında ya da ana ses yetişemediğinde bir süreliğine |
| Lisans | BigScience OpenRAIL-M | Her paketin `MODEL_CARD` dosyasında; bazıları ticari kullanıma kapalıdır |

Ses eklemek için:

1. Prosona'da **Ayarlar → Ses paketlerini yönet → İndirme sayfasını aç** yolunu izleyin. Tarayıcınızda
   [sherpa-onnx ses listesi](https://github.com/k2-fsa/sherpa-onnx/releases/tag/tts-models) açılır.
2. `sherpa-onnx-supertonic-3-tts-int8-2026-05-11.tar.bz2` dosyasını indirin. Hafif ses için dilinizdeki bir
   `vits-piper-…` paketini seçin; Türkçe için örneğin `vits-piper-tr_TR-fettah-medium.tar.bz2`.
3. Prosona'ya dönün, **Ses ekle**'ye dokunun ve dosyayı seçin.

İndirme tarayıcınızda yapılır. Prosona yalnızca seçtiğiniz dosyayı okur.

## Kurulum ve doğrulama

Android 8.0 veya üstü, 64 bit ARM işlemcili (`arm64-v8a`) bir telefon gerekir.

1. [Son sürümü](https://github.com/order-afk/Prosona/releases/latest) açın;
   `Prosona-<sürüm>-arm64-v8a.apk` dosyasını (yaklaşık 40 MB) ve yanındaki `.sha256` dosyasını indirin. Seslerin hemen
   çalışmasını istiyorsanız bunun yerine `Prosona-<sürüm>-with-voice.apk` dosyasını (yaklaşık 320 MB) alın. Sonradan
   değiştirebilirsiniz: biri ötekinin üzerine kurulur.
2. İndirmeyi bilgisayarda, iki dosya aynı klasördeyken denetleyin. Yanıt `OK` ile bitmelidir.

   ```bash
   sha256sum -c Prosona-*-arm64-v8a.apk.sha256
   ```

3. APK'yı telefonda açın. Android, bu kaynağın uygulama yüklemesine izin verip vermediğinizi bir kez sorar.
4. **Kolay** ya da **Tam**'ı seçin, **Kitap ekle**'ye dokunun ve bir dosya seçin.

**İzinleri kendiniz denetleyin.** `aapt2`, Android SDK derleme araçlarıyla gelir:

```bash
aapt2 dump permissions Prosona-*-arm64-v8a.apk
```

Dört izin listelenir: `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `WAKE_LOCK` ve `POST_NOTIFICATIONS`.
Beşinci satır, `app.prosona.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, uygulamanın kendi içindedir. `INTERNET` listede
yoktur. [`PRIVACY.md`](PRIVACY.md) her birini açıklar (İngilizce).

**Google Play** sürümü kapalı testte ve henüz herkese açık değil. Açılana kadar Prosona'yı GitHub'dan alabilirsiniz.

**Dinle'den mi geliyorsunuz?** Prosona'nın v1.5.3'e kadarki adı Dinle'ydi. Prosona onun yanına kurulur. Dinle'de yedek
alın, Prosona'da **Ayarlar → Yedekleme ve geri yükleme** ile geri yükleyin, sonra Dinle'yi kaldırın.

## Kaynaktan derleme

JDK 17 veya üstü ile `android-37.1` platformunu içeren Android SDK gerekir. Konuşma kitaplıkları `app/libs/` içindedir,
bu yüzden NDK gerekmez. `ANDROID_HOME` değişkenine SDK yolunu verin ya da `local.properties` içinde `sdk.dir` yazın.

Hata ayıklama APK'sı:

```bash
./gradlew :app:assembleDebug
```

CI'ın çalıştırdığı denetimler (çevrimdışı ve mimari kuralları, birim testleri, lint):

```bash
scripts/qa-gate.sh
```

Veritabanı ve PDF testleri emülatör ya da telefon ister:

```bash
./gradlew :app:connectedDebugAndroidTest
```

İki modül vardır. `:core`, Android'e bağlı olmayan saf Kotlin'dir; kitabı metne, cümlelere ve okunabilir sözcüklere
çevirir. `:app` Android tarafıdır: Jetpack Compose, Room, Media3 ve ses motoru. İlk tasarım
[`docs/PLAN.md`](docs/PLAN.md), sonraki kararlar [`docs/specs/`](docs/specs) içindedir (İngilizce).

## Katkıda bulunma

Hata için [bir kayıt açın](https://github.com/order-afk/Prosona/issues); telefonunuzu, Android sürümünüzü ve kitabın
dilini yazın. Çeviri düzeltmeleri de memnuniyetle karşılanır; metinler `app/src/main/res/values-*/strings.xml` içindedir.

Çekme isteği (pull request) için:

- Önce `scripts/qa-gate.sh` çalıştırın. CI da aynı betiği çalıştırır.
- Uygulamayı çevrimdışı tutun. Ağ gerektiren bir değişiklik kabul edilmez.
- Cümle bölme ya da seslendirilen metin değişirse `core/src/test/resources/golden/` içindeki dosyaları da güncelleyin.
- Mimari kurallar ve değişmeyen iki sözleşme dosyası [`CLAUDE.md`](CLAUDE.md) içindedir (İngilizce).

Simge çalışmaları [`design/`](design/README.md) içindedir; yukarıdaki görsellerin nasıl hazırlandığını
[`docs/screenshots/`](docs/screenshots/README.md) anlatır (İngilizce).

## Lisans (GPL-3.0)

Prosona, [GNU Genel Kamu Lisansı sürüm 3](LICENSE) ya da dilerseniz daha sonraki bir sürümü altında özgür yazılımdır.
Hiçbir garanti verilmez. © Prosona'ya katkıda bulunanlar.

Fontlar, kitaplıklar ve simgeler kendi lisanslarını korur; liste [`licenses.md`](app/src/main/assets/licenses.md)
dosyasında ve uygulamada **Ayarlar → Lisanslar** altındadır. Hazır gelen ya da indirilen seslerin kendi koşulları vardır.
Supertonic 3'ün lisansı gerçek kişileri taklit etmeyi yasaklar ve makine üretimi sesi paylaşırken bunu belirtmenizi
ister.
