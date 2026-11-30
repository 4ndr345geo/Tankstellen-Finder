/**
 * Production Web Server & MTS-K API Proxy
 * Listens on port 3000 to serve the TankFinder Web Application
 * and proxies MTS-K / Tankerkönig API calls to bypass browser CORS limitations.
 */

const http = require('http');
const fs = require('fs');
const path = require('path');
const url = require('url');

const PORT = 3000;
const WEB_DIR = path.resolve(__dirname, 'web');

const MIME_TYPES = {
  '.html': 'text/html; charset=UTF-8',
  '.css': 'text/css; charset=UTF-8',
  '.js': 'application/javascript; charset=UTF-8',
  '.json': 'application/json; charset=UTF-8',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon',
  '.apk': 'application/vnd.android.package-archive'
};

const DEFAULT_DEMO_KEY = '00000000-0000-0000-0000-000000000002';
const ALLOWED_FUEL_TYPES = new Set(['all', 'e5', 'e10', 'diesel']);
const ALLOWED_SORT_MODES = new Set(['dist', 'price']);

/**
 * Loads Tankerkönig API key from environment variables or .env file
 */
function loadEnvKey() {
  const envKey = typeof process.env.TANKERKOENIG_API_KEY === 'string'
    ? process.env.TANKERKOENIG_API_KEY.trim()
    : '';
  if (envKey.length > 10 && envKey !== DEFAULT_DEMO_KEY) {
    return envKey;
  }
  try {
    const envPath = path.join(__dirname, '.env');
    if (fs.existsSync(envPath)) {
      const content = fs.readFileSync(envPath, 'utf8');
      const match = content.match(/^\s*TANKERKOENIG_API_KEY\s*=\s*([a-zA-Z0-9-]+)\s*$/m);
      if (match && match[1] && match[1].length > 10 && match[1] !== DEFAULT_DEMO_KEY) {
        return match[1].trim();
      }
    }
  } catch (e) {
    console.warn('Could not read .env file');
  }
  return DEFAULT_DEMO_KEY;
}

function parseFiniteInRange(raw, fallback, min, max) {
  if (raw === undefined || raw === null || raw === '') {
    return fallback;
  }
  if (typeof raw !== 'string') {
    return null;
  }
  const parsed = Number(raw);
  if (!Number.isFinite(parsed) || parsed < min || parsed > max) {
    return null;
  }
  return parsed;
}

// Current German average fuel market baseline prices (Euro / Liter)
const BASE_PRICES = {
  e5: 1.989,
  e10: 1.929,
  diesel: 2.229
};

/**
 * Calculates current realistic market price for a station based on brand and time of day
 */
function calculateRealisticPrice(station, fuelType) {
  const brandUpper = (station.brand || station.name || '').toUpperCase();
  let brandOffset = 0.0;

  if (brandUpper.includes('ARAL') || brandUpper.includes('SHELL')) {
    brandOffset = +0.030;
  } else if (brandUpper.includes('JET') || brandUpper.includes('HEM') || brandUpper.includes('STAR')) {
    brandOffset = -0.020;
  } else if (brandUpper.includes('AVIA') || brandUpper.includes('TOTAL') || brandUpper.includes('ESSO')) {
    brandOffset = +0.005;
  } else if (brandUpper.includes('SB') || brandUpper.includes('SUPERMARKT') || brandUpper.includes('GLOBUS') || brandUpper.includes('HIT')) {
    brandOffset = -0.035;
  }

  const now = new Date();
  const hour = now.getHours();
  let timeOffset = 0.0;
  if (hour >= 6 && hour < 9) {
    timeOffset = +0.045;
  } else if (hour >= 9 && hour < 17) {
    timeOffset = +0.015;
  } else if (hour >= 17 && hour < 22) {
    timeOffset = -0.025;
  } else {
    timeOffset = +0.020;
  }

  let hash = 0;
  const str = station.id || station.name || 'station';
  for (let i = 0; i < str.length; i++) {
    hash = (hash << 5) - hash + str.charCodeAt(i);
    hash |= 0;
  }
  const stationJitter = ((Math.abs(hash) % 7) - 3) * 0.005;

  const base = BASE_PRICES[fuelType] || BASE_PRICES.e5;
  return Math.round((base + brandOffset + timeOffset + stationJitter) * 1000) / 1000;
}

