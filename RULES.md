# 📜 Peraturan & Alur Kerja Tim — Maze Escape (ES234317)

Dokumen ini berisi aturan kolaborasi Git dan pembagian tugas agar pengerjaan Final Project berjalan lancar tanpa _code conflict_.

---

## 👥 1. Pembagian Tugas (3 Anggota)

Agar tidak mengedit file inti secara bersamaan, tugas dibagi berdasarkan modul pada spesifikasi:

| Anggota | Nama                            | Task  | File             | Tanggung jawab                                                             |
| ------- | ------------------------------- | ----- | ---------------- | -------------------------------------------------------------------------- |
| 1       | _Jonathan J. S. Pamunsu_        | **A** | `Maze.java`      | `Maze.neighbours`: logika tetangga/jalur sah pada grid                     |
| 2       | _Muhammad Fauzy Setia Nugraha_  | **B** | `GameState.java` | `GameState.move`: perpindahan pemain & penghitung langkah                  |
| 3       | _I Made Agastya Dwiva Kriswana_ | **C** | `BfsFinder.java` | `BfsFinder.path`: algoritma BFS untuk hint / jalur terpendek               |
| Semua   | —                               | **D** | (menyesuaikan)   | Satu fitur tambahan, dikerjakan bersama setelah Task A, B, dan C lulus uji |

### Urutan ketergantungan

- **Task C bergantung pada Task A**, karena BFS memanggil `Maze.neighbours`. Task B juga memakai `neighbours` untuk memvalidasi langkah.
- Karena itu urutan _merge_ ke `main` adalah **A → B → C → D**.
- Anggota 2 dan 3 boleh mulai mengerjakan logikanya lebih dulu, tetapi baru bisa lulus `Checks milestones` penuh setelah Task A masuk ke `main`. Setelah A di-merge, ambil perubahan terbaru (lihat bagian 2, langkah 4).
- Pengecekan `milestones` memeriksa A dan B lebih dulu sebelum sampai ke bagian BFS.

---

## 🌿 2. Aturan Git & Branching

1. **DILARANG push langsung ke branch `main`.** Branch `main` hanya berisi kode yang sudah jadi dan bebas error.
2. **Buat branch baru untuk setiap tugas.** Format nama branch:

   | Tugas  | Nama branch        |
   | ------ | ------------------ |
   | Task A | `task-a-maze`      |
   | Task B | `task-b-gamestate` |
   | Task C | `task-c-bfs`       |
   | Task D | `fitur-tambahan`   |

3. **Selalu pull sebelum mulai ngoding:**
   ```bash
   git checkout main
   git pull origin main
   git checkout -b task-a-maze      # ganti sesuai tugas masing-masing
   ```
4. **Ambil perubahan terbaru dari `main` saat dikerjakan lama** (misalnya setelah Task A di-merge):
   ```bash
   git checkout main
   git pull origin main
   git checkout nama-branch-kamu
   git merge main
   ```
   Jika muncul conflict, selesaikan di komputer sendiri dan jangan di GitHub. Tanyakan ke grup jika ragu.
5. **Gunakan Pull Request (PR) untuk menggabungkan kode:**
   - Setelah selesai, lakukan `git push origin nama-branch-kamu`, lalu buat Pull Request ke branch `main` milik **repo kelompok (`MFauzyy-911/ES234317-DSA-26-FinalProject`)**.
   - Pastikan **base repository** mengarah ke **repo kelompok**, bukan ke repo asli dosen (cakshon).
   - **Minimal 1 anggota lain wajib me-review** sebelum klik **Merge**.
   - Penulis PR tidak boleh meng-merge PR miliknya tanpa persetujuan reviewer.

---

## ⚠️ 3. Aturan File Rawan Conflict & Build

### Jangan commit folder `out/` atau file `.class`

Pastikan hasil compile dan konfigurasi IDE sudah masuk `.gitignore`:

```gitignore
out/
*.class
.idea/
.vscode/
*.iml
```

Jika file tersebut sudah terlanjur ter-commit, hapus dari tracking (file lokal tetap ada):

