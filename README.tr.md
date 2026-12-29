<p align="right"><a href="README.md">English</a> | Türkçe</p>

<p align="center"><img src="docs/assets/logo.svg" width="88" height="88" alt="Prosona logosu: sol sayfasında metin satırları, sağ sayfasında ses dalgası olan açık kitap"></p>

<h1 align="center">Prosona</h1>

<p align="center"><b>Gözleriniz yorulunca kitabı size kim okur?</b><br>Kendi e-kitaplarınızı açan ve isterseniz internet olmadan sesli okuyan ücretsiz bir Android uygulaması.</p>

<p align="center">
  <a href="https://github.com/order-afk/Prosona/releases/latest"><img src="docs/assets/readme/button-tr.svg" height="64" alt="APK'yı indirin. Ücretsiz, Android 8.0 ve üstü"></a>
  <a href="#google-play-kapalı-beta"><img src="docs/assets/readme/beta-tr.svg" height="64" alt="Kapalı betaya katılın. Ücretsiz, Google Play'de"></a>
</p>

<p align="center">
  <img src="docs/assets/readme/hero-tr.webp" width="840" alt="Açık bir kitabın üstüne bırakılmış gözlük. Kitapta işaretli cümle ses dalgasına dönüşüp bir telefona uzanıyor; telefonda Prosona, okuduğu cümleyi işaretliyor">
  <br>
  <sub>Gözlüğü bıraksanız da kitap sürer: Prosona sesli okur ve hangi cümlede olduğunu gösterir.<br>Telefondaki ekran uygulamanın kendisinden, açık olan Ömer Seyfettin'in <i>Kaşağı</i>'sı; kâğıt kitap çizimdir.</sub>
</p>

<p align="center">
  <a href="https://github.com/order-afk/Prosona/releases/latest"><img alt="Son sürüm" src="https://img.shields.io/github/v/release/order-afk/Prosona?style=flat&label=s%C3%BCr%C3%BCm&labelColor=292521&color=9D4725"></a>
  <img alt="Android 8.0 ve üstü" src="https://img.shields.io/badge/Android-8.0%2B-6B5B4B?style=flat&labelColor=292521">
  <img alt="22 dilde sesli okur" src="https://img.shields.io/badge/sesli%20okuma-22%20dil-6B5B4B?style=flat&labelColor=292521">
  <img alt="İnternetsiz çalışır" src="https://img.shields.io/badge/internet-gerekmez-4A6636?style=flat&labelColor=292521">
  <a href="LICENSE"><img alt="Lisans: GPL-3.0" src="https://img.shields.io/badge/lisans-GPL--3.0-6B5B4B?style=flat&labelColor=292521"></a>
</p>

<p align="center">
  <a href="#nasıl-çalışır">Nasıl çalışır</a> |
  <a href="#kimler-için">Ekranlar</a> |
  <a href="#özellikler">Özellikler</a> |
  <a href="#kurulum">Kurulum</a> |
  <a href="#sık-sorulanlar">Sık sorulanlar</a> |
  <a href="#yardım-ve-katkı">Yardım</a> |
  <a href="#geliştirme">Geliştirme</a>
</p>

## Neden Prosona?

Kâğıt kitap, gözünüz yorulunca durur. Sesli kitap durmaz ama birinin o kitabı önceden seslendirmiş olması gerekir. Prosona,
yanınıza oturup size kitap okuyan biri gibidir: siz dinlersiniz, dönüp baktığınızda hangi cümlede olduğunu görürsünüz.

- **Elinizdeki kitapları okur.** EPUB ve PDF dosyalarını 22 dilde seslendirir. Ses telefonda üretilir, kitabın önceden
  seslendirilmesi gerekmez.
- **İsterseniz kendiniz okursunuz.** Ses eklemezseniz on dört yazı tipi ve beş temasıyla sade bir e-kitap okuyucudur.
- **Kolay görünümü vardır.** Az okuyanlar, iyi göremeyenler ve küçük telefon kullananlar için kocaman düğmeler, az yazı.
- **Kitaplarınız sizde kalır.** Uygulamanın internete çıkma izni yoktur. Hesap, reklam ve izleme de yoktur.
- **Her kitabın kendi rengi vardır.** Prosona rengini kapaktan alır; kitap değişince ekran da değişir.

Adı, İngilizce *prose* (düzyazı) ile *persona* sözcüklerinden gelir: kitabın metnine verilen ses.

## Nasıl çalışır?

