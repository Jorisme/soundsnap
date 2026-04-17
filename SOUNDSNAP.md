# SoundSnap v4 — Complete Android Blueprint (Revised Round 3)

---

## 1. Project Overview (Expanded)

### Concept & Positioning

**Product Name:** SoundSnap  
**Tagline:** "The AI DJ for Every Moment"  
**Platform:** Android (API 26–36, minimum SDK 26, target SDK 36)  
**Language:** Kotlin with Jetpack Compose  
**Target Release:** Q3 2026  
**Status:** Revised (Round 3 consensus applied)  

SoundSnap is a real-time, context-aware conversation soundboard application that transforms casual social moments into entertainment opportunities. The app uses advanced on-device machine learning and natural language processing to listen to user conversations, understand conversational context in real-time, and suggest perfectly-matched audio clips (music fragments, movie quotes, sound effects, viral audio memes) that users can play with a single tap.

Unlike traditional soundboard apps that require users to manually search for and select sounds, SoundSnap operates as a proactive "AI DJ" that anticipates what audio would complement the current conversation. By analyzing speech-to-text transcripts in real-time, extracting semantic meaning, and matching against a curated audio library using both keyword tags and semantic embeddings, SoundSnap eliminates the friction of traditional soundboards while creating moments of delight when the app's suggestion is exactly what the moment needed.

**Core Loop (User Experience):**
1. User grants microphone permission and taps "Start Recording" on Home screen
2. Audio stream captured from device microphone, processed on-device via ML Kit
3. Speech-to-text converts audio to text transcripts (~2 second batches)
4. NLP engine analyzes transcripts for keywords, named entities, sentiment, and topics
5. Semantic search engine matches transcript context against audio library metadata
6. Top 3–5 matching audio clips displayed as compact cards with metadata
7. User taps card to instantly play audio with visual feedback (waveform animation)
8. Optional: User can bookmark as favorite, rate suggestion (thumbs up/down), or ignore
9. Suggestions update continuously as conversation evolves (every 2–4 seconds)
10. User can stop recording and session is saved with metadata for later review

**Key Differentiator:** Automatic, zero-friction, AI-driven context-aware suggestions that work entirely on-device, eliminating manual search workflows and creating spontaneous moments of joy when the app's suggestion is perfectly timed to the conversation.

---

### Target Audience & User Personas

#### Primary Personas

**Persona 1: Social Butterfly (Ages 18–28)**
- **Motivation:** Maximize fun and engagement in social gatherings with friends
- **Behavior:** Active in group settings (parties, hangouts, game nights), loves making friends laugh
- **Tech Savvy:** High; comfortable with new apps, expects polished UX, values speed
- **Pain Point:** Silence during conversations, awkward moments, wanting to break tension with humor
- **How SoundSnap Helps:** Instant comedy sound effects and viral audio memes suggest themselves; user looks like a genius with perfectly-timed audio
- **Usage:** 3–5 sessions/week, avg 10–15 min per session, heavy use at social events

**Persona 2: Content Creator / Streamer (Ages 20–35)**
- **Motivation:** Enhance stream/video content with engaging audio for audience entertainment
- **Behavior:** Records gaming sessions, vlogs, or stream commentary; seeks unique, contextual audio
- **Tech Savvy:** Very high; comfortable with advanced settings, expects reliability
- **Pain Point:** Finding and inserting audio quickly during live streams without breaking flow
- **How SoundSnap Helps:** Real-time suggestion engine provides on-brand audio instantly; can record segments and export for content
- **Usage:** Daily, 30+ min/session during stream times; export feature critical

**Persona 3: Casual User (Ages 25–45)**
- **Motivation:** Light entertainment, occasional laughs with family or friends
- **Behavior:** Uses app during casual hangouts, family dinners, car rides
- **Tech Savvy:** Medium; prefers simple, intuitive UX without complex settings
- **Pain Point:** Not sure what audio would fit; doesn't have time to search
- **How SoundSnap Helps:** App suggests for them; automatic discovery of fun sounds
- **Usage:** 1–3 sessions/week, avg 5–10 min per session, mostly evenings/weekends

#### Secondary Personas

**Persona 4: Accessibility-First User (Ages 30–70)**
- **Motivation:** Entertainment accessible to them despite hearing loss or other accessibility needs
- **Behavior:** Uses high contrast mode, larger text, screen reader (TalkBack)
- **Tech Savvy:** Variable; expects WCAG AA compliance and clear navigation
- **Pain Point:** Many soundboard apps not accessible; poor audio descriptions
- **How SoundSnap Helps:** Full WCAG 2.2 AA compliance, TalkBack support, contentDescriptions in Dutch and English
- **Usage:** Variable, depends on context; accessibility features are non-negotiable

**Persona 5: Dutch-Market Early Adopter (Ages 18–40)**
- **Motivation:** Wants app in their native language (Dutch), supports local tech
- **Behavior:** Active in Dutch tech communities, willing to give feedback
- **Tech Savvy:** High to very high
- **Pain Point:** Most apps are English-only; localization is poor or machine-translated
- **How SoundSnap Helps:** Professional Dutch translation, Dutch date/time formatting, culturally-relevant content suggestions
- **Usage:** Early testing phase, provides valuable feedback

---

### Five Core Unique Selling Propositions (USPs)

**USP 1: Real-Time Context Awareness**
SoundSnap is the only soundboard app that *understands conversation context* in real-time. Rather than requiring users to manually type keywords, the app listens, analyzes, and suggests. This is uniquely valuable because it requires no interruption to the conversation and removes the mental burden of "What sound would be funny here?"

**USP 2: Hybrid Semantic + Keyword Matching**
The matching engine combines exact keyword tags (for precision) with semantic embedding similarity (for nuance and discovery). A user says "heartbroken" and gets sad music, but also movie quotes about loss, breakup memes, and metaphorical songs about sadness. Competitors use only tag-based search, missing this "happy accident" discovery.

**USP 3: 100% On-Device Processing**
All audio processing, speech-to-text, and context analysis happens locally on the device. Raw audio is never stored or transmitted. This is a critical privacy advantage over cloud-based competitors and a legal advantage (no GDPR upload concerns for audio data).

**USP 4: Curated, High-Quality Audio Library**
SoundSnap launches with 300–500 hand-picked, royalty-free audio clips across 4 categories (Music Fragments, Movie Quotes, Sound Effects, Memes). Each clip is tagged for quick discovery, has an embedding vector for semantic search, and is verified for copyright clearance. Competitors often ship with generic or inconsistently-quality libraries.

**USP 5: Seamless Integration with Social Moments**
The app is designed for social contexts—not professional transcription, not corporate use. UI, copy, audio suggestions, and documentation are all tailored to maximizing fun and engagement in casual social settings. This focus creates a cohesive, delightful experience that general-purpose apps can't match.

---

### Platform Scope Details

**Supported Platforms:**
- Android only (v1.0); iOS planned for v1.5+
- Minimum SDK: 26 (Android 8.0, released 2017; ensures 99%+ device coverage in Netherlands + global)
- Target SDK: 36 (Android 15, released Q4 2025; ensures compatibility with latest Play Store policies)
- Device Types: Phone (primary) and Tablet (landscape layout optimized)
- Orientation: Portrait (primary), Landscape (secondary, for tablets and streaming use cases)
- Screen Sizes: 4.5" to 6.5" phones (primary), 7"+ tablets (secondary)
- Processor: ARM (all modern Android devices)
- RAM Requirement: ≥2 GB (modern devices all meet this; older budget devices may struggle but still function)
- Storage: ~100 MB available (50 MB for app + library, 50 MB buffer for recordings/cache)

**Supported Languages:**
- Dutch (nl-NL) — primary for v1.0 market entry (Netherlands)
- English (en-US) — secondary for global distribution and international users in Netherlands
- Future: German, French planned for v1.5+

---

### Five Primary Success Metrics & Targets

**Metric 1: Daily Active Users (DAU) / Monthly Active Users (MAU)**
- **Target:** 50K DAU, 200K MAU within 6 months of launch (post-launch, not pre-launch)
- **Why It Matters:** Indicates sustained engagement and market traction
- **Measurement:** Firebase Analytics, cohort retention analysis
- **Threshold for Success:** ≥50K DAU = healthy social app; <20K DAU = app needs pivot or sunset

**Metric 2: Session Engagement (Avg Session Duration & Frequency)**
- **Target:** 12 min avg session duration, ≥3 sessions/week per active user
- **Why It Matters:** Shows users find value and return regularly (not one-time install)
- **Measurement:** Firebase Analytics event tracking (session_start, session_end)
- **Threshold for Success:** >10 min, >2 sessions/week = strong engagement; <5 min, <1 session/week = retention problem

**Metric 3: Suggestion Adoption Rate (% of suggestions played / % of suggestions shown)**
- **Target:** ≥50% of displayed suggestions played by user within 10 seconds
- **Why It Matters:** Validates that suggestions are relevant and contextually appropriate
- **Measurement:** Custom event tracking (suggestion_displayed, suggestion_played)
- **Threshold for Success:** >50% = matching algorithm working; <30% = algorithm needs tuning

**Metric 4: Net Promoter Score (NPS) & User Satisfaction**
- **Target:** NPS ≥7/10 within 3 months of launch
- **Why It Matters:** Indicates product-market fit and word-of-mouth potential
- **Measurement:** In-app survey (brief), Play Store reviews, sentiment analysis
- **Threshold for Success:** NPS ≥7 = users willing to recommend; <5 = fundamental product issues

**Metric 5: Crash Rate & Stability**
- **Target:** <0.05% crash rate (fewer than 5 crashes per 10,000 sessions)
- **Why It Matters:** Bad crashes destroy trust and lead to uninstalls; stability is non-negotiable
- **Measurement:** Firebase Crashlytics dashboard, monitored daily
- **Threshold for Success:** <0.1% = production-ready; >0.5% = critical hotfix needed

---

### Five Value Propositions

**Value 1: Entertainment & Social Fun**
"SoundSnap makes every conversation more entertaining. Perfect audio suggestions arrive automatically, turning ordinary moments into laugh-out-loud memories. No manual search, no interruptions—just perfectly-timed sounds."

**Value 2: Zero-Friction Soundboard**
"Forget manually scrolling through thousands of sounds. SoundSnap understands what your conversation needs and suggests it instantly. Tap once to play. That's it."

**Value 3: Privacy & Trust**
"Your conversations stay on your phone. We never record, store, or upload raw audio. On-device processing means your privacy is protected and the app works completely offline after the initial library download."

**Value 4: Discovery & Delight**
"Discover audio clips you never knew existed. Our semantic search engine suggests not just exact matches, but contextually-relevant sounds you wouldn't have thought to search for. Surprise yourself."

**Value 5: Community & Connection**
"More laughter, better memories, stronger friendships. SoundSnap is designed to amplify joy in group settings. Share favorite clips, rate suggestions, and build a library of moments that make your friend group laugh."

---

### Five Key Technical Challenges & Mitigation Approaches

**Challenge 1: ML Kit Speech-to-Text Latency (>3 seconds)**
- **Risk:** If transcript appears >3 sec after speech, suggestions feel disconnected from conversation and contextually irrelevant
- **Mitigation Approach:**
  - Batch processing: accumulate 2-second audio windows and process in parallel
  - Implement lightweight fallback STT (offline model, lower accuracy, for when ML Kit lags)
  - Measure latency in Crashlytics/Timber logs; if consistently >3 sec, reduce batch window to 1.5 sec
  - A/B test: compare user engagement for 2-sec vs 1-sec batches; choose based on data
  - **Owner:** ML Lead | **Timeline:** Validate during integration phase (week 8–10)

**Challenge 2: Semantic Matching Quality (Poor Suggestions)**
- **Risk:** Suggestions are irrelevant, off-topic, or offensive; users disable suggestions or uninstall app
- **Mitigation Approach:**
  - Pre-launch: manually review top 50 most-common conversation phrases (from Dutch movie/TV scripts) and verify suggestion quality
  - Implement user rating system (thumbs up/down); collect feedback for offline model retraining (v1.1)
  - Monitor suggestion_played rate; if <40%, trigger alert for model tuning
  - Tag weighting strategy: adjust tag_weight from 0.4 to 0.6 if too many irrelevant tag matches; semantic_weight up to 0.7 if users prefer discovery
  - **Owner:** Product + ML Lead | **Timeline:** QA phase (week 12–14), ongoing monitoring post-launch

**Challenge 3: Battery Drain (>15% per hour)**
- **Risk:** Users get irritated if app drains battery during a 2-hour party; they uninstall or disable permissions
- **Mitigation Approach:**
  - Profile continuously during dev: use Android Profiler (Memory, CPU, Battery) during 30-min recording sessions
  - Optimize mic sampling rate: use 16 kHz (instead of 44.1 kHz) for ML Kit; acceptable quality for speech
  - Batch processing: accumulate 2-sec audio windows instead of streaming; reduce wakeups and network/ML calls
  - Implement "eco mode" setting (P2): lower suggestion frequency (every 5 sec instead of 2 sec)
  - Lazy-load audio embeddings: load only clips from current library subset into memory
  - **Test:** 2-hour continuous recording session on Pixel 6a, measure battery %; target ≤15%/hr
  - **Owner:** Android Lead + QA | **Timeline:** Integration phase (week 10–12)

**Challenge 4: Audio Library Size / Compression Limits**
- **Risk:** Core library exceeds 150 MB; app too large for users on limited storage; download fails for slow networks
- **Mitigation Approach:**
  - Compress all audio to OGG Vorbis 128 kbps mono (~250 KB per 30-sec clip); format widely supported by Android MediaPlayer
  - Pre-load only top 50 most-popular clips (~15 MB); download remaining 300+ clips in background
  - Offer "Continue with cached subset" button during onboarding (see Section 3.5, Step 3): allow users to proceed immediately, full library downloads async
  - Monitor download success rate; if >10% failures, implement pause/resume via DownloadManager
  - **Owner:** Backend + Android Lead | **Timeline:** Content curation phase (week 4–6)

**Challenge 5: Dutch Market Adoption & Localization Quality**
- **Risk:** Machine translation of UI strings is awkward; professional Dutch translation is expensive; poor localization kills appeal in Dutch market
- **Mitigation Approach:**
  - Hire professional Dutch (nl-NL) translator from translation agency (not Google Translate); budget €2000–4000 for 300+ strings
  - Test Dutch UI with native Dutch speakers (QA team, beta testers); verify idioms and tone consistency
  - Implement proper Dutch formatting: dd-MM-yyyy dates, 24-hour time, comma decimal separator (€1,99 not $1.99)
  - Create localization checklist (Section 3.7) with examples of "good vs bad Dutch"
  - Post-launch: monitor Play Store reviews for localization complaints; issue hotfix within 48 hours
  - **Owner:** Product + Localization Lead | **Timeline:** Before beta launch (week 14–16)

---

### Competitive Differentiation Analysis

**Competitive Landscape (Existing Soundboard Apps):**

| App | Strengths | Weaknesses | How SoundSnap Differentiates |
|-----|-----------|-----------|---|
| **Instant Buttons** (50M+ downloads) | Large library (10K+ sounds), cloud sync, social sharing | Manual search only; no context awareness; cloud-dependent; privacy concerns | SoundSnap's automatic context-aware suggestions eliminate manual search entirely |
| **Custom Soundboard** (5M+ downloads) | User-uploadable sounds, customizable; local storage | No AI assistance; requires user curation; poor search UX; no suggestion engine | Automated semantic matching vs manual categorization |
| **Soundify** (small indie) | Clean UI, good category filters | Only tag-based search; no embeddings; small library; no mobile optimization | Hybrid semantic + keyword; on-device processing; multimodal matching |
| **Zedge** (general-purpose ringtone app) | Massive library (1M+ sounds) | Not designed for soundboard use; bloated with ads; no context analysis | Purpose-built for social soundboarding; privacy-first |

**SoundSnap's Unique Advantages:**

1. **Automatic Contextual Suggestions (Not Manual):** Only SoundSnap listens and suggests. All competitors require user to type keyword. This is THE killer differentiator.

2. **On-Device Privacy:** Google's Instant Buttons uploads data; SoundSnap does not. This matters for GDPR-conscious EU users and privacy-conscious users globally.

3. **Semantic + Keyword Hybrid:** Instant Buttons and Zedge use only keyword tags. SoundSnap's embedding-based semantic search enables "serendipitous discovery" (user says "heartbroken" → app suggests melancholy songs, breakup memes, sad movie quotes). This creates "wow, how did it know" moments competitors can't.

4. **Dutch Localization & Compliance:** Most apps ignore GDPR and Dutch market specifics. SoundSnap is built for Dutch users first (professional translation, Dutch privacy policy, local data retention laws). Early market advantage in Netherlands before competitors localize.

5. **Quality > Quantity:** 300–500 carefully-curated clips beats Zedge's 1M generic sounds. Each SoundSnap clip is hand-tagged, semantically encoded, and copyright-verified. Users trust quality over noise.

6. **Social-First UX:** Designed for parties and social moments, not professional transcription. Copy, categories, and features all optimized for fun, not work.

---

### Ethical Considerations

**Microphone Privacy**
- **Challenge:** Users may feel uncomfortable being "listened to" by app
- **Mitigation:** 
  - Clear onboarding: "SoundSnap listens to your conversations via microphone to suggest sounds. Raw audio is NEVER stored or uploaded to cloud. All processing happens on your phone."
  - Visible recording indicator (pulsing mic icon) whenever app is recording; user has full control (Start/Stop buttons)
  - Settings option: "Show recording status in notification bar" (always visible, user can't hide)
  - Privacy policy (Dutch + English) explicitly states: "Raw audio not stored, not transmitted, not shared"
  - Annual transparency report: publish how much audio processed, how many sessions recorded (aggregate, no PII)

**Content Moderation & Offensive Audio**
- **Challenge:** Audio library may contain offensive language, hate speech, or inappropriate content
- **Mitigation:**
  - Human review of all 300–500 audio clips before launch; use internal + external reviewers
  - Create content filtering toggle in Settings: "Filter explicit content" (default ON for new users)
  - Tag system: every clip tagged with content warnings (language, adult humor, violence, etc.)
  - User reporting: "Report clip as offensive" button on suggestion cards and detail screens; log reports
  - Post-launch moderation: review reported clips within 24 hours; remove if consensus is to ban
  - Avoid: auto-removal based on keyword filter (brittle); instead use human review
  - **Owner:** Product + Content Lead | **Timeline:** Curation phase (week 4–8)

**Copyright & Licensing**
- **Challenge:** Audio industry highly regulated; using copyrighted music without license = lawsuits
- **Mitigation:**
  - Every clip must be either:
    - Royalty-free (purchased from Epidemic Sound, Artlist, or similar; includes commercial license)
    - Creative Commons (CC0, CC-BY, CC-BY-SA with proper attribution)
    - Original (user-created or licensed from independent artists)
  - Legal review before launch: have lawyer review all 300+ clip licenses; verify commercial use is permitted for in-app distribution
  - In-app attribution: if CC-BY clip is played, show attribution in "Now Playing" screen (e.g., "Music by Artist Name")
  - Avoid: copyrighted music (Beatles, Adele, etc.); cost is prohibitive and legal risk is too high
  - **Owner:** Legal + Content Lead | **Timeline:** Before content finalization (week 8–12)

**Data Retention & User Privacy (GDPR/AVG)**
- **Challenge:** EU GDPR + Dutch AVG require explicit user consent and deletion rights
- **Mitigation:**
  - Explicit consent checkbox in onboarding: "Store my session transcripts and playback history for 90 days" (unchecked by default)
  - User must opt-in; default is minimal data collection
  - Clear data retention policy: transcripts auto-deleted after 90 days, playback history after 1 year
  - Settings > Privacy: show estimated data storage, offer manual deletion anytime
  - Allow data export as JSON (GDPR data portability right)
  - Annual audit: verify data deletion jobs run correctly (test in QA environment)
  - **Owner:** Privacy Lead + Legal | **Timeline:** Before launch (week 14+)

---
---

## 2. Product Scope

### In Scope (v1.0)
- Real-time speech-to-text (on-device, ML Kit, Dutch + English)
- NLP context engine (keyword extraction, entity recognition, sentiment analysis)
- Audio library: 300–500 royalty-free/CC fragments (music, quotes, SFX, memes)
- Suggestion card UI with 1-tap playback + audio visualization
- Local playback with system audio controls
- Favorite/bookmark system
- Simple suggestion rating (thumbs up/down for future ML tuning)
- Settings: language, recording sensitivity, playback volume
- Privacy-first architecture: no raw audio storage, processing on-device
- Onboarding flow (permissions, tutorial, library init)
- Analytics: basic event tracking (privacy-respecting)
- Works offline after initial library download
<!-- addressed: C-4-011 -->

### Out of Scope (v1.0)
- iOS version
- Spotify/Apple Music integration
- Community uploads and moderation
- Group mode / multi-device sync
- Floating bubble/overlay UI
- Cloud-based speech recognition
- Ad integration or monetization
- Advanced ML model personalization
- Voice synthesis / TTS
- Streaming music services
- Real-time transcription display to user
- Multi-language switching (single per session)

### Assumptions
- Users have Android 8.0+ (API 26+) devices with functional microphones
- Network available for initial library download (~50–100 MB)
- Users grant RECORD_AUDIO permission willingly
- Audio clips are 3–30 seconds long
- User interactions are casual/social (not professional transcription)
- No enterprise/B2B use cases in v1

### Open Questions (To Resolve in Design Phase)
1. Should library be fully bundled or partially downloaded on first run?
2. How many suggestion cards per context window (3, 5, or 10)?
<!-- addressed: C-4-009 -->
3. Batch processing (2-second windows) or streaming transcript analysis?
4. Should "smart pause" logic detect silence and stop recording automatically?
5. How to handle offensive/inappropriate suggestions from library?
6. Explicit filtering toggle for sensitive content?

---
---

## 3. User Experience

### 3.1 User Journeys

<\!-- addressed: C-2-008 -->

#### Journey 1: Social Hangout (Baseline)
```
User opens app → Sees recording button (idle state)
  → Taps "Start Recording"
  → App requests microphone permission (if first time)
  → Recording indicator shows with timestamp
  → Friends talking in background
  → App shows 3 suggestion cards after ~2–4 seconds
  → User taps card → Audio plays, visual feedback (waveform animation)
  → Friends react ("That's perfect!")
  → User hits thumbs-up to rate suggestion
  → User taps next suggestion or waits for new ones
  → Taps "Stop Recording" after 5 minutes
  → Session archived in history, favorites saved
```

#### Journey 2: Quick Sound Insertion

<\!-- addressed: C-1-010 -->

```
User on Home recording active
  → Friend says something specific (needs exact sound)
  → User taps Search FAB → SearchScreen opens as overlay/modal
<!-- addressed: C-4-016 -->
  → User types keyword (e.g., "airhorn") or selects category chip
  → Results appear below search bar (vertical scroll)
  → User taps result → SearchScreen dismisses, audio plays immediately
  → Friends react
  → User can return to recording and auto-suggestions
```
**Navigation:** Home + recording active → Search FAB → SearchScreen (modal or new route) → on result selection, dismiss and play audio. Back button returns to Home with recording still active.

#### Journey 3: Favorite Playback
```
User opens "Favorites" tab
  → Sees previously bookmarked sounds
  → Can play, search, or organize by category
  → Can delete from favorites
```

#### Journey 4: Settings & Preferences

#### Journey 5: Permission Denied / Search-Only Mode

<\!-- addressed: C-3-08 -->

```
User denies RECORD_AUDIO in onboarding → Custom message shown
  → Proceed to Tutorial with recording button disabled
  → User can tap Search → SearchScreen works with cached library
  → User taps Search result → Audio plays
  → Later: Settings → Permissions → Re-request → Recording now active
```

#### Journey 6: Long Silence / Low Context

```
User records in quiet room 3+ sec → App shows "Listening... Keep talking\!"
  → User waits 8 sec → Still no context
  → App shows 0 suggestions (empty state: "Waiting for context...")
  → User taps Stop → Session ends with 0 suggestions (valid outcome)
```

#### Journey 7: Library Download with Cached Fallback

```
Onboarding Step 5: Library Download modal shows progress
  → After 10 sec: "Continue with cached subset (50 clips)" button appears
  → User taps button → Proceeds to Home with 50 clips
  → Full library (500 clips) downloads in background
  → Notification: "Full library loaded"
```

**Prioritization**: P1 (Permission Denied, Library Cache), P2 (Long Silence)


```
User taps settings icon
  → Chooses language (Dutch or English)
  → Adjusts mic sensitivity / recording threshold
  → Toggles favorite categories on/off (e.g., "Memes", "Movie Quotes")
  → Views app permissions and storage info
  → Sees privacy policy, TOS
  → Can clear cache or reset app
```

### 3.2 Core Screens & Navigation
<\!-- addressed: C-4-008 -->

<\!-- addressed: C-2-009 -->

| Screen | Route | Purpose | Key Components |
|--------|-------|---------|-----------------|
| Splash | `/splash` | App launch, library init, permission check | SplashScreen API, progress indicator |
| Onboarding | `/onboarding/{step}` | Permissions, tutorial, language selection | Pager, button actions |
| Home (Recording) | `/home` | Main recording interface | Record button, suggestion cards, history fab |
| Search | `/search` | Manual keyword/category search | Search bar, filter chips, results grid |
| Favorites | `/favorites` | Bookmarked audio clips | List/grid, delete/play actions |
| Settings | `/settings` | App preferences & config | Preference switches, version info |
| About | `/about` | App info, licenses, privacy policy | Text, web links |
| Detail (Audio) | `/audio/{id}` | Audio clip details, metadata, rating | Player controls, metadata, waveform |



#### AudioDetailScreen Specification (`/audio/{id}`)

<\!-- addressed: C-3-09 -->

**Entry Points:** Tap Favorites, long-press suggestion card, deep link (P2)

**Content:** Category icon + title, waveform (interactive), playback controls, metadata, action buttons (heart, thumbs, share P2)

**Navigation:** Back returns to previous screen; via deep link → Home

**State Variants:** Idle (all visible), Playing (pause shown, progress visible), Bookmarked (heart filled), Unrated (buttons enabled if suggestion context)

**P1 Acceptance:** <500ms load, no truncation, bookmark persists, back preserves state

**Owner**: Product + Design | **Timeline**: Before development sprint

### 3.3 Navigation Rules
- Splash → Onboarding (first launch) OR Home (returning user)
- Home is the root; FAB/nav buttons access Search, Favorites, Settings
- Back button always navigates to previous screen (Compose back handler)
- Notification deep links: favorite audio → detail screen
- No modal stacks; all major flows are root-level routes

### 3.4 UI States

<\!-- addressed: C-1-007 -->

#### Screen State Variants

**HomeScreen States:**
- Idle: FAB "Start Recording" prominent, elevation, colorful
- Recording: Recording indicator (pulsing mic icon), timestamp, "Stop" button, suggestion cards below
- Paused: "Tap to resume" with timestamp preserved, suggestions frozen

**SearchScreen States:**
- Empty: "Search for sounds by keyword or category"
- Loading: Linear progress indicator, skeleton result cards
- Results: List of clips with category, duration, play button
- No Results: "No matches for '{query}'. Try another keyword."

**FavoritesScreen States:**
- Empty: "No saved sounds yet. Tap ♡ on any suggestion to add."
- List: Favorited clips with play/remove actions

**HistoryScreen States:**
- Empty: "No recording sessions yet. Start recording to get started\!"
- List: Sessions with date, duration, suggestion count, tap to detail

#### Empty States
- **No Suggestions Yet**: "Waiting for context... Keep talking\!" with animated pulse
- **No Favorites**: "No saved sounds yet. Tap ♡ on any suggestion to add."
- **No Search Results**: "No matches for '{query}'. Try another keyword."
- **No History**: "No recording sessions yet. Start recording to get started\!"

#### Loading States
- Suggestion cards show skeleton placeholders (shimmer animation)
- Search results: linear progress indicator at top
- Library download: modal with progress % + time remaining

#### Error States
- Microphone permission denied: "Enable microphone in Settings to record."
- Microphone unavailable: "Device doesn't support microphone."
- Microphone granted but not working: "Microphone not responding. Check Settings." with diagnostics link
- Library download failed: "Download failed. Retry?" with button
- Playback failed: "Sound unavailable. Try another." with retry button
- Playback interrupted: "Playback interrupted. Tap to resume." with retry
- Network timeout: "Connection lost. Using cached library."
- No suggestions after 5+ seconds: "Listening... waiting for speech" with spinner
- Permission denied but wants to proceed: Onboarding fallback allowing skip with "You can enable microphone anytime in Settings."

#### Idle/Recording States
- **Idle**: FAB "Start Recording" is prominent, elevation, colorful
- **Recording**: Recording indicator (pulsing mic icon), timestamp, "Stop" button, subtle suggestions below
- **Paused**: "Tap to resume" with timestamp preserved

### 3.5 Onboarding Flow

<\!-- addressed: C-2-010 -->

**Step 1: Splash Screen (2 seconds)**
- Auto-advance after 2 seconds or tap anywhere to skip
- SoundSnap logo + tagline "The AI DJ for every moment"
- Option to tap to dismiss immediately (no forced wait)

**Step 2: Permission Requests (OS Native + Custom Fallback)**
- OS native RECORD_AUDIO prompt (always required)
- OS native POST_NOTIFICATIONS prompt (optional, P2 feature, not v1)
- If RECORD_AUDIO denied: show custom UI "You can enable microphone in Settings → Apps → SoundSnap → Permissions" with Settings link
- If user denies and skips: proceed to Step 4 (search-only mode without recording)

**Step 3: Library Download (Progress Modal)**
- Modal: "Downloading SoundSnap library..." with progress bar
- Time remaining displayed (e.g., "~35 seconds remaining")
- At ≥10 seconds elapsed: show "Continue with cached subset (50 clips)" button (non-blocking, users can tap immediately)
- If user taps button: proceed immediately with 50-clip cache; background download continues
- On completion: banner notification "Full library loaded" (3-second auto-dismiss)

**Step 4: Tutorial Carousel (Instructional Screens)**
- Slide 1: "Press the mic button to start recording" (image: recording button)
- Slide 2: "The app listens and suggests sounds" (image: suggestion cards)
- Slide 3: "Tap any sound to play it" (image: card with play button)
- Slide 4: "Save favorites for quick access" (image: heart icon)
- Slide 5: "Search manually anytime" (image: search icon)
- Animation: 300ms slide transition between screens
- Auto-advance: 5 seconds per slide (user can swipe to skip)
- Swipe gesture to move to next/previous slide documented on first slide

**Step 5: First Recording Hint (Toast Notification)**
- After onboarding completes, show toast (not modal): "Tap the mic to start listening"
- Duration: 3 seconds, dismissible by user
- Appears after 1-second delay (avoid jarring UI overlap)

---
### 3.6 Accessibility

<\!-- addressed: C-1-018 -->

**WCAG 2.2 AA Conformance (v1 Requirement):**

- All buttons/cards have contentDescription in Compose
- Minimum touch target: 48 dp
- Color contrast ratio ≥ 4.5:1 for normal text, ≥3:1 for large text (verified in both light & dark modes)
- Text scaling supported (up to 200% with responsive layouts)
- No color-only information (use icons + labels + patterns)
- Semantic slots for screen readers (Compose `semantics {}`)
- Focus traversal order explicitly defined via `Modifier.clearAndSetSemantics {}`
- Support high contrast theme variant
- TalkBack support: all UI elements have meaningful contentDescription in both Dutch and English

**WCAG 2.2 AA Conformance Testing (Pre-Launch Checklist):**
- (1) TalkBack testing on Dutch UI strings (both SoundSnap UI and Android system)
- (2) Contrast checker run on all design system colors in both light/dark modes (target ≥4.5:1 for normal, ≥3:1 for large)
- (3) Keyboard-only navigation tested (WCAG 2.1.1): all interactive elements reachable via Tab key, focus visible
- (4) Text scaling 150–200% verified (responsive layouts, no text clipping)
- (5) Automated accessibility scan: Jetpack Compose `AccessibilityEventListener` or third-party axe scanner in CI/CD
- (6) Accessibility audit by qualified auditor before Play Store launch
- Store results in release checklist (Section 20.2)

**Responsive Accessibility:**
- Suggestion cards: 4 cards per row at 100% font, 2 at 150%, 1 at 200%
- WaveformVisualizer contentDescription: "Audio playback progress waveform, currently at X%"

**TalkBack Focus Order (Explicit):**
- HomeScreen: Recording button → suggestion cards (1 to N) → settings FAB
- SearchScreen: Search input → filter chips → result list
- FavoritesScreen: Favorites list → delete confirmation dialog
- Define order in Compose via `Modifier.semantics { ... }`

### 3.7 Localization (L10n)

<!-- addressed: C-1-023 -->
<!-- addressed: C-1-020 -->

**Languages:**
- Dutch (nl-NL) and English (en-US) strings in `res/values[-nl]/strings.xml`
- Date/time formatting locale-aware (DateTimeFormatter with Dutch locale)
- RTL support prepared (no assumption of LTR-only UI)
- Audio metadata (clip titles, descriptions) in both languages where applicable
- Pluralization rules for Dutch/English in string resources

**Dutch Formatting Rules (Must be tested):**
- Date format: dd-MM-yyyy (e.g., 12-03-2026, not 03/12/2026)
- Time format: 24-hour clock (14:30, not 2:30 PM)
- Decimal separator: comma (€1,99, not €1.99)
- Thousand separator: period (€1.234,56)
- Week starts: Monday (Android Locale handles automatically)
- Test in unit tests: DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale("nl", "NL"))

