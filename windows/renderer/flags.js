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
    SA: wrap('<rect width="36" height="36" fill="#006C35"/><text x="18" y="18.2" font-family="Tahoma,Arial,sans-serif" font-size="6.4" font-weight="700" fill="#FFFFFF" text-anchor="middle" direction="rtl">لا إله إلا الله</text><path d="M9 22.8h17.2l1.6-1.2-1.6 2.8H9z" fill="#FFFFFF"/><rect x="24.2" y="21.4" width="1.4" height="3.2" rx="0.4" fill="#FFFFFF"/><circle cx="27.2" cy="22.8" r="0.9" fill="#FFFFFF"/>'),
    IQ: wrap('<rect width="36" height="12" fill="#CE1126"/><rect y="12" width="36" height="12" fill="#FFFFFF"/><rect y="24" width="36" height="12" fill="#000000"/><text x="18" y="20.4" font-family="Tahoma,Arial,sans-serif" font-size="6.9" font-weight="800" fill="#007A3D" text-anchor="middle" direction="rtl">الله أكبر</text>'),
    AF: wrap('<rect width="12" height="36" fill="#000000"/><rect x="12" width="12" height="36" fill="#BF0000"/><rect x="24" width="12" height="36" fill="#007A36"/><circle cx="18" cy="18" r="6.3" fill="none" stroke="#FFFFFF" stroke-width="1.3"/><path d="M13.3 21.5a5.5 5.5 0 0 1 0-7M22.7 21.5a5.5 5.5 0 0 0 0-7" fill="none" stroke="#FFFFFF" stroke-width="0.9"/><path d="M15.6 21v-4.2l2.4-2 2.4 2V21z" fill="#FFFFFF"/><rect x="17.3" y="17.6" width="1.4" height="3.4" fill="#BF0000"/><path d="M18 13.4v1.5" stroke="#FFFFFF" stroke-width="0.9"/>'),
    AZ: wrap('<rect width="36" height="12" fill="#00B5E2"/><rect y="12" width="36" height="12" fill="#EF3340"/><rect y="24" width="36" height="12" fill="#509E2F"/><circle cx="17" cy="18" r="4" fill="#fff"/><circle cx="18.3" cy="18" r="3.2" fill="#EF3340"/>'),
    SE: wrap('<rect width="36" height="36" fill="#006AA7"/><rect x="10" width="6" height="36" fill="#FECC00"/><rect y="15" width="36" height="6" fill="#FECC00"/>'),
    CH: wrap('<rect width="36" height="36" fill="#D52B1E"/><rect x="14" y="7" width="8" height="22" fill="#FFFFFF"/><rect x="7" y="14" width="22" height="8" fill="#FFFFFF"/>'),
    PL: wrap('<rect width="36" height="18" fill="#FFFFFF"/><rect y="18" width="36" height="18" fill="#DC143C"/>'),
    GR: wrap('<rect width="36" height="36" fill="#0D5EAF"/><rect y="4" width="36" height="4" fill="#fff"/><rect y="12" width="36" height="4" fill="#fff"/><rect y="20" width="36" height="4" fill="#fff"/><rect y="28" width="36" height="4" fill="#fff"/><rect width="16" height="16" fill="#0D5EAF"/><rect x="6" width="4" height="16" fill="#fff"/><rect y="6" width="16" height="4" fill="#fff"/>'),
    PT: wrap('<rect width="14" height="36" fill="#006600"/><rect x="14" width="22" height="36" fill="#FF0000"/><circle cx="14" cy="18" r="4.5" fill="#FFCC00"/>'),
    EG: wrap('<rect width="36" height="12" fill="#CE1126"/><rect y="12" width="36" height="12" fill="#FFFFFF"/><rect y="24" width="36" height="12" fill="#000000"/><polygon points="18,14 20.2,18.2 18,21 15.8,18.2" fill="#C09300"/>'),
    PK: wrap('<rect width="36" height="36" fill="#01411C"/><rect width="10" height="36" fill="#FFFFFF"/><circle cx="22.5" cy="18" r="7" fill="#FFFFFF"/><circle cx="24.8" cy="16.4" r="5.8" fill="#01411C"/><polygon points="27,13 27.9,15 30,15.1 28.4,16.5 28.9,18.5 27,17.4 25.1,18.5 25.6,16.5 24,15.1 26.1,15" fill="#FFFFFF"/>'),
    MX: wrap('<rect width="12" height="36" fill="#006847"/><rect x="12" width="12" height="36" fill="#FFFFFF"/><rect x="24" width="12" height="36" fill="#CE1126"/><circle cx="18" cy="18" r="3.4" fill="#8B5A2B"/>'),
    CN: wrap('<rect width="36" height="36" fill="#DE2910"/><polygon points="10,7 11.4,11 15.5,11 12.2,13.4 13.4,17.5 10,15 6.6,17.5 7.8,13.4 4.5,11 8.6,11" fill="#FFDE00"/><circle cx="19" cy="6.5" r="1.2" fill="#FFDE00"/><circle cx="21.5" cy="10" r="1.2" fill="#FFDE00"/><circle cx="21.2" cy="14" r="1.2" fill="#FFDE00"/><circle cx="18.6" cy="17" r="1.2" fill="#FFDE00"/>'),
    NO: wrap('<rect width="36" height="36" fill="#BA0C2F"/><rect x="9" width="8" height="36" fill="#FFFFFF"/><rect y="14" width="36" height="8" fill="#FFFFFF"/><rect x="11" width="4" height="36" fill="#00205B"/><rect y="16" width="36" height="4" fill="#00205B"/>'),
    FI: wrap('<rect width="36" height="36" fill="#FFFFFF"/><rect x="10" width="7" height="36" fill="#003580"/><rect y="14.5" width="36" height="7" fill="#003580"/>'),
    AT: h3('#ED2939', '#FFFFFF', '#ED2939'),
    BE: v3('#000000', '#FAE042', '#ED2939'),
    DK: wrap('<rect width="36" height="36" fill="#C60C30"/><rect x="11" width="5" height="36" fill="#FFFFFF"/><rect y="15.5" width="36" height="5" fill="#FFFFFF"/>'),
    IE: v3('#169B62', '#FFFFFF', '#FF883E'),
    NZ: wrap('<rect width="36" height="36" fill="#00247D"/><rect width="16" height="16" fill="#012169"/><path d="M8 0V16M0 8H16" stroke="#fff" stroke-width="4"/><path d="M8 0V16M0 8H16" stroke="#C8102E" stroke-width="2"/><circle cx="26" cy="12" r="2" fill="#CC142B" stroke="#fff" stroke-width="0.6"/><circle cx="29" cy="19" r="1.7" fill="#CC142B" stroke="#fff" stroke-width="0.6"/><circle cx="26" cy="27" r="2" fill="#CC142B" stroke="#fff" stroke-width="0.6"/><circle cx="22" cy="19" r="1.7" fill="#CC142B" stroke="#fff" stroke-width="0.6"/>'),
    ZA: wrap('<rect width="36" height="18" fill="#E03C31"/><rect y="18" width="36" height="18" fill="#001489"/><polygon points="0,0 18,18 0,36" fill="#007749"/><polygon points="0,4 14,18 0,32" fill="#000000"/><path d="M0,2 L16,18 L0,34 M16,18 H36" fill="none" stroke="#FFFFFF" stroke-width="3"/><path d="M0,0 L18,18 L0,36 M18,18 H36" fill="none" stroke="#007749" stroke-width="5"/>'),
    UA: wrap('<rect width="36" height="18" fill="#005BBB"/><rect y="18" width="36" height="18" fill="#FFD500"/>'),
    RO: v3('#002B7F', '#FCD116', '#CE1126'),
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
