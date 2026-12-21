<p align="center">
  <img src="docs/images/hero-banner.png" alt="NGL Open Hero Banner" width="100%" />
</p>

<h1 align="center">NGL Open</h1>

<p align="center">
  <strong>An open-source, self-hosted anonymous Q&amp;A Android app &amp; Node.js backend — built so every game mode, theme, and sender hint is free forever.</strong>
</p>

<p align="center">
  <a href="https://github.com/gittub67/ngl-open/releases"><img src="https://img.shields.io/badge/Release-v1.0.0-EC4899?style=for-the-badge" alt="Release v1.0.0" /></a>
  <a href="https://github.com/gittub67/ngl-open/raw/main/releases/ngl-open-v1.0.0.apk"><img src="https://img.shields.io/badge/Download-APK%20(17%20MB)-111827?style=for-the-badge&logo=android" alt="Download APK" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-10B981?style=for-the-badge" alt="MIT License" /></a>
  <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=for-the-badge&logo=kotlin" alt="Kotlin & Jetpack Compose" />
</p>

---

## Why I Built This

If you have ever shared an anonymous Q&A link on your Instagram or Snapchat story, you probably know how frustrating it feels when half the fun prompts are locked behind a weekly subscription, or when you have to pay just to peek at basic sender hints.

I built **NGL Open** as a personal, open-source alternative where **everything is unlocked from day one**. There are no paywalls, no message caps, and no fake "team" filler messages. You get a clean native Android app written in Kotlin and Jetpack Compose, paired with a lightweight Node.js backend you can host for free on Render.com (or run offline in demo mode whenever you want to test ideas).

---

## What NGL Open Does

<p align="center">
  <img src="docs/images/features-showcase.png" alt="NGL Open Features Showcase" width="100%" />
</p>

- **All 9 Game Modes Unlocked:** Switch freely between *Ask Me Anything*, *3 Words to Describe Me*, *Confessions*, *Never Have I Ever*, *Who's Your Crush?*, *Hot Takes*, *Roast Me*, *Compliments*, and *Truth or Dare* — or type your own custom prompt and roll the dice for ideas.
- **1080×1920 Story Card Generator:** Customize your card with 6 gradient themes and export crisp PNG cards directly to Instagram, Snapchat, WhatsApp, or Android's share sheet.
- **Unlimited Inbox & Free Sender Hints:** Every incoming message lands in your inbox as a sealed `💌` envelope. Tap to open and view **"Who Sent This?"** hints (device model, OS, browser/in-app client, approximate region, timezone, and sender hash) at zero cost.
- **Reply & Share Cards:** Write a reply to any question and render a combined Q&A Story card ready to post.
- **Safety First:** Add custom **Hidden Words** to automatically filter out unwanted messages, or **Block** repeat senders by their sender hash.
- **Built-in Simulator + Cloud Sync:** Works out of the box with the live Render backend (`https://ngl-open-backend.onrender.com`), or switch to **Offline / Demo Mode** in the **Safety** tab to test locally.

---

## How It Works

<p align="center">
  <img src="docs/images/architecture-flow.png" alt="NGL Open Architecture Flow" width="100%" />
</p>

1. **You share your link** (`https://<your-server>/<username>/<gameId>`) from the **Play** tab.
2. **Friends open the link** in any mobile or desktop browser — no app install or login needed — and submit an anonymous message.
3. **The Node.js backend** extracts non-invasive device/OS/browser/timezone hints, enforces your hidden-word and block lists, and serves the messages to your **Android Inbox**.

---

## Download the Android App

Grab the pre-built APK directly on your phone (Android 8.0+ / API 26+):

- **[Download `ngl-open-v1.0.0.apk`](https://github.com/gittub67/ngl-open/raw/main/releases/ngl-open-v1.0.0.apk)** (also linked on the **[Releases](https://github.com/gittub67/ngl-open/releases)** page)

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Android App** | Kotlin 2.0, Jetpack Compose, Material 3, OkHttp 4, Coroutines |
| **Story Card Export** | Android Canvas + `FileProvider` (1080×1920 PNG) |
| **Backend Server** | Node.js 22, Express 4, JSON persistence |
| **Cloud Hosting** | Render.com (`render.yaml` Blueprint, Free tier) |

---

## Quick Start (Self-Hosting & Local Development)

### 1. Deploy Your Own Backend on Render (Free)
Fork this repo and click **New + → Blueprint** on [render.com](https://render.com) — Render automatically detects [`render.yaml`](render.yaml) and deploys `backend/` for free. Then paste your `https://...onrender.com` URL into the app's **Safety** tab.

### 2. Run the Backend Locally
```bash
cd backend
npm install
npm test
npm start
```

### 3. Build the Android APK
```bash
cd android
gradle testDebugUnitTest assembleDebug
```
The compiled APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`.

---

## Contributing & License

Contributions are welcome — see [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.
Licensed under the [MIT License](LICENSE).
