'use strict';

const fs = require('fs');
const path = require('path');
const crypto = require('crypto');
const { execFile } = require('child_process');
const { pathToFileURL } = require('url');

const KNOWN_EXTENSIONS = new Set(['mp4', 'mkv', 'webm', 'ts', 'avi', 'mov', 'm4v', 'flv', 'srt', 'vtt', 'ass', 'zip']);

function sanitizeFileName(rawTitle, ext = 'mp4') {
  const cleanExt = String(ext || 'mp4').trim().replace(/^\.+/, '').toLowerCase() || 'mp4';
  let base = String(rawTitle || '')
    .trim()
    .replace(/[\\/:*?"<>|\r\n\t]+/g, ' ')
    .replace(/\s+/g, ' ')
    .replace(/^[ . _]+|[ . _]+$/g, '');
  if (base.toLowerCase().endsWith(`.${cleanExt}`)) {
    base = base.slice(0, -(cleanExt.length + 1)).replace(/^[ . _]+|[ . _]+$/g, '');
  }
  if (!base) base = `TvEasy_Video_${Date.now()}`;
  if (base.length > 80) base = base.slice(0, 80).replace(/^[ . _]+|[ . _]+$/g, '');
  return `${base}.${cleanExt}`;
}

function guessExtension(url, mimeType = '', contentDisposition = '') {
  if (contentDisposition) {
    const star = /filename\*\s*=\s*[^']*'[^']*'([^;\r\n]+)/i.exec(contentDisposition);
    const plain = /filename\s*=\s*"?([^";\r\n]+)"?/i.exec(contentDisposition);
    let candidate = star ? star[1].trim() : (plain ? plain[1].trim() : '');
    try { candidate = decodeURIComponent(candidate); } catch (_) {}
    const ext = candidate.includes('.') ? candidate.split('.').pop().toLowerCase() : '';
    if (KNOWN_EXTENSIONS.has(ext)) return ext;
  }

  const pathOnly = String(url || '').split('?')[0].split('#')[0];
  const urlExt = pathOnly.includes('.') ? pathOnly.split('.').pop().toLowerCase() : '';
  if (urlExt === 'm3u8' || /\/hls\//i.test(pathOnly)) return 'ts';
  if (KNOWN_EXTENSIONS.has(urlExt)) return urlExt;

  const mime = String(mimeType || '').split(';')[0].trim().toLowerCase();
  if (mime === 'video/x-matroska') return 'mkv';
  if (mime === 'video/webm') return 'webm';
  if (mime === 'video/mp2t') return 'ts';
  if (['application/vnd.apple.mpegurl', 'application/x-mpegurl', 'audio/mpegurl', 'audio/x-mpegurl'].includes(mime)) return 'ts';
  if (mime === 'video/quicktime') return 'mov';
  return 'mp4';
}

function resolveRelativeUrl(baseUrl, rel) {
  const trimmed = String(rel || '').trim();
  if (/^https?:\/\//i.test(trimmed)) return trimmed;
  try {
    return new URL(trimmed, baseUrl).toString();
  } catch (_) {
    return trimmed;
  }
}

function parseHlsMasterBestVariant(playlistText, baseUrl) {
  const lines = String(playlistText || '').split(/\r?\n/).map((l) => l.trim()).filter(Boolean);
  let best = null;
  for (let i = 0; i < lines.length; i++) {
    if (/^#EXT-X-STREAM-INF/i.test(lines[i])) {
      const bwMatch = /BANDWIDTH=(\d+)/i.exec(lines[i]);
      const bw = bwMatch ? parseInt(bwMatch[1], 10) : 0;
      let j = i + 1;
      while (j < lines.length && lines[j].startsWith('#')) j++;
      if (j < lines.length) {
        const url = resolveRelativeUrl(baseUrl, lines[j]);
        if (!best || bw > best.bw) best = { url, bw };
        i = j;
      }
    }
  }
  return best ? best.url : null;
}

function parseHlsMediaSegments(playlistText, baseUrl) {
  const lines = String(playlistText || '').split(/\r?\n/).map((l) => l.trim()).filter(Boolean);
  let mediaSequence = 0;
  let activeKeyUri = null;
  let activeKeyIvHex = null;
  let segIndex = 0;
  const segments = [];

  for (const line of lines) {
    if (/^#EXT-X-MEDIA-SEQUENCE:/i.test(line)) {
      mediaSequence = parseInt(line.split(':')[1], 10) || 0;
    } else if (/^#EXT-X-KEY:/i.test(line)) {
      const methodMatch = /METHOD=([^,\s]+)/i.exec(line);
      const method = methodMatch ? methodMatch[1].toUpperCase() : '';
      if (method === 'AES-128') {
        const uriMatch = /URI="([^"]+)"/.exec(line);
        const ivMatch = /IV=0[xX]([0-9a-fA-F]+)/.exec(line);
        activeKeyUri = uriMatch ? resolveRelativeUrl(baseUrl, uriMatch[1]) : null;
        activeKeyIvHex = ivMatch ? ivMatch[1] : null;
      } else if (method === 'NONE') {
        activeKeyUri = null;
        activeKeyIvHex = null;
      }
    } else if (line.startsWith('#')) {
      continue;
    } else {
      segments.push({
        url: resolveRelativeUrl(baseUrl, line),
        sequence: mediaSequence + segIndex,
        keyUri: activeKeyUri,
        keyIvHex: activeKeyIvHex
      });
      segIndex++;
    }
  }
  return { mediaSequence, segments };
}

function decryptAes128(buf, keyBuf, ivHex, sequence) {
  let iv;
  if (ivHex) {
    iv = Buffer.from(ivHex.padStart(32, '0').slice(-32), 'hex');
  } else {
    iv = Buffer.alloc(16, 0);
    iv.writeBigUInt64BE(BigInt(sequence), 8);
  }
  const decipher = crypto.createDecipheriv('aes-128-cbc', keyBuf, iv);
  return Buffer.concat([decipher.update(buf), decipher.final()]);
}

function tryRemuxToMp4(tsPath, mp4Path) {
  return new Promise((resolve) => {
    execFile('ffmpeg', ['-y', '-i', tsPath, '-c', 'copy', '-bsf:a', 'aac_adtstoasc', mp4Path], { windowsHide: true }, (err) => {
      if (!err && fs.existsSync(mp4Path) && fs.statSync(mp4Path).size > 0) {
        try { fs.unlinkSync(tsPath); } catch (_) {}
        resolve(mp4Path);
      } else {
        resolve(null);
      }
    });
  });
}

class DownloadManagerService {
  constructor({ downloadsDir, historyFile, onUpdate }) {
    this.downloadsDir = downloadsDir;
    this.historyFile = historyFile;
    this.onUpdate = onUpdate || (() => {});
    this.controllers = new Map();
    this.items = [];
    this._ensureDir();
    this._loadHistory();
  }

  _ensureDir() {
    fs.mkdirSync(this.downloadsDir, { recursive: true });
  }

  setDownloadsDir(newDir) {
    if (!newDir || typeof newDir !== 'string') return this.downloadsDir;
    this.downloadsDir = path.resolve(newDir);
    this._ensureDir();
    return this.downloadsDir;
  }

  _loadHistory() {
    try {
      if (fs.existsSync(this.historyFile)) {
        const raw = JSON.parse(fs.readFileSync(this.historyFile, 'utf8'));
        this.items = (Array.isArray(raw) ? raw : []).map((it) => ({
          ...it,
          status: it.status === 'downloading' ? 'cancelled' : it.status
        }));
      }
    } catch (_) {
      this.items = [];
    }
  }

  _saveHistory() {
    try {
      fs.mkdirSync(path.dirname(this.historyFile), { recursive: true });
      fs.writeFileSync(this.historyFile, JSON.stringify(this.items, null, 2), 'utf8');
    } catch (_) {}
  }

  _emit() {
    this._saveHistory();
    this.onUpdate(this.list());
  }

  list() {
    return this.items.map((it) => ({
      ...it,
      fileUrl: it.filePath && fs.existsSync(it.filePath) ? pathToFileURL(it.filePath).toString() : null,
      exists: Boolean(it.filePath && fs.existsSync(it.filePath))
    }));
  }

  uniqueFilePath(fileName) {
    this._ensureDir();
    const ext = path.extname(fileName);
    const stem = path.basename(fileName, ext);
    let candidate = path.join(this.downloadsDir, fileName);
    let n = 1;
    while (fs.existsSync(candidate)) {
      candidate = path.join(this.downloadsDir, `${stem} (${n})${ext}`);
      n++;
    }
    return candidate;
  }

  registerExternalDownload(entry) {
    const id = entry.id || `dl_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`;
    const record = {
      id,
      title: entry.title || entry.fileName || 'Video',
      fileName: entry.fileName || 'video.mp4',
      filePath: entry.filePath || '',
      url: entry.url || '',
      kind: 'direct',
      status: entry.status || 'downloading',
      receivedBytes: entry.receivedBytes || 0,
      totalBytes: entry.totalBytes || 0,
      progress: entry.progress || 0,
      speedBps: entry.speedBps || 0,
      createdAt: Date.now()
    };
    this.items.unshift(record);
    this._emit();
    return id;
  }

  updateExternalDownload(id, patch) {
    const it = this.items.find((x) => x.id === id);
    if (!it) return;
    Object.assign(it, patch);
    this._emit();
  }

  cancel(id) {
    const ctrl = this.controllers.get(id);
    if (ctrl) {
      ctrl.abort();
      this.controllers.delete(id);
    }
    const it = this.items.find((x) => x.id === id);
    if (it && it.status === 'downloading') {
      it.status = 'cancelled';
      if (it.filePath && fs.existsSync(`${it.filePath}.part`)) {
        try { fs.unlinkSync(`${it.filePath}.part`); } catch (_) {}
      }
      this._emit();
    }
  }

  remove(id, deleteFile = true) {
    this.cancel(id);
    const idx = this.items.findIndex((x) => x.id === id);
    if (idx < 0) return false;
    const [removed] = this.items.splice(idx, 1);
    if (deleteFile && removed.filePath && fs.existsSync(removed.filePath)) {
      try { fs.unlinkSync(removed.filePath); } catch (_) {}
    }
    this._emit();
    return true;
  }

  async startDownload({ url, title, userAgent, referer, cookie, mimeType, contentDisposition }) {
    const isHls = /\.m3u8/i.test(url) || /\/hls\//i.test(url);
    const id = `dl_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`;
    const controller = new AbortController();
    this.controllers.set(id, controller);

    const headers = {};
    if (userAgent) headers['User-Agent'] = userAgent;
    if (referer) headers['Referer'] = referer;
    if (cookie) headers['Cookie'] = cookie;

    const ext = isHls ? 'ts' : guessExtension(url, mimeType, contentDisposition);
    const fileName = sanitizeFileName(title || 'TvEasy_Video', ext);
    const targetPath = this.uniqueFilePath(fileName);

    const record = {
      id,
      title: title || fileName,
      fileName: path.basename(targetPath),
      filePath: targetPath,
      url,
      kind: isHls ? 'hls' : 'direct',
      status: 'downloading',
      receivedBytes: 0,
      totalBytes: 0,
      segmentsDone: 0,
      segmentsTotal: 0,
      progress: 0,
      speedBps: 0,
      error: null,
      createdAt: Date.now()
    };
    this.items.unshift(record);
    this._emit();

    const run = isHls
      ? this._downloadHls(record, headers, controller.signal)
      : this._downloadDirect(record, headers, controller.signal);

    run.catch((err) => {
      if (record.status !== 'cancelled') {
        record.status = err && err.name === 'AbortError' ? 'cancelled' : 'failed';
        record.error = err ? String(err.message || err) : 'Download failed';
      }
      this.controllers.delete(id);
      this._emit();
    });

    return { id, fileName: record.fileName };
  }

  async _downloadDirect(record, headers, signal) {
    const partPath = `${record.filePath}.part`;
    const startedAt = Date.now();
    let lastEmit = 0;

    try {
      const resp = await fetch(record.url, { headers, signal });
      if (!resp.ok) throw new Error(`HTTP ${resp.status}`);
      record.totalBytes = parseInt(resp.headers.get('content-length') || '0', 10) || 0;
      const ws = fs.createWriteStream(partPath);
      const reader = resp.body.getReader();

      while (true) {
        const { done, value } = await reader.read();
        if (done) break;
        ws.write(Buffer.from(value));
        record.receivedBytes += value.byteLength;
        const elapsedSec = Math.max(0.2, (Date.now() - startedAt) / 1000);
        record.speedBps = Math.round(record.receivedBytes / elapsedSec);
        record.progress = record.totalBytes > 0 ? Math.min(99, Math.round((record.receivedBytes * 100) / record.totalBytes)) : 0;
        const now = Date.now();
        if (now - lastEmit > 180) {
          lastEmit = now;
          this._emit();
        }
      }
      await new Promise((res, rej) => ws.end((e) => (e ? rej(e) : res())));
      fs.renameSync(partPath, record.filePath);
      record.progress = 100;
      record.totalBytes = record.receivedBytes;
      record.status = 'completed';
    } catch (err) {
      if (fs.existsSync(partPath)) try { fs.unlinkSync(partPath); } catch (_) {}
      throw err;
    } finally {
      this.controllers.delete(record.id);
      this._emit();
    }
  }

  async _downloadHls(record, headers, signal) {
    const partPath = `${record.filePath}.part`;
    const startedAt = Date.now();
    let lastEmit = 0;

    try {
      let targetUrl = record.url;
      let resp = await fetch(targetUrl, { headers, signal });
      if (!resp.ok) throw new Error(`HTTP ${resp.status}`);
      let text = await resp.text();
      if (/#EXT-X-STREAM-INF/i.test(text)) {
        const best = parseHlsMasterBestVariant(text, targetUrl);
        if (!best) throw new Error('No playable HLS variant');
        targetUrl = best;
        resp = await fetch(targetUrl, { headers, signal });
        if (!resp.ok) throw new Error(`HTTP ${resp.status}`);
        text = await resp.text();
      }
      const media = parseHlsMediaSegments(text, targetUrl);
      if (!media.segments.length) throw new Error('No HLS segments found');

      record.segmentsTotal = media.segments.length;
      const keyCache = new Map();
      const ws = fs.createWriteStream(partPath);

      for (let i = 0; i < media.segments.length; i++) {
        if (signal.aborted) {
          ws.destroy();
          const e = new Error('Cancelled');
          e.name = 'AbortError';
          throw e;
        }
        const seg = media.segments[i];
        const sResp = await fetch(seg.url, { headers, signal });
        if (!sResp.ok) throw new Error(`Segment HTTP ${sResp.status}`);
        let buf = Buffer.from(await sResp.arrayBuffer());
        if (seg.keyUri) {
          let keyBuf = keyCache.get(seg.keyUri);
          if (!keyBuf) {
            const kResp = await fetch(seg.keyUri, { headers, signal });
            if (!kResp.ok) throw new Error(`Key HTTP ${kResp.status}`);
            keyBuf = Buffer.from(await kResp.arrayBuffer());
            keyCache.set(seg.keyUri, keyBuf);
          }
          buf = decryptAes128(buf, keyBuf, seg.keyIvHex, seg.sequence);
        }
        ws.write(buf);
        record.receivedBytes += buf.length;
        record.segmentsDone = i + 1;
        record.progress = Math.min(98, Math.round((record.segmentsDone * 100) / record.segmentsTotal));
        const elapsedSec = Math.max(0.2, (Date.now() - startedAt) / 1000);
        record.speedBps = Math.round(record.receivedBytes / elapsedSec);
        const now = Date.now();
        if (now - lastEmit > 180 || i === media.segments.length - 1) {
          lastEmit = now;
          this._emit();
        }
      }

      await new Promise((res, rej) => ws.end((e) => (e ? rej(e) : res())));
      fs.renameSync(partPath, record.filePath);

      // Lossless remux to MP4 if ffmpeg is installed on Windows PATH
      const mp4Candidate = this.uniqueFilePath(record.fileName.replace(/\.ts$/i, '.mp4'));
      const remuxed = await tryRemuxToMp4(record.filePath, mp4Candidate);
      if (remuxed) {
        record.filePath = remuxed;
        record.fileName = path.basename(remuxed);
        record.totalBytes = fs.statSync(remuxed).size;
      } else {
        record.totalBytes = record.receivedBytes;
      }
      record.progress = 100;
      record.status = 'completed';
    } catch (err) {
      if (fs.existsSync(partPath)) try { fs.unlinkSync(partPath); } catch (_) {}
      throw err;
    } finally {
      this.controllers.delete(record.id);
      this._emit();
    }
  }
}

module.exports = {
  sanitizeFileName,
  guessExtension,
  resolveRelativeUrl,
  parseHlsMasterBestVariant,
  parseHlsMediaSegments,
  DownloadManagerService
};
