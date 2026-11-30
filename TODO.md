# TODO

## Done
- [x] Glass UI modu seçimi: Off / Frosted / Soft / Liquid
- [x] In-app update: APK indir + kur, bilinmeyen kaynak izni akışı
- [x] Tanılama export: log/config/cihaz/sürüm/telemetri + son crash
- [x] Always-on VPN rehberi
- [x] Split tunnel UX: görünür seç/kaldır, sistem uygulamaları filtresi
- [x] Widget: stage/rx/hata özeti, resize destekli; API 31+ splash
- [x] Bildirim: aktif bağlantı, reconnect, 5 dk duraklat aksiyonu
- [x] Android entegrasyon: QS tile long-press -> ayar, boot receiver (widget refresh)
- [x] Ağ: VALIDATED capability değişiminde network evaluation/auto-heal tetikleme
- [x] Kalite: local crash logger, Android CI (lint+unit test) workflow

## Remaining
- [ ] Kalan i18n çevirilerini tamamla (`android/scripts/translate_i18n.py`), unstaged json’ları commit et
- [ ] Bağlantı profilleri (ev/iş/mobil) - veri modeli + UI
- [ ] DNS/DoH preset gecikme testi UI’sini Doctor ile görünür bağla
- [ ] Split tunnel: son kullanılan/önerilen uygulamalar, sadece kullanıcı uygulamaları varsayılanını netleştir
- [ ] Widget: çoklu boyut/layout varyantları (2x2 detaylı)
- [ ] Boot sonrası durum bildirimi (opt-in)
- [ ] Gözlemlenebilirlik: canlı hız grafiği, log filtre/export ekranı
- [ ] Per-app trafik: VPNService sınırları nedeniyle uygulanabilir değil (yerel sayaç yok)
- [ ] Onboarding/izin açıklamaları, TalkBack/kontrast geçişi
- [ ] Backup şifreleme seçeneği
- [ ] README/docs DPI Mobile markasına göre güncelle
- [ ] GitHub Actions: imzalı release APK workflow’u
