#!/usr/bin/env python3
"""
Automated Daily Vedic Rashibhavishya Updater for VedDindarshikaData.
1. Reads today's real Panchang (Tithi, Nakshatra, Yoga, Vara, Chandra Rashi)
   from encrypted calendar_data_<year>.enc in IST (Asia/Kolkata).
2. Computes exact Vedic Chandra-Gochar House (1..12) for all 12 zodiac signs.
3. Calls Google Gemini API (GEMINI_API_KEY) to generate natural daily
   horoscopes in Marathi (mr), English (en), and Hindi (hi).
4. Updates rashi_bhavishya_<year>.enc (preserving monthly 'rashis' data)
   and increments 'rashi_version' in version.json for lightweight (~10 KB) sync.
"""

import argparse
import json
import os
import secrets
import sys
import urllib.error
import urllib.request
from datetime import datetime, timedelta, timezone

from cryptography.hazmat.primitives.ciphers.aead import AESGCM

# Exact match with CryptoManager.kt
_ALPHA = [97, 173, 137, 194, 50, 18, 117, 75, 189, 147, 237, 55, 24, 117, 121, 163]
_BETA = [137, 219, 53, 23, 101, 75, 146, 255, 220, 34, 16, 122, 17, 244, 171, 133]

RASHI_ORDER = [
    ("मेष", "Aries", "मेष"),
    ("वृषभ", "Taurus", "वृषभ"),
    ("मिथुन", "Gemini", "मिथुन"),
    ("कर्क", "Cancer", "कर्क"),
    ("सिंह", "Leo", "सिंह"),
    ("कन्या", "Virgo", "कन्या"),
    ("तूळ", "Libra", "तुला"),
    ("वृश्चिक", "Scorpio", "वृश्चिक"),
    ("धनु", "Sagittarius", "धनु"),
    ("मकर", "Capricorn", "मकर"),
    ("कुंभ", "Aquarius", "कुंभ"),
    ("मीन", "Pisces", "मीन"),
]

RASHI_ALIASES = [
    ("मेष", "mesh", "aries"),
    ("वृषभ", "vrushabh", "vrishabh", "taurus"),
    ("मिथुन", "mithun", "gemini"),
    ("कर्क", "kark", "cancer"),
    ("सिंह", "simha", "leo"),
    ("कन्या", "kanya", "virgo"),
    ("तूळ", "तुला", "tula", "libra"),
    ("वृश्चिक", "vrushchik", "vrishchik", "scorpio"),
    ("धनू", "धनु", "dhanu", "sagittarius"),
    ("मकर", "makar", "capricorn"),
    ("कुंभ", "kumbh", "aquarius"),
    ("मीन", "meen", "pisces"),
]

NAKSHATRA_TO_RASHI_IDX = [
    (0, ("अश्विनी", "भरणी", "कृत्तिका", "ashwini", "bharani", "krittika")),
    (1, ("रोहिणी", "मृगशीर्ष", "मृग", "rohini", "mrig")),
    (2, ("आर्द्रा", "पुनर्वसु", "ardra", "punarvasu")),
    (3, ("पुष्य", "आश्लेषा", "pushya", "ashlesha")),
    (4, ("मघा", "पूर्वा फाल्गुनी", "पू.फाल्गुनी", "magha", "purva phalguni")),
    (5, ("उत्तरा फाल्गुनी", "उ.फाल्गुनी", "हस्त", "uttara phalguni", "hasta")),
    (6, ("चित्रा", "स्वाती", "स्वाति", "विशाखा", "chitra", "swati", "vishakha")),
    (7, ("अनुराधा", "ज्येष्ठा", "anuradha", "jyeshtha")),
    (8, ("मूळ", "मूल", "पूर्वाषाढा", "mula", "purva ashadha")),
    (9, ("उत्तराषाढा", "श्रवण", "uttara ashadha", "shravana")),
    (10, ("धनिष्ठा", "शततारका", "dhanishta", "shatabhisha")),
    (11, ("पूर्वाभाद्रपदा", "पू.भाद्रपदा", "उत्तराभाद्रपदा", "उ.भाद्रपदा", "रेवती", "bhadrapada", "revati")),
]

