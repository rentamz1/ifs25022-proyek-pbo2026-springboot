# ifs25022-proyek-pbo2026-springboot

## Konfigurasi AI saat deployment

Aplikasi membaca konfigurasi AI dari environment server:

- `OPENAI_ENDPOINT` (opsional; default: `https://delcom.org/api/v1`)
- `OPENAI_KEY` (wajib)
- `OPENAI_MODEL` (wajib)

Atur `OPENAI_KEY` dan `OPENAI_MODEL` pada environment layanan hosting
(serta `OPENAI_ENDPOINT` jika memakai endpoint selain default), lalu deploy ulang
aplikasi. File `.env` lokal sengaja diabaikan Git dan tidak disertakan
dalam artefak deployment; jangan memasukkan API key ke source code atau ZIP/JAR.
Jika AI tidak dikonfigurasi, fitur AI akan menampilkan pesan konfigurasi alih-alih
mencoba koneksi dengan kredensial contoh.

