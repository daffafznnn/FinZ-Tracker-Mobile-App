# FinZ Tracker

Aplikasi manajemen keuangan personal berbasis Android yang memungkinkan pengguna mengelola **pos keuangan** (anggaran per kategori) dan mencatat **pengeluaran** secara offline.

> **Tugas Ujian Akhir Semester — Pemrograman Mobile 1**
> Muhammad Daffa Fauzan · NIM 24552011140

---

## Daftar Isi

1. [Fitur Utama](#fitur-utama)
2. [Tech Stack](#tech-stack)
3. [Arsitektur](#arsitektur)
4. [Struktur Proyek](#struktur-proyek)
5. [Skema Database](#skema-database)
6. [Alur Navigasi Layar](#alur-navigasi-layar)
7. [Cara Menjalankan](#cara-menjalankan)
8. [Menjalankan Tests](#menjalankan-tests)
9. [Ringkasan Pengujian](#ringkasan-pengujian)
10. [Perubahan dari PRD v1](#perubahan-dari-prd-v1)

---

## Fitur Utama

| # | Fitur | Keterangan |
|---|-------|------------|
| 1 | **Dashboard Pos Keuangan** | Menampilkan semua pos beserta sisa saldo dan total saldo keseluruhan secara real-time |
| 2 | **Tambah / Edit Pos** | Form untuk membuat pos baru atau mengubah nama dan budget yang sudah ada |
| 3 | **Detail Pos & Riwayat** | Tap kartu pos → layar detail menampilkan saldo + daftar semua transaksi pos tersebut |
| 4 | **Catat Pengeluaran** | Mencatat nominal dan keterangan transaksi ke pos yang dipilih |
| 5 | **Swipe-Reveal Actions** | Geser kartu pos ke kiri → muncul tombol **Edit** dan **Hapus** (tidak langsung hapus) |
| 6 | **Hapus Transaksi Individual** | Swipe kiri pada item riwayat → dialog konfirmasi hapus transaksi tunggal |
| 7 | **Saldo Reaktif** | Sisa saldo dihitung ulang otomatis setiap ada perubahan data (Room Flow + SQL JOIN) |
| 8 | **Edge-to-Edge Layout** | Tampilan menyesuaikan layar notch, punch-hole, dan gesture navigation bar |
| 9 | **Format Rupiah Konsisten** | Angka tampil dalam format `Rp 1.500.000` (pemisah ribuan titik, tanpa desimal) |

---

## Tech Stack

| Komponen | Teknologi | Versi |
|----------|-----------|-------|
| Bahasa | Kotlin | via AGP 9 |
| Min Android | API 24 (Android 7.0 Nougat) | — |
| Target Android | API 36 | — |
| Arsitektur | MVVM + Repository Pattern | — |
| UI | XML Views + ViewBinding | — |
| Database | Room (SQLite) | KSP compiler |
| Async | Kotlin Coroutines + Flow | — |
| Navigation | Manual Intent (tanpa Navigation Component) | — |
| Build | Gradle KTS + AGP 9 | — |
| Unit Test | JUnit 4 + MockK + Turbine + Coroutines Test | — |
| Instrumented Test | Espresso + Room Testing | — |

---

## Arsitektur

Proyek mengikuti pola **MVVM (Model–View–ViewModel)** dengan satu Repository sebagai single source of truth.

```
┌─────────────────────────────────────────────────────────┐
│                        UI Layer                          │
│  Activity  ──observe──>  ViewModel (StateFlow)          │
│  Adapter   <──submitList──                               │
└────────────────────┬────────────────────────────────────┘
                     │ calls suspend fun / collect Flow
┌────────────────────▼────────────────────────────────────┐
│                   Repository Layer                       │
│  FinZRepository  (satu-satunya akses ke data)           │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│                    Data Layer (Room)                     │
│  PosDao  ──────────────────────┐                        │
│  TransaksiDao  ────────────────┤  FinZDatabase (SQLite) │
│                                └─> finz.db              │
└─────────────────────────────────────────────────────────┘
```

**Prinsip yang diterapkan:**

- **StateFlow** digunakan untuk semua UI state agar Activity tidak perlu tahu kapan data berubah — cukup `collect`.
- **Room Flow** memancarkan ulang data otomatis setiap ada perubahan tabel, sehingga saldo selalu sinkron tanpa polling manual.
- **DiffUtil** digunakan di semua RecyclerView Adapter (`PosAdapter` dan `TransaksiAdapter`) untuk update list yang efisien tanpa `notifyDataSetChanged()`.
- **ViewModelFactory** dibuat manual karena `DetailPosViewModel` memerlukan parameter `idPos` saat konstruksi.

---

## Struktur Proyek

```
app/src/main/java/com/example/finztracker/
│
├── FinZApplication.kt              # Inisialisasi database & repository (Application class)
│
├── data/
│   ├── local/
│   │   ├── FinZDatabase.kt         # Room database singleton (finz.db, version 1)
│   │   ├── dao/
│   │   │   ├── PosDao.kt           # CRUD pos + query saldo via LEFT JOIN
│   │   │   └── TransaksiDao.kt     # CRUD transaksi per pos
│   │   ├── entity/
│   │   │   ├── PosKeuangan.kt      # Tabel pos_keuangan
│   │   │   └── Transaksi.kt        # Tabel transaksi (FK → pos_keuangan, CASCADE DELETE)
│   │   └── model/
│   │       └── PosWithBalance.kt   # Data class hasil JOIN (bukan entity Room)
│   └── repository/
│       └── FinZRepository.kt       # Satu-satunya akses data untuk seluruh UI layer
│
├── di/
│   └── ViewModelFactory.kt         # Generic factory untuk ViewModel dengan Repository
│
├── ui/
│   ├── common/
│   │   └── FormResult.kt           # Sealed class: Success | Error | Idle
│   ├── dashboard/
│   │   ├── DashboardActivity.kt    # Layar utama: daftar pos + total saldo + swipe actions
│   │   ├── DashboardViewModel.kt
│   │   ├── DashboardUiState.kt
│   │   └── PosAdapter.kt           # ListAdapter + open/close state untuk swipe-reveal
│   ├── detailpos/
│   │   ├── DetailPosActivity.kt    # Layar detail: saldo pos + riwayat transaksi
│   │   ├── DetailPosViewModel.kt   # combine() dua Flow: pos + transaksi
│   │   ├── DetailPosUiState.kt
│   │   ├── DetailPosViewModelFactory.kt  # Factory khusus: butuh parameter idPos
│   │   └── TransaksiAdapter.kt     # ListAdapter riwayat transaksi
│   ├── formpos/
│   │   ├── FormPosActivity.kt      # Form tambah/edit pos
│   │   └── FormPosViewModel.kt
│   └── formtransaksi/
│       ├── FormTransaksiActivity.kt # Form catat pengeluaran (spinner pos)
│       └── FormTransaksiViewModel.kt
│
└── util/
    └── CurrencyFormatter.kt        # Format Rupiah: "Rp 1.500.000"
```

---

## Skema Database

Database SQLite dengan nama file **`finz.db`**, Room version `1`.

### Tabel `pos_keuangan`

| Kolom | Tipe | Keterangan |
|-------|------|------------|
| `id_pos` | INTEGER (PK, autoincrement) | Identifier unik pos |
| `nama_pos` | TEXT | Nama pos (mis. "Transport", "Jajan") |
| `budget_awal` | REAL | Budget awal yang dialokasikan |

### Tabel `transaksi`

| Kolom | Tipe | Keterangan |
|-------|------|------------|
| `id_transaksi` | INTEGER (PK, autoincrement) | Identifier unik transaksi |
| `id_pos` | INTEGER (FK) | Referensi ke `pos_keuangan.id_pos` |
| `nominal_keluar` | REAL | Nominal pengeluaran |
| `keterangan` | TEXT | Catatan transaksi (boleh kosong) |

**Relasi:** `pos_keuangan` ←(1:N)→ `transaksi`
**Cascade Delete:** menghapus pos otomatis menghapus semua transaksinya.

### Kalkulasi Saldo (Real-Time SQL)

`sisa_saldo` **tidak disimpan** di database — dihitung ulang setiap query via SQL:

```sql
SELECT p.id_pos, p.nama_pos, p.budget_awal,
       (p.budget_awal - IFNULL(SUM(t.nominal_keluar), 0)) AS sisa_saldo
FROM pos_keuangan p
LEFT JOIN transaksi t ON p.id_pos = t.id_pos
GROUP BY p.id_pos
```

Ini memastikan saldo selalu akurat tanpa risiko data tidak konsisten.

---

## Alur Navigasi Layar

```
┌─────────────────────────────────────┐
│         DashboardActivity           │
│                                     │
│  [Kartu Pos] ──tap──────────────────┼──► DetailPosActivity
│              ──swipe kiri──►        │
│                 [Edit]  ────────────┼──► FormPosActivity (mode edit)
│                 [Hapus] ──dialog──► │    (hapus pos + cascade transaksi)
│                                     │
│  [FAB +]   ─────────────────────────┼──► FormPosActivity (mode tambah)
└─────────────────────────────────────┘

┌─────────────────────────────────────┐
│         DetailPosActivity           │
│  Menampilkan: Nama Pos, Sisa Saldo, │
│  Budget Awal, Riwayat Pengeluaran   │
│                                     │
│  [Item Riwayat] ──swipe kiri──►     │
│                   dialog konfirmasi │    (hapus 1 transaksi)
│                                     │
│  [FAB +]   ─────────────────────────┼──► FormTransaksiActivity
│  [← Back]  ─────────────────────────┼──► DashboardActivity
└─────────────────────────────────────┘

┌─────────────────────────────────────┐
│        FormTransaksiActivity        │
│  Spinner: pilih pos                 │
│  Input: nominal, keterangan         │
│  [Simpan] → finish() → kembali      │
└─────────────────────────────────────┘

┌─────────────────────────────────────┐
│          FormPosActivity            │
│  Input: nama pos, budget awal       │
│  [Simpan] → finish() → kembali      │
└─────────────────────────────────────┘
```

---

## Cara Menjalankan

### Persyaratan

- **Android Studio** Ladybug (2024.2) atau lebih baru
- **JDK 11** (dikonfigurasi di `compileOptions`)
- **Emulator atau perangkat fisik** dengan Android 7.0+ (API 24)

> Untuk menjalankan Instrumented Test (Espresso + Room), gunakan emulator API 37 yang memiliki Google APIs karena ada dependency `espresso-contrib`.

### Langkah Menjalankan

```bash
# Clone / buka project di Android Studio
# lalu sync Gradle

# Build APK debug
./gradlew assembleDebug

# Install dan jalankan di perangkat/emulator yang terhubung
./gradlew installDebug
```

Atau gunakan tombol **Run ▶** di Android Studio.

---

## Menjalankan Tests

### Unit Tests (JVM — tidak perlu emulator)

```bash
./gradlew test
```

Output laporan HTML tersedia di:
```
app/build/reports/tests/testDebugUnitTest/index.html
```

### Instrumented Tests (perlu emulator/perangkat)

```bash
# Pastikan emulator berjalan atau perangkat terhubung via USB
./gradlew connectedDebugAndroidTest
```

Output laporan tersedia di:
```
app/build/reports/androidTests/connected/index.html
```

---

## Ringkasan Pengujian

### Unit Tests — `src/test/` (JVM)

| File | Skenario yang Diuji |
|------|---------------------|
| `DashboardViewModelTest` (3 test) | Mapping data dari repository ke UiState, kalkulasi total saldo, trigger hapus pos |
| `FormPosViewModelTest` (6 test) | Validasi nama kosong, budget negatif, alur tambah baru, alur edit, prefill data |
| `FormTransaksiViewModelTest` (3 test) | Validasi nominal nol, nominal negatif, alur pencatatan transaksi berhasil |

### Instrumented Tests — `src/androidTest/` (perlu emulator)

| File | Skenario yang Diuji |
|------|---------------------|
| `PosDaoTest` (5 test) | Insert, update, delete, query saldo via JOIN, query by ID |
| `FinZRepositoryTest` (6 test) | tambahPos, updatePos, hapusPos, catatTransaksi, hapusTransaksi, observeTotalSaldo |
| `DashboardE2ETest` (9 test) | FAB → FormPos, empty state, tambah pos end-to-end, tap pos → DetailPos, catat transaksi → saldo berkurang, swipe reveal tombol aksi, swipe-delete dengan konfirmasi, swipe edit → FormPos prefill, happy path lengkap |

**Total: 12 unit tests + 20 instrumented tests = 32 test case**

## Catatan Implementasi

- **`sisa_saldo` negatif** ditampilkan dengan warna merah (`#DC2626`) di Dashboard dan Detail Pos — indikator anggaran terlampaui.
- **`FormTransaksiActivity`** menerima `EXTRA_ID_POS` dari `DetailPosActivity` untuk pre-select spinner pos secara otomatis.
- **Swipe-reveal** diimplementasikan murni dengan `ItemTouchHelper` tanpa library pihak ketiga: `onChildDraw` hanya menggeser `cardFront` (bukan `itemView`), `onSwiped` memanggil `notifyItemChanged()` untuk membatalkan animasi dismiss default.
- **`DetailPosViewModel`** menggunakan `combine()` dari dua Flow Room untuk menggabungkan data pos dan daftar transaksi menjadi satu `UiState` yang koheren.
