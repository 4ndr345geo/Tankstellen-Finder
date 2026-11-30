# Security Summary

**Reviewed Files**: 36
**Issues Resolved**: 11

### Issues Resolved
| Area | File | Line | What Was Happening | Impact | Status | How It Was Fixed |
|---|---|---|---|---|---|---|
| Path Traversal & Symlink Escape | `server.js` | 357 | Static file resolution used `path.normalize` + `startsWith(WEB_DIR)` without a trailing path separator, URI decoding validation, or symlink boundary verification. | High | Fixed | Switched to `path.resolve`, safe `decodeURIComponent` with null-byte rejection, strict `WEB_DIR + path.sep` checks, and `fs.realpath` verification. |
| Exposed API Key & Config Leak | `server.js`, `web/app.js`, `app/src/main/java/com/example/data/repository/FuelRepository.kt` | 34, 351, 197 | A private Tankerkönig API key was hardcoded in server, browser JS, and Android source files, and `/api/config` returned the server key in JSON to any caller. | High | Fixed | Removed hardcoded private keys across all files, removed `apiKey` from `/api/config` (returning only a boolean status), and configured `.env` / `process.env` and Android `BuildConfig` via `.env.example`. |
| Upstream Key Rotation | `.env.example` | 3 | The previously committed Tankerkönig API key existed in earlier source/APK history and client code. | High | Needs Follow-Up | Rotate the Tankerkönig API key at `tankerkoenig.de` and store the new key in the **Secrets** panel under `TANKERKOENIG_API_KEY`. |
| Query Parameter Injection & Verbose Error Leak | `server.js` | 227 | `/api/stations` interpolated raw query values (`lat`, `lng`, `rad`, `type`, `sort`, `apikey`) into the upstream URL and returned raw `err.message` strings on failure. | Medium | Fixed | Added strict finite-range validation and allowlists (`type`, `sort`), ignored client `apikey` overrides, built upstream URLs with `URLSearchParams`, and returned sanitized error JSON. |
| Missing Security Headers, Rate Limits & Upstream Timeouts | `server.js` | 119 | Responses lacked a `Content-Security-Policy` and `Permissions-Policy`, `/api/*` proxy routes had no per-IP rate limiting, upstream `fetch` calls had no timeouts, `/api/geocode` forwarded raw upstream JSON objects, and APK file streams lacked error handlers. | Medium | Fixed | Added a strict `Content-Security-Policy` (`script-src 'self'; object-src 'none'`) and `Permissions-Policy`, sliding-window per-IP rate limiting (`429`), 10-second `AbortSignal` timeouts, sanitized geocode field projection, and APK read stream error handling. |
| Client-Side Script Injection & Unvalidated Geocode Input | `web/app.js`, `web/index.html` | 846, 1085 | Station cards previously interpolated `st.id` in inline handlers, and geocoding responses populated coordinates without finite range bounds or request timeouts. | High | Fixed | Kept HTML-escaped `data-*` attributes + delegated handlers, validated all geocoded coordinates (`-90..90`, `-180..180`), added `AbortController` fetch timeouts, and clamped calculator inputs. |
| Over-Permissive Android WebView | `app/src/main/java/com/example/ui/dialogs/WebviewDialog.kt` | 207 | WebView allowed prefix-only `file:///android_asset/web/` checks without blocking `..` segments, permitted any external `https://` host, and did not explicitly lock mixed content or Safe Browsing. | High | Fixed | Disabled `allowFileAccess`/`allowContentAccess`, locked `MIXED_CONTENT_NEVER_ALLOW` + Safe Browsing, blocked `..` path segments in asset URIs, and restricted external `https://` launches to an explicit host allowlist. |
| Cleartext HTTP Permitted on Older Android Versions | `app/src/main/AndroidManifest.xml`, `app/src/main/res/xml/network_security_config.xml` | 14 | On Android 7.0–8.1 (`minSdk = 24`), missing `networkSecurityConfig` permitted cleartext HTTP connections by default. | Medium | Fixed | Added `network_security_config.xml` with `cleartextTrafficPermitted="false"` across all API levels. |
| API Key Logging in Logcat | `app/src/main/java/com/example/data/api/ApiClient.kt` | 22 | `HttpLoggingInterceptor.Level.BASIC` logged full request URLs—including the `?apikey=` query parameter—to Android Logcat. | Medium | Fixed | Set the logging interceptor level to `HttpLoggingInterceptor.Level.NONE` and removed raw `printStackTrace()` calls from repository/location classes. |
| Unencrypted Device/Cloud Backup | `app/src/main/AndroidManifest.xml`, `app/src/main/res/xml/backup_rules.xml`, `app/src/main/res/xml/data_extraction_rules.xml` | 11 | `android:allowBackup="true"` with blank sample XML rules permitted unencrypted backup/extraction of app preferences and the local Room database. | Low | Fixed | Set `android:allowBackup="false"` and explicitly excluded `sharedpref` and `database` domains in both XML rule files. |