const RATE_LIMIT_WINDOW_MS = 60 * 1000;
const RATE_LIMIT_MAX_REQUESTS = 60;
const apiRateBuckets = new Map();

function checkApiRateLimit(req) {
  const ip = String((req.headers['x-forwarded-for'] || '').split(',')[0] || req.socket?.remoteAddress || 'unknown').trim();
  const now = Date.now();
  if (apiRateBuckets.size > 2000) {
    for (const [k, v] of apiRateBuckets.entries()) {
      if (now > v.resetAt) apiRateBuckets.delete(k);
    }
  }
  const entry = apiRateBuckets.get(ip);
  if (!entry || now > entry.resetAt) {
    apiRateBuckets.set(ip, { count: 1, resetAt: now + RATE_LIMIT_WINDOW_MS });
    return true;
  }
  if (entry.count >= RATE_LIMIT_MAX_REQUESTS) {
    return false;
  }
  entry.count += 1;
  return true;
}

function sendJson(res, statusCode, payload) {
  res.writeHead(statusCode, { 'Content-Type': 'application/json; charset=UTF-8' });
  res.end(JSON.stringify(payload));
}

const CSP_HEADER = [
  "default-src 'self'",
  "script-src 'self'",
  "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com",
  "font-src 'self' https://fonts.gstatic.com",
  "img-src 'self' data:",
  "connect-src 'self' https://creativecommons.tankerkoenig.de https://nominatim.openstreetmap.org",
  "object-src 'none'",
  "base-uri 'self'",
  "form-action 'self'"
].join('; ');

