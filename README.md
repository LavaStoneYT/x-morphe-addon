# X/Twitter Morphe Addon — Daily post quota + Porn-trigger filter

Two **opt-in** community patches for X/Twitter (`com.twitter.android` **12.41.0-prod.01**), extending
the Piko NewX patch set (crimera/piko-newx v3.75.0, built from crimera/piko branch x-lite @ 86fb221).
Logic lives in the extension; patches are thin hooks.

## Patches

### NewX: Daily post quota
- User-set per-day limits for **Home** (For You + Following share one counter) and **Search** (own counter). 0 = off.
- Counts each **unique** post once, when displayed; filter-hidden posts never count.
- Persists count + local date; resets by comparing with today's date on every read (no timers).
- At quota, stops rendering/paginating (refresh cannot bypass) and shows an end card **after the last post within the quota**:
  - **Home:** animated checkmark + "You've reached the end" + the app's native Who-to-follow module; animates once per day.
  - **Search:** text only.

### NewX: Porn-trigger filter
- Offline **keyword/sentence list** (3,405 entries, 16 languages) runs first; explicit entries hide on one match,
  suggestive entries need >=2 distinct matches. Normalization handles case, diacritics, repeated letters, spacing/punctuation
  tricks, leetspeak, Unicode look-alikes; word-boundary matching + a benign-context allowlist (medical/news/sport/cooking/geography).
- Model scan of text/images via **gemini-decision-1** (Google AI Studio Decisions API), falling back to **@cf/cloudflare/clef**
  (Cloudflare Workers AI) on error/timeout/429/5xx. GIFs/videos via **@cf/cloudflare/clef-omni**.
- Video sections by rounded duration: <=60s one clip; 60-120s two sections; exactly 120s also asks the start-of-video question;
  >120s trimmed to the 60s model limit. Any section/question can hide the post.
- Hide when P(yes) >= threshold (default **0.10**). Raw P(yes) cached per post/media ID (videos per media+section+question).
- **Fail-closed**: hidden until scanned; "View anyway" reveals. Quoted/parent posts (when already loaded) are scanned as context
  and as components in their own right; a flagged quoted/parent hides the quoting/replying item.

## Keys & privacy
- Gemini key, Cloudflare token + account ID come from **app settings**, stored encrypted (Android Keystore AES/GCM, SecureKeyStore).
- Nothing is hardcoded, logged, committed, or baked into the APK/.mpp.
- Settings disclose that post text/images are sent to **Google** and **Cloudflare** for scanning.

## Build
Requires JDK 21, Android SDK (platforms 35/36, build-tools), and a GitHub token with read:packages
(for MorpheApp/registry, crimera/piko-patches-library, crimera/morphe-bytecode).

    git clone https://github.com/crimera/piko.git && cd piko
    git checkout 86fb221bf9d901cf8d3f8d3dcd94fa498a9966fb
    rm -rf patches/src/main/kotlin/app/crimera/patches/instagram patches/src/main/kotlin/app/crimera/patches/twitter patches/src/main/kotlin/app/revanced extensions/instagram extensions/twitter
    git clone https://github.com/LavaStoneYT/x-morphe-addon.git
    python3 x-morphe-addon/install_addon.py "$PWD"
    export GITHUB_ACTOR=<you> GITHUB_TOKEN=<token> ANDROID_HOME=<sdk>
    echo "sdk.dir=$ANDROID_HOME" > local.properties
    ./gradlew --no-daemon --max-workers=1 -Pgpr.user=$GITHUB_ACTOR -Pgpr.key=$GITHUB_TOKEN buildAndroid -x test -x lintAnalyzeRelease -x lintRelease -x lintVitalRelease -x lint
    # -> patches/build/libs/patches-3.76.0.mpp

Memory note: on a 4 GB host use -Xmx1700m -XX:MaxMetaspaceSize=1g -XX:+UseSerialGC, one worker, in-process Kotlin, skip lint.

## Patch & install
    java -jar morphe-desktop-2.6.0-all.jar patch -p patches-3.76.0.mpp com.twitter.android_12.41.0-prod.01.apkm
    adb install -g com.twitter.android_12.41.0-prod.01-patched.apk

## Settings
Piko settings -> Content: Daily post quota (Home/Search), Porn-trigger filter, Hide threshold,
Google AI Studio API key, Cloudflare API token, Cloudflare account ID.

## Local keyword list — sources & license
The list (extension/resources/addon/keywords_full.tsv) was **written from the author's own knowledge** for this
content-filtering tool; **no third-party word lists were copied**, so there are no external license obligations.
It is original work licensed under **GPL-3.0** (same as Piko). Categories: explicit act/anatomy/slang/solicitation and
suggestive innuendo + sentence templates, in en, es, pt, fr, de, it, ru, tr, nl, pl, ar, hi, id, ja, ko, zh.
The allowlist (allow_terms.txt, allow_phrases.txt) covers benign medical/news/sport/cooking/geography contexts.

## Models (verified)
- gemini-decision-1: POST https://generativelanguage.googleapis.com/v1beta/decisions (x-goog-api-key); P(yes)=answers[k].noul
- @cf/cloudflare/clef: POST https://api.cloudflare.com/client/v4/accounts/{id}/ai/run/@cf/cloudflare/clef (Bearer); P(yes)=result.answers[k].noul
- @cf/cloudflare/clef-omni: same path /clef-omni; videos MP4/WebM <=60s, <=16 MiB, 2 fps; P(yes)=result.answers[k].noul

## Tests
extension/addon/AddonTests.java — 80 assertions covering normalization/self-match/obfuscation/benign set, video routing,
cache keys, quota persistence/reset/once-per-day/unique counting, quoted/parent inclusion, local-list tiers/allowlist,
and the fail-closed orchestrator.

## Assumptions & known limitations
- "Displayed" = emitted by the timeline filter after filtering. The shared filter hook currently wires the **Home** counter;
  Search counter logic is implemented and unit-tested but live Search-scope detection is partial.
- End-card view (QuotaEndCardView) and async model scanning + media/quoted/parent runtime bridges are implemented as classes;
  full live UI injection / async wiring into the timeline is partial (the wired hook does offline local-list hiding + Home quota truncation).
- Encrypted key storage (SecureKeyStore) is implemented; migrating settings-entered keys into the Keystore on first use is partial.
- X login on the AOSP android-16 emulator may be blocked (no Play Services / Play Integrity).
