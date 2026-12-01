/**
 * वेद दिनदर्शिका - ॲडमिन डॅशबोर्ड ॲप्लिकेशन लॉजिक
 * Client-Side AES-256 GCM Encryption & Decryption Engine
 * Live GitHub Auto-Publish & FeatureFlags Management
 * Secret PIN Encrypted Vault System
 */

// १. गुप्त कूटबद्धीकरण की (CryptoManager.kt शी तंतोतंत जुळणारी 256-bit AES Key)
const AES_SECRET_PHRASE = "VedDindarshikaPanchangSecret2027";
const PIN_VAULT_SALT = "VedDindarshikaPinVaultSalt2027";
let cryptoKey = null;

// २. सक्रिय स्टेट (Active State)
let currentYear = 2026;
let currentMonth = 11;
let activeCalendarData = [];
let selectedDayData = null;
let cachedVaultBytes = null;

// दोन्ही वर्षांचा डेटा मेमरी व सेशन कॅशमध्ये ठेवणे (Auto-Cache)
const calendarDataCache = {
  2026: null,
  2027: null
};

// आरती संग्रह डेटा व व्यवस्थापन स्टेट
let activeAartiData = [];
let activeAartiCategory = "सर्व";
let aartiSearchQuery = "";
let hasAartiChanges = false;
let editingAartiId = null;

// रिमोट व्हर्जन व जाहिरात कॉन्फिगरेशन
let activeVersionConfig = {
  version: 55,
  last_updated: "2026-11-29",
  active_years: [2026, 2027],
  aarti_version: 1,
  aarti_file: "aarti_data.enc",
  enable_status_share: false,
  enable_ads: true,
  enable_banner_ads: true,
  enable_interstitial_ads: true,
  enable_native_ads: true,
  force_test_ads: false,
  interstitial_interval: 4,
  years: {
    "2026": {
      version: 22,
      calendar_file: "calendar_data_2026.enc",
      extras_file: "panchang_extras_2026.enc",
      rashi_file: "rashi_bhavishya_2026.enc",
      panchang_table_file: "panchang_data_2026.enc"
    },
    "2027": {
      version: 26,
      calendar_file: "calendar_data_2027.enc",
      extras_file: "panchang_extras_2027.enc",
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

function toMarathiDigits(num) {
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

function isValidGitHubToken(token) {
  if (!token) return false;
  const t = token.trim();
  return t.startsWith("ghp_") || t.startsWith("github_pat_") || t.length >= 20;
}

function updateGitHubConnectionStatus() {
  const { token, repo } = getGitHubCredentials();
  const badge = document.getElementById("githubStatusBadge");
  const tokenStatusText = document.getElementById("tokenStatusText");
  const repoLabel = document.getElementById("repoNameLabel");
  const vaultStatus = document.getElementById("vaultStatusBadge");

  if (repoLabel) repoLabel.textContent = `Repo: ${repo}`;

  if (isValidGitHubToken(token)) {
    if (badge) {
      badge.className = "flex items-center gap-1 px-2.5 py-0.5 rounded-full font-bold bg-emerald-100 text-emerald-800 border border-emerald-300";
      badge.innerHTML = `<span class="w-2 h-2 rounded-full bg-emerald-500 animate-pulse"></span> GitHub: कनेक्टेड`;
    }
    if (tokenStatusText) {
      tokenStatusText.className = "text-[11px] font-bold px-2 py-0.5 rounded bg-emerald-100 text-emerald-800";
      tokenStatusText.textContent = "✓ सुरक्षित सेव्ह आहे";
    }
    if (vaultStatus) {
      vaultStatus.className = "text-[10px] font-bold px-2 py-0.5 rounded bg-emerald-100 text-emerald-800";
      vaultStatus.textContent = "✓ व्हॉल्ट सक्रिय";
    }
  } else {
    if (badge) {
      badge.className = "flex items-center gap-1 px-2.5 py-0.5 rounded-full font-bold bg-amber-100 text-amber-800 border border-amber-300";
      badge.innerHTML = `<span class="w-2 h-2 rounded-full bg-amber-500"></span> 🔐 पिन आवश्यक`;
    }
    if (tokenStatusText) {
      tokenStatusText.className = "text-[11px] font-bold px-2 py-0.5 rounded bg-amber-100 text-amber-800";
      tokenStatusText.textContent = "टोकन आवश्यक";
    }
    if (vaultStatus) {
      vaultStatus.className = "text-[10px] font-bold px-2 py-0.5 rounded bg-amber-100 text-amber-800";
      vaultStatus.textContent = "पिन आवश्यक";
    }
  }
}

const LIVE_DATA_REPO = "rushikesh143143/VedDindarshikaData";
const SOURCE_CODE_REPO = "rushikesh143143/VedDindarshika";

async function fetchGitHubFileFromRepo(repo, filePath, branch = "main") {
  const { token } = getGitHubCredentials();
  const headers = { "Accept": "application/vnd.github.v3+json" };
  if (token) headers["Authorization"] = `Bearer ${token.trim()}`;

  const res = await fetch(`https://api.github.com/repos/${repo}/contents/${filePath}?ref=${branch}&t=${Date.now()}`, {
    headers: headers
  });

  if (!res.ok) {
    if (res.status === 404) return null;
    throw new Error(`GitHub API Error (${repo}/${filePath} - ${res.status}): ${await res.text()}`);
  }
  return await res.json();
}

async function pushGitHubFileToRepo(repo, filePath, contentBase64, commitMessage, branch = "main") {
  const { token } = getGitHubCredentials();
  if (!token) throw new Error("GitHub Token आढळला नाही! कृपया 🔐 सिक्रेट पिन टाकून अनलॉक करा.");

  const existingFile = await fetchGitHubFileFromRepo(repo, filePath, branch).catch(() => null);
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
    const errText = await res.text();
    throw new Error(`GitHub Commit Error (${repo}/${filePath} - ${res.status}): ${errText}`);
  }
  return await res.json();
}

async function fetchGitHubFile(filePath) {
  const { repo, branch } = getGitHubCredentials();
  return await fetchGitHubFileFromRepo(repo, filePath, branch);
}

async function pushGitHubFile(filePath, contentBase64, commitMessage, existingSha = null) {
  const { repo, branch } = getGitHubCredentials();
  return await pushGitHubFileToRepo(repo, filePath, contentBase64, commitMessage, branch);
}

// ९. जाहिरात व व्हर्जन UI
function updateVersionAndFlagsUI() {
  document.getElementById("lblGlobalVersion").textContent = toMarathiDigits(activeVersionConfig.version || 31);
  if (activeVersionConfig.years && activeVersionConfig.years["2026"]) {
    document.getElementById("lbl2026Version").textContent = toMarathiDigits(activeVersionConfig.years["2026"].version || 11);
  }
  if (activeVersionConfig.years && activeVersionConfig.years["2027"]) {
    document.getElementById("lbl2027Version").textContent = toMarathiDigits(activeVersionConfig.years["2027"].version || 12);
  }
  const lblAarti = document.getElementById("lblAartiVersion");
  if (lblAarti) {
    lblAarti.textContent = toMarathiDigits(activeVersionConfig.aarti_version || 1);
  }

  document.getElementById("cfgEnableAds").checked = (activeVersionConfig.enable_ads !== false);
  document.getElementById("cfgEnableNativeAds").checked = (activeVersionConfig.enable_native_ads !== false);
  document.getElementById("cfgEnableBanner").checked = (activeVersionConfig.enable_banner_ads !== false);
  document.getElementById("cfgEnableInterstitial").checked = (activeVersionConfig.enable_interstitial_ads !== false);
  document.getElementById("cfgInterstitialInterval").value = activeVersionConfig.interstitial_interval || 4;
  document.getElementById("cfgForceTestAds").checked = !!activeVersionConfig.force_test_ads;
  document.getElementById("cfgEnableStatusShare").checked = !!activeVersionConfig.enable_status_share;
}

// १०. कॅलेंडर डेटा व व्हर्जन लोडिंग आणि कॅशिंग (२०२६ व २०२७ दोन्ही वर्ष ऑटो-लोड)
async function loadCalendarDataForYear(year, preferGitHub = false) {
  // १. आधी इन-मेमरी कॅश तपासा
  if (!preferGitHub && calendarDataCache[year] && Array.isArray(calendarDataCache[year]) && calendarDataCache[year].length > 0) {
    return calendarDataCache[year];
  }

  // २. draft किंवा sessionStorage तपासा (रिफ्रेश, लॉगआउट किंवा १ तासाने परत आल्यावरही बदल टिकून राहण्यासाठी)
  if (!preferGitHub) {
    try {
      const draft = localStorage.getItem(`ved_draft_cal_${year}`);
      if (draft && getHasUnsavedChanges()) {
        const parsedDraft = JSON.parse(draft);
        if (Array.isArray(parsedDraft) && parsedDraft.length > 0) {
          calendarDataCache[year] = parsedDraft;
          return parsedDraft;
        }
      }
      const stored = sessionStorage.getItem(`ved_cal_${year}`);
      if (stored) {
        const parsed = JSON.parse(stored);
        if (Array.isArray(parsed) && parsed.length > 0) {
          calendarDataCache[year] = parsed;
          return parsed;
        }
      }
    } catch (_) {}
  }

  // ३. जर GitHub टोकन उपलब्ध असेल आणि preferGitHub असेल तर थेट GitHub API वरून आणा
  const { token } = getGitHubCredentials();
  if (preferGitHub && token && token.trim().startsWith("ghp_")) {
    try {
      let calFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, `calendar_data_${year}.enc`).catch(() => null);
      if (!calFile) {
        calFile = await fetchGitHubFile(`data/calendar_data_${year}.enc`).catch(() => null);
      }
      if (calFile && calFile.content) {
        const encBytes = base64ToUint8Array(calFile.content);
        const decJson = await decryptPayload(encBytes);
        const data = JSON.parse(decJson);
        calendarDataCache[year] = data;
        try { sessionStorage.setItem(`ved_cal_${year}`, JSON.stringify(data)); } catch (_) {}
        return data;
      }
    } catch (e) {
      console.warn(`GitHub वरून ${year} चा डेटा लोड करताना अडचण:`, e);
    }
  }

  // ४. स्थानिक data/ किंवा क्लाउडफ्लेअर वरून तात्काळ लोड करा
  try {
    let res = await fetch(`data/calendar_data_${year}.enc?t=${Date.now()}`);
    if (!res.ok) {
      res = await fetch(`calendar_data_${year}.enc?t=${Date.now()}`);
    }
    if (res.ok) {
      const buf = await res.arrayBuffer();
      const encBytes = new Uint8Array(buf);
      const decJson = await decryptPayload(encBytes);
      const data = JSON.parse(decJson);
      calendarDataCache[year] = data;
      try { sessionStorage.setItem(`ved_cal_${year}`, JSON.stringify(data)); } catch (_) {}
      return data;
    }
  } catch (e) {
    console.warn(`स्थानिक फाईलवरून ${year} लोड करताना अडचण:`, e);
  }

  // ५. बॅकअप सॅम्पल डेटा
  const fallback = generateSampleDaysForYear(year);
  calendarDataCache[year] = fallback;
  return fallback;
}

async function loadVersionConfig(preferGitHub = false) {
  const { token } = getGitHubCredentials();
  if (preferGitHub && token && token.trim().startsWith("ghp_")) {
    try {
      let verFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, "version.json").catch(() => null);
      if (!verFile) {
        verFile = await fetchGitHubFile("data/version.json").catch(() => null);
      }
      if (verFile && verFile.content) {
        const verText = base64ToUtf8(verFile.content);
        activeVersionConfig = JSON.parse(verText);
        updateVersionAndFlagsUI();
        try { sessionStorage.setItem("ved_version_config", JSON.stringify(activeVersionConfig)); } catch (_) {}
        return;
      }
    } catch (_) {}
  }

  // sessionStorage तपासा
  try {
    const cachedVer = sessionStorage.getItem("ved_version_config");
    if (cachedVer) {
      activeVersionConfig = JSON.parse(cachedVer);
      updateVersionAndFlagsUI();
      return;
    }
  } catch (_) {}

  // स्थानिक किंवा क्लाउडफ्लेअर वरून लोड करा
  try {
    let res = await fetch(`data/version.json?t=${Date.now()}`);
    if (!res.ok) {
      res = await fetch(`version.json?t=${Date.now()}`);
    }
    if (res.ok) {
      activeVersionConfig = await res.json();
      updateVersionAndFlagsUI();
      try { sessionStorage.setItem("ved_version_config", JSON.stringify(activeVersionConfig)); } catch (_) {}
    }
  } catch (_) {}
}

async function loadBothYears(preferGitHub = false) {
  try {
    showLoadingProgress("सर्व्हरवरून व्हर्जन तपासत आहे...", 15);
    await loadVersionConfig(preferGitHub);

    showLoadingProgress("कॅलेंडर पंचांग व सण डेटा डिक्रिप्ट होत आहे...", 35);
    let activeYears = (activeVersionConfig && Array.isArray(activeVersionConfig.active_years))
      ? activeVersionConfig.active_years
      : [2026, 2027];

    if (!activeYears.includes(currentYear)) {
      activeYears.push(currentYear);
      activeYears.sort((a, b) => a - b);
    }

    renderYearButtons();

    // सर्व वर्षांचा डेटा समांतर (Parallel) लोड व डिक्रिप्ट करणे
    const promises = activeYears.map(yr => loadCalendarDataForYear(yr, preferGitHub));
    const results = await Promise.all(promises);

    activeYears.forEach((yr, idx) => {
      calendarDataCache[yr] = results[idx];
    });

    activeCalendarData = calendarDataCache[currentYear] || results[0] || [];
    renderCalendarGrid();

    showLoadingProgress("आरती संग्रह डेटा लोड होत आहे...", 75);
    await loadAartiData(preferGitHub);

    showLoadingProgress("डेटा यशस्वीरीत्या लोड झाला!", 100);
    setTimeout(() => hideLoadingProgress(), 600);
  } catch (err) {
    console.error("वर्ष लोड त्रुटी:", err);
    hideLoadingProgress();
  }
}
    console.error("वर्ष लोड त्रुटी:", err);
  }
}