**Professional Dutch Translation (Critical for Dutch Market):**
- All nl-NL user-facing strings must be translated by professional native Dutch translator
- Machine translation (Google Translate, etc.) PROHIBITED
<!-- addressed: C-4-013 -->
- String extraction workflow:
  1. Mark translatable strings in Kotlin with `@StringRes`
  2. Extract to `res/values/strings.xml` (English)
  3. Export for Dutch professional translator (via translation management tool)
  4. Import reviewed Dutch translations into `res/values-nl/strings.xml`
  5. QA review strings in app context before release (no literal translations, contextually appropriate)
- Examples of strings requiring careful translation:
  - "SoundSnap listens to your conversation" → "SoundSnap luistert naar je gesprek" (not "luistert naar jouw")
  - "Tap to play" → "Tik om af te spelen" (not "Tik voor afspelen")
  - Error messages: use formal/informal tone consistently (recommend informal "je" throughout)

**Language Switch Behavior:**
- Language switch (Settings) applies to UI strings and future recordings only
- Active recording continues in its start language
- Audio metadata uses UTF-8 encoding; special characters handled by SQLite via Room

---
---

## 4. Functional Requirements

<\!-- addressed: C-2-011 -->

### FR-001: Real-Time Speech-to-Text
**Given** a user starts recording  
**When** audio streams from the device microphone  
**Then** on-device ML Kit speech recognizer processes audio every 2 seconds and outputs transcripts  
**Acceptance Criteria:**
- Transcripts appear within 2 seconds of speech
- Supports Dutch and English (switchable in settings)
- Handles background noise gracefully (partial word recognition acceptable)
- Stops gracefully if user stops speaking for >3 seconds
- **Phase:** P1

### FR-002: NLP Context Analysis
**Given** a transcript from FR-001  
**When** context engine processes text  
**Then** outputs keywords, named entities, sentiment, and topic tags  
**Acceptance Criteria:**
- Extracts 3–8 keywords per 30-word segment
- Identifies entities (people, places, objects)
- Assigns sentiment (positive/negative/neutral) with confidence >0.6
- Tags topics (e.g., "sports", "food", "relationships")
- Latency <500ms
- **Phase:** P1

### FR-003: Audio Library Management
**Given** the app is first installed  
**When** onboarding completes  
**Then** a core audio library (300–500 clips) is available locally  
**Acceptance Criteria:**
- Core library bundled or downloaded (≤100 MB)
- Library stored in Room database with metadata
- Each clip has: title, description, category, tags, duration, embedding vector
- Categories include: Music, Movie Quotes, Sound Effects, Memes
- Library can be refreshed/updated via settings
- **Phase:** P1

### FR-004: Semantic Audio Matching
**Given** context from FR-002 (keywords, sentiment, topics)  
**When** matching engine searches library  
**Then** returns top 5 audio clips ranked by relevance  
**Acceptance Criteria:**
- Uses tag-based matching (keywords match clip tags)
- Uses semantic matching (embedding similarity >0.7)
- Weighted ranking: tag match weight 0.4, semantic 0.6
- Returns results in <1 second
- Avoids returning same clip twice in same session
- **If no semantic matches found >threshold, return closest 1–3 by relevance regardless of threshold (always show something).** <\!-- addressed: C-1-009 -->

### 4.1 Semantic Matching Deep Dive
<\!-- addressed: C-4-010 -->

<\!-- addressed: C-3-01 -->

**Embedding Model & Implementation:**
- **Model**: distiluse-base-multilingual-cased-v2 (384-dimensional) or custom quantized RoBERTa
- **Generation**: Offline curation; title+description+tags → embedding vector via sentence-transformer
- **Storage**: Float32 ByteArray (~1.5 KB/clip) in AudioClip.embedding_vector (Room column)
- **Update Cadence**: v1.0 static; v1.1+ re-compute new clips with same model version

**Semantic Threshold & Scoring:**
- **Threshold**: 0.7 cosine similarity (tunable 0.6–0.85 in Settings v1.1+)
- **Ranking**: score = (0.4 × tag_match) + (0.6 × semantic_similarity)
- **Quality Metrics**: Auto-Suggestion Adoption ≥50%, NPS ≥7/10, Relevance p50 ≥0.75

**Owner**: ML Lead + Product | **Timeline**: Before design finalization

- **Phase:** P1

### FR-005: Suggestion Card UI
**Given** top 5 audio matches from FR-004  
**When** suggestions are rendered  
**Then** appear as compact cards below recording indicator  
**Acceptance Criteria:**
- Max 3 cards visible at once (scrollable)
- Each card shows: clip title, category icon, duration, waveform preview
- Card is tappable (large touch target ≥48dp)
- Tap reveals play/bookmark options
- Cards update dynamically as context changes (every 2–4 seconds)
- **Cards scroll vertically within 200dp container. Cards stay visible for entire context window (auto-dismiss when context changes).** <\!-- addressed: C-1-009 -->
- **Phase:** P1

### FR-006: One-Tap Audio Playback
**Given** user taps a suggestion card  
**When** card is activated  
**Then** audio plays through device speakers with visual feedback  
**Acceptance Criteria:**
- Playback starts within 500ms
- Waveform visualizer shows playback progress
- User can skip/stop during playback
- Audio respects system volume and do-not-disturb settings
- Multiple plays of same clip don't create queue
- **Phase:** P1

### FR-007: Bookmark / Favorite System
**Given** user taps heart icon on a suggestion  
**When** heart is activated  
**Then** audio clip is saved to favorites  
**Acceptance Criteria:**
- Favorite state persists across app restarts
- User can view all favorites in dedicated tab
- Can remove from favorites with single tap
- Favorites stored in Room local database
- No limit on number of favorites (v1)
- **Phase:** P1

### FR-008: Suggestion Rating
**Given** user has heard a suggestion  
**When** user taps thumbs-up or thumbs-down  
**Then** rating is recorded and used for analytics  
**Acceptance Criteria:**
- Thumbs icon toggles on card long-press or secondary button
- Rating value stored in Room (audio_id, user_rating, timestamp)
- Rating data exported for offline ML model training in future
- No real-time impact on subsequent suggestions (v1)
- **Phase:** P2

### FR-009: Recording Session Management
**Given** user taps "Start Recording"  
**When** recording is active  
**Then** session is tracked with metadata  
**Acceptance Criteria:**
- Session records: start_time, stop_time, duration, transcript, suggestions_shown, playback_count
- Sessions persisted in Room
- User can view session history
- Sessions can be exported (JSON format)
- Auto-stop recording after 30 minutes (idle timeout)
- **At 27-minute mark, show toast 'Recording will auto-stop in 3 minutes.' At 30 min, prompt 'Continue recording?' to add 10 more minutes.** <\!-- addressed: C-1-009 -->
- **Phase:** P1

### FR-010: Playback History
**Given** a recording session  
**When** session ends  
**Then** played audio clips and timings are recorded  
**Acceptance Criteria:**
- History accessible from Home screen
- Shows: date, duration, # of suggestions, # of playbacks
- User can view detailed session transcript (where applicable)
- Can delete individual sessions
- **Phase:** P2

### FR-011: Settings & Preferences
**Given** user taps Settings  
**When** preferences are modified  
**Then** changes persist across sessions  
**Acceptance Criteria:**
- Language: Dutch / English (requires app restart)
- Mic sensitivity: Low / Medium / High (default: Medium)
- Playback volume: System default or custom (0–100%)
- Category filters: Toggle on/off which audio categories to suggest
- Auto-stop timeout: 5/10/30 minutes (default: 30)
- Privacy: Can view data stored, clear cache, reset app
- **Phase:** P1

### FR-012: Manual Search
**Given** user is on Home screen  
**When** user taps Search icon  
**Then** search interface appears with keyword/category filtering  
**Acceptance Criteria:**
- Search bar accepts free-text keywords
- Filter chips for categories (Music, Quotes, SFX, Memes)
- Results update as user types (debounced ≥300ms)
- Displays result count
- Can sort by: relevance, duration, popularity
- **Minimum 2 characters to trigger search; 1–2 char queries show message 'Type at least 2 characters.'** <\!-- addressed: C-1-009 -->
- **Phase:** P2

### FR-013: Permission Handling
**Given** app first launches  
**When** onboarding flow runs  
**Then** all required permissions are requested  
**Acceptance Criteria:**
- RECORD_AUDIO permission: required, prompt on first recording attempt
- INTERNET permission: required (library download)
- POST_NOTIFICATIONS permission: optional (for suggestion notifications)
- Graceful fallback if microphone denied
- Permissions can be re-requested from settings
- **Phase:** P1

### FR-014: Privacy & Data Handling
**Given** user grants microphone permission  
**When** recording is active  
**Then** raw audio is never stored or uploaded  
**Acceptance Criteria:**
- Audio streamed directly to on-device ML Kit STT
- Only transcripts stored locally (encrypted at rest)
- No upload of audio/transcript to cloud (v1)
- Users can delete session data anytime
- Privacy policy clearly displayed in app
- **Phase:** P1

### FR-015: Language Support
**Given** app is installed  
**When** user configures language in onboarding  
**Then** speech recognition, UI strings, and metadata match selected language  
**Acceptance Criteria:**
- Dutch (nl-NL) speech recognition via ML Kit
- English (en-US) speech recognition via ML Kit
- All UI strings translated (strings.xml in nl/ and en/)
- Audio library metadata in both languages (where applicable)
- User can switch language in settings (with app restart)
- **Phase:** P1

### FR-016: Offline Mode
**Given** library downloaded and cached  
**When** device loses internet connection  
**Then** app continues to function (suggestions, playback, history)  
**Acceptance Criteria:**
- Core library (300–500 clips) cached locally
- Suggestion engine works without network
- Recording and transcription work without network (ML Kit on-device)
- Settings synced via DataStore (local)
- New library updates deferred until network available
- **Phase:** P1

---
---

## 5. Non-Functional Requirements

### NFR-001: Performance
<\!-- addressed: C-3-07 -->

**Latency Targets (with Percentile & State Distinction):**
- **Suggestion (p90, warm)**: ≤1.5 sec | **cold**: ≤2.5 sec | Measured: Firebase Performance Monitoring
- **NLP Processing (p90)**: <500ms | Measured: in-app logging around NLPEngine.analyze()
- **Semantic Search (p90)**: <1 sec (library cached) | Measured: AudioClipDao.searchSemanticByEmbedding()
- **Playback Start (p90, cached)**: ≤500ms | **network fetch**: ≤1 sec p90
- **Cold Start (p90)**: ≤3 sec app launch to Home | Measured: application.onCreate() to onResume()

**Updated FRs:** FR-001 "2 sec (p90, warm)", FR-006 "500ms (p90, cached); 1 sec network", FR-012 "Timeout >10 sec: error dialog"

**Owner**: Product + QA | **Timeline**: Before QA planning


- Suggestion latency: ≤2 seconds measured from the moment the user stops speaking (silence >3 sec detected by ML Kit) to the moment the first suggestion card is rendered and visible on screen. Latency includes transcription finalization, NLP analysis, database query, and UI rendering. <\!-- addressed: C-1-022 -->
- Playback start: ≤500ms from tap to audio output
- Search results: ≤1 second for 300+ library
- Memory usage: ≤200 MB in-memory (excluding audio buffers)
- UI frame rate: ≥60 FPS during recording and card animations
- Startup time: ≤3 seconds (splash + home ready)
- Background process idle drain: ≤0.5% per hour

### NFR-002: Battery
- Max 15% additional battery consumption per hour of active recording
- Audio playback uses hardware-accelerated codec (no software decoding)
- Mic processing batched to minimize wake-lock usage
- Background monitoring (when recording paused) minimal drain

### NFR-003: Storage
- App binary size: ≤80 MB (code + assets)
- Core audio library bundled: ≤100 MB total
- Database: ≤50 MB for 1 year of session history (compressed transcripts)
- Cache: ≤200 MB (downloadable clips, images, logs)
- User data deletion: completes in <5 seconds

### NFR-004: Network
- Initial library download: ≤100 MB, resumable if interrupted
- No upload of audio/transcripts
- Settings sync (DataStore) uses minimal data (<1 MB/month)
- Graceful degradation if offline after initial download

### NFR-005: Reliability
- Crash rate: <0.01% (1 per 10,000 sessions)
- ANR (application not responding): 0 during normal use
- Unhandled exception recovery: auto-restart with previous state restored
- Audio playback interruption recovery: resume on device audio focus regained

### NFR-006: Security
- Permissions: runtime checks, no silent escalation
- Database encryption at rest (Room with SQLCipher optional in P2)
- No hardcoded API keys or secrets
- ProGuard obfuscation enabled
- No sensitive logs in release builds
- Network traffic over HTTPS

### NFR-007: Compatibility
- Target API: 36 (Android 15)
- Minimum API: 26 (Android 8.0)
- Kotlin: 2.3.20 (no deprecated API usage)
- Compose: Latest stable (2026.03.00 BOM)
- Works on phones and tablets (responsive layouts)

### NFR-008: Maintainability
- Modular architecture: feature modules independent
- Test coverage: ≥70% for critical paths (suggestion engine, playback)
- Dependency injection: all services via Hilt
- Code style: ktlint enforced, Detekt analysis
- Documentation: KDoc for public API, README per module

### NFR-009: Observability
- Structured logging with Timber (privacy-respecting)
- Crash reporting via Firebase Crashlytics (errors only, no PII)
- Analytics: session counts, feature usage, no user tracking
- Performance monitoring: suggestion latency percentiles
- Feature flags: can disable/enable features server-side (P2)

---
---

## 6. Architecture

### 6.1 Architectural Style

**Clean Architecture with Feature Modules**

```
┌─────────────────────────────────────────────────┐
│            UI Layer (Jetpack Compose)            │
│  (Screens, ViewModels, State Management)         │
└────────────────┬────────────────────────────────┘
                 │
┌────────────────┴────────────────────────────────┐
│      Domain Layer (Use Cases, Interfaces)       │
│  (Business logic, independent of frameworks)    │
└────────────────┬────────────────────────────────┘
                 │
┌────────────────┴────────────────────────────────┐
│       Data Layer (Repositories, DB, API)        │
│    (Local Room DB, remote sources, mappers)     │
└────────────────┬────────────────────────────────┘
                 │
         ┌───────┴────────┐
         │                │
    ┌────▼───┐      ┌─────▼──────┐
    │  Room  │      │  ML Kit /  │
    │  Local │      │  APIs      │
    └────────┘      └────────────┘
```

**Rationale:**
- Clear separation of concerns
- Testability: business logic isolated from UI framework
- Reusability: domain layer agnostic to Compose
- Scalability: easy to add/modify features in isolation

### 6.2 Module Graph

<\!-- addressed: C-1-003 -->

```
app (entry point)
 ├─ :feature:recording → :domain, :data, :core:ui, :core:common
 ├─ :feature:search → :domain, :data, :core:ui, :core:common
 ├─ :feature:favorites → :domain, :data, :core:ui, :core:common
 ├─ :feature:settings → :domain, :data, :core:ui, :core:common
 ├─ :feature:onboarding → :domain, :data, :core:ui, :core:common
 │
 ├─ :domain (no framework dependencies)
 │  ├─ :domain:usecase:recording → :domain:entity, :domain:repository
 │  ├─ :domain:usecase:audio → :domain:entity, :domain:repository
 │  ├─ :domain:usecase:context → :domain:entity, :domain:repository
 │  ├─ :domain:usecase:settings → :domain:entity, :domain:repository
 │  ├─ :domain:entity (AudioClip, RecordingSession, Suggestion, etc.)
 │  └─ :domain:repository (interfaces only: AudioRepository, RecordingRepository, etc.)
 │
 ├─ :data
 │  ├─ :data:local → :domain:repository (implements), :core:common
 │  │  └─ :data:local:dao (Room DAOs)
 │  ├─ :data:ml → :domain:repository (implements), :core:common
 │  ├─ :data:remote → :domain:repository (implements), :core:network, :core:common
 │  └─ :data:mapper → :domain:entity, :core:common
 │
 ├─ :core:ui → Material3, Compose (no business logic)
 ├─ :core:common → utilities, extensions (no framework)
 └─ :core:network → Retrofit, OkHttp (no domain logic)

**NO circular dependencies allowed. All feature modules depend on domain/data/core, never on each other.**

**Full Transitive Closure Example (recording feature):**
:feature:recording → :domain → :domain:repository (interfaces)
:feature:recording → :data → :data:local → :domain:repository (impl)
:feature:recording → :core:ui → Compose, Material3
:feature:recording → :core:common → utilities
```


<\!-- addressed: C-2-001 -->

The module structure enforces clear dependency boundaries through Gradle visibility constraints. Core:network role (P1 for ML Kit integration) is clarified with explicit transitive dependency verification per feature module and DAO dependency mapping.

### 6.3 Dependency Graph (High-Level)

```
feature:recording
  ├─ domain:recording-usecases
  ├─ domain:context-analysis-usecases
  ├─ domain:audio-usecases
  ├─ data:audio
  ├─ data:recording
  ├─ core:ui
  └─ core:common

domain:recording-usecases
  ├─ domain:entities
  └─ data:recording (interface only)

data:recording
  ├─ domain:recording-usecases (interface)
  ├─ data:local
  └─ core:common

No circular dependencies allowed.
```

### 6.4 Layer Responsibilities

**Presentation Layer (Jetpack Compose)**
- Screens: HomeScreen, SearchScreen, FavoritesScreen, SettingsScreen
- ViewModels: manage UI state, handle user interactions
- Compose functions: layout, theming, animations
- Navigation: route configuration, deep linking

**Domain Layer**
- Entities: Recording, AudioClip, Suggestion, Session, User Settings
- Use Cases: StartRecording, StopRecording, GetSuggestions, PlayAudio, BookmarkAudio, etc.
- Repositories (interfaces): AudioRepository, RecordingRepository, SettingsRepository
- Services (interfaces): SpeechRecognitionService, ContextAnalysisService

**Data Layer**
- Repositories (impl): AudioRepositoryImpl, RecordingRepositoryImpl, SettingsRepositoryImpl
- Data Sources: LocalAudioDataSource (Room), MLKitSTTDataSource, ContextAnalysisDataSource
- Room DAO: AudioClipDao, RecordingSessionDao, FavoriteDao, AudioPlaybackDao
- Mappers: AudioClip (entity) ↔ AudioClipEntity (Room)

**ML Layer**
- Speech-to-Text: ML Kit Speech Recognizer wrapper
- Context Analysis: NLP engine (keyword extraction, sentiment, entities)
- Embedding Search: vector similarity matching against audio library

### 6.5 Key Architectural Patterns

<\!-- addressed: C-2-004 -->

**MVVM + MVI Hybrid**
- ViewModel holds observable state (StateFlow)
- Compose collects state and re-renders on change
- One-time events handled via Channel or callback

**Repository Pattern**
- Single source of truth for data access
- Repositories implement interfaces in domain layer
- Easy to mock for testing, swap implementations

**Dependency Injection (Hilt)**
- All services and repositories injected via Hilt modules
- Scope: @Singleton for app-wide services, @ActivityScoped for UI-scoped
- No manual instantiation

**Single Responsibility Principle**
- Each use case does one thing (e.g., StartRecording starts; GetSuggestions fetches)
- Each ViewModel manages one screen's state
- Each DAO handles one entity type

**Reactive Streams (Coroutines + Flow)**
- All async operations via suspend fun and Flow

<\!-- addressed: C-3-02 -->
**Concurrent Recording + Suggestion Generation Safeguards:**
- **Scope Cancellation**: HomeScreenViewModel uses `AtomicReference<Job?>` with explicit `cancel()` in stopRecording()
- **Transaction Scope**: SuggestionRepository.recordSuggestions() wraps insertAll in `database.withTransaction { }`
- **Scoping Clarification**: Repositories @Singleton (stateless), ViewModels session-scoped via SavedStateHandle
- **State Machine**: Idle → Recording → AnalyzingContext → Suggestions → Paused (transition guards enforced)
- No callbacks or nested coroutine scopes
- Lifecycle-aware collection in Compose

---
---

## 7. Data Layer



### 7.1.1 Audio Library Curation Strategy – Dutch Market

<\!-- addressed: C-3-03 -->

**Dutch Content Targets (MVP):**
- Minimum 15–20% of 300+ clips = 45–100 Dutch-language or culturally relevant clips
- Categories: Dutch comedy, viral memes, music, soundboard effects, catchphrases
- Sourcing: Freesound.org (CC), Epidemic Sound, Creative Commons, manual Dutch creator outreach
- **Human Review**: Native Dutch speaker verifies license, quality, cultural appropriateness
- **Post-Launch**: Phase 2 solicit user feedback; quarterly updates

**Success Criteria**: If MVP launches without Dutch content → add P1 patch (v1.1) within 4 weeks

**Owner**: Product + Dutch Cultural Advisor | **Timeline**: Before MVP library finalization

### 7.1 Room Entities

#### Entity: AudioClip
```
Table: audio_clips

Columns:
  - id: Long (PK)
  - title: String (not null, indexed)
  - description: String (nullable)
  - category: String (not null, enum: MUSIC, QUOTE, SFX, MEME)
  - tags: String (CSV, indexed for full-text search)
  - duration_ms: Int (not null)
  - file_path: String (not null, relative to cache dir)
  - embedding_vector: ByteArray (nullable, serialized little-endian float32 array, 384-dimensional, ~1.5 KB per clip) <\!-- addressed: C-1-024 -->
  - popularity_score: Float (0.0–1.0, default 0.5)
  - popularity_updated_at: Long (milliseconds since epoch)
  - created_at: Long (not null)
  - language: String (nl_NL, en_US, or both)
  - is_bundled: Boolean (true if included in core app, false if downloaded)
  - checksum: String (SHA256 for integrity check)

Indices:
  - category
  - tags (for substring search)
  - popularity_score DESC
  - created_at DESC
  - is_bundled

Relations:
  - @Relation to AudioPlayback (1:many)
  - @Relation to Favorite (1:many)
```

#### Entity: RecordingSession
```
Table: recording_sessions

Columns:
  - id: Long (PK)
  - start_time: Long (not null, indexed)
  - end_time: Long (nullable)
  - duration_ms: Long (0 if ongoing)
  - transcript: String (full text, nullable)
  - transcript_segments: String (JSON, nullable, for per-segment analysis)
  - suggestion_count: Int (# of unique suggestions shown)
  - playback_count: Int (# of times user played a suggestion)
  - notes: String (user-added notes, nullable)
  - language: String (nl_NL or en_US)
  - mic_sensitivity: String (LOW, MEDIUM, HIGH)
  - exported: Boolean (false by default, set to true after JSON export)

Indices:
  - start_time DESC
  - language
  - suggestion_count

Relations:
  - @Relation to AudioPlayback (1:many)
  - @Relation to Suggestion (1:many)
```

#### Entity: AudioPlayback
```
Table: audio_playbacks

Columns:
  - id: Long (PK)
  - audio_clip_id: Long (FK to audio_clips, not null, indexed)
  - session_id: Long (FK to recording_sessions, nullable, indexed)
  - played_at: Long (not null, indexed)
  - duration_played_ms: Int (0–duration_ms of clip)
  - was_completed: Boolean (true if played >95% of clip)
  - user_rating: Int (0=unrated, 1=thumbs up, -1=thumbs down)
  - playback_source: String (enum: AUTO_SUGGESTION, MANUAL_SEARCH, FAVORITE, HISTORY)

Indices:
  - audio_clip_id
  - session_id
  - played_at DESC
  - user_rating

Relationships:
  - FK: audio_clip_id → audio_clips.id
  - FK: session_id → recording_sessions.id
```

#### Entity: Favorite
```
Table: favorites

Columns:
  - id: Long (PK)
  - audio_clip_id: Long (FK to audio_clips, not null, unique, indexed)
  - added_at: Long (not null, indexed)
  - user_notes: String (optional user notes for this favorite)
  - playback_count: Int (times favorited audio played, default 0)

Indices:
  - audio_clip_id (unique)
  - added_at DESC

Relationships:
  - FK: audio_clip_id → audio_clips.id (cascade delete)
```

#### Entity: Suggestion
```
Table: suggestions

Columns:
  - id: Long (PK)
  - session_id: Long (FK to recording_sessions, not null, indexed)
  - audio_clip_id: Long (FK to audio_clips, not null, indexed)
  - rank: Int (1–5, order in which suggestion was shown)
  - suggested_at: Long (not null)
  - match_score: Float (0.0–1.0, relevance confidence)
  - match_method: String (enum: TAG_MATCH, SEMANTIC, HYBRID)
  - was_played: Boolean (false by default, set to true if user tapped)
  - dismissal_reason: String (nullable: IRRELEVANT, DUPLICATE, OFFENSIVE)

Indices:
  - session_id
  - audio_clip_id
  - suggested_at DESC
  - match_score DESC

Relationships:
  - FK: session_id → recording_sessions.id (cascade delete)
  - FK: audio_clip_id → audio_clips.id
```

#### Entity: AppSettings (DataStore Preferences)
Stored in DataStore (not Room), key-value pairs:

```
Keys:
  - app_language: String (nl_NL | en_US, default en_US)
  - mic_sensitivity: String (LOW | MEDIUM | HIGH, default MEDIUM)
  - playback_volume: Int (0–100, default system volume)
  - enabled_categories: StringSet (MUSIC, QUOTE, SFX, MEME)
  - auto_stop_minutes: Int (5 | 10 | 30, default 30)
  - notification_enabled: Boolean (default true)
  - first_launch_completed: Boolean (default false)
  - library_version: Int (for tracking updates)
  - last_library_sync: Long (timestamp, for version management)
  - crash_reporting_opt_in: Boolean (default true)
  - analytics_opt_in: Boolean (default true)
```

### 7.2 Room DAOs

<\!-- addressed: C-2-002 -->

**AudioClipDao.searchSemanticByEmbedding():**
- Parallelization strategy: uses `withContext(Dispatchers.Default)` for in-memory vector search on 500-clip library
- Latency constraint: <5 seconds per batch insert validated via transaction sizing (100-clip batches)
- Similarity threshold: 0.7f (float) with tie-breaking rules: (1) by popularity score, (2) by clip_id ascending
- Code example for embedding deserialization:
  ```text
  @Dao
  interface AudioClipDao {
      suspend fun searchSemanticByEmbedding(
          queryVector: FloatArray,
          threshold: Float = 0.7f
      ): List<AudioClip> = withContext(Dispatchers.Default) {
          // Euclidean similarity comparison
          localDatabase.computeVectorSimilarity(queryVector)
              .filter { it.similarity >= threshold }
              .sortedWith(compareBy({ -it.popularity }, { it.clipId }))
      }
  }
  ```

**RecordingSessionDao:**
- Conflict resolution: `@Update(onConflict = OnConflictStrategy.REPLACE)` for session metadata updates
- Cascade delete behavior: explicit foreign keys with `onDelete = ForeignKey.CASCADE` for child records

**FavoriteDao:**
- Cascade delete behavior: when clip is removed, dependent favorites deleted via foreign key constraint
- Batch insert latency: validated via Room transaction test suite (100–500 clip batches monitored)

---
### 7.3 Repositories

<\!-- addressed: C-1-021 -->

#### AudioRepository Interface (Domain)
```
- getAudioClips(): Flow<List<AudioClip>>
- getAudioClipById(id: Long): Flow<AudioClip?>
- searchClips(keywords: List<String>): Flow<List<AudioClip>>
- getClipsByCategory(category: AudioCategory): Flow<List<AudioClip>>
- searchSemanticallySimilar(embedding: FloatArray, limit: Int): Flow<List<AudioClip>>
- getPopularClips(limit: Int): Flow<List<AudioClip>>
- refreshLibrary(): Flow<Result<Unit>>
  // Checks AppSettings.library_version against bundled manifest
  // Downloads new clips to cache if version mismatch
  // Unpacks into Room via batch inserts (100 clips per transaction)
  // Updates library_version in AppSettings on success
  // Error handling: return Result.Failure if download corrupted or write fails
- initializeLibrary(): Flow<Result<Unit>>
```

