import axios from "../axiosInstance";

/**
 * Official Sri Lankan Department of Development Finance (DFD) trilingual glossary
 * Used for instant pre-filling of standard dropdown terms AND graceful offline fallback.
 */
export const OFFICIAL_DFD_GLOSSARY = {
  // Team Designations
  "Director General": {
    si: "අධ්‍යක්ෂ ජනරාල්",
    ta: "பணிப்பாளர் நாயகம்",
  },
  "Additional Director General": {
    si: "අතිරේක අධ්‍යක්ෂ ජනරාල්",
    ta: "மேலதிக பணிப்பாளர் நாயகம்",
  },
  Director: {
    si: "අධ්‍යක්ෂ",
    ta: "பணிப்பாளர்",
  },
  "Director (Acting)": {
    si: "අධ්‍යක්ෂ (වැඩබලන)",
    ta: "பணிப்பாளர் (பதில்)",
  },
  "Deputy Director": {
    si: "නියෝජ්‍ය අධ්‍යක්ෂ",
    ta: "பிரதிப் பணிப்பாளர்",
  },
  "Assistant Director": {
    si: "සහකාර අධ්‍යක්ෂ",
    ta: "உதவிப் பணிப்பாளர்",
  },
  "Director Admin": {
    si: "අධ්‍යක්ෂ (පරිපාලන)",
    ta: "பணிப்பாளர் (நிர்வாகம்)",
  },
  "Director Finance": {
    si: "අධ්‍යක්ෂ (මූල්‍ය)",
    ta: "பணிப்பாளர் (நிதி)",
  },
  "Deputy Director Finance": {
    si: "නියෝජ්‍ය අධ්‍යක්ෂ (මූල්‍ය)",
    ta: "பிரதிப் பணிப்பாளர் (நிதி)",
  },
  "Development Officer": {
    si: "සංවර්ධන නිලධාරී",
    ta: "அபிவிருத்தி உத்தியோகத்தர்",
  },
  "Chief Management Service Officer": {
    si: "ප්‍රධාන කළමනාකරණ සේවා නිලධාරී",
    ta: "பிரதம முகாமைத்துவ சேவை உத்தியோகத்தர்",
  },
  "Information Officer": {
    si: "තොරතුරු නිලධාරී",
    ta: "தகவல் உத்தியோகத்தர்",
  },

  // Team Divisions
  "Executive Directorate": {
    si: "විධායක අධ්‍යක්ෂක කාර්යාලය",
    ta: "நிறைவேற்றுப் பணிப்பாளர் பிரிவு",
  },
  "Financial Solution": {
    si: "මූල්‍ය විසඳුම් අංශය",
    ta: "நிதித் தீர்வுப் பிரிவு",
  },
  "Market Access & Development": {
    si: "වෙළඳපොළ ප්‍රවේශ සහ සංවර්ධන අංශය",
    ta: "சந்தை அணுகல் மற்றும் அபிவிருத்திப் பிரிவு",
  },
  "Admin and Accounts": {
    si: "පරිපාලන සහ ගිණුම් අංශය",
    ta: "நிர்வாகம் மற்றும் கணக்குப் பிரிவு",
  },
  RTI: {
    si: "තොරතුරු දැනගැනීමේ අයිතිය (RTI)",
    ta: "தகவல் அறியும் உரிமை (RTI)",
  },

  // Gallery Categories
  Workshops: {
    si: "වැඩමුළු",
    ta: "பயிற்சிப் பட்டறைகள்",
  },
  "Field Visits": {
    si: "ක්ෂේත්‍ර චාරිකා",
    ta: "கள விஜயங்கள்",
  },
  Institutional: {
    si: "ආයතනික",
    ta: "நிறுவன நிகழ்வுகள்",
  },

  // Scheme Categories
  "Interest Subsidy Loan Schemes": {
    si: "පොලී සහනාධාර ණය යෝජනා ක්‍රම",
    ta: "வட்டி மானியக் கடன் திட்டங்கள்",
  },
  "MSME Revitalization": {
    si: "සුළු හා මධ්‍ය පරිමාණ ව්‍යවසාය පුනර්ජීවනය",
    ta: "நுண், சிறு மற்றும் நடுத்தர தொழில் முயற்சி புத்துயிர்ப்பு",
  },
  "Agriculture & Livestock": {
    si: "කෘෂිකර්ම සහ පශු සම්පත්",
    ta: "விவசாயம் மற்றும் கால்நடை வளர்ப்பு",
  },
  "Green Energy": {
    si: "හරිත බලශක්ති",
    ta: "பசுமை எரிசக்தி",
  },
  "Preservation & Storage": {
    si: "සංරක්ෂණ සහ ගබඩා පහසුකම්",
    ta: "பாதுகாப்பு மற்றும் களஞ்சியசாலை வசதிகள்",
  },

  // Common Scheme / Metric Labels
  "Coverage / Locations": {
    si: "ආවරණය / ස්ථාන",
    ta: "பரப்பளவு / இடங்கள்",
  },
  "Managing Partner": {
    si: "කළමනාකරණ හවුල්කරු",
    ta: "முகாமைத்துவ பங்காளர்",
  },
  Supervision: {
    si: "අධීක්ෂණය",
    ta: "மேற்பார்வை",
  },
  "Core Facilities": {
    si: "ප්‍රධාන පහසුකම්",
    ta: "முக்கிய வசதிகள்",
  },
  "Grace Period": {
    si: "සහන කාලය",
    ta: "சலுகைக் காலம்",
  },
  "Working Capital": {
    si: "කාරක ප්‍රාග්ධනය",
    ta: "நடைமுறை மூலதனம்",
  },
  "Investment & Combined": {
    si: "ආයෝජන සහ ඒකාබද්ධ",
    ta: "முதலீடு மற்றும் இணைந்த கடன்",
  },
};

