'use strict';

window.TVEASY_FLAGS = (function () {
  const wrap = (inner) => `<svg viewBox="0 0 36 36" xmlns="http://www.w3.org/2000/svg">${inner}</svg>`;
  const SPECIAL = {
    SPORTS: wrap('<rect width="36" height="36" fill="#1e293b"/><circle cx="18" cy="18" r="10" fill="none" stroke="#93c5fd" stroke-width="2"/><polygon points="18,12 23,16 21,22 15,22 13,16" fill="#93c5fd"/>'),
    FAV: wrap('<rect width="36" height="36" fill="#1e293b"/><polygon points="18,8 21,15 28.5,15.5 22.8,20.4 24.5,27.8 18,23.8 11.5,27.8 13.2,20.4 7.5,15.5 15,15" fill="#fbbf24"/>'),
    RECENT: wrap('<rect width="36" height="36" fill="#1e293b"/><circle cx="18" cy="18" r="9.5" fill="none" stroke="#94a3b8" stroke-width="2.2"/><path d="M18 12v6l4 2.5" fill="none" stroke="#e2e8f0" stroke-width="2.2" stroke-linecap="round"/>'),
    CUSTOM: wrap('<rect width="36" height="36" fill="#1e293b"/><path d="M18 10v16M10 18h16" stroke="#94a3b8" stroke-width="2.6" stroke-linecap="round"/>')
  };
  const KNOWN = new Set([
    'tr','us','uk','de','fr','ae','es','it','ru','nl','ca','au','br','ar','in','jp','kr',
    'sa','iq','af','az','se','ch','pl','gr','pt','eg','pk','mx','cn','no','fi','at','be',
    'dk','ie','nz','za','ua','ro'
  ]);
  const GLOBE = wrap('<rect width="36" height="36" fill="#334155"/><circle cx="18" cy="18" r="9" fill="none" stroke="#cbd5e1" stroke-width="1.8"/><ellipse cx="18" cy="18" rx="4.5" ry="9" fill="none" stroke="#cbd5e1" stroke-width="1.5"/><line x1="9" y1="18" x2="27" y2="18" stroke="#cbd5e1" stroke-width="1.5"/>');

  return function getFlag(code) {
    const c = String(code || '').toUpperCase();
    if (c === 'IR' || c === 'IR_SAT' || c === 'FA') {
      return '<img class="flag-img" src="../assets/ic_flag_ir.png" alt="IR" />';
    }
    if (SPECIAL[c]) return SPECIAL[c];
    const key = (c === 'EN' || c === 'GB') ? 'uk' : c.toLowerCase();
    if (KNOWN.has(key)) {
      return `<img class="flag-img" src="../assets/flags/${key}.png" alt="${c}" />`;
    }
    return GLOBE;
  };
})();
