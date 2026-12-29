'use strict';

const MAX_SERVERS_PER_CHANNEL = 15;
const UNRANKED = 1000;

const PINNED_COUNTRIES = [
  {
    code: 'IR_SAT',
    nameFa: 'ماهواره ایران',
    nameEn: 'Iran (Satellite)',
    flag: 'IR',
    playlistUrls: [
      'https://raw.githubusercontent.com/shayanline/iptv-iran/main/playlists/iran-all-streams.m3u',
      'https://raw.githubusercontent.com/shayanline/iptv-iran/main/playlists/iran.m3u',
      'https://raw.githubusercontent.com/shayanline/iptv-iran/main/playlists/iran-compat.m3u',
      'https://raw.githubusercontent.com/Samhouston010/persiana-tv-epg/main/persiana.m3u',
      'https://raw.githubusercontent.com/Samhouston010/persiana-tv-epg/main/persian_all.m3u',
      'https://raw.githubusercontent.com/Samhouston010/persiana-tv-epg/main/stable.m3u',
      'https://raw.githubusercontent.com/Samhouston010/persiana-tv-epg/main/all.m3u',
      'https://iptv-org.github.io/iptv/languages/fas.m3u',
      'https://iptv-org.github.io/iptv/countries/ir.m3u',
      'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/ir.m3u',
      'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/fr.m3u'
    ]
  },
  {
    code: 'IR',
    nameFa: 'ایران (ملی)',
    nameEn: 'Iran (National)',
    flag: 'IR',
    playlistUrls: [
      'https://raw.githubusercontent.com/shayanline/iptv-iran/main/playlists/iran-all-streams.m3u',
      'https://raw.githubusercontent.com/shayanline/iptv-iran/main/playlists/iran.m3u',
      'https://raw.githubusercontent.com/shayanline/iptv-iran/main/playlists/iran-compat.m3u',
      'https://raw.githubusercontent.com/Samhouston010/persiana-tv-epg/main/irib.m3u',
      'https://raw.githubusercontent.com/Samhouston010/persiana-tv-epg/main/stable.m3u',
      'https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_iran.m3u8',
      'https://iptv-org.github.io/iptv/countries/ir.m3u',
      'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/ir.m3u',
      'https://iptv-org.github.io/iptv/languages/fas.m3u'
    ]
  },
  {
    code: 'TR',
    nameFa: 'ترکیه',
    nameEn: 'Turkey',
    flag: 'TR',
    playlistUrls: [
      'https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_turkey.m3u8',
      'https://raw.githubusercontent.com/merihfiliz/m3u-tv-list/main/tr-tv.m3u',
      'https://raw.githubusercontent.com/alpayaydemir-ui/tv-kanal-listesi/main/turkiye-ucretsiz.m3u',
      'https://raw.githubusercontent.com/McRizzz/German-Turkish-iptv-playlist/main/german-turkish-channels.m3u',
      'https://iptv-org.github.io/iptv/countries/tr.m3u',
      'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/tr.m3u',
      'https://iptv-org.github.io/iptv/languages/tur.m3u'
    ]
  },
  {
    code: 'SPORTS',
    nameFa: 'ورزش جهانی',
    nameEn: 'World Sports',
    flag: 'SPORTS',
    playlistUrls: [
      'https://iptv-org.github.io/iptv/categories/sports.m3u',
      'https://raw.githubusercontent.com/shayanline/iptv-iran/main/playlists/iran-all-streams.m3u',
      'https://raw.githubusercontent.com/merihfiliz/m3u-tv-list/main/tr-tv.m3u',
      'https://raw.githubusercontent.com/alpayaydemir-ui/tv-kanal-listesi/main/turkiye-ucretsiz.m3u',
      'https://raw.githubusercontent.com/Free-TV/IPTV/master/playlist.m3u8',
      'https://iptv-org.github.io/iptv/countries/tr.m3u',
      'https://iptv-org.github.io/iptv/countries/ir.m3u'
    ]
  },
  {
    code: 'US',
    nameFa: 'آمریکا',
    nameEn: 'USA',
    flag: 'US',
    playlistUrls: [
      'https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_usa.m3u8',
      'https://iptv-org.github.io/iptv/countries/us.m3u',
      'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/us.m3u'
    ]
  },
  {
    code: 'UK',
    nameFa: 'انگلیس',
    nameEn: 'UK',
    flag: 'UK',
    playlistUrls: [
      'https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_uk.m3u8',
      'https://iptv-org.github.io/iptv/countries/uk.m3u',
      'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/uk.m3u'
    ]
  },
  {
    code: 'DE',
    nameFa: 'آلمان',
    nameEn: 'Germany',
    flag: 'DE',
    playlistUrls: [
      'https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_germany.m3u8',
      'https://raw.githubusercontent.com/McRizzz/German-Turkish-iptv-playlist/main/german-turkish-channels.m3u',
      'https://iptv-org.github.io/iptv/countries/de.m3u',
      'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/de.m3u'
    ]
  },
  {
    code: 'FR',
    nameFa: 'فرانسه',
    nameEn: 'France',
    flag: 'FR',
    playlistUrls: [
      'https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_france.m3u8',
      'https://iptv-org.github.io/iptv/countries/fr.m3u',
      'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/fr.m3u'
    ]
  },
  {
    code: 'AE',
    nameFa: 'امارات',
    nameEn: 'UAE',
    flag: 'AE',
    playlistUrls: [
      'https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_united_arab_emirates.m3u8',
      'https://iptv-org.github.io/iptv/countries/ae.m3u',
      'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/ae.m3u'
    ]
  }
];

