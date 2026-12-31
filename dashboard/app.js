/**
 * वेद दिनदर्शिका - ॲडमिन डॅशबोर्ड ॲप्लिकेशन लॉजिक
 * Client-Side AES-256 GCM Encryption & Decryption Engine
 * Live GitHub Auto-Publish & FeatureFlags Management
 * Secret PIN Encrypted Vault System
 */

// १. गुप्त कूटबद्धीकरण की (CryptoManager.kt शी तंतोतंत जुळणारी 256-bit AES Key)
const AES_SECRET_PHRASE = "VedDindarshikaPanchangSecret2027";
const PIN_VAULT_SALT = "VedDindarshikaPinVaultSalt2027";
const DEFAULT_PIN_HASH = "ac294717ccfd56626ebbae34a9cc33e1abe044209625603a1bd24516d407318c";
const DEFAULT_EMBEDDED_VAULT_B64 = "lw2NLsPhDuJeFxnrrK2OF/V/v/Pjj10pCf9AzPC4xrHq36FjPIwAgExIaQCZmtc6F5Ulp23bwzovRgXmzdyMe+kqOVA=";
let cryptoKey = null;
let githubTokenExpiredState = false;

// १.५ बहुभाषिक मेटाडेटा व स्वतंत्र स्टेट बकेट्स (Marathi Root / English / Hindi)
const LANGUAGE_META = {
  mr: {
    code: "mr",
    label: "मराठी",
    badge: "🇮🇳",
    subtitle: "मराठी (Default)",
    basePath: "",
    storagePrefix: "",
    useDevanagariDigits: true,
    weekdays: ["रविवार", "सोमवार", "मंगळवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार"],
    shortWeekdays: ["रवि", "सोम", "मंगळ", "बुध", "गुरु", "शुक्र", "शनि"],
    months: ["जानेवारी", "फेब्रुवारी", "मार्च", "एप्रिल", "मे", "जून", "जुलै", "ऑगस्ट", "सप्टेंबर", "ऑक्टोबर", "नोव्हेंबर", "डिसेंबर"],
    defaultSunrise: "०६:४५",
    defaultSunset: "१८:३०",
    chaturmasTitle: "चातुर्मास कालावधी (विवाह मुहूर्त वर्ज्य)",
    mumbaiNotice: "ही दिनदर्शिका मुंबई वेळेप्रमाणे आहे"
  },
  en: {
    code: "en",
    label: "English",
    badge: "🇬🇧",
    subtitle: "English • Default Global",
    basePath: "english/",
    storagePrefix: "en_",
    useDevanagariDigits: false,
    weekdays: ["Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"],
    shortWeekdays: ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"],
    months: ["January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"],
    defaultSunrise: "06:45",
    defaultSunset: "18:30",
    chaturmasTitle: "Chaturmas Period (No Vivah Muhurta)",
    mumbaiNotice: "This calendar follows Mumbai (IST) time"
  },
  hi: {
    code: "hi",
    label: "हिन्दी",
    badge: "🇮🇳",
    subtitle: "हिन्दी (Hindi)",
    basePath: "hindi/",
    storagePrefix: "hi_",
    useDevanagariDigits: true,
    weekdays: ["रविवार", "सोमवार", "मंगलवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार"],
    shortWeekdays: ["रवि", "सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि"],
    months: ["जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून", "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"],
    defaultSunrise: "०६:४५",
    defaultSunset: "१८:३०",
    chaturmasTitle: "चातुर्मास काल (विवाह मुहूर्त वर्ज्य)",
    mumbaiNotice: "यह पंचांग मुंबई समय (IST) के अनुसार है"
  }
};

const CORE_LANGS = ["mr", "en", "hi"];
const COMMON_LANGUAGE_PRESETS = {
  gu: { name: "ગુજરાતી", badge: "🇮🇳", subtitle: "Gujarati • gu", base_path: "gujarati/" },
  kn: { name: "ಕನ್ನಡ", badge: "🇮🇳", subtitle: "Kannada • kn", base_path: "kannada/" },
  ta: { name: "தமிழ்", badge: "🇮🇳", subtitle: "Tamil • ta", base_path: "tamil/" },
  te: { name: "తెలుగు", badge: "🇮🇳", subtitle: "Telugu • te", base_path: "telugu/" },
  bn: { name: "বাংলা", badge: "🇮🇳", subtitle: "Bengali • bn", base_path: "bengali/" },
  ml: { name: "മലയാളം", badge: "🇮🇳", subtitle: "Malayalam • ml", base_path: "malayalam/" },
  pa: { name: "ਪੰਜਾਬੀ", badge: "🇮🇳", subtitle: "Punjabi • pa", base_path: "punjabi/" }
};

function buildDynamicLocaleArrays(code) {
  const enMeta = LANGUAGE_META.en;
  let weekdays = [...enMeta.weekdays];
  let shortWeekdays = [...enMeta.shortWeekdays];
  let months = [...enMeta.months];
  try {
    if (typeof Intl !== "undefined" && typeof Intl.DateTimeFormat === "function") {
      const loc = `${code}-IN`;
      const fmtW = new Intl.DateTimeFormat(loc, { weekday: "long" });
      const fmtWs = new Intl.DateTimeFormat(loc, { weekday: "short" });
      const fmtM = new Intl.DateTimeFormat(loc, { month: "long" });
      // 2024-01-07 is Sunday
      weekdays = Array.from({ length: 7 }, (_, i) => fmtW.format(new Date(Date.UTC(2024, 0, 7 + i))));
      shortWeekdays = Array.from({ length: 7 }, (_, i) => fmtWs.format(new Date(Date.UTC(2024, 0, 7 + i))));
      months = Array.from({ length: 12 }, (_, i) => fmtM.format(new Date(Date.UTC(2024, i, 15))));
    }
  } catch (_) {}
  return { weekdays, shortWeekdays, months };
}

function registerDynamicLanguage(code, nodeCfg = {}) {
  const clean = String(code || "").trim().toLowerCase().replace(/[^a-z0-9_-]/g, "");
  if (!clean || clean === "mr") return null;
  const preset = COMMON_LANGUAGE_PRESETS[clean] || {};
  const rawBasePath = String(nodeCfg.base_path || preset.base_path || `${clean}/`).trim().replace(/^\/+/, "");
  const basePath = rawBasePath.endsWith("/") ? rawBasePath : `${rawBasePath}/`;

  if (CORE_LANGS.includes(clean)) {
    const existing = LANGUAGE_META[clean];
    if (nodeCfg.name) existing.label = String(nodeCfg.name);
    if (nodeCfg.badge) existing.badge = String(nodeCfg.badge);
    if (nodeCfg.subtitle) existing.subtitle = String(nodeCfg.subtitle);
    return clean;
  }

  const locArrays = LANGUAGE_META[clean] ? {
    weekdays: LANGUAGE_META[clean].weekdays,
    shortWeekdays: LANGUAGE_META[clean].shortWeekdays,
    months: LANGUAGE_META[clean].months
  } : buildDynamicLocaleArrays(clean);

  LANGUAGE_META[clean] = {
    code: clean,
    label: String(nodeCfg.name || preset.name || clean.toUpperCase()),
    badge: String(nodeCfg.badge || preset.badge || "🌐"),
    subtitle: String(nodeCfg.subtitle || preset.subtitle || `${clean.toUpperCase()}`),
    basePath,
    storagePrefix: `${clean}_`,
    useDevanagariDigits: false,
    weekdays: locArrays.weekdays,
    shortWeekdays: locArrays.shortWeekdays,
    months: locArrays.months,
    defaultSunrise: "06:45",
    defaultSunset: "18:30",
    chaturmasTitle: "Chaturmas Period (No Vivah Muhurta)",
    mumbaiNotice: "This calendar follows Mumbai (IST) time"
  };

  if (!SUPPORTED_LANGS.includes(clean)) {
    SUPPORTED_LANGS.push(clean);
  }
  if (!langBuckets[clean]) {
    langBuckets[clean] = createEmptyLangBucket(clean);
  }
  return clean;
}

function hydrateDynamicLanguagesFromVersionConfig() {
  const langsObj = activeVersionConfig?.languages;
  if (!langsObj || typeof langsObj !== "object") return;
  Object.keys(langsObj).forEach(code => {
    const clean = String(code || "").trim().toLowerCase();
    if (!clean || CORE_LANGS.includes(clean)) return;
    registerDynamicLanguage(clean, langsObj[code] || {});
  });
}

let activeLang = "mr";
let hasMasterConfigChanges = false;
let savedNonEnTypingPref = null;
const SUPPORTED_LANGS = ["mr", "en", "hi"];

const DASHBOARD_UI_I18N = {
  mr: {
    _snapshotted: false,
    text: {},
    html: {},
    ph: {},
    title: {}
  },
  en: {
    text: {
      doc_title: "Ved Dindarshika - Admin Control Dashboard",
      pin_title: "Ved Dindarshika Admin",
      pin_subtitle: "Enter your 4-digit secret PIN to edit calendar data & publish updates:",
      pin_error: "❌ Incorrect PIN! Please try again.",
      pin_unlock_btn: "Unlock",
      pin_footer: "🔒 AES-256 GCM Encrypted PIN Vault System",
      brand_short: "Ved",
      header_title: "Ved Dindarshika - Admin Dashboard",
      header_subtitle: "Festivals, Panchang, Native Ads & GitHub Auto-Publish System",
      btn_load_github_lg: "Load from GitHub",
      btn_load_github_sm: "GitHub Load",
      btn_publish: "Publish Live",
      publish_badge: "Unsaved",
      btn_local_save: "Save Local Test",
      local_save_badge: "Changes",
      btn_export_enc: "Download .enc",
      btn_logout: "Logout",
      btn_close_alert: "✕ Close",
      lbl_global_ver: "Global Version:",
      lbl_aarti_ver: "Aarti Version:",
      lbl_photo_ver: "Photo Version:",
      lang_bar_label: "🌐 Language:",
      lang_default_badge: "Default",
      lang_enabled_in_app: "Enabled in App",
      nav_home: "Dashboard (Home)",
      home_langs_title: "App Languages & Calendar Shortcuts",
      home_langs_sub: "Enable/disable languages in the app or jump straight to a language calendar.",
      home_quick_title: "Quick Overview & Shortcuts",
      nav_calendar: "Calendar Panchang",
      nav_rashi: "Rashibhavishya Manager",
      nav_aarti: "Aarti Collection",
      nav_extras: "Panchang Extras",
      nav_panchang_table: "Panchang Table",
      nav_status_photos: "Status Photos",
      nav_whatsapp_photos: "WhatsApp Photos",
      cal_select_year: "Select Year:",
      cal_add_year: "Add Year",
      cal_del_year: "Delete Year",
      cal_grid_hint: "Click any date cell below to edit festivals or panchang details. Primary keys are safely locked.",
      legend_holiday: "Holiday",
      legend_shubh: "Shubh Day",
      legend_ekadashi: "🚩 Ekadashi",
      legend_sankashti: "🕉️ Sankashti",
      legend_pournima: "🌕 Purnima",
      legend_amavasya: "🌑 Amavasya",
      flags_heading: "Ved Dindarshika Feature Flags",
      flags_subtitle: "Toggle app ads & features live (synced directly via GitHub version.json)",
      flag_ads_title: "All Ads (enable_ads)",
      flag_ads_sub: "Master Ads Kill Switch",
      flag_native_title: "Native Ads (native_ads)",
      flag_native_sub: "Calendar & Day Detail screens",
      flag_banner_title: "Banner Ads (enable_banner)",
      flag_banner_sub: "Bottom banner on screens",
      flag_interstitial_title: "Interstitial Ads (enable_interstitial)",
      flag_interstitial_sub: "Full screen ads",
      flag_rewarded_title: "Rewarded Ads (enable_rewarded_ads)",
      flag_rewarded_sub: "Status share unlock (until 12 AM)",
      flag_interval_title: "Interstitial Frequency",
      flag_interval_sub: "Click count (e.g. 4)",
      flag_test_ads_title: "Google Test Ads (force_test)",
      flag_test_ads_sub: "Use AdMob Test IDs",
      flag_status_share_title: "WhatsApp Status Share",
      flag_status_share_sub: "Toggle festival greeting share",
      flag_marquee_title: "Today Ticker Marquee",
      flag_marquee_sub: "Scrolling ticker on Home screen",
      flag_gold_silver_title: "Gold-Silver & Commodities",
      flag_gold_silver_sub: "Home strip & More tab rates",
      flag_status_photo_tab_title: "🖼️ Status Photo Bottom Tab (enable_status_photo_tab)",
      flag_status_photo_tab_sub: "Show/hide the 2nd Status Photo tab in bottom bar",
      rashi_heading: "Daily & Monthly Rashibhavishya Manager",
      rashi_subtitle: "Edit daily & monthly horoscopes for all 12 zodiac signs. Changes sync live to app users.",
      rashi_save_btn: "Save Horoscope Changes",
      rashi_tab_daily: "Daily Horoscope",
      rashi_tab_monthly: "Monthly Horoscope",
      rashi_select_month: "Select Month:",
      aarti_heading: "Aarti Collection Manager",
      aarti_subtitle: "Add, edit, or delete Aartis. Published changes sync directly to the app.",
      aarti_add_btn: "Add New Aarti",
      extras_heading: "Panchang Extras Manager (More Tab)",
      extras_subtitle: "Manage Vivah Muhurta, Chaturthi, Ekadashi & Govt Holidays per year independently.",
      extras_select_year: "📅 Select Year:",
      extras_tab_vivah: "Vivah Muhurta",
      extras_tab_chaturthi: "Chaturthi",
      extras_tab_ekadashi: "Ekadashi",
      extras_tab_holidays: "Govt Holidays",
      chaturmas_heading: "Chaturmas Notice (Vivah Muhurta Excluded Period)",
      chaturmas_sub: "This notice is displayed below Vivah Muhurtas in the app.",
      chaturmas_save_btn: "✓ Save Chaturmas Notice",
      chaturmas_lbl_title: "Title",
      chaturmas_lbl_period: "Period",
      chaturmas_lbl_desc: "Details",
      pt_heading: "Monthly Panchang Master Table (Per-Year Files)",
      pt_sync_btn: "Auto-Fill from Calendar",
      pt_save_meta_btn: "✓ Save Month Info",
      pt_lbl_shaka: "Shaka & Samvat Info",
      pt_lbl_notes: "Special Notes (one per line)",
      pt_lbl_grahasthiti: "Planetary Positions (Grahasthiti - one per line)",
      pt_lbl_grahabadal: "Planetary Transits (Graha Badal - one per line)",
      pt_col_date: "Date / Day",
      pt_col_tithi: "Tithi",
      pt_col_nakshatra: "Nakshatra",
      pt_col_yoga_karana: "Yoga / Karana",
      pt_col_rashi_saur: "Rashi / Solar",
      pt_col_sun: "Sunrise / Sunset",
      pt_col_fest: "Festivals / Special",
      pt_col_action: "Action",
      sp_heading: "Status Photo Manager & Card Generator",
      sp_subtitle: "Only photos uploaded to the server appear in the app; preview and generate 1728×2466 PNG cards here.",
      sp_subtab_preview: "🎨 Card Generator & Live Preview",
      sp_subtab_manage: "🖼️ Uploaded Photos Library",
      sp_card_details_heading: "Card Details & Selection",
      sp_lbl_year: "Select Year",
      sp_lbl_date: "Festival / Special Date",
      sp_lbl_event: "Event:",
      sp_lbl_salutation: "Header Line (Gold Banner)",
      sp_btn_manage_titles: "🏷️ Master / Event Titles",
      sp_lbl_greeting: "Greeting Message",
      sp_lbl_sender: "Sender / Wisher Name",
      sp_btn_refresh: "🔄 Refresh Preview",
      sp_btn_download: "⬇️ Download 1728×2466 PNG",
      sp_live_preview_title: "📱 Live Card Preview (1728 × 2466 px)",
      sp_live_preview_badge: "Exact App Design",
      sp_manage_note: "Note: Deleted photos are removed from app & server after Local Test Save / Live Publish.",
      day_modal_subtitle: "Primary keys (Date/Day) are safely locked",
      day_sec_festivals: "Festivals & Special Occasions",
      day_lbl_fest1: "Festival 1 (Primary)",
      day_lbl_fest2: "Festival 2 (Secondary)",
      day_more_fests_summary: "+ More Festivals (3 to 8 — Optional)",
      day_lbl_fest3: "Festival 3",
      day_lbl_fest4: "Festival 4",
      day_lbl_fest5: "Festival 5",
      day_lbl_fest6: "Festival 6",
      day_lbl_fest7: "Festival 7",
      day_lbl_fest8: "Festival 8",
      day_status_fests_title: "Select Festivals for Greeting / Status Cards:",
      day_status_fests_pill: "Only checked festivals appear in the app Status list",
      day_status_fests_desc: "All festivals show on the calendar, but only checked festivals below will offer WhatsApp Status / Greeting card generation in the app.",
      day_sec_badges: "Holiday & Religious Badges (Toggles)",
      day_chk_holiday: "Public Holiday (Red)",
      day_chk_shubh: "🌸 Shubh Day Badge",
      day_chk_ekadashi: "🚩 Ekadashi (Flag)",
      day_chk_sankashti: "🕉️ Sankashti (Ganesha)",
      day_chk_pournima: "🌕 Purnima (Gold Moon)",
      day_chk_amavasya: "🌑 Amavasya (Dark Moon)",
      day_chk_shravan: "🌿 Shravan Month (Special Highlight)",
      day_sec_panchang: "Panchang Details",
      day_lbl_marathi_month: "Hindu Month",
      day_lbl_tithi: "Tithi",
      day_lbl_nakshatra: "Nakshatra",
      day_lbl_yoga: "Yoga",
      day_lbl_karana: "Karana",
      day_lbl_rashi: "Rashi",
      day_lbl_sunrise: "Sunrise",
      day_lbl_sunset: "Sunset",
      day_lbl_moonrise: "Moonrise",
      day_modal_footer_hint: "Changes are saved to local draft until published.",
      btn_cancel: "Cancel",
      btn_save_changes: "Save Changes",
      aarti_modal_sub: "Enter Aarti title, deity, category & full lyrics below",
      aarti_lbl_emoji: "Symbol / Emoji",
      aarti_lbl_category: "Category",
      aarti_lbl_title: "Aarti Title *",
      aarti_lbl_deity: "Deity / Saint Name",
      aarti_lbl_first_line: "First Line (Optional)",
      aarti_hint_first_line: "If left blank, first line of lyrics is used automatically",
      aarti_lbl_lyrics: "Full Aarti Lyrics *",
      aarti_save_btn: "Save Aarti",
      ext_lbl_select_month: "Select Month *",
      ext_lbl_hindu_month_shaka: "Hindu Month & Shaka *",
      ext_lbl_vivah_dates_pick: "Pick Vivah Dates:",
      btn_clear_all: "Clear All",
      ext_lbl_vivah_dates_text: "Dates (Auto / Editable for App):",
      ext_lbl_vivah_time: "Shubh Muhurta Timing *",
      ext_lbl_vivah_nakshatras: "Auspicious Nakshatras",
      ext_lbl_select_date: "Select Date *",
      ext_lbl_year: "Year",
      ext_lbl_date_for_app: "Date (For App):",
      ext_lbl_day_auto: "Day (Auto):",
      ext_lbl_chat_hindu: "Hindu Month & Paksha *",
      ext_lbl_chat_moonrise: "Moonrise Time *",
      ext_lbl_chat_type: "Chaturthi Type / Name *",
      ext_chk_sankashti: "Sankashti Chaturthi (Uncheck = Vinayak)",
      ext_chk_angarki: "Angarki Sankashti (Tuesday)",
      ext_lbl_ekadashi_name: "Ekadashi Name *",
      ext_lbl_ek_hindu: "Hindu Month & Paksha *",
      ext_lbl_ek_paksha: "Paksha *",
      ext_chk_maha_ek: "Maha Ekadashi (Ashadhi / Kartiki)",
      ext_lbl_ek_sig: "Significance / Info",
      ext_lbl_hol_name: "Holiday Name *",
      ext_lbl_hol_type: "Holiday Type *",
      ext_save_btn: "Save Entry",
      add_yr_title: "📅 Add New Year",
      add_yr_sub: "Blank files for the new year will be generated automatically",
      add_yr_lbl: "Enter New Year (e.g. 2028) *",
      add_yr_list_title: "The following items will be auto-created for this year:",
      add_yr_confirm: "✓ Create Year",
      del_yr_title: "🗑️ Delete Old Year",
      del_yr_sub: "Selected year and all its data files will be removed",
      del_yr_lbl: "Select Year to Delete *",
      del_yr_warn_title: "⚠️ Important Notice:",
      del_yr_confirm: "🗑️ Delete Year",
      set_title: "⚙️ GitHub & App Remote Settings",
      set_sub: "Direct GitHub Auto-Publish and Ad Flags Management",
      set_key_vault_title: "GitHub Key & PIN Vault (1-Click Save)",
      set_key_expired_banner: "⚠️ Your GitHub Key has expired or is missing! Your 4-digit PIN login still works — just paste a new GitHub Key below and save.",
      set_lbl_pin: "4-Digit Secret PIN (Optional — leave blank to keep current PIN):",
      set_pin_hint: "💡 If left blank, the PIN you used to log in will be reused automatically.",
      set_btn_save_key: "Save Key & PIN in One Click",
      set_auto_ver_title: "Auto-Versioning System (Auto Increment)",
      set_footer_hint: "Settings are saved automatically.",
      set_btn_done: "Done",
      pub_step1: "1. Preparing & encrypting all languages...",
      pub_step2: "2. Uploading files & photos to server...",
      pub_step3: "3. Auto-incrementing version.json...",
      pub_step4: "4. Clearing CDN cache & making updates live...",
      pub_btn_done: "Awesome! Close",
      load_lbl_progress: "Progress",
      btn_close: "Close",
      btn_ok: "OK",
      suggest_hint_nav: "Space/Enter: Select • ↑↓: Move",
      suggest_hint_esc: "Esc: Keep English",
      pt_row_lbl_tithi: "Tithi",
      pt_row_lbl_tithi_time: "Tithi End Time",
      pt_row_lbl_nakshatra: "Nakshatra",
      pt_row_lbl_nakshatra_time: "Nakshatra End Time",
      pt_row_lbl_yoga: "Yoga",
      pt_row_lbl_yoga_time: "Yoga Time",
      pt_row_lbl_karana: "Karana",
      pt_row_lbl_karana_time: "Karana Time",
      pt_row_lbl_rashi: "Moon Sign (Rashi)",
      pt_row_lbl_saur: "Solar Date",
      pt_row_lbl_sunrise: "Sunrise",
      pt_row_lbl_sunset: "Sunset",
      pt_row_lbl_moonrise: "Moonrise",
      pt_row_lbl_moonset: "Moonset",
      pt_row_lbl_fests: "Festivals / Special (comma separated)",
      pt_chk_shubh: "Shubh Day",
      pt_chk_ekadashi: "Ekadashi",
      pt_chk_sankashti: "Sankashti",
      pt_chk_purnima: "Purnima",
      pt_chk_amavasya: "Amavasya",
      btn_save: "Save",
      sp_modal_sub: "Select date, year & event to crop circular portrait and preview full card",
      sp_specs_title: "Image Upload Specifications:",
      sp_btn_change: "✏️ Change",
      sp_modal_lbl_date: "Select Festival Date",
      sp_modal_lbl_custom_date: "Or Choose Any Custom Date",
      sp_modal_lbl_event: "Select Event",
      sp_modal_lbl_custom_event: "Custom Event Name",
      sp_repeat_title: "Repeat Yearly for Same Event",
      sp_repeat_desc: "If checked, this photo will automatically match the same festival in future years.",
      sp_lbl_file: "Select Photo File (PNG / JPG / WebP — Max 1 MB)",
      sp_crop_lbl: "🔍 Zoom & Position (Drag inside circle)",
      sp_crop_reset: "Reset",
      sp_circle_preview_lbl: "⭕ Circular Crop Preview (Drag Here)",
      sp_circle_preview_hint: "Drag to adjust position, use slider above to zoom",
      sp_full_preview_lbl: "📱 Full Card Preview (1728 × 2466)",
      sp_btn_save: "✓ Save Status Photo",
      etp_title: "🏷️ Choose Header Titles for Event",
      etp_desc: "Check which header titles from the master list below should appear in the app Radio List for this event. You can also add new titles.",
      etp_btn_add: "+ Add to List",
      etp_master_list_lbl: "Master Title List",
      etp_selected_suffix: "selected",
      etp_btn_select_all: "Select All",
      etp_btn_clear_all: "Clear All",
      etp_btn_save: "✓ Save for This Event"
    },
    html: {
      pt_subtitle: "Each year's data is securely stored in a separate <code class=\"bg-slate-100 px-1 rounded\">panchang_data_{year}.enc</code> file.",
      add_yr_list_items: "<li>Main Calendar (all 365/366 exact dates & weekdays, blank events)</li><li>Independent Extras files: Vivah Muhurta, Chaturthi, Ekadashi, Govt Holidays (blank)</li><li>Rashibhavishya & Panchang Table skeleton</li><li><code>active_years</code> and year block inside <code>version.json</code></li>",
      del_yr_warn_items: "<li><code>active_years</code> and the entire year block in <code>version.json</code> will be removed.</li><li>After clicking <strong>🚀 Publish Live</strong>, all <code>.enc/.json</code> files for that year will be deleted from the server.</li><li>When the app syncs, that year will also be removed from the user's local database.</li>",
      set_key_desc: "Your PIN does not depend on the GitHub Key. Paste a new Key and click the <strong>single button</strong> below to verify it, save it, and update the PIN vault (<code>admin_vault.enc</code>) live on the server.",
      set_auto_ver_desc: "When you click <strong>\"🚀 Publish Live\"</strong> above, the global version in GitHub <code>version.json</code> automatically increments by <strong>+1</strong>, syncing new festivals and settings to all app users!",
      sp_specs_list: "<li><strong>Format & Size:</strong> Any Width × Height <code>PNG</code>, <code>JPG</code>, or <code>WebP</code> image works.</li><li><strong>Exact Circle Crop:</strong> Whatever you position/zoom in the circle below is saved as a crisp <strong>432 × 432 px circular PNG</strong>.</li><li><strong>Max File Size:</strong> Must not exceed <strong>1 MB (1024 KB)</strong>.</li>"
    },
    ph: {
      aarti_search_ph: "Search Aarti, deity or lyrics...",
      extras_search_ph: "Search month, date or name...",
      chaturmas_ph_title: "e.g. Chaturmas Period (Vivah Muhurta Excluded)",
      chaturmas_ph_period: "e.g. 25 July 2026 to 20 November 2026",
      chaturmas_ph_desc: "Enter Chaturmas religious note here...",
      pt_search_ph: "Search tithi, nakshatra, festival or date...",
      pt_ph_shaka: "e.g. Shri Shalivahan Shaka 1948...",
      pt_ph_notes: "Purnima / Amavasya / Special notes (1 per line)...",
      pt_ph_grahasthiti: "e.g. Sun, Mercury in Capricorn...",
      pt_ph_grahabadal: "e.g. 14 Jan: Sun enters Capricorn...",
      sp_ph_salutation: "Leave blank to hide header banner on card",
      sp_ph_sender: "e.g. Rushikesh Thak & Family",
      sp_manage_search_ph: "Search by date or event name...",
      day_ph_fest1: "e.g. Bhaubeej",
      day_ph_fest2: "e.g. Govardhan Puja",
      day_ph_marathi_month: "e.g. Kartik",
      day_ph_tithi: "e.g. Kartik Shukla 2",
      day_ph_nakshatra: "e.g. Anuradha",
      day_ph_yoga: "e.g. Saubhagya",
      day_ph_karana: "e.g. Bava",
      day_ph_rashi: "e.g. Scorpio",
      aarti_ph_custom_cat: "New category",
      aarti_ph_title: "e.g. Shri Gajanan Maharaj Aarti",
      aarti_ph_deity: "e.g. Sant Gajanan Maharaj",
      aarti_ph_first_line: "e.g. Jai Jai Satguru Gajanan...",
      aarti_ph_lyrics: "Paste or type complete Aarti verses here...",
      ext_ph_vivah_hindu_month: "e.g. Paush-Magh (Shaka 1947)",
      ext_ph_vivah_dates: "e.g. 17, 18, 22, 23, 28, 29",
      ext_ph_vivah_time: "e.g. 12:15 PM to 03:30 PM",
      ext_ph_vivah_nakshatras: "e.g. Rohini, Mrigashira, Uttara, Hasta",
      ext_ph_chat_date: "e.g. 6 January 2026",
      ext_ph_chat_day: "e.g. Tuesday",
      ext_ph_chat_hindu: "e.g. Paush Krishna Paksha",
      ext_ph_chat_moonrise: "e.g. 08:52 PM",
      ext_ph_chat_type: "e.g. Sankashti Chaturthi or Vinayak Chaturthi",
      ext_ph_ekadashi_name: "e.g. Devshayani Ashadhi Ekadashi",
      ext_ph_ek_date: "e.g. 25 July 2026",
      ext_ph_ek_day: "e.g. Saturday",
      ext_ph_ek_hindu: "e.g. Ashadha Shukla Paksha",
      ext_ph_ek_sig: "Religious significance of this Ekadashi...",
      ext_ph_hol_name: "e.g. Republic Day",
      ext_ph_hol_date: "e.g. 26 January 2026",
      ext_ph_hol_day: "e.g. Monday",
      set_ph_token: "Paste new Key (ghp_... or github_pat_...) here",
      set_ph_pin: "• • • • (Leave blank to keep current login PIN)",
      pt_row_ph_tithi: "e.g. Shukla 1 / Amavasya",
      pt_row_ph_tithi_time: "e.g. 10:15 AM",
      pt_row_ph_nakshatra: "e.g. Ashwini",
      pt_row_ph_nakshatra_time: "e.g. 08:40 PM",
      pt_row_ph_yoga: "e.g. Siddha / Vishkambha",
      pt_row_ph_yoga_time: "e.g. 02:30 PM",
      pt_row_ph_karana: "e.g. Bava / Balava",
      pt_row_ph_karana_time: "e.g. 11:20 PM",
      pt_row_ph_rashi: "e.g. Aries",
      pt_row_ph_saur: "e.g. Paush 11",
      pt_row_ph_opt: "Optional",
      pt_row_ph_fests: "e.g. Sankashti Chaturthi, Republic Day",
      sp_modal_ph_custom_event: "e.g. Happy Diwali",
      etp_ph_new: "Enter new header title (e.g. ॥ Happy Diwali ॥)"
    },
    title: {
      btn_load_github_title: "Load latest live data directly from GitHub",
      btn_publish_none_title: "No pending changes",
      btn_local_save_title: "Save only to local dashboard/data/ (does not affect Live)",
      btn_export_enc_title: "Download local encrypted file",
      btn_typing_title: "Toggle Marathi phonetic typing (Ctrl+M)",
      btn_logout_title: "Clear session and lock dashboard",
      btn_settings_title: "GitHub token & app feature flags",
      github_badge_title: "Click to open GitHub Key & Settings",
      cal_add_year_title: "Add new year (e.g. 2028)",
      cal_del_year_title: "Delete old year (e.g. 2026)"
    }
  },
  hi: {
    text: {
      doc_title: "वेद दिनदर्शिका - एडमिन कंट्रोल डैशबोर्ड",
      pin_title: "वेद दिनदर्शिका एडमिन",
      pin_subtitle: "त्योहार संपादित करने व ऐप अपडेट करने के लिए ४-अंकों का गुप्त पिन दर्ज करें:",
      pin_error: "❌ गलत पिन! कृपया पुनः प्रयास करें।",
      pin_unlock_btn: "अनलॉक करें",
      pin_footer: "🔒 AES-256 GCM एन्क्रिप्टेड पिन वॉल्ट सिस्टम",
      brand_short: "वेद",
      header_title: "वेद दिनदर्शिका - एडमिन डैशबोर्ड",
      header_subtitle: "त्योहार, उत्सव, पंचांग, Native Ads व GitHub ऑटो-पब्लिश प्रणाली",
      btn_load_github_lg: "GitHub से लोड करें",
      btn_load_github_sm: "GitHub लोड",
      btn_publish: "लाइव पब्लिश करें",
      publish_badge: "बदलाव शेष",
      btn_local_save: "लोकल टेस्ट सेव",
      local_save_badge: "बदलाव",
      btn_export_enc: ".enc डाउनलोड",
      btn_logout: "लॉगआउट",
      btn_close_alert: "✕ बंद करें",
      lbl_global_ver: "ग्लोबल वर्ज़न:",
      lbl_aarti_ver: "आरती वर्ज़न:",
      lbl_photo_ver: "फ़ोटो वर्ज़न:",
      lang_bar_label: "🌐 भाषा (Language):",
      lang_default_badge: "डिफ़ॉल्ट",
      lang_enabled_in_app: "ऐप में सक्रिय (Enabled)",
      nav_home: "डैशबोर्ड (Home)",
      home_langs_title: "भाषा नियंत्रण व कैलेंडर शॉर्टकट (App Languages)",
      home_langs_sub: "यहाँ से ऐप में भाषाएँ चालू/बंद करें या सीधे उस भाषा का कैलेंडर खोलें।",
      home_quick_title: "त्वरित स्थिति व शॉर्टकट",
      nav_calendar: "कैलेंडर पंचांग",
      nav_rashi: "राशिफल प्रबंधन",
      nav_aarti: "आरती संग्रह",
      nav_extras: "पंचांग विशेष",
      nav_panchang_table: "पंचांग तालिका",
      nav_status_photos: "स्टेटस फ़ोटो",
      nav_whatsapp_photos: "WhatsApp फ़ोटो",
      cal_select_year: "वर्ष चुनें:",
      cal_add_year: "नया वर्ष",
      cal_del_year: "वर्ष हटाएं",
      cal_grid_hint: "तिथि या त्योहार बदलने के लिए नीचे किसी भी सेल पर क्लिक करें। प्राथमिक कुंजी सुरक्षित रूप से लॉक हैं।",
      legend_holiday: "अवकाश",
      legend_shubh: "शुभ दिन",
      legend_ekadashi: "🚩 एकादशी",
      legend_sankashti: "🕉️ संकष्टी",
      legend_pournima: "🌕 पूर्णिमा",
      legend_amavasya: "🌑 अमावस्या",
      flags_heading: "वेद दिनदर्शिका महत्वपूर्ण फ़्लैग्स",
      flags_subtitle: "ऐप के विज्ञापन और फ़ीचर्स सीधे चालू या बंद करें (GitHub version.json में सेव होता है)",
      flag_ads_title: "सभी विज्ञापन (enable_ads)",
      flag_ads_sub: "ऐप का मुख्य Kill Switch",
      flag_native_title: "नेटिव विज्ञापन (native_ads)",
      flag_native_sub: "कैलेंडर और विवरण स्क्रीन",
      flag_banner_title: "बैनर विज्ञापन (enable_banner)",
      flag_banner_sub: "स्क्रीन के नीचे बैनर",
      flag_interstitial_title: "इंटरस्टिशियल विज्ञापन (enable_interstitial)",
      flag_interstitial_sub: "फुल स्क्रीन विज्ञापन",
      flag_rewarded_title: "रिवॉर्डेड विज्ञापन (enable_rewarded_ads)",
      flag_rewarded_sub: "स्टेटस शेयर अनलॉक (रात १२ बजे तक)",
      flag_interval_title: "इंटरस्टिशियल अंतराल",
      flag_interval_sub: "क्लिक संख्या (उदा. 4)",
      flag_test_ads_title: "गूगल टेस्ट विज्ञापन (force_test)",
      flag_test_ads_sub: "AdMob टेस्ट ID का उपयोग करें",
      flag_status_share_title: "व्हाट्सऐप स्टेटस शेयर",
      flag_status_share_sub: "त्योहार शेयर बटन चालू/बंद",
      flag_marquee_title: "आज का दिन स्क्रॉलर (Today)",
      flag_marquee_sub: "होम स्क्रीन की स्क्रॉलिंग पट्टी",
      flag_gold_silver_title: "सोना-चांदी व बाज़ार भाव",
      flag_gold_silver_sub: "होम पट्टी व अधिक टैब कार्ड",
      flag_status_photo_tab_title: "🖼️ स्टेटस फ़ोटो बॉटम टैब (enable_status_photo_tab)",
      flag_status_photo_tab_sub: "बॉटम बार में दूसरा स्टेटस फ़ोटो टैब चालू/बंद करें",
      rashi_heading: "दैनिक व मासिक राशिफल प्रबंधन",
      rashi_subtitle: "सभी १२ राशियों का दैनिक व मासिक राशिफल यहां से बदलें। बदलाव ऐप में लाइव दिखेंगे।",
      rashi_save_btn: "राशिफल बदलाव सेव करें",
      rashi_tab_daily: "दैनिक राशिफल (Daily)",
      rashi_tab_monthly: "मासिक राशिफल (Monthly)",
      rashi_select_month: "महीना चुनें:",
      aarti_heading: "आरती संग्रह प्रबंधन",
      aarti_subtitle: "आरती जोड़ें, संपादित करें या हटाएं। बदलाव सेव करने के बाद ऐप में सिंक होंगे।",
      aarti_add_btn: "नई आरती जोड़ें",
      extras_heading: "पंचांग विशेष प्रबंधन (अधिक टैब)",
      extras_subtitle: "विवाह मुहूर्त, चतुर्थी, एकादशी और सरकारी अवकाश प्रत्येक वर्ष के अनुसार अलग से प्रबंधित करें।",
      extras_select_year: "📅 वर्ष चुनें:",
      extras_tab_vivah: "विवाह मुहूर्त",
      extras_tab_chaturthi: "चतुर्थी",
      extras_tab_ekadashi: "एकादशी",
      extras_tab_holidays: "सरकारी अवकाश",
      chaturmas_heading: "चातुर्मास सूचना (विवाह मुहूर्त वर्ज्य अवधि)",
      chaturmas_sub: "यह सूचना ऐप में विवाह मुहूर्तों के नीचे दिखाई जाती है।",
      chaturmas_save_btn: "✓ चातुर्मास सूचना सेव करें",
      chaturmas_lbl_title: "शीर्षक",
      chaturmas_lbl_period: "अवधि",
      chaturmas_lbl_desc: "विवरण",
      pt_heading: "मासिक पंचांग महातालिका (वर्षवार अलग फ़ाइलें)",
      pt_sync_btn: "कैलेंडर से ऑटो-भरें",
      pt_save_meta_btn: "✓ माह की जानकारी सेव करें",
      pt_lbl_shaka: "शक व संवत् जानकारी",
      pt_lbl_notes: "विशेष टिप्पणियां (प्रत्येक पंक्ति में एक)",
      pt_lbl_grahasthiti: "ग्रहस्थिति (प्रत्येक पंक्ति में एक)",
      pt_lbl_grahabadal: "ग्रह परिवर्तन (प्रत्येक पंक्ति में एक)",
      pt_col_date: "तारीख / वार",
      pt_col_tithi: "तिथि",
      pt_col_nakshatra: "नक्षत्र",
      pt_col_yoga_karana: "योग / करण",
      pt_col_rashi_saur: "राशि / सौर",
      pt_col_sun: "सूर्योदय / अस्त",
      pt_col_fest: "त्योहार / विशेष",
      pt_col_action: "कार्य",
      sp_heading: "स्टेटस फ़ोटो प्रबंधन व कार्ड जनरेटर",
      sp_subtitle: "सर्वर पर अपलोड किए गए फ़ोटो ही ऐप में दिखते हैं; यहां से फ़ोटो अपलोड, क्रॉप व प्रीव्यू करें।",
      sp_subtab_preview: "🎨 कार्ड जनरेटर व लाइव प्रीव्यू",
      sp_subtab_manage: "🖼️ अपलोड किए गए फ़ोटो",
      sp_card_details_heading: "कार्ड विवरण व चयन",
      sp_lbl_year: "वर्ष चुनें",
      sp_lbl_date: "त्योहार / विशेष तिथि",
      sp_lbl_event: "प्रसंग (Event):",
      sp_lbl_salutation: "शीर्षक पंक्ति (सुनहरा हेडर)",
      sp_btn_manage_titles: "🏷️ मास्टर / प्रसंग शीर्षक",
      sp_lbl_greeting: "संदेश पाठ",
      sp_lbl_sender: "शुभेच्छुक / प्रेषक नाम",
      sp_btn_refresh: "🔄 प्रीव्यू रिफ़्रेश करें",
      sp_btn_download: "⬇️ 1728×2466 PNG डाउनलोड",
      sp_live_preview_title: "📱 लाइव कार्ड प्रीव्यू (1728 × 2466 px)",
      sp_live_preview_badge: "ऐप के समान डिज़ाइन",
      sp_manage_note: "नोट: हटाए गए फ़ोटो लोकल टेस्ट सेव / लाइव पब्लिश के बाद ऐप और सर्वर से हट जाएंगे।",
      day_modal_subtitle: "प्राथमिक कुंजी (तिथि/वार) सुरक्षित रूप से लॉक हैं",
      day_sec_festivals: "त्योहार व विशेष उत्सव",
      day_lbl_fest1: "त्योहार १ (मुख्य)",
      day_lbl_fest2: "त्योहार २ (दूसरा)",
      day_more_fests_summary: "+ अतिरिक्त त्योहार (३ से ८ — वैकल्पिक)",
      day_lbl_fest3: "त्योहार ३",
      day_lbl_fest4: "त्योहार ४",
      day_lbl_fest5: "त्योहार ५",
      day_lbl_fest6: "त्योहार ६",
      day_lbl_fest7: "त्योहार ७",
      day_lbl_fest8: "त्योहार ८",
      day_status_fests_title: "शुभकामना / स्टेटस कार्ड के लिए त्योहार चुनें:",
      day_status_fests_pill: "केवल चयनित त्योहार ही ऐप की स्टेटस सूची में दिखेंगे",
      day_status_fests_desc: "कैलेंडर में सभी त्योहार दिखेंगे, लेकिन व्हाट्सऐप स्टेटस / कार्ड बनाने के लिए केवल नीचे टिक किए गए त्योहार ही ऐप में दिखेंगे।",
      day_sec_badges: "अवकाश व धार्मिक चिह्न (Toggles)",
      day_chk_holiday: "सार्वजनिक अवकाश (लाल रंग)",
      day_chk_shubh: "🌸 शुभ दिन बैज",
      day_chk_ekadashi: "🚩 एकादशी (ध्वज)",
      day_chk_sankashti: "🕉️ संकष्टी (श्री गणेश)",
      day_chk_pournima: "🌕 पूर्णिमा (स्वर्ण चंद्र)",
      day_chk_amavasya: "🌑 अमावस्या (काला चंद्र)",
      day_chk_shravan: "🌿 श्रावण मास (विशेष हाइलाइट)",
      day_sec_panchang: "पंचांग विवरण",
      day_lbl_marathi_month: "हिंदू माह",
      day_lbl_tithi: "तिथि",
      day_lbl_nakshatra: "नक्षत्र",
      day_lbl_yoga: "योग",
      day_lbl_karana: "करण",
      day_lbl_rashi: "राशि",
      day_lbl_sunrise: "सूर्योदय",
      day_lbl_sunset: "सूर्यास्त",
      day_lbl_moonrise: "चंद्रोदय",
      day_modal_footer_hint: "पब्लिश करने तक बदलाव अस्थायी रूप से सुरक्षित रहेंगे।",
      btn_cancel: "रद्द करें",
      btn_save_changes: "बदलाव सेव करें",
      aarti_modal_sub: "आरती का शीर्षक, देवता, वर्ग व पूरा पाठ यहां दर्ज करें",
      aarti_lbl_emoji: "चिह्न / इमोजी",
      aarti_lbl_category: "वर्ग / श्रेणी (Category)",
      aarti_lbl_title: "आरती का शीर्षक *",
      aarti_lbl_deity: "संबंधित देवता / संत का नाम",
      aarti_lbl_first_line: "पहली पंक्ति (वैकल्पिक)",
      aarti_hint_first_line: "खाली छोड़ने पर आरती की पहली पंक्ति स्वतः ली जाएगी",
      aarti_lbl_lyrics: "आरती का पूरा पाठ (Lyrics) *",
      aarti_save_btn: "आरती सेव करें",
      ext_lbl_select_month: "महीना चुनें *",
      ext_lbl_hindu_month_shaka: "हिंदू माह व शक *",
      ext_lbl_vivah_dates_pick: "विवाह तिथियां चुनें:",
      btn_clear_all: "सभी हटाएं",
      ext_lbl_vivah_dates_text: "तिथियां (ऑटो / ऐप के लिए संपादन योग्य):",
      ext_lbl_vivah_time: "शुभ मुहूर्त समय *",
      ext_lbl_vivah_nakshatras: "शुभ नक्षत्र",
      ext_lbl_select_date: "तिथि चुनें *",
      ext_lbl_year: "वर्ष",
      ext_lbl_date_for_app: "तिथि (ऐप के लिए):",
      ext_lbl_day_auto: "वार (ऑटो):",
      ext_lbl_chat_hindu: "हिंदू माह व पक्ष *",
      ext_lbl_chat_moonrise: "चंद्रोदय समय *",
      ext_lbl_chat_type: "चतुर्थी प्रकार / नाम *",
      ext_chk_sankashti: "संकष्टी चतुर्थी (Uncheck = विनायक)",
      ext_chk_angarki: "अंगारकी संकष्टी (मंगलवार)",
      ext_lbl_ekadashi_name: "एकादशी का नाम *",
      ext_lbl_ek_hindu: "हिंदू माह व पक्ष *",
      ext_lbl_ek_paksha: "पक्ष *",
      ext_chk_maha_ek: "महाएकादशी (आषाढ़ी / कार्तिकी)",
      ext_lbl_ek_sig: "महत्व / जानकारी",
      ext_lbl_hol_name: "अवकाश का नाम *",
      ext_lbl_hol_type: "अवकाश का प्रकार *",
      ext_save_btn: "प्रविष्टि सेव करें",
      add_yr_title: "📅 नया वर्ष जोड़ें",
      add_yr_sub: "नए वर्ष की सभी खाली फ़ाइलें स्वतः बन जाएंगी",
      add_yr_lbl: "नया वर्ष दर्ज करें (उदा. 2028) *",
      add_yr_list_title: "इस वर्ष के लिए निम्नलिखित आइटम स्वतः बनेंगे:",
      add_yr_confirm: "✓ वर्ष बनाएं",
      del_yr_title: "🗑️ पुराना वर्ष हटाएं",
      del_yr_sub: "चयनित वर्ष और उसकी सभी फ़ाइलें हटा दी जाएंगी",
      del_yr_lbl: "हटाने के लिए वर्ष चुनें *",
      del_yr_warn_title: "⚠️ महत्वपूर्ण सूचना:",
      del_yr_confirm: "🗑️ वर्ष हटाएं",
      set_title: "⚙️ GitHub व ऐप रिमोट सेटिंग्स",
      set_sub: "डायरेक्ट GitHub ऑटो-पब्लिश और विज्ञापन फ़्लैग्स प्रबंधन",
      set_key_vault_title: "GitHub Key व पिन वॉल्ट (१-क्लिक सेव)",
      set_key_expired_banner: "⚠️ आपकी GitHub Key समाप्त हो गई है या उपलब्ध नहीं है! आपका ४-अंकों का पिन लॉगिन चालू है — नीचे नई GitHub Key पेस्ट करके सेव करें।",
      set_lbl_pin: "४-अंकों का गुप्त पिन (वैकल्पिक — न बदलना हो तो खाली छोड़ें):",
      set_pin_hint: "💡 खाली छोड़ने पर लॉगिन के लिए इस्तेमाल किया गया पिन स्वतः उपयोग होगा।",
      set_btn_save_key: "Key व पिन एक क्लिक में सेव करें",
      set_auto_ver_title: "ऑटो-वर्ज़निंग सिस्टम (Auto Increment)",
      set_footer_hint: "सेटिंग्स स्वतः सेव होती हैं।",
      set_btn_done: "पूर्ण हुआ",
      pub_step1: "१. सभी भाषाओं का डेटा तैयार व एन्क्रिप्ट करना...",
      pub_step2: "२. सर्वर पर फ़ाइलें व फ़ोटो अपलोड करना...",
      pub_step3: "३. version.json ऑटो-अपडेट करना...",
      pub_step4: "४. CDN कैश क्लियर कर लाइव उपलब्ध कराना...",
      pub_btn_done: "बढ़िया! बंद करें",
      load_lbl_progress: "प्रगति (Progress)",
      btn_close: "बंद करें",
      btn_ok: "ठीक है",
      suggest_hint_nav: "Space/Enter: चुनें • ↑↓: बदलें",
      suggest_hint_esc: "Esc: अंग्रेज़ी रखें",
      pt_row_lbl_tithi: "तिथि",
      pt_row_lbl_tithi_time: "तिथि समाप्ति समय",
      pt_row_lbl_nakshatra: "नक्षत्र",
      pt_row_lbl_nakshatra_time: "नक्षत्र समाप्ति समय",
      pt_row_lbl_yoga: "योग",
      pt_row_lbl_yoga_time: "योग समय",
      pt_row_lbl_karana: "करण",
      pt_row_lbl_karana_time: "करण समय",
      pt_row_lbl_rashi: "चंद्र राशि",
      pt_row_lbl_saur: "सौर दिनांक",
      pt_row_lbl_sunrise: "सूर्योदय",
      pt_row_lbl_sunset: "सूर्यास्त",
      pt_row_lbl_moonrise: "चंद्रोदय",
      pt_row_lbl_moonset: "चंद्रास्त",
      pt_row_lbl_fests: "त्योहार / विशेष (कॉमा से अलग)",
      pt_chk_shubh: "शुभ दिन",
      pt_chk_ekadashi: "एकादशी",
      pt_chk_sankashti: "संकष्टी",
      pt_chk_purnima: "पूर्णिमा",
      pt_chk_amavasya: "अमावस्या",
      btn_save: "सेव करें",
      sp_modal_sub: "तिथि, वर्ष और प्रसंग चुनकर गोलाकार पोर्ट्रेट क्रॉप व कार्ड प्रीव्यू देखें",
      sp_specs_title: "फ़ोटो अपलोड के नियम (Image Specifications):",
      sp_btn_change: "✏️ बदलें",
      sp_modal_lbl_date: "त्योहार की तिथि चुनें",
      sp_modal_lbl_custom_date: "या कोई अन्य तिथि चुनें",
      sp_modal_lbl_event: "प्रसंग चुनें",
      sp_modal_lbl_custom_event: "कस्टम प्रसंग का नाम",
      sp_repeat_title: "हर वर्ष इसी प्रसंग के लिए दोहराएं (Repeat Yearly)",
      sp_repeat_desc: "टिक करने पर अगले वर्ष भी इसी प्रसंग के लिए यह फ़ोटो स्वतः उपयोग होगा।",
      sp_lbl_file: "फ़ोटो फ़ाइल चुनें (PNG / JPG / WebP — अधिकतम 1 MB)",
      sp_crop_lbl: "🔍 ज़ूम व स्थिति (सर्कल के भीतर खींचें)",
      sp_crop_reset: "रीसेट",
      sp_circle_preview_lbl: "⭕ गोलाकार क्रॉप प्रीव्यू (यहीं खींचें)",
      sp_circle_preview_hint: "स्थिति सेट करने के लिए खींचें और ऊपर स्लाइडर से ज़ूम करें",
      sp_full_preview_lbl: "📱 संपूर्ण कार्ड प्रीव्यू (1728 × 2466)",
      sp_btn_save: "✓ स्टेटस फ़ोटो सेव करें",
      etp_title: "🏷️ प्रसंग के लिए मुख्य शीर्षक चुनें",
      etp_desc: "नीचे दी गई मास्टर सूची से चुनें कि इस प्रसंग के लिए ऐप की रेडियो सूची में कौन से शीर्षक दिखें। आप नए शीर्षक भी जोड़ सकते हैं।",
      etp_btn_add: "+ सूची में जोड़ें",
      etp_master_list_lbl: "मास्टर शीर्षक सूची",
      etp_selected_suffix: "चयनित",
      etp_btn_select_all: "सभी चुनें",
      etp_btn_clear_all: "सभी हटाएं",
      etp_btn_save: "✓ इस प्रसंग के लिए सेव करें"
    },
    html: {
      pt_subtitle: "प्रत्येक वर्ष का डेटा अलग <code class=\"bg-slate-100 px-1 rounded\">panchang_data_{वर्ष}.enc</code> फ़ाइल में सुरक्षित सेव होता है।",
      add_yr_list_items: "<li>मुख्य कैलेंडर (सभी ३६५/३६६ सटीक तिथियां व वार, खाली प्रसंग)</li><li>अतिरिक्त फ़ाइलें: विवाह मुहूर्त, चतुर्थी, एकादशी, सरकारी अवकाश (खाली)</li><li>राशिफल व पंचांग तालिका प्रारूप</li><li><code>version.json</code> में <code>active_years</code> और वर्ष ब्लॉक</li>",
      del_yr_warn_items: "<li><code>version.json</code> से <code>active_years</code> और उस वर्ष का पूरा ब्लॉक हट जाएगा।</li><li><strong>🚀 लाइव पब्लिश</strong> दबाने पर सर्वर से उस वर्ष की सभी <code>.enc/.json</code> फ़ाइलें हट जाएंगी।</li><li>ऐप सिंक होने पर उपयोगकर्ता के फोन के लोकल डेटाबेस से भी वह वर्ष हट जाएगा।</li>",
      set_key_desc: "आपका पिन GitHub Key पर निर्भर नहीं है। नई Key पेस्ट करके नीचे <strong>एक ही बटन</strong> दबाने पर Key जांची जाएगी, सेव होगी और पिन वॉल्ट (<code>admin_vault.enc</code>) लाइव सर्वर पर अपडेट हो जाएगा।",
      set_auto_ver_desc: "जब आप ऊपर <strong>\"🚀 लाइव पब्लिश करें\"</strong> दबाएंगे, तो GitHub पर <code>version.json</code> का मुख्य वर्ज़न नंबर स्वतः <strong>+१</strong> बढ़ जाएगा और सभी उपयोगकर्ताओं को नए अपडेट मिल जाएंगे!",
      sp_specs_list: "<li><strong>फॉर्मेट व आकार:</strong> किसी भी Width × Height वाली <code>PNG</code>, <code>JPG</code> या <code>WebP</code> फ़ोटो चलेगी।</li><li><strong>गोलाकार सेव (Exact Circle):</strong> नीचे सर्कल में आप जैसा ड्रैग/ज़ूम करेंगे, वैसा ही सटीक <strong>432 × 432 px गोलाकार PNG</strong> सर्वर पर सेव होगा।</li><li><strong>अधिकतम आकार:</strong> फ़ोटो <strong>1 MB (1024 KB)</strong> से बड़ी न हो।</li>"
    },
    ph: {
      aarti_search_ph: "आरती, देवता या शब्द खोजें...",
      extras_search_ph: "महीना, तिथि या नाम खोजें...",
      chaturmas_ph_title: "उदा. चातुर्मास काल (विवाह मुहूर्त वर्ज्य)",
      chaturmas_ph_period: "उदा. २५ जुलाई २०२६ से २० नवंबर २०२६",
      chaturmas_ph_desc: "चातुर्मास का धार्मिक विवरण यहां लिखें...",
      pt_search_ph: "तिथि, नक्षत्र, त्योहार या तारीख खोजें...",
      pt_ph_shaka: "उदा. श्री शालिवाहन शक १९४८...",
      pt_ph_notes: "पूर्णिमा / अमावस्या / विशेष टिप्पणी (प्रति पंक्ति एक)...",
      pt_ph_grahasthiti: "उदा. सूर्य, बुध मकर राशि में...",
      pt_ph_grahabadal: "उदा. दि. १४ जन. सूर्य मकर राशि में...",
      sp_ph_salutation: "खाली रखने पर कार्ड में शीर्षक पट्टी नहीं दिखेगी",
      sp_ph_sender: "उदा. ऋषिकेश ठक व परिवार",
      sp_manage_search_ph: "तारीख या प्रसंग का नाम खोजें...",
      day_ph_fest1: "उदा. भाई दूज",
      day_ph_fest2: "उदा. गोवर्धन पूजा",
      day_ph_marathi_month: "उदा. कार्तिक",
      day_ph_tithi: "उदा. कार्तिक शु. २",
      day_ph_nakshatra: "उदा. अनुराधा",
      day_ph_yoga: "उदा. सौभाग्य",
      day_ph_karana: "उदा. बव",
      day_ph_rashi: "उदा. वृश्चिक",
      aarti_ph_custom_cat: "नया वर्ग",
      aarti_ph_title: "उदा. श्री गजानन महाराज आरती",
      aarti_ph_deity: "उदा. संत गजानन महाराज",
      aarti_ph_first_line: "उदा. जय जय सद्गुरु गजानना...",
      aarti_ph_lyrics: "यहां आरती के सभी पद लिखें...",
      ext_ph_vivah_hindu_month: "उदा. पौष-माघ (शक १९४७)",
      ext_ph_vivah_dates: "उदा. १७, १८, २२, २३, २८, २९",
      ext_ph_vivah_time: "उदा. दोपहर १२:१५ से ०३:३०",
      ext_ph_vivah_nakshatras: "उदा. रोहिणी, मृगशिरा, उत्तरा, हस्त",
      ext_ph_chat_date: "उदा. ६ जनवरी २०२६",
      ext_ph_chat_day: "उदा. मंगलवार",
      ext_ph_chat_hindu: "उदा. पौष कृष्ण पक्ष",
      ext_ph_chat_moonrise: "उदा. रात ०८:५२",
      ext_ph_chat_type: "उदा. संकष्टी चतुर्थी या विनायक चतुर्थी",
      ext_ph_ekadashi_name: "उदा. देवशयनी आषाढ़ी एकादशी",
      ext_ph_ek_date: "उदा. २५ जुलाई २०२६",
      ext_ph_ek_day: "उदा. शनिवार",
      ext_ph_ek_hindu: "उदा. आषाढ़ शुक्ल पक्ष",
      ext_ph_ek_sig: "इस एकादशी का धार्मिक महत्व...",
      ext_ph_hol_name: "उदा. गणतंत्र दिवस",
      ext_ph_hol_date: "उदा. २६ जनवरी २०२६",
      ext_ph_hol_day: "उदा. सोमवार",
      set_ph_token: "नई Key (ghp_... या github_pat_...) यहां पेस्ट करें",
      set_ph_pin: "• • • • (वर्तमान लॉगिन पिन रखने के लिए खाली छोड़ें)",
      pt_row_ph_tithi: "उदा. शु. १ / अमावस्या",
      pt_row_ph_tithi_time: "उदा. प्रातः १०:१५",
      pt_row_ph_nakshatra: "उदा. अश्विनी",
      pt_row_ph_nakshatra_time: "उदा. रात ०८:४०",
      pt_row_ph_yoga: "उदा. सिद्ध / विष्कंभ",
      pt_row_ph_yoga_time: "उदा. दोप. ०२:३०",
      pt_row_ph_karana: "उदा. बव / बालव",
      pt_row_ph_karana_time: "उदा. रात ११:२०",
      pt_row_ph_rashi: "उदा. मेष",
      pt_row_ph_saur: "उदा. पौष ११",
      pt_row_ph_opt: "वैकल्पिक",
      pt_row_ph_fests: "उदा. संकष्टी चतुर्थी, गणतंत्र दिवस",
      sp_modal_ph_custom_event: "उदा. दीपावली की शुभकामनाएं",
      etp_ph_new: "नया मुख्य शीर्षक लिखें (उदा. ॥ शुभ दीपावली ॥)"
    },
    title: {
      btn_load_github_title: "GitHub से लाइव डेटा लोड करें",
      btn_publish_none_title: "कोई बदलाव शेष नहीं",
      btn_local_save_title: "केवल लोकल dashboard/data/ में सेव करें (Live पर असर नहीं)",
      btn_export_enc_title: "लोकल एन्क्रिप्टेड फ़ाइल डाउनलोड करें",
      btn_typing_title: "मराठी फोनेटिक टाइपिंग चालू/बंद करें (Ctrl+M)",
      btn_logout_title: "सभी सेशन बंद करके सुरक्षित लॉगआउट करें",
      btn_settings_title: "GitHub टोकन व ऐप विज्ञापन फ़्लैग्स",
      github_badge_title: "GitHub Key और सेटिंग्स खोलने के लिए क्लिक करें",
      cal_add_year_title: "नया वर्ष जोड़ें (उदा. 2028)",
      cal_del_year_title: "पुराना वर्ष हटाएं (उदा. 2026)"
    }
  }
};

function snapshotMarathiDomDefaults() {
  const mr = DASHBOARD_UI_I18N.mr;
  if (mr._snapshotted) return;
  if (!("doc_title" in mr.text)) mr.text.doc_title = document.title;
  document.querySelectorAll("[data-i18n]").forEach(el => {
    const k = el.getAttribute("data-i18n");
    if (k && !(k in mr.text)) mr.text[k] = el.textContent;
  });
  document.querySelectorAll("[data-i18n-html]").forEach(el => {
    const k = el.getAttribute("data-i18n-html");
    if (k && !(k in mr.html)) mr.html[k] = el.innerHTML;
  });
  document.querySelectorAll("[data-i18n-ph]").forEach(el => {
    const k = el.getAttribute("data-i18n-ph");
    if (k && !(k in mr.ph)) mr.ph[k] = el.getAttribute("placeholder") || "";
  });
  document.querySelectorAll("[data-i18n-title]").forEach(el => {
    const k = el.getAttribute("data-i18n-title");
    if (k && !(k in mr.title)) mr.title[k] = el.getAttribute("title") || "";
  });
  mr._snapshotted = true;
}

function uiStr(mrText, enText, hiText = mrText) {
  if (activeLang === "en") return enText;
  if (activeLang === "hi") return hiText;
  return mrText;
}

function syncStaticSelectOptionsForLang(lang = activeLang) {
  const months = getActiveMonths(lang);
  ["extraVivahMonthSelect", "extraChaturthiMonthSelect", "extraEkadashiMonthSelect", "extraHolidayMonthSelect"].forEach(id => {
    const sel = document.getElementById(id);
    if (!sel) return;
    Array.from(sel.options).forEach(opt => {
      const mIdx = parseInt(opt.value, 10);
      if (mIdx >= 1 && mIdx <= 12) opt.textContent = months[mIdx - 1];
    });
  });

  const aartiCatMeta = {
    mr: [
      ["गणपती", "गणपती"], ["शंकर", "शंकर"], ["देवी", "देवी"], ["विठ्ठल", "विठ्ठल"],
      ["दत्त", "दत्त"], ["मारुती", "मारुती"], ["इतर", "इतर"], ["प्रार्थना", "प्रार्थना"],
      ["__custom__", "+ नवीन प्रवर्ग लिहा..."]
    ],
    en: [
      ["Ganpati", "Ganpati"], ["Shankar", "Shankar"], ["Devi", "Devi"], ["Vitthal", "Vitthal"],
      ["Datt", "Datt"], ["Maruti", "Maruti"], ["Other", "Other"], ["Prarthana", "Prarthana"],
      ["__custom__", "+ Add new category..."]
    ],
    hi: [
      ["गणेश", "गणेश"], ["शंकर", "शंकर"], ["देवी", "देवी"], ["विट्ठल", "विट्ठल"],
      ["दत्त", "दत्त"], ["मारुती", "मारुती"], ["अन्य", "अन्य"], ["प्रार्थना", "प्रार्थना"],
      ["__custom__", "+ नया वर्ग लिखें..."]
    ]
  };
  const selAartiCat = document.getElementById("aartiInputCategory");
  if (selAartiCat) {
    const prevIdx = selAartiCat.selectedIndex;
    const opts = aartiCatMeta[lang] || aartiCatMeta.mr;
    selAartiCat.innerHTML = opts.map(([v, lbl]) => `<option value="${v}">${lbl}</option>`).join("");
    if (prevIdx >= 0 && prevIdx < opts.length) selAartiCat.selectedIndex = prevIdx;
  }

  const chaturthiMeta = {
    mr: [
      ["", "त्वरित प्रकार निवडा..."],
      ["संकष्टी चतुर्थी", "संकष्टी चतुर्थी"],
      ["अंगारकी संकष्टी चतुर्थी", "अंगारकी संकष्टी चतुर्थी"],
      ["विनायक चतुर्थी", "विनायक चतुर्थी"],
      ["श्री गणेश चतुर्थी (गणेशोत्सव प्रारंभ)", "श्री गणेश चतुर्थी"]
    ],
    en: [
      ["", "Quick select type..."],
      ["Sankashti Chaturthi", "Sankashti Chaturthi"],
      ["Angarki Sankashti Chaturthi", "Angarki Sankashti Chaturthi"],
      ["Vinayak Chaturthi", "Vinayak Chaturthi"],
      ["Shri Ganesh Chaturthi", "Shri Ganesh Chaturthi"]
    ],
    hi: [
      ["", "त्वरित प्रकार चुनें..."],
      ["संकष्टी चतुर्थी", "संकष्टी चतुर्थी"],
      ["अंगारकी संकष्टी चतुर्थी", "अंगारकी संकष्टी चतुर्थी"],
      ["विनायक चतुर्थी", "विनायक चतुर्थी"],
      ["श्री गणेश चतुर्थी (गणेशोत्सव प्रारंभ)", "श्री गणेश चतुर्थी"]
    ]
  };
  const selChatPreset = document.getElementById("extraChaturthiTypePreset");
  if (selChatPreset) {
    const opts = chaturthiMeta[lang] || chaturthiMeta.mr;
    selChatPreset.innerHTML = opts.map(([v, lbl]) => `<option value="${v}">${lbl}</option>`).join("");
  }

  const pakshaMeta = {
    mr: [["शुक्ल पक्ष", "शुक्ल पक्ष"], ["कृष्ण पक्ष", "कृष्ण पक्ष"]],
    en: [["Shukla Paksha", "Shukla Paksha"], ["Krishna Paksha", "Krishna Paksha"]],
    hi: [["शुक्ल पक्ष", "शुक्ल पक्ष"], ["कृष्ण पक्ष", "कृष्ण पक्ष"]]
  };
  const selPaksha = document.getElementById("extraEkadashiPaksha");
  if (selPaksha) {
    const prevIdx = Math.max(0, selPaksha.selectedIndex);
    const opts = pakshaMeta[lang] || pakshaMeta.mr;
    selPaksha.innerHTML = opts.map(([v, lbl]) => `<option value="${v}">${lbl}</option>`).join("");
    if (prevIdx < opts.length) selPaksha.selectedIndex = prevIdx;
  }

  const holidayTypeMeta = {
    mr: [
      ["राष्ट्रीय सुट्टी", "राष्ट्रीय सुट्टी"],
      ["सार्वजनिक सुट्टी", "सार्वजनिक सुट्टी"],
      ["बँक सुट्टी", "बँक सुट्टी"],
      ["ऐच्छिक सुट्टी", "ऐच्छिक सुट्टी"]
    ],
    en: [
      ["National Holiday", "National Holiday"],
      ["Public Holiday", "Public Holiday"],
      ["Bank Holiday", "Bank Holiday"],
      ["Optional Holiday", "Optional Holiday"]
    ],
    hi: [
      ["राष्ट्रीय अवकाश", "राष्ट्रीय अवकाश"],
      ["सार्वजनिक अवकाश", "सार्वजनिक अवकाश"],
      ["बैंक अवकाश", "बैंक अवकाश"],
      ["ऐच्छिक अवकाश", "ऐच्छिक अवकाश"]
    ]
  };
  const selHolType = document.getElementById("extraHolidayType");
  if (selHolType) {
    const prevIdx = Math.max(0, selHolType.selectedIndex);
    const opts = holidayTypeMeta[lang] || holidayTypeMeta.mr;
    selHolType.innerHTML = opts.map(([v, lbl]) => `<option value="${v}">${lbl}</option>`).join("");
    if (prevIdx < opts.length) selHolType.selectedIndex = prevIdx;
  }
}

function applyDashboardLanguageUI(lang = activeLang) {
  snapshotMarathiDomDefaults();
  const dict = DASHBOARD_UI_I18N[lang] || DASHBOARD_UI_I18N.mr;
  const fallback = DASHBOARD_UI_I18N.mr;

  if (document.documentElement) {
    document.documentElement.lang = lang;
  }
  const titleVal = dict.text?.doc_title ?? fallback.text?.doc_title;
  if (typeof titleVal === "string" && titleVal) {
    document.title = titleVal;
  }

  document.querySelectorAll("[data-i18n]").forEach(el => {
    const k = el.getAttribute("data-i18n");
    if (!k) return;
    const val = dict.text?.[k] ?? fallback.text?.[k];
    if (typeof val === "string") el.textContent = val;
  });

  document.querySelectorAll("[data-i18n-html]").forEach(el => {
    const k = el.getAttribute("data-i18n-html");
    if (!k) return;
    const val = dict.html?.[k] ?? fallback.html?.[k];
    if (typeof val === "string") el.innerHTML = val;
  });

  document.querySelectorAll("[data-i18n-ph]").forEach(el => {
    const k = el.getAttribute("data-i18n-ph");
    if (!k) return;
    const val = dict.ph?.[k] ?? fallback.ph?.[k];
    if (typeof val === "string") el.setAttribute("placeholder", val);
  });

  document.querySelectorAll("[data-i18n-title]").forEach(el => {
    const k = el.getAttribute("data-i18n-title");
    if (!k) return;
    const val = dict.title?.[k] ?? fallback.title?.[k];
    if (typeof val === "string") el.setAttribute("title", val);
  });

  const tokInp = document.getElementById("inputGitHubToken");
  const tokToggle = document.getElementById("btnToggleTokenVisibility");
  if (tokToggle) {
    const isHidden = !tokInp || tokInp.type === "password";
    tokToggle.textContent = isHidden
      ? uiStr("👁️ दाखवा", "👁️ Show", "👁️ दिखाएं")
      : uiStr("🙈 लपवा", "🙈 Hide", "🙈 छिपाएं");
  }

  syncStaticSelectOptionsForLang(lang);
  if (typeof updateMarathiTypingButtonUI === "function") updateMarathiTypingButtonUI();
  updateGitHubConnectionStatus();
}

function getLangMeta(lang = activeLang) {
  return LANGUAGE_META[lang] || LANGUAGE_META.mr;
}
function getLangBasePath(lang = activeLang) {
  return getLangMeta(lang).basePath || "";
}
function getLangDataPrefix(lang = activeLang) {
  return `${DATA_V2_PREFIX}${getLangBasePath(lang)}`;
}
function getWhatsappDataPrefix(lang = activeLang) {
  const base = getLangBasePath(lang);
  return base ? `${DATA_V2_PREFIX}${base}whatsappphoto/` : `${DATA_V2_PREFIX}marathi/whatsappphoto/`;
}
function getActiveMonths(lang = activeLang) {
  return getLangMeta(lang).months;
}
function getActiveWeekdays(lang = activeLang) {
  return getLangMeta(lang).weekdays;
}
function getActiveShortWeekdays(lang = activeLang) {
  return getLangMeta(lang).shortWeekdays;
}
function lsKey(base, lang = activeLang) {
  const p = getLangMeta(lang).storagePrefix;
  return `ved_${p}${base}`;
}
function ssKey(base, lang = activeLang) {
  return lsKey(base, lang);
}

// २. सक्रिय स्टेट (Active State)
let currentYear = 2026;
let currentMonth = 11;
let activeCalendarData = [];
let selectedDayData = null;
let cachedVaultBytes = null;

// सर्व सक्रिय वर्षांचा डेटा मेमरी व सेशन कॅशमध्ये ठेवणे (Dynamic Year Cache per language)
let calendarDataCache = {};
let calendarChangedYears = {};
let panchangTableCache = {};
let panchangTableChangedYears = {};
let rashiCacheByYear = {};
let rashiChangedYears = {};
let pendingDeletedYears = [];

// आरती संग्रह डेटा व व्यवस्थापन स्टेट
let activeAartiData = [];
let activeAartiCategory = "सर्व";
let aartiSearchQuery = "";
let hasAartiChanges = false;
let editingAartiId = null;

// पंचांग विशेष (स्वतंत्र विवाह मुहूर्त, चतुर्थी, एकादशी, शासकीय सुट्ट्या) डेटा आणि स्टेट
let vivahMuhurtCache = {};
let vivahChangedYears = {};
let chaturthiCache = {};
let chaturthiChangedYears = {};
let ekadashiCache = {};
let ekadashiChangedYears = {};
let govtHolidaysCache = {};
let govtHolidaysChangedYears = {};
let extrasCurrentYear = 2026;
let extrasActiveSubTab = "vivah"; // "vivah" | "chaturthi" | "ekadashi" | "holidays"
let extrasSearchQuery = "";
let editingExtraIndex = null;
let vivahSelectedDaysSet = new Set();

// मासिक पंचांग तक्ता व्यवस्थापन स्टेट
let ptCurrentYear = 2026;
let ptCurrentMonth = 1;
let ptSearchQuery = "";
let editingPtDayIndex = null;

// स्टेटस फोटो व्यवस्थापन व कार्ड जनरेटर स्टेट
const SP_PHOTO_SUBDIR = "eventphoto/";
let activeStatusPhotosManifest = { version: 1, last_updated: "", items: [] };
let pendingStatusPhotoUploads = {}; // { fileName: base64 }
let pendingStatusPhotoDeletes = new Set(); // fileName
let hasStatusPhotosChanges = false;
let editingStatusPhotoId = null;
let spModalProcessedBase64 = null;
let spModalLoadedImage = null;
let spModalCropState = { zoom: 1, panX: 0, panY: 0, dirty: false };
let spActiveSubTab = "preview";
const spCachedImageObjects = {};

// WhatsApp फोटो व डायनॅमिक Categories व्यवस्थापन स्टेट (v2/{lang}/whatsappphoto/)
const WP_TARGET_SIZE = 800;
const WP_MAX_FILE_KB = 180;
let activeWhatsappPhotosManifest = { version: 1, last_updated: "", categories: [], items: [] };
let pendingWhatsappPhotoUploads = {}; // { fileName: base64 }
let pendingWhatsappPhotoDeletes = new Set(); // fileName
let hasWhatsappPhotosChanges = false;
let wpActiveCategoryFilter = "all";
let editingWpCategoryId = null;
let editingWpPhotoId = null;
let wpModalLoadedImage = null;
let wpModalProcessedBase64 = null;
let wpModalProcessedMeta = { width: WP_TARGET_SIZE, height: WP_TARGET_SIZE, size_kb: 0, ext: "webp" };
let wpSectionListenersBound = false;

// मुख्य शीर्षक मास्टर यादी व इव्हेंट-निहाय शीर्षक मॅपिंग स्टेट
const DEFAULT_MASTER_TITLES = [
  "॥ श्री गणेशाय नमः ॥",
  "॥ पावन स्मृतीस शतशः प्रणाम ॥",
  "॥ विनम्र अभिवादन ॥",
  "॥ भावपूर्ण श्रद्धांजली ॥",
  "॥ जय हिंद • वंदे मातरम् ॥",
  "॥ जय जय महाराष्ट्र माझा ॥",
  "॥ जय भवानी • जय शिवाजी ॥",
  "॥ गणपती बाप्पा मोरया ॥",
  "॥ जय श्री राम ॥",
  "॥ जय श्री कृष्ण ॥",
  "॥ जय हरी विठ्ठल ॥",
  "॥ श्री गुरुदेव दत्त ॥",
  "॥ उदो बोला उदो अंबेचा ॥",
  "॥ शुभ दीपावली ॥",
  "॥ नूतन वर्षाभिनंदन ॥",
  "॥ हर हर महादेव ॥",
  "॥ नमो बुद्धाय ॥",
  "॥ सत्यमेव जयते ॥"
];
const DEFAULT_MASTER_TITLES_EN = [
  "|| Om Shri Ganeshaya Namah ||",
  "|| Humble Tributes ||",
  "|| Warm Greetings ||",
  "|| Happy Festival ||",
  "|| Happy New Year ||",
  "|| Jai Hind • Vande Mataram ||"
];
const DEFAULT_MASTER_TITLES_HI = [
  "॥ श्री गणेशाय नमः ॥",
  "॥ विनम्र श्रद्धांजलि ॥",
  "॥ हार्दिक शुभकामनाएं ॥",
  "॥ जय हिंद • वंदे मातरम् ॥",
  "॥ गणपति बप्पा मोरया ॥",
  "॥ जय श्री राम ॥",
  "॥ नूतन वर्षाभिनंदन ॥"
];
function getDefaultMasterTitles(lang = activeLang) {
  if (lang === "en") return DEFAULT_MASTER_TITLES_EN;
  if (lang === "hi") return DEFAULT_MASTER_TITLES_HI;
  return DEFAULT_MASTER_TITLES;
}
let activeStatusTitlesConfig = { version: 1, last_updated: "", master_titles: [...DEFAULT_MASTER_TITLES], event_titles: {} };
let hasStatusTitlesChanges = false;
let etpCurrentEventName = "";
let etpDraftSelectedSet = new Set();

const langBuckets = { mr: null, en: null, hi: null };
function createEmptyLangBucket(lang) {
  const now = new Date();
  const yr = Math.max(2026, now.getFullYear());
  return {
    lang,
    loaded: false,
    hasUnsavedChanges: false,
    currentYear: yr,
    currentMonth: now.getMonth() + 1,
    activeCalendarData: [],
    calendarDataCache: {},
    calendarChangedYears: {},
    panchangTableCache: {},
    panchangTableChangedYears: {},
    rashiCacheByYear: {},
    rashiChangedYears: {},
    activeRashiData: { daily: {}, monthly: {} },
    hasRashiChanges: false,
    vivahMuhurtCache: {},
    vivahChangedYears: {},
    chaturthiCache: {},
    chaturthiChangedYears: {},
    ekadashiCache: {},
    ekadashiChangedYears: {},
    govtHolidaysCache: {},
    govtHolidaysChangedYears: {},
    extrasCurrentYear: yr,
    ptCurrentYear: yr,
    ptCurrentMonth: 1,
    activeAartiData: [],
    hasAartiChanges: false,
    pendingDeletedYears: [],
    activeStatusPhotosManifest: (() => {
      try {
        const raw = localStorage.getItem(lsKey("draft_status_photos_manifest", lang));
        if (raw) {
          const p = JSON.parse(raw);
          if (p && Array.isArray(p.items)) return p;
        }
      } catch (_) {}
      return { version: 1, last_updated: "", items: [] };
    })(),
    pendingStatusPhotoUploads: (() => {
      try {
        const raw = localStorage.getItem(lsKey("draft_sp_uploads", lang));
        if (raw) return JSON.parse(raw) || {};
      } catch (_) {}
      return {};
    })(),
    pendingStatusPhotoDeletes: (() => {
      try {
        const raw = localStorage.getItem(lsKey("draft_sp_deletes", lang));
        if (raw) return new Set(JSON.parse(raw) || []);
      } catch (_) {}
      return new Set();
    })(),
    hasStatusPhotosChanges: (() => {
      try {
        return !!(localStorage.getItem(lsKey("draft_status_photos_manifest", lang)) ||
          localStorage.getItem(lsKey("draft_sp_uploads", lang)) ||
          localStorage.getItem(lsKey("draft_sp_deletes", lang)));
      } catch (_) { return false; }
    })(),
    activeStatusTitlesConfig: { version: 1, last_updated: "", master_titles: [...getDefaultMasterTitles(lang)], event_titles: {} },
    hasStatusTitlesChanges: false,
    activeWhatsappPhotosManifest: (() => {
      try {
        const raw = localStorage.getItem(lsKey("draft_whatsapp_photos_manifest", lang));
        if (raw) {
          const p = JSON.parse(raw);
          if (p && Array.isArray(p.categories) && Array.isArray(p.items)) return p;
        }
      } catch (_) {}
      return { version: 1, last_updated: "", categories: [], items: [] };
    })(),
    pendingWhatsappPhotoUploads: (() => {
      try {
        const raw = localStorage.getItem(lsKey("draft_wp_uploads", lang));
        if (raw) return JSON.parse(raw) || {};
      } catch (_) {}
      return {};
    })(),
    pendingWhatsappPhotoDeletes: (() => {
      try {
        const raw = localStorage.getItem(lsKey("draft_wp_deletes", lang));
        if (raw) return new Set(JSON.parse(raw) || []);
      } catch (_) {}
      return new Set();
    })(),
    hasWhatsappPhotosChanges: (() => {
      try {
        return !!(localStorage.getItem(lsKey("draft_whatsapp_photos_manifest", lang)) ||
          localStorage.getItem(lsKey("draft_wp_uploads", lang)) ||
          localStorage.getItem(lsKey("draft_wp_deletes", lang)));
      } catch (_) { return false; }
    })()
  };
}
function saveActiveStateToBucket(lang = activeLang) {
  const b = langBuckets[lang] || (langBuckets[lang] = createEmptyLangBucket(lang));
  b.currentYear = currentYear;
  b.currentMonth = currentMonth;
  b.activeCalendarData = activeCalendarData;
  b.calendarDataCache = calendarDataCache;
  b.calendarChangedYears = calendarChangedYears;
  b.panchangTableCache = panchangTableCache;
  b.panchangTableChangedYears = panchangTableChangedYears;
  b.rashiCacheByYear = rashiCacheByYear;
  b.rashiChangedYears = rashiChangedYears;
  b.activeRashiData = activeRashiData;
  b.hasRashiChanges = hasRashiChanges;
  b.vivahMuhurtCache = vivahMuhurtCache;
  b.vivahChangedYears = vivahChangedYears;
  b.chaturthiCache = chaturthiCache;
  b.chaturthiChangedYears = chaturthiChangedYears;
  b.ekadashiCache = ekadashiCache;
  b.ekadashiChangedYears = ekadashiChangedYears;
  b.govtHolidaysCache = govtHolidaysCache;
  b.govtHolidaysChangedYears = govtHolidaysChangedYears;
  b.extrasCurrentYear = extrasCurrentYear;
  b.ptCurrentYear = ptCurrentYear;
  b.ptCurrentMonth = ptCurrentMonth;
  b.activeAartiData = activeAartiData;
  b.hasAartiChanges = hasAartiChanges;
  b.pendingDeletedYears = pendingDeletedYears;
  b.activeStatusPhotosManifest = activeStatusPhotosManifest;
  b.pendingStatusPhotoUploads = pendingStatusPhotoUploads;
  b.pendingStatusPhotoDeletes = pendingStatusPhotoDeletes;
  b.hasStatusPhotosChanges = hasStatusPhotosChanges;
  b.activeStatusTitlesConfig = activeStatusTitlesConfig;
  b.hasStatusTitlesChanges = hasStatusTitlesChanges;
  b.activeWhatsappPhotosManifest = activeWhatsappPhotosManifest;
  b.pendingWhatsappPhotoUploads = pendingWhatsappPhotoUploads;
  b.pendingWhatsappPhotoDeletes = pendingWhatsappPhotoDeletes;
  b.hasWhatsappPhotosChanges = hasWhatsappPhotosChanges;
  b.hasUnsavedChanges = getHasUnsavedChanges(lang);
  return b;
}
function restoreBucketToActiveState(lang) {
  const b = langBuckets[lang] || (langBuckets[lang] = createEmptyLangBucket(lang));
  currentYear = b.currentYear;
  currentMonth = b.currentMonth;
  activeCalendarData = b.activeCalendarData;
  calendarDataCache = b.calendarDataCache;
  calendarChangedYears = b.calendarChangedYears;
  panchangTableCache = b.panchangTableCache;
  panchangTableChangedYears = b.panchangTableChangedYears;
  rashiCacheByYear = b.rashiCacheByYear;
  rashiChangedYears = b.rashiChangedYears;
  activeRashiData = b.activeRashiData;
  hasRashiChanges = b.hasRashiChanges;
  vivahMuhurtCache = b.vivahMuhurtCache;
  vivahChangedYears = b.vivahChangedYears;
  chaturthiCache = b.chaturthiCache;
  chaturthiChangedYears = b.chaturthiChangedYears;
  ekadashiCache = b.ekadashiCache;
  ekadashiChangedYears = b.ekadashiChangedYears;
  govtHolidaysCache = b.govtHolidaysCache;
  govtHolidaysChangedYears = b.govtHolidaysChangedYears;
  extrasCurrentYear = b.extrasCurrentYear;
  ptCurrentYear = b.ptCurrentYear;
  ptCurrentMonth = b.ptCurrentMonth;
  activeAartiData = b.activeAartiData;
  hasAartiChanges = b.hasAartiChanges;
  pendingDeletedYears = b.pendingDeletedYears;
  activeStatusPhotosManifest = b.activeStatusPhotosManifest;
  pendingStatusPhotoUploads = b.pendingStatusPhotoUploads;
  pendingStatusPhotoDeletes = b.pendingStatusPhotoDeletes;
  hasStatusPhotosChanges = b.hasStatusPhotosChanges;
  activeStatusTitlesConfig = b.activeStatusTitlesConfig;
  hasStatusTitlesChanges = b.hasStatusTitlesChanges;
  activeWhatsappPhotosManifest = b.activeWhatsappPhotosManifest || { version: 1, last_updated: "", categories: [], items: [] };
  pendingWhatsappPhotoUploads = b.pendingWhatsappPhotoUploads || {};
  pendingWhatsappPhotoDeletes = b.pendingWhatsappPhotoDeletes || new Set();
  hasWhatsappPhotosChanges = !!b.hasWhatsappPhotosChanges;
  return b;
}

const MARATHI_WEEKDAYS = ["रविवार", "सोमवार", "मंगळवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार"];

// राशीभविष्य व्यवस्थापन स्टेट
const RASHI_LIST = [
  { name: "मेष", symbol: "♈", english: "Aries", rashiSymbolName: "मेंढा", swami: "मंगळ", tatva: "अग्नी", ank: "९", rang: "लाल", disha: "पूर्व",
    pred: "आजचा दिवस ऊर्जा आणि आत्मविश्वासाने भरलेला असेल. अडकलेली कामे गती घेतील. सहकाऱ्यांचे उत्तम सहकार्य लाभेल.",
    career: "नोकरीत नवीन जबाबदारीचे योग आहेत. व्यावसायिकांना चांगला नफा मिळेल.",
    finance: "आर्थिक बाजू भक्कम राहील. अचानक धनलाभाची शक्यता आहे.",
    family: "कुटुंबात आनंदाचे वातावरण राहील. जोडीदाराची उत्तम साथ लाभेल.",
    color: "from-red-500/10 to-rose-500/10 border-red-200 text-red-900" },

  { name: "वृषभ", symbol: "♉", english: "Taurus", rashiSymbolName: "बैल", swami: "शुक्र", tatva: "पृथ्वी", ank: "६", rang: "पांढरा/गुलाबी", disha: "आग्नेय",
    pred: "आज मन प्रसन्न व शांत राहील. कला, संगीत किंवा सर्जनशील क्षेत्रात यश लाभेल.",
    career: "कामात संयम ठेवा, कामाचे कौतुक होईल.",
    finance: "स्थिर उत्पन्नाचे नवीन स्रोत सापडतील.",
    family: "दांपत्य जीवनात गोडवा वाढेल. मानसिक समाधान लाभेल.",
    color: "from-emerald-500/10 to-teal-500/10 border-emerald-200 text-emerald-900" },

  { name: "मिथुन", symbol: "♊", english: "Gemini", rashiSymbolName: "जुळे", swami: "बुध", tatva: "वायू", ank: "५", rang: "हिरवा", disha: "उत्तर",
    pred: "आज तुमच्या संवाद कौशल्याने अवघड कामे सोपी होतील. बौद्धिक चर्चेत मान-सन्मान मिळेल.",
    career: "नवीन व्यावसायिक करारांवर स्वाक्षरी होऊ शकते.",
    finance: "आर्थिक स्थिती चांगली राहील. गुंतवणूक विचारपूर्वक करा.",
    family: "कुटुंबासोबत प्रवासाचे नियोजन ठरेल. मुलांच्या प्रगतीमुळे मन समाधानी राहील.",
    color: "from-amber-500/10 to-yellow-500/10 border-amber-200 text-amber-900" },

  { name: "कर्क", symbol: "♋", english: "Cancer", rashiSymbolName: "खेकडा", swami: "चंद्र", tatva: "जल", ank: "२", rang: "पांढरा/मोती", disha: "वायव्य",
    pred: "आज भावूक निर्णय घेणे टाळा. आध्यात्मिक कार्याकडे ओढ राहील.",
    career: "कामात एकाग्रता ठेवा, कामाचा ताण कमी होईल.",
    finance: "आर्थिक लाभाचे योग जुळून येत आहेत.",
    family: "जुन्या मित्रांची भेट आनंददायी ठरेल. कुटुंबाचे सहकार्य मिळेल.",
    color: "from-sky-500/10 to-blue-500/10 border-sky-200 text-sky-900" },

  { name: "सिंह", symbol: "♌", english: "Leo", rashiSymbolName: "सिंह", swami: "सूर्य", tatva: "अग्नी", ank: "१", rang: "केशरी/पिवळा", disha: "पूर्व",
    pred: "नेतृत्व गुणांना वाव मिळेल. समाजात आणि कामाच्या ठिकाणी तुमची प्रतिष्ठा वाढेल.",
    career: "वरिष्ठांचे मार्गदर्शन मोलाचे ठरेल. नवीन प्रकल्पात यश मिळेल.",
    finance: "उत्पन्नात वाढ होईल, जुनी येणी वसूल होतील.",
    family: "घरातील शुभकार्याचे नियोजन ठरेल. आरोग्य उत्तम राहील.",
    color: "from-orange-500/10 to-amber-500/10 border-orange-200 text-orange-900" },

  { name: "कन्या", symbol: "♍", english: "Virgo", rashiSymbolName: "देवकन्या", swami: "बुध", tatva: "पृथ्वी", ank: "५", rang: "हिरवा/पिवळा", disha: "उत्तर",
    pred: "सूक्ष्म नियोजन करून काम केल्यास मोठे यश मिळेल. अभ्यासात आणि कौशल्यात प्रगती होईल.",
    career: "व्यावसायिकांसाठी नवीन संधी उपलब्ध होतील.",
    finance: "बचतीवर भर द्या. अनावश्यक खर्च नियंत्रणात ठेवा.",
    family: "नातेसंबंधात स्पष्टता ठेवा. आरोग्य निरोगी राहील.",
    color: "from-teal-500/10 to-emerald-500/10 border-teal-200 text-teal-900" },

  { name: "तुळ", symbol: "♎", english: "Libra", rashiSymbolName: "तराजू", swami: "शुक्र", tatva: "वायू", ank: "६", rang: "गुलाबी/पांढरा", disha: "पश्चिम",
    pred: "जीवनशैलीत संतुलन राखणे फायदेशीर ठरेल. सौंदर्य व कलात्मक कामात रुची वाढेल.",
    career: "भागीदारीच्या व्यवसायात नफा होईल.",
    finance: "आर्थिक व्यवहार पारदर्शक ठेवा. शुभ योगांचा लाभ होईल.",
    family: "जोडीदारासोबत मधुर संबंध राहतील. घरातील वातावरण प्रसन्न राहील.",
    color: "from-pink-500/10 to-rose-500/10 border-pink-200 text-pink-900" },

  { name: "वृश्चिक", symbol: "♏", english: "Scorpio", rashiSymbolName: "विंचू", swami: "मंगळ", tatva: "जल", ank: "९", rang: "तांबडा/लाल", disha: "उत्तर",
    pred: "आत्मविश्वास आणि जिद्दीने कठीण कामेही पूर्ण कराल. गूढ शास्त्रांकडे आकर्षण वाढेल.",
    career: "स्पर्धकांवर मात कराल. कामातील अचूकतेचे कौतुक होईल.",
    finance: "गुंतवणुकीतून चांगला परतावा मिळण्याची शक्यता आहे.",
    family: "कुटुंबाचे रक्षण व संगोपन यावर भर राहील. आरोग्य चांगले राहील.",
    color: "from-purple-500/10 to-indigo-500/10 border-purple-200 text-purple-900" },

  { name: "धनु", symbol: "♐", english: "Sagittarius", rashiSymbolName: "धनुष्य", swami: "गुरु", tatva: "अग्नी", ank: "३", rang: "पिवळा/सोनेरी", disha: "ईशान्य",
    pred: "सकारात्मक दृष्टिकोन आणि अभ्यासू वृत्तीमुळे प्रगतीचे मार्ग मोकळे होतील.",
    career: "उच्च शिक्षण व संशोधनात उत्तम यश. प्रवासाचे योग आहेत.",
    finance: "भागीदारी व गुंतवणुकीतून आर्थिक लाभ होईल.",
    family: "धार्मिक व सांस्कृतिक कार्यात सहभाग वाढेल.",
    color: "from-indigo-500/10 to-blue-500/10 border-indigo-200 text-indigo-900" },

  { name: "मकर", symbol: "♑", english: "Capricorn", rashiSymbolName: "मासा/मकर", swami: "शनी", tatva: "पृथ्वी", ank: "८", rang: "निळा/काळा", disha: "दक्षिण",
    pred: "शिस्तबद्ध दिनचर्या आणि कठोर परिश्रमाचे गोड फळ मिळेल.",
    career: "दीर्घकालीन प्रकल्पांमध्ये मोठे यश मिळण्याचे योग आहेत.",
    finance: "मालमत्ता व रिअल इस्टेट व्यवहारात फायदा होईल.",
    family: "वडिलधाऱ्यांचा आशीर्वाद व मार्गदर्शन लाभेल.",
    color: "from-slate-500/10 to-zinc-500/10 border-slate-200 text-slate-900" },

  { name: "कुंभ", symbol: "♒", english: "Aquarius", rashiSymbolName: "कळस", swami: "शनी", tatva: "वायू", ank: "८", rang: "आकाशी/निळा", disha: "पश्चिम",
    pred: "नवीन विचार आणि तंत्रज्ञानाच्या वापराने कामाला गती मिळेल.",
    career: "सोशल मीडिया व इनोव्हेशन क्षेत्रातील लोकांना विशेष यश.",
    finance: "नवीन उत्पन्नाचे मार्ग उघडतील. आर्थिक आव्हाने दूर होतील.",
    family: "मित्रांचे व समाजाचे सहकार्य लाभेल. वातावरण आनंदी राहील.",
    color: "from-cyan-500/10 to-sky-500/10 border-cyan-200 text-cyan-900" },

  { name: "मीन", symbol: "♓", english: "Pisces", rashiSymbolName: "मासे", swami: "गुरु", tatva: "जल", ank: "३", rang: "पिवळा", disha: "ईशान्य",
    pred: "सहानुभूती व सेवाभावी वृत्तीमुळे लोकांचे प्रेम लाभेल. अध्यात्मात प्रगती होईल.",
    career: "कलेच्या व सेवा क्षेत्रातील कामात मोठे यश.",
    finance: "आर्थिक आवक चांगली राहील. दानधर्मावर खर्च होईल.",
    family: "कुटुंबात शांती व समाधान राहील. मानसिक प्रसन्नता लाभेल.",
    color: "from-violet-500/10 to-purple-500/10 border-violet-200 text-violet-900" }
];

let activeRashiMode = "daily";
let activeRashiData = {
  daily: {},
  monthly: {}
};
let hasRashiChanges = false;

function getRashiDisplayMeta(r, lang = activeLang) {
  if (lang === "en") {
    const enExtras = {
      Aries: {
        sym: "Ram", swami: "Mars", tatva: "Fire", ank: "9", rang: "Red", disha: "East",
        pred: "A day filled with energy and confidence. Pending tasks will gain momentum with good support from colleagues.",
        career: "Good prospects for recognition or new responsibilities at work.",
        finance: "Financial stability remains strong; avoid impulsive spending.",
        family: "Warmth and harmony at home; enjoy meaningful time with loved ones."
      },
      Taurus: {
        sym: "Bull", swami: "Venus", tatva: "Earth", ank: "6", rang: "White / Pink", disha: "South-East",
        pred: "A calm and pleasant day ahead. Creative pursuits will bring satisfaction; stay mindful in financial matters.",
        career: "Patience at the workplace brings appreciation.",
        finance: "Keep discretionary expenses in check to maintain your budget.",
        family: "Harmony in relationships and peaceful atmosphere at home."
      },
      Gemini: {
        sym: "Twins", swami: "Mercury", tatva: "Air", ank: "5", rang: "Green", disha: "North",
        pred: "Your communication skills help resolve tricky matters smoothly today. Short travel is possible.",
        career: "Great day for professionals in media, IT, and education.",
        finance: "Finances stay balanced; evaluate options before committing funds.",
        family: "Family plans and light conversations bring joy."
      },
      Cancer: {
        sym: "Crab", swami: "Moon", tatva: "Water", ank: "2", rang: "White / Pearl", disha: "North-West",
        pred: "Avoid emotional decisions today. Spiritual or reflective activities bring peace. Reconnecting with an old friend delights you.",
        career: "Diplomatic handling of workplace matters yields positive results.",
        finance: "Financial dealings run smoothly; steady returns on savings.",
        family: "Affection and understanding prevail at home."
      },
      Leo: {
        sym: "Lion", swami: "Sun", tatva: "Fire", ank: "1", rang: "Orange / Gold", disha: "East",
        pred: "Leadership qualities shine today. Recognition and respect grow in your social and professional circles.",
        career: "Strong support from seniors and mentors at work.",
        finance: "Good financial inflow and recovery of pending dues.",
        family: "Strong backing from family and elders."
      },
      Virgo: {
        sym: "Maiden", swami: "Mercury", tatva: "Earth", ank: "5", rang: "Green / Yellow", disha: "North",
        pred: "Well-planned tasks succeed today. Attention to detail brings clear rewards; take care of rest and diet.",
        career: "Analytical, technical, and financial tasks progress well.",
        finance: "Smart budgeting prevents unexpected outlays.",
        family: "Helpful support from relatives and close friends."
      },
      Libra: {
        sym: "Scales", swami: "Venus", tatva: "Air", ank: "6", rang: "Pink / White", disha: "West",
        pred: "Maintain balance in every decision today. Teamwork and partnerships bring rewarding outcomes.",
        career: "Collaborative efforts lead to strong accomplishments.",
        finance: "New avenues for income may open up.",
        family: "Peace and sweetness in personal relationships."
      },
      Scorpio: {
        sym: "Scorpion", swami: "Mars", tatva: "Water", ank: "9", rang: "Deep Red", disha: "North",
        pred: "Determination and courage help you complete challenging tasks. Research and deep study feel rewarding.",
        career: "You handle competitive or demanding tasks effectively.",
        finance: "Financial resources strengthen steadily.",
        family: "Care and attentiveness toward family needs strengthen bonds."
      },
      Sagittarius: {
        sym: "Archer", swami: "Jupiter", tatva: "Fire", ank: "3", rang: "Yellow", disha: "North-East",
        pred: "Fortune favors your efforts today. Travel or higher learning brings positive momentum.",
        career: "Favorable developments in career or advisory roles.",
        finance: "Financial growth and wise long-term investments.",
        family: "Joyful moments and warm conversations at home."
      },
      Capricorn: {
        sym: "Sea-Goat", swami: "Saturn", tatva: "Earth", ank: "8", rang: "Black / Navy", disha: "South",
        pred: "Hard work earns due respect today. Discipline and patience keep everything on track.",
        career: "Good day to lay the foundation for long-term projects.",
        finance: "Prudent saving keeps finances secure.",
        family: "Guidance from senior family members helps."
      },
      Aquarius: {
        sym: "Water-Bearer", swami: "Saturn", tatva: "Air", ank: "8", rang: "Purple / Sky Blue", disha: "West",
        pred: "Fresh, innovative ideas spark today. Technology and group collaborations move quickly.",
        career: "Strong performance in team projects and creative problem-solving.",
        finance: "Satisfactory financial flow; focus on safe savings.",
        family: "Great support from friends and social circle."
      },
      Pisces: {
        sym: "Fish", swami: "Jupiter", tatva: "Water", ank: "3", rang: "Turmeric Yellow", disha: "North-East",
        pred: "Peace of mind and intuition guide you well today. Creative and compassionate acts bring fulfillment.",
        career: "Success for those in education, healthcare, and service fields.",
        finance: "Steady income flow; keep track of routine expenses.",
        family: "Affection and warmth surround family life."
      }
    }[r.english] || { sym: r.english, swami: "", tatva: "", ank: "1", rang: "Yellow", disha: "East", pred: "", career: "", finance: "", family: "" };
    return {
      key: r.english,
      title: r.english,
      sub: enExtras.sym,
      swami: enExtras.swami,
      tatva: enExtras.tatva,
      ank: enExtras.ank,
      rang: enExtras.rang,
      disha: enExtras.disha,
      pred: enExtras.pred,
      career: enExtras.career,
      finance: enExtras.finance,
      family: enExtras.family
    };
  } else if (lang === "hi") {
    const hiExtras = {
      Aries: {
        name: "मेष", sym: "मेड़ा", swami: "मंगल", tatva: "अग्नि", ank: "९", rang: "लाल", disha: "पूर्व",
        pred: "आज का दिन ऊर्जा और आत्मविश्वास से भरा रहेगा। रुके हुए कार्य गति पकड़ेंगे और सहकर्मियों का उत्तम सहयोग मिलेगा।",
        career: "कार्यक्षेत्र में नई जिम्मेदारी मिलने के योग हैं। व्यापारियों को अच्छा लाभ होगा।",
        finance: "आर्थिक स्थिति मजबूत रहेगी। अचानक धन लाभ की संभावना है।",
        family: "परिवार में सुख-शांति का वातावरण रहेगा। जीवनसाथी का भरपूर सहयोग मिलेगा।"
      },
      Taurus: {
        name: "वृषभ", sym: "बैल", swami: "शुक्र", tatva: "पृथ्वी", ank: "६", rang: "सफेद/गुलाबी", disha: "आग्नेय",
        pred: "आज मन प्रसन्न और शांत रहेगा। कला, संगीत और रचनात्मक कार्यों में सफलता मिलेगी।",
        career: "कार्यस्थल पर धैर्य बनाए रखें, आपके काम की सराहना होगी।",
        finance: "स्थिर आय के नए स्रोत बनेंगे। अनावश्यक खर्च पर नियंत्रण रखें।",
        family: "दांपत्य जीवन में मधुरता बढ़ेगी और मानसिक संतोष प्राप्त होगा।"
      },
      Gemini: {
        name: "मिथुन", sym: "जुड़वां", swami: "बुध", tatva: "वायु", ank: "५", rang: "हरा", disha: "उत्तर",
        pred: "आज आपकी संवाद कला से कठिन कार्य भी सहजता से पूरे होंगे। बौद्धिक चर्चाओं में सम्मान मिलेगा।",
        career: "नए व्यावसायिक समझौतों पर हस्ताक्षर हो सकते हैं।",
        finance: "आर्थिक स्थिति संतुलित रहेगी। निवेश सोच-समझकर करें।",
        family: "परिवार के साथ यात्रा की योजना बन सकती है। संतान की प्रगति से मन प्रसन्न रहेगा।"
      },
      Cancer: {
        name: "कर्क", sym: "केकड़ा", swami: "चंद्र", tatva: "जल", ank: "२", rang: "सफेद/मोती", disha: "वायव्य",
        pred: "आज भावुक होकर निर्णय लेने से बचें। आध्यात्मिक और शांतिपूर्ण कार्यों में मन लगेगा।",
        career: "काम में एकाग्रता बनाए रखें, कार्यभार कम महसूस होगा।",
        finance: "आर्थिक लाभ के सुंदर योग बन रहे हैं।",
        family: "पुराने मित्र से भेंट आनंददायक रहेगी। परिवार का पूरा सहयोग मिलेगा।"
      },
      Leo: {
        name: "सिंह", sym: "सिंह", swami: "सूर्य", tatva: "अग्नि", ank: "१", rang: "केसरिया/पीला", disha: "पूर्व",
        pred: "नेतृत्व क्षमता निखरकर सामने आएगी। समाज और कार्यक्षेत्र में आपकी प्रतिष्ठा बढ़ेगी।",
        career: "वरिष्ठों का मार्गदर्शन महत्वपूर्ण रहेगा। नए प्रोजेक्ट में सफलता मिलेगी।",
        finance: "आय में वृद्धि होगी और रुका हुआ धन प्राप्त हो सकता है।",
        family: "घर में मांगलिक कार्य की योजना बनेगी। स्वास्थ्य उत्तम रहेगा।"
      },
      Virgo: {
        name: "कन्या", sym: "कन्या", swami: "बुध", tatva: "पृथ्वी", ank: "५", rang: "हरा/पीला", disha: "उत्तर",
        pred: "सटीक योजना बनाकर कार्य करने से बड़ी सफलता मिलेगी। अध्ययन और कौशल में प्रगति होगी।",
        career: "व्यापारियों और पेशेवरों के लिए नए अवसर उपलब्ध होंगे।",
        finance: "बचत पर ध्यान दें और फिजूलखर्ची से बचें।",
        family: "रिश्तों में स्पष्टता रखें। परिवार का सहयोग प्राप्त होगा।"
      },
      Libra: {
        name: "तुला", sym: "तराजू", swami: "शुक्र", tatva: "वायु", ank: "६", rang: "गुलाबी/सफेद", disha: "पश्चिम",
        pred: "जीवनशैली में संतुलन बनाए रखना लाभकारी रहेगा। कला और सौंदर्य से जुड़े कार्यों में रुचि बढ़ेगी।",
        career: "साझेदारी के व्यापार में उत्तम लाभ प्राप्त होगा।",
        finance: "आर्थिक लेन-देन में पारदर्शिता रखें। शुभ योगों का लाभ मिलेगा।",
        family: "जीवनसाथी के साथ मधुर संबंध रहेंगे और घर का माहौल खुशनुमा रहेगा।"
      },
      Scorpio: {
        name: "वृश्चिक", sym: "बिच्छू", swami: "मंगल", tatva: "जल", ank: "९", rang: "गहरा लाल", disha: "उत्तर",
        pred: "आत्मविश्वास और दृढ़ इच्छाशक्ति से कठिन कार्य भी पूरे होंगे। शोध और गहन अध्ययन में सफलता मिलेगी।",
        career: "प्रतिस्पर्धियों पर विजय प्राप्त करेंगे। कार्य की सटीकता की प्रशंसा होगी।",
        finance: "निवेश से अच्छा लाभ मिलने की संभावना है।",
        family: "परिवार की आवश्यकताओं के प्रति सजग रहें, संबंध मजबूत होंगे।"
      },
      Sagittarius: {
        name: "धनु", sym: "धनुष", swami: "गुरु", tatva: "अग्नि", ank: "३", rang: "पीला/सुनहरा", disha: "ईशान्य",
        pred: "सकारात्मक दृष्टिकोण और अध्ययनशील प्रवृत्ति से प्रगति के नए मार्ग खुलेंगे।",
        career: "उच्च शिक्षा, शिक्षण और सलाहकार क्षेत्रों में उत्तम सफलता मिलेगी।",
        finance: "साझेदारी और दीर्घकालिक निवेश से आर्थिक लाभ होगा।",
        family: "धार्मिक और सांस्कृतिक कार्यक्रमों में सहभागिता बढ़ेगी।"
      },
      Capricorn: {
        name: "मकर", sym: "मगर", swami: "शनि", tatva: "पृथ्वी", ank: "८", rang: "नीला/काला", disha: "दक्षिण",
        pred: "अनुशासित दिनचर्या और कठिन परिश्रम का मीठा फल अवश्य प्राप्त होगा।",
        career: "दीर्घकालिक परियोजनाओं की नींव रखने के लिए उत्तम दिन है।",
        finance: "संपत्ति और अचल संपत्ति से जुड़े मामलों में लाभ के संकेत हैं।",
        family: "बड़ों का आशीर्वाद और मार्गदर्शन प्राप्त होगा।"
      },
      Aquarius: {
        name: "कुंभ", sym: "कलश", swami: "शनि", tatva: "वायु", ank: "८", rang: "आसमानी/नीला", disha: "पश्चिम",
        pred: "नए विचारों और तकनीक के प्रयोग से कार्यों को नई गति मिलेगी।",
        career: "टीमवर्क, सोशल मीडिया और नवाचार क्षेत्रों से जुड़े लोगों को विशेष सफलता।",
        finance: "आय के नए मार्ग खुलेंगे और आर्थिक चुनौतियां दूर होंगी।",
        family: "मित्रों और सामाजिक दायरे से अच्छा सहयोग मिलेगा।"
      },
      Pisces: {
        name: "मीन", sym: "मछली", swami: "गुरु", tatva: "जल", ank: "३", rang: "पीला", disha: "ईशान्य",
        pred: "सहानुभूति और सेवाभाव से लोगों का प्रेम व सम्मान मिलेगा। आध्यात्मिक उन्नति होगी।",
        career: "शिक्षा, कला और सेवा क्षेत्र के कार्यों में बड़ी सफलता।",
        finance: "आर्थिक आवक संतोषजनक रहेगी। शुभ कार्यों पर व्यय होगा।",
        family: "परिवार में सुख-शांति और आत्मीयता बनी रहेगी।"
      }
    }[r.english] || { name: r.name, sym: r.rashiSymbolName, swami: r.swami, tatva: r.tatva, ank: r.ank, rang: r.rang, disha: r.disha, pred: "", career: "", finance: "", family: "" };
    return {
      key: hiExtras.name,
      title: hiExtras.name,
      sub: hiExtras.sym,
      swami: hiExtras.swami,
      tatva: hiExtras.tatva,
      ank: hiExtras.ank,
      rang: hiExtras.rang,
      disha: hiExtras.disha,
      pred: hiExtras.pred,
      career: hiExtras.career,
      finance: hiExtras.finance,
      family: hiExtras.family
    };
  }
  return {
    key: r.name,
    title: r.name,
    sub: r.rashiSymbolName,
    swami: r.swami,
    tatva: r.tatva,
    ank: r.ank,
    rang: r.rang,
    disha: r.disha,
    pred: lang === "mr" ? r.pred : "",
    career: lang === "mr" ? r.career : "",
    finance: lang === "mr" ? r.finance : "",
    family: lang === "mr" ? r.family : ""
  };
}

function escapeRashiAttr(val) {
  return String(val ?? "")
    .replace(/&/g, "&amp;")
    .replace(/"/g, "&quot;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;");
}

function normalizeRashiPayload(parsed, lang = activeLang) {
  const daily = {};
  const monthly = {};
  const rawDaily = (parsed && typeof parsed.daily === "object" && parsed.daily) ? parsed.daily : {};
  const rawMonthly = (parsed && typeof parsed.monthly === "object" && parsed.monthly) ? parsed.monthly : {};
  const rawRashis = Array.isArray(parsed?.rashis) ? parsed.rashis : [];

  const monthsActive = getActiveMonths(lang);
  const monthsEn = LANGUAGE_META.en.months;
  const monthsMr = LANGUAGE_META.mr.months;
  const monthsHi = LANGUAGE_META.hi.months;

  const findRashiEntry = (keyOrItem) => {
    if (!keyOrItem) return null;
    if (typeof keyOrItem === "string") {
      const low = keyOrItem.trim().toLowerCase();
      return RASHI_LIST.find(r =>
        r.name === keyOrItem ||
        r.english.toLowerCase() === low ||
        getRashiDisplayMeta(r, "hi").key === keyOrItem
      ) || null;
    }
    const idLow = String(keyOrItem.id || "").trim().toLowerCase();
    const enLow = String(keyOrItem.nameEnglish || "").trim().toLowerCase();
    const mrStr = String(keyOrItem.nameMarathi || "").trim();
    return RASHI_LIST.find(r =>
      r.english.toLowerCase() === enLow ||
      r.english.toLowerCase() === idLow ||
      r.name === mrStr ||
      getRashiDisplayMeta(r, "hi").key === mrStr
    ) || null;
  };

  // १. दैनिक डेटा नॉर्मलायझेशन (मराठी/इंग्रजी/हिंदी कोणत्याही कीवरून activeLang कीकडे मॅप करा)
  RASHI_LIST.forEach(r => {
    const meta = getRashiDisplayMeta(r, lang);
    const rKey = meta.key;
    const hiKey = getRashiDisplayMeta(r, "hi").key;
    const candidate = rawDaily[rKey] || rawDaily[r.english] || rawDaily[r.name] || rawDaily[hiKey] || rawDaily[r.english.toLowerCase()];
    if (candidate && typeof candidate === "object") {
      daily[rKey] = { ...candidate };
    }
  });
  Object.keys(rawDaily).forEach(k => {
    if (!daily[k] && rawDaily[k] && typeof rawDaily[k] === "object") {
      const matched = findRashiEntry(k);
      const targetKey = matched ? getRashiDisplayMeta(matched, lang).key : k;
      if (!daily[targetKey]) daily[targetKey] = { ...rawDaily[k] };
    }
  });

  // २. मासिक डेटा नॉर्मलायझेशन (parsed.monthly + parsed.rashis[].monthlyPredictions दोन्ही एकत्र करणे)
  Object.keys(rawMonthly).forEach(mKey => {
    const mBlock = rawMonthly[mKey];
    if (!mBlock || typeof mBlock !== "object") return;
    let idx = monthsActive.indexOf(mKey);
    if (idx < 0) idx = monthsEn.findIndex(m => m.toLowerCase() === String(mKey).toLowerCase());
    if (idx < 0) idx = monthsMr.indexOf(mKey);
    if (idx < 0) idx = monthsHi.indexOf(mKey);
    const targetMonth = idx >= 0 ? monthsActive[idx] : mKey;
    if (!monthly[targetMonth]) monthly[targetMonth] = {};
    Object.keys(mBlock).forEach(rk => {
      const matched = findRashiEntry(rk);
      const targetKey = matched ? getRashiDisplayMeta(matched, lang).key : rk;
      if (mBlock[rk] && typeof mBlock[rk] === "object") {
        monthly[targetMonth][targetKey] = { ...mBlock[rk] };
      }
    });
  });

  rawRashis.forEach((item, idx) => {
    const matched = findRashiEntry(item) || RASHI_LIST[idx];
    if (!matched) return;
    const meta = getRashiDisplayMeta(matched, lang);
    const rKey = meta.key;
    const preds = (item && typeof item.monthlyPredictions === "object" && item.monthlyPredictions) ? item.monthlyPredictions : {};
    Object.keys(preds).forEach(mKey => {
      const predText = String(preds[mKey] || "").trim();
      if (!predText) return;
      let mIdx = monthsActive.indexOf(mKey);
      if (mIdx < 0) mIdx = monthsEn.findIndex(m => m.toLowerCase() === String(mKey).toLowerCase());
      if (mIdx < 0) mIdx = monthsMr.indexOf(mKey);
      if (mIdx < 0) mIdx = monthsHi.indexOf(mKey);
      const targetMonth = mIdx >= 0 ? monthsActive[mIdx] : mKey;
      if (!monthly[targetMonth]) monthly[targetMonth] = {};
      const existing = monthly[targetMonth][rKey];
      if (!existing || !existing.pred) {
        monthly[targetMonth][rKey] = {
          pred: existing?.pred || predText,
          swami: existing?.swami || item.swami || meta.swami,
          tatva: existing?.tatva || item.tatva || meta.tatva,
          shubhAnk: existing?.shubhAnk || item.shubhAnk || meta.ank,
          shubhRang: existing?.shubhRang || item.shubhRang || meta.rang
        };
      }
    });
  });

  const dailyDate = String(parsed?.daily_date || parsed?.dailyDate || "").trim();
  const moonRashi = String(parsed?.moon_rashi || parsed?.moonRashi || "").trim();
  return { daily, monthly, dailyDate, moonRashi };
}

function buildFullRashiJson(year, lang = activeLang) {
  const monthsList = getActiveMonths(lang);
  const selectedMonth = document.getElementById("selRashiMonth")?.value || monthsList[monthsList.length - 1];

  if (!activeRashiData.daily) activeRashiData.daily = {};
  if (!activeRashiData.monthly) activeRashiData.monthly = {};

  const rashisList = RASHI_LIST.map(r => {
    const meta = getRashiDisplayMeta(r, lang);
    const monthlyPreds = {};
    monthsList.forEach(m => {
      const savedMonthly = activeRashiData.monthly?.[m]?.[meta.key];
      if (savedMonthly && savedMonthly.pred) {
        monthlyPreds[m] = savedMonthly.pred;
      } else if (lang === "en") {
        monthlyPreds[m] = `Favorable planetary alignment for ${r.english} in ${m} ${year}. Steady efforts will bring good results.`;
      } else if (lang === "hi") {
        monthlyPreds[m] = `${m} ${year} में ${meta.title} राशि के लिए ग्रहों की स्थिति अनुकूल रहेगी। आपके परिश्रम का उत्तम फल प्राप्त होगा।`;
      } else {
        monthlyPreds[m] = `${m} ${toMarathiDigits(year)} महिन्यात ${meta.title} राशीसाठी ग्रहमानाची अनुकूल साथ लाभेल. परिश्रमाला चांगले फळ मिळेल.`;
      }
    });

    const currentMonthlyForRashi = activeRashiData.monthly?.[selectedMonth]?.[meta.key] || {};

    return {
      id: r.english.toLowerCase(),
      nameMarathi: meta.title,
      nameEnglish: r.english,
      symbol: r.symbol,
      rashiSymbolName: meta.sub,
      swami: currentMonthlyForRashi.swami || meta.swami,
      tatva: currentMonthlyForRashi.tatva || meta.tatva,
      shubhAnk: currentMonthlyForRashi.shubhAnk || meta.ank,
      shubhRang: currentMonthlyForRashi.shubhRang || meta.rang,
      monthlyPredictions: monthlyPreds
    };
  });

  return {
    year: year,
    rashis: rashisList,
    daily: activeRashiData.daily || {},
    monthly: activeRashiData.monthly || {}
  };
}

function renderRashiSection() {
  const grid = document.getElementById("rashiEditorGrid");
  const monthlySel = document.getElementById("rashiMonthlySelectorContainer");
  if (!grid) return;
  grid.innerHTML = "";

  const statusBanner = document.getElementById("rashiAutoStatusBanner");
  if (statusBanner) {
    const langNode = activeLang === "mr" ? activeVersionConfig : activeVersionConfig?.languages?.[activeLang];
    const yrNode = langNode?.years?.[String(currentYear)];
    const rVer = yrNode?.rashi_version || langNode?.rashi_version || 1;
    const dDate = String(activeRashiData?.dailyDate || "").trim();
    const mRashi = String(activeRashiData?.moonRashi || "").trim();
    if (dDate) {
      statusBanner.textContent = uiStr(
        `🤖 ऑटो/दैनिक अपडेट: ${dDate}${mRashi ? ` • चंद्र: ${mRashi}` : ""} (v${rVer})`,
        `🤖 Daily Update: ${dDate}${mRashi ? ` • Moon: ${mRashi}` : ""} (v${rVer})`,
        `🤖 दैनिक अपडेट: ${dDate}${mRashi ? ` • चंद्रमा: ${mRashi}` : ""} (v${rVer})`
      );
    } else {
      statusBanner.textContent = uiStr(
        `✏️ मॅन्युअल / डिफॉल्ट डेटा (rashi_version: v${rVer})`,
        `✏️ Manual / Default Data (rashi_version: v${rVer})`,
        `✏️ मैन्युअल / डिफ़ॉल्ट डेटा (rashi_version: v${rVer})`
      );
    }
    statusBanner.classList.remove("hidden");
  }

  if (monthlySel) {
    if (activeRashiMode === "monthly") {
      monthlySel.classList.remove("hidden");
    } else {
      monthlySel.classList.add("hidden");
    }
  }

  const monthsList = getActiveMonths();
  const selMonthEl = document.getElementById("selRashiMonth");
  const selectedMonth = selMonthEl?.value || monthsList[monthsList.length - 1];

  RASHI_LIST.forEach(r => {
    const meta = getRashiDisplayMeta(r);
    const rKey = meta.key;
    const card = document.createElement("div");
    card.className = `bg-gradient-to-br ${r.color} rounded-2xl p-4 border shadow-sm space-y-3`;

    if (activeRashiMode === "daily") {
      const currPred = activeRashiData.daily?.[rKey]?.pred ?? meta.pred;
      const currCareer = activeRashiData.daily?.[rKey]?.career ?? meta.career;
      const currFinance = activeRashiData.daily?.[rKey]?.finance ?? meta.finance;
      const currFamily = activeRashiData.daily?.[rKey]?.family ?? meta.family;
      const currAnk = activeRashiData.daily?.[rKey]?.shubhAnk ?? meta.ank;
      const currRang = activeRashiData.daily?.[rKey]?.shubhRang ?? meta.rang;
      const currDisha = activeRashiData.daily?.[rKey]?.shubhDisha ?? meta.disha;

      card.innerHTML = `
        <div class="flex items-center justify-between border-b border-black/10 pb-2">
          <div class="flex items-center gap-2">
            <span class="text-2xl">${r.symbol}</span>
            <div>
              <h4 class="font-extrabold text-base leading-tight">${meta.title} (${meta.sub})</h4>
              <span class="text-[10px] opacity-75 uppercase font-semibold">${uiStr("स्वामी", "Lord", "स्वामी")}: ${meta.swami} • ${uiStr("तत्त्व", "Element", "तत्व")}: ${meta.tatva}</span>
            </div>
          </div>
          <span class="text-[10px] font-extrabold bg-purple-200 text-purple-900 px-2 py-0.5 rounded-full shadow-sm">${uiStr("📅 दैनिक", "📅 Daily", "📅 दैनिक")}</span>
        </div>

        <div class="space-y-2 text-xs">
          <div>
            <label class="block font-bold text-slate-700 mb-0.5">${uiStr("⭐ आजचे मुख्य भविष्य:", "⭐ Today's Main Prediction:", "⭐ आज का मुख्य भविष्य:")}</label>
            <textarea id="txtRashi_pred_${rKey}" rows="2" class="w-full text-xs font-medium bg-white/90 border border-slate-300 rounded-xl p-2 focus:outline-none focus:ring-2 focus:ring-purple-500 shadow-inner resize-y">${currPred}</textarea>
          </div>

          <div class="grid grid-cols-1 gap-1.5">
            <div>
              <label class="block font-semibold text-slate-600 mb-0.5">${uiStr("💼 नोकरी/व्यवसाय (Career):", "💼 Career / Work:", "💼 नौकरी / व्यवसाय (Career):")}</label>
              <input type="text" id="txtRashi_career_${rKey}" value="${escapeRashiAttr(currCareer)}" class="w-full text-xs font-medium bg-white/90 border border-slate-300 rounded-lg p-1.5 focus:outline-none focus:ring-1 focus:ring-purple-500">
            </div>
            <div>
              <label class="block font-semibold text-slate-600 mb-0.5">${uiStr("💰 आर्थिक स्थिती (Finance):", "💰 Finance:", "💰 आर्थिक स्थिति (Finance):")}</label>
              <input type="text" id="txtRashi_finance_${rKey}" value="${escapeRashiAttr(currFinance)}" class="w-full text-xs font-medium bg-white/90 border border-slate-300 rounded-lg p-1.5 focus:outline-none focus:ring-1 focus:ring-purple-500">
            </div>
            <div>
              <label class="block font-semibold text-slate-600 mb-0.5">${uiStr("👨‍👩‍👧 कुटुंब व आरोग्य (Family):", "👨‍👩‍👧 Family & Health:", "👨‍👩‍👧 परिवार व स्वास्थ्य (Family):")}</label>
              <input type="text" id="txtRashi_family_${rKey}" value="${escapeRashiAttr(currFamily)}" class="w-full text-xs font-medium bg-white/90 border border-slate-300 rounded-lg p-1.5 focus:outline-none focus:ring-1 focus:ring-purple-500">
            </div>
          </div>

          <div class="grid grid-cols-3 gap-1.5 pt-1">
            <div>
              <label class="block text-[10px] font-bold text-slate-500">${uiStr("शुभ अंक:", "Lucky No.:", "शुभ अंक:")}</label>
              <input type="text" id="txtRashi_ank_${rKey}" value="${escapeRashiAttr(currAnk)}" class="w-full text-xs text-center font-bold bg-white/90 border border-slate-300 rounded-lg p-1">
            </div>
            <div>
              <label class="block text-[10px] font-bold text-slate-500">${uiStr("शुभ रंग:", "Lucky Color:", "शुभ रंग:")}</label>
              <input type="text" id="txtRashi_rang_${rKey}" value="${escapeRashiAttr(currRang)}" class="w-full text-xs text-center font-bold bg-white/90 border border-slate-300 rounded-lg p-1">
            </div>
            <div>
              <label class="block text-[10px] font-bold text-slate-500">${uiStr("शुभ दिशा:", "Lucky Dir.:", "शुभ दिशा:")}</label>
              <input type="text" id="txtRashi_disha_${rKey}" value="${escapeRashiAttr(currDisha)}" class="w-full text-xs text-center font-bold bg-white/90 border border-slate-300 rounded-lg p-1">
            </div>
          </div>
        </div>
      `;
    } else {
      const currPred = activeRashiData.monthly?.[selectedMonth]?.[rKey]?.pred ?? (
        activeLang === "en"
          ? `Favorable planetary alignment for ${meta.title} in ${selectedMonth} ${currentYear}. Steady efforts will bring good results.`
          : activeLang === "hi"
            ? `${selectedMonth} माह में ${meta.title} राशि के लिए शुभ योग बनेंगे। निरंतर प्रयासों से अच्छे परिणाम मिलेंगे।`
            : `${selectedMonth} महिन्यात ${meta.title} राशीसाठी शुभ योग जुळून येतील...`
      );
      const currSwami = activeRashiData.monthly?.[selectedMonth]?.[rKey]?.swami || meta.swami;
      const currTatva = activeRashiData.monthly?.[selectedMonth]?.[rKey]?.tatva || meta.tatva;
      const currAnk = activeRashiData.monthly?.[selectedMonth]?.[rKey]?.shubhAnk || meta.ank;
      const currRang = activeRashiData.monthly?.[selectedMonth]?.[rKey]?.shubhRang || meta.rang;

      card.innerHTML = `
        <div class="flex items-center justify-between border-b border-black/10 pb-2">
          <div class="flex items-center gap-2">
            <span class="text-2xl">${r.symbol}</span>
            <div>
              <h4 class="font-extrabold text-base leading-tight">${meta.title} (${meta.sub})</h4>
              <span class="text-[10px] opacity-75 uppercase font-semibold">${selectedMonth}</span>
            </div>
          </div>
          <span class="text-[10px] font-extrabold bg-indigo-200 text-indigo-900 px-2 py-0.5 rounded-full shadow-sm">${uiStr("🌙 मासिक", "🌙 Monthly", "🌙 मासिक")}</span>
        </div>

        <div class="space-y-2 text-xs">
          <div>
            <label class="block font-bold text-slate-700 mb-0.5">${uiStr(`🔮 ${selectedMonth} महिन्याचे भविष्य:`, `🔮 ${selectedMonth} Monthly Forecast:`, `🔮 ${selectedMonth} माह का राशिफल:`)}</label>
            <textarea id="txtRashi_m_pred_${rKey}" rows="3" class="w-full text-xs font-medium bg-white/90 border border-slate-300 rounded-xl p-2 focus:outline-none focus:ring-2 focus:ring-indigo-500 shadow-inner resize-y">${currPred}</textarea>
          </div>

          <div class="grid grid-cols-2 gap-2">
            <div>
              <label class="block font-semibold text-slate-600 mb-0.5">${uiStr("स्वामी (Swami):", "Ruling Lord:", "स्वामी:")}</label>
              <input type="text" id="txtRashi_m_swami_${rKey}" value="${escapeRashiAttr(currSwami)}" class="w-full text-xs font-medium bg-white/90 border border-slate-300 rounded-lg p-1.5">
            </div>
            <div>
              <label class="block font-semibold text-slate-600 mb-0.5">${uiStr("तत्त्व (Tatva):", "Element:", "तत्व:")}</label>
              <input type="text" id="txtRashi_m_tatva_${rKey}" value="${escapeRashiAttr(currTatva)}" class="w-full text-xs font-medium bg-white/90 border border-slate-300 rounded-lg p-1.5">
            </div>
          </div>

          <div class="grid grid-cols-2 gap-2">
            <div>
              <label class="block font-semibold text-slate-600 mb-0.5">${uiStr("शुभ अंक:", "Lucky Number:", "शुभ अंक:")}</label>
              <input type="text" id="txtRashi_m_ank_${rKey}" value="${escapeRashiAttr(currAnk)}" class="w-full text-xs font-medium bg-white/90 border border-slate-300 rounded-lg p-1.5">
            </div>
            <div>
              <label class="block font-semibold text-slate-600 mb-0.5">${uiStr("शुभ रंग:", "Lucky Color:", "शुभ रंग:")}</label>
              <input type="text" id="txtRashi_m_rang_${rKey}" value="${escapeRashiAttr(currRang)}" class="w-full text-xs font-medium bg-white/90 border border-slate-300 rounded-lg p-1.5">
            </div>
          </div>
        </div>
      `;
    }

    grid.appendChild(card);
  });
}

// रिमोट व्हर्जन व जाहिरात कॉन्फिगरेशन
let activeVersionConfig = {
  version: 55,
  last_updated: "2026-11-29",
  active_years: [2026, 2027],
  aarti_version: 1,
  aarti_file: "aarti_data.enc",
  enable_status_share: false,
  enable_today_marquee: false,
  enable_gold_silver: false,
  enable_ads: true,
  enable_banner_ads: true,
  enable_interstitial_ads: true,
  enable_native_ads: true,
  enable_rewarded_ads: true,
  force_test_ads: false,
  interstitial_interval: 4,
  years: {
    "2026": {
      version: 22,
      calendar_file: "calendar_data_2026.enc",
      vivah_file: "vivah_muhurt_2026.enc",
      chaturthi_file: "chaturthi_2026.enc",
      ekadashi_file: "ekadashi_2026.enc",
      govt_holidays_file: "govt_holidays_2026.enc",
      rashi_file: "rashi_bhavishya_2026.enc",
      panchang_table_file: "panchang_data_2026.enc"
    },
    "2027": {
      version: 26,
      calendar_file: "calendar_data_2027.enc",
      vivah_file: "vivah_muhurt_2027.enc",
      chaturthi_file: "chaturthi_2027.enc",
      ekadashi_file: "ekadashi_2027.enc",
      govt_holidays_file: "govt_holidays_2027.enc",
      rashi_file: "rashi_bhavishya_2027.enc",
      panchang_table_file: "panchang_data_2027.enc"
    }
  }
};

const MARATHI_MONTHS_NAMES = [
  "जानेवारी", "फेब्रुवारी", "मार्च", "एप्रिल", "मे", "जून",
  "जुलै", "ऑगस्ट", "सप्टेंबर", "ऑक्टोबर", "नोव्हेंबर", "डिसेंबर"
];

const MARATHI_DIGITS = ['०', '१', '२', '३', '४', '५', '६', '७', '८', '९'];

function toMarathiDigits(num, lang = activeLang) {
  if (!getLangMeta(lang).useDevanagariDigits) return String(num);
  return String(num).split('').map(c => (c >= '0' && c <= '9') ? MARATHI_DIGITS[parseInt(c)] : c).join('');
}

// ३. Base64 & Binary Utilities
function uint8ArrayToBase64(bytes) {
  let binary = '';
  const len = bytes.byteLength;
  for (let i = 0; i < len; i++) {
    binary += String.fromCharCode(bytes[i]);
  }
  return window.btoa(binary);
}

function base64ToUint8Array(base64) {
  const binaryString = window.atob(base64.replace(/\s/g, ''));
  const len = binaryString.length;
  const bytes = new Uint8Array(len);
  for (let i = 0; i < len; i++) {
    bytes[i] = binaryString.charCodeAt(i);
  }
  return bytes;
}

function utf8ToBase64(str) {
  return window.btoa(unescape(encodeURIComponent(str)));
}

function base64ToUtf8(str) {
  return decodeURIComponent(escape(window.atob(str.replace(/\s/g, ''))));
}

// ४. Web Crypto API द्वारे AES Key इनिशिअलायझेशन
async function initCryptoKey() {
  try {
    if (!window.crypto || !window.crypto.subtle) {
      console.warn("WebCrypto not available in this context");
      return;
    }
    const enc = new TextEncoder();
    const rawKey = enc.encode(AES_SECRET_PHRASE);
    cryptoKey = await window.crypto.subtle.importKey(
      "raw",
      rawKey,
      { name: "AES-GCM" },
      false,
      ["encrypt", "decrypt"]
    );
    console.log("✓ WebCrypto AES-256 GCM Engine Ready");
  } catch (err) {
    console.warn("Crypto init error:", err);
  }
}

// ५. AES-256 GCM कॅलेंडर एन्क्रिप्शन / डिक्रिप्शन
async function encryptPayload(jsonText) {
  if (!window.crypto || !window.crypto.subtle) {
    throw new Error("WebCrypto सिस्टीम उपलब्ध नाही. कृपया HTTPS किंवा http://localhost द्वारे उघडा.");
  }
  if (!cryptoKey) await initCryptoKey();
  const enc = new TextEncoder();
  const data = enc.encode(jsonText);
  const iv = window.crypto.getRandomValues(new Uint8Array(12));

  const encryptedBuf = await window.crypto.subtle.encrypt(
    { name: "AES-GCM", iv: iv, tagLength: 128 },
    cryptoKey,
    data
  );

  const combined = new Uint8Array(12 + encryptedBuf.byteLength);
  combined.set(iv, 0);
  combined.set(new Uint8Array(encryptedBuf), 12);
  return combined;
}

async function decryptPayload(binaryData) {
  if (!window.crypto || !window.crypto.subtle) {
    throw new Error("WebCrypto सिस्टीम उपलब्ध नाही. कृपया HTTPS किंवा http://localhost द्वारे उघडा.");
  }
  if (!cryptoKey) await initCryptoKey();
  const bytes = new Uint8Array(binaryData);
  if (bytes.length < 28) throw new Error("अवैध एन्क्रिप्टेड फाईल");

  const iv = bytes.slice(0, 12);
  const cipherWithTag = bytes.slice(12);

  const decryptedBuf = await window.crypto.subtle.decrypt(
    { name: "AES-GCM", iv: iv, tagLength: 128 },
    cryptoKey,
    cipherWithTag
  );

  const dec = new TextDecoder();
  return dec.decode(decryptedBuf);
}

// ६. सिक्रेट पिन व्हॉल्ट क्रिप्टोग्राफी (PBKDF2 + AES-256 GCM)
async function deriveKeyFromPin(pin) {
  const enc = new TextEncoder();
  const pinKey = await window.crypto.subtle.importKey(
    "raw",
    enc.encode(pin),
    { name: "PBKDF2" },
    false,
    ["deriveKey"]
  );
  return await window.crypto.subtle.deriveKey(
    {
      name: "PBKDF2",
      salt: enc.encode(PIN_VAULT_SALT),
      iterations: 100000,
      hash: "SHA-256"
    },
    pinKey,
    { name: "AES-GCM", length: 256 },
    false,
    ["encrypt", "decrypt"]
  );
}

async function encryptTokenWithPin(token, pin) {
  const key = await deriveKeyFromPin(pin);
  const iv = window.crypto.getRandomValues(new Uint8Array(12));
  const enc = new TextEncoder();
  const cipher = await window.crypto.subtle.encrypt(
    { name: "AES-GCM", iv: iv },
    key,
    enc.encode(token)
  );
  const vault = new Uint8Array(12 + cipher.byteLength);
  vault.set(iv, 0);
  vault.set(new Uint8Array(cipher), 12);
  return vault;
}

async function decryptTokenWithPin(vaultBytes, pin) {
  const key = await deriveKeyFromPin(pin);
  const iv = vaultBytes.slice(0, 12);
  const cipher = vaultBytes.slice(12);
  const decryptedBuf = await window.crypto.subtle.decrypt(
    { name: "AES-GCM", iv: iv },
    key,
    cipher
  );
  const dec = new TextDecoder();
  return dec.decode(decryptedBuf);
}

async function hashPinWithSalt(pin) {
  const enc = new TextEncoder();
  const digest = await window.crypto.subtle.digest("SHA-256", enc.encode(`${PIN_VAULT_SALT}:${pin}`));
  return Array.from(new Uint8Array(digest)).map(b => b.toString(16).padStart(2, "0")).join("");
}

function isValidGitHubTokenFormat(token) {
  const t = (token || "").trim();
  if (!t || /\s/.test(t)) return false;
  return t.startsWith("ghp_") || t.startsWith("github_pat_") || t.length >= 20;
}

async function verifyGitHubTokenLive(token) {
  const t = (token || "").trim();
  if (!isValidGitHubTokenFormat(t)) {
    return { valid: false, expired: true, status: 400 };
  }
  try {
    const res = await fetch(`https://api.github.com/user?t=${Date.now()}`, {
      headers: {
        "Authorization": `Bearer ${t}`,
        "Accept": "application/vnd.github.v3+json"
      }
    });
    if (res.ok) {
      const user = await res.json().catch(() => ({}));
      return { valid: true, expired: false, login: user?.login || "" };
    }
    if (res.status === 401 || res.status === 403) {
      return { valid: false, expired: true, status: res.status };
    }
    return { valid: false, expired: false, status: res.status };
  } catch (_) {
    return { valid: false, expired: false, networkError: true };
  }
}

function openSettingsForKeyUpdate(reasonMsg = "") {
  const banner = document.getElementById("keyExpiredBanner");
  if (banner) {
    if (reasonMsg) banner.textContent = `⚠️ ${reasonMsg}`;
    banner.classList.remove("hidden");
  }
  const modal = document.getElementById("settingsModal");
  if (modal) modal.classList.remove("hidden");
  setTimeout(() => document.getElementById("inputGitHubToken")?.focus(), 120);
}

// ७. सूचना दाखवणे (Alert Helper)
function showAlert(message, type = "green") {
  const alertEl = document.getElementById("statusAlert");
  const textEl = document.getElementById("statusAlertText");
  if (!alertEl || !textEl) return;
  textEl.textContent = message;
  alertEl.className = "p-3.5 rounded-xl text-sm font-medium flex items-center justify-between shadow-sm transition " +
    (type === "green" ? "bg-emerald-50 text-emerald-800 border border-emerald-200" :
     type === "blue" ? "bg-blue-50 text-blue-800 border border-blue-200" :
     "bg-red-50 text-red-800 border border-red-200");
  alertEl.classList.remove("hidden");
  setTimeout(() => { alertEl.classList.add("hidden"); }, 6000);
}

// ८. GitHub API इंटिग्रेशन
function getGitHubCredentials() {
  const token = sessionStorage.getItem("ved_github_token") || "";
  const repo = localStorage.getItem("ved_github_repo") || "rushikesh143143/VedDindarshika";
  const branch = localStorage.getItem("ved_github_branch") || "main";
  return { token, repo, branch };
}

function updateGitHubConnectionStatus() {
  const { token, repo } = getGitHubCredentials();
  const badge = document.getElementById("githubStatusBadge");
  const tokenStatusText = document.getElementById("tokenStatusText");
  const repoLabel = document.getElementById("repoNameLabel");
  const vaultStatus = document.getElementById("vaultStatusBadge");
  const expiredBanner = document.getElementById("keyExpiredBanner");
  const isUnlocked = sessionStorage.getItem("ved_admin_unlocked") === "true";

  if (repoLabel) repoLabel.textContent = `Repo: ${repo}`;

  if (isValidGitHubTokenFormat(token) && !githubTokenExpiredState) {
    if (badge) {
      badge.className = "cursor-pointer flex items-center gap-1 px-2.5 py-0.5 rounded-full font-bold bg-emerald-100 text-emerald-800 border border-emerald-300 hover:opacity-85 transition";
      badge.innerHTML = `<span class="w-2 h-2 rounded-full bg-emerald-500 animate-pulse"></span> GitHub: ${uiStr("कनेक्टेड", "Connected", "कनेक्टेड")}`;
    }
    if (tokenStatusText) {
      tokenStatusText.className = "text-[11px] font-bold px-2 py-0.5 rounded bg-emerald-100 text-emerald-800";
      tokenStatusText.textContent = uiStr("✓ सुरक्षित सेव्ह आहे", "✓ Securely Saved", "✓ सुरक्षित सेव है");
    }
    if (vaultStatus) {
      vaultStatus.className = "text-[10px] font-bold px-2 py-0.5 rounded bg-emerald-100 text-emerald-800";
      vaultStatus.textContent = uiStr("✓ व्हॉल्ट सक्रिय", "✓ Vault Active", "✓ वॉल्ट सक्रिय");
    }
    if (expiredBanner) expiredBanner.classList.add("hidden");
  } else if (isUnlocked) {
    if (badge) {
      badge.className = "cursor-pointer flex items-center gap-1 px-2.5 py-0.5 rounded-full font-bold bg-red-100 text-red-800 border border-red-300 hover:opacity-85 transition";
      badge.innerHTML = `<span class="w-2 h-2 rounded-full bg-red-600 animate-ping"></span> ${uiStr("🔑 Key एक्सपायर — नवीन टाका", "🔑 Key Expired — Enter New", "🔑 Key समाप्त — नई दर्ज करें")}`;
    }
    if (tokenStatusText) {
      tokenStatusText.className = "text-[11px] font-bold px-2 py-0.5 rounded bg-red-100 text-red-800";
      tokenStatusText.textContent = githubTokenExpiredState
        ? uiStr("❌ Key एक्सपायर", "❌ Key Expired", "❌ Key समाप्त")
        : uiStr("नवीन Key आवश्यक", "New Key Required", "नई Key आवश्यक");
    }
    if (vaultStatus) {
      vaultStatus.className = "text-[10px] font-bold px-2 py-0.5 rounded bg-emerald-100 text-emerald-800";
      vaultStatus.textContent = uiStr("✓ पिन अनलॉक", "✓ PIN Unlocked", "✓ पिन अनलॉक");
    }
  } else {
    if (badge) {
      badge.className = "cursor-pointer flex items-center gap-1 px-2.5 py-0.5 rounded-full font-bold bg-amber-100 text-amber-800 border border-amber-300 hover:opacity-85 transition";
      badge.innerHTML = `<span class="w-2 h-2 rounded-full bg-amber-500"></span> ${uiStr("🔐 पिन आवश्यक", "🔐 PIN Required", "🔐 पिन आवश्यक")}`;
    }
    if (tokenStatusText) {
      tokenStatusText.className = "text-[11px] font-bold px-2 py-0.5 rounded bg-amber-100 text-amber-800";
      tokenStatusText.textContent = uiStr("टोकन आवश्यक", "Token Required", "टोकन आवश्यक");
    }
    if (vaultStatus) {
      vaultStatus.className = "text-[10px] font-bold px-2 py-0.5 rounded bg-amber-100 text-amber-800";
      vaultStatus.textContent = uiStr("पिन आवश्यक", "PIN Required", "पिन आवश्यक");
    }
  }
}

const LIVE_DATA_REPO = "rushikesh143143/VedDindarshikaData";
const SOURCE_CODE_REPO = "rushikesh143143/VedDindarshika";
const DATA_V2_PREFIX = "v2/";

async function fetchDashboardDataFile(fileName, expectedType = "enc", lang = activeLang) {
  const isLocal = isLocalDashboardHost();
  const basePath = getLangBasePath(lang);
  const v2Candidates = isLocal
    ? [`data/${DATA_V2_PREFIX}${basePath}${fileName}`, `${DATA_V2_PREFIX}${basePath}${fileName}`]
    : [`${DATA_V2_PREFIX}${basePath}${fileName}`, `https://veddindarshikadata.pages.dev/${DATA_V2_PREFIX}${basePath}${fileName}`];
  const v1Candidates = (lang === "mr")
    ? (isLocal ? [`data/${fileName}`, `${fileName}`] : [`${fileName}`, `https://veddindarshikadata.pages.dev/${fileName}`])
    : [];
  const candidates = [...v2Candidates, ...v1Candidates];

  for (const baseUrl of candidates) {
    try {
      const res = await fetch(`${baseUrl}?t=${Date.now()}`);
      if (!res.ok) continue;
      const contentType = (res.headers.get("content-type") || "").toLowerCase();
      if (contentType.includes("text/html")) continue;

      if (expectedType === "json") {
        const txt = await res.text();
        if (!txt || txt.trimStart().startsWith("<")) continue;
        return JSON.parse(txt);
      } else {
        const buf = await res.arrayBuffer();
        if (!buf || buf.byteLength < 16) continue;
        const decJson = await decryptPayload(new Uint8Array(buf));
        return JSON.parse(decJson);
      }
    } catch (_) {
      // पुढील फॉलबॅक URL तपासा
    }
  }
  return null;
}

async function fetchGitHubFileFromRepo(repo, filePath, branch = "main") {
  const { token } = getGitHubCredentials();
  const headers = { "Accept": "application/vnd.github.v3+json" };
  if (token) headers["Authorization"] = `Bearer ${token.trim()}`;

  const res = await fetch(`https://api.github.com/repos/${repo}/contents/${filePath}?ref=${branch}&t=${Date.now()}`, {
    headers: headers
  });

  if (!res.ok) {
    if (res.status === 404) return null;
    if (res.status === 401) {
      githubTokenExpiredState = true;
      updateGitHubConnectionStatus();
      throw new Error("GitHub Key एक्सपायर झाली आहे (401)! कृपया ⚙️ Settings मध्ये नवीन Key टाका.");
    }
    throw new Error(`GitHub API Error (${repo}/${filePath} - ${res.status}): ${await res.text()}`);
  }
  return await res.json();
}

async function pushGitHubFileToRepo(repo, filePath, contentBase64, commitMessage, branch = "main") {
  const { token } = getGitHubCredentials();
  if (!token) throw new Error("GitHub Key आढळली नाही! कृपया ⚙️ Settings मध्ये नवीन Key टाका.");

  const existingFile = await fetchGitHubFileFromRepo(repo, filePath, branch);
  const existingSha = existingFile ? existingFile.sha : null;

  const body = {
    message: commitMessage,
    content: contentBase64,
    branch: branch
  };
  if (existingSha) body.sha = existingSha;

  const res = await fetch(`https://api.github.com/repos/${repo}/contents/${filePath}`, {
    method: "PUT",
    headers: {
      "Authorization": `Bearer ${token.trim()}`,
      "Accept": "application/vnd.github.v3+json",
      "Content-Type": "application/json"
    },
    body: JSON.stringify(body)
  });

  if (!res.ok) {
    if (res.status === 401) {
      githubTokenExpiredState = true;
      updateGitHubConnectionStatus();
      throw new Error("GitHub Key एक्सपायर झाली आहे (401)! कृपया ⚙️ Settings मध्ये नवीन Key टाका.");
    }
    const errText = await res.text();
    throw new Error(`GitHub Commit Error (${repo}/${filePath} - ${res.status}): ${errText}`);
  }
  return await res.json();
}

async function deleteGitHubFileFromRepo(repo, filePath, commitMessage, branch = "main") {
  const { token } = getGitHubCredentials();
  if (!token) throw new Error("GitHub Key आढळली नाही! कृपया ⚙️ Settings मध्ये नवीन Key टाका.");

  const existingFile = await fetchGitHubFileFromRepo(repo, filePath, branch);
  if (!existingFile || !existingFile.sha) return null;

  const res = await fetch(`https://api.github.com/repos/${repo}/contents/${filePath}`, {
    method: "DELETE",
    headers: {
      "Authorization": `Bearer ${token.trim()}`,
      "Accept": "application/vnd.github.v3+json",
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      message: commitMessage,
      sha: existingFile.sha,
      branch: branch
    })
  });

  if (!res.ok && res.status !== 404) {
    if (res.status === 401) {
      githubTokenExpiredState = true;
      updateGitHubConnectionStatus();
      throw new Error("GitHub Key एक्सपायर झाली आहे (401)! कृपया ⚙️ Settings मध्ये नवीन Key टाका.");
    }
    const errText = await res.text();
    throw new Error(`GitHub Delete Error (${repo}/${filePath} - ${res.status}): ${errText}`);
  }
  return true;
}

async function fetchGitHubFile(filePath) {
  const { repo, branch } = getGitHubCredentials();
  return await fetchGitHubFileFromRepo(repo, filePath, branch);
}

async function pushGitHubFile(filePath, contentBase64, commitMessage, existingSha = null) {
  const { repo, branch } = getGitHubCredentials();
  return await pushGitHubFileToRepo(repo, filePath, contentBase64, commitMessage, branch);
}

// ९. जाहिरात, व्हर्जन व बहुभाषिक UI
function getLangVersionNode(lang = activeLang, createIfMissing = false) {
  if (lang === "mr") return activeVersionConfig;
  if (!activeVersionConfig.languages && !createIfMissing) return null;
  if (!activeVersionConfig.languages) activeVersionConfig.languages = {};
  if (!activeVersionConfig.languages[lang] && createIfMissing) {
    const meta = getLangMeta(lang);
    const defaultYears = Array.isArray(activeVersionConfig.active_years) && activeVersionConfig.active_years.length > 0
      ? [...activeVersionConfig.active_years]
      : [2026, 2027];
    const yearsObj = {};
    defaultYears.forEach(yr => {
      const yStr = String(yr);
      yearsObj[yStr] = {
        version: 1,
        calendar_file: `calendar_data_${yStr}.enc`,
        vivah_file: `vivah_muhurt_${yStr}.enc`,
        chaturthi_file: `chaturthi_${yStr}.enc`,
        ekadashi_file: `ekadashi_${yStr}.enc`,
        govt_holidays_file: `govt_holidays_${yStr}.enc`,
        rashi_file: `rashi_bhavishya_${yStr}.enc`,
        panchang_table_file: `panchang_data_${yStr}.enc`,
        rashi_version: 1
      };
    });
    const dNow = new Date();
    activeVersionConfig.languages[lang] = {
      enabled: (lang === "en"),
      name: meta.label,
      badge: meta.badge || "",
      subtitle: meta.subtitle || "",
      base_path: meta.basePath,
      version: 1,
      last_updated: `${dNow.getFullYear()}-${String(dNow.getMonth() + 1).padStart(2, "0")}-${String(dNow.getDate()).padStart(2, "0")}`,
      active_years: defaultYears,
      aarti_version: 1,
      aarti_file: "aarti_data.enc",
      rashi_version: 1,
      status_photos_version: 1,
      status_photos_file: "status_photos_manifest.json",
      status_titles_version: 1,
      status_titles_file: "status_titles.json",
      years: yearsObj
    };
  }
  return activeVersionConfig.languages[lang] || null;
}

function getActiveYearsList(lang = activeLang) {
  const node = getLangVersionNode(lang, false);
  const set = new Set();
  if (Array.isArray(node?.active_years)) {
    node.active_years.forEach(y => {
      const n = parseInt(y, 10);
      if (!Number.isNaN(n)) set.add(n);
    });
  }
  if (set.size === 0 && node?.years && typeof node.years === "object") {
    Object.keys(node.years).forEach(y => {
      const n = parseInt(y, 10);
      if (!Number.isNaN(n)) set.add(n);
    });
  }
  if (set.size === 0) {
    if (Array.isArray(activeVersionConfig?.active_years) && activeVersionConfig.active_years.length > 0) {
      activeVersionConfig.active_years.forEach(y => set.add(Number(y)));
    } else {
      set.add(2026);
      set.add(2027);
    }
  }
  return Array.from(set).sort((a, b) => a - b);
}

function renderDynamicLanguageSwitcherButtons() {
  const dynWrap = document.getElementById("dynamicLangButtonsContainer");
  if (!dynWrap) return;
  const dynCodes = SUPPORTED_LANGS.filter(c => !CORE_LANGS.includes(c));
  dynWrap.innerHTML = dynCodes.map(code => {
    const meta = getLangMeta(code);
    const badge = meta.badge || "🌐";
    return `<button id="langTab_${code}" type="button" class="px-4 py-2 text-xs sm:text-sm font-bold rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200 shadow-xs flex items-center gap-1.5 transition cursor-pointer"><span>${badge}</span><span>${meta.label}</span></button>`;
  }).join("");
  dynCodes.forEach(code => {
    const btn = document.getElementById(`langTab_${code}`);
    if (btn) btn.onclick = () => switchDashboardLanguage(code);
  });
}

function renderHomeDynamicLanguagesUI() {
  const grid = document.getElementById("homeDynamicLanguagesGrid");
  if (!grid) return;
  const dynCodes = SUPPORTED_LANGS.filter(c => !CORE_LANGS.includes(c));
  if (dynCodes.length === 0) {
    grid.classList.add("hidden");
    grid.innerHTML = "";
    return;
  }
  grid.classList.remove("hidden");
  grid.innerHTML = dynCodes.map(code => {
    const meta = getLangMeta(code);
    const node = getLangVersionNode(code, false) || {};
    const enabled = !!node.enabled;
    const statusText = enabled ? uiStr("Enabled", "Enabled", "सक्रिय") : uiStr("Draft", "Draft", "बंद");
    const statusCls = enabled ? "text-[10px] font-extrabold text-emerald-700" : "text-[10px] font-extrabold text-slate-500";
    return `
      <div class="p-4 rounded-2xl bg-indigo-50/50 border border-indigo-200 flex flex-col justify-between gap-3">
        <div class="flex items-center justify-between gap-2">
          <div>
            <span class="text-sm font-extrabold text-slate-900">${meta.badge || "🌐"} ${meta.label}</span>
            <span class="block text-[10.5px] text-slate-500 mt-0.5">v2/${meta.basePath} • ${code}</span>
          </div>
          <label class="flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-white border border-slate-200 cursor-pointer select-none">
            <input type="checkbox" id="homeLangEnabled_${code}" class="w-4 h-4 text-emerald-600 rounded focus:ring-emerald-500 cursor-pointer" ${enabled ? "checked" : ""}>
            <span id="homeLangStatus_${code}" class="${statusCls}">${statusText}</span>
          </label>
        </div>
        <div class="flex gap-2">
          <button type="button" onclick="openCalendarForLang('${code}')" class="flex-1 py-2 px-3 rounded-xl bg-indigo-700 hover:bg-indigo-800 text-white font-extrabold text-xs transition cursor-pointer shadow-xs">
            📅 ${meta.label} →
          </button>
          <button type="button" onclick="openLanguageTabSection('${code}','sp')" class="py-2 px-3 rounded-xl bg-white hover:bg-pink-50 text-pink-800 border border-pink-200 font-bold text-xs transition cursor-pointer" title="${meta.label} Photos">
            📸
          </button>
          <button type="button" onclick="openLanguageTabSection('${code}','wp')" class="py-2 px-3 rounded-xl bg-white hover:bg-emerald-50 text-emerald-800 border border-emerald-200 font-bold text-xs transition cursor-pointer" title="${meta.label} WhatsApp Photos">
            🖼️
          </button>
        </div>
      </div>
    `;
  }).join("");
  dynCodes.forEach(code => {
    const chk = document.getElementById(`homeLangEnabled_${code}`);
    if (chk) {
      chk.addEventListener("change", () => {
        const node = getLangVersionNode(code, true);
        node.enabled = chk.checked;
        hasMasterConfigChanges = true;
        try {
          localStorage.setItem("ved_draft_version_config", JSON.stringify(activeVersionConfig));
          localStorage.setItem("ved_has_unsaved_master_flags", "true");
        } catch (_) {}
        setHasUnsavedChanges(true, code);
        updateVersionAndFlagsUI();
      });
    }
  });
}

function renderLanguageTabsUI() {
  renderDynamicLanguageSwitcherButtons();
  const activeCls = "px-4 py-2 text-xs sm:text-sm font-extrabold rounded-xl bg-[#800000] text-white shadow flex items-center gap-1.5 transition cursor-pointer";
  const inactiveCls = "px-4 py-2 text-xs sm:text-sm font-bold rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200 shadow-xs flex items-center gap-1.5 transition cursor-pointer";
  SUPPORTED_LANGS.forEach(code => {
    const btn = document.getElementById(`langTab_${code}`);
    if (btn) btn.className = (code === activeLang) ? activeCls : inactiveCls;
  });

  const pill = document.getElementById("langStatusPill");
  const wrap = document.getElementById("langEnabledWrap");
  const chk = document.getElementById("cfgLangEnabled");
  const langNode = getLangVersionNode(activeLang, false);

  if (activeLang === "mr") {
    if (pill) {
      pill.textContent = "मराठी • Root (v2/)";
      pill.className = "px-2.5 py-1 rounded-full font-bold bg-amber-50 text-[#800000] border border-amber-200";
    }
    if (wrap) wrap.classList.add("hidden");
  } else {
    const enabled = !!langNode?.enabled;
    if (pill) {
      const stateLabel = enabled
        ? uiStr("सुरू (Enabled)", "Enabled", "सक्रिय (Enabled)")
        : uiStr("बंद (Draft)", "Draft", "बंद (Draft)");
      pill.textContent = `${getLangMeta().label} • v2/${getLangBasePath()} • ${stateLabel}`;
      pill.className = enabled
        ? "px-2.5 py-1 rounded-full font-bold bg-emerald-50 text-emerald-800 border border-emerald-200"
        : "px-2.5 py-1 rounded-full font-bold bg-slate-100 text-slate-600 border border-slate-300";
    }
    if (wrap) wrap.classList.remove("hidden");
    if (chk) chk.checked = enabled;
  }
  renderLanguageControlFlagsUI();
}

function getDefaultLanguageControlFlags(code) {
  const legacyPhotoTab = (activeVersionConfig.enable_status_photo_tab !== false);
  return {
    photo_status_tab: legacyPhotoTab,
    panchang_tab: true,
    special_tab: true,
    special_sections: {
      rashi_bhavishya: true,
      vivah_muhurt: true,
      chaturthi: true,
      ekadashi: true,
      govt_holidays: true,
      aarti: code !== "en"
    }
  };
}

function ensureLanguageControlFlagsNode(code) {
  if (!activeVersionConfig.language_flags || typeof activeVersionConfig.language_flags !== "object") {
    activeVersionConfig.language_flags = {};
  }
  if (!activeVersionConfig.language_flags[code] || typeof activeVersionConfig.language_flags[code] !== "object") {
    activeVersionConfig.language_flags[code] = getDefaultLanguageControlFlags(code);
  }
  const node = activeVersionConfig.language_flags[code];
  const defs = getDefaultLanguageControlFlags(code);
  if (typeof node.photo_status_tab !== "boolean") node.photo_status_tab = defs.photo_status_tab;
  if (typeof node.panchang_tab !== "boolean") node.panchang_tab = defs.panchang_tab;
  if (typeof node.special_tab !== "boolean") node.special_tab = defs.special_tab;
  if (!node.special_sections || typeof node.special_sections !== "object") {
    node.special_sections = { ...defs.special_sections };
  }
  const ss = node.special_sections;
  ["rashi_bhavishya", "vivah_muhurt", "chaturthi", "ekadashi", "govt_holidays", "aarti"].forEach(k => {
    if (typeof ss[k] !== "boolean") ss[k] = defs.special_sections[k];
  });
  return node;
}

function renderLanguageControlFlagsUI() {
  const nameEl = document.getElementById("langControlFlagsLangName");
  const codeBadge = document.getElementById("langControlFlagsCodeBadge");
  const meta = getLangMeta(activeLang);
  if (nameEl) nameEl.textContent = meta?.label || activeLang;
  if (codeBadge) codeBadge.textContent = activeLang;

  const node = ensureLanguageControlFlagsNode(activeLang);
  const ss = node.special_sections;
  const setChk = (id, val) => {
    const el = document.getElementById(id);
    if (el) el.checked = !!val;
  };
  setChk("cfgLangFlagPhotoStatusTab", node.photo_status_tab);
  setChk("cfgLangFlagPanchangTab", node.panchang_tab);
  setChk("cfgLangFlagSpecialTab", node.special_tab);
  setChk("cfgLangFlagRashi", ss.rashi_bhavishya);
  setChk("cfgLangFlagVivah", ss.vivah_muhurt);
  setChk("cfgLangFlagChaturthi", ss.chaturthi);
  setChk("cfgLangFlagEkadashi", ss.ekadashi);
  setChk("cfgLangFlagGovtHolidays", ss.govt_holidays);
  setChk("cfgLangFlagAarti", ss.aarti);

  const subWrap = document.getElementById("langSpecialSubFlagsWrap");
  const hint = document.getElementById("langSpecialDisabledHint");
  const specialOn = !!node.special_tab;
  if (subWrap) subWrap.classList.toggle("opacity-55", !specialOn);
  if (hint) hint.classList.toggle("hidden", specialOn);
}

function syncActiveLanguageControlFlagsFromUI() {
  const node = ensureLanguageControlFlagsNode(activeLang);
  const getChk = (id, fallback) => {
    const el = document.getElementById(id);
    return el ? !!el.checked : fallback;
  };
  node.photo_status_tab = getChk("cfgLangFlagPhotoStatusTab", node.photo_status_tab);
  node.panchang_tab = getChk("cfgLangFlagPanchangTab", node.panchang_tab);
  node.special_tab = getChk("cfgLangFlagSpecialTab", node.special_tab);
  node.special_sections = {
    rashi_bhavishya: getChk("cfgLangFlagRashi", node.special_sections.rashi_bhavishya),
    vivah_muhurt: getChk("cfgLangFlagVivah", node.special_sections.vivah_muhurt),
    chaturthi: getChk("cfgLangFlagChaturthi", node.special_sections.chaturthi),
    ekadashi: getChk("cfgLangFlagEkadashi", node.special_sections.ekadashi),
    govt_holidays: getChk("cfgLangFlagGovtHolidays", node.special_sections.govt_holidays),
    aarti: getChk("cfgLangFlagAarti", node.special_sections.aarti)
  };
  // Legacy fallback sync for older app builds (uses Marathi photo_status_tab)
  if (activeLang === "mr") {
    activeVersionConfig.enable_status_photo_tab = node.photo_status_tab;
  }
}

function renderCalendarWeekdayHeaders() {
  const grid = document.getElementById("calWeekdayHeaderGrid");
  if (!grid) return;
  const days = getActiveWeekdays();
  grid.innerHTML = days.map((name, i) =>
    `<div class="py-2.5 sm:py-3 ${i === 0 ? "text-red-600" : "text-slate-700"} ${i < 6 ? "border-r border-slate-200" : ""}">${name}</div>`
  ).join("");
}

function syncRashiMonthOptions() {
  const sel = document.getElementById("selRashiMonth");
  if (!sel) return;
  const months = getActiveMonths();
  const prevIdx = Math.max(0, sel.selectedIndex);
  sel.innerHTML = months.map((m, i) => `<option value="${m}" ${i === prevIdx ? "selected" : ""}>${m}</option>`).join("");
  if (prevIdx >= 0 && prevIdx < months.length) sel.selectedIndex = prevIdx;
}

function updateVersionAndFlagsUI() {
  hydrateDynamicLanguagesFromVersionConfig();
  const langNode = getLangVersionNode(activeLang, false) || activeVersionConfig;
  document.getElementById("lblGlobalVersion").textContent = toMarathiDigits(langNode.version || 1);
  const dynVerEl = document.getElementById("lblDynamicYearVersions");
  if (dynVerEl) {
    const yearsList = getActiveYearsList();
    const verSuffix = uiStr("व्हर्जन:", "Version:", "वर्ज़न:");
    dynVerEl.innerHTML = yearsList.map(yr => {
      const ver = langNode?.years?.[String(yr)]?.version || 1;
      return `<span>${toMarathiDigits(yr)} ${verSuffix} <strong class="text-[#800000] font-bold">${toMarathiDigits(ver)}</strong></span>`;
    }).join("");
  }
  const lblAarti = document.getElementById("lblAartiVersion");
  if (lblAarti) {
    lblAarti.textContent = toMarathiDigits(langNode.aarti_version || 1);
  }
  const lblSp = document.getElementById("lblStatusPhotosVersion");
  if (lblSp) {
    lblSp.textContent = toMarathiDigits(langNode.status_photos_version || activeStatusPhotosManifest?.version || 1);
  }

  document.getElementById("cfgEnableAds").checked = (activeVersionConfig.enable_ads !== false);
  document.getElementById("cfgEnableNativeAds").checked = (activeVersionConfig.enable_native_ads !== false);
  document.getElementById("cfgEnableBanner").checked = (activeVersionConfig.enable_banner_ads !== false);
  document.getElementById("cfgEnableInterstitial").checked = (activeVersionConfig.enable_interstitial_ads !== false);
  const elRewardedAds = document.getElementById("cfgEnableRewardedAds");
  if (elRewardedAds) elRewardedAds.checked = (activeVersionConfig.enable_rewarded_ads !== false);
  document.getElementById("cfgInterstitialInterval").value = activeVersionConfig.interstitial_interval || 4;
  document.getElementById("cfgForceTestAds").checked = !!activeVersionConfig.force_test_ads;
  document.getElementById("cfgEnableStatusShare").checked = !!activeVersionConfig.enable_status_share;
  const elTodayMarquee = document.getElementById("cfgEnableTodayMarquee");
  if (elTodayMarquee) elTodayMarquee.checked = !!activeVersionConfig.enable_today_marquee;
  const elGoldSilver = document.getElementById("cfgEnableGoldSilver");
  if (elGoldSilver) elGoldSilver.checked = !!activeVersionConfig.enable_gold_silver;
  const elAiMitra = document.getElementById("cfgEnableAiMitra");
  if (elAiMitra) elAiMitra.checked = activeVersionConfig.enable_ai_mitra !== false;
  renderLanguageControlFlagsUI();

  const homeGlobalVerEl = document.getElementById("homeGlobalVerVal");
  if (homeGlobalVerEl) homeGlobalVerEl.textContent = `v${toMarathiDigits(activeVersionConfig.version || 1)}`;
  const homeMetaEl = document.getElementById("homeMasterVerMeta");
  if (homeMetaEl) {
    const activeYrs = Array.isArray(activeVersionConfig.active_years) ? activeVersionConfig.active_years.map(toMarathiDigits).join(", ") : "-";
    const lastUpd = activeVersionConfig.last_updated ? toMarathiDigits(activeVersionConfig.last_updated) : "-";
    homeMetaEl.textContent = uiStr(
      `शेवटचा अपडेट: ${lastUpd} • Active Years: ${activeYrs}`,
      `Last Updated: ${activeVersionConfig.last_updated || "-"} • Active Years: ${(activeVersionConfig.active_years || []).join(", ")}`,
      `अंतिम अपडेट: ${lastUpd} • Active Years: ${activeYrs}`
    );
  }
  renderHomeMasterVersionMatrix();
  renderHomeDynamicLanguagesUI();

  ["en", "hi"].forEach(code => {
    const node = getLangVersionNode(code, false);
    const enabled = !!node?.enabled;
    const chk = document.getElementById(`homeLangEnabled_${code}`);
    const lbl = document.getElementById(`homeLangStatus_${code}`);
    if (chk) chk.checked = enabled;
    if (lbl) {
      lbl.textContent = enabled ? uiStr("Enabled", "Enabled", "सक्रिय") : uiStr("Draft", "Draft", "बंद");
      lbl.className = enabled ? "text-[10px] font-extrabold text-emerald-700" : "text-[10px] font-extrabold text-slate-500";
    }
  });
  const rawPre = document.getElementById("homeRawVersionJsonPre");
  if (rawPre && !rawPre.classList.contains("hidden")) {
    rawPre.textContent = JSON.stringify(activeVersionConfig, null, 2);
  }
  renderLanguageTabsUI();
}

function renderHomeMasterVersionMatrix() {
  const wrap = document.getElementById("homeMasterVersionMatrix");
  if (!wrap) return;
  const langs = SUPPORTED_LANGS.map(code => {
    const meta = getLangMeta(code);
    return {
      code,
      flag: meta.badge || "🌐",
      title: code === "mr" ? "मराठी (Default)" : meta.label,
      isRoot: code === "mr"
    };
  });
  wrap.innerHTML = langs.map(l => {
    const node = l.isRoot ? activeVersionConfig : (getLangVersionNode(l.code, false) || {});
    const isEnabled = l.isRoot ? true : !!node.enabled;
    const statusPill = isEnabled
      ? `<span class="text-[10px] font-extrabold px-2 py-0.5 rounded-full bg-emerald-100 text-emerald-800">${uiStr("सुरू (Live)", "Enabled", "सक्रिय")}</span>`
      : `<span class="text-[10px] font-extrabold px-2 py-0.5 rounded-full bg-slate-200 text-slate-700">${uiStr("बंद (Draft)", "Draft", "बंद")}</span>`;
    const yearsObj = node.years || {};
    const yrKeys = Object.keys(yearsObj).sort();
    const yrsHtml = yrKeys.length > 0
      ? yrKeys.map(y => `<span class="inline-flex items-center gap-1 px-2 py-0.5 rounded-md bg-white border border-slate-200 text-[10.5px] font-bold text-slate-700">${toMarathiDigits(y)}: <strong class="text-[#800000]">v${toMarathiDigits(yearsObj[y]?.version || 1)}</strong></span>`).join(" ")
      : `<span class="text-[10.5px] text-slate-400">-</span>`;

    return `
      <div class="p-3.5 rounded-2xl ${l.isRoot ? "bg-amber-50/50 border-amber-200" : "bg-slate-50 border-slate-200"} border space-y-2.5">
        <div class="flex items-center justify-between gap-2">
          <div class="font-extrabold text-slate-900 flex items-center gap-1.5">
            <span>${l.flag}</span><span>${l.title}</span>
          </div>
          ${statusPill}
        </div>
        <div class="flex flex-wrap gap-1.5">${yrsHtml}</div>
        <div class="grid grid-cols-2 gap-1.5 text-[10.5px] text-slate-600 pt-1 border-t border-slate-200/70">
          <span>🌐 ${uiStr("भाषा व्हर्जन", "Lang Ver", "भाषा वर्ज़न")}: <strong class="text-slate-900">v${toMarathiDigits(node.version || 1)}</strong></span>
          <span>🪔 ${uiStr("आरती", "Aarti", "आरती")}: <strong class="text-orange-700">v${toMarathiDigits(node.aarti_version || 1)}</strong></span>
          <span>📸 ${uiStr("फोटो", "Photos", "फ़ोटो")}: <strong class="text-pink-700">v${toMarathiDigits(node.status_photos_version || 1)}</strong></span>
          <span>🏷️ ${uiStr("शीर्षके", "Titles", "शीर्षक")}: <strong class="text-indigo-700">v${toMarathiDigits(node.status_titles_version || 1)}</strong></span>
        </div>
      </div>
    `;
  }).join("");
}

// १०. कॅलेंडर डेटा व व्हर्जन लोडिंग आणि कॅशिंग (प्रत्येक भाषेनुसार स्वतंत्र कॅश)
async function loadCalendarDataForYear(year, preferGitHub = false) {
  if (!preferGitHub && calendarDataCache[year] && Array.isArray(calendarDataCache[year]) && calendarDataCache[year].length > 0) {
    return calendarDataCache[year];
  }

  if (!preferGitHub) {
    try {
      const draft = localStorage.getItem(lsKey(`draft_cal_${year}`));
      if (draft && getHasUnsavedChanges()) {
        const parsedDraft = JSON.parse(draft);
        if (Array.isArray(parsedDraft) && parsedDraft.length > 0) {
          calendarDataCache[year] = parsedDraft;
          return parsedDraft;
        }
      }
      const stored = sessionStorage.getItem(ssKey(`cal_${year}`));
      if (stored) {
        const parsed = JSON.parse(stored);
        if (Array.isArray(parsed) && parsed.length > 0) {
          calendarDataCache[year] = parsed;
          return parsed;
        }
      }
    } catch (_) {}
  }

  const { token } = getGitHubCredentials();
  const dataPrefix = getLangDataPrefix();
  if (preferGitHub && isValidGitHubTokenFormat(token)) {
    try {
      let calFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, `${dataPrefix}calendar_data_${year}.enc`).catch(() => null);
      if (!calFile) calFile = await fetchGitHubFile(`data/${dataPrefix}calendar_data_${year}.enc`).catch(() => null);
      if (!calFile && activeLang === "mr") calFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, `calendar_data_${year}.enc`).catch(() => null);
      if (!calFile && activeLang === "mr") calFile = await fetchGitHubFile(`data/calendar_data_${year}.enc`).catch(() => null);
      if (calFile && calFile.content) {
        const encBytes = base64ToUint8Array(calFile.content);
        const decJson = await decryptPayload(encBytes);
        const data = JSON.parse(decJson);
        calendarDataCache[year] = data;
        try { sessionStorage.setItem(ssKey(`cal_${year}`), JSON.stringify(data)); } catch (_) {}
        return data;
      }
    } catch (e) {
      console.warn(`GitHub वरून ${year} चा डेटा लोड करताना अडचण:`, e);
    }
  }

  try {
    const data = await fetchDashboardDataFile(`calendar_data_${year}.enc`, "enc");
    if (data) {
      calendarDataCache[year] = data;
      try { sessionStorage.setItem(ssKey(`cal_${year}`), JSON.stringify(data)); } catch (_) {}
      return data;
    }
  } catch (e) {
    console.warn(`स्थानिक फाईलवरून ${year} लोड करताना अडचण:`, e);
  }

  const fallback = generateBlankDaysForYear(year);
  calendarDataCache[year] = fallback;
  return fallback;
}

async function loadRashiForYear(year, preferGitHub = false) {
  const yr = Number(year);
  if (!preferGitHub && rashiCacheByYear[yr]) {
    if (yr === Number(currentYear)) activeRashiData = rashiCacheByYear[yr];
    return rashiCacheByYear[yr];
  }

  if (!preferGitHub) {
    try {
      const draft = localStorage.getItem(lsKey(`draft_rashi_${yr}`));
      if (draft && getHasUnsavedChanges()) {
        const parsedDraft = JSON.parse(draft);
        const normalized = normalizeRashiPayload(parsedDraft, activeLang);
        rashiCacheByYear[yr] = normalized;
        rashiChangedYears[yr] = true;
        if (yr === Number(currentYear)) activeRashiData = normalized;
        return normalized;
      }
      const stored = sessionStorage.getItem(ssKey(`rashi_${yr}`));
      if (stored) {
        const parsedStored = JSON.parse(stored);
        const normalized = normalizeRashiPayload(parsedStored, activeLang);
        const hasCachedEntries = Object.keys(normalized.daily || {}).length > 0 || Object.keys(normalized.monthly || {}).length > 0;
        if (hasCachedEntries) {
          rashiCacheByYear[yr] = normalized;
          if (yr === Number(currentYear)) activeRashiData = normalized;
          return normalized;
        }
      }
    } catch (_) {}
  }

  const { token } = getGitHubCredentials();
  const dataPrefix = getLangDataPrefix();
  if (preferGitHub && isValidGitHubTokenFormat(token)) {
    try {
      let rFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, `${dataPrefix}rashi_bhavishya_${yr}.enc`).catch(() => null);
      if (!rFile) rFile = await fetchGitHubFile(`data/${dataPrefix}rashi_bhavishya_${yr}.enc`).catch(() => null);
      if (!rFile && activeLang === "mr") rFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, `rashi_bhavishya_${yr}.enc`).catch(() => null);
      if (!rFile && activeLang === "mr") rFile = await fetchGitHubFile(`data/rashi_bhavishya_${yr}.enc`).catch(() => null);
      if (rFile && rFile.content) {
        const encBytes = base64ToUint8Array(rFile.content);
        const decJson = await decryptPayload(encBytes);
        const parsed = JSON.parse(decJson);
        const normalized = normalizeRashiPayload(parsed, activeLang);
        rashiCacheByYear[yr] = normalized;
        if (yr === Number(currentYear)) activeRashiData = normalized;
        try { sessionStorage.setItem(ssKey(`rashi_${yr}`), JSON.stringify(normalized)); } catch (_) {}
        return normalized;
      }
    } catch (_) {}
  }

  try {
    const parsed = await fetchDashboardDataFile(`rashi_bhavishya_${yr}.enc`, "enc");
    if (parsed) {
      const normalized = normalizeRashiPayload(parsed, activeLang);
      rashiCacheByYear[yr] = normalized;
      if (yr === Number(currentYear)) activeRashiData = normalized;
      try { sessionStorage.setItem(ssKey(`rashi_${yr}`), JSON.stringify(normalized)); } catch (_) {}
      return normalized;
    }
  } catch (_) {}

  const emptyRashi = { daily: {}, monthly: {} };
  rashiCacheByYear[yr] = emptyRashi;
  if (yr === Number(currentYear)) activeRashiData = emptyRashi;
  return emptyRashi;
}

async function loadVersionConfig(preferGitHub = false) {
  if (!preferGitHub) {
    try {
      const savedDeleted = localStorage.getItem(lsKey("pending_deleted_years"));
      if (savedDeleted && getHasUnsavedChanges()) {
        const parsedDel = JSON.parse(savedDeleted);
        if (Array.isArray(parsedDel)) pendingDeletedYears = parsedDel.map(Number).filter(n => !Number.isNaN(n));
      } else {
        pendingDeletedYears = [];
      }
      const draftVer = localStorage.getItem("ved_draft_version_config");
      if (draftVer && getAnyUnsavedChanges()) {
        activeVersionConfig = JSON.parse(draftVer);
        updateVersionAndFlagsUI();
        return;
      }
    } catch (_) {}
  }

  const { token } = getGitHubCredentials();
  if (preferGitHub && isValidGitHubTokenFormat(token)) {
    try {
      let verFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, `${DATA_V2_PREFIX}version.json`).catch(() => null);
      if (!verFile) verFile = await fetchGitHubFile(`data/${DATA_V2_PREFIX}version.json`).catch(() => null);
      if (!verFile) verFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, "version.json").catch(() => null);
      if (!verFile) verFile = await fetchGitHubFile("data/version.json").catch(() => null);
      if (verFile && verFile.content) {
        const verText = base64ToUtf8(verFile.content);
        activeVersionConfig = JSON.parse(verText);
        updateVersionAndFlagsUI();
        try { sessionStorage.setItem("ved_version_config", JSON.stringify(activeVersionConfig)); } catch (_) {}
        return;
      }
    } catch (_) {}
  }

  try {
    const cachedVer = sessionStorage.getItem("ved_version_config");
    if (cachedVer) {
      activeVersionConfig = JSON.parse(cachedVer);
      updateVersionAndFlagsUI();
      return;
    }
  } catch (_) {}

  try {
    const loadedVer = await fetchDashboardDataFile("version.json", "json", "mr");
    if (loadedVer) {
      activeVersionConfig = loadedVer;
      updateVersionAndFlagsUI();
      try { sessionStorage.setItem("ved_version_config", JSON.stringify(activeVersionConfig)); } catch (_) {}
    }
  } catch (_) {}
}

let loadingProgressHideTimer = null;

function showLoadingProgress(statusMsg, percent, isError = false) {
  const modal = document.getElementById("globalLoadingProgress");
  const card = document.getElementById("loadingProgressCard");
  const icon = document.getElementById("loadingProgressIcon");
  const title = document.getElementById("loadingProgressTitle");
  const txtStatus = document.getElementById("loadingProgressStatus");
  const txtPercent = document.getElementById("loadingProgressPercent");
  const fill = document.getElementById("loadingProgressBarFill");
  const footer = document.getElementById("loadingProgressFooter");

  if (!modal) return;
  if (loadingProgressHideTimer) {
    clearTimeout(loadingProgressHideTimer);
    loadingProgressHideTimer = null;
  }

  modal.classList.remove("hidden");
  const clamped = Math.min(100, Math.max(0, percent));

  if (isError) {
    if (card) card.className = "bg-white rounded-3xl shadow-2xl max-w-md w-full p-6 text-center space-y-4 border border-red-200 transition-all";
    if (icon) {
      icon.className = "w-16 h-16 mx-auto rounded-2xl bg-red-100 text-red-600 flex items-center justify-center text-3xl shadow";
      icon.innerHTML = "❌";
    }
    if (title) {
      title.className = "text-xl font-bold text-red-800";
      title.textContent = uiStr("डेटा लोड करताना त्रुटी आली", "Error Loading Data", "डेटा लोड करते समय त्रुटि हुई");
    }
    if (txtStatus) {
      txtStatus.className = "text-sm text-red-700 font-semibold mt-1";
      txtStatus.textContent = statusMsg;
    }
    if (txtPercent) txtPercent.innerHTML = `<span class="text-red-700 font-extrabold">${uiStr("त्रुटी", "Error", "त्रुटि")}</span>`;
    if (fill) {
      fill.className = "bg-red-600 h-3 rounded-full transition-all duration-300";
      fill.style.width = "100%";
    }
    if (footer) footer.classList.remove("hidden");
  } else if (clamped >= 100) {
    if (card) card.className = "bg-white rounded-3xl shadow-2xl max-w-md w-full p-6 text-center space-y-4 border border-emerald-200 transition-all";
    if (icon) {
      icon.className = "w-16 h-16 mx-auto rounded-2xl bg-emerald-100 text-emerald-600 flex items-center justify-center text-3xl shadow";
      icon.innerHTML = "✅";
    }
    if (title) {
      title.className = "text-xl font-bold text-emerald-800";
      title.textContent = uiStr("डेटा यशस्वीरीत्या लोड झाला!", "Data Loaded Successfully!", "डेटा सफलतापूर्वक लोड हुआ!");
    }
    if (txtStatus) {
      txtStatus.className = "text-sm text-emerald-700 font-semibold mt-1";
      txtStatus.textContent = statusMsg;
    }
    if (txtPercent) txtPercent.innerHTML = `<span class="text-emerald-700 font-extrabold">100%</span>`;
    if (fill) {
      fill.className = "bg-emerald-600 h-3 rounded-full transition-all duration-300";
      fill.style.width = "100%";
    }
    if (footer) footer.classList.add("hidden");
  } else {
    if (card) card.className = "bg-white rounded-3xl shadow-2xl max-w-md w-full p-6 text-center space-y-4 border border-amber-200 transition-all";
    if (icon) {
      icon.className = "w-16 h-16 mx-auto rounded-2xl bg-amber-100 text-amber-700 flex items-center justify-center text-3xl shadow";
      icon.innerHTML = `<span class="animate-spin inline-block">⌛</span>`;
    }
    if (title) {
      title.className = "text-xl font-bold text-slate-800";
      title.textContent = uiStr("डेटा लोड होत आहे...", "Loading Data...", "डेटा लोड हो रहा है...");
    }
    if (txtStatus) {
      txtStatus.className = "text-sm text-slate-600 mt-1";
      txtStatus.textContent = statusMsg;
    }
    if (txtPercent) txtPercent.textContent = `${clamped}%`;
    if (fill) {
      fill.className = "bg-gradient-to-r from-amber-500 via-orange-500 to-[#800000] h-3 rounded-full transition-all duration-300";
      fill.style.width = `${clamped}%`;
    }
    if (footer) footer.classList.add("hidden");
  }
}

function hideLoadingProgress(delayMs = 1200) {
  if (loadingProgressHideTimer) clearTimeout(loadingProgressHideTimer);
  loadingProgressHideTimer = setTimeout(() => {
    const modal = document.getElementById("globalLoadingProgress");
    if (modal) modal.classList.add("hidden");
    loadingProgressHideTimer = null;
  }, delayMs);
}

async function loadBothYears(preferGitHub = false, skipVersionLoad = false) {
  try {
    if (!skipVersionLoad) {
      showLoadingProgress(uiStr("सर्व्हरवरून व्हर्जन कॉन्फिगरेशन तपासत आहे...", "Checking version configuration from server...", "सर्वर से वर्ज़न कॉन्फ़िगरेशन जांचा जा रहा है..."), 15);
      await loadVersionConfig(preferGitHub);
    }

    const langLabel = getLangMeta().label;
    const activeYears = getActiveYearsList();
    showLoadingProgress(uiStr(
      `[${langLabel}] ${activeYears.map(toMarathiDigits).join(", ")} पंचांग डेटा डिक्रिप्ट होत आहे...`,
      `[${langLabel}] Decrypting Panchang data for ${activeYears.join(", ")}...`,
      `[${langLabel}] ${activeYears.map(toMarathiDigits).join(", ")} पंचांग डेटा डिक्रिप्ट हो रहा है...`
    ), 45);
    const loadedCalendars = await Promise.all(activeYears.map(y => loadCalendarDataForYear(y, preferGitHub)));
    activeYears.forEach((y, idx) => {
      calendarDataCache[y] = loadedCalendars[idx];
    });

    if (!activeYears.includes(currentYear)) {
      const sysYr = new Date().getFullYear();
      currentYear = activeYears.includes(sysYr) ? sysYr : activeYears[0];
    }
    activeCalendarData = calendarDataCache[currentYear] || loadedCalendars[0] || [];
    renderCalendarWeekdayHeaders();
    renderCalendarYearControls();
    setupMonthTabs();
    renderCalendarGrid();
    await loadRashiForYear(currentYear, preferGitHub);
    syncRashiMonthOptions();
    renderRashiSection();

    showLoadingProgress(uiStr(
      `[${langLabel}] आरती संग्रह डेटा लोड होत आहे...`,
      `[${langLabel}] Loading Aarti collection...`,
      `[${langLabel}] आरती संग्रह डेटा लोड हो रहा है...`
    ), 75);
    await loadAartiData(preferGitHub);

    showLoadingProgress(uiStr(
      `[${langLabel}] पंचांग विशेष व पंचांग तक्ता लोड होत आहे...`,
      `[${langLabel}] Loading Panchang Extras & Panchang Table...`,
      `[${langLabel}] पंचांग विशेष व पंचांग तालिका लोड हो रही है...`
    ), 90);
    const availableExtrasYears = getExtrasAvailableYears();
    await Promise.all(availableExtrasYears.map(y => Promise.all([
      loadVivahMuhurtForYear(y, preferGitHub),
      loadChaturthiForYear(y, preferGitHub),
      loadEkadashiForYear(y, preferGitHub),
      loadGovtHolidaysForYear(y, preferGitHub),
      loadPanchangTableForYear(y, preferGitHub)
    ])));
    if (!availableExtrasYears.includes(extrasCurrentYear)) {
      extrasCurrentYear = availableYearsOrFallback(availableExtrasYears);
    }
    if (!availableExtrasYears.includes(ptCurrentYear)) {
      ptCurrentYear = availableYearsOrFallback(availableExtrasYears);
    }
    renderExtrasSection();
    renderPanchangTableSection();
    await loadStatusPhotosManifest(preferGitHub);
    await loadStatusTitlesConfig(preferGitHub);
    await loadWhatsappPhotosManifest(preferGitHub);
    if (typeof populateSpPreviewSelectors === "function") populateSpPreviewSelectors();
    if (typeof renderSpManageGrid === "function" && spActiveSubTab === "manage") renderSpManageGrid();
    if (typeof renderWhatsappPhotosSection === "function") renderWhatsappPhotosSection();
    if (langBuckets[activeLang]) langBuckets[activeLang].loaded = true;
    updateVersionAndFlagsUI();

    showLoadingProgress(uiStr(
      `✓ [${langLabel}] सर्व डेटा यशस्वीरीत्या लोड झाला!`,
      `✓ [${langLabel}] All data loaded successfully!`,
      `✓ [${langLabel}] सारा डेटा सफलतापूर्वक लोड हुआ!`
    ), 100);
    hideLoadingProgress(1200);

  } catch (err) {
    console.error("वर्ष लोड त्रुटी:", err);
    showLoadingProgress(uiStr("डेटा लोड करताना त्रुटी आली: ", "Error loading data: ", "डेटा लोड करने में त्रुटि: ") + err.message, 100, true);
    hideLoadingProgress(4000);
  }
}

async function switchDashboardLanguage(targetLang) {
  if (!LANGUAGE_META[targetLang] || targetLang === activeLang) return;
  saveActiveStateToBucket(activeLang);
  activeLang = targetLang;
  const bucket = restoreBucketToActiveState(targetLang);

  // English मध्ये मराठी फोनेटिक टायपिंग आपोआप तात्पुरते बंद करा, आणि मराठी/हिंदीत पूर्वस्थिती आणा
  if (targetLang === "en") {
    if (savedNonEnTypingPref === null) savedNonEnTypingPref = marathiTypingEnabled;
    if (marathiTypingEnabled) {
      marathiTypingEnabled = false;
      hideMarathiSuggestPopup();
    }
  } else if (savedNonEnTypingPref !== null) {
    marathiTypingEnabled = savedNonEnTypingPref;
    savedNonEnTypingPref = null;
  }

  applyDashboardLanguageUI(targetLang);
  renderLanguageTabsUI();
  renderCalendarWeekdayHeaders();
  syncRashiMonthOptions();
  updateVersionAndFlagsUI();

  if (!bucket.loaded) {
    await loadBothYears(false, true);
  } else {
    renderCalendarYearControls();
    setupMonthTabs();
    renderCalendarGrid();
    renderRashiSection();
    renderAartiSection();
    renderExtrasSection();
    renderPanchangTableSection();
    updateStatusPhotosBadges();
    updateWhatsappPhotosBadges();
    if (typeof populateSpPreviewSelectors === "function") populateSpPreviewSelectors();
    if (typeof renderSpManageGrid === "function" && spActiveSubTab === "manage") renderSpManageGrid();
    if (typeof renderWhatsappPhotosSection === "function") renderWhatsappPhotosSection();
  }
  updatePublishButtonState();
}

// बदल ट्रॅकिंग व पब्लिश बटन व्यवस्थापन (Change Tracking & Publish Button State)
function getHasUnsavedChanges(lang = activeLang) {
  try {
    return localStorage.getItem(lsKey("has_unsaved_changes", lang)) === "true";
  } catch (_) {
    return false;
  }
}

function getAnyUnsavedChanges() {
  if (hasMasterConfigChanges) return true;
  if (SUPPORTED_LANGS.some(l => getHasUnsavedChanges(l))) return true;
  try {
    return localStorage.getItem("ved_has_unsaved_master_flags") === "true";
  } catch (_) {
    return false;
  }
}

function setHasUnsavedChanges(hasChanges, lang = activeLang) {
  try {
    if (hasChanges) {
      localStorage.setItem(lsKey("has_unsaved_changes", lang), "true");
    } else {
      localStorage.removeItem(lsKey("has_unsaved_changes", lang));
    }
  } catch (_) {}
  if (langBuckets[lang]) langBuckets[lang].hasUnsavedChanges = !!hasChanges;
  updatePublishButtonState();
}

function isLocalDashboardHost() {
  try {
    return window.location.hostname === "localhost" || window.location.hostname === "127.0.0.1";
  } catch (_) {
    return false;
  }
}

function getPendingChangesSummaryList() {
  const parts = [];
  let hasFlags = hasMasterConfigChanges;
  try {
    if (localStorage.getItem("ved_has_unsaved_master_flags") === "true") hasFlags = true;
  } catch (_) {}
  if (hasFlags) parts.push(uiStr("🚩 Master Flags", "🚩 Master Flags", "🚩 Master Flags"));

  SUPPORTED_LANGS.forEach(l => {
    const b = (l === activeLang) ? saveActiveStateToBucket(l) : langBuckets[l];
    const items = [];
    if (b) {
      if (Object.keys(b.calendarChangedYears || {}).some(y => b.calendarChangedYears[y])) items.push(uiStr("कॅलेंडर", "Calendar", "कैलेंडर"));
      if (Object.keys(b.rashiChangedYears || {}).some(y => b.rashiChangedYears[y]) || b.hasRashiChanges) items.push(uiStr("राशी", "Rashi", "राशि"));
      if (b.hasAartiChanges) items.push(uiStr("आरती", "Aarti", "आरती"));
      if (Object.keys(b.panchangTableChangedYears || {}).some(y => b.panchangTableChangedYears[y])) items.push(uiStr("तक्ता", "Table", "तालिका"));
      if (Object.keys(b.vivahChangedYears || {}).some(y => b.vivahChangedYears[y]) ||
          Object.keys(b.chaturthiChangedYears || {}).some(y => b.chaturthiChangedYears[y]) ||
          Object.keys(b.ekadashiChangedYears || {}).some(y => b.ekadashiChangedYears[y]) ||
          Object.keys(b.govtHolidaysChangedYears || {}).some(y => b.govtHolidaysChangedYears[y])) items.push(uiStr("पंचांग विशेष", "Extras", "विशेष"));
      if (b.hasStatusPhotosChanges || Object.keys(b.pendingStatusPhotoUploads || {}).length > 0 || (b.pendingStatusPhotoDeletes && b.pendingStatusPhotoDeletes.size > 0)) items.push(uiStr("स्टेटस फोटो", "Status Photos", "स्टेटस फ़ोटो"));
      if (b.hasStatusTitlesChanges) items.push(uiStr("शीर्षके", "Titles", "शीर्षक"));
      if (b.hasWhatsappPhotosChanges || Object.keys(b.pendingWhatsappPhotoUploads || {}).length > 0 || (b.pendingWhatsappPhotoDeletes && b.pendingWhatsappPhotoDeletes.size > 0)) items.push(uiStr("WhatsApp फोटो", "WhatsApp Photos", "WhatsApp फ़ोटो"));
    }
    if (items.length > 0 || getHasUnsavedChanges(l)) {
      const detail = items.length > 0 ? `: ${items.join(", ")}` : "";
      parts.push(`[${getLangMeta(l).label}${detail}]`);
    }
  });
  return parts;
}

function updatePublishButtonState() {
  const btn = document.getElementById("btnPublishGitHub");
  const badge = document.getElementById("publishBadge");
  const hasChanges = getAnyUnsavedChanges();

  const summaryList = hasChanges ? getPendingChangesSummaryList() : [];
  const headerUnsaved = document.getElementById("headerUnsavedSummary");
  if (headerUnsaved) {
    headerUnsaved.classList.toggle("hidden", !hasChanges);
    if (hasChanges) headerUnsaved.textContent = `● ${uiStr("बदल बाकी", "Pending", "बदलाव शेष")}: ${summaryList.join(" • ") || "1"}`;
  }
  const homeBanner = document.getElementById("homeUnsavedBanner");
  const homeBannerText = document.getElementById("homeUnsavedBannerText");
  if (homeBanner) {
    homeBanner.classList.toggle("hidden", !hasChanges);
    if (hasChanges && homeBannerText) {
      homeBannerText.textContent = `${uiStr("पब्लिश करायचे बाकी बदल:", "Pending changes to publish:", "पब्लिश करने के लिए शेष बदलाव:")} ${summaryList.join(" • ")}`;
    }
  }

  const btnLocal = document.getElementById("btnSaveLocalTest");
  const localBadge = document.getElementById("localTestBadge");
  if (btnLocal) {
    if (isLocalDashboardHost()) {
      btnLocal.classList.remove("hidden");
      if (localBadge) localBadge.classList.toggle("hidden", !hasChanges);
    } else {
      btnLocal.classList.add("hidden");
    }
  }

  if (!btn) return;

  if (hasChanges) {
    btn.disabled = false;
    btn.className = "bg-emerald-500 hover:bg-emerald-600 text-white text-xs sm:text-sm font-bold px-3.5 py-2 rounded-lg transition flex items-center gap-1.5 shadow-md border border-emerald-400 cursor-pointer";
    btn.title = uiStr(
      "नवीन बदल थेट GitHub वर पब्लिश करण्यासाठी क्लिक करा",
      "Click to publish pending changes live to GitHub",
      "नए बदलाव सीधे GitHub पर पब्लिश करने के लिए क्लिक करें"
    );
    if (badge) badge.classList.remove("hidden");
  } else {
    btn.disabled = true;
    btn.className = "opacity-50 cursor-not-allowed bg-slate-600 text-slate-300 text-xs sm:text-sm font-bold px-3.5 py-2 rounded-lg transition flex items-center gap-1.5 shadow border border-slate-500";
    btn.title = uiStr(
      "कोणतेही बदल शिल्लक नाहीत (सर्व डेटा आधीच पब्लिश झाला आहे)",
      "No pending changes (all data is already published)",
      "कोई बदलाव शेष नहीं (सारा डेटा पहले से पब्लिश है)"
    );
    if (badge) badge.classList.add("hidden");
  }
}

async function loadLiveDataFromGitHub() {
  if (getAnyUnsavedChanges()) {
    const discard = confirm(uiStr(
      "⚠️ लक्ष द्या!\n\nतुमचे काही बदल अजून पब्लिश केलेले नाहीत!\nजर तुम्ही आता GitHub वरून नवीन डेटा लोड केला, तर तुमचे न पब्लिश केलेले बदल निघून जातील.\n\nतुम्हाला खरंच बदल रद्द करून GitHub चा डेटा लोड करायचा आहे का?",
      "⚠️ Attention!\n\nYou have unpublished changes!\nLoading fresh data from GitHub now will discard your unpublished changes.\n\nDo you want to discard your changes and load from GitHub?",
      "⚠️ ध्यान दें!\n\nआपके कुछ बदलाव अभी पब्लिश नहीं हुए हैं!\nअभी GitHub से नया डेटा लोड करने पर आपके अनसेव्ड बदलाव हट जाएंगे।\n\nक्या आप बदलाव रद्द करके GitHub से डेटा लोड करना चाहते हैं?"
    ));
    if (!discard) return;
    SUPPORTED_LANGS.forEach(l => {
      const yearsToClear = Array.from(new Set([...getActiveYearsList(l), ...(langBuckets[l]?.pendingDeletedYears || [])]));
      yearsToClear.forEach(y => {
        try {
          ["cal", "vivah", "chaturthi", "ekadashi", "govt_holidays", "panchang_table", "rashi"].forEach(p => {
            localStorage.removeItem(lsKey(`draft_${p}_${y}`, l));
            sessionStorage.removeItem(ssKey(`${p}_${y}`, l));
          });
        } catch (_) {}
      });
      try {
        localStorage.removeItem(lsKey("pending_deleted_years", l));
        localStorage.removeItem(lsKey("draft_status_photos_manifest", l));
        localStorage.removeItem(lsKey("draft_sp_uploads", l));
        localStorage.removeItem(lsKey("draft_sp_deletes", l));
        localStorage.removeItem(lsKey("draft_status_titles", l));
        localStorage.removeItem(lsKey("draft_whatsapp_photos_manifest", l));
        localStorage.removeItem(lsKey("draft_wp_uploads", l));
        localStorage.removeItem(lsKey("draft_wp_deletes", l));
        localStorage.removeItem(lsKey("has_unsaved_changes", l));
      } catch (_) {}
      langBuckets[l] = null;
    });
    hasMasterConfigChanges = false;
    try {
      localStorage.removeItem("ved_draft_version_config");
      localStorage.removeItem("ved_has_unsaved_master_flags");
    } catch (_) {}
    restoreBucketToActiveState(activeLang);
    updatePublishButtonState();
  }

  try {
    showAlert(uiStr("GitHub वरून ताजे अपडेट्स लोड करत आहे...", "Loading latest updates from GitHub...", "GitHub से ताज़ा अपडेट लोड हो रहे हैं..."), "blue");
    await loadBothYears(true);
    setHasUnsavedChanges(false, activeLang);
    const activeYears = getActiveYearsList();
    showAlert(uiStr(
      `✓ [${getLangMeta().label}] सक्रिय वर्षे (${activeYears.map(toMarathiDigits).join(", ")}) चा डेटा यशस्वीरीत्या लोड झाला!`,
      `✓ [${getLangMeta().label}] Data loaded for years (${activeYears.join(", ")})!`,
      `✓ [${getLangMeta().label}] सक्रिय वर्ष (${activeYears.map(toMarathiDigits).join(", ")}) का डेटा सफलतापूर्वक लोड हुआ!`
    ), "green");
  } catch (err) {
    console.warn("GitHub live load error:", err);
    showAlert(uiStr("GitHub लोड त्रुटी: ", "GitHub load error: ", "GitHub लोड त्रुटि: ") + err.message, "red");
  }
}

// ११. थेट GitHub वर One-Click Publish (बहुभाषिक AES-256 Encrypt + Version Auto-Increment)
function syncMasterFlagsToConfig() {
  activeVersionConfig.enable_ads = document.getElementById("cfgEnableAds").checked;
  activeVersionConfig.enable_native_ads = document.getElementById("cfgEnableNativeAds").checked;
  activeVersionConfig.enable_banner_ads = document.getElementById("cfgEnableBanner").checked;
  activeVersionConfig.enable_interstitial_ads = document.getElementById("cfgEnableInterstitial").checked;
  const elRewardedAdsSave = document.getElementById("cfgEnableRewardedAds");
  if (elRewardedAdsSave) activeVersionConfig.enable_rewarded_ads = elRewardedAdsSave.checked;
  activeVersionConfig.interstitial_interval = parseInt(document.getElementById("cfgInterstitialInterval").value, 10) || 4;
  activeVersionConfig.force_test_ads = document.getElementById("cfgForceTestAds").checked;
  activeVersionConfig.enable_status_share = document.getElementById("cfgEnableStatusShare").checked;
  activeVersionConfig.enable_today_marquee = !!document.getElementById("cfgEnableTodayMarquee")?.checked;
  activeVersionConfig.enable_gold_silver = !!document.getElementById("cfgEnableGoldSilver")?.checked;
  activeVersionConfig.enable_ai_mitra = document.getElementById("cfgEnableAiMitra")?.checked ?? true;
  // Ensure every supported language has a language_flags entry; sync legacy fallback from Marathi
  if (!activeVersionConfig.language_flags || typeof activeVersionConfig.language_flags !== "object") {
    activeVersionConfig.language_flags = {};
  }
  SUPPORTED_LANGS.forEach(code => ensureLanguageControlFlagsNode(code));
  activeVersionConfig.enable_status_photo_tab = !!activeVersionConfig.language_flags.mr?.photo_status_tab;
}

function ensureYearVersionNodeOn(langNode, yStr) {
  if (!langNode.years) langNode.years = {};
  if (!langNode.years[yStr]) {
    langNode.years[yStr] = {
      version: 1,
      calendar_file: `calendar_data_${yStr}.enc`,
      vivah_file: `vivah_muhurt_${yStr}.enc`,
      chaturthi_file: `chaturthi_${yStr}.enc`,
      ekadashi_file: `ekadashi_${yStr}.enc`,
      govt_holidays_file: `govt_holidays_${yStr}.enc`,
      rashi_file: `rashi_bhavishya_${yStr}.enc`,
      panchang_table_file: `panchang_data_${yStr}.enc`
    };
  }
  return langNode.years[yStr];
}

async function collectLanguageBundleOperations(lang, { isInitialV2Seed = false } = {}) {
  const b = (lang === activeLang) ? saveActiveStateToBucket(lang) : langBuckets[lang];
  if (!b) return { filesToSave: [], filesToDelete: [], touched: false, purgePaths: [] };

  const meta = getLangMeta(lang);
  const dataPrefix = getLangDataPrefix(lang);
  const deletedList = Array.isArray(b.pendingDeletedYears) ? [...b.pendingDeletedYears] : [];
  const hasCal = Object.keys(b.calendarChangedYears || {}).some(y => b.calendarChangedYears[y]);
  const hasRashi = Object.keys(b.rashiChangedYears || {}).some(y => b.rashiChangedYears[y]) || b.hasRashiChanges;
  const hasPt = Object.keys(b.panchangTableChangedYears || {}).some(y => b.panchangTableChangedYears[y]);
  const hasVivah = Object.keys(b.vivahChangedYears || {}).some(y => b.vivahChangedYears[y]);
  const hasChat = Object.keys(b.chaturthiChangedYears || {}).some(y => b.chaturthiChangedYears[y]);
  const hasEkad = Object.keys(b.ekadashiChangedYears || {}).some(y => b.ekadashiChangedYears[y]);
  const hasGovt = Object.keys(b.govtHolidaysChangedYears || {}).some(y => b.govtHolidaysChangedYears[y]);
  const hasSp = b.hasStatusPhotosChanges || Object.keys(b.pendingStatusPhotoUploads || {}).length > 0 || (b.pendingStatusPhotoDeletes && b.pendingStatusPhotoDeletes.size > 0);
  const hasSt = !!b.hasStatusTitlesChanges;
  const hasWp = b.hasWhatsappPhotosChanges || Object.keys(b.pendingWhatsappPhotoUploads || {}).length > 0 || (b.pendingWhatsappPhotoDeletes && b.pendingWhatsappPhotoDeletes.size > 0);
  const hasLangChanges = b.hasUnsavedChanges || hasCal || hasRashi || hasPt || hasVivah || hasChat || hasEkad || hasGovt || b.hasAartiChanges || hasSp || hasSt || hasWp || deletedList.length > 0 || (isInitialV2Seed && lang === "mr");

  if (!hasLangChanges) return { filesToSave: [], filesToDelete: [], touched: false, purgePaths: [] };

  const langNode = getLangVersionNode(lang, true);
  const activeYears = getActiveYearsList(lang).filter(y => !deletedList.includes(y));
  langNode.active_years = activeYears;
  if (!langNode.years) langNode.years = {};
  deletedList.forEach(delYr => delete langNode.years[String(delYr)]);
  Object.keys(langNode.years).forEach(yKey => {
    if (langNode.years[yKey] && langNode.years[yKey].extras_file) delete langNode.years[yKey].extras_file;
  });

  const filesToSave = [];
  const filesToDelete = [];
  const purgePaths = [];
  const bumpedYears = new Set();
  const bumpYear = (yStr) => {
    const node = ensureYearVersionNodeOn(langNode, String(yStr));
    if (!bumpedYears.has(String(yStr))) {
      node.version = (node.version || 1) + 1;
      bumpedYears.add(String(yStr));
    }
    return node;
  };
  const seedYears = (isInitialV2Seed && lang === "mr") ? activeYears : [];

  const calYears = Array.from(new Set([
    ...seedYears,
    ...Object.keys(b.calendarChangedYears || {}).filter(y => b.calendarChangedYears[y]).map(Number)
  ])).filter(y => !Number.isNaN(y) && !deletedList.includes(y) && Array.isArray(b.calendarDataCache[y]));

  for (const cYr of calYears) {
    const jsonStr = JSON.stringify(b.calendarDataCache[cYr], null, 2);
    const encB64 = uint8ArrayToBase64(await encryptPayload(jsonStr));
    filesToSave.push({ relPath: `${dataPrefix}calendar_data_${cYr}.enc`, contentBase64: encB64, jsonBackup: null });
    purgePaths.push(`${dataPrefix}calendar_data_${cYr}.enc`);
    bumpYear(cYr);
    b.calendarChangedYears[cYr] = false;
    try {
      sessionStorage.setItem(ssKey(`cal_${cYr}`, lang), jsonStr);
      localStorage.removeItem(lsKey(`draft_cal_${cYr}`, lang));
    } catch (_) {}
  }

  if (b.hasAartiChanges && Array.isArray(b.activeAartiData)) {
    const aartiJsonStr = JSON.stringify(b.activeAartiData, null, 2);
    const encAartiB64 = uint8ArrayToBase64(await encryptPayload(aartiJsonStr));
    filesToSave.push({ relPath: `${dataPrefix}aarti_data.enc`, contentBase64: encAartiB64, jsonBackup: { relPath: `${dataPrefix}aarti_data.json`, contentBase64: utf8ToBase64(aartiJsonStr) } });
    purgePaths.push(`${dataPrefix}aarti_data.enc`);
    langNode.aarti_version = (langNode.aarti_version || 1) + 1;
    langNode.aarti_file = "aarti_data.enc";
    b.hasAartiChanges = false;
  }

  const rashiYears = Array.from(new Set([
    ...seedYears,
    ...Object.keys(b.rashiChangedYears || {}).filter(y => b.rashiChangedYears[y]).map(Number)
  ])).filter(y => !Number.isNaN(y) && !deletedList.includes(y));

  for (const rYr of rashiYears) {
    const yrRashiObj = b.rashiCacheByYear[rYr] || { daily: {}, monthly: {} };
    const prevActive = activeRashiData;
    activeRashiData = yrRashiObj;
    const fullRashiObj = buildFullRashiJson(rYr, lang);
    activeRashiData = prevActive;
    const rashiJsonStr = JSON.stringify(fullRashiObj, null, 2);
    const encRashiB64 = uint8ArrayToBase64(await encryptPayload(rashiJsonStr));
    filesToSave.push({ relPath: `${dataPrefix}rashi_bhavishya_${rYr}.enc`, contentBase64: encRashiB64, jsonBackup: null });
    purgePaths.push(`${dataPrefix}rashi_bhavishya_${rYr}.enc`);
    const yNode = bumpYear(rYr);
    yNode.rashi_version = (yNode.rashi_version || 1) + 1;
    yNode.rashi_file = `rashi_bhavishya_${rYr}.enc`;
    b.rashiChangedYears[rYr] = false;
    try {
      sessionStorage.setItem(ssKey(`rashi_${rYr}`, lang), JSON.stringify(yrRashiObj));
      localStorage.removeItem(lsKey(`draft_rashi_${rYr}`, lang));
    } catch (_) {}
  }
  if (rashiYears.length > 0) {
    langNode.rashi_version = (langNode.rashi_version || 1) + 1;
    b.hasRashiChanges = false;
  }

  const ptYears = Array.from(new Set([
    ...seedYears.map(String),
    ...Object.keys(b.panchangTableChangedYears || {}).filter(y => b.panchangTableChangedYears[y])
  ])).filter(y => b.panchangTableCache[y] && !deletedList.includes(Number(y)));
  for (const ptYr of ptYears) {
    const ptJsonStr = JSON.stringify(b.panchangTableCache[ptYr], null, 2);
    const encPtB64 = uint8ArrayToBase64(await encryptPayload(ptJsonStr));
    filesToSave.push({ relPath: `${dataPrefix}panchang_data_${ptYr}.enc`, contentBase64: encPtB64, jsonBackup: { relPath: `${dataPrefix}panchang_data_${ptYr}.json`, contentBase64: utf8ToBase64(ptJsonStr) } });
    purgePaths.push(`${dataPrefix}panchang_data_${ptYr}.enc`);
    bumpYear(ptYr).panchang_table_file = `panchang_data_${ptYr}.enc`;
    b.panchangTableChangedYears[ptYr] = false;
    try {
      sessionStorage.setItem(ssKey(`panchang_table_${ptYr}`, lang), ptJsonStr);
      localStorage.removeItem(lsKey(`draft_panchang_table_${ptYr}`, lang));
    } catch (_) {}
  }

  const vivahYears = Array.from(new Set([
    ...seedYears.map(String),
    ...Object.keys(b.vivahChangedYears || {}).filter(y => b.vivahChangedYears[y])
  ])).filter(y => b.vivahMuhurtCache[y] && !deletedList.includes(Number(y)));
  for (const vYr of vivahYears) {
    const vObj = {
      year: Number(vYr),
      vivahMuhurtas: b.vivahMuhurtCache[vYr].vivahMuhurtas || [],
      chaturmasNotice: b.vivahMuhurtCache[vYr].chaturmasNotice || { title: meta.chaturmasTitle, period: "", description: "" }
    };
    const vJsonStr = JSON.stringify(vObj, null, 2);
    const encVB64 = uint8ArrayToBase64(await encryptPayload(vJsonStr));
    filesToSave.push({ relPath: `${dataPrefix}vivah_muhurt_${vYr}.enc`, contentBase64: encVB64, jsonBackup: { relPath: `${dataPrefix}vivah_muhurt_${vYr}.json`, contentBase64: utf8ToBase64(vJsonStr) } });
    purgePaths.push(`${dataPrefix}vivah_muhurt_${vYr}.enc`);
    bumpYear(vYr).vivah_file = `vivah_muhurt_${vYr}.enc`;
    b.vivahChangedYears[vYr] = false;
    try {
      sessionStorage.setItem(ssKey(`vivah_${vYr}`, lang), vJsonStr);
      localStorage.removeItem(lsKey(`draft_vivah_${vYr}`, lang));
    } catch (_) {}
  }

  const chaturthiYears = Array.from(new Set([
    ...seedYears.map(String),
    ...Object.keys(b.chaturthiChangedYears || {}).filter(y => b.chaturthiChangedYears[y])
  ])).filter(y => b.chaturthiCache[y] && !deletedList.includes(Number(y)));
  for (const cYr of chaturthiYears) {
    const cObj = { year: Number(cYr), sankashtiTimings: b.chaturthiCache[cYr].sankashtiTimings || [] };
    const cJsonStr = JSON.stringify(cObj, null, 2);
    const encCB64 = uint8ArrayToBase64(await encryptPayload(cJsonStr));
    filesToSave.push({ relPath: `${dataPrefix}chaturthi_${cYr}.enc`, contentBase64: encCB64, jsonBackup: { relPath: `${dataPrefix}chaturthi_${cYr}.json`, contentBase64: utf8ToBase64(cJsonStr) } });
    purgePaths.push(`${dataPrefix}chaturthi_${cYr}.enc`);
    bumpYear(cYr).chaturthi_file = `chaturthi_${cYr}.enc`;
    b.chaturthiChangedYears[cYr] = false;
    try {
      sessionStorage.setItem(ssKey(`chaturthi_${cYr}`, lang), cJsonStr);
      localStorage.removeItem(lsKey(`draft_chaturthi_${cYr}`, lang));
    } catch (_) {}
  }

  const ekadashiYears = Array.from(new Set([
    ...seedYears.map(String),
    ...Object.keys(b.ekadashiChangedYears || {}).filter(y => b.ekadashiChangedYears[y])
  ])).filter(y => b.ekadashiCache[y] && !deletedList.includes(Number(y)));
  for (const eYr of ekadashiYears) {
    const eObj = { year: Number(eYr), ekadashiList: b.ekadashiCache[eYr].ekadashiList || [] };
    const eJsonStr = JSON.stringify(eObj, null, 2);
    const encEB64 = uint8ArrayToBase64(await encryptPayload(eJsonStr));
    filesToSave.push({ relPath: `${dataPrefix}ekadashi_${eYr}.enc`, contentBase64: encEB64, jsonBackup: { relPath: `${dataPrefix}ekadashi_${eYr}.json`, contentBase64: utf8ToBase64(eJsonStr) } });
    purgePaths.push(`${dataPrefix}ekadashi_${eYr}.enc`);
    bumpYear(eYr).ekadashi_file = `ekadashi_${eYr}.enc`;
    b.ekadashiChangedYears[eYr] = false;
    try {
      sessionStorage.setItem(ssKey(`ekadashi_${eYr}`, lang), eJsonStr);
      localStorage.removeItem(lsKey(`draft_ekadashi_${eYr}`, lang));
    } catch (_) {}
  }

  const govtYears = Array.from(new Set([
    ...seedYears.map(String),
    ...Object.keys(b.govtHolidaysChangedYears || {}).filter(y => b.govtHolidaysChangedYears[y])
  ])).filter(y => b.govtHolidaysCache[y] && !deletedList.includes(Number(y)));
  for (const gYr of govtYears) {
    const gObj = { year: Number(gYr), govtHolidays: b.govtHolidaysCache[gYr].govtHolidays || [] };
    const gJsonStr = JSON.stringify(gObj, null, 2);
    const encGB64 = uint8ArrayToBase64(await encryptPayload(gJsonStr));
    filesToSave.push({ relPath: `${dataPrefix}govt_holidays_${gYr}.enc`, contentBase64: encGB64, jsonBackup: { relPath: `${dataPrefix}govt_holidays_${gYr}.json`, contentBase64: utf8ToBase64(gJsonStr) } });
    purgePaths.push(`${dataPrefix}govt_holidays_${gYr}.enc`);
    bumpYear(gYr).govt_holidays_file = `govt_holidays_${gYr}.enc`;
    b.govtHolidaysChangedYears[gYr] = false;
    try {
      sessionStorage.setItem(ssKey(`govt_holidays_${gYr}`, lang), gJsonStr);
      localStorage.removeItem(lsKey(`draft_govt_holidays_${gYr}`, lang));
    } catch (_) {}
  }

  if (hasSp) {
    for (const [fName, b64] of Object.entries(b.pendingStatusPhotoUploads || {})) {
      filesToSave.push({ relPath: `${dataPrefix}${fName}`, contentBase64: b64, jsonBackup: null });
      purgePaths.push(`${dataPrefix}${fName}`);
    }
    (b.pendingStatusPhotoDeletes || new Set()).forEach(delFile => {
      filesToDelete.push(`${dataPrefix}${delFile}`);
      purgePaths.push(`${dataPrefix}${delFile}`);
    });
    b.activeStatusPhotosManifest.version = Math.max(b.activeStatusPhotosManifest.version || 1, langNode.status_photos_version || 1) + 1;
    const dNow = new Date();
    b.activeStatusPhotosManifest.last_updated = `${dNow.getFullYear()}-${String(dNow.getMonth() + 1).padStart(2, "0")}-${String(dNow.getDate()).padStart(2, "0")}`;
    const manifestJsonStr = JSON.stringify(b.activeStatusPhotosManifest, null, 2);
    filesToSave.push({ relPath: `${dataPrefix}status_photos_manifest.json`, contentBase64: utf8ToBase64(manifestJsonStr), jsonBackup: null });
    purgePaths.push(`${dataPrefix}status_photos_manifest.json`);
    langNode.status_photos_version = b.activeStatusPhotosManifest.version;
    langNode.status_photos_file = "status_photos_manifest.json";
    b.pendingStatusPhotoUploads = {};
    b.pendingStatusPhotoDeletes = new Set();
    b.hasStatusPhotosChanges = false;
    try {
      sessionStorage.setItem(ssKey("status_photos_manifest", lang), manifestJsonStr);
      localStorage.removeItem(lsKey("draft_status_photos_manifest", lang));
      localStorage.removeItem(lsKey("draft_sp_uploads", lang));
      localStorage.removeItem(lsKey("draft_sp_deletes", lang));
    } catch (_) {}
  }

  if (hasSt) {
    b.activeStatusTitlesConfig.version = (b.activeStatusTitlesConfig.version || 1) + 1;
    const dNowT = new Date();
    b.activeStatusTitlesConfig.last_updated = `${dNowT.getFullYear()}-${String(dNowT.getMonth() + 1).padStart(2, "0")}-${String(dNowT.getDate()).padStart(2, "0")}`;
    const titlesJsonStr = JSON.stringify(b.activeStatusTitlesConfig, null, 2);
    filesToSave.push({ relPath: `${dataPrefix}status_titles.json`, contentBase64: utf8ToBase64(titlesJsonStr), jsonBackup: null });
    purgePaths.push(`${dataPrefix}status_titles.json`);
    langNode.status_titles_version = b.activeStatusTitlesConfig.version;
    langNode.status_titles_file = "status_titles.json";
    b.hasStatusTitlesChanges = false;
    try {
      sessionStorage.setItem(ssKey("status_titles", lang), titlesJsonStr);
      localStorage.removeItem(lsKey("draft_status_titles", lang));
    } catch (_) {}
  }

  if (hasWp) {
    const wpPrefix = getWhatsappDataPrefix(lang);
    for (const [fName, b64] of Object.entries(b.pendingWhatsappPhotoUploads || {})) {
      filesToSave.push({ relPath: `${wpPrefix}${fName}`, contentBase64: b64, jsonBackup: null });
      purgePaths.push(`${wpPrefix}${fName}`);
    }
    (b.pendingWhatsappPhotoDeletes || new Set()).forEach(delFile => {
      filesToDelete.push(`${wpPrefix}${delFile}`);
      purgePaths.push(`${wpPrefix}${delFile}`);
    });
    b.activeWhatsappPhotosManifest.version = Math.max(b.activeWhatsappPhotosManifest.version || 1, langNode.whatsapp_photos_version || 1) + 1;
    const dNowWp = new Date();
    b.activeWhatsappPhotosManifest.last_updated = `${dNowWp.getFullYear()}-${String(dNowWp.getMonth() + 1).padStart(2, "0")}-${String(dNowWp.getDate()).padStart(2, "0")}`;
    const wpManifestJsonStr = JSON.stringify(b.activeWhatsappPhotosManifest, null, 2);
    filesToSave.push({ relPath: `${wpPrefix}manifest.json`, contentBase64: utf8ToBase64(wpManifestJsonStr), jsonBackup: null });
    purgePaths.push(`${wpPrefix}manifest.json`);
    langNode.whatsapp_photos_version = b.activeWhatsappPhotosManifest.version;
    langNode.whatsapp_photos_file = lang === "mr" ? "marathi/whatsappphoto/manifest.json" : "whatsappphoto/manifest.json";
    b.pendingWhatsappPhotoUploads = {};
    b.pendingWhatsappPhotoDeletes = new Set();
    b.hasWhatsappPhotosChanges = false;
    try {
      sessionStorage.setItem(ssKey("whatsapp_photos_manifest", lang), wpManifestJsonStr);
      localStorage.removeItem(lsKey("draft_whatsapp_photos_manifest", lang));
      localStorage.removeItem(lsKey("draft_wp_uploads", lang));
      localStorage.removeItem(lsKey("draft_wp_deletes", lang));
    } catch (_) {}
  }

  deletedList.forEach(delYr => {
    ["calendar_data", "vivah_muhurt", "chaturthi", "ekadashi", "govt_holidays", "rashi_bhavishya", "panchang_data"].forEach(prefix => {
      filesToDelete.push(`${dataPrefix}${prefix}_${delYr}.enc`);
      purgePaths.push(`${dataPrefix}${prefix}_${delYr}.enc`);
    });
  });

  const today = new Date();
  langNode.last_updated = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, "0")}-${String(today.getDate()).padStart(2, "0")}`;
  if (lang !== "mr") {
    langNode.version = (langNode.version || 0) + 1;
  }
  b.pendingDeletedYears = [];
  b.hasUnsavedChanges = false;
  try {
    localStorage.removeItem(lsKey("pending_deleted_years", lang));
    localStorage.removeItem(lsKey("has_unsaved_changes", lang));
  } catch (_) {}

  return { filesToSave, filesToDelete, touched: true, purgePaths };
}

async function publishToGitHubLive() {
  const { token } = getGitHubCredentials();
  if (sessionStorage.getItem("ved_admin_unlocked") !== "true") {
    const pinModal = document.getElementById("pinLockModal");
    if (pinModal) {
      pinModal.style.display = "";
      pinModal.classList.remove("hidden");
    }
    showAlert(uiStr("कृपया आधी 🔐 सिक्रेट पिन टाकून अनलॉक करा!", "Please unlock with your 🔐 Secret PIN first!", "कृपया पहले 🔐 गुप्त पिन डालकर अनलॉक करें!"), "red");
    return;
  }
  if (!isValidGitHubTokenFormat(token) || githubTokenExpiredState) {
    openSettingsForKeyUpdate(uiStr(
      "GitHub Key एक्सपायर झाली आहे किंवा उपलब्ध नाही — कृपया नवीन Key पेस्ट करून सेव्ह करा.",
      "GitHub Key is expired or missing — please paste a new Key and save.",
      "GitHub Key समाप्त हो गई है या उपलब्ध नहीं है — कृपया नई Key पेस्ट करके सेव करें।"
    ));
    showAlert(uiStr("⚠️ कृपया ⚙️ Settings मध्ये नवीन GitHub Key टाका!", "⚠️ Please enter a new GitHub Key in ⚙️ Settings!", "⚠️ कृपया ⚙️ Settings में नई GitHub Key दर्ज करें!"), "red");
    return;
  }

  const pendingSummary = getPendingChangesSummaryList();
  const summaryLines = pendingSummary.length > 0 ? `\n\n${uiStr("पब्लिश होणारे बदल:", "Changes going live:", "पब्लिश होने वाले बदलाव:")}\n• ${pendingSummary.join("\n• ")}` : "";
  const confirmMsg = uiStr(
    `तुम्हाला खालील बदल थेट ॲपमध्ये लाईव्ह पब्लिश करायचे आहेत का?${summaryLines}\n\n• डेटा AES-256 GCM ने एन्क्रिप्ट होईल व Master version.json +१ ने वाढेल.`,
    `Publish the following changes live to the app?${summaryLines}\n\n• Data will be AES-256 GCM encrypted and Master version.json will increment by +1.`,
    `क्या आप निम्न बदलाव ऐप में लाइव पब्लिश करना चाहते हैं?${summaryLines}\n\n• डेटा AES-256 GCM से एन्क्रिप्ट होगा और Master version.json +१ बढ़ेगा।`
  );
  if (!confirm(confirmMsg)) return;

  const modal = document.getElementById("publishProgressModal");
  modal.classList.remove("hidden");

  const cardEl = document.getElementById("publishProgressCard");
  const iconWrap = document.getElementById("publishIconWrapper");
  const titleEl = document.getElementById("publishModalTitle");
  const statusEl = document.getElementById("publishModalStatus");
  const footerEl = document.getElementById("publishModalFooter");
  const barFill = document.getElementById("publishProgressBarFill");
  const barPct = document.getElementById("publishProgressPercent");
  const barCount = document.getElementById("publishProgressCount");
  const langBadgesEl = document.getElementById("publishLangBadges");
  const stepEnc = document.getElementById("stepEncrypt");
  const stepPushCal = document.getElementById("stepPushCalendar");
  const stepVer = document.getElementById("stepUpdateVersion");
  const stepFin = document.getElementById("stepFinalize");

  const setStepPending = (el) => {
    if (!el) return;
    el.className = "flex items-center gap-2 text-slate-400";
    if (el.firstElementChild) el.firstElementChild.className = "w-2.5 h-2.5 rounded-full bg-slate-300 shrink-0";
  };
  const setStepActive = (el, text) => {
    if (el) {
      el.className = "flex items-center gap-2 text-blue-700 font-bold";
      if (el.firstElementChild) el.firstElementChild.className = "w-2.5 h-2.5 rounded-full bg-blue-500 animate-ping shrink-0";
    }
    if (text && statusEl) statusEl.textContent = text;
  };
  const setStepDone = (el) => {
    if (!el) return;
    el.className = "flex items-center gap-2 text-emerald-700 font-bold";
    if (el.firstElementChild) el.firstElementChild.className = "w-2.5 h-2.5 rounded-full bg-emerald-500 shrink-0";
  };
  const setStepFailed = (el) => {
    if (!el) return;
    el.className = "flex items-center gap-2 text-red-700 font-bold";
    if (el.firstElementChild) el.firstElementChild.className = "w-2.5 h-2.5 rounded-full bg-red-600 shrink-0";
  };
  const setPublishBar = (pct, countText = "", statusText = "", state = "running") => {
    const clamped = Math.max(0, Math.min(100, Math.round(pct)));
    if (barFill) {
      barFill.style.width = `${clamped}%`;
      barFill.className = state === "error"
        ? "bg-red-600 h-3 rounded-full transition-all duration-300"
        : (state === "done"
          ? "bg-emerald-600 h-3 rounded-full transition-all duration-300"
          : "bg-gradient-to-r from-blue-500 via-indigo-500 to-emerald-500 h-3 rounded-full transition-all duration-300");
    }
    if (barPct) {
      barPct.textContent = state === "error" ? uiStr("त्रुटी", "Error", "त्रुटि") : `${clamped}%`;
      barPct.className = state === "error"
        ? "text-red-700 font-extrabold"
        : (state === "done" ? "text-emerald-700 font-extrabold" : "text-indigo-700 font-extrabold");
    }
    if (countText && barCount) barCount.textContent = countText;
    if (statusText && statusEl) statusEl.textContent = statusText;
  };

  if (cardEl) cardEl.className = "bg-white rounded-3xl shadow-2xl max-w-md w-full p-6 text-center space-y-4 border border-slate-100";
  if (iconWrap) {
    iconWrap.className = "w-16 h-16 mx-auto rounded-2xl bg-emerald-100 text-emerald-600 flex items-center justify-center text-3xl shadow";
    iconWrap.textContent = "🚀";
  }
  titleEl.textContent = uiStr("थेट GitHub वर पब्लिश करत आहे...", "Publishing Live to GitHub...", "सीधे GitHub पर पब्लिश हो रहा है...");
  footerEl.classList.add("hidden");
  [stepEnc, stepPushCal, stepVer, stepFin].forEach(setStepPending);
  if (langBadgesEl) langBadgesEl.innerHTML = "";
  setPublishBar(3, uiStr("सर्व्हर तपासत आहे...", "Checking server...", "सर्वर जांचा जा रहा है..."), uiStr("कृपया थांबा, डेटा तपासून एन्क्रिप्ट केला जात आहे...", "Please wait, verifying and encrypting data...", "कृपया प्रतीक्षा करें, डेटा एन्क्रिप्ट किया जा रहा है..."));

  let currentActiveStepEl = stepEnc;
  try {
    saveActiveStateToBucket(activeLang);
    const existingV2VerFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, `${DATA_V2_PREFIX}version.json`).catch(() => null);
    const isInitialV2Seed = !existingV2VerFile;

    let remoteGlobalVersion = activeVersionConfig.version || 31;
    let remoteVerObj = null;
    if (existingV2VerFile && existingV2VerFile.content) {
      try {
        remoteVerObj = JSON.parse(base64ToUtf8(existingV2VerFile.content));
        if (remoteVerObj && typeof remoteVerObj.version === "number") {
          remoteGlobalVersion = Math.max(remoteGlobalVersion, remoteVerObj.version);
        }
        if (remoteVerObj && remoteVerObj.languages && typeof remoteVerObj.languages === "object") {
          if (!activeVersionConfig.languages) activeVersionConfig.languages = {};
          for (const lCode of Object.keys(remoteVerObj.languages)) {
            if (lCode === "mr") continue;
            if (remoteVerObj.languages[lCode] && !activeVersionConfig.languages[lCode]) {
              activeVersionConfig.languages[lCode] = JSON.parse(JSON.stringify(remoteVerObj.languages[lCode]));
            }
          }
          hydrateDynamicLanguagesFromVersionConfig();
        }
      } catch (_) {}
    }

    // टप्पा १: सर्व भाषांचे बंडल एकत्र करून एन्क्रिप्ट करणे (5% -> 25%)
    currentActiveStepEl = stepEnc;
    setStepActive(stepEnc, uiStr("सर्व भाषांचा डेटा तपासून एन्क्रिप्ट करत आहे...", "Preparing and encrypting data for all languages...", "सभी भाषाओं का डेटा एन्क्रिप्ट किया जा रहा है..."));
    const langBundles = [];
    const allPurgePaths = [`${DATA_V2_PREFIX}version.json`];
    const allFilesToDelete = [];

    for (let li = 0; li < SUPPORTED_LANGS.length; li++) {
      const lang = SUPPORTED_LANGS[li];
      const lbl = getLangMeta(lang).label;
      setPublishBar(6 + Math.round(((li + 1) / SUPPORTED_LANGS.length) * 18), uiStr(`${lbl} तपासत आहे...`, `Preparing ${lbl}...`, `${lbl} तैयार हो रहा है...`), `[${lbl}] ${uiStr("डेटा तयार व एन्क्रिप्ट होत आहे...", "Preparing & encrypting data...", "डेटा तैयार व एन्क्रिप्ट हो रहा है...")}`);
      const bundle = await collectLanguageBundleOperations(lang, { isInitialV2Seed });
      if (bundle.touched) {
        langBundles.push({ lang, label: lbl, bundle, status: "pending" });
        bundle.filesToDelete.forEach(p => allFilesToDelete.push(p));
        bundle.purgePaths.forEach(p => { if (!allPurgePaths.includes(p)) allPurgePaths.push(p); });
      }
    }
    setStepDone(stepEnc);

    const renderLangPills = () => {
      if (!langBadgesEl) return;
      langBadgesEl.innerHTML = langBundles.map(lb => {
        const cls = lb.status === "done"
          ? "bg-emerald-100 text-emerald-800 border-emerald-300"
          : (lb.status === "active"
            ? "bg-blue-100 text-blue-800 border-blue-300 animate-pulse"
            : "bg-slate-100 text-slate-600 border-slate-200");
        const ico = lb.status === "done" ? "✅" : (lb.status === "active" ? "⏳" : "•");
        return `<span class="text-[10.5px] font-extrabold px-2.5 py-0.5 rounded-full border ${cls}">${ico} ${lb.label}</span>`;
      }).join("");
    };
    renderLangPills();

    // टप्पा २: सर्व भाषांच्या फाइल्स सर्व्हरवर अपलोड करणे (25% -> 82%)
    currentActiveStepEl = stepPushCal;
    const totalFiles = langBundles.reduce((acc, lb) => acc + lb.bundle.filesToSave.length, 0);
    let doneFiles = 0;

    if (totalFiles > 0) {
      for (const lb of langBundles) {
        lb.status = "active";
        renderLangPills();
        for (const f of lb.bundle.filesToSave) {
          const pctBefore = 25 + Math.round((doneFiles / totalFiles) * 57);
          const countLbl = uiStr(`${toMarathiDigits(doneFiles + 1)} / ${toMarathiDigits(totalFiles)} फाइल्स`, `${doneFiles + 1} / ${totalFiles} files`, `${toMarathiDigits(doneFiles + 1)} / ${toMarathiDigits(totalFiles)} फ़ाइलें`);
          setStepActive(stepPushCal, `[${lb.label}] ${f.relPath} ${uiStr("अपलोड होत आहे...", "uploading...", "अपलोड हो रहा है...")}`);
          setPublishBar(pctBefore, countLbl);

          await pushGitHubFileToRepo(LIVE_DATA_REPO, f.relPath, f.contentBase64, `Update ${f.relPath} via Admin Dashboard`);
          try {
            await pushGitHubFileToRepo(SOURCE_CODE_REPO, `data/${f.relPath}`, f.contentBase64, `Update data/${f.relPath} via Admin Dashboard`);
            if (f.jsonBackup) {
              await pushGitHubFileToRepo(SOURCE_CODE_REPO, `data/${f.jsonBackup.relPath}`, f.jsonBackup.contentBase64, `Update data/${f.jsonBackup.relPath} via Admin Dashboard`);
            }
          } catch (_) {}
          doneFiles++;
          const pctAfter = 25 + Math.round((doneFiles / totalFiles) * 57);
          setPublishBar(pctAfter, uiStr(`${toMarathiDigits(doneFiles)} / ${toMarathiDigits(totalFiles)} फाइल्स पूर्ण`, `${doneFiles} / ${totalFiles} files uploaded`, `${toMarathiDigits(doneFiles)} / ${toMarathiDigits(totalFiles)} फ़ाइलें पूर्ण`));
        }
        lb.status = "done";
        renderLangPills();
      }
    }
    setStepDone(stepPushCal);

    // टप्पा ३: version.json अपडेट आणि जुन्या फाइल्स डिलीट (82% -> 94%)
    currentActiveStepEl = stepVer;
    setStepActive(stepVer, uiStr(`${DATA_V2_PREFIX}version.json अपडेट करत आहे...`, `Updating ${DATA_V2_PREFIX}version.json...`, `${DATA_V2_PREFIX}version.json अपडेट हो रहा है...`));
    setPublishBar(85, uiStr("व्हर्जन अपडेट होत आहे...", "Updating version...", "वर्ज़न अपडेट हो रहा है..."));

    activeVersionConfig.version = remoteGlobalVersion + 1;
    const today = new Date();
    activeVersionConfig.last_updated = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, "0")}-${String(today.getDate()).padStart(2, "0")}`;
    syncMasterFlagsToConfig();

    const newVersionJsonBase64 = utf8ToBase64(JSON.stringify(activeVersionConfig, null, 2));
    await pushGitHubFileToRepo(LIVE_DATA_REPO, `${DATA_V2_PREFIX}version.json`, newVersionJsonBase64, `Auto-increment ${DATA_V2_PREFIX}version.json to ${activeVersionConfig.version} via Admin Dashboard`);
    try {
      await pushGitHubFileToRepo(SOURCE_CODE_REPO, `data/${DATA_V2_PREFIX}version.json`, newVersionJsonBase64, `Auto-increment data/${DATA_V2_PREFIX}version.json to ${activeVersionConfig.version} via Admin Dashboard`);
    } catch (_) {}

    if (allFilesToDelete.length > 0) {
      setPublishBar(90, uiStr(`${toMarathiDigits(allFilesToDelete.length)} जुन्या फाइल्स काढत आहे...`, `Removing ${allFilesToDelete.length} old files...`, `${toMarathiDigits(allFilesToDelete.length)} पुरानी फ़ाइलें हटाई जा रही हैं...`));
      for (const delPath of allFilesToDelete) {
        try { await deleteGitHubFileFromRepo(LIVE_DATA_REPO, delPath, `Delete ${delPath}`); } catch (_) {}
        try { await deleteGitHubFileFromRepo(SOURCE_CODE_REPO, `data/${delPath}`, `Delete data/${delPath}`); } catch (_) {}
      }
    }
    setStepDone(stepVer);

    // टप्पा ४: CDN कॅश क्लिअर व फायनलायझेशन (94% -> 100%)
    currentActiveStepEl = stepFin;
    setStepActive(stepFin, uiStr("लाईव्ह युझर्ससाठी CDN कॅश रिफ्रेश करत आहे...", "Refreshing CDN cache for live users...", "लाइव उपयोगकर्ताओं के लिए CDN कैश रिफ्रेश हो रहा है..."));
    setPublishBar(95, uiStr("कॅश क्लिअर होत आहे...", "Clearing cache...", "कैश क्लियर हो रहा है..."));

    try {
      const purgeUrls = allPurgePaths.map(p => `https://purge.jsdelivr.net/gh/${LIVE_DATA_REPO}@main/${p}`);
      await Promise.allSettled(purgeUrls.map(u => fetch(u, { method: "GET" })));
    } catch (_) {}

    setStepDone(stepFin);
    setPublishBar(100, uiStr("सर्व बदल लाईव्ह झाले!", "All changes live!", "सभी बदलाव लाइव हो गए!"), "", "done");

    hasMasterConfigChanges = false;
    restoreBucketToActiveState(activeLang);
    try {
      sessionStorage.setItem("ved_version_config", JSON.stringify(activeVersionConfig));
      localStorage.removeItem("ved_draft_version_config");
      localStorage.removeItem("ved_has_unsaved_master_flags");
    } catch (_) {}
    SUPPORTED_LANGS.forEach(l => setHasUnsavedChanges(false, l));
    updateVersionAndFlagsUI();
    renderCalendarYearControls();
    updateStatusPhotosBadges();
    if (typeof renderSpManageGrid === "function") renderSpManageGrid();
    if (selectedDayData && typeof renderStatusFestivalCheckboxes === "function") renderStatusFestivalCheckboxes();

    if (cardEl) cardEl.className = "bg-white rounded-3xl shadow-2xl max-w-md w-full p-6 text-center space-y-4 border border-emerald-200";
    if (iconWrap) iconWrap.textContent = "✅";
    titleEl.textContent = uiStr("🎉 यशस्वीरित्या लाईव्ह पब्लिश झाले!", "🎉 Published Live Successfully!", "🎉 सफलतापूर्वक लाइव पब्लिश हुआ!");
    statusEl.innerHTML = uiStr(
      `ग्लोबल व्हर्जन नंबर आता <strong>${toMarathiDigits(activeVersionConfig.version)}</strong> झाला आहे.`,
      `Global version is now <strong>${activeVersionConfig.version}</strong>.`,
      `ग्लोबल वर्ज़न अब <strong>${toMarathiDigits(activeVersionConfig.version)}</strong> हो गया है।`
    );
    footerEl.classList.remove("hidden");
    showAlert(uiStr(
      `✓ व्हर्जन ${toMarathiDigits(activeVersionConfig.version)} थेट GitHub वर पब्लिश झाले!`,
      `✓ Version ${activeVersionConfig.version} published live to GitHub!`,
      `✓ वर्ज़न ${toMarathiDigits(activeVersionConfig.version)} GitHub पर पब्लिश हुआ!`
    ), "green");
  } catch (err) {
    console.error("Publish error:", err);
    setStepFailed(currentActiveStepEl);
    setPublishBar(100, uiStr("पब्लिश अयशस्वी", "Publish failed", "पब्लिश विफल"), err.message, "error");
    if (cardEl) cardEl.className = "bg-white rounded-3xl shadow-2xl max-w-md w-full p-6 text-center space-y-4 border border-red-200";
    if (iconWrap) {
      iconWrap.className = "w-16 h-16 mx-auto rounded-2xl bg-red-100 text-red-600 flex items-center justify-center text-3xl shadow";
      iconWrap.textContent = "❌";
    }
    titleEl.textContent = uiStr("पब्लिश करताना त्रुटी आली", "Publish Failed", "पब्लिश करने में त्रुटि");
    statusEl.textContent = err.message;
    footerEl.classList.remove("hidden");
    showAlert(uiStr("पब्लिश त्रुटी: ", "Publish error: ", "पब्लिश त्रुटि: ") + err.message, "red");
  }
}

// ११.अ लोकल टेस्ट सर्व्हर सेव्ह (फक्त localhost वर dashboard/data/ मध्ये सेव्ह करण्यासाठी — Live वर अजिबात परिणाम नाही)
async function saveToLocalTestServer() {
  if (!isLocalDashboardHost()) {
    showAlert(uiStr("लोकल टेस्ट सेव्ह फक्त localhost वरच चालतो!", "Local Test Save works only on localhost!", "लोकल टेस्ट सेव केवल localhost पर काम करता है!"), "red");
    return;
  }
  const btn = document.getElementById("btnSaveLocalTest");
  const prevHtml = btn ? btn.innerHTML : "";
  if (btn) {
    btn.disabled = true;
    btn.innerHTML = `<span>⏳</span><span>${uiStr("सेव्ह होत आहे...", "Saving...", "सेव हो रहा है...")}</span>`;
  }

  try {
    saveActiveStateToBucket(activeLang);
    const filesToSave = [];
    const filesToDelete = [];

    for (const lang of SUPPORTED_LANGS) {
      const bundle = await collectLanguageBundleOperations(lang, { isInitialV2Seed: false });
      if (!bundle.touched) continue;
      bundle.filesToSave.forEach(f => filesToSave.push({ name: f.relPath, contentBase64: f.contentBase64 }));
      bundle.filesToDelete.forEach(p => filesToDelete.push(p));
    }

    let localGlobalVer = activeVersionConfig.version || 72;
    try {
      const localVerRes = await fetch(`data/${DATA_V2_PREFIX}version.json?t=${Date.now()}`);
      if (localVerRes.ok) {
        const localVerJson = await localVerRes.json();
        if (localVerJson && typeof localVerJson.version === "number") {
          localGlobalVer = Math.max(localGlobalVer, localVerJson.version);
        }
      }
    } catch (_) {}
    activeVersionConfig.version = localGlobalVer + 1;

    const today = new Date();
    activeVersionConfig.last_updated = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, "0")}-${String(today.getDate()).padStart(2, "0")}`;
    syncMasterFlagsToConfig();

    filesToSave.push({
      name: `${DATA_V2_PREFIX}version.json`,
      contentBase64: utf8ToBase64(JSON.stringify(activeVersionConfig, null, 2))
    });

    const saveRes = await fetch("/api/local-save", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ files: filesToSave, deleteFiles: filesToDelete })
    });
    const saveJson = await saveRes.json();
    if (!saveRes.ok || !saveJson.ok) {
      throw new Error(saveJson.error || `HTTP ${saveRes.status}`);
    }

    hasMasterConfigChanges = false;
    restoreBucketToActiveState(activeLang);
    try {
      sessionStorage.setItem("ved_version_config", JSON.stringify(activeVersionConfig));
      localStorage.removeItem("ved_draft_version_config");
      localStorage.removeItem("ved_has_unsaved_master_flags");
    } catch (_) {}
    setHasUnsavedChanges(false, activeLang);
    updateVersionAndFlagsUI();
    renderCalendarYearControls();

    const langVer = getLangVersionNode(activeLang)?.version || activeVersionConfig.version;
    showAlert(
      uiStr(
        `🧪 लोकल टेस्ट सेव्ह पूर्ण! (${getLangMeta().label} v${toMarathiDigits(langVer)}) • सेव्ह: ${saveJson.saved.length} फाईल्स` +
        (saveJson.deleted.length ? ` • हटवलेल्या: ${saveJson.deleted.length}` : ""),
        `🧪 Local test save complete! (${getLangMeta().label} v${langVer}) • Saved: ${saveJson.saved.length} files` +
        (saveJson.deleted.length ? ` • Deleted: ${saveJson.deleted.length}` : ""),
        `🧪 लोकल टेस्ट सेव पूर्ण! (${getLangMeta().label} v${toMarathiDigits(langVer)}) • सेव: ${saveJson.saved.length} फ़ाइलें` +
        (saveJson.deleted.length ? ` • हटाई गई: ${saveJson.deleted.length}` : "")
      ),
      "green"
    );
  } catch (err) {
    console.error("Local save error:", err);
    showAlert(uiStr("लोकल टेस्ट सेव्ह त्रुटी: ", "Local test save error: ", "लोकल टेस्ट सेव त्रुटि: ") + err.message, "red");
  } finally {
    if (btn) {
      btn.disabled = false;
      btn.innerHTML = prevHtml;
    }
    updatePublishButtonState();
  }
}

// १२. Key व पिन व्हॉल्ट एकाच क्लिकमध्ये सेव्ह करणे (१-क्लिक सेव्ह + दोनही रेपो अपडेट)
function setKeySaveStatus(message, type = "blue") {
  const el = document.getElementById("keySaveStatusMsg");
  if (!el) return;
  if (!message) {
    el.classList.add("hidden");
    el.textContent = "";
    return;
  }
  const colorMap = {
    green: "bg-emerald-50 border border-emerald-300 text-emerald-800",
    red: "bg-red-50 border border-red-300 text-red-800",
    amber: "bg-amber-50 border border-amber-300 text-amber-900",
    blue: "bg-blue-50 border border-blue-300 text-blue-800"
  };
  el.className = `text-xs font-bold rounded-xl px-3 py-2 ${colorMap[type] || colorMap.blue}`;
  el.textContent = message;
  el.classList.remove("hidden");
}

async function handleSaveKeyAndVault() {
  const rawTokenInput = document.getElementById("inputGitHubToken")?.value.trim() || "";
  const tokenInput = rawTokenInput || (sessionStorage.getItem("ved_github_token") || "").trim();
  const rawPinInput = document.getElementById("inputVaultPin")?.value || "";
  const normalizedPinInput = normalizePinInput(rawPinInput);
  const sessionPin = normalizePinInput(sessionStorage.getItem("ved_session_pin") || "");
  const pinInput = normalizedPinInput || sessionPin;
  const repoInput = document.getElementById("inputRepoName")?.value.trim() || "";
  const branchInput = document.getElementById("inputBranchName")?.value.trim() || "";

  if (!isValidGitHubTokenFormat(tokenInput)) {
    const msg = uiStr(
      "कृपया आधी वैध GitHub Key / Token (ghp_... किंवा github_pat_...) पेस्ट करा!",
      "Please paste a valid GitHub Key / Token (ghp_... or github_pat_...) first!",
      "कृपया पहले वैध GitHub Key / Token (ghp_... या github_pat_...) पेस्ट करें!"
    );
    setKeySaveStatus(`❌ ${msg}`, "red");
    showAlert(msg, "red");
    document.getElementById("inputGitHubToken")?.focus();
    return;
  }

  if (rawPinInput.trim().length > 0 && !/^\d{4}$/.test(normalizedPinInput)) {
    const msg = uiStr(
      "कृपया फक्त ४-अंकी नंबर पिन टाका!",
      "Please enter a 4-digit numeric PIN only!",
      "कृपया केवल ४-अंकों का संख्यात्मक पिन दर्ज करें!"
    );
    setKeySaveStatus(`❌ ${msg}`, "red");
    showAlert(msg, "red");
    document.getElementById("inputVaultPin")?.focus();
    return;
  }

  if (!/^\d{4}$/.test(pinInput)) {
    const msg = uiStr(
      "कृपया ४-अंकी सिक्रेट पिन टाका!",
      "Please enter a 4-digit secret PIN!",
      "कृपया ४-अंकों का गुप्त पिन दर्ज करें!"
    );
    setKeySaveStatus(`❌ ${msg}`, "red");
    showAlert(msg, "red");
    document.getElementById("inputVaultPin")?.focus();
    return;
  }

  const saveBtn = document.getElementById("btnSaveKeyAndVault");
  const prevBtnHtml = saveBtn ? saveBtn.innerHTML : "";
  if (saveBtn) {
    saveBtn.disabled = true;
    saveBtn.innerHTML = `<span class="animate-spin">⏳</span> <span>${uiStr("Key तपासत आहे व सेव्ह करत आहे...", "Verifying & saving Key...", "Key जांच कर सेव हो रही है...")}</span>`;
  }

  try {
    setKeySaveStatus(uiStr("⏳ नवीन GitHub Key थेट GitHub वर तपासत आहे...", "⏳ Verifying new GitHub Key on GitHub...", "⏳ नई GitHub Key GitHub पर जांची जा रही है..."), "blue");
    const check = await verifyGitHubTokenLive(tokenInput);
    if (check.expired) {
      const msg = uiStr(
        "ही GitHub Key अवैध किंवा एक्सपायर झाली आहे (401/403)! कृपया नवीन वैध Token पेस्ट करा.",
        "This GitHub Key is invalid or expired (401/403)! Please paste a valid Token.",
        "यह GitHub Key अमान्य या समाप्त हो गई है (401/403)! कृपया नया वैध Token पेस्ट करें।"
      );
      setKeySaveStatus(`❌ ${msg}`, "red");
      showAlert(msg, "red");
      return;
    }
    if (!check.valid && !check.networkError) {
      const msg = uiStr(
        `GitHub Key तपासणी अयशस्वी झाली (HTTP ${check.status}). कृपया Key तपासा.`,
        `GitHub Key verification failed (HTTP ${check.status}). Please check the Key.`,
        `GitHub Key सत्यापन विफल रहा (HTTP ${check.status})। कृपया Key जांचें।`
      );
      setKeySaveStatus(`❌ ${msg}`, "red");
      showAlert(msg, "red");
      return;
    }

    githubTokenExpiredState = false;
    sessionStorage.setItem("ved_github_token", tokenInput);
    sessionStorage.setItem("ved_admin_unlocked", "true");
    sessionStorage.setItem("ved_session_pin", pinInput);
    localStorage.removeItem("ved_github_token");
    if (repoInput) localStorage.setItem("ved_github_repo", repoInput);
    if (branchInput) localStorage.setItem("ved_github_branch", branchInput);

    setKeySaveStatus(uiStr("🔐 पिन व्हॉल्ट एन्क्रिप्ट करून सर्व्हरवर सेव्ह करत आहे...", "🔐 Encrypting PIN vault & saving to server...", "🔐 पिन वॉल्ट एन्क्रिप्ट कर सर्वर पर सेव हो रहा है..."), "blue");
    const pinHash = await hashPinWithSalt(pinInput);
    const encryptedTokenBytes = await encryptTokenWithPin(tokenInput, pinInput);
    const vaultPayload = {
      v: 2,
      updated_at: new Date().toISOString(),
      pinHash: pinHash,
      tokenVault: uint8ArrayToBase64(encryptedTokenBytes)
    };
    const vaultJsonStr = JSON.stringify(vaultPayload);
    cachedVaultBytes = new TextEncoder().encode(vaultJsonStr);
    const vaultBase64 = utf8ToBase64(vaultJsonStr);

    let livePushOk = false;
    let livePushErr = "";
    let sourcePushOk = false;

    try {
      await pushGitHubFileToRepo(
        LIVE_DATA_REPO,
        "admin_vault.enc",
        vaultBase64,
        "Update PIN-independent V2 admin vault",
        "main"
      );
      livePushOk = true;
      await pushGitHubFileToRepo(
        LIVE_DATA_REPO,
        "dashboard/admin_vault.enc",
        vaultBase64,
        "Sync dashboard admin vault",
        "main"
      ).catch(() => {});
    } catch (e) {
      livePushErr = e?.message || "Unknown error";
      console.warn("Live vault push warning:", e);
    }

    try {
      await pushGitHubFile(
        "dashboard/admin_vault.enc",
        vaultBase64,
        "Update PIN-independent V2 admin vault"
      );
      sourcePushOk = true;
      await pushGitHubFile(
        "admin_vault.enc",
        vaultBase64,
        "Sync root admin vault"
      ).catch(() => {});
    } catch (e) {
      console.warn("Source vault push warning:", e);
    }

    const tokEl = document.getElementById("inputGitHubToken");
    if (tokEl) tokEl.value = "";
    const pinEl = document.getElementById("inputVaultPin");
    if (pinEl) pinEl.value = "";
    const expiredBanner = document.getElementById("keyExpiredBanner");
    if (expiredBanner) expiredBanner.classList.add("hidden");

    updateGitHubConnectionStatus();
    updatePublishButtonState();
    ensureJsdelivrWebhook().catch(() => {});

    if (livePushOk) {
      const loginTag = check.login ? ` (@${check.login})` : "";
      const extraWarn = sourcePushOk ? "" : uiStr(" (टीप: मुख्य कोड रेपो अपडेट करताना थोडी अडचण आली)", " (Note: minor issue syncing main code repo)", " (नोट: मुख्य कोड रेपो अपडेट करने में थोड़ी समस्या आई)");
      setKeySaveStatus(uiStr(
        `✅ Key व पिन व्हॉल्ट यशस्वीरित्या सेव्ह झाले${loginTag}!${extraWarn}`,
        `✅ Key & PIN vault saved successfully${loginTag}!${extraWarn}`,
        `✅ Key व पिन वॉल्ट सफलतापूर्वक सेव हुए${loginTag}!${extraWarn}`
      ), "green");
      showAlert(uiStr("✓ नवीन GitHub Key व पिन व्हॉल्ट एकाच क्लिकमध्ये लाईव्ह सेव्ह झाले!", "✓ New GitHub Key & PIN vault saved live in one click!", "✓ नई GitHub Key व पिन वॉल्ट एक क्लिक में लाइव सेव हुए!"), "green");
    } else {
      setKeySaveStatus(uiStr(
        `⚠️ Key सेव्ह झाली आहे, पण Live Repo वर admin_vault.enc पुश करताना अडचण: ${livePushErr}`,
        `⚠️ Key saved, but issue pushing admin_vault.enc to Live Repo: ${livePushErr}`,
        `⚠️ Key सेव हो गई है, लेकिन Live Repo पर admin_vault.enc पुश करने में समस्या: ${livePushErr}`
      ), "amber");
      showAlert(uiStr("⚠️ Key स्थानिक सत्रात सेव्ह झाली पण GitHub व्हॉल्ट पुश करताना अडचण आली.", "⚠️ Key saved in local session, but pushing GitHub vault failed.", "⚠️ Key लोकल सेशन में सेव हुई लेकिन GitHub वॉल्ट पुश विफल रहा।"), "red");
    }

    if (!getHasUnsavedChanges()) {
      loadLiveDataFromGitHub().catch(err => console.warn("GitHub refresh after key update:", err));
    }
  } catch (err) {
    console.error("Save key & vault error:", err);
    setKeySaveStatus(uiStr(`❌ सेव्ह करताना त्रुटी: ${err.message}`, `❌ Error saving: ${err.message}`, `❌ सेव करने में त्रुटि: ${err.message}`), "red");
    showAlert(uiStr("Key सेव्ह करताना त्रुटी: ", "Error saving Key: ", "Key सेव करने में त्रुटि: ") + err.message, "red");
  } finally {
    if (saveBtn) {
      saveBtn.disabled = false;
      saveBtn.innerHTML = prevBtnHtml;
    }
  }
}

const handleCreateVaultWithPin = handleSaveKeyAndVault;

function normalizePinInput(inputStr) {
  if (!inputStr) return "";
  const marathiDigits = ['०', '१', '२', '३', '४', '५', '६', '७', '८', '९'];
  let normalized = String(inputStr).trim().replace(/\s+/g, '');
  marathiDigits.forEach((mDigit, idx) => {
    normalized = normalized.replaceAll(mDigit, String(idx));
  });
  return normalized;
}

function parseVaultBytes(bytes) {
  if (!bytes || bytes.length < 40) return null;
  if (bytes[0] === 123) {
    try {
      const txt = new TextDecoder().decode(bytes);
      const parsed = JSON.parse(txt);
      if (parsed && parsed.v === 2 && parsed.pinHash && parsed.tokenVault) {
        return {
          v: 2,
          pinHash: String(parsed.pinHash),
          updatedAt: parsed.updated_at || "",
          tokenVaultBytes: base64ToUint8Array(parsed.tokenVault),
          rawBytes: bytes
        };
      }
    } catch (_) {
      return null;
    }
  }
  if (bytes.length <= 500 && bytes[0] !== 60) {
    return {
      v: 1,
      pinHash: null,
      updatedAt: "",
      tokenVaultBytes: bytes,
      rawBytes: bytes
    };
  }
  return null;
}

async function loadVaultData(forceRefresh = false) {
  if (!forceRefresh && cachedVaultBytes) {
    const cached = parseVaultBytes(cachedVaultBytes);
    if (cached) return cached;
  }

  const ts = Date.now();
  const candidates = isLocalDashboardHost()
    ? [
        `admin_vault.enc?t=${ts}`,
        `dashboard/admin_vault.enc?t=${ts}`,
        `https://raw.githubusercontent.com/${LIVE_DATA_REPO}/main/admin_vault.enc?t=${ts}`,
        `https://veddindarshikadata.pages.dev/admin_vault.enc?t=${ts}`
      ]
    : [
        `https://raw.githubusercontent.com/${LIVE_DATA_REPO}/main/admin_vault.enc?t=${ts}`,
        `admin_vault.enc?t=${ts}`,
        `https://veddindarshikadata.pages.dev/admin_vault.enc?t=${ts}`,
        `dashboard/admin_vault.enc?t=${ts}`
      ];

  for (const url of candidates) {
    try {
      const res = await fetch(url, { cache: "no-store" });
      if (!res.ok) continue;
      const contentType = (res.headers.get("content-type") || "").toLowerCase();
      if (contentType.includes("text/html")) continue;
      const bytes = new Uint8Array(await res.arrayBuffer());
      const parsed = parseVaultBytes(bytes);
      if (parsed) {
        cachedVaultBytes = parsed.rawBytes;
        return parsed;
      }
    } catch (_) {}
  }

  try {
    const fallbackBytes = base64ToUint8Array(DEFAULT_EMBEDDED_VAULT_B64);
    const parsed = parseVaultBytes(fallbackBytes);
    if (parsed) {
      cachedVaultBytes = parsed.rawBytes;
      return parsed;
    }
  } catch (_) {}

  return null;
}

let feedbackPopupTimer = null;
let feedbackPopupOnClose = null;

function closeFeedbackPopup() {
  if (feedbackPopupTimer) {
    clearTimeout(feedbackPopupTimer);
    feedbackPopupTimer = null;
  }
  const modal = document.getElementById("feedbackModal");
  if (modal) modal.classList.add("hidden");
  const cb = feedbackPopupOnClose;
  feedbackPopupOnClose = null;
  if (typeof cb === "function") cb();
}

function showFeedbackPopup(type, title, message, options = {}) {
  const modal = document.getElementById("feedbackModal");
  const card = document.getElementById("feedbackModalCard");
  const icon = document.getElementById("feedbackModalIcon");
  const titleEl = document.getElementById("feedbackModalTitle");
  const msgEl = document.getElementById("feedbackModalMessage");
  const btn = document.getElementById("feedbackModalCloseBtn");

  if (!modal) {
    if (typeof options.onClose === "function") options.onClose();
    return;
  }

  if (feedbackPopupTimer) {
    clearTimeout(feedbackPopupTimer);
    feedbackPopupTimer = null;
  }
  feedbackPopupOnClose = options.onClose || null;

  if (type === "error") {
    if (card) card.className = "bg-white rounded-3xl shadow-2xl max-w-sm w-full p-6 text-center space-y-4 border border-red-200 transition-all";
    if (icon) {
      icon.className = "w-16 h-16 mx-auto rounded-2xl bg-red-100 text-red-600 flex items-center justify-center text-3xl shadow";
      icon.textContent = "❌";
    }
    if (titleEl) {
      titleEl.className = "text-xl font-bold text-red-800";
      titleEl.textContent = title || uiStr("त्रुटी!", "Error!", "त्रुटि!");
    }
    if (btn) {
      btn.className = "w-full py-2.5 bg-red-600 hover:bg-red-700 text-white text-sm font-bold rounded-xl transition shadow-sm";
      btn.textContent = options.buttonText || uiStr("पुन्हा प्रयत्न करा", "Try Again", "पुनः प्रयास करें");
    }
  } else {
    if (card) card.className = "bg-white rounded-3xl shadow-2xl max-w-sm w-full p-6 text-center space-y-4 border border-emerald-200 transition-all";
    if (icon) {
      icon.className = "w-16 h-16 mx-auto rounded-2xl bg-emerald-100 text-emerald-600 flex items-center justify-center text-3xl shadow";
      icon.textContent = "✅";
    }
    if (titleEl) {
      titleEl.className = "text-xl font-bold text-emerald-800";
      titleEl.textContent = title || uiStr("यशस्वी!", "Success!", "सफल!");
    }
    if (btn) {
      btn.className = "w-full py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-bold rounded-xl transition shadow-sm";
      btn.textContent = options.buttonText || uiStr("ठीक आहे", "OK", "ठीक है");
    }
  }

  if (msgEl) msgEl.textContent = message || "";
  if (btn) btn.onclick = closeFeedbackPopup;

  modal.classList.remove("hidden");

  if (options.autoCloseMs && options.autoCloseMs > 0) {
    feedbackPopupTimer = setTimeout(() => {
      closeFeedbackPopup();
    }, options.autoCloseMs);
  }
}

// १३. पिन द्वारे अनलॉक करणे (Key-Independent PIN Login + Rate-Limit)
let pinFailedAttempts = 0;
let pinLockoutUntilMs = 0;
let pinLockoutInterval = null;

function updatePinRateLimitBanner() {
  const rlEl = document.getElementById("pinRateLimitMsg");
  const btn = document.getElementById("btnUnlockWithPin");
  const remSec = Math.ceil((pinLockoutUntilMs - Date.now()) / 1000);
  if (remSec > 0) {
    if (rlEl) {
      rlEl.textContent = uiStr(
        `⏳ सलग चुकीच्या प्रयत्नांमुळे ${toMarathiDigits(remSec)} सेकंद थांबा...`,
        `⏳ Too many wrong PIN attempts. Wait ${remSec}s...`,
        `⏳ लगातार गलत प्रयासों के कारण ${toMarathiDigits(remSec)} सेकंड प्रतीक्षा करें...`
      );
      rlEl.classList.remove("hidden");
    }
    if (btn) { btn.disabled = true; btn.classList.add("opacity-50", "cursor-not-allowed"); }
  } else {
    if (rlEl) rlEl.classList.add("hidden");
    if (btn) { btn.disabled = false; btn.classList.remove("opacity-50", "cursor-not-allowed"); }
    if (pinLockoutInterval) { clearInterval(pinLockoutInterval); pinLockoutInterval = null; }
  }
}

async function handleUnlockWithPin() {
  if (Date.now() < pinLockoutUntilMs) {
    updatePinRateLimitBanner();
    return;
  }

  const rawPin = document.getElementById("inputPinCode")?.value || "";
  const pinInput = normalizePinInput(rawPin);
  const errorMsg = document.getElementById("pinErrorMsg");
  if (errorMsg) errorMsg.classList.add("hidden");

  if (!/^\d{4}$/.test(pinInput)) {
    if (errorMsg) {
      errorMsg.textContent = uiStr("❌ कृपया फक्त ४-अंकी नंबर पिन टाका!", "❌ Please enter a 4-digit numeric PIN!", "❌ कृपया केवल ४-अंकों का नंबर पिन दर्ज करें!");
      errorMsg.classList.remove("hidden");
    }
    showFeedbackPopup("error", uiStr("४-अंकी पिन आवश्यक", "4-Digit PIN Required", "४-अंकों का पिन आवश्यक"), uiStr("कृपया फक्त ४ आकडी नंबर पिन टाका.", "Please enter a valid 4-digit PIN.", "कृपया केवल ४-अंकों का नंबर पिन दर्ज करें।"), {
      buttonText: uiStr("पुन्हा प्रयत्न करा", "Try Again", "पुनः प्रयास करें"),
      onClose: () => {
        const pinInp = document.getElementById("inputPinCode");
        if (pinInp) pinInp.focus();
      }
    });
    return;
  }

  let vault = null;
  let decryptedToken = "";
  let pinVerified = false;

  try {
    vault = await loadVaultData(true);
    if (vault && vault.tokenVaultBytes) {
      try {
        decryptedToken = (await decryptTokenWithPin(vault.tokenVaultBytes, pinInput)).trim();
        pinVerified = true;
      } catch (_) {
        if (rawPin && rawPin !== pinInput) {
          try {
            decryptedToken = (await decryptTokenWithPin(vault.tokenVaultBytes, rawPin.trim())).trim();
            pinVerified = true;
          } catch (_) {}
        }
      }
    }
  } catch (e) {
    console.warn("Vault load/decrypt error:", e);
  }

  if (!pinVerified) {
    try {
      const enteredHash = await hashPinWithSalt(pinInput);
      if (vault && vault.v === 2 && vault.pinHash) {
        pinVerified = (enteredHash === vault.pinHash);
      } else {
        pinVerified = (enteredHash === DEFAULT_PIN_HASH);
      }
    } catch (e) {
      console.warn("PIN hash verification error:", e);
    }
  }

  if (!pinVerified) {
    pinFailedAttempts++;
    if (pinFailedAttempts >= 5) {
      pinLockoutUntilMs = Date.now() + 30000;
      pinFailedAttempts = 0;
      updatePinRateLimitBanner();
      if (!pinLockoutInterval) pinLockoutInterval = setInterval(updatePinRateLimitBanner, 1000);
    }
    if (errorMsg) {
      errorMsg.textContent = uiStr("❌ चुकीचा पिन! कृपया पुन्हा प्रयत्न करा.", "❌ Incorrect PIN! Please try again.", "❌ गलत पिन! कृपया पुनः प्रयास करें।");
      errorMsg.classList.remove("hidden");
    }
    const pinInp = document.getElementById("inputPinCode");
    if (pinInp) {
      pinInp.value = "";
    }
    showFeedbackPopup("error", uiStr("चुकीचा पिन!", "Incorrect PIN!", "गलत पिन!"), uiStr("तुम्ही टाकलेला ४-अंकी पिन चुकीचा आहे. कृपया पुन्हा प्रयत्न करा.", "The 4-digit PIN you entered is incorrect. Please try again.", "आपके द्वारा दर्ज ४-अंकों का पिन गलत है। कृपया पुनः प्रयास करें।"), {
      buttonText: uiStr("पुन्हा प्रयत्न करा", "Try Again", "पुनः प्रयास करें"),
      onClose: () => {
        if (pinInp) pinInp.focus();
      }
    });
    return;
  }

  pinFailedAttempts = 0;
  pinLockoutUntilMs = 0;
  updatePinRateLimitBanner();
  if (typeof resetInactivityAutoLockTimer === "function") resetInactivityAutoLockTimer();

  sessionStorage.setItem("ved_admin_unlocked", "true");
  sessionStorage.setItem("ved_session_pin", pinInput);
  sessionStorage.setItem("ved_github_token", decryptedToken || "");
  localStorage.removeItem("ved_github_token");

  const hasFormatToken = isValidGitHubTokenFormat(decryptedToken);
  githubTokenExpiredState = false;
  updateGitHubConnectionStatus();
  updatePublishButtonState();

  const popupMsg = hasFormatToken
    ? uiStr("ॲडमिन प्रवेश मिळाला आहे. ताजा डेटा लोड होत आहे...", "Admin access granted. Loading fresh data...", "एडमिन प्रवेश मिल गया है। ताज़ा डेटा लोड हो रहा है...")
    : uiStr("पिन अनलॉक झाला आहे! आता ⚙️ Settings मध्ये नवीन GitHub Key टाकून सेव्ह करा.", "PIN unlocked! Please enter & save your new GitHub Key in ⚙️ Settings.", "पिन अनलॉक हो गया! अब ⚙️ Settings में नई GitHub Key दर्ज कर सेव करें।");

  showFeedbackPopup("success", uiStr("अनलॉक यशस्वी!", "Unlocked!", "अनलॉक सफल!"), popupMsg, {
    buttonText: uiStr("सुरू करा", "Continue", "जारी रखें"),
    autoCloseMs: 1100,
    onClose: async () => {
      const pinModal = document.getElementById("pinLockModal");
      if (pinModal) {
        pinModal.style.display = "";
        pinModal.classList.add("hidden");
      }

      if (!hasFormatToken) {
        updateGitHubConnectionStatus();
        openSettingsForKeyUpdate(uiStr("पिन अनलॉक झाला! कृपया तुमची नवीन GitHub Key पेस्ट करून सेव्ह करा.", "PIN unlocked! Please paste and save your new GitHub Key.", "पिन अनलॉक हो गया! कृपया अपनी नई GitHub Key पेस्ट कर सेव करें।"));
        showAlert(uiStr("⚠️ पिन अनलॉक झाला! कृपया Settings मध्ये नवीन GitHub Key टाका.", "⚠️ PIN unlocked! Please add a new GitHub Key in Settings.", "⚠️ पिन अनलॉक हो गया! कृपया Settings में नई GitHub Key दर्ज करें।"), "red");
        return;
      }

      const liveCheck = await verifyGitHubTokenLive(decryptedToken);
      if (liveCheck.expired) {
        githubTokenExpiredState = true;
        updateGitHubConnectionStatus();
        openSettingsForKeyUpdate(uiStr("पिन अनलॉक झाला, पण तुमची GitHub Key एक्सपायर झाली आहे (401)! कृपया नवीन Key पेस्ट करून सेव्ह करा.", "PIN unlocked, but your GitHub Key has expired (401)! Please paste and save a new Key.", "पिन अनलॉक हो गया, लेकिन आपकी GitHub Key समाप्त हो गई है (401)! कृपया नई Key पेस्ट कर सेव करें।"));
        showAlert(uiStr("⚠️ GitHub Key एक्सपायर झाली आहे! कृपया नवीन Key टाका.", "⚠️ GitHub Key expired! Please enter a new Key.", "⚠️ GitHub Key समाप्त हो गई है! कृपया नई Key दर्ज करें।"), "red");
        return;
      }

      githubTokenExpiredState = false;
      updateGitHubConnectionStatus();
      updatePublishButtonState();
      ensureJsdelivrWebhook().catch(() => {});
      loadLiveDataFromGitHub().catch(err => {
        console.warn("GitHub load warning on unlock:", err);
      });
      showAlert(uiStr("✓ ॲडमिन प्रवेश यशस्वी!", "✓ Admin access granted!", "✓ एडमिन प्रवेश सफल!"), "green");
    }
  });
}

// १३. jsDelivr Webhook स्वयंचलित कॉन्फिगरेशन (Instant CDN sync on every push)
async function ensureJsdelivrWebhook() {
  const { token } = getGitHubCredentials();
  if (!isValidGitHubTokenFormat(token)) return;

  try {
    const res = await fetch(`https://api.github.com/repos/${LIVE_DATA_REPO}/hooks`, {
      headers: {
        "Authorization": `Bearer ${token.trim()}`,
        "Accept": "application/vnd.github.v3+json"
      }
    });
    if (!res.ok) return;
    const hooks = await res.json();
    const hasJsdelivr = Array.isArray(hooks) && hooks.some(h => h.config && h.config.url && h.config.url.includes("purge.jsdelivr.net"));
    if (!hasJsdelivr) {
      await fetch(`https://api.github.com/repos/${LIVE_DATA_REPO}/hooks`, {
        method: "POST",
        headers: {
          "Authorization": `Bearer ${token.trim()}`,
          "Accept": "application/vnd.github.v3+json",
          "Content-Type": "application/json"
        },
        body: JSON.stringify({
          name: "web",
          active: true,
          events: ["push"],
          config: {
            url: "https://purge.jsdelivr.net/",
            content_type: "json",
            insecure_ssl: "0"
          }
        })
      });
      console.log("✓ jsDelivr webhook created on GitHub!");
    }
  } catch (e) {
    console.warn("Webhook check failed:", e);
  }
}

// १४. कॅलेंडर रेंडरिंग व मोडल
function generateSampleDaysForMonth(year, month) {
  const daysInMonth = new Date(year, month, 0).getDate();
  const days = [];
  const dayNames = ["रविवार", "सोमवार", "मंगळवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार"];

  for (let d = 1; d <= daysInMonth; d++) {
    const dt = new Date(year, month - 1, d);
    const dayOfWeekIdx = dt.getDay() === 0 ? 1 : dt.getDay() + 1;
    const dateStr = `${year}-${String(month).padStart(2, '0')}-${String(d).padStart(2, '0')}`;
    let isSunday = (dayOfWeekIdx === 1);

    let f1 = "", f2 = "", isHol = isSunday, isShubh = false, isEkad = false, isSank = false, isPour = false, isAmav = false;

    if (year === 2026 && month === 11) {
      if (d === 5) { f1 = "वसुबारस"; f2 = "रमा एकादशी"; isEkad = true; isShubh = true; }
      else if (d === 6) { f1 = "धनत्रयोदशी"; isShubh = true; isEkad = true; }
      else if (d === 7) { f1 = "नरक चतुर्दशी"; isShubh = true; }
      else if (d === 8) { f1 = "लक्ष्मीपूजन (दिवाळी)"; isHol = true; isAmav = true; isShubh = true; }
      else if (d === 9) { f1 = "बलिप्रतिपदा (पाडवा)"; isHol = true; isShubh = true; }
      else if (d === 10) { f1 = "भाऊबीज"; isHol = true; isShubh = true; }
      else if (d === 14) { f1 = "विनायक चतुर्थी"; isAmav = true; }
      else if (d === 20) { f1 = "प्रबोधिनी एकादशी"; isEkad = true; isShubh = true; }
      else if (d === 21) { f1 = "तुळशी विवाह प्रारंभ"; isShubh = true; }
      else if (d === 24) { f1 = "त्रिपुरारी पौर्णिमा"; isPour = true; }
      else if (d === 27) { f1 = "संकष्ट चतुर्थी"; isSank = true; }
    } else {
      if (d === 15) { f1 = "संकष्ट चतुर्थी"; isSank = true; }
      if (d === 11 || d === 26) { f1 = "एकादशी"; isEkad = true; isShubh = true; }
    }

    days.push({
      date: dateStr,
      day: d,
      month: month,
      year: year,
      dayOfWeek: dayNames[dt.getDay()],
      dayOfWeekIndex: dayOfWeekIdx,
      isHoliday: isHol,
      isShubhDiwas: isShubh,
      marathiMonth: (month === 11) ? (d <= 8 ? "आश्विन" : "कार्तिक") : "कार्तिक",
      tithi: `शु. ${toMarathiDigits(d)}`,
      nakshatra: "अश्विनी",
      yoga: "विष्कंभ",
      karana: "बव",
      rashi: "तूळ",
      "festival 1": f1,
      "festival 2": f2,
      "festival 3": "",
      "festival 4": "",
      "festival 5": "",
      "festival 6": "",
      "festival 7": "",
      "festival 8": "",
      sunrise: "०६:४५",
      sunset: "१८:३०",
      moonrise: (isSank) ? "०८.५१" : "",
      isSankashti: isSank,
      isEkadashi: isEkad,
      isPurnima: isPour,
      isPournima: isPour,
      isAmavasya: isAmav
    });
  }
  return days;
}

function generateBlankDaysForYear(year, lang = activeLang) {
  const allDays = [];
  const meta = getLangMeta(lang);
  const dayNames = meta.weekdays;
  for (let month = 1; month <= 12; month++) {
    const daysInMonth = new Date(year, month, 0).getDate();
    for (let d = 1; d <= daysInMonth; d++) {
      const dt = new Date(year, month - 1, d);
      const dayOfWeekIdx = dt.getDay() === 0 ? 1 : dt.getDay() + 1;
      const dateStr = `${year}-${String(month).padStart(2, '0')}-${String(d).padStart(2, '0')}`;
      const isSunday = (dayOfWeekIdx === 1);
      allDays.push({
        date: dateStr,
        day: d,
        month: month,
        year: Number(year),
        dayOfWeek: dayNames[dt.getDay()],
        dayOfWeekIndex: dayOfWeekIdx,
        isHoliday: isSunday,
        isShubhDiwas: false,
        marathiMonth: "",
        tithi: "",
        nakshatra: "",
        yoga: "",
        karana: "",
        rashi: "",
        "festival 1": "",
        "festival 2": "",
        "festival 3": "",
        "festival 4": "",
        "festival 5": "",
        "festival 6": "",
        "festival 7": "",
        "festival 8": "",
        sunrise: meta.defaultSunrise,
        sunset: meta.defaultSunset,
        moonrise: "",
        isSankashti: false,
        isEkadashi: false,
        isPournima: false,
        isAmavasya: false,
        isShravan: false
      });
    }
  }
  return allDays;
}

function generateBlankPanchangTableForYear(year, lang = activeLang) {
  const meta = getLangMeta(lang);
  const shortDayNames = meta.shortWeekdays;
  const months = {};
  for (let m = 1; m <= 12; m++) {
    const daysInMonth = new Date(year, m, 0).getDate();
    const days = [];
    for (let d = 1; d <= daysInMonth; d++) {
      const dt = new Date(year, m - 1, d);
      const dateStr = `${year}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`;
      days.push({
        date: dateStr,
        day: d,
        dayMarathi: toMarathiDigits(String(d).padStart(2, '0'), lang),
        dayOfWeek: shortDayNames[dt.getDay()],
        tithi: "",
        tithiTime: "",
        nakshatra: "",
        nakshatraTime: "",
        yoga: "",
        yogaTime: "",
        karana: "",
        karanaTime: "",
        rashi: "",
        sunrise: meta.defaultSunrise.replace(":", "."),
        sunset: meta.defaultSunset.replace(":", "."),
        saurDate: "",
        moonrise: "",
        moonset: "",
        festivals: [],
        isSunday: dt.getDay() === 0,
        isShubh: false,
        isAmavasya: false,
        isPurnima: false,
        isEkadashi: false,
        isSankashti: false
      });
    }
    const shakaBase = m <= 3 ? (year - 79) : (year - 78);
    months[String(m)] = {
      month: m,
      monthName: `${meta.months[m - 1]} ${toMarathiDigits(year, lang)}`,
      shakaInfo: lang === "en" ? `Shalivahan Shaka ${shakaBase}` : (lang === "hi" ? `श्री शालिवाहन शक ${toMarathiDigits(shakaBase, lang)}` : `श्री शालिवाहन शके ${toMarathiDigits(shakaBase, lang)}`),
      notes: [],
      grahasthiti: [],
      grahaBadal: [],
      days
    };
  }
  return {
    year: Number(year),
    mumbaiTimeNotice: meta.mumbaiNotice,
    months
  };
}

function generateSampleDaysForYear(year) {
  const allDays = [];
  for (let m = 1; m <= 12; m++) {
    allDays.push(...generateSampleDaysForMonth(year, m));
  }
  return allDays;
}

function renderCalendarGrid() {
  const container = document.getElementById("calendarDaysGrid");
  if (!container) return;
  container.innerHTML = "";

  const months = getActiveMonths();
  const monthHeading = document.getElementById("currentMonthHeading");
  if (monthHeading) {
    const shakaNum = currentMonth <= 3 ? (currentYear - 79) : (currentYear - 78);
    const shakaYear = toMarathiDigits(shakaNum);
    const shakaLabel = uiStr(`शके ${shakaYear}`, `Shaka ${shakaYear}`, `शक ${shakaYear}`);
    monthHeading.innerHTML = `${months[currentMonth - 1]} ${toMarathiDigits(currentYear)} <span class="text-sm font-normal text-slate-500">${shakaLabel}</span>`;
  }

  const monthDays = activeCalendarData.filter(d => d.month === currentMonth && d.year === currentYear);
  if (monthDays.length === 0) {
    container.innerHTML = `<div class="col-span-7 p-12 text-center text-slate-400">${uiStr("डेटा उपलब्ध नाही.", "No data available.", "डेटा उपलब्ध नहीं है।")}</div>`;
    return;
  }

  const firstDayDt = new Date(currentYear, currentMonth - 1, 1);
  const startDayOfWeek = firstDayDt.getDay();

  for (let i = 0; i < startDayOfWeek; i++) {
    const emptyCell = document.createElement("div");
    emptyCell.className = "bg-slate-50 min-h-[95px] sm:min-h-[105px] border-b border-r border-slate-100";
    container.appendChild(emptyCell);
  }

  const todayNow = new Date();
  const todayD = todayNow.getDate();
  const todayM = todayNow.getMonth() + 1;
  const todayY = todayNow.getFullYear();

  monthDays.forEach(day => {
    const cell = document.createElement("div");
    const isSun = day.dayOfWeekIndex === 1;
    const isRedNumber = isSun || day.isHoliday;
    const isToday = (day.day === todayD) && (day.month === todayM) && (day.year === todayY);

    let bgClass = "bg-white hover:bg-amber-50/60";
    if (isToday) bgClass = "bg-amber-100/90 hover:bg-amber-200/90 ring-2 ring-amber-500 ring-offset-1 z-10 font-bold shadow-md";
    else if (day.isAmavasya) bgClass = "bg-slate-50/80 hover:bg-slate-100";
    else if (day.isPournima || day.isPurnima) bgClass = "bg-amber-50/40 hover:bg-amber-100/50";
    else if (day.isEkadashi) bgClass = "bg-orange-50/40 hover:bg-orange-100/50";
    else if (day.isSankashti) bgClass = "bg-rose-50/30 hover:bg-rose-100/40";
    else if (day.isShravan) bgClass = "bg-emerald-100/60 hover:bg-emerald-200/60 border-emerald-300";

    cell.className = `${bgClass} min-h-[95px] sm:min-h-[105px] p-1.5 sm:p-2 flex flex-col justify-between cursor-pointer border-b border-r border-slate-200 transition relative group`;
    cell.onclick = () => openEditModal(day);

    const topRow = document.createElement("div");
    topRow.className = "flex items-center justify-between gap-1 leading-none";

    const leftBadge = document.createElement("div");
    if (isToday) {
      leftBadge.className = "text-[9px] sm:text-[10px] font-extrabold text-amber-950 bg-amber-300 border border-amber-500 px-1.5 py-0.5 rounded-full shadow-sm animate-pulse";
      leftBadge.textContent = uiStr("★ आज", "★ TODAY", "★ आज");
    } else if (day.isShubhDiwas) {
      leftBadge.className = "text-[9px] sm:text-[10px] font-bold text-red-600 bg-red-50 border border-red-200 px-1 py-0.5 rounded";
      leftBadge.textContent = uiStr("शुभ", "Shubh", "शुभ");
    }
    topRow.appendChild(leftBadge);

    const iconsRow = document.createElement("div");
    iconsRow.className = "flex items-center gap-0.5 sm:gap-1 text-xs";
    if (day.isEkadashi) iconsRow.innerHTML += `<span>🚩</span>`;
    if (day.isSankashti) iconsRow.innerHTML += `<span>🕉️</span>`;
    if (day.isPournima || day.isPurnima) iconsRow.innerHTML += `<span>🌕</span>`;
    if (day.isAmavasya) iconsRow.innerHTML += `<span>🌑</span>`;
    if (day.isShravan && day.dayOfWeekIndex === 2) iconsRow.innerHTML += `<span title="${uiStr("श्रावणी सोमवार", "Shravan Somwar", "श्रावण सोमवार")}" class="text-[9px] bg-amber-200 text-amber-900 font-bold px-1 rounded">${uiStr("सोमवार", "Mon", "सोमवार")}</span>`;
    topRow.appendChild(iconsRow);

    cell.appendChild(topRow);

    const festCol = document.createElement("div");
    festCol.className = "my-0.5 sm:my-1 space-y-0.5";

    const f1 = (day["festival 1"] || "").trim();
    const f2 = (day["festival 2"] || "").trim();

    if (f1) {
      const f1El = document.createElement("div");
      f1El.className = `text-[10px] sm:text-[11px] leading-tight font-bold ${day.isHoliday ? 'text-red-700' : 'text-slate-800'} line-clamp-2`;
      f1El.textContent = f1;
      festCol.appendChild(f1El);
    }
    if (f2) {
      const f2El = document.createElement("div");
      f2El.className = "text-[9px] sm:text-[10px] leading-tight font-semibold text-slate-700 line-clamp-1";
      f2El.textContent = f2;
      festCol.appendChild(f2El);
    }
    cell.appendChild(festCol);

    const bottomRow = document.createElement("div");
    bottomRow.className = "flex items-baseline justify-between mt-auto";

    const tithiEl = document.createElement("span");
    tithiEl.className = "text-[9px] sm:text-[10px] text-slate-500 font-medium truncate max-w-[65%]";
    tithiEl.textContent = day.tithi || "";
    bottomRow.appendChild(tithiEl);

    const dateNum = document.createElement("span");
    dateNum.className = `text-xl sm:text-2xl font-black ${isToday ? 'text-[#800000] scale-110 drop-shadow-sm' : (isRedNumber ? 'text-red-600' : 'text-slate-900')}`;
    dateNum.textContent = toMarathiDigits(day.day);
    bottomRow.appendChild(dateNum);

    cell.appendChild(bottomRow);
    container.appendChild(cell);
  });
}

function openEditModal(day) {
  selectedDayData = day;

  document.getElementById("modalDayNumber").textContent = toMarathiDigits(day.day);
  document.getElementById("modalDateTitle").textContent = `${toMarathiDigits(day.day)} ${getActiveMonths()[day.month - 1]} ${toMarathiDigits(day.year)} - ${day.dayOfWeek}`;

  document.getElementById("inputFestival1").value = day["festival 1"] || "";
  document.getElementById("inputFestival2").value = day["festival 2"] || "";
  document.getElementById("inputFestival3").value = day["festival 3"] || "";
  document.getElementById("inputFestival4").value = day["festival 4"] || "";
  document.getElementById("inputFestival5").value = day["festival 5"] || "";
  document.getElementById("inputFestival6").value = day["festival 6"] || "";
  if (document.getElementById("inputFestival7")) document.getElementById("inputFestival7").value = day["festival 7"] || "";
  if (document.getElementById("inputFestival8")) document.getElementById("inputFestival8").value = day["festival 8"] || "";

  document.getElementById("checkIsHoliday").checked = !!day.isHoliday;
  document.getElementById("checkIsShubhDiwas").checked = !!day.isShubhDiwas;
  document.getElementById("checkIsEkadashi").checked = !!day.isEkadashi;
  document.getElementById("checkIsSankashti").checked = !!day.isSankashti;
  document.getElementById("checkIsPournima").checked = !!(day.isPournima || day.isPurnima);
  document.getElementById("checkIsAmavasya").checked = !!day.isAmavasya;
  if (document.getElementById("checkIsShravan")) document.getElementById("checkIsShravan").checked = !!day.isShravan;

  document.getElementById("inputMarathiMonth").value = day.marathiMonth || "";
  document.getElementById("inputTithi").value = day.tithi || "";
  document.getElementById("inputNakshatra").value = day.nakshatra || "";
  document.getElementById("inputYoga").value = day.yoga || "";
  document.getElementById("inputKarana").value = day.karana || "";
  document.getElementById("inputRashi").value = day.rashi || "";
  document.getElementById("inputSunrise").value = day.sunrise || getLangMeta().defaultSunrise;
  document.getElementById("inputSunset").value = day.sunset || getLangMeta().defaultSunset;
  document.getElementById("inputMoonrise").value = day.moonrise || "";

  renderStatusFestivalCheckboxes(day.shareableFestivals);

  for (let i = 1; i <= 8; i++) {
    const el = document.getElementById(`inputFestival${i}`);
    if (el) {
      el.oninput = () => renderStatusFestivalCheckboxes();
    }
  }

  document.getElementById("editModal").classList.remove("hidden");
}

function renderStatusFestivalCheckboxes(existingShareFestivals = null) {
  const container = document.getElementById("statusFestivalsContainer");
  if (!container) return;

  const currentFestivals = [];
  for (let i = 1; i <= 8; i++) {
    const el = document.getElementById(`inputFestival${i}`);
    const val = el ? el.value.trim() : "";
    if (val && !currentFestivals.includes(val)) {
      currentFestivals.push(val);
    }
  }

  if (currentFestivals.length === 0) {
    container.innerHTML = `
      <div class="py-2 text-xs text-slate-400 italic">
        ${uiStr("या दिवसासाठी अजून कोणतेही सण भरलेले नाहीत. वरील सण बॉक्समध्ये सण टाईप करा.", "No festivals added for this day yet. Type festivals in the boxes above.", "इस दिन के लिए अभी कोई त्योहार नहीं भरा गया है। ऊपर त्योहार बॉक्स में टाइप करें।")}
      </div>
    `;
    return;
  }

  const prevCheckedMap = {};
  container.querySelectorAll("input.status-fest-checkbox").forEach(cb => {
    prevCheckedMap[cb.value] = cb.checked;
  });

  container.innerHTML = "";

  currentFestivals.forEach(fest => {
    let isChecked = true;
    if (Array.isArray(existingShareFestivals)) {
      isChecked = existingShareFestivals.includes(fest);
    } else if (prevCheckedMap[fest] !== undefined) {
      isChecked = prevCheckedMap[fest];
    } else if (selectedDayData && Array.isArray(selectedDayData.shareableFestivals)) {
      isChecked = selectedDayData.shareableFestivals.includes(fest);
    }

    const wrapper = document.createElement("div");
    wrapper.className = `flex items-center justify-between gap-2 p-2.5 rounded-xl border transition select-none ${
      isChecked
        ? "bg-amber-50/90 border-amber-300 shadow-xs"
        : "bg-slate-50 border-slate-200 opacity-70 hover:opacity-100"
    }`;

    const assignedTitles = resolveEventTitlesJS(fest);
    const titleBadgeText = isChecked
      ? uiStr(`🏷️ शीर्षके (${toMarathiDigits(assignedTitles.length)})`, `🏷️ Titles (${assignedTitles.length})`, `🏷️ शीर्षक (${toMarathiDigits(assignedTitles.length)})`)
      : uiStr("🏷️ शीर्षके निवडा", "🏷️ Pick Titles", "🏷️ शीर्षक चुनें");

    const dayDateStr = selectedDayData?.date || "";
    const matchedPhoto = dayDateStr ? findMatchingPhotoItemJS(dayDateStr, fest) : null;
    const hasExactPhoto = !!(matchedPhoto && matchedPhoto.date === dayDateStr);
    const photoThumbHtml = hasExactPhoto
      ? `<img src="${getStatusPhotoPreviewUrl(matchedPhoto)}" alt="" class="w-6 h-6 rounded-full object-cover border border-amber-400 shrink-0">`
      : "";
    const photoBtnText = hasExactPhoto
      ? uiStr("✏️ फोटो बदला", "✏️ Change Photo", "✏️ फ़ोटो बदलें")
      : uiStr("📸 फोटो अपलोड", "📸 Upload Photo", "📸 फ़ोटो अपलोड");

    wrapper.innerHTML = `
      <label class="flex items-center gap-2.5 flex-1 min-w-0 cursor-pointer">
        <input type="checkbox" value="${fest.replace(/"/g, "&quot;")}" class="status-fest-checkbox w-4 h-4 text-orange-600 rounded focus:ring-orange-500 cursor-pointer shrink-0" ${isChecked ? "checked" : ""}>
        <span class="text-xs font-bold text-slate-800 truncate">${fest}</span>
      </label>
      <div class="flex items-center gap-1.5 shrink-0 flex-wrap justify-end">
        ${photoThumbHtml}
        <button type="button" class="btn-upload-event-photo text-[10.5px] font-extrabold px-2.5 py-1 rounded-lg border transition cursor-pointer ${
          hasExactPhoto
            ? "bg-amber-100 hover:bg-amber-200 text-amber-950 border-amber-300 shadow-xs"
            : "bg-pink-600 hover:bg-pink-700 text-white border-pink-600 shadow-xs"
        }">${photoBtnText}</button>
        <button type="button" class="btn-pick-event-titles text-[10.5px] font-extrabold px-2.5 py-1 rounded-lg border transition cursor-pointer ${
          isChecked
            ? "bg-indigo-600 hover:bg-indigo-700 text-white border-indigo-600 shadow-xs"
            : "bg-white hover:bg-indigo-50 text-indigo-700 border-indigo-200"
        }">${titleBadgeText}</button>
        <span class="text-[10px] font-bold px-2 py-0.5 rounded-md ${
          isChecked ? "bg-orange-100 text-orange-800" : "bg-slate-200 text-slate-600"
        }">
          ${isChecked ? uiStr("✓ दिसेल", "✓ Visible", "✓ दिखेगा") : uiStr("✗ लपवले", "✗ Hidden", "✗ छिपा")}
        </span>
      </div>
    `;

    const cb = wrapper.querySelector("input[type='checkbox']");
    cb.onchange = () => {
      const nowChecked = cb.checked;
      renderStatusFestivalCheckboxes();
      if (nowChecked) {
        openEventTitlesPickerModal(fest);
      }
    };
    const photoBtn = wrapper.querySelector(".btn-upload-event-photo");
    if (photoBtn) {
      photoBtn.onclick = e => {
        e.preventDefault();
        e.stopPropagation();
        if (!dayDateStr) {
          showAlert(uiStr("कृपया आधी वैध तारीख निवडा.", "Please select a valid date first.", "कृपया पहले मान्य तिथि चुनें।"), "amber");
          return;
        }
        openStatusPhotoModalForDayEvent(dayDateStr, fest);
      };
    }
    const pickBtn = wrapper.querySelector(".btn-pick-event-titles");
    if (pickBtn) {
      pickBtn.onclick = e => {
        e.preventDefault();
        e.stopPropagation();
        openEventTitlesPickerModal(fest);
      };
    }

    container.appendChild(wrapper);
  });
}

function closeEditModal() {
  const modal = document.getElementById("editModal");
  if (modal) modal.classList.add("hidden");
  selectedDayData = null;
}

function saveModalChanges() {
  if (!selectedDayData) return;

  selectedDayData["festival 1"] = document.getElementById("inputFestival1").value.trim();
  selectedDayData["festival 2"] = document.getElementById("inputFestival2").value.trim();
  selectedDayData["festival 3"] = document.getElementById("inputFestival3").value.trim();
  selectedDayData["festival 4"] = document.getElementById("inputFestival4").value.trim();
  selectedDayData["festival 5"] = document.getElementById("inputFestival5").value.trim();
  selectedDayData["festival 6"] = document.getElementById("inputFestival6").value.trim();
  if (document.getElementById("inputFestival7")) selectedDayData["festival 7"] = document.getElementById("inputFestival7").value.trim();
  if (document.getElementById("inputFestival8")) selectedDayData["festival 8"] = document.getElementById("inputFestival8").value.trim();

  // स्टेटसमध्ये दाखवायचे सण गोळा करा
  const statusCheckboxes = document.querySelectorAll("#statusFestivalsContainer .status-fest-checkbox");
  const selectedShareFestivals = [];
  statusCheckboxes.forEach(cb => {
    if (cb.checked && cb.value) {
      selectedShareFestivals.push(cb.value);
    }
  });
  selectedDayData.shareableFestivals = selectedShareFestivals;

  selectedDayData.isHoliday = document.getElementById("checkIsHoliday").checked;
  selectedDayData.isShubhDiwas = document.getElementById("checkIsShubhDiwas").checked;
  selectedDayData.isEkadashi = document.getElementById("checkIsEkadashi").checked;
  selectedDayData.isSankashti = document.getElementById("checkIsSankashti").checked;
  const isPurnimaVal = document.getElementById("checkIsPournima").checked;
  selectedDayData.isPournima = isPurnimaVal;
  selectedDayData.isPurnima = isPurnimaVal;
  selectedDayData.isAmavasya = document.getElementById("checkIsAmavasya").checked;
  if (document.getElementById("checkIsShravan")) selectedDayData.isShravan = document.getElementById("checkIsShravan").checked;

  selectedDayData.marathiMonth = document.getElementById("inputMarathiMonth").value.trim();
  selectedDayData.tithi = document.getElementById("inputTithi").value.trim();
  selectedDayData.nakshatra = document.getElementById("inputNakshatra").value.trim();
  selectedDayData.yoga = document.getElementById("inputYoga").value.trim();
  selectedDayData.karana = document.getElementById("inputKarana").value.trim();
  selectedDayData.rashi = document.getElementById("inputRashi").value.trim();
  selectedDayData.sunrise = document.getElementById("inputSunrise").value.trim();
  selectedDayData.sunset = document.getElementById("inputSunset").value.trim();
  selectedDayData.moonrise = document.getElementById("inputMoonrise").value.trim();

  renderCalendarGrid();
  calendarDataCache[currentYear] = activeCalendarData;
  calendarChangedYears[currentYear] = true;
  if (typeof populateSpPreviewSelectors === "function") populateSpPreviewSelectors();
  try {
    sessionStorage.setItem(ssKey(`cal_${currentYear}`), JSON.stringify(activeCalendarData));
    localStorage.setItem(lsKey(`draft_cal_${currentYear}`), JSON.stringify(activeCalendarData));
  } catch (_) {}
  setHasUnsavedChanges(true);
  showAlert(uiStr(
    `${toMarathiDigits(selectedDayData.day)} ${getActiveMonths()[selectedDayData.month - 1]} चे बदल जतन झाले आहेत! (पब्लिश करणे शिल्लक)`,
    `Changes saved for ${selectedDayData.day} ${getActiveMonths()[selectedDayData.month - 1]}! (Pending publish)`,
    `${toMarathiDigits(selectedDayData.day)} ${getActiveMonths()[selectedDayData.month - 1]} के बदलाव सेव हो गए! (पब्लिश शेष)`
  ), "green");
  closeEditModal();
}

// १५. स्थानिक .enc एक्सपोर्ट
async function exportEncryptedFile() {
  try {
    showAlert(uiStr("AES-256 GCM ने फाईल एन्क्रिप्ट करत आहे...", "Encrypting file with AES-256 GCM...", "AES-256 GCM से फ़ाइल एन्क्रिप्ट हो रही है..."), "blue");
    const jsonStr = JSON.stringify(activeCalendarData, null, 2);
    const encryptedBytes = await encryptPayload(jsonStr);

    const blob = new Blob([encryptedBytes], { type: "application/octet-stream" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `calendar_data_${currentYear}.enc`;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);

    showAlert(uiStr(`✓ calendar_data_${currentYear}.enc डाऊनलोड झाली!`, `✓ Downloaded calendar_data_${currentYear}.enc!`, `✓ calendar_data_${currentYear}.enc डाउनलोड हो गई!`), "green");
  } catch (err) {
    showAlert(uiStr("एन्क्रिप्शन त्रुटी: ", "Encryption error: ", "एन्क्रिप्शन त्रुटि: ") + err.message, "red");
  }
}

// १६. महिना टॅब्स व इव्हेंट्स
function setupMonthTabs() {
  const container = document.getElementById("monthTabsContainer");
  if (!container) return;
  container.innerHTML = "";

  getActiveMonths().forEach((name, idx) => {
    const monthNum = idx + 1;
    const btn = document.createElement("button");
    const isActive = monthNum === currentMonth;
    btn.className = `px-3 py-1.5 text-xs font-bold rounded-lg transition whitespace-nowrap ${
      isActive ? 'bg-[#800000] text-white shadow-sm' : 'text-slate-600 hover:text-slate-900 hover:bg-slate-100'
    }`;
    btn.textContent = name;
    btn.onclick = () => {
      currentMonth = monthNum;
      setupMonthTabs();
      renderCalendarGrid();
    };
    container.appendChild(btn);
  });
}

async function switchCalendarYear(year) {
  currentYear = Number(year);
  renderCalendarYearControls();
  if (!calendarDataCache[currentYear] || calendarDataCache[currentYear].length === 0) {
    await loadCalendarDataForYear(currentYear);
  }
  activeCalendarData = calendarDataCache[currentYear] || [];
  await loadRashiForYear(currentYear);
  renderRashiSection();
  setupMonthTabs();
  renderCalendarGrid();
}

function renderCalendarYearControls() {
  const container = document.getElementById("calendarYearButtonsContainer");
  if (!container) return;
  const activeYears = getActiveYearsList();
  if (!activeYears.includes(currentYear)) {
    currentYear = activeYears[0];
  }
  container.innerHTML = "";
  activeYears.forEach(yr => {
    const btn = document.createElement("button");
    const isActive = Number(yr) === Number(currentYear);
    btn.className = isActive
      ? "px-4 py-1.5 text-sm font-bold rounded-lg bg-[#800000] text-white shadow-sm transition cursor-pointer"
      : "px-4 py-1.5 text-sm font-bold rounded-lg text-slate-600 hover:text-slate-900 transition cursor-pointer";
    btn.textContent = toMarathiDigits(yr);
    btn.onclick = () => switchCalendarYear(yr);
    container.appendChild(btn);
  });
}

function updateYearButtonStyles() {
  renderCalendarYearControls();
}

function openAddYearModal() {
  const modal = document.getElementById("addYearModal");
  const inp = document.getElementById("inputNewYearNumber");
  if (!modal || !inp) return;
  const activeYears = getActiveYearsList();
  const nextSuggested = (activeYears.length > 0 ? Math.max(...activeYears) : 2027) + 1;
  inp.value = String(nextSuggested);
  modal.classList.remove("hidden");
  setTimeout(() => inp.focus(), 100);
}

function closeAddYearModal() {
  document.getElementById("addYearModal")?.classList.add("hidden");
}

function confirmAddNewYear() {
  const raw = document.getElementById("inputNewYearNumber")?.value.trim() || "";
  const yr = parseInt(normalizePinInput(raw), 10);
  if (Number.isNaN(yr) || yr < 2024 || yr > 2099) {
    showAlert(uiStr("कृपया २०२४ ते २०९९ मधील वैध ४-अंकी वर्ष टाका!", "Please enter a valid 4-digit year between 2024 and 2099!", "कृपया २०२४ से २०९९ के बीच मान्य ४-अंकों का वर्ष दर्ज करें!"), "red");
    return;
  }
  const activeYears = getActiveYearsList();
  if (activeYears.includes(yr)) {
    showAlert(uiStr(`वर्ष ${toMarathiDigits(yr)} आधीपासूनच यादीत उपलब्ध आहे!`, `Year ${yr} is already in the list!`, `वर्ष ${toMarathiDigits(yr)} पहले से सूची में मौजूद है!`), "red");
    return;
  }

  // १. सक्रिय भाषेच्या version.json ब्लॉकमध्ये नवीन वर्ष जोडणे
  const yrStr = String(yr);
  const langNode = getLangVersionNode(activeLang, true);
  const updatedActiveYears = Array.from(new Set([...activeYears, yr])).sort((a, b) => a - b);
  langNode.active_years = updatedActiveYears;
  if (!langNode.years) langNode.years = {};
  langNode.years[yrStr] = {
    version: 1,
    calendar_file: `calendar_data_${yrStr}.enc`,
    vivah_file: `vivah_muhurt_${yrStr}.enc`,
    chaturthi_file: `chaturthi_${yrStr}.enc`,
    ekadashi_file: `ekadashi_${yrStr}.enc`,
    govt_holidays_file: `govt_holidays_${yrStr}.enc`,
    rashi_file: `rashi_bhavishya_${yrStr}.enc`,
    panchang_table_file: `panchang_data_${yrStr}.enc`,
    rashi_version: 1
  };
  pendingDeletedYears = pendingDeletedYears.filter(y => y !== yr);

  // २. नवीन वर्षासाठी सक्रिय भाषेनुसार कोऱ्या व अचूक सर्व फाईल्स तयार करणे
  calendarDataCache[yr] = generateBlankDaysForYear(yr);
  calendarChangedYears[yr] = true;

  vivahMuhurtCache[yr] = createDefaultVivahObject(yr);
  vivahChangedYears[yr] = true;

  chaturthiCache[yr] = { year: yr, sankashtiTimings: [] };
  chaturthiChangedYears[yr] = true;

  ekadashiCache[yr] = { year: yr, ekadashiList: [] };
  ekadashiChangedYears[yr] = true;

  govtHolidaysCache[yr] = { year: yr, govtHolidays: [] };
  govtHolidaysChangedYears[yr] = true;

  panchangTableCache[yr] = generateBlankPanchangTableForYear(yr);
  panchangTableChangedYears[yr] = true;

  rashiCacheByYear[yr] = { daily: {}, monthly: {} };
  rashiChangedYears[yr] = true;

  try {
    localStorage.setItem("ved_draft_version_config", JSON.stringify(activeVersionConfig));
    localStorage.setItem(lsKey("pending_deleted_years"), JSON.stringify(pendingDeletedYears));
    localStorage.setItem(lsKey(`draft_cal_${yr}`), JSON.stringify(calendarDataCache[yr]));
    sessionStorage.setItem(ssKey(`cal_${yr}`), JSON.stringify(calendarDataCache[yr]));
    localStorage.setItem(lsKey(`draft_vivah_${yr}`), JSON.stringify(vivahMuhurtCache[yr]));
    localStorage.setItem(lsKey(`draft_chaturthi_${yr}`), JSON.stringify(chaturthiCache[yr]));
    localStorage.setItem(lsKey(`draft_ekadashi_${yr}`), JSON.stringify(ekadashiCache[yr]));
    localStorage.setItem(lsKey(`draft_govt_holidays_${yr}`), JSON.stringify(govtHolidaysCache[yr]));
    localStorage.setItem(lsKey(`draft_panchang_table_${yr}`), JSON.stringify(panchangTableCache[yr]));
    localStorage.setItem(lsKey(`draft_rashi_${yr}`), JSON.stringify(rashiCacheByYear[yr]));
    sessionStorage.setItem(ssKey(`rashi_${yr}`), JSON.stringify(rashiCacheByYear[yr]));
  } catch (_) {}

  currentYear = yr;
  currentMonth = 1;
  activeCalendarData = calendarDataCache[yr];
  activeRashiData = rashiCacheByYear[yr];
  extrasCurrentYear = yr;
  ptCurrentYear = yr;
  ptCurrentMonth = 1;

  setHasUnsavedChanges(true);
  updateVersionAndFlagsUI();
  renderCalendarYearControls();
  setupMonthTabs();
  renderCalendarGrid();
  renderRashiSection();
  renderExtrasSection();
  renderPanchangTableSection();
  closeAddYearModal();
  showAlert(uiStr(`✓ [${getLangMeta().label}] नवीन वर्ष ${toMarathiDigits(yr)} तयार झाले आहे!`, `✓ [${getLangMeta().label}] Created new year ${yr}!`, `✓ [${getLangMeta().label}] नया वर्ष ${toMarathiDigits(yr)} बन गया है!`), "green");
}

function openDeleteYearModal() {
  const modal = document.getElementById("deleteYearModal");
  const sel = document.getElementById("selDeleteYearTarget");
  if (!modal || !sel) return;
  const activeYears = getActiveYearsList();
  if (activeYears.length <= 1) {
    showAlert(uiStr("किमान १ वर्ष सक्रिय असणे आवश्यक आहे — शेवटचे वर्ष हटवता येणार नाही!", "At least 1 active year is required — cannot delete the last year!", "कम से कम १ सक्रिय वर्ष आवश्यक है — अंतिम वर्ष हटाया नहीं जा सकता!"), "red");
    return;
  }
  sel.innerHTML = activeYears.map(yr => `<option value="${yr}">${toMarathiDigits(yr)}</option>`).join("");
  sel.value = String(activeYears[0]);
  modal.classList.remove("hidden");
}

function closeDeleteYearModal() {
  document.getElementById("deleteYearModal")?.classList.add("hidden");
}

function confirmDeleteSelectedYear() {
  const sel = document.getElementById("selDeleteYearTarget");
  const targetYr = parseInt(sel?.value || "", 10);
  const activeYears = getActiveYearsList();
  if (Number.isNaN(targetYr) || !activeYears.includes(targetYr)) return;
  if (activeYears.length <= 1) {
    showAlert(uiStr("किमान १ वर्ष सक्रिय असणे आवश्यक आहे!", "At least 1 active year is required!", "कम से कम १ सक्रिय वर्ष आवश्यक है!"), "red");
    return;
  }

  const ok = confirm(uiStr(
    `⚠️ अंतिम खात्री!\n\nतुम्हाला [${getLangMeta().label}] मधील वर्ष ${toMarathiDigits(targetYr)} कायमचे हटवायचे आहे का?\n\n• version.json मधून ${toMarathiDigits(targetYr)} काढला जाईल.\n• सेव्ह/पब्लिश दाबल्यानंतर या वर्षाच्या सर्व फाइल्स डिलीट होतील.`,
    `⚠️ Final Confirmation!\n\nPermanently delete year ${targetYr} in [${getLangMeta().label}]?\n\n• ${targetYr} will be removed from version.json.\n• All files for this year will be deleted on Save/Publish.`,
    `⚠️ अंतिम पुष्टि!\n\nक्या आप [${getLangMeta().label}] से वर्ष ${toMarathiDigits(targetYr)} स्थायी रूप से हटाना चाहते हैं?\n\n• version.json से ${toMarathiDigits(targetYr)} हट जाएगा।\n• सेव/पब्लिश के बाद इस वर्ष की सभी फ़ाइलें डिलीट होंगी।`
  ));
  if (!ok) return;

  const remainingYears = activeYears.filter(y => y !== targetYr);
  const langNode = getLangVersionNode(activeLang, true);
  langNode.active_years = remainingYears;
  if (langNode.years) {
    delete langNode.years[String(targetYr)];
  }

  if (!pendingDeletedYears.includes(targetYr)) {
    pendingDeletedYears.push(targetYr);
  }

  delete calendarDataCache[targetYr];
  delete vivahMuhurtCache[targetYr];
  delete chaturthiCache[targetYr];
  delete ekadashiCache[targetYr];
  delete govtHolidaysCache[targetYr];
  delete panchangTableCache[targetYr];
  delete rashiCacheByYear[targetYr];
  calendarChangedYears[targetYr] = false;
  vivahChangedYears[targetYr] = false;
  chaturthiChangedYears[targetYr] = false;
  ekadashiChangedYears[targetYr] = false;
  govtHolidaysChangedYears[targetYr] = false;
  panchangTableChangedYears[targetYr] = false;
  rashiChangedYears[targetYr] = false;

  try {
    localStorage.setItem("ved_draft_version_config", JSON.stringify(activeVersionConfig));
    localStorage.setItem(lsKey("pending_deleted_years"), JSON.stringify(pendingDeletedYears));
    ["cal", "vivah", "chaturthi", "ekadashi", "govt_holidays", "panchang_table", "rashi"].forEach(prefix => {
      localStorage.removeItem(lsKey(`draft_${prefix}_${targetYr}`));
      sessionStorage.removeItem(ssKey(`${prefix}_${targetYr}`));
    });
  } catch (_) {}

  if (currentYear === targetYr) {
    currentYear = remainingYears[0];
    activeCalendarData = calendarDataCache[currentYear] || [];
    loadRashiForYear(currentYear).then(() => renderRashiSection()).catch(() => {});
  }
  if (extrasCurrentYear === targetYr) {
    extrasCurrentYear = remainingYears[0];
  }
  if (ptCurrentYear === targetYr) {
    ptCurrentYear = remainingYears[0];
  }

  setHasUnsavedChanges(true);
  updateVersionAndFlagsUI();
  renderCalendarYearControls();
  setupMonthTabs();
  renderCalendarGrid();
  renderRashiSection();
  renderExtrasSection();
  renderPanchangTableSection();
  closeDeleteYearModal();
  showAlert(uiStr(`✓ वर्ष ${toMarathiDigits(targetYr)} हटवले गेले आहे.`, `✓ Deleted year ${targetYr}.`, `✓ वर्ष ${toMarathiDigits(targetYr)} हटाया गया।`), "orange");
}

function setupEventListeners() {
  const btnExport = document.getElementById("btnExportEnc");
  if (btnExport) btnExport.onclick = exportEncryptedFile;

  const btnPublish = document.getElementById("btnPublishGitHub");
  if (btnPublish) btnPublish.onclick = publishToGitHubLive;

  const btnLocalSave = document.getElementById("btnSaveLocalTest");
  if (btnLocalSave) btnLocalSave.onclick = saveToLocalTestServer;

  const btnLoadGit = document.getElementById("btnLoadGitHub");
  if (btnLoadGit) btnLoadGit.onclick = loadLiveDataFromGitHub;

  const modalClose = document.getElementById("modalCloseBtn");
  if (modalClose) modalClose.onclick = closeEditModal;

  const modalCancel = document.getElementById("modalCancelBtn");
  if (modalCancel) modalCancel.onclick = closeEditModal;

  const modalSave = document.getElementById("modalSaveDayBtn");
  if (modalSave) modalSave.onclick = saveModalChanges;

  const btnUnlock = document.getElementById("btnUnlockWithPin");
  if (btnUnlock) btnUnlock.onclick = handleUnlockWithPin;

  const inputPin = document.getElementById("inputPinCode");
  if (inputPin) {
    inputPin.oninput = () => {
      const digitsOnly = inputPin.value.replace(/[^0-9०-९]/g, "").slice(0, 4);
      if (inputPin.value !== digitsOnly) {
        inputPin.value = digitsOnly;
      }
      const errEl = document.getElementById("pinErrorMsg");
      if (errEl) errEl.classList.add("hidden");
    };
    inputPin.onkeydown = (e) => {
      const fb = document.getElementById("feedbackModal");
      if (fb && !fb.classList.contains("hidden")) return;
      if (e.key === "Enter") handleUnlockWithPin();
    };
  }

  const btnSaveKeyAndVault = document.getElementById("btnSaveKeyAndVault");
  if (btnSaveKeyAndVault) btnSaveKeyAndVault.onclick = handleSaveKeyAndVault;

  const inputVaultPin = document.getElementById("inputVaultPin");
  if (inputVaultPin) {
    inputVaultPin.oninput = () => {
      const digitsOnly = inputVaultPin.value.replace(/[^0-9०-९]/g, "").slice(0, 4);
      if (inputVaultPin.value !== digitsOnly) {
        inputVaultPin.value = digitsOnly;
      }
    };
    inputVaultPin.onkeydown = (e) => {
      if (e.key === "Enter") handleSaveKeyAndVault();
    };
  }

  const inputGitHubToken = document.getElementById("inputGitHubToken");
  if (inputGitHubToken) {
    inputGitHubToken.onkeydown = (e) => {
      if (e.key === "Enter") handleSaveKeyAndVault();
    };
  }

  const btnLogout = document.getElementById("btnLogoutDashboard") || document.getElementById("btnLockDashboard");
  if (btnLogout) {
    btnLogout.onclick = () => {
      // १. सर्व सेशन व तात्पुरती मेमरी पूर्ण साफ करणे
      sessionStorage.clear();
      localStorage.removeItem("ved_github_token");
      localStorage.removeItem("ved_admin_unlocked");
      cachedVaultBytes = null;
      cryptoKey = null;
      githubTokenExpiredState = false;

      // २. इनपुट बॉक्स क्लिअर करणे
      const pinInput = document.getElementById("inputPinCode");
      if (pinInput) pinInput.value = "";
      const tokInput = document.getElementById("inputGitHubToken");
      if (tokInput) tokInput.value = "";
      const vPinInput = document.getElementById("inputVaultPin");
      if (vPinInput) vPinInput.value = "";
      setKeySaveStatus("");
      const expiredBanner = document.getElementById("keyExpiredBanner");
      if (expiredBanner) expiredBanner.classList.add("hidden");
      const errEl = document.getElementById("pinErrorMsg");
      if (errEl) errEl.classList.add("hidden");

      // ३. स्क्रीन त्वरित पिन-लॉक करणे
      const modal = document.getElementById("pinLockModal");
      if (modal) {
        modal.style.display = "";
        modal.classList.remove("hidden");
      }

      updateGitHubConnectionStatus();
      updatePublishButtonState();
      showAlert(uiStr("✓ तुम्ही यशस्वीरित्या लॉगआउट झाला आहात! सर्व सेशन सुरक्षित क्लिअर झाले आहे.", "✓ Logged out successfully! All session data cleared.", "✓ सफलतापूर्वक लॉगआउट! सभी सेशन सुरक्षित रूप से क्लियर हो गए।"), "blue");

      setTimeout(() => {
        if (pinInput) pinInput.focus();
      }, 200);
    };
  }

  const openSettingsModal = () => {
    const { token } = getGitHubCredentials();
    if (!isValidGitHubTokenFormat(token) || githubTokenExpiredState) {
      openSettingsForKeyUpdate(uiStr("कृपया खाली तुमची नवीन GitHub Key पेस्ट करून सेव्ह करा.", "Please paste and save your new GitHub Key below.", "कृपया नीचे अपनी नई GitHub Key पेस्ट कर सेव करें।"));
    } else {
      const modal = document.getElementById("settingsModal");
      if (modal) modal.classList.remove("hidden");
    }
  };

  const btnSettings = document.getElementById("btnSettings");
  if (btnSettings) btnSettings.onclick = openSettingsModal;

  const githubStatusBadge = document.getElementById("githubStatusBadge");
  if (githubStatusBadge) {
    githubStatusBadge.onclick = openSettingsModal;
    githubStatusBadge.onkeydown = (e) => {
      if (e.key === "Enter" || e.key === " ") {
        e.preventDefault();
        openSettingsModal();
      }
    };
  }

  const btnToggleTok = document.getElementById("btnToggleTokenVisibility");
  if (btnToggleTok) {
    btnToggleTok.onclick = () => {
      const inp = document.getElementById("inputGitHubToken");
      if (inp.type === "password") {
        inp.type = "text";
        btnToggleTok.textContent = uiStr("🙈 लपवा", "🙈 Hide", "🙈 छिपाएं");
      } else {
        inp.type = "password";
        btnToggleTok.textContent = uiStr("👁️ दाखवा", "👁️ Show", "👁️ दिखाएं");
      }
    };
  }

  renderCalendarYearControls();

  const btnAddYear = document.getElementById("btnOpenAddYearModal");
  if (btnAddYear) btnAddYear.onclick = openAddYearModal;
  const btnCloseAddYear = document.getElementById("btnCloseAddYearModal");
  if (btnCloseAddYear) btnCloseAddYear.onclick = closeAddYearModal;
  const btnCancelAddYear = document.getElementById("btnCancelAddYear");
  if (btnCancelAddYear) btnCancelAddYear.onclick = closeAddYearModal;
  const btnConfirmAddYear = document.getElementById("btnConfirmAddYear");
  if (btnConfirmAddYear) btnConfirmAddYear.onclick = confirmAddNewYear;

  const btnDelYear = document.getElementById("btnOpenDeleteYearModal");
  if (btnDelYear) btnDelYear.onclick = openDeleteYearModal;
  const btnCloseDelYear = document.getElementById("btnCloseDeleteYearModal");
  if (btnCloseDelYear) btnCloseDelYear.onclick = closeDeleteYearModal;
  const btnCancelDelYear = document.getElementById("btnCancelDeleteYear");
  if (btnCancelDelYear) btnCancelDelYear.onclick = closeDeleteYearModal;
  const btnConfirmDelYear = document.getElementById("btnConfirmDeleteYear");
  if (btnConfirmDelYear) btnConfirmDelYear.onclick = confirmDeleteSelectedYear;

  // भाषा स्विचर व Enable टॉगल
  SUPPORTED_LANGS.forEach(code => {
    const lBtn = document.getElementById(`langTab_${code}`);
    if (lBtn) lBtn.onclick = () => switchDashboardLanguage(code);
  });
  const chkLangEnabled = document.getElementById("cfgLangEnabled");
  if (chkLangEnabled) {
    chkLangEnabled.addEventListener("change", () => {
      if (activeLang === "mr") return;
      const node = getLangVersionNode(activeLang, true);
      node.enabled = chkLangEnabled.checked;
      hasMasterConfigChanges = true;
      try {
        localStorage.setItem("ved_draft_version_config", JSON.stringify(activeVersionConfig));
        localStorage.setItem("ved_has_unsaved_master_flags", "true");
      } catch (_) {}
      setHasUnsavedChanges(true);
      renderLanguageTabsUI();
    });
  }

  ["en", "hi"].forEach(code => {
    const homeChk = document.getElementById(`homeLangEnabled_${code}`);
    if (homeChk) {
      homeChk.addEventListener("change", () => {
        const node = getLangVersionNode(code, true);
        node.enabled = homeChk.checked;
        hasMasterConfigChanges = true;
        try {
          localStorage.setItem("ved_draft_version_config", JSON.stringify(activeVersionConfig));
          localStorage.setItem("ved_has_unsaved_master_flags", "true");
        } catch (_) {}
        setHasUnsavedChanges(true, code);
        updateVersionAndFlagsUI();
      });
    }
  });

  // नवीन भाषा जोडण्याचा मोडल (Dynamic Language Modal)
  const addLangModal = document.getElementById("addLanguageModal");
  const addLangErrEl = document.getElementById("addLangErrorMsg");
  const addCodeInp = document.getElementById("addLangCodeInput");
  const addNameInp = document.getElementById("addLangNameInput");
  const addBadgeInp = document.getElementById("addLangBadgeInput");
  const addSubInp = document.getElementById("addLangSubtitleInput");
  const addBaseInp = document.getElementById("addLangBasePathInput");
  const addEnChk = document.getElementById("addLangEnabledChk");
  let basePathManuallyEdited = false;

  const openAddLangModal = () => {
    if (!addLangModal) return;
    basePathManuallyEdited = false;
    if (addCodeInp) addCodeInp.value = "";
    if (addNameInp) addNameInp.value = "";
    if (addBadgeInp) addBadgeInp.value = "🇮🇳";
    if (addSubInp) addSubInp.value = "";
    if (addBaseInp) addBaseInp.value = "";
    if (addEnChk) addEnChk.checked = true;
    if (addLangErrEl) { addLangErrEl.classList.add("hidden"); addLangErrEl.textContent = ""; }
    addLangModal.classList.remove("hidden");
    setTimeout(() => addCodeInp?.focus(), 60);
  };
  const closeAddLangModal = () => { if (addLangModal) addLangModal.classList.add("hidden"); };

  document.getElementById("btnOpenAddLanguageModal")?.addEventListener("click", openAddLangModal);
  document.getElementById("btnCloseAddLanguageModal")?.addEventListener("click", closeAddLangModal);
  document.getElementById("btnCancelAddLanguageModal")?.addEventListener("click", closeAddLangModal);
  addBaseInp?.addEventListener("input", () => { basePathManuallyEdited = true; });
  addCodeInp?.addEventListener("input", () => {
    const clean = String(addCodeInp.value || "").trim().toLowerCase().replace(/[^a-z0-9_-]/g, "");
    if (!basePathManuallyEdited && addBaseInp) {
      const preset = COMMON_LANGUAGE_PRESETS[clean];
      addBaseInp.value = preset ? preset.base_path : (clean ? `${clean}/` : "");
    }
  });
  document.querySelectorAll(".add-lang-preset").forEach(btn => {
    btn.addEventListener("click", () => {
      if (addCodeInp) addCodeInp.value = btn.dataset.code || "";
      if (addNameInp) addNameInp.value = btn.dataset.name || "";
      if (addBadgeInp) addBadgeInp.value = btn.dataset.badge || "🇮🇳";
      if (addSubInp) addSubInp.value = btn.dataset.subtitle || "";
      if (addBaseInp) addBaseInp.value = btn.dataset.path || "";
      basePathManuallyEdited = false;
      if (addLangErrEl) addLangErrEl.classList.add("hidden");
    });
  });
  document.getElementById("btnSaveAddLanguageModal")?.addEventListener("click", async () => {
    const rawCode = String(addCodeInp?.value || "").trim().toLowerCase().replace(/[^a-z0-9_-]/g, "");
    const rawName = String(addNameInp?.value || "").trim();
    const rawBadge = String(addBadgeInp?.value || "🌐").trim() || "🌐";
    const rawSub = String(addSubInp?.value || "").trim();
    let rawBase = String(addBaseInp?.value || `${rawCode}/`).trim().replace(/^\/+/, "");
    if (rawBase && !rawBase.endsWith("/")) rawBase += "/";

    const showErr = (msg) => {
      if (!addLangErrEl) return;
      addLangErrEl.textContent = msg;
      addLangErrEl.classList.remove("hidden");
    };
    if (!rawCode || rawCode.length < 2) {
      showErr("कृपया वैध 2-3 अक्षरी Language Code टाका (उदा. gu, kn, ta).");
      return;
    }
    if (!rawName) {
      showErr("कृपया मूळ भाषेतील नाव (Native Name) टाका (उदा. ગુજરાતી).");
      return;
    }
    if (SUPPORTED_LANGS.includes(rawCode)) {
      showErr(`"${rawCode}" ही भाषा आधीच जोडलेली आहे.`);
      return;
    }

    registerDynamicLanguage(rawCode, {
      name: rawName,
      badge: rawBadge,
      subtitle: rawSub || `${rawName} • ${rawCode}`,
      base_path: rawBase
    });
    const node = getLangVersionNode(rawCode, true);
    node.enabled = !!addEnChk?.checked;
    node.name = rawName;
    node.badge = rawBadge;
    node.subtitle = rawSub || `${rawName} • ${rawCode}`;
    node.base_path = rawBase;

    hasMasterConfigChanges = true;
    try {
      localStorage.setItem("ved_draft_version_config", JSON.stringify(activeVersionConfig));
      localStorage.setItem("ved_has_unsaved_master_flags", "true");
    } catch (_) {}
    setHasUnsavedChanges(true, rawCode);
    updateVersionAndFlagsUI();
    closeAddLangModal();
    showAlert(`✅ "${rawName}" (${rawCode}) नवीन भाषा जोडली गेली! पब्लिश बटन दाबून App मध्ये लाईव्ह करा.`, "green");
  });

  // जाहिरात व सेटिंग्ज बदलांवरही पब्लिश बटन सक्रिय करणे
  const adFlagIds = ["cfgEnableAds", "cfgEnableNativeAds", "cfgEnableBanner", "cfgEnableInterstitial", "cfgEnableRewardedAds", "cfgInterstitialInterval", "cfgForceTestAds", "cfgEnableStatusShare", "cfgEnableTodayMarquee", "cfgEnableGoldSilver", "cfgEnableAiMitra"];
  adFlagIds.forEach(id => {
    const el = document.getElementById(id);
    if (el) {
      el.addEventListener("change", () => {
        hasMasterConfigChanges = true;
        syncMasterFlagsToConfig();
        try {
          localStorage.setItem("ved_draft_version_config", JSON.stringify(activeVersionConfig));
          localStorage.setItem("ved_has_unsaved_master_flags", "true");
        } catch (_) {}
        updatePublishButtonState();
      });
    }
  });

  // Per-language App Control Flags listeners
  const langControlFlagIds = [
    "cfgLangFlagPhotoStatusTab",
    "cfgLangFlagPanchangTab",
    "cfgLangFlagSpecialTab",
    "cfgLangFlagRashi",
    "cfgLangFlagVivah",
    "cfgLangFlagChaturthi",
    "cfgLangFlagEkadashi",
    "cfgLangFlagGovtHolidays",
    "cfgLangFlagAarti"
  ];
  langControlFlagIds.forEach(id => {
    const el = document.getElementById(id);
    if (el) {
      el.addEventListener("change", () => {
        syncActiveLanguageControlFlagsFromUI();
        renderLanguageControlFlagsUI();
        hasMasterConfigChanges = true;
        try {
          localStorage.setItem("ved_draft_version_config", JSON.stringify(activeVersionConfig));
          localStorage.setItem("ved_has_unsaved_master_flags", "true");
        } catch (_) {}
        const rawPre = document.getElementById("homeRawVersionJsonPre");
        if (rawPre && !rawPre.classList.contains("hidden")) {
          rawPre.textContent = JSON.stringify(activeVersionConfig, null, 2);
        }
        updatePublishButtonState();
      });
    }
  });

  const btnToggleLangFlagsBody = document.getElementById("btnToggleLangControlFlagsBody");
  if (btnToggleLangFlagsBody) {
    btnToggleLangFlagsBody.onclick = () => {
      const body = document.getElementById("langControlFlagsBody");
      if (!body) return;
      const nowHidden = body.classList.toggle("hidden");
      btnToggleLangFlagsBody.textContent = nowHidden ? "▸ दाखवा" : "▾ लपवा";
    };
  }

  const btnToggleRawJson = document.getElementById("btnToggleRawVersionJson");
  if (btnToggleRawJson) {
    btnToggleRawJson.onclick = () => {
      const pre = document.getElementById("homeRawVersionJsonPre");
      if (!pre) return;
      const nowHidden = pre.classList.toggle("hidden");
      if (!nowHidden) pre.textContent = JSON.stringify(activeVersionConfig, null, 2);
      btnToggleRawJson.textContent = nowHidden ? "🔍 Raw JSON पहा" : "✕ JSON लपवा";
    };
  }

  // मुख्य नेव्हिगेशन टॅब्स (Level 1 Home vs Level 2 Language Workspace Tabs)
  const navTabHome = document.getElementById("navTabHome");
  const navTabCal = document.getElementById("navTabCalendar");
  const navTabRas = document.getElementById("navTabRashi");
  const navTabAar = document.getElementById("navTabAarti");
  const navTabExt = document.getElementById("navTabExtras");
  const navTabPt = document.getElementById("navTabPanchangTable");
  const navTabSp = document.getElementById("navTabStatusPhotos");
  const navTabWp = document.getElementById("navTabWhatsappPhotos");

  const secHome = document.getElementById("sectionHome");
  const secCal = document.getElementById("sectionCalendar");
  const secRas = document.getElementById("sectionRashi");
  const secAar = document.getElementById("sectionAarti");
  const secExt = document.getElementById("sectionExtras");
  const secPt = document.getElementById("sectionPanchangTable");
  const secSp = document.getElementById("sectionStatusPhotos");
  const secWp = document.getElementById("sectionWhatsappPhotos");
  const langBar = document.getElementById("languageSwitcherBar");
  const contentTabsBar = document.getElementById("mainContentTabsBar");
  const langFlagsCard = document.getElementById("langAppControlFlagsCard");

  const inactiveTabClass = "px-5 py-2.5 text-xs sm:text-sm font-bold rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200 shadow-sm flex items-center gap-2 transition cursor-pointer whitespace-nowrap";

  if (navTabCal && navTabRas && navTabAar && secCal && secRas && secAar) {
    const showMainSection = (target) => {
      if (secHome) secHome.classList.toggle("hidden", target !== "home");
      secCal.classList.toggle("hidden", target !== "cal");
      secRas.classList.toggle("hidden", target !== "ras");
      secAar.classList.toggle("hidden", target !== "aar");
      if (secExt) secExt.classList.toggle("hidden", target !== "ext");
      if (secPt) secPt.classList.toggle("hidden", target !== "pt");
      if (secSp) secSp.classList.toggle("hidden", target !== "sp");
      if (secWp) secWp.classList.toggle("hidden", target !== "wp");
      if (langBar) langBar.classList.toggle("hidden", target === "home");
      if (contentTabsBar) contentTabsBar.classList.toggle("hidden", target === "home");
      if (langFlagsCard) {
        langFlagsCard.classList.toggle("hidden", target === "home");
        if (target !== "home") renderLanguageControlFlagsUI();
      }

      if (navTabHome) {
        navTabHome.className = "px-4 py-2.5 text-xs sm:text-sm font-bold rounded-xl bg-slate-800 hover:bg-slate-900 text-white shadow-sm flex items-center gap-1.5 transition cursor-pointer whitespace-nowrap";
      }
      navTabCal.className = target === "cal"
        ? "px-5 py-2.5 text-xs sm:text-sm font-extrabold rounded-xl bg-[#800000] text-white shadow flex items-center gap-2 transition cursor-pointer whitespace-nowrap"
        : inactiveTabClass;
      navTabRas.className = target === "ras"
        ? "px-5 py-2.5 text-xs sm:text-sm font-extrabold rounded-xl bg-purple-700 text-white shadow flex items-center gap-2 transition cursor-pointer whitespace-nowrap"
        : inactiveTabClass;
      navTabAar.className = target === "aar"
        ? "px-5 py-2.5 text-xs sm:text-sm font-extrabold rounded-xl bg-gradient-to-r from-orange-600 to-amber-600 text-white shadow flex items-center gap-2 transition cursor-pointer whitespace-nowrap"
        : inactiveTabClass;
      if (navTabExt) {
        navTabExt.className = target === "ext"
          ? "px-5 py-2.5 text-xs sm:text-sm font-extrabold rounded-xl bg-gradient-to-r from-teal-700 to-emerald-600 text-white shadow flex items-center gap-2 transition cursor-pointer whitespace-nowrap"
          : inactiveTabClass;
      }
      if (navTabPt) {
        navTabPt.className = target === "pt"
          ? "px-5 py-2.5 text-xs sm:text-sm font-extrabold rounded-xl bg-gradient-to-r from-indigo-700 to-blue-700 text-white shadow flex items-center gap-2 transition cursor-pointer whitespace-nowrap"
          : inactiveTabClass;
      }
      if (navTabSp) {
        navTabSp.className = target === "sp"
          ? "px-5 py-2.5 text-xs sm:text-sm font-extrabold rounded-xl bg-gradient-to-r from-pink-600 to-rose-600 text-white shadow flex items-center gap-2 transition cursor-pointer whitespace-nowrap"
          : inactiveTabClass;
      }
      if (navTabWp) {
        navTabWp.className = target === "wp"
          ? "px-5 py-2.5 text-xs sm:text-sm font-extrabold rounded-xl bg-gradient-to-r from-emerald-600 to-teal-600 text-white shadow flex items-center gap-2 transition cursor-pointer whitespace-nowrap"
          : inactiveTabClass;
      }
    };

    window.openLanguageTabSection = async function(lang, section = "cal") {
      if (lang && LANGUAGE_META[lang] && lang !== activeLang) {
        await switchDashboardLanguage(lang);
      }
      if (section === "sp") {
        showMainSection("sp");
        initStatusPhotosSectionUI();
      } else if (section === "wp") {
        showMainSection("wp");
        initWhatsappPhotosSectionUI();
      } else {
        showMainSection("cal");
      }
    };

    window.openCalendarForLang = async function(lang) {
      await window.openLanguageTabSection(lang, "cal");
    };

    if (navTabHome) navTabHome.onclick = () => showMainSection("home");
    navTabCal.onclick = () => showMainSection("cal");
    navTabRas.onclick = async () => {
      showMainSection("ras");
      await loadRashiForYear(currentYear);
      renderRashiSection();
    };
    navTabAar.onclick = () => {
      showMainSection("aar");
      renderAartiSection();
    };
    if (navTabExt) {
      navTabExt.onclick = () => {
        showMainSection("ext");
        renderExtrasSection();
      };
    }
    if (navTabPt) {
      navTabPt.onclick = async () => {
        showMainSection("pt");
        await loadPanchangTableForYear(ptCurrentYear);
        renderPanchangTableSection();
      };
    }
    if (navTabSp) {
      navTabSp.onclick = () => {
        showMainSection("sp");
        initStatusPhotosSectionUI();
      };
    }
    if (navTabWp) {
      navTabWp.onclick = () => {
        showMainSection("wp");
        initWhatsappPhotosSectionUI();
      };
    }
    showMainSection("home");
  }

  // पंचांग तक्ता (Panchang Table) इवेंट लिसनर्स
  const selPtYear = document.getElementById("selPanchangTableYear");
  if (selPtYear) {
    selPtYear.onchange = async () => {
      ptCurrentYear = parseInt(selPtYear.value, 10) || getActiveYearsList()[0];
      await loadPanchangTableForYear(ptCurrentYear);
      renderPanchangTableSection();
    };
  }

  const ptSearch = document.getElementById("panchangTableSearchInput");
  if (ptSearch) {
    ptSearch.oninput = (e) => {
      ptSearchQuery = e.target.value || "";
      renderPanchangTableRows();
    };
  }

  const btnSyncPt = document.getElementById("btnSyncPanchangFromCalendar");
  if (btnSyncPt) btnSyncPt.onclick = syncPanchangMonthFromCalendar;

  const btnSavePtMeta = document.getElementById("btnSavePanchangMonthMeta");
  if (btnSavePtMeta) btnSavePtMeta.onclick = savePanchangMonthMeta;

  const btnSavePtRow = document.getElementById("btnSavePanchangRowModal");
  if (btnSavePtRow) btnSavePtRow.onclick = savePanchangRowModal;

  const btnCancelPtRow = document.getElementById("btnCancelPanchangRowModal");
  if (btnCancelPtRow) btnCancelPtRow.onclick = closePanchangRowModal;

  const btnClosePtRow = document.getElementById("btnClosePanchangRowModal");
  if (btnClosePtRow) btnClosePtRow.onclick = closePanchangRowModal;

  const ptModal = document.getElementById("panchangRowEditModal");
  if (ptModal) {
    ptModal.addEventListener("click", (e) => {
      if (e.target === ptModal) closePanchangRowModal();
    });
  }

  // पंचांग विशेष (Extras) इवेंट लिसनर्स
  const selExtYear = document.getElementById("selExtrasYear");
  if (selExtYear) {
    selExtYear.onchange = async () => {
      extrasCurrentYear = parseInt(selExtYear.value, 10) || 2026;
      await Promise.all([
        loadVivahMuhurtForYear(extrasCurrentYear),
        loadChaturthiForYear(extrasCurrentYear),
        loadEkadashiForYear(extrasCurrentYear),
        loadGovtHolidaysForYear(extrasCurrentYear)
      ]);
      renderExtrasSection();
    };
  }

  const vivahMonthSel = document.getElementById("extraVivahMonthSelect");
  if (vivahMonthSel) {
    vivahMonthSel.onchange = () => {
      syncVivahMonthAndDatePickerUI(false);
    };
  }

  const vivahQuickDateSel = document.getElementById("extraVivahQuickDateSelect");
  if (vivahQuickDateSel) {
    vivahQuickDateSel.onchange = () => {
      const d = parseInt(vivahQuickDateSel.value, 10);
      if (!Number.isNaN(d) && d >= 1) {
        if (vivahSelectedDaysSet.has(d)) vivahSelectedDaysSet.delete(d);
        else vivahSelectedDaysSet.add(d);
        syncVivahMonthAndDatePickerUI(false);
      }
      vivahQuickDateSel.value = "";
    };
  }

  const btnClearVivah = document.getElementById("btnClearVivahDates");
  if (btnClearVivah) {
    btnClearVivah.onclick = () => {
      vivahSelectedDaysSet.clear();
      syncVivahMonthAndDatePickerUI(false);
    };
  }

  const inpVivahDates = document.getElementById("extraVivahDates");
  if (inpVivahDates) {
    inpVivahDates.addEventListener("input", () => {
      const monthIdx = parseInt(document.getElementById("extraVivahMonthSelect")?.value || "1", 10) || 1;
      const maxDays = getDaysInMonth(extrasCurrentYear, monthIdx);
      vivahSelectedDaysSet = parseDatesDisplayToSet(inpVivahDates.value, maxDays);
      syncVivahMonthAndDatePickerUI(true);
    });
  }

  // चतुर्थी, एकादशी, शासकीय सुट्ट्या स्मार्ट दिनांक व वार लिसनर्स
  ["Chaturthi", "Ekadashi", "Holiday"].forEach(prefix => {
    const mSel = document.getElementById(`extra${prefix}MonthSelect`);
    const dSel = document.getElementById(`extra${prefix}DateSelect`);
    const ySel = document.getElementById(`extra${prefix}YearSelect`);
    if (mSel) {
      mSel.onchange = () => syncSingleExtraDatePicker(prefix, { rebuildDays: true });
    }
    if (ySel) {
      ySel.onchange = () => syncSingleExtraDatePicker(prefix, { rebuildDays: true });
    }
    if (dSel) {
      dSel.onchange = () => syncSingleExtraDatePicker(prefix, { rebuildDays: false });
    }
  });

  const chaturthiTypePreset = document.getElementById("extraChaturthiTypePreset");
  if (chaturthiTypePreset) {
    chaturthiTypePreset.onchange = () => {
      const val = chaturthiTypePreset.value;
      if (!val) return;
      const inpType = document.getElementById("extraChaturthiType");
      const chkSank = document.getElementById("extraChaturthiIsSankashti");
      const chkAng = document.getElementById("extraChaturthiIsAngarki");
      if (inpType) inpType.value = val;
      if (chkSank) chkSank.checked = val.includes("संकष्टी");
      if (chkAng) chkAng.checked = val.includes("अंगारकी");
      chaturthiTypePreset.value = "";
    };
  }

  const chkSankashti = document.getElementById("extraChaturthiIsSankashti");
  if (chkSankashti) {
    chkSankashti.addEventListener("change", () => {
      const weekday = document.getElementById("extraChaturthiDay")?.value.trim() || "";
      const chkAng = document.getElementById("extraChaturthiIsAngarki");
      const inpType = document.getElementById("extraChaturthiType");
      if (!chkSankashti.checked) {
        if (chkAng) chkAng.checked = false;
        if (inpType && inpType.value.includes("संकष्टी")) inpType.value = "विनायक चतुर्थी";
      } else {
        const isTue = weekday === "मंगळवार" || weekday === "मंगलवार" || weekday.toLowerCase() === "tuesday";
        if (chkAng) chkAng.checked = isTue;
        if (inpType && (inpType.value.includes("विनायक") || !inpType.value.trim())) {
          inpType.value = isTue ? "अंगारकी संकष्टी चतुर्थी" : "संकष्टी चतुर्थी";
        }
      }
    });
  }

  const subTabMap = [
    ["extrasSubTabVivah", "vivah"],
    ["extrasSubTabChaturthi", "chaturthi"],
    ["extrasSubTabEkadashi", "ekadashi"],
    ["extrasSubTabHolidays", "holidays"]
  ];
  subTabMap.forEach(([id, key]) => {
    const btn = document.getElementById(id);
    if (btn) {
      btn.onclick = () => {
        extrasActiveSubTab = key;
        extrasSearchQuery = "";
        const sInp = document.getElementById("extrasSearchInput");
        if (sInp) sInp.value = "";
        renderExtrasSection();
      };
    }
  });

  const extSearch = document.getElementById("extrasSearchInput");
  if (extSearch) {
    extSearch.oninput = (e) => {
      extrasSearchQuery = e.target.value || "";
      renderExtrasList();
    };
  }

  const btnAddExtra = document.getElementById("btnAddNewExtra");
  if (btnAddExtra) btnAddExtra.onclick = () => openExtrasModal(null);

  const btnSaveChaturmas = document.getElementById("btnSaveChaturmasNotice");
  if (btnSaveChaturmas) btnSaveChaturmas.onclick = saveChaturmasNotice;

  const btnSaveExtModal = document.getElementById("btnSaveExtrasModal");
  if (btnSaveExtModal) btnSaveExtModal.onclick = saveExtrasModalItem;

  const btnCancelExtModal = document.getElementById("btnCancelExtrasModal");
  if (btnCancelExtModal) btnCancelExtModal.onclick = closeExtrasModal;

  const btnCloseExtModal = document.getElementById("btnCloseExtrasModal");
  if (btnCloseExtModal) btnCloseExtModal.onclick = closeExtrasModal;

  const extModal = document.getElementById("extrasEditModal");
  if (extModal) {
    extModal.addEventListener("click", (e) => {
      if (e.target === extModal) closeExtrasModal();
    });
  }

  // राशीभविष्य सब-टॅब्स (दैनिक vs मासिक)
  const subDaily = document.getElementById("rashiSubTabDaily");
  const subMonthly = document.getElementById("rashiSubTabMonthly");

  if (subDaily && subMonthly) {
    subDaily.onclick = () => {
      activeRashiMode = "daily";
      subDaily.className = "px-5 py-2.5 text-xs sm:text-sm font-extrabold rounded-xl bg-purple-700 text-white shadow flex items-center gap-2 transition cursor-pointer";
      subMonthly.className = "px-5 py-2.5 text-xs sm:text-sm font-bold rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200 shadow-sm flex items-center gap-2 transition cursor-pointer";
      renderRashiSection();
    };

    subMonthly.onclick = () => {
      activeRashiMode = "monthly";
      subMonthly.className = "px-5 py-2.5 text-xs sm:text-sm font-extrabold rounded-xl bg-purple-700 text-white shadow flex items-center gap-2 transition cursor-pointer";
      subDaily.className = "px-5 py-2.5 text-xs sm:text-sm font-bold rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200 shadow-sm flex items-center gap-2 transition cursor-pointer";
      renderRashiSection();
    };
  }

  const selRashiMonthEl = document.getElementById("selRashiMonth");
  if (selRashiMonthEl) {
    selRashiMonthEl.onchange = () => renderRashiSection();
  }

  const btnSaveRashi = document.getElementById("btnSaveRashiData");
  if (btnSaveRashi) {
    btnSaveRashi.onclick = () => {
      const months = getActiveMonths();
      const selectedMonth = document.getElementById("selRashiMonth")?.value || months[months.length - 1];

      if (activeRashiMode === "daily") {
        if (!activeRashiData.daily) activeRashiData.daily = {};
        activeRashiData.dailyDate = "";
        RASHI_LIST.forEach(r => {
          const meta = getRashiDisplayMeta(r);
          const rKey = meta.key;
          activeRashiData.daily[rKey] = {
            pred: document.getElementById(`txtRashi_pred_${rKey}`)?.value.trim() ?? meta.pred,
            career: document.getElementById(`txtRashi_career_${rKey}`)?.value.trim() ?? meta.career,
            finance: document.getElementById(`txtRashi_finance_${rKey}`)?.value.trim() ?? meta.finance,
            family: document.getElementById(`txtRashi_family_${rKey}`)?.value.trim() ?? meta.family,
            shubhAnk: document.getElementById(`txtRashi_ank_${rKey}`)?.value.trim() || meta.ank,
            shubhRang: document.getElementById(`txtRashi_rang_${rKey}`)?.value.trim() || meta.rang,
            shubhDisha: document.getElementById(`txtRashi_disha_${rKey}`)?.value.trim() || meta.disha
          };
        });
      } else {
        if (!activeRashiData.monthly) activeRashiData.monthly = {};
        if (!activeRashiData.monthly[selectedMonth]) activeRashiData.monthly[selectedMonth] = {};

        RASHI_LIST.forEach(r => {
          const meta = getRashiDisplayMeta(r);
          const rKey = meta.key;
          activeRashiData.monthly[selectedMonth][rKey] = {
            pred: document.getElementById(`txtRashi_m_pred_${rKey}`)?.value.trim() || "",
            swami: document.getElementById(`txtRashi_m_swami_${rKey}`)?.value.trim() || meta.swami,
            tatva: document.getElementById(`txtRashi_m_tatva_${rKey}`)?.value.trim() || meta.tatva,
            shubhAnk: document.getElementById(`txtRashi_m_ank_${rKey}`)?.value.trim() || meta.ank,
            shubhRang: document.getElementById(`txtRashi_m_rang_${rKey}`)?.value.trim() || meta.rang
          };
        });
      }

      hasRashiChanges = true;
      rashiCacheByYear[currentYear] = activeRashiData;
      rashiChangedYears[currentYear] = true;
      try {
        localStorage.setItem(lsKey(`draft_rashi_${currentYear}`), JSON.stringify(activeRashiData));
        sessionStorage.setItem(ssKey(`rashi_${currentYear}`), JSON.stringify(activeRashiData));
      } catch (_) {}
      setHasUnsavedChanges(true);
      showAlert(uiStr(
        `✓ [${getLangMeta().label}] ${activeRashiMode === 'daily' ? 'दैनिक' : selectedMonth} राशीभविष्य बदल सेव्ह झाले!`,
        `✓ [${getLangMeta().label}] ${activeRashiMode === 'daily' ? 'Daily' : selectedMonth} Horoscope saved!`,
        `✓ [${getLangMeta().label}] ${activeRashiMode === 'daily' ? 'दैनिक' : selectedMonth} राशिफल सेव हुआ!`
      ), "green");
    };
  }

  // आरती इव्हेंट्स
  const btnAddAarti = document.getElementById("btnAddNewAarti");
  if (btnAddAarti) btnAddAarti.onclick = () => openAartiModal();

  const btnCloseAarti = document.getElementById("aartiModalCloseBtn");
  if (btnCloseAarti) btnCloseAarti.onclick = closeAartiModal;

  const btnCancelAarti = document.getElementById("btnCancelAartiModal");
  if (btnCancelAarti) btnCancelAarti.onclick = closeAartiModal;

  const btnSaveAarti = document.getElementById("btnSaveAartiModal");
  if (btnSaveAarti) btnSaveAarti.onclick = saveAartiFromModal;

  const aartiSearch = document.getElementById("aartiSearchInput");
  if (aartiSearch) {
    aartiSearch.oninput = (e) => {
      aartiSearchQuery = e.target.value;
      renderAartiCards();
    };
  }

  document.querySelectorAll(".aarti-quick-emoji").forEach(btn => {
    btn.onclick = () => {
      const emojiInput = document.getElementById("aartiInputEmoji");
      const preview = document.getElementById("aartiModalEmojiPreview");
      if (emojiInput) emojiInput.value = btn.textContent;
      if (preview) preview.textContent = btn.textContent;
    };
  });

  const emojiInput = document.getElementById("aartiInputEmoji");
  if (emojiInput) {
    emojiInput.oninput = () => {
      const preview = document.getElementById("aartiModalEmojiPreview");
      if (preview) preview.textContent = emojiInput.value || "🪔";
    };
  }

  const categorySelect = document.getElementById("aartiInputCategory");
  const categoryCustom = document.getElementById("aartiInputCategoryCustom");
  if (categorySelect && categoryCustom) {
    categorySelect.onchange = () => {
      if (categorySelect.value === "__custom__") {
        categoryCustom.classList.remove("hidden");
        categoryCustom.focus();
      } else {
        categoryCustom.classList.add("hidden");
      }
    };
  }

  updatePublishButtonState();
}

// ==========================================
// १८. आरती संग्रह व्यवस्थापन (Aarti Management)
// ==========================================

async function loadAartiData(preferGitHub = false) {
  if (activeAartiData && activeAartiData.length > 0 && !preferGitHub) {
    renderAartiSection();
    return activeAartiData;
  }

  const { token } = getGitHubCredentials();
  const dataPrefix = getLangDataPrefix();
  if (preferGitHub && isValidGitHubTokenFormat(token)) {
    try {
      let aartiFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, `${dataPrefix}aarti_data.enc`).catch(() => null);
      if (!aartiFile) aartiFile = await fetchGitHubFile(`data/${dataPrefix}aarti_data.enc`).catch(() => null);
      if (!aartiFile && activeLang === "mr") aartiFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, "aarti_data.enc").catch(() => null);
      if (!aartiFile && activeLang === "mr") aartiFile = await fetchGitHubFile("data/aarti_data.enc").catch(() => null);
      if (aartiFile && aartiFile.content) {
        const encBytes = base64ToUint8Array(aartiFile.content);
        const decJson = await decryptPayload(encBytes);
        activeAartiData = JSON.parse(decJson);
        renderAartiSection();
        return activeAartiData;
      }
    } catch (e) {
      console.warn("GitHub वरून आरती डेटा लोड करताना अडचण:", e);
    }
  }

  try {
    const encData = await fetchDashboardDataFile("aarti_data.enc", "enc");
    if (encData) {
      activeAartiData = encData;
      renderAartiSection();
      return activeAartiData;
    }
  } catch (e) {
    console.warn("v2 aarti_data.enc लोड करताना अडचण:", e);
  }

  if (activeLang === "mr") {
    try {
      const jsonData = await fetchDashboardDataFile("aarti_data.json", "json");
      if (jsonData) {
        activeAartiData = jsonData;
        renderAartiSection();
        return activeAartiData;
      }
    } catch (e) {
      console.warn("स्थानिक aarti_data.json लोड करताना अडचण:", e);
    }
  }

  activeAartiData = [];
  renderAartiSection();
  return activeAartiData;
}

function renderAartiSection() {
  if (!activeAartiData) activeAartiData = [];

  // १. आकडेवारी बॅजेस अपडेट करा
  const badge = document.getElementById("aartiCountBadge");
  if (badge) badge.textContent = toMarathiDigits(activeAartiData.length);

  const headerCount = document.getElementById("aartiHeaderCount");
  if (headerCount) {
    headerCount.textContent = uiStr(
      `(एकूण ${toMarathiDigits(activeAartiData.length)} आरत्या)`,
      `(${activeAartiData.length} Total)`,
      `(कुल ${toMarathiDigits(activeAartiData.length)} आरती)`
    );
  }

  const lblAarti = document.getElementById("lblAartiVersion");
  if (lblAarti) lblAarti.textContent = toMarathiDigits(activeVersionConfig.aarti_version || 1);

  // २. वर्गवारी फिल्टर्स रेंडर करा
  const defaultCats = activeLang === "en"
    ? ["सर्व", "Ganpati", "Shankar", "Devi", "Vitthal", "Datt", "Maruti", "Other", "Prarthana"]
    : activeLang === "hi"
      ? ["सर्व", "गणेश", "शंकर", "देवी", "विट्ठल", "दत्त", "मारुति", "अन्य", "प्रार्थना"]
      : ["सर्व", "गणपती", "शंकर", "देवी", "विठ्ठल", "दत्त", "मारुती", "इतर", "प्रार्थना"];
  const catSet = new Set(defaultCats);
  activeAartiData.forEach(a => {
    if (a.category && a.category.trim()) catSet.add(a.category.trim());
  });
  renderAartiCategories(Array.from(catSet));

  // ३. आरत्यांचे कार्ड्स रेंडर करा
  renderAartiCards();
}

function renderAartiCategories(categories) {
  const container = document.getElementById("aartiCategoryFilterContainer");
  if (!container) return;
  container.innerHTML = "";

  categories.forEach(cat => {
    const isSelected = activeAartiCategory === cat;
    const btn = document.createElement("button");
    btn.className = `px-3.5 py-1.5 text-xs font-bold rounded-xl transition whitespace-nowrap cursor-pointer ${
      isSelected
        ? "bg-gradient-to-r from-orange-600 to-amber-600 text-white shadow-sm"
        : "bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200"
    }`;
    btn.textContent = cat === "सर्व" ? uiStr("सर्व", "All", "सभी") : cat;
    btn.onclick = () => {
      activeAartiCategory = cat;
      renderAartiCategories(categories);
      renderAartiCards();
    };
    container.appendChild(btn);
  });
}

function renderAartiCards() {
  const container = document.getElementById("aartiCardsGrid");
  if (!container) return;
  container.innerHTML = "";

  const query = (aartiSearchQuery || "").trim().toLowerCase();
  const filtered = activeAartiData.filter(item => {
    const matchesCat = activeAartiCategory === "सर्व" || item.category === activeAartiCategory;
    const matchesQ = !query ||
      (item.title && item.title.toLowerCase().includes(query)) ||
      (item.deity && item.deity.toLowerCase().includes(query)) ||
      (item.lyrics && item.lyrics.toLowerCase().includes(query));
    return matchesCat && matchesQ;
  });

  if (filtered.length === 0) {
    container.innerHTML = `
      <div class="col-span-full py-12 text-center text-slate-400 bg-white rounded-2xl border border-dashed border-slate-300">
        <span class="text-3xl">🪔</span>
        <p class="text-sm font-semibold mt-2">${uiStr("कोणतीही आरती आढळली नाही.", "No Aarti found.", "कोई आरती नहीं मिली।")}</p>
        <p class="text-xs text-slate-400 mt-1">${uiStr("नवीन आरती जोडण्यासाठी वरील \"+ नवीन आरती जोडा\" बटण दाबा.", "Click \"+ Add New Aarti\" above to add a new Aarti.", "नई आरती जोड़ने के लिए ऊपर \"+ नई आरती जोड़ें\" बटन दबाएं।")}</p>
      </div>
    `;
    return;
  }

  filtered.forEach(item => {
    const card = document.createElement("div");
    card.className = "bg-white rounded-2xl border border-slate-200 p-4 shadow-sm hover:shadow-md transition flex flex-col justify-between";

    const lyricsSnippet = (item.lyrics || "").split("\n").filter(l => l.trim()).slice(0, 3).join("\n");

    card.innerHTML = `
      <div>
        <div class="flex items-start justify-between gap-2">
          <div class="flex items-center gap-2.5">
            <span class="text-2xl">${item.emoji || "🪔"}</span>
            <div>
              <h3 class="font-bold text-slate-800 text-sm leading-tight">${item.title}</h3>
              <p class="text-xs text-orange-600 font-semibold mt-0.5">${item.deity || uiStr("देवता", "Deity", "देवता")}</p>
            </div>
          </div>
          <span class="text-[11px] font-bold px-2.5 py-0.5 rounded-full bg-orange-50 text-orange-700 border border-orange-200 whitespace-nowrap">
            ${item.category || uiStr("इतर", "Other", "अन्य")}
          </span>
        </div>

        <p class="text-xs text-slate-500 italic mt-2.5 line-clamp-1 border-b border-slate-100 pb-1.5 font-medium">
          ${item.firstLine || "..."}
        </p>

        <div class="mt-2 text-xs text-slate-600 whitespace-pre-line leading-relaxed font-normal bg-slate-50 p-2.5 rounded-xl border border-slate-100 max-h-24 overflow-hidden text-ellipsis">
          ${lyricsSnippet}...
        </div>
      </div>

      <div class="flex items-center justify-end gap-2 mt-4 pt-3 border-t border-slate-100">
        <button class="btn-edit-aarti px-3 py-1.5 text-xs font-bold rounded-lg bg-orange-50 hover:bg-orange-100 text-orange-700 transition flex items-center gap-1 cursor-pointer">
          <span>✏️</span>
          <span>${uiStr("संपादित करा", "Edit", "संपादित करें")}</span>
        </button>
        <button class="btn-delete-aarti px-3 py-1.5 text-xs font-bold rounded-lg bg-red-50 hover:bg-red-100 text-red-600 transition flex items-center gap-1 cursor-pointer">
          <span>🗑️</span>
          <span>${uiStr("हटवा", "Delete", "हटाएं")}</span>
        </button>
      </div>
    `;

    // Event listeners
    card.querySelector(".btn-edit-aarti").onclick = () => openAartiModal(item);
    card.querySelector(".btn-delete-aarti").onclick = () => deleteAarti(item.id);

    container.appendChild(card);
  });
}

function openAartiModal(item = null) {
  const modal = document.getElementById("aartiEditModal");
  if (!modal) return;

  editingAartiId = item ? item.id : null;

  const titleEl = document.getElementById("aartiModalTitle");
  const emojiPreview = document.getElementById("aartiModalEmojiPreview");
  const inputEmoji = document.getElementById("aartiInputEmoji");
  const inputCategory = document.getElementById("aartiInputCategory");
  const inputCategoryCustom = document.getElementById("aartiInputCategoryCustom");
  const inputTitle = document.getElementById("aartiInputTitle");
  const inputDeity = document.getElementById("aartiInputDeity");
  const inputFirstLine = document.getElementById("aartiInputFirstLine");
  const inputLyrics = document.getElementById("aartiInputLyrics");

  const validOptionVals = inputCategory
    ? Array.from(inputCategory.options).map(o => o.value).filter(v => v && v !== "__custom__")
    : [];

  if (item) {
    if (titleEl) titleEl.textContent = uiStr("आरती संपादन करा", "Edit Aarti", "आरती संपादित करें");
    if (emojiPreview) emojiPreview.textContent = item.emoji || "🪔";
    if (inputEmoji) inputEmoji.value = item.emoji || "🪔";

    if (validOptionVals.includes(item.category)) {
      if (inputCategory) inputCategory.value = item.category;
      if (inputCategoryCustom) {
        inputCategoryCustom.classList.add("hidden");
        inputCategoryCustom.value = "";
      }
    } else {
      if (inputCategory) inputCategory.value = "__custom__";
      if (inputCategoryCustom) {
        inputCategoryCustom.classList.remove("hidden");
        inputCategoryCustom.value = item.category || "";
      }
    }

    if (inputTitle) inputTitle.value = item.title || "";
    if (inputDeity) inputDeity.value = item.deity || "";
    if (inputFirstLine) inputFirstLine.value = item.firstLine || "";
    if (inputLyrics) inputLyrics.value = item.lyrics || "";
  } else {
    if (titleEl) titleEl.textContent = uiStr("नवीन आरती जोडा", "Add New Aarti", "नई आरती जोड़ें");
    if (emojiPreview) emojiPreview.textContent = "🪔";
    if (inputEmoji) inputEmoji.value = "🪔";
    if (inputCategory && validOptionVals.length > 0) inputCategory.value = validOptionVals[0];
    if (inputCategoryCustom) {
      inputCategoryCustom.classList.add("hidden");
      inputCategoryCustom.value = "";
    }
    if (inputTitle) inputTitle.value = "";
    if (inputDeity) inputDeity.value = "";
    if (inputFirstLine) inputFirstLine.value = "";
    if (inputLyrics) inputLyrics.value = "";
  }

  modal.classList.remove("hidden");
  if (inputTitle) inputTitle.focus();
}

function closeAartiModal() {
  const modal = document.getElementById("aartiEditModal");
  if (modal) modal.classList.add("hidden");
  editingAartiId = null;
}

function saveAartiFromModal() {
  const inputEmoji = document.getElementById("aartiInputEmoji");
  const inputCategory = document.getElementById("aartiInputCategory");
  const inputCategoryCustom = document.getElementById("aartiInputCategoryCustom");
  const inputTitle = document.getElementById("aartiInputTitle");
  const inputDeity = document.getElementById("aartiInputDeity");
  const inputFirstLine = document.getElementById("aartiInputFirstLine");
  const inputLyrics = document.getElementById("aartiInputLyrics");

  const title = (inputTitle ? inputTitle.value : "").trim();
  const deity = (inputDeity ? inputDeity.value : "").trim();
  const lyrics = (inputLyrics ? inputLyrics.value : "").trim();
  const emoji = (inputEmoji ? inputEmoji.value : "").trim() || "🪔";

  const fallbackCat = uiStr("इतर", "Other", "अन्य");
  let category = inputCategory ? inputCategory.value : fallbackCat;
  if (category === "__custom__") {
    category = (inputCategoryCustom ? inputCategoryCustom.value : "").trim() || fallbackCat;
  }

  if (!title) {
    alert(uiStr("कृपया आरतीचे शीर्षक प्रविष्ट करा!", "Please enter the Aarti title!", "कृपया आरती का शीर्षक दर्ज करें!"));
    if (inputTitle) inputTitle.focus();
    return;
  }

  if (!lyrics) {
    alert(uiStr("कृपया आरतीचे शब्द (Lyrics) प्रविष्ट करा!", "Please enter the Aarti lyrics!", "कृपया आरती के बोल (Lyrics) दर्ज करें!"));
    if (inputLyrics) inputLyrics.focus();
    return;
  }

  let firstLine = (inputFirstLine ? inputFirstLine.value : "").trim();
  if (!firstLine) {
    const lines = lyrics.split("\n").filter(l => l.trim());
    firstLine = lines.length > 0 ? (lines[0].length > 40 ? lines[0].substring(0, 40) + "..." : lines[0]) : "";
  }

  if (editingAartiId) {
    const idx = activeAartiData.findIndex(a => a.id === editingAartiId);
    if (idx !== -1) {
      activeAartiData[idx] = {
        id: editingAartiId,
        title,
        deity,
        category,
        emoji,
        firstLine,
        lyrics
      };
    }
  } else {
    const newId = `aarti_${Date.now()}`;
    activeAartiData.push({
      id: newId,
      title,
      deity,
      category,
      emoji,
      firstLine,
      lyrics
    });
  }

  hasAartiChanges = true;
  setHasUnsavedChanges(true);
  closeAartiModal();
  renderAartiSection();
  showAlert(uiStr(
    `✓ '${title}' आरती सेव्ह झाली! बदल थेट ॲपमध्ये पाठवण्यासाठी वरचे '🚀 लाईव्ह पब्लिश करा' दाबा.`,
    `✓ Saved '${title}'! Click '🚀 Publish Live' above to push changes to the app.`,
    `✓ '${title}' आरती सेव हो गई! ऐप में भेजने के लिए ऊपर '🚀 लाइव पब्लिश करें' दबाएं।`
  ), "green");
}

function deleteAarti(id) {
  const item = activeAartiData.find(a => a.id === id);
  if (!item) return;

  if (!confirm(uiStr(
    `तुम्हाला '${item.title}' ही आरती नक्की काढून टाकायची आहे का?`,
    `Are you sure you want to delete '${item.title}'?`,
    `क्या आप वाकई '${item.title}' आरती हटाना चाहते हैं?`
  ))) {
    return;
  }

  activeAartiData = activeAartiData.filter(a => a.id !== id);
  hasAartiChanges = true;
  setHasUnsavedChanges(true);
  renderAartiSection();
  showAlert(uiStr(
    `✓ '${item.title}' आरती काढून टाकली आहे. पब्लिश करण्यासाठी वरचे '🚀 लाईव्ह पब्लिश करा' दाबा.`,
    `✓ Deleted '${item.title}'. Click '🚀 Publish Live' above to update the app.`,
    `✓ '${item.title}' आरती हटा दी गई है। पब्लिश करने के लिए ऊपर '🚀 लाइव पब्लिश करें' दबाएं।`
  ), "orange");
}

// १६.५ पंचांग विशेष व्यवस्थापन व स्वतंत्र विवाह मुहूर्त (विवाह मुहूर्त, चतुर्थी, एकादशी, शासकीय सुट्ट्या)
function escapeExtrasHtml(str) {
  return String(str || "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function availableYearsOrFallback(list) {
  if (!Array.isArray(list) || list.length === 0) return 2026;
  return list.includes(currentYear) ? currentYear : list[0];
}

function getExtrasAvailableYears() {
  return getActiveYearsList();
}

function createDefaultVivahObject(year, lang = activeLang) {
  return {
    year: Number(year),
    vivahMuhurtas: [],
    chaturmasNotice: {
      title: getLangMeta(lang).chaturmasTitle,
      period: "",
      description: ""
    }
  };
}

function normalizeVivahObject(obj, year) {
  const base = createDefaultVivahObject(year);
  if (!obj || typeof obj !== "object") return base;
  return {
    year: Number(obj.year || year),
    vivahMuhurtas: Array.isArray(obj.vivahMuhurtas) ? obj.vivahMuhurtas : [],
    chaturmasNotice: obj.chaturmasNotice && typeof obj.chaturmasNotice === "object"
      ? {
          title: obj.chaturmasNotice.title || base.chaturmasNotice.title,
          period: obj.chaturmasNotice.period || "",
          description: obj.chaturmasNotice.description || ""
        }
      : base.chaturmasNotice
  };
}

async function loadSectionFileForYear({ cacheObj, changedMap, storagePrefix, filePrefix, arrayKey, year, preferGitHub }) {
  if (!preferGitHub && cacheObj[year]) {
    return cacheObj[year];
  }

  if (!preferGitHub) {
    try {
      const draft = localStorage.getItem(lsKey(`draft_${storagePrefix}_${year}`));
      if (draft && getHasUnsavedChanges()) {
        const parsedDraft = JSON.parse(draft);
        const normalized = { year: Number(year), [arrayKey]: Array.isArray(parsedDraft?.[arrayKey]) ? parsedDraft[arrayKey] : [] };
        cacheObj[year] = normalized;
        changedMap[year] = true;
        return normalized;
      }
      const stored = sessionStorage.getItem(ssKey(`${storagePrefix}_${year}`));
      if (stored) {
        const parsedStored = JSON.parse(stored);
        const normalized = { year: Number(year), [arrayKey]: Array.isArray(parsedStored?.[arrayKey]) ? parsedStored[arrayKey] : [] };
        cacheObj[year] = normalized;
        return normalized;
      }
    } catch (_) {}
  }

  const { token } = getGitHubCredentials();
  const dataPrefix = getLangDataPrefix();
  if (preferGitHub && isValidGitHubTokenFormat(token)) {
    try {
      let ghFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, `${dataPrefix}${filePrefix}_${year}.enc`).catch(() => null);
      if (!ghFile) ghFile = await fetchGitHubFile(`data/${dataPrefix}${filePrefix}_${year}.enc`).catch(() => null);
      if (!ghFile && activeLang === "mr") ghFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, `${filePrefix}_${year}.enc`).catch(() => null);
      if (!ghFile && activeLang === "mr") ghFile = await fetchGitHubFile(`data/${filePrefix}_${year}.enc`).catch(() => null);
      if (ghFile && ghFile.content) {
        const decJson = await decryptPayload(base64ToUint8Array(ghFile.content));
        const parsed = JSON.parse(decJson);
        const normalized = { year: Number(year), [arrayKey]: Array.isArray(parsed?.[arrayKey]) ? parsed[arrayKey] : [] };
        cacheObj[year] = normalized;
        try { sessionStorage.setItem(ssKey(`${storagePrefix}_${year}`), JSON.stringify(normalized)); } catch (_) {}
        return normalized;
      }
    } catch (e) {
      console.warn(`GitHub वरून ${filePrefix}_${year}.enc लोड करताना अडचण:`, e);
    }
  }

  try {
    const parsed = await fetchDashboardDataFile(`${filePrefix}_${year}.enc`, "enc");
    if (parsed) {
      const normalized = { year: Number(year), [arrayKey]: Array.isArray(parsed?.[arrayKey]) ? parsed[arrayKey] : [] };
      cacheObj[year] = normalized;
      try { sessionStorage.setItem(ssKey(`${storagePrefix}_${year}`), JSON.stringify(normalized)); } catch (_) {}
      return normalized;
    }
  } catch (e) {
    console.warn(`${filePrefix}_${year}.enc लोड करताना अडचण:`, e);
  }

  if (activeLang === "mr") {
    try {
      const res = await fetch(`../data/${filePrefix}_${year}.json?t=${Date.now()}`);
      if (res.ok) {
        const parsed = await res.json();
        const normalized = { year: Number(year), [arrayKey]: Array.isArray(parsed?.[arrayKey]) ? parsed[arrayKey] : [] };
        cacheObj[year] = normalized;
        try { sessionStorage.setItem(ssKey(`${storagePrefix}_${year}`), JSON.stringify(normalized)); } catch (_) {}
        return normalized;
      }
    } catch (_) {}
  }

  const fallback = { year: Number(year), [arrayKey]: [] };
  cacheObj[year] = fallback;
  return fallback;
}

function loadChaturthiForYear(year, preferGitHub = false) {
  return loadSectionFileForYear({
    cacheObj: chaturthiCache,
    changedMap: chaturthiChangedYears,
    storagePrefix: "chaturthi",
    filePrefix: "chaturthi",
    arrayKey: "sankashtiTimings",
    year,
    preferGitHub
  });
}

function loadEkadashiForYear(year, preferGitHub = false) {
  return loadSectionFileForYear({
    cacheObj: ekadashiCache,
    changedMap: ekadashiChangedYears,
    storagePrefix: "ekadashi",
    filePrefix: "ekadashi",
    arrayKey: "ekadashiList",
    year,
    preferGitHub
  });
}

function loadGovtHolidaysForYear(year, preferGitHub = false) {
  return loadSectionFileForYear({
    cacheObj: govtHolidaysCache,
    changedMap: govtHolidaysChangedYears,
    storagePrefix: "govt_holidays",
    filePrefix: "govt_holidays",
    arrayKey: "govtHolidays",
    year,
    preferGitHub
  });
}

async function loadVivahMuhurtForYear(year, preferGitHub = false) {
  if (!preferGitHub && vivahMuhurtCache[year]) {
    return vivahMuhurtCache[year];
  }

  if (!preferGitHub) {
    try {
      const draft = localStorage.getItem(lsKey(`draft_vivah_${year}`));
      if (draft && getHasUnsavedChanges()) {
        const parsedDraft = normalizeVivahObject(JSON.parse(draft), year);
        vivahMuhurtCache[year] = parsedDraft;
        vivahChangedYears[year] = true;
        return parsedDraft;
      }
      const stored = sessionStorage.getItem(ssKey(`vivah_${year}`));
      if (stored) {
        const parsedStored = normalizeVivahObject(JSON.parse(stored), year);
        vivahMuhurtCache[year] = parsedStored;
        return parsedStored;
      }
    } catch (_) {}
  }

  const { token } = getGitHubCredentials();
  const dataPrefix = getLangDataPrefix();
  if (preferGitHub && isValidGitHubTokenFormat(token)) {
    try {
      let vivahFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, `${dataPrefix}vivah_muhurt_${year}.enc`).catch(() => null);
      if (!vivahFile) vivahFile = await fetchGitHubFile(`data/${dataPrefix}vivah_muhurt_${year}.enc`).catch(() => null);
      if (!vivahFile && activeLang === "mr") vivahFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, `vivah_muhurt_${year}.enc`).catch(() => null);
      if (!vivahFile && activeLang === "mr") vivahFile = await fetchGitHubFile(`data/vivah_muhurt_${year}.enc`).catch(() => null);
      if (vivahFile && vivahFile.content) {
        const encBytes = base64ToUint8Array(vivahFile.content);
        const decJson = await decryptPayload(encBytes);
        const parsed = normalizeVivahObject(JSON.parse(decJson), year);
        vivahMuhurtCache[year] = parsed;
        try { sessionStorage.setItem(ssKey(`vivah_${year}`), JSON.stringify(parsed)); } catch (_) {}
        return parsed;
      }
    } catch (e) {
      console.warn(`GitHub वरून ${year} विवाह मुहूर्त लोड करताना अडचण:`, e);
    }
  }

  try {
    const parsedRaw = await fetchDashboardDataFile(`vivah_muhurt_${year}.enc`, "enc");
    if (parsedRaw) {
      const parsed = normalizeVivahObject(parsedRaw, year);
      vivahMuhurtCache[year] = parsed;
      try { sessionStorage.setItem(ssKey(`vivah_${year}`), JSON.stringify(parsed)); } catch (_) {}
      return parsed;
    }
  } catch (e) {
    console.warn(`vivah_muhurt_${year}.enc लोड करताना अडचण:`, e);
  }

  if (activeLang === "mr") {
    try {
      const res = await fetch(`../data/vivah_muhurt_${year}.json?t=${Date.now()}`);
      if (res.ok) {
        const parsed = normalizeVivahObject(await res.json(), year);
        vivahMuhurtCache[year] = parsed;
        try { sessionStorage.setItem(ssKey(`vivah_${year}`), JSON.stringify(parsed)); } catch (_) {}
        return parsed;
      }
    } catch (_) {}
  }

  const fallback = createDefaultVivahObject(year);
  vivahMuhurtCache[year] = fallback;
  return fallback;
}

function getActiveVivahData() {
  if (!vivahMuhurtCache[extrasCurrentYear]) {
    vivahMuhurtCache[extrasCurrentYear] = createDefaultVivahObject(extrasCurrentYear);
  }
  return vivahMuhurtCache[extrasCurrentYear];
}

function getActiveChaturthiData() {
  if (!chaturthiCache[extrasCurrentYear]) {
    chaturthiCache[extrasCurrentYear] = { year: Number(extrasCurrentYear), sankashtiTimings: [] };
  }
  return chaturthiCache[extrasCurrentYear];
}

function getActiveEkadashiData() {
  if (!ekadashiCache[extrasCurrentYear]) {
    ekadashiCache[extrasCurrentYear] = { year: Number(extrasCurrentYear), ekadashiList: [] };
  }
  return ekadashiCache[extrasCurrentYear];
}

function getActiveGovtHolidaysData() {
  if (!govtHolidaysCache[extrasCurrentYear]) {
    govtHolidaysCache[extrasCurrentYear] = { year: Number(extrasCurrentYear), govtHolidays: [] };
  }
  return govtHolidaysCache[extrasCurrentYear];
}

function saveVivahDraft(year) {
  const data = vivahMuhurtCache[year];
  if (!data) return;
  vivahChangedYears[year] = true;
  try {
    const jsonStr = JSON.stringify(data);
    localStorage.setItem(lsKey(`draft_vivah_${year}`), jsonStr);
    sessionStorage.setItem(ssKey(`vivah_${year}`), jsonStr);
  } catch (_) {}
  setHasUnsavedChanges(true);
}

function saveChaturthiDraft(year) {
  const data = chaturthiCache[year];
  if (!data) return;
  chaturthiChangedYears[year] = true;
  try {
    const jsonStr = JSON.stringify(data);
    localStorage.setItem(lsKey(`draft_chaturthi_${year}`), jsonStr);
    sessionStorage.setItem(ssKey(`chaturthi_${year}`), jsonStr);
  } catch (_) {}
  setHasUnsavedChanges(true);
}

function saveEkadashiDraft(year) {
  const data = ekadashiCache[year];
  if (!data) return;
  ekadashiChangedYears[year] = true;
  try {
    const jsonStr = JSON.stringify(data);
    localStorage.setItem(lsKey(`draft_ekadashi_${year}`), jsonStr);
    sessionStorage.setItem(ssKey(`ekadashi_${year}`), jsonStr);
  } catch (_) {}
  setHasUnsavedChanges(true);
}

function saveGovtHolidaysDraft(year) {
  const data = govtHolidaysCache[year];
  if (!data) return;
  govtHolidaysChangedYears[year] = true;
  try {
    const jsonStr = JSON.stringify(data);
    localStorage.setItem(lsKey(`draft_govt_holidays_${year}`), jsonStr);
    sessionStorage.setItem(ssKey(`govt_holidays_${year}`), jsonStr);
  } catch (_) {}
  setHasUnsavedChanges(true);
}

function getDaysInMonth(year, month1To12) {
  return new Date(Number(year), Number(month1To12), 0).getDate();
}

function parseMarathiNumberToken(str) {
  const normalized = normalizePinInput(str).replace(/[^0-9]/g, "");
  const n = parseInt(normalized, 10);
  return Number.isNaN(n) ? null : n;
}

function detectVivahMonthIndex(monthStr) {
  if (!monthStr) return 1;
  const s = String(monthStr).toLowerCase();
  for (const langCode of SUPPORTED_LANGS) {
    const arr = LANGUAGE_META[langCode].months;
    for (let i = 0; i < arr.length; i++) {
      if (s.includes(arr[i].toLowerCase())) return i + 1;
    }
  }
  return 1;
}

function parseMarathiDateParts(dateStr, defaultYear) {
  const fallbackYr = Number(defaultYear) || 2026;
  if (!dateStr) return { day: 1, month: 1, year: fallbackYr };
  const parts = String(dateStr).trim().split(/\s+/);
  const day = parseMarathiNumberToken(parts[0]) || 1;
  const month = detectVivahMonthIndex(parts[1] || "");
  const year = parseMarathiNumberToken(parts[2]) || fallbackYr;
  return { day, month, year };
}

function parseMarathiDateToSortableInt(dateStr) {
  const { day, month, year } = parseMarathiDateParts(dateStr, 2026);
  return year * 10000 + month * 100 + day;
}

function syncSingleExtraDatePicker(prefix, { rebuildDays = false } = {}) {
  const mSel = document.getElementById(`extra${prefix}MonthSelect`);
  const dSel = document.getElementById(`extra${prefix}DateSelect`);
  const ySel = document.getElementById(`extra${prefix}YearSelect`);
  const inpDate = document.getElementById(`extra${prefix}Date`);
  const inpDay = document.getElementById(`extra${prefix}Day`);

  const yr = parseInt(ySel?.value || String(extrasCurrentYear), 10) || extrasCurrentYear;
  const monthIdx = parseInt(mSel?.value || "1", 10) || 1;
  const maxDays = getDaysInMonth(yr, monthIdx);

  let dayNum = parseInt(dSel?.value || "1", 10) || 1;
  if (dayNum > maxDays) dayNum = maxDays;
  if (dayNum < 1) dayNum = 1;

  if (rebuildDays && dSel) {
    dSel.innerHTML = "";
    for (let d = 1; d <= maxDays; d++) {
      const opt = document.createElement("option");
      opt.value = String(d);
      opt.textContent = toMarathiDigits(d);
      dSel.appendChild(opt);
    }
    dSel.value = String(dayNum);
  }

  const formattedDate = `${toMarathiDigits(dayNum)} ${getActiveMonths()[monthIdx - 1]} ${toMarathiDigits(yr)}`;
  const dt = new Date(yr, monthIdx - 1, dayNum);
  const weekday = getActiveWeekdays()[dt.getDay()];

  if (inpDate) inpDate.value = formattedDate;
  if (inpDay) inpDay.value = weekday;

  if (prefix === "Chaturthi") {
    const chkSank = document.getElementById("extraChaturthiIsSankashti");
    const chkAng = document.getElementById("extraChaturthiIsAngarki");
    const inpType = document.getElementById("extraChaturthiType");
    const isTue = dt.getDay() === 2;
    if (chkSank && chkSank.checked) {
      if (chkAng) chkAng.checked = isTue;
      if (inpType) {
        const curT = inpType.value.trim();
        if (isTue && (!curT || curT === "संकष्टी चतुर्थी")) {
          inpType.value = "अंगारकी संकष्टी चतुर्थी";
        } else if (!isTue && curT === "अंगारकी संकष्टी चतुर्थी") {
          inpType.value = "संकष्टी चतुर्थी";
        }
      }
    } else if (!isTue && chkAng) {
      chkAng.checked = false;
    }
  }
}

function initSingleExtraDatePicker(prefix, dateStr, defaultYear) {
  const mSel = document.getElementById(`extra${prefix}MonthSelect`);
  const dSel = document.getElementById(`extra${prefix}DateSelect`);
  const ySel = document.getElementById(`extra${prefix}YearSelect`);

  const { day, month, year } = parseMarathiDateParts(dateStr, defaultYear);
  const yearChoices = Array.from(new Set([Number(defaultYear), Number(defaultYear) + 1, Number(year)])).sort((a, b) => a - b);

  if (ySel) {
    ySel.innerHTML = "";
    yearChoices.forEach(y => {
      const opt = document.createElement("option");
      opt.value = String(y);
      opt.textContent = toMarathiDigits(y);
      ySel.appendChild(opt);
    });
    ySel.value = String(year);
  }
  if (mSel) mSel.value = String(month);

  const maxDays = getDaysInMonth(year, month);
  const clampedDay = Math.min(Math.max(day, 1), maxDays);
  if (dSel) {
    dSel.innerHTML = "";
    for (let d = 1; d <= maxDays; d++) {
      const opt = document.createElement("option");
      opt.value = String(d);
      opt.textContent = toMarathiDigits(d);
      dSel.appendChild(opt);
    }
    dSel.value = String(clampedDay);
  }

  syncSingleExtraDatePicker(prefix, { rebuildDays: false });
}

function parseDatesDisplayToSet(datesStr, maxDays) {
  const result = new Set();
  if (!datesStr) return result;
  String(datesStr).split(/[,\s]+/).forEach(tok => {
    const n = parseMarathiNumberToken(tok);
    if (n && n >= 1 && n <= maxDays) {
      result.add(n);
    }
  });
  return result;
}

function formatSelectedVivahDates(daySet) {
  return Array.from(daySet)
    .sort((a, b) => a - b)
    .map(d => toMarathiDigits(d))
    .join(", ");
}

function syncVivahMonthAndDatePickerUI(preserveTextInput = false) {
  const selMonth = document.getElementById("extraVivahMonthSelect");
  const previewEl = document.getElementById("extraVivahMonthPreview");
  const hiddenMonth = document.getElementById("extraVivahMonth");
  const daysInfo = document.getElementById("extraVivahMonthDaysInfo");
  const quickSel = document.getElementById("extraVivahQuickDateSelect");
  const grid = document.getElementById("extraVivahDatesGrid");
  const txtDates = document.getElementById("extraVivahDates");

  const monthIdx = parseInt(selMonth?.value || "1", 10) || 1;
  const yr = Number(extrasCurrentYear) || 2026;
  const maxDays = getDaysInMonth(yr, monthIdx);
  const fullMonthLabel = `${getActiveMonths()[monthIdx - 1]} ${toMarathiDigits(yr)}`;

  if (previewEl) previewEl.textContent = fullMonthLabel;
  if (hiddenMonth) hiddenMonth.value = fullMonthLabel;
  if (daysInfo) daysInfo.textContent = uiStr(`(१ ते ${toMarathiDigits(maxDays)})`, `(1 to ${maxDays})`, `(१ से ${toMarathiDigits(maxDays)})`);

  Array.from(vivahSelectedDaysSet).forEach(d => {
    if (d < 1 || d > maxDays) vivahSelectedDaysSet.delete(d);
  });

  if (!preserveTextInput && txtDates) {
    txtDates.value = formatSelectedVivahDates(vivahSelectedDaysSet);
  }

  if (quickSel) {
    quickSel.innerHTML = `<option value="">${uiStr(
      `+ तारीख जोडा / काढा (${toMarathiDigits(vivahSelectedDaysSet.size)} निवडल्या)`,
      `+ Add / Remove date (${vivahSelectedDaysSet.size} selected)`,
      `+ तिथि जोड़ें / हटाएं (${toMarathiDigits(vivahSelectedDaysSet.size)} चयनित)`
    )}</option>`;
    for (let d = 1; d <= maxDays; d++) {
      const opt = document.createElement("option");
      opt.value = String(d);
      opt.textContent = `${vivahSelectedDaysSet.has(d) ? "✓ " : ""}${toMarathiDigits(d)}`;
      quickSel.appendChild(opt);
    }
    quickSel.value = "";
  }

  if (grid) {
    grid.innerHTML = "";
    for (let d = 1; d <= maxDays; d++) {
      const isSelected = vivahSelectedDaysSet.has(d);
      const btn = document.createElement("button");
      btn.type = "button";
      btn.textContent = toMarathiDigits(d);
      btn.className = isSelected
        ? "py-1.5 rounded-lg text-xs font-extrabold bg-teal-700 text-white border border-teal-800 shadow-sm transition cursor-pointer"
        : "py-1.5 rounded-lg text-xs font-bold bg-white hover:bg-amber-100 text-slate-700 border border-slate-300 transition cursor-pointer";
      btn.onclick = () => {
        if (vivahSelectedDaysSet.has(d)) vivahSelectedDaysSet.delete(d);
        else vivahSelectedDaysSet.add(d);
        syncVivahMonthAndDatePickerUI(false);
      };
      grid.appendChild(btn);
    }
  }
}

function renderExtrasSection() {
  const vivahData = getActiveVivahData();
  const chaturthiData = getActiveChaturthiData();
  const ekadashiData = getActiveEkadashiData();
  const govtData = getActiveGovtHolidaysData();

  const availableYears = getExtrasAvailableYears();
  if (!availableYears.includes(extrasCurrentYear)) {
    extrasCurrentYear = availableYears[0];
  }
  const selYear = document.getElementById("selExtrasYear");
  if (selYear) {
    const yearOptLabel = (y) => uiStr(`वर्ष ${toMarathiDigits(y)}`, String(y), `वर्ष ${toMarathiDigits(y)}`);
    const currentOpts = Array.from(selYear.options).map(o => parseInt(o.value, 10));
    const needsRebuild = currentOpts.length !== availableYears.length ||
      availableYears.some((y, idx) => currentOpts[idx] !== y);
    if (needsRebuild) {
      selYear.innerHTML = "";
      availableYears.forEach(y => {
        const opt = document.createElement("option");
        opt.value = String(y);
        opt.textContent = yearOptLabel(y);
        selYear.appendChild(opt);
      });
    } else {
      Array.from(selYear.options).forEach(opt => {
        const y = parseInt(opt.value, 10);
        if (y) opt.textContent = yearOptLabel(y);
      });
    }
    selYear.value = String(extrasCurrentYear);
  }

  const vivahLen = vivahData.vivahMuhurtas.length;
  const chaturthiLen = chaturthiData.sankashtiTimings.length;
  const ekadashiLen = ekadashiData.ekadashiList.length;
  const holidayLen = govtData.govtHolidays.length;
  const totalLen = vivahLen + chaturthiLen + ekadashiLen + holidayLen;

  const badgeMain = document.getElementById("extrasCountBadge");
  if (badgeMain) badgeMain.textContent = toMarathiDigits(totalLen);
  const bV = document.getElementById("extrasCountVivah");
  if (bV) bV.textContent = toMarathiDigits(vivahLen);
  const bC = document.getElementById("extrasCountChaturthi");
  if (bC) bC.textContent = toMarathiDigits(chaturthiLen);
  const bE = document.getElementById("extrasCountEkadashi");
  if (bE) bE.textContent = toMarathiDigits(ekadashiLen);
  const bH = document.getElementById("extrasCountHolidays");
  if (bH) bH.textContent = toMarathiDigits(holidayLen);

  const tabMeta = {
    vivah: { btnId: "extrasSubTabVivah", badgeId: "extrasCountVivah", addLabel: uiStr("नवीन विवाह मुहूर्त जोडा", "Add New Vivah Muhurat", "नया विवाह मुहूर्त जोड़ें") },
    chaturthi: { btnId: "extrasSubTabChaturthi", badgeId: "extrasCountChaturthi", addLabel: uiStr("नवीन चतुर्थी जोडा", "Add New Chaturthi", "नई चतुर्थी जोड़ें") },
    ekadashi: { btnId: "extrasSubTabEkadashi", badgeId: "extrasCountEkadashi", addLabel: uiStr("नवीन एकादशी जोडा", "Add New Ekadashi", "नई एकादशी जोड़ें") },
    holidays: { btnId: "extrasSubTabHolidays", badgeId: "extrasCountHolidays", addLabel: uiStr("नवीन शासकीय सुट्टी जोडा", "Add New Govt Holiday", "नया सरकारी अवकाश जोड़ें") }
  };
  Object.entries(tabMeta).forEach(([key, meta]) => {
    const btn = document.getElementById(meta.btnId);
    const badge = document.getElementById(meta.badgeId);
    const active = extrasActiveSubTab === key;
    if (btn) {
      btn.className = active
        ? "px-4 py-2 text-xs sm:text-sm font-extrabold rounded-xl bg-teal-700 text-white shadow flex items-center gap-1.5 transition cursor-pointer whitespace-nowrap"
        : "px-4 py-2 text-xs sm:text-sm font-bold rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200 shadow-sm flex items-center gap-1.5 transition cursor-pointer whitespace-nowrap";
    }
    if (badge) {
      badge.className = active
        ? "bg-white/20 text-white text-[11px] px-1.5 py-0.5 rounded-full font-bold"
        : "bg-slate-200 text-slate-700 text-[11px] px-1.5 py-0.5 rounded-full font-bold";
    }
  });

  const addLbl = document.getElementById("btnAddNewExtraLabel");
  if (addLbl && tabMeta[extrasActiveSubTab]) {
    addLbl.textContent = tabMeta[extrasActiveSubTab].addLabel;
  }

  const chaturmasCard = document.getElementById("chaturmasEditorCard");
  if (chaturmasCard) {
    chaturmasCard.classList.toggle("hidden", extrasActiveSubTab !== "vivah");
    if (extrasActiveSubTab === "vivah") {
      const inpTitle = document.getElementById("inputChaturmasTitle");
      const inpPeriod = document.getElementById("inputChaturmasPeriod");
      const inpDesc = document.getElementById("inputChaturmasDesc");
      if (inpTitle) inpTitle.value = vivahData.chaturmasNotice?.title || "";
      if (inpPeriod) inpPeriod.value = vivahData.chaturmasNotice?.period || "";
      if (inpDesc) inpDesc.value = vivahData.chaturmasNotice?.description || "";
    }
  }

  renderExtrasList();
}

function renderExtrasList() {
  const container = document.getElementById("extrasListContainer");
  if (!container) return;
  container.innerHTML = "";

  const vivahData = getActiveVivahData();
  const chaturthiData = getActiveChaturthiData();
  const ekadashiData = getActiveEkadashiData();
  const govtData = getActiveGovtHolidaysData();
  const q = (extrasSearchQuery || "").trim().toLowerCase();

  let list = [];
  if (extrasActiveSubTab === "vivah") list = vivahData.vivahMuhurtas;
  else if (extrasActiveSubTab === "chaturthi") list = chaturthiData.sankashtiTimings;
  else if (extrasActiveSubTab === "ekadashi") list = ekadashiData.ekadashiList;
  else if (extrasActiveSubTab === "holidays") list = govtData.govtHolidays;

  const indexed = list.map((item, idx) => ({ item, idx })).filter(({ item }) => {
    if (!q) return true;
    return JSON.stringify(item).toLowerCase().includes(q);
  });

  if (indexed.length === 0) {
    container.innerHTML = `
      <div class="col-span-full py-12 text-center text-slate-400 bg-white rounded-2xl border border-dashed border-slate-300">
        <span class="text-3xl">📜</span>
        <p class="text-sm font-semibold mt-2">${uiStr(
          `वर्ष ${toMarathiDigits(extrasCurrentYear)} साठी कोणतीही नोंद आढळली नाही.`,
          `No entries found for year ${extrasCurrentYear}.`,
          `वर्ष ${toMarathiDigits(extrasCurrentYear)} के लिए कोई प्रविष्टि नहीं मिली।`
        )}</p>
        <p class="text-xs text-slate-400 mt-1">${uiStr(
          "नवीन नोंद जोडण्यासाठी वरील '➕' बटण दाबा.",
          "Click the '➕' button above to add a new entry.",
          "नई प्रविष्टि जोड़ने के लिए ऊपर '➕' बटन दबाएं।"
        )}</p>
      </div>
    `;
    return;
  }

  const editBtnTxt = `✏️ ${uiStr("संपादित करा", "Edit", "संपादित करें")}`;
  const delBtnTxt = `🗑️ ${uiStr("हटवा", "Delete", "हटाएं")}`;

  indexed.forEach(({ item, idx }) => {
    const card = document.createElement("div");
    card.className = "bg-white rounded-2xl border border-slate-200 p-4 shadow-sm hover:shadow-md transition flex flex-col justify-between";

    if (extrasActiveSubTab === "vivah") {
      card.innerHTML = `
        <div class="space-y-2">
          <div class="flex items-start justify-between gap-2">
            <div>
              <h3 class="font-bold text-slate-800 text-sm">${escapeExtrasHtml(item.month)}</h3>
              <p class="text-xs text-amber-700 font-semibold">${escapeExtrasHtml(item.hinduMonth)}</p>
            </div>
            <span class="text-[11px] font-bold px-2.5 py-0.5 rounded-full bg-amber-50 text-amber-800 border border-amber-200 whitespace-nowrap">💍 ${uiStr("मुहूर्त", "Muhurat", "मुहूर्त")}</span>
          </div>
          <div class="bg-orange-50/70 border border-orange-100 rounded-xl p-2.5 text-xs space-y-1">
            <div><strong class="text-slate-700">${uiStr("तारखा:", "Dates:", "तिथियां:")}</strong> <span class="font-bold text-[#800000]">${escapeExtrasHtml(item.datesDisplay)}</span></div>
            <div><strong class="text-slate-700">${uiStr("शुभ वेळ:", "Auspicious Time:", "शुभ समय:")}</strong> <span class="text-slate-700">${escapeExtrasHtml(item.shubhTime)}</span></div>
            ${item.nakshatras ? `<div><strong class="text-slate-700">${uiStr("नक्षत्रे:", "Nakshatras:", "नक्षत्र:")}</strong> <span class="text-slate-600">${escapeExtrasHtml(item.nakshatras)}</span></div>` : ""}
          </div>
        </div>
        <div class="flex items-center justify-end gap-2 mt-3 pt-2.5 border-t border-slate-100">
          <button type="button" class="btn-edit-extra px-3 py-1.5 text-xs font-bold rounded-lg bg-teal-50 hover:bg-teal-100 text-teal-800 transition cursor-pointer">${editBtnTxt}</button>
          <button type="button" class="btn-del-extra px-3 py-1.5 text-xs font-bold rounded-lg bg-red-50 hover:bg-red-100 text-red-600 transition cursor-pointer">${delBtnTxt}</button>
        </div>
      `;
    } else if (extrasActiveSubTab === "chaturthi") {
      const badgeHtml = item.isAngarki
        ? `<span class="text-[11px] font-bold px-2.5 py-0.5 rounded-full bg-rose-100 text-rose-800 border border-rose-200 whitespace-nowrap">🔥 ${uiStr("अंगारकी", "Angarki", "अंगारकी")}</span>`
        : item.isSankashti !== false
          ? `<span class="text-[11px] font-bold px-2.5 py-0.5 rounded-full bg-blue-50 text-blue-800 border border-blue-200 whitespace-nowrap">🌙 ${uiStr("संकष्टी", "Sankashti", "संकष्टी")}</span>`
          : `<span class="text-[11px] font-bold px-2.5 py-0.5 rounded-full bg-amber-50 text-amber-800 border border-amber-200 whitespace-nowrap">☀️ ${uiStr("विनायक", "Vinayak", "विनायक")}</span>`;
      card.innerHTML = `
        <div class="space-y-2">
          <div class="flex items-start justify-between gap-2">
            <div>
              <h3 class="font-bold text-slate-800 text-sm">${escapeExtrasHtml(item.date)} <span class="text-xs font-semibold text-slate-500">(${escapeExtrasHtml(item.day)})</span></h3>
              <p class="text-xs text-blue-700 font-semibold">${escapeExtrasHtml(item.hinduMonth)}</p>
            </div>
            ${badgeHtml}
          </div>
          <div class="bg-slate-50 border border-slate-100 rounded-xl p-2.5 text-xs space-y-1">
            <div><strong class="text-slate-700">${uiStr("प्रकार:", "Type:", "प्रकार:")}</strong> <span class="text-slate-800">${escapeExtrasHtml(item.type)}</span></div>
            <div><strong class="text-slate-700">${uiStr("चंद्रोदय / वेळ:", "Moonrise / Time:", "चंद्रोदय / समय:")}</strong> <span class="font-bold text-indigo-800">${escapeExtrasHtml(item.moonriseTime)}</span></div>
          </div>
        </div>
        <div class="flex items-center justify-end gap-2 mt-3 pt-2.5 border-t border-slate-100">
          <button type="button" class="btn-edit-extra px-3 py-1.5 text-xs font-bold rounded-lg bg-teal-50 hover:bg-teal-100 text-teal-800 transition cursor-pointer">${editBtnTxt}</button>
          <button type="button" class="btn-del-extra px-3 py-1.5 text-xs font-bold rounded-lg bg-red-50 hover:bg-red-100 text-red-600 transition cursor-pointer">${delBtnTxt}</button>
        </div>
      `;
    } else if (extrasActiveSubTab === "ekadashi") {
      const mahaBadge = item.isMahaEkadashi
        ? `<span class="text-[11px] font-bold px-2.5 py-0.5 rounded-full bg-amber-100 text-amber-900 border border-amber-300 whitespace-nowrap">⭐ ${uiStr("महाएकादशी", "Maha Ekadashi", "महाएकादशी")}</span>`
        : `<span class="text-[11px] font-bold px-2.5 py-0.5 rounded-full bg-slate-100 text-slate-700 border border-slate-200 whitespace-nowrap">${escapeExtrasHtml(item.paksha || uiStr("शुक्ल पक्ष", "Shukla Paksha", "शुक्ल पक्ष"))}</span>`;
      card.innerHTML = `
        <div class="space-y-2">
          <div class="flex items-start justify-between gap-2">
            <div>
              <h3 class="font-bold text-slate-800 text-sm">${escapeExtrasHtml(item.name)}</h3>
              <p class="text-xs text-orange-700 font-semibold">${escapeExtrasHtml(item.date)} (${escapeExtrasHtml(item.day)})</p>
            </div>
            ${mahaBadge}
          </div>
          <div class="bg-amber-50/50 border border-amber-100 rounded-xl p-2.5 text-xs space-y-1">
            <div><strong class="text-slate-700">${uiStr("महिना:", "Month:", "माह:")}</strong> <span class="text-slate-800">${escapeExtrasHtml(item.hinduMonth)}</span></div>
            ${item.significance ? `<div class="text-slate-600 leading-relaxed">${escapeExtrasHtml(item.significance)}</div>` : ""}
          </div>
        </div>
        <div class="flex items-center justify-end gap-2 mt-3 pt-2.5 border-t border-slate-100">
          <button type="button" class="btn-edit-extra px-3 py-1.5 text-xs font-bold rounded-lg bg-teal-50 hover:bg-teal-100 text-teal-800 transition cursor-pointer">${editBtnTxt}</button>
          <button type="button" class="btn-del-extra px-3 py-1.5 text-xs font-bold rounded-lg bg-red-50 hover:bg-red-100 text-red-600 transition cursor-pointer">${delBtnTxt}</button>
        </div>
      `;
    } else {
      const isNational = /राष्ट्रीय|national/i.test(item.type || "");
      card.innerHTML = `
        <div class="space-y-2">
          <div class="flex items-start justify-between gap-2">
            <div>
              <h3 class="font-bold text-slate-800 text-sm">${escapeExtrasHtml(item.name)}</h3>
              <p class="text-xs text-emerald-700 font-semibold">${escapeExtrasHtml(item.date)} (${escapeExtrasHtml(item.day)})</p>
            </div>
            <span class="text-[11px] font-bold px-2.5 py-0.5 rounded-full ${isNational ? "bg-emerald-100 text-emerald-900 border border-emerald-300" : "bg-slate-100 text-slate-700 border border-slate-200"} whitespace-nowrap">${escapeExtrasHtml(item.type)}</span>
          </div>
        </div>
        <div class="flex items-center justify-end gap-2 mt-3 pt-2.5 border-t border-slate-100">
          <button type="button" class="btn-edit-extra px-3 py-1.5 text-xs font-bold rounded-lg bg-teal-50 hover:bg-teal-100 text-teal-800 transition cursor-pointer">${editBtnTxt}</button>
          <button type="button" class="btn-del-extra px-3 py-1.5 text-xs font-bold rounded-lg bg-red-50 hover:bg-red-100 text-red-600 transition cursor-pointer">${delBtnTxt}</button>
        </div>
      `;
    }

    card.querySelector(".btn-edit-extra").onclick = () => openExtrasModal(idx);
    card.querySelector(".btn-del-extra").onclick = () => deleteExtrasItem(idx);
    container.appendChild(card);
  });
}

function selectNormalizedOption(sel, rawVal, matchRules = []) {
  if (!sel) return;
  const opts = Array.from(sel.options);
  if (!opts.length) return;
  const valStr = String(rawVal || "").trim();
  if (!valStr) {
    sel.selectedIndex = 0;
    return;
  }
  const exact = opts.find(o => o.value === valStr);
  if (exact) {
    sel.value = exact.value;
    return;
  }
  for (const rule of matchRules) {
    if (rule.re.test(valStr) && opts[rule.idx]) {
      sel.value = opts[rule.idx].value;
      return;
    }
  }
  const customOpt = document.createElement("option");
  customOpt.value = valStr;
  customOpt.textContent = valStr;
  sel.appendChild(customOpt);
  sel.value = valStr;
}

function openExtrasModal(index = null) {
  const modal = document.getElementById("extrasEditModal");
  if (!modal) return;
  editingExtraIndex = index;
  syncStaticSelectOptionsForLang(activeLang);

  const vivahData = getActiveVivahData();
  const chaturthiData = getActiveChaturthiData();
  const ekadashiData = getActiveEkadashiData();
  const govtData = getActiveGovtHolidaysData();
  const isEdit = index !== null && index >= 0;

  const titleEl = document.getElementById("extrasModalTitle");
  const subEl = document.getElementById("extrasModalSubtitle");
  if (subEl) subEl.textContent = uiStr(`वर्ष ${toMarathiDigits(extrasCurrentYear)}`, `Year ${extrasCurrentYear}`, `वर्ष ${toMarathiDigits(extrasCurrentYear)}`);

  const fVivah = document.getElementById("extrasFieldsVivah");
  const fChaturthi = document.getElementById("extrasFieldsChaturthi");
  const fEkadashi = document.getElementById("extrasFieldsEkadashi");
  const fHoliday = document.getElementById("extrasFieldsHoliday");

  if (fVivah) fVivah.classList.toggle("hidden", extrasActiveSubTab !== "vivah");
  if (fChaturthi) fChaturthi.classList.toggle("hidden", extrasActiveSubTab !== "chaturthi");
  if (fEkadashi) fEkadashi.classList.toggle("hidden", extrasActiveSubTab !== "ekadashi");
  if (fHoliday) fHoliday.classList.toggle("hidden", extrasActiveSubTab !== "holidays");

  if (extrasActiveSubTab === "vivah") {
    if (titleEl) {
      titleEl.textContent = isEdit
        ? uiStr("विवाह मुहूर्त संपादित करा", "Edit Vivah Muhurat", "विवाह मुहूर्त संपादित करें")
        : uiStr("नवीन विवाह मुहूर्त जोडा", "Add New Vivah Muhurat", "नया विवाह मुहूर्त जोड़ें");
    }
    const item = isEdit ? vivahData.vivahMuhurtas[index] : null;
    let monthIdx = 1;
    if (item && item.month) {
      monthIdx = detectVivahMonthIndex(item.month);
    } else {
      const usedMonths = new Set((vivahData.vivahMuhurtas || []).map(v => detectVivahMonthIndex(v.month)));
      for (let m = 1; m <= 12; m++) {
        if (!usedMonths.has(m)) {
          monthIdx = m;
          break;
        }
      }
    }
    const selMonth = document.getElementById("extraVivahMonthSelect");
    if (selMonth) selMonth.value = String(monthIdx);
    const maxDays = getDaysInMonth(extrasCurrentYear, monthIdx);
    vivahSelectedDaysSet = parseDatesDisplayToSet(item?.datesDisplay || "", maxDays);
    syncVivahMonthAndDatePickerUI(false);

    document.getElementById("extraVivahHinduMonth").value = item?.hinduMonth || "";
    document.getElementById("extraVivahTime").value = item?.shubhTime || "";
    document.getElementById("extraVivahNakshatras").value = item?.nakshatras || "";
  } else if (extrasActiveSubTab === "chaturthi") {
    if (titleEl) {
      titleEl.textContent = isEdit
        ? uiStr("चतुर्थी नोंद संपादित करा", "Edit Chaturthi Entry", "चतुर्थी प्रविष्टि संपादित करें")
        : uiStr("नवीन चतुर्थी जोडा", "Add New Chaturthi", "नई चतुर्थी जोड़ें");
    }
    const item = isEdit ? chaturthiData.sankashtiTimings[index] : null;
    document.getElementById("extraChaturthiHinduMonth").value = item?.hinduMonth || "";
    document.getElementById("extraChaturthiMoonrise").value = item?.moonriseTime || "";
    document.getElementById("extraChaturthiType").value = item?.type || uiStr("संकष्टी चतुर्थी", "Sankashti Chaturthi", "संकष्टी चतुर्थी");
    document.getElementById("extraChaturthiIsSankashti").checked = item ? item.isSankashti !== false : true;
    document.getElementById("extraChaturthiIsAngarki").checked = !!item?.isAngarki;
    initSingleExtraDatePicker("Chaturthi", item?.date || "", extrasCurrentYear);
    if (item?.date) document.getElementById("extraChaturthiDate").value = item.date;
    if (item?.day) document.getElementById("extraChaturthiDay").value = item.day;
  } else if (extrasActiveSubTab === "ekadashi") {
    if (titleEl) {
      titleEl.textContent = isEdit
        ? uiStr("एकादशी संपादित करा", "Edit Ekadashi", "एकादशी संपादित करें")
        : uiStr("नवीन एकादशी जोडा", "Add New Ekadashi", "नई एकादशी जोड़ें");
    }
    const item = isEdit ? ekadashiData.ekadashiList[index] : null;
    document.getElementById("extraEkadashiName").value = item?.name || "";
    document.getElementById("extraEkadashiHinduMonth").value = item?.hinduMonth || "";
    selectNormalizedOption(document.getElementById("extraEkadashiPaksha"), item?.paksha, [
      { re: /शुक्ल|shukla/i, idx: 0 },
      { re: /कृष्ण|krishna/i, idx: 1 }
    ]);
    document.getElementById("extraEkadashiIsMaha").checked = !!item?.isMahaEkadashi;
    document.getElementById("extraEkadashiSignificance").value = item?.significance || "";
    initSingleExtraDatePicker("Ekadashi", item?.date || "", extrasCurrentYear);
    if (item?.date) document.getElementById("extraEkadashiDate").value = item.date;
    if (item?.day) document.getElementById("extraEkadashiDay").value = item.day;
  } else {
    if (titleEl) {
      titleEl.textContent = isEdit
        ? uiStr("शासकीय सुट्टी संपादित करा", "Edit Govt Holiday", "सरकारी अवकाश संपादित करें")
        : uiStr("नवीन शासकीय सुट्टी जोडा", "Add New Govt Holiday", "नया सरकारी अवकाश जोड़ें");
    }
    const item = isEdit ? govtData.govtHolidays[index] : null;
    document.getElementById("extraHolidayName").value = item?.name || "";
    selectNormalizedOption(document.getElementById("extraHolidayType"), item?.type || uiStr("सार्वजनिक सुट्टी", "Public Holiday", "सार्वजनिक अवकाश"), [
      { re: /राष्ट्रीय|national/i, idx: 0 },
      { re: /सार्वजनिक|public/i, idx: 1 },
      { re: /बँक|बैंक|bank/i, idx: 2 },
      { re: /ऐच्छिक|optional/i, idx: 3 }
    ]);
    initSingleExtraDatePicker("Holiday", item?.date || "", extrasCurrentYear);
    if (item?.date) document.getElementById("extraHolidayDate").value = item.date;
    if (item?.day) document.getElementById("extraHolidayDay").value = item.day;
  }

  modal.classList.remove("hidden");
}

function closeExtrasModal() {
  const modal = document.getElementById("extrasEditModal");
  if (modal) modal.classList.add("hidden");
  editingExtraIndex = null;
}

function saveExtrasModalItem() {
  const vivahData = getActiveVivahData();
  const chaturthiData = getActiveChaturthiData();
  const ekadashiData = getActiveEkadashiData();
  const govtData = getActiveGovtHolidaysData();
  const isEdit = editingExtraIndex !== null && editingExtraIndex >= 0;

  if (extrasActiveSubTab === "vivah") {
    const monthIdx = parseInt(document.getElementById("extraVivahMonthSelect")?.value || "1", 10) || 1;
    const month = `${getActiveMonths()[monthIdx - 1]} ${toMarathiDigits(extrasCurrentYear)}`;
    const hinduMonth = document.getElementById("extraVivahHinduMonth").value.trim();
    const rawDates = document.getElementById("extraVivahDates").value.trim();
    const datesDisplay = vivahSelectedDaysSet.size > 0
      ? formatSelectedVivahDates(vivahSelectedDaysSet)
      : toMarathiDigits(rawDates);
    const shubhTime = document.getElementById("extraVivahTime").value.trim();
    const nakshatras = document.getElementById("extraVivahNakshatras").value.trim();

    if (!month || !datesDisplay || !shubhTime) {
      showAlert(uiStr("कृपया महिना, विवाह तारखा आणि शुभ वेळ आवश्यक भरा!", "Please enter month, Vivah dates, and auspicious time!", "कृपया माह, विवाह तिथियां और शुभ समय भरें!"), "red");
      return;
    }
    const obj = { month, hinduMonth, datesDisplay, shubhTime, nakshatras };
    if (isEdit) vivahData.vivahMuhurtas[editingExtraIndex] = obj;
    else {
      vivahData.vivahMuhurtas.push(obj);
      vivahData.vivahMuhurtas.sort((a, b) => detectVivahMonthIndex(a.month) - detectVivahMonthIndex(b.month));
    }
    saveVivahDraft(extrasCurrentYear);
    closeExtrasModal();
    renderExtrasSection();
    showAlert(uiStr("✓ विवाह मुहूर्त जतन झाला! बदल थेट ॲपमध्ये पाठवण्यासाठी वरचे '🚀 लाईव्ह पब्लिश करा' दाबा.", "✓ Vivah Muhurat saved! Click '🚀 Publish Live' above to sync to app users.", "✓ विवाह मुहूर्त सेव हुआ! ऐप में भेजने के लिए ऊपर '🚀 लाइव पब्लिश करें' दबाएं।"), "green");
    return;
  } else if (extrasActiveSubTab === "chaturthi") {
    const date = toMarathiDigits(document.getElementById("extraChaturthiDate").value.trim());
    const day = document.getElementById("extraChaturthiDay").value.trim();
    const hinduMonth = document.getElementById("extraChaturthiHinduMonth").value.trim();
    const moonriseTime = document.getElementById("extraChaturthiMoonrise").value.trim();
    const type = document.getElementById("extraChaturthiType").value.trim() || uiStr("संकष्टी चतुर्थी", "Sankashti Chaturthi", "संकष्टी चतुर्थी");
    const isSankashti = document.getElementById("extraChaturthiIsSankashti").checked;
    const isAngarki = document.getElementById("extraChaturthiIsAngarki").checked;

    if (!date || !day || !moonriseTime) {
      showAlert(uiStr("कृपया तारीख, वार आणि चंद्रोदय वेळ आवश्यक भरा!", "Please enter date, weekday, and moonrise time!", "कृपया तिथि, वार और चंद्रोदय समय भरें!"), "red");
      return;
    }
    const obj = { date, day, hinduMonth, moonriseTime, type, isSankashti, isAngarki };
    if (isEdit) chaturthiData.sankashtiTimings[editingExtraIndex] = obj;
    else {
      chaturthiData.sankashtiTimings.push(obj);
      chaturthiData.sankashtiTimings.sort((a, b) => parseMarathiDateToSortableInt(a.date) - parseMarathiDateToSortableInt(b.date));
    }
    saveChaturthiDraft(extrasCurrentYear);
  } else if (extrasActiveSubTab === "ekadashi") {
    const name = document.getElementById("extraEkadashiName").value.trim();
    const date = toMarathiDigits(document.getElementById("extraEkadashiDate").value.trim());
    const day = document.getElementById("extraEkadashiDay").value.trim();
    const hinduMonth = document.getElementById("extraEkadashiHinduMonth").value.trim();
    const paksha = document.getElementById("extraEkadashiPaksha").value || uiStr("शुक्ल पक्ष", "Shukla Paksha", "शुक्ल पक्ष");
    const isMahaEkadashi = document.getElementById("extraEkadashiIsMaha").checked;
    const significance = document.getElementById("extraEkadashiSignificance").value.trim();

    if (!name || !date || !day) {
      showAlert(uiStr("कृपया एकादशीचे नाव, तारीख आणि वार आवश्यक भरा!", "Please enter Ekadashi name, date, and weekday!", "कृपया एकादशी का नाम, तिथि और वार भरें!"), "red");
      return;
    }
    const obj = { name, date, day, hinduMonth, paksha, isMahaEkadashi, significance };
    if (isEdit) ekadashiData.ekadashiList[editingExtraIndex] = obj;
    else {
      ekadashiData.ekadashiList.push(obj);
      ekadashiData.ekadashiList.sort((a, b) => parseMarathiDateToSortableInt(a.date) - parseMarathiDateToSortableInt(b.date));
    }
    saveEkadashiDraft(extrasCurrentYear);
  } else {
    const name = document.getElementById("extraHolidayName").value.trim();
    const date = toMarathiDigits(document.getElementById("extraHolidayDate").value.trim());
    const day = document.getElementById("extraHolidayDay").value.trim();
    const type = document.getElementById("extraHolidayType").value || uiStr("सार्वजनिक सुट्टी", "Public Holiday", "सार्वजनिक अवकाश");

    if (!name || !date || !day) {
      showAlert(uiStr("कृपया सुट्टीचे नाव, तारीख आणि वार आवश्यक भरा!", "Please enter holiday name, date, and weekday!", "कृपया अवकाश का नाम, तिथि और वार भरें!"), "red");
      return;
    }
    const obj = { date, day, name, type };
    if (isEdit) govtData.govtHolidays[editingExtraIndex] = obj;
    else {
      govtData.govtHolidays.push(obj);
      govtData.govtHolidays.sort((a, b) => parseMarathiDateToSortableInt(a.date) - parseMarathiDateToSortableInt(b.date));
    }
    saveGovtHolidaysDraft(extrasCurrentYear);
  }

  closeExtrasModal();
  renderExtrasSection();
  showAlert(uiStr("✓ नोंद जतन झाली! बदल थेट ॲपमध्ये पाठवण्यासाठी वरचे '🚀 लाईव्ह पब्लिश करा' दाबा.", "✓ Entry saved! Click '🚀 Publish Live' above to sync to app users.", "✓ प्रविष्टि सेव हुई! ऐप में भेजने के लिए ऊपर '🚀 लाइव पब्लिश करें' दबाएं।"), "green");
}

function deleteExtrasItem(index) {
  const vivahData = getActiveVivahData();
  const chaturthiData = getActiveChaturthiData();
  const ekadashiData = getActiveEkadashiData();
  const govtData = getActiveGovtHolidaysData();

  let list = [];
  if (extrasActiveSubTab === "vivah") list = vivahData.vivahMuhurtas;
  else if (extrasActiveSubTab === "chaturthi") list = chaturthiData.sankashtiTimings;
  else if (extrasActiveSubTab === "ekadashi") list = ekadashiData.ekadashiList;
  else list = govtData.govtHolidays;

  const item = list[index];
  if (!item) return;
  const label = item.name || item.month || item.date || uiStr("ही नोंद", "this entry", "यह प्रविष्टि");
  if (!confirm(uiStr(`तुम्हाला '${label}' ही नोंद नक्की काढून टाकायची आहे का?`, `Are you sure you want to delete '${label}'?`, `क्या आप वाकई '${label}' को हटाना चाहते हैं?`))) return;

  list.splice(index, 1);
  if (extrasActiveSubTab === "vivah") saveVivahDraft(extrasCurrentYear);
  else if (extrasActiveSubTab === "chaturthi") saveChaturthiDraft(extrasCurrentYear);
  else if (extrasActiveSubTab === "ekadashi") saveEkadashiDraft(extrasCurrentYear);
  else saveGovtHolidaysDraft(extrasCurrentYear);

  renderExtrasSection();
  showAlert(uiStr(
    `✓ '${label}' नोंद काढून टाकली आहे. पब्लिश करण्यासाठी वरचे '🚀 लाईव्ह पब्लिश करा' दाबा.`,
    `✓ Deleted '${label}'. Click '🚀 Publish Live' above to publish.`,
    `✓ '${label}' हटा दिया गया है। पब्लिश करने के लिए ऊपर '🚀 लाइव पब्लिश करें' दबाएं।`
  ), "orange");
}

function saveChaturmasNotice() {
  const vivahData = getActiveVivahData();
  const title = document.getElementById("inputChaturmasTitle")?.value.trim() || getLangMeta().chaturmasTitle;
  const period = document.getElementById("inputChaturmasPeriod")?.value.trim() || "";
  const description = document.getElementById("inputChaturmasDesc")?.value.trim() || "";

  vivahData.chaturmasNotice = { title, period, description };
  saveVivahDraft(extrasCurrentYear);
  showAlert(uiStr("✓ चातुर्मास सूचना जतन झाली! पब्लिश करण्यासाठी वरचे '🚀 लाईव्ह पब्लिश करा' दाबा.", "✓ Chaturmas notice saved! Click '🚀 Publish Live' above to publish.", "✓ चातुर्मास सूचना सेव हुई! पब्लिश करने के लिए ऊपर '🚀 लाइव पब्लिश करें' दबाएं।"), "green");
}

// १६.५ मासिक पंचांग तक्ता (Panchang Table) व्यवस्थापन फंक्शन्स
function normalizePanchangTableDoc(raw, year) {
  const yr = Number(year) || 2026;
  const blank = generateBlankPanchangTableForYear(yr);
  const srcMonths = raw?.months && typeof raw.months === "object" ? raw.months : {};
  const mergedMonths = {};
  for (let m = 1; m <= 12; m++) {
    const key = String(m);
    const existing = srcMonths[key];
    if (existing && Array.isArray(existing.days) && existing.days.length > 0) {
      mergedMonths[key] = {
        month: Number(existing.month) || m,
        monthName: existing.monthName || blank.months[key].monthName,
        shakaInfo: existing.shakaInfo || blank.months[key].shakaInfo,
        notes: Array.isArray(existing.notes) ? existing.notes : [],
        grahasthiti: Array.isArray(existing.grahasthiti) ? existing.grahasthiti : [],
        grahaBadal: Array.isArray(existing.grahaBadal) ? existing.grahaBadal : [],
        days: existing.days
      };
    } else {
      mergedMonths[key] = blank.months[key];
    }
  }
  return {
    year: Number(raw?.year) || yr,
    mumbaiTimeNotice: raw?.mumbaiTimeNotice || getLangMeta().mumbaiNotice,
    months: mergedMonths
  };
}

async function loadPanchangTableForYear(year, preferGitHub = false) {
  const yr = Number(year);
  if (!preferGitHub && panchangTableCache[yr]) {
    return panchangTableCache[yr];
  }

  if (!preferGitHub) {
    try {
      const draft = localStorage.getItem(lsKey(`draft_panchang_table_${yr}`));
      if (draft && getHasUnsavedChanges()) {
        const parsedDraft = normalizePanchangTableDoc(JSON.parse(draft), yr);
        panchangTableCache[yr] = parsedDraft;
        panchangTableChangedYears[yr] = true;
        return parsedDraft;
      }
      const stored = sessionStorage.getItem(ssKey(`panchang_table_${yr}`));
      if (stored) {
        const parsedStored = normalizePanchangTableDoc(JSON.parse(stored), yr);
        panchangTableCache[yr] = parsedStored;
        return parsedStored;
      }
    } catch (_) {}
  }

  const { token } = getGitHubCredentials();
  const dataPrefix = getLangDataPrefix();
  if (preferGitHub && isValidGitHubTokenFormat(token)) {
    try {
      let ptFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, `${dataPrefix}panchang_data_${yr}.enc`).catch(() => null);
      if (!ptFile) ptFile = await fetchGitHubFile(`data/${dataPrefix}panchang_data_${yr}.enc`).catch(() => null);
      if (!ptFile && activeLang === "mr") ptFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, `panchang_data_${yr}.enc`).catch(() => null);
      if (!ptFile && activeLang === "mr") ptFile = await fetchGitHubFile(`data/panchang_data_${yr}.enc`).catch(() => null);
      if (ptFile && ptFile.content) {
        const encBytes = base64ToUint8Array(ptFile.content);
        const decJson = await decryptPayload(encBytes);
        const parsed = normalizePanchangTableDoc(JSON.parse(decJson), yr);
        panchangTableCache[yr] = parsed;
        try { sessionStorage.setItem(ssKey(`panchang_table_${yr}`), JSON.stringify(parsed)); } catch (_) {}
        return parsed;
      }
    } catch (e) {
      console.warn(`GitHub वरून ${yr} पंचांग तक्ता लोड करताना अडचण:`, e);
    }
  }

  try {
    const parsedRaw = await fetchDashboardDataFile(`panchang_data_${yr}.enc`, "enc");
    if (parsedRaw) {
      const parsed = normalizePanchangTableDoc(parsedRaw, yr);
      panchangTableCache[yr] = parsed;
      try { sessionStorage.setItem(ssKey(`panchang_table_${yr}`), JSON.stringify(parsed)); } catch (_) {}
      return parsed;
    }
  } catch (e) {
    console.warn(`panchang_data_${yr}.enc लोड करताना अडचण:`, e);
  }

  if (activeLang === "mr") {
    try {
      const res = await fetch(`../data/panchang_data_${yr}.json?t=${Date.now()}`);
      if (res.ok) {
        const parsed = normalizePanchangTableDoc(await res.json(), yr);
        panchangTableCache[yr] = parsed;
        try { sessionStorage.setItem(ssKey(`panchang_table_${yr}`), JSON.stringify(parsed)); } catch (_) {}
        return parsed;
      }
    } catch (_) {}
  }

  const fallback = generateBlankPanchangTableForYear(yr);
  panchangTableCache[yr] = fallback;
  return fallback;
}

function getActivePanchangTableDoc() {
  if (!panchangTableCache[ptCurrentYear]) {
    panchangTableCache[ptCurrentYear] = generateBlankPanchangTableForYear(ptCurrentYear);
  }
  return panchangTableCache[ptCurrentYear];
}

function savePanchangTableDraft(year) {
  const doc = panchangTableCache[year];
  if (!doc) return;
  panchangTableChangedYears[year] = true;
  try {
    const jsonStr = JSON.stringify(doc);
    localStorage.setItem(lsKey(`draft_panchang_table_${year}`), jsonStr);
    sessionStorage.setItem(ssKey(`panchang_table_${year}`), jsonStr);
  } catch (_) {}
  setHasUnsavedChanges(true);
}

function renderPanchangTableSection() {
  const availableYears = getExtrasAvailableYears();
  if (!availableYears.includes(ptCurrentYear)) {
    ptCurrentYear = availableYears[0];
  }

  const selYear = document.getElementById("selPanchangTableYear");
  if (selYear) {
    const yearOptLabel = (y) => uiStr(`वर्ष ${toMarathiDigits(y)}`, String(y), `वर्ष ${toMarathiDigits(y)}`);
    const currentOpts = Array.from(selYear.options).map(o => parseInt(o.value, 10));
    const needsRebuild = currentOpts.length !== availableYears.length ||
      availableYears.some((y, idx) => currentOpts[idx] !== y);
    if (needsRebuild) {
      selYear.innerHTML = "";
      availableYears.forEach(y => {
        const opt = document.createElement("option");
        opt.value = String(y);
        opt.textContent = yearOptLabel(y);
        selYear.appendChild(opt);
      });
    } else {
      Array.from(selYear.options).forEach(opt => {
        const y = parseInt(opt.value, 10);
        if (y) opt.textContent = yearOptLabel(y);
      });
    }
    selYear.value = String(ptCurrentYear);
  }

  const months = getActiveMonths();
  const monthTabs = document.getElementById("panchangTableMonthTabs");
  if (monthTabs) {
    monthTabs.innerHTML = "";
    months.forEach((mName, idx) => {
      const mNum = idx + 1;
      const isActive = mNum === ptCurrentMonth;
      const btn = document.createElement("button");
      btn.type = "button";
      btn.textContent = mName;
      btn.className = isActive
        ? "px-3 py-1.5 text-xs font-extrabold rounded-lg bg-indigo-800 text-white shadow-sm whitespace-nowrap cursor-pointer"
        : "px-3 py-1.5 text-xs font-bold rounded-lg bg-slate-100 hover:bg-slate-200 text-slate-700 whitespace-nowrap cursor-pointer";
      btn.onclick = () => {
        ptCurrentMonth = mNum;
        renderPanchangTableSection();
      };
      monthTabs.appendChild(btn);
    });
  }

  const doc = getActivePanchangTableDoc();
  const monthObj = doc.months?.[String(ptCurrentMonth)];
  const metaTitle = document.getElementById("ptMonthMetaTitle");
  if (metaTitle) {
    metaTitle.textContent = uiStr(
      `${months[ptCurrentMonth - 1]} ${toMarathiDigits(ptCurrentYear)} — विशेष पंचांग माहिती`,
      `${months[ptCurrentMonth - 1]} ${ptCurrentYear} — Special Panchang Info`,
      `${months[ptCurrentMonth - 1]} ${toMarathiDigits(ptCurrentYear)} — विशेष पंचांग जानकारी`
    );
  }
  const inpShaka = document.getElementById("ptInputShakaInfo");
  const inpNotes = document.getElementById("ptInputNotes");
  const inpGraha = document.getElementById("ptInputGrahasthiti");
  const inpBadal = document.getElementById("ptInputGrahaBadal");
  if (inpShaka) inpShaka.value = monthObj?.shakaInfo || "";
  if (inpNotes) inpNotes.value = Array.isArray(monthObj?.notes) ? monthObj.notes.join("\n") : "";
  if (inpGraha) inpGraha.value = Array.isArray(monthObj?.grahasthiti) ? monthObj.grahasthiti.join("\n") : "";
  if (inpBadal) inpBadal.value = Array.isArray(monthObj?.grahaBadal) ? monthObj.grahaBadal.join("\n") : "";

  renderPanchangTableRows();
}

function renderPanchangTableRows() {
  const tbody = document.getElementById("panchangTableRowsContainer");
  if (!tbody) return;
  tbody.innerHTML = "";

  const doc = getActivePanchangTableDoc();
  const monthObj = doc.months?.[String(ptCurrentMonth)];
  const days = Array.isArray(monthObj?.days) ? monthObj.days : [];
  const q = (ptSearchQuery || "").trim().toLowerCase();

  const indexed = days.map((row, idx) => ({ row, idx })).filter(({ row }) => {
    if (!q) return true;
    return JSON.stringify(row).toLowerCase().includes(q);
  });

  if (indexed.length === 0) {
    tbody.innerHTML = `<tr><td colspan="8" class="py-10 text-center text-slate-400 font-semibold">${uiStr("कोणताही पंचांग दिवस आढळला नाही.", "No panchang days found.", "कोई पंचांग दिन नहीं मिला।")}</td></tr>`;
    return;
  }

  const editLbl = `✏️ ${uiStr("एडिट", "Edit", "संपादित")}`;

  indexed.forEach(({ row, idx }) => {
    const tr = document.createElement("tr");
    tr.className = row.isSunday ? "bg-rose-50/60 hover:bg-rose-50" : "hover:bg-slate-50";
    const festText = Array.isArray(row.festivals) ? row.festivals.join(", ") : "";
    const badges = [
      row.isShubh ? `<span class="px-1.5 py-0.5 rounded bg-emerald-100 text-emerald-800 text-[10px] font-bold">${uiStr("शुभ", "Shubh", "शुभ")}</span>` : "",
      row.isEkadashi ? `<span class="px-1.5 py-0.5 rounded bg-amber-100 text-amber-800 text-[10px] font-bold">${uiStr("एकादशी", "Ekadashi", "एकादशी")}</span>` : "",
      row.isSankashti ? `<span class="px-1.5 py-0.5 rounded bg-blue-100 text-blue-800 text-[10px] font-bold">${uiStr("संकष्टी", "Sankashti", "संकष्टी")}</span>` : "",
      row.isPurnima ? `<span class="px-1.5 py-0.5 rounded bg-orange-100 text-orange-800 text-[10px] font-bold">${uiStr("पौर्णिमा", "Purnima", "पूर्णिमा")}</span>` : "",
      row.isAmavasya ? `<span class="px-1.5 py-0.5 rounded bg-slate-200 text-slate-800 text-[10px] font-bold">${uiStr("अमावास्या", "Amavasya", "अमावस्या")}</span>` : ""
    ].filter(Boolean).join(" ");

    tr.innerHTML = `
      <td class="px-3 py-2 font-bold ${row.isSunday ? "text-rose-700" : "text-slate-800"} whitespace-nowrap">${escapeExtrasHtml(row.dayMarathi || toMarathiDigits(row.day))} ${escapeExtrasHtml(row.dayOfWeek || "")}</td>
      <td class="px-3 py-2"><div class="font-bold text-slate-800">${escapeExtrasHtml(row.tithi || "—")}</div><div class="text-[10px] text-slate-500">${escapeExtrasHtml(row.tithiTime || "")}</div></td>
      <td class="px-3 py-2"><div class="font-semibold text-slate-800">${escapeExtrasHtml(row.nakshatra || "—")}</div><div class="text-[10px] text-slate-500">${escapeExtrasHtml(row.nakshatraTime || "")}</div></td>
      <td class="px-3 py-2"><div>${escapeExtrasHtml(row.yoga || "—")}</div><div class="text-[10px] text-slate-500">${escapeExtrasHtml(row.karana || "")}</div></td>
      <td class="px-3 py-2"><div class="font-semibold text-indigo-800">${escapeExtrasHtml(row.rashi || "—")}</div><div class="text-[10px] text-slate-500">${escapeExtrasHtml(row.saurDate || "")}</div></td>
      <td class="px-3 py-2 whitespace-nowrap text-[11px]">🌅 ${escapeExtrasHtml(row.sunrise || "—")}<br>🌇 ${escapeExtrasHtml(row.sunset || "—")}</td>
      <td class="px-3 py-2 max-w-[200px]"><div class="text-slate-700">${escapeExtrasHtml(festText || "—")}</div><div class="flex flex-wrap gap-1 mt-0.5">${badges}</div></td>
      <td class="px-3 py-2 text-right whitespace-nowrap"><button type="button" class="btn-edit-pt-row px-2.5 py-1 bg-indigo-50 hover:bg-indigo-100 text-indigo-800 font-bold rounded-lg cursor-pointer">${editLbl}</button></td>
    `;
    tr.querySelector(".btn-edit-pt-row").onclick = () => openPanchangRowModal(idx);
    tbody.appendChild(tr);
  });
}

function savePanchangMonthMeta() {
  const doc = getActivePanchangTableDoc();
  const key = String(ptCurrentMonth);
  if (!doc.months[key]) return;
  const parseLines = (val) => String(val || "").split("\n").map(s => s.trim()).filter(Boolean);
  doc.months[key].shakaInfo = document.getElementById("ptInputShakaInfo")?.value.trim() || "";
  doc.months[key].notes = parseLines(document.getElementById("ptInputNotes")?.value);
  doc.months[key].grahasthiti = parseLines(document.getElementById("ptInputGrahasthiti")?.value);
  doc.months[key].grahaBadal = parseLines(document.getElementById("ptInputGrahaBadal")?.value);

  savePanchangTableDraft(ptCurrentYear);
  showAlert(uiStr(
    `✓ ${getActiveMonths()[ptCurrentMonth - 1]} ${toMarathiDigits(ptCurrentYear)} ची पंचांग माहिती जतन झाली!`,
    `✓ Saved Panchang info for ${getActiveMonths()[ptCurrentMonth - 1]} ${ptCurrentYear}!`,
    `✓ ${getActiveMonths()[ptCurrentMonth - 1]} ${toMarathiDigits(ptCurrentYear)} की पंचांग जानकारी सेव हुई!`
  ), "green");
}

function openPanchangRowModal(dayIdx) {
  const modal = document.getElementById("panchangRowEditModal");
  if (!modal) return;
  const doc = getActivePanchangTableDoc();
  const row = doc.months?.[String(ptCurrentMonth)]?.days?.[dayIdx];
  if (!row) return;
  editingPtDayIndex = dayIdx;

  const titleEl = document.getElementById("ptModalTitle");
  const subEl = document.getElementById("ptModalSubtitle");
  if (titleEl) titleEl.textContent = `${row.dayMarathi || toMarathiDigits(row.day)} ${getActiveMonths()[ptCurrentMonth - 1]} ${toMarathiDigits(ptCurrentYear)} (${row.dayOfWeek || ""})`;
  if (subEl) subEl.textContent = row.date || "";

  document.getElementById("ptRowTithi").value = row.tithi || "";
  document.getElementById("ptRowTithiTime").value = row.tithiTime || "";
  document.getElementById("ptRowNakshatra").value = row.nakshatra || "";
  document.getElementById("ptRowNakshatraTime").value = row.nakshatraTime || "";
  document.getElementById("ptRowYoga").value = row.yoga || "";
  document.getElementById("ptRowYogaTime").value = row.yogaTime || "";
  document.getElementById("ptRowKarana").value = row.karana || "";
  document.getElementById("ptRowKaranaTime").value = row.karanaTime || "";
  document.getElementById("ptRowRashi").value = row.rashi || "";
  document.getElementById("ptRowSaurDate").value = row.saurDate || "";
  document.getElementById("ptRowSunrise").value = row.sunrise || "";
  document.getElementById("ptRowSunset").value = row.sunset || "";
  document.getElementById("ptRowMoonrise").value = row.moonrise || "";
  document.getElementById("ptRowMoonset").value = row.moonset || "";
  document.getElementById("ptRowFestivals").value = Array.isArray(row.festivals) ? row.festivals.join(", ") : "";
  document.getElementById("ptRowIsShubh").checked = !!row.isShubh;
  document.getElementById("ptRowIsEkadashi").checked = !!row.isEkadashi;
  document.getElementById("ptRowIsSankashti").checked = !!row.isSankashti;
  document.getElementById("ptRowIsPurnima").checked = !!row.isPurnima;
  document.getElementById("ptRowIsAmavasya").checked = !!row.isAmavasya;

  modal.classList.remove("hidden");
}

function closePanchangRowModal() {
  document.getElementById("panchangRowEditModal")?.classList.add("hidden");
  editingPtDayIndex = null;
}

function savePanchangRowModal() {
  if (editingPtDayIndex === null) return;
  const doc = getActivePanchangTableDoc();
  const row = doc.months?.[String(ptCurrentMonth)]?.days?.[editingPtDayIndex];
  if (!row) return;

  row.tithi = document.getElementById("ptRowTithi").value.trim();
  row.tithiTime = document.getElementById("ptRowTithiTime").value.trim();
  row.nakshatra = document.getElementById("ptRowNakshatra").value.trim();
  row.nakshatraTime = document.getElementById("ptRowNakshatraTime").value.trim();
  row.yoga = document.getElementById("ptRowYoga").value.trim();
  row.yogaTime = document.getElementById("ptRowYogaTime").value.trim();
  row.karana = document.getElementById("ptRowKarana").value.trim();
  row.karanaTime = document.getElementById("ptRowKaranaTime").value.trim();
  row.rashi = document.getElementById("ptRowRashi").value.trim();
  row.saurDate = document.getElementById("ptRowSaurDate").value.trim();
  row.sunrise = document.getElementById("ptRowSunrise").value.trim();
  row.sunset = document.getElementById("ptRowSunset").value.trim();
  row.moonrise = document.getElementById("ptRowMoonrise").value.trim();
  row.moonset = document.getElementById("ptRowMoonset").value.trim();
  row.festivals = document.getElementById("ptRowFestivals").value.split(/[,\n]+/).map(s => s.trim()).filter(Boolean);
  row.isShubh = document.getElementById("ptRowIsShubh").checked;
  row.isEkadashi = document.getElementById("ptRowIsEkadashi").checked;
  row.isSankashti = document.getElementById("ptRowIsSankashti").checked;
  row.isPurnima = document.getElementById("ptRowIsPurnima").checked;
  row.isAmavasya = document.getElementById("ptRowIsAmavasya").checked;

  savePanchangTableDraft(ptCurrentYear);
  closePanchangRowModal();
  renderPanchangTableRows();
  showAlert(uiStr("✓ पंचांग दिवस जतन झाला! पब्लिश करण्यासाठी वरचे '🚀 लाईव्ह पब्लिश करा' दाबा.", "✓ Panchang day saved! Click '🚀 Publish Live' above to publish.", "✓ पंचांग दिन सेव हुआ! पब्लिश करने के लिए ऊपर '🚀 लाइव पब्लिश करें' दबाएं।"), "green");
}

async function syncPanchangMonthFromCalendar() {
  if (!confirm(uiStr(
    `${getActiveMonths()[ptCurrentMonth - 1]} ${toMarathiDigits(ptCurrentYear)} साठी मुख्य कॅलेंडरमधील तिथी, नक्षत्र, योग, करण, राशी, सूर्योदय/अस्त आणि सण पंचांग तक्त्यात कॉपी करायचे का?`,
    `Copy tithi, nakshatra, yoga, karana, rashi, sunrise/sunset, and festivals from Main Calendar into Panchang Table for ${getActiveMonths()[ptCurrentMonth - 1]} ${ptCurrentYear}?`,
    `क्या ${getActiveMonths()[ptCurrentMonth - 1]} ${toMarathiDigits(ptCurrentYear)} के लिए मुख्य कैलेंडर से तिथि, नक्षत्र, योग, करण, राशि, सूर्योदय/सूर्यास्त और त्योहार पंचांग तालिका में कॉपी करें?`
  ))) {
    return;
  }
  const calDays = await loadCalendarDataForYear(ptCurrentYear);
  const monthCalDays = (calDays || []).filter(d => Number(d.month) === Number(ptCurrentMonth));
  if (monthCalDays.length === 0) {
    showAlert(uiStr("मुख्य कॅलेंडरमध्ये या महिन्याचा डेटा उपलब्ध नाही.", "No data available for this month in the main calendar.", "मुख्य कैलेंडर में इस माह का डेटा उपलब्ध नहीं है।"), "red");
    return;
  }
  const doc = getActivePanchangTableDoc();
  const ptDays = doc.months?.[String(ptCurrentMonth)]?.days || [];
  let updatedCount = 0;

  ptDays.forEach(ptRow => {
    const calMatch = monthCalDays.find(cd => cd.date === ptRow.date || Number(cd.day) === Number(ptRow.day));
    if (calMatch) {
      if (calMatch.tithi) ptRow.tithi = calMatch.tithi;
      if (calMatch.nakshatra) ptRow.nakshatra = calMatch.nakshatra;
      if (calMatch.yog) ptRow.yoga = calMatch.yog;
      if (calMatch.karan) ptRow.karana = calMatch.karan;
      if (calMatch.rashi) ptRow.rashi = calMatch.rashi;
      if (calMatch.sunrise) ptRow.sunrise = calMatch.sunrise;
      if (calMatch.sunset) ptRow.sunset = calMatch.sunset;
      if (Array.isArray(calMatch.festivals) && calMatch.festivals.length > 0) ptRow.festivals = [...calMatch.festivals];
      ptRow.isShubh = !!calMatch.isShubh || ptRow.isShubh;
      ptRow.isEkadashi = !!calMatch.isEkadashi || ptRow.isEkadashi;
      ptRow.isSankashti = !!calMatch.isSankashti || ptRow.isSankashti;
      ptRow.isPurnima = !!calMatch.isPurnima || ptRow.isPurnima;
      ptRow.isAmavasya = !!calMatch.isAmavasya || ptRow.isAmavasya;
      updatedCount++;
    }
  });

  savePanchangTableDraft(ptCurrentYear);
  renderPanchangTableRows();
  showAlert(uiStr(
    `✓ मुख्य कॅलेंडरमधून ${toMarathiDigits(updatedCount)} दिवसांचा डेटा पंचांग तक्त्यात भरला गेला!`,
    `✓ Synced ${updatedCount} days from Main Calendar into Panchang Table!`,
    `✓ मुख्य कैलेंडर से ${toMarathiDigits(updatedCount)} दिनों का डेटा पंचांग तालिका में भरा गया!`
  ), "green");
}

let inactivityAutoLockTimer = null;
const INACTIVITY_AUTO_LOCK_MS = 30 * 60 * 1000;

function resetInactivityAutoLockTimer() {
  if (inactivityAutoLockTimer) clearTimeout(inactivityAutoLockTimer);
  if (sessionStorage.getItem("ved_admin_unlocked") !== "true") return;
  inactivityAutoLockTimer = setTimeout(() => {
    if (sessionStorage.getItem("ved_admin_unlocked") !== "true") return;
    sessionStorage.removeItem("ved_admin_unlocked");
    sessionStorage.removeItem("ved_session_pin");
    sessionStorage.removeItem("ved_github_token");
    githubTokenExpiredState = false;
    const pinModal = document.getElementById("pinLockModal");
    if (pinModal) {
      pinModal.style.display = "";
      pinModal.classList.remove("hidden");
    }
    const pinInp = document.getElementById("inputPinCode");
    if (pinInp) { pinInp.value = ""; pinInp.focus(); }
    updateGitHubConnectionStatus();
    showAlert(uiStr(
      "🔒 सुरक्षेसाठी ३० मिनिटे निष्क्रिय राहिल्याने डॅशबोर्ड ऑटो-लॉक झाले (तुमचे ड्राफ्ट्स सुरक्षित आहेत).",
      "🔒 Dashboard auto-locked after 30 minutes of inactivity (your drafts are safe).",
      "🔒 सुरक्षा के लिए ३० मिनट निष्क्रिय रहने पर डैशबोर्ड ऑटो-लॉक हुआ (आपके ड्राफ्ट सुरक्षित हैं)।"
    ), "amber");
  }, INACTIVITY_AUTO_LOCK_MS);
}

let inactivityAutoLockBound = false;
function initInactivityAutoLock() {
  if (!inactivityAutoLockBound) {
    inactivityAutoLockBound = true;
    ["mousemove", "keydown", "click", "touchstart", "scroll"].forEach(evt => {
      window.addEventListener(evt, () => {
        if (sessionStorage.getItem("ved_admin_unlocked") === "true") {
          resetInactivityAutoLockTimer();
        }
      }, { passive: true });
    });
  }
  resetInactivityAutoLockTimer();
}

// १७. ॲप इनिशिअलायझेशन & व्हॉल्ट ऑटो-डिटेक्ट
async function initApp() {
  try {
    // Purge any legacy plaintext token from persistent localStorage
    localStorage.removeItem("ved_github_token");

    // १. WebCrypto की त्वरित तयार करा जेणेकरून डेटा तात्काळ डिक्रिप्ट करता येईल
    await initCryptoKey();

    // आजच्या तारखेनुसार चालू महिना व वर्ष ऑटो-सेट करणे
    const todayNow = new Date();
    currentYear = todayNow.getFullYear();
    currentMonth = todayNow.getMonth() + 1;
    if (currentYear < 2026) currentYear = 2026;

    applyDashboardLanguageUI(activeLang);
    renderLanguageTabsUI();
    renderCalendarWeekdayHeaders();
    setupMonthTabs();
    setupEventListeners();
    initEventTitlesModalUI();
    initWhatsappPhotosSectionUI();
    initMarathiPhoneticTyping();
    initInactivityAutoLock();

    const savedRepo = localStorage.getItem("ved_github_repo") || "rushikesh143143/VedDindarshika";
    const savedBranch = localStorage.getItem("ved_github_branch") || "main";

    if (document.getElementById("inputRepoName")) document.getElementById("inputRepoName").value = savedRepo;
    if (document.getElementById("inputBranchName")) document.getElementById("inputBranchName").value = savedBranch;

    updateGitHubConnectionStatus();

    // २. पेज उघडताच २०२६ आणि २०२७ चे खरेखुरे डेटा समांतर (Parallel) लोड करा!
    await loadBothYears(false);

    // ३. सेशन लॉक स्थिती तपासा
    const isUnlocked = sessionStorage.getItem("ved_admin_unlocked") === "true";
    const sessionToken = sessionStorage.getItem("ved_github_token");

    // Fetch latest admin_vault.enc in background
    await loadVaultData(true).catch(() => null);

    if (isUnlocked) {
      document.getElementById("pinLockModal").classList.add("hidden");
      updatePublishButtonState();
      if (!isValidGitHubTokenFormat(sessionToken)) {
        githubTokenExpiredState = false;
        updateGitHubConnectionStatus();
        openSettingsForKeyUpdate(uiStr(
          "डॅशबोर्ड अनलॉक आहे, पण GitHub Key उपलब्ध नाही — कृपया नवीन Key पेस्ट करून सेव्ह करा.",
          "Dashboard is unlocked, but GitHub Key is missing — please paste and save a new Key.",
          "डैशबोर्ड अनलॉक है, लेकिन GitHub Key उपलब्ध नहीं है — कृपया नई Key पेस्ट करके सेव करें।"
        ));
      } else {
        const liveCheck = await verifyGitHubTokenLive(sessionToken);
        if (liveCheck.expired) {
          githubTokenExpiredState = true;
          updateGitHubConnectionStatus();
          openSettingsForKeyUpdate(uiStr(
            "तुमची GitHub Key एक्सपायर झाली आहे (401)! कृपया नवीन Key पेस्ट करून सेव्ह करा.",
            "Your GitHub Key has expired (401)! Please paste and save a new Key.",
            "आपकी GitHub Key समाप्त हो गई है (401)! कृपया नई Key पेस्ट करके सेव करें।"
          ));
        } else {
          githubTokenExpiredState = false;
          updateGitHubConnectionStatus();
          // जर आधीच अनलॉक असेल आणि न पब्लिश केलेले बदल नसतील तरच GitHub वरून ताजे बदल आणा
          if (!getAnyUnsavedChanges()) {
            loadLiveDataFromGitHub().catch(e => console.warn(e));
          }
        }
      }
    } else {
      // ALWAYS keep locked until PIN is entered
      document.getElementById("pinLockModal").classList.remove("hidden");
      setTimeout(() => {
        const inp = document.getElementById("inputPinCode");
        if (inp) inp.focus();
      }, 200);
    }

  } catch (err) {
    console.error("Dashboard init error:", err);
  }
}

// १८. हायब्रिड मराठी फोनेटिक टायपिंग (Google Input Tools + Offline Fallback)
let marathiTypingEnabled = true;
const marathiTranslitCache = new Map();
let marathiTypingState = {
  activeEl: null,
  word: "",
  wordStart: 0,
  wordEnd: 0,
  suggestions: [],
  selectedIndex: 0,
  source: "Offline",
  debounceTimer: null,
  abortController: null,
  skipNextInput: false
};

const MARATHI_TYPING_IGNORED_IDS = new Set([
  "inputPinCode",
  "inputVaultPin",
  "inputGitHubToken",
  "inputRepoName",
  "inputBranchName",
  "cfgInterstitialInterval",
  "aartiInputEmoji"
]);

function isMarathiTranslitTarget(el) {
  if (!el || !el.tagName) return false;
  const tag = el.tagName.toUpperCase();
  if (tag !== "INPUT" && tag !== "TEXTAREA") return false;
  if (tag === "INPUT") {
    const t = (el.type || "text").toLowerCase();
    if (t !== "text" && t !== "search") return false;
  }
  if (el.readOnly || el.disabled) return false;
  if (el.id && MARATHI_TYPING_IGNORED_IDS.has(el.id)) return false;
  return true;
}

function offlineTransliterateToMarathi(rawWord) {
  if (!rawWord) return "";
  const w = rawWord;
  const vowelsIndep = [
    ["aa", "आ"], ["ai", "ऐ"], ["au", "औ"], ["ou", "औ"],
    ["ee", "ई"], ["ii", "ई"], ["oo", "ऊ"], ["uu", "ऊ"],
    ["ru", "ऋ"], ["ri", "ऋ"],
    ["a", "अ"], ["A", "आ"], ["i", "इ"], ["I", "ई"],
    ["u", "उ"], ["U", "ऊ"], ["e", "ए"], ["o", "ओ"]
  ];
  const vowelMatras = [
    ["aa", "ा"], ["ai", "ै"], ["au", "ौ"], ["ou", "ौ"],
    ["ee", "ी"], ["ii", "ी"], ["oo", "ू"], ["uu", "ू"],
    ["ru", "ृ"], ["ri", "ृ"],
    ["a", ""], ["A", "ा"], ["i", "ि"], ["I", "ी"],
    ["u", "ु"], ["U", "ू"], ["e", "े"], ["o", "ो"]
  ];
  const consonants = [
    ["dny", "ज्ञ"], ["gya", "ज्ञ"], ["ksh", "क्ष"], ["shr", "श्र"],
    ["chh", "छ"], ["Th", "ठ"], ["Dh", "ढ"],
    ["kh", "ख"], ["gh", "घ"], ["ch", "च"], ["jh", "झ"],
    ["th", "थ"], ["dh", "ध"], ["ph", "फ"], ["bh", "भ"],
    ["sh", "श"], ["Sh", "ष"], ["tr", "त्र"], ["ny", "ञ"],
    ["k", "क"], ["g", "ग"], ["c", "च"], ["j", "ज"],
    ["T", "ट"], ["D", "ड"], ["N", "ण"], ["L", "ळ"],
    ["t", "त"], ["d", "द"], ["n", "न"], ["p", "प"],
    ["f", "फ"], ["b", "ब"], ["m", "म"], ["y", "य"],
    ["r", "र"], ["l", "ल"], ["v", "व"], ["w", "व"],
    ["s", "स"], ["S", "ष"], ["h", "ह"], ["q", "क"],
    ["x", "क्ष"], ["z", "झ"]
  ];

  const matchFromList = (str, idx, list) => {
    for (let i = 0; i < list.length; i++) {
      const key = list[i][0];
      if (str.startsWith(key, idx)) return list[i];
    }
    return null;
  };

  let out = "";
  let i = 0;
  let prevWasConsonant = false;

  while (i < w.length) {
    const cMatch = matchFromList(w, i, consonants);
    if (cMatch) {
      if (prevWasConsonant) {
        out += "्";
      }
      out += cMatch[1];
      i += cMatch[0].length;
      prevWasConsonant = true;

      const mMatch = matchFromList(w, i, vowelMatras);
      if (mMatch) {
        out += mMatch[1];
        i += mMatch[0].length;
        prevWasConsonant = false;
      }
      continue;
    }

    const vMatch = matchFromList(w, i, vowelsIndep);
    if (vMatch) {
      out += vMatch[1];
      i += vMatch[0].length;
      prevWasConsonant = false;
      continue;
    }

    out += w[i];
    i += 1;
    prevWasConsonant = false;
  }

  return out;
}

function updateMarathiTypingButtonUI() {
  const btn = document.getElementById("btnToggleMarathiTyping");
  if (!btn) return;
  if (marathiTypingEnabled) {
    btn.className = "bg-emerald-500/90 hover:bg-emerald-600 text-white text-xs sm:text-sm font-bold px-3 py-2 rounded-lg transition flex items-center gap-1.5 border border-emerald-300/60 shadow-sm";
    btn.innerHTML = `<span class="font-extrabold">अ/A</span><span class="hidden sm:inline">${uiStr("मराठी: ON", "Marathi: ON", "मराठी: ON")}</span><span class="sm:hidden">ON</span>`;
  } else {
    btn.className = "bg-white/10 hover:bg-white/20 text-white/80 text-xs sm:text-sm font-semibold px-3 py-2 rounded-lg transition flex items-center gap-1.5 border border-white/20";
    btn.innerHTML = `<span class="font-extrabold">A</span><span class="hidden sm:inline">${uiStr("मराठी: OFF", "Marathi: OFF", "मराठी: OFF")}</span><span class="sm:hidden">OFF</span>`;
  }
}

function hideMarathiSuggestPopup() {
  const popup = document.getElementById("marathiSuggestPopup");
  if (popup) popup.classList.add("hidden");
  if (marathiTypingState.debounceTimer) {
    clearTimeout(marathiTypingState.debounceTimer);
    marathiTypingState.debounceTimer = null;
  }
  if (marathiTypingState.abortController) {
    try { marathiTypingState.abortController.abort(); } catch (_) {}
    marathiTypingState.abortController = null;
  }
  marathiTypingState.word = "";
  marathiTypingState.suggestions = [];
  marathiTypingState.selectedIndex = 0;
}

function positionMarathiSuggestPopup(el) {
  const popup = document.getElementById("marathiSuggestPopup");
  if (!popup || !el) return;
  const rect = el.getBoundingClientRect();
  const vw = window.innerWidth || document.documentElement.clientWidth;
  const vh = window.innerHeight || document.documentElement.clientHeight;

  popup.style.left = `${Math.max(8, Math.min(rect.left, vw - 260))}px`;
  if (rect.bottom + 130 < vh) {
    popup.style.top = `${rect.bottom + 6}px`;
    popup.style.bottom = "auto";
  } else {
    popup.style.top = "auto";
    popup.style.bottom = `${Math.max(8, vh - rect.top + 6)}px`;
  }
}

function renderMarathiSuggestPopup() {
  const popup = document.getElementById("marathiSuggestPopup");
  const srcEl = document.getElementById("marathiSuggestSourceWord");
  const badgeEl = document.getElementById("marathiSuggestEngineBadge");
  const listEl = document.getElementById("marathiSuggestList");

  if (!popup || !listEl || !marathiTypingState.word || marathiTypingState.suggestions.length === 0) {
    if (popup) popup.classList.add("hidden");
    return;
  }

  if (srcEl) srcEl.textContent = marathiTypingState.word;
  if (badgeEl) {
    if (marathiTypingState.source === "Google") {
      badgeEl.className = "text-[10px] font-bold px-1.5 py-0.5 rounded bg-emerald-50 text-emerald-700 border border-emerald-200";
      badgeEl.textContent = "Google";
    } else {
      badgeEl.className = "text-[10px] font-bold px-1.5 py-0.5 rounded bg-amber-50 text-amber-800 border border-amber-200";
      badgeEl.textContent = "Offline";
    }
  }

  listEl.innerHTML = "";
  marathiTypingState.suggestions.forEach((cand, idx) => {
    const btn = document.createElement("button");
    btn.type = "button";
    const isSel = idx === marathiTypingState.selectedIndex;
    btn.className = `px-2.5 py-1 rounded-lg text-xs sm:text-sm font-bold transition border ${
      isSel
        ? "bg-[#800000] text-white border-[#800000] shadow-sm"
        : "bg-slate-50 hover:bg-amber-50 text-slate-800 border-slate-200"
    }`;
    btn.textContent = cand;
    btn.onmousedown = (e) => {
      e.preventDefault();
      commitMarathiSuggestion(idx, " ");
    };
    listEl.appendChild(btn);
  });

  popup.classList.remove("hidden");
  positionMarathiSuggestPopup(marathiTypingState.activeEl);
}

function commitMarathiSuggestion(idx = marathiTypingState.selectedIndex, appendStr = "") {
  const el = marathiTypingState.activeEl;
  const suggestions = marathiTypingState.suggestions;
  const word = marathiTypingState.word;
  if (!el || !word) {
    hideMarathiSuggestPopup();
    return false;
  }

  const chosen = (suggestions[idx] || offlineTransliterateToMarathi(word) || word) + appendStr;
  const val = el.value || "";
  const start = marathiTypingState.wordStart;
  const end = marathiTypingState.wordEnd;

  if (val.slice(start, end) !== word) {
    hideMarathiSuggestPopup();
    return false;
  }

  const newVal = val.slice(0, start) + chosen + val.slice(end);
  const newCursor = start + chosen.length;

  marathiTypingState.skipNextInput = true;
  el.value = newVal;
  try {
    el.setSelectionRange(newCursor, newCursor);
  } catch (_) {}

  el.dispatchEvent(new Event("input", { bubbles: true }));
  hideMarathiSuggestPopup();
  return true;
}

async function fetchGoogleMarathiSuggestions(word) {
  const key = word.toLowerCase();
  if (marathiTranslitCache.has(key)) {
    return marathiTranslitCache.get(key);
  }

  if (marathiTypingState.abortController) {
    try { marathiTypingState.abortController.abort(); } catch (_) {}
  }
  const controller = new AbortController();
  marathiTypingState.abortController = controller;

  const url = `https://inputtools.google.com/request?text=${encodeURIComponent(word)}&itc=mr-t-i0-und&num=5&cp=0&cs=1&ie=utf-8&oe=utf-8`;
  const res = await fetch(url, { signal: controller.signal });
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  const data = await res.json();

  if (Array.isArray(data) && data[0] === "SUCCESS" && Array.isArray(data[1]) && data[1][0] && Array.isArray(data[1][0][1])) {
    const candidates = data[1][0][1].filter(Boolean);
    if (candidates.length > 0) {
      if (marathiTranslitCache.size > 500) marathiTranslitCache.clear();
      marathiTranslitCache.set(key, candidates);
      return candidates;
    }
  }
  return null;
}

function convertAsciiDigitsToMarathi(str) {
  return String(str).replace(/[0-9]/g, (d) => MARATHI_DIGITS[Number(d)]);
}

function handleMarathiTypingInput(el) {
  if (!marathiTypingEnabled || !isMarathiTranslitTarget(el)) return;

  let cursorPos = typeof el.selectionStart === "number" ? el.selectionStart : (el.value || "").length;
  const rawVal = el.value || "";
  if (/[0-9]/.test(rawVal)) {
    const convertedDigitsVal = convertAsciiDigitsToMarathi(rawVal);
    if (convertedDigitsVal !== rawVal) {
      marathiTypingState.skipNextInput = true;
      el.value = convertedDigitsVal;
      try {
        el.setSelectionRange(cursorPos, cursorPos);
      } catch (_) {}
      el.dispatchEvent(new Event("input", { bubbles: true }));
    }
  }

  const beforeCursor = (el.value || "").slice(0, cursorPos);
  const match = beforeCursor.match(/([a-zA-Z]+)$/);

  if (!match) {
    hideMarathiSuggestPopup();
    return;
  }

  const word = match[1];
  const wordStart = cursorPos - word.length;
  const wordEnd = cursorPos;

  marathiTypingState.activeEl = el;
  marathiTypingState.word = word;
  marathiTypingState.wordStart = wordStart;
  marathiTypingState.wordEnd = wordEnd;
  marathiTypingState.selectedIndex = 0;

  const key = word.toLowerCase();
  if (marathiTranslitCache.has(key)) {
    const cached = marathiTranslitCache.get(key);
    marathiTypingState.suggestions = [...cached, word];
    marathiTypingState.source = "Google";
    renderMarathiSuggestPopup();
    return;
  }

  const offlineWord = offlineTransliterateToMarathi(word);
  marathiTypingState.suggestions = offlineWord && offlineWord !== word ? [offlineWord, word] : [word];
  marathiTypingState.source = "Offline";
  renderMarathiSuggestPopup();

  if (marathiTypingState.debounceTimer) {
    clearTimeout(marathiTypingState.debounceTimer);
  }
  marathiTypingState.debounceTimer = setTimeout(async () => {
    try {
      const googleList = await fetchGoogleMarathiSuggestions(word);
      if (googleList && googleList.length > 0 && marathiTypingState.activeEl === el && marathiTypingState.word === word) {
        const merged = [...googleList];
        if (!merged.includes(word)) merged.push(word);
        marathiTypingState.suggestions = merged;
        marathiTypingState.source = "Google";
        marathiTypingState.selectedIndex = 0;
        renderMarathiSuggestPopup();
      }
    } catch (_) {
      // Offline fallback आधीपासूनच दाखवले आहे
    }
  }, 90);
}

function initMarathiPhoneticTyping() {
  try {
    const saved = localStorage.getItem("ved_marathi_typing");
    marathiTypingEnabled = saved === null ? true : saved === "true";
  } catch (_) {
    marathiTypingEnabled = true;
  }
  updateMarathiTypingButtonUI();

  const toggleMode = () => {
    marathiTypingEnabled = !marathiTypingEnabled;
    try { localStorage.setItem("ved_marathi_typing", String(marathiTypingEnabled)); } catch (_) {}
    updateMarathiTypingButtonUI();
    if (!marathiTypingEnabled) hideMarathiSuggestPopup();
    showAlert(
      marathiTypingEnabled
        ? uiStr("✓ मराठी फोनेटिक टायपिंग चालू केले (इंग्लिशमधून मराठी लिहा)", "✓ Marathi phonetic typing enabled", "✓ मराठी फ़ोनेटिक टाइपिंग चालू की गई")
        : uiStr("ℹ️ मराठी टायपिंग बंद केले (नेहमीचे इंग्लिश टायपिंग)", "ℹ️ Marathi phonetic typing disabled (standard typing)", "ℹ️ मराठी टाइपिंग बंद की गई (सामान्य टाइपिंग)"),
      marathiTypingEnabled ? "green" : "blue"
    );
  };

  const btnToggle = document.getElementById("btnToggleMarathiTyping");
  if (btnToggle) btnToggle.onclick = toggleMode;

  document.addEventListener("input", (e) => {
    if (marathiTypingState.skipNextInput) {
      marathiTypingState.skipNextInput = false;
      return;
    }
    handleMarathiTypingInput(e.target);
  });

  document.addEventListener("keydown", (e) => {
    if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "m") {
      e.preventDefault();
      toggleMode();
      return;
    }

    if (!marathiTypingEnabled || !marathiTypingState.word || marathiTypingState.suggestions.length === 0) return;
    if (document.activeElement !== marathiTypingState.activeEl) return;

    if (e.key === " ") {
      e.preventDefault();
      commitMarathiSuggestion(marathiTypingState.selectedIndex, " ");
    } else if (e.key === "Enter") {
      e.preventDefault();
      const suffix = marathiTypingState.activeEl.tagName.toUpperCase() === "TEXTAREA" ? "\n" : "";
      commitMarathiSuggestion(marathiTypingState.selectedIndex, suffix);
    } else if (e.key === "Tab") {
      e.preventDefault();
      commitMarathiSuggestion(marathiTypingState.selectedIndex, "");
    } else if (e.key === "ArrowDown" || e.key === "ArrowRight") {
      if (marathiTypingState.suggestions.length > 1) {
        e.preventDefault();
        marathiTypingState.selectedIndex = (marathiTypingState.selectedIndex + 1) % marathiTypingState.suggestions.length;
        renderMarathiSuggestPopup();
      }
    } else if (e.key === "ArrowUp" || e.key === "ArrowLeft") {
      if (marathiTypingState.suggestions.length > 1) {
        e.preventDefault();
        marathiTypingState.selectedIndex = (marathiTypingState.selectedIndex - 1 + marathiTypingState.suggestions.length) % marathiTypingState.suggestions.length;
        renderMarathiSuggestPopup();
      }
    } else if (e.key === "Escape") {
      e.preventDefault();
      hideMarathiSuggestPopup();
    }
  });

  document.addEventListener("focusout", (e) => {
    if (e.target === marathiTypingState.activeEl) {
      setTimeout(() => {
        if (document.activeElement !== marathiTypingState.activeEl) {
          hideMarathiSuggestPopup();
        }
      }, 160);
    }
  });
}

if (document.readyState === "loading") {
  document.addEventListener("DOMContentLoaded", initApp);
} else {
  initApp();
}

// =========================================================================
// १९. स्टेटस फोटो व्यवस्थापन व 1728×2466 कार्ड जनरेटर (Status Photos Module)
// =========================================================================

const SP_MONTH_NAMES_MR = ["जानेवारी", "फेब्रुवारी", "मार्च", "एप्रिल", "मे", "जून", "जुलै", "ऑगस्ट", "सप्टेंबर", "ऑक्टोबर", "नोव्हेंबर", "डिसेंबर"];

function updateStatusPhotosBadges() {
  const count = (activeStatusPhotosManifest?.items || []).length;
  const badge = document.getElementById("statusPhotosCountBadge");
  if (badge) badge.textContent = toMarathiDigits(count);
  const homeCount = document.getElementById("homePhotosCountVal");
  if (homeCount) homeCount.textContent = toMarathiDigits(count);
  const lbl = document.getElementById("lblStatusPhotosVersion");
  if (lbl) lbl.textContent = toMarathiDigits(activeVersionConfig.status_photos_version || activeStatusPhotosManifest?.version || 1);
}

async function loadStatusPhotosManifest(preferGitHub = false) {
  try {
    if (!preferGitHub) {
      const draftRaw = localStorage.getItem(lsKey("draft_status_photos_manifest"));
      if (draftRaw) {
        activeStatusPhotosManifest = JSON.parse(draftRaw);
        updateStatusPhotosBadges();
        return;
      }
    }
  } catch (_) {}

  const dataPrefix = getLangDataPrefix();
  if (preferGitHub) {
    try {
      const ghFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, `${dataPrefix}status_photos_manifest.json`).catch(() => null);
      if (ghFile && ghFile.content) {
        activeStatusPhotosManifest = JSON.parse(base64ToUtf8(ghFile.content));
        sessionStorage.setItem(ssKey("status_photos_manifest"), JSON.stringify(activeStatusPhotosManifest));
        updateStatusPhotosBadges();
        return;
      }
    } catch (_) {}
  }

  try {
    const loaded = await fetchDashboardDataFile("status_photos_manifest.json", "json");
    if (loaded && Array.isArray(loaded.items)) {
      activeStatusPhotosManifest = loaded;
      sessionStorage.setItem(ssKey("status_photos_manifest"), JSON.stringify(loaded));
      updateStatusPhotosBadges();
      return;
    }
  } catch (_) {}

  activeStatusPhotosManifest = { version: 1, last_updated: "", items: [] };
  updateStatusPhotosBadges();
}

function saveStatusPhotosDraft() {
  try {
    localStorage.setItem(lsKey("draft_status_photos_manifest"), JSON.stringify(activeStatusPhotosManifest));
    if (Object.keys(pendingStatusPhotoUploads || {}).length > 0) {
      localStorage.setItem(lsKey("draft_sp_uploads"), JSON.stringify(pendingStatusPhotoUploads));
    } else {
      localStorage.removeItem(lsKey("draft_sp_uploads"));
    }
    if (pendingStatusPhotoDeletes && pendingStatusPhotoDeletes.size > 0) {
      localStorage.setItem(lsKey("draft_sp_deletes"), JSON.stringify(Array.from(pendingStatusPhotoDeletes)));
    } else {
      localStorage.removeItem(lsKey("draft_sp_deletes"));
    }
  } catch (_) {}
  hasStatusPhotosChanges = true;
  setHasUnsavedChanges(true);
  updateStatusPhotosBadges();
}

function normalizeTitleEventKeyJS(val) {
  return (val || "").trim().replace(/\s+/g, " ").toLowerCase();
}

async function loadStatusTitlesConfig(preferGitHub = false) {
  try {
    if (!preferGitHub) {
      const draftRaw = localStorage.getItem(lsKey("draft_status_titles"));
      if (draftRaw) {
        const parsed = JSON.parse(draftRaw);
        if (parsed && Array.isArray(parsed.master_titles)) {
          activeStatusTitlesConfig = parsed;
          if (!activeStatusTitlesConfig.event_titles) activeStatusTitlesConfig.event_titles = {};
          return;
        }
      }
    }
  } catch (_) {}

  const dataPrefix = getLangDataPrefix();
  if (preferGitHub) {
    try {
      const ghFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, `${dataPrefix}status_titles.json`).catch(() => null);
      if (ghFile && ghFile.content) {
        const parsed = JSON.parse(base64ToUtf8(ghFile.content));
        if (parsed && Array.isArray(parsed.master_titles)) {
          activeStatusTitlesConfig = parsed;
          if (!activeStatusTitlesConfig.event_titles) activeStatusTitlesConfig.event_titles = {};
          sessionStorage.setItem(ssKey("status_titles"), JSON.stringify(activeStatusTitlesConfig));
          return;
        }
      }
    } catch (_) {}
  }

  try {
    const loaded = await fetchDashboardDataFile("status_titles.json", "json");
    if (loaded && Array.isArray(loaded.master_titles)) {
      activeStatusTitlesConfig = loaded;
      if (!activeStatusTitlesConfig.event_titles) activeStatusTitlesConfig.event_titles = {};
      sessionStorage.setItem(ssKey("status_titles"), JSON.stringify(loaded));
      return;
    }
  } catch (_) {}

  activeStatusTitlesConfig = { version: 1, last_updated: "", master_titles: [...getDefaultMasterTitles()], event_titles: {} };
}

function saveStatusTitlesDraft() {
  try {
    localStorage.setItem(lsKey("draft_status_titles"), JSON.stringify(activeStatusTitlesConfig));
  } catch (_) {}
  hasStatusTitlesChanges = true;
  setHasUnsavedChanges(true);
}

function findEventTitlesMapKeyJS(eventName) {
  const map = activeStatusTitlesConfig?.event_titles || {};
  const rawN = normalizeTitleEventKeyJS(eventName);
  const cleanN = normalizeTitleEventKeyJS(cleanEventNameJS(eventName));
  if (!rawN) return null;
  for (const k of Object.keys(map)) {
    if (normalizeTitleEventKeyJS(k) === rawN) return k;
  }
  for (const k of Object.keys(map)) {
    const kR = normalizeTitleEventKeyJS(k);
    const kC = normalizeTitleEventKeyJS(cleanEventNameJS(k));
    if (kR === cleanN || kC === rawN || kC === cleanN) return k;
  }
  return null;
}

function resolveEventTitlesJS(eventName) {
  if (!eventName) return [];
  const existingKey = findEventTitlesMapKeyJS(eventName);
  if (existingKey && Array.isArray(activeStatusTitlesConfig.event_titles[existingKey])) {
    return activeStatusTitlesConfig.event_titles[existingKey].map(t => (t || "").trim()).filter(Boolean);
  }
  const defs = getHonorificDefaultsJS(eventName);
  return defs.salutation ? [defs.salutation] : [];
}

function openEventTitlesPickerModal(eventName) {
  etpCurrentEventName = (eventName || "").trim();
  if (!Array.isArray(activeStatusTitlesConfig.master_titles) || activeStatusTitlesConfig.master_titles.length === 0) {
    activeStatusTitlesConfig.master_titles = [...getDefaultMasterTitles()];
  }
  if (!activeStatusTitlesConfig.event_titles) activeStatusTitlesConfig.event_titles = {};

  const subEl = document.getElementById("etpEventSubtitle");
  if (subEl) {
    subEl.textContent = etpCurrentEventName
      ? uiStr(`प्रसंग: ${etpCurrentEventName}`, `Event: ${etpCurrentEventName}`, `प्रसंग: ${etpCurrentEventName}`)
      : uiStr("मास्टर शीर्षक यादी व्यवस्थापन", "Manage Master Title List", "मास्टर शीर्षक सूची प्रबंधन");
  }

  const currentAssigned = etpCurrentEventName ? resolveEventTitlesJS(etpCurrentEventName) : [];
  currentAssigned.forEach(t => {
    if (!activeStatusTitlesConfig.master_titles.includes(t)) {
      activeStatusTitlesConfig.master_titles.unshift(t);
    }
  });
  etpDraftSelectedSet = new Set(currentAssigned);

  const inp = document.getElementById("etpNewTitleInput");
  if (inp) inp.value = "";
  renderEventTitlesPickerList();
  document.getElementById("eventTitlesPickerModal")?.classList.remove("hidden");
}

function renderEventTitlesPickerList() {
  const container = document.getElementById("etpMasterListContainer");
  const cntEl = document.getElementById("etpSelectedCount");
  if (!container) return;

  const master = activeStatusTitlesConfig.master_titles || [];
  if (cntEl) cntEl.textContent = toMarathiDigits(etpDraftSelectedSet.size);

  if (master.length === 0) {
    container.innerHTML = `<div class="p-4 text-center text-slate-400 italic border border-dashed border-slate-300 rounded-xl">${uiStr(
      "मास्टर यादी रिकामी आहे. वरून नवीन शीर्षक जोडा.",
      "Master list is empty. Add a new title above.",
      "मास्टर सूची खाली है। ऊपर से नया शीर्षक जोड़ें।"
    )}</div>`;
    return;
  }

  container.innerHTML = "";
  master.forEach((titleStr, idx) => {
    const isSel = etpDraftSelectedSet.has(titleStr);
    const row = document.createElement("div");
    row.className = `flex items-center justify-between gap-2 p-2.5 rounded-xl border transition ${
      isSel ? "bg-indigo-50/90 border-indigo-300 shadow-xs" : "bg-slate-50 border-slate-200 hover:bg-slate-100/70"
    }`;

    const label = document.createElement("label");
    label.className = "flex items-center gap-2.5 flex-1 min-w-0 cursor-pointer";
    const cb = document.createElement("input");
    cb.type = "checkbox";
    cb.className = "w-4 h-4 accent-indigo-700 rounded cursor-pointer shrink-0";
    cb.checked = isSel;
    cb.onchange = () => {
      if (cb.checked) etpDraftSelectedSet.add(titleStr);
      else etpDraftSelectedSet.delete(titleStr);
      renderEventTitlesPickerList();
    };
    const span = document.createElement("span");
    span.className = `text-xs font-bold truncate ${isSel ? "text-indigo-950" : "text-slate-700"}`;
    span.textContent = titleStr;
    label.appendChild(cb);
    label.appendChild(span);

    const actions = document.createElement("div");
    actions.className = "flex items-center gap-1 shrink-0";

    const editBtn = document.createElement("button");
    editBtn.type = "button";
    editBtn.className = "px-2 py-1 text-[11px] font-bold rounded-lg bg-amber-50 hover:bg-amber-100 text-amber-900 border border-amber-200 cursor-pointer";
    editBtn.textContent = "✏️";
    editBtn.title = uiStr("शीर्षक बदला", "Edit title", "शीर्षक बदलें");
    editBtn.onclick = () => {
      const updated = prompt(uiStr("शीर्षक संपादित करा:", "Edit title:", "शीर्षक संपादित करें:"), titleStr);
      if (updated === null) return;
      const cleanUpd = updated.trim();
      if (!cleanUpd || cleanUpd === titleStr) return;
      activeStatusTitlesConfig.master_titles[idx] = cleanUpd;
      if (etpDraftSelectedSet.has(titleStr)) {
        etpDraftSelectedSet.delete(titleStr);
        etpDraftSelectedSet.add(cleanUpd);
      }
      Object.keys(activeStatusTitlesConfig.event_titles || {}).forEach(k => {
        activeStatusTitlesConfig.event_titles[k] = (activeStatusTitlesConfig.event_titles[k] || []).map(x => x === titleStr ? cleanUpd : x);
      });
      saveStatusTitlesDraft();
      renderEventTitlesPickerList();
    };

    const delBtn = document.createElement("button");
    delBtn.type = "button";
    delBtn.className = "px-2 py-1 text-[11px] font-bold rounded-lg bg-red-50 hover:bg-red-100 text-red-700 border border-red-200 cursor-pointer";
    delBtn.textContent = "🗑️";
    delBtn.title = uiStr("मास्टर यादीतून काढा", "Remove from master list", "मास्टर सूची से हटाएं");
    delBtn.onclick = () => {
      if (!confirm(uiStr(
        `"${titleStr}" हे शीर्षक मास्टर यादीतून कायमचे काढायचे का?`,
        `Permanently remove "${titleStr}" from the master list?`,
        `क्या "${titleStr}" शीर्षक को मास्टर सूची से स्थायी रूप से हटाएं?`
      ))) return;
      activeStatusTitlesConfig.master_titles.splice(idx, 1);
      etpDraftSelectedSet.delete(titleStr);
      Object.keys(activeStatusTitlesConfig.event_titles || {}).forEach(k => {
        activeStatusTitlesConfig.event_titles[k] = (activeStatusTitlesConfig.event_titles[k] || []).filter(x => x !== titleStr);
      });
      saveStatusTitlesDraft();
      renderEventTitlesPickerList();
    };

    actions.appendChild(editBtn);
    actions.appendChild(delBtn);
    row.appendChild(label);
    row.appendChild(actions);
    container.appendChild(row);
  });

  // मास्टर यादीच्या शेवटी 'नवीन शीर्षक जोडा' पर्याय / बटण
  const addFooterBtn = document.createElement("button");
  addFooterBtn.type = "button";
  addFooterBtn.className = "w-full py-2.5 px-3 bg-indigo-50 hover:bg-indigo-100 text-indigo-800 font-extrabold text-xs rounded-xl border border-dashed border-indigo-300 flex items-center justify-center gap-1.5 cursor-pointer mt-2 transition";
  addFooterBtn.innerHTML = `<span>➕ ${uiStr("नवीन शीर्षक जोडा", "Add New Title", "नया शीर्षक जोड़ें")}</span>`;
  addFooterBtn.onclick = () => {
    const val = prompt(uiStr(
      "नवीन मुख्य शीर्षक टाका (उदा. ॥ शुभ दीपावली ॥):",
      "Enter new header title (e.g. || Happy Diwali ||):",
      "नया मुख्य शीर्षक दर्ज करें (उदा. ॥ शुभ दीपावली ॥):"
    ));
    if (!val) return;
    const cleanVal = val.trim();
    if (!cleanVal) return;
    if (!Array.isArray(activeStatusTitlesConfig.master_titles)) activeStatusTitlesConfig.master_titles = [];
    if (!activeStatusTitlesConfig.master_titles.includes(cleanVal)) {
      activeStatusTitlesConfig.master_titles.push(cleanVal);
    }
    etpDraftSelectedSet.add(cleanVal);
    saveStatusTitlesDraft();
    renderEventTitlesPickerList();
  };
  container.appendChild(addFooterBtn);
}

function addNewMasterTitleFromPicker() {
  const inp = document.getElementById("etpNewTitleInput");
  const raw = (inp?.value || "").trim();
  if (!raw) return;
  if (!Array.isArray(activeStatusTitlesConfig.master_titles)) activeStatusTitlesConfig.master_titles = [];
  if (!activeStatusTitlesConfig.master_titles.includes(raw)) {
    activeStatusTitlesConfig.master_titles.unshift(raw);
  }
  etpDraftSelectedSet.add(raw);
  if (inp) inp.value = "";
  saveStatusTitlesDraft();
  renderEventTitlesPickerList();
}

function saveEventTitlesPickerSelection() {
  if (etpCurrentEventName) {
    if (!activeStatusTitlesConfig.event_titles) activeStatusTitlesConfig.event_titles = {};
    const existingKey = findEventTitlesMapKeyJS(etpCurrentEventName);
    const targetKey = existingKey || etpCurrentEventName;
    const ordered = (activeStatusTitlesConfig.master_titles || []).filter(t => etpDraftSelectedSet.has(t));
    activeStatusTitlesConfig.event_titles[targetKey] = ordered;
    saveStatusTitlesDraft();
  }
  document.getElementById("eventTitlesPickerModal")?.classList.add("hidden");
  renderStatusFestivalCheckboxes();
  if (typeof applySpPreviewEventDefaults === "function") applySpPreviewEventDefaults();
  showAlert(uiStr(
    "✓ या इव्हेंटसाठी मुख्य शीर्षके जतन झाली! (लोकल सेव्ह / पब्लिश केल्यावर ॲपमध्ये अपडेट होईल)",
    "✓ Saved header titles for this event! (Will update in app after local save / live publish)",
    "✓ इस प्रसंग के लिए मुख्य शीर्षक सेव हुए! (लोकल सेव / पब्लिश के बाद ऐप में अपडेट होगा)"
  ), "green");
}

let etpListenersBound = false;
function initEventTitlesModalUI() {
  if (etpListenersBound) return;
  etpListenersBound = true;
  document.getElementById("btnCloseEventTitlesModal")?.addEventListener("click", () => document.getElementById("eventTitlesPickerModal")?.classList.add("hidden"));
  document.getElementById("btnCancelEventTitlesModal")?.addEventListener("click", () => document.getElementById("eventTitlesPickerModal")?.classList.add("hidden"));
  document.getElementById("btnSaveEventTitlesModal")?.addEventListener("click", saveEventTitlesPickerSelection);
  document.getElementById("btnEtpAddMasterTitle")?.addEventListener("click", addNewMasterTitleFromPicker);
  document.getElementById("etpNewTitleInput")?.addEventListener("keydown", e => {
    if (e.key === "Enter") { e.preventDefault(); addNewMasterTitleFromPicker(); }
  });
  document.getElementById("btnEtpSelectAll")?.addEventListener("click", () => {
    (activeStatusTitlesConfig.master_titles || []).forEach(t => etpDraftSelectedSet.add(t));
    renderEventTitlesPickerList();
  });
  document.getElementById("btnEtpClearAll")?.addEventListener("click", () => {
    etpDraftSelectedSet.clear();
    renderEventTitlesPickerList();
  });
}

function getDayFestivalsList(dayObj) {
  if (!dayObj) return [];
  const arr = [];
  for (let i = 1; i <= 8; i++) {
    const val = (dayObj[`festival ${i}`] || "").trim();
    if (val) arr.push(val);
  }
  return arr;
}

function getShareableDayFestivalsList(dayObj) {
  if (!dayObj) return [];
  if (Array.isArray(dayObj.shareableFestivals)) {
    const allFests = getDayFestivalsList(dayObj);
    return dayObj.shareableFestivals
      .map(s => (s || "").trim())
      .filter(s => s && (allFests.length === 0 || allFests.includes(s)));
  }
  return getDayFestivalsList(dayObj);
}

function cleanEventNameJS(raw) {
  let clean = (raw || "").trim();
  if (clean.includes("लक्ष्मीपूजन") && (clean.includes("अमावस्या") || clean.includes("अमावास्या"))) {
    return "लक्ष्मीपूजन";
  }
  return clean;
}

function detectEventSentimentJS(name) {
  const lower = String(name || "").toLowerCase();
  const tributeKw = ["महापरिनिर्वाण", "परिनिर्वाण", "पुण्यतिथी", "पुण्यतिथि", "स्मृतीदिन", "स्मृतिदिन", "हुतात्मा", "शहीद", "बलिदान", "समाधी", "समाधि", "निर्वाण दिन", "death anniversary", "punyatithi", "mahaparinirvan", "martyr"];
  const nationalKw = ["स्वातंत्र्य दिन", "स्वतंत्रता दिवस", "प्रजासत्ताक दिन", "गणतंत्र दिवस", "संविधान दिन", "संविधान दिवस", "महाराष्ट्र दिन", "बालदिन", "बाल दिवस", "शिक्षक दिन", "शिक्षक दिवस", "क्रांती दिन", "independence day", "republic day", "constitution day", "maharashtra day", "children's day", "teachers' day"];
  if (tributeKw.some(k => lower.includes(k))) return "TRIBUTE";
  if (nationalKw.some(k => lower.includes(k))) return "NATIONAL_DAY";
  return "CELEBRATION";
}

function getHonorificDefaultsJS(eventName) {
  const clean = cleanEventNameJS(eventName);
  const sentiment = detectEventSentimentJS(clean);
  if (sentiment === "TRIBUTE") {
    return {
      sentiment,
      salutation: uiStr("॥ पावन स्मृतीस शतशः प्रणाम ॥", "|| Humble Tributes ||", "॥ पावन स्मृति को शत-शत नमन ॥"),
      greeting: clean.includes("महापरिनिर्वाण") || clean.toLowerCase().includes("mahaparinirvan")
        ? uiStr(
            "त्यांच्या उत्तुंग विचारांना, कार्याला व त्यागाला कोटी कोटी प्रणाम आणि विनम्र अभिवादन!",
            "Humble tributes and salutes to their noble thoughts, legacy, and sacrifice!",
            "उनके महान विचारों, कार्यों और त्याग को कोटि-कोटि नमन एवं विनम्र श्रद्धांजलि!"
          )
        : uiStr(
            `${clean} निमित्त त्यांच्या पावन स्मृतीस त्रिवार वंदन व विनम्र अभिवादन!`,
            `Remembering and paying humble tributes on ${clean}!`,
            `${clean} के अवसर पर उनकी पावन स्मृति को सादर नमन एवं विनम्र श्रद्धांजलि!`
          )
    };
  }
  if (sentiment === "NATIONAL_DAY") {
    return {
      sentiment,
      salutation: clean.includes("महाराष्ट्र") || clean.toLowerCase().includes("maharashtra")
        ? uiStr("॥ जय जय महाराष्ट्र माझा ॥", "|| Jai Maharashtra ||", "॥ जय जय महाराष्ट्र ॥")
        : uiStr("॥ जय हिंद • वंदे मातरम् ॥", "|| Jai Hind • Vande Mataram ||", "॥ जय हिंद • वंदे मातरम् ॥"),
      greeting: uiStr(
        `${clean} निमित्त आपणास व आपल्या परिवारास मनःपूर्वक हार्दिक शुभेच्छा!`,
        `Warm wishes to you and your family on ${clean}!`,
        `${clean} के पावन अवसर पर आपको और आपके परिवार को हार्दिक शुभकामनाएं!`
      )
    };
  }
  return {
    sentiment,
    salutation: uiStr("॥ श्री गणेशाय नमः ॥", "|| Om Shri Ganeshaya Namah ||", "॥ श्री गणेशाय नमः ॥"),
    greeting: uiStr(
      "या मंगल दिनी आपणास व आपल्या परिवारास सुख, समाधान, समृद्धी आणि उत्तम आरोग्य लाभो, हीच ईश्वरचरणी प्रार्थना!",
      "Wishing you and your family joy, peace, prosperity, and good health on this auspicious day!",
      "इस मंगल दिवस पर आपको और आपके परिवार को सुख, शांति, समृद्धि और उत्तम स्वास्थ्य की हार्दिक शुभकामनाएं!"
    )
  };
}

function findMatchingPhotoItemInManifest(manifest, dateStr, eventStr) {
  const items = manifest?.items || [];
  if (items.length === 0) return null;
  const norm = s => (s || "").trim().replace(/\s+/g, " ").toLowerCase();
  const rawN = norm(eventStr);
  const cleanN = norm(cleanEventNameJS(eventStr));
  const sameEv = cand => {
    const cr = norm(cand);
    const cc = norm(cleanEventNameJS(cand));
    return cr === rawN || cr === cleanN || cc === rawN || cc === cleanN;
  };
  return items.find(it => (it.date || "").trim() === (dateStr || "").trim() && sameEv(it.event)) ||
         items.find(it => !!it.repeat_yearly && sameEv(it.event)) || null;
}

function findMatchingPhotoItemJS(dateStr, eventStr) {
  return findMatchingPhotoItemInManifest(activeStatusPhotosManifest, dateStr, eventStr);
}

function getStatusPhotoPreviewUrl(item, lang = activeLang) {
  if (!item) return null;
  const fName = item.file_name;
  const b = (lang === activeLang) ? null : langBuckets[lang];
  const pending = b ? (b.pendingStatusPhotoUploads || {}) : pendingStatusPhotoUploads;
  if (pending[fName]) {
    return `data:image/png;base64,${pending[fName]}`;
  }
  const dataPrefix = getLangDataPrefix(lang);
  if (isLocalDashboardHost()) return `data/${dataPrefix}${fName}?t=${Date.now()}`;
  return `https://veddindarshikadata.pages.dev/${dataPrefix}${fName}?t=${Date.now()}`;
}

function loadSpImageByUrl(url) {
  return new Promise(resolve => {
    if (!url) return resolve(null);
    if (spCachedImageObjects[url] && spCachedImageObjects[url].complete) {
      return resolve(spCachedImageObjects[url]);
    }
    const img = new Image();
    img.crossOrigin = "anonymous";
    img.onload = () => { spCachedImageObjects[url] = img; resolve(img); };
    img.onerror = () => resolve(null);
    img.src = url;
  });
}

let spQrCachedImg = null;
function loadSpQrCodeImg() {
  if (spQrCachedImg && spQrCachedImg.complete && spQrCachedImg.naturalWidth > 0) return Promise.resolve(spQrCachedImg);
  return new Promise(resolve => {
    const img = new Image();
    img.crossOrigin = "anonymous";
    img.onload = () => { spQrCachedImg = img; resolve(img); };
    img.onerror = () => resolve(null);
    img.src = "https://api.qrserver.com/v1/create-qr-code/?size=220x220&margin=4&data=" + encodeURIComponent("https://play.google.com/store/apps/details?id=com.marathi.vedcalendar");
  });
}

let spFloralArchCachedImg = null;
function loadSpFloralArchImg() {
  if (spFloralArchCachedImg && spFloralArchCachedImg.complete && spFloralArchCachedImg.naturalWidth > 0) {
    return Promise.resolve(spFloralArchCachedImg);
  }
  return new Promise(resolve => {
    const img = new Image();
    img.crossOrigin = "anonymous";
    img.onload = () => { spFloralArchCachedImg = img; resolve(img); };
    img.onerror = () => resolve(null);
    img.src = "assets/floral_arch.png";
  });
}

let spAppIconCachedImg = null;
function loadSpAppIconImg() {
  if (spAppIconCachedImg && spAppIconCachedImg.complete && spAppIconCachedImg.naturalWidth > 0) {
    return Promise.resolve(spAppIconCachedImg);
  }
  return new Promise(resolve => {
    const img = new Image();
    img.crossOrigin = "anonymous";
    img.onload = () => { spAppIconCachedImg = img; resolve(img); };
    img.onerror = () => resolve(null);
    img.src = "assets/app_icon_2027.png";
  });
}

function wrapTextLinesJS(ctx, text, maxWidth) {
  const words = (text || "").trim().split(/\s+/).filter(Boolean);
  if (words.length === 0) return [];
  const lines = [];
  let current = words[0];
  for (let i = 1; i < words.length; i++) {
    const test = current + " " + words[i];
    if (ctx.measureText(test).width <= maxWidth) {
      current = test;
    } else {
      lines.push(current);
      current = words[i];
    }
  }
  lines.push(current);
  return lines;
}

function drawRoundedRectPathJS(ctx, x, y, w, h, r) {
  const rad = Math.min(r, w / 2, h / 2);
  ctx.beginPath();
  ctx.moveTo(x + rad, y);
  ctx.lineTo(x + w - rad, y);
  ctx.quadraticCurveTo(x + w, y, x + w, y + rad);
  ctx.lineTo(x + w, y + h - rad);
  ctx.quadraticCurveTo(x + w, y + h, x + w - rad, y + h);
  ctx.lineTo(x + rad, y + h);
  ctx.quadraticCurveTo(x, y + h, x, y + h - rad);
  ctx.lineTo(x, y + rad);
  ctx.quadraticCurveTo(x, y, x + rad, y);
  ctx.closePath();
}

function drawFloralArchJS(ctx, cx, cy, radius, archImg = null) {
  if (archImg && archImg.naturalWidth > 0 && archImg.naturalHeight > 0) {
    const archW = radius * 2.66;
    const archH = archW * (archImg.naturalHeight / archImg.naturalWidth);
    const archX = cx - archW * 0.5000;
    const archY = cy - archH * 1.3853;
    ctx.drawImage(archImg, archX, archY, archW, archH);
    return;
  }
  const angles = [-135, -112, -90, -68, -45];
  angles.forEach((deg, idx) => {
    const rad = (deg * Math.PI) / 180;
    const r = radius + (idx === 2 ? 10 : 6);
    const fx = cx + Math.cos(rad) * r;
    const fy = cy + Math.sin(rad) * r;
    ctx.fillStyle = "#4E7D5B";
    ctx.beginPath(); ctx.arc(fx - 10, fy + 4, 6.5, 0, Math.PI * 2); ctx.fill();
    ctx.beginPath(); ctx.arc(fx + 10, fy + 4, 6.5, 0, Math.PI * 2); ctx.fill();
    const fR = idx === 2 ? 12 : 9;
    ctx.fillStyle = "#F5E9DC";
    for (let p = 0; p < 5; p++) {
      const pRad = (p * 72 * Math.PI) / 180;
      ctx.beginPath();
      ctx.arc(fx + Math.cos(pRad) * fR * 0.6, fy + Math.sin(pRad) * fR * 0.6, fR * 0.55, 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.fillStyle = "#D4AF37";
    ctx.beginPath(); ctx.arc(fx, fy, fR * 0.35, 0, Math.PI * 2); ctx.fill();
  });
}

function drawFallbackSymbolJS(ctx, cx, cy, radius, sentiment) {
  if (sentiment === "NATIONAL_DAY") {
    const r = radius * 0.54;
    ctx.strokeStyle = "#1E3A8A";
    ctx.lineWidth = 5;
    ctx.beginPath(); ctx.arc(cx, cy, r, 0, Math.PI * 2); ctx.stroke();
    ctx.fillStyle = "#1E3A8A";
    ctx.beginPath(); ctx.arc(cx, cy, 10, 0, Math.PI * 2); ctx.fill();
    ctx.lineWidth = 2.5;
    for (let i = 0; i < 24; i++) {
      const a = (i * 15 * Math.PI) / 180;
      ctx.beginPath(); ctx.moveTo(cx, cy); ctx.lineTo(cx + Math.cos(a) * r, cy + Math.sin(a) * r); ctx.stroke();
    }
    return;
  }
  const petalAngles = [-40, -20, 0, 20, 40];
  petalAngles.forEach((ang, idx) => {
    ctx.save();
    ctx.translate(cx, cy + 26);
    ctx.rotate((ang * Math.PI) / 180);
    ctx.fillStyle = idx % 2 === 0 ? "#C9A449" : "#E5C77B";
    ctx.beginPath(); ctx.ellipse(0, -30, 16, 32, 0, 0, Math.PI * 2); ctx.fill();
    ctx.restore();
  });
  ctx.fillStyle = "#8B5E1A";
  drawRoundedRectPathJS(ctx, cx - 54, cy + 24, 108, 26, 13); ctx.fill();
  ctx.fillStyle = "#F59E0B";
  ctx.beginPath();
  ctx.moveTo(cx, cy - 66);
  ctx.quadraticCurveTo(cx + 22, cy - 30, cx, cy - 14);
  ctx.quadraticCurveTo(cx - 22, cy - 30, cx, cy - 66);
  ctx.fill();
}

function drawImageInCircleWithCropJS(ctx, img, cx, cy, radius, cropState = null) {
  const D = radius * 2;
  const zoom = cropState?.zoom || 1;
  const panX = cropState?.panX || 0;
  const panY = cropState?.panY || 0;
  const baseScale = Math.max(D / img.width, D / img.height);
  const effScale = baseScale * zoom;
  const dw = img.width * effScale;
  const dh = img.height * effScale;
  const dx = cx - dw / 2 + panX * D;
  const dy = cy - dh / 2 + panY * D;
  ctx.drawImage(img, dx, dy, dw, dh);
}

const SP_CIRCLE_EXPORT_SIZE = 432; // कार्डवरील 1728x2466 मधील गोलाकार फ्रेमच्या आकाराशी 1:1 मॅच
const SP_MAX_FILE_KB = 1024; // कमाल 1 MB

function bakeCroppedStatusPhotoMeta(img, cropState) {
  const candidateSizes = [SP_CIRCLE_EXPORT_SIZE, 360, 300];
  let lastResult = { b64: "", kb: 0, size: SP_CIRCLE_EXPORT_SIZE };
  for (const size of candidateSizes) {
    const off = document.createElement("canvas");
    off.width = size;
    off.height = size;
    const oCtx = off.getContext("2d");
    oCtx.clearRect(0, 0, size, size);
    oCtx.save();
    oCtx.beginPath();
    oCtx.arc(size / 2, size / 2, size / 2, 0, Math.PI * 2);
    oCtx.clip();
    drawImageInCircleWithCropJS(oCtx, img, size / 2, size / 2, size / 2, cropState);
    oCtx.restore();
    const b64 = off.toDataURL("image/png").split(",")[1];
    const kb = Math.round((b64.length * 3) / 4 / 1024);
    lastResult = { b64, kb, size };
    if (kb <= SP_MAX_FILE_KB) break;
  }
  return lastResult;
}

function bakeCroppedStatusPhotoBase64(img, cropState) {
  return bakeCroppedStatusPhotoMeta(img, cropState).b64;
}

function drawRoundPortraitPreviewJS(canvas, portraitImg, sentiment = "TRIBUTE", cropState = null) {
  if (!canvas) return;
  const ctx = canvas.getContext("2d");
  const w = canvas.width, h = canvas.height;
  ctx.clearRect(0, 0, w, h);
  ctx.fillStyle = sentiment === "TRIBUTE" ? "#0D1C3A" : (sentiment === "NATIONAL_DAY" ? "#0D1B3E" : "#4A0712");
  ctx.fillRect(0, 0, w, h);

  const cx = w / 2, cy = h / 2, r = Math.min(w, h) * 0.42;
  const grad = ctx.createRadialGradient(cx, cy - 12, 8, cx, cy, r);
  grad.addColorStop(0, "#FAF3E5");
  grad.addColorStop(1, "#E3D5BE");
  ctx.fillStyle = grad;
  ctx.beginPath(); ctx.arc(cx, cy, r, 0, Math.PI * 2); ctx.fill();

  ctx.save();
  ctx.beginPath(); ctx.arc(cx, cy, r - 2, 0, Math.PI * 2); ctx.clip();
  if (portraitImg) {
    drawImageInCircleWithCropJS(ctx, portraitImg, cx, cy, r - 2, cropState);
  } else {
    drawFallbackSymbolJS(ctx, cx, cy, r, sentiment);
  }
  ctx.restore();

  ctx.strokeStyle = "#D4AF37";
  ctx.lineWidth = 5;
  ctx.beginPath(); ctx.arc(cx, cy, r, 0, Math.PI * 2); ctx.stroke();
}

async function renderStatusCardOnCanvasJS(canvas, opts) {
  if (!canvas) return;
  const ctx = canvas.getContext("2d");
  const outW = canvas.width, outH = canvas.height;
  const lw = 1080, lh = 1541.25;
  const scale = outW / lw;

  const [qrImg, appIconImg] = await Promise.all([
    loadSpQrCodeImg(),
    loadSpAppIconImg()
  ]);

  ctx.save();
  ctx.scale(scale, scale);

  const sentiment = opts.sentiment || detectEventSentimentJS(opts.eventName || "");
  const isTribute = sentiment === "TRIBUTE";
  const isNational = sentiment === "NATIONAL_DAY";

  const bgGrad = ctx.createLinearGradient(0, 0, 0, lh);
  if (isTribute) {
    bgGrad.addColorStop(0, "#162E54"); bgGrad.addColorStop(0.55, "#0D1C3A"); bgGrad.addColorStop(1, "#060D1E");
  } else if (isNational) {
    bgGrad.addColorStop(0, "#163062"); bgGrad.addColorStop(0.55, "#0D1B3E"); bgGrad.addColorStop(1, "#060E22");
  } else {
    bgGrad.addColorStop(0, "#6E0D1B"); bgGrad.addColorStop(0.55, "#4A0712"); bgGrad.addColorStop(1, "#2B030A");
  }
  ctx.fillStyle = bgGrad;
  ctx.fillRect(0, 0, lw, lh);

  // Subtle center radial glow behind medallion
  const glowGrad = ctx.createRadialGradient(lw / 2, 434, 20, lw / 2, 434, 520);
  glowGrad.addColorStop(0, (isTribute || isNational) ? "rgba(96,165,250,0.15)" : "rgba(255,213,79,0.16)");
  glowGrad.addColorStop(1, "rgba(0,0,0,0)");
  ctx.fillStyle = glowGrad;
  ctx.fillRect(0, 0, lw, 860);

  // Double gold borders
  ctx.strokeStyle = "#D4AF37"; ctx.lineWidth = 3;
  drawRoundedRectPathJS(ctx, 28, 28, lw - 56, lh - 56, 34); ctx.stroke();
  ctx.strokeStyle = "rgba(212,175,55,0.4)"; ctx.lineWidth = 1.6;
  drawRoundedRectPathJS(ctx, 42, 42, lw - 84, lh - 84, 26); ctx.stroke();

  // Top app title
  ctx.fillStyle = "#E8C458";
  ctx.font = "800 48px 'Mukta', sans-serif";
  ctx.textAlign = "center";
  ctx.fillText("॥ वेद दिनदर्शिका ॥", lw / 2, 114);

  // Date pill (slightly larger & bold)
  const pillText = opts.dateLabel || "६ डिसेंबर २०२६ • रविवार • कार्तिक कृ. १३";
  ctx.font = "800 33px 'Mukta', sans-serif";
  const pillW = Math.min(960, Math.max(520, ctx.measureText(pillText).width + 92));
  const pillTop = 156, pillH = 68;
  ctx.fillStyle = "rgba(255,255,255,0.16)";
  drawRoundedRectPathJS(ctx, (lw - pillW) / 2, pillTop, pillW, pillH, 34); ctx.fill();
  ctx.strokeStyle = "rgba(255,255,255,0.32)"; ctx.lineWidth = 1.6;
  drawRoundedRectPathJS(ctx, (lw - pillW) / 2, pillTop, pillW, pillH, 34); ctx.stroke();
  ctx.fillStyle = "#FFFFFF";
  ctx.fillText(pillText, lw / 2, pillTop + 44);

  // Clean circular portrait medallion (no floral arch)
  const cx = lw / 2, cy = 434, radius = 152;
  const haloGrad = ctx.createRadialGradient(cx, cy, radius * 0.75, cx, cy, radius + 18);
  haloGrad.addColorStop(0, "rgba(253,230,138,0.22)");
  haloGrad.addColorStop(1, "rgba(0,0,0,0)");
  ctx.fillStyle = haloGrad;
  ctx.beginPath(); ctx.arc(cx, cy, radius + 18, 0, Math.PI * 2); ctx.fill();

  const pGrad = ctx.createRadialGradient(cx, cy - 20, 10, cx, cy, radius);
  pGrad.addColorStop(0, "#FAF3E5"); pGrad.addColorStop(1, "#E3D5BE");
  ctx.fillStyle = pGrad;
  ctx.beginPath(); ctx.arc(cx, cy, radius, 0, Math.PI * 2); ctx.fill();

  ctx.save();
  ctx.beginPath(); ctx.arc(cx, cy, radius - 3, 0, Math.PI * 2); ctx.clip();
  if (opts.portraitImg) {
    drawImageInCircleWithCropJS(ctx, opts.portraitImg, cx, cy, radius - 3, opts.cropState || null);
  } else {
    drawFallbackSymbolJS(ctx, cx, cy, radius, sentiment);
  }
  ctx.restore();
  ctx.strokeStyle = "#D4AF37"; ctx.lineWidth = 5;
  ctx.beginPath(); ctx.arc(cx, cy, radius, 0, Math.PI * 2); ctx.stroke();

  // Small gold header (बोल्ड; रिक्त असल्यास दाखवू नये, पण खालचा मजकूर सरकू नये)
  const hasSalutationProp = opts.salutation !== undefined && opts.salutation !== null;
  const salutationText = hasSalutationProp ? String(opts.salutation).trim() : "॥ पावन स्मृतीस शतशः प्रणाम ॥";
  if (salutationText) {
    ctx.fillStyle = "#E8C458";
    ctx.font = `800 ${salutationText.length > 38 ? 29 : 35}px 'Mukta', sans-serif`;
    ctx.fillText(salutationText, lw / 2, 658);
  }

  // Big extra-bold event title with generous vertical spacing between wrapped lines
  const cleanTitle = cleanEventNameJS(opts.eventName || uiStr("दिनविशेष", "Special Day", "विशेष दिवस"));
  let titleSize = cleanTitle.length <= 24 ? 68 : 66;
  let titleLines = [];
  while (true) {
    ctx.font = `800 ${titleSize}px 'Mukta', sans-serif`;
    titleLines = wrapTextLinesJS(ctx, cleanTitle, 940);
    if (titleLines.length <= 2 || titleSize <= 46) break;
    titleSize -= 2;
  }
  const lineStep = titleSize + 26;
  let ty = titleLines.length === 1 ? 772 : 748;
  ctx.save();
  ctx.fillStyle = "#FFFFFF";
  ctx.strokeStyle = "#FFFFFF";
  ctx.lineWidth = 1.6;
  ctx.lineJoin = "round";
  titleLines.forEach(line => {
    ctx.strokeText(line, lw / 2, ty);
    ctx.fillText(line, lw / 2, ty);
    ty += lineStep;
  });
  ctx.restore();

  // Gold diamond divider
  const titleBottom = ty - lineStep + Math.round(titleSize * 0.25);
  const divY = Math.max(titleLines.length === 1 ? 830 : 898, titleBottom + 36);
  const divGrad = ctx.createLinearGradient(lw / 2 - 350, divY, lw / 2 + 350, divY);
  divGrad.addColorStop(0, "transparent"); divGrad.addColorStop(0.5, "#D4AF37"); divGrad.addColorStop(1, "transparent");
  ctx.strokeStyle = divGrad; ctx.lineWidth = 2;
  ctx.beginPath(); ctx.moveTo(lw / 2 - 350, divY); ctx.lineTo(lw / 2 - 16, divY); ctx.stroke();
  ctx.beginPath(); ctx.moveTo(lw / 2 + 16, divY); ctx.lineTo(lw / 2 + 350, divY); ctx.stroke();
  ctx.fillStyle = "#E8C458";
  ctx.beginPath();
  ctx.moveTo(lw / 2, divY - 7.5); ctx.lineTo(lw / 2 + 7.5, divY); ctx.lineTo(lw / 2, divY + 7.5); ctx.lineTo(lw / 2 - 7.5, divY);
  ctx.closePath(); ctx.fill();

  // Single message on open canvas (evenly centered)
  const msgText = opts.greeting || "";
  const msgSize = msgText.length > 130 ? 28 : (msgText.length > 105 ? 31 : 35);
  const msgLineH = Math.round(msgSize * 1.42);
  ctx.font = `600 ${msgSize}px 'Mukta', sans-serif`;
  const msgLines = wrapTextLinesJS(ctx, msgText, 880);
  const hasSender = !!(opts.senderName && opts.senderName.trim());
  const qrTop = 1280;
  const qrH = 172;
  const senderH = hasSender ? 172 : 0;
  const senderTop = qrTop - senderH - (hasSender ? 42 : 0);
  const msgBlockH = msgLines.length * msgLineH;
  const availTop = divY + 26;
  const availBot = hasSender ? senderTop - 26 : qrTop - 32;
  let my = availTop + Math.max(0, (availBot - availTop - msgBlockH) / 2) + Math.round(msgSize * 0.85);
  ctx.fillStyle = "#F1F5F9";
  msgLines.forEach(line => {
    ctx.fillText(line, lw / 2, my);
    my += msgLineH;
  });

  // Sender glass box (rounded corners + ExtraBold user name)
  if (hasSender) {
    ctx.fillStyle = "rgba(255,255,255,0.16)";
    drawRoundedRectPathJS(ctx, 72, senderTop, lw - 144, senderH, 48); ctx.fill();
    ctx.strokeStyle = "rgba(255,255,255,0.34)"; ctx.lineWidth = 1.8;
    drawRoundedRectPathJS(ctx, 72, senderTop, lw - 144, senderH, 48); ctx.stroke();
    ctx.fillStyle = "#E8C458";
    ctx.font = "700 29px 'Mukta', sans-serif";
    ctx.fillText(
      isTribute ? uiStr("विनम्र अभिवादक", "Humble Tribute By", "विनम्र अभिवादक") : uiStr("शुभेच्छुक", "Warm Wishes From", "शुभेच्छुक"),
      lw / 2,
      senderTop + 56
    );
    const trimmedSender = opts.senderName.trim();
    let senderNameSize = 52;
    ctx.font = `800 ${senderNameSize}px 'Mukta', sans-serif`;
    while (senderNameSize > 30 && ctx.measureText(trimmedSender).width > 840) {
      senderNameSize -= 2;
      ctx.font = `800 ${senderNameSize}px 'Mukta', sans-serif`;
    }
    ctx.fillStyle = "#FFFFFF";
    ctx.fillText(trimmedSender, lw / 2, senderTop + 128);
  }

  // Compact white Play Store QR strip
  ctx.fillStyle = "#FFFFFF";
  drawRoundedRectPathJS(ctx, 72, qrTop, lw - 144, qrH, 26); ctx.fill();

  const qrSize = 136, qrX = 92, qrY = qrTop + (qrH - qrSize) / 2;
  if (qrImg) {
    ctx.drawImage(qrImg, qrX, qrY, qrSize, qrSize);
  } else {
    ctx.strokeStyle = "#CBD5E1"; ctx.lineWidth = 2;
    ctx.strokeRect(qrX, qrY, qrSize, qrSize);
    ctx.fillStyle = "#0F172A"; ctx.font = "700 18px 'Mukta', sans-serif";
    ctx.fillText("QR", qrX + qrSize / 2, qrY + qrSize / 2 + 6);
  }

  // Real App Icon (fallback to vector badge if image fails)
  const icX = qrX + qrSize + 16, icY = qrTop + 20, icS = 94;
  const icCx = icX + icS / 2, icCy = icY + icS / 2;
  if (appIconImg) {
    ctx.save();
    ctx.beginPath(); ctx.arc(icCx, icCy, icS / 2, 0, Math.PI * 2); ctx.clip();
    ctx.drawImage(appIconImg, icX, icY, icS, icS);
    ctx.restore();
  } else {
    const icGrad = ctx.createLinearGradient(icX, icY, icX, icY + icS);
    icGrad.addColorStop(0, "#F59E0B"); icGrad.addColorStop(1, "#991B1B");
    ctx.fillStyle = icGrad;
    ctx.beginPath(); ctx.arc(icCx, icCy, icS / 2, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = "#FFFFFF";
    ctx.font = "800 28px 'Mukta', sans-serif";
    ctx.fillText("वेद", icCx, icCy + 10);
  }
  ctx.strokeStyle = "#D4AF37"; ctx.lineWidth = 2.2;
  ctx.beginPath(); ctx.arc(icCx, icCy, icS / 2, 0, Math.PI * 2); ctx.stroke();
  ctx.fillStyle = "#0F172A";
  ctx.font = "700 16px 'Mukta', sans-serif";
  ctx.fillText(uiStr("वेद दिनदर्शिका", "Ved Dindarshika", "वेद दिनदर्शिका"), icCx, icY + icS + 24);

  // Play Store Button
  const btnW = 198, btnH = 54, btnX = lw - 72 - 20 - btnW, btnY = qrTop + (qrH - btnH) / 2;
  const btnGrad = ctx.createLinearGradient(btnX, btnY, btnX, btnY + btnH);
  btnGrad.addColorStop(0, "#16A34A"); btnGrad.addColorStop(1, "#15803D");
  ctx.fillStyle = btnGrad;
  drawRoundedRectPathJS(ctx, btnX, btnY, btnW, btnH, 12); ctx.fill();
  ctx.textAlign = "center";
  ctx.fillStyle = "#FFFFFF";
  ctx.font = "700 17.5px 'Poppins', sans-serif";
  ctx.fillText("▶ Google Play Store", btnX + btnW / 2, btnY + 33.5);

  // CTA Text (Larger ExtraBold, centered cleanly between icon and Play Store button)
  const ctaAreaLeft = icX + icS + 14;
  const ctaAreaRight = btnX - 14;
  const maxCtaW = ctaAreaRight - ctaAreaLeft;
  const ctaLine1 = uiStr("अचूक पंचांग व दिनविशेषांसाठी", "For accurate Panchang & Events", "सटीक पंचांग व दिनविशेष के लिए");
  const ctaLine2 = uiStr("मोफत मराठी ॲप डाउनलोड करा", "Download the Free App", "मुफ़्त हिंदी/मराठी ऐप डाउनलोड करें");
  let ctaSize = 31;
  ctx.font = `800 ${ctaSize}px 'Mukta', sans-serif`;
  while (ctaSize > 18 && (ctx.measureText(ctaLine1).width > maxCtaW || ctx.measureText(ctaLine2).width > maxCtaW)) {
    ctaSize -= 0.5;
    ctx.font = `800 ${ctaSize}px 'Mukta', sans-serif`;
  }
  const ctaCx = (ctaAreaLeft + ctaAreaRight) / 2;
  const ctaMidY = qrTop + qrH / 2;
  ctx.textAlign = "center";
  ctx.fillStyle = "#0F172A";
  ctx.fillText(ctaLine1, ctaCx, ctaMidY - 12);
  ctx.fillText(ctaLine2, ctaCx, ctaMidY + (ctaSize * 0.72) + 10);

  ctx.restore();
}

function getDatesWithEventsForYearJS(year) {
  const arr = calendarDataCache[year] || [];
  return arr.filter(d => getShareableDayFestivalsList(d).length > 0).map(d => ({
    date: d.date,
    day: d,
    festivals: getShareableDayFestivalsList(d)
  }));
}

function formatMarathiDateLabelJS(dayObj, dateStr) {
  const months = getActiveMonths();
  if (dayObj) {
    const mName = months[(dayObj.month || 1) - 1] || "";
    const tithiPart = dayObj.tithi ? ` • ${dayObj.tithi}` : "";
    return `${toMarathiDigits(dayObj.day)} ${mName} ${toMarathiDigits(dayObj.year)} • ${dayObj.dayOfWeek || ""}${tithiPart}`;
  }
  const parts = (dateStr || "").split("-");
  if (parts.length === 3) {
    const mName = months[(parseInt(parts[1], 10) || 1) - 1] || "";
    return `${toMarathiDigits(parseInt(parts[2], 10))} ${mName} ${toMarathiDigits(parts[0])}`;
  }
  return dateStr || "";
}

function populateSpPreviewSelectors() {
  const yrSel = document.getElementById("spPreviewYear");
  const dtSel = document.getElementById("spPreviewDate");
  if (!yrSel || !dtSel) return;
  const years = getActiveYearsList();
  const prevY = parseInt(yrSel.value, 10) || currentYear || years[0];
  yrSel.innerHTML = years.map(y => `<option value="${y}">${toMarathiDigits(y)}</option>`).join("");
  yrSel.value = String(years.includes(prevY) ? prevY : years[0]);

  const selY = parseInt(yrSel.value, 10);
  const dates = getDatesWithEventsForYearJS(selY);
  const prevDate = dtSel.value;
  if (dates.length > 0) {
    dtSel.innerHTML = dates.map(item => `<option value="${item.date}">${toMarathiDigits(item.date)} — ${item.festivals[0]}</option>`).join("");
    if (prevDate && dates.some(d => d.date === prevDate)) dtSel.value = prevDate;
  } else {
    dtSel.innerHTML = `<option value="">${uiStr("या वर्षी टिक केलेले सण नाहीत", "No checked festivals this year", "इस वर्ष कोई चयनित त्योहार नहीं")}</option>`;
  }
  populateSpPreviewEventSelector();
}

function selectSpPreviewEventText(eventName, fests = []) {
  const evHidden = document.getElementById("spPreviewEvent");
  const evTextEl = document.getElementById("spPreviewEventText");
  const chipsEl = document.getElementById("spPreviewEventChips");
  const dtSel = document.getElementById("spPreviewDate");
  if (evHidden) evHidden.value = eventName || "";
  if (evTextEl) {
    evTextEl.textContent = eventName || uiStr(
      "या तारखेसाठी कोणताही स्टेटस इव्हेंट टिक केलेला नाही",
      "No status event is checked for this date",
      "इस तिथि के लिए कोई स्टेटस प्रसंग चयनित नहीं है"
    );
  }
  if (chipsEl) {
    if (fests.length > 1) {
      chipsEl.classList.remove("hidden");
      chipsEl.innerHTML = fests.map(f => {
        const active = f === eventName;
        return `<button type="button" data-ev="${f.replace(/"/g, "&quot;")}" class="sp-ev-chip px-2.5 py-1 text-[11px] font-bold rounded-lg border cursor-pointer transition ${
          active ? "bg-pink-700 text-white border-pink-700 shadow-xs" : "bg-white text-slate-700 border-slate-300 hover:bg-pink-50"
        }">${f}</button>`;
      }).join("");
      chipsEl.querySelectorAll(".sp-ev-chip").forEach(btn => {
        btn.addEventListener("click", () => {
          selectSpPreviewEventText(btn.getAttribute("data-ev") || "", fests);
          applySpPreviewEventDefaults();
        });
      });
    } else {
      chipsEl.classList.add("hidden");
      chipsEl.innerHTML = "";
    }
  }
  const uploadLbl = document.getElementById("btnSpUploadForSelectedEventLabel");
  const uploadBtn = document.getElementById("btnSpUploadForSelectedEvent");
  const dateStr = dtSel?.value || "";
  const matched = eventName && dateStr ? findMatchingPhotoItemJS(dateStr, eventName) : null;
  if (uploadLbl) {
    uploadLbl.textContent = (matched && matched.date === dateStr)
      ? uiStr("या इव्हेंटचा फोटो बदला / एडिट करा", "Change / Edit Photo for This Event", "इस प्रसंग का फ़ोटो बदलें / संपादित करें")
      : uiStr("या इव्हेंटसाठी फोटो अपलोड करा", "Upload Photo for This Event", "इस प्रसंग के लिए फ़ोटो अपलोड करें");
  }
  if (uploadBtn) uploadBtn.disabled = !eventName || !dateStr;
}

function populateSpPreviewEventSelector() {
  const yrSel = document.getElementById("spPreviewYear");
  const dtSel = document.getElementById("spPreviewDate");
  const evHidden = document.getElementById("spPreviewEvent");
  if (!yrSel || !dtSel || !evHidden) return;
  const selY = parseInt(yrSel.value, 10);
  const dateStr = dtSel.value;
  const dayObj = (calendarDataCache[selY] || []).find(d => d.date === dateStr);
  const fests = getShareableDayFestivalsList(dayObj);
  const prevEv = evHidden.value;
  const chosen = fests.includes(prevEv) ? prevEv : (fests[0] || "");
  selectSpPreviewEventText(chosen, fests);
  applySpPreviewEventDefaults();
}

function applySpPreviewEventDefaults() {
  const evHidden = document.getElementById("spPreviewEvent");
  const salInp = document.getElementById("spPreviewSalutation");
  const msgInp = document.getElementById("spPreviewGreeting");
  const chipsWrap = document.getElementById("spPreviewTitleChips");
  if (!evHidden) return;
  const evName = evHidden.value;
  const defs = getHonorificDefaultsJS(evName);
  const assignedTitles = resolveEventTitlesJS(evName);
  if (salInp) salInp.value = assignedTitles.length > 0 ? assignedTitles[0] : defs.salutation;
  if (msgInp) msgInp.value = defs.greeting;
  if (chipsWrap) {
    chipsWrap.innerHTML = "";
    assignedTitles.forEach(t => {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "px-2 py-0.5 text-[10.5px] font-bold rounded-lg bg-amber-50 hover:bg-amber-100 text-amber-900 border border-amber-200 cursor-pointer";
      btn.textContent = t;
      btn.onclick = () => {
        if (salInp) salInp.value = t;
        refreshSpMainCardPreview();
      };
      chipsWrap.appendChild(btn);
    });
  }
  refreshSpMainCardPreview();
}

async function refreshSpMainCardPreview() {
  const yrSel = document.getElementById("spPreviewYear");
  const dtSel = document.getElementById("spPreviewDate");
  const evHidden = document.getElementById("spPreviewEvent");
  const salInp = document.getElementById("spPreviewSalutation");
  const msgInp = document.getElementById("spPreviewGreeting");
  const sndInp = document.getElementById("spPreviewSenderName");
  const statusEl = document.getElementById("spPreviewPhotoStatus");
  const canvas = document.getElementById("spMainCardPreviewCanvas");
  if (!canvas || !yrSel || !dtSel || !evHidden) return;

  const selY = parseInt(yrSel.value, 10);
  const dateStr = dtSel.value;
  const eventName = evHidden.value;
  const dayObj = (calendarDataCache[selY] || []).find(d => d.date === dateStr);
  const matched = eventName ? findMatchingPhotoItemJS(dateStr, eventName) : null;
  const portraitImg = matched ? await loadSpImageByUrl(getStatusPhotoPreviewUrl(matched)) : null;

  if (statusEl) {
    if (!eventName) {
      statusEl.textContent = uiStr(
        "ℹ️ या तारखेसाठी स्टेटस चेकबॉक्स टिक केलेला इव्हेंट नाही.",
        "ℹ️ No event with status checkbox enabled for this date.",
        "ℹ️ इस तिथि के लिए स्टेटस चेकबॉक्स वाला कोई प्रसंग नहीं है।"
      );
    } else if (matched) {
      statusEl.textContent = matched.date === dateStr
        ? uiStr(`✅ सर्व्हर फोटो मॅच झाला: ${matched.file_name}`, `✅ Matched server photo: ${matched.file_name}`, `✅ सर्वर फ़ोटो मैच हुआ: ${matched.file_name}`)
        : uiStr(`🔁 दरवर्षी नियम (Repeat Yearly) नुसार फोटो वापरला: ${matched.file_name}`, `🔁 Using Repeat Yearly photo: ${matched.file_name}`, `🔁 हर वर्ष नियम (Repeat Yearly) से फ़ोटो उपयोग: ${matched.file_name}`);
    } else {
      statusEl.textContent = uiStr(
        "ℹ️ या इव्हेंटसाठी सर्व्हरवर फोटो नाही — ॲपमध्ये प्रसंगानुसार डीफॉल्ट चिन्ह (पर्याय १) दिसेल.",
        "ℹ️ No photo on server for this event — app will show the default emblem.",
        "ℹ️ इस प्रसंग के लिए सर्वर पर फ़ोटो नहीं है — ऐप में डिफ़ॉल्ट चिह्न दिखेगा।"
      );
    }
  }

  await renderStatusCardOnCanvasJS(canvas, {
    dateLabel: formatMarathiDateLabelJS(dayObj, dateStr),
    eventName: eventName || uiStr("दिनविशेष", "Special Day", "विशेष दिवस"),
    salutation: salInp ? salInp.value : "",
    greeting: msgInp?.value || "",
    senderName: sndInp?.value || "",
    portraitImg
  });
}

function downloadSpMainCardPng() {
  const canvas = document.getElementById("spMainCardPreviewCanvas");
  if (!canvas) return;
  canvas.toBlob(blob => {
    if (!blob) return;
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `ved_status_${document.getElementById("spPreviewDate")?.value || "card"}_1728x2466.png`;
    a.click();
    setTimeout(() => URL.revokeObjectURL(url), 1500);
  }, "image/png");
}

function switchSpSubTab(tab) {
  spActiveSubTab = "manage";
  renderSpManageGrid();
}

function renderSpManageGrid() {
  const grid = document.getElementById("spManagePhotosGrid");
  const yrFilter = document.getElementById("spManageYearFilter");
  const searchInp = document.getElementById("spManageSearchInput");
  if (!grid) return;

  if (yrFilter) {
    const curVal = yrFilter.value || "all";
    const yrs = getActiveYearsList();
    yrFilter.innerHTML = `<option value="all">${uiStr("सर्व वर्षे", "All Years", "सभी वर्ष")}</option>` + yrs.map(y => `<option value="${y}">${toMarathiDigits(y)}</option>`).join("");
    yrFilter.value = curVal;
  }

  const q = (searchInp?.value || "").trim().toLowerCase();
  const fYr = yrFilter?.value || "all";
  const items = (activeStatusPhotosManifest?.items || []).filter(it => {
    if (fYr !== "all" && !(it.date || "").startsWith(fYr + "-")) return false;
    if (q && !(it.event || "").toLowerCase().includes(q) && !(it.date || "").toLowerCase().includes(q)) return false;
    return true;
  }).sort((a, b) => (a.date || "").localeCompare(b.date || ""));

  if (items.length === 0) {
    grid.innerHTML = `<div class="col-span-full bg-white rounded-2xl border border-dashed border-slate-300 p-8 text-center text-slate-500 text-xs font-semibold">${uiStr(
      `अजून कोणताही स्टेटस फोटो अपलोड केलेला नाही. कॅलेंडरमध्ये दिवसावर क्लिक करून प्रत्येक इव्हेंटसमोरील "📸 फोटो अपलोड" बटणावर क्लिक करा.`,
      `No status photos uploaded yet. Click any day in the calendar and use the "📸 Upload Photo" button next to any event.`,
      `अभी तक कोई स्टेटस फ़ोटो अपलोड नहीं किया गया है। कैलेंडर में किसी भी दिन पर क्लिक करें और प्रसंग के सामने "📸 फ़ोटो अपलोड" बटन दबाएं।`
    )}</div>`;
    return;
  }

  const editTxt = `✏️ ${uiStr("एडिट", "Edit", "संपादित")}`;
  const delTxt = `🗑️ ${uiStr("डिलीट", "Delete", "हटाएं")}`;

  grid.innerHTML = items.map(it => {
    const imgUrl = getStatusPhotoPreviewUrl(it);
    const repeatBadge = it.repeat_yearly
      ? `<span class="text-[10px] font-extrabold bg-indigo-100 text-indigo-800 px-2 py-0.5 rounded-full">🔁 ${uiStr("दरवर्षी", "Yearly", "हर वर्ष")}</span>`
      : `<span class="text-[10px] font-bold bg-slate-100 text-slate-600 px-2 py-0.5 rounded-full">${uiStr("फक्त ही तारीख", "This date only", "केवल यह तिथि")}</span>`;
    return `
      <div class="bg-white rounded-2xl border border-slate-200 p-4 shadow-sm flex flex-col gap-3">
        <div class="flex items-center gap-3">
          <img src="${imgUrl}" alt="${(it.event || "").replace(/"/g, "&quot;")}" class="w-16 h-16 rounded-full object-cover border-2 border-amber-400 bg-[#FAF3E5] shrink-0">
          <div class="min-w-0 flex-1">
            <div class="flex flex-wrap items-center gap-1.5 mb-1">
              <span class="text-[11px] font-extrabold text-pink-700 bg-pink-50 px-2 py-0.5 rounded-lg">${toMarathiDigits(it.date || "")}</span>
              ${repeatBadge}
            </div>
            <h4 class="text-xs font-extrabold text-slate-800 line-clamp-2">${it.event || ""}</h4>
            <p class="text-[10px] text-slate-400 truncate mt-0.5">${it.file_name || ""}</p>
          </div>
        </div>
        <div class="flex items-center justify-end gap-2 border-t border-slate-100 pt-2.5">
          <button type="button" onclick="openStatusPhotoModalForEdit('${it.id}')" class="px-3 py-1.5 text-[11px] font-bold rounded-lg bg-amber-50 hover:bg-amber-100 text-amber-900 border border-amber-200 cursor-pointer">${editTxt}</button>
          <button type="button" onclick="deleteStatusPhotoItem('${it.id}')" class="px-3 py-1.5 text-[11px] font-bold rounded-lg bg-red-50 hover:bg-red-100 text-red-700 border border-red-200 cursor-pointer">${delTxt}</button>
        </div>
      </div>`;
  }).join("");
}

function updateSpModalContextBanner(dateStr, eventName, lockSelectors = true) {
  const banner = document.getElementById("spModalContextBanner");
  const fields = document.getElementById("spModalSelectorFields");
  const yText = document.getElementById("spModalContextYearText");
  const dText = document.getElementById("spModalContextDateText");
  const eText = document.getElementById("spModalContextEventText");
  const yrPart = (dateStr || "").split("-")[0] || "";
  if (yText) yText.textContent = yrPart ? toMarathiDigits(yrPart) : "-";
  if (dText) dText.textContent = dateStr ? toMarathiDigits(dateStr) : "-";
  if (eText) eText.textContent = eventName || uiStr("दिनविशेष", "Special Day", "विशेष दिवस");
  if (banner) banner.classList.toggle("hidden", !lockSelectors);
  if (fields) fields.classList.toggle("hidden", !!lockSelectors);
}

function syncSpModalCropControlsUI() {
  const wrap = document.getElementById("spModalCropControls");
  const zoomInp = document.getElementById("spModalZoomRange");
  const zoomLbl = document.getElementById("spModalZoomLabel");
  if (wrap) wrap.classList.toggle("hidden", !spModalLoadedImage);
  if (zoomInp) zoomInp.value = String(spModalCropState.zoom || 1);
  if (zoomLbl) zoomLbl.textContent = `${(spModalCropState.zoom || 1).toFixed(2)}×`;
}

function populateSpModalYearDatesAndEvents(preDate = null, preEvent = null) {
  const yrSel = document.getElementById("spModalYear");
  const dtSel = document.getElementById("spModalDate");
  const customDateInp = document.getElementById("spModalCustomDate");
  const evSel = document.getElementById("spModalEvent");
  if (!yrSel || !dtSel || !evSel) return;

  const years = getActiveYearsList();
  const targetYr = preDate ? (parseInt(preDate.split("-")[0], 10) || years[0]) : (parseInt(yrSel.value, 10) || currentYear || years[0]);
  yrSel.innerHTML = years.map(y => `<option value="${y}">${toMarathiDigits(y)}</option>`).join("");
  yrSel.value = String(years.includes(targetYr) ? targetYr : years[0]);

  const selY = parseInt(yrSel.value, 10);
  const dates = getDatesWithEventsForYearJS(selY);
  dtSel.innerHTML = dates.map(item => `<option value="${item.date}">${toMarathiDigits(item.date)} — ${item.festivals[0]}</option>`).join("") +
    `<option value="__custom__">${uiStr("📅 वेगळी तारीख निवडा...", "📅 Choose custom date...", "📅 अलग तिथि चुनें...")}</option>`;

  if (preDate && dates.some(d => d.date === preDate)) {
    dtSel.value = preDate;
    if (customDateInp) customDateInp.value = preDate;
  } else if (preDate) {
    dtSel.value = "__custom__";
    if (customDateInp) customDateInp.value = preDate;
  } else if (dates.length > 0) {
    dtSel.value = dates[0].date;
    if (customDateInp) customDateInp.value = dates[0].date;
  }
  populateSpModalEventsForCurrentDate(preEvent);
}

function populateSpModalEventsForCurrentDate(preEvent = null) {
  const yrSel = document.getElementById("spModalYear");
  const dtSel = document.getElementById("spModalDate");
  const customDateInp = document.getElementById("spModalCustomDate");
  const evSel = document.getElementById("spModalEvent");
  const wrapCustom = document.getElementById("spModalCustomEventWrap");
  const customEvInp = document.getElementById("spModalCustomEvent");
  if (!yrSel || !dtSel || !evSel) return;

  const effectiveDate = dtSel.value === "__custom__" ? (customDateInp?.value || "") : dtSel.value;
  if (dtSel.value !== "__custom__" && customDateInp) customDateInp.value = effectiveDate;
  const selY = parseInt(effectiveDate.split("-")[0], 10) || parseInt(yrSel.value, 10);
  const dayObj = (calendarDataCache[selY] || []).find(d => d.date === effectiveDate);
  const fests = getShareableDayFestivalsList(dayObj);

  evSel.innerHTML = fests.map(f => `<option value="${escapeHtml(f)}">${escapeHtml(f)}</option>`).join("") +
    `<option value="__custom__">${uiStr("✏️ कस्टम इव्हेंटचे नाव लिहा...", "✏️ Enter custom event name...", "✏️ कस्टम प्रसंग नाम लिखें...")}</option>`;

  if (preEvent && fests.includes(preEvent)) {
    evSel.value = preEvent;
    if (wrapCustom) wrapCustom.classList.add("hidden");
  } else if (preEvent) {
    evSel.value = "__custom__";
    if (wrapCustom) wrapCustom.classList.remove("hidden");
    if (customEvInp) customEvInp.value = preEvent;
  } else if (fests.length > 0) {
    evSel.value = fests[0];
    if (wrapCustom) wrapCustom.classList.add("hidden");
  } else {
    evSel.value = "__custom__";
    if (wrapCustom) wrapCustom.classList.remove("hidden");
  }
  refreshSpModalDualPreviews();
}

async function refreshSpModalDualPreviews() {
  const dtSel = document.getElementById("spModalDate");
  const customDateInp = document.getElementById("spModalCustomDate");
  const evSel = document.getElementById("spModalEvent");
  const customEvInp = document.getElementById("spModalCustomEvent");
  const roundCanvas = document.getElementById("spModalRoundPreviewCanvas");
  const cardCanvas = document.getElementById("spModalFullCardCanvas");

  const effectiveDate = (dtSel?.value === "__custom__" ? customDateInp?.value : dtSel?.value) || "";
  const effectiveEvent = (evSel?.value === "__custom__" ? customEvInp?.value : evSel?.value) || uiStr("दिनविशेष", "Special Day", "विशेष दिवस");
  const defs = getHonorificDefaultsJS(effectiveEvent);
  const yr = parseInt(effectiveDate.split("-")[0], 10) || currentYear;
  const dayObj = (calendarDataCache[yr] || []).find(d => d.date === effectiveDate);

  const dText = document.getElementById("spModalContextDateText");
  const eText = document.getElementById("spModalContextEventText");
  if (dText) dText.textContent = uiStr(`📅 दिनांक: ${toMarathiDigits(effectiveDate)}`, `📅 Date: ${effectiveDate}`, `📅 दिनांक: ${toMarathiDigits(effectiveDate)}`);
  if (eText) eText.textContent = effectiveEvent;

  drawRoundPortraitPreviewJS(roundCanvas, spModalLoadedImage, defs.sentiment, spModalCropState);
  await renderStatusCardOnCanvasJS(cardCanvas, {
    dateLabel: formatMarathiDateLabelJS(dayObj, effectiveDate),
    eventName: effectiveEvent,
    salutation: defs.salutation,
    greeting: defs.greeting,
    senderName: uiStr("वेद दिनदर्शिका परिवार", "Ved Dindarshika Family", "वेद दिनदर्शिका परिवार"),
    portraitImg: spModalLoadedImage,
    cropState: spModalCropState,
    sentiment: defs.sentiment
  });
}

function updateSpModalImageMetaFromCrop() {
  const metaEl = document.getElementById("spModalImageMeta");
  if (!metaEl || !spModalLoadedImage) return;
  try {
    const { b64, kb, size } = bakeCroppedStatusPhotoMeta(spModalLoadedImage, spModalCropState);
    spModalProcessedBase64 = b64;
    metaEl.textContent = kb > SP_MAX_FILE_KB
      ? uiStr(
          `⚠️ मूळ आकार ${spModalLoadedImage.width}×${spModalLoadedImage.height} → ${size}×${size} गोलाकार PNG (${kb} KB). फोटो 1 MB (${SP_MAX_FILE_KB} KB) पेक्षा मोठा नसावा.`,
          `⚠️ Original ${spModalLoadedImage.width}×${spModalLoadedImage.height} → ${size}×${size} circular PNG (${kb} KB). Photo must not exceed 1 MB (${SP_MAX_FILE_KB} KB).`,
          `⚠️ मूल आकार ${spModalLoadedImage.width}×${spModalLoadedImage.height} → ${size}×${size} गोलाकार PNG (${kb} KB). फ़ोटो 1 MB (${SP_MAX_FILE_KB} KB) से बड़ा न हो।`
        )
      : uiStr(
          `✅ तयार: ${size}×${size} px गोलाकार PNG • ${kb} KB (मूळ: ${spModalLoadedImage.width}×${spModalLoadedImage.height} • सर्कलमध्ये ड्रॅग/झूम करून सेट करा)`,
          `✅ Ready: ${size}×${size} px circular PNG • ${kb} KB (Original: ${spModalLoadedImage.width}×${spModalLoadedImage.height} • drag/zoom in circle to adjust)`,
          `✅ तैयार: ${size}×${size} px गोलाकार PNG • ${kb} KB (मूल: ${spModalLoadedImage.width}×${spModalLoadedImage.height} • सर्कल में ड्रैग/ज़ूम कर सेट करें)`
        );
    metaEl.className = kb > SP_MAX_FILE_KB ? "text-[11px] text-red-700 mt-1.5 font-bold" : "text-[11px] text-emerald-700 mt-1.5 font-bold";
  } catch (_) {}
}

function setSpModalFeedback(msg, type = "red") {
  const el = document.getElementById("spModalStatusMsg");
  if (!el) return;
  if (!msg) {
    el.className = "hidden";
    el.textContent = "";
    return;
  }
  const cls = type === "green"
    ? "bg-emerald-50 text-emerald-800 border border-emerald-200"
    : (type === "amber"
        ? "bg-amber-50 text-amber-900 border border-amber-200"
        : "bg-red-50 text-red-700 border border-red-200");
  el.className = `text-xs font-bold rounded-xl px-3 py-2 mb-2 ${cls}`;
  el.textContent = msg;
}

function closeStatusPhotoModal() {
  spModalLangRenderSeq++;
  setSpModalFeedback("");
  document.getElementById("statusPhotoModal")?.classList.add("hidden");
}

function processUploadedStatusPhotoFile(file) {
  const metaEl = document.getElementById("spModalImageMeta");
  if (!file) return;
  setSpModalFeedback("");
  const isImageMime = /^image\/(png|jpeg|jpg|webp|gif|bmp)$/i.test(file.type || "");
  const isImageExt = /\.(png|jpe?g|webp|gif|bmp)$/i.test(file.name || "");
  if (!isImageMime && !isImageExt) {
    const errTxt = uiStr(
      "कृपया फक्त PNG, JPG किंवा WebP इमेज फाइल निवडा!",
      "Please select a valid PNG, JPG, or WebP image file!",
      "कृपया केवल PNG, JPG या WebP इमेज फ़ाइल चुनें!"
    );
    if (metaEl) {
      metaEl.textContent = `❌ ${errTxt}`;
      metaEl.className = "text-[11px] text-red-700 mt-1.5 font-bold";
    }
    setSpModalFeedback(errTxt, "red");
    return;
  }

  spModalProcessedBase64 = null;
  if (metaEl) {
    metaEl.textContent = uiStr("⏳ फोटो लोड व प्रोसेस होत आहे...", "⏳ Loading & processing photo...", "⏳ फ़ोटो लोड व प्रोसेस हो रहा है...");
    metaEl.className = "text-[11px] text-slate-600 mt-1.5 font-semibold";
  }

  const reader = new FileReader();
  reader.onerror = () => {
    const errTxt = uiStr("फाइल वाचताना त्रुटी आली. कृपया पुन्हा निवडा.", "Could not read the selected file. Please try again.", "फ़ाइल पढ़ने में त्रुटि हुई। कृपया पुनः चुनें।");
    if (metaEl) {
      metaEl.textContent = `❌ ${errTxt}`;
      metaEl.className = "text-[11px] text-red-700 mt-1.5 font-bold";
    }
    setSpModalFeedback(errTxt, "red");
  };
  reader.onload = ev => {
    const img = new Image();
    img.onerror = () => {
      const errTxt = uiStr("ही इमेज फाइल उघडता आली नाही (corrupted/unsupported). कृपया दुसरी PNG/JPG/WebP फाइल निवडा.", "Could not decode this image file. Please choose another PNG/JPG/WebP file.", "यह इमेज फ़ाइल खुल नहीं सकी। कृपया दूसरी PNG/JPG/WebP फ़ाइल चुनें।");
      if (metaEl) {
        metaEl.textContent = `❌ ${errTxt}`;
        metaEl.className = "text-[11px] text-red-700 mt-1.5 font-bold";
      }
      setSpModalFeedback(errTxt, "red");
    };
    img.onload = () => {
      spModalLoadedImage = img;
      spModalCropState = { zoom: 1, panX: 0, panY: 0, dirty: true };
      syncSpModalCropControlsUI();
      updateSpModalImageMetaFromCrop();
      refreshSpModalDualPreviews();
      setSpModalFeedback("");
    };
    img.src = ev.target.result;
  };
  reader.readAsDataURL(file);
}

async function ensureLangCalendarYearData(lang, year) {
  if (lang === activeLang) {
    return calendarDataCache[year] || [];
  }
  const b = langBuckets[lang] || (langBuckets[lang] = createEmptyLangBucket(lang));
  if (Array.isArray(b.calendarDataCache[year]) && b.calendarDataCache[year].length > 0) {
    return b.calendarDataCache[year];
  }
  try {
    const draftRaw = localStorage.getItem(lsKey(`draft_calendar_${year}`, lang));
    if (draftRaw) {
      const parsed = JSON.parse(draftRaw);
      if (Array.isArray(parsed)) {
        b.calendarDataCache[year] = parsed;
        return parsed;
      }
    }
  } catch (_) {}
  const data = await fetchDashboardDataFile(`calendar_data_${year}.json`, "json", lang)
    || await fetchDashboardDataFile(`calendar_data_${year}.enc`, "enc", lang)
    || [];
  if (Array.isArray(data)) b.calendarDataCache[year] = data;
  return Array.isArray(data) ? data : [];
}

async function ensureLangStatusPhotosManifest(lang) {
  if (lang === activeLang) {
    return activeStatusPhotosManifest || { version: 1, last_updated: "", items: [] };
  }
  const b = langBuckets[lang] || (langBuckets[lang] = createEmptyLangBucket(lang));
  if (b.activeStatusPhotosManifest && Array.isArray(b.activeStatusPhotosManifest.items) && (b.hasStatusPhotosChanges || b.activeStatusPhotosManifest.items.length > 0)) {
    return b.activeStatusPhotosManifest;
  }
  try {
    const draftRaw = localStorage.getItem(lsKey("draft_status_photos_manifest", lang));
    if (draftRaw) {
      const parsed = JSON.parse(draftRaw);
      if (parsed && Array.isArray(parsed.items)) {
        b.activeStatusPhotosManifest = parsed;
        return parsed;
      }
    }
  } catch (_) {}
  const loaded = await fetchDashboardDataFile("status_photos_manifest.json", "json", lang);
  if (loaded && Array.isArray(loaded.items)) {
    b.activeStatusPhotosManifest = loaded;
    return loaded;
  }
  return b.activeStatusPhotosManifest || { version: 1, last_updated: "", items: [] };
}

function getAllFestivalsForDayObj(dayObj) {
  if (!dayObj) return [];
  const fests = Array.isArray(dayObj.festivals) ? dayObj.festivals : [];
  const shareable = Array.isArray(dayObj.shareableFestivals) ? dayObj.shareableFestivals : [];
  const combined = [];
  [...fests, ...shareable].forEach(f => {
    const s = (f || "").trim();
    if (s && !combined.includes(s)) combined.push(s);
  });
  return combined;
}

let spModalLangRenderSeq = 0;
async function renderSpModalLanguageCheckboxes(dateStr, sourceEventName, sourceLang = activeLang) {
  const container = document.getElementById("spModalLangCheckboxes");
  const loadingBadge = document.getElementById("spModalLangLoadingBadge");
  if (!container) return;

  const seq = ++spModalLangRenderSeq;
  const year = parseInt((dateStr || "").split("-")[0], 10) || currentYear;
  const langs = SUPPORTED_LANGS.map(code => {
    const meta = getLangMeta(code);
    return { code, label: meta.label };
  });

  if (loadingBadge) loadingBadge.classList.remove("hidden");
  container.innerHTML = langs.map(l => `
    <div class="flex items-center justify-between gap-2 bg-white/80 border border-emerald-200 rounded-xl px-2.5 py-1.5 text-[11px]">
      <label class="flex items-center gap-2 font-bold text-slate-700">
        <input type="checkbox" data-sp-lang="${l.code}" class="sp-lang-checkbox w-4 h-4 accent-emerald-700 rounded" ${l.code === sourceLang ? "checked" : ""} disabled>
        <span>${escapeHtml(l.label)}</span>
      </label>
      <span class="text-slate-400 text-[10px]">⏳ ...</span>
    </div>
  `).join("");

  let sourceYearData = [];
  try {
    sourceYearData = await ensureLangCalendarYearData(sourceLang, year);
  } catch (_) {
    sourceYearData = [];
  }
  const sourceDay = sourceYearData.find(d => d.date === dateStr);
  const sourceFests = getAllFestivalsForDayObj(sourceDay);
  const sourceIdx = Math.max(0, sourceFests.indexOf(sourceEventName));

  const results = await Promise.all(langs.map(async l => {
    let yrData = [];
    let manifest = { version: 1, last_updated: "", items: [] };
    try {
      [yrData, manifest] = await Promise.all([
        ensureLangCalendarYearData(l.code, year).catch(() => []),
        ensureLangStatusPhotosManifest(l.code).catch(() => ({ version: 1, last_updated: "", items: [] }))
      ]);
    } catch (_) {}
    const dayObj = Array.isArray(yrData) ? yrData.find(d => d.date === dateStr) : null;
    const fests = l.code === sourceLang
      ? (sourceEventName ? [sourceEventName] : [])
      : getAllFestivalsForDayObj(dayObj);
    let matchedItem = null;
    let defaultEvent = fests[sourceIdx] || fests[0] || "";
    for (const f of fests) {
      const m = findMatchingPhotoItemInManifest(manifest, dateStr, f);
      if (m && m.date === dateStr) {
        matchedItem = m;
        defaultEvent = f;
        break;
      }
    }
    return { ...l, fests, defaultEvent, matchedItem };
  }));

  if (seq !== spModalLangRenderSeq) return;
  if (loadingBadge) loadingBadge.classList.add("hidden");

  container.innerHTML = results.map(r => {
    const isSource = r.code === sourceLang;
    const hasEvents = r.fests.length > 0;
    const hasExisting = !!(r.matchedItem && r.matchedItem.date === dateStr);
    const checked = isSource || hasExisting;

    if (!hasEvents) {
      return `
        <div class="flex items-center justify-between gap-2 bg-slate-100/80 border border-slate-200 rounded-xl px-2.5 py-1.5 text-[11px] opacity-75">
          <label class="flex items-center gap-2 font-bold text-slate-500">
            <input type="checkbox" data-sp-lang="${r.code}" class="sp-lang-checkbox w-4 h-4 rounded" disabled>
            <span>${escapeHtml(r.label)}</span>
          </label>
          <span class="text-[10px] font-semibold text-slate-500">${uiStr("या तारखेला इव्हेंट नाही", "No event on this date", "इस तिथि पर प्रसंग नहीं")}</span>
        </div>
      `;
    }

    const eventControl = r.fests.length > 1 && !isSource
      ? `<select data-sp-lang-event="${r.code}" class="sp-lang-event-select bg-slate-50 border border-slate-300 rounded-lg px-2 py-0.5 text-[10.5px] font-bold text-slate-800 max-w-[180px] truncate">
          ${r.fests.map(f => `<option value="${escapeHtml(f)}" ${f === r.defaultEvent ? "selected" : ""}>${escapeHtml(f)}</option>`).join("")}
        </select>`
      : `<input type="hidden" data-sp-lang-event="${r.code}" class="sp-lang-event-select" value="${escapeHtml(r.defaultEvent)}">
         <span class="text-[10.5px] font-bold text-slate-700 truncate max-w-[180px]" title="${escapeHtml(r.defaultEvent)}">${escapeHtml(r.defaultEvent)}</span>`;

    const existingBadge = hasExisting
      ? `<span class="text-[9.5px] font-extrabold bg-amber-100 text-amber-900 border border-amber-300 px-1.5 py-0.5 rounded-md shrink-0">🖼️ ${uiStr("फोटो आहे", "Has photo", "फ़ोटो है")}</span>`
      : "";

    return `
      <div class="flex items-center justify-between gap-2 bg-white border border-emerald-200 rounded-xl px-2.5 py-1.5 text-[11px]">
        <label class="flex items-center gap-2 font-extrabold text-slate-800 cursor-pointer shrink-0">
          <input type="checkbox" data-sp-lang="${r.code}" class="sp-lang-checkbox w-4 h-4 accent-emerald-700 rounded cursor-pointer" ${checked ? "checked" : ""}>
          <span>${escapeHtml(r.label)}</span>
        </label>
        <div class="flex items-center gap-1.5 min-w-0 justify-end">
          ${existingBadge}
          ${eventControl}
        </div>
      </div>
    `;
  }).join("");
}

let spModalLockedContext = { active: false, date: "", event: "" };

window.openStatusPhotoModalForDayEvent = async function(dateStr, eventName) {
  ensureStatusPhotoListenersBound();
  if (!dateStr || !eventName) return;
  const matched = findMatchingPhotoItemJS(dateStr, eventName);
  if (matched && matched.date === dateStr) {
    await window.openStatusPhotoModalForEdit(matched.id);
    return;
  }
  editingStatusPhotoId = null;
  spModalLockedContext = { active: true, date: String(dateStr).trim(), event: String(eventName).trim() };
  spModalProcessedBase64 = null;
  spModalLoadedImage = null;
  spModalCropState = { zoom: 1, panX: 0, panY: 0, dirty: false };
  setSpModalFeedback("");
  syncSpModalCropControlsUI();
  const titleEl = document.getElementById("spModalTitle");
  if (titleEl) titleEl.textContent = uiStr("📸 इव्हेंटसाठी फोटो अपलोड करा", "📸 Upload Photo for Event", "📸 प्रसंग के लिए फ़ोटो अपलोड करें");
  const fileInp = document.getElementById("spModalFileInput");
  if (fileInp) fileInp.value = "";
  const metaEl = document.getElementById("spModalImageMeta");
  if (metaEl) metaEl.textContent = "";
  const chkRepeat = document.getElementById("spModalRepeatYearly");
  if (chkRepeat) chkRepeat.checked = false;
  populateSpModalYearDatesAndEvents(dateStr, eventName);
  updateSpModalContextBanner(dateStr, eventName, true);
  document.getElementById("statusPhotoModal")?.classList.remove("hidden");
  renderSpModalLanguageCheckboxes(dateStr, eventName, activeLang);
};

function openStatusPhotoModalForAdd() {
  ensureStatusPhotoListenersBound();
  editingStatusPhotoId = null;
  spModalLockedContext = { active: false, date: "", event: "" };
  spModalProcessedBase64 = null;
  spModalLoadedImage = null;
  spModalCropState = { zoom: 1, panX: 0, panY: 0, dirty: false };
  setSpModalFeedback("");
  syncSpModalCropControlsUI();
  const titleEl = document.getElementById("spModalTitle");
  if (titleEl) titleEl.textContent = uiStr("📸 नवीन स्टेटस फोटो अपलोड करा", "📸 Upload New Status Photo", "📸 नया स्टेटस फ़ोटो अपलोड करें");
  const fileInp = document.getElementById("spModalFileInput");
  if (fileInp) fileInp.value = "";
  const metaEl = document.getElementById("spModalImageMeta");
  if (metaEl) metaEl.textContent = "";
  const chkRepeat = document.getElementById("spModalRepeatYearly");
  if (chkRepeat) chkRepeat.checked = false;
  populateSpModalYearDatesAndEvents(selectedDayData?.date || null, null);
  const dtSel = document.getElementById("spModalDate");
  const evSel = document.getElementById("spModalEvent");
  updateSpModalContextBanner(dtSel?.value || "", evSel?.value || "", false);
  document.getElementById("statusPhotoModal")?.classList.remove("hidden");
  renderSpModalLanguageCheckboxes(dtSel?.value || "", evSel?.value || "", activeLang);
}

window.openStatusPhotoModalForEdit = async function(itemId) {
  ensureStatusPhotoListenersBound();
  const item = (activeStatusPhotosManifest?.items || []).find(it => it.id === itemId);
  if (!item) return;
  editingStatusPhotoId = item.id;
  spModalLockedContext = { active: true, date: String(item.date || "").trim(), event: String(item.event || "").trim() };
  spModalProcessedBase64 = null;
  spModalLoadedImage = null;
  spModalCropState = { zoom: 1, panX: 0, panY: 0, dirty: false };
  setSpModalFeedback("");
  const titleEl = document.getElementById("spModalTitle");
  if (titleEl) titleEl.textContent = uiStr("✏️ स्टेटस फोटो एडिट / बदला", "✏️ Edit / Change Status Photo", "✏️ स्टेटस फ़ोटो संपादित / बदलें");
  const fileInp = document.getElementById("spModalFileInput");
  if (fileInp) fileInp.value = "";
  const chkRepeat = document.getElementById("spModalRepeatYearly");
  if (chkRepeat) chkRepeat.checked = !!item.repeat_yearly;

  const metaEl = document.getElementById("spModalImageMeta");
  if (metaEl) {
    metaEl.textContent = uiStr("⏳ सध्याचा फोटो लोड होत आहे...", "⏳ Loading current photo...", "⏳ वर्तमान फ़ोटो लोड हो रहा है...");
    metaEl.className = "text-[11px] text-slate-600 mt-1.5 font-semibold";
  }
  syncSpModalCropControlsUI();
  populateSpModalYearDatesAndEvents(item.date, item.event);
  updateSpModalContextBanner(item.date, item.event, true);
  document.getElementById("statusPhotoModal")?.classList.remove("hidden");
  renderSpModalLanguageCheckboxes(item.date, item.event, activeLang);

  const loaded = await loadSpImageByUrl(getStatusPhotoPreviewUrl(item));
  if (editingStatusPhotoId !== item.id) return;
  spModalLoadedImage = loaded;
  syncSpModalCropControlsUI();
  refreshSpModalDualPreviews();
  if (metaEl) {
    metaEl.textContent = loaded
      ? uiStr(
          `सध्याची फाइल: ${item.file_name} (वरच्या सर्कलमध्ये हलवून पुन्हा सेव्ह किंवा नवीन फाइल निवडू शकता)`,
          `Current file: ${item.file_name} (drag inside circle above to adjust or pick a new file)`,
          `वर्तमान फ़ाइल: ${item.file_name} (ऊपर सर्कल में खींचकर पुनः सेव करें या नई फ़ाइल चुनें)`
        )
      : uiStr(
          `सध्याची फाइल: ${item.file_name} (प्रीव्ह्यू लोड झाला नाही — बदलायचा असल्यास खाली नवीन फाइल निवडा)`,
          `Current file: ${item.file_name} (preview unavailable — choose a new file below to replace)`,
          `वर्तमान फ़ाइल: ${item.file_name} (प्रीव्यू लोड नहीं हुआ — बदलने के लिए नीचे नई फ़ाइल चुनें)`
        );
    metaEl.className = "text-[11px] text-slate-600 mt-1.5 font-semibold";
  }
};

window.deleteStatusPhotoItem = function(itemId) {
  const items = activeStatusPhotosManifest?.items || [];
  const idx = items.findIndex(it => it.id === itemId);
  if (idx < 0) return;
  const item = items[idx];
  if (!confirm(uiStr(
    `"${item.event}" (${toMarathiDigits(item.date)}) चा फोटो कायमचा डिलीट करायचा का?\n\nडिलीट केल्यानंतर लोकल टेस्ट सेव्ह / लाईव्ह पब्लिश केल्यावर तो ॲपमधूनही डिलीट होईल.`,
    `Permanently delete the photo for "${item.event}" (${item.date})?\n\nIt will be removed from the app after Local Test Save or Live Publish.`,
    `क्या "${item.event}" (${toMarathiDigits(item.date)}) का फ़ोटो स्थायी रूप से हटाएं?\n\nलोकल टेस्ट सेव / लाइव पब्लिश के बाद यह ऐप से भी हट जाएगा।`
  ))) return;

  if (item.file_name) {
    delete pendingStatusPhotoUploads[item.file_name];
    pendingStatusPhotoDeletes.add(item.file_name);
  }
  items.splice(idx, 1);
  saveStatusPhotosDraft();
  renderSpManageGrid();
  if (selectedDayData) renderStatusFestivalCheckboxes();
  showAlert(uiStr(
    "🗑️ फोटो डिलीट यादीत जोडला! बदल लागू करण्यासाठी वरून लोकल टेस्ट सेव्ह किंवा लाईव्ह पब्लिश करा.",
    "🗑️ Photo marked for deletion! Run Local Test Save or Publish Live above to apply.",
    "🗑️ फ़ोटो हटाने की सूची में जोड़ा गया! लागू करने के लिए ऊपर लोकल टेस्ट सेव या लाइव पब्लिश करें।"
  ), "amber");
};

async function saveStatusPhotoModalItem() {
  setSpModalFeedback("");
  const dtSel = document.getElementById("spModalDate");
  const customDateInp = document.getElementById("spModalCustomDate");
  const evSel = document.getElementById("spModalEvent");
  const customEvInp = document.getElementById("spModalCustomEvent");
  const chkRepeat = document.getElementById("spModalRepeatYearly");
  const saveBtn = document.getElementById("btnSaveStatusPhotoModal");

  const effectiveDate = spModalLockedContext.active && spModalLockedContext.date
    ? spModalLockedContext.date
    : ((dtSel?.value === "__custom__" ? customDateInp?.value : dtSel?.value) || "").trim();
  const effectiveEvent = spModalLockedContext.active && spModalLockedContext.event
    ? spModalLockedContext.event
    : ((evSel?.value === "__custom__" ? customEvInp?.value : evSel?.value) || "").trim();

  if (!effectiveDate) {
    const m = uiStr("कृपया वैध तारीख निवडा!", "Please select a valid date!", "कृपया मान्य तिथि चुनें!");
    setSpModalFeedback(m, "red");
    showAlert(m, "red");
    return;
  }
  if (!effectiveEvent) {
    const m = uiStr("कृपया इव्हेंटचे नाव निवडा किंवा लिहा!", "Please select or enter an event name!", "कृपया प्रसंग का नाम चुनें या लिखें!");
    setSpModalFeedback(m, "red");
    showAlert(m, "red");
    return;
  }

  const items = activeStatusPhotosManifest.items || (activeStatusPhotosManifest.items = []);
  const existing = editingStatusPhotoId ? items.find(it => it.id === editingStatusPhotoId) : null;
  if (!existing && !spModalLoadedImage && !spModalProcessedBase64) {
    const m = uiStr("कृपया अपलोडसाठी फोटो फाइल निवडा!", "Please choose a photo file to upload!", "कृपया अपलोड के लिए फ़ोटो फ़ाइल चुनें!");
    setSpModalFeedback(m, "red");
    showAlert(m, "red");
    return;
  }

  const selectedLangTargets = [];
  const allLangChecks = Array.from(document.querySelectorAll("#spModalLangCheckboxes input.sp-lang-checkbox"));
  const anyEnabledCheckbox = allLangChecks.some(cb => !cb.disabled);
  if (anyEnabledCheckbox) {
    allLangChecks.forEach(cb => {
      if (!cb.checked) return;
      const langCode = cb.getAttribute("data-sp-lang");
      if (!langCode) return;
      const evEl = document.querySelector(`#spModalLangCheckboxes [data-sp-lang-event="${langCode}"]`);
      const targetEv = (evEl?.value || (langCode === activeLang ? effectiveEvent : "")).trim();
      if (targetEv) {
        selectedLangTargets.push({ lang: langCode, event: targetEv });
      }
    });
  } else {
    // Fallback if language checkboxes were still loading or failed to fetch other locales
    selectedLangTargets.push({ lang: activeLang, event: effectiveEvent });
  }
  if (selectedLangTargets.length === 0) {
    const m = uiStr("कृपया किमान एक भाषा निवडा!", "Please select at least one language!", "कृपया कम से कम एक भाषा चुनें!");
    setSpModalFeedback(m, "red");
    showAlert(m, "red");
    return;
  }

  if (spModalLoadedImage && (spModalProcessedBase64 || spModalCropState.dirty)) {
    try {
      const baked = bakeCroppedStatusPhotoMeta(spModalLoadedImage, spModalCropState);
      if (baked.kb > SP_MAX_FILE_KB) {
        const m = uiStr(
          `⚠️ फोटो साईज ${baked.kb} KB आहे! कृपया 1 MB (${SP_MAX_FILE_KB} KB) पेक्षा लहान फोटो निवडा.`,
          `⚠️ Photo size is ${baked.kb} KB! Please choose a photo smaller than 1 MB (${SP_MAX_FILE_KB} KB).`,
          `⚠️ फ़ोटो आकार ${baked.kb} KB है! कृपया 1 MB (${SP_MAX_FILE_KB} KB) से छोटा फ़ोटो चुनें।`
        );
        setSpModalFeedback(m, "red");
        showAlert(m, "red");
        return;
      }
      spModalProcessedBase64 = baked.b64;
    } catch (e) {
      if (!existing) {
        const m = uiStr("फोटो प्रोसेस करताना त्रुटी आली, कृपया फाइल पुन्हा निवडा.", "Error processing photo, please select the file again.", "फ़ोटो प्रोसेस करने में त्रुटि, कृपया फ़ाइल पुनः चुनें।");
        setSpModalFeedback(m, "red");
        showAlert(m, "red");
        return;
      }
      if (spModalCropState.dirty) {
        const m = uiStr("जुना फोटो सर्व्हरवरून क्रॉप करता आला नाही — कृपया फाइल पुन्हा निवडा.", "Could not crop existing server photo — please choose the file again.", "सर्वर से पुराना फ़ोटो क्रॉप नहीं हो सका — कृपया फ़ाइल पुनः चुनें।");
        setSpModalFeedback(m, "amber");
        showAlert(m, "amber");
        return;
      }
    }
  }

  // If copying an existing server photo to another language without re-cropping, extract base64 if needed
  let sharedImageBase64 = spModalProcessedBase64;
  if (!sharedImageBase64 && spModalLoadedImage && selectedLangTargets.some(t => t.lang !== activeLang)) {
    try {
      const baked = bakeCroppedStatusPhotoMeta(spModalLoadedImage, spModalCropState);
      if (baked.kb <= SP_MAX_FILE_KB) sharedImageBase64 = baked.b64;
    } catch (_) {}
  }

  if (saveBtn) saveBtn.disabled = true;
  try {
    const nowIso = new Date().toISOString().slice(0, 10);
    const stamp = Date.now();
    const repeatYearlyVal = !!chkRepeat?.checked;

    for (const target of selectedLangTargets) {
      const isCurrent = target.lang === activeLang;
      const manifest = isCurrent
        ? activeStatusPhotosManifest
        : await ensureLangStatusPhotosManifest(target.lang).catch(() => ({ version: 1, last_updated: "", items: [] }));
      const targetItems = manifest.items || (manifest.items = []);
      const b = isCurrent ? null : (langBuckets[target.lang] || (langBuckets[target.lang] = createEmptyLangBucket(target.lang)));
      const uploadsMap = isCurrent ? pendingStatusPhotoUploads : (b.pendingStatusPhotoUploads || (b.pendingStatusPhotoUploads = {}));
      const deletesSet = isCurrent ? pendingStatusPhotoDeletes : (b.pendingStatusPhotoDeletes || (b.pendingStatusPhotoDeletes = new Set()));

      const targetExisting = (isCurrent && existing)
        ? existing
        : targetItems.find(it => (it.date || "").trim() === effectiveDate && (it.event || "").trim().toLowerCase() === target.event.toLowerCase());

      let fileName = targetExisting
        ? targetExisting.file_name
        : `${SP_PHOTO_SUBDIR}status_photo_${effectiveDate.replace(/-/g, "")}_${stamp}.png`;

      if (sharedImageBase64) {
        if (targetExisting && targetExisting.file_name) {
          delete uploadsMap[targetExisting.file_name];
          deletesSet.add(targetExisting.file_name);
        }
        fileName = `${SP_PHOTO_SUBDIR}status_photo_${effectiveDate.replace(/-/g, "")}_${stamp}.png`;
        deletesSet.delete(fileName);
        uploadsMap[fileName] = sharedImageBase64;
      }

      if (targetExisting) {
        targetExisting.date = effectiveDate;
        targetExisting.event = target.event;
        targetExisting.file_name = fileName;
        targetExisting.repeat_yearly = repeatYearlyVal;
        targetExisting.updated_at = nowIso;
      } else {
        targetItems.push({
          id: `sp_${stamp}_${target.lang}`,
          date: effectiveDate,
          event: target.event,
          file_name: fileName,
          repeat_yearly: repeatYearlyVal,
          updated_at: nowIso
        });
      }

      if (isCurrent) {
        saveStatusPhotosDraft();
      } else {
        b.activeStatusPhotosManifest = manifest;
        b.hasStatusPhotosChanges = true;
        try {
          localStorage.setItem(lsKey("draft_status_photos_manifest", target.lang), JSON.stringify(manifest));
          if (Object.keys(uploadsMap || {}).length > 0) {
            localStorage.setItem(lsKey("draft_sp_uploads", target.lang), JSON.stringify(uploadsMap));
          }
          if (deletesSet && deletesSet.size > 0) {
            localStorage.setItem(lsKey("draft_sp_deletes", target.lang), JSON.stringify(Array.from(deletesSet)));
          }
        } catch (_) {}
        setHasUnsavedChanges(true, target.lang);
      }
    }

    closeStatusPhotoModal();
    renderSpManageGrid();
    if (selectedDayData) renderStatusFestivalCheckboxes();
    const savedLangLabels = selectedLangTargets.map(t => t.lang.toUpperCase()).join(", ");
    showAlert(uiStr(
      `✅ स्टेटस फोटो (${savedLangLabels}) साठी जतन झाला! ॲपमध्ये पाठवण्यासाठी वरून लोकल टेस्ट सेव्ह / लाईव्ह पब्लिश करा.`,
      `✅ Status photo saved for (${savedLangLabels})! Click Local Test Save or Publish Live above to sync to the app.`,
      `✅ स्टेटस फ़ोटो (${savedLangLabels}) के लिए सेव हुआ! ऐप में भेजने के लिए ऊपर लोकल टेस्ट सेव या लाइव पब्लिश करें।`
    ), "green");
  } catch (err) {
    console.error("saveStatusPhotoModalItem error:", err);
    const m = uiStr("फोटो जतन करताना त्रुटी आली. कृपया पुन्हा प्रयत्न करा.", "Error saving status photo. Please try again.", "फ़ोटो सेव करने में त्रुटि। कृपया पुनः प्रयास करें।");
    setSpModalFeedback(m, "red");
    showAlert(m, "red");
  } finally {
    if (saveBtn) saveBtn.disabled = false;
  }
}

function bindSpCircleCropInteractions() {
  const roundCanvas = document.getElementById("spModalRoundPreviewCanvas");
  if (!roundCanvas) return;
  let dragging = false;
  let lastX = 0, lastY = 0;

  roundCanvas.addEventListener("pointerdown", e => {
    if (!spModalLoadedImage) return;
    dragging = true;
    lastX = e.clientX;
    lastY = e.clientY;
    roundCanvas.setPointerCapture?.(e.pointerId);
  });

  roundCanvas.addEventListener("pointermove", e => {
    if (!dragging || !spModalLoadedImage) return;
    const rect = roundCanvas.getBoundingClientRect();
    const cssDiameter = Math.max(80, rect.width * 0.84);
    const dx = e.clientX - lastX;
    const dy = e.clientY - lastY;
    lastX = e.clientX;
    lastY = e.clientY;

    const maxPan = 0.85 * (spModalCropState.zoom || 1);
    spModalCropState.panX = Math.max(-maxPan, Math.min(maxPan, spModalCropState.panX + dx / cssDiameter));
    spModalCropState.panY = Math.max(-maxPan, Math.min(maxPan, spModalCropState.panY + dy / cssDiameter));
    spModalCropState.dirty = true;
    refreshSpModalDualPreviews();
  });

  const endDrag = () => {
    if (!dragging) return;
    dragging = false;
    updateSpModalImageMetaFromCrop();
  };
  roundCanvas.addEventListener("pointerup", endDrag);
  roundCanvas.addEventListener("pointercancel", endDrag);
}

let spUiListenersBound = false;
function ensureStatusPhotoListenersBound() {
  if (spUiListenersBound) return;
  spUiListenersBound = true;
  initEventTitlesModalUI();
  const spModal = document.getElementById("statusPhotoModal");
  document.getElementById("btnCloseStatusPhotoModal")?.addEventListener("click", closeStatusPhotoModal);
  document.getElementById("btnCancelStatusPhotoModal")?.addEventListener("click", closeStatusPhotoModal);
  document.getElementById("btnSaveStatusPhotoModal")?.addEventListener("click", saveStatusPhotoModalItem);
  spModal?.addEventListener("click", e => {
    if (e.target === spModal) closeStatusPhotoModal();
  });
  document.addEventListener("keydown", e => {
    if (e.key === "Escape") {
      const titlesOpen = !document.getElementById("eventTitlesPickerModal")?.classList.contains("hidden");
      if (!titlesOpen && !spModal?.classList.contains("hidden")) {
        closeStatusPhotoModal();
      }
      const wpModal = document.getElementById("wpPhotoModal");
      if (wpModal && !wpModal.classList.contains("hidden")) {
        wpModal.classList.add("hidden");
      }
    }
  });

  document.getElementById("spManageSearchInput")?.addEventListener("input", renderSpManageGrid);
  document.getElementById("spManageYearFilter")?.addEventListener("change", renderSpManageGrid);

  document.getElementById("spModalYear")?.addEventListener("change", () => {
    populateSpModalYearDatesAndEvents();
    const dtSel = document.getElementById("spModalDate");
    const evSel = document.getElementById("spModalEvent");
    renderSpModalLanguageCheckboxes(dtSel?.value || "", evSel?.value || "", activeLang);
  });
  document.getElementById("spModalDate")?.addEventListener("change", () => {
    populateSpModalEventsForCurrentDate();
    if (!spModalLockedContext.active) {
      const dtSel = document.getElementById("spModalDate");
      const customDateInp = document.getElementById("spModalCustomDate");
      const evSel = document.getElementById("spModalEvent");
      const effDate = dtSel?.value === "__custom__" ? (customDateInp?.value || "") : (dtSel?.value || "");
      renderSpModalLanguageCheckboxes(effDate, evSel?.value === "__custom__" ? (document.getElementById("spModalCustomEvent")?.value || "") : (evSel?.value || ""), activeLang);
    }
  });
  document.getElementById("spModalCustomDate")?.addEventListener("change", () => {
    populateSpModalEventsForCurrentDate();
    if (!spModalLockedContext.active) {
      const effDate = document.getElementById("spModalCustomDate")?.value || "";
      const evSel = document.getElementById("spModalEvent");
      renderSpModalLanguageCheckboxes(effDate, evSel?.value === "__custom__" ? (document.getElementById("spModalCustomEvent")?.value || "") : (evSel?.value || ""), activeLang);
    }
  });
  document.getElementById("spModalEvent")?.addEventListener("change", e => {
    document.getElementById("spModalCustomEventWrap")?.classList.toggle("hidden", e.target.value !== "__custom__");
    refreshSpModalDualPreviews();
  });
  document.getElementById("spModalCustomEvent")?.addEventListener("input", refreshSpModalDualPreviews);
  document.getElementById("spModalFileInput")?.addEventListener("change", e => processUploadedStatusPhotoFile(e.target.files?.[0]));

  document.getElementById("spModalZoomRange")?.addEventListener("input", e => {
    spModalCropState.zoom = parseFloat(e.target.value) || 1;
    spModalCropState.dirty = true;
    const zoomLbl = document.getElementById("spModalZoomLabel");
    if (zoomLbl) zoomLbl.textContent = `${spModalCropState.zoom.toFixed(2)}×`;
    refreshSpModalDualPreviews();
  });
  document.getElementById("spModalZoomRange")?.addEventListener("change", updateSpModalImageMetaFromCrop);
  document.getElementById("btnSpModalResetCrop")?.addEventListener("click", () => {
    spModalCropState = { zoom: 1, panX: 0, panY: 0, dirty: true };
    syncSpModalCropControlsUI();
    updateSpModalImageMetaFromCrop();
    refreshSpModalDualPreviews();
  });
  bindSpCircleCropInteractions();
}

function initStatusPhotosSectionUI() {
  ensureStatusPhotoListenersBound();
  renderSpManageGrid();
}

// =========================================================================
// २०. WhatsApp शुभेच्छा फोटो व डायनॅमिक Categories व्यवस्थापन (v2/{lang}/whatsappphoto/)
// =========================================================================

function escapeHtml(str) {
  return String(str ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function updateWhatsappPhotosBadges() {
  const count = (activeWhatsappPhotosManifest?.items || []).length;
  const catCount = (activeWhatsappPhotosManifest?.categories || []).length;
  const badge = document.getElementById("whatsappPhotosCountBadge");
  if (badge) badge.textContent = toMarathiDigits(count);
  const catsPill = document.getElementById("wpCatsCountPill");
  if (catsPill) catsPill.textContent = toMarathiDigits(catCount);
  const pathBadge = document.getElementById("wpLivePathBadge");
  if (pathBadge) pathBadge.textContent = getWhatsappDataPrefix(activeLang);
}

function normalizeWhatsappManifest(raw) {
  const m = (raw && typeof raw === "object") ? raw : {};
  const categories = Array.isArray(m.categories)
    ? m.categories.map((c, idx) => ({
        id: String(c.id || `cat_${Date.now()}_${idx}`),
        name: String(c.name || "").trim(),
        order: Number.isFinite(Number(c.order)) ? Number(c.order) : (idx + 1),
        enabled: c.enabled !== false
      })).filter(c => c.name)
    : [];
  const items = Array.isArray(m.items)
    ? m.items.map((it, idx) => {
        const normalizedItem = {
          id: String(it.id || `wp_${Date.now()}_${idx}`),
          category_id: String(it.category_id || ""),
          title: String(it.title || "").trim(),
          file_name: String(it.file_name || "").trim(),
          width: Number(it.width) || WP_TARGET_SIZE,
          height: Number(it.height) || WP_TARGET_SIZE,
          size_kb: Number(it.size_kb) || 0,
          enabled: it.enabled !== false,
          updated_at: String(it.updated_at || "")
        };
        if (Array.isArray(it.event_tags) && it.event_tags.length > 0) {
          normalizedItem.event_tags = Array.from(new Set(it.event_tags.map(t => String(t || "").trim()).filter(Boolean)));
        }
        if (Array.isArray(it.weekdays) && it.weekdays.length > 0) {
          const validWd = Array.from(new Set(it.weekdays.map(w => Number(w)).filter(w => w >= 1 && w <= 7))).sort((a, b) => a - b);
          if (validWd.length > 0) {
            normalizedItem.weekdays = validWd;
            if (it.weekdays_repeat === false) {
              normalizedItem.weekdays_repeat = false;
              if (it.weekdays_anchor_date) {
                normalizedItem.weekdays_anchor_date = String(it.weekdays_anchor_date).trim();
              }
            } else {
              normalizedItem.weekdays_repeat = true;
            }
          }
        }
        if (Array.isArray(it.fixed_dates) && it.fixed_dates.length > 0) {
          const validFd = Array.from(new Set(it.fixed_dates.map(d => String(d || "").trim()).filter(d => d.length === 5 || d.length === 10))).sort();
          if (validFd.length > 0) normalizedItem.fixed_dates = validFd;
        }
        if (it.fit_mode === "contain" || it.fit_mode === "cover") {
          normalizedItem.fit_mode = it.fit_mode;
        }
        if (Number.isFinite(Number(it.crop_zoom)) && Number(it.crop_zoom) > 0) {
          normalizedItem.crop_zoom = Number(Number(it.crop_zoom).toFixed(2));
        }
        if (Number.isFinite(Number(it.crop_pan_x))) {
          normalizedItem.crop_pan_x = Math.round(Number(it.crop_pan_x));
        }
        if (Number.isFinite(Number(it.crop_pan_y))) {
          normalizedItem.crop_pan_y = Math.round(Number(it.crop_pan_y));
        }
        return normalizedItem;
      }).filter(it => it.file_name)
    : [];
  return {
    version: Number(m.version) || 1,
    last_updated: String(m.last_updated || ""),
    categories,
    items
  };
}

async function loadWhatsappPhotosManifest(preferGitHub = false) {
  try {
    if (!preferGitHub) {
      const draftRaw = localStorage.getItem(lsKey("draft_whatsapp_photos_manifest"));
      if (draftRaw) {
        activeWhatsappPhotosManifest = normalizeWhatsappManifest(JSON.parse(draftRaw));
        try {
          const upRaw = localStorage.getItem(lsKey("draft_wp_uploads"));
          if (upRaw) pendingWhatsappPhotoUploads = JSON.parse(upRaw) || {};
          const delRaw = localStorage.getItem(lsKey("draft_wp_deletes"));
          if (delRaw) pendingWhatsappPhotoDeletes = new Set(JSON.parse(delRaw) || []);
        } catch (_) {}
        hasWhatsappPhotosChanges = true;
        updateWhatsappPhotosBadges();
        return;
      }
    }
  } catch (_) {}

  const wpPrefix = getWhatsappDataPrefix(activeLang);
  if (preferGitHub) {
    try {
      const ghFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, `${wpPrefix}manifest.json`).catch(() => null);
      if (ghFile && ghFile.content) {
        activeWhatsappPhotosManifest = normalizeWhatsappManifest(JSON.parse(base64ToUtf8(ghFile.content)));
        sessionStorage.setItem(ssKey("whatsapp_photos_manifest"), JSON.stringify(activeWhatsappPhotosManifest));
        updateWhatsappPhotosBadges();
        return;
      }
    } catch (_) {}
  }

  const isLocal = isLocalDashboardHost();
  const candidates = isLocal
    ? [`data/${wpPrefix}manifest.json`, `${wpPrefix}manifest.json`]
    : [`${wpPrefix}manifest.json`, `https://veddindarshikadata.pages.dev/${wpPrefix}manifest.json`];

  for (const baseUrl of candidates) {
    try {
      const res = await fetch(`${baseUrl}?t=${Date.now()}`);
      if (!res.ok) continue;
      const contentType = (res.headers.get("content-type") || "").toLowerCase();
      if (contentType.includes("text/html")) continue;
      const txt = await res.text();
      if (!txt || txt.trimStart().startsWith("<")) continue;
      activeWhatsappPhotosManifest = normalizeWhatsappManifest(JSON.parse(txt));
      sessionStorage.setItem(ssKey("whatsapp_photos_manifest"), JSON.stringify(activeWhatsappPhotosManifest));
      updateWhatsappPhotosBadges();
      return;
    } catch (_) {}
  }

  activeWhatsappPhotosManifest = { version: 1, last_updated: "", categories: [], items: [] };
  updateWhatsappPhotosBadges();
}

function saveWhatsappPhotosDraft() {
  try {
    localStorage.setItem(lsKey("draft_whatsapp_photos_manifest"), JSON.stringify(activeWhatsappPhotosManifest));
    if (Object.keys(pendingWhatsappPhotoUploads || {}).length > 0) {
      localStorage.setItem(lsKey("draft_wp_uploads"), JSON.stringify(pendingWhatsappPhotoUploads));
    } else {
      localStorage.removeItem(lsKey("draft_wp_uploads"));
    }
    if (pendingWhatsappPhotoDeletes && pendingWhatsappPhotoDeletes.size > 0) {
      localStorage.setItem(lsKey("draft_wp_deletes"), JSON.stringify(Array.from(pendingWhatsappPhotoDeletes)));
    } else {
      localStorage.removeItem(lsKey("draft_wp_deletes"));
    }
  } catch (_) {}
  hasWhatsappPhotosChanges = true;
  setHasUnsavedChanges(true);
  updateWhatsappPhotosBadges();
}

function getWhatsappPhotoPreviewUrl(item, lang = activeLang) {
  if (!item || !item.file_name) return "";
  const fName = item.file_name;
  const b = (lang === activeLang) ? null : langBuckets[lang];
  const pending = b ? (b.pendingWhatsappPhotoUploads || {}) : pendingWhatsappPhotoUploads;
  if (pending[fName]) {
    const mime = fName.endsWith(".png") ? "image/png" : (fName.endsWith(".jpg") || fName.endsWith(".jpeg") ? "image/jpeg" : "image/webp");
    return `data:${mime};base64,${pending[fName]}`;
  }
  const wpPrefix = getWhatsappDataPrefix(lang);
  if (isLocalDashboardHost()) return `data/${wpPrefix}${fName}?t=${Date.now()}`;
  return `https://veddindarshikadata.pages.dev/${wpPrefix}${fName}?t=${Date.now()}`;
}

function getSortedWpCategories() {
  return [...(activeWhatsappPhotosManifest?.categories || [])].sort((a, b) => {
    const od = (Number(a.order) || 999) - (Number(b.order) || 999);
    return od !== 0 ? od : (a.name || "").localeCompare(b.name || "");
  });
}

function renderWhatsappPhotosSection() {
  updateWhatsappPhotosBadges();
  const chipsEl = document.getElementById("wpCategoryFilterChips");
  const grid = document.getElementById("wpPhotosGrid");
  const searchInp = document.getElementById("wpSearchInput");
  const statusFilter = document.getElementById("wpStatusFilter");
  if (!chipsEl || !grid) return;

  const cats = getSortedWpCategories();
  const allItems = activeWhatsappPhotosManifest?.items || [];

  // जर सक्रिय filter मधील category डिलीट झाली असेल तर "all" वर आणा
  if (wpActiveCategoryFilter !== "all" && !cats.some(c => c.id === wpActiveCategoryFilter)) {
    wpActiveCategoryFilter = "all";
  }

  const allCount = allItems.length;
  const chipHtml = [
    `<button type="button" onclick="setWpCategoryFilter('all')" class="px-3 py-1.5 rounded-full text-xs font-extrabold border transition cursor-pointer ${wpActiveCategoryFilter === "all" ? "bg-emerald-700 text-white border-emerald-700 shadow-xs" : "bg-slate-100 hover:bg-slate-200 text-slate-700 border-slate-200"}">
      ${uiStr("सर्व", "All", "सभी")} (${toMarathiDigits(allCount)})
    </button>`
  ];
  cats.forEach(cat => {
    const cnt = allItems.filter(it => it.category_id === cat.id).length;
    const isAct = wpActiveCategoryFilter === cat.id;
    const disabledBadge = cat.enabled === false ? ` 🚫` : "";
    chipHtml.push(
      `<button type="button" onclick="setWpCategoryFilter('${cat.id}')" class="px-3 py-1.5 rounded-full text-xs font-bold border transition cursor-pointer ${isAct ? "bg-emerald-700 text-white border-emerald-700 shadow-xs" : "bg-white hover:bg-emerald-50 text-slate-700 border-slate-300"}">
        ${escapeHtml(cat.name)}${disabledBadge} (${toMarathiDigits(cnt)})
      </button>`
    );
  });
  chipsEl.innerHTML = chipHtml.join("");

  const q = (searchInp?.value || "").trim().toLowerCase();
  const fStatus = statusFilter?.value || "all";
  const catNameById = Object.fromEntries(cats.map(c => [c.id, c.name]));

  const filtered = allItems.filter(it => {
    if (wpActiveCategoryFilter !== "all" && it.category_id !== wpActiveCategoryFilter) return false;
    if (fStatus === "enabled" && it.enabled === false) return false;
    if (fStatus === "disabled" && it.enabled !== false) return false;
    if (q) {
      const catName = (catNameById[it.category_id] || "").toLowerCase();
      const title = (it.title || "").toLowerCase();
      if (!title.includes(q) && !catName.includes(q)) return false;
    }
    return true;
  }).sort((a, b) => (b.updated_at || "").localeCompare(a.updated_at || ""));

  if (cats.length === 0 && allItems.length === 0) {
    grid.innerHTML = `<div class="col-span-full bg-white rounded-2xl border border-dashed border-emerald-300 p-8 text-center space-y-3">
      <div class="text-3xl">🗂️🖼️</div>
      <p class="text-xs font-bold text-slate-600">${uiStr(
        `या भाषेसाठी (${getLangMeta().label}) अजून कोणतीही Category किंवा WhatsApp फोटो जोडलेला नाही. वरती '🗂️ Categories मॅनेज करा' किंवा '➕ फोटो अपलोड करा' दाबून सुरुवात करा.`,
        `No categories or WhatsApp photos added yet for ${getLangMeta().label}. Click 'Manage Categories' or 'Upload Photo' above to start.`,
        `इस भाषा (${getLangMeta().label}) के लिए अभी कोई Category या WhatsApp फ़ोटो नहीं जोड़ा गया है। ऊपर 'Categories प्रबंधित करें' या 'फ़ोटो अपलोड करें' पर क्लिक करें।`
      )}</p>
    </div>`;
    return;
  }

  if (filtered.length === 0) {
    const selectedCatObj = wpActiveCategoryFilter !== "all" ? cats.find(c => c.id === wpActiveCategoryFilter) : null;
    if (selectedCatObj && !q && fStatus === "all") {
      grid.innerHTML = `<div class="col-span-full bg-white rounded-2xl border-2 border-dashed border-emerald-300 p-8 text-center space-y-3">
        <div class="text-3xl">🖼️</div>
        <p class="text-xs font-extrabold text-slate-700">${uiStr(
          `"${escapeHtml(selectedCatObj.name)}" ही Category तयार आहे, पण यात अजून एकही फोटो नाही.`,
          `Category "${escapeHtml(selectedCatObj.name)}" is ready, with no photos yet.`,
          `"${escapeHtml(selectedCatObj.name)}" Category तैयार है, लेकिन इसमें अभी कोई फ़ोटो नहीं है।`
        )}</p>
        <button type="button" onclick="openWpUploadForCategory('${selectedCatObj.id}')" class="px-4 py-2.5 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-extrabold shadow cursor-pointer">
          ➕ "${escapeHtml(selectedCatObj.name)}" ${uiStr("मध्ये फोटो अपलोड करा", "— Upload Photo", "में फ़ोटो अपलोड करें")}
        </button>
      </div>`;
    } else {
      grid.innerHTML = `<div class="col-span-full bg-white rounded-2xl border border-dashed border-slate-300 p-8 text-center text-slate-500 text-xs font-semibold">${uiStr(
        "निवडलेल्या फिल्टरमध्ये कोणताही फोटो सापडला नाही.",
        "No photos found matching the selected filter.",
        "चयनित फ़िल्टर में कोई फ़ोटो नहीं मिला।"
      )}</div>`;
    }
    return;
  }

  grid.innerHTML = filtered.map(it => {
    const imgUrl = getWhatsappPhotoPreviewUrl(it);
    const catName = catNameById[it.category_id] || uiStr("वर्ग नाही", "Uncategorized", "अवर्गीकृत");
    const statusBadge = it.enabled !== false
      ? `<span class="text-[10px] font-extrabold bg-emerald-100 text-emerald-800 px-2 py-0.5 rounded-full">✓ ${uiStr("सुरू", "Active", "सक्रिय")}</span>`
      : `<span class="text-[10px] font-extrabold bg-slate-200 text-slate-600 px-2 py-0.5 rounded-full">${uiStr("लपवलेला", "Hidden", "छिपा हुआ")}</span>`;
    const kbText = it.size_kb ? `${toMarathiDigits(it.size_kb)} KB` : "WebP";
    const wdLabels = getWpWeekdayShortLabels();
    const pills = [];
    if (Array.isArray(it.weekdays) && it.weekdays.length > 0) {
      const uniqueWd = Array.from(new Set(it.weekdays.filter(w => w >= 1 && w <= 7))).sort((a, b) => a - b);
      const isRepeat = it.weekdays_repeat !== false;
      const icon = isRepeat ? "🔁" : "📌";
      const suffix = isRepeat ? "" : ` (${uiStr("१ आठवडा", "1 wk", "1 सप्ताह")})`;
      if (uniqueWd.length >= 7) {
        pills.push(`<span class="text-[9px] font-bold bg-blue-50 text-blue-800 border border-blue-200 px-1.5 py-0.5 rounded-full">${icon} ${uiStr("दररोज", "Daily", "रोज़ाना")}${suffix}</span>`);
      } else {
        uniqueWd.forEach(w => {
          pills.push(`<span class="text-[9px] font-bold bg-blue-50 text-blue-800 border border-blue-200 px-1.5 py-0.5 rounded-full">${icon} ${escapeHtml(wdLabels[w - 1])}${suffix}</span>`);
        });
      }
    }
    if (Array.isArray(it.event_tags)) {
      it.event_tags.slice(0, 3).forEach(t => {
        pills.push(`<span class="text-[9px] font-bold bg-amber-50 text-amber-800 border border-amber-200 px-1.5 py-0.5 rounded-full">📅 ${escapeHtml(t)} • ${uiStr("दरवर्षी", "Yearly", "हर वर्ष")}</span>`);
      });
    }
    if (Array.isArray(it.fixed_dates)) {
      const todayIsoForBadge = getWpLocalIsoDate();
      it.fixed_dates.slice(0, 2).forEach(md => {
        const cleanMd = String(md || "").trim();
        const isYearly = cleanMd.length === 5;
        const isPastOneTime = !isYearly && cleanMd.length === 10 && cleanMd < todayIsoForBadge;
        const badgeCls = isPastOneTime
          ? "bg-red-50 text-red-700 border-red-200"
          : isYearly
            ? "bg-purple-50 text-purple-800 border-purple-200"
            : "bg-slate-100 text-slate-700 border-slate-300";
        const icon = isPastOneTime ? "⚠️" : isYearly ? "🗓️" : "📌";
        const extra = isPastOneTime ? ` • ${uiStr("जुनी तारीख", "Past", "पुरानी")}` : "";
        pills.push(`<span class="text-[9px] font-bold ${badgeCls} border px-1.5 py-0.5 rounded-full">${icon} ${escapeHtml(formatWpMonthDayLabel(cleanMd))}${extra}</span>`);
      });
    }
    const appPreviewBadge = buildWpAppPreviewBadgeHtml(it, catName);
    const tagsHtml = pills.length > 0 ? `<div class="flex flex-wrap gap-1 mt-1.5">${pills.join("")}</div>` : "";
    return `
      <div class="bg-white rounded-2xl border border-slate-200 overflow-hidden shadow-sm flex flex-col">
        <div class="relative aspect-square bg-slate-100 overflow-hidden">
          <img src="${imgUrl}" alt="${escapeHtml(it.title || "")}" class="w-full h-full object-cover">
          <span class="absolute top-2 left-2 text-[10px] font-extrabold bg-black/70 text-white px-2.5 py-1 rounded-full backdrop-blur-xs">${escapeHtml(catName)}</span>
          <span class="absolute top-2 right-2">${statusBadge}</span>
          ${appPreviewBadge}
        </div>
        <div class="p-3.5 flex-1 flex flex-col justify-between gap-2.5">
          <div>
            <h4 class="text-xs font-extrabold text-slate-800 line-clamp-2">${escapeHtml(it.title || "—")}</h4>
            ${tagsHtml}
            <p class="text-[10px] text-slate-400 mt-1 font-mono truncate">${it.width || WP_TARGET_SIZE}×${it.height || WP_TARGET_SIZE} • ${kbText} • ${escapeHtml(it.file_name)}</p>
          </div>
          <div class="flex items-center justify-end gap-2 border-t border-slate-100 pt-2">
            <button type="button" onclick="openWpPhotoModalForEdit('${it.id}')" class="px-3 py-1.5 text-[11px] font-bold rounded-lg bg-amber-50 hover:bg-amber-100 text-amber-900 border border-amber-200 cursor-pointer">✏️ ${uiStr("एडिट", "Edit", "संपादित")}</button>
            <button type="button" onclick="deleteWpPhotoItem('${it.id}')" class="px-3 py-1.5 text-[11px] font-bold rounded-lg bg-red-50 hover:bg-red-100 text-red-700 border border-red-200 cursor-pointer">🗑️ ${uiStr("डिलीट", "Delete", "हटाएं")}</button>
          </div>
        </div>
      </div>`;
  }).join("");
}

window.setWpCategoryFilter = function(catId) {
  wpActiveCategoryFilter = catId || "all";
  renderWhatsappPhotosSection();
};

// --- Dynamic Category Manager Modal (Add / Edit / Delete) ---
function resetWpCategoryForm() {
  editingWpCategoryId = null;
  const nameEl = document.getElementById("wpCatNameInput");
  const orderEl = document.getElementById("wpCatOrderInput");
  const chkEl = document.getElementById("wpCatEnabledChk");
  const modeLbl = document.getElementById("wpCatFormModeLabel");
  const cancelBtn = document.getElementById("btnWpCatCancelEdit");
  const saveBtn = document.getElementById("btnWpCatSave");
  if (nameEl) nameEl.value = "";
  if (orderEl) orderEl.value = String((activeWhatsappPhotosManifest?.categories?.length || 0) + 1);
  if (chkEl) chkEl.checked = true;
  if (modeLbl) modeLbl.textContent = uiStr("➕ नवीन Category जोडा", "➕ Add New Category", "➕ नई Category जोड़ें");
  if (cancelBtn) cancelBtn.classList.add("hidden");
  if (saveBtn) saveBtn.textContent = uiStr("✓ Category जतन करा", "✓ Save Category", "✓ Category सेव करें");
}

function renderWpCategoriesModalList() {
  const container = document.getElementById("wpCategoriesListContainer");
  if (!container) return;
  const cats = getSortedWpCategories();
  const items = activeWhatsappPhotosManifest?.items || [];

  if (cats.length === 0) {
    container.innerHTML = `<div class="bg-slate-50 border border-dashed border-slate-300 rounded-2xl p-5 text-center text-slate-500 font-semibold">${uiStr(
      "अजून एकही Category नाही. वरती नाव टाकून पहिली Category तयार करा.",
      "No categories yet. Enter a name above to create your first category.",
      "अभी तक कोई Category नहीं है। ऊपर नाम डालकर पहली Category बनाएं।"
    )}</div>`;
    return;
  }

  container.innerHTML = cats.map(cat => {
    const cnt = items.filter(it => it.category_id === cat.id).length;
    const statusPill = cat.enabled !== false
      ? `<span class="text-[10px] font-extrabold bg-emerald-100 text-emerald-800 px-2 py-0.5 rounded-full">${uiStr("सुरू", "Enabled", "सक्रिय")}</span>`
      : `<span class="text-[10px] font-extrabold bg-slate-200 text-slate-600 px-2 py-0.5 rounded-full">${uiStr("बंद", "Hidden", "बंद")}</span>`;
    return `
      <div class="flex items-center justify-between gap-2 bg-white border border-slate-200 rounded-2xl px-3.5 py-2.5 shadow-2xs">
        <div class="min-w-0 flex-1">
          <div class="flex flex-wrap items-center gap-2">
            <span class="text-[10px] font-extrabold bg-indigo-50 text-indigo-800 border border-indigo-200 px-2 py-0.5 rounded-md">#${toMarathiDigits(cat.order)}</span>
            <span class="font-extrabold text-slate-800 truncate">${escapeHtml(cat.name)}</span>
            ${statusPill}
            <span class="text-[10.5px] text-slate-500 font-semibold">(${toMarathiDigits(cnt)} ${uiStr("फोटो", "photos", "फ़ोटो")})</span>
          </div>
        </div>
        <div class="flex items-center gap-1.5 shrink-0">
          <button type="button" onclick="openWpUploadForCategory('${cat.id}')" class="px-2.5 py-1 rounded-lg bg-emerald-50 hover:bg-emerald-100 text-emerald-800 border border-emerald-200 font-bold text-[11px] cursor-pointer">➕ ${uiStr("फोटो", "Photo", "फ़ोटो")}</button>
          <button type="button" onclick="editWpCategory('${cat.id}')" class="px-2.5 py-1 rounded-lg bg-amber-50 hover:bg-amber-100 text-amber-900 border border-amber-200 font-bold text-[11px] cursor-pointer">✏️ ${uiStr("एडिट", "Edit", "संपादित")}</button>
          <button type="button" onclick="deleteWpCategory('${cat.id}')" class="px-2.5 py-1 rounded-lg bg-red-50 hover:bg-red-100 text-red-700 border border-red-200 font-bold text-[11px] cursor-pointer">🗑️ ${uiStr("डिलीट", "Delete", "हटाएं")}</button>
        </div>
      </div>`;
  }).join("");
}

function setWpModalFeedback(elId, msg, type = "red") {
  const el = document.getElementById(elId);
  if (!el) return;
  if (!msg) {
    el.className = "hidden text-xs font-bold rounded-xl px-3 py-2";
    el.textContent = "";
    return;
  }
  const cls = type === "green"
    ? "text-emerald-800 bg-emerald-50 border border-emerald-200"
    : (type === "amber"
      ? "text-amber-900 bg-amber-50 border border-amber-200"
      : "text-red-700 bg-red-50 border border-red-200");
  el.className = `text-xs font-bold rounded-xl px-3 py-2 ${cls}`;
  el.textContent = msg;
}

function openWpCategoryModal() {
  const modal = document.getElementById("wpCategoryModal");
  const sub = document.getElementById("wpCatModalLangSubtitle");
  if (sub) sub.textContent = `${getLangMeta().label} (${getWhatsappDataPrefix(activeLang)})`;
  setWpModalFeedback("wpCatModalStatusMsg", "");
  resetWpCategoryForm();
  renderWpCategoriesModalList();
  modal?.classList.remove("hidden");
}

window.editWpCategory = function(catId) {
  const cat = (activeWhatsappPhotosManifest?.categories || []).find(c => c.id === catId);
  if (!cat) return;
  editingWpCategoryId = cat.id;
  setWpModalFeedback("wpCatModalStatusMsg", "");
  document.getElementById("wpCatNameInput").value = cat.name || "";
  document.getElementById("wpCatOrderInput").value = String(cat.order || 1);
  document.getElementById("wpCatEnabledChk").checked = cat.enabled !== false;
  document.getElementById("wpCatFormModeLabel").textContent = uiStr(`✏️ "${cat.name}" एडिट करा`, `✏️ Edit "${cat.name}"`, `✏️ "${cat.name}" संपादित करें`);
  document.getElementById("btnWpCatCancelEdit")?.classList.remove("hidden");
  document.getElementById("btnWpCatSave").textContent = uiStr("✓ बदल जतन करा", "✓ Update Category", "✓ बदलाव सेव करें");
};

window.deleteWpCategory = function(catId) {
  const cats = activeWhatsappPhotosManifest?.categories || [];
  const cat = cats.find(c => c.id === catId);
  if (!cat) return;
  const linkedPhotos = (activeWhatsappPhotosManifest?.items || []).filter(it => it.category_id === catId);
  const msg = linkedPhotos.length > 0
    ? uiStr(
        `"${cat.name}" ही Category डिलीट करायची का?\n\n⚠️ या Category मध्ये ${toMarathiDigits(linkedPhotos.length)} फोटो आहेत — ते सर्व फोटो सुद्धा यादीतून डिलीट होतील.`,
        `Delete category "${cat.name}"?\n\n⚠️ This category has ${linkedPhotos.length} photo(s) — those photos will also be deleted.`,
        `क्या आप "${cat.name}" Category हटाना चाहते हैं?\n\n⚠️ इस Category में ${toMarathiDigits(linkedPhotos.length)} फ़ोटो हैं — वे सभी फ़ोटो भी हटा दिए जाएंगे।`
      )
    : uiStr(`"${cat.name}" ही Category डिलीट करायची का?`, `Delete category "${cat.name}"?`, `क्या आप "${cat.name}" Category हटाना चाहते हैं?`);
  if (!confirm(msg)) return;

  linkedPhotos.forEach(it => {
    if (it.file_name) {
      delete pendingWhatsappPhotoUploads[it.file_name];
      pendingWhatsappPhotoDeletes.add(it.file_name);
    }
  });
  activeWhatsappPhotosManifest.items = (activeWhatsappPhotosManifest.items || []).filter(it => it.category_id !== catId);
  activeWhatsappPhotosManifest.categories = cats.filter(c => c.id !== catId);
  if (editingWpCategoryId === catId) resetWpCategoryForm();
  saveWhatsappPhotosDraft();
  renderWpCategoriesModalList();
  populateWpModalCategorySelect();
  renderWhatsappPhotosSection();
  setWpModalFeedback("wpCatModalStatusMsg", uiStr(`🗑️ "${cat.name}" Category डिलीट केली.`, `🗑️ Deleted "${cat.name}".`, `🗑️ "${cat.name}" Category हटा दी गई।`), "amber");
};

function saveWpCategoryFromForm() {
  const name = (document.getElementById("wpCatNameInput")?.value || "").trim();
  const order = parseInt(document.getElementById("wpCatOrderInput")?.value || "1", 10) || 1;
  const enabled = !!document.getElementById("wpCatEnabledChk")?.checked;
  if (!name) {
    const m = uiStr("कृपया Category चे नाव लिहा!", "Please enter a category name!", "कृपया Category का नाम लिखें!");
    setWpModalFeedback("wpCatModalStatusMsg", m, "red");
    showAlert(m, "red");
    return;
  }
  const cats = activeWhatsappPhotosManifest.categories || (activeWhatsappPhotosManifest.categories = []);
  const dup = cats.find(c => c.id !== editingWpCategoryId && (c.name || "").trim().toLowerCase() === name.toLowerCase());
  if (dup) {
    const m = uiStr("ही Category आधीच अस्तित्वात आहे!", "This category already exists!", "यह Category पहले से मौजूद है!");
    setWpModalFeedback("wpCatModalStatusMsg", m, "amber");
    showAlert(m, "amber");
    return;
  }

  let savedCatId = editingWpCategoryId;
  const wasEdit = !!editingWpCategoryId;
  if (editingWpCategoryId) {
    const existing = cats.find(c => c.id === editingWpCategoryId);
    if (existing) {
      existing.name = name;
      existing.order = order;
      existing.enabled = enabled;
    }
  } else {
    savedCatId = `cat_${Date.now()}`;
    cats.push({ id: savedCatId, name, order, enabled });
  }

  saveWhatsappPhotosDraft();
  if (!wasEdit && savedCatId) {
    wpActiveCategoryFilter = savedCatId;
  }
  resetWpCategoryForm();
  renderWpCategoriesModalList();
  populateWpModalCategorySelect(savedCatId);
  renderWhatsappPhotosSection();
  setWpModalFeedback(
    "wpCatModalStatusMsg",
    wasEdit
      ? uiStr(`✅ "${name}" Category अपडेट झाली!`, `✅ Updated category "${name}"!`, `✅ "${name}" Category अपडेट हुई!`)
      : uiStr(`✅ "${name}" Category जोडली! आता 'फोटो' बटण दाबून यात फोटो अपलोड करा किंवा 'बंद करा' दाबा.`, `✅ Added category "${name}"! Upload a photo now or close this dialog.`, `✅ "${name}" Category जोड़ी गई!`),
    "green"
  );
}

window.openWpUploadForCategory = function(catId) {
  document.getElementById("wpCategoryModal")?.classList.add("hidden");
  wpActiveCategoryFilter = catId || "all";
  renderWhatsappPhotosSection();
  openWpPhotoModalForNew(catId);
};

function addWpQuickCategory() {
  const inp = document.getElementById("wpQuickCatNameInput");
  const msgEl = document.getElementById("wpQuickCatMsg");
  const name = (inp?.value || "").trim();
  const showQuickMsg = (txt, ok) => {
    if (!msgEl) return;
    msgEl.textContent = txt;
    msgEl.className = ok
      ? "text-xs font-bold px-2.5 py-1 rounded-lg bg-emerald-100 text-emerald-800"
      : "text-xs font-bold px-2.5 py-1 rounded-lg bg-red-100 text-red-700";
    setTimeout(() => { if (msgEl) msgEl.className = "hidden"; }, 3500);
  };
  if (!name) {
    showQuickMsg(uiStr("कृपया Category चे नाव लिहा!", "Enter category name!", "Category का नाम लिखें!"), false);
    inp?.focus();
    return;
  }
  const cats = activeWhatsappPhotosManifest.categories || (activeWhatsappPhotosManifest.categories = []);
  const dup = cats.find(c => (c.name || "").trim().toLowerCase() === name.toLowerCase());
  if (dup) {
    wpActiveCategoryFilter = dup.id;
    renderWhatsappPhotosSection();
    showQuickMsg(uiStr(`"${dup.name}" आधीच आहे — निवडली!`, `"${dup.name}" already exists — selected!`, `"${dup.name}" पहले से है!`), true);
    return;
  }
  const nextOrder = cats.reduce((mx, c) => Math.max(mx, Number(c.order) || 0), 0) + 1;
  const newCat = { id: `cat_${Date.now()}`, name, order: nextOrder, enabled: true };
  cats.push(newCat);
  wpActiveCategoryFilter = newCat.id;
  if (inp) inp.value = "";
  saveWhatsappPhotosDraft();
  populateWpModalCategorySelect(newCat.id);
  renderWhatsappPhotosSection();
  showQuickMsg(uiStr(`✅ "${name}" जोडली! आता फोटो अपलोड करा.`, `✅ Added "${name}"! Now upload photos.`, `✅ "${name}" जोड़ी गई!`), true);
}

// --- Photo Upload / Edit Modal (Fixed 800x800 WebP Conversion + Live Card Preview) ---
function populateWpModalCategorySelect(preferCatId = null) {
  const sel = document.getElementById("wpModalCategorySelect");
  if (!sel) return;
  const cats = getSortedWpCategories();
  if (cats.length === 0) {
    sel.innerHTML = `<option value="">${uiStr("आधी Category तयार करा (+ नवी Category दाबा)", "Create a category first (+ New Category)", "पहले Category बनाएं (+ नई Category दबाएं)")}</option>`;
    return;
  }
  const prev = preferCatId || sel.value;
  sel.innerHTML = cats.map(c => `<option value="${c.id}">${escapeHtml(c.name)}${c.enabled === false ? " (Hidden)" : ""}</option>`).join("");
  if (prev && cats.some(c => c.id === prev)) sel.value = prev;
}

let wpModalCropState = { zoom: 1, panX: 0, panY: 0 };
let wpModalCropDirty = false;
let wpCropDragBound = false;
const wpModalOriginalSourceCache = {};

function syncWpModalCropControlsUI() {
  const wrap = document.getElementById("wpModalCropControls");
  const range = document.getElementById("wpModalZoomRange");
  const lbl = document.getElementById("wpModalZoomLabel");
  if (wrap) wrap.classList.toggle("hidden", !wpModalLoadedImage);
  if (range) range.value = String(wpModalCropState.zoom);
  if (lbl) lbl.textContent = `${Number(wpModalCropState.zoom || 1).toFixed(2)}×`;
}

function drawWpTransformedTemplate(img, fitMode = "cover") {
  const canvas = document.getElementById("wpModalTemplateCanvas");
  if (!canvas || !img) return null;
  const ctx = canvas.getContext("2d");
  const size = WP_TARGET_SIZE;
  canvas.width = size;
  canvas.height = size;

  ctx.clearRect(0, 0, size, size);
  ctx.fillStyle = "#FFFFFF";
  ctx.fillRect(0, 0, size, size);

  const iw = img.naturalWidth || img.width;
  const ih = img.naturalHeight || img.height;
  if (!iw || !ih) return null;

  const baseScale = fitMode === "contain"
    ? Math.min(size / iw, size / ih)
    : Math.max(size / iw, size / ih);
  const zoom = Math.min(3.5, Math.max(0.5, Number(wpModalCropState.zoom) || 1));
  const dw = iw * baseScale * zoom;
  const dh = ih * baseScale * zoom;

  const maxPanX = Math.abs(dw - size) / 2;
  const maxPanY = Math.abs(dh - size) / 2;
  wpModalCropState.panX = Math.max(-maxPanX, Math.min(maxPanX, Number(wpModalCropState.panX) || 0));
  wpModalCropState.panY = Math.max(-maxPanY, Math.min(maxPanY, Number(wpModalCropState.panY) || 0));

  const dx = (size - dw) / 2 + wpModalCropState.panX;
  const dy = (size - dh) / 2 + wpModalCropState.panY;
  ctx.drawImage(img, dx, dy, dw, dh);
  return canvas;
}

function encodeWpImageToFixedWebP(img, fitMode = "cover") {
  const canvas = drawWpTransformedTemplate(img, fitMode);
  if (!canvas) return null;

  let dataUrl = "";
  let ext = "webp";
  const qualities = [0.82, 0.74, 0.66, 0.58];
  for (const q of qualities) {
    const attempt = canvas.toDataURL("image/webp", q);
    if (attempt.startsWith("data:image/webp")) {
      dataUrl = attempt;
      const kbCheck = Math.round((attempt.split(",")[1].length * 3) / 4 / 1024);
      if (kbCheck <= 130) break;
    } else {
      dataUrl = canvas.toDataURL("image/jpeg", q);
      ext = "jpg";
      break;
    }
  }

  const b64 = dataUrl.split(",")[1] || "";
  const kb = Math.max(1, Math.round((b64.length * 3) / 4 / 1024));
  return { b64, kb, width: WP_TARGET_SIZE, height: WP_TARGET_SIZE, ext, canvas };
}

function drawWpFinalPreviewCard(templateSource) {
  const outCanvas = document.getElementById("wpModalFinalPreviewCanvas");
  if (!outCanvas) return;
  const ctx = outCanvas.getContext("2d");
  const w = 800;
  const h = 1000;
  outCanvas.width = w;
  outCanvas.height = h;

  ctx.fillStyle = "#FFFFFF";
  ctx.fillRect(0, 0, w, h);

  // 1) Top 800x800 Template Image
  if (templateSource) {
    ctx.drawImage(templateSource, 0, 0, 800, 800);
  } else {
    ctx.fillStyle = "#FEF3C7";
    ctx.fillRect(0, 0, 800, 800);
    ctx.fillStyle = "#92400E";
    ctx.font = "bold 28px sans-serif";
    ctx.textAlign = "center";
    ctx.fillText(uiStr("येथे तुमचा 800×800 फोटो दिसेल", "Your 800×800 photo appears here", "यहाँ आपका 800×800 फ़ोटो दिखेगा"), 400, 400);
  }

  // 2) White User Strip (800..932)
  ctx.fillStyle = "#FFFFFF";
  ctx.fillRect(0, 800, w, 132);

  // Overlapping Circular Avatar on bottom-left
  const cx = 112;
  const cy = 838;
  const rad = 64;
  ctx.save();
  ctx.shadowColor = "rgba(0,0,0,0.22)";
  ctx.shadowBlur = 14;
  ctx.shadowOffsetY = 4;
  ctx.beginPath();
  ctx.arc(cx, cy, rad + 5, 0, Math.PI * 2);
  ctx.fillStyle = "#FFFFFF";
  ctx.fill();
  ctx.restore();

  ctx.beginPath();
  ctx.arc(cx, cy, rad, 0, Math.PI * 2);
  ctx.fillStyle = "#1E40AF";
  ctx.fill();
  ctx.fillStyle = "#FFFFFF";
  ctx.font = "bold 46px sans-serif";
  ctx.textAlign = "center";
  ctx.textBaseline = "middle";
  ctx.fillText("👤", cx, cy + 2);

  // User Name
  ctx.fillStyle = "#1F2937";
  ctx.font = "bold 36px sans-serif";
  ctx.textAlign = "left";
  ctx.textBaseline = "middle";
  ctx.fillText(uiStr("तुमचे नाव येथे", "Your Name Here", "आपका नाम यहाँ"), 206, 868);

  // 3) Bottom App Advertisement Strip (932..1000)
  ctx.fillStyle = "#7F1D1D";
  ctx.fillRect(0, 932, w, 68);
  ctx.fillStyle = "#FCD34D";
  ctx.fillRect(0, 932, w, 3);
  ctx.fillStyle = "#FFFFFF";
  ctx.font = "bold 22px sans-serif";
  ctx.textAlign = "center";
  ctx.textBaseline = "middle";
  ctx.fillText("📅 Marathi Calendar App • Download Free on Play Store", 400, 968);
}

function refreshWpModalPreviewsFastOnly() {
  const fitMode = document.getElementById("wpModalFitMode")?.value || "cover";
  if (!wpModalLoadedImage) return;
  const canvas = drawWpTransformedTemplate(wpModalLoadedImage, fitMode);
  if (canvas) drawWpFinalPreviewCard(canvas);
}

function refreshWpModalPreviewsFromImage(forceEncode = true) {
  const fitMode = document.getElementById("wpModalFitMode")?.value || "cover";
  const metaEl = document.getElementById("wpModalImageMeta");
  syncWpModalCropControlsUI();

  if (!wpModalLoadedImage) {
    const tCanvas = document.getElementById("wpModalTemplateCanvas");
    if (tCanvas) {
      const tCtx = tCanvas.getContext("2d");
      tCtx.fillStyle = "#F8FAFC";
      tCtx.fillRect(0, 0, WP_TARGET_SIZE, WP_TARGET_SIZE);
    }
    drawWpFinalPreviewCard(null);
    return;
  }

  if (!forceEncode) {
    refreshWpModalPreviewsFastOnly();
    return;
  }

  try {
    const encoded = encodeWpImageToFixedWebP(wpModalLoadedImage, fitMode);
    if (!encoded) return;
    wpModalProcessedBase64 = encoded.b64;
    wpModalProcessedMeta = { width: encoded.width, height: encoded.height, size_kb: encoded.kb, ext: encoded.ext };
    wpModalCropDirty = false;
    drawWpFinalPreviewCard(encoded.canvas);

    if (metaEl) {
      const origW = wpModalLoadedImage.naturalWidth || wpModalLoadedImage.width;
      const origH = wpModalLoadedImage.naturalHeight || wpModalLoadedImage.height;
      metaEl.textContent = encoded.kb > WP_MAX_FILE_KB
        ? uiStr(
            `⚠️ साईझ ${encoded.kb} KB झाली आहे (${WP_MAX_FILE_KB} KB पेक्षा कमी हवी) — कृपया थोडी साधी/लहान इमेज निवडा.`,
            `⚠️ Size is ${encoded.kb} KB (should be under ${WP_MAX_FILE_KB} KB) — please choose a lighter image.`,
            `⚠️ आकार ${encoded.kb} KB हो गया है (${WP_MAX_FILE_KB} KB से कम होना चाहिए)।`
          )
        : uiStr(
            `✅ तयार: ${encoded.width}×${encoded.height} px (${encoded.ext.toUpperCase()}) • ${encoded.kb} KB • Zoom ${Number(wpModalCropState.zoom).toFixed(2)}× (मूळ: ${origW}×${origH})`,
            `✅ Ready: ${encoded.width}×${encoded.height} px (${encoded.ext.toUpperCase()}) • ${encoded.kb} KB • Zoom ${Number(wpModalCropState.zoom).toFixed(2)}× (Original: ${origW}×${origH})`,
            `✅ तैयार: ${encoded.width}×${encoded.height} px (${encoded.ext.toUpperCase()}) • ${encoded.kb} KB • Zoom ${Number(wpModalCropState.zoom).toFixed(2)}×`
          );
      metaEl.className = encoded.kb > WP_MAX_FILE_KB ? "text-[11px] text-red-700 font-bold" : "text-[11px] text-emerald-700 font-bold";
    }
  } catch (err) {
    console.warn("wpModal encode warning:", err);
  }
}

function bindWpTemplateCropInteractions() {
  if (wpCropDragBound) return;
  const canvas = document.getElementById("wpModalTemplateCanvas");
  if (!canvas) return;
  wpCropDragBound = true;

  let dragging = false;
  let lastX = 0;
  let lastY = 0;

  canvas.addEventListener("pointerdown", e => {
    if (!wpModalLoadedImage) return;
    dragging = true;
    lastX = e.clientX;
    lastY = e.clientY;
    try { canvas.setPointerCapture(e.pointerId); } catch (_) {}
  });

  canvas.addEventListener("pointermove", e => {
    if (!dragging || !wpModalLoadedImage) return;
    const rect = canvas.getBoundingClientRect();
    const scaleFactor = rect.width > 0 ? (WP_TARGET_SIZE / rect.width) : 1;
    wpModalCropState.panX += (e.clientX - lastX) * scaleFactor;
    wpModalCropState.panY += (e.clientY - lastY) * scaleFactor;
    lastX = e.clientX;
    lastY = e.clientY;
    wpModalCropDirty = true;
    refreshWpModalPreviewsFastOnly();
  });

  const stopDrag = e => {
    if (!dragging) return;
    dragging = false;
    try { canvas.releasePointerCapture(e.pointerId); } catch (_) {}
    if (wpModalLoadedImage && wpModalCropDirty) {
      refreshWpModalPreviewsFromImage(true);
    }
  };
  canvas.addEventListener("pointerup", stopDrag);
  canvas.addEventListener("pointercancel", stopDrag);

  canvas.addEventListener("wheel", e => {
    if (!wpModalLoadedImage) return;
    e.preventDefault();
    const step = e.deltaY < 0 ? 0.08 : -0.08;
    wpModalCropState.zoom = Math.min(3.5, Math.max(0.5, Number((wpModalCropState.zoom + step).toFixed(2))));
    wpModalCropDirty = true;
    syncWpModalCropControlsUI();
    refreshWpModalPreviewsFromImage(true);
  }, { passive: false });
}

// --- Simple 1-Click Schedule Mapping State (Weekdays / Calendar Events / Fixed Dates) ---
let wpModalSelectedEvents = [];
let wpModalSelectedWeekdays = [];
let wpModalSelectedFixedDates = [];
const wpCalendarEventsIndexByLang = {};

function getWpLocalIsoDate(dateObj = new Date()) {
  const y = dateObj.getFullYear();
  const m = String(dateObj.getMonth() + 1).padStart(2, "0");
  const d = String(dateObj.getDate()).padStart(2, "0");
  return `${y}-${m}-${d}`;
}

function buildWpUpcoming7DayEventsCache(lang = activeLang) {
  const allDays = [];
  const now = new Date();
  const years = Array.from(new Set([now.getFullYear(), now.getFullYear() + 1]));
  if (typeof calendarDataCache === "object" && calendarDataCache) {
    years.forEach(yr => {
      if (Array.isArray(calendarDataCache[yr])) allDays.push(...calendarDataCache[yr]);
    });
  }
  const indexList = wpCalendarEventsIndexByLang[lang] || [];
  const map = new Map(); // offset -> array of labels
  for (let offset = 0; offset <= 7; offset++) {
    const dt = new Date(now.getFullYear(), now.getMonth(), now.getDate() + offset);
    const iso = getWpLocalIsoDate(dt);
    const mmdd = iso.slice(5, 10);
    const labels = [];
    const exactDay = allDays.find(d => d && d.date === iso);
    if (exactDay) {
      if (exactDay.isEkadashi) labels.push(uiStr("एकादशी", "Ekadashi", "एकादशी"));
      if (exactDay.isSankashti) labels.push(uiStr("संकष्टी चतुर्थी", "Sankashti Chaturthi", "संकष्टी चतुर्थी"));
      if (exactDay.isPurnima || exactDay.isPournima) labels.push(uiStr("पौर्णिमा", "Purnima", "पूर्णिमा"));
      if (exactDay.isAmavasya) labels.push(uiStr("अमावास्या", "Amavasya", "अमावस्या"));
      for (let i = 1; i <= 8; i++) {
        if (exactDay[`festival ${i}`]) labels.push(cleanWpEventDisplayLabel(exactDay[`festival ${i}`]));
      }
      if (Array.isArray(exactDay.shareableFestivals)) {
        exactDay.shareableFestivals.forEach(v => { if (v) labels.push(cleanWpEventDisplayLabel(v)); });
      }
    } else if (indexList.length > 0) {
      indexList.forEach(ev => {
        if (ev.mmdd === mmdd || ev.date === iso) labels.push(ev.label);
      });
    }
    map.set(offset, labels);
  }
  return map;
}

function buildWpAppPreviewBadgeHtml(item, catName) {
  const norm = s => String(s || "").toLowerCase().replace(/[\s\-_.,•✦!?'\"()]+/g, "").replace(/(च्या|ची|चा|चे|की|का|के)$/, "");
  const now = new Date();
  const todayDow = now.getDay() + 1; // 1=Sun..7=Sat
  const wdLabels = getWpWeekdayShortLabels();
  const fixedDates = Array.isArray(item.fixed_dates) ? item.fixed_dates.map(d => String(d || "").trim()).filter(Boolean) : [];
  const eventTags = Array.isArray(item.event_tags) ? item.event_tags.map(t => String(t || "").replace(/\s+/g, " ").trim()).filter(Boolean) : [];
  const weekdays = Array.isArray(item.weekdays) ? Array.from(new Set(item.weekdays.map(Number).filter(w => w >= 1 && w <= 7))) : [];

  let best = null; // { tier: 0=TODAY_EV, 1=TODAY_WD, 2=UPCOMING_EV, 3=UPCOMING_WD, days, dow }

  // 1) Fixed dates (MM-DD yearly or YYYY-MM-DD exact)
  if (fixedDates.length > 0) {
    for (let offset = 0; offset <= 7; offset++) {
      const dt = new Date(now.getFullYear(), now.getMonth(), now.getDate() + offset);
      const iso = getWpLocalIsoDate(dt);
      const mmdd = iso.slice(5, 10);
      const matched = fixedDates.some(fd => (fd.length === 5 && fd === mmdd) || (fd.length === 10 && fd === iso));
      if (matched) {
        best = { tier: offset === 0 ? 0 : 2, days: offset };
        break;
      }
    }
  }

  // 2) Events (honor explicit tags; only check title/cat if both tags and dates are empty)
  const shouldCheckEvents = eventTags.length > 0 || fixedDates.length === 0;
  if ((!best || best.tier !== 0) && shouldCheckEvents) {
    const eventsByOffset = buildWpUpcoming7DayEventsCache(activeLang);
    const excludeNewYearEve = s => /newyears?eve|yearseve|yearsend|yearend|वर्षअखेर|सालकाअंत|नववर्षकीसंध्या/.test(s);
    const newYearSyn = ["नववर्ष", "नूतनवर्ष", "नवीनवर्ष", "नयासाल", "नयेसाल", "नएसाल", "नयावर्ष", "newyear", "happynewyear"];
    const tagNorms = eventTags.map(norm).filter(t => t.length >= 2);
    const fallbackNorm = norm(`${item.title || ""} ${catName || ""}`);
    const matchText = (evNorm) => {
      if (evNorm.length < 3) return false;
      const isEvNewYear = !excludeNewYearEve(evNorm) && newYearSyn.some(k => evNorm.includes(k));
      if (eventTags.length > 0) {
        return tagNorms.some(tn => {
          if (tn === evNorm || (evNorm.length >= 4 && (tn.includes(evNorm) || evNorm.includes(tn)))) return true;
          if (isEvNewYear && !excludeNewYearEve(tn) && newYearSyn.some(k => tn.includes(k))) return true;
          return false;
        });
      }
      if (fallbackNorm.length >= 4 && fallbackNorm.includes(evNorm)) return true;
      if (isEvNewYear && !excludeNewYearEve(fallbackNorm) && newYearSyn.some(k => fallbackNorm.includes(k))) return true;
      return false;
    };
    for (let offset = 0; offset <= 7; offset++) {
      if (best && offset >= best.days) break;
      const evLabels = eventsByOffset.get(offset) || [];
      if (evLabels.some(lbl => matchText(norm(lbl)))) {
        best = { tier: offset === 0 ? 0 : 2, days: offset };
        break;
      }
    }
  }

  // 3) Weekdays (0 = today, 1..6 = upcoming)
  if ((!best || best.tier !== 0) && weekdays.length > 0) {
    const nextWd = weekdays.map(w => ({ w, diff: (w - todayDow + 7) % 7 })).sort((a, b) => a.diff - b.diff)[0];
    if (nextWd) {
      if (nextWd.diff === 0) best = { tier: 1, days: 0, dow: nextWd.w };
      else if (!best && nextWd.diff <= 6) best = { tier: 3, days: nextWd.diff, dow: nextWd.w };
    }
  }

  if (!best) {
    return `<span class="absolute bottom-2 left-2 text-[9.5px] font-bold bg-slate-900/75 text-slate-100 px-2 py-0.5 rounded-md backdrop-blur-xs">App: ${uiStr("७ दिवसांनंतर (Shuffle)", "After 7d (Shuffle)", "7 दिन बाद (Shuffle)")}</span>`;
  }
  if (best.tier === 0) {
    return `<span class="absolute bottom-2 left-2 text-[10px] font-extrabold bg-rose-700 text-white px-2 py-0.5 rounded-md shadow">App: ${uiStr("आज", "Today", "आज")}</span>`;
  }
  if (best.tier === 1) {
    return `<span class="absolute bottom-2 left-2 text-[10px] font-extrabold bg-blue-700 text-white px-2 py-0.5 rounded-md shadow">App: ${uiStr("आज", "Today", "आज")} ${escapeHtml(wdLabels[best.dow - 1])}</span>`;
  }
  const whenLbl = best.days === 1
    ? uiStr("उद्या", "Tomorrow", "कल")
    : uiStr(`${toMarathiDigits(best.days)} दिवसांत`, `in ${best.days}d`, `${best.days} दिन में`);
  if (best.tier === 3) {
    return `<span class="absolute bottom-2 left-2 text-[10px] font-extrabold bg-sky-700 text-white px-2 py-0.5 rounded-md shadow">App: ${escapeHtml(wdLabels[best.dow - 1])} • ${whenLbl}</span>`;
  }
  return `<span class="absolute bottom-2 left-2 text-[10px] font-extrabold bg-amber-600 text-white px-2 py-0.5 rounded-md shadow">App: ${whenLbl}</span>`;
}

const WP_WEEKDAY_LABELS = {
  mr: ["रवि", "सोम", "मंगळ", "बुध", "गुरु", "शुक्र", "शनि"],
  en: ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"],
  hi: ["रवि", "सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि"]
};

const WP_MONTH_SHORT = {
  mr: ["जाने", "फेब्रु", "मार्च", "एप्रिल", "मे", "जून", "जुलै", "ऑग", "सप्टें", "ऑक्टो", "नोव्हें", "डिसें"],
  en: ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"],
  hi: ["जन", "फर", "मार्च", "अप्रैल", "मई", "जून", "जुल", "अग", "सितं", "अक्टू", "नवं", "दिसं"]
};

function getWpWeekdayShortLabels() {
  return WP_WEEKDAY_LABELS[activeLang] || WP_WEEKDAY_LABELS.mr;
}

function formatWpMonthDayLabel(dateStr, includeYearlySuffix = true) {
  const clean = String(dateStr || "").trim();
  const months = WP_MONTH_SHORT[activeLang] || WP_MONTH_SHORT.mr;
  if (clean.length === 10 && clean[4] === "-" && clean[7] === "-") {
    const yr = clean.slice(0, 4);
    const mIdx = parseInt(clean.slice(5, 7), 10) - 1;
    const dNum = parseInt(clean.slice(8, 10), 10);
    if (!isNaN(mIdx) && !isNaN(dNum) && mIdx >= 0 && mIdx <= 11) {
      return `${dNum} ${months[mIdx]} ${yr}`;
    }
    return clean;
  }
  const parts = clean.split("-");
  if (parts.length !== 2) return clean;
  const mIdx = parseInt(parts[0], 10) - 1;
  const dNum = parseInt(parts[1], 10);
  if (isNaN(mIdx) || isNaN(dNum) || mIdx < 0 || mIdx > 11) return clean;
  const base = `${dNum} ${months[mIdx]}`;
  return includeYearlySuffix ? `${base} • ${uiStr("दरवर्षी", "Every Yr", "हर वर्ष")}` : base;
}

function cleanWpEventDisplayLabel(rawLabel) {
  let clean = String(rawLabel || "").trim();
  if (!clean) return "";
  // फक्त वेळेचे किंवा आकड्यांचे कंस काढून टाका; सणाची समानार्थी नावे जसे "(होलिका दहन)" / "(ख्रिसमस)" तसेच ठेवा!
  clean = clean.replace(/\(([^)]*)\)/g, (full, inner) => {
    const t = String(inner || "").trim();
    const looksLikeTime = t.includes(":") || /\b(am|pm)\b/i.test(t) || /^[0-9०-९.\s-]+$/.test(t);
    return looksLikeTime ? " " : ` (${t}) `;
  });
  return clean.replace(/\s+/g, " ").trim();
}

function extractCalendarEventOptionsFromDays(days) {
  const map = new Map();
  const addEntry = (label, dateStr) => {
    const clean = cleanWpEventDisplayLabel(label);
    if (!clean || clean.length < 3) return;
    const key = clean.toLowerCase().replace(/\s+/g, " ");
    const mmdd = (dateStr && dateStr.length >= 10) ? dateStr.slice(5, 10) : "";
    if (!map.has(key)) {
      map.set(key, { label: clean, date: dateStr || "", mmdd });
    }
  };
  (days || []).forEach(d => {
    if (!d) return;
    const dt = d.date || "";
    if (d.isEkadashi) addEntry(uiStr("एकादशी", "Ekadashi", "एकादशी"), dt);
    if (d.isSankashti) addEntry(uiStr("संकष्टी चतुर्थी", "Sankashti Chaturthi", "संकष्टी चतुर्थी"), dt);
    if (d.isPurnima || d.isPournima) addEntry(uiStr("पौर्णिमा", "Purnima", "पूर्णिमा"), dt);
    if (d.isAmavasya) addEntry(uiStr("अमावास्या", "Amavasya", "अमावस्या"), dt);
    for (let i = 1; i <= 8; i++) {
      const val = d[`festival ${i}`];
      if (val) addEntry(val, dt);
    }
    if (Array.isArray(d.shareableFestivals)) {
      d.shareableFestivals.forEach(val => addEntry(val, dt));
    }
  });
  return Array.from(map.values()).sort((a, b) => (a.mmdd || "99-99").localeCompare(b.mmdd || "99-99"));
}

async function ensureWpCalendarEventsIndex(lang = activeLang) {
  if (wpCalendarEventsIndexByLang[lang] && wpCalendarEventsIndexByLang[lang].length > 0) {
    return wpCalendarEventsIndexByLang[lang];
  }
  const years = [new Date().getFullYear(), new Date().getFullYear() + 1];
  const allDays = [];
  for (const yr of years) {
    try {
      if (lang === activeLang && calendarDataCache && Array.isArray(calendarDataCache[yr]) && calendarDataCache[yr].length > 0) {
        allDays.push(...calendarDataCache[yr]);
      } else if (typeof fetchDashboardDataFile === "function") {
        const loaded = await fetchDashboardDataFile(`calendar_data_${yr}.json`, "json", lang)
          || await fetchDashboardDataFile(`calendar_data_${yr}.enc`, "enc", lang);
        if (Array.isArray(loaded)) allDays.push(...loaded);
      }
    } catch (_) {}
  }
  const indexed = extractCalendarEventOptionsFromDays(allDays);
  wpCalendarEventsIndexByLang[lang] = indexed;
  return indexed;
}

function wpPhotoMatchesEventName(item, eventLabel, mmdd) {
  const norm = s => String(s || "").toLowerCase().replace(/[\s\-_.,•✦!?'\"()]+/g, "").replace(/(च्या|ची|चा|चे|की|का|के)$/, "");
  const evNorm = norm(eventLabel);
  if (mmdd && Array.isArray(item.fixed_dates) && item.fixed_dates.includes(mmdd)) return true;
  if (Array.isArray(item.event_tags) && item.event_tags.some(t => {
    const tn = norm(t);
    return tn && (tn === evNorm || tn.includes(evNorm) || evNorm.includes(tn));
  })) return true;
  const titleNorm = norm(item.title);
  return evNorm.length >= 4 && titleNorm.includes(evNorm);
}

async function renderWpUpcomingChecklist() {
  const wrap = document.getElementById("wpUpcomingChecklistWrap");
  const box = document.getElementById("wpUpcomingChecklist");
  if (!wrap || !box) return;
  const loadLang = activeLang;
  const hadIndex = !!(wpCalendarEventsIndexByLang[loadLang] && wpCalendarEventsIndexByLang[loadLang].length > 0);
  const allEvents = await ensureWpCalendarEventsIndex(loadLang);
  if (!allEvents.length) {
    wrap.classList.add("hidden");
    return;
  }
  if (!hadIndex && loadLang === activeLang) {
    renderWhatsappPhotosSection();
  }
  const todayMmDd = getWpLocalIsoDate().slice(5, 10);
  const upcoming = allEvents
    .filter(ev => ev.mmdd && ev.mmdd >= todayMmDd)
    .slice(0, 12);
  const list = upcoming.length > 0 ? upcoming : allEvents.slice(0, 10);
  const items = activeWhatsappPhotosManifest?.items || [];

  box.innerHTML = list.map(ev => {
    const count = items.filter(it => it.enabled !== false && wpPhotoMatchesEventName(it, ev.label, ev.mmdd)).length;
    const dateLbl = formatWpMonthDayLabel(ev.mmdd);
    if (count > 0) {
      return `<span class="px-2.5 py-1 rounded-full text-[11px] font-bold bg-emerald-50 text-emerald-800 border border-emerald-200">✓ ${escapeHtml(ev.label)} (${escapeHtml(dateLbl)}) • ${toMarathiDigits(count)}</span>`;
    }
    return `<button type="button" onclick="openWpUploadForEvent('${escapeHtml(ev.label)}','${escapeHtml(ev.mmdd)}')" class="px-2.5 py-1 rounded-full text-[11px] font-bold bg-amber-50 hover:bg-amber-100 text-amber-900 border border-amber-300 cursor-pointer">⚠️ ${escapeHtml(ev.label)} (${escapeHtml(dateLbl)}) • + ${uiStr("जोडा", "Add", "जोड़ें")}</button>`;
  }).join("");
  wrap.classList.remove("hidden");
}

window.openWpUploadForEvent = function(eventLabel) {
  openWpPhotoModalForNew();
  const cleanLabel = cleanWpEventDisplayLabel(eventLabel);
  const titleInp = document.getElementById("wpModalTitleInput");
  if (titleInp && !titleInp.value.trim()) titleInp.value = cleanLabel;
  if (cleanLabel && !wpModalSelectedEvents.some(t => t.toLowerCase() === cleanLabel.toLowerCase())) {
    wpModalSelectedEvents.push(cleanLabel);
  }
  // सण निवडल्यावर तारीख fixed_dates मध्ये टाकू नये, कारण होळी/दिवाळीसारखे सण दरवर्षी वेगळ्या तारखेला येतात!
  renderWpModalScheduleUI();
  renderWpEventBrowseList();
};

function renderWpModalScheduleUI() {
  // Weekdays 1=Sun .. 7=Sat + Daily toggle label
  const wdWrap = document.getElementById("wpModalWeekdayChips");
  if (wdWrap) {
    const labels = getWpWeekdayShortLabels();
    wdWrap.innerHTML = labels.map((lbl, i) => {
      const idx = i + 1;
      const active = wpModalSelectedWeekdays.includes(idx);
      const cls = active
        ? "bg-blue-700 text-white border-blue-800 shadow-xs"
        : "bg-white text-slate-700 border-slate-300 hover:bg-blue-50";
      return `<button type="button" onclick="toggleWpModalWeekday(${idx})" class="px-3 py-1.5 text-[11px] font-extrabold rounded-xl border transition cursor-pointer ${cls}">${active ? "✓ " : ""}${escapeHtml(lbl)}</button>`;
    }).join("");
  }
  const allBtn = document.getElementById("btnWpToggleAllWeekdays");
  if (allBtn) {
    const allSelected = [1, 2, 3, 4, 5, 6, 7].every(d => wpModalSelectedWeekdays.includes(d));
    allBtn.textContent = allSelected
      ? uiStr("✓ दररोज निवडले (सर्व काढा)", "✓ Daily Selected (Clear)", "✓ रोज़ाना चुना (हटाएं)")
      : uiStr("सर्व वार निवडा (दररोज)", "Select All (Daily)", "सभी वार चुनें (रोज़ाना)");
    allBtn.className = allSelected
      ? "px-2.5 py-1 rounded-lg bg-blue-700 hover:bg-blue-800 text-white border border-blue-800 text-[10px] font-extrabold cursor-pointer"
      : "px-2.5 py-1 rounded-lg bg-blue-50 hover:bg-blue-100 text-blue-800 border border-blue-200 text-[10px] font-extrabold cursor-pointer";
  }

  // Live weekday day-count calculation hint (Every Week vs One-Time)
  const calcHint = document.getElementById("wpModalWeekdayCalcHint");
  if (calcHint) {
    const uniqueWd = Array.from(new Set(wpModalSelectedWeekdays.filter(w => w >= 1 && w <= 7))).sort((a, b) => a - b);
    if (uniqueWd.length === 0) {
      calcHint.classList.add("hidden");
    } else {
      const labels = getWpWeekdayShortLabels();
      const todayDow = new Date().getDay() + 1; // 1=Sun .. 7=Sat
      const repeatChk = document.getElementById("wpModalWeekdayRepeatChk");
      const isRepeat = repeatChk ? !!repeatChk.checked : true;
      const upcomingList = uniqueWd
        .map(w => ({ w, diff: (w - todayDow + 7) % 7 }))
        .sort((a, b) => a.diff - b.diff)
        .map(x => {
          const dayLbl = labels[x.w - 1];
          const whenLbl = x.diff === 0
            ? uiStr("आज", "Today", "आज")
            : x.diff === 1
              ? uiStr("उद्या", "Tomorrow", "कल")
              : uiStr(`${x.diff} दिवसांत`, `in ${x.diff}d`, `${x.diff} दिन में`);
          return `${dayLbl} (${whenLbl})`;
        });
      const prefix = isRepeat
        ? uiStr(`🔁 दर आठवड्याला ${uniqueWd.length} दिवसांसाठी दिसेल:`, `🔁 Every week (${uniqueWd.length} day${uniqueWd.length > 1 ? "s" : ""}):`, `🔁 हर सप्ताह ${uniqueWd.length} दिन दिखेगा:`)
        : uiStr(`📌 फक्त येत्या १ आठवड्यासाठी (${uniqueWd.length} दिवस):`, `📌 One week only (${uniqueWd.length} day${uniqueWd.length > 1 ? "s" : ""}):`, `📌 सिर्फ आने वाले 1 सप्ताह (${uniqueWd.length} दिन):`);
      calcHint.textContent = `${prefix} ${upcomingList.join(", ")}`;
      calcHint.classList.remove("hidden");
    }
  }

  // Selected Festival / Jayanti Chips (Always repeat yearly by festival name)
  const evWrap = document.getElementById("wpModalSelectedEventChips");
  if (evWrap) {
    evWrap.innerHTML = wpModalSelectedEvents.map((ev, i) =>
      `<span class="inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[11px] font-bold bg-emerald-700 text-white">🔁 ${escapeHtml(ev)} <button type="button" onclick="removeWpModalEvent(${i})" class="hover:text-emerald-200 font-extrabold cursor-pointer">×</button></span>`
    ).join("");
  }

  // Fixed Date Chips (MM-DD = Every Year, YYYY-MM-DD = One-time exact date + past date warning)
  const dtWrap = document.getElementById("wpModalFixedDateChips");
  if (dtWrap) {
    const todayIso = getWpLocalIsoDate();
    dtWrap.innerHTML = wpModalSelectedFixedDates.map((md, i) => {
      const cleanMd = String(md || "").trim();
      const isYearly = cleanMd.length === 5;
      const isPastOneTime = !isYearly && cleanMd.length === 10 && cleanMd < todayIso;
      const chipCls = isPastOneTime
        ? "bg-red-700 text-white"
        : isYearly
          ? "bg-purple-700 text-white"
          : "bg-slate-700 text-white";
      const icon = isPastOneTime ? "⚠️" : isYearly ? "🗓️" : "📌";
      const warnTxt = isPastOneTime ? ` • ${uiStr("जुनी तारीख", "Past", "पुरानी")}` : "";
      return `<span class="inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[11px] font-bold ${chipCls}">${icon} ${escapeHtml(formatWpMonthDayLabel(cleanMd))}${warnTxt} <button type="button" onclick="removeWpModalFixedDate(${i})" class="hover:text-amber-200 font-extrabold cursor-pointer">×</button></span>`;
    }).join("");
  }
}

window.toggleWpModalWeekday = function(idx) {
  const hadNone = wpModalSelectedWeekdays.length === 0;
  const pos = wpModalSelectedWeekdays.indexOf(idx);
  if (pos >= 0) wpModalSelectedWeekdays.splice(pos, 1);
  else wpModalSelectedWeekdays.push(idx);
  wpModalSelectedWeekdays.sort((a, b) => a - b);
  const wdRepeatChk = document.getElementById("wpModalWeekdayRepeatChk");
  if (wdRepeatChk) {
    if (wpModalSelectedWeekdays.length === 0) wdRepeatChk.checked = false;
    else if (hadNone) wdRepeatChk.checked = true;
  }
  renderWpModalScheduleUI();
};

function toggleAllWpModalWeekdays() {
  const allSelected = [1, 2, 3, 4, 5, 6, 7].every(d => wpModalSelectedWeekdays.includes(d));
  wpModalSelectedWeekdays = allSelected ? [] : [1, 2, 3, 4, 5, 6, 7];
  const wdRepeatChk = document.getElementById("wpModalWeekdayRepeatChk");
  if (wdRepeatChk) wdRepeatChk.checked = !allSelected;
  renderWpModalScheduleUI();
}

window.toggleWpModalEventByLabel = function(label) {
  const clean = cleanWpEventDisplayLabel(label);
  if (!clean) return;
  const idx = wpModalSelectedEvents.findIndex(t => t.toLowerCase() === clean.toLowerCase());
  if (idx >= 0) wpModalSelectedEvents.splice(idx, 1);
  else wpModalSelectedEvents.push(clean);
  renderWpModalScheduleUI();
  renderWpEventBrowseList();
};

window.selectWpModalEventSuggestion = function(label) {
  const clean = cleanWpEventDisplayLabel(label);
  if (!clean) return;
  if (!wpModalSelectedEvents.some(t => t.toLowerCase() === clean.toLowerCase())) {
    wpModalSelectedEvents.push(clean);
  }
  const inp = document.getElementById("wpModalEventSearchInput");
  if (inp) inp.value = "";
  renderWpModalScheduleUI();
  renderWpEventBrowseList();
};

window.removeWpModalEvent = function(idx) {
  wpModalSelectedEvents.splice(idx, 1);
  renderWpModalScheduleUI();
  renderWpEventBrowseList();
};

window.removeWpModalFixedDate = function(idx) {
  wpModalSelectedFixedDates.splice(idx, 1);
  if (wpModalSelectedFixedDates.length === 0) {
    const repeatChk = document.getElementById("wpModalDateRepeatYearlyChk");
    if (repeatChk) repeatChk.checked = false;
  }
  renderWpModalScheduleUI();
};

async function renderWpEventBrowseList() {
  const box = document.getElementById("wpModalEventBrowseList");
  if (!box) return;
  const q = (document.getElementById("wpModalEventSearchInput")?.value || "").trim().toLowerCase();
  const events = await ensureWpCalendarEventsIndex(activeLang);
  if (!events || events.length === 0) {
    box.innerHTML = `<span class="text-[11px] text-slate-500 p-1">${uiStr("कॅलेंडर इव्हेंट्स उपलब्ध नाहीत — वर '+ कस्टम नाव' ने जोडू शकता.", "No calendar events loaded — use '+ Custom Name' above.", "कैलेंडर इवेंट उपलब्ध नहीं हैं।")}</span>`;
    return;
  }
  const matches = q
    ? events.filter(ev => ev.label.toLowerCase().includes(q))
    : events;

  if (matches.length === 0) {
    box.innerHTML = `<button type="button" data-ev="${escapeHtml((document.getElementById("wpModalEventSearchInput")?.value || "").trim())}" onclick="selectWpModalEventSuggestion(this.dataset.ev)" class="px-3 py-1.5 rounded-xl bg-amber-100 hover:bg-amber-200 text-amber-950 text-[11px] font-extrabold cursor-pointer">+ "${escapeHtml((document.getElementById("wpModalEventSearchInput")?.value || "").trim())}" ${uiStr("हे कस्टम नाव जोडा", "— Add custom", "कस्टम जोड़ें")}</button>`;
    return;
  }

  box.innerHTML = matches.map(ev => {
    const isSelected = wpModalSelectedEvents.some(t => t.toLowerCase() === ev.label.toLowerCase());
    const dateHint = ev.mmdd ? ` <span class="opacity-75 font-semibold">(${escapeHtml(formatWpMonthDayLabel(ev.mmdd, false))})</span>` : "";
    const cls = isSelected
      ? "bg-emerald-700 text-white border-emerald-800 shadow-xs"
      : "bg-amber-50/70 hover:bg-amber-100 text-slate-800 border-amber-200";
    return `<button type="button" data-ev="${escapeHtml(ev.label)}" onclick="toggleWpModalEventByLabel(this.dataset.ev)" class="px-2.5 py-1 rounded-full text-[11px] font-bold border transition cursor-pointer ${cls}">${isSelected ? "✓ " : ""}${escapeHtml(ev.label)}${dateHint}</button>`;
  }).join("");
}

function openWpQuickCatDialog() {
  const dlg = document.getElementById("wpQuickCatDialog");
  const inp = document.getElementById("wpQuickCatDialogInput");
  const msg = document.getElementById("wpQuickCatDialogMsg");
  if (msg) msg.className = "hidden";
  if (inp) inp.value = "";
  dlg?.classList.remove("hidden");
  setTimeout(() => inp?.focus(), 40);
}

function closeWpQuickCatDialog() {
  document.getElementById("wpQuickCatDialog")?.classList.add("hidden");
}

function saveWpQuickCatDialog() {
  const inp = document.getElementById("wpQuickCatDialogInput");
  const msg = document.getElementById("wpQuickCatDialogMsg");
  const name = (inp?.value || "").trim();
  const showErr = txt => {
    if (!msg) return;
    msg.textContent = txt;
    msg.className = "text-[11px] font-bold rounded-lg px-2.5 py-1.5 bg-red-100 text-red-700";
  };
  if (!name) {
    showErr(uiStr("कृपया Category चे नाव लिहा!", "Please enter category name!", "कृपया Category का नाम लिखें!"));
    inp?.focus();
    return;
  }
  const cats = activeWhatsappPhotosManifest.categories || (activeWhatsappPhotosManifest.categories = []);
  const dup = cats.find(c => (c.name || "").trim().toLowerCase() === name.toLowerCase());
  let selectedId = "";
  let feedbackText = "";
  if (dup) {
    selectedId = dup.id;
    feedbackText = uiStr(`ℹ️ "${dup.name}" आधीच आहे — ती निवडली आहे.`, `ℹ️ "${dup.name}" already exists — selected!`, `ℹ️ "${dup.name}" पहले से है — चुन ली गई!`);
  } else {
    const nextOrder = cats.reduce((mx, c) => Math.max(mx, Number(c.order) || 0), 0) + 1;
    const newCat = { id: `cat_${Date.now()}`, name, order: nextOrder, enabled: true };
    cats.push(newCat);
    selectedId = newCat.id;
    saveWhatsappPhotosDraft();
    feedbackText = uiStr(`✅ "${name}" नवीन Category जोडून निवडली आहे!`, `✅ Added & selected category "${name}"!`, `✅ "${name}" नई Category जोड़कर चुन ली गई!`);
  }
  populateWpModalCategorySelect(selectedId);
  renderWhatsappPhotosSection();
  closeWpQuickCatDialog();
  setWpModalFeedback("wpPhotoModalStatusMsg", feedbackText, "green");
}

function addWpFixedDateFromPicker() {
  const picker = document.getElementById("wpModalFixedDatePicker");
  const repeatChk = document.getElementById("wpModalDateRepeatYearlyChk");
  if (!picker || !picker.value) return;
  const fullDate = picker.value.trim();
  const isYearly = repeatChk ? !!repeatChk.checked : false;
  const valToSave = isYearly ? fullDate.slice(5, 10) : fullDate;
  if ((valToSave.length === 5 || valToSave.length === 10) && !wpModalSelectedFixedDates.includes(valToSave)) {
    wpModalSelectedFixedDates.push(valToSave);
    wpModalSelectedFixedDates.sort();
  }
  picker.value = "";
  renderWpModalScheduleUI();
}

function openWpPhotoModalForNew(preferCatId = null) {
  ensureWhatsappPhotoListenersBound();
  editingWpPhotoId = null;
  wpModalLoadedImage = null;
  wpModalProcessedBase64 = null;
  wpModalProcessedMeta = { width: WP_TARGET_SIZE, height: WP_TARGET_SIZE, size_kb: 0, ext: "webp" };
  wpModalSelectedEvents = [];
  wpModalSelectedWeekdays = [];
  wpModalSelectedFixedDates = [];
  wpModalCropState = { zoom: 1, panX: 0, panY: 0 };
  wpModalCropDirty = false;
  setWpModalFeedback("wpPhotoModalStatusMsg", "");

  document.getElementById("wpPhotoModalTitle").textContent = uiStr("🖼️ नवीन WhatsApp फोटो अपलोड करा", "🖼️ Upload New WhatsApp Photo", "🖼️ नया WhatsApp फ़ोटो अपलोड करें");
  document.getElementById("wpPhotoModalPathHint").textContent = `${uiStr("सेव्ह पाथ:", "Save Path:", "सेव पथ:")} ${getWhatsappDataPrefix(activeLang)}`;
  const targetCat = preferCatId || (wpActiveCategoryFilter !== "all" ? wpActiveCategoryFilter : null);
  populateWpModalCategorySelect(targetCat);
  document.getElementById("wpModalTitleInput").value = "";
  const searchEl = document.getElementById("wpModalEventSearchInput");
  if (searchEl) searchEl.value = "";
  const wdRepeatChk = document.getElementById("wpModalWeekdayRepeatChk");
  if (wdRepeatChk) wdRepeatChk.checked = false;
  const repeatChk = document.getElementById("wpModalDateRepeatYearlyChk");
  if (repeatChk) repeatChk.checked = false;
  renderWpModalScheduleUI();
  renderWpEventBrowseList();
  document.getElementById("wpModalEnabledChk").checked = true;
  document.getElementById("wpModalFitMode").value = "cover";
  const fileInp = document.getElementById("wpModalFileInput");
  if (fileInp) fileInp.value = "";
  const metaEl = document.getElementById("wpModalImageMeta");
  if (metaEl) {
    metaEl.textContent = uiStr(
      "टीप: कोणतीही इमेज निवडल्यास ती आपोआप 800×800 px हलक्या .webp फॉरमॅटमध्ये (~45–120 KB) रूपांतरित होईल.",
      "Tip: Any selected image will automatically be optimized to 800×800 px lightweight .webp (~45–120 KB).",
      "नोट: कोई भी इमेज चुनने पर वह अपने आप 800×800 px हल्के .webp (~45–120 KB) में बदल जाएगी।"
    );
    metaEl.className = "text-[11px] text-slate-600 font-semibold";
  }
  refreshWpModalPreviewsFromImage(false);
  document.getElementById("wpPhotoModal")?.classList.remove("hidden");
}

window.openWpPhotoModalForEdit = async function(photoId) {
  ensureWhatsappPhotoListenersBound();
  const item = (activeWhatsappPhotosManifest?.items || []).find(it => it.id === photoId);
  if (!item) return;
  editingWpPhotoId = item.id;
  wpModalLoadedImage = null;
  wpModalProcessedBase64 = null;
  wpModalCropState = { zoom: 1, panX: 0, panY: 0 };
  wpModalCropDirty = false;
  wpModalProcessedMeta = { width: item.width || WP_TARGET_SIZE, height: item.height || WP_TARGET_SIZE, size_kb: item.size_kb || 0, ext: "webp" };
  syncWpModalCropControlsUI();
  wpModalSelectedEvents = Array.isArray(item.event_tags)
    ? Array.from(new Set(item.event_tags.map(t => String(t || "").replace(/\s+/g, " ").trim()).filter(Boolean)))
    : [];
  wpModalSelectedWeekdays = Array.isArray(item.weekdays)
    ? Array.from(new Set(item.weekdays.map(Number).filter(w => w >= 1 && w <= 7))).sort((a, b) => a - b)
    : [];
  wpModalSelectedFixedDates = Array.isArray(item.fixed_dates)
    ? Array.from(new Set(item.fixed_dates.map(d => String(d || "").trim()).filter(Boolean))).sort()
    : [];
  setWpModalFeedback("wpPhotoModalStatusMsg", "");

  document.getElementById("wpPhotoModalTitle").textContent = uiStr("✏️ WhatsApp फोटो एडिट करा", "✏️ Edit WhatsApp Photo", "✏️ WhatsApp फ़ोटो संपादित करें");
  document.getElementById("wpPhotoModalPathHint").textContent = `${getWhatsappDataPrefix(activeLang)}${item.file_name}`;
  populateWpModalCategorySelect(item.category_id);
  document.getElementById("wpModalTitleInput").value = item.title || "";
  const searchEl = document.getElementById("wpModalEventSearchInput");
  if (searchEl) searchEl.value = "";
  const pickerEl = document.getElementById("wpModalFixedDatePicker");
  if (pickerEl) pickerEl.value = "";
  const wdRepeatChk = document.getElementById("wpModalWeekdayRepeatChk");
  if (wdRepeatChk) wdRepeatChk.checked = wpModalSelectedWeekdays.length > 0 && item.weekdays_repeat !== false;
  const repeatChk = document.getElementById("wpModalDateRepeatYearlyChk");
  if (repeatChk) {
    repeatChk.checked = wpModalSelectedFixedDates.length > 0 &&
      wpModalSelectedFixedDates.some(d => d.length === 5);
  }
  const savedFitMode = item.fit_mode === "contain" ? "contain" : "cover";
  const fitSel = document.getElementById("wpModalFitMode");
  if (fitSel) fitSel.value = savedFitMode;
  renderWpModalScheduleUI();
  renderWpEventBrowseList();
  document.getElementById("wpModalEnabledChk").checked = item.enabled !== false;
  const fileInp = document.getElementById("wpModalFileInput");
  if (fileInp) fileInp.value = "";
  const metaEl = document.getElementById("wpModalImageMeta");
  const savedZoomTxt = item.crop_zoom ? ` • Zoom ${Number(item.crop_zoom).toFixed(2)}×` : "";
  const fitLabel = savedFitMode === "contain" ? "Fit" : "Fill";
  if (metaEl) {
    metaEl.textContent = uiStr(
      `सध्याचा फोटो: ${item.width || WP_TARGET_SIZE}×${item.height || WP_TARGET_SIZE} • ${item.size_kb || "-"} KB • ${fitLabel}${savedZoomTxt} (खाली ड्रॅग/झूम करून बदला किंवा नवीन फाईल निवडा)`,
      `Current photo: ${item.width || WP_TARGET_SIZE}×${item.height || WP_TARGET_SIZE} • ${item.size_kb || "-"} KB • ${fitLabel}${savedZoomTxt} (drag/zoom below or choose a new file)`,
      `वर्तमान फ़ोटो: ${item.width || WP_TARGET_SIZE}×${item.height || WP_TARGET_SIZE} • ${item.size_kb || "-"} KB • ${fitLabel}${savedZoomTxt}`
    );
    metaEl.className = "text-[11px] text-slate-600 font-semibold";
  }

  document.getElementById("wpPhotoModal")?.classList.remove("hidden");

  // याच सेशनमध्ये सेव्ह केला असेल तर मूळ फोटो + अचूक zoom/pan जसेच्या तसे परत आणा
  const cached = wpModalOriginalSourceCache[item.id];
  if (cached && cached.img) {
    wpModalLoadedImage = cached.img;
    wpModalCropState = {
      zoom: Number(cached.cropState?.zoom) || 1,
      panX: Number(cached.cropState?.panX) || 0,
      panY: Number(cached.cropState?.panY) || 0
    };
    if (fitSel) fitSel.value = cached.fitMode === "contain" ? "contain" : "cover";
    wpModalCropDirty = false;
    syncWpModalCropControlsUI();
    refreshWpModalPreviewsFastOnly();
    return;
  }

  const url = getWhatsappPhotoPreviewUrl(item);
  const loaded = await loadSpImageByUrl(url);
  if (editingWpPhotoId !== item.id) return;
  if (loaded) {
    wpModalLoadedImage = loaded;
    wpModalCropState = { zoom: 1, panX: 0, panY: 0 };
    wpModalCropDirty = false;
    syncWpModalCropControlsUI();
    refreshWpModalPreviewsFastOnly();
  }
};

window.deleteWpPhotoItem = function(photoId) {
  const items = activeWhatsappPhotosManifest?.items || [];
  const item = items.find(it => it.id === photoId);
  if (!item) return;
  if (!confirm(uiStr(
    `"${item.title || item.file_name}" हा फोटो डिलीट करायचा का?`,
    `Delete "${item.title || item.file_name}"?`,
    `क्या आप "${item.title || item.file_name}" फ़ोटो हटाना चाहते हैं?`
  ))) return;

  if (item.file_name) {
    delete pendingWhatsappPhotoUploads[item.file_name];
    pendingWhatsappPhotoDeletes.add(item.file_name);
  }
  delete wpModalOriginalSourceCache[photoId];
  activeWhatsappPhotosManifest.items = items.filter(it => it.id !== photoId);
  saveWhatsappPhotosDraft();
  renderWhatsappPhotosSection();
  renderWpUpcomingChecklist();
};

function saveWpPhotoFromModal(keepOpenForNext = false) {
  // जर युझरने '+ तारीख जोडा' न दाबताच तारीख निवडून थेट Save दाबले असेल तर ती तारीख आपोआप समाविष्ट करा
  const pendingPicker = document.getElementById("wpModalFixedDatePicker");
  if (pendingPicker && pendingPicker.value) {
    addWpFixedDateFromPicker();
  }
  if (wpModalLoadedImage && wpModalCropDirty) {
    refreshWpModalPreviewsFromImage(true);
  }
  const catId = document.getElementById("wpModalCategorySelect")?.value || "";
  const title = (document.getElementById("wpModalTitleInput")?.value || "").trim();
  const fitMode = document.getElementById("wpModalFitMode")?.value === "contain" ? "contain" : "cover";
  const eventTags = Array.from(new Set(wpModalSelectedEvents.map(t => String(t || "").replace(/\s+/g, " ").trim()).filter(Boolean)));
  const weekdays = Array.from(new Set(wpModalSelectedWeekdays.filter(w => w >= 1 && w <= 7))).sort((a, b) => a - b);
  const weekdaysRepeat = document.getElementById("wpModalWeekdayRepeatChk") ? !!document.getElementById("wpModalWeekdayRepeatChk").checked : true;
  const fixedDates = Array.from(new Set(wpModalSelectedFixedDates.map(d => String(d || "").trim()).filter(Boolean))).sort();
  const enabled = !!document.getElementById("wpModalEnabledChk")?.checked;

  if (!catId) {
    const m = uiStr("कृपया आधी Category निवडा (किंवा '+ Add Category' दाबून तयार करा)!", "Please select or create a category first!", "कृपया पहले Category चुनें या बनाएं!");
    setWpModalFeedback("wpPhotoModalStatusMsg", m, "red");
    showAlert(m, "red");
    return;
  }
  if (!title) {
    const m = uiStr("कृपया फोटोचे शीर्षक / नाव लिहा!", "Please enter a title for the photo!", "कृपया फ़ोटो का शीर्षक लिखें!");
    setWpModalFeedback("wpPhotoModalStatusMsg", m, "red");
    showAlert(m, "red");
    return;
  }

  const items = activeWhatsappPhotosManifest.items || (activeWhatsappPhotosManifest.items = []);
  const existing = editingWpPhotoId ? items.find(it => it.id === editingWpPhotoId) : null;

  if (!existing && !wpModalProcessedBase64) {
    const m = uiStr("कृपया अपलोड करण्यासाठी इमेज फाईल निवडा!", "Please choose an image file to upload!", "कृपया अपलोड करने के लिए एक इमेज फ़ाइल चुनें!");
    setWpModalFeedback("wpPhotoModalStatusMsg", m, "red");
    showAlert(m, "red");
    return;
  }
  if (wpModalProcessedBase64 && wpModalProcessedMeta.size_kb > WP_MAX_FILE_KB) {
    const m = uiStr(`इमेज साईझ ${WP_MAX_FILE_KB} KB पेक्षा कमी हवी!`, `Image size must be under ${WP_MAX_FILE_KB} KB!`, `इमेज का आकार ${WP_MAX_FILE_KB} KB से कम होना चाहिए!`);
    setWpModalFeedback("wpPhotoModalStatusMsg", m, "red");
    showAlert(m, "red");
    return;
  }

  const nowIso = getWpLocalIsoDate();
  const stamp = Date.now();
  let fileName = existing ? existing.file_name : `wp_${stamp}.${wpModalProcessedMeta.ext || "webp"}`;

  if (wpModalProcessedBase64) {
    if (existing && existing.file_name) {
      delete pendingWhatsappPhotoUploads[existing.file_name];
      pendingWhatsappPhotoDeletes.add(existing.file_name);
    }
    fileName = `wp_${stamp}.${wpModalProcessedMeta.ext || "webp"}`;
    pendingWhatsappPhotoDeletes.delete(fileName);
    pendingWhatsappPhotoUploads[fileName] = wpModalProcessedBase64;
  }

  let savedId = "";
  if (existing) {
    savedId = existing.id;
    existing.category_id = catId;
    existing.title = title;
    existing.file_name = fileName;
    existing.enabled = enabled;
    existing.updated_at = nowIso;
    if (eventTags.length > 0) existing.event_tags = eventTags; else delete existing.event_tags;
    if (weekdays.length > 0) {
      existing.weekdays = weekdays;
      existing.weekdays_repeat = weekdaysRepeat;
      if (!weekdaysRepeat) existing.weekdays_anchor_date = nowIso; else delete existing.weekdays_anchor_date;
    } else {
      delete existing.weekdays;
      delete existing.weekdays_repeat;
      delete existing.weekdays_anchor_date;
    }
    if (fixedDates.length > 0) existing.fixed_dates = fixedDates; else delete existing.fixed_dates;
    if (wpModalProcessedBase64) {
      existing.width = wpModalProcessedMeta.width;
      existing.height = wpModalProcessedMeta.height;
      existing.size_kb = wpModalProcessedMeta.size_kb;
      existing.fit_mode = fitMode;
      existing.crop_zoom = Number((Number(wpModalCropState.zoom) || 1).toFixed(2));
      existing.crop_pan_x = Math.round(Number(wpModalCropState.panX) || 0);
      existing.crop_pan_y = Math.round(Number(wpModalCropState.panY) || 0);
    }
  } else {
    savedId = `wp_${stamp}`;
    const newItem = {
      id: savedId,
      category_id: catId,
      title,
      file_name: fileName,
      width: wpModalProcessedMeta.width,
      height: wpModalProcessedMeta.height,
      size_kb: wpModalProcessedMeta.size_kb,
      enabled,
      updated_at: nowIso,
      fit_mode: fitMode,
      crop_zoom: Number((Number(wpModalCropState.zoom) || 1).toFixed(2)),
      crop_pan_x: Math.round(Number(wpModalCropState.panX) || 0),
      crop_pan_y: Math.round(Number(wpModalCropState.panY) || 0)
    };
    if (eventTags.length > 0) newItem.event_tags = eventTags;
    if (weekdays.length > 0) {
      newItem.weekdays = weekdays;
      newItem.weekdays_repeat = weekdaysRepeat;
      if (!weekdaysRepeat) newItem.weekdays_anchor_date = nowIso;
    }
    if (fixedDates.length > 0) newItem.fixed_dates = fixedDates;
    items.push(newItem);
  }

  // याच सेशनमध्ये पुन्हा Edit दाबल्यास मूळ फोटो व अचूक zoom/move जतन ठेवा
  if (wpModalLoadedImage && wpModalProcessedBase64 && savedId) {
    wpModalOriginalSourceCache[savedId] = {
      img: wpModalLoadedImage,
      fitMode,
      cropState: { ...wpModalCropState }
    };
  }

  wpActiveCategoryFilter = catId;
  saveWhatsappPhotosDraft();
  renderWhatsappPhotosSection();
  renderWpUpcomingChecklist();

  if (keepOpenForNext) {
    editingWpPhotoId = null;
    wpModalLoadedImage = null;
    wpModalProcessedBase64 = null;
    wpModalCropState = { zoom: 1, panX: 0, panY: 0 };
    wpModalCropDirty = false;
    document.getElementById("wpModalTitleInput").value = "";
    const fileInp = document.getElementById("wpModalFileInput");
    if (fileInp) fileInp.value = "";
    refreshWpModalPreviewsFromImage(false);
    setWpModalFeedback("wpPhotoModalStatusMsg", uiStr(
      `✅ "${title}" फोटो जतन झाला! आता पुढचा फोटो निवडा (निवडलेले सण/वार तसेचे ठेवले आहेत).`,
      `✅ "${title}" saved! Now choose the next photo (same event/weekday kept for speed).`,
      `✅ "${title}" सेव हुआ! अब अगला फ़ोटो चुनें।`
    ), "green");
  } else {
    document.getElementById("wpPhotoModal")?.classList.add("hidden");
    showAlert(uiStr(
      `✅ WhatsApp फोटो जतन झाला! सर्व फोटो झाल्यावर वरून '🚀 लाईव्ह पब्लिश करा' दाबा.`,
      `✅ WhatsApp photo saved! When all photos are done, click 'Publish Live' above.`,
      `✅ WhatsApp फ़ोटो सेव हुआ! सभी फ़ोटो होने के बाद ऊपर 'लाइव पब्लिश करें' दबाएं।`
    ), "green");
  }
}

function ensureWhatsappPhotoListenersBound() {
  if (wpSectionListenersBound) return;
  wpSectionListenersBound = true;
  document.getElementById("btnWpQuickCatAdd")?.addEventListener("click", addWpQuickCategory);
  document.getElementById("wpQuickCatNameInput")?.addEventListener("keydown", e => {
    if (e.key === "Enter") {
      if (marathiTypingEnabled && marathiTypingState?.word && marathiTypingState?.suggestions?.length > 0 && document.activeElement === e.target) return;
      e.preventDefault();
      addWpQuickCategory();
    }
  });
  document.getElementById("wpCatNameInput")?.addEventListener("keydown", e => {
    if (e.key === "Enter") {
      if (marathiTypingEnabled && marathiTypingState?.word && marathiTypingState?.suggestions?.length > 0 && document.activeElement === e.target) return;
      e.preventDefault();
      saveWpCategoryFromForm();
    }
  });

  document.getElementById("btnWpManageCategories")?.addEventListener("click", openWpCategoryModal);
  document.getElementById("btnCloseWpCatModal")?.addEventListener("click", () => document.getElementById("wpCategoryModal")?.classList.add("hidden"));
  document.getElementById("btnDoneWpCatModal")?.addEventListener("click", () => document.getElementById("wpCategoryModal")?.classList.add("hidden"));
  document.getElementById("btnWpCatCancelEdit")?.addEventListener("click", resetWpCategoryForm);
  document.getElementById("btnWpCatSave")?.addEventListener("click", saveWpCategoryFromForm);

  document.getElementById("btnWpOpenUploadModal")?.addEventListener("click", () => openWpPhotoModalForNew());
  document.getElementById("btnWpQuickAddCatFromUpload")?.addEventListener("click", openWpQuickCatDialog);
  const quickCatDlg = document.getElementById("wpQuickCatDialog");
  document.getElementById("btnCloseWpQuickCatDialog")?.addEventListener("click", closeWpQuickCatDialog);
  document.getElementById("btnCancelWpQuickCatDialog")?.addEventListener("click", closeWpQuickCatDialog);
  document.getElementById("btnSaveWpQuickCatDialog")?.addEventListener("click", saveWpQuickCatDialog);
  quickCatDlg?.addEventListener("click", e => {
    if (e.target === quickCatDlg) closeWpQuickCatDialog();
  });
  document.getElementById("wpQuickCatDialogInput")?.addEventListener("keydown", e => {
    if (e.key === "Enter") {
      if (marathiTypingEnabled && marathiTypingState?.word && marathiTypingState?.suggestions?.length > 0 && document.activeElement === e.target) return;
      e.preventDefault();
      saveWpQuickCatDialog();
    } else if (e.key === "Escape") {
      closeWpQuickCatDialog();
    }
  });
  const wpModal = document.getElementById("wpPhotoModal");
  document.getElementById("btnCloseWpPhotoModal")?.addEventListener("click", () => wpModal?.classList.add("hidden"));
  document.getElementById("btnCancelWpPhotoModal")?.addEventListener("click", () => wpModal?.classList.add("hidden"));
  wpModal?.addEventListener("click", e => {
    if (e.target === wpModal) wpModal.classList.add("hidden");
  });
  document.getElementById("btnSaveWpPhotoModal")?.addEventListener("click", () => saveWpPhotoFromModal(false));
  document.getElementById("btnSaveWpPhotoAndNext")?.addEventListener("click", () => saveWpPhotoFromModal(true));

  document.getElementById("btnWpToggleAllWeekdays")?.addEventListener("click", toggleAllWpModalWeekdays);
  document.getElementById("wpModalWeekdayRepeatChk")?.addEventListener("change", renderWpModalScheduleUI);
  document.getElementById("btnWpAddFixedDate")?.addEventListener("click", addWpFixedDateFromPicker);
  document.getElementById("btnWpAddCustomEvent")?.addEventListener("click", () => {
    const val = (document.getElementById("wpModalEventSearchInput")?.value || "").trim();
    if (val) selectWpModalEventSuggestion(val);
  });
  document.getElementById("wpModalEventSearchInput")?.addEventListener("input", renderWpEventBrowseList);
  document.getElementById("wpModalEventSearchInput")?.addEventListener("keydown", e => {
    if (e.key === "Enter") {
      if (marathiTypingEnabled && marathiTypingState?.word && marathiTypingState?.suggestions?.length > 0 && document.activeElement === e.target) return;
      const val = e.target.value.trim();
      if (val) {
        e.preventDefault();
        selectWpModalEventSuggestion(val);
      }
    }
  });

  document.getElementById("wpSearchInput")?.addEventListener("input", renderWhatsappPhotosSection);
  document.getElementById("wpStatusFilter")?.addEventListener("change", renderWhatsappPhotosSection);
  document.getElementById("wpModalFitMode")?.addEventListener("change", () => {
    wpModalCropState = { zoom: 1, panX: 0, panY: 0 };
    if (wpModalLoadedImage) wpModalCropDirty = true;
    refreshWpModalPreviewsFromImage(true);
  });
  document.getElementById("wpModalZoomRange")?.addEventListener("input", e => {
    if (!wpModalLoadedImage) return;
    wpModalCropState.zoom = parseFloat(e.target.value) || 1;
    wpModalCropDirty = true;
    const lbl = document.getElementById("wpModalZoomLabel");
    if (lbl) lbl.textContent = `${wpModalCropState.zoom.toFixed(2)}×`;
    refreshWpModalPreviewsFastOnly();
  });
  document.getElementById("wpModalZoomRange")?.addEventListener("change", () => {
    if (wpModalLoadedImage) refreshWpModalPreviewsFromImage(true);
  });
  document.getElementById("btnWpModalResetCrop")?.addEventListener("click", () => {
    if (!wpModalLoadedImage) return;
    wpModalCropState = { zoom: 1, panX: 0, panY: 0 };
    wpModalCropDirty = true;
    syncWpModalCropControlsUI();
    refreshWpModalPreviewsFromImage(true);
  });
  bindWpTemplateCropInteractions();
  document.getElementById("wpModalFileInput")?.addEventListener("change", e => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = ev => {
      const img = new Image();
      img.onload = () => {
        wpModalLoadedImage = img;
        wpModalCropState = { zoom: 1, panX: 0, panY: 0 };
        wpModalCropDirty = true;
        refreshWpModalPreviewsFromImage(true);
      };
      img.src = ev.target.result;
    };
    reader.readAsDataURL(file);
  });
}

function initWhatsappPhotosSectionUI() {
  ensureWhatsappPhotoListenersBound();
  renderWhatsappPhotosSection();
  renderWpUpcomingChecklist();
}

// ===================================================================
// 📷 PANCHANG PHOTO IMPORT (Marathi Photo → Marathi / English / Hindi) — v173
// ===================================================================
const PT_GEMINI_KEY_LS = "ved_gemini_api_key";
let ptImportPreviewLang = "mr";
let ptImportDraftByLang = { mr: null, en: null, hi: null };
let ptImportListenersBound = false;

const PT_MONTH_EN = ["January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"];
const PT_MONTH_HI = ["जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून", "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"];
const PT_MONTH_MR = ["जानेवारी", "फेब्रुवारी", "मार्च", "एप्रिल", "मे", "जून", "जुलै", "ऑगस्ट", "सप्टेंबर", "ऑक्टोबर", "नोव्हेंबर", "डिसेंबर"];

const PT_WEEKDAY_TO_EN = {
  "रवि": "Sun", "रविवार": "Sun",
  "सोम": "Mon", "सोमवार": "Mon",
  "मंगळ": "Tue", "मंगल": "Tue", "मंगळवार": "Tue",
  "बुध": "Wed", "बुधवार": "Wed",
  "गुरु": "Thu", "गुरू": "Thu", "गुरुवार": "Thu",
  "शुक्र": "Fri", "शुक्रवार": "Fri",
  "शनि": "Sat", "शनिवार": "Sat"
};

const PT_WEEKDAY_TO_HI = {
  "रवि": "रवि", "रविवार": "रवि",
  "सोम": "सोम", "सोमवार": "सोम",
  "मंगळ": "मंगल", "मंगळवार": "मंगल",
  "बुध": "बुध", "बुधवार": "बुध",
  "गुरु": "गुरु", "गुरू": "गुरु", "गुरुवार": "गुरु",
  "शुक्र": "शुक्र", "शुक्रवार": "शुक्र",
  "शनि": "शनि", "शनिवार": "शनि"
};

const PT_TERMS_MR_TO_EN = {
  // नक्षत्रे (२७)
  "अश्विनी": "Ashwini", "भरणी": "Bharani", "कृत्तिका": "Krittika", "रोहिणी": "Rohini",
  "मृग": "Mrigashira", "मृगशिरा": "Mrigashira", "मृगशीर्ष": "Mrigashira",
  "आर्द्रा": "Ardra", "पुनर्वसू": "Punarvasu", "पुनर्वसु": "Punarvasu",
  "पुष्य": "Pushya", "आश्लेषा": "Ashlesha", "मघा": "Magha",
  "पूर्वा": "Purva Phalguni", "पूर्वा फाल्गुनी": "Purva Phalguni", "उत्तरा": "Uttara Phalguni", "उत्तरा फाल्गुनी": "Uttara Phalguni",
  "हस्त": "Hasta", "चित्रा": "Chitra", "स्वाती": "Swati", "विशाखा": "Vishakha",
  "अनुराधा": "Anuradha", "ज्येष्ठा": "Jyeshtha", "मूळ": "Mula", "मूल": "Mula",
  "पूर्वाषाढा": "Purva Ashadha", "उत्तराषाढा": "Uttara Ashadha", "श्रवण": "Shravana",
  "धनिष्ठा": "Dhanishta", "शततारका": "Shatabhisha", "शतभिषा": "Shatabhisha",
  "पूर्वाभाद्रपदा": "Purva Bhadrapada", "उत्तराभाद्रपदा": "Uttara Bhadrapada", "रेवती": "Revati",
  // योग (२७)
  "विष्कंभ": "Vishkambha", "प्रीती": "Priti", "प्रीति": "Priti", "आयुष्मान": "Ayushman",
  "सौभाग्य": "Saubhagya", "शोभन": "Shobhana", "अतिगंड": "Atiganda", "सुकर्मा": "Sukarma",
  "धृती": "Dhriti", "धृति": "Dhriti", "शूल": "Shula", "गंड": "Ganda",
  "वृद्धी": "Vriddhi", "वृद्धि": "Vriddhi", "ध्रुव": "Dhruva", "व्याघात": "Vyaghata",
  "हर्षण": "Harshana", "वज्र": "Vajra", "सिद्धी": "Siddhi", "सिद्धि": "Siddhi",
  "व्यतिपात": "Vyatipata", "वरीयान": "Variyan", "परिघ": "Parigha", "शिव": "Shiva",
  "सिद्ध": "Siddha", "साध्य": "Sadhya", "शुभ": "Shubha", "शुक्ल": "Shukla",
  "ब्रह्म": "Brahma", "ऐंद्र": "Indra", "इंद्र": "Indra", "वैधृती": "Vaidhriti", "वैधृति": "Vaidhriti",
  // करण (११)
  "बव": "Bava", "बालव": "Balava", "कौलव": "Kaulava", "तैतिल": "Taitila",
  "गर": "Garaja", "गरज": "Garaja", "वणिज": "Vanija", "विष्टी": "Vishti", "विष्टि": "Vishti",
  "शकुनी": "Shakuni", "शकुनि": "Shakuni", "चतुष्पाद": "Chatushpada", "नाग": "Naga", "किंस्तुघ्न": "Kimstughna",
  // राशी (१२)
  "मेष": "Aries", "वृषभ": "Taurus", "मिथुन": "Gemini", "कर्क": "Cancer",
  "सिंह": "Leo", "कन्या": "Virgo", "तूळ": "Libra", "तुला": "Libra",
  "वृश्चिक": "Scorpio", "धनू": "Sagittarius", "धनु": "Sagittarius",
  "मकर": "Capricorn", "कुंभ": "Aquarius", "मीन": "Pisces",
  // महिने (हिंदू व इंग्रजी)
  "चैत्र": "Chaitra", "वैशाख": "Vaishakha", "ज्येष्ठ": "Jyeshtha", "आषाढ": "Ashadha",
  "श्रावण": "Shravana", "भाद्रपद": "Bhadrapada", "आश्विन": "Ashwin", "कार्तिक": "Kartika",
  "मार्गशीर्ष": "Margashirsha", "पौष": "Pausha", "माघ": "Magha", "फाल्गुन": "Phalguna",
  // ग्रह
  "रवि": "Sun", "सूर्य": "Sun", "चंद्र": "Moon", "मंगळ": "Mars", "मंगल": "Mars",
  "बुध": "Mercury", "गुरु": "Jupiter", "गुरू": "Jupiter", "शुक्र": "Venus",
  "शनि": "Saturn", "राहु": "Rahu", "केतु": "Ketu",
  // तिथी / सामान्य
  "पौर्णिमा": "Purnima", "पूर्णिमा": "Purnima", "अमावास्या": "Amavasya", "अमावस्या": "Amavasya",
  "प्रातः": "Morning", "सकाळी": "Morning", "दुपारी": "Afternoon", "सायं": "Evening", "रात्री": "Night",
  "शु.": "Shukla ", "कृ.": "Krishna ", "व.": "Krishna "
};

const PT_TERMS_MR_TO_HI = {
  "मंगळ": "मंगल", "मूळ": "मूल", "तूळ": "तुला", "धनू": "धनु",
  "पौर्णिमा": "पूर्णिमा", "अमावास्या": "अमावस्या", "प्रीती": "प्रीति",
  "धृती": "धृति", "वृद्धी": "वृद्धि", "सिद्धी": "सिद्धि", "वैधृती": "वैधृति",
  "पुनर्वसू": "पुनर्वसु", "विष्टी": "विष्टि", "शकुनी": "शकुनि",
  "व.": "कृ.", "मास": "मास", "शके": "शक", "विक्रम संवत्": "विक्रम संवत",
  "जानेवारी": "जनवरी", "फेब्रुवारी": "फ़रवरी", "एप्रिल": "अप्रैल", "मे": "मई",
  "जुलै": "जुलाई", "ऑगस्ट": "अगस्त", "सप्टेंबर": "सितंबर", "ऑक्टोबर": "अक्टूबर",
  "नोव्हेंबर": "नवंबर", "डिसेंबर": "दिसंबर"
};

function ptDevanagariToAsciiDigits(str) {
  return String(str || "").replace(/[०-९]/g, d => String("०१२३४५६७८९".indexOf(d)));
}

function ptTranslateTextByMap(text, dict, toAsciiDigits = false) {
  let out = String(text || "").trim();
  if (!out) return "";
  const keys = Object.keys(dict).sort((a, b) => b.length - a.length);
  keys.forEach(k => {
    if (out.includes(k)) {
      out = out.split(k).join(dict[k]);
    }
  });
  out = out.replace(/\s{2,}/g, " ").trim();
  return toAsciiDigits ? ptDevanagariToAsciiDigits(out) : out;
}

function convertPtMonthMrToTarget(mrMonth, year, monthNum, targetLang) {
  if (targetLang === "mr") {
    return JSON.parse(JSON.stringify(mrMonth));
  }
  const isEn = targetLang === "en";
  const dict = isEn ? PT_TERMS_MR_TO_EN : PT_TERMS_MR_TO_HI;
  const wdDict = isEn ? PT_WEEKDAY_TO_EN : PT_WEEKDAY_TO_HI;
  const mName = isEn ? `${PT_MONTH_EN[monthNum - 1]} ${year}` : `${PT_MONTH_HI[monthNum - 1]} ${toMarathiDigits(year)}`;
  const tr = (s) => ptTranslateTextByMap(s, dict, isEn);

  return {
    month: monthNum,
    monthName: mName,
    shakaInfo: tr(mrMonth.shakaInfo || ""),
    notes: (mrMonth.notes || []).map(tr),
    grahasthiti: (mrMonth.grahasthiti || []).map(tr),
    grahaBadal: (mrMonth.grahaBadal || []).map(tr),
    days: (mrMonth.days || []).map(d => {
      const dayNum = Number(d.day) || 1;
      const wdRaw = String(d.dayOfWeek || "").trim();
      const wdOut = wdDict[wdRaw] || tr(wdRaw);
      return {
        date: d.date || `${year}-${String(monthNum).padStart(2, "0")}-${String(dayNum).padStart(2, "0")}`,
        day: dayNum,
        dayMarathi: isEn ? String(dayNum).padStart(2, "0") : toMarathiDigits(String(dayNum).padStart(2, "0")),
        dayOfWeek: wdOut,
        tithi: tr(d.tithi || ""),
        tithiTime: isEn ? ptDevanagariToAsciiDigits(d.tithiTime || "") : (d.tithiTime || ""),
        nakshatra: tr(d.nakshatra || ""),
        nakshatraTime: isEn ? ptDevanagariToAsciiDigits(d.nakshatraTime || "") : (d.nakshatraTime || ""),
        yoga: tr(d.yoga || ""),
        yogaTime: isEn ? ptDevanagariToAsciiDigits(d.yogaTime || "") : (d.yogaTime || ""),
        karana: tr(d.karana || ""),
        karanaTime: isEn ? ptDevanagariToAsciiDigits(d.karanaTime || "") : (d.karanaTime || ""),
        rashi: tr(d.rashi || ""),
        sunrise: isEn ? ptDevanagariToAsciiDigits(d.sunrise || "") : (d.sunrise || ""),
        sunset: isEn ? ptDevanagariToAsciiDigits(d.sunset || "") : (d.sunset || ""),
        saurDate: tr(d.saurDate || ""),
        moonrise: isEn ? ptDevanagariToAsciiDigits(d.moonrise || "") : (d.moonrise || ""),
        moonset: isEn ? ptDevanagariToAsciiDigits(d.moonset || "") : (d.moonset || ""),
        festivals: Array.isArray(d.festivals) ? d.festivals.map(tr) : [],
        isShubh: !!d.isShubh,
        isEkadashi: !!d.isEkadashi,
        isSankashti: !!d.isSankashti,
        isPurnima: !!d.isPurnima,
        isAmavasya: !!d.isAmavasya
      };
    })
  };
}

function buildPtAiPrompt(year, monthNum) {
  const mName = PT_MONTH_MR[monthNum - 1] || String(monthNum);
  const daysInMonth = new Date(year, monthNum, 0).getDate();
  return `Extract this Marathi printed Panchang table photo for ${mName} ${year} (${daysInMonth} days) into STRICT valid JSON only (no markdown fences, no explanation).
Use this exact schema:
{
  "month": ${monthNum},
  "monthName": "${mName} ${year}",
  "shakaInfo": "श्री शालिवाहन शके ... | ... | विक्रम संवत् ...",
  "notes": ["..."],
  "grahasthiti": ["..."],
  "grahaBadal": ["..."],
  "days": [
    {
      "date": "${year}-${String(monthNum).padStart(2, "0")}-01",
      "day": 1,
      "dayOfWeek": "गुरु",
      "tithi": "शु.१३",
      "tithiTime": "",
      "nakshatra": "अश्विनी",
      "nakshatraTime": "",
      "yoga": "विष्कंभ",
      "yogaTime": "",
      "karana": "बव",
      "karanaTime": "",
      "rashi": "मेष",
      "sunrise": "०६:४५",
      "sunset": "१८:३०",
      "saurDate": "पौष ११",
      "moonrise": "",
      "moonset": "",
      "festivals": [],
      "isShubh": false,
      "isEkadashi": false,
      "isSankashti": false,
      "isPurnima": false,
      "isAmavasya": false
    }
  ]
}
Include ALL ${daysInMonth} days (1 to ${daysInMonth}). Keep Marathi Devanagari spellings clean.`;
}

function setPtImportStatus(msg, tone = "blue") {
  const el = document.getElementById("ptImportStatusMsg");
  if (!el) return;
  if (!msg) {
    el.className = "hidden";
    el.textContent = "";
    return;
  }
  const palette = {
    green: "bg-emerald-50 text-emerald-900 border border-emerald-200",
    red: "bg-red-50 text-red-900 border border-red-200",
    amber: "bg-amber-50 text-amber-950 border border-amber-200",
    blue: "bg-indigo-50 text-indigo-950 border border-indigo-200"
  };
  el.className = `text-xs font-bold rounded-xl px-3.5 py-2 ${palette[tone] || palette.blue}`;
  el.textContent = msg;
}

function applyParsedMrMonthToThreeLangs(rawObj, year, monthNum) {
  const daysInMonth = new Date(year, monthNum, 0).getDate();
  const srcDays = Array.isArray(rawObj.days) ? rawObj.days : [];
  const normDays = [];
  for (let dNum = 1; dNum <= daysInMonth; dNum++) {
    const match = srcDays.find(x => Number(x.day) === dNum || (String(x.date || "").endsWith(`-${String(dNum).padStart(2, "0")}`)));
    const dateStr = `${year}-${String(monthNum).padStart(2, "0")}-${String(dNum).padStart(2, "0")}`;
    normDays.push({
      date: dateStr,
      day: dNum,
      dayMarathi: toMarathiDigits(String(dNum).padStart(2, "0")),
      dayOfWeek: match?.dayOfWeek || "",
      tithi: match?.tithi || "",
      tithiTime: match?.tithiTime || "",
      nakshatra: match?.nakshatra || "",
      nakshatraTime: match?.nakshatraTime || "",
      yoga: match?.yoga || "",
      yogaTime: match?.yogaTime || "",
      karana: match?.karana || "",
      karanaTime: match?.karanaTime || "",
      rashi: match?.rashi || "",
      sunrise: match?.sunrise || "",
      sunset: match?.sunset || "",
      saurDate: match?.saurDate || "",
      moonrise: match?.moonrise || "",
      moonset: match?.moonset || "",
      festivals: Array.isArray(match?.festivals) ? match.festivals : [],
      isShubh: !!match?.isShubh,
      isEkadashi: !!match?.isEkadashi,
      isSankashti: !!match?.isSankashti,
      isPurnima: !!match?.isPurnima,
      isAmavasya: !!match?.isAmavasya
    });
  }

  const mrMonth = {
    month: monthNum,
    monthName: rawObj.monthName || `${PT_MONTH_MR[monthNum - 1]} ${toMarathiDigits(year)}`,
    shakaInfo: rawObj.shakaInfo || "",
    notes: Array.isArray(rawObj.notes) ? rawObj.notes : [],
    grahasthiti: Array.isArray(rawObj.grahasthiti) ? rawObj.grahasthiti : [],
    grahaBadal: Array.isArray(rawObj.grahaBadal) ? rawObj.grahaBadal : [],
    days: normDays
  };

  ptImportDraftByLang = {
    mr: mrMonth,
    en: convertPtMonthMrToTarget(mrMonth, year, monthNum, "en"),
    hi: convertPtMonthMrToTarget(mrMonth, year, monthNum, "hi")
  };
  ptImportPreviewLang = "mr";
  document.getElementById("ptImportPreviewWrap")?.classList.remove("hidden");
  const saveBtn = document.getElementById("btnSavePtImportAllLangs");
  if (saveBtn) saveBtn.disabled = false;
  renderPtImportPreviewTable();
}

window.switchPtImportPreviewLang = function(lang) {
  syncPtPreviewMetaEditsIntoDraft();
  ptImportPreviewLang = lang;
  ["mr", "en", "hi"].forEach(l => {
    const btn = document.getElementById(`btnPtPrevLang${l === "mr" ? "Mr" : l === "en" ? "En" : "Hi"}`);
    if (!btn) return;
    if (l === lang) {
      btn.className = "px-3.5 py-1.5 rounded-xl text-xs font-extrabold bg-[#800000] text-white cursor-pointer";
    } else {
      btn.className = "px-3.5 py-1.5 rounded-xl text-xs font-bold bg-slate-100 text-slate-700 border border-slate-200 cursor-pointer";
    }
  });
  renderPtImportPreviewTable();
};

function syncPtPreviewMetaEditsIntoDraft() {
  const doc = ptImportDraftByLang[ptImportPreviewLang];
  if (!doc) return;
  const shakaEl = document.getElementById("ptPrevShakaInput");
  const notesEl = document.getElementById("ptPrevNotesInput");
  if (shakaEl) doc.shakaInfo = shakaEl.value.trim();
  if (notesEl) doc.notes = notesEl.value.split("\n").map(s => s.trim()).filter(Boolean);
}

window.updatePtImportCell = function(dayIdx, field, val) {
  const doc = ptImportDraftByLang[ptImportPreviewLang];
  if (!doc || !doc.days[dayIdx]) return;
  if (field === "festivals") {
    doc.days[dayIdx].festivals = String(val || "").split(",").map(s => s.trim()).filter(Boolean);
  } else {
    doc.days[dayIdx][field] = val;
  }
  updatePtImportValidationBadge();
};

function updatePtImportValidationBadge() {
  const doc = ptImportDraftByLang[ptImportPreviewLang];
  const badge = document.getElementById("ptImportValidationBadge");
  if (!doc || !badge) return;
  let missingCount = 0;
  doc.days.forEach(d => {
    if (!d.tithi || !d.nakshatra || !d.sunrise || !d.sunset) missingCount++;
  });
  if (missingCount === 0) {
    badge.className = "text-[11px] font-extrabold px-2.5 py-1 rounded-full bg-emerald-100 text-emerald-800";
    badge.textContent = `✓ सर्व ${toMarathiDigits(doc.days.length)} दिवस पूर्ण!`;
  } else {
    badge.className = "text-[11px] font-extrabold px-2.5 py-1 rounded-full bg-amber-100 text-amber-900";
    badge.textContent = `⚠️ ${toMarathiDigits(missingCount)} दिवसांत काही रकाने रिकामे`;
  }
}

function renderPtImportPreviewTable() {
  const doc = ptImportDraftByLang[ptImportPreviewLang];
  const tbody = document.getElementById("ptImportPreviewTbody");
  if (!doc || !tbody) return;
  const shakaEl = document.getElementById("ptPrevShakaInput");
  const notesEl = document.getElementById("ptPrevNotesInput");
  if (shakaEl) shakaEl.value = doc.shakaInfo || "";
  if (notesEl) notesEl.value = (doc.notes || []).join("\n");

  const cellCls = val => val ? "bg-white" : "bg-amber-50 border border-amber-300";
  tbody.innerHTML = doc.days.map((d, idx) => `
    <tr>
      <td class="px-2 py-1 font-extrabold text-indigo-900">${escapeHtml(d.dayMarathi || String(d.day))}</td>
      <td class="px-1 py-1"><input value="${escapeHtml(d.dayOfWeek)}" oninput="updatePtImportCell(${idx},'dayOfWeek',this.value)" class="w-12 px-1 py-0.5 rounded text-[11px] ${cellCls(d.dayOfWeek)}"></td>
      <td class="px-1 py-1"><input value="${escapeHtml(d.tithi)}" oninput="updatePtImportCell(${idx},'tithi',this.value)" class="w-16 px-1 py-0.5 rounded text-[11px] ${cellCls(d.tithi)}"></td>
      <td class="px-1 py-1"><input value="${escapeHtml(d.nakshatra)}" oninput="updatePtImportCell(${idx},'nakshatra',this.value)" class="w-20 px-1 py-0.5 rounded text-[11px] ${cellCls(d.nakshatra)}"></td>
      <td class="px-1 py-1"><input value="${escapeHtml(d.yoga)}" oninput="updatePtImportCell(${idx},'yoga',this.value)" class="w-20 px-1 py-0.5 rounded text-[11px] ${cellCls(d.yoga)}"></td>
      <td class="px-1 py-1"><input value="${escapeHtml(d.karana)}" oninput="updatePtImportCell(${idx},'karana',this.value)" class="w-16 px-1 py-0.5 rounded text-[11px] ${cellCls(d.karana)}"></td>
      <td class="px-1 py-1"><input value="${escapeHtml(d.rashi)}" oninput="updatePtImportCell(${idx},'rashi',this.value)" class="w-16 px-1 py-0.5 rounded text-[11px] ${cellCls(d.rashi)}"></td>
      <td class="px-1 py-1"><input value="${escapeHtml(d.sunrise)}" oninput="updatePtImportCell(${idx},'sunrise',this.value)" class="w-14 px-1 py-0.5 rounded text-[11px] ${cellCls(d.sunrise)}"></td>
      <td class="px-1 py-1"><input value="${escapeHtml(d.sunset)}" oninput="updatePtImportCell(${idx},'sunset',this.value)" class="w-14 px-1 py-0.5 rounded text-[11px] ${cellCls(d.sunset)}"></td>
      <td class="px-1 py-1"><input value="${escapeHtml((d.festivals || []).join(', '))}" oninput="updatePtImportCell(${idx},'festivals',this.value)" class="w-28 px-1 py-0.5 rounded text-[11px] bg-white"></td>
    </tr>
  `).join("");
  updatePtImportValidationBadge();
}

async function extractPanchangFromPhotoWithGemini() {
  const year = parseInt(document.getElementById("ptImportYearInput")?.value || "2028", 10);
  const monthNum = parseInt(document.getElementById("ptImportMonthSelect")?.value || "1", 10);
  const file = document.getElementById("ptImportPhotoInput")?.files?.[0];
  const keyInput = document.getElementById("ptGeminiKeyInput");
  const apiKey = (keyInput?.value || localStorage.getItem(PT_GEMINI_KEY_LS) || "").trim();

  if (!apiKey) {
    setPtImportStatus("कृपया आधी Gemini API Key टाकून 'की सेव्ह करा' दाबा (किंवा खालील मोफत JSON पेस्ट पर्याय वापरा).", "amber");
    return;
  }
  if (!file) {
    setPtImportStatus("कृपया मराठी पंचांग टेबलचा फोटो निवडा!", "red");
    return;
  }

  localStorage.setItem(PT_GEMINI_KEY_LS, apiKey);
  setPtImportStatus("⏳ फोटो वाचून मराठी, English व हिन्दी तिन्ही टेबल तयार होत आहेत...", "blue");
  const btn = document.getElementById("btnPtExtractFromPhoto");
  if (btn) btn.disabled = true;

  try {
    const base64Data = await new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = () => resolve(String(reader.result).split(",")[1] || "");
      reader.onerror = reject;
      reader.readAsDataURL(file);
    });

    const prompt = buildPtAiPrompt(year, monthNum);
    const body = {
      contents: [{
        parts: [
          { text: prompt },
          { inlineData: { mimeType: file.type || "image/jpeg", data: base64Data } }
        ]
      }],
      generationConfig: { temperature: 0.1, responseMimeType: "application/json" }
    };

    let resp = null;
    for (const model of ["gemini-2.5-flash", "gemini-2.0-flash"]) {
      const r = await fetch(`https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=${encodeURIComponent(apiKey)}`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
      });
      if (r.ok) { resp = await r.json(); break; }
    }
    if (!resp) throw new Error("Gemini API प्रतिसाद देऊ शकले नाही (API Key किंवा इंटरनेट तपासा).");

    const text = resp?.candidates?.[0]?.content?.parts?.[0]?.text || "";
    const cleaned = text.replace(/^```json\s*/i, "").replace(/^```\s*/i, "").replace(/```$/, "").trim();
    const parsed = JSON.parse(cleaned);
    applyParsedMrMonthToThreeLangs(parsed, year, monthNum);
    setPtImportStatus(`✅ ${PT_MONTH_MR[monthNum - 1]} ${toMarathiDigits(year)} चे मराठी, English आणि हिन्दी तिन्ही टेबल तयार! तपासून खाली सेव्ह करा.`, "green");
  } catch (e) {
    setPtImportStatus(`❌ अडचण: ${e.message || e}`, "red");
  } finally {
    if (btn) btn.disabled = false;
  }
}

async function savePtImportAllThreeLangs() {
  syncPtPreviewMetaEditsIntoDraft();
  const year = parseInt(document.getElementById("ptImportYearInput")?.value || "2028", 10);
  const monthNum = parseInt(document.getElementById("ptImportMonthSelect")?.value || "1", 10);
  if (!ptImportDraftByLang.mr) return;

  for (const lang of ["mr", "en", "hi"]) {
    const b = langBuckets[lang] || (langBuckets[lang] = createEmptyLangBucket(lang));
    if (!b.panchangTableCache) b.panchangTableCache = {};
    if (!b.panchangTableChangedYears) b.panchangTableChangedYears = {};

    let doc = b.panchangTableCache[year];
    if (!doc) {
      try {
        const draftRaw = localStorage.getItem(lsKey(`draft_panchang_table_${year}`, lang));
        if (draftRaw) doc = normalizePanchangTableDoc(JSON.parse(draftRaw), year);
      } catch (_) {}
    }
    if (!doc) {
      try {
        const ssRaw = sessionStorage.getItem(ssKey(`panchang_table_${year}`, lang));
        if (ssRaw) doc = normalizePanchangTableDoc(JSON.parse(ssRaw), year);
      } catch (_) {}
    }
    if (!doc && typeof fetchDashboardDataFile === "function") {
      try {
        const remoteRaw = await fetchDashboardDataFile(`panchang_data_${year}.enc`, "enc", lang);
        if (remoteRaw) doc = normalizePanchangTableDoc(remoteRaw, year);
      } catch (_) {}
    }
    if (!doc) {
      doc = generateBlankPanchangTableForYear(year, lang);
    }
    if (!doc.months) doc.months = {};
    doc.months[String(monthNum)] = JSON.parse(JSON.stringify(ptImportDraftByLang[lang]));
    b.panchangTableCache[year] = doc;
    b.panchangTableChangedYears[year] = true;
    b.hasUnsavedChanges = true;
    try {
      const jsonStr = JSON.stringify(doc);
      localStorage.setItem(lsKey(`draft_panchang_table_${year}`, lang), jsonStr);
      sessionStorage.setItem(ssKey(`panchang_table_${year}`, lang), jsonStr);
    } catch (_) {}

    if (lang === activeLang) {
      panchangTableCache[year] = doc;
      panchangTableChangedYears[year] = true;
      ptCurrentYear = year;
      ptCurrentMonth = monthNum;
      setHasUnsavedChanges(true);
    }
  }

  if (typeof renderPanchangTableSection === "function" && !document.getElementById("sectionPanchangTable")?.classList.contains("hidden")) {
    renderPanchangTableSection();
  }
  document.getElementById("ptPhotoImportModal")?.classList.add("hidden");
  showAlert(`✅ ${PT_MONTH_MR[monthNum - 1]} ${toMarathiDigits(year)} चा पंचांग डेटा मराठी, English व हिन्दी तिन्हीमध्ये जतन झाला! वरून '🚀 लाईव्ह पब्लिश करा' दाबा.`, "green");
}

window.openPanchangPhotoImportModal = function() {
  initPanchangPhotoImportListeners();
  const yrInp = document.getElementById("ptImportYearInput");
  if (yrInp && ptCurrentYear) yrInp.value = String(ptCurrentYear >= 2026 ? ptCurrentYear : 2028);
  const mSel = document.getElementById("ptImportMonthSelect");
  if (mSel && ptCurrentMonth) mSel.value = String(ptCurrentMonth);
  const keyInp = document.getElementById("ptGeminiKeyInput");
  if (keyInp) keyInp.value = localStorage.getItem(PT_GEMINI_KEY_LS) || "";
  setPtImportStatus("");
  document.getElementById("ptImportPreviewWrap")?.classList.add("hidden");
  const saveBtn = document.getElementById("btnSavePtImportAllLangs");
  if (saveBtn) saveBtn.disabled = true;
  ptImportDraftByLang = { mr: null, en: null, hi: null };
  document.getElementById("ptPhotoImportModal")?.classList.remove("hidden");
};

function initPanchangPhotoImportListeners() {
  if (ptImportListenersBound) return;
  ptImportListenersBound = true;
  document.getElementById("btnClosePtImportModal")?.addEventListener("click", () => document.getElementById("ptPhotoImportModal")?.classList.add("hidden"));
  document.getElementById("btnCancelPtImportModal")?.addEventListener("click", () => document.getElementById("ptPhotoImportModal")?.classList.add("hidden"));
  document.getElementById("btnPtSaveGeminiKey")?.addEventListener("click", () => {
    const val = (document.getElementById("ptGeminiKeyInput")?.value || "").trim();
    if (val) {
      localStorage.setItem(PT_GEMINI_KEY_LS, val);
      setPtImportStatus("✅ Gemini API Key तुमच्या ब्राउझरमध्ये सुरक्षित सेव्ह झाली!", "green");
    } else {
      localStorage.removeItem(PT_GEMINI_KEY_LS);
      setPtImportStatus("API Key काढून टाकली.", "amber");
    }
  });
  document.getElementById("btnPtExtractFromPhoto")?.addEventListener("click", extractPanchangFromPhotoWithGemini);
  document.getElementById("btnPtCopyAiPrompt")?.addEventListener("click", () => {
    const year = parseInt(document.getElementById("ptImportYearInput")?.value || "2028", 10);
    const monthNum = parseInt(document.getElementById("ptImportMonthSelect")?.value || "1", 10);
    navigator.clipboard?.writeText(buildPtAiPrompt(year, monthNum));
    setPtImportStatus("📋 AI Prompt कॉपी झाला! ChatGPT/Gemini मध्ये फोटोसोबत पेस्ट करा.", "green");
  });
  document.getElementById("btnPtParseJsonText")?.addEventListener("click", () => {
    const year = parseInt(document.getElementById("ptImportYearInput")?.value || "2028", 10);
    const monthNum = parseInt(document.getElementById("ptImportMonthSelect")?.value || "1", 10);
    const raw = (document.getElementById("ptImportJsonTextarea")?.value || "").trim();
    if (!raw) {
      setPtImportStatus("कृपया आधी JSON पेस्ट करा!", "red");
      return;
    }
    try {
      const cleaned = raw.replace(/^```json\s*/i, "").replace(/^```\s*/i, "").replace(/```$/, "").trim();
      const parsed = JSON.parse(cleaned);
      applyParsedMrMonthToThreeLangs(parsed, year, monthNum);
      setPtImportStatus(`✅ JSON मधून ${PT_MONTH_MR[monthNum - 1]} ${toMarathiDigits(year)} चे तिन्ही टेबल तयार! तपासून सेव्ह करा.`, "green");
    } catch (e) {
      setPtImportStatus(`❌ JSON फॉरमॅट चुकीचा आहे: ${e.message}`, "red");
    }
  });
  document.getElementById("btnSavePtImportAllLangs")?.addEventListener("click", savePtImportAllThreeLangs);
}


