'use strict';

const DIV_RTL_RE = /<div\b[^>]*\bdir\s*=\s*["']?rtl["']?[^>]*>([\s\S]*?)(?:<\/div>|$)/gi;
const DIV_LTR_RE = /<div\b[^>]*\bdir\s*=\s*["']?ltr["']?[^>]*>([\s\S]*?)(?:<\/div>|$)/gi;
const HTML_TAG_RE = /<\/?[a-zA-Z][^>]*>/g;
const HR_RE = /^\s*([-*_])\1{2,}\s*$/;
const HEADING_RE = /^\s*(#{1,6})\s+(.+?)\s*$/;
const BULLET_RE = /^(\s*)(?:[-*•])\s+(.+?)\s*$/;
const PERSIAN_RE = /[\u0600-\u06FF\uFB50-\uFDFF\uFE70-\uFEFF]/g;
const LATIN_RE = /[A-Za-z]/g;
const LINK_RE = /\[([^\]]+)\]\((https?:\/\/[^)\s]+)\)/g;

const WRAPPER_FA_RE = /^(?:فارسی|یادداشت\s*نسخه|patch\s*notes|release\s*notes)(?:\s*\(.*?\))?\s*:?$/i;
const WRAPPER_EN_RE = /^(?:english|patch\s*notes|release\s*notes)(?:\s*\(.*?\))?\s*:?$/i;
const SECTION_FA_RE = /^\s*#{1,6}\s*(?:فارسی|یادداشت\s*نسخه|تغییرات\s*نسخه)\b/i;
const SECTION_EN_RE = /^\s*#{1,6}\s*(?:english|release\s*notes|patch\s*notes|what['’]?s\s*new|changelog)\b/i;

function stripHtmlAndEntities(raw) {
  return String(raw || '')
    .replace(HTML_TAG_RE, '')
    .replace(/&nbsp;/g, ' ')
    .replace(/&amp;/g, '&')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&quot;/g, '"')
    .replace(/&#39;/g, "'")
    .replace(/&apos;/g, "'");
}

function isPredominantlyPersian(text) {
  const clean = stripHtmlAndEntities(text);
  const faCount = (clean.match(PERSIAN_RE) || []).length;
  const enCount = (clean.match(LATIN_RE) || []).length;
  return faCount >= 12 && faCount * 2 >= enCount;
}

function isPredominantlyEnglish(text) {
  const clean = stripHtmlAndEntities(text);
  const faCount = (clean.match(PERSIAN_RE) || []).length;
  const enCount = (clean.match(LATIN_RE) || []).length;
  return enCount >= 20 && enCount > faCount * 3;
}

function extractByHeadingSection(normalized, isFa) {
  const lines = normalized.split('\n');
  let faStart = -1;
  let enStart = -1;
  for (let i = 0; i < lines.length; i += 1) {
    const stripped = stripHtmlAndEntities(lines[i]);
    if (faStart < 0 && SECTION_FA_RE.test(stripped)) faStart = i;
    else if (enStart < 0 && SECTION_EN_RE.test(stripped)) enStart = i;
  }
  if (faStart >= 0 && enStart >= 0) {
    const slice = isFa
      ? (faStart < enStart ? lines.slice(faStart, enStart) : lines.slice(faStart))
      : (enStart < faStart ? lines.slice(enStart, faStart) : lines.slice(enStart));
    return slice.join('\n').trim();
  }

  const hrParts = normalized.split(/\n\s*---+\s*\n/).map((p) => p.trim()).filter(Boolean);
  if (hrParts.length >= 2) {
    const faPart = hrParts.find(isPredominantlyPersian);
    const enPart = hrParts.find(isPredominantlyEnglish);
    if (faPart && enPart && faPart !== enPart) {
      return isFa ? faPart : enPart;
    }
  }
  return null;
}

function cleanExtractedMarkdown(text, isFa) {
  const withBreaks = String(text || '')
    .replace(/<br\s*\/?>/gi, '\n')
    .replace(/<\/p\s*>/gi, '\n\n')
    .replace(/<p\b[^>]*>/gi, '')
    .replace(/<\/li\s*>/gi, '\n')
    .replace(/<li\b[^>]*>/gi, '- ');

  const stripped = stripHtmlAndEntities(withBreaks);
  const wrapperRe = isFa ? WRAPPER_FA_RE : WRAPPER_EN_RE;
  const out = [];
  let lastWasBlank = true;
  for (const rawLine of stripped.split('\n')) {
    const line = rawLine.trimEnd();
    if (!line.trim()) {
      if (!lastWasBlank) {
        out.push('');
        lastWasBlank = true;
      }
      continue;
    }
    if (HR_RE.test(line)) continue;
    const hMatch = HEADING_RE.exec(line);
    if (hMatch && wrapperRe.test(hMatch[2].trim())) continue;
    out.push(line);
    lastWasBlank = false;
  }
  return out.join('\n').trim();
}

function extractLocalizedReleaseNotes(rawNotes, lang = 'fa') {
  const normalized = String(rawNotes || '').replace(/\r\n/g, '\n').replace(/\r/g, '\n').trim();
  if (!normalized) return '';

  const isFa = String(lang || 'fa').toLowerCase().startsWith('fa');
  const re = new RegExp((isFa ? DIV_RTL_RE : DIV_LTR_RE).source, 'gi');
  const divMatches = [];
  let match = re.exec(normalized);
  while (match !== null) {
    const body = (match[1] || '').trim();
    if (body) divMatches.push(body);
    match = re.exec(normalized);
  }

  const selected = divMatches.length > 0
    ? divMatches.join('\n\n')
    : (extractByHeadingSection(normalized, isFa) || normalized);

  return cleanExtractedMarkdown(selected, isFa);
}

function parseRunsRecursive(text, isBold, out) {
  let i = 0;
  let buf = '';
  const flush = () => {
    if (buf) {
      out.push({ text: buf, bold: isBold, code: false });
      buf = '';
    }
  };

  while (i < text.length) {
    if (text[i] === '`') {
      const closeIdx = text.indexOf('`', i + 1);
      if (closeIdx > i) {
        flush();
        const codeText = text.slice(i + 1, closeIdx);
        if (codeText) out.push({ text: codeText, bold: isBold, code: true });
        i = closeIdx + 1;
        continue;
      }
    }
    if (text.startsWith('**', i)) {
      const closeIdx = text.indexOf('**', i + 2);
      if (closeIdx > i + 2) {
        flush();
        parseRunsRecursive(text.slice(i + 2, closeIdx), true, out);
        i = closeIdx + 2;
        continue;
      }
      i += 2;
      continue;
    }
    buf += text[i];
    i += 1;
  }
  flush();
}

function parseInlineRuns(rawText) {
  const withoutLinks = String(rawText || '').replace(LINK_RE, '$1');
  const runs = [];
  parseRunsRecursive(withoutLinks, false, runs);
  return runs;
}

function parseReleaseNotesBlocks(rawNotes, lang = 'fa') {
  const clean = extractLocalizedReleaseNotes(rawNotes, lang);
  if (!clean) return [];

  const blocks = [];
  for (const rawLine of clean.split('\n')) {
    if (!rawLine.trim() || HR_RE.test(rawLine)) continue;

    const hMatch = HEADING_RE.exec(rawLine);
    if (hMatch) {
      const text = hMatch[2].trim();
      if (text) blocks.push({ type: 'heading', level: hMatch[1].length, runs: parseInlineRuns(text) });
      continue;
    }

    const bMatch = BULLET_RE.exec(rawLine);
    if (bMatch) {
      const indentSpaces = bMatch[1].replace(/\t/g, '  ').length;
      const indent = Math.min(2, Math.floor(indentSpaces / 2));
      const text = bMatch[2].trim();
      if (text) blocks.push({ type: 'bullet', indent, runs: parseInlineRuns(text) });
      continue;
    }

    const trimmed = rawLine.trim();
    if (trimmed) {
      blocks.push({ type: 'paragraph', runs: parseInlineRuns(trimmed) });
    }
  }
  return blocks;
}

module.exports = {
  extractLocalizedReleaseNotes,
  parseReleaseNotesBlocks,
  parseInlineRuns
};
