import i18n from "../i18n";

function toSnakeCase(field) {
  return String(field || "").replace(/([A-Z])/g, "_$1").toLowerCase();
}

function hasValue(val) {
  if (val === null || val === undefined) return false;
  if (typeof val === "string") return val.trim().length > 0;
  if (Array.isArray(val)) return val.length > 0;
  return true;
}

/**
 * Resolves a localized field on a database-driven API object based on the active vue-i18n locale.
 *
 * When locale is 'si', prefers item[`${field}Si`] (or `${snake_field}_si`), falling back to item[field].
 * When locale is 'ta', prefers item[`${field}Ta`] (or `${snake_field}_ta`), falling back to item[field].
 * When locale is 'en', prefers item[`${field}En`] (or `${snake_field}_en`), falling back to item[field].
 *
 * Because this reads `i18n.global.locale.value`, Vue templates and computed properties
 * reactively update the instant the user switches language.
 */
export function getLocalizedField(item, field, explicitLang) {
  if (!item || typeof item !== "object" || !field) return "";

  const activeLang =
    explicitLang ||
    (i18n?.global?.locale && typeof i18n.global.locale === "object"
      ? i18n.global.locale.value
      : i18n?.global?.locale) ||
    "en";

  const lang = String(activeLang).trim().toLowerCase();
  const snake = toSnakeCase(field);

  if (lang === "si") {
    const siVal = item[`${field}Si`] ?? item[`${snake}_si`];
    if (hasValue(siVal)) return siVal;
  } else if (lang === "ta") {
    const taVal = item[`${field}Ta`] ?? item[`${snake}_ta`];
    if (hasValue(taVal)) return taVal;
  } else if (lang === "en") {
    const enVal = item[`${field}En`] ?? item[`${snake}_en`];
    if (hasValue(enVal)) return enVal;
  }

  const baseVal = item[field] ?? item[snake];
  if (hasValue(baseVal)) return baseVal;

  const fallbackEn = item[`${field}En`] ?? item[`${snake}_en`];
  return hasValue(fallbackEn) ? fallbackEn : "";
}

/**
 * Returns the canonical English value of a field (for stable category/division filtering & logic).
 */
export function getCanonicalField(item, field) {
  if (!item || typeof item !== "object" || !field) return "";
  const snake = toSnakeCase(field);
  const enVal = item[`${field}En`] ?? item[`${snake}_en`];
  if (hasValue(enVal)) return enVal;
  const baseVal = item[field] ?? item[snake];
  return hasValue(baseVal) ? baseVal : "";
}

export default getLocalizedField;
