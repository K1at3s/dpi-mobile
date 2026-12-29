# TODO

## Done
- [x] Glass UI modu: Off / Frosted / Soft / Liquid
- [x] In-app update: APK indir + kur, izin akışı
- [x] Tanılama export: log/config/cihaz/sürüm/telemetri + crash
- [x] Always-on VPN rehberi
- [x] Split tunnel: görünür seç/kaldır, sistem filtresi
- [x] Widget: küçük + detaylı (2x2) layout, resize, stage/rx/hata
- [x] Bildirim: aktif bağlantı, reconnect, 5 dk duraklat
- [x] Android: QS tile long-press, boot receiver, API31 splash
- [x] Ağ: VALIDATED capability’de network evaluation/auto-heal
- [x] Gözlemlenebilirlik: throughput sparkline, log sheet level filtresi
- [x] Profiller: kaydet/uygula/sil (temel)
- [x] Backup: şifreli export (AES-GCM/PBKDF2), şifreli backup tespiti
- [x] Onboarding: ilk açılış bilgilendirme dialogu
- [x] Kalite: local crash logger, Android CI lint+unit
- [x] iOS-like UI: glass tab bar/lens, cam kartlar, iOS sheet/switch/grabber
- [x] QS: profil döngüsü tile + ayarlara deep-link
- [x] DNS gecikme testi + en hızlı öneri
- [x] Ağ yokken bağlantı uyarısı (bekleme mesajı)
- [x] Bağlantı teşhis kartı + aksiyonlu hata mesajları
- [x] Repo Android-only: desktop/iOS silindi, README/CHANGELOG/SECURITY/fastlane metadata

## Yapılacaklar
- [x] “Yenilikler”: kurulu sürümün release notları GitHub'dan otomatik çekilir ve çevrimdışı için saklanır; çekilemezse GitHub release linki gösterilir
- [x] i18n: 106/107 locale tamamlandı (en kaynak); `assets/i18n/*.json` güncel
- [x] Şifreli backup import UI: dosya seç → şifre prompt → `parseEncryptedSettingsJson`
- [x] Profiller: yeniden adlandır/kopyala, aktif profil göstergesi, reconnect-aware uygula
- [x] Log sheet: metin arama + level filtresi + filtered export/share
- [x] TalkBack geçişi: kritik ikon/buton contentDescription, bölüm başlık semantiği (`heading`), odak sırası
- [x] Widget 2x2: reconnect/connect + Pause 5m aksiyonu + son güncelleme saati

## Sonra
- [ ] Per-app trafik (VPNService sınırı; uygulanabilir değil)
- [x] README/docs, imzalı release workflow, fastlane metadata
- [x] Gerçek Android ekran görüntüleri (fastlane phoneScreenshots + docs/screenshots/android-showcase.png)
- [x] TalkBack kritik geçişi: grouped row semantics, dekoratif glyph gizleme
- [x] Aşama geçiş zaman çizelgesi
- [x] Biyometrik kilit (opt-in, androidx.biometric)
- [x] Reconnect backoff (üstel gecikme, sessiz tavan) + captive portal tanı kartı
- [x] 1/5/15 dk hız geçmişi (ortalama)
- [x] Sürekli ağ durumu: “Ağ bekleniyor” tanı kartı
- [x] Profil başına split/domain (data model migration) + Wi-Fi / Mobil veri otomatik profil geçişi
