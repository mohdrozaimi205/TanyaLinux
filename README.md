# TanyaLinux

Viewer hantar soalan Linux (web app atau APK) → soalan jadi **GitHub Issue** → awak dapat **notifikasi** (app GitHub + ntfy) → **AI (GitHub Models)** komen pelan jawapan: tajuk video, struktur video dan arahan terminal.

```
Web app / APK ──► Cloudflare Worker ──► GitHub Issue ──► GitHub Actions + AI ──► komen "Pelan jawapan AI"
                         └──► ntfy (notifikasi segera)
```

## Isi folder
| Folder / fail | Fungsi |
|---|---|
| `web/` | Web app soalan (PWA), diterbitkan ke GitHub Pages |
| `web/config.json` | **Satu-satunya tempat** letak link Worker (web & APK baca dari sini) |
| `worker/worker.js` | Kod Cloudflare Worker (tampal dalam Cloudflare) |
| `app/` | Projek Android Studio (APK) |
| `scripts/ai_rancang.py` | Skrip AI rancang jawapan |
| `.github/workflows/` | Bina APK, terbit web, AI automatik |

## Langkah pemasangan (sekali sahaja)

### 1. Simpan projek
Extract zip ke `D:\Projek Android Studio Apps\TanyaLinux`.

### 2. Buat repo GitHub
1. Buka **github.com/new**
2. Repository name: `TanyaLinux` · pilih **Public** · tekan **Create repository**
3. Tekan link **uploading an existing file**
4. Buka folder `D:\Projek Android Studio Apps\TanyaLinux`, pilih **semua** isi (Ctrl+A) termasuk folder `.github`, seret ke halaman GitHub
5. Tekan **Commit changes**

### 3. Hidupkan web app (GitHub Pages)
1. Dalam repo: **Settings → Pages**
2. Bahagian *Source*: pilih **GitHub Actions**
3. Tab **Actions** → **Terbit web app (GitHub Pages)** → **Run workflow**
4. Link web app: `https://mohdrozaimi205.github.io/TanyaLinux/`

### 4. Buat token GitHub (untuk Worker)
1. Buka **github.com/settings/personal-access-tokens/new**
2. Token name: `TanyaLinux Worker` · Expiration: pilih 1 tahun
3. Repository access: **Only select repositories** → `TanyaLinux`
4. Permissions → Repository permissions → **Issues: Read and write**
5. **Generate token** → salin token (sekali sahaja ditunjuk)

### 5. Cloudflare Worker
1. Daftar percuma di **dash.cloudflare.com**
2. **Workers & Pages → Create → Create Worker** → nama `tanyalinux` → **Deploy**
3. **Edit code** → padam semua kod → tampal isi `worker/worker.js` → **Deploy**
4. **Settings → Variables and Secrets → Add**:
   - `GITHUB_TOKEN` · jenis **Secret** · token dari langkah 4
   - `GITHUB_REPO` · jenis Text · `mohdrozaimi205/TanyaLinux`
   - `NTFY_TOPIC` · jenis Text · nama rahsia, cth `tanyalinux-abangmie-8k2q`
5. Salin link Worker, cth `https://tanyalinux.NAMA-AKAUN.workers.dev`

### 6. Sambung web & APK ke Worker
1. Dalam repo GitHub buka `web/config.json` → ikon pensel ✏️
2. Ganti `GANTI-DENGAN-LINK-WORKER-ANDA` dengan link Worker → **Commit changes**
3. Tunggu 1 minit, web app terus berfungsi. APK pun ikut link yang sama.

### 7. Notifikasi
- **ntfy**: pasang app *ntfy* dari Play Store → tekan **+** → taip nama topik yang sama dengan `NTFY_TOPIC` → **Subscribe**
- **App GitHub**: pasang app *GitHub* → buka repo TanyaLinux → **Watch → All Activity** → hidupkan notifikasi app

### 8. APK
Tab **Actions** → **Build APK** → **Run workflow**. Siap ±5 minit di **Releases** (sebelah kanan repo) → muat turun `.apk`.

## Cara guna AI
- Setiap soalan baru, AI komen **Pelan jawapan AI** dalam Issue (±1 minit).
- Nak versi lain? Komen dalam Issue: `/ai buat versi Shorts 60 saat` atau `/ai fokus Linux Mint sahaja`.
- Lepas siap video, tutup Issue (**Close issue**) dan boleh letak link video dalam komen.

## Nota
- Repo Public, jadi soalan boleh dilihat orang lain (nama panggilan sahaja, tiada email).
- Tukar model AI: dalam `.github/workflows/ai-rancang.yml` tambah `MODEL: openai/gpt-4o-mini` di bawah `env:`.