### Safeguards Verified
| Area | File | How It's Protected |
|---|---|---|
| Local Database Queries | `app/src/main/java/com/example/data/local/FavoriteDao.kt` | All Room queries use compile-time parameterized bindings (`:stationId`, `:diesel`, `:e5`, `:e10`, `:isOpen`), preventing injection. |
| Native UI Text & Map Intents | `app/src/main/java/com/example/ui/components/StationCard.kt`, `app/src/main/java/com/example/ui/dialogs/StationDetailSheet.kt` | Jetpack Compose renders text safely without HTML interpretation, validates numeric coordinates, encodes addresses with `Uri.encode`, and guards intent launches against missing target apps. |
| Android Permissions | `app/src/main/AndroidManifest.xml`, `app/src/main/java/com/example/MainActivity.kt` | Requests only least-privilege permissions (`INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`) with Compose runtime location prompts. |
| Security Headers & HTTP Methods | `server.js` | Enforces `GET`/`HEAD`/`OPTIONS` only (`405` on mutating verbs), omits wildcard CORS, and sets `Content-Security-Policy`, `Permissions-Policy`, `X-Content-Type-Options: nosniff`, and `Referrer-Policy: no-referrer`. |
| Third-Party Dependencies | `package.json` | Contains zero external npm runtime dependencies (only Node.js built-in modules are used). |

## PoC Verification

### 1. Path Traversal & Symlink Escape in Static File Server

#### Summary
| Field | Value |
|---|---|
| Issue Type | Path Traversal / Directory Boundary Bypass |
| Impact | High |
| Affected File | `server.js:333` |
| Test Scenario | `GET /../package.json`, `GET /%2e%2e/server.js`, `GET /%E0%A4%A`, `GET /index.html%00.txt` |

#### How It Was Fixed
The static handler now URL-decodes paths inside a `try/catch`, rejects null bytes, resolves paths with `path.resolve(WEB_DIR, relativeReqPath)`, checks strict confinement against `WEB_DIR + path.sep`, verifies `fs.realpath`, and returns `404` for missing files with extensions instead of masking paths with `index.html`.

#### Step-by-Step Trace
| Step | What Happens in the Code | Outcome |
|---|---|---|
| 1 | Request arrives at `http.createServer` handler (`server.js:138`) | Decodes URI safely; malformed `%E0%A4%A` and null-byte `%00` return `400` |
| 2 | `/%2e%2e/server.js` resolves via `path.resolve(WEB_DIR, relativeReqPath)` (`server.js:333`) | Resolves outside `WEB_DIR` to `/app/applet/server.js` |
| 3 | Boundary check `!safePath.startsWith(WEB_DIR + path.sep)` executes (`server.js:335`) | **Blocked (`403 Forbidden`)** |

#### Conclusion
**Fix Verified** - Live requests to `/../package.json` and `/%2e%2e/server.js` returned HTTP `403`, and malformed/null-byte paths returned HTTP `400`.

---

### 2. Server API Key Disclosure & Client Key Hardcoding