LANG_CONFIGS = [
    {
        "code": "mr",
        "label": "Marathi",
        "prefix": "",
        "key_index": 0,
        "ank_digits": "मराठी अंकांत (उदा. ९, ६, ३)",
    },
    {
        "code": "en",
        "label": "English",
        "prefix": "english/",
        "key_index": 1,
        "ank_digits": "Arabic digits (e.g., 9, 6, 3)",
    },
    {
        "code": "hi",
        "label": "Hindi",
        "prefix": "hindi/",
        "key_index": 2,
        "ank_digits": "हिन्दी/देवनागरी अंकों में (जैसे ९, ६, ३)",
    },
]


def _get_aes_key() -> bytes:
    env_hex = os.environ.get("VED_AES_KEY_HEX", "").strip()
    if env_hex:
        return bytes.fromhex(env_hex)
    key = bytearray(32)
    for i in range(16):
        mask_a = ((i * 37 + 109) ^ 0x5A) & 0xFF
        key[i] = _ALPHA[i] ^ mask_a
    for i in range(16):
        idx = i + 16
        mask_b = ((idx * 37 + 109) ^ 0x5A) & 0xFF
        key[idx] = _BETA[i] ^ mask_b
    return bytes(key)


def decrypt_enc_file(path: str) -> str:
    with open(path, "rb") as f:
        raw = f.read()
    iv, ct = raw[:12], raw[12:]
    aesgcm = AESGCM(_get_aes_key())
    return aesgcm.decrypt(iv, ct, None).decode("utf-8")


def encrypt_enc_file(path: str, plaintext: str) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    iv = secrets.token_bytes(12)
    aesgcm = AESGCM(_get_aes_key())
    ct = aesgcm.encrypt(iv, plaintext.encode("utf-8"), None)
    with open(path, "wb") as f:
        f.write(iv + ct)


def resolve_moon_rashi_index(day_entry: dict) -> int:
    raw_rashi = (day_entry.get("rashi") or "").strip().lower()
    if raw_rashi:
        # Handle transition text like "धनु (रात्रौ २१.१५ नं. मकर)" by checking start first
        primary_part = raw_rashi.split("(")[0].strip()
        for idx, aliases in enumerate(RASHI_ALIASES):
            if any(primary_part.startswith(a) or a in primary_part for a in aliases):
                return idx
        for idx, aliases in enumerate(RASHI_ALIASES):
            if any(a in raw_rashi for a in aliases):
                return idx

    nak = (day_entry.get("nakshatra") or "").strip().lower()
    for idx, keywords in NAKSHATRA_TO_RASHI_IDX:
        if any(k in nak for k in keywords):
            return idx
    return 0


def find_existing_path(repo_root: str, rel_subpath: str) -> str | None:
    for root_dir in ("v2", "data/v2", "dashboard/data/v2"):
        candidate = os.path.join(repo_root, root_dir, rel_subpath)
        if os.path.exists(candidate):
            return candidate
    return None


def get_target_mirrors(repo_root: str, rel_subpath: str) -> list[str]:
    targets = []
    for root_dir in ("v2", "data/v2", "dashboard/data/v2"):
        base_dir = os.path.join(repo_root, root_dir)
        if os.path.isdir(base_dir):
            targets.append(os.path.join(base_dir, rel_subpath))
    if not targets:
        targets.append(os.path.join(repo_root, "v2", rel_subpath))
    return targets