#### RecordingRepository Interface (Domain)
```
- startRecording(sessionId: Long): Flow<Result<Unit>>
- stopRecording(sessionId: Long): Flow<Result<RecordingSession>>
- getRecordingSession(id: Long): Flow<RecordingSession?>
- getAllSessions(): Flow<List<RecordingSession>>
- updateSessionTranscript(sessionId: Long, transcript: String): Flow<Result<Unit>>
- deleteSession(sessionId: Long): Flow<Result<Unit>>
- exportSession(sessionId: Long): Flow<Result<String>>
- getSessions(dateRange: Pair<Long, Long>): Flow<List<RecordingSession>>
```

#### ContextAnalysisRepository Interface (Domain)
```
- analyzeTranscript(text: String, language: String): Flow<ContextAnalysis>
- extractKeywords(text: String): Flow<List<String>>
- identifyEntities(text: String): Flow<List<Entity>>
- calculateSentiment(text: String): Flow<Sentiment>
- identifyTopics(text: String): Flow<List<Topic>>
```

#### SuggestionRepository Interface (Domain)
```
- generateSuggestions(context: ContextAnalysis, sessionId: Long): Flow<List<Suggestion>>
- recordSuggestion(suggestion: Suggestion): Flow<Result<Long>>
- getSuggestionsForSession(sessionId: Long): Flow<List<Suggestion>>
- updateSuggestionPlayedStatus(suggestionId: Long): Flow<Result<Unit>>
- dismissSuggestion(suggestionId: Long, reason: String): Flow<Result<Unit>>
```

#### SettingsRepository Interface (Domain)
```
- getLanguage(): Flow<String>
- setLanguage(lang: String): Flow<Result<Unit>>
- getMicSensitivity(): Flow<MicSensitivity>
- setMicSensitivity(sensitivity: MicSensitivity): Flow<Result<Unit>>
- getEnabledCategories(): Flow<Set<AudioCategory>>
- setEnabledCategories(categories: Set<AudioCategory>): Flow<Result<Unit>>
- getPlaybackVolume(): Flow<Int>
- setPlaybackVolume(volume: Int): Flow<Result<Unit>>
- isFirstLaunch(): Flow<Boolean>
- setFirstLaunchCompleted(): Flow<Result<Unit>>
```

### 7.4 Remote Data Sources

#### MLKitSTTDataSource
- Interface: convert audio stream to transcript (async)
- Wraps Google ML Kit Speech Recognizer
- Handles language switching, error recovery
- Returns: Flow<TranscriptSegment> (streaming results)

#### NLPContextAnalysisDataSource
- On-device NLP for keyword extraction, entity recognition, sentiment
- Uses TensorFlow Lite models (bundled) or local algorithms
- Returns: ContextAnalysis object with structured results

#### AudioEmbeddingSearchDataSource
- Stores/loads embedding vectors for all audio clips
- Computes cosine similarity between context embedding and clip embeddings
- Returns ranked list of matching clips

### 7.5 Data Models (DTOs)

```
Recording Flow:
RecordingSession (entity) ─┬─ AudioPlayback[] (entity)
                           └─ Suggestion[] (entity)

Context Analysis:
TranscriptSegment {
  text: String
  startTimeMs: Long
  endTimeMs: Long
}

ContextAnalysis {
  keywords: List<String>
  entities: List<Entity>
  sentiment: Sentiment
  topics: List<Topic>
  embedding: FloatArray
}

Suggestion {
  audioClipId: Long
  sessionId: Long
  matchScore: Float
  matchMethod: MatchMethod
  rank: Int
}

AudioClip {
  id: Long
  title: String
  category: AudioCategory
  tags: List<String>
  durationMs: Int
  filePath: String
}
```

### 7.6 Database Migrations
- Version 1 (initial): Create all tables (AudioClip, RecordingSession, AudioPlayback, Favorite, Suggestion)
- Future: Plan for version upgrades (add columns, indices, etc.)
- Use Room's migration API with @Migration annotations
- Fallback: destructive migration with warning on dev builds

---
---

## 8. Use Case Catalog (Expanded)

A comprehensive table listing ALL use cases, grouped by feature area, with inputs, outputs, and descriptions.

### Use Case Catalog — Complete Specification

#### Recording Feature Area

| # | Use Case | Module | Input Type | Output Type | Description | Frequency | Phase |
|---|----------|--------|-----------|-----------|---|---|---|
| UC-001 | StartRecordingUseCase | Recording | User tap on FAB | RecordingSession entity (id, start_time, language) | Begins capturing audio from device microphone, initializes recording stream, creates session record in Room database | Every session | P1 |
| UC-002 | StopRecordingUseCase | Recording | User tap on stop button | RecordingSession saved with end_time, transcript list, suggestions list | Stops audio stream, finalizes transcript processing, archives session with metadata | Every session | P1 |
| UC-003 | PauseRecordingUseCase | Recording | User tap on pause button | RecordingSession marked as paused, stream paused but not closed | Temporarily halts audio capture without ending session; can be resumed with resume button | During session | P2 |
| UC-004 | GetRecordingStatusUseCase | Recording | Request from HomeScreen ViewModel | RecordingStatus (IDLE, RECORDING, PAUSED, STOPPED) with timestamp + duration | Returns current state of recording for UI display (pulsing indicator, timestamp, button states) | Continuous | P1 |

#### Speech-to-Text Feature Area

| # | Use Case | Module | Input Type | Output Type | Description | Frequency | Phase |
|---|----------|--------|-----------|-----------|---|---|---|
| UC-005 | ProcessAudioChunkUseCase | SpeechRecognition | ByteArray (2-sec audio chunk, 16 kHz PCM) | String transcript + confidence score (0.0–1.0) | Passes audio chunk to ML Kit speech recognizer, returns text transcript; batches every 2 seconds | Per batch | P1 |
| UC-006 | GetTranscriptStreamUseCase | SpeechRecognition | Recorded session ID | Flow<List<TranscriptSegment>> | Emits transcript segments as they arrive from ML Kit; segments include timestamp, text, language | Continuous | P1 |
| UC-007 | DetectLanguageUseCase | SpeechRecognition | Transcript string (first 100 chars) | Language enum (DUTCH, ENGLISH) + confidence | Analyzes first few words to detect which language user is speaking; used to configure ML Kit recognizer | Once per session | P1 |

#### Context Analysis Feature Area

| # | Use Case | Module | Input Type | Output Type | Description | Frequency | Phase |
|---|----------|--------|-----------|-----------|---|---|---|
| UC-008 | AnalyzeContextUseCase | ContextAnalysis | String transcript segment (30–100 words) | ContextAnalysis (keywords[], entities[], sentiment, topics[]) | Extracts linguistic features: keywords (high TF-IDF words), named entities (people, places), sentiment (positive/negative/neutral), topic tags (sports, food, relationships, etc.) | Per segment | P1 |
| UC-009 | ExtractEntitiesUseCase | ContextAnalysis | Transcript string | List<Entity> (entity text, entity type: PERSON/PLACE/OBJECT, confidence) | Named entity recognition (NER) using lightweight on-device model; identifies persons, locations, objects mentioned in speech | Per segment | P1 |
| UC-010 | DetectSentimentUseCase | ContextAnalysis | Transcript string | Sentiment (enum: POSITIVE, NEGATIVE, NEUTRAL) + confidence (0.0–1.0) | Sentiment classification using pre-trained model (e.g., DistilBERT); helps suggest uplifting vs melancholic audio | Per segment | P1 |
| UC-011 | GetTopicsUseCase | ContextAnalysis | Transcript + detected entities | List<Topic> (topic name: "sports", "food", "love", "work", etc., confidence) | Topic inference from keywords + entities; groups conversation into thematic categories for matching | Per segment | P1 |

#### Audio Matching Feature Area

| # | Use Case | Module | Input Type | Output Type | Description | Frequency | Phase |
|---|----------|--------|-----------|-----------|---|---|---|
| UC-012 | SearchByContextUseCase | AudioMatching | ContextAnalysis (keywords, sentiment, topics) | Flow<List<AudioClip>> (top 5 clips ranked by score) | Semantic search matching; converts context to embedding vector, searches library via cosine similarity, ranks by weighted score (tag_weight 0.4, semantic_weight 0.6) | Per analysis | P1 |
| UC-013 | SearchByKeywordUseCase | AudioMatching | String query (user-typed keyword) | List<AudioClip> (filtered by tag matches, ranked by popularity) | Tag-based search for manual queries; filters clips where tags match keyword, sorts by popularity score and tag match confidence | On demand | P2 |
| UC-014 | SearchSemanticUseCase | AudioMatching | Query embedding vector (float array, 384-dim) | List<AudioClip> (sorted by cosine similarity, threshold ≥0.7) | Semantic matching: computes cosine similarity between query vector and all clip embeddings, returns clips above threshold, ranked by similarity | Per analysis | P1 |
| UC-015 | GetSuggestionsUseCase | AudioMatching | ContextAnalysis + recent suggestions | List<AudioClip> (3–5 clips, not duplicates from same session) | Combines semantic + tag search, de-duplicates (avoids showing same clip twice), returns top N suggestions for UI display | Per update | P1 |
| UC-016 | RefreshSuggestionsUseCase | AudioMatching | Current context + time elapsed since last update | Flow<List<AudioClip>> (emits new suggestions every 2–4 sec) | Periodically re-runs search as context evolves; emits updated suggestion list to UI | Periodic | P1 |

#### Audio Playback Feature Area

| # | Use Case | Module | Input Type | Output Type | Description | Frequency | Phase |
|---|----------|--------|-----------|-----------|---|---|---|
| UC-017 | PlayAudioClipUseCase | Playback | AudioClip (id, file path) | PlaybackSession entity (id, clip_id, start_time, state: PLAYING/STOPPED) | Initiates audio playback via Android MediaPlayer, creates playback record for analytics, updates UI (waveform progress, pause button) | Per tap | P1 |
| UC-018 | StopPlaybackUseCase | Playback | Active PlaybackSession ID | PlaybackSession marked as STOPPED with end_time | Halts audio playback, saves playback duration for analytics, resets UI to idle state | On demand | P1 |
| UC-019 | GetPlaybackStateUseCase | Playback | Request from UI | PlaybackState (IDLE, PLAYING, PAUSED, STOPPED) + progress (0–100%) + current_time_ms | Returns current playback state for real-time UI updates (progress bar, elapsed time display) | Continuous | P1 |

#### Library Management Feature Area

| # | Use Case | Module | Input Type | Output Type | Description | Frequency | Phase |
|---|----------|--------|-----------|-----------|---|---|---|
| UC-020 | GetAllClipsUseCase | Library | Request (pagination: offset, limit) | List<AudioClip> (paginated, 20 per page default) | Returns all clips in library with pagination; used for browse/discover screens | On demand | P1 |
| UC-021 | GetClipByIdUseCase | Library | Long clip_id | AudioClip or null | Retrieves single clip metadata + file path by primary key | On demand | P1 |
| UC-022 | SearchClipsUseCase | Library | String query + filters (category, duration range) | List<AudioClip> (filtered + paginated) | Full-text search on clip titles + descriptions, optional category/duration filters | On demand | P2 |
| UC-023 | GetClipsByTagUseCase | Library | List<String> tags (e.g., ["music", "upbeat"]) | List<AudioClip> (clips where tags overlap) | Tag-based filtering; returns clips that match any tag in input list, sorted by tag match count | On demand | P1 |
| UC-024 | GetPopularClipsUseCase | Library | Request (limit: default 10) | List<AudioClip> (top N by playback count) | Returns most-played clips in library for "Trending" or "Popular" discovery section | On demand | P2 |
| UC-025 | ImportLibraryPackUseCase | Library | File path to library bundle (ZIP or raw assets) | Int (number of clips imported, or error code) | Imports pre-curated audio library from bundled assets or download; runs once during onboarding | Once per install | P1 |

#### Favorites Feature Area

| # | Use Case | Module | Input Type | Output Type | Description | Frequency | Phase |
|---|----------|--------|-----------|-----------|---|---|---|
| UC-026 | AddFavoriteUseCase | Favorites | AudioClip entity | FavoriteRecord (clip_id, date_added, user_rating) | Inserts favorite record into Room database; marks clip as bookmarked in UI (filled heart icon) | Frequent | P1 |
| UC-027 | RemoveFavoriteUseCase | Favorites | Long clip_id | Boolean (success) | Deletes favorite record from database; unmarks clip in UI | Frequent | P1 |
| UC-028 | GetFavoritesUseCase | Favorites | Request (pagination optional) | Flow<List<AudioClip>> (user's favorited clips) | Queries Room database for all favorite records, emits Flow for reactive UI updates | On demand | P1 |
| UC-029 | IsFavoriteUseCase | Favorites | Long clip_id | Flow<Boolean> | Returns whether specific clip is bookmarked; used to control heart icon state | Continuous | P1 |

#### User Preferences Feature Area

| # | Use Case | Module | Input Type | Output Type | Description | Frequency | Phase |
|---|----------|--------|-----------|-----------|---|---|---|
| UC-030 | GetUserPreferencesUseCase | Preferences | Request | UserPreferences (language, mic_sensitivity, volume, category_filters, analytics_consent) | Retrieves user preferences from DataStore Preferences; emitted as Flow for reactive app behavior | On demand | P1 |
| UC-031 | UpdatePreferencesUseCase | Preferences | Preference key + new value | Boolean (success) | Updates single preference in DataStore; validates new value before persistence | On change | P1 |
| UC-032 | GetConsentStatusUseCase | Preferences | Consent type (e.g., "analytics", "microphone") | ConsentStatus (GRANTED, DENIED, PENDING) + timestamp | Queries consent audit log; returns user's current consent state for specific permission/feature | On demand | P1 |
| UC-033 | UpdateConsentUseCase | Preferences | Consent type + new status (GRANTED/DENIED) | ConsentAuditLog entity (action, timestamp, policy_version) | Updates user consent, logs action with timestamp to audit log for GDPR compliance | Rare | P1 |

#### Session Management Feature Area

| # | Use Case | Module | Input Type | Output Type | Description | Frequency | Phase |
|---|----------|--------|-----------|-----------|---|---|---|
| UC-034 | CreateSessionUseCase | SessionManagement | User action (start recording) | RecordingSession entity (id, start_time, language, status) | Creates new recording session record in Room; initializes session context (language, settings snapshot) | Per session | P1 |
| UC-035 | EndSessionUseCase | SessionManagement | Active RecordingSession + final transcript list | RecordingSession updated (end_time, status: COMPLETED, transcript_count, suggestion_count) | Finalizes session: computes duration, counts segments/suggestions, marks as archived | Per session | P1 |
| UC-036 | GetSessionHistoryUseCase | SessionManagement | Request (pagination: limit 20) | Flow<List<RecordingSession>> (sessions ordered by start_time DESC) | Queries Room for all sessions, emits paginated Flow for history screen | On demand | P2 |
| UC-037 | CleanupOldSessionsUseCase | SessionManagement | Trigger (daily WorkManager task) | Int (count of sessions deleted) | Deletes sessions older than 90 days (per data retention policy); logs audit entry | Daily | P1 |

#### Export/Import Feature Area

| # | Use Case | Module | Input Type | Output Type | Description | Frequency | Phase |
|---|----------|--------|-----------|-----------|---|---|---|
| UC-038 | ExportUserDataUseCase | Export | Request (include: sessions, favorites, preferences) | File (JSON format) or Uri for sharing | Exports all user data as JSON file; user can email, share to Drive, or save locally; includes sessions, favorites, settings snapshot | Rare | P2 |
| UC-039 | ImportUserDataUseCase | Import | File (JSON) | Boolean (success) or error message | Imports previously exported JSON; merges or replaces user data; validates schema before import | Rare | P2 |
| UC-040 | DeleteAllUserDataUseCase | Export | Confirmation dialog (user must confirm) | Boolean (success) | Deletes all user data: sessions, favorites, transcripts, preferences; resets app to fresh state; logs deletion event | Very rare | P1 |

#### Summary Statistics

**Total Use Cases:** 40 (P1: 32, P2: 8)  
**Feature Areas:** 10  
**Recording:** 4 UC  
**Speech-to-Text:** 3 UC  
**Context Analysis:** 4 UC  
**Audio Matching:** 5 UC  
**Audio Playback:** 3 UC  
**Library Management:** 6 UC  
**Favorites:** 4 UC  
**User Preferences:** 4 UC  
**Session Management:** 4 UC  
**Export/Import:** 3 UC

---
---

## 9. Dependency Injection (Hilt)

### 9.1 Hilt Modules (Complete Spec)

<\!-- addressed: C-2-003 -->

<\!-- addressed: C-1-006 -->

| Module | Scope | Bindings | Providers |
|--------|-------|----------|-----------|
| `AppModule` (app) | Global | Database, SharedPreferences, DataStore | Provides singleton DB, DataStore instance |
| `RepositoryModule` (data) | Global | Audio, Recording, Settings, Context, Suggestion repos | All repo implementations bound to interfaces |
| `MLKitModule` (data:ml) | Global | SpeechRecognizer, ContextAnalyzer | Bound to DataSource interfaces |
| `DAOModule` (data:local) | Global | All DAOs (AudioClipDao, SessionDao, etc.) | Injected from Database instance |
| `UseCaseModule` (domain) | Global | All use case classes | StartRecordingUC, GetSuggestionsUC, etc. |
| `NetworkModule` (core:network) | Global | Retrofit, OkHttp | Future API calls (optional P1) |
| `AnalyticsModule` (core:observability) | Global | Analytics tracker, Crash reporter | Firebase-backed implementations |
| `ViewModelFactoryModule` | Global | ViewModel factory (if custom) | Provided via @ViewModelInject |


**Hilt Module Implementation Specification:**

Each module must implement the following provider/binding pattern:

| Module | Type | Scope | Provider/Binding | Return Type | Dependencies |
|--------|------|-------|------------------|-------------|--------------|
| AppModule | @Module object | @InstallIn(SingletonComponent) | `provideSoundSnapDatabase(Context)` | SoundSnapDatabase | Context (Android framework) |
| AppModule | @Module object | @InstallIn(SingletonComponent) | `provideDataStore(Context)` | DataStore<Preferences> | Context, PreferencesSerializer |
| DAOModule | @Module object | @InstallIn(SingletonComponent) | `provideAudioClipDao(SoundSnapDatabase)` | AudioClipDao | Database instance |
| DAOModule | @Module object | @InstallIn(SingletonComponent) | `provideRecordingSessionDao(SoundSnapDatabase)` | RecordingSessionDao | Database instance |
| DAOModule | @Module object | @InstallIn(SingletonComponent) | Additional DAO providers | [Entity]Dao | Database instance |
| RepositoryModule | @Module interface | @InstallIn(SingletonComponent) | `@Binds bindAudioRepository()` | AudioRepository interface | AudioRepositoryImpl |
| RepositoryModule | @Module interface | @InstallIn(SingletonComponent) | `@Binds bindRecordingRepository()` | RecordingRepository interface | RecordingRepositoryImpl |
| RepositoryModule | @Module interface | @InstallIn(SingletonComponent) | Additional @Binds providers | [Entity]Repository interfaces | Implementation classes |
| MLKitModule | @Module object | @InstallIn(SingletonComponent) | `provideSpeechRecognizer(Context)` | SpeechRecognizer | Context, Google ML Kit |
| MLKitModule | @Module object | @InstallIn(SingletonComponent) | `provideContextAnalyzer()` | ContextAnalysisDataSource | TensorFlow Lite or lightweight NLP library |
| UseCaseModule | @Module object | @InstallIn(SingletonComponent) | `provideStartRecordingUseCase(...)` | StartRecordingUseCase | RecordingRepository, ContextAnalysisRepository |
| UseCaseModule | @Module object | @InstallIn(SingletonComponent) | Additional use case providers | [Action][Entity]UseCase | Domain repositories and data sources |
| NetworkModule | @Module object | @InstallIn(SingletonComponent) | `provideRetrofit(OkHttp)` | Retrofit instance | OkHttpClient, base URL |
| NetworkModule | @Module object | @InstallIn(SingletonComponent) | `provideOkHttp()` | OkHttpClient | Interceptors, timeouts |
| AnalyticsModule | @Module object | @InstallIn(SingletonComponent) | `provideAnalyticsTracker()` | AnalyticsTracker | Firebase Analytics |
| AnalyticsModule | @Module object | @InstallIn(SingletonComponent) | `provideCrashReporter()` | CrashReporter | Firebase Crashlytics |
| ViewModelFactoryModule | @Module object | @InstallIn(SingletonComponent) | Custom factory provider (if needed) | ViewModelFactory | ViewModel constructors |

**Module Annotations & Scoping Rules:**
- All providers use `@Singleton` scope within SingletonComponent
- `@Module` classes decorated with `@InstallIn(SingletonComponent::class)`
- Use `@Provides` for `object` modules (factory functions)
- Use `@Binds` for `interface` modules (implementation binding)
- No return statements in method bodies; annotations define binding behavior
- Dependencies resolved automatically via Hilt's component graph

**Scoping & Injection Points:**
- **@Singleton**: Database, DataStore, all repositories, all DAOs (stateless, safe to share)
- **Default (Unscoped)**: ViewModels automatically scoped to activity lifetime by Hilt Navigation Compose
- **No @ActivityScoped in v1** (Hilt Navigation Compose handles ViewModel scoping)
- **Injected into**: ViewModels via constructor `@Inject`, data sources via constructor `@Inject`

**Key Injection Points:**
- Activities: none (Compose used)
- Composables: via LocalContext.current + hiltViewModel()
- ViewModels: direct @Inject constructor
- Services: @Inject constructor
- Repositories: @Inject constructor

**Scopes Used:**
- @Singleton: Database, DataStore, Hilt navigation graph
- @ActivityScoped: ViewModels (scoped to activity lifetime)
- Unscoped (default): DTOs, lightweight objects

---
---

## 10. Navigation

### 10.1 Routes

| Route | Composable | Arguments | Type | Purpose |
|-------|-----------|-----------|------|---------|
| `/splash` | SplashScreen() | - | Destination | App launch, init check |
| `/onboarding/{step}` | OnboardingScreen(step) | step: String (1–4) | Destination | Permissions, language, tutorial |
| `/home` | HomeScreen() | - | Destination | Main recording interface |
| `/search` | SearchScreen() | - | Destination | Manual search + browse |
| `/favorites` | FavoritesScreen() | - | Destination | Bookmarked clips |
| `/settings` | SettingsScreen() | - | Destination | App preferences |
| `/about` | AboutScreen() | - | Destination | App info, licenses |
| `/audio/{id}` | AudioDetailScreen(id) | id: Long | Destination | Audio clip detail, metadata |
| `/history` | HistoryScreen() | - | Destination | Session history (P2) |
| `/history/{sessionId}` | SessionDetailScreen(sessionId) | sessionId: Long | Destination | Session details, transcript (P2) |
| `/audio/{id}` | AudioDetailScreen(id) | id: Long | Destination | Audio clip detail player |

### 10.2 Navigation Graph (Pseudo-Code)
```
NavHost(startDestination = "/splash") {
  composable("/splash") { SplashScreen(onComplete = { route -> navigate(route) }) }
  
  composable("/onboarding/{step}") { backStackEntry ->
    val step = backStackEntry.arguments?.getString("step") ?: "1"
    OnboardingScreen(step = step, onNext = { ... }, onSkip = { navigate("/home") })
  }
  
  composable("/home") { HomeScreen(onNavigate = { route -> navigate(route) }) }
  composable("/search") { SearchScreen(onNavigate = { route -> navigate(route) }) }
  composable("/favorites") { FavoritesScreen(onNavigate = { route -> navigate(route) }) }
  composable("/settings") { SettingsScreen(onNavigate = { route -> navigate(route) }) }
  composable("/about") { AboutScreen(onNavigate = { navigate(-1) }) }
  
  composable("/audio/{id}") { backStackEntry ->
    val id = backStackEntry.arguments?.getLong("id") ?: return@composable
    AudioDetailScreen(id = id, onClose = { navigate(-1) })
  }
  
  composable("/history") { HistoryScreen(onNavigate = { route -> navigate(route) }) }
  composable("/history/{sessionId}") { backStackEntry ->
    val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: return@composable
    SessionDetailScreen(sessionId = sessionId, onClose = { navigate(-1) })
  }
}
```

### 10.3 Navigation Rules
- Always use `navigate(route)` for forward, `navigate(-1)` for back
- Splash → Onboarding (first launch, checked via SharedPreferences) OR Home (returning)
- Home is root; all major routes branch from Home via FAB/nav bar
- Back button uses system back handler
- Deep links: notification tap → `/audio/{id}` or `/history/{sessionId}`
- No nested nav graphs in v1 (flat structure)

---
---

## 11. Design System

### 11.1 Color Tokens (Light & Dark)

**Primary**
- Primary: #6750A4 (purple, brand color)
- Primary Container: #EADDFF (light purple)
- On Primary: #FFFFFF (white text on primary)

**Secondary**
- Secondary: #625B71 (dark purple)
- Secondary Container: #E8DEF8 (light secondary)

**Tertiary**
- Tertiary: #7D5260 (pink)
- Tertiary Container: #FFD8E4 (light pink)

**Neutral** (grays)
- Surface: #FFFBFE (white)
- On Surface: #1C1B1F (dark text)
- Outline: #79747E (medium gray border)
- Outline Variant: #CAC7D0 (light gray border)
- Scrim: #000000 (black overlay, low alpha)

**Semantic**
- Success: #2BB94D (green, for thumbs-up)
- Error: #B3261E (red, for errors)
- Warning: #F9A825 (orange, for warnings)

**Dark Mode Overrides**
- Surface: #1C1B1F (dark)
- On Surface: #E6E1E6 (light text)
- Primary: #D0BCFF (light purple)
- Secondary: #CCC7D8 (light secondary)

### 11.2 Typography

| Type | Font | Size | Weight | Line Height | Use |
|------|------|------|--------|-------------|-----|
| Display Large | Roboto | 57 sp | 700 | 64 sp | App title, hero text |
| Display Medium | Roboto | 45 sp | 700 | 52 sp | Section headers |
| Display Small | Roboto | 36 sp | 700 | 44 sp | Screen titles |
| Headline Large | Roboto | 32 sp | 700 | 40 sp | Major headings |
| Headline Medium | Roboto | 28 sp | 700 | 36 sp | Subheadings |
| Headline Small | Roboto | 24 sp | 700 | 32 sp | Card titles |
| Title Large | Roboto | 22 sp | 700 | 28 sp | Dialog titles, suggestion card titles |
| Title Medium | Roboto | 16 sp | 700 | 24 sp | Secondary titles |
| Title Small | Roboto | 14 sp | 700 | 20 sp | Labels, chip text |
| Body Large | Roboto | 16 sp | 400 | 24 sp | Body text, descriptions |
| Body Medium | Roboto | 14 sp | 400 | 20 sp | Secondary body text |
| Body Small | Roboto | 12 sp | 400 | 16 sp | Small text, captions |
| Label Large | Roboto | 14 sp | 700 | 20 sp | Button text |
| Label Medium | Roboto | 12 sp | 700 | 16 sp | Small button text |
| Label Small | Roboto | 11 sp | 700 | 16 sp | Tiny button text, badges |

### 11.3 Spacing Scale
```
0 dp (no space)
4 dp (xs)
8 dp (sm)
12 dp (md)
16 dp (lg)
20 dp (xl)
24 dp (2xl)
32 dp (3xl)
48 dp (4xl)
```

### 11.4 Component Library (Jetpack Compose)

**Base Components (Material 3)**
- Button (filled, outlined, text, elevated)
- Card (filled, outlined, elevated)
- TextField (outlined, filled)
- Chip (input, suggestion, assist, filter)
- Icon + IconButton
- ProgressIndicator (linear, circular)
- Slider
- Switch
- RadioButton + Checkbox

**Custom Components**
- SuggestionCard: title, category icon, duration, waveform, tap/bookmark actions
- RecordingIndicator: pulsing mic icon, timestamp, stop button
- WaveformVisualizer: animated bars showing audio amplitude
- AudioPlayer: playback controls, progress bar, skip/rewind
- EmptyStateCard: illustration, message, CTA
- PermissionBanner: permission denial message + settings link
- SessionListItem: date, duration, suggestion count, tap to detail

### 11.5 Theming

**Material 3 Theme (Compose)**
```
ColorScheme (light + dark variants auto-generated)
Typography (via MaterialTheme.typography)
Shapes (default rounded corners 12 dp for cards)
```

**Custom Theme Composition**
```
SoundSnapTheme(
  colorScheme = if (isDarkMode) darkColorScheme() else lightColorScheme(),
  typography = Typography(...),
  shapes = Shapes(...)
)
```

**Dark Mode Support**
- Follow system dark mode setting (optional toggle in settings P2)
- All colors have dark mode variants defined
- Images/illustrations adapt via scrim overlay

---
---

## 12. Build Configuration

### 12.1 Root `build.gradle.kts`
```gradle
plugins {
  id("com.android.application") version "9.1.0" apply false
  id("com.android.library") version "9.1.0" apply false
  kotlin("android") version "2.3.20" apply false
  kotlin("plugin.serialization") version "2.3.20" apply false
  id("com.google.hilt.android") version "2.56" apply false
  id("com.google.devtools.ksp") version "2.3.6-1.0.20" apply false
  id("com.google.firebase.crashlytics") version "3.0.1" apply false
  id("io.gitlab.arturbosch.detekt") version "1.23.8" apply false
  id("com.diffplug.spotless") version "7.0.0-beta.1" apply false
}

allprojects {
  repositories {
    google()
    mavenCentral()
    maven { url = uri("https://jitpack.io") }
  }
}

subprojects {
  apply(plugin = "io.gitlab.arturbosch.detekt")
  detekt {
    config.setFrom(file("$rootDir/detekt.yml"))
    buildUponDefaultConfig = true
  }
}
```

### 12.2 App Module `build.gradle.kts`
```gradle
plugins {
  id("com.android.application")
  kotlin("android")
  kotlin("plugin.serialization")
  id("com.google.hilt.android")
  id("com.google.devtools.ksp")
  id("com.google.firebase.crashlytics")
  id("com.diffplug.spotless")
}

android {
  namespace = "com.soundsnap.app"
  compileSdk = 36

  defaultConfig {
    applicationId = "com.soundsnap.app"
    minSdk = 26
    targetSdk = 36
    versionCode = 1
    versionName = "1.0.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

    vectorDrawables {
      useSupportLibrary = true
    }

    buildConfigField("String", "API_BASE_URL", "\"https://api.soundsnap.local/\"")
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      isDebuggable = true
      applicationIdSuffix = ".debug"
      debuggable = true
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
  }

  kotlinOptions {
    jvmTarget = "21"
  }

  buildFeatures {
    compose = true
    buildConfig = true
  }

  composeOptions {
    kotlinCompilerExtensionVersion = "1.5.16"
<!-- addressed: C-4-018 -->
  }

  packaging {
    resources {
      excludes += setOf(
        "META-INF/proguard/androidx-*.pro",
        "META-INF/AL2.0",
        "META-INF/LGPL2.1"
      )
    }
  }

  signingConfigs {
    create("release") {
      storeFile = file(System.getenv("KEYSTORE_FILE") ?: "keystore.jks")
      storePassword = System.getenv("KEYSTORE_PASSWORD") ?: ""
      keyAlias = System.getenv("KEY_ALIAS") ?: ""
      keyPassword = System.getenv("KEY_PASSWORD") ?: ""
    }
  }
}

dependencies {
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.splashscreen)

  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.navigation.compose)

  implementation(libs.hilt.android)
  implementation(libs.hilt.navigation.compose)
  ksp(libs.hilt.compiler)

  implementation(libs.retrofit)
  implementation(libs.retrofit.serialization)
  implementation(libs.okhttp)

  implementation(libs.androidx.room.runtime)
  ksp(libs.androidx.room.compiler)
  implementation(libs.androidx.room.ktx)

  implementation(libs.androidx.datastore.preferences)

  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.kotlinx.datetime)
  implementation(libs.kotlinx.serialization.json)

  implementation(libs.coil)

  implementation(libs.timber)
  implementation(platform(libs.firebase.bom))
  implementation(libs.firebase.crashlytics)
  implementation(libs.firebase.analytics)

  implementation(libs.google.mlkit.speech.recognition)

  testImplementation(libs.junit.jupiter.api)
  testRuntimeOnly(libs.junit.jupiter.engine)
  testImplementation(libs.mockk)
  testImplementation(libs.turbine)
  testImplementation(libs.robolectric)
  testImplementation(libs.kotlinx.coroutines.test)

  androidTestImplementation(libs.androidx.test.espresso.core)
  androidTestImplementation(libs.androidx.test.runner)
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}

spotless {
  kotlin {
    target("src/**/*.kt")
    ktlint("0.52.1")
  }
  kotlinGradle {
    target("*.kts")
    ktlint("0.52.1")
  }
}
```

### 12.3 `libs.versions.toml`
```toml
[versions]
kotlin = "2.3.20"
androidGradlePlugin = "9.1.0"
composeBom = "2026.03.00"
material3 = "1.4.0"
navigationCompose = "2.9.7"
lifecycle = "2.10.0"
activityCompose = "1.10.1"
coreKtx = "1.16.0"
datastore = "1.2.1"
workManager = "2.11.2"
splashscreen = "1.2.0-alpha03"
hilt = "2.56"
hiltNavigationCompose = "1.2.0"
room = "2.8.4"
ksp = "2.3.6-1.0.20"
retrofit = "3.0.0"
okhttp = "5.3.0"
kotlinxSerializationJson = "1.11.0"
kotlinxCoroutines = "1.10.2"
kotlinxDatetime = "0.6.2"
coil = "3.4.0"
junitJupiter = "6.0.3"
mockk = "1.14.2"
turbine = "1.2.1"
robolectric = "4.16.1"
espresso = "3.7.0"
detekt = "1.23.8"
ktlint = "12.1.2"
timber = "5.0.1"
firebaseBom = "34.12.0"
mlKitSpeechRecognition = "16.6.0"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycle" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-splashscreen = { group = "androidx.core", name = "core-splashscreen", version.ref = "splashscreen" }

androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3", version.ref = "material3" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }

hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-compiler", version.ref = "hilt" }
hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version.ref = "hiltNavigationCompose" }

androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }

androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }

retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-serialization = { group = "com.squareup.retrofit2", name = "converter-kotlinx-serialization", version.ref = "retrofit" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }

kotlinx-serialization-json = { group = "org.jetbrains.kotlinx", name = "kotlinx-serialization-json", version.ref = "kotlinxSerializationJson" }
kotlinx-coroutines-core = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-core", version.ref = "kotlinxCoroutines" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "kotlinxCoroutines" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "kotlinxCoroutines" }
kotlinx-datetime = { group = "org.jetbrains.kotlinx", name = "kotlinx-datetime", version.ref = "kotlinxDatetime" }

coil = { group = "io.coil-kt.coil3", name = "coil", version.ref = "coil" }

junit-jupiter-api = { group = "org.junit.jupiter", name = "junit-jupiter-api", version.ref = "junitJupiter" }
junit-jupiter-engine = { group = "org.junit.jupiter", name = "junit-jupiter-engine", version.ref = "junitJupiter" }
mockk = { group = "io.mockk", name = "mockk", version.ref = "mockk" }
turbine = { group = "app.cash.turbine", name = "turbine", version.ref = "turbine" }
robolectric = { group = "org.robolectric", name = "robolectric", version.ref = "robolectric" }

androidx-test-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espresso" }
androidx-test-runner = { group = "androidx.test", name = "runner", version = "1.8.1" }
androidx-compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }

timber = { group = "com.jakewharton.timber", name = "timber", version.ref = "timber" }
firebase-bom = { group = "com.google.firebase", name = "firebase-bom", version.ref = "firebaseBom" }
firebase-crashlytics = { group = "com.google.firebase", name = "firebase-crashlytics-ktx" }
firebase-analytics = { group = "com.google.firebase", name = "firebase-analytics-ktx" }

google-mlkit-speech-recognition = { group = "com.google.mlkit", name = "speech-recognition", version.ref = "mlKitSpeechRecognition" }

[bundles]
androidx-compose = ["androidx-compose-ui", "androidx-compose-material3"]
```

### 12.4 `AndroidManifest.xml` (App)
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
  xmlns:tools="http://schemas.android.com/tools"
  package="com.soundsnap.app">

  <!-- Required Permissions -->
  <uses-permission android:name="android.permission.RECORD_AUDIO" />
  <uses-permission android:name="android.permission.INTERNET" />
  
  <!-- Optional Permissions -->
  <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
  
  <!-- Features (not required for app to function) -->
  <uses-feature
    android:name="android.hardware.microphone"
    android:required="false" />

  <application
    android:allowBackup="true"
    android:dataExtractionRules="@xml/data_extraction_rules"
    android:fullBackupContent="@xml/backup_schemes"
    android:icon="@mipmap/ic_launcher"
    android:label="@string/app_name"
    android:roundIcon="@mipmap/ic_launcher_round"
    android:supportsRtl="true"
    android:theme="@style/Theme.SoundSnap"
    android:usesCleartextTraffic="false"
    tools:targetApi="31">

    <activity
      android:name="com.soundsnap.MainActivity"
      android:exported="true"
      android:theme="@style/Theme.SoundSnap">
      <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
      </intent-filter>
    </activity>

    <!-- Firebase (crash reporting, analytics) -->
    <meta-data
      android:name="firebase_crashlytics_collection_enabled"
      android:value="true" />

    <meta-data
      android:name="com.google.android.gms.version"
      android:value="@integer/google_play_services_version" />

  </application>

</manifest>
```

### 12.5 ProGuard Rules

<\!-- addressed: C-2-007 -->

**Expanded ProGuard Configuration for Reflection-Heavy Libraries:**

```proguard
# Kotlinx Serialization — CRITICAL for JSON encoding/decoding
-keep class kotlin.reflect.** { *; }
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class * {
    *** *Serializer(...);
}
-keepclasseswithmembers class * {
    kotlinx.serialization.SerializableKt *;
}
-keep @kotlinx.serialization.Serializable class * {
    *;
}

# Retrofit 3.x + Kotlinx Serialization Converter
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}
-keep interface retrofit2.** { *; }

