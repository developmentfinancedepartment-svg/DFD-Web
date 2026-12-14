import { reactive } from 'vue';
import axios from 'axios';
import BaseUrl from '@/services/baseURL';
import { getCurrentLocale } from '@/i18n';

export const siteSettingsState = reactive({
  data: null,
  loadedLocale: null,
  loading: false
});

/**
 * Fetches localized public site settings from `/api/settings?lang=${currentLocale}`
 * with graceful silent fallback if the endpoint is unavailable.
 */
export async function fetchSiteSettings(lang = getCurrentLocale()) {
  siteSettingsState.loading = true;
  try {
    const apiBase = BaseUrl.baseUrl || 'http://localhost:8096';
    const res = await axios.get(`${apiBase}/api/settings`, {
      params: { lang }
    });
    if (res && res.data && typeof res.data === 'object') {
      siteSettingsState.data = res.data;
      siteSettingsState.loadedLocale = lang;
    }
  } catch {
    // Endpoint may be offline or not deployed in local dev; components fall back cleanly to $t()
  } finally {
    siteSettingsState.loading = false;
  }
  return siteSettingsState.data;
}