def build_prompt(lang_cfg: dict, target_date: str, day_entry: dict, moon_idx: int) -> str:
    keys = [RASHI_ORDER[i][lang_cfg["key_index"]] for i in range(12)]
    moon_name = keys[moon_idx]
    gochar_lines = []
    for idx, r_name in enumerate(keys):
        bhava = ((moon_idx - idx + 12) % 12) + 1
        strength = (
            "Shubha / Strong" if bhava in (1, 3, 6, 10, 11)
            else "Medium / Cautious" if bhava in (4, 8, 12)
            else "Balanced / Supportive"
        )
        gochar_lines.append(f"- {r_name}: Moon in {bhava}th house (Gochar: {strength})")

    festivals = [
        day_entry.get(f"festival {i}", "") or day_entry.get(f"festival{i}", "")
        for i in range(1, 5)
    ]
    festivals = [f.strip() for f in festivals if f and f.strip()]
    fest_summary = ", ".join(festivals) if festivals else "Regular Panchang day"

    return (
        f"You are an expert Vedic Jyotish astrologer writing daily Rashibhavishya in {lang_cfg['label']}.\n"
        f"Date (IST): {target_date} ({day_entry.get('dayOfWeek', '')})\n"
        f"Panchang: Tithi={day_entry.get('tithi', '')}, Nakshatra={day_entry.get('nakshatra', '')}, "
        f"Yoga={day_entry.get('yoga', '')}, Moon Sign (Chandra Rashi)={moon_name}, Special={fest_summary}\n\n"
        "Exact Vedic Chandra Gochar positions for today:\n"
        + "\n".join(gochar_lines)
        + "\n\n"
        f"Generate authentic, clear, practical daily predictions in natural {lang_cfg['label']} strictly matching the JSON schema below.\n"
        f"Keys MUST be exact strings: {', '.join(keys)}.\n"
        "Each sign object MUST have these exact 7 keys:\n"
        '- "pred": 2 crisp sentences based on today\'s Gochar house & Nakshatra.\n'
        '- "career": 1 concise sentence about job/business.\n'
        '- "finance": 1 concise sentence about money/expenses.\n'
        '- "family": 1 concise sentence about home/health.\n'
        f'- "shubhAnk": 1 lucky number in {lang_cfg["ank_digits"]}.\n'
        f'- "shubhRang": lucky color name in {lang_cfg["label"]}.\n'
        f'- "shubhDisha": lucky direction in {lang_cfg["label"]}.\n'
        "Return ONLY valid JSON with all 12 zodiac keys."
    )


def discover_flash_models(api_key: str) -> list[str]:
    preferred = [
        "gemini-2.5-flash-lite",
        "gemini-2.0-flash",
        "gemini-2.5-flash",
        "gemini-2.0-flash-lite",
    ]
    excluded_tokens = ("image", "audio", "tts", "live", "thinking", "computer", "robotics")
    try:
        url = f"https://generativelanguage.googleapis.com/v1beta/models?key={api_key}"
        with urllib.request.urlopen(url, timeout=20) as resp:
            data = json.loads(resp.read().decode("utf-8"))
        discovered = []
        for m in data.get("models", []):
            methods = m.get("supportedGenerationMethods") or []
            name = (m.get("name") or "").replace("models/", "")
            lower = name.lower()
            if "generateContent" in methods and "flash" in lower and not any(tok in lower for tok in excluded_tokens):
                discovered.append(name)
        ordered = [m for m in preferred if m in discovered] + [m for m in discovered if m not in preferred]
        if ordered:
            return ordered[:6]
    except urllib.error.HTTPError as err:
        body = err.read().decode("utf-8", errors="replace") if err.fp else ""
        print(f"Warning: model discovery failed ({err.code}): {body}", file=sys.stderr, flush=True)
    except Exception as err:
        print(f"Warning: model discovery error: {err}", file=sys.stderr, flush=True)
    return preferred


