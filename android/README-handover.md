# APK wrapper — where the files go

In the Media-Trend repo (the one that serves media-trend.github.io):

1. Copy the whole `android/` folder to the repo root as `android/`.
2. Copy `android/.github/workflows/build-worker-apk.yml` to the repo root as
   `.github/workflows/build-worker-apk.yml` (GitHub only runs workflows from the repo root `.github/workflows/`).
3. Commit and push. The workflow runs by itself (and can be started from the Actions tab).
4. When it finishes, the APK is attached to a release tagged `worker-apk-<n>`:
   `https://github.com/<owner>/<repo>/releases/download/worker-apk-<n>/daftar-worker.apk`
   and also uploaded as the artifact `daftar-worker-apk`.

Notes:
- Debug-signed APK, so it installs directly (unknown sources). Free GitHub runners, no paid service, no keystore needed.
- The worker app HTML is bundled at `android/app/src/main/assets/index.html` — it runs with no internet and syncs when a connection appears.
- First open asks for the personal link once, saves it on the phone, and every later open goes straight to his day.
- To ship a new version of the worker app: replace `android/app/src/main/assets/index.html` and push.
