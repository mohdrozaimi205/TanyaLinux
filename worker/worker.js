/**
 * TanyaLinux — Cloudflare Worker
 * Terima soalan dari web app & APK → buat GitHub Issue → hantar notifikasi ntfy.
 *
 * Tetapan (Cloudflare → Worker → Settings → Variables and Secrets):
 *   GITHUB_TOKEN  (Secret)  token GitHub, kebenaran Issues: Read and write untuk repo TanyaLinux
 *   GITHUB_REPO   (Text)    mohdrozaimi205/TanyaLinux
 *   NTFY_TOPIC    (Text)    nama topik ntfy rahsia anda, cth: tanyalinux-abangmie-8k2q
 */

const PENANDA = "<!-- tanyalinux -->";

export default {
  async fetch(request, env) {
    const cors = {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "POST, GET, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type",
    };
    const json = (data, status = 200) =>
      new Response(JSON.stringify(data), { status, headers: { ...cors, "Content-Type": "application/json; charset=utf-8" } });

    if (request.method === "OPTIONS") return new Response(null, { status: 204, headers: cors });
    if (request.method === "GET") return json({ ok: true, khidmat: "TanyaLinux", status: "hidup" });
    if (request.method !== "POST") return json({ ok: false, ralat: "Kaedah tidak dibenarkan." }, 405);

    if (!env.GITHUB_TOKEN || !env.GITHUB_REPO) {
      return json({ ok: false, ralat: "Sistem belum siap ditetapkan." }, 500);
    }

    let d;
    try { d = await request.json(); } catch { return json({ ok: false, ralat: "Data tidak sah." }, 400); }

    const bersih = (v, max) => String(v ?? "").replace(/\r/g, "").trim().slice(0, max);
    const soalan = bersih(d.soalan, 2000);
    const nama = bersih(d.nama, 40).replace(/[<>@`]/g, "") || "Tanpa nama";
    const distro = bersih(d.distro, 30).replace(/[<>@`]/g, "") || "Tak dinyatakan";
    const sumber = d.sumber === "apk" ? "APK" : "Web";

    // Perangkap spam: medan tersembunyi diisi, atau borang dihantar terlalu laju (< 3 saat)
    if (d.website || (typeof d.ms === "number" && d.ms < 3000)) {
      return json({ ok: true, nombor: 0 });
    }
    if (soalan.length < 10) return json({ ok: false, ralat: "Soalan terlalu pendek." }, 400);

    // Elak @mention orang lain dalam GitHub
    const soalanSelamat = soalan.replace(/@/g, "@​");
    const ringkas = soalanSelamat.replace(/\s+/g, " ").slice(0, 70) + (soalanSelamat.length > 70 ? "…" : "");
    const masa = new Date().toLocaleString("ms-MY", { timeZone: "Asia/Kuala_Lumpur" });

    const body =
`${PENANDA}
### Soalan
${soalanSelamat}

---
| | |
|---|---|
| **Nama** | ${nama} |
| **Distro** | ${distro} |
| **Dari** | ${sumber} |
| **Masa** | ${masa} |`;

    const gh = await fetch(`https://api.github.com/repos/${env.GITHUB_REPO}/issues`, {
      method: "POST",
      headers: {
        "Authorization": `Bearer ${env.GITHUB_TOKEN}`,
        "Accept": "application/vnd.github+json",
        "User-Agent": "TanyaLinux-Worker",
        "Content-Type": "application/json",
      },
      body: JSON.stringify({ title: `[${distro}] ${ringkas}`, body }),
    });

    if (!gh.ok) {
      console.log("GitHub ralat", gh.status, await gh.text());
      return json({ ok: false, ralat: "Gagal menyimpan soalan. Cuba lagi sebentar." }, 502);
    }
    const issue = await gh.json();

    // Notifikasi segera ke telefon (app ntfy)
    if (env.NTFY_TOPIC) {
      try {
        await fetch(`https://ntfy.sh/${encodeURIComponent(env.NTFY_TOPIC)}`, {
          method: "POST",
          headers: {
            "Title": `Soalan baru #${issue.number} (${distro})`,
            "Tags": "penguin,question",
            "Click": issue.html_url,
          },
          body: `${nama}: ${soalan.slice(0, 300)}`,
        });
      } catch (e) { console.log("ntfy gagal", e); }
    }

    return json({ ok: true, nombor: issue.number });
  },
};