```bash
git rm -r --cached out/ .idea/ .vscode/
```

### Wajib lapor grup jika mengubah `sources.txt` atau `Checks.java`

- Jika menambah file `.java` baru, tambahkan path-nya di **baris paling bawah** `sources.txt`.
- **Kabari di grup sebelum merge** jika ada perubahan pada `sources.txt` atau `test/maze/Checks.java`. Kedua file ini paling sering bentrok karena diedit banyak orang.
- Jika menambah test case, tambahkan sebagai method baru di bagian bawah `Checks.java` dan jangan mengubah method milik anggota lain.

### Wajib lolos pengecekan sebelum PR

Sebelum membuat Pull Request, pastikan kode bisa di-compile tanpa error dan lulus milestone sampai bagianmu:

```bash
javac -encoding UTF-8 --release 17 -d out "@sources.txt"
java -cp out maze.Checks milestones
```

Tulis hasilnya (lolos / bagian yang gagal) di deskripsi PR.

### Checklist PR

- [ ] Branch berasal dari `main` terbaru
- [ ] Compile tanpa error (`javac ...`)
- [ ] `Checks milestones` lulus sampai bagian saya
- [ ] Tidak ada file `out/`, `.class`, `.idea/`, `.vscode/` di dalam commit
- [ ] Perubahan `sources.txt` / `Checks.java` (jika ada) sudah dikabari ke grup
- [ ] Base repository mengarah ke repo kelompok
- [ ] Sudah ada minimal 1 reviewer

---

## 💬 4. Format Pesan Commit

Gunakan pesan commit yang jelas agar mudah dilacak:

| Awalan  | Kegunaan                  | Contoh                                         |
| ------- | ------------------------- | ---------------------------------------------- |
| `feat:` | fitur / implementasi baru | `feat: implementasi Maze.neighbours`           |
| `fix:`  | perbaikan bug             | `fix: perbaiki batas grid pada GameState.move` |
| `test:` | menambah / mengubah test  | `test: tambah test case BFS di Checks.java`    |
| `docs:` | dokumentasi               | `docs: update sources.txt dan panduan`         |

Satu commit sebaiknya berisi satu perubahan yang utuh. Hindari pesan seperti `update` atau `fix bug`.

---

## 🧾 5. Catatan untuk Pengumpulan

Agar penilaian "Team delivery" aman, siapkan hal berikut sebelum batas waktu:

- **URL repository dan commit hash** final dikumpulkan bersama design note dua halaman.
- **Perintah build/run/test** tercantum di `README.md`.
- **Verifikasi checkout baru:** satu anggota meng-clone repo dari nol, lalu menjalankan `javac`, `Checks milestones`, dan `MazeApp` untuk memastikan semuanya jalan.
- **Kontribusi anggota** dicatat di design note halaman 2. Isi tabel di bawah dan perbarui seiring pengerjaan.
- **Penjelasan individu:** setiap anggota harus bisa menjelaskan satu keputusan kode miliknya saat demo dan menyebutkan test yang akan menangkap kesalahan di bagian itu.

### Log kontribusi

| Anggota                         | Task / bagian                     | Test yang menjaga bagian ini                                                | Catatan                                                 |
| ------------------------------- | --------------------------------- | --------------------------------------------------------------------------- | ------------------------------------------------------- |
| _Jonathan J. S. Pamunsu_        | Task A, `Maze.neighbours`         | `neighbourModel()`, cek "A: neighbours"                                     | Sudut, dinding, luar batas, urutan arah, jalur dua arah |
| _Muhammad Fauzy Setia Nugraha_  | Task B, `GameState.move`          | `movementCases()`, cek "B: wall leaves state unchanged" dan "B: legal move" | Dinding, diagonal, lompat, menang, restart              |
| _I Made Agastya Dwiva Kriswana_ | Task C, `BfsFinder.path`          | cek "C: four-step detour" di `main()`                                       | Jalur terpendek memutari dinding                        |
| Semua                           | Task D, fitur tambahan + playtest | Playtest manual (belum ada test otomatis)                                   | Battle, hint, pilih pesawat, suara, pop-up              |
