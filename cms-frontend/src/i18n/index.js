import { createI18n } from "vue-i18n";
import en from "./locales/en";
import si from "./locales/si";
import ta from "./locales/ta";

export const CMS_UI_LOCALE_KEY = "dfd_cms_ui_locale";
export const SUPPORTED_UI_LOCALES = ["en", "si", "ta"];

function getInitialLocale() {
  try {
    const saved = localStorage.getItem(CMS_UI_LOCALE_KEY);
    if (saved && SUPPORTED_UI_LOCALES.includes(saved)) {
      return saved;
    }
  } catch {
    // Ignore storage restrictions
  }
  return "en";
}

const initialLocale = getInitialLocale();

const i18n = createI18n({
  legacy: false,
  locale: initialLocale,
  fallbackLocale: "en",
  messages: {
    en,
    si,
    ta,
  },
});

export function setCmsUiLocale(lang) {
  const normalized = SUPPORTED_UI_LOCALES.includes(lang) ? lang : "en";
  i18n.global.locale.value = normalized;
  try {
    localStorage.setItem(CMS_UI_LOCALE_KEY, normalized);
  } catch {
    // Ignore storage restrictions
  }
  if (typeof document !== "undefined" && document.documentElement) {
    document.documentElement.lang = normalized;
  }
}

// Initialize document lang on startup
if (typeof document !== "undefined" && document.documentElement) {
  document.documentElement.lang = initialLocale;
}

export default i18n;