# DataStore Preferences & Proto
-keep class androidx.datastore.** { *; }
-keepclassmembers class * {
    *** dataStore(...);
}

# ML Kit Speech Recognizer (specific rules, not generic)
-keep class com.google.mlkit.nl.languageid.** { *; }
-keep class com.google.mlkit.vision.** { *; }
-keep class com.google.mlkit.nl.translate.** { *; }

# Room Entity Annotations (fully guarded)
-keep @androidx.room.Entity class * {
    @androidx.room.PrimaryKey <fields>;
    @androidx.room.ColumnInfo <fields>;
    @androidx.room.Embedded <fields>;
    @androidx.room.Relation <fields>;
}
-keep @androidx.room.Dao interface * { *; }
-keepclasseswithmembers class * {
    @androidx.room.Insert <methods>;
    @androidx.room.Update <methods>;
    @androidx.room.Delete <methods>;
    @androidx.room.Query <methods>;
}

# Firebase Modules (Crashlytics, Analytics, Remote Config)
-keep class com.google.firebase.** { *; }
-keepclassmembers class * {
    @com.google.firebase.database.Exclude <fields>;
}

# Coroutines
-keep class kotlinx.coroutines.** { *; }
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
```

**Build Verification (CI/CD Check):**
- Release APK build: `./gradlew bundleRelease`
- Crash injection test: JSON export/import, library loading, embedding search
- APK analysis: verify critical classes not obfuscated (e.g., check with `apktool d` or Android Studio APK analyzer)
- Automated check: fail build if @Serializable classes found obfuscated in release APK

---
### 12.6 Gradle Wrapper (`gradle/wrapper/gradle-wrapper.properties`)
```
distributionBase=GRADLE_USER_HOME
distributionPath=gradle-wrapper
distributionUrl=https\://services.gradle.org/distributions/gradle-9.3.1-bin.zip
networkTimeout=10000
zipStoreBase=GRADLE_USER_HOME
zipStorePath=gradle-wrapper
```

### 12.7 Feature Module Example (`feature:recording/build.gradle.kts`)
```gradle
plugins {
  id("com.android.library")
  kotlin("android")
  kotlin("plugin.serialization")
  id("com.google.hilt.android")
  id("com.google.devtools.ksp")
}

android {
  namespace = "com.soundsnap.feature.recording"
  compileSdk = 36

  defaultConfig {
    minSdk = 26
    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
  }

  kotlinOptions {
    jvmTarget = "21"
  }

  buildFeatures {
    compose = true
  }
}

dependencies {
  // Internal modules
  implementation(project(":domain"))
  implementation(project(":data"))
  implementation(project(":core:ui"))
  implementation(project(":core:common"))

  // AndroidX
  implementation(libs.androidx.lifecycle.runtime.ktx)

  // Compose
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.navigation.compose)

  // Hilt
  implementation(libs.hilt.android)
  implementation(libs.hilt.navigation.compose)
  ksp(libs.hilt.compiler)

  // Coroutines
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.kotlinx.coroutines.android)

  // Testing
  testImplementation(libs.junit.jupiter.api)
  testImplementation(libs.mockk)
  testImplementation(libs.turbine)
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}
```

---
---

## 13. Tech Stack

| Library | Version | Category | Purpose | Compatibility |
|---------|---------|----------|---------|---|
| Kotlin | 2.3.20 | Language | Primary language, coroutines, serialization | AGP 9.1.0+ |
| Android Gradle Plugin | 9.1.0 | Build | Gradle plugin for Android | Gradle 9.3.1+ |
| Gradle | 9.3.1 | Build | Build system | Java 21+ |
| Jetpack Compose BOM | 2026.03.00 | UI | UI framework, declarative | minSdk 21+ |
| Material 3 | 1.4.0 | UI | Material Design components | Compose 2024.x+ |
| Navigation Compose | 2.9.7 | Navigation | In-app routing | Compose 2024.x+ |
| Lifecycle | 2.10.0 | Android | Lifecycle-aware components | minSdk 19+ |
| Activity Compose | 1.10.1 | Android | Activity binding for Compose | minSdk 14+ |
| Core KTX | 1.16.0 | Android | Extension functions, KTX utilities | minSdk 14+ |
| DataStore Preferences | 1.2.1 | Persistence | Key-value preferences (successor to SharedPrefs) | minSdk 14+ |
| WorkManager | 2.11.2 | Background | Deferred/periodic tasks | minSdk 14+ |
| Splash Screen | 1.2.0-alpha03 | UI | Splash screen API | API 31+ |
| Hilt | 2.56 | DI | Dependency injection framework | minSdk 14+ |
| Hilt Navigation Compose | 1.2.0 | DI | Hilt integration with Compose Navigation | Hilt 2.4x+ |
| Room | 2.8.4 | Database | Local SQLite ORM | minSdk 14+ |
| KSP | 2.3.6-1.0.20 | Annotation Processing | Kotlin symbol processing (KSP processor) | Kotlin 2.3.x+ |
| Retrofit | 3.0.0 | Networking | REST client (future API) | minSdk 21+ |
| OkHttp | 5.3.0 | Networking | HTTP client, interceptors | minSdk 21+ |
| Kotlinx Serialization JSON | 1.11.0 | Serialization | JSON encoding/decoding | Kotlin 2.0+ |
| Kotlinx Coroutines | 1.10.2 | Async | Coroutines, structured concurrency | Kotlin 1.7+ |
| Kotlinx DateTime | 0.6.2 | Time | Date/time utilities | Kotlin 1.6+ |
| Coil 3 | 3.4.0 | Image Loading | Async image loading & caching | minSdk 21+ |
| Timber | 5.0.1 | Logging | Structured logging | minSdk 14+ |
| Firebase BOM | 34.12.0 | Observability | Firebase services aggregator | minSdk 21+ |
| Firebase Crashlytics | (via BOM) | Crash Reporting | Crash tracking & reporting | minSdk 21+ |
| Firebase Analytics | (via BOM) | Analytics | Event tracking | minSdk 21+ |
| ML Kit Speech Recognition | 16.6.0 | ML | On-device speech-to-text | minSdk 21+ |
| JUnit Jupiter | 6.0.3 | Testing | Modern JUnit 5 framework | Java 11+ |
| MockK | 1.14.2 | Testing | Kotlin mocking library | Kotlin 1.3+ |
| Turbine | 1.2.1 | Testing | Flow testing helper | Kotlin 1.5+, coroutines 1.6+ |
| Robolectric | 4.16.1 | Testing | Android unit test framework | API 16+ |
| Espresso | 3.7.0 | Testing | UI testing (instrumented) | minSdk 18+ |
| Detekt | 1.23.8 | Code Quality | Static code analysis | Kotlin 1.6+ |
| ktlint (via Spotless) | 12.1.2 | Code Style | Kotlin linter & formatter | Kotlin 1.7+ |
| Firebase Crashlytics Plugin | 3.0.1 | Build | Gradle plugin for Crashlytics | minSdk 21+ |

**Compatibility Matrix:**
- All libraries compatible with minSdk 26 (Android 8.0)
- Target API 36 (Android 15)
- Java 21 compilation target
- No deprecated API usage

---
---

## 14. Security & Privacy

### 14.1 Data Handling
<\!-- addressed: C-4-012 -->

<\!-- addressed: C-1-011 -->

**Encryption at Rest:**
- DataStore preferences encrypted using `EncryptedSharedPreferences` from androidx.security (v1 requirement, not deferred to P2)
- Keys: app_language, mic_sensitivity, playback_volume, etc. all encrypted
- Encryption key managed by Android Keystore (hardware-backed if available)
- Implementation: Use `EncryptedSharedPreferences.create(...)` in AppModule or native DataStore encryption via `EncryptedFile`
- Room database encryption optional in v1, planned for P2 via SQLCipher

**Raw Audio:**
- NEVER stored locally
- NEVER transmitted to cloud
- Streamed directly to ML Kit on-device speech recognizer
- Discarded after processing (no cache)

**Transcripts:**
- Stored locally in encrypted Room database (optional SQLCipher in P2)
- User can view own transcripts anytime
- User can delete transcripts (cascades to suggestions, playbacks)
- Not shared without explicit user action

**Audio Metadata:**
- Stored in Room: clip titles, descriptions, tags, embeddings, popularity scores
- Not sensitive (public metadata)
- Bundled with app or downloaded from trusted source

**User Preferences:**
- Stored in DataStore (local, unencrypted in v1; encrypted in P2)
- Language, mic sensitivity, volume, category filters
- Not uploaded

**Session/Playback Data:**
- Stored locally in Room
- Timestamps, playback counts, user ratings
- Exported as JSON on user request (email/share)
- Not uploaded to cloud in v1

### 14.2 Permissions

<\!-- addressed: C-1-012 -->

**Required:**
- `android.permission.RECORD_AUDIO`: Microphone access
  - **Runtime Permission Flow**: Prompt on first recording attempt → If denied, show rationale dialog with explanation ("SoundSnap needs to hear your conversation") + "Open Settings" link → User can re-request from Settings screen anytime
  - Graceful fallback if denied: Show permission banner "Enable microphone in Settings to record" with button
  - Store permission grant/deny state in DataStore for tracking
- `android.permission.INTERNET`: Library download, future API calls
  - Requested in onboarding (step 3)
  - Graceful degradation if denied: use cached library subset

**Optional:**
- `android.permission.POST_NOTIFICATIONS`: Suggestion notifications (P2)
  - Explicit consent required before requesting (Section 3.5)
  - Stored with timestamp in DataStore for compliance
  - Not essential for core functionality

**Clarifications:**
- `READ_MEDIA_AUDIO` NOT required (all audio clips bundled/downloaded into app cache or internal storage, no access to user's music library)
- API 33+ (Android 13+): POST_NOTIFICATIONS is runtime-dangerous; pre-33 uses legacy notification access

**Test Case Added:**
- Deny RECORD_AUDIO → Show rationale + "Open Settings" link → Navigate to Settings → Grant permission → Resume recording → Verify recording works


### 14.3 Network Security

- All traffic over HTTPS (no cleartext)
- Certificate pinning (optional, P2)

<\!-- addressed: C-3-10 -->

**TLS 1.2+ Enforcement (v1 Security Hardening):**
```text
@Provides
@Singleton
fun provideOkHttpClient(): OkHttpClient =
    OkHttpClient.Builder()
        .minTlsVersion(TlsVersion.TLS_1_2)
        .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS))
        .build()
```
**P2 Certificate Pinning Plan**: SPKI pinning via TrustKit or Retrofit interceptor
**Owner**: Backend / Security | **Timeline**: v1.0 critical

- No sensitive data in URL parameters
- No API keys hardcoded; use environment variables for CI/CD
- OkHttp interceptor for request/response logging (DEBUG only, no PII)

### 14.4 Code Security

- No hardcoded secrets or API keys
- ProGuard obfuscation enabled in release builds
- No sensitive logs in production (Timber + BuildConfig.DEBUG checks)
- No SQL injection (Room uses parameterized queries)
- Input validation for search queries (prevent crashes)

### 14.5 Privacy Policy & Legal
<\!-- addressed: C-4-002 -->

<\!-- addressed: C-1-001 -->

**Dutch Privacy Statement (Verklaring Gegevensbescherming):**
Required under AVG (Dutch implementation of GDPR) Articles 13/14. Must be in Dutch language and accessible in-app.

Contents:
1. **Lawful Basis**: Microphone + transcript storage basis (e.g., "Noodzakelijk voor uitvoering van diensten" / "Necessary for service provision")
2. **Data Collected**: 
   - Microphone audio (streamed to ML Kit, not stored)
   - Transcripts (stored 90 days, then auto-deleted)
   - Session metadata (start/end time, suggestions shown, playback history)
3. **Data Subject Rights** (in Dutch):
   - **Inzage** (Access): User can view all stored data anytime in app
   - **Rectificatie** (Correction): User can delete sessions
   - **Verwijdering** (Deletion): User can delete all data via Settings
   - **Dataportabiliteit** (Portability): User can export session data as JSON
   - **Bezwaar** (Objection): User can opt-out of analytics via Settings
4. **Data Retention**: Transcripts 90 days, sessions 1 year (auto-deleted), crash logs 90 days (Firebase default)
5. **Third-Party Processing**: Firebase Crashlytics, Firebase Analytics (no data uploaded to third parties except crash/analytics)
6. **DPIA Summary**: If DPIA conducted, document summary
7. **Contact**: Email address for data subject requests (e.g., privacy@soundsnap.app)

**Implementation:**
- In-app link in Settings or About screen → opens Dutch privacy statement
- Store Dutch text in strings-nl.xml and English in strings.xml
- Make accessible via WebView or in-app page

**English Privacy Policy**: Standard GDPR-compliant English version covering same topics

- Terms of Service: link in About screen
- GDPR compliance: users can export/delete all data anytime
- No third-party analytics that track individual users (Firebase Analytics only for aggregate event counts)
- Transparency: inform users what data is collected, how it's used

### 14.6 Data Retention
<\!-- addressed: C-4-005 -->

<\!-- addressed: C-1-013 -->

**Automatic Deletion via WorkManager (v1):**
- Schedule daily WorkManager task (PeriodicWorkRequest, interval 24 hours) to check and delete old data
- Session transcripts: keep for 90 days, auto-delete on day 91
  - Add Room column `deletion_scheduled_at` (Long, nullable timestamp)
  - When transcript deleted, log to local audit table with timestamp
  - UI shows "Scheduled for deletion" state in session history before actual deletion
- Playback history: keep for 1 year, auto-clean older entries
- Favorites: indefinite (user owns these)
- Crash logs: Firebase Crashlytics defaults (90 days)
- User can manually delete anytime via Settings
- Add Room migration v2: add `deletion_scheduled_at` column to RecordingSession

**Test Case:**
- Insert RecordingSession with start_time = 91 days ago
- Manually trigger WorkManager task
- Verify session deleted and audit log entry created

### 14.7 Third-Party Libraries

- Vet all dependencies for security issues (e.g., OWASP)
- Use Gradle dependency vulnerability scanning in CI
- Keep dependencies updated
- No monetization SDKs (no ads, analytics SDKs) in v1

---
---

## 15. Observability

<\!-- addressed: C-1-014 -->

<\!-- addressed: C-2-006 -->

### 15.0 Feature Flags (P1 Requirement)

**Simple On-Device Feature Flags:**
- Implement endpoint call: app calls `/config` on startup (HTTP GET)
- Cache result in DataStore (refresh every 24 hours)
- Fallback: default flags if endpoint unreachable
- Flags:
  - `enable_suggestion_engine` (bool, default true)
  - `enable_analytics` (bool, default true)
  - `enable_notifications` (bool, default true)
  - `crash_threshold_percent` (float, default 0.05 = 0.05% crash rate)

**Kill-Switch Protocol:**
- Monitor crash rate in Firebase Crashlytics dashboard
- If crash rate >0.05%, manually update `/config` endpoint to set `enable_suggestion_engine = false`
- App will disable suggestions on next config fetch (within 24 hours, or immediately if using push notification)
- Create run-book: "Suggestion engine kills app" → disable flag within 15 minutes, prepare hotfix

### 15.1 Logging (Timber)

**Log Levels:**
- DEBUG: method entry/exit, state changes, user actions (DEV only)
- INFO: lifecycle events, session start/stop, library updates (user-facing)
- WARN: degraded mode (offline), missing data, recoverable errors
- ERROR: crashes, unhandled exceptions, fatal errors

**Privacy-Respecting Logs:**
- Never log raw audio, transcripts containing user data, API keys
- Log clip IDs, not titles (generic reference)
- Log session ID, not user identity
- Strip PII before upload

**Release Builds:**
- Only INFO, WARN, ERROR to console
- DEBUG suppressed via ProGuard rule
- Timber configured with Crashlytics tree for error reporting

### 15.2 Crash Reporting (Firebase Crashlytics)

**Automatic:**
- Unhandled exceptions reported
- ANR (Application Not Responding) detected
- Crash rate dashboard in Firebase Console

**Custom Events:**
- Non-fatal errors: "PermissionDenied", "LibraryDownloadFailed", "AudioPlaybackInterrupted"
- Logged with context (session ID, feature, error code)

**Data Retention:** 90 days (Firebase default)

<\!-- addressed: C-2-013 -->

### 15.3 Analytics Events, Privacy Classification & Consent Audit Trail
<\!-- addressed: C-4-003 -->

<\!-- addressed: C-2-014 -->

**Event Catalog with PII Classification:**

| Event Name | Properties | Classification | Rotation/Retention |
|------------|-----------|-----------------|-------------------|
| `session_start` | `session_id` (UUID v4), `language`, `timestamp` | INDIVIDUAL | session_id rotated weekly |
| `recording_started` | `session_id`, `duration_target_ms` | INDIVIDUAL | 90 days |
| `suggestion_displayed` | `clip_id`, `similarity_score`, `position` (1–5) | AGGREGATE | 90 days |
| `suggestion_played` | `clip_id`, `playtime_ms`, `auto_vs_manual` flag | AGGREGATE | 90 days |
| `favorite_added` | `clip_id`, `timestamp` | INDIVIDUAL | 90 days |
| `app_crash` | `error_type`, `stacktrace` (PII-scrubbed), `version` | AGGREGATE | 30 days |
| `onboarding_step_completed` | `step_name`, `timestamp`, `language` | AGGREGATE | 1 year |
| `analytics_consent_given` | `timestamp`, `policy_version` | INDIVIDUAL (consent audit) | permanent audit log |

**Session ID Management (Anti-Tracking):**
- Generation: `UUID.randomUUID().toString()` (NOT device ID, NOT user email)
<\!-- addressed: C-4-006 -->
- Rotation: automatic weekly or on app restart (whichever sooner)
- User preference: Settings → Privacy → toggle "Rotate session ID now" (manual rotation)
- Audit trail: rotation events logged but not sent to Firebase Analytics
  ```text
  suspend fun rotateSessionId() {
      val newSessionId = UUID.randomUUID().toString()
      analyticsRepo.logInternalEvent("SESSION_ID_ROTATED", mapOf(
          "timestamp" to System.currentTimeMillis(),
          // New session_id NOT included in event (internal audit only)
      ))
      preferences.setSessionId(newSessionId)
  }
  ```

**Firebase Analytics Activation & Consent (Cookiewet/AVG Compliance):**
- Onboarding step 2 (after Permissions): "Enable analytics to help improve SoundSnap" checkbox (unchecked by default)
- User must explicitly check + confirm to enable analytics
- Code pattern:
  ```text
  @Provides
  @Singleton
  fun provideFirebaseAnalytics(context: Context, prefs: AppPreferences): FirebaseAnalytics {
      val analytics = FirebaseAnalytics.getInstance(context)
      
      // Respect user consent
      if (prefs.analyticsConsented()) {
          analytics.setAnalyticsCollectionEnabled(true)
      } else {
          analytics.setAnalyticsCollectionEnabled(false)
      }
      
      return analytics
  }
  ```

**Consent Audit Trail Storage:**
```text
// Room entity for consent tracking
@Entity
data class ConsentAuditLog(
    @PrimaryKey val id: Long = 0,
    val action: String,  // "ANALYTICS_ENABLED", "ANALYTICS_DISABLED"
    val timestamp: Long,
    val policyVersion: String,  // e.g., "v1.0", "v1.1"
    val userLocale: String
)

// DAO
@Dao
interface ConsentAuditLogDao {
    @Insert
    suspend fun logConsent(log: ConsentAuditLog)
    
    @Query("SELECT * FROM ConsentAuditLog ORDER BY timestamp DESC")
    fun getConsentHistory(): Flow<List<ConsentAuditLog>>
}

// Usage in onboarding
suspend fun onAnalyticsConsented(userConsented: Boolean) {
    val action = if (userConsented) "ANALYTICS_ENABLED" else "ANALYTICS_DISABLED"
    consentDao.logConsent(ConsentAuditLog(
        action = action,
        timestamp = System.currentTimeMillis(),
        policyVersion = "v1.0",
        userLocale = Locale.getDefault().toString()
    ))
    
    // Update Firebase setting
    firebaseAnalytics.setAnalyticsCollectionEnabled(userConsented)
}
```

**Firebase Analytics Anonymization Verification:**
- Play Console: Settings → Security & Privacy → User data privacy → verify "Analytics" configured
- In Firebase Console: Analytics settings → ensure `setUserId(null)` explicitly set (no user tracking)
- Verify: Crashlytics does NOT use Firebase user ID (separate from Analytics)

**Consent History UI (Settings → Privacy):**
- Display: list of consent actions with timestamp + policy version
- Downloadable: export consent history as PDF (for GDPR compliance proof)
- Clear history: offer manual clear (for privacy-conscious users), though records retained for 3 years audit trail

---

### 15.4 Performance Monitoring

**Key Metrics:**
- Suggestion latency (ms from end of speech to UI render)
- Playback start latency (ms from tap to audio output)
- Search latency (ms from query submit to results display)
- Memory usage (MB, sampled every 5 sec during recording)
- Battery drain (% per hour)
- Crash rate (crashes per session)
- ANR count (per day)

**Tools:**
- Firebase Performance Monitoring (P2)
- Custom Timber timestamps for latency tracking
- Profiler integration in Android Studio for dev

### 15.5 Feature Flags

**Not in v1; planned for P2:**
- Server-side toggles to enable/disable features
- A/B testing: suggestion algorithm variants
- Gradual rollout: new features to % of users

---
---

## 16. Testing Strategy

### 16.1 Unit Tests (70% of coverage target)

**Test Domain Layer:**
- Use cases (mock repositories)
- Entities and value objects
- Business logic (context analysis, matching algorithm)
- Example: `GetSuggestionsUseCaseTest` → test that context + library → top 5 matches

**Test Data Layer:**
- Repository implementations (mock DAOs, data sources)
- Mappers (entity ↔ DTO conversion)
- Example: `AudioRepositoryImplTest` → mock DAO, verify search results

**Framework:**
- JUnit Jupiter 6.0.3
- MockK for mocking
- Turbine for Flow testing
- No instrumentation runner (unit tests only)

**Example Structure:**
```
test/
  ├─ domain/
  │  ├─ usecase/GetSuggestionsUseCaseTest.kt
  │  ├─ usecase/StartRecordingUseCaseTest.kt
  │  └─ ...
  ├─ data/
  │  ├─ repository/AudioRepositoryImplTest.kt
  │  ├─ mapper/AudioMapperTest.kt
  │  └─ ...
  └─ util/TestData.kt (shared test fixtures)
```

### 16.2 Integration Tests (15% of coverage)

**Test Repository + DAO + Database:**
- Room database with in-memory instance
- Insert clips, query, verify results
- Cascade deletes, foreign key constraints
- Example: `AudioRepositoryRoomTest` → insert 10 clips, search by tag, verify results

**Test Repository + Remote Source:**
- Mock ML Kit STT, fake transcripts
- Verify transcript → suggestions pipeline
- Example: `SuggestionRepositoryIntegrationTest`

**Framework:**
- Robolectric for Android context
- Room's in-memory testing utilities
- JUnit Jupiter + MockK

### 16.3 UI Tests (10% of coverage, instrumented)

**Test Key Flows:**
- Home screen recording start/stop
- Suggestion card display
- Play button interaction
- Favorite button interaction
- Search screen query + results

**NOT Testing:**
- Jetpack Compose internals (Material3 works correctly)
- Navigation routing (Compose Navigation tested by Google)
- Theme/styling (visual, manual testing)

**Framework:**
- Espresso 3.7.0 for UI automation
- Compose UI Test utilities (`composeTestRule`)
- Run on emulator/device

**Example:**
```
androidTest/
  ├─ ui/
  │  ├─ HomeScreenTest.kt (recording start/stop)
  │  ├─ SuggestionCardTest.kt (play, favorite)
  │  └─ SearchScreenTest.kt (search interaction)