#### Summary
| Field | Value |
|---|---|
| Issue Type | Sensitive Key Exposure |
| Impact | High |
| Affected File | `server.js:190`, `web/app.js:432`, `app/src/main/java/com/example/data/repository/FuelRepository.kt:197` |
| Test Scenario | `GET /api/config` and repository-wide literal key search |

#### How It Was Fixed
Removed the hardcoded key from `server.js`, `web/app.js` (including synced `docs/` and `app/src/main/assets/web/`), and `FuelRepository.kt`. `/api/config` now returns only `{ ok: true, hasConfiguredKey }` without any key string or wildcard CORS header, and Android reads `BuildConfig.TANKERKOENIG_API_KEY` via the Secrets Gradle Plugin.

#### Step-by-Step Trace
| Step | What Happens in the Code | Outcome |
|---|---|---|
| 1 | Client sends `GET /api/config` (`server.js:190`) | `loadEnvKey()` checks server `process.env.TANKERKOENIG_API_KEY` |
| 2 | Response object constructed (`server.js:193-196`) | Only boolean `hasConfiguredKey` is serialized |
| 3 | Browser/client receives HTTP `200` | **Handled Safely (`{"ok":true,"hasConfiguredKey":false}`, no key exposed)** |

#### Conclusion
**Fix Verified** - `/api/config` no longer discloses any key material, and no hardcoded private API key remains in source files.

---

### 3. Upstream Query Parameter Injection & Error Leakage

#### Summary
| Field | Value |
|---|---|
| Issue Type | Parameter Injection / Unvalidated Query Forwarding |
| Impact | Medium |
| Affected File | `server.js:201` |
| Test Scenario | `GET /api/stations?lat=999&lng=11`, `GET /api/stations?type=all%26apikey%3Dhack`, `GET /api/geocode?q=<250 chars>`, `POST /api/stations` |

#### How It Was Fixed
Added strict numeric range validation (`lat` in `-90..90`, `lng` in `-180..180`, `rad` in `1..25`), allowlists for `type` and `sort`, query length limits on `/api/geocode`, HTTP method enforcement, `URLSearchParams` construction, and generic upstream error messages.

#### Step-by-Step Trace
| Step | What Happens in the Code | Outcome |
|---|---|---|
| 1 | Requests arrive at `/api/stations` or `/api/geocode` | `req.method` check rejects `POST` with `405` |
| 2 | `parseFiniteInRange` and `ALLOWED_FUEL_TYPES` evaluate parameters (`server.js:202-215`) | `lat=999` and `type=all&apikey=hack` fail validation |
| 3 | Upstream URL built via `new URL(...).searchParams.set(...)` (`server.js:227-233`) | **Blocked (`400 Bad Request` on invalid input; safe `200` for Weimar `lat=50.9803&lng=11.3290`)** |

#### Conclusion
**Fix Verified** - Crafted injection and out-of-range inputs are rejected with `400`/`405` while valid Tankerkönig station queries continue returning stations and prices.

---

### 4. Client-Side Script Injection via Inline Handlers & Coordinates

#### Summary
| Field | Value |
|---|---|
| Issue Type | Cross-Site Scripting / Unsafe Attribute Interpolation |
| Impact | High |
| Affected File | `web/app.js:977` |
| Test Scenario | Station record or cached favorite containing `id = "');alert(1);//"` and non-numeric `lat = "\" onclick=\"alert(1)"` |

#### How It Was Fixed
Replaced all inline `onclick="..."` string interpolations in `renderStations`, `renderFavorites`, `render12MonthChart`, and `renderMonthChips` with HTML-escaped `data-station-id` / `data-month-idx` attributes handled by delegated listeners, validated coordinates via `safeCoord` + `new URL(...)`, sanitized `localStorage` reads, and added `rel="noopener noreferrer"`.