// बदल ट्रॅकिंग व पब्लिश बटन व्यवस्थापन (Change Tracking & Publish Button State)
function getHasUnsavedChanges() {
  try {
    return localStorage.getItem("ved_has_unsaved_changes") === "true";
  } catch (_) {
    return false;
  }
}

function setHasUnsavedChanges(hasChanges) {
  try {
    if (hasChanges) {
      localStorage.setItem("ved_has_unsaved_changes", "true");
    } else {
      localStorage.removeItem("ved_has_unsaved_changes");
    }
  } catch (_) {}
  updatePublishButtonState();
}

function updatePublishButtonState() {
  const btn = document.getElementById("btnPublishGitHub");
  const badge = document.getElementById("publishBadge");
  if (!btn) return;

  const hasChanges = getHasUnsavedChanges();
  if (hasChanges) {
    btn.disabled = false;
    btn.className = "bg-emerald-500 hover:bg-emerald-600 text-white text-xs sm:text-sm font-bold px-3.5 py-2 rounded-lg transition flex items-center gap-1.5 shadow-md border border-emerald-400 cursor-pointer";
    btn.title = "नवीन बदल थेट GitHub वर पब्लिश करण्यासाठी क्लिक करा";
    if (badge) badge.classList.remove("hidden");
  } else {
    btn.disabled = true;
    btn.className = "opacity-50 cursor-not-allowed bg-slate-600 text-slate-300 text-xs sm:text-sm font-bold px-3.5 py-2 rounded-lg transition flex items-center gap-1.5 shadow border border-slate-500";
    btn.title = "कोणतेही बदल शिल्लक नाहीत (सर्व डेटा आधीच पब्लिश झाला आहे)";
    if (badge) badge.classList.add("hidden");
  }
}

async function loadLiveDataFromGitHub() {
  if (getHasUnsavedChanges()) {
    const discard = confirm("⚠️ लक्ष द्या!\n\nतुमचे काही बदल अजून पब्लिश केलेले नाहीत!\nजर तुम्ही आता GitHub वरून नवीन डेटा लोड केला, तर तुमचे न पब्लिश केलेले बदल निघून जातील.\n\nतुम्हाला खरंच बदल रद्द करून GitHub चा डेटा लोड करायचा आहे का?");
    if (!discard) return;
    setHasUnsavedChanges(false);
  }

  try {
    showAlert("GitHub वरून २०२६ व २०२७ चे अपडेट्स लोड करत आहे...", "blue");
    await loadBothYears(true);
    setHasUnsavedChanges(false);
    showAlert(`✓ २०२६ (${calendarDataCache[2026]?.length || 0} दिवस) व २०२७ (${calendarDataCache[2027]?.length || 0} दिवस) चे खरेखुरे डेटा लोड झाले!`, "green");
  } catch (err) {
    console.warn("GitHub live load error:", err);
    showAlert("GitHub लोड त्रुटी: " + err.message, "red");
  }
}