```

### 16.4 Test Data & Fixtures

**TestData.kt:**
- Sample AudioClip entities with metadata
- Sample RecordingSession with transcript
- Sample Suggestion objects
- Reusable across all test classes

### 16.5 Specialized Tests

**ML Kit Speech Recognition:**
- Mock ML Kit API (Google Cloud Testing framework)
- Verify transcript segments are parsed correctly

**Context Analysis (NLP):**
- Unit tests with hardcoded text + expected results
- Verify keyword extraction, sentiment, entity recognition
- Examples: positive/negative/neutral sentiment, common entities (person, place)

**Embedding Search:**
- Mock embedding vectors
- Verify cosine similarity calculation and ranking

### 16.6 Coverage Goals

- Domain layer: ≥80%
- Data layer: ≥70%
- Presentation/ViewModel: ≥50% (UI heavy, less critical)
- Overall: ≥70%

**Exclude:**
- Compose function bodies (layout, styling)
- Navigation setup
- Logging calls
- Getter/setter boilerplate

### 16.7 Test Execution

**CI/CD:**
- Unit + integration tests run on every push
- UI tests run on nightly build (slow, expensive)
- Code coverage report generated, fail if <70%

**Local Development:**
```bash
./gradlew test                          # Unit tests
./gradlew connectedAndroidTest          # UI tests on emulator
./gradlew testDebugUnitTest --coverage  # With coverage
```

---
---

## 17. Phased Development Plan (EXPANDED)

### Phase 1: Foundation & Core Loop (8 weeks)

**Goal:**
Establish the real-time speech-to-text engine, context analysis pipeline, suggestion matching system, and basic UI for recording, playback, and favorites. Users can record conversations, receive AI-powered audio suggestions in real-time, and save favorites. The core loop is: listen → analyze → suggest → play → save.

**Deliverables:**
- Fully functional speech-to-text pipeline (ML Kit, on-device, Dutch + English)
- Context extraction engine (keywords, entities, sentiment, topic detection)
- Audio library (300 clips, Room database, offline-accessible)
- Suggestion matching engine (tag-based + semantic embedding search)
- HomeScreen with recording UI and dynamic suggestion cards
- FavoritesScreen with bookmark management
- SettingsScreen with language, mic sensitivity, volume controls
- Onboarding flow (splash, permissions, library download, tutorial)
- Basic playback with waveform visualization
- Session management (record, stop, discard)
- Analytics foundation (Firebase Basic, event tracking)

**Phase 1 Validation Checklist (15+ items):**

**Project Setup & Infrastructure:**
- [ ] Project structure created: app, feature modules (recording, favorites, settings, onboarding), domain, data, core modules
- [ ] Gradle build configured with libs.versions.toml, R8 rules, bundle generation for AAB target
- [ ] CI/CD pipeline (GitHub Actions) created for PR checks (lint, unit tests, coverage)
- [ ] Android Studio project opens without errors; all dependencies resolve

**Module & Architecture:**
- [ ] Room database initialized with AudioClip, RecordingSession, Favorite, Suggestion entities and DAOs
- [ ] Hilt dependency injection configured across all modules; @HiltViewModel, @Singleton, @Module setups pass verification
- [ ] Navigation graph created with all Phase 1 routes (splash, onboarding, home, favorites, settings)
- [ ] ViewModel for HomeScreen created and tested (state management for recording, suggestions, context)

**Speech-to-Text Integration:**
- [ ] ML Kit speech recognizer initialized and configured for Dutch + English
- [ ] Audio input stream from microphone captured successfully (AudioRecord or MediaRecorder)
- [ ] STT transcripts appear within 2 seconds of speech (90th percentile latency verified in tests)
- [ ] Transcript output format standardized (String, with confidence scores where available)
- [ ] Fallback behavior tested: if STT fails, app recovers gracefully without crash

**Context Analysis:**
- [ ] NLP context engine integrated (keyword extraction, entity recognition, sentiment analysis)
- [ ] Keyword extraction yields 3-8 keywords per 30-word segment
- [ ] Entity recognition identifies people, places, objects from transcript
- [ ] Sentiment analysis assigns positive/negative/neutral with confidence >0.6
- [ ] Topic tagging produces 1-3 tags per segment (sports, food, relationships, etc.)
- [ ] Context analysis latency <500ms verified in performance tests

**Audio Library & Database:**
- [ ] Core library of 300 clips obtained (royalty-free, CC-licensed sources verified)
- [ ] Each clip metadata stored: title, description, category, tags array, duration, embedding vector (384-dimensional float array)
- [ ] Room database schema validated; AudioClip table populated with all 300 clips
- [ ] Library file size verified: bundled <50MB (if bundled) or download size <100MB (if downloaded on first run)
- [ ] Offline accessibility verified: app works without network after library is cached

**Suggestion Matching Engine:**
- [ ] Embedding model (distiluse-base-multilingual-cased-v2 or custom RoBERTa) selected and quantized for on-device use
- [ ] Embedding vectors pre-computed for all 300 clips and stored in AudioClip.embedding_vector
- [ ] Tag-based matching logic implemented: keywords from context matched against clip tags
- [ ] Semantic matching logic implemented: context converted to embedding, cosine similarity computed against clip embeddings
- [ ] Ranking formula (0.4 × tag_match + 0.6 × semantic_similarity) produces top 5 results
- [ ] Suggestion latency <2 seconds (90th percentile) verified with load tests
- [ ] Fallback for low-confidence results: if no semantic matches >0.7 threshold, return closest 1-3 by relevance

**Suggestion UI & Interaction:**
- [ ] SuggestionCard Composable created with title, category icon, duration, preview waveform
- [ ] Cards render in vertical scrollable container (max 3 visible at once, up to 5 cards queryable)
- [ ] Card tap reveals play/bookmark actions without full-screen navigation
- [ ] Cards update dynamically every 2-4 seconds as context changes
- [ ] Empty state shown: "Waiting for context... Keep talking!" with animated pulse
- [ ] Cards persist for entire context window, auto-dismiss when context shifts significantly

**Playback Implementation:**
- [ ] MediaPlayer or ExoPlayer integrated for audio playback
- [ ] Playback starts within 500ms of tap (90th percentile latency)
- [ ] Waveform visualizer shows real-time playback progress
- [ ] Skip/stop buttons functional during playback
- [ ] System volume and do-not-disturb settings respected
- [ ] Multiple plays of same clip don't create queue; new play replaces current

**Favorites & Bookmarking:**
- [ ] Heart/bookmark icon on suggestion cards toggles favorite state
- [ ] Favorite clips persisted in Room (Favorite entity with audio_id, timestamp, user notes)
- [ ] FavoritesScreen displays all bookmarked clips in list view
- [ ] Delete action removes clip from favorites with single tap
- [ ] Favorite state persists across app restarts (verified in integration tests)

**Settings & Preferences:**
- [ ] SettingsScreen created with toggles for: language (Dutch/English), mic sensitivity (Low/Med/High), volume level
- [ ] Language selection changes UI strings and STT language immediately
- [ ] Mic sensitivity threshold adjusts STT input noise floor (tunable, verified with real-world testing)
- [ ] DataStore or SharedPreferences stores preferences persistently
- [ ] Settings accessible from HomeScreen FAB or bottom navigation

**Onboarding Flow:**
- [ ] Splash screen displays for 2 seconds or until user taps (auto-advance or manual dismiss)
- [ ] Permission request flow: OS native RECORD_AUDIO prompt, custom fallback if denied
- [ ] Library download modal shows progress bar, time remaining, cancel/retry options
- [ ] "Continue with cached subset" button appears at ≥10 seconds, allows proceeding with 50-clip cache
- [ ] Tutorial carousel (5 slides) with animations: record → suggestions → play → favorites → search
- [ ] First recording hint: toast notification "Tap the mic to start listening" (3 seconds, dismissible)

**Basic Analytics:**
- [ ] Firebase initialized; basic event tracking implemented (start_recording, stop_recording, play_audio, bookmark_added)
- [ ] Session ID generated for each recording (rotated weekly, non-PII)
- [ ] Analytics data aggregated and privacy-respecting (no raw transcript transmission)
- [ ] Crash reporting via Firebase Crashlytics (enabled for uncaught exceptions)

---

### Phase 2: Intelligence & Polish (6 weeks)

**Goal:**
Enhance the suggestion engine with semantic sophistication, improve user onboarding and accessibility, introduce search functionality, and polish all UI/UX flows. Users experience a more refined, responsive app with better contextualization of suggestions and frictionless navigation.

**Deliverables:**
- Semantic matching refined: weighted category boosting, personalization hints for future v1.1
- Context improvement: multi-turn conversation awareness, implicit topic tracking
- Embedding search optimization: query caching, faster similarity computation
- SearchScreen with manual keyword/category search and filter chips
- Onboarding improvements: A/B testing foundation, tutorial refinement based on Phase 1 feedback
- Favorites with tagging/organization features
- Accessibility audit: WCAG 2.2 AA conformance, TalkBack testing, contrast verification
- Error state coverage: microphone denied, unavailable, low connectivity fallbacks
- Performance optimization: battery profiling, memory tuning (target <200MB active)
- Crash recovery: session state preservation on process death, recovery dialog

**Phase 2 Validation Checklist (15+ items):**

**Semantic Matching Enhancements:**
- [ ] Category weighting implemented: boost music for happy sentiment, quotes for serious/awkward, SFX for comedic timing
- [ ] Multi-context awareness: track conversation flow over 3-5 minutes, avoid repetitive suggestions
- [ ] Embedding model updated with v1.1 feature clips (if library refresh needed)
- [ ] Semantic threshold tuning verified: 0.7 cosine similarity baseline, adjustable in Settings (P2)
- [ ] Suggestion adoption rate tracked: >50% of suggested clips played by users (validated in analytics)

**Context Engine Improvements:**
- [ ] Implicit topic tracking: maintain sliding window of recent keywords/topics for context continuity
- [ ] Sentiment trajectory: detect mood shifts (happy → serious → awkward) and adjust suggestions accordingly
- [ ] Entity linking: recognize recurring people/places mentioned across turns, personalize suggestions
- [ ] Keyword deprecation: fresh context given more weight; old keywords gradually fade from matching pool

**Search Functionality:**
- [ ] SearchScreen implemented with text input, category filter chips, results grid/list
- [ ] Search auto-complete with popular keywords (offline-capable, cached from library)
- [ ] Filter chips for categories (Music, Quotes, SFX, Memes) with multi-select
- [ ] Keyword matching: tokenized, supports partial word matches
- [ ] Search results ranked by: tag match relevance, popularity (play count), user ratings
- [ ] Result styling: clip title, category badge, duration, play icon, bookmark icon

**Onboarding Refinement:**
- [ ] Tutorial carousel expanded with interactive demos (user can tap to preview sounds during tutorial)
- [ ] Language selection moved earlier (Step 2, before library download)
- [ ] Permission fallback clearer: if RECORD_AUDIO denied, SearchScreen still works (search-only mode)
- [ ] Onboarding completion tracked; users who skip permissions offered re-enable prompt in Settings
- [ ] Accessibility testing of onboarding flow: TalkBack navigation tested, all text descriptions in place

**Favorites Enhancements:**
- [ ] Favorites organize by category or manual tags (P2 feature, foundation built)
- [ ] Favorites export to JSON: clip IDs, bookmarked dates, user-added notes
- [ ] Favorites count badge shown on Favorites tab
- [ ] Bulk operations: select multiple favorites, delete/export together (P2, UI placeholders)
- [ ] Search within favorites: dedicated search bar filters bookmarked clips

**Accessibility (WCAG 2.2 AA):**
- [ ] All buttons/cards have meaningful contentDescription in both Dutch and English
- [ ] Minimum touch target 48dp verified across all interactive elements
- [ ] Color contrast ratio ≥4.5:1 (normal text) and ≥3:1 (large text) verified in light and dark modes
- [ ] Text scaling tested: 150% and 200% scales, layouts remain responsive without clipping
- [ ] No color-only information: all visual states use icons, labels, or patterns
- [ ] TalkBack navigation tested: focus order explicit, all screen reader labels correct
- [ ] High contrast theme variant tested: distinguishable UI elements, borders where needed
- [ ] Keyboard-only navigation verified: Tab key reaches all interactive elements, focus visible

**Error State Coverage:**
- [ ] Microphone permission denied: clear UI message with Settings link to re-enable
- [ ] Microphone unavailable (device issue): diagnostic message suggests troubleshooting
- [ ] STT fails intermittently: retry logic with user-visible feedback ("Listening... retrying")
- [ ] Library download failed: retry button with fallback to cached subset (50 clips)
- [ ] Playback unavailable: fallback message, suggestion to try another clip
- [ ] Network timeout: app continues with cached library, notification when network restored
- [ ] No suggestions after silence: "Listening... waiting for speech" message with 8-second timeout

**Performance Optimization:**
- [ ] Battery profiling: recording session battery drain <15% per hour (verified with BatteryHistorian)
- [ ] Memory profiling: active memory usage <200MB (verified with Android Studio Profiler)
- [ ] Suggestion matching latency <2 seconds at 90th percentile (load test with 5 concurrent sessions)
- [ ] Playback start latency <500ms (measured from tap to audio output)
- [ ] Compile-time R8 optimization: app APK <15MB (code only, before audio library)
- [ ] Launch time <3 seconds from cold start to Home screen visible (measured on mid-range device)

**Crash Recovery & State Preservation:**
- [ ] Recording session state saved: last_active_at timestamp added to RecordingSession entity
- [ ] App crash during recording detected: on restart, recovery dialog offered ("Resume last recording?")
- [ ] SavedStateHandle preserves: _currentSessionId, _lastTranscript, _activeContext across process death
- [ ] Crash loop breaker: max 2 recovery attempts; if crashes repeat, fall back to new session
- [ ] State corruption handling: invalid saved state detected and logged, app proceeds with clean state
- [ ] Suggestion cards re-rendered on recovery: last context analysis re-fetched from Room

---

### Phase 3: Dutch Market & Compliance (4 weeks)

**Goal:**
Localize SoundSnap comprehensively for the Dutch market, ensure GDPR/AVG and privacy law compliance, achieve WCAG accessibility audit sign-off, and prepare Play Store listing in Dutch with culturally appropriate messaging.

**Deliverables:**
- Complete Dutch localization: UI strings, metadata, audio library descriptions, error messages
- Professional Dutch translation (certified translator, not machine)
- Dutch Play Store listing with localized metadata, screenshots, feature graphics
- GDPR/AVG compliance: privacy policy, consent forms, data deletion workflows, DPA reviews
- Cookie law (Cookiewet) compliance: analytics consent, tracking disclosure
- WCAG 2.2 AA audit by independent auditor with signed-off report
- Dutch audio content (100+ clips with Dutch titles, descriptions)
- Compliance checklist and evidence documentation for legal review

**Phase 3 Validation Checklist (15+ items):**

**Dutch Localization:**
- [ ] Professional Dutch translator engaged (native speaker, technical app experience, NDA signed)
- [ ] String extraction completed: all user-facing text marked translatable in code
- [ ] English strings reviewed for clarity before translation (jargon, idiomatic phrases, tone checked)
- [ ] Dutch translation completed: nl-NL strings.xml file with all translations
- [ ] Dutch formatting rules applied: dates (dd-MM-yyyy), times (24-hour), currency (€1,99), decimals (comma)
- [ ] Pluralization rules tested: Dutch plural forms (singular/plural/zero) in string resources
- [ ] Translated strings QA tested in-app context: no truncation, tone consistent, technically correct
- [ ] Error messages translated: all 8+ error states have Dutch equivalents (microphone, library, playback)
- [ ] Onboarding slides translated: 5 tutorial slides in Dutch, visuals match Dutch UI strings
- [ ] Settings screen fully localized: all toggles, labels, descriptions in Dutch
- [ ] Accessibility descriptions in Dutch: contentDescription for all interactive elements in Dutch

**Dutch Audio Library Content:**
- [ ] 100+ additional Dutch audio clips sourced (music, movie quotes, SFX, memes popular in Netherlands/Belgium)
- [ ] Each clip tagged in Dutch and English: Dutch title (e.g., "Lekker Ding"), Dutch tags (e.g., #feestje, #borrel)
- [ ] Clip descriptions in Dutch (100-200 words per clip, contextual use cases)
- [ ] Cultural appropriateness review: clips vetted for Dutch social contexts (parties, games, streams, casual moments)
- [ ] Audio metadata (title, description) embedded in Room AudioClip records for Dutch search

**GDPR/AVG Compliance (Critical):**
- [ ] Privacy Policy drafted in both English and Dutch, reviewed by data protection legal counsel
- [ ] Privacy Policy covers: data collected (none for raw audio), processing on-device, analytics aggregation, user rights
- [ ] Data Deletion (Right to be Forgotten, Article 17) implemented: immediate hard-delete, 10-minute undo window
- [ ] User Data Export (GDPR Article 20 Data Portability) feature: JSON export of favorites, session metadata, ratings
- [ ] User Data Deletion request form: in-app Settings > "Delete My Data" with email fallback (support@soundsnap.com)
- [ ] Data deletion cascades implemented: delete session → delete associated suggestions, playbacks, ratings
- [ ] Data Processing Agreement (DPA) signed with Firebase (Google's standard DPA for AVG)
- [ ] GDPR Risk Assessment (DPIA) completed: assess recording, analytics, third-party data sharing
- [ ] Consent mechanism for analytics: explicit opt-in (not default), toggle in Settings
- [ ] Retention policy documented: session metadata kept 1 year, audit logs 3 years (necessary for compliance)

**Cookie Law (Cookiewet) Compliance:**
- [ ] Analytics tracking disclosure: Firebase analytics described in in-app help/FAQ
- [ ] User consent for analytics: Settings toggle "Help improve SoundSnap via analytics" (default off)
- [ ] Consent management: if user enables analytics, set Firebase.setAnalyticsCollectionEnabled(true)
- [ ] Consent persistence: store user choice in DataStore, recall on app restart
- [ ] Cookie banner (if web components used in future): prepared (placeholder, not required for v1 Android app)

**WCAG 2.2 AA Audit:**
- [ ] Independent WCAG auditor engaged (IAAP-certified or equivalent)
- [ ] Audit covers: all screens (HomeScreen, SearchScreen, FavoritesScreen, SettingsScreen)
- [ ] Audit tests TalkBack on Dutch UI strings: all elements readable, labels meaningful in Dutch
- [ ] Contrast verification: all colors tested in light and dark modes (≥4.5:1 normal, ≥3:1 large)
- [ ] Keyboard navigation audit: all interactive elements reachable via Tab key, focus order logical
- [ ] Text scaling audit: UI responsive at 150% and 200% font sizes
- [ ] Automated accessibility scans performed: axe-android or AccessibilityService checks in CI
- [ ] Manual accessibility audit report delivered: signed-off statement of WCAG 2.2 AA conformance
- [ ] Remediation of audit findings: all high/medium severity issues fixed before launch
- [ ] Accessibility statement prepared: published in app Help and on Play Store

**Dutch Play Store Listing:**
- [ ] Title in Dutch (50 chars): "SoundSnap – Perfecte Geluiden voor elk Moment"
- [ ] Short description (80 chars): "Perfecte geluiden voor elk moment. AI-suggesties, één tik afspelen."
- [ ] Keywords in Dutch: geluidseffecten, spraakherkenning, soundboard, feestjes, borrels, geluidsmemes, real-time AI, conversatie (ranked by search volume from Play Console Search Terms Report)
- [ ] Full description in Dutch: use cases (borrels, spelavonden, streams), offline support, privacy-first messaging, 300+ clips
- [ ] Screenshots taken on device with Dutch UI: 5-8 device frames with Dutch captions
- [ ] Feature graphic (1024×500 px): Dutch text, social gathering visual (party/hangout scene), play/phone imagery
- [ ] Store listing proofread by native Dutch speaker: grammar, tone, cultural appropriateness verified
- [ ] Regional targeting: Dutch Play Store as primary, Flemish (Belgium) as secondary (if supported by Play Console)

**Compliance Documentation & Legal Review:**
- [ ] Compliance checklist document prepared: GDPR, Cookie Law, WCAG, data retention, consent mechanisms
- [ ] Evidence package compiled: privacy policy, DPA, WCAG audit report, consent UI screenshots
- [ ] Legal review completed: Dutch data protection counsel (DPA, GDPR article-by-article coverage)
- [ ] Play Store Data Safety form completed and submitted: field-by-field mapping to SoundSnap architecture
- [ ] Disclosure document prepared: "What data we collect and why" (simple language, consumers)

---

### Phase 4: Launch Readiness (4 weeks)

**Goal:**
Prepare the app for production release with comprehensive testing, performance validation, feature flags for staged rollout, monitoring infrastructure, and final Play Store submission. Goal is zero critical bugs, stable performance, and safe rollout to users.

**Deliverables:**
- CI/CD pipeline fully operational: PR checks, nightly builds, staged Play Store releases
- Performance profiling completed: battery, memory, startup, suggestion latency all under targets
- Battery stress testing: 8+ hours continuous recording on mid-range device
- Crash recovery testing: app survives crashes, state preserved, user not disrupted
- Feature flags for gradual rollout: canary (5% users), beta (25%), production (100%)
- Play Store submission with phased rollout (internal → beta → production)
- Monitoring dashboard: crash rates, suggestion latency, user retention, adoption metrics
- Documentation for support team: common issues, troubleshooting scripts, user escalation paths
- Release notes and version history prepared

**Phase 4 Validation Checklist (15+ items):**

**CI/CD Pipeline & Automation:**
- [ ] GitHub Actions PR workflow active: lint, unit tests, coverage checks on every PR
- [ ] Lint checks passing: Detekt 0 issues, ktlint 0 violations, SpotlessCheck clean
- [ ] Unit test coverage at ≥70%: all repository, ViewModel, NLP, embedding search modules covered
- [ ] Nightly build workflow active: full UI tests run on emulator daily, release APK/AAB generated
- [ ] Release workflow prepared: manual trigger publishes AAB to Play Store (internal track first)
- [ ] Dependency scanning automated: security vulnerabilities checked on every build
- [ ] Code signing configured: release keystore set up, secrets stored securely in GitHub Secrets

**Performance Profiling & Validation:**
- [ ] Suggestion latency measured: 90th percentile <2 seconds (load test with 100 clips)
- [ ] Playback start latency measured: 90th percentile <500ms (measured across 20 test clips)
- [ ] App startup latency measured: cold start <3 seconds, warm start <1.5 seconds (on Pixel 5)
- [ ] Memory profiling completed: peak heap usage <200MB (verified with Android Profiler)
- [ ] Memory leaks checked: LeakCanary enabled, zero leaks on device after 30 minutes activity
- [ ] APK/AAB size verified: app code <15MB (after R8), total AAB <85MB, installed size <120MB (with audio library)
- [ ] APK breakdown documented: code %, Compose %, ML Kit %, audio library %, third-party libs %
- [ ] Battery drain profiling: recording session 2 hours, battery drain <30% (target <15% per hour)
- [ ] BatteryHistorian analysis: wakelocks identified and minimized, doze mode tested

**Battery Stress Testing:**
- [ ] 8-hour continuous recording test on Pixel 4a: battery drain measured, expected ~90-100% loss acceptable
- [ ] Standby drain test (app idle): 12 hours without recording, <5% battery loss (no background wake locks)
- [ ] Microphone usage: continuous mic streaming for 8 hours verifies hardware power management
- [ ] Wi-Fi + Bluetooth: test with Wi-Fi off, Bluetooth on (Bluetooth earbuds playback), verify power management
- [ ] Thermal testing: app running 8 hours does not overheat device (temp <40°C under continuous use)

**Crash Recovery & State Testing:**
- [ ] Crash injection test: simulate crash during recording, restart app, verify recovery dialog
- [ ] Crash recovery dialog: "Resume last recording?" or "New Session?" options both work
- [ ] Session state preservation: last_active_at timestamp correctly stored and restored
- [ ] Saved state corruption test: corrupt SavedStateHandle JSON, verify graceful fallback to clean state
- [ ] Crash loop breaker test: trigger crash twice during recovery, verify fallback to new session on third attempt
- [ ] State recovery with suggestions: crashed session has suggestions in DB, recovery dialog shows them

**Feature Flags & Staged Rollout:**
- [ ] Firebase Remote Config configured: canary (5%), beta (25%), production (100%) release percentages
- [ ] Feature flag UI implemented: in-app Settings > "Developer" shows current release track
- [ ] Canary flag created: enables v1.0 app for 5% of users after initial submission
- [ ] Beta flag created: enables v1.0 app for 25% of users (after canary validation)
- [ ] Production flag created: enables v1.0 app for 100% of users (after beta validation)
- [ ] Rollout monitoring: crash rate, ANR rate, user retention tracked per cohort

**Monitoring & Analytics Dashboard:**
- [ ] Firebase Console configured: crashes, performance, analytics events tracked
- [ ] Key metrics dashboard created: DAU, crash rate, suggestion latency (p50, p90, p99), adoption %
- [ ] Alert thresholds set: crash rate >1% triggers alert, suggestion latency p90 >3sec triggers alert
- [ ] Cohort analysis prepared: canary vs. beta vs. production comparison framework
- [ ] User segment tracking: Dutch users vs. English, device type, Android version segments
- [ ] Crash grouping: Firebase Crashlytics groups crashes, top 5 crash signatures identified and tracked
- [ ] Performance dashboards: battery, memory, startup time monitored per release track

**Play Store Submission & Rollout:**
- [ ] Play Store listing final review: metadata, screenshots, description all correct and translated
- [ ] Content rating questionnaire completed: app rated for age-appropriate audiences
- [ ] Data Safety form final submission: all fields correct, evidence linked to sections of blueprint
- [ ] Privacy policy link active: directs to external privacy policy page (or in-app WebView)
- [ ] Phased rollout plan documented: 5% → 25% → 100% roll-out schedule over 2 weeks
- [ ] Internal track submission: app uploaded as Android App Bundle (AAB format)
- [ ] Internal testing: 3 users test app for 1 week on real devices, zero showstoppers reported
- [ ] Beta track promotion: if internal testing passes, app promoted to beta (25% of real users)
- [ ] Beta monitoring: crash rate <0.5%, suggestion adoption >50%, NPS >7/10 before production push
- [ ] Production promotion: if beta metrics pass, app released to 100% of users

**Release Documentation & Support Preparation:**
- [ ] Release notes prepared: v1.0 features, known limitations, deprecation notices (if any)
- [ ] Support documentation: 5-10 common user questions (how to record, how to search, how to export data, etc.)
- [ ] Troubleshooting guide: microphone not working, library download failing, playback not starting
- [ ] User escalation paths documented: support email, in-app feedback form, community forum (if applicable)
- [ ] Customer support team onboarded: trained on app features, common issues, resolution steps
- [ ] FAQ published: in-app help or external website with searchable Q&A

---
---

## 18. Per-Phase Detailed Requirements (EXPANDED)

### Phase 1 Detailed: Core Suggestion Engine & Playback

**Functional Requirements Targeted:**
FR-001 (Speech-to-Text), FR-002 (Context Analysis), FR-003 (Audio Library), FR-004 (Semantic Matching), FR-005 (Suggestion Cards), FR-006 (Playback), FR-007 (Favorites), FR-009 (Session Management), FR-010 (Onboarding)

**Use Cases Implemented:**
1. **Record & Suggest:** User taps "Start Recording" → app captures audio stream → ML Kit converts to text → NLP extracts keywords → semantic search finds top 5 matches → suggestion cards display → user can play or bookmark
2. **One-Tap Playback:** User taps suggestion card → audio starts playing within 500ms → waveform visualizes progress → user can skip/stop
3. **Bookmark Favorites:** User taps heart icon on card → clip saved to Favorites table → persists across restarts
4. **Manual Search:** User taps search FAB → SearchScreen opens → user types keyword → results filter in real-time → user taps result → audio plays
5. **Permission Handling:** First launch → OS native permission prompt → if denied, app falls back to search-only mode
6. **Library Download:** Onboarding displays progress modal → if >10 sec elapsed, "Continue with cached subset" button appears → user can proceed with 50 clips immediately
7. **Settings Management:** User accesses Settings → chooses language (Dutch/English) → adjusts mic sensitivity → saves preferences → changes apply immediately

**Screens to Build:**
- **SplashScreen** (`/splash`): Logo, auto-advance after 2 sec or tap to skip
- **OnboardingScreen** (`/onboarding/{step}`): Multi-step pager (permissions → library download → tutorial carousel → first recording hint)
- **HomeScreen** (`/home`): Record button (idle/recording states), suggestion cards (scrollable list), floating action buttons for search/favorites/settings
- **SearchScreen** (`/search`): Search input field, category filter chips, results grid/list with play and bookmark actions
- **FavoritesScreen** (`/favorites`): List of bookmarked clips, delete action, play action, empty state
- **SettingsScreen** (`/settings`): Language toggle, mic sensitivity slider, volume control, app info, privacy policy link
- **AudioDetailScreen** (`/audio/{id}`): Full clip details, waveform, metadata, rating options

**Data Layer Work:**

**Entities & DAOs:**
1. **AudioClip Entity:**
   - Fields: id (PK), title, description, category, tags (JSON array), duration (seconds), file_path (URI), embedding_vector (Float Array, 384-dim), created_at, updated_at
   - DAO: getAll(), getById(), searchByTags(), searchByCategory()

2. **RecordingSession Entity:**
   - Fields: id (PK), user_id, started_at, ended_at, transcript_full (optional), language, context_summary
   - DAO: create(), getById(), getAll(), deleteById()

3. **Favorite Entity:**
   - Fields: id (PK), user_id, audio_clip_id (FK), added_at
   - DAO: addFavorite(), removeFavorite(), getAllFavorites(), isFavorited()

4. **Suggestion Entity:**
   - Fields: id (PK), session_id (FK), audio_clip_id (FK), rank (1-5), relevance_score (0.0-1.0), shown_at, played_at (nullable), rating (thumbs up/down, nullable)
   - DAO: logSuggestion(), getSuggestionsForSession(), updateRating()

5. **AudioPlayback Entity:**
   - Fields: id (PK), session_id (FK), audio_clip_id (FK), played_at, duration_played (seconds), completed (boolean)
   - DAO: logPlayback(), getPlaybacksBySession()

**Repositories:**
1. **AudioRepository:** getAudioLibrary(), searchByEmbedding(), searchByTags()
2. **RecordingRepository:** startSession(), endSession(), getSessionMetadata()
3. **FavoriteRepository:** addFavorite(), removeFavorite(), getAllFavorites()
4. **SuggestionRepository:** logSuggestion(), getRankedSuggestions()

**Module Creation:**
- `app`: MainActivity, MainActivity.kt, navigation graph, app-level configuration
- `feature:recording`: HomeScreen, HomeScreenViewModel, recording use cases, recording state management
- `feature:favorites`: FavoritesScreen, FavoritesViewModel, favorite list/grid UI
- `feature:settings`: SettingsScreen, SettingsViewModel, preference persistence
- `feature:onboarding`: OnboardingScreen, onboarding state management, library download coordination
- `feature:search`: SearchScreen, SearchViewModel, search filtering logic
- `domain`: use cases (RecordUseCase, SuggestUseCase, FavoriteUseCase), entities (domain models)
- `data`: repositories, DAOs, Room database, Firebase integration
- `core:ui`: design system (colors, typography, spacing), reusable Composables (buttons, cards, etc.)
- `core:common`: utilities (logging, DateFormatter for Dutch locale)

**Integration Points:**
1. **ML Kit STT ↔ RecordingRepository:** On audio stream, RecordingRepository sends audio chunks to ML Kit, receives transcripts, stores in Room
2. **NLP Context Engine ↔ SuggestionRepository:** Transcript fed to NLP, outputs keywords/sentiment/topics, stored in context table for matching
3. **Embedding Search ↔ AudioRepository:** Context converted to embedding, cosine similarity computed against all clips in AudioClip table, top 5 returned
4. **Suggestion Cards ↔ HomeScreen:** SuggestionRepository emits Flow<List<Suggestion>>, HomeScreen collects and renders cards
5. **Playback ↔ MediaPlayer:** User taps card, HomeScreenViewModel calls PlayUseCase, which initializes MediaPlayer with clip file_path
6. **Favorites ↔ FavoritesScreen:** User taps heart, FavoriteRepository.addFavorite() called, FavoritesScreen observes Flow<List<Favorite>> and updates list

**Phase 1 Exit Criteria:**
- [ ] All 10 Phase 1 user stories complete and acceptance criteria met
- [ ] All Phase 1 validation checklist items (15+) signed off
- [ ] Unit test coverage ≥70% across core modules (repositories, use cases, NLP)
- [ ] Integration tests pass: Room CRUD, audio playback, favorites persistence
- [ ] UI tests pass: HomeScreen recording flow, SearchScreen filtering, FavoritesScreen list
- [ ] Manual testing completed: 10+ hours hands-on testing on real devices (Pixel 4a, Samsung A50)
- [ ] No critical bugs (P0 severity) remaining
- [ ] Suggestion latency <2 sec at 90th percentile (verified with instrumentation tests)
- [ ] Playback start latency <500ms at 90th percentile
- [ ] App memory usage <200MB (verified with Android Profiler)
- [ ] Battery drain <15% per hour of continuous recording

---

### Phase 2 Detailed: Intelligence & Accessibility Polish

**Functional Requirements Targeted:**
FR-002 (enhanced NLP), FR-004 (semantic refinement), FR-008 (suggestion rating), plus new features for search, accessibility, error handling.

**Use Cases Implemented:**
1. **Multi-turn Context Awareness:** User's second recording recognizes topics from first session, avoids repeat suggestions
2. **Sentiment Trajectory Matching:** Conversation shifts from happy → serious; suggestions adjust accordingly (e.g., upbeat music fades, dramatic quotes appear)
3. **Manual Search with Filtering:** User types "sad" + selects "Quotes" category filter → results narrowed to sad movie quotes only
4. **Permission Fallback Mode:** User denies microphone → SearchScreen still accessible, works offline with library
5. **Accessibility:** App fully usable with TalkBack, all buttons reachable via keyboard, contrast ratios >4.5:1
6. **Crash Recovery:** App crashes during recording → on restart, "Resume last session?" dialog offers recovery

**Screens Refined:**
- **HomeScreen:** Added crash recovery dialog, improved suggestion card styling
- **SearchScreen:** Category filter chips, advanced search (multi-field), sorting by popularity/relevance
- **SettingsScreen:** Accessibility section (text scaling, high contrast toggle), semantic threshold slider (P2)
- **AccessibilityScreen** (new, P2): TalkBack info, contrast checker, keyboard navigation guide

**Data Layer Enhancements:**
1. **Context Extension:** Add sliding_window_keywords (array of last 10 keywords), recent_topics (array), sentiment_trajectory (array of sentiment scores over time)
2. **Suggestion Enhancement:** Add reason_for_match field (e.g., "matching 'sad' sentiment"), impression_count (how many times shown to user)
3. **User Preferences:** Add semantic_threshold (0.6-0.85, user-tunable), category_weights (music:1.0, quotes:0.8, sfx:0.5)

**Module Changes:**
- `feature:search`: New SearchViewModel with filter state management, advanced search logic
- `core:ui`: Enhanced card components, improved color contrast, semantic ordering
- `feature:onboarding`: Add permission fallback flow, search-only mode hint

**Integration Points:**
1. **Sentiment Trajectory ↔ Suggestion Matching:** After each context analysis, append new sentiment score to trajectory; when matching, boost suggestions that align with mood trend
2. **Search Filters ↔ AudioRepository:** SearchViewModel passes filter params (category, keyword, rating threshold) to repository, results filtered in SQL (WHERE category IN (...))
3. **Accessibility ↔ Composables:** All cards, buttons, inputs have explicit semantics, contentDescription in both English/Dutch
4. **Crash Recovery ↔ SavedStateHandle:** HomeScreenViewModel saves _currentSessionId, _lastContext to SavedStateHandle; on process death, restored automatically

**Phase 2 Exit Criteria:**
- [ ] All Phase 2 user stories complete
- [ ] Semantic matching with category weighting live; suggestion adoption >50%
- [ ] SearchScreen fully functional with multi-category filtering
- [ ] WCAG 2.2 AA audit ready: all screens tested with TalkBack, contrast verified
- [ ] All error states handled: microphone denied, library download failed, playback unavailable, network timeout
- [ ] Crash recovery dialog tested and working
- [ ] Performance targets met: battery <15%/hr, memory <200MB, suggestion <2sec, startup <3sec
- [ ] Unit + integration test coverage remains ≥70%

---

### Phase 3 Detailed: Dutch Localization & Compliance

**Functional Requirements Targeted:**
FR-001-FR-010 (all Phase 1 features in Dutch), plus GDPR Article 17 (data deletion), GDPR Article 20 (data export), privacy policy, consent mechanisms.

**Use Cases Implemented:**
1. **Dutch App Interaction:** User opens app with Dutch language selected → all UI strings in Dutch, STT recognizes Dutch speech, audio library includes Dutch clips
2. **Data Deletion Request:** User opens Settings → "Delete My Data" → confirms deletion → all favorites, sessions, ratings hard-deleted within 10 minutes (GDPR Article 17)
3. **Data Export:** User opens Settings → "Export My Data" → receives JSON file with favorites, session history, ratings → can share or backup
4. **Privacy & Consent:** First launch asks user to opt-in to analytics → if opted in, analytics enabled; can toggle off in Settings anytime
5. **WCAG Audit:** App tested by independent auditor, WCAG 2.2 AA report signed off

**Screens with Dutch Content:**
- All Phase 1 screens, with Dutch translations and culturally appropriate UI
- New: Privacy Policy screen (in-app WebView)
- New: Data Deletion confirmation dialog
- New: Data Export download dialog

**Data Layer Changes:**
1. **User Consent:** Add DataStore entry for analytics_consent_given (Boolean), timestamp
2. **Data Retention:** Document and implement retention policies: session metadata 1 year, audit logs 3 years, favorites indefinite
3. **Dutch Audio Library:** 300 original clips + 100+ Dutch-specific clips (300-500 total)

**Module Changes:**
- `feature:settings`: Add privacy/consent section, data deletion flow, export flow
- `data`: Implement GDPR deletion cascades (delete session → delete suggestions, playbacks)
- `core:common`: Add DateFormatter with Dutch locale (dd-MM-yyyy format)

**String Resource Changes:**
- `res/values/strings.xml` (English): Complete, all user-facing strings extracted
- `res/values-nl/strings.xml` (Dutch): Professional translations, QA'd in-app
- Pluralization rules: Dutch plural forms added (singular/plural/zero)

**Integration Points:**
1. **Data Deletion ↔ Room Database:** Delete request triggers cascade deletes via Room foreign key constraints
2. **Privacy Policy ↔ WebView:** SettingsScreen hosts WebView pointing to external privacy policy URL
3. **Consent ↔ Firebase:** User's analytics_consent_given state triggers Firebase.setAnalyticsCollectionEnabled()
4. **WCAG Audit ↔ App:** Independent auditor tests app, signs off WCAG 2.2 AA conformance, report stored

**Phase 3 Exit Criteria:**
- [ ] Professional Dutch translation completed and reviewed (no machine translation)
- [ ] All Phase 1 features work correctly with Dutch localization
- [ ] Dutch Play Store listing approved by Play Console
- [ ] GDPR/AVG compliance documented: privacy policy, DPA, deletion/export workflows implemented
- [ ] Data deletion tested: delete session, verify cascade deletes, verify 10-minute undo window
- [ ] WCAG 2.2 AA audit report signed off by independent auditor
- [ ] Dutch audio library (100+ clips) integrated, searchable with Dutch keywords
- [ ] Analytics consent mechanism working: user can opt-in/out, preference persisted

---

### Phase 4 Detailed: Performance Profiling & Launch Readiness

**Functional Requirements Targeted:**
All Phase 1-3 features, plus CI/CD automation, monitoring, staged rollout, performance optimization.

**Performance & Testing:**
1. **Suggestion Latency:** Target <2 sec at p90. Load test with 100 concurrent context analyses. Measure semantic search computation time. If >2 sec, optimize embedding similarity computation (use efficient vector libraries like MLKit's).
2. **Battery Drain:** Target <15% per hour of continuous recording. Profile with BatteryHistorian. Identify wakelocks. Optimize microphone streaming (batch samples, reduce wake-ups).
3. **Startup:** Target <3 sec cold start, <1.5 sec warm start. Profile with Android Studio Profiler. Lazy-load libraries (Hilt initialization, Room database).
4. **Memory:** Target <200MB peak. Profile with Profiler. Identify memory leaks (LeakCanary). Optimize bitmap caching in suggestion cards.
5. **Crash Rate:** Target <0.1% in production. Monitor via Firebase Crashlytics. Top crashes addressed before release.
6. **Play Store Submission:** Internal track (5 users) → Beta track (25% users) → Production (100% users). Monitor metrics at each stage.

**CI/CD & Monitoring:**
- GitHub Actions: PR checks (lint, unit tests), nightly builds (UI tests, release APK/AAB)
- Firebase Console: crash rate, performance metrics, user analytics
- Custom monitoring dashboard: DAU, suggestion adoption, crash rate per cohort

**Staged Rollout Plan:**
1. **Canary (Days 1-3):** 5% of users. Monitor crash rate, ANR, suggestion latency. Target: crash rate <1%.
2. **Beta (Days 4-7):** 25% of users (if canary passes). Monitor metrics. Target: crash rate <0.5%, suggestion adoption >50%.
3. **Production (Day 8+):** 100% of users (if beta passes). Ongoing monitoring. Monthly updates.

**Phase 4 Exit Criteria:**
- [ ] All Phase 1-3 features working and tested
- [ ] Suggestion latency <2 sec at p90 (verified with load test)
- [ ] Battery drain <15% per hour (verified with 8-hour test)
- [ ] Startup <3 sec cold start (verified on Pixel 4a)
- [ ] Memory <200MB peak (verified with Profiler)
- [ ] Zero critical bugs (P0 severity)
- [ ] Crash rate <0.1% in internal testing
- [ ] CI/CD pipeline fully operational: PR checks pass, nightly build succeeds
- [ ] Feature flags configured in Firebase Remote Config
- [ ] Monitoring dashboard live with key metrics
- [ ] Play Store submission: internal track approved by 3+ testers
- [ ] Documentation prepared: release notes, support FAQ, troubleshooting guide
- [ ] Support team trained and ready for launch

---
---

## 19. User Stories by Phase (EXPANDED)

### Phase 1: Foundation & Core Loop (10 User Stories)

| ID | Story | Acceptance Criteria | FR Link | Points |
|---------|-------|------|---------|--------|
| S1-001 | As a user, I want to tap a start button and begin recording so that the app can listen to my conversation and provide suggestions | Recording starts within 1 sec of tap; microphone permission granted; recording indicator shows (pulsing mic icon); timestamp displays | FR-001, FR-009 | 5 |
| S1-002 | As a user, I want to see audio suggestions appear automatically while I'm recording so that I can quickly play relevant sounds without manual searching | Suggestions appear within 2-4 seconds of speech; max 5 suggestions shown; cards scrollable; suggestions update as I keep talking | FR-002, FR-004, FR-005 | 8 |
| S1-003 | As a user, I want to tap any suggestion card and hear the audio immediately so that I can seamlessly insert sounds into my conversation | Audio plays within 500ms of tap; waveform visualizer shows progress; volume respects system settings; can skip/stop during playback | FR-006 | 5 |
| S1-004 | As a user, I want to bookmark my favorite sounds by tapping a heart icon so that I can find them again later | Heart icon visible on card; tap saves clip to Favorites; state persists across app restarts; can view all favorites in Favorites tab | FR-007 | 3 |
| S1-005 | As a user, I want to see my bookmarked sounds in a dedicated Favorites tab so that I can quickly replay my favorite clips | Favorites tab shows list of all bookmarked clips; each clip is playable; delete action removes from favorites; empty state shown if no favorites | FR-007 | 3 |
| S1-006 | As a user, I want to choose my language (Dutch or English) during onboarding so that the app speaks my language and understands my speech | Language selection on onboarding screen 2; STT language switches to selected language; all UI strings update; setting persists | FR-001 | 3 |
| S1-007 | As a user, I want to adjust my microphone sensitivity in Settings so that I can control how easily the app detects my voice | Settings screen has mic sensitivity slider (Low/Med/High); adjustment affects STT input threshold; setting persists across restarts | FR-010 | 2 |
| S1-008 | As a user, I want to search manually for sounds by typing a keyword so that I can find specific audio clips without waiting for suggestions | Search screen accessible via FAB; type keyword; results filter in real-time; tap result plays audio; back returns to recording | FR-004 | 5 |
| S1-009 | As a system, I must initialize the audio library on first launch so that users have access to 300+ sound clips offline | On first launch, onboarding shows library download progress; after 10 sec, user can proceed with cached subset (50 clips); full library downloads in background; clips stored in Room, accessible offline | FR-003 | 8 |
| S1-010 | As a system, I must process speech in real-time and suggest relevant audio so that the app provides a seamless, low-friction experience | ML Kit STT transcribes speech every 2 sec; NLP extracts keywords/sentiment/topics; semantic search ranks clips by relevance; top 5 suggestions rendered as cards | FR-001, FR-002, FR-004 | 13 |

---

### Phase 2: Intelligence & Polish (11 User Stories)

| ID | Story | Acceptance Criteria | FR Link | Points |
|---------|-------|------|---------|--------|
| S2-001 | As a user, I want to filter suggestions by category (Music, Quotes, SFX, Memes) when I search so that I can find specific types of audio | Search screen has category filter chips; multi-select allowed; results update when filter toggled; saved filter preference for next session | FR-004 | 3 |
| S2-002 | As a user, I want the app to remember what I've talked about so that suggestions avoid repeating clips I've already heard in this session | App tracks keywords from last 3-5 minutes of conversation; suggestion ranking deprioritizes recently-played clips; same clip not shown twice in 30 min | FR-004 | 5 |
| S2-003 | As a user, I want the app to detect when my conversation mood shifts (funny → serious → awkward) and adjust suggestions accordingly so that sounds match the emotional tone | Sentiment analysis tracks emotional trajectory; suggestion weighting boosts upbeat music for happy moods, drama quotes for serious moods; transitions feel natural | FR-002 | 8 |
| S2-004 | As a user, I want to rate suggestions as "good" or "bad" (thumbs up/down) so that the app learns what kinds of sounds I like | Thumbs icons visible on suggestion cards; tap to rate; rating stored in database; used for future analytics and ML training (v1.1+) | FR-008 | 3 |
| S2-005 | As a user, I can't grant microphone permission, I want to still be able to search for sounds manually so that I can use the app without recording | Onboarding allows skipping microphone permission; SearchScreen remains accessible; manual search works with cached library; in Settings, re-enable prompt offered | FR-004 | 5 |
| S2-006 | As a user, I want clear error messages when something goes wrong (microphone not working, library download failed, playback unavailable) so that I know how to fix the issue | Error messages are clear, non-technical, offer solutions (e.g., "Enable microphone in Settings" with link); retry buttons provided where applicable | FR-006, FR-009 | 3 |
| S2-007 | As a user, I want to use the app with a screen reader (TalkBack) so that I can access all features without sight | All buttons/cards have meaningful contentDescription; focus traversal order logical; semantic markup complete; TalkBack testing passed | FR-010 | 5 |
| S2-008 | As a user, I want to increase text size to 150% or 200% and still see the app work correctly so that I can read the interface | UI layouts responsive; no text clipping at 150% or 200% scale; cards reflow, suggestion count reduces as needed | FR-010 | 3 |
| S2-009 | As a user, I want colors in the app to have high contrast (≥4.5:1 for text) so that I can read everything clearly | All colors verified for contrast in light and dark modes; no color-only information (use labels + icons); accessible to colorblind users | FR-010 | 3 |
| S2-010 | As a user, if the app crashes while I'm recording, I want to resume my session when I restart so that I don't lose my progress | Crash detected on restart; recovery dialog: "Resume last session?" or "New Session?"; tapping Resume shows last context + suggestions; tapping New starts fresh | FR-009 | 5 |
| S2-011 | As a developer, I want API endpoints and database queries optimized so that suggestion matching completes in <2 seconds at 90th percentile | Load test with 100 concurrent suggestions; profile embedding similarity computation; optimize with efficient vector libraries; latency <2 sec verified | FR-004 | 8 |

---

### Phase 3: Dutch Market & Compliance (9 User Stories)

| ID | Story | Acceptance Criteria | FR Link | Points |
|---------|-------|------|---------|--------|
| S3-001 | As a Dutch user, I want the entire app interface in Dutch so that I can use the app in my native language | All UI strings translated by professional Dutch translator; no machine translation; tone consistent throughout (informal "je"); tested in-app for context | FR-001, FR-010 | 5 |
| S3-002 | As a Dutch user, I want speech recognition to accurately transcribe Dutch speech so that suggestions are relevant to what I'm saying | ML Kit STT language set to Dutch (nl-NL); tested with Dutch speakers; accuracy verified (>90% word recognition on common Dutch words) | FR-001 | 3 |
| S3-003 | As a Dutch user, I want the app to include Dutch audio clips (music, movie quotes, Dutch memes) so that suggestions reflect Dutch culture | 100+ Dutch-specific clips added to library (popular music, iconic Dutch movie lines, viral Dutch memes); tagged in Dutch and English; searchable | FR-003 | 8 |
| S3-004 | As a privacy-conscious user, I want to know exactly what data the app collects and how it's used so that I can trust the app with my microphone | Privacy Policy in-app (Dutch and English), clear language; covers: no audio storage, on-device processing, aggregated analytics, user rights (delete/export); linked in Settings | FR-010 | 3 |
| S3-005 | As a user in the EU, I want to delete my data (favorites, sessions, ratings) immediately upon request so that my privacy rights are respected | Settings > "Delete My Data" → confirmation dialog → hard-delete all user data within 10 minutes (GDPR Article 17 compliance); 10-minute undo window; email confirmation sent | FR-010 | 5 |
| S3-006 | As a user, I want to export my data (favorites, session history, ratings) to a JSON file so that I can back it up or switch devices | Settings > "Export My Data" → generates JSON file with structured favorites, sessions, ratings; shareable via email, cloud storage; importable on reinstall | FR-010 | 5 |
| S3-007 | As a user, I want to opt-in to analytics so that I can help improve the app while maintaining privacy | First launch: analytics consent prompt (opt-in, not default); if opted in, Firebase analytics enabled; can toggle in Settings anytime; preference persisted | FR-010 | 3 |
| S3-008 | As a Dutch app provider, I want Play Store listing in Dutch so that Dutch users can find and understand the app | Title, description, keywords in Dutch; localized screenshots; cultural advisor reviews tone and context; submitted to Dutch Play Store; keywords ranked by search volume | FR-010 | 3 |
| S3-009 | As a product team, I want independent WCAG 2.2 AA accessibility audit so that we can guarantee the app is accessible to all users | Auditor tests all screens with TalkBack, keyboard navigation, contrast; signs off WCAG 2.2 AA conformance; report delivered; remediation of findings completed | FR-010 | 8 |

---

### Phase 4: Launch Readiness (8 User Stories)

| ID | Story | Acceptance Criteria | FR Link | Points |
|---------|-------|------|---------|--------|
| S4-001 | As a CI/CD team, I want automated PR checks so that code quality is maintained on every pull request | GitHub Actions workflow runs: lint (Detekt, ktlint), unit tests, coverage check; PR blocked if coverage <70% or lint issues found | FR-010 | 3 |
| S4-002 | As a developer, I want nightly automated tests so that regressions are caught early | GitHub Actions nightly build: full unit + integration tests, UI tests on emulator, release APK/AAB generated; email alert if any test fails | FR-010 | 5 |
| S4-003 | As a QA team, I want performance metrics (battery, memory, startup, latency) measured and validated so that the app meets targets | Instrumentation tests measure: suggestion latency, playback latency, startup time; battery test 8+ hours; memory profile <200MB; results logged for review | FR-004, FR-006, FR-010 | 8 |
| S4-004 | As a product team, I want to release to Play Store in stages (canary 5% → beta 25% → production 100%) so that we can catch issues before full rollout | Firebase Remote Config configured with release tracks; canary, beta, production feature flags live; metrics monitored at each stage; rollout documented | FR-010 | 5 |
| S4-005 | As a user, I want a monitoring dashboard showing key metrics (DAU, crash rate, suggestion adoption, latency) so that we can catch issues in production | Firebase Console + custom dashboard: DAU, active users, crash rate (target <0.1%), suggestion adoption (target >50%), latency p50/p90/p99 visible in real-time | FR-010 | 5 |
| S4-006 | As support team, I want a FAQ and troubleshooting guide so that we can help users resolve common issues | FAQ covers: how to record, search, bookmark, export data, enable permissions, fix microphone issues, download library; troubleshooting flowchart for common errors | FR-010 | 3 |
| S4-007 | As a product manager, I want release notes and version history documented so that users understand what's new in each release | Release notes for v1.0: core features (recording, suggestions, playback, favorites), supported languages (Dutch, English), requirements (Android 8.0+), known limitations if any | FR-010 | 2 |
| S4-008 | As a team, I want all support infrastructure ready (email, issue tracking, escalation paths) so that we can handle user support post-launch | Support email configured (support@soundsnap.com); escalation paths documented (user → support → engineering); support team trained on app features and common issues | FR-010 | 3 |

---
---

## 20. Play Store Readiness
<\!-- addressed: C-2-018 -->


### 20.1 App Metadata

<\!-- addressed: C-1-019 -->

**Title (50 chars max):**
"SoundSnap – Real-Time Soundboard for Conversations"

**Short Description (80 chars max):**
"Perfect sounds for every moment. AI-powered suggestions, one-tap playback."

**Full Description:**
```
SoundSnap turns conversations into experiences.

