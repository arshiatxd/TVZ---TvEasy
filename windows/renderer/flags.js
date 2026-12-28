'use strict';

window.TVEASY_FLAGS = (function () {
  const wrap = (inner) => `<svg viewBox="0 0 36 36" xmlns="http://www.w3.org/2000/svg">${inner}</svg>`;
  const h3 = (c1, c2, c3) => wrap(`<rect width="36" height="12" fill="${c1}"/><rect y="12" width="36" height="12" fill="${c2}"/><rect y="24" width="36" height="12" fill="${c3}"/>`);
  const v3 = (c1, c2, c3) => wrap(`<rect width="12" height="36" fill="${c1}"/><rect x="12" width="12" height="36" fill="${c2}"/><rect x="24" width="12" height="36" fill="${c3}"/>`);

  const map = {
    TR: wrap('<rect width="36" height="36" fill="#E30A17"/><circle cx="15" cy="18" r="8" fill="#fff"/><circle cx="17.2" cy="18" r="6.4" fill="#E30A17"/><polygon points="24.2,18 26.8,19 25.2,16.5 25.2,19.5 26.8,17" fill="#fff"/>'),
    US: wrap('<rect width="36" height="36" fill="#B22234"/><rect y="3" width="36" height="3" fill="#fff"/><rect y="9" width="36" height="3" fill="#fff"/><rect y="15" width="36" height="3" fill="#fff"/><rect y="21" width="36" height="3" fill="#fff"/><rect y="27" width="36" height="3" fill="#fff"/><rect y="33" width="36" height="3" fill="#fff"/><rect width="16" height="18" fill="#3C3B6E"/><circle cx="4" cy="4" r="1" fill="#fff"/><circle cx="8" cy="4" r="1" fill="#fff"/><circle cx="12" cy="4" r="1" fill="#fff"/><circle cx="6" cy="8" r="1" fill="#fff"/><circle cx="10" cy="8" r="1" fill="#fff"/><circle cx="4" cy="12" r="1" fill="#fff"/><circle cx="8" cy="12" r="1" fill="#fff"/><circle cx="12" cy="12" r="1" fill="#fff"/>'),
    UK: wrap('<rect width="36" height="36" fill="#012169"/><path d="M0,0 L36,36 M36,0 L0,36" stroke="#fff" stroke-width="6"/><path d="M0,0 L36,36 M36,0 L0,36" stroke="#C8102E" stroke-width="2.5"/><path d="M18,0 V36 M0,18 H36" stroke="#fff" stroke-width="9"/><path d="M18,0 V36 M0,18 H36" stroke="#C8102E" stroke-width="5"/>'),
    DE: h3('#111111', '#DD0000', '#FFCE00'),
    FR: v3('#0055A4', '#FFFFFF', '#EF4135'),
    IT: v3('#009246', '#FFFFFF', '#CE2B37'),
    ES: wrap('<rect width="36" height="36" fill="#AA151B"/><rect y="9" width="36" height="18" fill="#F1BF00"/>'),
    AE: wrap('<rect width="36" height="12" fill="#00732F"/><rect y="12" width="36" height="12" fill="#FFFFFF"/><rect y="24" width="36" height="12" fill="#000000"/><rect width="10" height="36" fill="#FF0000"/>'),
    RU: h3('#FFFFFF', '#0039A6', '#D52B1E'),
    NL: h3('#AE1C28', '#FFFFFF', '#21468B'),
    CA: wrap('<rect width="36" height="36" fill="#FFFFFF"/><rect width="9" height="36" fill="#FF0000"/><rect x="27" width="9" height="36" fill="#FF0000"/><path d="M18 10l1.8 4.2 3.2-1.2-1.6 3.5 2.6 1.5-4.5.8-.5 4.2h-2l-.5-4.2-4.5-.8 2.6-1.5-1.6-3.5 3.2 1.2z" fill="#FF0000"/>'),
    AU: wrap('<rect width="36" height="36" fill="#00008B"/><rect width="16" height="16" fill="#012169"/><path d="M8 0V16M0 8H16" stroke="#fff" stroke-width="4"/><path d="M8 0V16M0 8H16" stroke="#C8102E" stroke-width="2"/><circle cx="26" cy="14" r="1.8" fill="#fff"/><circle cx="29" cy="22" r="1.5" fill="#fff"/><circle cx="23" cy="26" r="1.8" fill="#fff"/>'),
    BR: wrap('<rect width="36" height="36" fill="#009B3A"/><polygon points="18,6 32,18 18,30 4,18" fill="#FEDF00"/><circle cx="18" cy="18" r="6" fill="#002776"/>'),
    AR: wrap('<rect width="36" height="12" fill="#74ACDF"/><rect y="12" width="36" height="12" fill="#FFFFFF"/><rect y="24" width="36" height="12" fill="#74ACDF"/><circle cx="18" cy="18" r="3.2" fill="#F6B40E"/>'),
    IN: wrap('<rect width="36" height="12" fill="#FF9933"/><rect y="12" width="36" height="12" fill="#FFFFFF"/><rect y="24" width="36" height="12" fill="#138808"/><circle cx="18" cy="18" r="3.4" fill="none" stroke="#000080" stroke-width="1.3"/>'),
    JP: wrap('<rect width="36" height="36" fill="#FFFFFF"/><circle cx="18" cy="18" r="8" fill="#BC002D"/>'),
    KR: wrap('<rect width="36" height="36" fill="#FFFFFF"/><path d="M10 18a8 8 0 0 1 16 0z" fill="#CD2E3A"/><path d="M10 18a8 8 0 0 0 16 0z" fill="#0047A0"/>'),
    SA: wrap('<rect width="36" height="36" fill="#006C35"/><rect x="8" y="21" width="20" height="2.4" rx="1" fill="#FFFFFF"/><rect x="10" y="13" width="16" height="3.2" rx="1" fill="#FFFFFF"/>'),
    IQ: wrap('<rect width="36" height="12" fill="#CE1126"/><rect y="12" width="36" height="12" fill="#FFFFFF"/><rect y="24" width="36" height="12" fill="#000000"/><rect x="12" y="16" width="12" height="4" rx="1" fill="#007A3D"/>'),
    AF: v3('#000000', '#BF0000', '#007A36'),
    AZ: wrap('<rect width="36" height="12" fill="#00B5E2"/><rect y="12" width="36" height="12" fill="#EF3340"/><rect y="24" width="36" height="12" fill="#509E2F"/><circle cx="17" cy="18" r="4" fill="#fff"/><circle cx="18.3" cy="18" r="3.2" fill="#EF3340"/>'),
    SE: wrap('<rect width="36" height="36" fill="#006AA7"/><rect x="10" width="6" height="36" fill="#FECC00"/><rect y="15" width="36" height="6" fill="#FECC00"/>'),
    CH: wrap('<rect width="36" height="36" fill="#D52B1E"/><rect x="14" y="7" width="8" height="22" fill="#FFFFFF"/><rect x="7" y="14" width="22" height="8" fill="#FFFFFF"/>'),
    PL: wrap('<rect width="36" height="18" fill="#FFFFFF"/><rect y="18" width="36" height="18" fill="#DC143C"/>'),
    GR: wrap('<rect width="36" height="36" fill="#0D5EAF"/><rect y="4" width="36" height="4" fill="#fff"/><rect y="12" width="36" height="4" fill="#fff"/><rect y="20" width="36" height="4" fill="#fff"/><rect y="28" width="36" height="4" fill="#fff"/><rect width="16" height="16" fill="#0D5EAF"/><rect x="6" width="4" height="16" fill="#fff"/><rect y="6" width="16" height="4" fill="#fff"/>'),
    PT: wrap('<rect width="14" height="36" fill="#006600"/><rect x="14" width="22" height="36" fill="#FF0000"/><circle cx="14" cy="18" r="4.5" fill="#FFCC00"/>'),
    SPORTS: wrap('<rect width="36" height="36" fill="#1e293b"/><circle cx="18" cy="18" r="10" fill="none" stroke="#93c5fd" stroke-width="2"/><polygon points="18,12 23,16 21,22 15,22 13,16" fill="#93c5fd"/>'),
    FAV: wrap('<rect width="36" height="36" fill="#1e293b"/><polygon points="18,8 21,15 28.5,15.5 22.8,20.4 24.5,27.8 18,23.8 11.5,27.8 13.2,20.4 7.5,15.5 15,15" fill="#fbbf24"/>'),
    RECENT: wrap('<rect width="36" height="36" fill="#1e293b"/><circle cx="18" cy="18" r="9.5" fill="none" stroke="#94a3b8" stroke-width="2.2"/><path d="M18 12v6l4 2.5" fill="none" stroke="#e2e8f0" stroke-width="2.2" stroke-linecap="round"/>'),
    CUSTOM: wrap('<rect width="36" height="36" fill="#1e293b"/><path d="M18 10v16M10 18h16" stroke="#94a3b8" stroke-width="2.6" stroke-linecap="round"/>')
  };

  return function getFlag(code) {
    const c = String(code || '').toUpperCase();
    if (c === 'IR' || c === 'IR_SAT' || c === 'FA') {
      return '<img src="../assets/ic_flag_ir.png" alt="IR" />';
    }
    if (c === 'EN' || c === 'GB') return map.UK;
    return map[c] || wrap('<rect width="36" height="36" fill="#334155"/><circle cx="18" cy="18" r="9" fill="none" stroke="#cbd5e1" stroke-width="1.8"/><ellipse cx="18" cy="18" rx="4.5" ry="9" fill="none" stroke="#cbd5e1" stroke-width="1.5"/><line x1="9" y1="18" x2="27" y2="18" stroke="#cbd5e1" stroke-width="1.5"/>');
  };
})();
