"""
TanyaLinux — AI rancang jawapan (Google Gemini)
Dijalankan oleh GitHub Actions bila:
  1. Soalan baru masuk (Issue baru dengan penanda <!-- tanyalinux -->)
  2. Pemilik repo komen "/ai ..." pada Issue (cth: "/ai buat lebih ringkas untuk Shorts")
AI akan komen pelan jawapan: struktur video + arahan terminal.
"""
import json
import os
import sys
import urllib.request
import urllib.error

TOKEN = os.environ["GITHUB_TOKEN"]
REPO = os.environ["GITHUB_REPOSITORY"]
EVENT = json.load(open(os.environ["GITHUB_EVENT_PATH"], encoding="utf-8"))
GEMINI_KEY = os.environ.get("GEMINI_API_KEY", "").strip()
MODELS = [m.strip() for m in os.environ.get("MODEL", "gemini-flash-latest,gemini-3.8-flash,gemini-3.6-flash,gemini-3.5-flash-lite,gemini-flash-lite-latest").split(",") if m.strip()]

SISTEM = """Anda pembantu kepada Abang Mie, pembuat video tutorial Linux di YouTube/TikTok.
Abang Mie menjawab soalan viewer melalui video, menunjukkan langkah guna TERMINAL.
Tugas anda: sediakan PELAN JAWAPAN dalam Bahasa Melayu yang santai tetapi tepat, format Markdown, ikut susunan ini:

## 1. Faham soalan
Ringkaskan masalah viewer dalam 1-2 ayat. Jika distro tidak dinyatakan, anggap Ubuntu/Debian dan nyatakan andaian itu.

## 2. Cadangan tajuk video
3 tajuk pendek yang menarik.

## 3. Struktur video
Senarai babak dengan anggaran masa (cth 0:00 Intro, 0:20 ...). Jumlah 3-8 minit kecuali soalan sangat mudah.

## 4. Langkah terminal
Setiap langkah: satu ayat penerangan, kemudian blok ```bash``` dengan arahan sebenar, kemudian apa output yang dijangka.
Jika arahan berbeza antara distro, beri versi apt (Ubuntu/Mint/Debian), dnf (Fedora) dan pacman (Arch).

## 5. Amaran
Risiko penting (sudo, rm, ubah fail sistem, buat backup dulu). Tulis "Tiada risiko besar" jika tiada.

## 6. Cara semak berjaya
Arahan untuk sahkan masalah selesai.

## 7. Skrip pembuka (15 saat)
Ayat pembuka video yang boleh dibaca terus, sebut nombor tiket soalan.

## 8. Soalan susulan untuk viewer
Hanya jika soalan kabur; jika jelas tulis "Tiada".

Jangan reka arahan atau pakej yang tidak wujud. Jika tidak pasti, katakan perlu disemak."""


def api(url, data=None, method=None, accept="application/vnd.github+json"):
    req = urllib.request.Request(
        url,
        data=json.dumps(data).encode() if data is not None else None,
        method=method or ("POST" if data is not None else "GET"),
        headers={
            "Authorization": f"Bearer {TOKEN}",
            "Accept": accept,
            "Content-Type": "application/json",
            "User-Agent": "TanyaLinux-AI",
        },
    )
    with urllib.request.urlopen(req, timeout=180) as r:
        teks = r.read().decode("utf-8", "replace")
        try:
            return json.loads(teks or "{}")
        except json.JSONDecodeError:
            raise RuntimeError(f"Jawapan bukan JSON (HTTP {r.status}, {r.headers.get('Content-Type')}): {teks[:300]!r}")


def tanya_ai(mesej):
    if not GEMINI_KEY:
        raise SystemExit("GEMINI_API_KEY belum ditetapkan dalam Settings > Secrets and variables > Actions.")
    sistem = "\n".join(m["content"] for m in mesej if m["role"] == "system")
    pengguna = "\n".join(m["content"] for m in mesej if m["role"] == "user")
    badan = {
        "systemInstruction": {"parts": [{"text": sistem}]},
        "contents": [{"role": "user", "parts": [{"text": pengguna}]}],
        "generationConfig": {"temperature": 0.4},
    }
    ralat = ""
    for model in MODELS:
        req = urllib.request.Request(
            f"https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent",
            data=json.dumps(badan).encode(), method="POST",
            headers={"Content-Type": "application/json", "x-goog-api-key": GEMINI_KEY},
        )
        try:
            with urllib.request.urlopen(req, timeout=180) as r:
                res = json.loads(r.read().decode("utf-8", "replace"))
            teks = "".join(p.get("text", "") for p in res["candidates"][0]["content"]["parts"] if not p.get("thought"))
            if teks.strip():
                return teks, model
            ralat = f"{model}: jawapan kosong"
        except urllib.error.HTTPError as e:
            ralat = f"{model}: HTTP {e.code} {e.read().decode()[:300]}"
        except Exception as e:  # noqa
            ralat = f"{model}: {e}"
        print("Cuba model lain —", ralat)
    raise SystemExit("Semua model gagal. " + ralat)


if "issue" in EVENT:
    issue = EVENT["issue"]
else:  # dijalankan manual (workflow_dispatch) dengan nombor Issue
    issue = api(f"https://api.github.com/repos/{REPO}/issues/{EVENT['inputs']['nombor']}")
nombor = issue["number"]
arahan_tambahan = ""
if "comment" in EVENT:
    arahan_tambahan = EVENT["comment"]["body"].strip()[3:].strip()

pengguna = f"Nombor tiket: #{nombor}\nTajuk: {issue['title']}\n\n{issue.get('body') or ''}"
if arahan_tambahan:
    pengguna += f"\n\nARAHAN TAMBAHAN DARI ABANG MIE (utamakan ini): {arahan_tambahan}"

jawapan, model = tanya_ai([
    {"role": "system", "content": SISTEM},
    {"role": "user", "content": pengguna},
])

kepala = "## 🤖 Pelan jawapan AI" + (f" (diubah: _{arahan_tambahan}_)" if arahan_tambahan else "")
kaki = (f"\n\n---\n<sub>Dijana oleh Google Gemini (`{model}`). Semak semula arahan sebelum rakam. "
        f"Nak versi lain? Komen `/ai` diikuti arahan anda, cth `/ai buat versi Shorts 60 saat`.</sub>")

api(f"https://api.github.com/repos/{REPO}/issues/{nombor}/comments", {"body": f"{kepala}\n\n{jawapan}{kaki}"})
print(f"Pelan jawapan dikomen pada #{nombor} guna {model}")