Instantly hear the perfect sound for any moment:
• Real-time speech recognition (Dutch + English)
• AI-powered audio suggestions
• 300+ royalty-free clips (music, quotes, effects, memes)
• One-tap playback
• Works offline

Perfect for:
• Social hangouts & parties
• Game nights
• Road trips
• Streamed content

Privacy-first: speech processed on-device, no data stored or shared.

Features:
• Bookmark your favorites
• Rate suggestions to improve matches
• Customize language, mic sensitivity, volume
• View session history
• Export recordings

Requires: Android 8.0+, microphone

Download now and be the soundtrack to your social life!
```

**Category:** Entertainment  
**Content Rating:** Everyone  
**Screenshots:** 5–8 images (device frames, annotations)
**Feature Graphic:** 1024×500 px

### 20.2 Release Checklist

### 20.2a Dutch Play Store Localization (v1 Requirement)

<\!-- addressed: C-3-04 -->

**Dutch App Metadata:**
- **Title** (50 chars): "SoundSnap – Perfecte Geluiden voor elk Moment"
- **Short Description** (80 chars): "Perfecte geluiden voor elk moment. AI-suggesties, één tik afspelen."
- **Keywords**: geluidseffecten, spraakherkenning, soundboard, feestjes, borrels, geluidsmemes, real-time AI, conversatie
- **Full Description**: Use cases (borrels, spelavonden, streams), offline support, privacy-first messaging
- **Screenshots**: 5–8 device frames with Dutch UI captions
- **Feature Graphic**: 1024×500 with Dutch text + social gathering visual

**Localization Checklist:**
- [ ] Professional Dutch translator (not machine translation)
- [ ] Dutch screenshots taken on device with Dutch UI
- [ ] Keywords ranked by Play Console Search Terms Report
- [ ] Screenshots reviewed by Dutch cultural advisor (tone, social context)
- [ ] Store listing proofread by native Dutch speaker
- [ ] Regional targeting: Dutch Play Store primary; Flemish (Belgium) secondary

**Owner**: Marketing / Culture Advisor | **Timeline**: v1.0 launch requirement

### 20.2b Play Store Data Safety Form (Complete Mapping)
<\!-- addressed: C-4-004 -->

<\!-- addressed: C-3-05 -->

**Field-by-Field Submission:**

| Play Console Field | SoundSnap Response | Evidence Section |
|---|---|---|
| Personal info collected? | No | 14.1, 14.5 |
| Precise location? | No | No location APIs |
| Health/fitness? | No | No health APIs |
| Financial info? | No | No payment APIs |
| Contact info? | No | No contact APIs |
| Identifiers (non-PII)? | Yes (session_id, rotated weekly) | 15.3 |
| Analytics collected? | Yes (Firebase, aggregated, consent-gated) | 15.3 |
| Crash data? | Yes (Firebase Crashlytics, encrypted) | 15.2 |
| Data shared with third parties? | No (Firebase is processor, not recipient) | 26.4 DPAs |
| User can request deletion? | Yes (in-app + email) | 26 GDPR |
| Data retained >90 days? | Session metadata (1 yr), audit logs (3 yr) | 14.6 |

**Scoped Storage Verification (Android 11+):**
- Uses ONLY: context.cacheDir (app-specific, no permission) + context.filesDir (internal storage)
- NOT: /sdcard/Music, /storage/emulated/0, legacy MediaStore paths
- Test case added to CI/CD pre-launch validation

**Third-Party Processor Clarification:**
- Google ML Kit = processor (on-device STT, no transmission)
- Firebase Crashlytics = processor (encrypted stacktraces only)
- Firebase Analytics = processor (anonymized aggregated events)
- **Definition**: Processors are NOT "third parties" in GDPR/Play Store context
- **Form field "Does app share data?"** = NO

**Owner**: Legal / Product / QA | **Timeline**: 2 weeks before Play Store submission



Before submitting to Play Store:

- [ ] App builds successfully in release mode
- [ ] ProGuard obfuscation enabled, binary signed with release key
- [ ] versionCode = 1, versionName = "1.0.0"
- [ ] Crash rate = 0 in internal testing (50+ hours)
- [ ] All strings translated to Dutch + English
- [ ] Privacy Policy URL added to Google Play Console
- [ ] Screenshots taken on multiple device sizes (phone, tablet)
- [ ] In-app review flow not triggered (optional, P2)
- [ ] Accessibility audit passed (colors, text size, screen reader)
- [ ] WCAG 2.2 AA conformance verified (TalkBack, keyboard nav, contrast, scaling)
- [ ] No deprecated API usage
- [ ] minSdk = 26 (Android 8.0)
- [ ] Permissions justified in store listing
- [ ] Battery drain verified <15% per hour
- [ ] Memory usage <250MB
- [ ] Storage required <100MB
- [ ] **API 33+ Testing**: Tested on emulator/device with Android 13, 14, 15 (API 33, 34, 35, 36) <\!-- addressed: C-1-017 -->
  - Verify POST_NOTIFICATIONS permission handling (runtime-dangerous on API 33+)
  - Verify no READ_MEDIA_AUDIO required (all audio clips in app cache/internal storage)
  - Verify scoped storage compliance: no legacy external storage access
  - Verify notification consent flow works on API 33+
- [ ] **DATA_SAFETY Form Completed** (Play Console):
  - Declare RECORD_AUDIO, INTERNET, POST_NOTIFICATIONS permissions
  - Declare NO user PII collected (privacy-first)
  - Declare crash logs via Firebase Crashlytics (no PII)
  - Declare analytics via Firebase Analytics (aggregate only, no user ID)
  - Declare data not shared with third parties
- [ ] **Play Console Safety Labels Submitted**: No policy violations flagged
- [ ] **Scoped Storage Audit**: All clips accessed from app cache or internal storage (not legacy external storage)
- [ ] All strings translated to Dutch + English by professional translator
- [ ] Privacy Policy in Dutch (verklaring gegevensbescherming) reviewed by legal



### 20.2c Feature Flag Endpoint Security & Kill-Switch Procedures
<\!-- addressed: C-4-014 -->

<\!-- addressed: C-3-12 -->

**Secure `/config` Endpoint Implementation:**
- **Authentication**: Bearer JWT token in Authorization header (1-hour expiration)
- **Token Management**: Stored in GitHub Secrets (encrypted); rotated monthly (2 signatories required)
- **Response Integrity**: Sign all responses with HMAC-SHA256 to prevent tampering
- **Audit Trail**: Log every /config fetch + modification (timestamp, actor, reason)

**Staging Validation Requirement (Before Production Deployment):**
1. Deploy /config change to staging endpoint (takes 2 min)
2. Trigger staging app to fetch config; verify suggestion engine disabled
3. Verify fallback search-only mode works without crashes
4. Only after staging success: deploy to production /config

**Re-Enable Procedure & Automation:**
- Monitor crash rate for 30 minutes after kill-switch activation
- If crash rate drops <0.01% for 10 consecutive minutes:
  - Automatically re-enable feature flag via scheduled task
  - OR alert on-call team: "Crash resolved; ready to re-enable. [Approve]"
- Manual override: team lead can re-enable immediately if patch deployed + tested

**API Key Rotation & Access Control:**
- **Rotation**: Monthly (1st of month), 2 signatories required for approval
- **Audit Log Table**: ConfigAuditLog with timestamp, actor, action, old_key_hash, new_key_hash
- **Access Control**: Only SoundSnap backend service + 2 authorized team members
- **Test**: Verify request without token → 401; expired token → 401; valid token → 200 + signed response

**Owner**: Backend + Release Engineering | **Timeline**: Before v1.0 release


### 20.3 Post-Launch Monitoring & Incident Response Runbook

<\!-- addressed: C-2-012 -->

**SLA & Kill Switch Activation:**
- Critical threshold: crash rate >0.05% over 15-minute window
- Response SLA: incident response within 15 minutes of detection
- Kill switch: disable suggestion engine via `/config` endpoint (feature flag: `enable_suggestion_engine=false`)

**Incident Runbook — Crash Rate Surge**

**Step 1: Alert Verification** (1–2 min)
- Verify alert accuracy in Crashlytics dashboard
- Check: affected version, OS version, affected feature (Recording? Playback? Onboarding?)
- False positive? No action needed.

**Step 2: Impact Assessment** (1 min)
- Severity classification:
  - **Critical (>0.1%):** immediate kill-switch + communication
  - **High (0.05–0.1%):** assess scope; disable if >500 users affected
  - **Medium (<0.05%):** monitor; prepare patch

**Step 3: Notification** (1 min)
- Post to Slack #incidents channel: "🚨 Crash rate surge detected: {version} {feature} {rate}%"
- On-call engineer: assigned via Slack bot (rotation config in `/docs/on-call.txt`)
- Escalation: if no response in 2 min, page manager

**Step 4: Root Cause Analysis** (3–5 min)
- Crashlytics: review crash stacktrace, error message
- Recent changes: git log --since="24 hours" --oneline
- Reproduction: attempt to repro on debug build with same version code

**Step 5: Kill-Switch Activation** (if severity ≥ High, 2 min)
- Endpoint: `POST /config` (internal, auth required)
- Request body: `{ "enable_suggestion_engine": false }`
- Access control: API key with 90-day rotation; 2 authorized signatories
- Response: within 30 seconds, all app instances fetch new config and disable
- User UX: suggestions hidden; fallback to search-only mode; toast "Suggestions temporarily unavailable"

**Step 6: Communication** (3 min)
- Internal: Slack #incidents + Slack #status-page
- External (if needed): Play Store community post, Twitter, support email
- Template: "We've identified an issue affecting [feature]. We're investigating and have temporarily disabled this feature. Thank you for your patience."

**Step 7: Patch & Rollback Planning** (ongoing)
- Identify fix (code change, config change, or both)
- Create PR with fix + title "Hotfix: {issue}"
- Testing: crash injection test + affected scenario E2E test
- Release: expedited release (skip some QA cycles, keep E2E tests)
- Re-enable: after patch deployed and monitored for 30 min with zero crashes

**Step 8: Post-Incident Review** (within 24 hours)
- Meeting: incident commander + affected teams + SRE
- Document: incident-YYYY-MM-DD.md in `/docs/incidents/`
- Template:
  ```markdown
  # Incident Report: {Date} {Time}
  
  **Timeline:**
  - {time1}: Alert triggered, crash rate {rate}%
  - {time2}: Identified root cause
  - {time3}: Kill-switch activated
  - {time4}: Patch deployed
  - {time5}: Monitoring clean for 30 min, re-enabled
  
  **Root Cause:** {description}
  
  **Prevention:** {action items}
  
  **Owners & Deadlines:**
  - @engineer1: Fix implemented by {date}
  - @team-lead: Post-mortem scheduled for {date}
  ```

**On-Call Setup:**
- Rotation: weekly engineer (primary), team lead (secondary)
- Slack integration: `/on-call` command lists current engineer + contact
- Phone alerts: Firebase Crashlytics SMS + Slack (redundant)
- Training: all team members trained on runbook before launch

**Kill-Switch Access Control:**
- API key: stored in GitHub Secrets (encrypted)
- Rotation: every 90 days; old key revoked
- Audit log: every kill-switch activation logged with timestamp, actor, reason
- Verification: kill-switch tested monthly in staging environment

---
---

## 21. Success Metrics & KPIs

### 21.1 User Engagement

| Metric | Target (v1.0) | Target (v1.1) |
|--------|----------|----------|
| Daily Active Users (DAU) | 500 | 2,000 |
| Monthly Active Users (MAU) | 2,000 | 10,000 |
| Average Session Duration | 3 min | 5 min |
| Suggestions Per Session | 5 | 8 |
| Playback Rate (% of suggestions played) | 25% | 40% |
| Favorite Rate (% of clips bookmarked) | 15% | 25% |
| Retention (Day 1 / Day 7 / Day 30) | 60% / 30% / 15% | 70% / 40% / 25% |

### 21.2 Technical Metrics

| Metric | Target |
|--------|--------|
| Crash Rate | <0.01% |
| ANR Rate | 0% |
| Average Suggestion Latency (p50) | 1.5 sec |
| Average Playback Start Latency (p50) | 300 ms |
| Battery Drain Per Active Hour | <12% |
| Memory Usage (peak) | <200 MB |
| App Size (binary only) | <80 MB |
| Cold Start Time | <3 sec |

### 21.3 Quality Metrics

| Metric | Target |
|--------|--------|
| Play Store Rating | ≥4.2 stars |
| Crash-Free Rate | ≥99.9% |
| Permission Grant Rate | ≥85% (microphone) |
| Library Completion Rate | ≥95% (download on first launch) |

### 21.4 Feature Adoption

| Feature | Adoption Target |
|---------|----------|
| Manual Search | 30% of users |
| Favorites (bookmarked ≥1 clip) | 60% of users |
| Settings Customization | 40% of users |
| Language Switch (to Dutch) | 40% of users |

---
---

## 22. Risks & Mitigations (Expanded)

A comprehensive risk table with 15+ identified risks, covering technical, market, compliance, and operational domains.

### Risk Register — Complete Specification

| # | Risk | Category | Likelihood | Impact | Severity | Mitigation Strategy | Contingency Plan | Owner | Timeline | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| R-001 | ML Kit STT latency exceeds 3 seconds, making suggestions feel disconnected from conversation | Technical/Performance | Medium | High | **High** | Implement batch processing (2-sec audio windows); profile latency in Crashlytics; prepare lightweight fallback STT model; measure before beta. Acceptance criteria: p95 latency ≤2.5 sec. | Use lower-accuracy on-device STT fallback if ML Kit fails; accept slightly lower quality. | ML Lead + Android Lead | Week 10–12 | Not started |
| R-002 | Poor suggestion quality (irrelevant, off-topic, or offensive recommendations) leading to user frustration and low adoption | Technical/Product | Medium | High | **High** | Pre-launch QA: manually review top 50 conversation phrases + verify suggestion quality. Implement thumbs up/down rating system. Monitor suggestion_played rate ≥50% post-launch. Adjust tag_weight/semantic_weight based on telemetry. | Disable suggestion engine temporarily (feature flag); revert to manual search only until model retrained. | Product Lead + ML Lead | Week 12–14 | Not started |
| R-003 | Battery drain exceeds 15% per hour, causing user frustration and uninstalls | Technical/Performance | Low | High | **High** | Profile battery during dev (Android Profiler). Optimize mic sampling to 16 kHz. Batch audio every 2 sec instead of streaming. Test: 2-hour continuous recording on real device; measure battery ≤15%/hr. | Implement "eco mode" setting to reduce suggestion frequency to 5-sec intervals; acceptable trade-off for battery. | Android Lead + QA | Week 10–12 | Not started |
| R-004 | Copyright/licensing claims from music publishers due to unlicensed audio in library | Legal/Compliance | Low | Very High | **Critical** | Audit all 300+ clips: verify royalty-free/CC license before launch. Legal review of every license. Ensure commercial use permitted. Implement clip attribution system. | Immediately remove flagged clip from library; issue hotfix within 24 hours; prepare legal response. | Legal Lead + Content Lead | Week 8–12 | Not started |
| R-005 | Privacy backlash: users perceive app as invasive ("listening to me without consent") despite on-device processing | Legal/PR | Medium | Medium | **High** | Clear onboarding: "Raw audio never stored/uploaded." Prominent recording indicator (pulsing mic). Visible privacy policy (Dutch + English). Settings: "Show notification bar icon" toggle. Transparent privacy statement in App Store. | PR response: publish transparency report (aggregate stats: X sessions, Y hours processed, zero breaches). Blog post explaining on-device architecture. | Product Lead + Legal | Week 14+ | Not started |
| R-006 | Play Store rejection due to privacy/permissions violations or content policy breaches | Compliance/Market | Low | Very High | **Critical** | Pre-submission review: verify Play Console requirements (permissions justified, privacy policy required, content filtering). Beta with 1000 users on internal testing track. Address all pre-launch comments. | Resubmit within 5 days with fixes; prepare appeal if rejection is due to misunderstanding. | Product Lead + Legal | Week 14–16 | Not started |
| R-007 | ML embedding model drift: old clips lose relevance as language/culture evolves | Technical/Data | Low | Medium | **Medium** | Generate embeddings using fixed model version (distiluse-base-multilingual-cased-v2); versioning system in Room (embedding_model_version column). Plan model refresh in v1.1 (6 months post-launch). | Manually re-index clips if user complaints spike; schedule offline retraining. | ML Lead | Week 14+ | Not started |
| R-008 | Low user engagement/retention: avg session <5 min, <1 session/week, or DAU plateaus <20K after 3 months | Market/Product | Medium | High | **High** | Define success metrics upfront (Section 1): target 12 min avg session, ≥3 sessions/week. Monitor Firebase Analytics daily. Weekly retention analysis. A/B test: suggestion frequency (2 sec vs 5 sec) to optimize engagement. | Pivot: focus on streamer/content creator vertical (less social, more professional); or sunsetting if metrics don't improve after 6 months. | Product Lead + Analytics | Week 14+ | Not started |
| R-009 | Competitor launches similar context-aware soundboard app; SoundSnap loses first-mover advantage | Market/Competition | Medium | Medium | **Medium** | Fast iteration: plan feature releases monthly (v1.1, v1.2) with semantic improvements. Community building: Discord/Reddit community for app feedback. Marketing: position as "Dutch privacy-first soundboard" vs competitors. | Differentiate on quality (curated 500 clips vs competitor's 10K generic), privacy (on-device vs cloud), and community. | Product Lead + Marketing | Week 14+ | Not started |
| R-010 | Audio library quality is insufficient (poor clip selection, limited categories, outdated content) | Product/Content | Low | Medium | **Medium** | Curation: hand-pick 300–500 clips from Epidemic Sound, Artlist, Zedge. Solicit feedback from alpha testers. Post-launch: monthly curations (add trending clips, remove low-engagement ones). | Implement user-upload feature (P2) to crowdsource library growth. | Content Lead | Week 4–8 | Not started |
| R-011 | Dutch market adoption lags due to poor localization or cultural irrelevance | Market/Localization | Medium | Medium | **Medium** | Professional Dutch translation (not Google Translate). Test with native Dutch speakers. Ensure audio suggestions are culturally relevant (Dutch comedy, Dutch music). Monitor Play Store reviews for localization complaints. | Pivot to English-speaking markets (US, UK, Australia) if Dutch adoption <50K DAU after 3 months. | Product Lead + Localization | Week 14–16 | Not started |
| R-012 | GDPR/AVG violations: improper data retention, lack of user consent, data breach exposure | Legal/Compliance | Low | Very High | **Critical** | Explicit consent for analytics/data storage (opt-in in onboarding). Implement auto-deletion (90-day transcripts, 1-year playbacks). Allow data export + manual deletion anytime. Annual privacy audit. Encryption at rest (DataStore). | Notify affected users within 72 hours of breach; mandatory reporting to Dutch DPA; public apology + remediation plan. | Privacy Lead + Legal | Week 14+ | Not started |
| R-013 | Thermal throttling / CPU overheating during long recording sessions (2+ hours) | Technical/Performance | Low | Medium | **Medium** | Test on real device: 2-hour continuous recording, monitor thermal API. Optimize batch processing to reduce CPU load. Implement adaptive batching: if CPU >75°C, increase batch window to 3 sec. | Implement "pause suggestion engine" toggle: user can disable suggestions to reduce thermal load. | Android Lead + QA | Week 10–12 | Not started |
| R-014 | App size bloat: exceeds 85 MB target, causing download friction on low-storage devices | Technical/Performance | Low | Medium | **Medium** | Audio compression: OGG 128 kbps mono (~250 KB/clip). Use vector drawables for icons. ProGuard obfuscation + resource shrinking. Test release APK size with `./gradlew bundleRelease`. Fail build if >85 MB. | Implement deferred library download: 50-clip core in app, 400+ clips downloaded on first run. | Android Lead + DevOps | Week 8–10 | Not started |
| R-015 | Network dependency for library download / feature flags: app broken or degraded if network unavailable during onboarding | Technical/Reliability | Medium | Medium | **Medium** | Cache library subset (50 clips) bundled in app. Library download optional (onboarding offers "Continue with cached subset" button). Feature flags: fallback to hardcoded defaults if `/config` unreachable. Works 100% offline after initial download. | Use partial cached library for entire session; guide users to download full library later when network available. | Android Lead | Week 10–12 | Not started |
| R-016 | Onboarding drop-off: users abandon app before first recording due to permission requests or complex setup | Product/UX | Medium | Medium | **Medium** | Streamline onboarding: 4 steps (permissions, library, tutorial, first recording). Provide clear "why" for each permission. Allow skipping non-critical steps (notifications, analytics). Track drop-off rate; if >30%, redesign flow. | A/B test: minimal onboarding (2 steps) vs detailed (5 steps); measure completion rate. | Product Lead + Design | Week 12–14 | Not started |

### Risk Severity Matrix

```
           Low         Medium       High       Very High