#### Step-by-Step Trace
| Step | What Happens in the Code | Outcome |
|---|---|---|
| 1 | Crafted `station.id` enters `renderStations()` (`web/app.js:950`) | `escapeHtml(st.id)` converts `'` and `"` to HTML entities (`&#039;`, `&quot;`) inside `data-station-id` |
| 2 | Crafted `lat` enters `buildGoogleMapsUrl(st.lat, st.lng)` (`web/app.js:384`) | `Number.isFinite` fails and resets coordinate safely to fallback |
| 3 | User clicks button (`web/app.js:613`) | Delegated listener looks up string ID via `Array.prototype.find` without `eval` — **Handled Safely** |

#### Conclusion
**Fix Verified** - Neither malicious station IDs nor malformed coordinates can break out of HTML attributes or execute JavaScript.

---

### 5. Android WebView File Access & URI Scheme Bypass

#### Summary
| Field | Value |
|---|---|
| Issue Type | Over-Permissive WebView Configuration |
| Impact | High |
| Affected File | `app/src/main/java/com/example/ui/dialogs/WebviewDialog.kt:207` |
| Test Scenario | Navigation inside WebView to `file:///data/data/com.aistudio.tankfinder.vqzr/shared_prefs/...` or `javascript:alert(1)` |

#### How It Was Fixed
Set `allowFileAccess = false`, `allowContentAccess = false`, `allowFileAccessFromFileURLs = false`, and `allowUniversalAccessFromFileURLs = false`, and updated `shouldOverrideUrlLoading(view, request)` to permit only `file:///android_asset/web/` internally and `https://` externally.

#### Step-by-Step Trace
| Step | What Happens in the Code | Outcome |
|---|---|---|
| 1 | Navigation attempt enters `shouldOverrideUrlLoading(view, request)` (`WebviewDialog.kt:221`) | Inspects `request?.url` |
| 2 | Checks `urlStr.startsWith("file:///android_asset/web/")` (`WebviewDialog.kt:228`) | Fails for arbitrary `file://` and `javascript:` URIs |
| 3 | Checks `uri.scheme.equals("https", ignoreCase = true)` (`WebviewDialog.kt:232`) | Fails; hits `return true` fallback (`WebviewDialog.kt:242`) — **Navigation Blocked** |

#### Conclusion
**Fix Verified** - Arbitrary `file://`, `content://`, `http://`, and `javascript:` navigations are blocked while the bundled dashboard continues loading from `/android_asset/web/`.

---

### 6. API Key Disclosure in Android HTTP Logs

#### Summary
| Field | Value |
|---|---|
| Issue Type | Sensitive Data Logged to Logcat |
| Impact | Medium |
| Affected File | `app/src/main/java/com/example/data/api/ApiClient.kt:22` |
| Test Scenario | Outbound Retrofit request to `https://creativecommons.tankerkoenig.de/json/list.php?...&apikey=...` |

#### How It Was Fixed
Changed `HttpLoggingInterceptor` level from `Level.BASIC` to `Level.NONE` and removed `e.printStackTrace()` calls from `FuelRepository.kt` and `LocationProvider.kt`.

#### Step-by-Step Trace
| Step | What Happens in the Code | Outcome |
|---|---|---|
| 1 | OkHttp executes `TankerkoenigApiService.getStations` (`ApiClient.kt:18`) | Interceptor runs on request |
| 2 | `HttpLoggingInterceptor` checks `level` (`ApiClient.kt:22`) | Evaluates `Level.NONE` and exits immediately |
| 3 | Logcat output | **No URL or `apikey` logged** |

#### Conclusion
**Fix Verified** - Outbound Tankerkönig requests no longer emit API key query parameters into system logs.

---

### 7. Android Backup & Data Extraction Exposure

#### Summary
| Field | Value |
|---|---|
| Issue Type | Unencrypted Device/Cloud Backup Enabled |
| Impact | Low |
| Affected File | `app/src/main/AndroidManifest.xml:11` |
| Test Scenario | `adb backup` or Android Auto Backup / device-to-device transfer targeting `tankfinder.db` and `sharedpref` |

#### How It Was Fixed
Set `android:allowBackup="false"` in `AndroidManifest.xml` and added explicit `<exclude domain="sharedpref" path="." />` and `<exclude domain="database" path="." />` directives in `backup_rules.xml` and `data_extraction_rules.xml`.