// Build case-insensitive lookup table
const GLOSSARY_LOWER = Object.entries(OFFICIAL_DFD_GLOSSARY).reduce((acc, [key, val]) => {
  acc[key.trim().toLowerCase()] = val;
  return acc;
}, {});

const HAS_LATIN_WORDS = /[A-Za-z]{2,}/;
const HAS_SINHALA_SCRIPT = /[\u0D80-\u0DFF]/;
const HAS_TAMIL_SCRIPT = /[\u0B80-\u0BFF]/;
const PURE_NUMERIC_SYMBOLIC = /^[\d,.\s+%/:()-]+$/;

/**
 * Look up an exact official DFD glossary term (case-insensitive).
 */
export function lookupGlossaryTerm(englishText) {
  if (!englishText || typeof englishText !== "string") return null;
  const hit = GLOSSARY_LOWER[englishText.trim().toLowerCase()];
  return hit ? { ...hit } : null;
}

/**
 * Validates that a candidate translation actually contains target-language Unicode script
 * rather than echoing untranslated English prose back.
 */
function isValidTranslatedText(sourceText, candidate, targetLang) {
  if (typeof candidate !== "string") return false;
  const out = candidate.trim();
  if (!out) return false;

  const src = String(sourceText || "").trim();
  const upperOut = out.toUpperCase();
  if (upperOut.includes("MYMEMORY WARNING") || upperOut.includes("QUERY LENGTH LIMIT")) {
    return false;
  }

  // Pure numbers/punctuation (e.g. "25,400+", "8%", "14+") carry across as valid
  if (!HAS_LATIN_WORDS.test(src) || PURE_NUMERIC_SYMBOLIC.test(src)) {
    return true;
  }

  if (targetLang === "si") {
    return HAS_SINHALA_SCRIPT.test(out);
  }
  if (targetLang === "ta") {
    return HAS_TAMIL_SCRIPT.test(out);
  }

  return out.toLowerCase() !== src.toLowerCase();
}

/**
 * Local offline fallback ONLY for exact official DFD glossary terms and pure numeric/currency metrics.
 * Crucially, returns empty strings (matched: false) for untranslated English prose so we NEVER
 * silently copy English into Sinhala/Tamil fields when the translation API fails.
 */