Dosyadan sese üç adımda geçersiniz:

<p align="center"><img src="docs/assets/readme/steps-tr.webp" width="840" alt="Uygulamadan üç parça: Kitaplık'taki artı düğmesi, bir kitabın altındaki Dinle düğmesi ve okunan cümlenin işaretli olduğu sayfa"></p>

1. **Kitap ekleyin.** Kitaplık'ta **+** düğmesine dokunup EPUB ya da PDF dosyalarınızı seçin veya bir klasör bağlayın.
2. **Dinle'ye dokunun.** Telefonda henüz ses yoksa Prosona nasıl ekleneceğini gösterir. Bunu bir kez yaparsınız.
3. **Dinleyin ya da izleyin.** Okunan cümle işaretlenir, sayfa sesle birlikte ilerler. Ekranı kapatsanız da ses sürer.

## Kimler için?

### Dinleyenler: Dinle ve Takip

Dinle kapağı gösterir; parlaklık ve ses hemen yanındadır. Takip sayfayı gösterir ve sesi izler. Ekran kapalıyken de okuma
sürer; bildirimden, kilit ekranından ya da kulaklığınızdan yönetirsiniz.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/dist/readme/tr/listen-dark.webp">
    <img src="docs/screenshots/dist/readme/tr/listen-light.webp" width="540" alt="Dinle: kitabın kapağı kendi renginde bir ekranda, yanında parlaklık ve ses çubukları, altında oynatma düğmeleri. Takip: okunan cümlenin işaretli olduğu sayfa">
  </picture>
</p>

### İyi göremeyenler ve az okuyanlar: Kolay görünüm

Aynı kitaplar; kocaman düğmeler, az söz ve büyük harflerle. Prosona ilk açılışta sorar, **Ayarlar → Ekran düzeni** ile
istediğiniz an değiştirirsiniz.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/dist/readme/tr/easy-dark.webp">
    <img src="docs/screenshots/dist/readme/tr/easy-light.webp" width="540" alt="Kolay görünüm: üstte eldeki kitap, altında kocaman Dinle ve Oku düğmeleri. Yanında büyük harfli bir sayfa, işaretli cümle ve büyük Geri, Duraklat, İleri düğmeleri">
  </picture>
</p>

### Kendisi okuyanlar: Oku

Ses düğmeleri olmayan bir sayfa. Yazı tipini, boyutu, satır aralığını ve temayı siz seçersiniz; sayfaları çevirerek ya da
kaydırarak okursunuz.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/dist/readme/tr/read-dark.webp">
    <img src="docs/screenshots/dist/readme/tr/read-light.webp" width="540" alt="Oku: ses düğmeleri olmayan bir metin sayfası. Yanında tema, font, yazı boyutu, satır aralığı ve sayfa çevirme seçenekleriyle Yazı ve tema penceresi">
  </picture>
</p>

### Kitabı çok olanlar: Kitaplık ve Günlük

Kapak ya da sırt görünümü, kendi raflarınız ve arama. Günlük, okuduğunuz günleri ve dakikaları toplar; yer imlerinizi ve
alıntılarınızı saklar.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/dist/readme/tr/library-dark.webp">
    <img src="docs/screenshots/dist/readme/tr/library-light.webp" width="540" alt="Kitaplık: her birinin altında kendi renginde ince bir çubuk olan kitap kapakları. Günlük: üst üste okunan günler, dinleme ve okuma süreleri, çok okunan günlerin koyu göründüğü ay">
  </picture>
</p>

<sub>Bütün ekranlar uygulamanın kendisindendir. Bilgisayarda çizildikleri için telefonun durum çubuğu görünmez. Kitaplar telifsiz, okuma süreleri örnektir; resimli kapaklar <a href="https://standardebooks.org">Standard Ebooks</a>'tan alınmıştır.</sub>

## Özellikler

