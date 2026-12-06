(function () {
  "use strict";

  var CFG = window.SITE_CONFIG || {};
  var LANGS = { en: { label: "English", dir: "ltr" }, ar: { label: "العربية", dir: "rtl" }, ur: { label: "اردو", dir: "rtl" } };
  var page = document.documentElement.getAttribute("data-page") || "home";
  var onHome = page === "home";

  function store(key, value) {
    try {
      if (value === undefined) return localStorage.getItem(key);
      localStorage.setItem(key, value);
    } catch (e) { return null; }
  }

  function initialLang() {
    var fromUrl = new URLSearchParams(location.search).get("lang");
    if (fromUrl && LANGS[fromUrl]) return fromUrl;
    var saved = store("lang");
    if (saved && LANGS[saved]) return saved;
    return "ar";
  }

  /* ---------- Icons ---------- */
  var SVG = {
    sun: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="12" cy="12" r="4.5"/><path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4"/></svg>',
    moon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linejoin="round"><path d="M20 14.5A8 8 0 0 1 9.5 4a8 8 0 1 0 10.5 10.5z"/></svg>',
    menu: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M4 7h16M4 12h16M4 17h16"/></svg>',
    mail: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linejoin="round"><rect x="3" y="5" width="18" height="14" rx="2"/><path d="m3 7 9 6 9-6"/></svg>',
    play: '<svg viewBox="0 0 24 24"><path fill="#34A853" d="M3.6 1.8 13.8 12 3.6 22.2c-.4-.2-.6-.7-.6-1.2V3c0-.5.2-1 .6-1.2z"/><path fill="#FBBC04" d="m17.3 8.5-3.5 3.5 3.5 3.5 4-2.3c.9-.5.9-1.9 0-2.4z"/><path fill="#4285F4" d="M3.6 1.8c.3-.2.8-.2 1.2 0l12.5 6.7-3.5 3.5z"/><path fill="#EA4335" d="m13.8 12 3.5 3.5-12.5 6.7c-.4.2-.9.2-1.2 0z"/></svg>',
    phone: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><rect x="6" y="2" width="12" height="20" rx="3"/><path d="M10.5 18.5h3"/></svg>',
  };

  /* ---------- Shared chrome ---------- */
  function href(anchor) { return onHome ? anchor : "/" + anchor; }

  function renderHeader() {
    var el = document.getElementById("site-header");
    if (!el) return;
    var opts = Object.keys(LANGS).map(function (k) { return '<option value="' + k + '">' + LANGS[k].label + "</option>"; }).join("");
    el.className = "site-header";
    el.innerHTML =
      '<a class="skip-link" href="#main" data-i18n="skip"></a>' +
      '<div class="container">' +
      '<a class="brand" href="/"><img src="/assets/img/logo.svg" alt="" width="36" height="36"><span data-i18n="brand"></span></a>' +
      '<nav class="nav" id="nav">' +
      '<a href="' + href("#features") + '" data-i18n="nav.features"></a>' +
      '<a href="' + href("#faq") + '" data-i18n="nav.faq"></a>' +
      '<a href="' + href("#contact") + '" data-i18n="nav.contact"></a>' +
      '<a href="/privacy" data-i18n="nav.privacy"></a>' +
      "</nav>" +
      '<div class="header-tools">' +
      '<select class="lang-select" id="lang-select" data-i18n-attr="aria-label:lang.label">' + opts + "</select>" +
      '<button class="icon-btn" id="theme-btn" type="button" data-i18n-attr="aria-label:theme.toggle"></button>' +
      '<button class="icon-btn menu-btn" id="menu-btn" type="button" aria-controls="nav" aria-expanded="false" data-i18n-attr="aria-label:nav.menu">' + SVG.menu + "</button>" +
      "</div></div>";

    document.getElementById("lang-select").addEventListener("change", function (e) { setLang(e.target.value, true); });
    document.getElementById("theme-btn").addEventListener("click", toggleTheme);
    var nav = document.getElementById("nav");
    var menuBtn = document.getElementById("menu-btn");
    menuBtn.addEventListener("click", function () {
      var open = nav.classList.toggle("open");
      menuBtn.setAttribute("aria-expanded", String(open));
    });
    nav.addEventListener("click", function (e) {
      if (e.target.tagName === "A") { nav.classList.remove("open"); menuBtn.setAttribute("aria-expanded", "false"); }
    });
  }

  function renderFooter() {
    var el = document.getElementById("site-footer");
    if (!el) return;
    el.className = "site-footer";
    el.innerHTML =
      '<div class="container">' +
      '<a class="brand" href="/"><img src="/assets/img/logo.svg" alt="" width="32" height="32"><span data-i18n="brand"></span></a>' +
      "<nav>" +
      '<a href="/privacy" data-i18n="footer.privacy"></a>' +
      '<a href="/terms" data-i18n="footer.terms"></a>' +
      '<a href="' + href("#contact") + '" data-i18n="footer.contact"></a>' +
      '<a data-play target="_blank" rel="noopener">Google Play</a>' +
      (CFG.gaMeasurementId ? '<a href="#" id="cookie-settings" data-i18n="footer.cookies"></a>' : "") +
      "</nav>" +
      '<div>© ' + new Date().getFullYear() + ' <span data-i18n="brand"></span>. <span data-i18n="footer.rights"></span></div>' +
      "</div>";
  }

  function renderStoreBadges() {
    document.querySelectorAll("[data-stores]").forEach(function (row) {
      var apple = CFG.appStoreUrl
        ? '<a class="store-badge" href="' + CFG.appStoreUrl + '" target="_blank" rel="noopener">' + SVG.phone +
          '<span><small data-i18n="store.apple.small"></small><strong data-i18n="store.apple.big"></strong></span></a>'
        : '<span class="store-badge soon" aria-disabled="true">' + SVG.phone +
          '<span><small data-i18n="store.apple.small"></small><strong data-i18n="store.apple.big"></strong></span>' +
          '<span class="soon-tag" data-i18n="store.soon"></span></span>';
      row.innerHTML =
        '<a class="store-badge" data-play target="_blank" rel="noopener">' + SVG.play +
        '<span><small data-i18n="store.play.small"></small><strong data-i18n="store.play.big"></strong></span></a>' + apple;
    });
  }

  // Eight-pointed star lattice, matching presentation/components/StarPattern.kt.
  var starSeq = 0;
  function starPatternSvg() {
    var id = "stars" + (++starSeq);
    var r = 13.6, s = 9.62, c = 3.8;
    function star(x, y) {
      return '<path d="M' + (x + r) + " " + y + "L" + x + " " + (y + r) + "L" + (x - r) + " " + y + "L" + x + " " + (y - r) + 'Z"/>' +
        '<rect x="' + (x - s) + '" y="' + (y - s) + '" width="' + 2 * s + '" height="' + 2 * s + '"/>' +
        '<circle cx="' + x + '" cy="' + y + '" r="' + c + '"/>';
    }
    return '<svg class="star-pattern" aria-hidden="true"><defs><pattern id="' + id + '" width="40" height="69.6" patternUnits="userSpaceOnUse">' +
      '<g fill="none" stroke="currentColor" stroke-width="1">' +
      star(0, 0) + star(40, 0) + star(20, 34.8) + star(0, 69.6) + star(40, 69.6) +
      '</g></pattern></defs><rect width="100%" height="100%" fill="url(#' + id + ')"/></svg>';
  }
  function renderStars() {
    document.querySelectorAll("[data-stars]").forEach(function (el) { el.insertAdjacentHTML("afterbegin", starPatternSvg()); });
  }

  function bindConfig() {
    document.querySelectorAll("[data-play]").forEach(function (a) { a.href = CFG.playStoreUrl; });
    document.querySelectorAll("[data-email]").forEach(function (a) {
      if (a.tagName === "A") a.href = "mailto:" + CFG.contactEmail;
      if (a.hasAttribute("data-email-text")) a.textContent = CFG.contactEmail;
    });
    var social = document.getElementById("social");
    if (social) {
      social.innerHTML = (CFG.social || []).filter(function (s) { return s.url; }).map(function (s) {
        return '<a href="' + s.url + '" target="_blank" rel="noopener">' + s.name + "</a>";
      }).join("");
    }
  }

  /* ---------- Language ---------- */
  var current = "en";
  function t(key) {
    var dict = window.I18N[current] || {};
    return dict[key] != null ? dict[key] : (window.I18N.en[key] || "");
  }

  function setLang(lang, persist) {
    current = LANGS[lang] ? lang : "ar";
    if (persist) { store("lang", current); track("language_change", { language: current }); }
    var root = document.documentElement;
    root.lang = current;
    root.dir = LANGS[current].dir;

    document.querySelectorAll("[data-i18n]").forEach(function (el) {
      var v = t(el.getAttribute("data-i18n"));
      if (v.indexOf("<") >= 0) el.innerHTML = v; else el.textContent = v;
    });
    document.querySelectorAll("[data-i18n-attr]").forEach(function (el) {
      el.getAttribute("data-i18n-attr").split(";").forEach(function (pair) {
        var p = pair.split(":");
        el.setAttribute(p[0].trim(), t(p[1].trim()));
      });
    });
    document.querySelectorAll("[data-lang-block]").forEach(function (el) {
      el.classList.toggle("active", el.getAttribute("data-lang-block") === current);
    });

    var title = t("meta." + page + ".title");
    if (title) document.title = title;
    var desc = document.querySelector('meta[name="description"]');
    if (desc && t("meta." + page + ".desc")) desc.content = t("meta." + page + ".desc");

    var sel = document.getElementById("lang-select");
    if (sel) sel.value = current;

    renderDates();
  }

  function locale() { return current === "ur" ? "ur-PK" : current === "ar" ? "ar-EG" : "en-GB"; }

  function renderDates() {
    document.querySelectorAll("[data-updated]").forEach(function (el) {
      var d = new Date((CFG.privacyLastUpdated || "2026-01-01") + "T12:00:00");
      el.textContent = t("legal.updated") + " " + d.toLocaleDateString(locale(), { year: "numeric", month: "long", day: "numeric" });
    });
    var hijri = document.getElementById("mock-hijri");
    if (hijri) {
      try {
        hijri.textContent = new Intl.DateTimeFormat(locale() + "-u-ca-islamic-umalqura", { day: "numeric", month: "long", year: "numeric" }).format(new Date());
      } catch (e) { hijri.textContent = ""; }
    }
  }

  /* ---------- Theme ---------- */
  function effectiveTheme() {
    var set = document.documentElement.getAttribute("data-theme");
    if (set) return set;
    return window.matchMedia && matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
  }
  function paintThemeBtn() {
    var btn = document.getElementById("theme-btn");
    if (btn) btn.innerHTML = effectiveTheme() === "dark" ? SVG.sun : SVG.moon;
  }
  function toggleTheme() {
    var next = effectiveTheme() === "dark" ? "light" : "dark";
    document.documentElement.setAttribute("data-theme", next);
    store("theme", next);
    paintThemeBtn();
  }

  /* ---------- Analytics (GA4, loaded only after consent) ---------- */
  var gaLoaded = false;
  function track(name, params) {
    if (gaLoaded && window.gtag) window.gtag("event", name, params || {});
  }
  function loadAnalytics() {
    if (gaLoaded || !CFG.gaMeasurementId) return;
    gaLoaded = true;
    window.dataLayer = window.dataLayer || [];
    window.gtag = function () { window.dataLayer.push(arguments); };
    window.gtag("js", new Date());
    window.gtag("config", CFG.gaMeasurementId);
    var s = document.createElement("script");
    s.async = true;
    s.src = "https://www.googletagmanager.com/gtag/js?id=" + encodeURIComponent(CFG.gaMeasurementId);
    document.head.appendChild(s);
  }
  function showConsentBanner() {
    if (document.getElementById("consent")) return;
    var bar = document.createElement("div");
    bar.id = "consent";
    bar.className = "consent";
    bar.setAttribute("role", "dialog");
    bar.innerHTML =
      '<p><span data-i18n="consent.text"></span> <a href="/privacy" data-i18n="consent.more"></a></p>' +
      '<div class="consent-actions">' +
      '<button type="button" class="btn btn-ghost" data-consent="denied" data-i18n="consent.decline"></button>' +
      '<button type="button" class="btn" data-consent="granted" data-i18n="consent.accept"></button>' +
      "</div>";
    document.body.appendChild(bar);
    setLang(current, false);
    bar.addEventListener("click", function (e) {
      var choice = e.target.getAttribute("data-consent");
      if (!choice) return;
      store("consent", choice);
      bar.remove();
      if (choice === "granted") loadAnalytics();
      // Withdrawing consent after GA has loaded needs a reload to stop it.
      else if (gaLoaded) location.reload();
    });
  }
  function initAnalytics() {
    if (!CFG.gaMeasurementId) return;
    var consent = store("consent");
    if (consent === "granted") loadAnalytics();
    else if (consent !== "denied") showConsentBanner();
    var link = document.getElementById("cookie-settings");
    if (link) link.addEventListener("click", function (e) { e.preventDefault(); showConsentBanner(); });
    document.addEventListener("click", function (e) {
      var a = e.target.closest && e.target.closest("a");
      if (!a) return;
      if (a.hasAttribute("data-play")) track("store_click", { store: "google_play" });
      else if (a.hasAttribute("data-email")) track("contact_click", { method: "email" });
    });
  }

  /* ---------- Phone mockup countdown ---------- */
  function startCountdown() {
    var el = document.getElementById("mock-count");
    if (!el) return;
    var remaining = 1 * 3600 + 24 * 60 + 36;
    function pad(n) { return (n < 10 ? "0" : "") + n; }
    function tick() {
      remaining = remaining > 0 ? remaining - 1 : 1 * 3600 + 24 * 60 + 36;
      el.textContent = pad(Math.floor(remaining / 3600)) + ":" + pad(Math.floor(remaining / 60) % 60) + ":" + pad(remaining % 60);
    }
    tick();
    setInterval(tick, 1000);
  }

  /* ---------- Boot ---------- */
  var savedTheme = store("theme");
  if (savedTheme === "dark" || savedTheme === "light") document.documentElement.setAttribute("data-theme", savedTheme);

  renderHeader();
  renderFooter();
  renderStoreBadges();
  renderStars();
  bindConfig();
  setLang(initialLang(), false);
  paintThemeBtn();
  startCountdown();
  initAnalytics();
  if (window.matchMedia) matchMedia("(prefers-color-scheme: dark)").addEventListener("change", paintThemeBtn);
})();