function fallbackTranslateText(text) {
  const trimmed = String(text || "").trim();
  if (!trimmed) return { si: "", ta: "", matched: false };

  const exact = lookupGlossaryTerm(trimmed);
  if (exact) {
    return { si: exact.si, ta: exact.ta, matched: true };
  }

  // Pure numeric / symbolic counters (e.g. "25,400+", "14+", "8%") carry across cleanly
  if (PURE_NUMERIC_SYMBOLIC.test(trimmed)) {
    return { si: trimmed, ta: trimmed, matched: true };
  }

  // Handle structured currency / numeric metric patterns like "Rs. 4,850M+", "Up to Rs. 25M", "60 Months", "5% p.a."
  let si = trimmed;
  let ta = trimmed;
  let changed = false;

  const metricReplacements = [
    [/\bUp to\s+/gi, "උපරිම ", "அதிகபட்சம் "],
    [/\bMaximum\s+/gi, "උපරිම ", "அதிகபட்சம் "],
    [/\bRs\.\s*/gi, "රු. ", "ரூ. "],
    [/\bLKR\s*/gi, "රු. ", "ரூ. "],
    [/(\d[\d,.]*)\s*Million\b/gi, "$1 මිලියන", "$1 மில்லியன்"],
    [/(\d[\d,.]*)\s*Billion\b/gi, "$1 බිලියන", "$1 பில்லியன்"],
    [/(\d[\d,.]*)\s*M\b/gi, "$1 මිලියන", "$1 மில்லியன்"],
    [/(\d[\d,.]*)\s*B\b/gi, "$1 බිලියන", "$1 பில்லியன்"],
    [/\bMonths\b/gi, "මාස", "மாதங்கள்"],
    [/\bMonth\b/gi, "මාසය", "மாதம்"],
    [/\bYears\b/gi, "වසර", "ஆண்டுகள்"],
    [/\bYear\b/gi, "වසර", "ஆண்டு"],
    [/\bp\.a\./gi, "වාර්ෂිකව", "ஆண்டுக்கு"],
    [/\bper annum\b/gi, "වාර්ෂිකව", "ஆண்டுக்கு"],
  ];

  for (const [pattern, siRep, taRep] of metricReplacements) {
    if (pattern.test(si)) {
      changed = true;
      si = si.replace(pattern, siRep);
      ta = ta.replace(pattern, taRep);
    }
  }

  // Only accept metric fallback if NO leftover untranslated English words remain
  if (changed && !HAS_LATIN_WORDS.test(si) && !HAS_LATIN_WORDS.test(ta)) {
    return { si, ta, matched: true };
  }

  // Do NOT copy raw English text into si / ta when offline or translation failed!
  return { si: "", ta: "", matched: false };
}

/**
 * Extracts { si, ta, provider, partial, failedTargets, warnings } from POST /api/admin/translate response.
 */
function extractTranslationsFromResponse(data) {
  if (!data || typeof data !== "object") return null;

  const si =
    data.si ??
    data.sinhala ??
    data.siText ??
    data.translations?.si ??
    data.translations?.sinhala ??
    data.data?.si ??
    data.data?.sinhala ??
    "";

  const ta =
    data.ta ??
    data.tamil ??
    data.taText ??
    data.translations?.ta ??
    data.translations?.tamil ??
    data.data?.ta ??
    data.data?.tamil ??
    "";

  return {
    si: typeof si === "string" ? si.trim() : "",
    ta: typeof ta === "string" ? ta.trim() : "",
    provider: data.provider || "",
    partial: Boolean(data.partial),
    failedTargets: Array.isArray(data.failedTargets) ? data.failedTargets : [],
    warnings: Array.isArray(data.warnings) ? data.warnings : [],
  };
}

/**
 * Translate a single English string via POST /api/admin/translate.
 * Strictly validates that returned Sinhala & Tamil strings are real Unicode translations
 * (never silently copies raw English into Sinhala/Tamil on API failure).
 */