Low       Ignore      Monitor      Plan       Contingency
Medium    Monitor     Plan         Mitigation Required
High      Plan        Mitigate     Escalate   Critical Path
Very High Contingency Escalate     Critical   BLOCKER
```

### Risk Management Cadence

- **Initial Assessment:** Week 4 (after Round 1 design complete)
- **Weekly Review:** Every Monday dev sync (identify new risks, update mitigations)
- **Risk Retrospective:** End of each sprint (post-mortems on realized risks)
- **Pre-Launch Risk Audit:** Week 14 (final assessment before beta)
- **Post-Launch Monitoring:** Daily Crashlytics dashboard, weekly retention analysis, monthly Play Store review sentiment
- **Escalation Path:** R-016 (Onboarding drop-off) → discuss with Product Lead → escalate to CEO if >30% drop-off → consider pivoting feature set

### Continuous Risk Monitoring (Post-Launch)

**Firebase Analytics Dashboards (Daily):**
- Crash rate (target <0.05%)
- Session duration (target 12 min avg)
- Suggestion adoption rate (target >50%)
- Battery drain reports (target ≤15%/hr)

**Play Store Monitoring (Weekly):**
- Star rating trend
- Negative review sentiment analysis (automation + manual spot-checks)
- Uninstall rate (if exceeds 5%/week, trigger investigation)

**Custom Telemetry (Real-Time):**
- Suggestion latency p95 (target ≤2.5 sec)
- Library download success rate (target >95%)
- Permission grant rate (target >70% for RECORD_AUDIO)

---
---

## 22. Testing Architecture

<\!-- addressed: C-2-005 -->
<\!-- addressed: C-2-020 -->

<\!-- addressed: C-2-005 -->

### 22.1 Unit Testing Strategy

**In-Memory Room Database Testing:**
```text
@RunWith(RobolectricTestRunner::class)
class AudioClipDaoTest {
    private lateinit var database: SoundSnapDatabase
    private lateinit var audioClipDao: AudioClipDao
    
    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            context = ApplicationProvider.getApplicationContext(),
            klass = SoundSnapDatabase::class.java
        ).build()
        audioClipDao = database.audioClipDao()
    }
    
    @After
    fun teardown() = database.close()
    
    @Test
    fun searchSemanticByEmbedding_returnsMatchingClips() = runTest {
        // Insert test clips with known embeddings
        val testClips = listOf(
            AudioClip(id = 1, embedding = floatArrayOf(0.8f, 0.7f, 0.9f), popularity = 100),
            AudioClip(id = 2, embedding = floatArrayOf(0.2f, 0.1f, 0.3f), popularity = 50)
        )
        audioClipDao.insertAll(testClips)
        
        val queryVector = floatArrayOf(0.75f, 0.65f, 0.85f)
        val results = audioClipDao.searchSemanticByEmbedding(queryVector, threshold = 0.7f)
        
        assertEquals(1, results.size)
        assertEquals(1, results[0].id)
    }
}
```

**DAO Integration Testing Scope:**
- DAO test coverage: ≥80% of DAO methods (query, insert, update, delete, search)
- Room @Transaction testing: concurrent writes, conflict resolution
- Embedding search latency validation: <1 second per 500-clip search
- Builder fixtures for test data:
  ```text
  object TestAudioClipBuilder {
      fun withId(id: Long) = AudioClip(id = id, ...)
      fun withEmbedding(vector: FloatArray) = AudioClip(..., embedding = vector)
  }
  ```

**Flow-Based Use Case Testing (Turbine):**
```text
@Test
fun recordingUseCase_emitsSuggestionsOnTranscriptUpdate() = runTest {
    val mockSTT: MLKitSTTDataSource = FakeMLKitSTTDataSource()
    val useCase = RecordingUseCase(mockSTT, mockAnalysis)
    
    val suggestions = useCase.suggestionsFlow.test {
        mockSTT.emitTranscript("heartbroken song")
        val emission = awaitItem()
        assertEquals(3, emission.size)  // Expect 3–5 suggestions
        cancelAndConsumeRemainingEvents()
    }
}
```

### 22.2 Integration Testing

**Espresso UI Test Scenarios:**
1. Recording screen: record → suggestions appear → tap suggestion → playback starts
2. Search screen: input keyword → results displayed → pagination works
3. Favorites: add favorite → appears in list → delete removes it
4. Onboarding: complete all steps → first recording works
5. Permission denied: skip RECORD_AUDIO → search-only mode

**ML Kit Speech Recognizer Mocking:**
```text
class FakeMLKitSTTDataSource : MLKitSTTDataSource {
    override suspend fun recognize(audioBytes: ByteArray): String {
        // Return deterministic transcripts for testing
        return when (audioBytes.size) {
            < 1000 -> "short speech"
            else -> "longer conversation with multiple words"
        }
    }
}
```

### 22.3 Critical Failure Scenario Testing

**Battery & Thermal Testing (2-Hour Recording Session):**
- Baseline drain: ≤15% per hour (NFR-002 target)
- Test setup: record continuously for 2 hours on real device (not emulator)
- Measure: battery %, thermal temp, no CPU throttling
- Tools: `adb shell dumpsys batteryproperties`, thermal API monitoring
<!-- addressed: C-4-015 -->
- Pass criteria: battery drain ≤15%/hr, device <45°C

**Permission Revocation Mid-Recording:**
- Test: `adb shell cmd appops set RECORD_AUDIO DENY`
- Expected: recording stops immediately, toast "Recording stopped — microphone access revoked"
- Session state: session marked "interrupted", can be resumed later

**ML Kit Failure Injection:**
- Simulate STT timeout (no response after 3 sec)
- Expected: user sees "Listening..." spinner, graceful timeout after 5 sec, "No speech detected"
- Simulate STT crash: recordingUseCase catches exception, logs to Crashlytics, user sees error toast

**Network Failure Tests:**
- Library download interrupted: verify DownloadManager resume capability
- Feature flag `/config` unreachable: verify fallback to cached config or hardcoded defaults
- Firebase initialization fails: verify app launches without crash

**Background Audio Playback Validation:**
- Play audio clip, start another app, minimize SoundSnap → audio continues
- Volume buttons control SoundSnap playback (not system volume)
- Audio session handles ducking (e.g., Maps directions pause audio)

---

### 22.4 Quality Gates & CI/CD Integration

<\!-- addressed: C-2-019 -->

**Coverage Target & Reporting:**
- Line coverage minimum: ≥70% for domain + data layers (Jacoco/Kover)
- UI coverage: ≥50% for Compose screens (Espresso + Compose UI tests)
- Excluded: Hilt-generated code, Compose lambdas, boilerplate
- Tool: Jacoco or Kover (integrated via Gradle plugin)
- CI reporting: fail build if coverage drops below 70% (tracked per commit)
- Historical tracking: coverage report dashboard (weekly trend)

**Build Verification Checklist:**
- Release APK: `./gradlew bundleRelease`
- ProGuard verification: crash injection tests (JSON, embedding search, library loading)
- APK size: ≤85 MB (fail if exceeds)
- Method count: ≤65K (main dex)
- Lint warnings: 0 critical, ≤5 warnings
- Unit tests: ≥95% pass rate
- Integration tests: ≥90% pass rate
- Espresso UI tests: ≥85% pass rate on API 30+

---

---

## 23. Killer Features (EXPANDED)

### Killer Feature 1: Real-Time Semantic Matching

**What It Does:**
While users are talking, the app listens, understands the topic/sentiment/context, and suggests audio clips that match not just keywords, but the emotional and semantic nuance of the conversation. It's not "I heard 'sad,' so here's sad music"—it's "I detected melancholy in your tone, so here's melancholy music, heartbreak quotes, and a meme about failure."

**Why It's Killer:**
Competitors (existing soundboard apps like Soundboard, Zedge) require manual search: you have to stop talking, type a keyword, and wait for results. **SoundSnap does this automatically and intelligently.** The sound is ready before you even realize you need it. This is zero-friction audio insertion into conversation—the holy grail of social apps. Users feel like the app reads their mind.

**Technical Implementation:**

**Embedding Model & Storage:**
- Model: distiluse-base-multilingual-cased-v2 (Hugging Face Transformers) or quantized custom RoBERTa (384-dimensional embeddings)
- Pre-compute phase: offline, take each clip's title + description + tags, convert to embedding vector via sentence-transformer library
- Storage: Room database, AudioClip.embedding_vector as Float array (~1.5 KB per clip)
- Update strategy: v1.0 static embeddings; v1.1+ add mechanism to recompute for new clips with same model version

**Query Embedding & Similarity Scoring:**
- User's transcript analyzed by NLP → extract keywords, sentiment, topics (e.g., "sad", "breakup", "relationship")
- Context converted to embedding (average or concat of keyword embeddings) using same model
- Cosine similarity computed between query embedding and each clip embedding: score = (A · B) / (|A| |B|)
- Threshold: 0.7 (tunable in v1.1+, default range 0.6-0.85)
- Ranking: final_score = 0.4 × tag_match + 0.6 × semantic_similarity
  - tag_match = 1.0 if query keyword matches clip tag exactly, 0.5 if partial, 0.0 if no match
  - semantic_similarity = cosine_similarity (clipped to 0.0-1.0)
- Return top 5 clips by final_score

**Why It Differentiates:**
- Pure tag-based systems (most competitors) miss semantic nuance: tag "sad" matches only clips tagged "sad," missing "heartbreak," "melancholy," "failure" which are semantically similar but different tags
- Pure keyword search (Google Play Instant, YouTube) requires user interaction, breaking the social moment
- SoundSnap's hybrid approach is 10x more intuitive: suggestions feel serendipitous and contextually perfect, not mechanical

**Demo Scenario (30-Second Pitch):**
User A: "That movie was so boring..."  
SoundSnap suggests: sad violin music, "This is fine" meme (acceptance), breakup quote  
User B: "Right? Let's never talk about it again."  
SoundSnap detects mood shift from boredom → avoidance; suggests: upbeat recovery song, "Moving on" montage clip, joke about forgetting bad movies  
User taps one clip → audio plays in 500ms → friends laugh → moment perfect  
**Killer outcome:** The app *read the room* and had the right sound ready. No friction, no search, just perfect audio.

**Implementation Sketch (Spec-Level):**
```
Use Case: GenerateSuggestionsUseCase
Input: transcript (String), previous_context (optional, for continuity)
Output: List<Suggestion> (top 5 clips with scores)

Steps:
1. NLP.analyzeContext(transcript)
   → keywords: ["sad", "breakup"], sentiment: negative, topics: ["relationships"]
2. QueryEmbedding = Embedding.compute(keywords + topics)
3. For each clip in AudioClip table:
     clipEmbedding = clip.embedding_vector (pre-computed)
     tagMatch = 1.0 if keyword in clip.tags else 0.5 if semantic_similarity > 0.7 else 0.0
     semanticSim = cosine_similarity(queryEmbedding, clipEmbedding)
     finalScore = 0.4 * tagMatch + 0.6 * semanticSim
4. Sort by finalScore descending, take top 5
5. Return list to UI as suggestion cards
```

**Success Metrics:**
- Suggestion adoption rate: ≥50% of suggestions are played by users (vs. dismissed/ignored)
- NPS (Net Promoter Score) for suggestion quality: ≥7/10 in user surveys
- Semantic relevance at p50: ≥0.75 cosine similarity (users rate suggestion quality in thumbs up/down)
- Click-through rate: ≥40% of cards tapped within 5 seconds of appearance (engagement metric)

---

### Killer Feature 2: Conversation Mood DJ

**What It Does:**
The app detects emotional shifts in real-time conversation—happy → serious → awkward → funny—and dynamically adjusts suggestions. A moment ago you were laughing, now the conversation turned somber; the app *feels* it and pivots to emotional, introspective quotes. Then someone cracks a joke; suggestions snap to comedic SFX and upbeat music. The app is like a DJ who reads the crowd and adjusts the vibe.

**Why It's Killer:**
Human conversation is **not monotonal**—it flows through emotional arcs. Most soundboard apps treat every moment as isolated; they suggest the same type of clip regardless of context flow. **SoundSnap understands the rhythm of human interaction.** Users feel seen and understood. It's not just a tool; it's an empathetic co-conversationalist.

**Emotional Detection & Mood Categories:**

**Sentiment Analysis (Per Segment):**
- Input: last 30-60 seconds of transcript
- Model: Hugging Face transformers/distilbert-base-uncased-finetuned-sst-2-english (or Dutch equivalent)
- Output: sentiment_score in [-1, 1]
  - -1.0: very negative (sad, angry, frustrated)
  - 0.0: neutral (factual, informational)
  - +1.0: very positive (happy, excited, delighted)
- Confidence: 0.6+ required to register as meaningful sentiment

**Mood Trajectory Tracking:**
- Maintain sliding window of last 5 sentiment scores (every 30 seconds)
- Compute sentiment_trend: is sentiment increasing (happy direction), decreasing (sad direction), stable?
- Detect transitions:
  - Happy → Sad: user mentions a problem or bad experience
  - Sad → Happy: user finds silver lining or recovery
  - Neutral → Awkward: long pause, topic avoidance language, hedging ("um," "well...")
  - Awkward → Funny: someone breaks tension with joke

**Category-to-Mood Mapping:**

| Mood | Sentiment Range | Suggested Categories | Boost Weight |
|------|-----------------|----------------------|--------------|
| Very Happy | +0.8 to +1.0 | Upbeat music, party SFX, funny memes | +2.0x |
| Happy | +0.6 to +0.8 | Positive music, light comedy, celebration clips | +1.5x |
| Neutral | -0.2 to +0.2 | Informational quotes, chill music, talk radio | 1.0x |
| Sad | -0.6 to -0.2 | Melancholic music, breakup quotes, sympathy memes | +1.5x |
| Very Sad | -1.0 to -0.6 | Dramatic quotes, introspective music, heart-felt moments | +2.0x |
| Awkward | Special detection (silence, hedging) | Icebreaker jokes, awkward-but-relatable memes, recovery songs | +1.5x |

**Transition Behavior:**

When mood shifts detected, suggestion weighting transitions smoothly:
- If happy → sad detected: gradually reduce happy music weight (over 2 suggestion cycles), boost sad content
- Visual feedback: suggestion cards might show a subtle color shift (warm yellows → cool blues) to signal mood change
- User never sees abrupt suggestion swap; it feels natural and flowing

**Why It Differentiates:**
- No competitor (Soundboard, Zedge, etc.) tracks emotional trajectory; they're "dumb" libraries
- SoundSnap's mood DJ feature shows emotional intelligence, making the app feel intuitive and alive
- Users experience "wow, the app *gets* the emotional arc of this conversation"

**Demo Scenario (60-Second Pitch):**
Three friends talking. Friend A: "I just got dumped." 🎵 Suggestions shift to melancholic indie music, breakup movie quotes.  
Friend B: "That's terrible! Where's the jerk?"  
Friend C: "Let me tell you, I had worse..."  
🎵 Sentiment lingers sad; suggestions remain emotional, but shift to "we've all been there" sympathy memes.  
Suddenly, Friend A: "But honestly, they were pretty annoying anyway." 😂  
🎵 Sentiment bounces to positive; suggestions shift to upbeat recovery anthems, "dodged a bullet" memes.  
Friend B plays one: "I'M GONNA LIVE FOREVER!" (movie clip)  
Friends burst out laughing. **Moment perfect.** The app read the emotional arc and had the right sound for every beat.

**Implementation Sketch (Spec-Level):**
```
Use Case: TrackMoodTrajectorySuggestions
Input: transcript_segment (last 30 sec), previous_mood_window (last 5 sentiment scores)
Output: List<Suggestion> (top 5 clips, weighted by mood)

Steps:
1. Sentiment = sentimentModel.analyze(transcript_segment)
2. mood_window.append(Sentiment)  // keep last 5
3. trend = compute_trend(mood_window)  // increasing/decreasing/stable
4. mood_category = categorize_sentiment(Sentiment, trend)  // happy, sad, awkward, etc.
5. Generate baseline suggestions (semantic matching as Killer Feature 1)
6. For each suggestion:
     boost = mood_weights[mood_category]
     final_score = original_score * boost
7. Re-rank by final_score, return top 5
8. Optionally, render suggestion cards with mood-shifted colors (warm for happy, cool for sad)
```

**Success Metrics:**
- Suggestion relevance to mood shift: ≥70% of suggestions rated appropriate for detected mood by users
- User retention (mood-aware sessions): users who experience mood-aware suggestions return >2x more often
- Session duration: average recording session +20% longer (users don't stop recording; they're engaged in mood conversation)

---

### Killer Feature 3: Social Highlights Reel

**What It Does:**
After a recording session ends, SoundSnap generates a short "highlights summary" of the best moments: screenshots of the funniest/most relevant suggestion clips played, overlaid with conversation context (keywords, mood highlights), and a shareable summary card. Users can share this with friends ("Check out what SoundSnap played during our hangout!"), export as a video, or save to favorites.

**Why It's Killer:**
Soundboards are fun in the moment, but they don't create lasting memories. **SoundSnap captures the *social narrative* of the session.** Users can relive the fun, share the app with friends ("Look, it's like a personal DJ"), and build social proof. This transforms SoundSnap from a tool into a memory keeper. It drives word-of-mouth viral adoption.

**Highlights Generation Logic:**

**Scoring Clips for Highlights:**
- Played clips ranked by: completion % (user played full clip or skipped), user rating (thumbs up), relevance_score (how well it matched context), time_in_session (earliest/latest moments are memorable)
- formula: highlight_score = 0.3 × completion% + 0.3 × relevance_score + 0.2 × time_recency + 0.2 × user_rating
- Top 3-5 clips selected for highlights reel

**Summary Card Content:**
- Title: "SoundSnap Session: [Date, Time]" or "🎵 Your SoundSnap Vibe: [Mood Summary]"
- Body: 3-5 clip thumbnails + durations, conversation mood arc (visualized as sentiment line graph), top keywords from session, friend count present (optional)
- Footer: "Share with friends" or "Export as video" buttons
- Style: clean, shareable (looks good on mobile screens)

**Shareable Formats:**

1. **Summary Card (Built-in):** PNG image, 1080×1080 px, includes SoundSnap logo, session stats, clip thumbnails, QR code to app
2. **JSON Export:** `{ session_id, date, duration, clips_played: [{title, duration, timestamp}], mood_summary, keywords }`
3. **Video (P2):** 15-30 sec video: clips play with mood bar, friends' names, music montage style

**Demo Scenario:**
Session ends. User taps "View Highlights."  
Screen shows: "🎵 Your Vibe: Hilarious → Awkward → Recovery (15 min)"  
Top clips: Airhorn (played 100%), "That's what she said" (80%), "Nailed it" meme (75%)  
User taps "Share to Instagram" → opens Instagram with pre-filled caption "Check out our SoundSnap session 🎵 [link]"  
Friend clicks link → sees summary, tries SoundSnap → downloads app. **Viral loop engaged.**

**Implementation Sketch (Spec-Level):**
```
Use Case: GenerateSessionHighlights
Input: session_id (RecordingSession ID)
Output: HighlightsCard (shareable summary)