| Özellik | Ne yapar |
|---|---|
| **Kitaplar** | EPUB ve PDF dosyalarını içindekiler tablosuyla açar. Birkaç dosyayı birden ekleyebilir ya da bir klasör bağlayıp Şimdi eşitle ile yenileri alabilirsiniz |
| **Sesler** | 22 dilin hepsi için on ses; 0,8× ile 1,5× arası hız; Sakin, Doğal ya da Akıcı ritim |
| **Karakter sesleri** | Persona, oyun ve romanlarda kimin konuştuğunu bulur ve her birine ayrı bir ses verir |
| **Sayılar ve adlar** | Sayıları, tarihleri ve saatleri sözcükle okur. Bir adın nasıl söyleneceğini tek kitap ya da hepsi için öğretebilirsiniz |
| **Oynatma** | Arka planda ve Bluetooth ile çalışır. Uyku zamanlayıcısı 5–60 dakika sonra ya da bölüm bitince durdurur |
| **Tam ekran** | Takip ve Oku'da metin ekranı kaplar. Bir dokunuş düğmeleri açıp kapatır, metin yerinden oynamaz |
| **Yazı tipleri** | On dört tane; aralarında Atkinson Hyperlegible ve OpenDyslexic var. Kendi `.ttf` ve `.otf` dosyalarınızı da ekleyebilirsiniz |
| **Renk ve temalar** | Renk kapaktan gelir ya da sekiz renkten birini seçersiniz. Açık, koyu, sepya ve siyah sayfa |
| **Günlük** | Okuma ve dinleme süresi, günlük hedef, yer imleri ve alıntılar; `.txt` ya da `.md` olarak dışa aktarılır |
| **TalkBack** | Her düğmenin adı vardır ve doğru sırayla okunur. Yazı boyutu %200 iken sözcükler bölünmez |
| **Sağdan sola** | Arapça kitaplar, menüler ve PDF'ler; Urduca menüler |
| **Yedekleme** | Kendinizin sakladığı tek dosya: `.prosona.json` ya da kitap ve fontlarla birlikte `.prosona.zip` |

<details>
<summary><b>Bütün diller</b></summary>

<br>

- **Sesli okunan kitaplar ve uygulamanın kendisi (22):** Almanca, Arapça, Çekçe, Danca, Endonezce, Felemenkçe, Fince,
  Fransızca, Hintçe, Hırvatça, İngilizce, İspanyolca, İsveççe, İtalyanca, Lehçe, Macarca, Portekizce, Rumence, Rusça, Türkçe,
  Ukraynaca ve Vietnamca.
- **Yalnızca uygulamanın kendisi (4):** Bengalce, Nepalce, Svahili ve Urduca.

</details>

**Bilmeniz gereken sınırlar:**

- Kopya korumalı (DRM) dosyalar, Kindle biçimleri ve metin içermeyen taranmış PDF'ler açılmaz.
- Bengalce, Nepalce, Svahili ve Urducayı okuyan bir ses henüz yok. Bu dillerdeki kitaplar açılır ve okunur. Urduca bir
  kitabın sayfaları sağdan sola dönsün diye **Kitabın dili**'ni Arapça yapın.
- Karakter sesleri Türkçe ve İngilizce kitaplarda, ana sesle çalışır.
- Tek klasör bağlanır ve eşitleme yalnızca kitap ekler. Android, İndirilenler klasörünün kendisine izin vermez ama içindeki
  bir klasör olur.
- Arama, raflar ve karakterlerin ses seçimi Tam görünümdedir, Kolay görünümde yoktur.
- Arapça, Bengalce, Hintçe, Nepalce ve Urduca telefonun kendi yazı tipiyle görünür. Ekleyeceğiniz font dosyası en çok
  15 MB olabilir.
- Prosona kitap okur; telefonun geri kalanı için bir ekran okuyucu değildir.

## Kurulum

**Gerekenler:** Android 8.0 veya üstü, 64 bit ARM işlemcili (`arm64-v8a`) bir telefon ve indirme için internet.