export async function translateSingleText(text) {
  const trimmed = String(text || "").trim();
  if (!trimmed) {
    return { si: "", ta: "", offline: false, failed: false, partial: false };
  }

  // Instant exact glossary hit (official Sri Lankan Government / DFD terms)
  const exactGlossary = lookupGlossaryTerm(trimmed);
  if (exactGlossary) {
    return {
      si: exactGlossary.si,
      ta: exactGlossary.ta,
      offline: false,
      failed: false,
      partial: false,
      matchedGlossary: true,
      provider: "glossary",
    };
  }

  // Pure numeric / symbolic counters carry across without network roundtrip
  if (PURE_NUMERIC_SYMBOLIC.test(trimmed)) {
    return {
      si: trimmed,
      ta: trimmed,
      offline: false,
      failed: false,
      partial: false,
      provider: "metric",
    };
  }

  try {
    const res = await axios.post(
      "/api/admin/translate",
      {
        text: trimmed,
        sourceLang: "en",
        targetLangs: ["si", "ta"],
      },
      { timeout: 15000 }
    );

    const parsed = extractTranslationsFromResponse(res.data);
    if (parsed) {
      const validSi = isValidTranslatedText(trimmed, parsed.si, "si") ? parsed.si : "";
      const validTa = isValidTranslatedText(trimmed, parsed.ta, "ta") ? parsed.ta : "";

      // If one or both succeeded from backend, fill any missing side from strict metric fallback if possible
      const fb = fallbackTranslateText(trimmed);
      const finalSi = validSi || (fb.matched ? fb.si : "");
      const finalTa = validTa || (fb.matched ? fb.ta : "");

      const siOk = Boolean(finalSi);
      const taOk = Boolean(finalTa);
      const isFailedProvider = parsed.provider === "failed" || parsed.provider === "fallback";

      if (siOk && taOk) {
        return {
          si: finalSi,
          ta: finalTa,
          offline: false,
          failed: false,
          partial: false,
          provider: parsed.provider || "google-translate",
        };
      }

      if (siOk || taOk) {
        return {
          si: finalSi,
          ta: finalTa,
          offline: isFailedProvider,
          failed: false,
          partial: true,
          errorMessage: parsed.warnings?.[0] || "Only partial translation succeeded.",
          provider: parsed.provider || "partial",
        };
      }

      // Backend responded 200 but failed to translate either target (e.g. external provider unreachable)
      return {
        si: "",
        ta: "",
        offline: true,
        failed: true,
        partial: false,
        errorMessage:
          parsed.warnings?.[0] ||
          "Translation service could not reach Google Translate. Please verify server internet connectivity.",
        provider: parsed.provider || "failed",
      };
    }
  } catch (primaryErr) {
    console.error("Translation API request failed:", primaryErr);
    // Still allow strict offline metric fallback (e.g., "Rs. 4,850M+", "60 Months") if it completely translates
    const fb = fallbackTranslateText(trimmed);
    if (fb.matched) {
      return {
        si: fb.si,
        ta: fb.ta,
        offline: true,
        failed: false,
        partial: false,
        matchedGlossary: true,
        provider: "glossary",
      };
    }

    return {
      si: "",
      ta: "",
      offline: true,
      failed: true,
      partial: false,
      errorMessage:
        primaryErr?.response?.data?.message ||
        primaryErr?.message ||
        "Translation API request failed.",
      provider: "failed",
    };
  }

  // Strict fallback for metrics/glossary only; never copy raw English
  const fb = fallbackTranslateText(trimmed);
  if (fb.matched) {
    return {
      si: fb.si,
      ta: fb.ta,
      offline: true,
      failed: false,
      partial: false,
      matchedGlossary: true,
      provider: "glossary",
    };
  }

  return {
    si: "",
    ta: "",
    offline: true,
    failed: true,
    partial: false,
    errorMessage: "Translation failed: no Sinhala or Tamil translation was returned.",
    provider: "failed",
  };
}

/**
 * Translate a dictionary of named English fields ({ title: '...', description: '...' })
 * into Sinhala and Tamil dictionaries.
 *
 * Returns:
 *   {
 *     si: { ... },
 *     ta: { ... },
 *     translatedCount: number,
 *     failedCount: number,
 *     totalCount: number,
 *     failed: boolean,     // true if zero fields were translated or all prose fields failed
 *     partial: boolean,    // true if some fields succeeded and some failed
 *     offline: boolean,
 *     errorMessage: string
 *   }
 */
export async function translateFieldsBatch(fieldsMap) {
  const entries = Object.entries(fieldsMap || {}).filter(
    ([, val]) => typeof val === "string" && val.trim().length > 0
  );

  const result = {
    si: {},
    ta: {},
    offline: false,
    failed: false,
    partial: false,
    translatedCount: 0,
    failedCount: 0,
    totalCount: entries.length,
    errorMessage: "",
  };

  if (entries.length === 0) {
    return result;
  }

  let anyOffline = false;
  let anyPartial = false;
  let firstError = "";

  const settled = await Promise.all(
    entries.map(async ([key, value]) => {
      const translated = await translateSingleText(value);
      return { key, value, translated };
    })
  );

  for (const { key, translated } of settled) {
    if (translated.offline) anyOffline = true;
    if (translated.partial) anyPartial = true;
    if (translated.errorMessage && !firstError) {
      firstError = translated.errorMessage;
    }

    if (translated.si) {
      result.si[key] = translated.si;
    }
    if (translated.ta) {
      result.ta[key] = translated.ta;
    }

    if (translated.failed || (!translated.si && !translated.ta)) {
      result.failedCount++;
    } else if (translated.partial) {
      result.translatedCount++;
      result.failedCount++;
    } else {
      result.translatedCount++;
    }
  }

  result.offline = anyOffline;
  result.failed = result.translatedCount === 0 && result.failedCount > 0;
  result.partial = anyPartial || (result.translatedCount > 0 && result.failedCount > 0);
  result.errorMessage = firstError;
  return result;
}