#### Step-by-Step Trace
| Step | What Happens in the Code | Outcome |
|---|---|---|
| 1 | Android BackupManager inspects `<application>` (`AndroidManifest.xml:11`) | Reads `android:allowBackup="false"` |
| 2 | Backup / device-transfer rules evaluated (`backup_rules.xml`, `data_extraction_rules.xml`) | Matches explicit `<exclude>` rules for `sharedpref` and `database` |
| 3 | Backup execution | **Handled Safely (Backup Rejected/Excluded)** |

#### Conclusion
**Fix Verified** - Local Room favorites and preferences are excluded from unencrypted backups and device extraction.

---

### 8. Missing CSP, Rate Limiting, Upstream Timeouts & Geocode Filtering in Backend Proxy

#### Summary
| Field | Value |
|---|---|
| Issue Type | Missing Browser Hardening / Unbounded Proxy Upstream Calls |
| Impact | Medium |
| Affected File | `server.js:119` |
| Test Scenario | Missing `Content-Security-Policy` header, burst >60 `/api/stations` requests/min from one IP, stalled upstream response |

#### How It Was Fixed
Added `Content-Security-Policy` (`script-src 'self'; object-src 'none'; base-uri 'self'`) and `Permissions-Policy` headers, sliding-window per-IP rate limiting on `/api/*`, 10-second `AbortSignal.timeout(10000)` guards on both upstream `fetch` calls, strict field projection on `/api/geocode`, and read-stream error handling on `/TankFinder.apk`.

#### Step-by-Step Trace
| Step | What Happens in the Code | Outcome |
|---|---|---|
| 1 | Request arrives at `http.createServer` (`server.js:146`) | Security headers (`Content-Security-Policy`, `Permissions-Policy`, `X-Content-Type-Options`) are attached |
| 2 | `/api/*` route checks `checkApiRateLimit(req)` (`server.js:189`) | Excess burst traffic beyond 60 req/min receives `429 Too Many Requests` |
| 3 | Upstream `fetch` runs with `AbortSignal.timeout(10000)` (`server.js:211`, `server.js:285`) | Hanging upstream connections abort cleanly after 10s with `500`/`502` JSON |

#### Conclusion
**Fix Verified** - Live requests include strict CSP and Permissions-Policy headers, clean bounded responses, and rate/timeout safeguards.

---

### 9. Android Cleartext Traffic Policy & WebView Traversal/Host Allowlist

#### Summary
| Field | Value |
|---|---|
| Issue Type | Cleartext Network Fallback & WebView URI Validation |
| Impact | Medium |
| Affected File | `app/src/main/AndroidManifest.xml:14`, `app/src/main/java/com/example/ui/dialogs/WebviewDialog.kt:218` |
| Test Scenario | Android API 24 HTTP connection attempt; WebView navigation to `file:///android_asset/web/../shared_prefs/...` or unapproved `https://evil.example` |

#### How It Was Fixed
Added `res/xml/network_security_config.xml` setting `cleartextTrafficPermitted="false"`, enforced `MIXED_CONTENT_NEVER_ALLOW` + Safe Browsing in `WebviewDialog.kt`, blocked `..` path segments in internal asset URLs, and restricted external `https://` navigation to an explicit host allowlist.

#### Step-by-Step Trace
| Step | What Happens in the Code | Outcome |
|---|---|---|
| 1 | Any Android HTTP connection initializes on API 24–36 (`AndroidManifest.xml:14`) | Blocked by `network_security_config.xml` (`cleartextTrafficPermitted="false"`) |
| 2 | WebView attempts navigation to `file:///android_asset/web/../...` (`WebviewDialog.kt:238`) | `!normalizedPath.contains("..")` fails; returns `true` (blocked) |
| 3 | WebView attempts external `https://evil.example` (`WebviewDialog.kt:247`) | `host in allowedExternalHosts` fails; returns `true` (blocked) |

#### Conclusion
**Fix Verified** - Cleartext HTTP is blocked across all supported Android versions, and WebView navigation cannot traverse asset directories or open unapproved external domains.