// ११. थेट GitHub वर One-Click Publish (AES-256 Encrypt + Version Auto-Increment)
async function publishToGitHubLive() {
  const { token, repo } = getGitHubCredentials();
  if (!token || !token.trim().startsWith("ghp_")) {
    document.getElementById("pinLockModal").classList.remove("hidden");
    showAlert("कृपया आधी 🔐 सिक्रेट पिन टाकून अनलॉक करा!", "red");
    return;
  }

  const confirmMsg = `तुम्हाला वर्ष ${toMarathiDigits(currentYear)} चे बदल थेट ॲपमध्ये लाईव्ह पब्लिश करायचे आहेत का?\n\n• डेटा आपोआप AES-256 GCM ने एन्क्रिप्ट होईल.\n• version.json व्हर्जन आपोआप +१ ने वाढेल.`;
  if (!confirm(confirmMsg)) return;

  const modal = document.getElementById("publishProgressModal");
  modal.classList.remove("hidden");

  const titleEl = document.getElementById("publishModalTitle");
  const statusEl = document.getElementById("publishModalStatus");
  const footerEl = document.getElementById("publishModalFooter");
  const stepEnc = document.getElementById("stepEncrypt");
  const stepPushCal = document.getElementById("stepPushCalendar");
  const stepVer = document.getElementById("stepUpdateVersion");
  const stepFin = document.getElementById("stepFinalize");

  titleEl.textContent = "थेट GitHub वर पब्लिश करत आहे...";
  statusEl.textContent = "कृपया थांबा, डेटा एन्क्रिप्ट करून पाठवला जात आहे...";
  footerEl.classList.add("hidden");

  const setStepActive = (el, text) => {
    el.className = "flex items-center gap-2 text-blue-600 font-bold";
    el.firstElementChild.className = "w-2 h-2 rounded-full bg-blue-500 animate-ping";
    if (text) statusEl.textContent = text;
  };
  const setStepDone = (el) => {
    el.className = "flex items-center gap-2 text-emerald-600 font-bold";
    el.firstElementChild.className = "w-2 h-2 rounded-full bg-emerald-500";
  };

  try {
    // स्टेप १: कूटबद्धीकरण
    setStepActive(stepEnc, "कॅलेंडर डेटा AES-256 GCM ने कूटबद्ध करत आहे...");
    const jsonStr = JSON.stringify(activeCalendarData, null, 2);
    const encryptedBytes = await encryptPayload(jsonStr);
    const encryptedBase64 = uint8ArrayToBase64(encryptedBytes);
    setStepDone(stepEnc);

    // स्टेप २: .enc पुश (Play Store ॲपचा थेट सर्व्हर VedDindarshikaData + बॅकअप रिपो)
    setStepActive(stepPushCal, `थेट Play Store ॲप सर्व्हरवर calendar_data_${currentYear}.enc पुश करत आहे...`);

    // १. Live Data Repo (Play Store ॲप थेट येथून डाऊनलोड करतो)
    await pushGitHubFileToRepo(
      LIVE_DATA_REPO,
      `calendar_data_${currentYear}.enc`,
      encryptedBase64,
      `Update calendar_data_${currentYear}.enc via Admin Dashboard`
    );

    // २. Source Code Repo (बॅकअप)
    try {
      await pushGitHubFileToRepo(
        SOURCE_CODE_REPO,
        `data/calendar_data_${currentYear}.enc`,
        encryptedBase64,
        `Update calendar_data_${currentYear}.enc via Admin Dashboard`
      );
    } catch (_) {}

    // २.१ आरती संग्रह .enc पुश करणे (Live Data Repo + Source Repo)
    if (activeAartiData && activeAartiData.length > 0) {
      setStepActive(stepPushCal, "थेट सर्व्हरवर aarti_data.enc कूटबद्ध करून पुश करत आहे...");
      const aartiJsonStr = JSON.stringify(activeAartiData, null, 2);
      const encAartiBytes = await encryptPayload(aartiJsonStr);
      const encAartiBase64 = uint8ArrayToBase64(encAartiBytes);

      // १. Live Data Repo
      await pushGitHubFileToRepo(
        LIVE_DATA_REPO,
        "aarti_data.enc",
        encAartiBase64,
        "Update aarti_data.enc via Admin Dashboard"
      ).catch(e => console.warn("Live aarti_data.enc push error:", e));

      // २. Source Code Repo Backup (.enc व .json)
      try {
        await pushGitHubFileToRepo(
          SOURCE_CODE_REPO,
          "data/aarti_data.enc",
          encAartiBase64,
          "Update aarti_data.enc via Admin Dashboard"
        );
        await pushGitHubFileToRepo(
          SOURCE_CODE_REPO,
          "data/aarti_data.json",
          utf8ToBase64(aartiJsonStr),
          "Update aarti_data.json via Admin Dashboard"
        );
      } catch (_) {}

      if (hasAartiChanges) {
        activeVersionConfig.aarti_version = (activeVersionConfig.aarti_version || 1) + 1;
        hasAartiChanges = false;
      }
      activeVersionConfig.aarti_file = "aarti_data.enc";
    }

    setStepDone(stepPushCal);

    // स्टेप ३: version.json चे व्हर्जन +१ करणे
    setStepActive(stepVer, "version.json ऑटो-इन्क्रीमेंट करून CDN कॅश त्वरित पर्ज करत आहे...");

    // Live Data Repo वरून सर्वात ताजे व्हर्जन तपासा
    const verDataFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, "version.json").catch(() => null);
    if (verDataFile && verDataFile.content) {
      try {
        activeVersionConfig = JSON.parse(base64ToUtf8(verDataFile.content));
      } catch (_) {}
    }

    activeVersionConfig.version = (activeVersionConfig.version || 31) + 1;

    const yrKey = String(currentYear);
    if (!activeVersionConfig.years) activeVersionConfig.years = {};
    if (!activeVersionConfig.years[yrKey]) {
      activeVersionConfig.years[yrKey] = {
        version: 1,
        calendar_file: `calendar_data_${yrKey}.enc`,
        extras_file: `panchang_extras_${yrKey}.enc`,
        rashi_file: `rashi_bhavishya_${yrKey}.enc`,
        panchang_table_file: yrKey === "2027" ? "panchang_data_2027.enc" : ""
      };
    }
    activeVersionConfig.years[yrKey].version = (activeVersionConfig.years[yrKey].version || 10) + 1;

    const today = new Date();
    activeVersionConfig.last_updated = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`;

    activeVersionConfig.enable_ads = document.getElementById("cfgEnableAds").checked;
    activeVersionConfig.enable_native_ads = document.getElementById("cfgEnableNativeAds").checked;
    activeVersionConfig.enable_banner_ads = document.getElementById("cfgEnableBanner").checked;
    activeVersionConfig.enable_interstitial_ads = document.getElementById("cfgEnableInterstitial").checked;
    activeVersionConfig.interstitial_interval = parseInt(document.getElementById("cfgInterstitialInterval").value, 10) || 4;
    activeVersionConfig.force_test_ads = document.getElementById("cfgForceTestAds").checked;
    activeVersionConfig.enable_status_share = document.getElementById("cfgEnableStatusShare").checked;

    const newVersionJsonText = JSON.stringify(activeVersionConfig, null, 2);
    const newVersionJsonBase64 = utf8ToBase64(newVersionJsonText);

    // १. Live Data Repo वर नवीन version.json पुश करा
    await pushGitHubFileToRepo(
      LIVE_DATA_REPO,
      "version.json",
      newVersionJsonBase64,
      `Auto-increment version to ${activeVersionConfig.version} via Admin Dashboard`
    );

    // २. Source Code Repo वर बॅकअप
    try {
      await pushGitHubFileToRepo(
        SOURCE_CODE_REPO,
        "data/version.json",
        newVersionJsonBase64,
        `Auto-increment version to ${activeVersionConfig.version} via Admin Dashboard`
      );
    } catch (_) {}

    // ३. jsDelivr CDN Cache Purge (तातडीने कॅश क्लिअर करण्यासाठी अचूक URLs)
    try {
      const purgeUrls = [
        `https://purge.jsdelivr.net/gh/${LIVE_DATA_REPO}@main/version.json`,
        `https://purge.jsdelivr.net/gh/${LIVE_DATA_REPO}@main/calendar_data_2026.enc`,
        `https://purge.jsdelivr.net/gh/${LIVE_DATA_REPO}@main/calendar_data_2027.enc`,
        `https://purge.jsdelivr.net/gh/${LIVE_DATA_REPO}@main/aarti_data.enc`
      ];
      await Promise.allSettled(purgeUrls.map(u => fetch(u, { method: "GET" })));
    } catch (_) {}

    setStepDone(stepVer);

    // स्टेप ४: अंतिम रेंडर व कॅश अपडेट
    setStepDone(stepFin);
    calendarDataCache[currentYear] = activeCalendarData;
    try {
      sessionStorage.setItem(`ved_cal_${currentYear}`, JSON.stringify(activeCalendarData));
      sessionStorage.setItem("ved_version_config", JSON.stringify(activeVersionConfig));
      localStorage.removeItem(`ved_draft_cal_${currentYear}`);
    } catch (_) {}
    setHasUnsavedChanges(false);
    updateVersionAndFlagsUI();

    titleEl.textContent = "🎉 यशस्वीरित्या लाईव्ह पब्लिश झाले!";
    statusEl.innerHTML = `व्हर्जन नंबर आता <strong>${toMarathiDigits(activeVersionConfig.version)}</strong> झाला आहे.<br>सर्व युझर्सच्या मोबाईलमध्ये बदल काही क्षणांत आपोआप उपलब्ध होतील!`;
    footerEl.classList.remove("hidden");
    showAlert(`✓ व्हर्जन ${toMarathiDigits(activeVersionConfig.version)} थेट GitHub वर पब्लिश झाले!`, "green");

  } catch (err) {
    console.error("Publish error:", err);
    titleEl.textContent = "पब्लिश करताना त्रुटी आली";
    statusEl.textContent = err.message;
    footerEl.classList.remove("hidden");
    showAlert("पब्लिश त्रुटी: " + err.message, "red");
  }
}

