# 📝 MyNote - Modern Not Alma Uygulaması

Android için gelişmiş, özellik dolu bir not alma uygulaması. Kullanıcıların Reddit, Twitter ve yazılım forumlarında en çok talep ettiği özellikleri içerir.

## ✨ Özellikler

### 🎨 Temel Özellikler
- **Mavi-Beyaz Sade Tema**: Modern ve göz yormayan Material Design 3
- **Not Oluşturma ve Düzenleme**: Hızlı ve kolay not yönetimi
- **Izgara Görünümü**: Notları StaggeredGrid ile estetik görünüm
- **Arama**: Başlık, içerik, OCR metni ve etiketlerde arama

### 📋 Gelişmiş Özellikler

#### 1. **Markdown Desteği** ✍️
- Tam Markdown sözdizimi desteği
- **Kalın**, *italik*, başlıklar
- Kod blokları sözdizimi vurgulama ile
- Canlı önizleme modu
```markdown
**Kalın metin**
*İtalik metin*
# Başlık
```kod bloğu```
```

#### 2. **OCR (Optik Karakter Tanıma)** 📷
- Fotoğraflardan metin çıkarma
- Google ML Kit Text Recognition entegrasyonu
- Tahta, defter veya belge fotoğraflarından otomatik metin çıkarma
- Çıkarılan metin doğrudan not içeriğine eklenir

#### 3. **Sesli Not Kaydetme** 🎤
- Sesli not alma desteği
- Gerçek zamanlı konuşma tanıma
- Android Speech Recognition API entegrasyonu
- "Ellerim dolu" durumlar için mükemmel

