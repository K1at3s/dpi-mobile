# TODO

## Done
- [x] Glass UI modu seçimi: Off / Frosted / Soft / Liquid (Settings > Appearance)
- [x] In-app update: APK indir + kur, bilinmeyen kaynak izni akışı
- [x] Tanılama export: log/config/cihaz/sürüm/telemetri paylaşımı
- [x] Always-on VPN rehberi: Settings > System VPN açıklaması
- [x] Split tunnel UX: görünür seç / görünür kaldır
- [x] Widget: stage/rx/hata özeti; API 31+ splash; bildirimde aktif bağlantı

## Remaining
- [ ] Kalan i18n çevirilerini tamamla (`android/scripts/translate_i18n.py`, arka plan çıktısı kontrol et; unstaged json’ları commit et)
- [ ] Bağlantı: ağ değişimi auto-heal tuning, captive portal algılama, DoH/DNS preset + gecikme testi, bağlantı profilleri
- [ ] Split tunnel: son kullanılan/önerilen uygulamalar, sadece kullanıcı uygulamaları toggle, seçim undo/kalıcılık iyileştirmesi
- [ ] Android entegrasyon: QS tile long-press, çoklu widget boyutu, bildirimde duraklat/reconnect aksiyonları
- [ ] Gözlemlenebilirlik: canlı hız grafiği, log filtre/export, crash raporu opt-in
- [ ] Kalite: onboarding/izin açıklamaları, TalkBack/kontrast geçişi, backup şifreleme seçeneği, CI lint/unit/smoke test
- [ ] README/docs DPI Mobile markasına göre güncelle
- [ ] GitHub Actions: imzalı release APK workflow’u
- [ ] İsteğe bağlı tam rebrand: `vdpi-core`/`vdpi-tun` crate adları ve upstream docs
