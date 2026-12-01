# Pad Power Mode Unlock

[English](README.md) | [中文](README.zh-CN.md) | **Bahasa Indonesia**

Modul LSPosed yang mengembalikan opsi **Performance mode** dan **Ultra battery saver** di halaman Baterai tablet Xiaomi — opsi yang sengaja disembunyikan Xiaomi, padahal modenya sendiri utuh ada di sistem.

![Ikon](docs/icon.png)

## Kenapa modul ini ada?

Di HP Xiaomi, halaman Baterai punya pemilih mode lengkap: *Performance mode / Balanced / Battery saver / Ultra battery saver*.

Di tablet dengan HyperOS/MIUI versi stable, pemilihnya cuma berisi **Balanced** dan **Battery saver**. Hasil bedah aplikasi SecurityCenter di perangkat target menunjukkan sebabnya: entri Performance mode hanya ditambahkan kalau pemeriksaan internal `PowerSaverUtils.isSupportPerformanceMode` lolos, dan pemeriksaan itu di-hardcode gagal bila perangkatnya tablet **dan** build-nya stable:

```
SDK > 28 && (!Build.IS_TABLET || buildType != "stable") && miuiVersion > 10
            && persist.sys.power.default.powermode != "unSupported"
```

Entri Ultra battery saver juga digerbang pemeriksaan dukungan perangkat lain yang sama-sama gagal di perangkat ini. Tidak ada yang rusak — tombolnya saja yang disita. Modenya sendiri berfungsi penuh di level sistem.

Modul ini memaksa dua pemeriksaan dukungan asli tersebut mengembalikan `true` di dalam `com.miui.securitycenter`, sehingga entri **asli** Xiaomi — judul asli, estimasi sisa baterai asli, aksi mode asli — muncul lagi di pemilih. Bukan entri palsu, bukan implementasi ulang.

## Hasilnya

Pemilih mode di halaman Baterai menjadi:

1. **Performance mode** — profil performa tinggi sistem (`power_mode = high`)
2. **Balanced** — bawaan (`power_mode = middle`)
3. **Battery saver** — mode hemat standar
4. **Ultra battery saver** — penghemat super Xiaomi

## Sudah dites di

- **Xiaomi Pad 6S Pro** (codename **sheng**), HyperOS 1.0 `V816.0.8.0.UNXIDXM`, Android 14
- SecurityCenter `8.9.1-240321.1.1.pad` (versionCode 100891)
- LSPosed (juga kompatibel dengan Vector, fork LSPosed yang masih dirawat — keduanya memakai Xposed API klasik)

> ⚠️ Hook menyasar nama kelas hasil obfuscation (`cc.e`, `ke.i`) dari build SecurityCenter di atas. Update SecurityCenter/HyperOS bisa mengganti nama itu dan modul akan berhenti bekerja secara diam-diam (hanya mencatat log, tidak pernah membuat aplikasi crash). Laporan untuk perangkat/build lain sangat diterima.

## Syarat

- Tablet Xiaomi (atau HP yang entrinya disembunyikan) dengan MIUI/HyperOS
- Android 14 (minSdk 34 pada build ini)
- Framework Xposed yang berfungsi: LSPosed atau Vector
- Scope: `com.miui.securitycenter` (sudah dideklarasikan modul)

## Cara pasang

1. Unduh APK dari [Releases](../../releases).
2. Pasang.
3. Buka LSPosed/Vector Manager → Modules → aktifkan **Pad Power Mode Unlock** (scope `com.miui.securitycenter` seharusnya sudah tercentang otomatis).
4. Force stop SecurityCenter (atau cukup buka ulang halaman Baterai).
5. Buka Pengaturan → Baterai, dan pemilih mode lengkapnya kembali.

## Cara kerja

Dua hook, keduanya terverifikasi terhadap kode hasil decompile dan file resources dari build SecurityCenter target:

| Hook | Method asli | Efek |
| --- | --- | --- |
| `cc.e.f()` | `PowerSaverUtils.isSupportPerformanceMode()` | Menambahkan entri *Performance mode* (`string/pc_hidemode_performance_title`) |
| `ke.i.C(Context)` | Pemeriksaan dukungan super power | Menambahkan entri *Ultra battery saver* (`string/power_center_super_save_title_text`) |

Pemilihnya sendiri dibangun oleh `com.miui.powercenter.batteryhistory.y` (PowerFeatureViewHolder) di SecurityCenter — modul ini hanya membalik dua gerbang dukungan itu dan membiarkan UI Xiaomi sendiri yang bekerja.

## Build

Tanpa Gradle — proyek ini dibangun dengan shell script biasa memakai command-line tools Android SDK:

```bash
./build.sh
```

Script akan mengunduh Xposed API jar (khusus kompilasi) bila belum ada, mengompilasi resources dengan `aapt2`, mengompilasi dan men-dex source Java, lalu zipalign dan menandatangani APK dengan keystore lokal (`tools/release.keystore`, dibuat saat pertama kali jalan — simpan baik-baik, file ini sudah di-git-ignore).

## Lisensi

MIT — lihat [LICENSE](LICENSE).

## Kredit

Dibuat oleh [rvmeur](https://github.com/ryandxter), bermula dari rasa sebal karena halaman baterai tablet sendiri cuma menawarkan dua mode.
