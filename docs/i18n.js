(() => {
  "use strict";

  const CONFIG_ID = "ultratech-i18n";
  const STORAGE_KEY = "ultratech.docs.locale";
  const supportedLocales = [{ id: "en", label: "English" }];

  // Legacy browser preferences must not switch the English-only site back.
  const normalizeLocale = () => "en";

  const readConfig = () => {
    const node = document.getElementById(CONFIG_ID);
    if (!node) {
      return null;
    }

    try {
      return JSON.parse(node.textContent);
    } catch (error) {
      console.warn("UltraTech docs i18n configuration could not be parsed.", error);
      return null;
    }
  };

  const getStoredLocale = () => {
    try {
      return localStorage.getItem(STORAGE_KEY);
    } catch {
      return null;
    }
  };

  const storeLocale = (locale) => {
    try {
      localStorage.setItem(STORAGE_KEY, locale);
    } catch {
      // The page remains usable when browser privacy settings disable storage.
    }
  };

  const config = readConfig();
  if (!config) {
    return;
  }

  const sourceLocale = normalizeLocale("en");
  const translations = config.translations || {};
  const originalValues = new WeakMap();
  const languageNames = {
    "zh-CN": "Language",
    en: "Language"
  };

  const rememberOriginal = (element, property) => {
    let values = originalValues.get(element);
    if (!values) {
      values = {};
      originalValues.set(element, values);
    }
    if (!(property in values)) {
      values[property] = element[property];
    }
    return values[property];
  };

  const lookup = (locale, key) => translations[locale]?.[key];

  const applyText = (locale) => {
    document.querySelectorAll("[data-i18n]").forEach((element) => {
      const key = element.dataset.i18n;
      const original = rememberOriginal(element, "textContent");
      element.textContent = lookup(locale, key) ?? original;
    });

    document.querySelectorAll("[data-i18n-html]").forEach((element) => {
      const key = element.dataset.i18nHtml;
      const original = rememberOriginal(element, "innerHTML");
      element.innerHTML = lookup(locale, key) ?? original;
    });

    document.querySelectorAll("[data-i18n-title]").forEach((element) => {
      const key = element.dataset.i18nTitle;
      const original = rememberOriginal(element, "title");
      element.title = lookup(locale, key) ?? original;
    });
  };

  const addLanguageSwitcher = () => {
    const switcher = document.createElement("div");
    switcher.className = "ultratech-locale-switcher";
    switcher.innerHTML = `
      <label for="ultratech-locale-select"></label>
      <select id="ultratech-locale-select" aria-label="Language selector">
        ${supportedLocales.map(({ id, label }) => `<option value="${id}">${label}</option>`).join("")}
      </select>
    `;

    const style = document.createElement("style");
    style.textContent = `
      .ultratech-locale-switcher {
        position: fixed;
        z-index: 20;
        top: 16px;
        right: 16px;
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 7px 10px;
        border: 1px solid rgba(185, 199, 213, .38);
        border-radius: 999px;
        background: rgba(7, 10, 15, .82);
        box-shadow: 0 8px 22px rgba(0, 0, 0, .25);
        backdrop-filter: blur(10px);
        color: #f3f8ff;
        font: 600 13px "Microsoft YaHei", "Segoe UI", Arial, sans-serif;
      }
      .ultratech-locale-switcher select {
        border: 0;
        outline: 0;
        color: inherit;
        background: transparent;
        font: inherit;
        cursor: pointer;
      }
      .ultratech-locale-switcher option { color: #111820; }
      @media (max-width: 760px) {
        .ultratech-locale-switcher { top: 10px; right: 10px; }
      }
    `;
    document.head.append(style);
    document.body.append(switcher);
    return switcher;
  };

  const switcher = addLanguageSwitcher();
  const label = switcher.querySelector("label");
  const select = switcher.querySelector("select");

  const setLocale = (requestedLocale, persist = true) => {
    const locale = normalizeLocale(requestedLocale);
    document.documentElement.lang = locale;
    document.documentElement.dir = "ltr";
    applyText(locale);
    label.textContent = languageNames[locale];
    select.setAttribute("aria-label", languageNames[locale]);
    select.value = locale;
    if (persist) {
      storeLocale(locale);
    }
  };

  select.addEventListener("change", () => setLocale(select.value));

  const initialLocale = getStoredLocale()
    || normalizeLocale(navigator.languages?.[0] || navigator.language);
  setLocale(initialLocale, false);
})();