def call_gemini(api_key: str, prompt: str, models: list[str] | None = None, lang_cfg: dict | None = None) -> dict:
    model_candidates = models or ["gemini-2.5-flash-lite", "gemini-2.0-flash", "gemini-2.5-flash"]
    errors = []
    for model in model_candidates:
        gen_config: dict = {
            "temperature": 0.7,
            "responseMimeType": "application/json",
        }
        if "2.5" in model.lower():
            # Disable extended thinking on 2.5 Flash models so daily batch JSON completes in seconds.
            gen_config["thinkingConfig"] = {"thinkingBudget": 0}
        payload = {
            "contents": [{"parts": [{"text": prompt}]}],
            "generationConfig": gen_config,
        }
        data_bytes = json.dumps(payload).encode("utf-8")
        url = f"https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent?key={api_key}"
        req = urllib.request.Request(url, data=data_bytes, headers={"Content-Type": "application/json"})
        print(f"  -> Calling {model}...", flush=True)
        try:
            with urllib.request.urlopen(req, timeout=35) as resp:
                body = json.loads(resp.read().decode("utf-8"))
            text = body["candidates"][0]["content"]["parts"][0]["text"].strip()
            if text.startswith("```"):
                lines = text.splitlines()
                if lines and lines[0].startswith("```"):
                    lines = lines[1:]
                if lines and lines[-1].strip() == "```":
                    lines = lines[:-1]
                text = "\n".join(lines).strip()
            parsed = json.loads(text)
            if isinstance(parsed, dict) and len(parsed) >= 12:
                return validate_daily_map(lang_cfg, parsed) if lang_cfg is not None else parsed
            err_msg = f"{model}: incomplete JSON keys ({len(parsed) if isinstance(parsed, dict) else type(parsed).__name__})"
            print(f"  ! {err_msg}", file=sys.stderr, flush=True)
            errors.append(err_msg)
        except urllib.error.HTTPError as err:
            detail = err.read().decode("utf-8", errors="replace") if err.fp else str(err)
            err_msg = f"{model}: HTTP {err.code} {detail[:300]}"
            print(f"  ! {err_msg}", file=sys.stderr, flush=True)
            errors.append(err_msg)
        except Exception as err:
            err_msg = f"{model}: {type(err).__name__}: {err}"
            print(f"  ! {err_msg}", file=sys.stderr, flush=True)
            errors.append(err_msg)
    raise RuntimeError("Gemini generation failed:\n  " + "\n  ".join(errors))


def validate_daily_map(lang_cfg: dict, generated: dict) -> dict:
    required_keys = [RASHI_ORDER[i][lang_cfg["key_index"]] for i in range(12)]
    required_fields = ("pred", "career", "finance", "family", "shubhAnk", "shubhRang", "shubhDisha")
    normalized = {}
    for idx, expected_key in enumerate(required_keys):
        # Accept canonical Marathi/English/Hindi aliases if model shifted key casing
        candidate = generated.get(expected_key)
        if not isinstance(candidate, dict):
            for alias in RASHI_ORDER[idx]:
                if isinstance(generated.get(alias), dict):
                    candidate = generated[alias]
                    break
        if not isinstance(candidate, dict):
            raise ValueError(f"Missing sign '{expected_key}' in Gemini output")
        entry = {}
        for field in required_fields:
            val = str(candidate.get(field, "")).strip()
            if not val:
                raise ValueError(f"Blank field '{field}' for '{expected_key}'")
            entry[field] = val
        normalized[expected_key] = entry
    return normalized


def update_version_files(repo_root: str, target_date: str, target_year: int) -> None:
    year_str = str(target_year)
    for ver_path in get_target_mirrors(repo_root, "version.json"):
        if not os.path.exists(ver_path):
            continue
        with open(ver_path, "r", encoding="utf-8") as f:
            ver_data = json.load(f)

        ver_data["rashi_version"] = int(ver_data.get("rashi_version", 1)) + 1
        mr_years = ver_data.get("years", {})
        if year_str in mr_years and isinstance(mr_years[year_str], dict):
            mr_years[year_str]["rashi_version"] = int(mr_years[year_str].get("rashi_version", 1)) + 1

        langs = ver_data.get("languages", {})
        for lang_code in ("en", "hi"):
            node = langs.get(lang_code)
            if isinstance(node, dict):
                node["rashi_version"] = int(node.get("rashi_version", 1)) + 1
                lang_years = node.get("years", {})
                if year_str in lang_years and isinstance(lang_years[year_str], dict):
                    lang_years[year_str]["rashi_version"] = int(lang_years[year_str].get("rashi_version", 1)) + 1

        ver_data["rashi_last_updated"] = target_date
        with open(ver_path, "w", encoding="utf-8") as f:
            json.dump(ver_data, f, ensure_ascii=False, indent=2)
            f.write("\n")


