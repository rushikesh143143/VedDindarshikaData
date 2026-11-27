/**
 * वेद दिनदर्शिका - ॲडमिन डॅशबोर्ड ॲप्लिकेशन लॉजिक
 * Client-Side AES-256 GCM Encryption & Decryption Engine
 * Live GitHub Auto-Publish & FeatureFlags Management
 */

// १. गुप्त कूटबद्धीकरण की (CryptoManager.kt शी तंतोतंत जुळणारी 256-bit AES Key)
const AES_SECRET_PHRASE = "VedDindarshikaPanchangSecret2027";
let cryptoKey = null;

// २. सक्रिय स्टेट (Active State)
let currentYear = 2026;
let currentMonth = 11; // 1 = जानेवारी, ..., 11 = नोव्हेंबर
let activeCalendarData = []; // सर्व ३६५ दिवसांचा डेटा
let selectedDayData = null;

// रिमोट व्हर्जन व जाहिरात कॉन्फिगरेशन (Default Fallback)
let activeVersionConfig = {
  version: 31,
  last_updated: "2026-11-27",
  active_years: [2026, 2027],
  enable_status_share: false,
  enable_ads: true,
  enable_banner_ads: true,
  enable_interstitial_ads: true,
  enable_native_ads: true,
  force_test_ads: false,
  interstitial_interval: 4,
  years: {
    "2026": {
      version: 11,
      calendar_file: "calendar_data_2026.enc",
      extras_file: "panchang_extras_2026.enc",
      rashi_file: "rashi_bhavishya_2026.enc",
      panchang_table_file: ""
    },
    "2027": {
      version: 12,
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
      console.warn("WebCrypto not available in this context (open via http://localhost:8080 or HTTPS)");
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

// ५. AES-256 GCM एन्क्रिप्शन (CryptoManager.kt शी १००% तंतोतंत)
async function encryptPayload(jsonText) {
  if (!window.crypto || !window.crypto.subtle) {
    throw new Error("ब्राउझरची WebCrypto सिस्टीम उपलब्ध नाही. कृपया http://localhost:8080 किंवा HTTPS द्वारे उघडा.");
  }
  if (!cryptoKey) await initCryptoKey();
  const enc = new TextEncoder();
  const data = enc.encode(jsonText);
  // 12-byte random IV
  const iv = window.crypto.getRandomValues(new Uint8Array(12));

  const encryptedBuf = await window.crypto.subtle.encrypt(
    { name: "AES-GCM", iv: iv, tagLength: 128 },
    cryptoKey,
    data
  );

  // आउटपुट: १२ बाइट्स IV + सायफरटेक्स्ट व १६ बाइट्स ऑथेंटिकेशन टॅग
  const combined = new Uint8Array(12 + encryptedBuf.byteLength);
  combined.set(iv, 0);
  combined.set(new Uint8Array(encryptedBuf), 12);
  return combined;
}

// ६. AES-256 GCM डिक्रिप्शन
async function decryptPayload(binaryData) {
  if (!window.crypto || !window.crypto.subtle) {
    throw new Error("ब्राउझरची WebCrypto सिस्टीम उपलब्ध नाही. कृपया http://localhost:8080 किंवा HTTPS द्वारे उघडा.");
  }
  if (!cryptoKey) await initCryptoKey();
  const bytes = new Uint8Array(binaryData);
  if (bytes.length < 28) throw new Error("अवैध एन्क्रिप्टेड फाईल (खूप लहान आकार)");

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

// ८. GitHub API इंटिग्रेशन (Direct Commit & Push Engine)
function getGitHubCredentials() {
  const token = localStorage.getItem("ved_github_token") || "";
  const repo = localStorage.getItem("ved_github_repo") || "rushikesh143143/VedDindarshika";
  const branch = localStorage.getItem("ved_github_branch") || "main";
  return { token, repo, branch };
}

function updateGitHubConnectionStatus() {
  const { token, repo } = getGitHubCredentials();
  const badge = document.getElementById("githubStatusBadge");
  const tokenStatusText = document.getElementById("tokenStatusText");
  const repoLabel = document.getElementById("repoNameLabel");

  if (repoLabel) repoLabel.textContent = `Repo: ${repo}`;

  if (token && token.trim().startsWith("ghp_")) {
    if (badge) {
      badge.className = "flex items-center gap-1 px-2.5 py-0.5 rounded-full font-bold bg-emerald-100 text-emerald-800 border border-emerald-300";
      badge.innerHTML = `<span class="w-2 h-2 rounded-full bg-emerald-500 animate-pulse"></span> GitHub: कनेक्टेड`;
    }
    if (tokenStatusText) {
      tokenStatusText.className = "text-[11px] font-bold px-2 py-0.5 rounded bg-emerald-100 text-emerald-800";
      tokenStatusText.textContent = "✓ टोकन सुरक्षित सेव्ह आहे";
    }
  } else {
    if (badge) {
      badge.className = "flex items-center gap-1 px-2.5 py-0.5 rounded-full font-bold bg-amber-100 text-amber-800 border border-amber-300";
      badge.innerHTML = `<span class="w-2 h-2 rounded-full bg-amber-500"></span> GitHub: टोकन आवश्यक`;
    }
    if (tokenStatusText) {
      tokenStatusText.className = "text-[11px] font-bold px-2 py-0.5 rounded bg-amber-100 text-amber-800";
      tokenStatusText.textContent = "टोकन आवश्यक";
    }
  }
}

async function fetchGitHubFile(filePath) {
  const { token, repo, branch } = getGitHubCredentials();
  const headers = { "Accept": "application/vnd.github.v3+json" };
  if (token) headers["Authorization"] = `Bearer ${token.trim()}`;

  const res = await fetch(`https://api.github.com/repos/${repo}/contents/${filePath}?ref=${branch}&t=${Date.now()}`, {
    headers: headers
  });

  if (!res.ok) {
    if (res.status === 404) return null;
    throw new Error(`GitHub API Error (${res.status}): ${await res.text()}`);
  }
  return await res.json();
}

async function pushGitHubFile(filePath, contentBase64, commitMessage, existingSha = null) {
  const { token, repo, branch } = getGitHubCredentials();
  if (!token) throw new Error("GitHub Token आढळला नाही! कृपया ⚙️ सेटिंग्जमध्ये जाऊन टोकन टाका.");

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
    throw new Error(`GitHub Commit Error (${res.status}): ${errText}`);
  }
  return await res.json();
}

// ९. जाहिरात व व्हर्जन UI अपडेट
function updateVersionAndFlagsUI() {
  document.getElementById("lblGlobalVersion").textContent = toMarathiDigits(activeVersionConfig.version || 31);
  if (activeVersionConfig.years && activeVersionConfig.years["2026"]) {
    document.getElementById("lbl2026Version").textContent = toMarathiDigits(activeVersionConfig.years["2026"].version || 11);
  }
  if (activeVersionConfig.years && activeVersionConfig.years["2027"]) {
    document.getElementById("lbl2027Version").textContent = toMarathiDigits(activeVersionConfig.years["2027"].version || 12);
  }

  // Checkboxes
  document.getElementById("cfgEnableAds").checked = (activeVersionConfig.enable_ads !== false);
  document.getElementById("cfgEnableNativeAds").checked = (activeVersionConfig.enable_native_ads !== false);
  document.getElementById("cfgEnableBanner").checked = (activeVersionConfig.enable_banner_ads !== false);
  document.getElementById("cfgEnableInterstitial").checked = (activeVersionConfig.enable_interstitial_ads !== false);
  document.getElementById("cfgInterstitialInterval").value = activeVersionConfig.interstitial_interval || 4;
  document.getElementById("cfgForceTestAds").checked = !!activeVersionConfig.force_test_ads;
  document.getElementById("cfgEnableStatusShare").checked = !!activeVersionConfig.enable_status_share;
}

// १०. थेट GitHub वरून डेटा व version.json लोड करणे
async function loadLiveDataFromGitHub() {
  try {
    showAlert("GitHub वरून ताज्या फाईल्स लोड करत आहे...", "blue");
    const { repo, branch } = getGitHubCredentials();

    // १. Load version.json
    const verFile = await fetchGitHubFile("data/version.json");
    if (verFile && verFile.content) {
      const verText = base64ToUtf8(verFile.content);
      activeVersionConfig = JSON.parse(verText);
      updateVersionAndFlagsUI();
      console.log("✓ version.json loaded from GitHub:", activeVersionConfig);
    }

    // २. Load calendar_data_{currentYear}.enc
    const calFile = await fetchGitHubFile(`data/calendar_data_${currentYear}.enc`);
    if (calFile && calFile.content) {
      const encBytes = base64ToUint8Array(calFile.content);
      const decJson = await decryptPayload(encBytes);
      activeCalendarData = JSON.parse(decJson);
      renderCalendarGrid();
      showAlert(`✓ GitHub वरून ${toMarathiDigits(currentYear)} चा डेटा यशस्वीरित्या लोड झाला! (${activeCalendarData.length} दिवस)`, "green");
    } else {
      showAlert(`GitHub वर calendar_data_${currentYear}.enc सापडली नाही. नमुना डेटा वापरत आहे.`, "blue");
    }
  } catch (err) {
    console.error("GitHub live load error:", err);
    showAlert("GitHub वरून लोड करताना त्रुटी: " + err.message, "red");
  }
}

// ११. थेट GitHub वर One-Click Publish करणे (AES-256 Encrypt + Version Auto-Increment)
async function publishToGitHubLive() {
  const { token, repo } = getGitHubCredentials();
  if (!token || !token.trim().startsWith("ghp_")) {
    document.getElementById("settingsModal").classList.remove("hidden");
    showAlert("कृपया आधी ⚙️ सेटिंग्जमध्ये जाऊन तुमचा GitHub Personal Access Token टाका!", "red");
    return;
  }

  const confirmMsg = `तुम्हाला वर्ष ${toMarathiDigits(currentYear)} चे बदल आणि नवीन व्हर्जन थेट GitHub वर लाईव्ह पब्लिश करायचे आहेत का?\n\n• कॅलेंडर डेटा आपोआप AES-256 GCM ने एन्क्रिप्ट होईल.\n• version.json मधील व्हर्जन आपोआप +१ ने वाढेल.\n• सर्व जाहिरात फ्लॅग्ज थेट अपडेट होतील.`;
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

  const resetSteps = () => {
    [stepEnc, stepPushCal, stepVer, stepFin].forEach(s => {
      s.className = "flex items-center gap-2 text-slate-500";
      s.firstElementChild.className = "w-2 h-2 rounded-full bg-slate-300";
    });
  };
  const setStepActive = (el, text) => {
    el.className = "flex items-center gap-2 text-blue-600 font-bold";
    el.firstElementChild.className = "w-2 h-2 rounded-full bg-blue-500 animate-ping";
    if (text) statusEl.textContent = text;
  };
  const setStepDone = (el) => {
    el.className = "flex items-center gap-2 text-emerald-600 font-bold";
    el.firstElementChild.className = "w-2 h-2 rounded-full bg-emerald-500";
  };

  resetSteps();

  try {
    // स्टेप १: कूटबद्धीकरण (AES-256 GCM)
    setStepActive(stepEnc, "कॅलेंडर डेटा AES-256 GCM ने कूटबद्ध करत आहे...");
    const jsonStr = JSON.stringify(activeCalendarData, null, 2);
    const encryptedBytes = await encryptPayload(jsonStr);
    const encryptedBase64 = uint8ArrayToBase64(encryptedBytes);
    setStepDone(stepEnc);

    // स्टेप २: GitHub वर .enc पुश करणे
    setStepActive(stepPushCal, `GitHub वर data/calendar_data_${currentYear}.enc पुश करत आहे...`);
    const calFile = await fetchGitHubFile(`data/calendar_data_${currentYear}.enc`);
    const calSha = calFile ? calFile.sha : null;
    await pushGitHubFile(
      `data/calendar_data_${currentYear}.enc`,
      encryptedBase64,
      `Update calendar_data_${currentYear}.enc via Admin Dashboard`,
      calSha
    );
    setStepDone(stepPushCal);

    // स्टेप ३: version.json चे व्हर्जन +१ करणे व जाहिरात फ्लॅग्ज अपडेट करणे
    setStepActive(stepVer, "version.json ऑटो-इन्क्रीमेंट करत आहे...");
    const verFile = await fetchGitHubFile("data/version.json");
    const verSha = verFile ? verFile.sha : null;

    if (verFile && verFile.content) {
      try {
        activeVersionConfig = JSON.parse(base64ToUtf8(verFile.content));
      } catch (_) {}
    }

    // व्हर्जन नंबर वाढवणे (Auto Increment)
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

    // आजची तारीख (YYYY-MM-DD)
    const today = new Date();
    activeVersionConfig.last_updated = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`;

    // सर्व जाहिरात व ॲप फ्लॅग्ज सेव्ह करणे
    activeVersionConfig.enable_ads = document.getElementById("cfgEnableAds").checked;
    activeVersionConfig.enable_native_ads = document.getElementById("cfgEnableNativeAds").checked;
    activeVersionConfig.enable_banner_ads = document.getElementById("cfgEnableBanner").checked;
    activeVersionConfig.enable_interstitial_ads = document.getElementById("cfgEnableInterstitial").checked;
    activeVersionConfig.interstitial_interval = parseInt(document.getElementById("cfgInterstitialInterval").value, 10) || 4;
    activeVersionConfig.force_test_ads = document.getElementById("cfgForceTestAds").checked;
    activeVersionConfig.enable_status_share = document.getElementById("cfgEnableStatusShare").checked;

    const newVersionJsonText = JSON.stringify(activeVersionConfig, null, 2);
    const newVersionJsonBase64 = utf8ToBase64(newVersionJsonText);

    await pushGitHubFile(
      "data/version.json",
      newVersionJsonBase64,
      `Auto-increment version to ${activeVersionConfig.version} via Admin Dashboard`,
      verSha
    );
    setStepDone(stepVer);

    // स्टेप ४: अंतिम रेंडर व सेलिब्रेशन
    setStepDone(stepFin);
    updateVersionAndFlagsUI();

    titleEl.textContent = "🎉 यशस्वीरित्या लाईव्ह पब्लिश झाले!";
    statusEl.innerHTML = `व्हर्जन नंबर आता <strong>${toMarathiDigits(activeVersionConfig.version)}</strong> झाला आहे.<br>सर्व युझर्सच्या मोबाईल ॲपमध्ये बदल काही क्षणांत आपोआप उपलब्ध होतील!`;
    footerEl.classList.remove("hidden");
    showAlert(`✓ व्हर्जन ${toMarathiDigits(activeVersionConfig.version)} थेट GitHub वर पब्लिश झाले!`, "green");

  } catch (err) {
    console.error("Publish live error:", err);
    titleEl.textContent = "पब्लिश करताना त्रुटी आली";
    statusEl.textContent = err.message;
    footerEl.classList.remove("hidden");
    showAlert("पब्लिश त्रुटी: " + err.message, "red");
  }
}

// १२. इनिशिअल डेमो/नमुना डेटा निर्मिती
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
      if (d === 5) { f1 = "वसुबारस (गोवत्स द्वादशी)"; f2 = "रमा एकादशी"; isEkad = true; isShubh = true; }
      else if (d === 6) { f1 = "धनत्रयोदशी"; f2 = "धन्वंतरी जयंती"; isShubh = true; isEkad = true; }
      else if (d === 7) { f1 = "नरक चतुर्दशी"; f2 = "अभ्यंगस्नान"; isShubh = true; }
      else if (d === 8) { f1 = "लक्ष्मीपूजन (दिवाळी अमावस्या)"; f2 = "दर्श अमावस्या"; isHol = true; isAmav = true; isShubh = true; }
      else if (d === 9) { f1 = "बलिप्रतिपदा (दिवाळी पाडवा)"; f2 = "गोवर्धन पूजा"; isHol = true; isShubh = true; }
      else if (d === 10) { f1 = "भाऊबीज (यमद्वितीया)"; isHol = true; isShubh = true; }
      else if (d === 14) { f1 = "विनायक चतुर्थी"; f2 = "बालदिन"; isAmav = true; }
      else if (d === 20) { f1 = "प्रबोधिनी एकादशी (कार्तिकी)"; f2 = "चातुर्मास समाप्ती"; isEkad = true; isShubh = true; }
      else if (d === 21) { f1 = "तुळशी विवाह प्रारंभ"; isShubh = true; }
      else if (d === 24) { f1 = "त्रिपुरारी पौर्णिमा (देवदिवाळी)"; f2 = "गुरु नानक जयंती"; isPour = true; }
      else if (d === 27) { f1 = "संकष्ट चतुर्थी"; f2 = "चंद्रोदय ०८.५१"; isSank = true; }
      else if (d === 28) { f1 = "महात्मा फुले पुण्यतिथी"; }
      else if (d === 30) { f1 = "संत ज्ञानेश्वर महाराज संजीवन समाधी सोहळा"; }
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

// १३. कॅलेंडर ग्रिड रेंडर करणे
function renderCalendarGrid() {
  const container = document.getElementById("calendarDaysGrid");
  if (!container) return;
  container.innerHTML = "";

  const monthHeading = document.getElementById("currentMonthHeading");
  if (monthHeading) {
    monthHeading.innerHTML = `${MARATHI_MONTHS_NAMES[currentMonth - 1]} ${toMarathiDigits(currentYear)} <span class="text-sm font-normal text-slate-500">शके १९४८</span>`;
  }

  const monthDays = activeCalendarData.filter(d => d.month === currentMonth && d.year === currentYear);
  if (monthDays.length === 0) {
    container.innerHTML = `<div class="col-span-7 p-12 text-center text-slate-400">या महिन्याचा डेटा उपलब्ध नाही.</div>`;
    return;
  }

  const firstDayDt = new Date(currentYear, currentMonth - 1, 1);
  const startDayOfWeek = firstDayDt.getDay();

  // रिक्त सेल्स (महिन्यापूर्वीचे दिवस)
  for (let i = 0; i < startDayOfWeek; i++) {
    const emptyCell = document.createElement("div");
    emptyCell.className = "bg-slate-50 min-h-[95px] sm:min-h-[105px] border-b border-r border-slate-100";
    container.appendChild(emptyCell);
  }

  // चालू महिन्यातील सर्व दिवस सेल्स
  monthDays.forEach(day => {
    const cell = document.createElement("div");
    const isSun = day.dayOfWeekIndex === 1;
    const isRedNumber = isSun || day.isHoliday;

    let bgClass = "bg-white hover:bg-amber-50/60";
    if (day.isAmavasya) bgClass = "bg-slate-50/80 hover:bg-slate-100";
    else if (day.isPournima || day.isPurnima) bgClass = "bg-amber-50/40 hover:bg-amber-100/50";
    else if (day.isEkadashi) bgClass = "bg-orange-50/40 hover:bg-orange-100/50";
    else if (day.isSankashti) bgClass = "bg-rose-50/30 hover:bg-rose-100/40";

    cell.className = `${bgClass} min-h-[95px] sm:min-h-[105px] p-1.5 sm:p-2 flex flex-col justify-between cursor-pointer border-b border-r border-slate-200 transition relative group`;
    cell.onclick = () => openEditModal(day);

    // १. वरचा पट्टा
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
    if (day.isEkadashi) iconsRow.innerHTML += `<span title="एकादशी">🚩</span>`;
    if (day.isSankashti) iconsRow.innerHTML += `<span title="संकष्टी">🕉️</span>`;
    if (day.isPournima || day.isPurnima) iconsRow.innerHTML += `<span title="पौर्णिमा">🌕</span>`;
    if (day.isAmavasya) iconsRow.innerHTML += `<span title="अमावस्या">🌑</span>`;
    topRow.appendChild(iconsRow);

    cell.appendChild(topRow);

    // २. सण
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

    // ३. तळाशी तारीख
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

// १४. एडिट मोडल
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

  document.getElementById("inputMarathiMonth").value = day.marathiMonth || "";
  document.getElementById("inputTithi").value = day.tithi || "";
  document.getElementById("inputNakshatra").value = day.nakshatra || "";
  document.getElementById("inputYoga").value = day.yoga || "";
  document.getElementById("inputKarana").value = day.karana || "";
  document.getElementById("inputRashi").value = day.rashi || "";
  document.getElementById("inputSunrise").value = day.sunrise || "०६:४५";
  document.getElementById("inputSunset").value = day.sunset || "१८:३०";
  document.getElementById("inputMoonrise").value = day.moonrise || "";

  document.getElementById("editModal").classList.remove("hidden");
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

  selectedDayData.isHoliday = document.getElementById("checkIsHoliday").checked;
  selectedDayData.isShubhDiwas = document.getElementById("checkIsShubhDiwas").checked;
  selectedDayData.isEkadashi = document.getElementById("checkIsEkadashi").checked;
  selectedDayData.isSankashti = document.getElementById("checkIsSankashti").checked;
  const isPurnimaVal = document.getElementById("checkIsPournima").checked;
  selectedDayData.isPournima = isPurnimaVal;
  selectedDayData.isPurnima = isPurnimaVal;
  selectedDayData.isAmavasya = document.getElementById("checkIsAmavasya").checked;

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
  showAlert(`${toMarathiDigits(selectedDayData.day)} ${MARATHI_MONTHS_NAMES[selectedDayData.month - 1]} चे बदल जतन झाले आहेत!`, "green");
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

    showAlert(`✓ calendar_data_${currentYear}.enc यशस्वीरित्या डाऊनलोड झाली!`, "green");
  } catch (err) {
    console.error("Export error:", err);
    showAlert("एन्क्रिप्शन त्रुटी: " + err.message, "red");
  }
}

// १६. स्थानिक फाईल अपलोड (Import Local)
function setupFileInput() {
  let fileInput = document.getElementById("globalFileInput");
  if (!fileInput) {
    fileInput = document.createElement("input");
    fileInput.id = "globalFileInput";
    fileInput.type = "file";
    fileInput.accept = ".enc,.json";
    fileInput.style.display = "none";
    document.body.appendChild(fileInput);
  }

  const btnLoad = document.getElementById("btnLoadLocal");
  if (btnLoad) btnLoad.onclick = () => fileInput.click();

  fileInput.onchange = async (e) => {
    const file = e.target.files[0];
    if (!file) return;

    try {
      showAlert(`'${file.name}' लोड करत आहे...`, "blue");
      if (file.name.endsWith(".enc")) {
        const buffer = await file.arrayBuffer();
        const decryptedJson = await decryptPayload(buffer);
        activeCalendarData = JSON.parse(decryptedJson);
        showAlert(`✓ '${file.name}' यशस्वीरित्या डिक्रिप्ट झाली! (${activeCalendarData.length} दिवस)`, "green");
      } else {
        const text = await file.text();
        activeCalendarData = JSON.parse(text);
        showAlert(`✓ '${file.name}' JSON लोड झाली! (${activeCalendarData.length} दिवस)`, "green");
      }
      if (activeCalendarData.length > 0 && activeCalendarData[0].year) {
        currentYear = activeCalendarData[0].year;
        currentMonth = activeCalendarData[0].month || 11;
        updateYearButtonStyles();
      }
      setupMonthTabs();
      renderCalendarGrid();
    } catch (err) {
      console.error("Import error:", err);
      showAlert("फाईल वाचण्यात त्रुटी: " + err.message, "red");
    }
  };
}

// १७. महिना टॅब्स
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

function updateYearButtonStyles() {
  const btn2026 = document.getElementById("btnYear2026");
  const btn2027 = document.getElementById("btnYear2027");
  if (!btn2026 || !btn2027) return;

  if (currentYear === 2026) {
    btn2026.className = "px-4 py-1.5 text-sm font-bold rounded-lg bg-[#800000] text-white shadow-sm transition";
    btn2027.className = "px-4 py-1.5 text-sm font-bold rounded-lg text-slate-600 hover:text-slate-900 transition";
  } else {
    btn2027.className = "px-4 py-1.5 text-sm font-bold rounded-lg bg-[#800000] text-white shadow-sm transition";
    btn2026.className = "px-4 py-1.5 text-sm font-bold rounded-lg text-slate-600 hover:text-slate-900 transition";
  }
}

// १८. इव्हेंट लिसनर्स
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

  const btnSettings = document.getElementById("btnSettings");
  if (btnSettings) {
    btnSettings.onclick = () => {
      const modal = document.getElementById("settingsModal");
      if (modal) modal.classList.remove("hidden");
    };
  }

  // Token visibility toggle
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

  // Token Save button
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
      showAlert("✓ GitHub क्रेडेंशियल्स सुरक्षित सेव्ह झाले!", "green");
    };
  }

  const btn2026 = document.getElementById("btnYear2026");
  const btn2027 = document.getElementById("btnYear2027");

  if (btn2026) {
    btn2026.onclick = () => {
      currentYear = 2026;
      updateYearButtonStyles();
      activeCalendarData = generateSampleDaysForYear(2026);
      setupMonthTabs();
      renderCalendarGrid();
    };
  }

  if (btn2027) {
    btn2027.onclick = () => {
      currentYear = 2027;
      updateYearButtonStyles();
      activeCalendarData = generateSampleDaysForYear(2027);
      setupMonthTabs();
      renderCalendarGrid();
    };
  }

  const searchInput = document.getElementById("searchInput");
  if (searchInput) {
    searchInput.oninput = (e) => {
      const q = e.target.value.trim().toLowerCase();
      if (!q) {
        renderCalendarGrid();
        return;
      }
      const filtered = activeCalendarData.filter(d =>
        (d["festival 1"] || "").toLowerCase().includes(q) ||
        (d["festival 2"] || "").toLowerCase().includes(q) ||
        (d.tithi || "").toLowerCase().includes(q) ||
        String(d.day).includes(q) ||
        toMarathiDigits(d.day).includes(q)
      );
      if (filtered.length > 0) {
        currentMonth = filtered[0].month;
        currentYear = filtered[0].year;
        setupMonthTabs();
        renderCalendarGrid();
      }
    };
  }
}

// १९. ॲप इनिशिअलायझेशन
function initApp() {
  try {
    activeCalendarData = generateSampleDaysForYear(currentYear);
    setupMonthTabs();
    renderCalendarGrid();
    setupFileInput();
    setupEventListeners();

    // Saved Token restore
    const savedToken = localStorage.getItem("ved_github_token") || "";
    const savedRepo = localStorage.getItem("ved_github_repo") || "rushikesh143143/VedDindarshika";
    const savedBranch = localStorage.getItem("ved_github_branch") || "main";

    if (document.getElementById("inputGitHubToken")) document.getElementById("inputGitHubToken").value = savedToken;
    if (document.getElementById("inputRepoName")) document.getElementById("inputRepoName").value = savedRepo;
    if (document.getElementById("inputBranchName")) document.getElementById("inputBranchName").value = savedBranch;

    updateGitHubConnectionStatus();
    updateVersionAndFlagsUI();

    // Auto-fetch latest GitHub live version in background if token exists
    if (savedToken) {
      loadLiveDataFromGitHub().catch(e => console.warn("Background git fetch:", e));
    }

  } catch (err) {
    console.error("Dashboard init error:", err);
  }
  initCryptoKey().catch(e => console.warn(e));
}

if (document.readyState === "loading") {
  document.addEventListener("DOMContentLoaded", initApp);
} else {
  initApp();
}