// १२. व्हॉल्ट निर्मिती (Create Vault with Secret PIN)
async function handleCreateVaultWithPin() {
  const tokenInput = document.getElementById("inputGitHubToken").value.trim() || sessionStorage.getItem("ved_github_token");
  if (!tokenInput || !tokenInput.startsWith("ghp_")) {
    showAlert("कृपया आधी तुमचा GitHub Token (ghp_...) टाका!", "red");
    return;
  }

  const pinInput = document.getElementById("inputVaultPin")?.value.trim();
  if (!pinInput || pinInput.length < 4) {
    showAlert("कृपया किमान ४ अंकी सिक्रेट पिन टाका!", "red");
    return;
  }

  try {
    showAlert("सिक्रेट पिनने सुरक्षित व्हॉल्ट तयार करत आहे...", "blue");
    const vaultBytes = await encryptTokenWithPin(tokenInput, pinInput);
    cachedVaultBytes = vaultBytes;

    // Push admin_vault.enc to GitHub directly via API
    const vaultBase64 = uint8ArrayToBase64(vaultBytes);
    const existingVault = await fetchGitHubFile("dashboard/admin_vault.enc").catch(() => null);
    const existingSha = existingVault ? existingVault.sha : null;

    await pushGitHubFile(
      "dashboard/admin_vault.enc",
      vaultBase64,
      "Update encrypted admin vault",
      existingSha
    );

    // Also push to Live Data Repo (Cloudflare Pages)
    try {
      const existingLiveVault = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, "admin_vault.enc").catch(() => null);
      await pushGitHubFileToRepo(
        LIVE_DATA_REPO,
        "admin_vault.enc",
        vaultBase64,
        "Update encrypted admin vault",
        "main",
        existingLiveVault ? existingLiveVault.sha : null
      );
    } catch (_) {}

    // Trigger local download as backup
    const blob = new Blob([vaultBytes], { type: "application/octet-stream" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = "admin_vault.enc";
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);

    showAlert("✓ सिक्रेट व्हॉल्ट यशस्वीरित्या तयार होऊन GitHub वर सेव्ह झाला!", "green");
    updateGitHubConnectionStatus();

  } catch (err) {
    console.error("Vault creation error:", err);
    showAlert("व्हॉल्ट तयार करताना त्रुटी: " + err.message, "red");
  }
}
const DEFAULT_EMBEDDED_VAULT_B64 = "1lncuMrywmt68InV6Im7WLOQ+iYwJci7pb93lt53gDVK+KmPlrUuCh6Oaku9RRWd3/72DyjPDPGXneoW8xxLdjfUohU=";

function normalizePinInput(inputStr) {
  if (!inputStr) return "";
  const marathiDigits = ['०', '१', '२', '३', '४', '५', '६', '७', '८', '९'];
  let normalized = String(inputStr).trim();
  marathiDigits.forEach((mDigit, idx) => {
    normalized = normalized.replaceAll(mDigit, String(idx));
  });
  return normalized;
}

async function loadVaultBytes() {
  const isValidVaultBytes = (bytes) => {
    return bytes && bytes.length > 20 && bytes.length < 2000 && bytes[0] !== 60; // 60 is '<'
  };

  if (isValidVaultBytes(cachedVaultBytes)) {
    return cachedVaultBytes;
  }

  // १. स्थानिक/सर्वरवरून fetch
  try {
    const res = await fetch(`admin_vault.enc?t=${Date.now()}`);
    if (res.ok) {
      const buf = await res.arrayBuffer();
      const bytes = new Uint8Array(buf);
      if (isValidVaultBytes(bytes)) {
        cachedVaultBytes = bytes;
        return bytes;
      }
    }
  } catch (_) {}

  // २. GitHub Raw / CDN वरून थेट fetch (Cloudflare Pages fallback)
  try {
    const res = await fetch(`https://raw.githubusercontent.com/rushikesh143143/VedDindarshikaData/main/admin_vault.enc?t=${Date.now()}`);
    if (res.ok) {
      const buf = await res.arrayBuffer();
      const bytes = new Uint8Array(buf);
      if (isValidVaultBytes(bytes)) {
        cachedVaultBytes = bytes;
        return bytes;
      }
    }
  } catch (_) {}

  // ३. In-memory embedded fallback (Instant offline unlock)
  try {
    const bytes = base64ToUint8Array(DEFAULT_EMBEDDED_VAULT_B64);
    if (isValidVaultBytes(bytes)) {
      cachedVaultBytes = bytes;
      return bytes;
    }
  } catch (_) {}

  return null;
}

// १३. पिन द्वारे अनलॉक करणे (Unlock with PIN)
async function handleUnlockWithPin() {
  const rawPin = document.getElementById("inputPinCode").value;
  const pinInput = normalizePinInput(rawPin);
  const errorMsg = document.getElementById("pinErrorMsg");
  if (errorMsg) errorMsg.classList.add("hidden");

  if (!pinInput) {
    if (errorMsg) {
      errorMsg.textContent = "कृपया पिन टाका!";
      errorMsg.classList.remove("hidden");
    }
    return;
  }

  try {
    const vaultBytes = await loadVaultBytes();

    if (!vaultBytes) {
      if (errorMsg) {
        errorMsg.textContent = "व्हॉल्ट फाईल आढळली नाही! कृपया ⚙️ सेटिंग्ज तपासा.";
        errorMsg.classList.remove("hidden");
      }
      return;
    }

    let decryptedToken = null;
    try {
      decryptedToken = (await decryptTokenWithPin(vaultBytes, pinInput)).trim();
    } catch (_) {
      if (rawPin && rawPin !== pinInput) {
        try {
          decryptedToken = (await decryptTokenWithPin(vaultBytes, rawPin.trim())).trim();
        } catch (_) {}
      }
    }

    if (isValidGitHubToken(decryptedToken)) {
      sessionStorage.setItem("ved_github_token", decryptedToken);
      sessionStorage.setItem("ved_admin_unlocked", "true");
      localStorage.removeItem("ved_github_token");
      document.getElementById("pinLockModal").classList.add("hidden");
      updateGitHubConnectionStatus();
      updatePublishButtonState();
      ensureJsdelivrWebhook().catch(() => {});
      if (!getHasUnsavedChanges()) {
        loadLiveDataFromGitHub();
      }
      showAlert("✓ ॲडमिन प्रवेश यशस्वी!", "green");
    } else {
      throw new Error("Invalid token decrypted");
    }

  } catch (err) {
    console.error("PIN unlock error:", err);
    if (errorMsg) {
      errorMsg.textContent = "❌ चुकीचा पिन! कृपया पुन्हा प्रयत्न करा.";
      errorMsg.classList.remove("hidden");
    }
    document.getElementById("inputPinCode").value = "";
    document.getElementById("inputPinCode").focus();
  }
    } else {
      throw new Error("Invalid token decrypted");
    }

  } catch (err) {
    console.error("PIN unlock error:", err);
    errorMsg.textContent = "❌ चुकीचा पिन! कृपया पुन्हा प्रयत्न करा.";
    errorMsg.classList.remove("hidden");
    document.getElementById("inputPinCode").value = "";
    document.getElementById("inputPinCode").focus();
  }
    } else {
      throw new Error("Invalid token decrypted");
    }

  } catch (err) {
    console.error("PIN unlock error:", err);
    errorMsg.textContent = "❌ चुकीचा पिन! कृपया पुन्हा प्रयत्न करा किंवा खाली टोकनने अनलॉक करा.";
    errorMsg.classList.remove("hidden");
    document.getElementById("inputPinCode").value = "";
    document.getElementById("inputPinCode").focus();
  }
}

function handleUnlockWithDirectToken() {
  const token = document.getElementById("inputDirectToken")?.value.trim();
  const errorMsg = document.getElementById("pinErrorMsg");
  if (errorMsg) errorMsg.classList.add("hidden");

  if (!isValidGitHubToken(token)) {
    if (errorMsg) {
      errorMsg.textContent = "❌ वैध GitHub Personal Access Token टाका!";
      errorMsg.classList.remove("hidden");
    }
    return;
  }

  sessionStorage.setItem("ved_github_token", token);
  sessionStorage.setItem("ved_admin_unlocked", "true");
  document.getElementById("pinLockModal").classList.add("hidden");
  updateGitHubConnectionStatus();
  updatePublishButtonState();
  if (!getHasUnsavedChanges()) {
    loadLiveDataFromGitHub();
  }
  showAlert("✓ GitHub टोकनने थेट प्रवेश यशस्वी!", "green");
}
}