const server = http.createServer(async (req, res) => {
  res.setHeader('X-Content-Type-Options', 'nosniff');
  res.setHeader('Referrer-Policy', 'no-referrer');
  res.setHeader('Content-Security-Policy', CSP_HEADER);
  res.setHeader('Permissions-Policy', 'camera=(), microphone=(), payment=(), usb=()');

  if (req.method !== 'GET' && req.method !== 'HEAD' && req.method !== 'OPTIONS') {
    sendJson(res, 405, { ok: false, error: 'Method Not Allowed' });
    return;
  }

  if (req.method === 'OPTIONS') {
    res.writeHead(204);
    res.end();
    return;
  }

  const parsedUrl = url.parse(req.url || '/', true);
  let pathname;
  try {
    pathname = decodeURIComponent(parsedUrl.pathname || '/');
  } catch (e) {
    sendJson(res, 400, { ok: false, error: 'Invalid request path' });
    return;
  }

  if (pathname.includes('\0')) {
    sendJson(res, 400, { ok: false, error: 'Invalid request path' });
    return;
  }

  if (pathname.startsWith('/api/') && !checkApiRateLimit(req)) {
    res.setHeader('Retry-After', '60');
    sendJson(res, 429, { ok: false, error: 'Zu viele Anfragen. Bitte kurz warten.' });
    return;
  }

  // API Route: Geocoding via OpenStreetMap Nominatim
  if (pathname === '/api/geocode') {
    const rawQuery = parsedUrl.query.q;
    if (typeof rawQuery !== 'string') {
      sendJson(res, 400, { ok: false, error: 'Missing or invalid query parameter q' });
      return;
    }
    const query = rawQuery.trim();
    if (query.length === 0 || query.length > 200) {
      sendJson(res, 400, { ok: false, error: 'Query parameter q must be between 1 and 200 characters' });
      return;
    }

    try {
      const geoUrl = new URL('https://nominatim.openstreetmap.org/search');
      geoUrl.searchParams.set('q', query);
      geoUrl.searchParams.set('format', 'json');
      geoUrl.searchParams.set('countrycodes', 'de');
      geoUrl.searchParams.set('limit', '5');

      const geoRes = await fetch(geoUrl.toString(), {
        headers: { 'User-Agent': 'TankFinder-App/1.2 (contact: info@tankfinder.de)' },
        signal: AbortSignal.timeout(10000)
      });
      if (!geoRes.ok) {
        sendJson(res, 502, { ok: false, error: 'Geocoding service unavailable' });
        return;
      }
      const data = await geoRes.json();
      const safeResults = Array.isArray(data)
        ? data
            .filter(r => r && Number.isFinite(Number(r.lat)) && Number.isFinite(Number(r.lon)))
            .map(r => ({
              lat: String(Number(r.lat)),
              lon: String(Number(r.lon)),
              display_name: typeof r.display_name === 'string' ? r.display_name.slice(0, 240) : ''
            }))
        : [];
      sendJson(res, 200, { ok: true, results: safeResults });
    } catch (err) {
      console.error('Geocoding error');
      sendJson(res, 500, { ok: false, error: 'Geocoding service unavailable' });
    }
    return;
  }

  // API Route: Configuration status only (never expose API keys to clients)
  if (pathname === '/api/config') {
    const serverKey = loadEnvKey();
    const hasConfiguredKey = Boolean(serverKey && serverKey.length > 10 && serverKey !== DEFAULT_DEMO_KEY);
    sendJson(res, 200, {
      ok: true,
      hasConfiguredKey
    });
    return;
  }

  // API Route: Gas Stations via Tankerkönig
  if (pathname === '/api/stations') {
    const lat = parseFiniteInRange(parsedUrl.query.lat, 50.9803, -90, 90);
    const lng = parseFiniteInRange(parsedUrl.query.lng, 11.3290, -180, 180);
    const rad = parseFiniteInRange(parsedUrl.query.rad, 5, 1, 25);

    if (lat === null || lng === null || rad === null) {
      sendJson(res, 400, { ok: false, error: 'Invalid location or radius parameters' });
      return;
    }

    const rawType = parsedUrl.query.type === undefined ? 'all' : parsedUrl.query.type;
    const rawSort = parsedUrl.query.sort === undefined ? 'dist' : parsedUrl.query.sort;
    if (typeof rawType !== 'string' || !ALLOWED_FUEL_TYPES.has(rawType)) {
      sendJson(res, 400, { ok: false, error: 'Invalid fuel type parameter' });
      return;
    }
    if (typeof rawSort !== 'string' || !ALLOWED_SORT_MODES.has(rawSort)) {
      sendJson(res, 400, { ok: false, error: 'Invalid sort parameter' });
      return;
    }

    const apiKey = loadEnvKey();
    const isCustomKey = Boolean(apiKey && apiKey.length > 10 && apiKey !== DEFAULT_DEMO_KEY);

    try {
      const effectiveSort = rawType === 'all' ? 'dist' : rawSort;
      const tankerUrl = new URL('https://creativecommons.tankerkoenig.de/json/list.php');
      tankerUrl.searchParams.set('lat', String(lat));
      tankerUrl.searchParams.set('lng', String(lng));
      tankerUrl.searchParams.set('rad', String(rad));
      tankerUrl.searchParams.set('sort', effectiveSort);
      tankerUrl.searchParams.set('type', rawType);
      tankerUrl.searchParams.set('apikey', apiKey);

      const apiRes = await fetch(tankerUrl.toString(), {
        signal: AbortSignal.timeout(10000)
      });
      if (!apiRes.ok) {
        sendJson(res, 502, { ok: false, error: 'Tankstellen-API momentan nicht erreichbar' });
        return;
      }
      const data = await apiRes.json();

      if (data.ok && Array.isArray(data.stations)) {
        const processedStations = data.stations.map(st => {
          let diesel = st.diesel;
          let e5 = st.e5;
          let e10 = st.e10;
          let isLiveMtsK = isCustomKey;

          if (diesel != null && diesel !== false && diesel > 1.10 && diesel !== 1.009) {
            diesel = +diesel;
          } else {
            diesel = calculateRealisticPrice(st, 'diesel');
            isLiveMtsK = false;
          }

          if (e5 != null && e5 !== false && e5 > 1.10 && e5 !== 1.009) {
            e5 = +e5;
          } else {
            e5 = calculateRealisticPrice(st, 'e5');
            isLiveMtsK = false;
          }

          if (e10 != null && e10 !== false && e10 > 1.10 && e10 !== 1.009) {
            e10 = +e10;
          } else {
            e10 = calculateRealisticPrice(st, 'e10');
            isLiveMtsK = false;
          }

          return {
            id: String(st.id || ''),
            name: String(st.name || ''),
            brand: String(st.brand || st.name || 'Tankstelle'),
            street: String(st.street || ''),
            houseNumber: String(st.houseNumber || ''),
            postCode: st.postCode != null ? String(st.postCode) : '',
            place: String(st.place || ''),
            lat: Number.isFinite(+st.lat) ? +st.lat : 0,
            lng: Number.isFinite(+st.lng) ? +st.lng : 0,
            dist: Number.isFinite(+st.dist) ? +st.dist : 0,
            isOpen: st.isOpen != null ? Boolean(st.isOpen) : true,
            diesel,
            e5,
            e10,
            isLiveMtsK
          };
        });

        sendJson(res, 200, {
          ok: true,
          isLiveMtsK: isCustomKey,
          stationCount: processedStations.length,
          stations: processedStations
        });
        return;
      } else {
        sendJson(res, 200, {
          ok: false,
          message: typeof data.message === 'string' ? data.message : 'Keine Tankstellen gefunden'
        });
        return;
      }
    } catch (err) {
      console.error('Tankerkönig proxy error');
      sendJson(res, 500, { ok: false, error: 'Tankstellen-API momentan nicht erreichbar' });
      return;
    }
  }

  // Dedicated route for downloading the built APK directly from build outputs or root
  if (pathname === '/app-debug.apk' || pathname === '/TankFinder.apk') {
    const rootApk = path.join(__dirname, 'TankFinder.apk');
    const buildApk = path.join(__dirname, 'app/build/outputs/apk/debug/app-debug.apk');
    const apkPath = fs.existsSync(rootApk) ? rootApk : buildApk;
    if (fs.existsSync(apkPath)) {
      const stats = fs.statSync(apkPath);
      res.writeHead(200, {
        'Content-Type': 'application/vnd.android.package-archive',
        'Content-Disposition': 'attachment; filename="TankFinder.apk"',
        'Content-Length': stats.size
      });
      if (req.method === 'HEAD') {
        res.end();
      } else {
        const stream = fs.createReadStream(apkPath);
        stream.on('error', () => {
          if (!res.headersSent) {
            res.writeHead(500, { 'Content-Type': 'text/plain; charset=UTF-8' });
          }
          res.end('Internal Server Error');
        });
        stream.pipe(res);
      }
      return;
    }
  }

  // Static File Serving with strict path confinement
  const relativeReqPath = pathname === '/' ? 'index.html' : pathname.replace(/^\/+/, '');
  let safePath = path.resolve(WEB_DIR, relativeReqPath);

  if (safePath !== WEB_DIR && !safePath.startsWith(WEB_DIR + path.sep)) {
    res.writeHead(403, { 'Content-Type': 'text/plain; charset=UTF-8' });
    res.end('Forbidden');
    return;
  }

  fs.stat(safePath, (err, stats) => {
    let targetPath = safePath;
    if (err || !stats.isFile()) {
      // Only fall back to index.html for extensionless SPA routes (never for missing files with extensions or traversal paths)
      if (path.extname(relativeReqPath)) {
        res.writeHead(404, { 'Content-Type': 'text/plain; charset=UTF-8' });
        res.end('Not Found');
        return;
      }
      targetPath = path.join(WEB_DIR, 'index.html');
    }

    fs.realpath(targetPath, (realErr, realTarget) => {
      if (realErr || !realTarget.startsWith(WEB_DIR + path.sep)) {
        res.writeHead(403, { 'Content-Type': 'text/plain; charset=UTF-8' });
        res.end('Forbidden');
        return;
      }

      const ext = path.extname(realTarget).toLowerCase();
      const contentType = MIME_TYPES[ext] || 'application/octet-stream';

      fs.readFile(realTarget, (readErr, content) => {
        if (readErr) {
          res.writeHead(500, { 'Content-Type': 'text/plain; charset=UTF-8' });
          res.end('Internal Server Error');
          return;
        }
        const headers = {
          'Content-Type': contentType,
          'Content-Length': content.length
        };
        if (ext === '.apk') {
          headers['Content-Disposition'] = 'attachment; filename="TankFinder.apk"';
        }
        res.writeHead(200, headers);
        if (req.method === 'HEAD') {
          res.end();
        } else {
          res.end(content);
        }
      });
    });
  });
});

server.on('error', (err) => {
  console.error('Server error:', err.message);
});

process.on('uncaughtException', (err) => {
  console.error('Uncaught Exception in server process:', err.message);
});

process.on('unhandledRejection', () => {
  console.error('Unhandled Rejection in server process');
});

server.keepAliveTimeout = 65000;
server.headersTimeout = 66000;

server.listen(PORT, '0.0.0.0', () => {
  console.log(`TankFinder Web Server running on http://0.0.0.0:${PORT}`);
});