const OPTIONAL_COUNTRIES = [
  { code: 'ES', nameFa: 'اسپانیا', nameEn: 'Spain', flag: 'ES', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_spain.m3u8', 'https://iptv-org.github.io/iptv/countries/es.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/es.m3u'] },
  { code: 'IT', nameFa: 'ایتالیا', nameEn: 'Italy', flag: 'IT', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_italy.m3u8', 'https://iptv-org.github.io/iptv/countries/it.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/it.m3u'] },
  { code: 'RU', nameFa: 'روسیه', nameEn: 'Russia', flag: 'RU', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_russia.m3u8', 'https://iptv-org.github.io/iptv/countries/ru.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/ru.m3u'] },
  { code: 'NL', nameFa: 'هلند', nameEn: 'Netherlands', flag: 'NL', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_netherlands.m3u8', 'https://iptv-org.github.io/iptv/countries/nl.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/nl.m3u'] },
  { code: 'CA', nameFa: 'کانادا', nameEn: 'Canada', flag: 'CA', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_canada.m3u8', 'https://iptv-org.github.io/iptv/countries/ca.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/ca.m3u'] },
  { code: 'AU', nameFa: 'استرالیا', nameEn: 'Australia', flag: 'AU', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_australia.m3u8', 'https://iptv-org.github.io/iptv/countries/au.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/au.m3u'] },
  { code: 'BR', nameFa: 'برزیل', nameEn: 'Brazil', flag: 'BR', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_brazil.m3u8', 'https://iptv-org.github.io/iptv/countries/br.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/br.m3u'] },
  { code: 'AR', nameFa: 'آرژانتین', nameEn: 'Argentina', flag: 'AR', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_argentina.m3u8', 'https://iptv-org.github.io/iptv/countries/ar.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/ar.m3u'] },
  { code: 'IN', nameFa: 'هند', nameEn: 'India', flag: 'IN', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_india.m3u8', 'https://iptv-org.github.io/iptv/countries/in.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/in.m3u'] },
  { code: 'JP', nameFa: 'ژاپن', nameEn: 'Japan', flag: 'JP', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_japan.m3u8', 'https://iptv-org.github.io/iptv/countries/jp.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/jp.m3u'] },
  { code: 'KR', nameFa: 'کره جنوبی', nameEn: 'South Korea', flag: 'KR', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_korea.m3u8', 'https://iptv-org.github.io/iptv/countries/kr.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/kr.m3u'] },
  { code: 'SA', nameFa: 'عربستان', nameEn: 'Saudi Arabia', flag: 'SA', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_saudi_arabia.m3u8', 'https://iptv-org.github.io/iptv/countries/sa.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/sa.m3u'] },
  { code: 'IQ', nameFa: 'عراق', nameEn: 'Iraq', flag: 'IQ', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_iraq.m3u8', 'https://iptv-org.github.io/iptv/countries/iq.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/iq.m3u'] },
  { code: 'AF', nameFa: 'افغانستان', nameEn: 'Afghanistan', flag: 'AF', playlistUrls: ['https://iptv-org.github.io/iptv/countries/af.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/af.m3u'] },
  { code: 'AZ', nameFa: 'آذربایجان', nameEn: 'Azerbaijan', flag: 'AZ', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_azerbaijan.m3u8', 'https://iptv-org.github.io/iptv/countries/az.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/az.m3u'] },
  { code: 'SE', nameFa: 'سوئد', nameEn: 'Sweden', flag: 'SE', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_sweden.m3u8', 'https://iptv-org.github.io/iptv/countries/se.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/se.m3u'] },
  { code: 'CH', nameFa: 'سوئیس', nameEn: 'Switzerland', flag: 'CH', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_switzerland.m3u8', 'https://iptv-org.github.io/iptv/countries/ch.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/ch.m3u'] },
  { code: 'PL', nameFa: 'لهستان', nameEn: 'Poland', flag: 'PL', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_poland.m3u8', 'https://iptv-org.github.io/iptv/countries/pl.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/pl.m3u'] },
  { code: 'GR', nameFa: 'یونان', nameEn: 'Greece', flag: 'GR', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_greece.m3u8', 'https://iptv-org.github.io/iptv/countries/gr.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/gr.m3u'] },
  { code: 'PT', nameFa: 'پرتغال', nameEn: 'Portugal', flag: 'PT', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_portugal.m3u8', 'https://iptv-org.github.io/iptv/countries/pt.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/pt.m3u'] },
  { code: 'EG', nameFa: 'مصر', nameEn: 'Egypt', flag: 'EG', playlistUrls: ['https://iptv-org.github.io/iptv/countries/eg.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/eg.m3u'] },
  { code: 'PK', nameFa: 'پاکستان', nameEn: 'Pakistan', flag: 'PK', playlistUrls: ['https://iptv-org.github.io/iptv/countries/pk.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/pk.m3u'] },
  { code: 'MX', nameFa: 'مکزیک', nameEn: 'Mexico', flag: 'MX', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_mexico.m3u8', 'https://iptv-org.github.io/iptv/countries/mx.m3u'] },
  { code: 'CN', nameFa: 'چین', nameEn: 'China', flag: 'CN', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_china.m3u8', 'https://iptv-org.github.io/iptv/countries/cn.m3u'] },
  { code: 'NO', nameFa: 'نروژ', nameEn: 'Norway', flag: 'NO', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_norway.m3u8', 'https://iptv-org.github.io/iptv/countries/no.m3u'] },
  { code: 'FI', nameFa: 'فنلاند', nameEn: 'Finland', flag: 'FI', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_finland.m3u8', 'https://iptv-org.github.io/iptv/countries/fi.m3u'] },
  { code: 'AT', nameFa: 'اتریش', nameEn: 'Austria', flag: 'AT', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_austria.m3u8', 'https://iptv-org.github.io/iptv/countries/at.m3u'] },
  { code: 'BE', nameFa: 'بلژیک', nameEn: 'Belgium', flag: 'BE', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_belgium.m3u8', 'https://iptv-org.github.io/iptv/countries/be.m3u'] },
  { code: 'DK', nameFa: 'دانمارک', nameEn: 'Denmark', flag: 'DK', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_denmark.m3u8', 'https://iptv-org.github.io/iptv/countries/dk.m3u'] },
  { code: 'IE', nameFa: 'ایرلند', nameEn: 'Ireland', flag: 'IE', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_ireland.m3u8', 'https://iptv-org.github.io/iptv/countries/ie.m3u'] },
  { code: 'NZ', nameFa: 'نیوزیلند', nameEn: 'New Zealand', flag: 'NZ', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_new_zealand.m3u8', 'https://iptv-org.github.io/iptv/countries/nz.m3u'] },
  { code: 'ZA', nameFa: 'آفریقای جنوبی', nameEn: 'South Africa', flag: 'ZA', playlistUrls: ['https://iptv-org.github.io/iptv/countries/za.m3u', 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/za.m3u'] },
  { code: 'UA', nameFa: 'اوکراین', nameEn: 'Ukraine', flag: 'UA', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_ukraine.m3u8', 'https://iptv-org.github.io/iptv/countries/ua.m3u'] },
  { code: 'RO', nameFa: 'رومانی', nameEn: 'Romania', flag: 'RO', playlistUrls: ['https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_romania.m3u8', 'https://iptv-org.github.io/iptv/countries/ro.m3u'] }
];

const ALL_COUNTRIES = [...PINNED_COUNTRIES, ...OPTIONAL_COUNTRIES];

const NATIONAL_URL_TOKENS = ['telewebion.ir', 'live.irib', 'irib.ir', '185.9.2.18', 'sedasima', 'sima.'];
const NATIONAL_NAME_TOKENS = [
  'irib', 'irinn', 'ifilm', 'nasim', 'namayesh', 'mostanad', 'varzesh', 'pooya', 'nahal',
  'omid', 'ofogh', 'tamasha', 'salamat', 'amoozesh', 'amouzesh', 'quran', 'tehran tv',
  'tehrantv', 'khabar', 'press tv', 'presstv', 'hispan tv', 'hispantv', 'alalam', 'al-alam',
  'abadan', 'aflak', 'aftab', 'alborz', 'baran', 'boushehr', 'bushehr', 'dena', 'esfahan',
  'isfahan', 'fars tv', 'farstv', 'golestan', 'guilan', 'hamedan', 'hamadan', 'ilam',
  'kerman', 'kermanshah', 'khalij', 'khorasan', 'khouzestan', 'khuzestan', 'kordestan',
  'lorestan', 'mazandaran', 'noor tv', 'noortv', 'qazvin', 'qom', 'sabalan', 'sahand',
  'semnan', 'shoma', 'tabarestan', 'yazd', 'zagros', 'zanjan', 'sahartv', 'sahar tv',
  'jamejam', 'jam-e-jam', 'sepehr'
];

const GENERIC_GROUPS = new Set(['', 'undefined', 'general', 'culture', 'religious', 'education', 'business', 'travel', 'outdoor']);
const WORD_NEWS = /\b(news|haber|irinn|khabar|akhbar|cnn|bbc|euronews|press)\b|خبر|اخبار/i;
const WORD_SPORTS = /\b(sport|sports|spor|football|soccer|varzesh|espn|bein|dazn|eurosport|ufc|boxing|tennis|racing|f1|nba|nfl)\b|ورزش|فوتبال/i;
const WORD_MUSIC = /\b(music|muzik|müzik|mtv|pmc|avang|radio\s*javan|4music|kral\s*pop|kral\s*tv|power\s*turk|dream\s*turk|number\s*1|nr1)\b|موسیقی|موزیک/i;
const WORD_MOVIES = /\b(movie|movies|film|cinema|sinema|series|namayesh|tamasha|ifilm|drama|flix|hbo)\b|فیلم|سریال|سینما|نمایش|تماشا/i;
const WORD_KIDS = /\b(kids|kid|child|children|cartoon|cocuk|çocuk|pooya|nahal|omid|junior|disney|nickelodeon|anime)\b|کودک|پویا|نهال/i;
const WORD_DOC = /\b(doc|docs|documentary|belgesel|mostanad|nat\s*geo|national\s*geographic|discovery|history|nature|science)\b|مستند/i;
const WORD_ENT = /\b(entertainment|comedy|nasim|lifestyle|variety|family)\b|سرگرمی|نسیم/i;

const CANONICAL_ALIASES = {
  iribtv1: 'irib1', tv1ir: 'irib1', iribtv2: 'irib2', tv2ir: 'irib2',
  iribtv3: 'irib3', tv3ir: 'irib3', iribtv4: 'irib4', tv4ir: 'irib4',
  iribtv5: 'irib5', iribtv5tehrantv: 'irib5', tehrantv: 'irib5',
  varzeshtv: 'iribvarzesh', namayeshtv: 'iribnamayesh', nasim: 'iribnasim',
  mostanad: 'iribmostanad', pooya: 'iribpooya', pooyatv: 'iribpooya', iribpooyanahal: 'iribpooya',
  trtspor1: 'trtspor', trtspor2: 'trtsporyildiz', asporsd: 'aspor', htsportv: 'htspor',
  '360tv': '360', persianasport: 'persianasportfight', persianafight: 'persianasportfight',
  persianasportfight: 'persianasportfight',
  'شبکه1': 'irib1', 'شبکه۱': 'irib1', 'شبکه2': 'irib2', 'شبکه۲': 'irib2',
  'شبکه3': 'irib3', 'شبکه۳': 'irib3', 'شبکه4': 'irib4', 'شبکه۴': 'irib4',
  'شبکه5': 'irib5', 'شبکه۵': 'irib5', 'شبکهتهران': 'irib5',
  'ورزش': 'iribvarzesh', 'نسیم': 'iribnasim', 'نمایش': 'iribnamayesh', 'تماشا': 'iribtamasha',
  'پویا': 'iribpooya', 'خبر': 'irinn', 'مستند': 'iribmostanad', 'قرآن': 'iribquran',
  'سلامت': 'iribsalamat', 'آموزش': 'iribamouzesh', 'افق': 'iribofogh',
  ifilm: 'ifilmpersian', family: 'persianafamily', cinema: 'persianacinema',
  series: 'persianaseries', comedy: 'persianacomedy', iranian: 'persianairan',
  persianairan: 'persianairan', persianairanian: 'persianairan',
  nowtv: 'now', startvhd: 'startv', kanaldhd: 'kanald', showtvhd: 'showtv',
  atvhd: 'atv', tv8hd: 'tv8', ntvhd: 'ntv', cnnturkhd: 'cnnturk',
  haberturkhd: 'haberturktv', haberturk: 'haberturktv'
};

const TOP_CHANNELS = {
  IR_SAT: [
    ['iraninternational', 'iranintl'], ['persianacinema'], ['persianaseries'],
    ['persianasport', 'persianafight'], ['persianairanian', 'persianairan'], ['persianafamily'],
    ['persianacomedy'], ['persianaturkiye'], ['bbcpersian', 'bbcfarsi'],
    ['voapersian', 'voafarsi'], ['manoto'], ['gemtv', 'gemseries', 'gembollywood', 'gemriver'],
    ['4utv'], ['avang'], ['pmc'], ['tapesh', 'pbctapesh'], ['radiojavan', 'rjtv'],
    ['afrafilm'], ['afraseries'], ['avaseries'], ['4music'], ['247box'],
    ['cafefilm'], ['persianajunior'], ['persianadocs', 'persianavibe', 'persianafolk', 'persiananostalgia']
  ],
  IR: [
    ['irib1', 'iribtv1', 'tv1ir'], ['irib2', 'iribtv2', 'tv2ir'], ['irib3', 'iribtv3', 'tv3ir'],
    ['nasim', 'iribnasim'], ['varzesh', 'iribvarzesh'], ['namayesh', 'iribnamayesh'],
    ['ifilmpersian', 'ifilmfa', 'ifilm'], ['mostanad', 'iribmostanad'],
    ['irib4', 'iribtv4', 'tv4ir'], ['irib5', 'iribtv5', 'tehrantv'],
    ['pooya', 'iribpooya', 'nahal'], ['tamasha', 'iribtamasha'], ['ofogh', 'iribofogh'],
    ['irinn', 'khabar'], ['salamat', 'iribsalamat'], ['amoozesh', 'amouzesh'],
    ['omid', 'iribomid'], ['quran', 'iribquran'], ['iribuhd', 'faratar'],
    ['jamejam'], ['sahartv'], ['presstv'], ['farstv'], ['esfahan', 'isfahan'],
    ['khorasan', 'tabriz', 'sahand', 'abadan']
  ],
  TR: [
    ['trt1'], ['atv'], ['kanald'], ['showtv'], ['startv'],
    ['now', 'foxturkiye', 'foxtr'], ['tv8'], ['kanal7'],
    ['trtspor1', 'trtspor'], ['trtsporyildiz', 'trtspor2'], ['aspor'], ['htspor'],
    ['tivibuspor'], ['trthaber'], ['cnnturk'], ['ntv'], ['haberturk'], ['ahaber'],
    ['beyaztv'], ['tlc'], ['dmax'], ['tv85', 'tv8bucuk'], ['a2tv'],
    ['trtbelgesel'], ['trtcocuk', 'trt2', 'teve2', '360', '24tv']
  ],
  SPORTS: [
    ['persianasport', 'persianafight'], ['iribvarzesh', 'varzesh'], ['irib3', 'iribtv3'],
    ['trtspor1', 'trtspor'], ['trtsporyildiz', 'trtspor2'], ['aspor'], ['htspor'],
    ['tivibuspor'], ['beinsportsxtra', 'beinsports', 'bein'], ['cbssportsgolazo', 'cbssports'],
    ['fifaplus', 'fifa'], ['realmadridtv'], ['eurosport1', 'eurosport'], ['eurosport2'],
    ['redbulltv', 'redbull'], ['skysports'], ['espn'], ['dazn'], ['foxsports'],
    ['aliraqiasport'], ['sharjahsports'], ['ksasports'], ['fbtv'], ['tjktv']
  ]
};

const ATTR_REGEX = /([a-zA-Z0-9_-]+)\s*=\s*"([^"]*)"/g;
const QUALITY_REGEX = /\b(2160p|4K|UHD|1080p|FHD|720p|HD|576p|480p|360p|SD)\b/i;
const PAREN_CLEAN_REGEX = /\s*[([](?:2160p|4K|UHD|1080p|FHD|720p|HD|576p|480p|360p|SD|Geo-blocked|Not 24\/7|Online)[)\]]/gi;
const QUALITY_TAIL_REGEX = /\s*(?:\(\s*(?:2160p|4k|uhd|1080p|fhd|720p|hd|576p|480p|360p|sd)\s*\)|\[\s*(?:2160p|4k|uhd|1080p|fhd|720p|hd|576p|480p|360p|sd)\s*\]|\b(?:2160p|4k|uhd|1080p|fhd|720p|hd|576p|480p|360p|sd)\b)\s*$/i;
const COUNTRY_PAREN_REGEX = /\s*\((?:turkiye|turkey|iran|usa|united states|uk|germany|france)\)\s*$/i;
const NON_ALNUM_REGEX = /[^\p{L}\p{N}]+/gu;

function findDisplayNameCommaIndex(line) {
  let inQuotes = false;
  for (let i = 0; i < line.length; i++) {
    const ch = line[i];
    if (ch === '"') inQuotes = !inQuotes;
    if (ch === ',' && !inQuotes) return i;
  }
  return line.lastIndexOf(',');
}

function splitPipeHeaders(rawUrl) {
  const pipeIdx = rawUrl.indexOf('|');
  if (pipeIdx < 0) return { url: rawUrl, userAgent: null, referer: null };
  const url = rawUrl.slice(0, pipeIdx).trim();
  const rest = rawUrl.slice(pipeIdx + 1);
  let userAgent = null;
  let referer = null;
  for (const pair of rest.split('&')) {
    const eq = pair.indexOf('=');
    if (eq <= 0) continue;
    const k = pair.slice(0, eq).trim().toLowerCase();
    let v = pair.slice(eq + 1).trim();
    try { v = decodeURIComponent(v); } catch (_) {}
    if (k === 'user-agent' || k === 'http-user-agent') userAgent = v || null;
    if (k === 'referer' || k === 'referrer' || k === 'http-referer' || k === 'http-referrer') referer = v || null;
  }
  return { url, userAgent, referer };
}

function parseM3u(content, sourceName = '') {
  const lines = String(content || '').split(/\r?\n/);
  const results = [];
  let pending = null;

  for (const rawLine of lines) {
    const line = rawLine.trim().replace(/^\uFEFF/, '');
    if (!line) continue;

    if (/^#EXTINF/i.test(line)) {
      const attrs = {};
      ATTR_REGEX.lastIndex = 0;
      let m;
      while ((m = ATTR_REGEX.exec(line)) !== null) {
        attrs[m[1].toLowerCase()] = m[2].trim();
      }
      const commaIdx = findDisplayNameCommaIndex(line);
      const rawTitle = (commaIdx >= 0 && commaIdx + 1 < line.length)
        ? line.slice(commaIdx + 1).trim()
        : (attrs['tvg-name'] || '');
      const qMatch = QUALITY_REGEX.exec(rawTitle);
      const geoBlockedHint = /geo-blocked/i.test(rawTitle) || rawTitle.includes('Ⓖ') || /geo-blocked/i.test(attrs['group-title'] || '');
      const cleanName = (rawTitle || attrs['tvg-name'] || '')
        .replace(PAREN_CLEAN_REGEX, '')
        .replace(/[ⒼⓈ]/g, '')
        .replace(/\s{2,}/g, ' ')
        .trim();

      pending = {
        tvgId: attrs['tvg-id'] || '',
        name: cleanName,
        logoUrl: attrs['tvg-logo'] || '',
        groupTitle: attrs['group-title'] || '',
        userAgent: attrs['http-user-agent'] || null,
        referer: attrs['http-referrer'] || attrs['http-referer'] || null,
        qualityHint: qMatch ? qMatch[1].toUpperCase() : '',
        geoBlockedHint,
        sourceName
      };
    } else if (/^#EXTVLCOPT:/i.test(line) && pending) {
      const opt = line.slice(line.indexOf(':') + 1).trim();
      if (/^http-user-agent=/i.test(opt)) pending.userAgent = opt.split('=').slice(1).join('=').trim() || null;
      if (/^http-referr?er=/i.test(opt)) pending.referer = opt.split('=').slice(1).join('=').trim() || null;
    } else if (line.startsWith('#')) {
      continue;
    } else if (pending) {
      const split = splitPipeHeaders(line);
      if (/^https?:\/\//i.test(split.url)) {
        results.push({
          ...pending,
          name: pending.name || split.url.split('/').pop().split('?')[0] || 'Channel',
          url: split.url,
          userAgent: split.userAgent || pending.userAgent,
          referer: split.referer || pending.referer
        });
      }
      pending = null;
    }
  }
  return results;
}

function isNationalIranChannel(entry) {
  const urlLower = String(entry.url || '').toLowerCase();
  if (NATIONAL_URL_TOKENS.some((t) => urlLower.includes(t))) return true;
  const combined = `${entry.tvgId || ''} ${entry.name || ''}`.toLowerCase();
  return NATIONAL_NAME_TOKENS.some((t) => combined.includes(t));
}

function classifyCategory(groupTitle, channelName) {
  const nameLower = String(channelName || '').toLowerCase().trim();
  const hasAny = (list) => list.some((t) => nameLower.includes(t));

  if (hasAny(['irib namayesh', 'namayesh tv', 'irib tamasha', 'ifilm', 'gem series', 'gem bollywood', 'gem river', 'gem rubix', 'gem film', 'persiana cinema', 'persiana series', 'persiana iranian', 'persiana family', 'persiana korea', 'persiana latino', 'afra film', 'afra series', 'ava series', 'cafe film', 'meta film', 'newflix', 'grand cinema', 'bravo farsi'])) return 'MOVIES';
  if (hasAny(['pmc', 'avang', 'radio javan', '4music', '4 music', 'afn tv', '4kurd', 'persiana folk', 'persiana vibe', 'persiana nostalgia', 'trt müzik', 'trt muzik', 'kral pop', 'kral tv', 'power turk', 'powertürk', 'powerturk', 'dream turk', 'dream türk', 'number1', 'number 1', 'nr1', 'tmb tv', 'radyo'])) return 'MUSIC';
  if (hasAny(['irib varzesh', 'varzesh tv', 'persiana fight', 'persiana sport', 'trt spor', 'a spor', 'fb tv', 'gs tv', 'tjk tv', 's sport', 'bein sport', 'eurosport', 'sky sports', 'fox sports', 'cbs sports', 'espn', 'dazn', 'ht spor', 'tivibu spor'])) return 'SPORTS';
  if (hasAny(['irib pooya', 'pooya', 'irib nahal', 'irib omid', 'persiana junior', 'persiana teen', 'trt çocuk', 'trt cocuk', 'minika'])) return 'KIDS';
  if (hasAny(['irib mostanad', 'mostanad', 'persiana docs', 'persiana travel', 'trt belgesel', 'nat geo', 'national geo', 'discovery'])) return 'DOCUMENTARY';
  if (hasAny(['irinn', 'iran international', 'bbc persian', 'voa persian', 'iran press', 'irane farda', 'iranefarda', 'trt haber', 'a haber', 'cnn turk', 'cnn türk', 'ntv', 'haberturk', 'habertürk', '24 tv', '360 tv', 'trt world', 'a news', 'a para'])) return 'NEWS';
  if (hasAny(['irib nasim', 'nasim', 'persiana comedy', 'persiana reality', 'persiana turkiye', '4u tv', '247 box', 'tapesh', 'manoto'])) return 'ENTERTAINMENT';

  const tokens = String(groupTitle || '').toLowerCase().split(/[;,/|]+/).map((s) => s.trim()).filter(Boolean);
  for (const tok of tokens) {
    if (tok === 'music') return 'MUSIC';
    if (['movies', 'movie', 'series', 'cinema', 'film', 'films'].includes(tok)) return 'MOVIES';
    if (tok === 'sports' || tok === 'sport') return 'SPORTS';
    if (tok === 'news') return 'NEWS';
    if (['kids', 'animation', 'children', 'cartoon'].includes(tok)) return 'KIDS';
    if (tok === 'documentary' || tok === 'documentaries') return 'DOCUMENTARY';
    if (['entertainment', 'comedy', 'lifestyle', 'classic'].includes(tok)) return 'ENTERTAINMENT';
  }

  const onlyGeneric = tokens.length === 0 || tokens.every((t) => GENERIC_GROUPS.has(t));
  if (onlyGeneric) {
    if (WORD_MUSIC.test(nameLower)) return 'MUSIC';
    if (WORD_MOVIES.test(nameLower)) return 'MOVIES';
    if (WORD_SPORTS.test(nameLower)) return 'SPORTS';
    if (WORD_KIDS.test(nameLower)) return 'KIDS';
    if (WORD_DOC.test(nameLower)) return 'DOCUMENTARY';
    if (WORD_NEWS.test(nameLower)) return 'NEWS';
    if (WORD_ENT.test(nameLower)) return 'ENTERTAINMENT';
  }
  return 'GENERAL';
}

function normalizeKey(tvgId, name) {
  const cleanId = String(tvgId || '')
    .trim()
    .replace(/@[a-z0-9_-]+$/i, '')
    .replace(/\.[a-z]{2}$/i, '')
    .toLowerCase();
  const raw = cleanId
    ? cleanId.replace(NON_ALNUM_REGEX, '')
    : String(name || '')
      .trim()
      .replace(COUNTRY_PAREN_REGEX, '')
      .replace(QUALITY_TAIL_REGEX, '')
      .toLowerCase()
      .replace(NON_ALNUM_REGEX, '');
  return CANONICAL_ALIASES[raw] || raw;
}

function rankChannel(countryCode, normalizedKey, displayName) {
  const list = TOP_CHANNELS[String(countryCode || '').toUpperCase()];
  if (!list) return UNRANKED;
  const keyClean = String(normalizedKey || '').toLowerCase().replace(NON_ALNUM_REGEX, '');
  const nameClean = String(displayName || '').toLowerCase().replace(NON_ALNUM_REGEX, '');

  for (let i = 0; i < list.length; i++) {
    for (const alias of list[i]) {
      if (alias.length <= 3) {
        if (keyClean === alias || nameClean === alias || nameClean.startsWith(alias)) {
          if (alias === 'now' && nameClean !== 'now' && !nameClean.startsWith('nowtv')) continue;
          if (alias === 'atv' && nameClean !== 'atv' && !nameClean.startsWith('atvtr') && !nameClean.startsWith('atvturk')) continue;
          if (alias === 'ntv' && nameClean !== 'ntv' && !nameClean.startsWith('ntvtr')) continue;
          if (alias === '360' && nameClean !== '360' && nameClean !== '360tv') continue;
          return i + 1;
        }
      } else if (keyClean.startsWith(alias) || nameClean.startsWith(alias) || keyClean.includes(alias)) {
        return i + 1;
      }
    }
  }
  return UNRANKED;
}

function qualityScore(hint) {
  switch (String(hint || '').toUpperCase()) {
    case '4K': case '2160P': case 'UHD': return 4;
    case '1080P': case 'FHD': return 3;
    case '720P': case 'HD': return 2;
    case '576P': case '480P': case 'SD': return 1;
    default: return 0;
  }
}

const IRAN_HALF_PRICE_SUFFIXES = [
  '.ir', 'telewebion.com', 'telewebion.ir', 'aparat.com', 'filimo.com', 'namava.ir',
  'irib.ir', 'movieland.af', 'arvanvod.ir', 'arvancloud.ir', 'arvanlive.ir',
  'lenz.ir', 'rubika.ir', 'tva.ir', 'abrha.ir', 'shatel.ir', 'asiatech.ir'
];
const IRAN_IP_PREFIXES = [
  '185.9.2.', '185.105.', '185.110.', '185.143.', '185.55.', '185.206.',
  '5.144.', '5.160.', '5.202.', '37.152.', '37.32.', '79.127.',
  '91.98.', '94.182.', '194.5.', '217.218.', '217.219.'
];

function isIranHalfPriceUrl(url, label = '') {
  const ll = String(label || '').toLowerCase();
  if (ll.includes('iran server') || ll.includes('سرور ایران') || ll.includes('نیم‌بها') || ll.includes('نیم بها')) return true;
  const raw = String(url || '').trim();
  if (!raw) return false;
  let host = '';
  try { host = new URL(raw).hostname.toLowerCase().replace(/^www\./, ''); } catch (_) { return false; }
  if (host.includes('sima.')) return true;
  if (IRAN_HALF_PRICE_SUFFIXES.some((s) => s.startsWith('.') ? host.endsWith(s) : (host === s || host.endsWith(`.${s}`)))) return true;
  return IRAN_IP_PREFIXES.some((p) => host.startsWith(p));
}

function sortServersForTurkeyIp(servers, countryCode, preferIranHalfPrice = false) {
  const isTurkey = String(countryCode || '').toUpperCase() === 'TR';
  const isIran = String(countryCode || '').toUpperCase() === 'IR';
  return [...servers].sort((a, b) => {
    if (preferIranHalfPrice) {
      const hpDiff = (isIranHalfPriceUrl(b.url, b.label) ? 1 : 0) - (isIranHalfPriceUrl(a.url, a.label) ? 1 : 0);
      if (hpDiff !== 0) return hpDiff;
    }
    const score = (s) => {
      const u = String(s.url || '').toLowerCase();
      if (isTurkey) {
        if (u.includes('dygvideo.dygdigital.com') || u.includes('medya.trt.com.tr') || u.includes('filbox/')) return 0;
        if (s.geoBlockedHint || (u.includes('daioncdn.net') && u.includes('sid='))) return 2;
        return 1;
      }
      if (s.geoBlockedHint) return 2;
      if (isIran && !preferIranHalfPrice && u.includes('telewebion.ir')) return 1;
      if (!preferIranHalfPrice && /(akamaized\.net|cloudfront\.net|cdn77\.org|persiana\.live|ard-mcdn\.de|antik\.sk|cdn-redge\.media|wns\.live|4utv\.live|247box\.live)/.test(u)) return -1;
      return 0;
    };
    const diff = score(a) - score(b);
    if (diff !== 0) return diff;
    const httpsDiff = (b.url.startsWith('https://') ? 1 : 0) - (a.url.startsWith('https://') ? 1 : 0);
    if (httpsDiff !== 0) return httpsDiff;
    const qDiff = qualityScore(b.qualityHint) - qualityScore(a.qualityHint);
    if (qDiff !== 0) return qDiff;
    const stA = String(a.sourceName || '').toLowerCase().includes('starter') ? 0 : 1;
    const stB = String(b.sourceName || '').toLowerCase().includes('starter') ? 0 : 1;
    return stA - stB;
  });
}

function aggregateChannels(entries, countryCode, favoritesSet = new Set(), serverMemory = {}, watchHistory = {}, preferIranHalfPrice = false) {
  const upper = String(countryCode || '').toUpperCase();
  const grouped = new Map();

  for (const entry of entries || []) {
    const key = normalizeKey(entry.tvgId, entry.name);
    if (!key) continue;
    if (!grouped.has(key)) grouped.set(key, []);
    grouped.get(key).push(entry);
  }

  const channels = [];
  for (const [key, group] of grouped.entries()) {
    const logoUrl = (group.find((g) => g.logoUrl) || {}).logoUrl || '';
    const names = group.map((g) => String(g.name || '').trim()).filter(Boolean);
    const displayName = names.sort((a, b) => (a.length + (a.length > 35 ? 10 : 0)) - (b.length + (b.length > 35 ? 10 : 0)))[0] || 'Channel';
    let category = upper === 'SPORTS' ? 'SPORTS' : 'GENERAL';
    if (upper !== 'SPORTS') {
      for (const g of group) {
        const c = classifyCategory(g.groupTitle, displayName);
        if (c !== 'GENERAL') {
          category = c;
          break;
        }
      }
    }

    const seenUrls = new Set();
    const streams = [];
    for (const item of group) {
      const url = String(item.url || '').trim();
      if (!url || seenUrls.has(url)) continue;
      seenUrls.add(url);
      const parts = [];
      if (item.qualityHint) parts.push(item.qualityHint);
      if (item.sourceName) parts.push(item.sourceName);
      if (item.geoBlockedHint) parts.push('Geo');
      streams.push({
        url,
        label: parts.join(' • ') || 'Server',
        qualityHint: item.qualityHint || '',
        sourceName: item.sourceName || '',
        userAgent: item.userAgent || null,
        referer: item.referer || null,
        geoBlockedHint: Boolean(item.geoBlockedHint),
        isIranHalfPrice: isIranHalfPriceUrl(url, parts.join(' '))
      });
    }
    if (streams.length === 0) continue;

    const sortedStreams = sortServersForTurkeyIp(streams, upper, preferIranHalfPrice).slice(0, MAX_SERVERS_PER_CHANNEL);
    const id = `${upper}:${key}`;
    const savedIdx = Math.max(0, Math.min(Number(serverMemory[id] || 0), sortedStreams.length - 1));
    channels.push({
      id,
      name: displayName,
      normalizedKey: key,
      logoUrl,
      countryCode: upper,
      category,
      servers: sortedStreams,
      isFavorite: favoritesSet.has(id),
      lastWorkingServerIndex: savedIdx,
      lastWatchedAt: Number(watchHistory[id] || 0)
    });
  }

  return channels.sort((a, b) => {
    const favDiff = (b.isFavorite ? 1 : 0) - (a.isFavorite ? 1 : 0);
    if (favDiff !== 0) return favDiff;
    const rankDiff = rankChannel(a.countryCode, a.normalizedKey, a.name) - rankChannel(b.countryCode, b.normalizedKey, b.name);
    if (rankDiff !== 0) return rankDiff;
    return a.name.toLowerCase().localeCompare(b.name.toLowerCase());
  });
}

module.exports = {
  PINNED_COUNTRIES,
  OPTIONAL_COUNTRIES,
  ALL_COUNTRIES,
  MAX_SERVERS_PER_CHANNEL,
  UNRANKED,
  parseM3u,
  isNationalIranChannel,
  classifyCategory,
  normalizeKey,
  rankChannel,
  isIranHalfPriceUrl,
  sortServersForTurkeyIp,
  aggregateChannels
};