#### 4. **Akıllı Etiket Sistemi** 🏷️
- Manuel etiket ekleme (virgülle ayırarak)
- Otomatik hashtag tanıma (#etiket)
- Etiketlere göre filtreleme
- Çip (chip) tabanlı modern UI

#### 5. **Favoriler** ⭐
- Önemli notları favorilere ekleme
- Favori notlar her zaman en üstte
- Tek tıkla favori ekleme/çıkarma

#### 6. **Renk Seçimi** 🎨
- 8 farklı not rengi
- Her not için özel renk seçimi
- Görsel organizasyon

#### 7. **Wiki-Style Bağlantılar** 🔗
- [[Not İsmi]] sözdizimi ile notlar arası bağlantı
- Zettelkasten metodu desteği
- İkinci beyin (Second Brain) sistemi için ideal

#### 8. **Widget Desteği** 📱
- **Not Widget'ı**: Seçilen notu ana ekranda göster
- **Hızlı Not Widget'ı**: Ana ekrandan hızlı not ekleme
- Yeniden boyutlandırılabilir
- İnteraktif

#### 9. **Şifreli Notlar** 🔒
- AES-128 şifreleme
- Parola korumalı notlar
- Local-first: Şifreler cihazınızda kalır
- Hassas bilgiler için ideal

### 🛡️ Gizlilik ve Güvenlik
- **Local-First**: Tüm veriler cihazınızda (Room Database)
- **Çevrimdışı Kullanım**: İnternet gerektirmez
- **Şifreleme**: Hassas notlar için AES şifreleme
- **Veri Kontrolü**: Verileriniz tamamen sizin kontrolünüzde

## 🏗️ Mimari

### Modern Android Geliştirme
- **MVVM Architecture**: ViewModel + LiveData
- **Room Database**: Yerel veri saklama
- **Kotlin Coroutines**: Asenkron işlemler
- **ViewBinding**: Tip güvenli görünüm erişimi
- **Material Design 3**: Modern UI/UX

### Kullanılan Teknolojiler
- **Kotlin**: %100 Kotlin
- **Room**: SQLite üzerine soyutlama katmanı
- **LiveData**: Reaktif veri gözlemleme
- **ViewModel**: UI state yönetimi
- **Markwon**: Markdown rendering
- **ML Kit**: OCR (Text Recognition)
- **Speech Recognition**: Sesli not
- **Widget**: Home screen widgets

## 📦 Kurulum

### Gereksinimler
- Android Studio Arctic Fox veya üzeri
- Android SDK 30 (Android 11) veya üzeri
- Kotlin 2.0+

### Adımlar
1. Projeyi klonlayın veya indirin
2. Android Studio'da açın
3. Gradle Sync yapın
4. Uygulamayı çalıştırın

```bash
./gradlew build
```

## 🚀 Kullanım

### Not Ekleme
1. Ana ekranda **+** butonuna tıklayın
2. Başlık ve içerik girin
3. İsteğe bağlı: Etiket, renk, fotoğraf ekleyin
4. **Kaydet** butonuna tıklayın

### Markdown Kullanımı
```markdown
# Başlık 1
## Başlık 2

**Kalın metin**
*İtalik metin*

- Liste öğesi 1
- Liste öğesi 2

```kotlin
fun hello() {
    println("Merhaba Dünya!")
}
```

[[Başka Not]]  # Not linklemek için
#etiket        # Etiket eklemek için
```

### OCR Kullanımı
1. Not düzenleme ekranında **📷 Fotoğraf** butonuna tıklayın
2. Galeri'den fotoğraf seçin
3. OCR otomatik olarak metni çıkarır
4. Çıkarılan metin not içeriğine eklenir

### Sesli Not
1. Ana ekrandan **🎤 Sesli Not** seçin
2. Mikrofon butonuna basın
3. Konuşun
4. **Kaydet** butonuna tıklayın

### Şifreli Not
1. Ana ekran menüsünden **🔒 Şifreli Not** seçin
2. Not içeriğini girin
3. **Şifre Belirle** butonuna tıklayın
4. 6+ karakterlik şifre oluşturun
5. **Şifreli Kaydet** butonuna tıklayın

### Widget Ekleme
1. Ana ekranda boş alana uzun basın
2. **Widget'lar** > **MyNote** seçin
3. **Not Widget** veya **Hızlı Not** seçin
4. Widget için not seçin (Not Widget için)

## 🎯 Gelecek Özellikler (Roadmap)

- [ ] Graph View (Not ağı görselleştirme)
- [ ] Canvas Modu (Sonsuz beyaz tahta)
- [ ] Cloud Sync (isteğe bağlı)
- [ ] AI Özetleme (Gemini API)
- [ ] PDF Export
- [ ] Tema seçimi (Koyu tema)
- [ ] Not şablonları
- [ ] Hatırlatıcılar
- [ ] Klasör/dizin desteği
- [ ] İçe/Dışa aktarma (Markdown)

## 🤝 Katkıda Bulunma

Katkılarınızı bekliyoruz! Lütfen:
1. Fork edin
2. Feature branch oluşturun (`git checkout -b feature/harika-ozellik`)
3. Commit edin (`git commit -m 'Harika özellik eklendi'`)
4. Push edin (`git push origin feature/harika-ozellik`)
5. Pull Request açın

## 📄 Lisans

Bu proje kişisel kullanım içindir.

## 👨‍💻 Geliştirici

MyNote - Modern not alma deneyimi

## 🙏 Teşekkürler

- Material Design ekibine
- Markwon kütüphanesi geliştiricilerine
- Google ML Kit ekibine
- Android Jetpack ekibine
- Açık kaynak topluluğuna

---

**Not**: Bu uygulama, kullanıcıların Reddit, Twitter ve yazılım forumlarındaki talepleri doğrultusunda geliştirilmiştir. "Yaşayan", birbiriyle konuşan ve hayatı kolaylaştıran bir not sistemi hedeflenmiştir.

## 📱 Ekran Görüntüleri

(Uygulamayı çalıştırdıktan sonra ekran görüntüleri eklenecek)

## 🐛 Bilinen Sorunlar

- Widget güncelleme bazen gecikebilir (Android sınırlaması)
- OCR doğruluğu görüntü kalitesine bağlıdır
- Sesli not Android TTS desteği gerektirir

## 📞 İletişim

Sorularınız veya önerileriniz için:
- GitHub Issues açın
- Pull Request gönderin

**Mutlu notlar almalar! 📝✨**
