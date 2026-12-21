# Contributing to NGL Open

Thanks for checking out NGL Open! Contributions, bug reports, and feature ideas are always welcome.

## Project Layout

- `android/` — Native Android app built with Kotlin, Jetpack Compose, Material 3, and OkHttp.
- `backend/` — Self-hosted Node.js + Express web form and REST API (`server.js`).
- `render.yaml` — One-click Render.com Blueprint configuration.

## Running Locally

### Backend
```bash
cd backend
npm install
npm test
npm start
```

### Android
```bash
cd android
gradle testDebugUnitTest assembleDebug
```

## Submitting a Pull Request

1. Fork the repository and create a branch from `main`.
2. Make sure `npm test` (in `backend/`) and `gradle testDebugUnitTest` (in `android/`) pass.
3. Open a pull request describing what you changed and why.
