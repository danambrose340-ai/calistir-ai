# Marketing kit

All assets are generated from the real app goldens, six-theme, 320–480 dp.
Nothing here uses invented metrics; copy stays inside `docs/manual/claims-matrix.md`.

## Assets

- `screens/` — nine real screen captures (WIRE + HIGH_CONTRAST), 960 × 1600,
  named by story beat. Safe to crop; keep the frame brackets when composing.
- `calistir-ad-1080x1920.mp4` — 12 s vertical ad, H.264, 24 fps, silent.
- `calistir-ad-540x960.gif` — same cut for chat/WhatsApp status.
- `ad/poster-1080x1920.png` — poster / first-frame still.
- `ad/frames/` — PNG sequence (rebuildable, git-ignored).

- `demo/index.html` — self-contained preview page (open in a browser).

## Rebuild

```sh
python3 marketing/make_ad.py
cd marketing/ad
ffmpeg -y -framerate 24 -i frames/%04d.png -c:v libx264 -pix_fmt yuv420p -crf 20 \
  -movflags +faststart ../calistir-ad-1080x1920.mp4
```

Screens come from `./gradlew :test:screenshot:recordRoborazziDebug`, then copy
the `route_*_480` goldens into `marketing/screens/`.

## Brand rules in the cut

Ink ground, amber action, cyan motion, crimson alarm, mono only, 2 px radius,
no emoji, no music claims. Wordmark is CALISTIR AI with AI dimmed.
