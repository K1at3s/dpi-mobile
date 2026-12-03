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

## Yapılacaklar
- [ ] i18n: çeviriye devam et (`python android/scripts/translate_i18n.py`, 84/107 tamam, 23 bekliyor); bitince unstaged `assets/i18n/*.json` commit/push
- [ ] Şifreli backup import UI: dosya seç → şifre prompt → `parseEncryptedSettingsJson`
- [ ] Profiller: yeniden adlandır/düzenle, aktif profil göstergesi
- [ ] Log sheet: metin arama + “export filtered logs”
- [ ] TalkBack geçişi: kritik ikon/buton contentDescription, odak sırası, kontrast kontrolü
- [ ] Widget 2x2: reconnect/pause aksiyonu veya son güncelleme saati

## Sonra
- [ ] Per-app trafik (VPNService sınırı; uygulanabilir değil)
- [ ] README/docs, imzalı release workflow, opsiyonel tam vdpi-core rebrand