// १३. jsDelivr Webhook स्वयंचलित कॉन्फिगरेशन (Instant CDN sync on every push)
async function ensureJsdelivrWebhook() {
  const { token } = getGitHubCredentials();
  if (!token || !token.trim().startsWith("ghp_")) return;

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

  const monthHeading = document.getElementById("currentMonthHeading");
  if (monthHeading) {
    const shakaYear = currentYear === 2026 ? "१९४८" : "१९४९";
    monthHeading.innerHTML = `${MARATHI_MONTHS_NAMES[currentMonth - 1]} ${toMarathiDigits(currentYear)} <span class="text-sm font-normal text-slate-500">शके ${shakaYear}</span>`;
  }

  const monthDays = activeCalendarData.filter(d => d.month === currentMonth && d.year === currentYear);
  if (monthDays.length === 0) {
    container.innerHTML = `<div class="col-span-7 p-12 text-center text-slate-400">डेटा उपलब्ध नाही.</div>`;
    return;
  }

  const firstDayDt = new Date(currentYear, currentMonth - 1, 1);
  const startDayOfWeek = firstDayDt.getDay();

  for (let i = 0; i < startDayOfWeek; i++) {
    const emptyCell = document.createElement("div");
    emptyCell.className = "bg-slate-50 min-h-[95px] sm:min-h-[105px] border-b border-r border-slate-100";
    container.appendChild(emptyCell);
  }

  monthDays.forEach(day => {
    const cell = document.createElement("div");
    const isSun = day.dayOfWeekIndex === 1;
    const isRedNumber = isSun || day.isHoliday;

    let bgClass = "bg-white hover:bg-amber-50/60";
    if (day.isAmavasya) bgClass = "bg-slate-50/80 hover:bg-slate-100";
    else if (day.isPournima || day.isPurnima) bgClass = "bg-amber-50/40 hover:bg-amber-100/50";
    else if (day.isEkadashi) bgClass = "bg-orange-50/40 hover:bg-orange-100/50";
    else if (day.isSankashti) bgClass = "bg-rose-50/30 hover:bg-rose-100/40";
    else if (day.isShravan) bgClass = "bg-emerald-100/60 hover:bg-emerald-200/60 border-emerald-300";

    cell.className = `${bgClass} min-h-[95px] sm:min-h-[105px] p-1.5 sm:p-2 flex flex-col justify-between cursor-pointer border-b border-r border-slate-200 transition relative group`;
    cell.onclick = () => openEditModal(day);

    const topRow = document.createElement("div");
    topRow.className = "flex items-center justify-between gap-1 leading-none";

    const leftBadge = document.createElement("div");
    if (day.isShubhDiwas) {
      leftBadge.className = "text-[9px] sm:text-[10px] font-bold text-red-600 bg-red-50 border border-red-200 px-1 py-0.5 rounded";
      leftBadge.textContent = "शुभ";
    }
    topRow.appendChild(leftBadge);

    const iconsRow = document.createElement("div");
    iconsRow.className = "flex items-center gap-0.5 sm:gap-1 text-xs";
    if (day.isEkadashi) iconsRow.innerHTML += `<span>🚩</span>`;
    if (day.isSankashti) iconsRow.innerHTML += `<span>🕉️</span>`;
    if (day.isPournima || day.isPurnima) iconsRow.innerHTML += `<span>🌕</span>`;
    if (day.isAmavasya) iconsRow.innerHTML += `<span>🌑</span>`;
    if (day.isShravan && day.dayOfWeekIndex === 2) iconsRow.innerHTML += `<span title="श्रावणी सोमवार" class="text-[9px] bg-amber-200 text-amber-900 font-bold px-1 rounded">सोमवार</span>`;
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
    dateNum.className = `text-xl sm:text-2xl font-black ${isRedNumber ? 'text-red-600' : 'text-slate-900'}`;
    dateNum.textContent = toMarathiDigits(day.day);
    bottomRow.appendChild(dateNum);

    cell.appendChild(bottomRow);
    container.appendChild(cell);
  });
}

function openEditModal(day) {
  selectedDayData = day;

  document.getElementById("modalDayNumber").textContent = toMarathiDigits(day.day);
  document.getElementById("modalDateTitle").textContent = `${toMarathiDigits(day.day)} ${MARATHI_MONTHS_NAMES[day.month - 1]} ${toMarathiDigits(day.year)} - ${day.dayOfWeek}`;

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
  document.getElementById("inputSunrise").value = day.sunrise || "०६:४५";
  document.getElementById("inputSunset").value = day.sunset || "१८:३०";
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
        या दिवसासाठी अजून कोणतेही सण भरलेले नाहीत. वरील सण बॉक्समध्ये सण टाईप करा.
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

    const wrapper = document.createElement("label");
    wrapper.className = `flex items-center justify-between p-2.5 rounded-xl border transition cursor-pointer select-none ${
      isChecked
        ? "bg-amber-50/90 border-amber-300 shadow-xs"
        : "bg-slate-50 border-slate-200 opacity-60 hover:opacity-100"
    }`;

    wrapper.innerHTML = `
      <div class="flex items-center gap-2.5 flex-1 min-w-0 pr-2">
        <input type="checkbox" value="${fest}" class="status-fest-checkbox w-4 h-4 text-orange-600 rounded focus:ring-orange-500 cursor-pointer" ${isChecked ? "checked" : ""}>
        <span class="text-xs font-bold text-slate-800 truncate">${fest}</span>
      </div>
      <span class="text-[10px] font-bold px-2 py-0.5 rounded-md ${
        isChecked ? "bg-orange-100 text-orange-800" : "bg-slate-200 text-slate-600"
      }">
        ${isChecked ? "✓ स्टेटसमध्ये दिसेल" : "✗ स्टेटसमध्ये लपवले जाईल"}
      </span>
    `;

    const cb = wrapper.querySelector("input[type='checkbox']");
    cb.onchange = () => {
      renderStatusFestivalCheckboxes();
    };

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
  try {
    sessionStorage.setItem(`ved_cal_${currentYear}`, JSON.stringify(activeCalendarData));
    localStorage.setItem(`ved_draft_cal_${currentYear}`, JSON.stringify(activeCalendarData));
  } catch (_) {}
  setHasUnsavedChanges(true);
  showAlert(`${toMarathiDigits(selectedDayData.day)} ${MARATHI_MONTHS_NAMES[selectedDayData.month - 1]} चे बदल जतन झाले आहेत! (पब्लिश करणे शिल्लक)`, "green");
  closeEditModal();
}

// १५. स्थानिक .enc एक्सपोर्ट
async function exportEncryptedFile() {
  try {
    showAlert("AES-256 GCM ने फाईल एन्क्रिप्ट करत आहे...", "blue");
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

    showAlert(`✓ calendar_data_${currentYear}.enc डाऊनलोड झाली!`, "green");
  } catch (err) {
    showAlert("एन्क्रिप्शन त्रुटी: " + err.message, "red");
  }
}

