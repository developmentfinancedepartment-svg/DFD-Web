import axios from 'axios';
import { getCurrentLocale } from '@/i18n';

let isInterceptorRegistered = false;

/**
 * Checks whether a request URL targets backend API endpoints that accept `?lang=`
 */
function shouldAttachLang(url) {
  if (!url || typeof url !== 'string') return false;
  return url.includes('/api/');
}

/**
 * Checks whether `?lang=` is already present in the raw URL string
 */
function hasLangInUrl(url) {
  return /[?&]lang=/.test(url);
}

/**
 * Helper to explicitly build Axios request config with `?lang=${currentLocale}`
 */
export function withLangParams(extraParams = {}, lang = getCurrentLocale()) {
  return {
    params: {
      ...extraParams,
      lang
    }
  };
}

/**
 * Registers a global Axios request interceptor so every `/api/*` request
 * automatically carries `?lang=${currentLocale}` and `Accept-Language`.
 */
export function setupAxiosLocalization() {
  if (isInterceptorRegistered) return;
  isInterceptorRegistered = true;

  axios.interceptors.request.use(
    (config) => {
      const currentLocale = getCurrentLocale();
      if (shouldAttachLang(config.url)) {
        if (!hasLangInUrl(config.url)) {
          config.params = {
            ...(config.params || {}),
            lang: config.params?.lang || currentLocale
          };
        }
        config.headers = config.headers || {};
        config.headers['Accept-Language'] = currentLocale;
      }
      return config;
    },
    (error) => Promise.reject(error)
  );
}

export default axios;