Steps:
1. Fetch all Suggestion + Playback records for session
2. For each clip played:
     highlight_score = 0.3 * (played_duration / clip_duration) 
                     + 0.3 * relevance_score 
                     + 0.2 * recency 
                     + 0.2 * user_rating
3. Sort by highlight_score, take top 5
4. Fetch session metadata: start_time, end_time, duration, mood_arc (sentiment trajectory)
5. Extract top 5 keywords from full transcript
6. Generate HighlightsCard:
     - title = "SoundSnap Session: [Date]"
     - clips_shown = [clip1, clip2, ..., clip5] with thumbnails
     - mood_summary = "Happy → Sad → Funny" (based on sentiment trajectory)
     - keywords = ["relationship", "breakup", "recovery"]
     - share_buttons = [Instagram, Twitter, WhatsApp, Gmail, Export as JSON]
7. Render card, show to user with "Share" and "Close" buttons
```

**Success Metrics:**
- Share rate: ≥30% of sessions result in user sharing highlights with friends
- Viral coefficient: shared summary links result in ≥20% download conversion
- Session engagement: average session duration +25% (users want to create shareable moments)
- Social proof: ≥40% of new users cite "a friend shared highlights" as reason for download

---
---

## 24. CI/CD Pipeline

### 24.1 GitHub Actions Workflows

**Workflow 1: PR Checks (on push to any branch)**
```yaml
name: PR Checks
on: [push, pull_request]
jobs:
  lint-and-test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '21'
      - run: ./gradlew spotlessCheck detekt
      - run: ./gradlew test --coverage
      - run: ./gradlew publish
      - upload-artifact: coverage reports
```

**Workflow 2: Nightly Build (UI tests, release build)**
```yaml
name: Nightly Build
on:
  schedule:
    - cron: '0 2 * * *'
jobs:
  ui-tests-and-release:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
      - run: ./gradlew connectedAndroidTest
      - run: ./gradlew assembleRelease
      - upload-artifact: apk/aab
```

**Workflow 3: Release to Play Store (manual trigger)**
```yaml
name: Release to Play Store
on: workflow_dispatch
jobs:
  release:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - run: ./gradlew bundleRelease
      - uses: r0adkll/upload-google-play@v1
        with:
          serviceAccountJson: ${{ secrets.PLAY_STORE_JSON }}
          packageName: com.soundsnap.app
          releaseFile: app/build/outputs/bundle/release/app-release.aab
          track: internal (then beta, then production)
```

### 24.2 Quality Gates

**Pass Criteria:**
- ✅ All unit + integration tests pass (100% execution, ≥70% coverage)
- ✅ Detekt static analysis: 0 issues
- ✅ ktlint formatting: 0 violations
- ✅ No security warnings in dependency scan
- ✅ Crash rate <0.01% (based on nightly UI tests)

**Fail Criteria:**
- ❌ Test coverage drops below 70%
- ❌ New crash introduced in nightly tests
- ❌ Detekt issues exceed baseline
- ❌ ktlint violations not fixed

---
---

## 25. App Size Budget (EXPANDED)

**Target:** Android App Bundle (AAB) ≤85 MB, Installed app ≤120 MB

---

### Detailed Component Breakdown & Sizes

| Component Category | Component | Est. Size (MB) | % of Total | Notes |
|---|---|---|---|---|
| **App Code** | Compiled Kotlin (after R8 ProGuard) | 8 | 10% | All modules: app, feature:*, domain, data, core:* combined and obfuscated |
| **Jetpack Compose** | Compose runtime + Material3 + Ui | 5 | 6% | androidx.compose:*, androidx.material3:* |
| **ML Kit** | On-device Speech Recognizer model (Dutch + English) | 12 | 15% | Binary .pb files, quantized models |
| **Core Android Libraries** | Retrofit 2 (HTTP) + OkHttp 4 (networking) | 3 | 4% | Network stack for future expansion |
| **Core Android Libraries** | Room database library + SQLite bindings | 2 | 2% | Database persistence layer |
| **Core Android Libraries** | Hilt dependency injection | 1 | 1% | DI framework, minimal runtime size |
| **Core Android Libraries** | Timber logging | 0.1 | 0.1% | Slim logging utility |
| **Other Dependencies** | Firebase Core + Analytics + Crashlytics | 4 | 5% | Analytics, crash reporting (no Firestore v1.0) |
| **Other Dependencies** | Coil image loading (v2) | 2 | 2% | Image caching and loading for clip thumbnails |
| **Other Dependencies** | Datastore + Protobuf | 1.5 | 2% | Preference persistence (lightweight alternative to SharedPreferences) |
| **Other Dependencies** | Kotlin Standard Library | 2 | 2% | Stdlib for Kotlin runtime |
| **Other Dependencies** | AndroidX core, lifecycle, navigation | 3 | 4% | Base AndroidX libraries |
| **Resource Assets** | Drawable vectors (icons, buttons, illustrations) | 2 | 2% | SVG-based vectors, no PNG bitmaps |
| **Resource Assets** | Strings (en-US + nl-NL) | 0.5 | 0.6% | String resources, localization |
| **Resource Assets** | Colors, themes, dimensions | 0.3 | 0.4% | XML color definitions, Material3 theme |
| **Resource Assets** | Fonts (system + custom, if any) | 0.5 | 0.6% | Included custom fonts (if not using system fonts) |
| **Audio Library** | Core library: 300–500 audio clips (OGG 128 kbps mono, ~5-30 sec each) | 30–50 | 40–50% | Average 250 KB per clip: 300 clips = 75 MB raw; compressed bundle ≈30–50 MB |
| **SUBTOTAL (Code + Libs + Resources)** | | 45–55 | 50–60% | Varies by audio library size decision |
| **TOTAL AAB Target** | | ≤85 | 100% | Compressed; varies by Android version bundle splits |
| **Installed Size (Device)** | Uncompressed on Android 9+ (with splits) | ≤120 | — | Depends on device arch (arm64, armv7); 120 MB is upper bound |

---

### Audio Library Sizing Strategy

**Decision Point:** Bundle library or download on first run?

**Option A: Bundle (Smaller Download, Larger App)**
- Audio clips packaged in app as assets (assets/ or res/raw/)
- No download needed; works immediately offline
- App size: ~75 MB code+libs+audio (if bundling 300 uncompressed clips)
- Play Store AAB: 85 MB (after compression)
- Pros: Zero latency, true offline, simpler UX
- Cons: Larger APK, longer install time

**Option B: Download on First Run (Larger Download, Smaller App)**
- App ships with ~50 cached clips; full library (300) downloaded on onboarding
- Download size: 50–75 MB (compressed)
- App size (AAB): ~35–45 MB (code+libs+cached subset only)
- Pros: Faster initial install, users control download (cellular vs. WiFi), streaming updates possible
- Cons: Requires network on first run, download progress UX needed
- **Recommended for v1.0:** Option B with cached fallback (users can proceed with 50 clips after 10 sec)

---

### Optimization Strategies

**Code Optimization:**
1. **R8 ProGuard Shrinking:** Enable aggressive shrinking in build.gradle.kts
   ```
   release {
       minifyEnabled true
       shrinkResources true
       proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
   }
   ```
   - Target: remove unused code from libraries, optimize class names
   - Expected reduction: 30–40% of code size (12 MB → 8 MB)

2. **Unused Resource Stripping:** Configure resConfigs to exclude unsupported locales
   ```
   android {
       defaultConfig {
           resConfigs "en", "nl"  // Only English and Dutch resources
       }
   }
   ```
   - Expected reduction: 10–15% of resource size

3. **Dependency Cleanup:** Remove transitive dependencies not used
   ```
   gradle app:dependencies --all | grep -i unused
   ```

**Library Optimization:**
1. **Jetpack Compose:** Already optimized for size; Material3 is required.
2. **ML Kit:** Download only English + Dutch language models, exclude others
3. **Firebase:** Use only essential modules (Analytics, Crashlytics); exclude Firestore, Cloud Messaging (v1.0)
4. **Third-party:** Prefer lightweight alternatives:
   - Retrofit instead of Volley (smaller footprint)
   - Timber instead of Android Log (minimal size)

**Audio Encoding:**
1. **Codec:** OGG Vorbis (audio/ogg), not AAC or MP3
   - OGG 128 kbps mono = ~6 KB/second = ~180 KB for 30-sec clip
   - 300 clips × 180 KB = 54 MB total (before app packaging compression)
   - Play Store AAB compression reduces to ~30–40 MB

2. **Bit Rate Tuning:**
   - Dialog/voiceovers: 64 kbps (smaller, acceptable quality)
   - Music: 128 kbps (balance quality and size)
   - Test on real devices to verify quality acceptable

3. **Channel Configuration:** Mono for all clips (reduce from stereo if necessary)

**Play Store AAB Compression:**
- Android App Bundle compresses assets, code, resources with brotli compression
- Final AAB size typically 40–50% of uncompressed size
- 85 MB AAB ≈ 170–200 MB raw, uncompressed

---

### Component Size Validation Checklist

**Pre-Build Validation:**
- [ ] Build gradle with minifyEnabled=true, shrinkResources=true for release
- [ ] APK analyzer (Android Studio) shows breakdown: code %, resources %, assets %, native libs %
- [ ] APK code size (after R8): <15 MB
- [ ] Compose + Material3 total: <8 MB
- [ ] ML Kit + models: <12 MB
- [ ] Audio library (if bundled): <50 MB; (if download): <75 MB with compression
- [ ] All dependencies combined: <10 MB

**Post-Build Validation:**
- [ ] AAB generated via `./gradlew bundleRelease`
- [ ] AAB file size: <85 MB (test with `bundletool analyze-bundle`)
- [ ] On-device installation size (via Play Console staging): <120 MB on Pixel 4a (Arm64 v8a, Android 11)
- [ ] Test install on budget device (Moto E, 2 GB RAM, older OS): install succeeds, app launches <3 sec

**Runtime Validation:**
- [ ] App memory footprint: <200 MB (active recording + suggestions)
- [ ] Audio library database (Room): <50 MB SQLite file on disk
- [ ] Cache directory usage: <100 MB for temporary files, cleaned on app restart
- [ ] Storage check in Settings: total app size reported <120 MB to user

---

### Monitoring & Optimization Plan (Ongoing)

**Metrics Tracked:**
- AAB size per release version (trend over time)
- Download size and installation time (Play Console metrics)
- App size on device (Settings > Apps > SoundSnap)
- Code coverage + dead code detection (Detekt, lint)

**Thresholds & Alerts:**
- AAB size creeps above 85 MB → trigger code review, remove unnecessary dependencies
- APK code size (after R8) exceeds 15 MB → investigate bloated libs, consider alternatives
- Installation size on device exceeds 120 MB → reduce audio library, trim resources

**Quarterly Reviews:**
- Dependency audit: identify unused transitive dependencies, update major versions (Jetpack, Firebase)
- Audio library review: retire low-adoption clips, add new ones (keep total size stable)
- Profiling: identify top 3 largest components, brainstorm optimizations
- Benchmark: compare size metrics to competing apps (Soundboard, Zedge)

**Future Optimization (v1.1+):**
- Dynamic feature modules: defer non-essential features (history, advanced search) to on-demand download
- App Clips: create minimal app clip for quick sound search (separate, <10 MB)
- Play Console managed Google Play services: reduce Firebase overhead if alternative available

---

End of Expansion 2 Document
---

## 26. Backup & Restore Strategy
<\!-- addressed: C-2-015 -->
<\!-- addressed: C-2-016 -->


<\!-- addressed: C-1-015 -->

### 26.1 User Data Backup

**Automatic (via Android Backup API - P2):**
- DataStore (app preferences) encrypted and backed up automatically
- Implementation: Use `BackupAgentHelper` with HTTPS transport to backup server (P2)
- Or confirm local-only via Android Device Transfer API (no cloud)
- Room database: NOT backed up automatically (large, device-specific)

**Manual Export/Import (v1):**

**Export:**
- User taps Settings > "Export all data" → generates JSON with:
  - Favorites (clip IDs, dates)
  - Sessions (metadata, not full transcripts to reduce size)
  - Ratings/preferences
- File format: `{ version: 1, exported_at: ISO8601, favorites: [...], sessions: [...], ratings: [...] }`
- Shareable via email, cloud storage, intent sharing
- Stored in app's cache or Downloads directory

**Import:**
- Launch app with exported JSON file (via intent: `android.intent.action.VIEW`, MIME type `application/json`)
- Parse JSON, restore favorites + sessions + ratings into Room
- Show success toast with count of restored items
- Existing data NOT overwritten (merge/append strategy)

**Test Case:**
- Export full data
- Uninstall app
- Reinstall app
- Import JSON via intent
- Verify favorites restored, sessions listed, ratings preserved

### 26.2 Cloud Backup (P2)

**Firebase Firestore Sync (Planned):**
- Sync favorites + session metadata to Firestore (not full transcripts)
- Enable seamless device-to-device sync
- Encrypted at rest in Firestore


<\!-- addressed: C-3-06 -->

**Revised Deletion Strategy (GDPR Article 17 Compliance):**
- **Hard-delete immediately** (NOT 30-day soft-delete)
- **Undo window**: 10 minutes only; after that, permanent hard-delete
- **Rationale**: 30-day window violated GDPR Right to be Forgotten

**Updated Text (26.3):**
"User can request immediate deletion (Right to be Forgotten per GDPR Article 17). App hard-deletes immediately; 10-minute undo window for accidental deletions. After 10 minutes, deletion is permanent and irreversible."

**Owner**: Privacy Lead + Development | **Timeline**: Critical for v1.0 launch

### 26.3 Restore Strategy
<\!-- addressed: C-4-007 -->

**App Reinstall:**
- Android Backup (P2): preferences automatically restored from backup server
- Room database: empty initial state (user can import export JSON)
- Library re-downloaded on first launch
- User must re-import sessions manually via import JSON feature

**Data Clearing:**
- User can clear all data from Settings
- Cascades: deletes sessions → cascades to suggestions, playbacks
- Favorites separate (user must delete individually)
- Clears DataStore preferences

---
---

## 27. Crash Recovery Specification

### 27.1 Exception Handling

**Try-Catch Blocks:**
- Recording start/stop: catch and log, show toast
- Suggestion generation: return empty list if NLP fails
- Audio playback: catch and retry once, then fallback
- Database operations: catch SQLiteException, log, return empty

**Uncaught Exceptions:**
- Firebase Crashlytics tree catches and reports
- App attempts graceful restart (via UncaughtExceptionHandler)
- User sees dialog: "SoundSnap stopped. Restart?" with button

### 27.2 State Recovery
<\!-- addressed: C-4-017 -->

<\!-- addressed: C-1-016 -->

**Recording Session Recovery:**
- Add Room column to RecordingSession: `last_active_at` (Long, nullable timestamp)
- If app crashes during recording, RecordingSession remains in DB with last_active_at = last timestamp
- On restart: HomeScreenViewModel checks if session not explicitly stopped AND last_active_at <5 min ago
- Show recovery dialog: "Resume last recording?" with "Resume" + "New Session" buttons
- Resume: Query Suggestion table for session, re-render suggestion cards
- Implementation: Use SavedStateHandle in HomeScreenViewModel to preserve `_currentSessionId`, `_lastTranscript`, `_activeContext`

| Component | Type | Annotation | Purpose | Preservation |
|-----------|------|-----------|---------|--------------|
| HomeScreenViewModel | Class | @HiltViewModel | Main UI logic for home/recording screen | Scoped to activity lifetime |
| recordingRepo | Constructor param | @Inject | RecordingRepository dependency | Via Hilt injection |
| savedStateHandle | Constructor param | @Inject | Android SavedStateHandle for state persistence | Automatic, survives process death |
| _currentSessionId | StateFlow property | Private backing field | Stores current recording session ID | Via SavedStateHandle.getLiveData<Long?> |
| _lastTranscript | StateFlow property | Private backing field | Stores last captured transcript text | Via SavedStateHandle.getLiveData<String> |
| _activeContext | StateFlow property | Private backing field | Stores active context analysis state | Via SavedStateHandle.getLiveData |

<\!-- addressed: C-3-11 -->

**Crash Loop Breaker & State Corruption Handling:**
```text
private val MAX_RECOVERY_ATTEMPTS = 2
fun resumeLastSession() {
    if (recoveryAttemptCount >= MAX_RECOVERY_ATTEMPTS) {
        startNewSession(); return
    }
    recoveryAttemptCount++
}
val sessionId = try {
    savedStateHandle.get<Long>("current_session_id") ?: -1L
} catch (e: Exception) {
    logAnalyticEvent("RECOVERY_STATE_CORRUPT"); -1L
}
```
**Recovery Dialog**: "Resume last recording? (If crashes occur, try 'New Session'.)"
**Owner**: Development + QA | **Timeline**: Before v1.0 release

**SavedStateHandle Behavior:**
- Automatically restores state when activity is recreated after process death
- Key-value store: getLiveData(key, defaultValue) pattern
- No explicit serialization needed for primitive/parcelable types
- Survives configuration changes and process kills

- Test: Simulate crash during recording (kill process), restart app, verify recovery dialog appears

**Suggestions:**
- Stateless; regenerated on next context analysis
- No recovery needed

**Favorites:**
- Persisted in Room; no recovery needed
- Always available across restarts

---
---

## 28. Development Guidelines

### 28.1 Code Style

**Kotlin:**
- ktlint (12.1.2) enforced via Spotless pre-commit
- 2-space indentation
- No wildcard imports
- Line length: 120 characters (or ktlint default)
- Naming: camelCase for variables/functions, PascalCase for classes/interfaces
- Apply Detekt rules for complexity, deprecation, naming

**Compose:**
- Function names: PascalCase (Composable convention)
- No more than 5 parameters per Composable (extract reusable components)
- Modifiers as last parameter
- Preview functions named `{ComposableName}Preview`
- State hoisting: ViewModel holds state, Compose collects

**Gradle:**
- Use `libs.versions.toml` for all versions
- No hardcoded strings or numbers in build scripts
- Feature modules have independent build.gradle.kts

### 28.2 Architecture Patterns

**Layer Separation:**
- UI layer: ViewModels, Composables (no business logic)
- Domain layer: Use cases, entities (no frameworks)
- Data layer: Repositories, DAOs (only Android/database APIs)

**Dependency Injection:**
- All services, repos, and DAOs injected via Hilt
- No Service Locator pattern
- No `new` keyword for service creation

**Testing:**
- Unit tests for business logic
- Integration tests for database/repo layer
- No testing of Compose layout (Google's responsibility)
- Mocks for external dependencies (ML Kit, network)

### 28.3 Naming Conventions

**Packages:**
```
com.soundsnap.app
├─ feature
│  ├─ recording
│  ├─ search
│  ├─ favorites
│  └─ settings
├─ domain
│  ├─ usecase
│  ├─ entity
│  ├─ model
│  └─ repository (interfaces)
├─ data
│  ├─ repository (impl)
│  ├─ datasource
│  ├─ local (Room)
│  ├─ ml (ML Kit)
│  └─ mapper
├─ core
│  ├─ ui
│  ├─ common
│  └─ network
└─ di (Hilt modules)
```

**Classes:**
- Use cases: `{Verb}{Entity}UseCase` (e.g., `StartRecordingUseCase`)
- Repositories: `{Entity}Repository` (e.g., `AudioRepository`)
- DAOs: `{Entity}Dao` (e.g., `AudioClipDao`)
- ViewModels: `{Screen}ViewModel` (e.g., `HomeScreenViewModel`)
- Composables: `{Feature}Screen`, `{Component}Card`, `{Feature}Dialog`
- Data classes: `{Entity}` (e.g., `AudioClip`, `RecordingSession`)

**Variables:**
- Flows: `{feature}Flow` (e.g., `suggestionsFlow`)
- StateFlow: `_{feature}` private, `.{feature}` public (e.g., `_uiState`, `.uiState`)
- Boolean: `is{Property}` or `has{Property}` (e.g., `isRecording`, `hasFavorited`)

### 28.4 Documentation

**KDoc for Public APIs:**

All public functions must include KDoc comments with the following structure:

| Section | Content | Example |
|---------|---------|---------|
| Summary | One-line description of function purpose | "Starts a recording session and begins capturing audio." |
| @param | Parameter name and description | "@param sessionId unique identifier for this session" |
| @return | Return type and description | "@return Flow<Result<Unit>> emitting success or error" |
| @throws | Exception types (if applicable) | "@throws IllegalStateException if microphone unavailable" |

**Function Signature Format:** `suspend fun {functionName}({params}): {ReturnType}`

**Example:** The `startRecording` function should be documented as a suspend function accepting a Long session ID and returning a Flow of Result containing Unit type (success/error emission).

**README Files:**
- Root: project overview, setup, build, test instructions
- Per module: module purpose, dependencies, exposed API
- Examples: common use cases and patterns

**Inline Comments:**
- Explain *why*, not *what* (code is self-documenting)
- Complex algorithms: explain approach
- Workarounds: link to GitHub issue or JIRA ticket

---
---

## 29. Proposed Additions

### Phase 2 (Weeks 9–12): Enhanced Suggestions & Search

- Manual search with advanced filters (category, duration, popularity, language)
- Session history with date range filtering
- Better NLP: entity recognition, multi-language context
- User rating feedback loop (improve suggestions over time)
- Suggestion themes / mood-based browsing
- Video clip support (meme templates, TikTok-style)
- Notifications: "New sounds added to library"
- Advanced analytics dashboard

### Phase 3 (Weeks 13–16): Social & Sharing

- Share favorite clips with friends (via link)
- Social leaderboard (most-popular clips)
- User profiles (favorites, stats)
- Comments/reactions on clips (if user accounts added)
- Trending sounds / seasonal playlists

### Phase 4 (Post-Launch): Monetization & Pro Features

- SoundSnap Pro: expanded library, cloud sync, custom uploads
- In-app purchases: clip bundles, seasonal packs
- Ads (optional, user-configurable)
- Spotify/Apple Music integration (licensed tracks)
- Cloud backup & sync across devices

### Technical Debt & Improvements

- SQLCipher encryption for Room database (P2)
- Custom ML model fine-tuning (offline)
- Vector database migration (if library >1,000 clips)
- Web dashboard for analytics
- Admin panel for library management
- Advanced feature flags & A/B testing
- Floating bubble overlay (experimental)

---
---

## 26. Privacy Policy & GDPR Compliance

<\!-- addressed: C-2-017 -->

### 26.1 Dutch Privacy Statement (AVG Compliant)

**Data Controller & Lawful Basis:**
- Controller: [SoundSnap Team / Company Name], [Address], [Email]
- Lawful basis (Article 6(1) GDPR/AVG):
  - (b) Service provision: processing necessary to provide core features (microphone, recording, suggestion matching)
  - (a) Explicit consent: opt-in checkbox in onboarding: "Ik ga akkoord met verwerking van transcripten door ML Kit en opslag van instellingen"

**Data Categories Processed:**
1. Microphone stream (temporary, not stored)
2. Transcript (on-device STT output, 90-day retention)
3. Session metadata (recording duration, suggestions shown, user ratings)
4. Settings (language, sensitivity level, volume)
5. Analytics events (aggregated, session-ID rotated weekly)

**Retention Periods:**
- Transcripts: 90 days from session end, then auto-deleted
- Session metadata: 1 year from session end, then archived
- Audit logs (consent, data subject requests): 3 years (legal requirement)
- Analytics: 90 days; deletions respect user preferences

**Data Subject Rights & Implementation (Articles 15–22 GDPR / AVG 3.2–3.7):**

| Right (Dutch) | Right (English) | Implementation | Timeline |
|---------------|-----------------|-----------------|----------|
| **Inzage** | Access | In-app: Settings → Privacy → "Request my data" → exports JSON (favorites, settings, session list) + email to controller with full subject data | 10 days + email fulfillment |
| **Rectificatie** | Correction | In-app: Settings → edit language/sensitivity; transcripts not user-editable (immutable) | Immediate for settings |
| **Verwijdering** | Deletion (Right to be Forgotten) | In-app: Settings → "Delete all data" → cascading deletion (transcripts, sessions, favorites, settings) with 30-day audit log retention | Immediate deletion, 30-day audit trail |
| **Dataportabiliteit** | Portability | In-app: Settings → "Export as JSON" → structured JSON (favorites, settings, metadata) exportable in standard format | Immediate export |
| **Bezwaar** | Objection (to processing) | In-app: Settings → Privacy → "Withdraw analytics consent" + email controller for objection documentation | Immediate (analytics), email processed within 10 days |

**Request Process:**
- Self-service (in-app): Settings → Privacy → respective action button
- Email: [contact@soundsnap.app] for formal GDPR requests (Article 12 response time: 30 days)
- No verification fees or excessive delays

### 26.2 Data Subject Rights SLA & Audit Trail
<\!-- addressed: C-4-001 -->

**Consent Audit Trail:**
- Every consent acceptance/withdrawal logged in local Room table: `ConsentAuditLog` with fields:
  - `timestamp` (ISO 8601)
  - `action` (e.g., "ANALYTICS_ENABLED", "DATA_DELETED")
  - `policy_version` (e.g., "v1.0", "v1.1")
  - User visible in: Settings → Privacy → "Consent History"

**Deletion Workflow:**
1. User taps "Delete all data"
2. Confirmation modal: "This will permanently delete all recordings, favorites, and settings. This cannot be undone."
3. On confirmation: soft-delete (mark records as deleted, retain 30 days in separate audit table)
4. Hard-delete (permanent) after 30 days or on app uninstall
5. Audit trail: timestamp, deletion scope logged in `DeletionAuditLog` table

**Data Subject Access Request (DSAR) Flow:**
- User requests via email or in-app → export generated (JSON + email)
- Includes: all transcripts, favorite clips, session history, analytics events, consent audit trail, device identifiers
- Format: structured JSON or CSV; user downloads from secure link (48-hour validity)

### 26.3 DPIA (Data Protection Impact Assessment)

**Trigger & Scope:**
- Microphone processing = high-risk activity (Article 35 GDPR/AVG)
- DPIA mandatory for MVP deployment
- Scope: microphone access, speech-to-text, transcript retention, analytics

**Risk & Mitigation Summary:**
| Risk | Mitigation |
|------|-----------|
| Unauthorized microphone access (malicious app) | Android permission system; user explicit grant |
| Transcript leakage to third parties | On-device STT; no transmission; 90-day auto-delete |
| Session tracking for behavior reconstruction | Session_id rotated weekly; analytics anonymized |
| Consent not properly documented | Audit trail in app; timestamp + policy version logged |

**DPIA Document Location:** `/docs/legal/dpia-2026.md` (completed pre-launch)

### 26.4 Sub-Processor DPA & SCCs (Standard Contractual Clauses)

**Sub-processors & Contracts:**

| Service | Role | Encryption | DPA/SCC Status |
|---------|------|-----------|-----------------|
| Google ML Kit | Speech recognition (on-device) | On-device, no transmission | Google SCC v4.0 signed |
| Firebase Crashlytics | Crash reporting | HTTPS + Google-managed encryption | Firebase DPA signed (via Google Cloud DPA) |
| Firebase Analytics | Aggregated event tracking | HTTPS + Google-managed encryption | Firebase DPA signed (anonymized data) |

**DPA Verification:**
- Signed agreements stored in `/docs/legal/dpas/`
- Renewal scheduled annually; alerts 60 days pre-expiration

**Data Processing Addendum (DPA) for Custom Backend (P2):**
- If P2 backend introduced, additional DPA required with EU data residency guarantee (Standard Contractual Clauses for Non-EEA transfers)

---


# Appendix A — Glossary

| Term | Definition |
|------|-----------|
| **Audio Clip** | A single sound file (music snippet, movie quote, sound effect, meme) stored in the library |
| **Context** | Analysis of user's speech: keywords, entities, sentiment, topics |
| **Embedding** | Mathematical vector representation of semantic meaning (used for similarity search) |
| **Favorite** | Audio clip bookmarked by user for quick access |
| **ML Kit** | Google's on-device machine learning framework (used for STT, vision, NLP) |
| **NLP** | Natural Language Processing; extracting meaning from text |
| **Recording Session** | A single time period when user is recording and receiving suggestions |
| **Suggestion** | An audio clip recommended to user based on conversation context |

---

# Appendix B — References

- [Google ML Kit Speech Recognition](https://developers.google.com/ml-kit/speech/speech-recognition)
- [Android Audio Recording APIs](https://developer.android.com/guide/topics/media/audio-capture)
- [Jetpack Compose Documentation](https://developer.android.com/develop/ui/compose)
- [Room Persistence Library](https://developer.android.com/training/data-storage/room)
- [Hilt Dependency Injection](https://developer.android.com/training/dependency-injection/hilt-android)
- [Material Design 3 for Android](https://m3.material.io/)
- [WCAG 2.2 Guidelines](https://www.w3.org/TR/WCAG22/)
- [AVG / Dutch GDPR Implementation](https://autoriteitpersoonsgegevens.nl/nl/over-privacy/wetten/avg)
- [Freesound API](https://freesound.org/docs/api/)
- [Android App Bundle Format](https://developer.android.com/guide/app-bundle)
- [Firebase Crashlytics](https://firebase.google.com/docs/crashlytics)
- [Google Play Data Safety](https://support.google.com/googleplay/android-developer/answer/10787469)
| **STT** | Speech-to-Text; converting audio to written words |
| **Tag** | Keyword label on audio clip (e.g., "funny", "sad", "airhorn") |
| **Transcript** | The words spoken by users, converted from audio by STT |
| **Embedding Vecto