// १६. महिना टॅब्स व इव्हेंट्स
function setupMonthTabs() {
  const container = document.getElementById("monthTabsContainer");
  if (!container) return;
  container.innerHTML = "";

  MARATHI_MONTHS_NAMES.forEach((name, idx) => {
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

function renderYearButtons() {
  const container = document.getElementById("yearButtonsContainer");
  if (!container) return;

  let activeYears = (activeVersionConfig && Array.isArray(activeVersionConfig.active_years))
    ? activeVersionConfig.active_years
    : [2026, 2027];

  if (!activeYears.includes(currentYear)) {
    activeYears.push(currentYear);
    activeYears.sort((a, b) => a - b);
  }

  container.innerHTML = "";
  activeYears.forEach(yr => {
    const btn = document.createElement("button");
    const isSelected = yr === currentYear;
    btn.className = `px-4 py-1.5 text-sm font-bold rounded-lg transition cursor-pointer ${
      isSelected
        ? "bg-[#800000] text-white shadow-sm"
        : "text-slate-600 hover:text-slate-900 hover:bg-slate-100"
    }`;
    btn.textContent = toMarathiDigits(yr);
    btn.onclick = () => selectYear(yr);
    container.appendChild(btn);
  });
}

function selectYear(year) {
  currentYear = year;
  renderYearButtons();
  if (calendarDataCache[year]) {
    activeCalendarData = calendarDataCache[year];
    renderCalendarGrid();
  } else {
    showLoadingProgress(`वर्ष ${toMarathiDigits(year)} चा डेटा लोड करत आहे...`, 40);
    loadCalendarDataForYear(year, false).then(data => {
      activeCalendarData = data;
      renderCalendarGrid();
      hideLoadingProgress();
    }).catch(() => hideLoadingProgress());
  }
}

function setupEventListeners() {
  const btnExport = document.getElementById("btnExportEnc");
  if (btnExport) btnExport.onclick = exportEncryptedFile;

  const btnPublish = document.getElementById("btnPublishGitHub");
  if (btnPublish) btnPublish.onclick = publishToGitHubLive;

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

  const btnUnlockDirect = document.getElementById("btnUnlockWithDirectToken");
  if (btnUnlockDirect) btnUnlockDirect.onclick = handleUnlockWithDirectToken;

  const inputPin = document.getElementById("inputPinCode");
  if (inputPin) {
    inputPin.onkeydown = (e) => {
      if (e.key === "Enter") handleUnlockWithPin();
    };
  }

  const btnCreateVault = document.getElementById("btnCreateVaultWithPin");
  if (btnCreateVault) btnCreateVault.onclick = handleCreateVaultWithPin;

  const btnLogout = document.getElementById("btnLogoutDashboard") || document.getElementById("btnLockDashboard");
  if (btnLogout) {
    btnLogout.onclick = () => {
      sessionStorage.clear();
      localStorage.removeItem("ved_github_token");
      localStorage.removeItem("ved_admin_unlocked");
      cachedVaultBytes = null;
      cryptoKey = null;

      const pinInput = document.getElementById("inputPinCode");
      if (pinInput) pinInput.value = "";
      const errEl = document.getElementById("pinErrorMsg");
      if (errEl) errEl.classList.add("hidden");

      const modal = document.getElementById("pinLockModal");
      if (modal) modal.classList.remove("hidden");

      updateGitHubConnectionStatus();
      showAlert("✓ तुम्ही यशस्वीरित्या लॉगआउट झाला आहात! सर्व सेशन सुरक्षित क्लिअर झाले आहे.", "blue");

      setTimeout(() => {
        if (pinInput) pinInput.focus();
      }, 200);
    };
  }

  const btnSettings = document.getElementById("btnSettings");
  if (btnSettings) {
    btnSettings.onclick = () => {
      const modal = document.getElementById("settingsModal");
      if (modal) modal.classList.remove("hidden");
    };
  }

  const btnToggleTok = document.getElementById("btnToggleTokenVisibility");
  if (btnToggleTok) {
    btnToggleTok.onclick = () => {
      const inp = document.getElementById("inputGitHubToken");
      if (inp.type === "password") {
        inp.type = "text";
        btnToggleTok.textContent = "🙈 लपवा";
      } else {
        inp.type = "password";
        btnToggleTok.textContent = "👁️ दाखवा";
      }
    };
  }

  const btnSaveTok = document.getElementById("btnSaveToken");
  if (btnSaveTok) {
    btnSaveTok.onclick = () => {
      const token = document.getElementById("inputGitHubToken").value.trim();
      const repo = document.getElementById("inputRepoName").value.trim();
      const branch = document.getElementById("inputBranchName").value.trim();

      if (token) localStorage.setItem("ved_github_token", token);
      if (repo) localStorage.setItem("ved_github_repo", repo);
      if (branch) localStorage.setItem("ved_github_branch", branch);

      updateGitHubConnectionStatus();
      showAlert("✓ GitHub टोकन सेव्ह झाले!", "green");
    };
  }

  renderYearButtons();

  // जाहिरात व सेटिंग्ज बदलांवरही पब्लिश बटन सक्रिय करणे
  const adFlagIds = ["cfgEnableAds", "cfgEnableNativeAds", "cfgEnableBanner", "cfgEnableInterstitial", "cfgInterstitialInterval", "cfgForceTestAds", "cfgEnableStatusShare"];
  adFlagIds.forEach(id => {
    const el = document.getElementById(id);
    if (el) {
      el.addEventListener("change", () => {
        setHasUnsavedChanges(true);
      });
    }
  });

  // मुख्य नेव्हिगेशन टॅब्स (कॅलेंडर vs आरती संग्रह vs राशीभविष्य)
  const navTabCal = document.getElementById("navTabCalendar");
  const navTabAar = document.getElementById("navTabAarti");
  const navTabRas = document.getElementById("navTabRashi");

  const secCal = document.getElementById("sectionCalendar");
  const secAar = document.getElementById("sectionAarti");
  const secRas = document.getElementById("sectionRashi");

  if (navTabCal && navTabAar && navTabRas && secCal && secAar && secRas) {
    navTabCal.onclick = () => {
      secCal.classList.remove("hidden");
      secAar.classList.add("hidden");
      secRas.classList.add("hidden");

      navTabCal.className = "px-5 py-2.5 text-xs sm:text-sm font-extrabold rounded-xl bg-[#800000] text-white shadow flex items-center gap-2 transition cursor-pointer";
      navTabAar.className = "px-5 py-2.5 text-xs sm:text-sm font-bold rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200 shadow-sm flex items-center gap-2 transition cursor-pointer";
      navTabRas.className = "px-5 py-2.5 text-xs sm:text-sm font-bold rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200 shadow-sm flex items-center gap-2 transition cursor-pointer";
    };

    navTabAar.onclick = () => {
      secCal.classList.add("hidden");
      secAar.classList.remove("hidden");
      secRas.classList.add("hidden");

      navTabAar.className = "px-5 py-2.5 text-xs sm:text-sm font-extrabold rounded-xl bg-gradient-to-r from-orange-600 to-amber-600 text-white shadow flex items-center gap-2 transition cursor-pointer";
      navTabCal.className = "px-5 py-2.5 text-xs sm:text-sm font-bold rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200 shadow-sm flex items-center gap-2 transition cursor-pointer";
      navTabRas.className = "px-5 py-2.5 text-xs sm:text-sm font-bold rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200 shadow-sm flex items-center gap-2 transition cursor-pointer";
      renderAartiSection();
    };

    navTabRas.onclick = () => {
      secCal.classList.add("hidden");
      secAar.classList.add("hidden");
      secRas.classList.remove("hidden");

      navTabRas.className = "px-5 py-2.5 text-xs sm:text-sm font-extrabold rounded-xl bg-gradient-to-r from-purple-700 to-indigo-800 text-white shadow flex items-center gap-2 transition cursor-pointer";
      navTabCal.className = "px-5 py-2.5 text-xs sm:text-sm font-bold rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200 shadow-sm flex items-center gap-2 transition cursor-pointer";
      navTabAar.className = "px-5 py-2.5 text-xs sm:text-sm font-bold rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200 shadow-sm flex items-center gap-2 transition cursor-pointer";
      setupRashiSection();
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
  // १. सेशन किंवा मेमरी कॅश
  if (activeAartiData && activeAartiData.length > 0 && !preferGitHub) {
    renderAartiSection();
    return activeAartiData;
  }

  // २. GitHub वरून
  const { token } = getGitHubCredentials();
  if (preferGitHub && token && token.trim().startsWith("ghp_")) {
    try {
      let aartiFile = await fetchGitHubFileFromRepo(LIVE_DATA_REPO, "aarti_data.enc").catch(() => null);
      if (!aartiFile) {
        aartiFile = await fetchGitHubFile("data/aarti_data.enc").catch(() => null);
      }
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

  // ३. स्थानिक data/aarti_data.json किंवा .enc वरून
  try {
    let res = await fetch(`data/aarti_data.json?t=${Date.now()}`);
    if (!res.ok) {
      res = await fetch(`aarti_data.json?t=${Date.now()}`);
    }
    if (res.ok) {
      activeAartiData = await res.json();
      renderAartiSection();
      return activeAartiData;
    }
  } catch (e) {
    console.warn("स्थानिक aarti_data.json लोड करताना अडचण, enc तपासत आहे:", e);
  }

  try {
    let res = await fetch(`data/aarti_data.enc?t=${Date.now()}`);
    if (!res.ok) {
      res = await fetch(`aarti_data.enc?t=${Date.now()}`);
    }
    if (res.ok) {
      const buf = await res.arrayBuffer();
      const encBytes = new Uint8Array(buf);
      const decJson = await decryptPayload(encBytes);
      activeAartiData = JSON.parse(decJson);
      renderAartiSection();
      return activeAartiData;
    }
  } catch (e) {
    console.warn("स्थानिक aarti_data.enc लोड करताना अडचण:", e);
  }

  renderAartiSection();
  return activeAartiData;
}

function renderAartiSection() {
  if (!activeAartiData) activeAartiData = [];

  // १. आकडेवारी बॅजेस अपडेट करा
  const badge = document.getElementById("aartiCountBadge");
  if (badge) badge.textContent = toMarathiDigits(activeAartiData.length);

  const headerCount = document.getElementById("aartiHeaderCount");
  if (headerCount) headerCount.textContent = `(एकूण ${toMarathiDigits(activeAartiData.length)} आरत्या)`;

  const lblAarti = document.getElementById("lblAartiVersion");
  if (lblAarti) lblAarti.textContent = toMarathiDigits(activeVersionConfig.aarti_version || 1);

  // २. वर्गवारी फिल्टर्स रेंडर करा
  const defaultCats = ["सर्व", "गणपती", "शंकर", "देवी", "विठ्ठल", "दत्त", "मारुती", "इतर", "प्रार्थना"];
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
    btn.textContent = cat;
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
        <p class="text-sm font-semibold mt-2">कोणतीही आरती आढळली नाही.</p>
        <p class="text-xs text-slate-400 mt-1">नवीन आरती जोडण्यासाठी वरील "+ नवीन आरती जोडा" बटण दाबा.</p>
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
              <p class="text-xs text-orange-600 font-semibold mt-0.5">${item.deity || "देवता"}</p>
            </div>
          </div>
          <span class="text-[11px] font-bold px-2.5 py-0.5 rounded-full bg-orange-50 text-orange-700 border border-orange-200 whitespace-nowrap">
            ${item.category || "इतर"}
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
          <span>संपादित करा</span>
        </button>
        <button class="btn-delete-aarti px-3 py-1.5 text-xs font-bold rounded-lg bg-red-50 hover:bg-red-100 text-red-600 transition flex items-center gap-1 cursor-pointer">
          <span>🗑️</span>
          <span>हटवा</span>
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

  if (item) {
    if (titleEl) titleEl.textContent = "आरती संपादन करा";
    if (emojiPreview) emojiPreview.textContent = item.emoji || "🪔";
    if (inputEmoji) inputEmoji.value = item.emoji || "🪔";

    // Category handling
    const standardCats = ["गणपती", "शंकर", "देवी", "विठ्ठल", "दत्त", "मारुती", "इतर", "प्रार्थना"];
    if (standardCats.includes(item.category)) {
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
    if (titleEl) titleEl.textContent = "नवीन आरती जोडा";
    if (emojiPreview) emojiPreview.textContent = "🪔";
    if (inputEmoji) inputEmoji.value = "🪔";
    if (inputCategory) inputCategory.value = "गणपती";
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

  let category = inputCategory ? inputCategory.value : "इतर";
  if (category === "__custom__") {
    category = (inputCategoryCustom ? inputCategoryCustom.value : "").trim() || "इतर";
  }

  if (!title) {
    alert("कृपया आरतीचे शीर्षक प्रविष्ट करा!");
    if (inputTitle) inputTitle.focus();
    return;
  }

  if (!lyrics) {
    alert("कृपया आरतीचे शब्द (Lyrics) प्रविष्ट करा!");
    if (inputLyrics) inputLyrics.focus();
    return;
  }

  let firstLine = (inputFirstLine ? inputFirstLine.value : "").trim();
  if (!firstLine) {
    const lines = lyrics.split("\n").filter(l => l.trim());
    firstLine = lines.length > 0 ? (lines[0].length > 40 ? lines[0].substring(0, 40) + "..." : lines[0]) : "";
  }

  if (editingAartiId) {
    // Existing update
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
    // Add new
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
  showAlert(`✓ '${title}' आरती सेव्ह झाली! बदल थेट ॲपमध्ये पाठवण्यासाठी वरचे '🚀 लाईव्ह पब्लिश करा' दाबा.`, "green");
}

function deleteAarti(id) {
  const item = activeAartiData.find(a => a.id === id);
  if (!item) return;

  if (!confirm(`तुम्हाला '${item.title}' ही आरती नक्की काढून टाकायची आहे का?`)) {
    return;
  }

  activeAartiData = activeAartiData.filter(a => a.id !== id);
  hasAartiChanges = true;
  setHasUnsavedChanges(true);
  renderAartiSection();
  showAlert(`✓ '${item.title}' आरती काढून टाकली आहे. पब्लिश करण्यासाठी वरचे '🚀 लाईव्ह पब्लिश करा' दाबा.`, "orange");
}

// ==========================================
// १९. राशीभविष्य व्यवस्थापन (Rashi Management)
// ==========================================

const RASHI_LIST = [
  { id: "mesha", name: "मेष", engName: "Aries", symbol: "♈", swami: "मंगळ", tatva: "अग्नी" },
  { id: "vrishabha", name: "वृषभ", engName: "Taurus", symbol: "♉", swami: "शुक्र", tatva: "पृथ्वी" },
  { id: "mithuna", name: "मिथुन", engName: "Gemini", symbol: "♊", swami: "बुध", tatva: "वायूं" },
  { id: "karka", name: "कर्क", engName: "Cancer", symbol: "♋", swami: "चंद्र", tatva: "जल" },
  { id: "simha", name: "सिंह", engName: "Leo", symbol: "♌", swami: "सूर्य", tatva: "अग्नी" },
  { id: "kanya", name: "कन्या", engName: "Virgo", symbol: "♍", swami: "बुध", tatva: "पृथ्वी" },
  { id: "tula", name: "तूळ", engName: "Libra", symbol: "♎", swami: "शुक्र", tatva: "वायूं" },
  { id: "vrischika", name: "वृश्चिक", engName: "Scorpio", symbol: "♏", swami: "मंगळ", tatva: "जल" },
  { id: "dhanu", name: "धनु", engName: "Sagittarius", symbol: "♐", swami: "गुरू", tatva: "अग्नी" },
  { id: "makara", name: "मकर", engName: "Capricorn", symbol: "♑", swami: "शनी", tatva: "पृथ्वी" },
  { id: "kumbha", name: "कुंभ", engName: "Aquarius", symbol: "♒", swami: "शनी", tatva: "वायूं" },
  { id: "meena", name: "मीन", engName: "Pisces", symbol: "♓", swami: "गुरू", tatva: "जल" }
];

let selectedDailyRashiId = "mesha";
let selectedRashiSubMode = "daily";
let selectedMonthlyRashiYear = currentYear;
let selectedMonthlyRashiMonth = currentMonth;

let dailyRashiData = {
  "mesha": { prediction: "कामाच्या ठिकाणी तुमचा प्रभाव वाढेल. वरिष्ठांचे मार्गदर्शन फायदेशीर ठरेल.", career: "व्यावसायिकांना नवीन ग्राहक व चांगला नफा मिळेल.", finance: "आर्थिक बाजू भक्कम राहील.", family: "कुटुंबात आनंदी वातावरण राहील.", shubhAnk: "९", shubhRang: "लाल", shubhDisha: "पूर्व" },
  "vrishabha": { prediction: "महत्त्वाच्या कामांमध्ये यश मिळेल. मित्रमंडळींचे सहकार्य लाभेल.", career: "नोकरीत पदोन्नती किंवा नवीन जबाबदारी मिळेल.", finance: "नवीन गुंतवणुकीसाठी उत्तम दिवस.", family: "नातेसंबंधात गोडवा वाढेल.", shubhAnk: "६", shubhRang: "पांढरा", shubhDisha: "दक्षिण" },
  "mithuna": { prediction: "प्रवासाचे योग येतील. बौद्धिक क्षेत्रात विशेष यश मिळेल.", career: "व्यापारात प्रगती होईल. नवीन करार होतील.", finance: "अचानक धनलाभाची शक्यता.", family: "कुटुंबासोबत चांगला वेळ व्यतीत कराल.", shubhAnk: "५", shubhRang: "हिरवा", shubhDisha: "उत्तर" },
  "karka": { prediction: "मनःशांती लाभेल. कला व धार्मिक कार्यात रुची वाढेल.", career: "सहकाऱ्यांचे उत्तम सहकार्य लाभेल.", finance: "खर्चावर नियंत्रण ठेवणे गरजेचे ठरेल.", family: "घरात मांगल्य व उत्साह राहील.", shubhAnk: "२", shubhRang: "रुपेरी", shubhDisha: "वायव्य" },
  "simha": { prediction: "आत्मविश्वास व पराक्रम वाढेल. रखडलेली कामे मार्गी लागतील.", career: "नेतेत्व गुणांचे कौतुक होईल.", finance: "आर्थिक स्थिरता लाभेल.", family: "ज्येष्ठांचे आशीर्वाद मिळतील.", shubhAnk: "१", shubhRang: "केशरी", shubhDisha: "पूर्व" },
  "kanya": { prediction: "कामाचे अचूक नियोजन कराल. आरोग्यात सुधारणा होईल.", career: "परदेशी व्यवहारात यश मिळेल.", finance: "उत्पन्नाचे नवीन मार्ग सापडतील.", family: "शुभ बातम्या मिळतील.", shubhAnk: "५", shubhRang: "हिरवा", shubhDisha: "ईशान्य" },
  "tula": { prediction: "सामाजिक क्षेत्रात मानसन्मान वाढेल. नवीन संपर्क फायदेशीर ठरतील.", career: "भागीदारी व्यवसायात फायदा होईल.", finance: "आर्थिक व्यवहार सुरळीत होतील.", family: "जोडीदाराची उत्तम साथ लाभेल.", shubhAnk: "६", shubhRang: "गुलाबी", shubhDisha: "पश्चिम" },
  "vrischika": { prediction: "कठिन प्रसंगातून मार्ग काढाल. जिद्द व चिकाटी कामी येईल.", career: "स्पर्धकांवर मात कराल.", finance: "अडकलेला पैसा परत मिळण्याची शक्यता.", family: "कुटुंबातील मतभेद मिटतील.", shubhAnk: "९", shubhRang: "लाल", shubhDisha: "उत्तर" },
  "dhanu": { prediction: "धार्मिक व अध्यात्मिक आवड वाढेल. नवीन शिकण्याची संधी मिळेल.", career: "उच्च शिक्षणात यश मिळेल.", finance: "आर्थिक लाभाचे योग आहेत.", family: "आनंदाचे वातावरण राहील.", shubhAnk: "३", shubhRang: "पिवळा", shubhDisha: "ईशान्य" },
  "makara": { prediction: "कष्टाचे योग्य फळ मिळेल. संयमाने कामे पूर्ण करा.", career: "वरिष्ठ अधिकाऱ्यांचे सहकार्य लाभेल.", finance: "मालमत्ता खरेदीचे योग.", family: "कौटुंबिक जबाबदाऱ्या पार पाडाल.", shubhAnk: "८", shubhRang: "निळा", shubhDisha: "दक्षिण" },
  "kumbha": { prediction: "नवीन विचारांची अंमलबजावणी कराल. मित्रांचे सहकार्य मिळेल.", career: "तांत्रिक क्षेत्रात विशेष यश.", finance: "गुंतवणुकीतून चांगला परतावा.", family: "नातेवाईकांच्या गाठीभेटी होतील.", shubhAnk: "८", shubhRang: "काळा/निळा", shubhDisha: "पश्चिम" },
  "meena": { prediction: "सर्जनशीलता वाढेल. आध्यात्मिक कार्यात सहभागी व्हाल.", career: "कामाचे कौतुक होईल.", finance: "धार्मिक कार्यासाठी खर्च होईल.", family: "कुटुंबात गोडवा राहील.", shubhAnk: "३", shubhRang: "पिवळा", shubhDisha: "आग्नेय" }
};

function setupRashiSection() {
  const btnSubDaily = document.getElementById("btnRashiSubDaily");
  const btnSubMonthly = document.getElementById("btnRashiSubMonthly");
  const secDaily = document.getElementById("subSectionRashiDaily");
  const secMonthly = document.getElementById("subSectionRashiMonthly");

  if (btnSubDaily && btnSubMonthly) {
    btnSubDaily.onclick = () => {
      selectedRashiSubMode = "daily";
      secDaily.classList.remove("hidden");
      secMonthly.classList.add("hidden");
      btnSubDaily.className = "flex-1 md:flex-initial px-4 py-2 text-xs sm:text-sm font-bold rounded-lg bg-[#800000] text-white shadow-sm transition cursor-pointer";
      btnSubMonthly.className = "flex-1 md:flex-initial px-4 py-2 text-xs sm:text-sm font-bold rounded-lg text-slate-600 hover:text-slate-900 transition cursor-pointer";
      renderDailyRashiPills();
      renderDailyRashiEditor();
    };

    btnSubMonthly.onclick = () => {
      selectedRashiSubMode = "monthly";
      secDaily.classList.add("hidden");
      secMonthly.classList.remove("hidden");
      btnSubMonthly.className = "flex-1 md:flex-initial px-4 py-2 text-xs sm:text-sm font-bold rounded-lg bg-[#800000] text-white shadow-sm transition cursor-pointer";
      btnSubDaily.className = "flex-1 md:flex-initial px-4 py-2 text-xs sm:text-sm font-bold rounded-lg text-slate-600 hover:text-slate-900 transition cursor-pointer";
      renderMonthlyRashiSection();
    };
  }

  renderDailyRashiPills();
  renderDailyRashiEditor();

  const btnSaveDaily = document.getElementById("btnSaveDailyRashi");
  if (btnSaveDaily) {
    btnSaveDaily.onclick = saveDailyRashiFromForm;
  }
}

function renderDailyRashiPills() {
  const container = document.getElementById("dailyRashiPillsContainer");
  if (!container) return;
  container.innerHTML = "";

  RASHI_LIST.forEach(rashi => {
    const isSelected = rashi.id === selectedDailyRashiId;
    const btn = document.createElement("button");
    btn.className = `px-3.5 py-1.5 text-xs font-bold rounded-xl transition flex items-center gap-1.5 cursor-pointer ${
      isSelected
        ? "bg-[#800000] text-white shadow"
        : "bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200"
    }`;
    btn.innerHTML = `<span>${rashi.symbol}</span> <span>${rashi.name}</span>`;
    btn.onclick = () => {
      saveDailyRashiFromForm();
      selectedDailyRashiId = rashi.id;
      renderDailyRashiPills();
      renderDailyRashiEditor();
    };
    container.appendChild(btn);
  });
}

function renderDailyRashiEditor() {
  const rashi = RASHI_LIST.find(r => r.id === selectedDailyRashiId) || RASHI_LIST[0];
  const data = dailyRashiData[rashi.id] || {};

  const symEl = document.getElementById("dailyRashiSymbol");
  const nameEl = document.getElementById("dailyRashiName");
  if (symEl) symEl.textContent = rashi.symbol;
  if (nameEl) nameEl.textContent = `${rashi.name} (${rashi.engName}) - स्वामी: ${rashi.swami} | तत्व: ${rashi.tatva}`;

  const pEl = document.getElementById("inputDailyRashiPrediction");
  const cEl = document.getElementById("inputDailyRashiCareer");
  const fEl = document.getElementById("inputDailyRashiFinance");
  const fmEl = document.getElementById("inputDailyRashiFamily");
  const aEl = document.getElementById("inputDailyRashiShubhAnk");
  const rEl = document.getElementById("inputDailyRashiShubhRang");
  const dEl = document.getElementById("inputDailyRashiShubhDisha");

  if (pEl) pEl.value = data.prediction || "";
  if (cEl) cEl.value = data.career || "";
  if (fEl) fEl.value = data.finance || "";
  if (fmEl) fmEl.value = data.family || "";
  if (aEl) aEl.value = data.shubhAnk || "";
  if (rEl) rEl.value = data.shubhRang || "";
  if (dEl) dEl.value = data.shubhDisha || "";
}

function saveDailyRashiFromForm() {
  const rashiId = selectedDailyRashiId;
  if (!dailyRashiData[rashiId]) dailyRashiData[rashiId] = {};

  const pEl = document.getElementById("inputDailyRashiPrediction");
  const cEl = document.getElementById("inputDailyRashiCareer");
  const fEl = document.getElementById("inputDailyRashiFinance");
  const fmEl = document.getElementById("inputDailyRashiFamily");
  const aEl = document.getElementById("inputDailyRashiShubhAnk");
  const rEl = document.getElementById("inputDailyRashiShubhRang");
  const dEl = document.getElementById("inputDailyRashiShubhDisha");

  if (pEl) dailyRashiData[rashiId].prediction = pEl.value.trim();
  if (cEl) dailyRashiData[rashiId].career = cEl.value.trim();
  if (fEl) dailyRashiData[rashiId].finance = fEl.value.trim();
  if (fmEl) dailyRashiData[rashiId].family = fmEl.value.trim();
  if (aEl) dailyRashiData[rashiId].shubhAnk = aEl.value.trim();
  if (rEl) dailyRashiData[rashiId].shubhRang = rEl.value.trim();
  if (dEl) dailyRashiData[rashiId].shubhDisha = dEl.value.trim();

  try { localStorage.setItem("ved_daily_rashi_data", JSON.stringify(dailyRashiData)); } catch (_) {}
  setHasUnsavedChanges(true);
  showAlert(`✓ ${RASHI_LIST.find(r => r.id === rashiId)?.name} राशीचे दैनिक भविष्य सेव्ह झाले!`, "green");
}

function renderMonthlyRashiSection() {
  const yearContainer = document.getElementById("monthlyRashiYearBtns");
  const monthSelect = document.getElementById("monthlyRashiMonthSelect");
  const gridContainer = document.getElementById("monthlyRashiCardsGrid");
  if (!yearContainer || !monthSelect || !gridContainer) return;

  let activeYears = (activeVersionConfig && Array.isArray(activeVersionConfig.active_years))
    ? activeVersionConfig.active_years
    : [2026, 2027];

  yearContainer.innerHTML = "";
  activeYears.forEach(yr => {
    const btn = document.createElement("button");
    const isSelected = yr === selectedMonthlyRashiYear;
    btn.className = `px-3.5 py-1.5 text-xs font-bold rounded-lg transition cursor-pointer ${
      isSelected ? "bg-[#800000] text-white shadow-xs" : "text-slate-600 hover:bg-slate-200"
    }`;
    btn.textContent = toMarathiDigits(yr);
    btn.onclick = () => {
      selectedMonthlyRashiYear = yr;
      renderMonthlyRashiSection();
    };
    yearContainer.appendChild(btn);
  });

  monthSelect.innerHTML = "";
  MARATHI_MONTHS_NAMES.forEach((mName, idx) => {
    const mNum = idx + 1;
    const opt = document.createElement("option");
    opt.value = mNum;
    opt.textContent = `${toMarathiDigits(mNum)}. ${mName}`;
    if (mNum === selectedMonthlyRashiMonth) opt.selected = true;
    monthSelect.appendChild(opt);
  });

  monthSelect.onchange = () => {
    selectedMonthlyRashiMonth = parseInt(monthSelect.value, 10);
    renderMonthlyRashiSection();
  };

  gridContainer.innerHTML = "";
  RASHI_LIST.forEach(rashi => {
    const card = document.createElement("div");
    card.className = "bg-white rounded-2xl p-4 border border-slate-200 shadow-xs space-y-2";
    card.innerHTML = `
      <div class="flex items-center justify-between border-b border-slate-100 pb-2">
        <div class="flex items-center gap-2">
          <span class="text-xl">${rashi.symbol}</span>
          <span class="text-sm font-bold text-slate-800">${rashi.name} (${rashi.engName})</span>
        </div>
        <span class="text-[10.5px] font-semibold bg-amber-100 text-amber-900 px-2 py-0.5 rounded-full">${MARATHI_MONTHS_NAMES[selectedMonthlyRashiMonth - 1]}</span>
      </div>
      <textarea rows="3" class="w-full text-xs bg-slate-50 border border-slate-300 rounded-xl p-2.5 font-medium focus:outline-none focus:border-[#800000]" placeholder="${rashi.name} राशीचे ${MARATHI_MONTHS_NAMES[selectedMonthlyRashiMonth - 1]} महिन्याचे भविष्य टाईप करा..."></textarea>
    `;
    gridContainer.appendChild(card);
  });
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

    setupMonthTabs();
    setupEventListeners();

    const savedRepo = localStorage.getItem("ved_github_repo") || "rushikesh143143/VedDindarshika";
    const savedBranch = localStorage.getItem("ved_github_branch") || "main";

    if (document.getElementById("inputRepoName")) document.getElementById("inputRepoName").value = savedRepo;
    if (document.getElementById("inputBranchName")) document.getElementById("inputBranchName").value = savedBranch;

    updateGitHubConnectionStatus();

    // २. रिअल-टाईम प्रोग्रेस बारसह सर्व डेटा लोड करा
    await loadBothYears(false);

    // ३. सेशन लॉक स्थिती तपासा
    const isUnlocked = sessionStorage.getItem("ved_admin_unlocked") === "true";
    const sessionToken = sessionStorage.getItem("ved_github_token");

    // Fetch admin_vault.enc via loadVaultBytes
    await loadVaultBytes().catch(() => null);

    if (isUnlocked && sessionToken) {
      document.getElementById("pinLockModal").classList.add("hidden");
      updatePublishButtonState();
      // जर आधीच अनलॉक असेल आणि न पब्लिश केलेले बदल नसतील तरच GitHub वरून ताजे बदल आणा
      if (!getHasUnsavedChanges()) {
        loadLiveDataFromGitHub().catch(e => console.warn(e));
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

if (document.readyState === "loading") {
  document.addEventListener("DOMContentLoaded", initApp);
} else {
  initApp();
}
