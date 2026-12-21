import test from 'node:test';
import assert from 'node:assert/strict';
import os from 'node:os';
import path from 'node:path';
import fs from 'node:fs';
import { createApp } from './server.js';

test('anonymous message lifecycle with free hints, hidden words, and blocking', async () => {
  const tmpStore = path.join(os.tmpdir(), `ngl-open-test-${Date.now()}.json`);
  const app = createApp(tmpStore);
  const server = app.listen(0);
  const port = server.address().port;
  const base = `http://127.0.0.1:${port}`;

  try {
    // 1. Update profile with hidden word
    let res = await fetch(`${base}/api/users/alice/profile`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ avatarEmoji: '🔥', platform: 'Instagram', hiddenWords: ['spoiler'] })
    });
    assert.equal(res.status, 200);

    // 2. Send a valid anonymous message
    res = await fetch(`${base}/api/messages`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'User-Agent': 'Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 Chrome/120.0.0.0 Mobile'
      },
      body: JSON.stringify({
        recipient: 'alice',
        gameId: 'three-words',
        text: 'funny, kind, chaotic',
        timezone: 'Asia/Kolkata'
      })
    });
    assert.equal(res.status, 201);

    // 3. Send a message containing a hidden word -> filtered
    res = await fetch(`${base}/api/messages`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        recipient: 'alice',
        text: 'major movie spoiler here!'
      })
    });
    assert.equal(res.status, 202);

    // 4. Fetch inbox -> only 1 message, proUnlocked=true, hints populated
    res = await fetch(`${base}/api/inbox/alice`);
    assert.equal(res.status, 200);
    const inbox = await res.json();
    assert.equal(inbox.proUnlocked, true);
    assert.equal(inbox.messages.length, 1);
    assert.equal(inbox.messages[0].hints.os, 'Android');
    assert.equal(inbox.messages[0].hints.device, 'Pixel 8');
    assert.equal(inbox.messages[0].hints.timezone, 'Asia/Kolkata');

    // 5. Mark read
    const msgId = inbox.messages[0].id;
    res = await fetch(`${base}/api/messages/${msgId}/read`, { method: 'PATCH' });
    assert.equal(res.status, 200);
    const readData = await res.json();
    assert.equal(readData.message.isRead, true);

    // 6. Web form renders cleanly
    res = await fetch(`${base}/alice/three-words`);
    assert.equal(res.status, 200);
    const html = await res.text();
    assert.match(html, /@alice/);
    assert.match(html, /3 words to describe me/);
  } finally {
    server.close();
    if (fs.existsSync(tmpStore)) fs.unlinkSync(tmpStore);
  }
});
