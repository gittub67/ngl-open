import express from 'express';
import crypto from 'node:crypto';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
function resolveDataDir() {
  if (process.env.DATA_DIR) return process.env.DATA_DIR;
  const localDir = path.join(__dirname, 'data');
  try {
    fs.mkdirSync(localDir, { recursive: true });
    fs.accessSync(localDir, fs.constants.W_OK);
    return localDir;
  } catch {
    const tmpDir = '/tmp/ngl-open-data';
    fs.mkdirSync(tmpDir, { recursive: true });
    return tmpDir;
  }
}

const DATA_DIR = resolveDataDir();
const STORE_PATH = path.join(DATA_DIR, 'store.json');

const GAMES = {
  'ask-me-anything': { title: 'send me anonymous messages!', emoji: '💬' },
  'three-words': { title: '3 words to describe me', emoji: '✨' },
  'confessions': { title: 'tell me a secret / confession', emoji: '🤫' },
  'never-have-i-ever': { title: 'never have i ever...', emoji: '🙈' },
  'crush': { title: "who's your crush? (no cap)", emoji: '💘' },
  'hot-takes': { title: 'drop your unfiltered hot take', emoji: '🔥' },
  'roast-me': { title: 'roast me anonymously', emoji: '💀' },
  'compliments': { title: 'send me an honest compliment', emoji: '🥹' },
  'truth-or-dare': { title: 'ask me truth or give me a dare', emoji: '🎲' }
};

function loadStore() {
  if (!fs.existsSync(DATA_DIR)) {
    fs.mkdirSync(DATA_DIR, { recursive: true });
  }
  if (!fs.existsSync(STORE_PATH)) {
    return { users: {}, messages: [] };
  }
  try {
    return JSON.parse(fs.readFileSync(STORE_PATH, 'utf8'));
  } catch {
    return { users: {}, messages: [] };
  }
}

function saveStore(store) {
  if (!fs.existsSync(DATA_DIR)) {
    fs.mkdirSync(DATA_DIR, { recursive: true });
  }
  fs.writeFileSync(STORE_PATH, JSON.stringify(store, null, 2));
}

function normalizeUsername(raw) {
  return String(raw || '')
    .trim()
    .toLowerCase()
    .replace(/^@+/, '')
    .replace(/[^a-z0-9._-]/g, '')
    .slice(0, 32);
}

function parseUserAgent(ua = '') {
  const lower = ua.toLowerCase();
  let os = 'Unknown OS';
  if (lower.includes('android')) os = 'Android';
  else if (lower.includes('iphone') || lower.includes('ipad') || lower.includes('ios')) os = 'iOS';
  else if (lower.includes('windows')) os = 'Windows';
  else if (lower.includes('mac os') || lower.includes('macintosh')) os = 'macOS';
  else if (lower.includes('linux')) os = 'Linux';

  let browser = 'Web Browser';
  if (lower.includes('instagram')) browser = 'Instagram In-App';
  else if (lower.includes('snapchat')) browser = 'Snapchat In-App';
  else if (lower.includes('whatsapp')) browser = 'WhatsApp';
  else if (lower.includes('edg/')) browser = 'Edge';
  else if (lower.includes('chrome/') || lower.includes('crios/')) browser = 'Chrome';
  else if (lower.includes('firefox/') || lower.includes('fxios/')) browser = 'Firefox';
  else if (lower.includes('safari/')) browser = 'Safari';
  else if (lower.includes('okhttp')) browser = 'NGL Open App';

  let deviceHint = 'Mobile / Desktop';
  const androidMatch = ua.match(/Android\s+[\d.]+;\s*([^;)]+)/i);
  if (androidMatch && androidMatch[1]) {
    deviceHint = androidMatch[1].trim();
  } else if (lower.includes('iphone')) {
    deviceHint = 'iPhone';
  } else if (lower.includes('ipad')) {
    deviceHint = 'iPad';
  } else if (lower.includes('windows') || lower.includes('macintosh') || lower.includes('linux')) {
    deviceHint = 'Desktop';
  }

  return { os, browser, deviceHint };
}