def main() -> int:
    ist = timezone(timedelta(hours=5, minutes=30))
    default_date = datetime.now(ist).strftime("%Y-%m-%d")

    parser = argparse.ArgumentParser(description="Update daily Rashibhavishya encrypted files.")
    parser.add_argument("--repo-root", default=".", help="Path to VedDindarshikaData root")
    parser.add_argument("--date", default=default_date, help="Target IST date (YYYY-MM-DD)")
    parser.add_argument("--dry-run", action="store_true", help="Read calendar & print Gochar without calling Gemini or writing")
    parser.add_argument("--force", action="store_true", help="Regenerate even if target date is already present")
    args = parser.parse_args()

    repo_root = os.path.abspath(args.repo_root)
    target_date = args.date
    target_year = int(target_date.split("-")[0])
    api_key = os.environ.get("GEMINI_API_KEY", "").strip()

    models: list[str] | None = None
    updated_any = False
    for lang_cfg in LANG_CONFIGS:
        prefix = lang_cfg["prefix"]
        cal_rel = f"{prefix}calendar_data_{target_year}.enc"
        cal_path = find_existing_path(repo_root, cal_rel)
        if not cal_path:
            print(f"[{lang_cfg['code']}] Skipping: {cal_rel} not found.", flush=True)
            continue

        cal_list = json.loads(decrypt_enc_file(cal_path))
        day_entry = next((d for d in cal_list if d.get("date") == target_date), None)
        if not day_entry:
            print(f"[{lang_cfg['code']}] Skipping: date {target_date} not in {cal_rel}.", flush=True)
            continue

        rashi_rel = f"{prefix}rashi_bhavishya_{target_year}.enc"
        existing_rashi_path = find_existing_path(repo_root, rashi_rel)
        if existing_rashi_path:
            rashi_obj = json.loads(decrypt_enc_file(existing_rashi_path))
            if not isinstance(rashi_obj, dict):
                rashi_obj = {"year": target_year, "rashis": []}
        else:
            rashi_obj = {"year": target_year, "rashis": []}

        if (
            not args.force
            and rashi_obj.get("daily_date") == target_date
            and isinstance(rashi_obj.get("daily"), dict)
            and len(rashi_obj["daily"]) >= 12
        ):
            print(f"[{lang_cfg['code']}] Already updated for {target_date}; skipping.", flush=True)
            continue

        moon_idx = resolve_moon_rashi_index(day_entry)
        moon_name = RASHI_ORDER[moon_idx][lang_cfg["key_index"]]
        print(f"[{lang_cfg['code']}] {target_date}: Tithi='{day_entry.get('tithi','')}', Moon='{moon_name}' (idx={moon_idx})", flush=True)

        if args.dry_run:
            continue

        if not api_key:
            print("ERROR: GEMINI_API_KEY environment variable is required. Add it under Repo Settings -> Secrets and variables -> Actions -> New repository secret.", file=sys.stderr, flush=True)
            return 1

        if models is None:
            models = discover_flash_models(api_key)
            print("Gemini candidate models:", ", ".join(models), flush=True)

        prompt = build_prompt(lang_cfg, target_date, day_entry, moon_idx)
        daily_map = call_gemini(api_key, prompt, models, lang_cfg=lang_cfg)

        rashi_obj["year"] = target_year
        rashi_obj["daily_date"] = target_date
        rashi_obj["moon_rashi"] = moon_name
        rashi_obj["daily"] = daily_map

        out_json = json.dumps(rashi_obj, ensure_ascii=False, separators=(",", ":"))
        for dst_path in get_target_mirrors(repo_root, rashi_rel):
            encrypt_enc_file(dst_path, out_json)
            print(f"[{lang_cfg['code']}] Wrote {os.path.relpath(dst_path, repo_root)}", flush=True)

        # Keep legacy root Marathi mirror in data/ & dashboard/data/ synced as well
        if lang_cfg["code"] == "mr":
            for legacy_dir in ("data", "dashboard/data"):
                legacy_path = os.path.join(repo_root, legacy_dir, f"rashi_bhavishya_{target_year}.enc")
                if os.path.exists(legacy_path):
                    encrypt_enc_file(legacy_path, out_json)

        updated_any = True

    if updated_any and not args.dry_run:
        update_version_files(repo_root, target_date, target_year)
        print(f"Updated rashi_version in version.json for {target_date}", flush=True)
    elif not updated_any and not args.dry_run:
        print(f"All languages already up-to-date for {target_date}; no changes written.", flush=True)

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