1. Telefonunuzda [son sürümü](https://github.com/order-afk/Prosona/releases/latest) açıp iki dosyadan birini indirin:
   - `Prosona-<sürüm>-with-voice.apk`, yaklaşık 320 MB: sesler içindedir, hemen dinleyebilirsiniz.
   - `Prosona-<sürüm>-arm64-v8a.apk`, yaklaşık 40 MB: okumak için. Sesi sonradan ekleyebilirsiniz.
2. Dosyayı açın. Android, bu kaynağın uygulama yüklemesine izin verip vermediğinizi bir kez sorar.
3. **Kolay** ya da **Tam**'ı seçin, **Kitap ekle**'ye dokunun ve bir dosya seçin.

Kararınızı değiştirebilirsiniz: biri ötekinin üzerine kurulur, kitaplarınız kalır.

### Google Play kapalı beta

Prosona, Google Play'de kapalı testte ve yeni test kullanıcılarına açık. Sesler uygulamayla birlikte gelir.

1. Google Play'de kullandığınız Google hesabıyla [Prosona Testers grubuna](https://groups.google.com/g/prosona-testers) katılın.
2. Gruptaki sabitlenmiş gönderiyi açın, teste katılın ve Prosona'yı Google Play'den yükleyin.
3. Uygulamayı 14 gün boyunca kaldırmayın. Google, bir uygulama herkese açılmadan önce bunu istiyor.

Google Play sürümü şimdilik Birleşik Krallık ve Singapur'da sunulmuyor. GitHub'daki APK'lar her yerde çalışır.

Telefonunuzda GitHub'dan kurduğunuz APK varsa ve Google Play onun üzerine yükleyemezse **Ayarlar → Yedekleme ve geri
yükleme** ile yedek alın, uygulamayı kaldırıp yeniden yükleyin.

### Ses ekleme

Sesli dosyayı indirdiyseniz bu bölümü atlayabilirsiniz.

1. Prosona'da **Ayarlar → Ses paketlerini yönet → İndirme sayfasını aç** yolunu izleyin. Tarayıcınızda
   [ses listesi](https://github.com/k2-fsa/sherpa-onnx/releases/tag/tts-models) açılır.
2. `sherpa-onnx-supertonic-3-tts-int8-2026-05-11.tar.bz2` dosyasını indirin. 22 dilin hepsini okuyan ana ses budur.
3. Prosona'ya dönün, **Ses ekle**'ye dokunun ve dosyayı seçin.

Hafif ses isteğe bağlıdır. Telefon çok ısındığında ya da ana ses yetişemediğinde bir süre o okur. Aynı listede her dilin kendi
`vits-piper-…` paketi vardır; Türkçe için örneğin `vits-piper-tr_TR-fettah-medium.tar.bz2`. Hırvatça paketi yoktur.

### İndirmeyi doğrulama

Her APK'nın yanında bir `.sha256` dosyası bulunur. Bilgisayarda, iki dosya aynı klasördeyken yanıt `OK` ile bitmelidir:

```bash
sha256sum -c Prosona-*.apk.sha256
```

### Güncelleme

Yeni APK'yı eskisinin üzerine kurun. Kitaplarınız, kaldığınız yerler ve alıntılarınız kalır. Uygulama internete çıkmadığı için
yeni sürümü kendisi arayamaz; bu sayfada **Watch → Custom → Releases** seçerseniz GitHub haber verir.

**Dinle'den mi geliyorsunuz?** Prosona'nın v1.5.3'e kadarki adı Dinle'ydi. Prosona onun yanına kurulur. Dinle'de yedek
alın, Prosona'da **Ayarlar → Yedekleme ve geri yükleme** ile geri yükleyin, sonra Dinle'yi kaldırın.

## Sık sorulanlar

**Ücretli mi?**<br>
Hayır. Satın alınacak bir şey ve reklam yoktur.

**İnternet gerekir mi?**<br>
Yalnızca uygulamayı ve isterseniz sesi indirirken. Okumak ve dinlemek için gerekmez.

**Kitabı nereden bulurum?**<br>
Prosona'nın içinde kitap yoktur. [Vikikaynak](https://tr.wikisource.org), [Project Gutenberg](https://www.gutenberg.org) ve
[Standard Ebooks](https://standardebooks.org) ücretsiz ve yasal kitaplar sunar. Kopya koruması olmayan EPUB'ları da
açabilirsiniz.

**Google Play'de var mı?**<br>
Henüz herkese açık değil, ama [kapalı betaya katılabilirsiniz](#google-play-kapalı-beta). GitHub'daki APK herkese açıktır.

**iPhone'da çalışır mı?**<br>
Hayır, yalnızca Android'de.

**Telefonum kaybolursa ya da değişirse ne olur?**<br>
Her şey telefondadır ve Android'in bulut yedeği kapalıdır. Ara sıra **Ayarlar → Yedekleme ve geri yükleme** ile yedek alıp
başka bir yerde saklayın, yeni telefonda o dosyayı açın. Ses paketleri yedeğe girmez.

## Gizlilik ve güvenlik

- Kitaplarınız, notlarınız ve okuma süreleriniz telefonda kalır. Prosona hiçbir şey toplamaz, hiçbir yere göndermez.
- Bir dosyayı ancak siz seçince, bir klasörü ancak siz bağlayınca açar.
- Yedek, şifrelenmemiş sıradan bir dosyadır. Sakladığınız yere erişebilen herkes okuyabilir.
- Politikanın tamamı [`PRIVACY.md`](PRIVACY.md) içindedir (İngilizce).

<details>
<summary><b>Teknik ayrıntılar</b></summary>

<br>

- Uygulama `INTERNET` iznini istemez; bu yüzden Android ona bağlantı açacak bir yol vermez.
- Dört izin ister: `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `WAKE_LOCK` ve `POST_NOTIFICATIONS`. Hepsi ses
  çalmak içindir. Beşinci satır, `app.prosona.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, uygulamanın kendi içindedir.
- Bunu kendiniz denetleyebilirsiniz. `aapt2`, Android SDK derleme araçlarıyla gelir:

  ```bash
  aapt2 dump permissions Prosona-*-arm64-v8a.apk
  ```

- Sesler Supertonic 3 ve Piper adlı sinir ağı modelleridir; telefonda
  [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) ile çalışır.

</details>

## Yardım ve katkı

- **Hata ya da öneri için** [GitHub'da kayıt açın](https://github.com/order-afk/Prosona/issues/new) (ücretsiz hesap gerekir).
  Telefonunuzu, Android sürümünüzü ve kitabın dilini yazın. Kayıtları herkes görür: yedek dosyanızı, özel belgelerinizi ya da
  paylaşma hakkınız olmayan kitapları eklemeyin.
- **Güvenlik açığı için** [özel bildirim gönderin](https://github.com/order-afk/Prosona/security/advisories/new); onu
  yalnızca geliştirici görür.
- **Çeviri için** `app/src/main/res/values-*/strings.xml` içindeki metinleri düzeltin ya da bir kayıtta söyleyin.
- **Kod katkısı için** önce [`CLAUDE.md`](CLAUDE.md) içindeki kuralları okuyun (İngilizce) ve `scripts/qa-gate.sh` çalıştırın;
  CI da aynı betiği çalıştırır. Uygulama çevrimdışı kalır, ağ gerektiren bir değişiklik kabul edilmez.

## Geliştirme

| Dizin | İçerik |
|---|---|
| `core` | Android'e bağlı olmayan saf Kotlin: kitabı metne, cümlelere ve okunabilir sözcüklere çevirir |
| `app` | Android uygulaması: Jetpack Compose, Room, Media3 ve ses motoru |
| `docs` | İlk tasarım [`PLAN.md`](docs/PLAN.md), sonraki kararlar [`specs`](docs/specs) (İngilizce) |
| `design` | [Simge çalışmaları](design/README.md) (İngilizce) |

JDK 17 veya üstü ile `android-37.1` platformunu içeren Android SDK gerekir. `ANDROID_HOME` değişkenine SDK yolunu verin.
Konuşma kitaplıkları `app/libs` içindedir, bu yüzden NDK gerekmez.

```bash
# hata ayıklama APK'sı
./gradlew :app:assembleDebug

# CI'ın çalıştırdığı: çevrimdışı ve mimari kuralları, birim testleri, lint
scripts/qa-gate.sh

# veritabanı ve PDF testleri, emülatörde ya da telefonda
./gradlew :app:connectedDebugAndroidTest
```

Cümle bölme ya da seslendirilen metin değişirse `core/src/test/resources/golden/` içindeki dosyalar da güncellenir.

Bu sayfadaki resimler uygulamadan `scripts/readme-pictures.sh` ile üretilir; nasıl olduğunu
[`docs/screenshots`](docs/screenshots/README.md) anlatır (İngilizce).

## Yasal uyarı ve lisans

Prosona, [GNU Genel Kamu Lisansı sürüm 3](LICENSE) ya da dilerseniz daha sonraki bir sürümü altında özgür yazılımdır:
kullanabilir, inceleyebilir, paylaşabilir ve değiştirebilirsiniz; değiştirilmiş bir sürümü dağıtırsanız kaynak kodunu da aynı
lisansla verirsiniz. Hiçbir garanti verilmez. © Prosona'ya katkıda bulunanlar.

Fontlar, kitaplıklar ve simgeler kendi lisanslarını korur; liste [`licenses.md`](app/src/main/assets/licenses.md) dosyasında
ve uygulamada **Ayarlar → Lisanslar** altındadır. Hazır gelen ya da indirilen seslerin kendi koşulları vardır; bazı Piper
sesleri ticari kullanıma kapalıdır. Supertonic 3'ün lisansı gerçek kişileri taklit etmeyi yasaklar ve makine üretimi sesi
paylaşırken bunu belirtmenizi ister.