function computeSenderHash(ip, ua, clientDeviceId = '') {
  const seed = `${ip || 'local'}|${ua || 'unknown'}|${clientDeviceId || ''}`;
  return crypto.createHash('sha256').update(seed).digest('hex').slice(0, 12);
}

function escapeHtml(str = '') {
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

export function createApp(customStorePath = null) {
  const app = express();
  app.set('trust proxy', true);
  app.use(express.json({ limit: '64kb' }));
  app.use(express.urlencoded({ extended: false }));

  let store = customStorePath
    ? (fs.existsSync(customStorePath) ? JSON.parse(fs.readFileSync(customStorePath, 'utf8')) : { users: {}, messages: [] })
    : loadStore();

  const persist = () => {
    if (customStorePath) {
      fs.mkdirSync(path.dirname(customStorePath), { recursive: true });
      fs.writeFileSync(customStorePath, JSON.stringify(store, null, 2));
    } else {
      saveStore(store);
    }
  };

  function getOrCreateUser(username) {
    if (!store.users[username]) {
      store.users[username] = {
        username,
        avatarEmoji: '😎',
        platform: 'Instagram',
        hiddenWords: [],
        blockedSenders: [],
        createdAt: Date.now()
      };
      persist();
    }
    return store.users[username];
  }

  app.get('/api/health', (_req, res) => {
    res.json({ ok: true, service: 'ngl-open-backend', unlimited: true });
  });

  app.put('/api/users/:username/profile', (req, res) => {
    const username = normalizeUsername(req.params.username);
    if (!username) return res.status(400).json({ error: 'Invalid username' });
    const user = getOrCreateUser(username);
    if (typeof req.body.avatarEmoji === 'string' && req.body.avatarEmoji.trim()) {
      user.avatarEmoji = req.body.avatarEmoji.trim().slice(0, 8);
    }
    if (typeof req.body.platform === 'string' && req.body.platform.trim()) {
      user.platform = req.body.platform.trim().slice(0, 24);
    }
    if (Array.isArray(req.body.hiddenWords)) {
      user.hiddenWords = req.body.hiddenWords
        .map((w) => String(w).trim().toLowerCase())
        .filter(Boolean);
    }
    persist();
    res.json({ user });
  });

  app.get('/api/inbox/:username', (req, res) => {
    const username = normalizeUsername(req.params.username);
    if (!username) return res.status(400).json({ error: 'Invalid username' });
    const user = getOrCreateUser(username);
    const blocked = new Set(user.blockedSenders || []);
    const hiddenWords = (user.hiddenWords || []).map((w) => w.toLowerCase());

    const messages = store.messages
      .filter((m) => m.recipient === username)
      .filter((m) => !blocked.has(m.hints.senderHash))
      .filter((m) => {
        const lower = m.text.toLowerCase();
        return !hiddenWords.some((w) => lower.includes(w));
      })
      .sort((a, b) => b.createdAt - a.createdAt);

    res.json({
      username,
      total: messages.length,
      proUnlocked: true,
      user,
      messages
    });
  });

  app.post('/api/messages', (req, res) => {
    const recipient = normalizeUsername(req.body.recipient);
    const text = String(req.body.text || '').trim();
    const gameId = String(req.body.gameId || 'ask-me-anything').trim();
    const promptText = String(req.body.promptText || GAMES[gameId]?.title || 'send me anonymous messages!').trim();

    if (!recipient) return res.status(400).json({ error: 'Recipient username is required' });
    if (!text || text.length > 500) {
      return res.status(400).json({ error: 'Message must be 1 to 500 characters' });
    }

    const user = getOrCreateUser(recipient);
    const ua = req.get('user-agent') || '';
    const parsedUa = parseUserAgent(ua);
    const ip = req.ip || req.socket?.remoteAddress || '127.0.0.1';
    const senderHash = computeSenderHash(ip, ua, req.body.clientDeviceId);

    const blocked = new Set(user.blockedSenders || []);
    if (blocked.has(senderHash)) {
      return res.status(403).json({ error: 'You cannot send messages to this user' });
    }

    const hiddenWords = (user.hiddenWords || []).map((w) => w.toLowerCase());
    const lowerText = text.toLowerCase();
    if (hiddenWords.some((w) => lowerText.includes(w))) {
      return res.status(202).json({ filtered: true, status: 'accepted' });
    }

    const message = {
      id: crypto.randomUUID(),
      recipient,
      gameId,
      promptText,
      text,
      isRead: false,
      createdAt: Date.now(),
      hints: {
        senderHash,
        device: String(req.body.deviceHint || parsedUa.deviceHint),
        os: String(req.body.osHint || parsedUa.os),
        browser: String(req.body.browserHint || parsedUa.browser),
        timezone: String(req.body.timezone || req.get('x-timezone') || 'Unknown'),
        region: String(req.body.regionHint || req.get('cf-ipcountry') || req.get('accept-language')?.split(',')[0] || 'Unknown')
      }
    };

    store.messages.push(message);
    persist();
    res.status(201).json({ ok: true, id: message.id });
  });

  app.patch('/api/messages/:id/read', (req, res) => {
    const msg = store.messages.find((m) => m.id === req.params.id);
    if (!msg) return res.status(404).json({ error: 'Message not found' });
    msg.isRead = true;
    persist();
    res.json({ ok: true, message: msg });
  });

  app.delete('/api/messages/:id', (req, res) => {
    const idx = store.messages.findIndex((m) => m.id === req.params.id);
    if (idx === -1) return res.status(404).json({ error: 'Message not found' });
    store.messages.splice(idx, 1);
    persist();
    res.json({ ok: true });
  });

  app.post('/api/users/:username/block', (req, res) => {
    const username = normalizeUsername(req.params.username);
    const senderHash = String(req.body.senderHash || '').trim();
    if (!username || !senderHash) return res.status(400).json({ error: 'Invalid username or senderHash' });
    const user = getOrCreateUser(username);
    if (!user.blockedSenders.includes(senderHash)) {
      user.blockedSenders.push(senderHash);
      persist();
    }
    res.json({ ok: true, blockedSenders: user.blockedSenders });
  });

  app.delete('/api/users/:username/block/:senderHash', (req, res) => {
    const username = normalizeUsername(req.params.username);
    const user = getOrCreateUser(username);
    user.blockedSenders = user.blockedSenders.filter((s) => s !== req.params.senderHash);
    persist();
    res.json({ ok: true, blockedSenders: user.blockedSenders });
  });

  const renderWebForm = (req, res) => {
    const username = normalizeUsername(req.params.username);
    if (!username) return res.status(400).send('Invalid username');
    const gameId = String(req.params.gameId || 'ask-me-anything');
    const game = GAMES[gameId] || GAMES['ask-me-anything'];
    const customPrompt = req.query.prompt ? String(req.query.prompt).slice(0, 140) : game.title;
    const user = getOrCreateUser(username);

    res.type('html').send(`<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width,initial-scale=1" />
  <title>@${escapeHtml(username)} — Anonymous Q&A</title>
  <style>
    * { box-sizing: border-box; font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif; }
    body {
      margin: 0; min-height: 100vh; display: flex; align-items: center; justify-content: center; padding: 20px;
      background: linear-gradient(135deg, #EC4899 0%, #FB7185 45%, #F97316 100%);
      color: #111827;
    }
    .wrap { width: 100%; max-width: 440px; }
    .card {
      background: rgba(255,255,255,0.95); border-radius: 24px; overflow: hidden;
      box-shadow: 0 20px 50px rgba(0,0,0,0.22);
    }
    .header {
      display: flex; align-items: center; gap: 12px; padding: 16px 20px;
      background: #fff; border-bottom: 1px solid #F3F4F6;
    }
    .avatar {
      width: 44px; height: 44px; border-radius: 50%; display: grid; place-items: center;
      background: linear-gradient(135deg, #F43F5E, #FB923C); font-size: 22px;
    }
    .handle { font-weight: 700; font-size: 15px; color: #111827; }
    .prompt { font-weight: 600; font-size: 14px; color: #6B7280; margin-top: 2px; }
    .body { padding: 18px 20px; }
    textarea {
      width: 100%; min-height: 120px; border: 0; outline: none; resize: none;
      font-size: 18px; font-weight: 600; color: #111827; background: transparent;
    }
    .actions { display: flex; align-items: center; justify-content: space-between; margin-top: 10px; }
    .dice {
      border: 0; background: #F3F4F6; border-radius: 999px; padding: 8px 14px;
      font-weight: 600; cursor: pointer; font-size: 13px;
    }
    .send {
      margin-top: 14px; width: 100%; border: 0; border-radius: 999px; padding: 16px;
      background: #111827; color: #fff; font-size: 17px; font-weight: 800; cursor: pointer;
    }
    .send:disabled { opacity: 0.6; cursor: not-allowed; }
    .note { text-align: center; color: rgba(255,255,255,0.92); font-size: 13px; font-weight: 600; margin-top: 14px; }
    .done { text-align: center; padding: 28px 20px; display: none; }
  </style>
</head>
<body>
  <div class="wrap">
    <div class="card">
      <div class="header">
        <div class="avatar">${escapeHtml(user.avatarEmoji || '😎')}</div>
        <div>
          <div class="handle">@${escapeHtml(username)}</div>
          <div class="prompt">${escapeHtml(customPrompt)}</div>
        </div>
      </div>
      <div class="body" id="formBox">
        <textarea id="msg" maxlength="500" placeholder="send me anonymous messages..."></textarea>
        <div class="actions">
          <button class="dice" type="button" id="diceBtn">🎲 Random question</button>
          <span id="count" style="font-size:12px;color:#9CA3AF">0/500</span>
        </div>
      </div>
      <div class="done" id="doneBox">
        <div style="font-size:44px">💌</div>
        <h2 style="margin:8px 0 4px">Sent!</h2>
        <p style="color:#6B7280;margin:0 0 16px">Your anonymous message was delivered.</p>
        <button class="send" type="button" onclick="location.reload()">Send another message</button>
      </div>
    </div>
    <button class="send" id="sendBtn" type="button">Send!</button>
    <div class="note">🔒 Anonymous Q&amp;A • Powered by NGL Open (Free &amp; Unlimited)</div>
  </div>
  <script>
    const samples = [
      "what's something you've never told anyone?",
      "who was your first crush?",
      "describe me in 3 words!",
      "what's your biggest hot take?",
      "are you seeing anyone right now? 👀",
      "what song is stuck in your head?"
    ];
    const msgEl = document.getElementById('msg');
    const countEl = document.getElementById('count');
    const sendBtn = document.getElementById('sendBtn');
    msgEl.addEventListener('input', () => { countEl.textContent = msgEl.value.length + '/500'; });
    document.getElementById('diceBtn').addEventListener('click', () => {
      msgEl.value = samples[Math.floor(Math.random() * samples.length)];
      countEl.textContent = msgEl.value.length + '/500';
    });
    sendBtn.addEventListener('click', async () => {
      const text = msgEl.value.trim();
      if (!text) return;
      sendBtn.disabled = true;
      sendBtn.textContent = 'Sending...';
      try {
        const res = await fetch('/api/messages', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            recipient: ${JSON.stringify(username)},
            gameId: ${JSON.stringify(gameId)},
            promptText: ${JSON.stringify(customPrompt)},
            text,
            timezone: Intl.DateTimeFormat().resolvedOptions().timeZone || 'Unknown'
          })
        });
        if (!res.ok) throw new Error('Failed to send');
        document.getElementById('formBox').style.display = 'none';
        sendBtn.style.display = 'none';
        document.getElementById('doneBox').style.display = 'block';
      } catch (e) {
        alert('Could not send message. Try again.');
        sendBtn.disabled = false;
        sendBtn.textContent = 'Send!';
      }
    });
  </script>
</body>
</html>`);
  };

  app.get('/:username', renderWebForm);
  app.get('/:username/:gameId', renderWebForm);

  return app;
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  const PORT = process.env.PORT || 3000;
  const app = createApp();
  app.listen(PORT, () => {
    console.log(`NGL Open backend listening on http://0.0.0.0:${PORT}`);
  });
}
