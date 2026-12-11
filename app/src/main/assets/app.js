(function () {
  'use strict';
  const paths = {
    code: '<path d="m8 6-6 6 6 6m8-12 6 6-6 6m-3-15-2 18"/>',
    grid: '<rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/>',
    spark: '<path d="m12 3 2.3 6.7L21 12l-6.7 2.3L12 21l-2.3-6.7L3 12l6.7-2.3L12 3Z"/><path d="m20 2 .7 2.3L23 5l-2.3.7L20 8l-.7-2.3L17 5l2.3-.7L20 2Z"/>',
    book: '<path d="M12 5c-3-2-6-2-9-1v15c3-1 6-1 9 1m0-15c3-2 6-2 9-1v15c-3-1-6-1-9 1V5Z"/><path d="M6 8h3m6 0h3M6 12h3m6 0h3"/>',
    settings: '<path d="m9 3-.8 2.3-2 .8L4 5.4 2 9l1.8 1.6v2.8L2 15l2 3.6 2.2-.7 2 .8L9 21h4l.8-2.3 2-.8 2.2.7 2-3.6-1.8-1.6v-2.8L20 9l-2-3.6-2.2.7-2-.8L13 3H9Z"/><circle cx="11" cy="12" r="3"/>',
    plus: '<path d="M12 5v14M5 12h14"/>',
    search: '<circle cx="10.5" cy="10.5" r="6.5"/><path d="m16 16 4.5 4.5"/>',
    arrow: '<path d="M4 12h16m-6-6 6 6-6 6"/>',
    back: '<path d="m14 5-7 7 7 7"/>',
    down: '<path d="m6 9 6 6 6-6"/>',
    more: '<circle cx="5" cy="12" r="1"/><circle cx="12" cy="12" r="1"/><circle cx="19" cy="12" r="1"/>',
    play: '<path d="m8 4 12 8-12 8V4Z"/>',
    stop: '<rect x="5" y="5" width="14" height="14" rx="1"/>',
    globe: '<circle cx="12" cy="12" r="9"/><path d="M3 12h18M12 3c5 5 5 13 0 18-5-5-5-13 0-18Z"/>',
    device: '<rect x="6" y="2" width="12" height="20" rx="3"/><path d="M10 5h4m-3 14h2"/>',
    folder: '<path d="M3 7V5a2 2 0 0 1 2-2h5l2 3h7a2 2 0 0 1 2 2v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7Z"/>',
    cloud: '<path d="M6 18a5 5 0 1 1 1-10 6 6 0 0 1 11 2 4 4 0 0 1 0 8H6Z"/>',
    note: '<path d="M14 3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-9M15 3l6 6M7 8h3m-3 5h9m-9 4h6"/>',
    clipboard: '<rect x="5" y="5" width="14" height="16" rx="2"/><rect x="8" y="2" width="8" height="5" rx="1"/><path d="M9 12h6m-6 4h4"/>',
    terminal: '<rect x="2" y="4" width="20" height="16" rx="3"/><path d="m6 8 4 4-4 4m7 0h5"/>',
    sun: '<circle cx="12" cy="12" r="4"/><path d="M12 2v2m0 16v2M2 12h2m16 0h2M5 5l1.4 1.4m11.2 11.2L19 19M5 19l1.4-1.4M17.6 6.4 19 5"/>',
    moon: '<path d="M20 14a8.5 8.5 0 1 1-10-10 7 7 0 0 0 10 10Z"/>',
    bell: '<path d="M5 16c2-2 1-5 2-8a5 5 0 0 1 10 0c1 3 0 6 2 8H5Zm5 4h4"/>',
    heart: '<path d="M12 20 3 11a5 5 0 0 1 9-6 5 5 0 0 1 9 6l-9 9Z"/>',
    bolt: '<path d="m14 2-10 12h7l-1 8 10-12h-7l1-8Z"/>',
    calendar: '<rect x="3" y="5" width="18" height="16" rx="2"/><path d="M7 2v6m10-6v6M3 11h18m-14 4h2m4 0h2m-8 3h2"/>',
    layers: '<path d="m12 3 10 6-10 6L2 9l10-6Zm-10 12 10 6 10-6M2 12l10 6 10-6"/>',
    download: '<path d="M12 3v12m-5-5 5 5 5-5M4 16v5h16v-5"/>',
    upload: '<path d="M12 16V4m-5 5 5-5 5 5M4 16v5h16v-5"/>',
    copy: '<rect x="8" y="8" width="13" height="13" rx="2"/><path d="M16 8V5a2 2 0 0 0-2-2H5a2 2 0 0 0-2 2v9a2 2 0 0 0 2 2h3"/>',
    trash: '<path d="M3 6h18M9 6V3h6v3M5 6l1 15h12l1-15M10 10v7m4-7v7"/>',
    edit: '<path d="m16 3 5 5-12 12-6 1 1-6L16 3Zm-2 2 5 5"/>',
    close: '<path d="m6 6 12 12M6 18 18 6"/>',
    check: '<path d="m4 12 5 5L20 6"/>',
    info: '<circle cx="12" cy="12" r="9"/><path d="M12 11v6m0-10v.2"/>',
    font: '<path d="m4 20 7-16h2l7 16M7 14h10"/>',
    external: '<path d="M14 3h7v7m0-7L11 13M10 3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-5"/>',
    widget: '<rect x="3" y="3" width="18" height="18" rx="5"/><path d="M7 8h10m-10 4h5m-5 4h3"/>',
    lock: '<rect x="4" y="10" width="16" height="11" rx="2"/><path d="M8 10V6a4 4 0 0 1 8 0v4m-4 5v2"/>',
    clock: '<circle cx="12" cy="12" r="9"/><path d="M12 6v6l4 2"/>',
    sync: '<path d="M20 8a8 8 0 0 0-14-3L3 8m0-5v5h5M4 16a8 8 0 0 0 14 3l3-3m0 5v-5h-5"/>'
  };
  Object.assign(paths, {"html": "<rect x=\"3\" y=\"3\" width=\"18\" height=\"18\" rx=\"3\"/><path d=\"m9 8-4 4 4 4m6-8 4 4-4 4m-2-9-2 10\"/>", "image": "<rect x=\"3\" y=\"3\" width=\"18\" height=\"18\" rx=\"3\"/><circle cx=\"8\" cy=\"8\" r=\"2\"/><path d=\"m3 17 6-6 5 5 3-3 4 4\"/>", "video": "<rect x=\"2\" y=\"5\" width=\"14\" height=\"14\" rx=\"3\"/><path d=\"m16 9 6-3v12l-6-3\"/>", "gif": "<rect x=\"2\" y=\"4\" width=\"20\" height=\"16\" rx=\"3\"/><path d=\"M8 9H5v6h3v-3H6m5-3v6m3 0V9h5m-5 3h4\"/>", "music": "<path d=\"M9 18V5l11-2v13M9 10l11-2\"/><ellipse cx=\"6\" cy=\"18\" rx=\"3\" ry=\"2\"/><ellipse cx=\"17\" cy=\"16\" rx=\"3\" ry=\"2\"/>", "motion": "<path d=\"M2 6h7m-5 6h6m-8 6h7\"/><path d=\"m12 4 10 8-10 8Z\"/>", "palette": "<path d=\"M12 3a9 9 0 1 0 0 18h1a2 2 0 0 0 1-4c-1-1 0-2 1-2h3a3 3 0 0 0 3-3 9 9 0 0 0-9-9Z\"/><circle cx=\"7\" cy=\"10\" r=\".8\"/><circle cx=\"11\" cy=\"7\" r=\".8\"/><circle cx=\"16\" cy=\"8\" r=\".8\"/>", "svg": "<path d=\"M5 18 12 5l7 13Z\"/><rect x=\"3\" y=\"16\" width=\"4\" height=\"4\" rx=\"1\"/><rect x=\"10\" y=\"3\" width=\"4\" height=\"4\" rx=\"1\"/><rect x=\"17\" y=\"16\" width=\"4\" height=\"4\" rx=\"1\"/>", "chart": "<path d=\"M3 3v18h18M7 16l4-6 4 3 5-8\"/>", "database": "<ellipse cx=\"12\" cy=\"5\" rx=\"8\" ry=\"3\"/><path d=\"M4 5v14c0 4 16 4 16 0V5M4 12c0 4 16 4 16 0\"/>", "game": "<path d=\"M7 7h10c4 0 5 5 5 9 0 3-3 4-5 1l-2-2H9l-2 2c-2 3-5 2-5-1 0-4 1-9 5-9Z M6 9v6m-3-3h6m8-2v.1m3 3v.1\"/>", "camera": "<path d=\"M3 7h5l2-3h4l2 3h5v13H3Z\"/><circle cx=\"12\" cy=\"13\" r=\"4\"/>", "file": "<path d=\"M5 3h9l5 5v13H5Z M14 3v6h5M8 13h8m-8 4h6\"/>", "link": "<path d=\"m10 13 4-4m-6 7-2 2a4 4 0 0 1-6-6l5-5a4 4 0 0 1 6 0m2 10a4 4 0 0 0 6 0l4-4a4 4 0 0 0-6-6l-2 2\" transform=\"translate(1 0) scale(.9)\"/>"});
  Object.assign(paths, {"code": "<path d=\"m8 6-6 6 6 6m8-12 6 6-6 6m-2-15-4 18\"/>", "folder": "<path d=\"M3 7a2 2 0 0 1 2-2h5l2 2h7a2 2 0 0 1 2 2v10H3Z\"/><path d=\"M3 10h18\"/>", "widget": "<rect x=\"3\" y=\"3\" width=\"8\" height=\"8\" rx=\"2.5\"/><rect x=\"13\" y=\"3\" width=\"8\" height=\"5\" rx=\"2\"/><rect x=\"13\" y=\"10\" width=\"8\" height=\"11\" rx=\"2.5\"/><rect x=\"3\" y=\"13\" width=\"8\" height=\"8\" rx=\"2.5\"/>", "settings": "<path d=\"M4 6h16M4 12h16M4 18h16\"/><circle cx=\"8\" cy=\"6\" r=\"2.4\" fill=\"var(--icon-surface,var(--surface-2))\"/><circle cx=\"16\" cy=\"12\" r=\"2.4\" fill=\"var(--icon-surface,var(--surface-2))\"/><circle cx=\"10\" cy=\"18\" r=\"2.4\" fill=\"var(--icon-surface,var(--surface-2))\"/>", "book": "<path d=\"M12 5c-3-2-6-2-9-1v15c3-1 6-1 9 1 3-2 6-2 9-1V4c-3-1-6-1-9 1Zm0 0v15\"/><path d=\"M6 9h3m6 0h3M6 13h3m6 0h3\"/>", "spark": "<path d=\"M10 3 12.5 9.5 19 12l-6.5 2.5L10 21l-2.5-6.5L1 12l6.5-2.5L10 3Zm9-1 1.2 3.8L24 7l-3.8 1.2L19 12l-1.2-3.8L14 7l3.8-1.2Z\"/>", "play": "<path d=\"M7 4.5a1 1 0 0 1 1.5-.8l12 7.5a1 1 0 0 1 0 1.6l-12 7.5a1 1 0 0 1-1.5-.8Z\"/>", "more": "<circle cx=\"5\" cy=\"12\" r=\"1.25\" fill=\"currentColor\"/><circle cx=\"12\" cy=\"12\" r=\"1.25\" fill=\"currentColor\"/><circle cx=\"19\" cy=\"12\" r=\"1.25\" fill=\"currentColor\"/>", "back": "<path d=\"M20 12H4m7-7-7 7 7 7\"/>", "filter": "<path d=\"M3 6h18M6 12h12m-8 6h4\"/>", "home": "<path d=\"m3 10 9-7 9 7v10h-7v-6h-4v6H3Z\"/>", "brush": "<path d=\"m14 14 7-9-2-2-9 7 4 4Zm-3-2c-5-1-3 6-9 7 5 4 11 1 11-4\"/>", "rocket": "<path d=\"M8 15c-3 0-5 2-5 6 4 0 6-2 6-5m0-7 4-4c3-3 8-3 8-3s0 5-3 8l-4 4-5-5ZM8 9H4l-2 5 5 1m8 0v4l-5 3-1-5\"/><circle cx=\"16\" cy=\"8\" r=\"2\"/>", "wave": "<path d=\"M2 12c3 0 3-7 6-7s3 14 6 14 3-7 8-7\"/>", "cpu": "<rect x=\"5\" y=\"5\" width=\"14\" height=\"14\" rx=\"3\"/><rect x=\"9\" y=\"9\" width=\"6\" height=\"6\" rx=\"1\"/><path d=\"M9 2v3m6-3v3M9 19v3m6-3v3M2 9h3m-3 6h3m14-6h3m-3 6h3\"/>", "network": "<circle cx=\"12\" cy=\"4\" r=\"2\"/><circle cx=\"4\" cy=\"19\" r=\"2\"/><circle cx=\"20\" cy=\"19\" r=\"2\"/><path d=\"M11 6 5 17m8-11 6 11M6 19h12\"/>", "shield": "<path d=\"m12 2 9 4v6c0 5-5 9-9 10-4-1-9-5-9-10V6Z\"/><path d=\"m8 12 3 3 5-6\"/>", "pin": "<path d=\"m7 3 10 0-2 6 4 5H5l4-5-2-6Zm5 11v8\"/>", "eye": "<path d=\"M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12Z\"/><circle cx=\"12\" cy=\"12\" r=\"3\"/>", "keyboard": "<rect x=\"2\" y=\"5\" width=\"20\" height=\"14\" rx=\"3\"/><path d=\"M6 9h1m4 0h1m4 0h1M6 13h1m4 0h1m4 0h1M8 16h8\"/>", "heartpulse": "<path d=\"M3 12C-1 4 8 0 12 7c4-7 13-3 9 5l-9 9Z\"/><path d=\"M4 12h4l2-4 3 8 2-4h5\"/>", "box": "<path d=\"m12 3 9 5v9l-9 5-9-5V8Zm-9 5 9 5 9-5m-9 5v9M7 5.5l10 5\"/>", "lightning": "<path d=\"M13 2 3 14h8l-1 8 11-13h-8Z\"/>", "planet": "<circle cx=\"12\" cy=\"12\" r=\"7\"/><ellipse cx=\"12\" cy=\"12\" rx=\"12\" ry=\"4\" transform=\"rotate(-35 12 12)\"/>", "flower": "<path d=\"M12 8c-6-11-12 0-5 4-7 4-1 15 5 4 6 11 12 0 5-4 7-4 1-15-5-4Z\"/><circle cx=\"12\" cy=\"12\" r=\"2\"/>", "language": "<path d=\"M3 5h11M8 2v3M5 7c1 5 5 8 9 9M12 6c-1 6-5 9-10 12m13-5 4 9m-7 0 5-11 5 11\"/>", "sort": "<path d=\"M4 6h12M4 12h9M4 18h6m9-14v16m-3-3 3 3 3-3\"/>", "grid": "<rect x=\"3\" y=\"3\" width=\"8\" height=\"8\" rx=\"2.5\"/><rect x=\"13\" y=\"3\" width=\"8\" height=\"8\" rx=\"2.5\"/><rect x=\"3\" y=\"13\" width=\"8\" height=\"8\" rx=\"2.5\"/><rect x=\"13\" y=\"13\" width=\"8\" height=\"8\" rx=\"2.5\"/>"});
  const colors = ['#6370ee', '#46a6bd', '#ed9461', '#af80d7', '#71ac87', '#df7e99', '#668bc6', '#ad9b60'];
  const scriptIcons = ['code', 'globe', 'device', 'folder', 'cloud', 'note', 'clipboard', 'terminal', 'sun', 'bell', 'heart', 'bolt', 'calendar', 'layers', 'widget', 'lock', 'spark', 'book', 'moon', 'settings', 'grid', ...["html", "image", "video", "gif", "music", "motion", "palette", "svg", "chart", "database", "game", "camera", "file", "link"]];
  scriptIcons.push('home','brush','rocket','wave','cpu','network','shield','pin','eye','keyboard','heartpulse','box','lightning','planet','flower','language');
  const state = { filter: 'all', settingsFilter: 'all', tab: 'scripts', scripts: [], examples: [], docs: [], settings: { theme: 'auto', fontSize: 13, accent: '#6750a4', monet: true, lineNumbers: true, language: 'ru', motion: true, welcome5: false }, device: {}, query: '', sort: 'updated', currentId: null, runId: null, runState: 'idle', logs: [], widget: null, preview: null, outputTab: 'console', outputOpen: false, saveTimer: null, toastTimer: null };
  const L = (ru, en) => state.settings.language === 'en' ? en : ru;
  const main = document.getElementById('main');
  const nav = document.getElementById('bottom-nav');
  const modalRoot = document.getElementById('modal-root');
  const themeMotion = window.matchMedia('(prefers-reduced-motion: reduce)');
  const themeMedia = window.matchMedia('(prefers-color-scheme: dark)');
  const icon = (name, extra) => '<svg class="icon ' + (extra || '') + '" viewBox="0 0 24 24" aria-hidden="true">' + (paths[name] || paths.code) + '</svg>';
  const escape = value => String(value == null ? '' : value).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  const validColor = value => /^#[0-9a-f]{3,8}$/i.test(value || '') ? value : colors[0];
  const getScript = id => state.scripts.find(item => item.id === id);
  const native = () => Boolean(window.Host && Host.isNative);
  const uniqueId = () => 's-' + Date.now().toString(36) + '-' + Math.random().toString(36).slice(2, 8);
  const HTML_PREFIX = '// Scriptable HTML Studio v1\nconst html = ';
  const HTML_SUFFIX = ';\nconst view = new WebView();\nview.mediaAutoplay = true;\nawait view.loadHTML(html);\ntry { await view.present(); } finally { await view.close(); }\n';
  function htmlCode(html) { return HTML_PREFIX + JSON.stringify(html) + HTML_SUFFIX; }
  function htmlSource(code) { if (!code.startsWith(HTML_PREFIX) || !code.endsWith(HTML_SUFFIX)) return null; try { const value=JSON.parse(code.slice(HTML_PREFIX.length,-HTML_SUFFIX.length)); return typeof value==='string'?value:null; } catch (_) { return null; } }
  const isHTML = script => !!script && htmlSource(script.code)!==null;
  const HTML_START = `<!doctype html>
<html lang="ru">
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<style>
  :root { color-scheme: light dark; }
  body { font: 16px system-ui; padding: 16px; }
  main { padding: 20px; border-radius: 28px; background: color-mix(in srgb, CanvasText 8%, Canvas); animation: enter .35s cubic-bezier(.2,0,0,1); }
  button { border: 0; border-radius: 24px; padding: 12px 20px; background: #6750a4; color: white; }
  @keyframes enter { from { opacity: 0; transform: translateY(12px) scale(.96); } }
  @media(prefers-reduced-motion: reduce) { main { animation: none; } }
</style>
<main><h1>HTML Studio</h1><p id="status">Готово</p><button onclick="document.querySelector('#status').textContent='Привет!'">Нажми</button></main>
</html>`;
  function cleanScript(data) {
    if (!data || typeof data.code !== 'string') throw new Error(L('Не найден корректный JavaScript-скрипт',"Invalid JavaScript script"));
    return { id: String(data.id || uniqueId()), name: String(data.name || L('Без названия',"Untitled")).slice(0, 100), code: data.code, color: validColor(data.color), icon: paths[data.icon] ? data.icon : 'code', updatedAt: Number(data.updatedAt) || Date.now() };
  }
  function hostSync(action, payload) {
    if (!window.Host || typeof Host.sync !== 'function') throw new Error(L('Соединение с приложением не готово',"App connection is not ready"));
    return Host.sync(action, payload || {});
  }
  function hostCall(action, payload) {
    if (!window.Host || typeof Host.call !== 'function') return Promise.reject(new Error(L('Соединение с приложением не готово',"App connection is not ready")));
    return Host.call(action, payload || {});
  }
  function notify(message) {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.classList.add('show');
    clearTimeout(state.toastTimer);
    state.toastTimer = setTimeout(() => toast.classList.remove('show'), 2800);
  }
  const validHex = value => typeof value === 'string' && /^#[0-9a-f]{6}$/i.test(value);
  function systemSeed() {
    const palette = state.device.systemPalette || {};
    return validHex(palette.accent1_500) ? palette.accent1_500 : (validHex(state.device.systemAccent) ? state.device.systemAccent : null);
  }
  const lightRoles = {'--accent':'accent1_600','--on-primary':'accent1_0','--accent-soft':'accent1_100','--on-container':'accent1_900','--bg':'neutral1_10','--surface':'neutral1_50','--surface-2':'neutral1_100','--surface-high':'neutral1_200','--text':'neutral1_900','--muted':'neutral2_700','--outline':'neutral2_300','--cyan':'accent3_600'};
  const darkRoles = {'--accent':'accent1_200','--on-primary':'accent1_800','--accent-soft':'accent1_700','--on-container':'accent1_100','--bg':'neutral1_900','--surface':'neutral1_800','--surface-2':'neutral1_800','--surface-high':'neutral1_700','--text':'neutral1_100','--muted':'neutral2_200','--outline':'neutral2_700','--cyan':'accent3_200'};
  function updateMonetControls() {
    const available = Boolean(systemSeed()), active = available && state.settings.monet !== false;
    const toggle = document.getElementById('monet-setting');
    if (toggle) { toggle.disabled = !available; toggle.checked = active; }
    const note = document.getElementById('monet-status');
    if (note) note.textContent = available ? (active ? L('Палитра Android · автоматически','Android palette · automatic') : L('Выбран ручной цвет','Manual color selected')) : L('Системная палитра недоступна · Android 12+','System palette unavailable · Android 12+');
    document.querySelectorAll('[data-monet-auto]').forEach(b=>{b.disabled=!available;b.setAttribute('aria-pressed',String(active));b.classList.toggle('selected',active);const dot=b.querySelector('.system-color-dot');if(dot)dot.style.background=systemSeed()||'var(--outline)';});
    document.querySelectorAll('[data-seed]').forEach(b=>{const selected=!active&&b.dataset.seed===String(state.settings.accent).toLowerCase();b.classList.toggle('selected',selected);b.setAttribute('aria-pressed',String(selected));});
  }
  let paletteRefreshPending = false;
  window.__refreshSystemPalette = async function() {
    if (!window.__appReady || !native() || paletteRefreshPending) return;
    paletteRefreshPending = true;
    try {
      const palette = await hostCall('ui.palette', {});
      if (!palette || typeof palette !== 'object' || Array.isArray(palette)) return;
      if (JSON.stringify(palette) === JSON.stringify(state.device.systemPalette || {})) return;
      state.device.systemPalette = palette;
      state.device.systemAccent = validHex(palette.accent1_500) ? palette.accent1_500 : null;
      applySettings();
    } catch (_) { /* Keep last known palette when the native bridge is unavailable. */ }
    finally { paletteRefreshPending = false; }
  };
  document.addEventListener('visibilitychange',()=>{if(!document.hidden)window.__refreshSystemPalette();});
  function applySettings() {
    document.documentElement.dataset.theme = state.settings.theme === 'auto' ? (themeMedia.matches ? 'dark' : 'light') : state.settings.theme;
    document.documentElement.removeAttribute("data-compact");
    document.documentElement.lang = state.settings.language === 'en' ? 'en' : 'ru';
    document.documentElement.dataset.motion = state.settings.motion === false ? 'off' : 'on';
    const root = document.documentElement;
    const seed = state.settings.monet !== false ? systemSeed() : null;
    const tonal = state.device.systemPalette || {};
    root.style.setProperty('--seed', seed || (validHex(state.settings.accent) ? state.settings.accent : '#6750a4'));
    root.dataset.monet = seed ? 'system' : 'manual';
    const roles = root.dataset.theme === 'light' ? lightRoles : darkRoles;
    for (const [variable, key] of Object.entries(roles)) {
      // AMOLED preserves true black surfaces, even when Monet is enabled.
      const preserve = root.dataset.theme === 'amoled' && ['--bg','--surface','--surface-2','--surface-high'].includes(variable);
      if (seed && !preserve && validHex(tonal[key])) root.style.setProperty(variable, tonal[key]);
      else root.style.removeProperty(variable);
    }
    updateMonetControls();
    document.documentElement.style.setProperty('--editor-size', state.settings.fontSize + 'px');
    const meta = document.querySelector('meta[name="theme-color"]');
    if (meta) meta.content = getComputedStyle(document.documentElement).getPropertyValue('--bg').trim();
    if(window.Host?.isNative){
      const cssHex=(role)=>{try{const c=document.createElement('canvas');c.width=c.height=1;const g=c.getContext('2d');g.fillStyle=getComputedStyle(root).getPropertyValue(role).trim();g.fillRect(0,0,1,1);return '#'+Array.from(g.getImageData(0,0,1,1).data).slice(0,3).map(v=>v.toString(16).padStart(2,'0')).join('');}catch(_){return null;}};
      Host.call('ui.theme',{dark:['dark','amoled'].includes(root.dataset.theme),background:cssHex('--bg'),navigation:cssHex('--surface-2')}).catch(()=>{});
    }
  }
  themeMedia.addEventListener ? themeMedia.addEventListener('change', applySettings) : themeMedia.addListener(applySettings);
  function navRender() {
    const tabs = [['scripts', 'folder', L('Скрипты',"Scripts")], ['widgets', 'widget', L('Виджеты','Widgets')], ['examples', 'spark', L('Примеры',"Examples")], ['docs', 'book', 'API'], ['settings', 'settings', L('Настройки',"Settings")]];
    nav.innerHTML = tabs.map(([id, symbol, label]) => '<button class="nav-item' + (state.tab === id ? ' active' : '') + '" data-tab="' + id + '" aria-current="' + (state.tab === id ? 'page' : 'false') + '"><span class="nav-icon">' + icon(symbol) + '</span><span>' + label + '</span></button>').join('');
    nav.querySelectorAll('[data-tab]').forEach(button => button.onclick = () => navigate(button.dataset.tab));
  }
  function top(title, subtitle, action) {
    return '<header class="md-topbar"><div class="md-brand"><span class="md-brand-icon">'+icon('code')+'</span><span>Scriptable</span></div><span class="md-build">19</span>'+(action || '')+'</header><div class="md-page-title"><h1>'+escape(title)+'</h1><p>'+escape(subtitle)+'</p></div>';
  }
  function navigate(tab) {
    if (!flushSave()) return false;
    state.currentId = null;
    state.tab = tab;
    document.getElementById('app').classList.remove('editor-mode');
    document.body.classList.remove('editing');
    closeModal();
    navRender();
    render();
    animateScreen(main.firstElementChild, 'page-enter');
    window.scrollTo(0, 0);
  }
  function render() {
    if (state.currentId) return renderEditor();
    if (state.tab === 'widgets') return renderWidgetHub();
    if (state.tab === 'examples') return renderExamples();
    if (state.tab === 'docs') return renderDocs();
    if (state.tab === 'settings') return renderSettings();
    renderScripts();
  }
  function relativeTime(timestamp) {
    const diff = Math.max(0, Date.now() - timestamp);
    if (diff < 60 * 1000) return L('Только что',"Just now");
    if (diff < 3600 * 1000) return Math.floor(diff / 60000) + L(' мин назад'," min ago");
    if (diff < 86400 * 1000) return Math.floor(diff / 3600000) + L(' ч назад'," h ago");
    if (diff < 7 * 86400 * 1000) return Math.floor(diff / 86400000) + L(' дн назад'," d ago");
    return new Date(timestamp).toLocaleDateString(L('ru-RU','en-US'), { month: 'short', day: 'numeric' });
  }
  function card(script) {
    return '<article class="script-card md-list-row"><button class="card-open" data-open="'+escape(script.id)+L('" aria-label="Редактировать ',"\" aria-label=\"Edit ")+escape(script.name)+'"><span class="card-icon" style="--item-color:'+validColor(script.color)+'">'+icon(script.icon)+'</span><span class="card-labels"><span class="card-title">'+escape(script.name)+'</span><span class="card-meta">'+(isHTML(script)?'HTML':'JS')+' · '+relativeTime(script.updatedAt)+'</span></span></button><button class="icon-button card-run" data-run="'+escape(script.id)+L('" aria-label="Запустить ',"\" aria-label=\"Run ")+escape(script.name)+'">'+icon('play')+'</button><button class="icon-button card-menu" data-options="'+escape(script.id)+L('" aria-label="Параметры ',"\" aria-label=\"Options ")+escape(script.name)+'">'+icon('more')+'</button></article>';
  }
  function renderScripts() {
    main.innerHTML = '<section class="page scripts-page">'+top(L('Скрипты',"Scripts"),L('Ваша рабочая область',"Your workspace"), L('<button id="import-script" class="md-icon" aria-label="Импорт JS / HTML" title="Импорт .js / .html">',"<button id=\"import-script\" class=\"md-icon\" aria-label=\"Import JS / HTML\" title=\"Import .js / .html\">")+icon('download')+'</button>')+'<div class="toolbar"><label class="search-wrap">'+icon('search')+L('<input id="script-search" type="search" placeholder="Найти скрипт" aria-label="Поиск скриптов" value="',"<input id=\"script-search\" type=\"search\" placeholder=\"Find a script\" aria-label=\"Search scripts\" value=\"")+escape(state.query)+L('"></label></div><div class="section-line"><span class="section-eyebrow">Локальные файлы <span id="script-count" class="section-count"></span></span><select class="sort-select" id="script-sort" aria-label="Сортировка скриптов"><option value="updated">Недавние</option><option value="name">По имени</option><option value="created">По созданию</option></select></div><div id="scripts-grid" class="scripts-grid"></div><button id="add-script" class="md-fab" aria-label="Новый скрипт">',"\"></label></div><div class=\"section-line\"><span class=\"section-eyebrow\">Local files <span id=\"script-count\" class=\"section-count\"></span></span><select class=\"sort-select\" id=\"script-sort\" aria-label=\"Sort scripts\"><option value=\"updated\">Recent</option><option value=\"name\">By name</option><option value=\"created\">By creation</option></select></div><div id=\"scripts-grid\" class=\"scripts-grid\"></div><button id=\"add-script\" class=\"md-fab\" aria-label=\"New script\">")+icon('plus')+L('<span>Создать</span></button></section>',"<span>Create</span></button></section>");
    const hero=main.querySelector('.md-page-title');
    hero.insertAdjacentHTML('beforeend','<div class="workspace-banner"><div class="workspace-mark">'+icon('code')+'</div><div class="workspace-metrics"><strong>'+state.scripts.length+'</strong><span>'+L('локальных скриптов','local scripts')+'</span></div><button id="workspace-widgets" aria-label="'+L('Студия виджетов','Widget studio')+'">'+icon('widget')+'</button></div>');
    document.getElementById('workspace-widgets').onclick=()=>navigate('widgets');
    main.querySelector('.toolbar').insertAdjacentHTML('afterend','<div class="expressive-segments" role="group" aria-label="'+L('Формат','Format')+'">'+[['all',L('Все','All'),'layers'],['js','JavaScript','code'],['html','HTML','html']].map(([id,label,symbol])=>'<button data-format-filter="'+id+'" aria-pressed="'+(state.filter===id)+'">'+icon(symbol)+'<span>'+label+'</span></button>').join('')+'</div>');
    main.querySelectorAll('[data-format-filter]').forEach(b=>b.onclick=()=>{state.filter=b.dataset.formatFilter;main.querySelectorAll('[data-format-filter]').forEach(x=>x.setAttribute('aria-pressed',String(x===b)));updateCards();});
    document.getElementById('script-search').oninput = event => { state.query = event.target.value; updateCards(); };
    document.getElementById('script-sort').value = state.sort;
    document.getElementById('script-sort').onchange = event => { state.sort = event.target.value; updateCards(); };
    const sort=document.getElementById('script-sort'); sort.hidden=true;
    const sortButton=document.createElement('button');sortButton.id='sort-button';sortButton.className='md-filter';sortButton.type='button';sortButton.innerHTML=escape(sort.selectedOptions[0].textContent)+icon('down');sort.after(sortButton);
    sortButton.onclick=()=>{showModal(L('Сортировка','Sort scripts'),choices(Array.from(sort.options).map(o=>[o.value,o.textContent,'layers']),sort.value,L('Сортировка','Sort')));modalRoot.querySelectorAll('[data-choice]').forEach(b=>b.onclick=()=>{sort.value=b.dataset.choice;sort.dispatchEvent(new Event('change'));sortButton.innerHTML=escape(sort.selectedOptions[0].textContent)+icon('down');closeModal();});};
    document.getElementById('add-script').onclick = () => scriptProperties(null);
    document.getElementById('import-script').onclick = importScript;
    updateCards();
  }
  function updateCards() {
    const list = state.scripts.filter(script => script.name.toLowerCase().includes(state.query.trim().toLowerCase()) && (state.filter==='all'||(isHTML(script)?'html':'js')===state.filter));
    if (state.sort === 'name') list.sort((a, b) => a.name.localeCompare(b.name, L('ru-RU','en-US')));
    if (state.sort === 'updated') list.sort((a, b) => b.updatedAt - a.updatedAt);
    document.getElementById('script-count').textContent = String(list.length);
    const grid = document.getElementById('scripts-grid');
    grid.innerHTML = list.length ? list.map(card).join('') : '<div class="empty-state">' + icon(state.query ? 'search' : 'code') + '<h3>' + ((state.query||state.filter!=='all') ? L('Ничего не найдено',"No results") : L('Ваш первый скрипт',"Your first script")) + '</h3><p>' + ((state.query||state.filter!=='all') ? L('Попробуйте другой запрос.',"Try another search.") : L('Создайте скрипт или выберите пример.',"Create a script or choose an example.")) + '</p>' + ((state.query||state.filter!=='all') ? '' : '<button class="primary-button" id="empty-add">' + icon('plus') + L('Новый скрипт</button>',"New script</button>")) + '</div>';
    grid.querySelectorAll('[data-open]').forEach(button => button.onclick = () => openScript(button.dataset.open));
    grid.querySelectorAll('[data-options]').forEach(button => button.onclick = () => scriptMenu(button.dataset.options));
    grid.querySelectorAll('[data-run]').forEach(button => button.onclick = () => openScript(button.dataset.run, true));
    if (document.getElementById('empty-add')) document.getElementById('empty-add').onclick = () => scriptProperties(null);
  }
  function renderWidgetHub(){
    main.innerHTML='<section class="page widget-hub">'+top(L('Виджеты','Widgets'),L('Рабочий стол и анимации','Home screen and motion'))+'<div class="hub-hero"><span class="hub-emblem">'+icon('widget')+'</span><div><span class="hub-kicker">HOME WIDGET ENGINE</span><h2>'+L('Живой рабочий стол','Your animated home')+'</h2><p>'+L('Обычные виджеты Android · без оверлея','Android app widgets · no overlay')+'</p></div></div><div class="hub-actions"><button id="hub-pin" class="primary-button">'+icon('plus')+L('Добавить виджет','Add widget')+'</button><button id="hub-refresh" class="secondary-button">'+icon('sync')+L('Обновить','Refresh')+'</button></div><div class="section-line"><span class="section-eyebrow">'+L('Скрипты для виджетов','Widget scripts')+'</span></div><div class="hub-list">'+(state.scripts.length?state.scripts.map(x=>'<button class="hub-script" data-hub-id="'+escape(x.id)+'"><span class="card-icon" style="--item-color:'+validColor(x.color)+'">'+icon(x.icon)+'</span><span>'+escape(x.name)+'<small>'+L('Запуск и предпросмотр','Run and preview')+'</small></span>'+icon('arrow')+'</button>').join(''):'<p class="small-note">'+L('Создайте или импортируйте скрипт с Script.setWidget().','Create or import a script using Script.setWidget().')+'</p>')+'</div><div class="section-line"><span class="section-eyebrow">'+L('Другие режимы','Other modes')+'</span></div><div class="hub-tools"><button id="hub-examples">'+icon('spark')+'<strong>'+L('Примеры','Examples')+'</strong><small>'+L('Шаблоны виджетов','Widget templates')+'</small></button><button id="hub-overlay">'+icon('layers')+'<strong>'+L('Оверлей','Overlay')+'</strong><small>'+L('Плавающее окно','Floating window')+'</small></button><button id="hub-wallpaper">'+icon('image')+'<strong>'+L('Обои','Wallpaper')+'</strong><small>'+L('Фон экрана','Screen background')+'</small></button></div><p class="small-note">'+L('Качество анимации зависит от памяти и лаунчера. Оверлей и обои не являются обычными виджетами.','Animation quality depends on memory and launcher. Overlays and wallpapers are separate modes.')+'</p></section>';
    main.querySelectorAll('[data-hub-id]').forEach(b=>b.onclick=()=>openScript(b.dataset.hubId,true));
    document.getElementById('hub-pin').onclick=()=>{
      if(!state.scripts.length){navigate('scripts');scriptProperties(null);return;}
      showModal(L('Добавить виджет','Add widget'),'<p class="small-note">'+L('Выберите скрипт. Подтвердите добавление в лаунчере.','Select a script and confirm in your launcher.')+'</p>'+choices(state.scripts.map(x=>[x.id,x.name,x.icon]),'',L('Скрипт','Script')));
      modalRoot.querySelectorAll('[data-choice]').forEach(b=>b.onclick=async()=>{if(!native())return notify(L('Доступно в Android APK','Available in Android APK'));b.disabled=true;try{const result=await hostCall('widget.pin',{scriptId:b.dataset.choice,family:'medium',parameter:''});if(result?.requested){closeModal();notify(L('Подтвердите добавление','Confirm adding the widget'));}else notify(L('Лаунчер отклонил запрос','Launcher declined the request'));}catch(e){notify(e.message);}finally{b.disabled=false;}});
    };
    document.getElementById('hub-refresh').onclick=async()=>{if(!native())return notify(L('Доступно в Android APK','Available in Android APK'));try{await hostCall('widget.refresh',{});notify(L('Запрошено обновление','Refresh requested'));}catch(e){notify(e.message);}};
    document.getElementById('hub-examples').onclick=()=>{navigate('examples');const q=document.getElementById('example-search');q.value=L('виджет','widget');q.dispatchEvent(new Event('input'));};
    document.getElementById('hub-overlay').onclick=()=>liveWidgetStudio();document.getElementById('hub-wallpaper').onclick=()=>wallpaperStudio();
  }
  function renderExamples() {
    main.innerHTML = '<section class="page examples-page">'+top(L('Примеры','Examples'),L('Готовые скрипты и виджеты','Ready-to-use scripts and widgets'))+'<label class="search-wrap examples-search">'+icon('search')+'<input id="example-search" type="search" placeholder="'+L('Поиск примеров','Search examples')+'" aria-label="'+L('Поиск примеров','Search examples')+'"></label><div class="section-line"><span class="section-eyebrow">'+L('Библиотека','Library')+'</span><span class="section-count">'+state.examples.length+'</span></div><div class="example-grid">'+state.examples.map((item,index)=>'<article class="example-card md-example-row"><span class="card-icon" style="--item-color:'+validColor(item.color)+'">'+icon(item.icon)+'</span><div class="example-info"><h3>'+escape(item.name)+'</h3><p>'+escape(item.description||'')+'</p><span class="example-category">'+escape(item.category||L('Начало работы','Getting started'))+'</span></div><button class="import-example" data-example="'+index+'" aria-label="'+L('Импортировать ','Import ')+escape(item.name)+'" title="'+L('Импортировать','Import')+'">'+icon('download')+'</button></article>').join('')+'</div><p class="small-note">'+L('Примеры сохраняются отдельными копиями. Для сетевых примеров нужен интернет.','Examples are saved as separate copies. Network examples require internet.')+'</p></section>';
    const exampleSearch = document.getElementById('example-search');
    exampleSearch.oninput = () => { const q = exampleSearch.value.trim().toLocaleLowerCase('ru-RU'); let count=0; main.querySelectorAll('.example-card').forEach(item => { item.hidden = !item.textContent.toLocaleLowerCase('ru-RU').includes(q); if (!item.hidden) count++; }); main.querySelector('.section-count').textContent = count + ' / ' + state.examples.length; };
    main.querySelectorAll('[data-example]').forEach(button => button.onclick = () => {
      const example = state.examples[Number(button.dataset.example)];
      const script = cleanScript(Object.assign({}, example, { id: uniqueId(), updatedAt: Date.now(), name: uniqueName(example.name) }));
      if (saveScript(script)) { notify(L('Добавлено в мои скрипты',"Added to my scripts")); openScript(script.id); }
    });
  }
  function renderDocs() {
    main.innerHTML = '<section class="page">' + top(L('Документация API',"Documentation API"), L('Справочник API доступен офлайн.',"API reference is available offline.")) + L('<div class="notice"><strong>Независимая реализация Android</strong><br>Список реализованных API и ограничений платформы.</div><div class="docs-list">',"<div class=\"notice\"><strong>Independent implementation Android</strong><br>Implemented APIs and platform limitations.</div><div class=\"docs-list\">") + state.docs.map((doc, index) => '<article class="doc-item" id="doc-' + index + '"><button class="doc-summary" data-doc="' + index + '" aria-expanded="false"><span class="doc-initial">' + escape(doc.name.slice(0, 2)) + '</span><span><span class="doc-name">' + escape(doc.name) + '</span><span class="doc-subtitle" style="display:block">' + escape(doc.description) + '</span></span>' + icon('down') + '</button><div class="doc-body"><p>' + escape(doc.detail || doc.description) + '</p><pre class="code-block">' + escape(doc.code) + '</pre><p class="doc-limit">' + escape(doc.limit || '') + '</p><button class="secondary-button doc-run" data-doc-copy="' + index + '">' + icon('code') + L('Создать пример</button></div></article>',"Create example</button></div></article>")).join('') + L('</div><div class="notice" style="margin-top:19px"><strong>Ограничения платформы</strong><br>Интеграции Apple заменены возможностями Android. Фоновые обновления зависят от системы.</div><a class="source-link" href="https://docs.scriptable.app/" target="_blank" rel="noopener noreferrer">Оригинальная документация Scriptable',"</div><div class=\"notice\" style=\"margin-top:19px\"><strong>Platform limitations</strong><br>Apple integrations use Android alternatives. Background updates depend on the system.</div><a class=\"source-link\" href=\"https://docs.scriptable.app/\" target=\"_blank\" rel=\"noopener noreferrer\">Original documentation Scriptable") + icon('external') + '</a></section>';
    main.firstElementChild.classList.add('api-page');
    const notices = main.querySelectorAll('.notice');
    if (notices[0]) notices[0].innerHTML = L('<strong>API скриптов и возможности Android</strong><br>Офлайн-справочник: примеры, разрешения и ограничения платформы.',"<strong>Script APIs and Android features</strong><br>Offline reference: examples, permissions and platform limitations.");
    if (notices[1]) notices[1].innerHTML = L('<strong>Совместимость платформ</strong><br>Системные функции используют Android. Символы заменяются открытыми аналогами; облачные папки подключаются через системный выбор файлов. Виджеты и фоновые задачи зависят от настроек устройства.',"<strong>Platform compatibility</strong><br>System features use Android. Symbols use open alternatives; cloud folders use the system file picker. Widgets and background tasks depend on device settings.");
    if (notices[0]) notices[0].insertAdjacentHTML('beforebegin', '<label class="search-wrap docs-search">' + icon('search') + L('<input id="doc-search" type="search" placeholder="Поиск API, например DrawContext" aria-label="Поиск по документации API"></label>',"<input id=\"doc-search\" type=\"search\" placeholder=\"Search API, e.g. DrawContext\" aria-label=\"Search documentation API\"></label>"));
    const search = document.getElementById('doc-search');
    state.docs.forEach((doc, index) => {
      const body = document.querySelector('#doc-' + index + ' .doc-body'); if (!body || !Array.isArray(doc.members)) return;
      const section = document.createElement('section'); section.className = 'doc-members';
      const heading = document.createElement('h3'); heading.textContent = L('Элементы API · ',"Members API · ") + doc.members.length; section.appendChild(heading);
      const members = document.createElement('div'); members.className = 'doc-member-grid';
      doc.members.forEach(member => { const token = document.createElement('code'); const kind = member.startsWith('+') ? 'static' : member.startsWith('-') ? 'method' : 'property'; token.className = 'doc-member ' + kind; token.textContent = member.startsWith('-new ') ? member.slice(1) + '()' : member.replace(/^[+-]/, '') + (kind === 'property' ? '' : '()'); token.title = kind === 'static' ? L('Статический метод',"Static method") : kind === 'method' ? L('Метод экземпляра',"Instance method") : L('Свойство',"Property"); members.appendChild(token); });
      section.appendChild(members); body.insertBefore(section, body.querySelector('.code-block'));
    });
    const docsList=main.querySelector('.docs-list');docsList.insertAdjacentHTML('beforebegin','<div class="section-line"><span class="section-eyebrow">'+L('Классы API','API classes')+'</span><span id="api-count" class="section-count">'+state.docs.length+'</span></div>');
    if (search) search.oninput = () => { const query = search.value.trim().toLowerCase(); let count=0;main.querySelectorAll('.doc-item').forEach(item => { item.hidden = Boolean(query && !item.textContent.toLowerCase().includes(query));if(!item.hidden)count++; });document.getElementById('api-count').textContent=count+' / '+state.docs.length; };
    main.querySelectorAll('[data-doc]').forEach(button => button.onclick = () => { const expanded = document.getElementById('doc-' + button.dataset.doc).classList.toggle('expanded'); button.setAttribute('aria-expanded', String(expanded)); });
    main.querySelectorAll('[data-doc-copy]').forEach(button => button.onclick = () => {
      const doc = state.docs[Number(button.dataset.docCopy)];
      const script = cleanScript({ id: uniqueId(), name: uniqueName(doc.name + L(' — пример'," — example")), code: doc.code, color: colors[0], icon: 'book', updatedAt: Date.now() });
      if (saveScript(script)) openScript(script.id);
    });
  }
  function liveWidgetStudio(initialId) {
    if(!flushSave())return;
    const scripts=state.scripts.filter(isHTML), options=scripts.map(x=>'<option value="'+escape(x.id)+'">'+escape(x.name)+'</option>').join('');
    const presets=[['matrix','Matrix Rain'],['stars',L('Звёзды','Stars')],['snow',L('Снег','Snow')],['rain',L('Дождь','Rain')],['particles',L('Частицы','Particles')],['waves',L('Волны','Waves')],['aurora',L('Сияние','Aurora')],['orbit',L('Орбиты','Orbit')],['clock',L('Часы','Clock')],['fireflies',L('Светлячки','Fireflies')]];
    showModal('Live Widget Studio','<div class="wallpaper-studio"><div class="wallpaper-hero">'+icon('motion')+'<div><strong>'+L('Живые виджеты','Live widgets')+'</strong><small>Canvas · HTML · SVG · GIF · Video</small></div></div><p class="small-note">'+L('Плавающее окно поверх приложений, не обои. Требуется разрешение Android. Закрывается при выключении экрана.','Floating window above apps, not wallpaper. Requires Android permission. Stops when screen turns off.')+'</p><div class="settings-group"><div class="settings-row"><span class="settings-row-label" id="lw-status">'+L('Разрешение','Permission')+'</span><button id="lw-permission">'+L('Разрешить','Allow')+'</button></div></div><div class="wall-grid">'+presets.map(([id,label])=>'<button class="wall-preset" data-lw="'+id+'" aria-pressed="'+(id==='matrix')+'">'+icon(id==='clock'?'clock':'motion')+'<span>'+label+'</span></button>').join('')+'</div><div class="settings-group"><label class="settings-row"><span class="settings-row-label">'+L('Размер, dp','Size, dp')+'</span><input id="lw-width" type="number" min="168" max="600" value="240" style="width:70px"><input id="lw-height" type="number" min="136" max="800" value="240" style="width:70px"></label><label class="settings-row"><span class="settings-row-label">FPS</span><select id="lw-fps"><option>15</option><option>20</option><option selected>30</option><option>60</option></select></label><label class="settings-row"><span class="settings-row-label">'+L('Цвет','Color')+'</span><input id="lw-color" type="color" value="#00ff41"></label><label class="settings-row"><span class="settings-row-label">'+L('Фон','Background')+'</span><input id="lw-bg" type="color" value="#000000"></label><label class="settings-row"><span class="settings-row-label">'+L('Скорость','Speed')+'</span><input id="lw-speed" type="range" min="0.25" max="3" step="0.25" value="1"></label><label class="settings-row"><span class="settings-row-label">'+L('Плотность','Density')+'</span><input id="lw-density" type="range" min="10" max="180" value="100"></label></div><button class="primary-button" id="lw-start">'+L('Открыть живой виджет','Open live widget')+'</button><p class="settings-title">HTML STUDIO</p><div class="settings-group"><label class="settings-row"><span class="settings-row-label">HTML</span><select id="lw-html-script"><option value="">Matrix HTML</option>'+options+'</select></label><button class="secondary-button" id="lw-html">'+L('Открыть HTML-виджет','Open HTML widget')+'</button></div><button class="secondary-button" id="lw-close">'+L('Закрыть живой виджет','Close live widget')+'</button><p class="small-note">'+L('HTML работает офлайн, медиа в data URI, до 1 МБ. Одно окно. Перетаскивайте заголовок, меняйте размер за нижний край.','Offline HTML, embedded media only, up to 1 MiB. One window. Drag the header or resize using the bottom edge.')+'</p></div>');
    const $=id=>document.getElementById(id);let mode='matrix',busy=false;if(initialId&&scripts.some(x=>x.id===initialId))$('lw-html-script').value=initialId;
    modalRoot.querySelectorAll('[data-lw]').forEach(b=>b.onclick=()=>{mode=b.dataset.lw;modalRoot.querySelectorAll('[data-lw]').forEach(x=>x.setAttribute('aria-pressed',String(x===b)));});
    const params=()=>({width:Number($('lw-width').value),height:Number($('lw-height').value),fps:Number($('lw-fps').value),color:$('lw-color').value,background:$('lw-bg').value,speed:Number($('lw-speed').value),density:Number($('lw-density').value),title:'Live Widget'});
    async function launch(action,payload={}){if(busy)return;if(!native())return notify(L('Установите Android APK','Install Android APK'));busy=true;try{const v=await hostCall(action,payload);if(action==='livewidget.show'&&v===true)closeModal();else if(action==='livewidget.permission')notify(L('После выдачи разрешения вернитесь и откройте виджет','Return after granting permission and open the widget'));else if(action==='livewidget.close')notify(L('Виджет закрыт','Widget closed'));}catch(e){notify(e.message);}finally{busy=false;}}
    $('lw-permission').onclick=()=>launch('livewidget.permission');$('lw-close').onclick=()=>launch('livewidget.close');$('lw-start').onclick=()=>launch('livewidget.show',{...params(),mode,title:mode});
    $('lw-html').onclick=async()=>{try{const script=getScript($('lw-html-script').value),html=script?htmlSource(script.code):await(await fetch('matrix-wallpaper.html')).text();await launch('livewidget.show',{...params(),mode:'html',html,title:script?script.name:'Matrix HTML'});}catch(e){notify(e.message);}};
    if(native())hostCall('livewidget.status',{}).then(s=>{if($('lw-status'))$('lw-status').textContent=s.permission?L('Разрешено','Granted'):L('Не разрешено','Not granted');}).catch(()=>{});
  }
  function wallpaperStudio(initialId) {
    if(!flushSave())return;
    const scripts=state.scripts.filter(isHTML);
    const options=scripts.map(x=>'<option value="'+escape(x.id)+'">'+escape(x.name)+'</option>').join('');
    const presets=[['matrix','Matrix Rain','Matrix Rain'],['stars','Звёзды','Stars'],['snow','Снег','Snow'],['rain','Дождь','Rain'],['particles','Частицы','Particles'],['waves','Волны','Waves'],['aurora','Северное сияние','Aurora'],['orbit','Орбиты','Orbit'],['clock','Часы','Clock'],['fireflies','Светлячки','Fireflies']];
    const tiles=presets.map(([id,ru,en])=>'<button class="wall-preset" data-wall="'+id+'" aria-pressed="'+(id==='matrix')+'">'+icon(id==='clock'?'clock':id==='matrix'?'terminal':'motion')+'<span>'+L(ru,en)+'</span></button>').join('');
    showModal(L('Живые обои','Live Wallpaper Studio'),'<div class="wallpaper-studio"><div class="wallpaper-hero">'+icon('motion')+'<div><strong>Live Wallpaper Studio</strong><small>'+L('10 эффектов · HTML · GIF · видео','10 effects · HTML · GIF · video')+'</small></div></div><p class="settings-title">'+L('ЭФФЕКТЫ','EFFECTS')+'</p><div class="wall-grid">'+tiles+'</div><div class="settings-group"><label class="settings-row"><span class="settings-row-label">'+L('Цвет','Color')+'</span><input id="wall-color" type="color" value="#00ff41"></label><label class="settings-row"><span class="settings-row-label">'+L('Фон','Background')+'</span><input id="wall-bg" type="color" value="#071018"></label><label class="settings-row"><span class="settings-row-label">'+L('Скорость','Speed')+'</span><input type="range" id="wall-speed" min="0.25" max="3" step="0.25" value="1"></label><label class="settings-row"><span class="settings-row-label">'+L('Плотность частиц','Particle density')+'</span><input type="range" id="wall-density" min="10" max="180" value="100"></label><label class="settings-row"><span class="settings-row-label">'+L('Реакция на касания','Touch interaction')+'</span><input type="checkbox" id="wall-touch" class="setting-switch" checked></label><label class="settings-row"><span class="settings-row-label">FPS</span><select id="wall-fps"><option>15</option><option>20</option><option selected>30</option><option>60</option></select></label></div><button id="wall-matrix" class="primary-button">'+L('Предпросмотр эффекта','Preview effect')+'</button><p class="settings-title">'+L('МЕДИА','MEDIA')+'</p><div class="settings-group"><div class="settings-row">'+icon('video')+'<span class="settings-row-label">'+L('Видео','Video')+'</span><button id="wall-video">'+L('Выбрать','Choose')+'</button></div><div class="settings-row">'+icon('gif')+'<span class="settings-row-label">GIF</span><button id="wall-gif">'+L('Выбрать','Choose')+'</button></div></div><p class="settings-title">HTML STUDIO · BETA</p><div class="settings-group wall-html"><label class="settings-row"><span class="settings-row-label">'+L('HTML-скрипт','HTML script')+'</span><select id="wall-html-script"><option value="">Matrix HTML</option>'+options+'</select></label><label class="settings-row"><span class="settings-row-label">'+L('Разрешить HTTPS','Allow HTTPS')+'</span><input type="checkbox" id="wall-network" class="setting-switch"></label><button class="secondary-button" id="wall-html">'+icon('html')+L('Предпросмотр HTML','Preview HTML')+'</button></div><p class="small-note">'+L('60 FPS — целевая частота, зависит от устройства. Скорость, цвет и плотность применяются к подходящим эффектам. HTML экспериментальный. Если обои Scriptable активны, выбор изменит их сразу. Это фон, не виджет.','60 FPS is a target, device dependent. Options apply to relevant effects. HTML is experimental. Existing Scriptable wallpaper changes immediately. This is a background, not a widget.')+'</p></div>');
    const $=id=>document.getElementById(id),select=$('wall-html-script');if(initialId&&scripts.some(x=>x.id===initialId))select.value=initialId;
    let mode='matrix',busy=false;const fps=()=>Number($('wall-fps').value);
    const params=()=>({fps:fps(),color:$('wall-color').value,background:$('wall-bg').value,speed:Number($('wall-speed').value),density:Number($('wall-density').value),touch:$('wall-touch').checked});
    modalRoot.querySelectorAll('[data-wall]').forEach(button=>button.onclick=()=>{mode=button.dataset.wall;modalRoot.querySelectorAll('[data-wall]').forEach(b=>b.setAttribute('aria-pressed',String(b===button)));});
    async function launch(action,payload){if(busy)return;if(!native())return notify(L('Установите Android APK','Install the Android APK'));busy=true;const buttons=[...modalRoot.querySelectorAll('button')];buttons.forEach(b=>b.disabled=true);try{const result=await hostCall(action,payload);if(result!==false)closeModal();}catch(e){notify(e.message);}finally{busy=false;buttons.forEach(b=>b.disabled=false);}}
    $('wall-matrix').onclick=()=>launch('wallpaper.preview',{mode,...params()});
    $('wall-video').onclick=()=>launch('wallpaper.video',{fps:fps()});
    $('wall-gif').onclick=()=>launch('wallpaper.gif',{fps:fps()});
    $('wall-html').onclick=async()=>{try{const script=getScript(select.value);const html=script?htmlSource(script.code):await (await fetch('matrix-wallpaper.html')).text();await launch('wallpaper.preview',{mode:'html',html,...params(),network:$('wall-network').checked});}catch(e){notify(e.message);}};
  }
  function renderSettings() {
    main.innerHTML = '<section class="page settings-page">' + top(L('Настройки',"Settings"), L('Настройте приложение под себя.',"Make the app your own.")) + L('<p class="settings-title">ОФОРМЛЕНИЕ</p><div class="settings-group"><div class="settings-row">',"<p class=\"settings-title\">APPEARANCE</p><div class=\"settings-group\"><div class=\"settings-row\">") + icon('sun') + L('<span class="settings-row-label">Тема<small>Выберите оформление</small></span><select id="theme-setting" aria-label="Тема"><option value="auto">Системная</option><option value="light">Светлая</option><option value="dark">Тёмная</option><option value="amoled">AMOLED</option></select></div><div class="settings-row">',"<span class=\"settings-row-label\">Theme<small>Choose appearance</small></span><select id=\"theme-setting\" aria-label=\"Theme\"><option value=\"auto\">System</option><option value=\"light\">Light</option><option value=\"dark\">Dark</option><option value=\"amoled\">AMOLED</option></select></div><div class=\"settings-row\">") + icon('font') + L('<span class="settings-row-label">Размер шрифта<small>Размер текста редактора</small></span><select id="font-setting" aria-label="Размер шрифта">',"<span class=\"settings-row-label\">Font size<small>Editor text size</small></span><select id=\"font-setting\" aria-label=\"Font size\">") + Array.from({length:15},(_,i)=>i+10).map(size => '<option value="' + size + '">' + size + ' px</option>').join('') + L('</select></div></div><p class="settings-title">СКРИПТЫ</p><div class="settings-group"><div class="settings-row">',"</select></div></div><p class=\"settings-title\">SCRIPTS</p><div class=\"settings-group\"><div class=\"settings-row\">") + icon('download') + L('<span class="settings-row-label">Импорт JS / HTML<small>Создать скрипт из .js или .html</small></span><button id="settings-import">Импорт</button></div><div class="settings-row">',"<span class=\"settings-row-label\">Import JS / HTML<small>Create a script from .js or .html</small></span><button id=\"settings-import\">Import</button></div><div class=\"settings-row\">") + icon('folder') + L('<span class="settings-row-label">Локальное хранение<small>Автосохранение на устройстве</small></span><span class="pill">',"<span class=\"settings-row-label\">Local storage<small>Autosave on device</small></span><span class=\"pill\">") + state.scripts.length + L(' шт.</span></div></div><p class="settings-title">О ПРИЛОЖЕНИИ</p><div class="about-box"><span class="brand-mark">'," items</span></div></div><p class=\"settings-title\">ABOUT</p><div class=\"about-box\"><span class=\"brand-mark\">") + icon('code') + L('</span><h3>Scriptable</h3><p>Среда JavaScript для Android.<br>Независимый проект, не связанный с автором Scriptable.</p><div class="about-version">UUOXZ · BUILD 18</div></div><p class="small-note">Редактор, изолированное выполнение, сеть, файлы, диалоги и виджеты. В браузерном режиме системные функции ограничены.</p><button id="show-limits" class="text-button" style="margin:10px auto">Поддерживаемые API',"</span><h3>Scriptable</h3><p>JavaScript environment for Android.<br>Independent project, unaffiliated with the author of Scriptable.</p><div class=\"about-version\">UUOXZ · BUILD 18</div></div><p class=\"small-note\">Editor, isolated execution, networking, files, dialogs and widgets. System features are limited in browser mode.</p><button id=\"show-limits\" class=\"text-button\" style=\"margin:10px auto\">Supported APIs") + icon('arrow') + '</button></section>';
    const about = main.querySelector('.about-box');
    if(about){about.previousElementSibling.insertAdjacentHTML('beforebegin','<p class="settings-title">'+L('ЖИВЫЕ ВИДЖЕТЫ','LIVE WIDGETS')+'</p><div class="settings-group"><div class="settings-row">'+icon('motion')+'<span class="settings-row-label">Live Widget Studio<small>Canvas · HTML · SVG · Media</small></span><button id="live-widget-studio">'+L('Открыть','Open')+'</button></div></div>');document.getElementById('live-widget-studio').onclick=()=>liveWidgetStudio();}
    if(about){about.previousElementSibling.insertAdjacentHTML('beforebegin','<p class="settings-title">'+L('ЖИВЫЕ ОБОИ','LIVE WALLPAPERS')+'</p><div class="settings-group"><div class="settings-row">'+icon('motion')+'<span class="settings-row-label">Live Wallpaper Studio<small>10 effects · HTML · GIF · Video</small></span><button id="wallpaper-studio">'+L('Открыть','Open')+'</button></div></div>');document.getElementById('wallpaper-studio').onclick=()=>wallpaperStudio();}

    if (about) {
      about.previousElementSibling.insertAdjacentHTML('beforebegin', L('<p class="settings-title">АВТОМАТИЗАЦИЯ</p><div class="settings-group"><div class="settings-row">',"<p class=\"settings-title\">AUTOMATION</p><div class=\"settings-group\"><div class=\"settings-row\">") + icon('widget') + L('<span class="settings-row-label">Обновить виджеты<small>Запустить скрипты настроенных виджетов</small></span><button id="widget-refresh">Обновить</button></div><div class="settings-row">',"<span class=\"settings-row-label\">Refresh widgets<small>Run configured widget scripts</small></span><button id=\"widget-refresh\">Refresh</button></div><div class=\"settings-row\">") + icon('clock') + L('<span class="settings-row-label">Фоновые задачи<small>Разрешения для фонового обновления</small></span><button id="alarm-settings">Настройки</button></div></div><p class="settings-title">ОБЛАКО И РЕЗЕРВНЫЕ КОПИИ</p><div class="settings-group"><div class="settings-row">',"<span class=\"settings-row-label\">Background tasks<small>Background update permissions</small></span><button id=\"alarm-settings\">Settings</button></div></div><p class=\"settings-title\">CLOUD AND BACKUPS</p><div class=\"settings-group\"><div class=\"settings-row\">") + icon('cloud') + L('<span class="settings-row-label">Подключить облачную папку<small>Выбрать облачную или локальную папку Android</small></span><button id="cloud-connect">Подключить</button></div><div class="settings-row">',"<span class=\"settings-row-label\">Connect cloud folder<small>Choose a cloud or local Android folder</small></span><button id=\"cloud-connect\">Connect</button></div><div class=\"settings-row\">") + icon('sync') + L('<span class="settings-row-label">Синхронизировать<small>Синхронизировать файлы с подключённой папкой</small></span><button id="cloud-sync">Синхронизировать</button></div></div>',"<span class=\"settings-row-label\">Sync<small>Sync files with connected folder</small></span><button id=\"cloud-sync\">Sync</button></div></div>"));
      about.querySelector('.about-version').textContent = '0.2.19 · EXPRESSIVE STUDIO';
      about.querySelector('.brand-mark').innerHTML = L('<img src="brand/app-icon-v3.png" width="62" height="62" alt="Scriptable Значок" decoding="async">',"<img src=\"brand/app-icon-v3.png\" width=\"62\" height=\"62\" alt=\"Scriptable Icon\" decoding=\"async\">");
    }
    for (const [id, action, success] of [['cloud-connect', 'cloud.configure', L('Настройки облачной папки обновлены',"Cloud folder settings updated")], ['cloud-sync', 'cloud.sync', L('Синхронизация завершена',"Sync completed")], ['widget-refresh', 'widget.refresh', L('Виджеты обновлены',"Widgets refreshed")], ['alarm-settings', 'alarm.settings', L('Открыты системные настройки расписания',"System scheduling settings opened")]]) {
      const button = document.getElementById(id); if (!button) continue;
      button.onclick = async () => {
        if (!native()) return notify(L('Эта функция доступна в Android-приложении',"Available in the Android app"));
        button.disabled = true;
        try { const result = await hostCall(action, {}); if (!result?.cancelled) notify(result?.message || success); }
        catch (error) { notify(error.message || L('Операция не выполнена. Повторите попытку',"Operation failed. Try again")); }
        finally { button.disabled = false; }
      };
    }
    document.getElementById('theme-setting').value = state.settings.theme;
    document.getElementById('font-setting').value = String(state.settings.fontSize);
    const appearance = main.querySelector('.settings-group');
    if (appearance) { appearance.insertAdjacentHTML('beforeend', '<div class="settings-row">' + icon('code') + L('<label class="settings-row-label" for="completion-setting">Автодополнение<small>Подсказки API и типов</small></label><input id="completion-setting" class="setting-switch" type="checkbox" role="switch"></div>',"<label class=\"settings-row-label\" for=\"completion-setting\">Autocomplete<small>API and type suggestions</small></label><input id=\"completion-setting\" class=\"setting-switch\" type=\"checkbox\" role=\"switch\"></div>")); const toggle = document.getElementById('completion-setting'); toggle.checked = completionEnabled; toggle.onchange = () => { completionEnabled = toggle.checked; try { localStorage.setItem('scriptable-editor-completion-v2', completionEnabled ? 'on' : 'off'); } catch (_) {} if (!completionEnabled) hideCompletion(); }; }
    if (appearance) {
      appearance.insertAdjacentHTML('beforeend','<div class="settings-row">'+icon('spark')+'<label class="settings-row-label" for="monet-setting">'+L('Monet от системы','System Monet')+'<small id="monet-status"></small></label><input id="monet-setting" class="setting-switch" type="checkbox" role="switch"></div>');
      const monet=document.getElementById('monet-setting');monet.onchange=()=>{if(!setSettings({monet:monet.checked}))updateMonetControls();};
      updateMonetControls();

    }
    enhanceSettings(appearance);
    const editorGroup=document.createElement('div');editorGroup.className='settings-group';
    const editorHeading=document.createElement('p');editorHeading.className='settings-title';editorHeading.textContent=L('РЕДАКТОР','EDITOR');
    appearance.after(editorHeading,editorGroup);
    ['font-setting','completion-setting'].forEach(id=>{const row=document.getElementById(id)?.closest('.settings-row');if(row)editorGroup.append(row);});
    editorGroup.insertAdjacentHTML('beforeend','<label class="settings-row">'+icon('file')+'<span class="settings-row-label">'+L('Номера строк','Line numbers')+'</span><input id="line-setting" type="checkbox" class="setting-switch" '+(state.settings.lineNumbers!==false?'checked':'')+'></label><div class="settings-row">'+icon('html')+'<span class="settings-row-label">HTML Studio<small>'+L('HTML, CSS, JS и медиа','HTML, CSS, JS and media')+'</small></span><button id="studio-settings">'+L('Примеры','Examples')+'</button></div>');
    document.getElementById('line-setting').onchange=e=>setSettings({lineNumbers:e.target.checked});document.getElementById('studio-settings').onclick=()=>{navigate('examples');const f=document.getElementById('example-search');f.value='HTML Studio';f.dispatchEvent(new Event('input'));};
    const welcomeRow=document.getElementById('welcome-again')?.closest('.settings-row');if(welcomeRow){const about=main.querySelector('.about-box');about.after(welcomeRow);welcomeRow.classList.add('standalone-setting');}
    main.querySelectorAll('.settings-row > button:not(.setting-value)').forEach(b=>b.classList.add('md-tonal-action'));
    document.getElementById('theme-setting').onchange = event => setSettings({ theme: event.target.value });
    document.getElementById('font-setting').onchange = event => setSettings({ fontSize: Number(event.target.value) });
    document.getElementById('settings-import').onclick = importScript;
    document.getElementById('show-limits').onclick = () => navigate('docs');
    const page=main.querySelector('.settings-page');
    for(const row of page.querySelectorAll('.settings-row')){if(row.querySelector(':scope > .icon')||row.classList.contains('md-palette-row'))continue;const symbol='settings';row.insertAdjacentHTML('afterbegin',icon(symbol));}
    const groups=Array.from(page.querySelectorAll(':scope > .settings-title')).map(h=>({h,body:h.nextElementSibling})).filter(g=>g.body?.matches('.settings-group,.about-box'));
    const bar=document.createElement('div');bar.className='settings-find';bar.innerHTML='<label class="search-wrap">'+icon('search')+'<input id="settings-search" type="search" placeholder="'+L('Найти настройку','Find a setting')+'" aria-label="'+L('Поиск настроек','Search settings')+'"></label><div class="settings-index expressive-segments" role="group">'+[['all',L('Все','All'),'layers'],['look',L('Стиль','Style'),'palette'],['editor',L('Код','Code'),'code'],['other',L('Ещё','More'),'settings']].map(([id,label,symbol])=>'<button data-setting-filter="'+id+'" aria-pressed="'+(state.settingsFilter===id)+'">'+icon(symbol)+'<span>'+label+'</span></button>').join('')+'</div>';
    page.querySelector('.md-page-title').after(bar);
    const query=bar.querySelector('input');
    function filter(){const q=query.value.trim().toLocaleLowerCase();groups.forEach((g,i)=>{const category=i===0?'look':i===1?'editor':'other';const match=(!q||(g.h.textContent+' '+g.body.textContent).toLocaleLowerCase().includes(q))&&(state.settingsFilter==='all'||category===state.settingsFilter);g.h.hidden=g.body.hidden=!match;});const extra=page.querySelector('.standalone-setting');if(extra)extra.hidden=(state.settingsFilter!=='all'&&state.settingsFilter!=='other')||Boolean(q&&!extra.textContent.toLocaleLowerCase().includes(q));}
    bar.querySelectorAll('[data-setting-filter]').forEach(b=>b.onclick=()=>{state.settingsFilter=b.dataset.settingFilter;bar.querySelectorAll('[data-setting-filter]').forEach(x=>x.setAttribute('aria-pressed',String(x===b)));filter();});query.oninput=filter;filter();

  }
  function setSettings(change) {
    try {
      const next=Object.assign({}, state.settings, change); delete next.compact; hostSync('settings.set', next);
      Object.assign(state.settings, change);
      applySettings();
      return true;
    } catch (error) { notify(L('Ошибка сохранения настроек: ',"Settings save failed: ") + error.message); return false; }
  }
  function saveScript(script, quiet) {
    try {
      hostSync('repo.save', script);
      const index = state.scripts.findIndex(item => item.id === script.id);
      if (index < 0) state.scripts.push(script); else state.scripts[index] = script;
      return true;
    } catch (error) {
      if (!quiet) notify(L('Ошибка сохранения: ',"Save failed: ") + error.message);
      const status = document.getElementById('save-status');
      if (status) status.textContent = L('Не удалось сохранить. Повторите попытку',"Could not save. Try again");
      return false;
    }
  }
  function uniqueName(name) {
    if (!state.scripts.some(item => item.name === name)) return name;
    let counter = 2;
    while (state.scripts.some(item => item.name === name + ' ' + counter)) counter++;
    return name + ' ' + counter;
  }
  function openScript(id, run) {
    const script = getScript(id);
    if (!script) return false;
    if (!flushSave()) return false;
    closeModal();
    state.currentId = id;
    document.getElementById('app').classList.add('editor-mode');
    document.body.classList.add('editing');
    renderEditor();
    animateScreen(main.querySelector('.editor-head'), 'page-enter');
    window.scrollTo(0, 0);
    if (run) runCurrent();
    return true;
  }
  function renderEditor() {
    const script = getScript(state.currentId);
    if (!script) return navigate('scripts');
    main.innerHTML = L('<section class="editor-screen"><header class="editor-head"><button id="editor-back" class="editor-back" aria-label="Назад к скриптам">',"<section class=\"editor-screen\"><header class=\"editor-head\"><button id=\"editor-back\" class=\"editor-back\" aria-label=\"Back to scripts\">") + icon('back') + '</button><div class="editor-title"><h2 id="editor-name">' + escape(script.name) + L('</h2><div id="save-status" class="save-status"><span class="save-dot"></span>Автосохранено</div></div><button id="editor-run" class="editor-run">',"</h2><div id=\"save-status\" class=\"save-status\"><span class=\"save-dot\"></span>Autosaved</div></div><button id=\"editor-run\" class=\"editor-run\">") + icon('play') + L('<span>Запуск</span></button><button id="editor-more" class="editor-more" aria-label="Параметры скрипта">',"<span>Run</span></button><button id=\"editor-more\" class=\"editor-more\" aria-label=\"Script options\">") + icon('more') + L('</button></header><div class="editor-strip"><span class="script-language"><span class="js-dot"></span>JavaScript</span><span id="cursor-position">Стр 1, поз 1</span></div><div class="editor-area"><div class="line-numbers" aria-hidden="true"><div id="line-number-content" class="line-number-content"></div></div><textarea id="code-input" class="code-input" spellcheck="false" autocorrect="off" autocapitalize="off" autocomplete="off" wrap="off" aria-label="Редактор JavaScript"></textarea></div><div class="editor-accessory" aria-label="Панель инструментов редактора"><button data-insert="  " aria-label="Вставить два пробела">⇥ Tab</button><button data-pair="()">( )</button><button data-pair="{}">{ }</button><button data-pair="[]">[ ]</button><button data-pair="&quot;&quot;">&quot; &quot;</button><button data-insert=";">;</button><button data-insert="=">=</button><button data-insert="// ">//</button><button data-insert="await ">await</button><button data-insert="console.log()">log</button></div><section id="output-panel" class="output-panel"><div class="output-header"><button id="output-toggle" class="output-toggle">',"</button></header><div class=\"editor-strip\"><span class=\"script-language\"><span class=\"js-dot\"></span>JavaScript</span><span id=\"cursor-position\">Ln 1, Col 1</span></div><div class=\"editor-area\"><div class=\"line-numbers\" aria-hidden=\"true\"><div id=\"line-number-content\" class=\"line-number-content\"></div></div><textarea id=\"code-input\" class=\"code-input\" spellcheck=\"false\" autocorrect=\"off\" autocapitalize=\"off\" autocomplete=\"off\" wrap=\"off\" aria-label=\"JavaScript editor\"></textarea></div><div class=\"editor-accessory\" aria-label=\"Editor toolbar\"><button data-insert=\"  \" aria-label=\"Insert two spaces\">⇥ Tab</button><button data-pair=\"()\">( )</button><button data-pair=\"{}\">{ }</button><button data-pair=\"[]\">[ ]</button><button data-pair=\"&quot;&quot;\">&quot; &quot;</button><button data-insert=\";\">;</button><button data-insert=\"=\">=</button><button data-insert=\"// \">//</button><button data-insert=\"await \">await</button><button data-insert=\"console.log()\">log</button></div><section id=\"output-panel\" class=\"output-panel\"><div class=\"output-header\"><button id=\"output-toggle\" class=\"output-toggle\">") + icon('down') + L('Результат</button><span id="output-indicator" class="output-indicator"></span><span id="output-state" class="output-state"></span><div class="output-actions"><button id="output-clear">Очистить</button></div></div><div id="output-tabs" class="output-tabs"></div><div id="output-content" class="output-content"></div></section></section>',"Output</button><span id=\"output-indicator\" class=\"output-indicator\"></span><span id=\"output-state\" class=\"output-state\"></span><div class=\"output-actions\"><button id=\"output-clear\">Clear</button></div></div><div id=\"output-tabs\" class=\"output-tabs\"></div><div id=\"output-content\" class=\"output-content\"></div></section></section>");
    const input = document.getElementById('code-input');
    const htmlMode=isHTML(script);
    input.value = htmlMode ? htmlSource(script.code) : script.code;
    input.dataset.format=htmlMode?'html':'js';
    main.querySelector('.script-language').innerHTML=icon(htmlMode?'html':'code')+' '+(htmlMode?'HTML · CSS · JS':'JavaScript');
    input.setAttribute('aria-label',htmlMode?'HTML editor':L('Редактор JavaScript','JavaScript editor'));
    main.querySelector('.line-numbers').hidden=state.settings.lineNumbers===false;
    main.querySelector('.editor-head').classList.add('md-editor-bar');
    main.querySelector('.editor-title').insertAdjacentHTML('afterbegin','<span class="editor-script-mark" style="--item-color:'+validColor(script.color)+'">'+icon(script.icon)+'</span>');
    main.querySelector('.editor-accessory').classList.add('md-keybar');
    main.querySelector('.editor-strip').classList.add('md-editor-status');
    document.getElementById('output-clear').innerHTML=icon('trash')+'<span>'+L('Очистить','Clear')+'</span>';
    document.getElementById('output-toggle').setAttribute('aria-expanded',String(state.outputOpen));
    const editorArea = main.querySelector('.editor-area');
    const viewport = document.createElement('div'); viewport.className = 'code-viewport';
    editorArea.appendChild(viewport); viewport.append(input);
    resetEditorMetrics();
    input.setAttribute('enterkeyhint', 'enter'); input.setAttribute('inputmode', 'text');
    input.oninput = event => { invalidateEditorMetrics(); queueEditorRefresh(); queueSave(); if(event.isComposing || /paste|drop|replacement/i.test(event.inputType || '')) hideCompletion(); else scheduleCompletion(); };
    input.addEventListener('compositionstart', () => { viewport.classList.add('is-composing'); hideCompletion(); });
    input.addEventListener('compositionend', () => { viewport.classList.remove('is-composing'); invalidateEditorMetrics(); queueEditorRefresh(); queueSave(); });
    input.onscroll = queueEditorRefresh;
    input.onblur = hideCompletion;
    input.onclick = () => { queueEditorRefresh(); scheduleCompletion(); };
    input.onkeyup = queueEditorRefresh;
    input.onselect = queueEditorRefresh;
    input.onkeydown = event => {
      if (completionKey(event)) return;
      if (event.key === 'Tab') { event.preventDefault(); insertText('  '); }
      if ((event.ctrlKey || event.metaKey) && event.key === 'Enter') { event.preventDefault(); runCurrent(); }
      if ((event.ctrlKey || event.metaKey) && event.key.toLowerCase() === 's') { event.preventDefault(); if(flushSave()) notify(L('Сохранено',"Saved")); }
    };
    document.getElementById('editor-back').onclick = () => navigate('scripts');
    document.getElementById('editor-run').onclick = () => {
      if (window.ScriptRunner && ScriptRunner.isRunning()) { ScriptRunner.stop(); } else runCurrent();
    };
    const quick=document.createElement('button');quick.id='editor-settings';quick.className='editor-more';quick.setAttribute('aria-label',L('Настройки редактора','Editor settings'));quick.innerHTML=icon('settings');document.getElementById('editor-more').before(quick);quick.onclick=editorSettings;
    document.getElementById('editor-more').onclick = () => scriptMenu(state.currentId);
    document.getElementById('output-toggle').onclick = () => { state.outputOpen = !state.outputOpen; renderOutput(); if(state.outputOpen)animateScreen(document.getElementById('output-content'),'md-content-enter'); };
    document.getElementById('output-clear').onclick = () => { state.logs = []; renderOutput(); };
    main.querySelectorAll('[data-insert]').forEach(button => { button.onpointerdown = event => event.preventDefault(); button.onclick = () => insertText(button.dataset.insert); });
    main.querySelectorAll('[data-pair]').forEach(button => { button.onpointerdown = event => event.preventDefault(); button.onclick = () => insertPair(button.dataset.pair); });
    const snippets=document.createElement('button');snippets.id='editor-snippets';snippets.type='button';snippets.innerHTML=icon('spark')+' '+L('Вставки','Snippets');snippets.onpointerdown=e=>e.preventDefault();snippets.onclick=snippetMenu;main.querySelector('.editor-accessory').prepend(snippets);
    if(htmlMode){main.querySelectorAll('.editor-accessory [data-insert],.editor-accessory [data-pair]').forEach(b=>b.remove());for(const [label,code] of [['< >','<>'],['</>','</>'],['{ }','{}'],['CSS','<style>\n\n</style>'],['JS','<script>\n\n</script>']]){const b=document.createElement('button');b.textContent=label;b.onpointerdown=e=>e.preventDefault();b.onclick=()=>insertText(code);main.querySelector('.editor-accessory').append(b);}}
    updateLineNumbers(); updateCursor();
    updateRunButton();
    renderOutput();
    updateViewport();
  }
  const syntaxKeywords = new Set('as async await break case catch class const continue debugger default delete do else export extends false finally for from function get if import in instanceof let new null of return set static super switch this throw true try typeof undefined var void while with yield'.split(' '));
  const syntaxAPIs = new Set('Alert args Calendar CalendarEvent CallbackURL Color config console Contact ContactsContainer ContactsGroup Data Date DateFormatter DatePicker Device Dictation DocumentPicker DrawContext FileManager Font Image importModule JSON Keychain LinearGradient ListWidget Location Mail Math Message module Notification Number Pasteboard Path Photos Point Promise QuickLook Rect RecurrenceRule RelativeDateTimeFormatter Reminder Request Safari Script Set SFSymbol ShareSheet Size Speech String TextField Timer UITable UITableCell UITableRow URL URLScheme UUID WebView XMLParser'.split(' '));
  let completionEnabled = true;
  try { completionEnabled = localStorage.getItem('scriptable-editor-completion-v2') !== 'off'; } catch (_) {}
  const completion = { items: [], selected: -1, start: 0, end: 0, prefix: '' };
  let completionTimer = null;
  function scheduleCompletion() { clearTimeout(completionTimer); completionTimer=setTimeout(updateCompletion,180); }
  function hideCompletion() { clearTimeout(completionTimer); completion.items = []; completion.selected = -1; document.querySelector('.completion-popup')?.remove(); document.getElementById('code-input')?.removeAttribute('aria-activedescendant'); }
  function updateCompletion() {
    const input = document.getElementById('code-input');
    if (!completionEnabled || !input || input.dataset.format==='html' || input.selectionStart !== input.selectionEnd || input.closest('.is-composing')) return hideCompletion();
    if (input.value.length > 48000) return hideCompletion();
    const before = input.value.slice(0, input.selectionStart);
    const code = before.replace(/\/\*[\s\S]*?(?:\*\/|$)|\/\/[^\n]*|"(?:\\.|[^"\\\n])*(?:"|(?=\n|$))|'(?:\\.|[^'\\\n])*(?:'|(?=\n|$))|`(?:\\.|[^`\\])*(?:`|$)/g, value => '\0'.repeat(value.length));
    const token = /(?:([A-Za-z_$][\w$]*)\.)?([A-Za-z_$][\w$]*)$/.exec(code); if (!token) return hideCompletion();
    const owner = token[1], prefix = token[2]; let candidates = [];
    if (owner) {
      let type = owner, instance = false; const variables = {};
      for (const m of code.matchAll(/\b(?:const|let|var)\s+([A-Za-z_$][\w$]*)\s*=\s*(?:await\s+)?(?:new\s+)?([A-Za-z_$][\w$]*)(?:\.([A-Za-z_$][\w$]*))?/g)) {
        const derived = { addText: 'WidgetText', addDate: 'WidgetDate', addImage: 'WidgetImage', addStack: 'WidgetStack', addTextField: 'TextField', addSecureTextField: 'TextField', addRow: 'UITableRow' }[m[3]];
        variables[m[1]] = derived || variables[m[2]] || m[2];
      }
      if (variables[owner]) { type = variables[owner]; instance = true; }
      const doc = state.docs.find(item => item.name === type);
      const members=[...(doc?.members||[]),...(type==='WebView'&&instance?(state.docs.find(d=>d.type==='android-webview-studio')?.members||[]).map(m=>'-'+m):[])];
      candidates = members.filter(member => !member.startsWith('-new ') && (instance ? !member.startsWith('+') : !member.startsWith('-'))).map(member => ({ name: member.replace(/^[+-]/, ''), detail: member.startsWith('+') || member.startsWith('-') ? L('Метод · ',"Method · ") + type : L('Свойство · ',"Property · ") + type }));
    } else if (prefix.length >= 2) candidates = [...new Set([...state.docs.map(doc => doc.name).filter(name=>/^[A-Za-z_$][\w$]*$/.test(name)), ...syntaxAPIs])].map(name => ({ name, detail: state.docs.find(doc => doc.name === name)?.description || L('Глобальный объект JavaScript',"Global object JavaScript") }));
    const matches = candidates.filter(item => item.name.toLowerCase().startsWith(prefix.toLowerCase()) && item.name !== prefix).sort((a, b) => a.name.localeCompare(b.name)).slice(0, 4);
    hideCompletion(); if (!matches.length) return;
    Object.assign(completion, { items: matches, selected: -1, start: input.selectionStart - prefix.length, end: input.selectionStart, prefix });
    const popup = document.createElement('div'); popup.className = 'completion-popup'; popup.id = 'editor-completion'; popup.setAttribute('role', 'listbox'); popup.setAttribute('aria-label', L('Варианты автодополнения',"Autocomplete suggestions"));
    matches.forEach((item, index) => { const button = document.createElement('button'); button.id = 'completion-option-' + index; button.type = 'button'; button.setAttribute('role', 'option'); button.setAttribute('aria-selected', 'false'); const name = document.createElement('strong'), detail = document.createElement('small'); name.textContent = item.name; detail.textContent = item.detail; button.append(name, detail); button.onpointerdown = event => event.preventDefault(); button.onclick = () => acceptCompletion(index); popup.appendChild(button); });
    input.parentElement.appendChild(popup);
  }
  function acceptCompletion(index) {
    const input = document.getElementById('code-input'), item = completion.items[index];
    if (!input || !item || input.selectionStart !== completion.end || input.selectionEnd !== completion.end || input.value.slice(completion.start, completion.end) !== completion.prefix) return hideCompletion();
    input.setRangeText(item.name, completion.start, completion.end, 'end'); hideCompletion(); input.focus({ preventScroll: true }); updateLineNumbers(); updateCursor(); queueSave();
  }
  function completionKey(event) {
    if (event.isComposing || !completion.items.length) return false;
    if (event.key === 'Escape') { event.preventDefault(); hideCompletion(); return true; }
    if (event.key === 'Enter' && completion.selected >= 0) { event.preventDefault(); acceptCompletion(completion.selected); return true; }
    if (event.key !== 'ArrowDown' && event.key !== 'ArrowUp') return false;
    event.preventDefault(); const length = completion.items.length; completion.selected = completion.selected < 0 ? event.key === 'ArrowDown' ? 0 : length - 1 : (completion.selected + (event.key === 'ArrowDown' ? 1 : -1) + length) % length;
    document.querySelectorAll('.completion-popup button').forEach((button, index) => { const selected = index === completion.selected; button.classList.toggle('selected', selected); button.setAttribute('aria-selected', String(selected)); });
    document.getElementById('code-input')?.setAttribute('aria-activedescendant', 'completion-option-' + completion.selected); return true;
  }
  // Plain native textarea: no duplicate DOM, tokenization, or full-document painting.
  let lineOffsets = null, editorFrame = 0, gutterKey = '', cursorKey = '';
  function invalidateEditorMetrics(){lineOffsets=null;}
  function resetEditorMetrics(){ if(editorFrame) cancelAnimationFrame(editorFrame); editorFrame=0; lineOffsets=null; gutterKey='';cursorKey=''; }
  function offsets(input){
    if(lineOffsets) return lineOffsets;
    const value=input.value, starts=[0];
    for(let pos=value.indexOf('\n');pos!==-1;pos=value.indexOf('\n',pos+1)) starts.push(pos+1);
    return lineOffsets=starts;
  }
  function queueEditorRefresh(){if(!editorFrame)editorFrame=requestAnimationFrame(()=>{editorFrame=0;updateLineNumbers(false);updateCursor();});}
  function updateLineNumbers(invalidate=true){
    const input=document.getElementById('code-input'),gutter=document.getElementById('line-number-content');
    if(!input||!gutter)return;
    if(invalidate)invalidateEditorMetrics();
    const starts=offsets(input), lineHeight=parseFloat(getComputedStyle(input).lineHeight)||24;
    const first=Math.min(starts.length-1,Math.max(0,Math.floor(input.scrollTop/lineHeight)));
    const end=Math.min(starts.length,first+Math.ceil(input.clientHeight/lineHeight)+2);
    const key=first+':'+end;
    if(key!==gutterKey){gutter.textContent=Array.from({length:end-first},(_,i)=>first+i+1).join('\n');gutterKey=key;}
    gutter.style.transform='translateY('+(first*lineHeight-input.scrollTop)+'px)';
  }
  let viewportBaseline = innerHeight, viewportWidth = innerWidth;
  function updateViewport() {
    const view = window.visualViewport, height = view && view.scale === 1 ? view.height : innerHeight;
    if (Math.abs(innerWidth - viewportWidth) > 40) { viewportWidth = innerWidth; viewportBaseline = innerHeight; }
    document.documentElement.style.setProperty('--app-height', Math.round(height) + 'px');
    const editing = document.activeElement?.id === 'code-input';
    if (!editing) viewportBaseline = Math.max(viewportBaseline, innerHeight);
    document.body.classList.toggle('keyboard-open', editing && height < viewportBaseline - 120);
    if(editing) queueEditorRefresh();
  }
  window.addEventListener('resize', updateViewport);
  window.visualViewport?.addEventListener('resize', updateViewport);
  window.visualViewport?.addEventListener('scroll', updateViewport);
  document.addEventListener('focusin', updateViewport);
  document.addEventListener('focusout', () => requestAnimationFrame(updateViewport));
  updateViewport();
  function updateCursor(){
    const input=document.getElementById('code-input'),display=document.getElementById('cursor-position');
    if(!input||!display)return;
    const starts=offsets(input),pos=input.selectionStart;
    let lo=0,hi=starts.length;while(lo+1<hi){const mid=(lo+hi)>>1;if(starts[mid]<=pos)lo=mid;else hi=mid;}
    const label=L('Стр ',"Ln ")+(lo+1)+L(', поз ',", Col ")+(pos-starts[lo]+1);
    if(label!==cursorKey){display.textContent=label;cursorKey=label;}
  }
  function insertText(text, pair) {
    const input = document.getElementById('code-input');
    if (!input) return;
    hideCompletion();
    const start = input.selectionStart;
    const end = input.selectionEnd;
    input.setRangeText(text, start, end, 'end');
    if (pair) input.selectionStart = input.selectionEnd = start + 1;
    input.focus({ preventScroll: true });
    invalidateEditorMetrics(); queueEditorRefresh(); queueSave();
  }
  function insertPair(pair) {
    const input = document.getElementById('code-input');
    if (!input) return;
    const selected = input.value.slice(input.selectionStart, input.selectionEnd);
    insertText(pair[0] + selected + pair[1], !selected);
  }
  function queueSave() {
    const status = document.getElementById('save-status');
    if (status) status.textContent = L('Сохранение…',"Saving…");
    clearTimeout(state.saveTimer);
    state.saveTimer = setTimeout(() => { const input=document.getElementById('code-input'); if(input?.closest('.is-composing')) {queueSave();return;} flushSave(); }, 1400);
  }
  function flushSave() {
    clearTimeout(state.saveTimer);
    state.saveTimer = null;
    const input = document.getElementById('code-input');
    const script = getScript(state.currentId);
    if (!input || !script) return true;
    const code=input.dataset.format==='html'?htmlCode(input.value):input.value;
    if (script.code === code) return true;
    const updated = Object.assign({}, script, { code, updatedAt: Date.now() });
    const success = saveScript(updated);
    const status = document.getElementById('save-status');
    if (success && status) status.innerHTML = L('<span class="save-dot"></span>Автосохранено',"<span class=\"save-dot\"></span>Autosaved");
    return success;
  }
  window.addEventListener('pagehide', flushSave);
  document.addEventListener('visibilitychange', () => { if (document.hidden) flushSave(); });
  function updateRunButton() {
    const button = document.getElementById('editor-run');
    if (!button) return;
    const running = Boolean(window.ScriptRunner && ScriptRunner.isRunning());
    button.classList.toggle('running', running);
    button.innerHTML = icon(running ? 'stop' : 'play') + '<span>' + (running ? L('Стоп',"Stop") : L('Запуск',"Run")) + '</span>';
    button.setAttribute('aria-label', running ? L('Остановить скрипт',"Stop script") : L('Запустить скрипт',"Run script"));
  }
  async function runCurrent() {
    if (!window.ScriptRunner) return notify(L('Движок скриптов не готов',"Script engine is not ready"));
    if (ScriptRunner.isRunning()) return notify(L('Сначала остановите текущий скрипт',"Stop the current script first"));
    if (!flushSave()) return;
    const script = getScript(state.currentId);
    if (!script) return;
    state.runId = script.id;
    state.logs = [];
    state.widget = null;
    state.preview = null;
    state.outputOpen = true;
    state.outputTab = 'console';
    state.runState = 'running';
    renderOutput();
    try {
      const promise = ScriptRunner.run(script, {
        onLog(level, values) { state.logs.push({ level, text: (Array.isArray(values) ? values : [values]).map(value => typeof value === 'string' ? value : JSON.stringify(value)).join(' '), time: new Date() }); if (state.logs.length > 500) state.logs.shift(); renderOutput(); },
        onWidget(tree, options = {}) { state.widget = tree; state.widgetFamily = options.family || 'medium'; state.outputTab = 'widget'; renderOutput(); },
        onPreview(value, format, options = {}) { state.preview = { value, format }; state.outputTab = 'preview'; renderOutput(); if (options.fullscreen) showFullscreenPreview(); },
        onState(status, message) {
          state.runState = status;
          if (status === 'error' && message && !state.logs.some(log => log.text === message)) state.logs.push({ level: 'error', text: String(message), time: new Date() });
          updateRunButton(); renderOutput();
        }
      });
      updateRunButton();
      await promise;
      if (state.runState === 'running') state.runState = 'done';
      try{
        const latest=hostSync('repo.list',{}).map(cleanScript),current=latest.find(item=>item.id===state.currentId),input=document.getElementById('code-input');
        state.scripts=latest;
        if(!current){notify(L('Коллекция обновлена скриптом',"Collection updated by script"));navigate('scripts');}
        else if(input&&(input.dataset.format==='html'?htmlCode(input.value):input.value)===script.code&&script.code!==current.code){renderEditor();}
      }catch(error){notify(L('Ошибка обновления коллекции: ',"Collection update failed: ")+error.message);}
    } catch (error) {
      state.runState = 'error';
      const message = error.message || String(error);
      if (!state.logs.some(log => log.text === message)) state.logs.push({ level: 'error', text: message, time: new Date() });
    }
    updateRunButton(); renderOutput();
  }
  function renderOutput() {
    const panel = document.getElementById('output-panel');
    if (!panel) return;
    panel.classList.toggle('output-closed', !state.outputOpen);
    document.getElementById('output-toggle').setAttribute('aria-expanded',String(state.outputOpen));
    const statuses = { idle: L('Ожидание запуска',"Waiting to run"), running: L('Выполняется',"Running"), done: L('Готово',"Done"), error: L('Ошибка выполнения',"Execution error"), stopped: L('Остановлено',"Stopped") };
    document.getElementById('output-state').textContent = statuses[state.runState] || state.runState;
    document.getElementById('output-indicator').className = 'output-indicator ' + (state.runState === 'running' ? 'running' : state.runState === 'error' ? 'error' : '');
    const tabs = [['console', L('Консоль',"Console") + (state.logs.length ? ' · ' + state.logs.length : '')]];
    if (state.widget) tabs.push(['widget', L('Виджет',"Widget")]);
    if (state.preview) tabs.push(['preview', L('Предпросмотр',"Preview")]);
    if (!tabs.some(tab => tab[0] === state.outputTab)) state.outputTab = 'console';
    const tabBar = document.getElementById('output-tabs');
    tabBar.innerHTML = tabs.map(([id, label]) => '<button class="' + (id === state.outputTab ? 'active' : '') + '" data-output-tab="' + id + '">' + label + '</button>').join('');
    tabBar.querySelectorAll('[data-output-tab]').forEach(button => button.onclick = () => { state.outputTab = button.dataset.outputTab; renderOutput(); animateScreen(document.getElementById('output-content'),'md-content-enter'); });
    const content = document.getElementById('output-content');
    content.replaceChildren();
    if (state.outputTab === 'widget') return renderWidget(content);
    if (state.outputTab === 'preview') return renderPreview(content);
    if (!state.logs.length) { const empty = document.createElement('p'); empty.className = 'console-empty'; empty.textContent = state.runState === 'running' ? L('Скрипт выполняется…',"Script running…") : state.runState === 'done' ? L('Выполнение завершено. Используйте console.log() для вывода.','Execution finished. Use console.log() for output.') : L('После запуска здесь появится вывод.\nconsole.log("Hello, Android!");',"Output will appear here after running.\nconsole.log(\"Hello, Android!\");"); content.appendChild(empty); }
    state.logs.forEach(log => {
      const row = document.createElement('div'); row.className = 'log-row log-' + (['error', 'warn', 'info'].includes(log.level) ? log.level : 'info');
      const time = document.createElement('span'); time.className = 'log-time'; time.textContent = log.time.toLocaleTimeString('ru-RU', { hour12: false });
      const body = document.createElement('span'); body.className = 'log-body'; body.textContent = log.text;
      row.append(time, body); content.appendChild(row);
    });
    content.scrollTop = content.scrollHeight;
  }
  function treeElement(node, depth) {
    if (!node || typeof node !== 'object' || depth > 20) return document.createElement('span');
    let element;
    if (node.type === 'text' || node.type === 'date') { element = document.createElement('div'); element.className = 'widget-text'; element.textContent = node.type === 'date' ? widgetDateText(node) : String(node.text || ''); }
    else if (node.type === 'spacer') { element = document.createElement('div'); element.className = 'widget-spacer'; if (Number.isFinite(node.length)) element.style.height = Math.min(300, Math.max(0, node.length)) + 'px'; else element.style.flex = '1'; }
    else if (node.type === 'image') { element = document.createElement('img'); element.className = 'widget-image'; const src = node.src || node.data || node.image; if (validImageURL(src)) element.src = src; element.alt = node.description || L('Изображение виджета',"Widget image"); element.style.objectFit = node.contentMode === 'fill' ? 'cover' : 'contain'; if (node.tintColor || node.imageTintColor) { const tint = node.tintColor || node.imageTintColor; if (/^#[a-f0-9]{3,8}$/i.test(tint) && validImageURL(src)) { const tinted = document.createElement('span'); tinted.className = 'widget-image widget-tinted-image'; tinted.style.backgroundColor = tint; tinted.style.webkitMaskImage = 'url(' + JSON.stringify(src) + ')'; tinted.style.maskImage = 'url(' + JSON.stringify(src) + ')'; element.style.opacity = '0'; tinted.appendChild(element); element = tinted; } } }
    else { element = document.createElement('div'); element.className = 'widget-stack'; if (node.layout === 'horizontal') { element.style.flexDirection = 'row'; element.style.alignItems = 'center'; } (Array.isArray(node.children) ? node.children.slice(0, 150) : []).forEach(child => element.appendChild(treeElement(child, depth + 1))); }
    const cssColor = value => typeof value === 'string' && /^(#[a-f0-9]{3,8}|rgba?\([\d.,\s]+\)|[a-z]+)$/i.test(value);
    if (cssColor(node.color)) element.style.color = node.color;
    if (cssColor(node.backgroundColor)) element.style.backgroundColor = node.backgroundColor;
    const gradient = widgetGradient(node.backgroundGradient), background = node.backgroundImage;
    if (gradient) element.style.backgroundImage = gradient;
    if (validImageURL(background)) { element.style.backgroundImage = 'url(' + JSON.stringify(background) + ')' + (gradient ? ',' + gradient : ''); element.style.backgroundSize = 'cover'; element.style.backgroundPosition = 'center'; }
    if (node.font && typeof node.font === 'object') { if (Number.isFinite(node.font.size)) element.style.fontSize = Math.min(80, Math.max(6, node.font.size)) + 'px'; if (node.font.weight) element.style.fontWeight = String(node.font.weight); if (node.font.family === 'monospace' || /mono/i.test(node.font.family || '')) element.style.fontFamily = 'var(--mono)'; }
    if (Number.isFinite(node.spacing)) element.style.gap = Math.min(100, Math.max(0, node.spacing)) + 'px';
    if (Array.isArray(node.padding) && node.padding.length === 4) { const values = node.padding.map(value => Math.min(100, Math.max(0, Number(value) || 0))); element.style.padding = [values[0], values[3], values[2], values[1]].map(value => value + 'px').join(' '); }
    const alignment = node.textAlign || node.alignment;
    if (alignment === 'center' || alignment === 'right') element.style.textAlign = alignment;
    if (Number.isFinite(node.cornerRadius)) element.style.borderRadius = Math.min(50, Math.max(0, node.cornerRadius)) + 'px';
    const size = node.type === 'image' ? node.imageSize || node.size : node.size;
    if (size && Number.isFinite(size.width) && size.width > 0) element.style.width = Math.min(700, size.width) + 'px';
    if (size && Number.isFinite(size.height) && size.height > 0) element.style.height = Math.min(700, size.height) + 'px';
    const opacity = node.type === 'image' ? node.imageOpacity : node.textOpacity;
    if (Number.isFinite(opacity)) element.style.opacity = String(Math.max(0, Math.min(1, opacity)));
    if (Number.isFinite(node.lineLimit) && node.lineLimit > 0) { element.style.display = '-webkit-box'; element.style.webkitBoxOrient = 'vertical'; element.style.webkitLineClamp = String(Math.floor(node.lineLimit)); element.style.overflow = 'hidden'; }
    if (Number.isFinite(node.borderWidth) && node.borderWidth > 0) { element.style.borderWidth = Math.min(20, node.borderWidth) + 'px'; element.style.borderStyle = 'solid'; if (cssColor(node.borderColor)) element.style.borderColor = node.borderColor; }
    if (node.type !== 'text' && node.type !== 'date' && node.type !== 'image' && ['top', 'center', 'bottom'].includes(node.alignment)) element.style.alignItems = node.alignment === 'top' ? 'flex-start' : node.alignment === 'bottom' ? 'flex-end' : 'center';
    if (node.type !== 'text' && node.type !== 'date' && Number.isFinite(node.cornerRadius)) element.style.overflow = 'hidden';
    if (typeof node.url === 'string' && node.url) { element.classList.add('widget-link'); element.setAttribute('role', 'link'); element.tabIndex = 0; element.onclick = () => hostCall('safari.open', { url: node.url }).catch(error => notify(error.message)); element.onkeydown = event => { if (event.key === 'Enter' || event.key === ' ') { event.preventDefault(); element.click(); } }; }
    return element;
  }
  function validImageURL(value) { return typeof value === 'string' && /^(data:image\/(?:png|jpeg|gif|webp);base64,|https?:\/\/)/i.test(value); }
  function widgetGradient(gradient) {
    if (!gradient || !Array.isArray(gradient.colors) || !gradient.colors.length || gradient.colors.some(c => typeof c !== 'string' || !/^#[a-f0-9]{3,8}$/i.test(c))) return '';
    const start = gradient.startPoint || { x: 0, y: 0 }, end = gradient.endPoint || { x: 0, y: 1 }, angle = Math.atan2(Number(end.x) - Number(start.x), Number(start.y) - Number(end.y)) * 180 / Math.PI;
    const stops = gradient.colors.map((c, i) => c + ' ' + (Math.max(0, Math.min(1, Number(gradient.locations?.[i] ?? i / Math.max(1, gradient.colors.length - 1)))) * 100) + '%');
    return 'linear-gradient(' + (Number.isFinite(angle) ? angle : 180) + 'deg,' + stops.join(',') + ')';
  }
  function widgetDateText(node) {
    const date = new Date(node.date); if (!Number.isFinite(date.getTime())) return String(node.text || '');
    if (node.dateStyle === 'time') return date.toLocaleTimeString(undefined, { hour: '2-digit', minute: '2-digit' });
    if (node.dateStyle === 'relative') { const seconds = (date.getTime() - Date.now()) / 1000; const [unit, divisor] = Math.abs(seconds) >= 86400 ? ['day', 86400] : Math.abs(seconds) >= 3600 ? ['hour', 3600] : Math.abs(seconds) >= 60 ? ['minute', 60] : ['second', 1]; return new Intl.RelativeTimeFormat(undefined, { numeric: 'auto' }).format(Math.round(seconds / divisor), unit); }
    if (node.dateStyle === 'timer' || node.dateStyle === 'offset') { const difference = Math.floor((Date.now() - date.getTime()) / 1000), seconds = Math.abs(difference), clock = Math.floor(seconds / 3600) + ':' + String(Math.floor(seconds % 3600 / 60)).padStart(2, '0') + ':' + String(seconds % 60).padStart(2, '0'); return (node.dateStyle === 'offset' ? difference < 0 ? '-' : '+' : '') + clock; }
    return date.toLocaleDateString();
  }
  function renderWidget(content) {
    const wrap = document.createElement('div'); wrap.className = 'widget-preview-wrap';
    const preview = treeElement(state.widget, 0); preview.classList.add('widget-preview'); preview.dataset.family = state.widgetFamily || 'medium'; wrap.appendChild(preview);
    const note = document.createElement('p'); note.className = 'widget-footnote'; note.textContent = L('После добавления можно настроить скрипт, параметры и частоту обновления.',"After adding, configure the script, parameters and refresh interval."); wrap.appendChild(note);
    if (state.widget?.homeAnimation) { note.textContent = L('Анимированный виджет рабочего стола: кадры воспроизводятся лаунчером. Здесь показан статичный резервный вид.','Animated home screen widget: frames play in the launcher. This is the static fallback preview.'); }
    const button = document.createElement('button'); button.className = 'widget-pin'; button.innerHTML = icon('widget') + L('Добавить на главный экран',"Add to home screen"); button.onclick = async () => {
      if (!native()) return notify(L('Добавляйте виджеты в Android-приложении',"Add widgets in the Android app"));
      button.disabled = true;
      try { await hostCall('widget.pin', { scriptId: state.runId, tree: state.widget, family: state.widgetFamily || 'medium' }); notify(L('Подтвердите добавление виджета в системном диалоге',"Confirm widget addition in the system dialog")); } catch (error) { notify(L('Не удалось добавить: ',"Could not add: ") + error.message); }
      button.disabled = false;
    };
    wrap.appendChild(button); content.appendChild(wrap);
  }
  function renderPreview(content) {
    const preview = state.preview;
    if (!preview) return;
    const value = preview.value;
    if (preview.format === 'html') { const iframe = document.createElement('iframe'); iframe.className = 'preview-frame'; iframe.setAttribute('sandbox', ''); iframe.setAttribute('title', L('Предпросмотр HTML',"Preview HTML")); iframe.srcdoc = String(value); content.appendChild(iframe); }
    else if (preview.format === 'image' && typeof value === 'string' && /^(data:image\/(?:png|jpeg|gif|webp);base64,|https?:\/\/)/i.test(value)) { const img = document.createElement('img'); img.className = 'preview-image'; img.src = value; img.alt = L('Предпросмотр изображения',"Image preview"); content.appendChild(img); }
    else { const pre = document.createElement('pre'); pre.className = 'preview-text'; pre.textContent = typeof value === 'string' ? value : JSON.stringify(value, null, 2); content.appendChild(pre); }
  }
  function showFullscreenPreview() {
    showModal(L('Предпросмотр',"Preview"), '<div id="fullscreen-preview-content" class="fullscreen-preview-content"></div>');
    modalRoot.querySelector('.modal')?.classList.add('fullscreen-modal');
    const content = document.getElementById('fullscreen-preview-content'); if (content) renderPreview(content);
  }
  let modalPreviousFocus = null;
  function showModal(title, body, footer) {
    if (!modalRoot.firstChild) modalPreviousFocus = document.activeElement;
    modalRoot.innerHTML = '<div class="modal-backdrop"><section class="modal" role="dialog" aria-modal="true" aria-labelledby="modal-title"><div class="modal-heading"><h2 id="modal-title">' + escape(title) + L('</h2><button class="modal-close" id="modal-close" aria-label="Закрыть">',"</h2><button class=\"modal-close\" id=\"modal-close\" aria-label=\"Close\">") + icon('close') + '</button></div>' + body + (footer ? '<div class="modal-footer">' + footer + '</div>' : '') + '</section></div>';
    const panel=modalRoot.querySelector('.modal');
    panel.classList.add(panel.querySelector('.action-list,.md-choices,.wallpaper-studio')?'md-sheet':'md-dialog');
    if(panel.classList.contains('md-sheet'))panel.insertAdjacentHTML('afterbegin','<div class="sheet-handle" aria-hidden="true"></div>');
    document.getElementById('app').inert=true;
    document.getElementById('modal-close').onclick = closeModal;
    modalRoot.querySelector('.modal-backdrop').onclick = event => { if (event.target === event.currentTarget) closeModal(); };
    const target=panel.querySelector('#modal-close'); if(target)target.focus({preventScroll:true});
  }
  function closeModal() {
    if (!modalRoot.firstChild) return;
    modalRoot.replaceChildren();
    document.getElementById('app').inert=!document.getElementById('welcome-root').hidden;
    if (modalPreviousFocus && modalPreviousFocus.isConnected) modalPreviousFocus.focus({ preventScroll: true });
  }
  document.addEventListener('keydown', event => {
    if (!modalRoot.firstChild) return;
    if (event.key === 'Escape') closeModal();
    if (event.key === 'Tab') {
      const items = Array.from(modalRoot.querySelectorAll('button,input,select,a[href]')).filter(el => !el.disabled);
      const first = items[0], last = items[items.length - 1];
      if (event.shiftKey && document.activeElement === first) { event.preventDefault(); last.focus(); }
      else if (!event.shiftKey && document.activeElement === last) { event.preventDefault(); first.focus(); }
    }
  });
  function scriptProperties(id) {
    if (!flushSave()) return;
    const existing = id ? getScript(id) : null;
    let selectedColor = existing ? existing.color : colors[0];
    let selectedIcon = existing ? existing.icon : 'code';
    let format=existing&&isHTML(existing)?'html':'js';
    showModal(existing ? L('Настройки скрипта','Script settings') : L('Новый скрипт','New script'),
      '<div class="script-props"><div class="props-preview"><span id="props-icon" class="props-icon"></span><div><strong id="props-title"></strong><small id="props-format">JavaScript · .js</small></div><span class="props-badge" id="props-badge">JS</span></div>'+
      '<div class="props-field"><label class="modal-label" for="script-name">'+L('Название скрипта','Script name')+'</label><input class="modal-input" id="script-name" maxlength="100" placeholder="'+L('Введите название','Enter a name')+'" value="'+escape(existing?existing.name:'')+'"><span class="props-count" id="props-count"></span></div>'+
      '<p class="props-section">'+L('Цвет значка','Icon color')+'</p><div class="color-grid" role="group" aria-label="'+L('Цвет','Color')+'">'+colors.map(color=>'<button type="button" class="color-swatch" data-color="'+color+'" style="--swatch:'+color+'" aria-label="'+color+'"><span>✓</span></button>').join('')+'</div>'+
      '<p class="props-section">'+L('Значок скрипта','Script icon')+'</p><div class="icon-grid" role="group" aria-label="'+L('Значок','Icon')+'">'+scriptIcons.map(symbol=>'<button type="button" class="icon-choice" data-icon="'+symbol+'" aria-label="'+symbol+'">'+icon(symbol)+'</button>').join('')+'</div></div>',
      '<button id="properties-cancel" class="secondary-button">'+L('Отмена','Cancel')+'</button><button id="properties-save" class="primary-button">'+icon(existing?'check':'plus')+(existing?L('Сохранить','Save'):L('Создать','Create'))+'</button>');
    const panel=modalRoot.querySelector('.modal'); panel.classList.add('props-dialog');
    panel.querySelector('.icon-grid').insertAdjacentHTML('beforebegin','<label class="search-wrap icon-search">'+icon('search')+'<input id="icon-search" type="search" placeholder="'+L('Поиск значков','Find icons')+'" aria-label="'+L('Поиск значков','Find icons')+'"></label>');
    panel.querySelector('#icon-search').oninput=e=>{const q=e.target.value.trim().toLowerCase();panel.querySelectorAll('[data-icon]').forEach(b=>b.hidden=!b.dataset.icon.includes(q));};
    const nameInput=document.getElementById('script-name');
    if(!existing){panel.querySelector('.props-field').insertAdjacentHTML('afterend','<div class="studio-format"><button data-format="js" type="button">'+icon('code')+'<span>JavaScript<small>.js · API</small></span></button><button data-format="html" type="button">'+icon('html')+'<span>HTML Studio<small>.html · CSS · JS</small></span></button></div>');panel.querySelectorAll('[data-format]').forEach(b=>b.onclick=()=>{format=b.dataset.format;selectedIcon=format==='html'?'html':'code';updatePreview(true);});}
    function updatePreview(animated=false){
      const badge=document.getElementById('props-icon');badge.style.backgroundColor=selectedColor;if(badge.dataset.symbol!==selectedIcon){badge.dataset.symbol=selectedIcon;badge.innerHTML=icon(selectedIcon);}
      document.getElementById('props-title').textContent=nameInput.value.trim()||L('Новый скрипт','New script');
      document.getElementById('props-format').textContent=format==='html'?'HTML · CSS · JS':'JavaScript · .js';document.getElementById('props-badge').textContent=format.toUpperCase();panel.querySelectorAll('[data-format]').forEach(b=>{b.classList.toggle('selected',b.dataset.format===format);b.setAttribute('aria-pressed',String(b.dataset.format===format));});
      document.getElementById('props-count').textContent=nameInput.value.length+' / 100';
      panel.querySelectorAll('[data-color],[data-icon]').forEach(el=>{const selected=el.dataset.color===selectedColor||el.dataset.icon===selectedIcon;el.classList.toggle('selected',selected);el.setAttribute('aria-pressed',String(selected));});
      if(animated && state.settings.motion!==false && !themeMotion.matches)badge.animate([{transform:'scale(.82) rotate(-8deg)'},{transform:'scale(1.08) rotate(3deg)'},{transform:'scale(1)'}],{duration:300,easing:'cubic-bezier(.2,0,0,1)'});
    }
    nameInput.addEventListener('input',()=>updatePreview());
    panel.querySelectorAll('[data-color]').forEach(button=>button.onclick=()=>{selectedColor=button.dataset.color;updatePreview(true);});
    panel.querySelector('.color-grid').insertAdjacentHTML('afterend','<div class="custom-color"><label>'+L('Свой цвет значка','Custom icon color')+'<input id="script-color-hex" class="modal-input" maxlength="7" value="'+escape(selectedColor)+'" aria-label="HEX"></label><button id="script-color-apply" type="button" class="secondary-button">'+L('Применить','Apply')+'</button></div>');
    const hexField=panel.querySelector('#script-color-hex');panel.querySelector('#script-color-apply').onclick=()=>{const v=hexField.value.trim().toLowerCase();if(!validHex(v)){hexField.setAttribute('aria-invalid','true');return notify(L('Введите #RRGGBB','Enter #RRGGBB'));}hexField.removeAttribute('aria-invalid');selectedColor=v;updatePreview(true);};panel.querySelectorAll('[data-color]').forEach(b=>b.addEventListener('click',()=>{hexField.value=b.dataset.color;}));
    panel.querySelectorAll('[data-icon]').forEach(button=>button.onclick=()=>{selectedIcon=button.dataset.icon;updatePreview(true);});
    updatePreview();
    document.getElementById('properties-cancel').onclick=closeModal;
    const commit = () => {
      const name = document.getElementById('script-name').value.trim();
      if (!name) { document.getElementById('script-name').focus(); return notify(L('Введите название скрипта',"Enter a script name")); }
      const script = existing ? Object.assign({}, existing, { name, color: selectedColor, icon: selectedIcon, updatedAt: Date.now() }) : { id: uniqueId(), name, color: selectedColor, icon: selectedIcon, updatedAt: Date.now(), code: format==='html'?htmlCode(HTML_START):'// ' + name.replace(/[\r\n]/g, ' ') + L('\n// Напишите свой первый скрипт, затем нажмите Запуск.\n\nconsole.log("Привет, Android!");\n',"\n// Write your first script, then tap Run.\n\nconsole.log(\"Hello, Android!\");\n") };
      if (saveScript(script)) { closeModal(); if (!existing) openScript(script.id); else if (state.currentId) { document.getElementById('editor-name').textContent = script.name; } else renderScripts(); }
    };
    document.getElementById('properties-save').onclick = commit;
    document.getElementById('script-name').onkeydown = event => { if (event.key === 'Enter') commit(); };
  }
  const studioSnippets = [["html", "HTML", "<section>\n  <h2>Привет!</h2>\n</section>", "const view = new WebView();\nawait view.loadHTML(\"<h1>Привет!</h1>\");\nawait view.present();"], ["image", "Фото / Image", "<img src=\"https://example.com/photo.jpg\" alt=\"Photo\" style=\"max-width:100%\">", "await view.loadMedia(\"https://example.com/photo.jpg\", {type:\"image\"});"], ["gif", "GIF", "<img src=\"https://example.com/animation.gif\" alt=\"GIF\" style=\"max-width:100%\">", "await view.loadMedia(\"https://example.com/animation.gif\", {type:\"image\"});"], ["video", "Видео / Video", "<video src=\"https://example.com/video.mp4\" controls autoplay muted loop playsinline style=\"max-width:100%\"></video>", "await view.loadMedia(\"https://example.com/video.mp4\", {autoplay:true,muted:true,loop:true});"], ["music", "Аудио / Audio", "<audio src=\"https://example.com/audio.mp3\" controls></audio>", "await view.loadMedia(\"https://example.com/audio.mp3\", {type:\"audio\"});"], ["svg", "SVG", "<svg viewBox=\"0 0 100 100\" width=\"100\"><circle cx=\"50\" cy=\"50\" r=\"40\" fill=\"#6750a4\"/></svg>", "await view.loadHTML(`<svg viewBox=\"0 0 100 100\" width=\"100\"><circle cx=\"50\" cy=\"50\" r=\"40\" fill=\"#6750a4\"/></svg>`);"], ["motion", "CSS Motion", "<style>@keyframes pop{from{transform:scale(.8);opacity:0}to{transform:scale(1);opacity:1}} .animated{animation:pop .35s cubic-bezier(.2,0,0,1)}</style>\n<div class=\"animated\">Motion</div>", "await view.setCSS(\"@keyframes pop{from{opacity:0}to{opacity:1}} body{animation:pop .35s}\");"], ["terminal", "JavaScript", "<script>\n  console.log(\"HTML Studio\");\n</script>", "console.log(await view.evaluateJavaScript(\"document.title\"));"]];
  studioSnippets.push(["html", "Полный экран / Full screen", null, "await view.presentFullScreen();"]);
  studioSnippets.push(["motion", "Matrix Rain · Live Widget", null, "await LiveWidget.showPreset(\"matrix\", {width:240,height:240,fps:60});"], ["html", "WebView · Live Widget", null, "await view.presentLiveWidget({width:240,height:240});"]);
  function snippetMenu(){ const input=document.getElementById('code-input');if(!input)return; const start=input.selectionStart,end=input.selectionEnd; const html=input.dataset.format==='html';hideCompletion();showModal(L('Вставить код','Insert snippet'),'<p class="small-note">'+L('Замените example.com своей ссылкой. В JS-вставках используется переменная view.','Replace example.com with your URL. JS snippets use the view variable.')+'</p><div class="studio-snippets">'+studioSnippets.map(([symbol,label,htmlCode],i)=>html&&htmlCode===null?'':'<button data-snippet="'+i+'">'+icon(symbol)+'<span>'+escape(label)+'</span>'+icon('plus')+'</button>').join('')+'</div>');modalRoot.querySelectorAll('[data-snippet]').forEach(b=>b.onclick=()=>{const entry=studioSnippets[Number(b.dataset.snippet)];closeModal();input.setSelectionRange(start,end);insertText(entry[html?2:3]);}); }
  function editorSettings(){
    if(!flushSave())return;
    hideCompletion();
    showModal(L('Настройки редактора','Editor settings'),'<div class="md-choices editor-quick"><p class="props-section">'+L('Размер шрифта','Font size')+'</p><div class="font-step"><button id="font-minus" class="secondary-button" aria-label="−">−</button><strong id="font-readout">'+state.settings.fontSize+' px</strong><button id="font-plus" class="secondary-button" aria-label="+">+</button></div><label class="settings-row">'+icon('code')+'<span class="settings-row-label">'+L('Автодополнение','Autocomplete')+'</span><input id="quick-completion" class="setting-switch" type="checkbox" '+(completionEnabled?'checked':'')+'></label><label class="settings-row">'+icon('spark')+'<span class="settings-row-label">'+L('Анимации интерфейса','Interface animations')+'</span><input id="quick-motion" class="setting-switch" type="checkbox" '+(state.settings.motion!==false?'checked':'')+'></label><p class="small-note">'+L('Настройки применяются ко всем скриптам.','These settings apply to all scripts.')+'</p></div>','<button id="quick-done" class="primary-button">'+L('Готово','Done')+'</button>');
    function size(n){const value=Math.max(10,Math.min(24,state.settings.fontSize+n));if(setSettings({fontSize:value})){document.getElementById('font-readout').textContent=value+' px';resetEditorMetrics();queueEditorRefresh();}}
    document.getElementById('font-minus').onclick=()=>size(-1);document.getElementById('font-plus').onclick=()=>size(1);
    document.getElementById('quick-completion').onchange=e=>{completionEnabled=e.target.checked;try{localStorage.setItem('scriptable-editor-completion-v2',completionEnabled?'on':'off');}catch(_){}if(!completionEnabled)hideCompletion();};
    document.getElementById('quick-motion').onchange=e=>{if(!setSettings({motion:e.target.checked}))e.target.checked=state.settings.motion!==false;};
    const lineRow=document.createElement('label');lineRow.className='settings-row';lineRow.innerHTML=icon('file')+'<span class="settings-row-label">'+L('Номера строк','Line numbers')+'</span><input type="checkbox" class="setting-switch" '+(state.settings.lineNumbers!==false?'checked':'')+'>';modalRoot.querySelector('.editor-quick').append(lineRow);lineRow.querySelector('input').onchange=e=>{if(setSettings({lineNumbers:e.target.checked}))main.querySelector('.line-numbers').hidden=!e.target.checked;};
    document.getElementById('quick-done').onclick=closeModal;
  }
  function scriptMenu(id) {
    flushSave();
    const script = getScript(id);
    if (!script) return;
    showModal(script.name, '<div class="action-list"><button id="action-edit">' + icon('edit') + L('Название, цвет и значок</button><button id="action-copy">',"Name, color and icon</button><button id=\"action-copy\">") + icon('copy') + L('Дублировать скрипт</button><button id="action-export">',"Duplicate script</button><button id=\"action-export\">") + icon('upload') + L('Экспортировать .js</button><button id="action-delete" class="danger">',"Export .js</button><button id=\"action-delete\" class=\"danger\">") + icon('trash') + L('Удалить скрипт</button></div>',"Delete script</button></div>"));
    document.getElementById('action-edit').onclick = () => scriptProperties(id);
    document.getElementById('action-copy').onclick = () => {
      const copy = Object.assign({}, script, { id: uniqueId(), name: uniqueName(script.name + L(' — копия'," — copy")), updatedAt: Date.now() });
      if (saveScript(copy)) { closeModal(); notify(L('Скрипт скопирован',"Script copied")); openScript(copy.id); }
    };
    document.getElementById('action-export').onclick = () => { closeModal(); exportScript(id); };
    if(isHTML(script)){const b=document.createElement('button');b.innerHTML=icon('html')+L('Экспортировать .html','Export .html');document.getElementById('action-export').after(b);b.onclick=()=>{closeModal();exportScript(id,true);};}
    if(isHTML(script)){const b=document.createElement('button');b.innerHTML=icon('motion')+L('Установить как живые обои','Use as live wallpaper');document.getElementById('action-delete').before(b);b.onclick=()=>wallpaperStudio(id);const w=document.createElement('button');w.innerHTML=icon('motion')+L('Открыть живой виджет','Open live widget');document.getElementById('action-delete').before(w);w.onclick=()=>liveWidgetStudio(id);}
    document.getElementById('action-delete').onclick = () => confirmDelete(id);
  }
  function confirmDelete(id) {
    const script = getScript(id);
    if (!script) return;
    showModal(L('Удалить скрипт?',"Delete script?"), '<p class="modal-copy">«' + escape(script.name) + L('» будет удалён с устройства. Перед удалением можно экспортировать файл.</p>',"» will be deleted from the device. You can export it before deleting.</p>"), L('<button id="delete-cancel" class="secondary-button">Оставить</button><button id="delete-confirm" class="danger-button">Удалить</button>',"<button id=\"delete-cancel\" class=\"secondary-button\">Keep</button><button id=\"delete-confirm\" class=\"danger-button\">Delete</button>"));
    document.getElementById('delete-cancel').onclick = closeModal;
    document.getElementById('delete-confirm').onclick = () => {
      try {
        if (state.runId === id && window.ScriptRunner && ScriptRunner.isRunning()) ScriptRunner.stop();
        hostSync('repo.delete', { id });
        state.scripts = state.scripts.filter(item => item.id !== id);
        closeModal();
        if (state.currentId === id) navigate('scripts'); else render();
        notify(L('Скрипт удалён',"Script deleted"));
      } catch (error) { notify(L('Ошибка удаления: ',"Delete failed: ") + error.message); }
    };
  }
  async function importScript() {
    try {
      const imported = await hostCall('repo.import', {});
      if (!imported) return;
      if(imported.format==='html'){imported.code=htmlCode(imported.code);imported.icon='html';}
      const script = cleanScript(Object.assign({}, imported, { id: imported.id||uniqueId(), name: uniqueName(imported.name || L('Импортированный скрипт',"Imported script")), updatedAt: Date.now() }));
      if (saveScript(script)) { notify(L('Импорт завершён. Нажмите запуск.',"Import complete. Tap Run.")); openScript(script.id); }
    } catch (error) {
      if (native()) return notify(L('Ошибка импорта: ',"Import failed: ") + error.message);
      browserImport();
    }
  }
  function browserImport() {
    const input = document.createElement('input'); input.type = 'file'; input.accept = '.js,.mjs,.txt,.html,.htm,text/html,text/javascript,application/javascript,text/plain';
    input.onchange = async () => {
      const file = input.files[0]; if (!file) return;
      if (file.size > 1024 * 1024) return notify(L('Выберите скрипт размером до 1 МБ',"Choose a script up to 1 MB"));
      try {
        const html=/\.html?$/i.test(file.name)||file.type==='text/html';const raw=await file.text();const code=html?htmlCode(raw):raw;
        const script = cleanScript({ id: uniqueId(), name: uniqueName(file.name.replace(/\.(?:m?js|txt|html?)$/i, '')), code, color: colors[0], icon: html?'html':'code', updatedAt: Date.now() });
        if (saveScript(script)) { notify(L('Импорт завершён',"Import complete")); openScript(script.id); }
      } catch (error) { notify(L('Ошибка импорта: ',"Import failed: ") + error.message); }
    };
    input.click();
  }
  async function exportScript(id, html=false) {
    flushSave();
    const script = getScript(id); if (!script) return;
    try { const result = await hostCall('repo.export', { id, html, content:html?htmlSource(script.code):undefined }); if (result !== false) notify(L('Скрипт экспортирован',"Script exported")); }
    catch (error) {
      if (native()) return notify(L('Ошибка экспорта: ',"Export failed: ") + error.message);
      const url = URL.createObjectURL(new Blob([html?htmlSource(script.code):script.code], { type: html?'text/html;charset=utf-8':'application/javascript;charset=utf-8' }));
      const anchor = document.createElement('a'); anchor.href = url; anchor.download = script.name.replace(/[\\/:*?"<>|]/g, '_') + (html?'.html':'.js'); anchor.click(); setTimeout(() => URL.revokeObjectURL(url), 5000); notify(L('JavaScript-файл скачан',"JavaScript file downloaded"));
    }
  }
  window.__openScript = (id, run, options={}) => {
    try{state.scripts=hostSync('repo.list',{}).map(cleanScript);}catch(error){notify(error.message);return false;}
    if(run&&window.ScriptRunner?.isRunning())ScriptRunner.stop();
    const opened=openScript(String(id),Boolean(run));if(opened&&options.settings)scriptMenu(String(id));return opened;
  };
  window.__goBack = () => {
    if (welcomeStep !== null) { if (welcomeStep > 0) showWelcome(welcomeStep - 1); else finishWelcome(); return true; }
    if (modalRoot.firstChild) { closeModal(); return true; }
    if (state.currentId) { navigate('scripts'); return true; }
    if (state.tab !== 'scripts') { navigate('scripts'); return true; }
    return false;
  };
  const welcomeRoot = document.getElementById('welcome-root');
  let welcomeStep = null;
  function animateScreen(el, cls) { if (!el || state.settings.motion === false || themeMotion.matches) return; el.classList.remove(cls); el.classList.add(cls); el.addEventListener('animationend', () => el.classList.remove(cls), {once:true}); }
  const themeOptions = () => [['auto', L('Системная','System'),'device'],['light', L('Светлая','Light'),'sun'],['dark', L('Тёмная','Dark'),'moon'],['amoled','AMOLED','moon']];
  const languageOptions = () => [['ru','Русский','globe'],['en','English','globe']];
  function choices(options, selected, group) {
    return '<div class="md-choices" role="group" aria-label="'+escape(group)+'">'+options.map(([value,label,symbol])=>'<button type="button" class="md-choice'+(selected===value?' selected':'')+'" data-choice="'+escape(value)+'" aria-pressed="'+(selected===value)+'">'+icon(symbol)+'<span>'+escape(label)+'</span><span class="choice-check">'+(selected===value?'✓':'')+'</span></button>').join('')+'</div>';
  }
  function finishWelcome() {
    if (!setSettings({welcome5:true})) return;
    welcomeStep=null; welcomeRoot.hidden=true; welcomeRoot.replaceChildren(); document.getElementById('app').inert=false;
    navRender(); render(); animateScreen(main.firstElementChild,'page-enter');
  }
  function showWelcome(step) {
    welcomeStep=step; welcomeRoot.hidden=false; document.getElementById('app').inert=true;
    const titles=[L('Добро пожаловать!','Welcome!'),L('Ваш стиль','Your style'),L('Всё готово','Ready to go')];
    const notes=[L('Выберите язык интерфейса Scriptable.','Choose your Scriptable interface language.'),L('Выберите тему и цвет. Всё можно изменить позже.','Choose a theme and color. You can change them later.'),L('Удобная рабочая область, быстрый редактор и виджеты.','A spacious workspace, fast editor and widgets.')];
    let body=step===0?choices(languageOptions(),state.settings.language,L('Язык','Language')):step===1?choices(themeOptions(),state.settings.theme,L('Тема','Theme'))+'<div class="welcome-colors">'+paletteMarkup()+'</div>':'<div class="welcome-features">'+[['code',L('Редактор JavaScript','JavaScript editor')],['widget',L('Виджеты и автоматизация','Widgets and automation')],['spark',L('Material 3 Expressive · Monet','Material 3 Expressive · Monet')]].map(([i,t])=>'<div>'+icon(i)+'<span>'+escape(t)+'</span></div>').join('')+'</div><label class="settings-row welcome-motion"><span class="settings-row-label">'+L('Анимации','Animations')+'</span><input class="setting-switch" id="welcome-motion" type="checkbox" '+(state.settings.motion!==false?'checked':'')+'></label>';
    welcomeRoot.innerHTML='<section class="welcome-screen" role="dialog" aria-modal="true" aria-labelledby="welcome-title"><header class="welcome-top"><span class="welcome-brand"><span class="md-brand-icon">'+icon('code')+'</span>Scriptable</span><button id="welcome-skip" class="text-button">'+L('Пропустить','Skip')+'</button></header><div class="welcome-progress" aria-label="'+(step+1)+'/3">'+[0,1,2].map(i=>'<span class="'+(i<=step?'done':'')+'"></span>').join('')+'</div><div class="welcome-content"><div class="welcome-emblem">'+icon(['globe','sun','spark'][step])+'</div><h1 id="welcome-title">'+titles[step]+'</h1><p>'+notes[step]+'</p>'+body+'</div><footer class="welcome-footer">'+(step?'<button id="welcome-back" class="secondary-button">'+icon('back')+L('Назад','Back')+'</button>':'<span></span>')+'<button id="welcome-next" class="primary-button">'+(step===2?L('Начать','Get started'):L('Далее','Continue'))+icon('arrow')+'</button></footer></section>';
    document.getElementById('welcome-skip').onclick=finishWelcome;
    document.getElementById('welcome-next').onclick=()=>step===2?finishWelcome():showWelcome(step+1);
    if(step)document.getElementById('welcome-back').onclick=()=>showWelcome(step-1);
    welcomeRoot.querySelectorAll('[data-choice]').forEach(b=>b.onclick=()=>{if(setSettings(step===0?{language:b.dataset.choice}:{theme:b.dataset.choice}))showWelcome(step);});
    bindPalette(welcomeRoot,()=>showWelcome(step));
    const motion=document.getElementById('welcome-motion');if(motion)motion.onchange=()=>setSettings({motion:motion.checked});
    animateScreen(welcomeRoot.querySelector('.welcome-content'),'page-enter');
  }
  const palette=[['#6750a4','Лаванда','Lavender'],['#006a60','Мята','Mint'],['#435cba','Океан','Ocean'],['#a34b79','Роза','Rose'],['#9c4600','Персик','Peach'],['#476a30','Лес','Forest'],['#a32a40','Коралл','Coral'],['#795c00','Янтарь','Amber'],['#52636f','Графит','Graphite'],['#00769a','Лёд','Ice'],['#713b99','Орхидея','Orchid'],['#006d40','Изумруд','Emerald']];
  function paletteMarkup(){return '<div class="monet-palette"><h3>'+L('Цветовая схема','Color scheme')+'</h3><p class="palette-caption">'+L('Цвета системы или собственная палитра','System colors or a personal palette')+'</p><button type="button" class="system-color-option" data-monet-auto aria-pressed="false"><span class="system-color-dot"></span><span><strong>'+L('Динамические цвета','Dynamic colors')+'</strong><small>'+L('Monet · из обоев Android','Monet · from Android wallpaper')+'</small></span><span class="palette-check">✓</span></button><div class="md-palette" role="group" aria-label="'+L('Цвет интерфейса','Accent color')+'">'+palette.map(([c,ru,en])=>'<button type="button" class="md-swatch" data-seed="'+c+'" style="--swatch:'+c+'" aria-label="'+L(ru,en)+'" aria-pressed="false"><span class="palette-disc"><i></i><i></i><i></i><b>✓</b></span><small>'+L(ru,en)+'</small></button>').join('')+'</div><div class="custom-color"><label>'+L('Свой цвет (HEX)','Custom color (HEX)')+'<input class="modal-input hex-color" maxlength="7" spellcheck="false" value="'+escape(validHex(state.settings.accent)?state.settings.accent:'#6750a4')+'" aria-label="HEX"></label><button type="button" class="primary-button apply-hex">'+L('Применить','Apply')+'</button></div><div class="palette-live"><span>'+L('Предпросмотр темы','Theme preview')+'</span><div><i></i><i></i><i></i><i></i></div><span class="preview-action">'+L('Кнопка','Button')+'</span></div></div>';}
  function bindPalette(root,refresh){root.querySelectorAll('[data-seed]').forEach(b=>b.onclick=()=>{if(setSettings({accent:b.dataset.seed,monet:false}))refresh();});root.querySelectorAll('[data-monet-auto]').forEach(b=>b.onclick=()=>{if(systemSeed()&&setSettings({monet:true}))refresh();});root.querySelectorAll('.apply-hex').forEach(b=>{const field=b.parentElement.querySelector('.hex-color');const apply=()=>{const value=field.value.trim().toLowerCase();if(!validHex(value)){field.setAttribute('aria-invalid','true');notify(L('Введите цвет в формате #RRGGBB','Enter a color as #RRGGBB'));return;}if(setSettings({accent:value,monet:false}))refresh();};b.onclick=apply;field.onkeydown=e=>{if(e.key==='Enter'){e.preventDefault();apply();}};field.oninput=()=>field.removeAttribute('aria-invalid');});updateMonetControls();}
  function enhanceSettings(appearance) {
    const theme=document.getElementById('theme-setting'); const font=document.getElementById('font-setting');
    function chooser(select,options,label){
      select.hidden=true; const btn=document.createElement('button');btn.className='setting-value';btn.type='button';btn.innerHTML=escape(select.selectedOptions[0]?.textContent||'')+icon('down');select.after(btn);
      btn.onclick=()=>{showModal(label,choices(options,select.value,label));modalRoot.querySelectorAll('[data-choice]').forEach(b=>b.onclick=()=>{select.value=b.dataset.choice;select.dispatchEvent(new Event('change'));btn.innerHTML=escape(select.selectedOptions[0]?.textContent||'')+icon('down');closeModal();});};
    }
    chooser(theme,themeOptions(),L('Тема','Theme'));
    chooser(font,Array.from(font.options).map(o=>[o.value,o.textContent,'font']),L('Размер шрифта','Editor font size'));
    appearance.insertAdjacentHTML('afterbegin','<div class="settings-row">'+icon('globe')+'<span class="settings-row-label">'+L('Язык интерфейса','Interface language')+'</span><button id="language-setting" class="setting-value">'+(state.settings.language==='en'?'English':'Русский')+icon('down')+'</button></div>');
    document.getElementById('language-setting').onclick=()=>{showModal(L('Язык интерфейса','Interface language'),choices(languageOptions(),state.settings.language,L('Язык','Language')));modalRoot.querySelectorAll('[data-choice]').forEach(b=>b.onclick=()=>{if(setSettings({language:b.dataset.choice})){closeModal();navRender();renderSettings();animateScreen(main.firstElementChild,'page-enter');}});};
    appearance.insertAdjacentHTML('beforeend','<div class="settings-row md-palette-row">'+paletteMarkup()+'</div><label class="settings-row">'+icon('spark')+'<span class="settings-row-label">'+L('Анимации Expressive','Expressive animations')+'<small>'+L('Переходы и отклик на нажатия','Transitions and touch feedback')+'</small></span><input class="setting-switch" id="motion-setting" type="checkbox" '+(state.settings.motion!==false?'checked':'')+'></label><div class="settings-row">'+icon('device')+'<span class="settings-row-label">'+L('Мастер первого запуска','Welcome setup')+'</span><button id="welcome-again">'+L('Открыть','Open')+'</button></div>');
    bindPalette(appearance,renderSettings);document.getElementById('motion-setting').onchange=e=>setSettings({motion:e.target.checked});document.getElementById('welcome-again').onclick=()=>showWelcome(0);
  }
  document.addEventListener('pointerdown',e=>{if(state.settings.motion===false||window.matchMedia('(prefers-reduced-motion: reduce)').matches)return;const b=e.target.closest('button');if(!b||b.disabled||b.closest('.completion-popup'))return;const r=b.getBoundingClientRect();const wave=document.createElement('span');wave.className='md-ripple';const d=Math.max(r.width,r.height)*2;wave.style.cssText='width:'+d+'px;height:'+d+'px;left:'+(e.clientX-r.left-d/2)+'px;top:'+(e.clientY-r.top-d/2)+'px';b.append(wave);wave.addEventListener('animationend',()=>wave.remove(),{once:true});setTimeout(()=>wave.remove(),650);},{passive:true});
  async function init() {
    main.innerHTML = L('<div class="loading">Загрузка…</div>',"<div class=\"loading\">Loading…</div>");
    try {
      if (window.Host && Host.ready) await Host.ready;
      const bootstrap = hostSync('bootstrap', {});
      state.scripts = (bootstrap.scripts || []).map(cleanScript);
      state.settings = Object.assign(state.settings, bootstrap.settings || {});
      delete state.settings.compact;
      if (!['ru','en'].includes(state.settings.language)) state.settings.language='ru';
      if (!['auto', 'light', 'dark', 'amoled'].includes(state.settings.theme)) state.settings.theme = 'auto';
      state.settings.fontSize = Math.min(24, Math.max(10, Number(state.settings.fontSize) || 13));
      state.device = bootstrap.device || {};
      const results = await Promise.allSettled([fetch('examples.json').then(res => { if (!res.ok) throw new Error(L('Не удалось загрузить примеры',"Could not load examples")); return res.json(); }), fetch('docs.json').then(res => { if (!res.ok) throw new Error(L('Не удалось загрузить документацию',"Could not load documentation")); return res.json(); }), fetch('ios-examples.json').then(res => {if(!res.ok)throw Error('iOS examples unavailable');return res.json();})]);
      if (results[0].status === 'fulfilled' && Array.isArray(results[0].value)) state.examples = results[0].value;
      if (results[1].status === 'fulfilled' && Array.isArray(results[1].value)) state.docs = results[1].value;
      if (results[2].status === 'fulfilled' && Array.isArray(results[2].value)) state.examples.push(...results[2].value);
      applySettings(); navRender(); render();
      window.__appReady = true;
      if (bootstrap.openScriptId) openScript(bootstrap.openScriptId, Boolean(bootstrap.runScript));
      else if (!state.settings.welcome5) showWelcome(0);
      hostCall('ui.ready', {}).catch(() => {});
    } catch (error) { main.innerHTML = L('<div class="error-box">Не удалось открыть рабочую область: ',"<div class=\"error-box\">Could not open workspace: ") + escape(error.message) + L('<br>Закройте и снова откройте приложение.</div>',"<br>Close and reopen the app.</div>"); }
  }
  init();
})();


