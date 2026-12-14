import { createI18n } from 'vue-i18n';
import en from './locales/en.json';
import si from './locales/si.json';
import ta from './locales/ta.json';

const SUPPORTED_LOCALES = ['en', 'si', 'ta'];
const DEFAULT_LOCALE = 'en';
const STORAGE_KEY = 'dfd_locale';

const LOCALE_CLASS_MAP = {
  en: ['lang-en', 'font-english'],
  si: ['lang-si', 'font-sinhala'],
  ta: ['lang-ta', 'font-tamil']
};

const ALL_LOCALE_CLASSES = Object.values(LOCALE_CLASS_MAP).flat();

function getInitialLocale() {
  if (typeof window !== 'undefined' && window.localStorage) {
    const saved = localStorage.getItem(STORAGE_KEY);
    if (saved && SUPPORTED_LOCALES.includes(saved)) {
      return saved;
    }
  }
  return DEFAULT_LOCALE;
}

const initialLocale = getInitialLocale();

const i18n = createI18n({
  legacy: false,
  globalInjection: true,
  locale: initialLocale,
  fallbackLocale: DEFAULT_LOCALE,
  messages: {
    en,
    si,
    ta
  }
});

export function applyLocaleToDocument(lang) {
  if (typeof document === 'undefined') return;
  const resolved = SUPPORTED_LOCALES.includes(lang) ? lang : DEFAULT_LOCALE;
  const htmlEl = document.documentElement;
  const bodyEl = document.body;

  htmlEl.lang = resolved;
  htmlEl.classList.remove(...ALL_LOCALE_CLASSES);
  htmlEl.classList.add(...LOCALE_CLASS_MAP[resolved]);

  if (bodyEl) {
    bodyEl.classList.remove(...ALL_LOCALE_CLASSES);
    bodyEl.classList.add(...LOCALE_CLASS_MAP[resolved]);
  }

  try {
    const localizedTitle = i18n.global.t('meta.siteTitle');
    if (localizedTitle && localizedTitle !== 'meta.siteTitle') {
      document.title = localizedTitle;
    }
  } catch {
    // Ignore if i18n is not yet ready
  }
}

// Apply immediately on boot (and once DOM is ready for body classes)
applyLocaleToDocument(initialLocale);
if (typeof document !== 'undefined' && document.readyState === 'loading') {
  document.addEventListener('DOMContentLoaded', () => {
    applyLocaleToDocument(i18n.global.locale.value);
  });
}

export function setLocale(lang) {
  if (!SUPPORTED_LOCALES.includes(lang)) return;
  i18n.global.locale.value = lang;
  if (typeof window !== 'undefined' && window.localStorage) {
    localStorage.setItem(STORAGE_KEY, lang);
  }
  applyLocaleToDocument(lang);
}

export function getCurrentLocale() {
  return i18n.global.locale.value;
}

export function getIntlLocale(lang = getCurrentLocale()) {
  if (lang === 'si') return 'si-LK';
  if (lang === 'ta') return 'ta-LK';
  return 'en-GB';
}

export { SUPPORTED_LOCALES, DEFAULT_LOCALE, STORAGE_KEY };
export default i18n;
