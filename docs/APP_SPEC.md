# SlabGauge (`slab-gauge`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #44 of 150 (Wave 2 · Position #14/30)
- **Package ID:** `com.northfield.slabgauge`
- **Google Play Title (`<= 30` chars):** `SlabGauge: Card Centering Lab`
- **Cluster & Pillar:** `B2` — Collector, Vintage, Numismatic, Horology & Thrift Appraisal Studios (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **97/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `slab-gauge-ogjkw`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `slab-gauge`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#slab-gauge`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Sub-pixel card centering & grading ROI lab.
- **Competitor Gap Verified:** TCG and sports-card collectors report that CollX and generic scanners botch parallels/variants, push aggressive monthly subscriptions, and fail to give reliable pre-submission PSA 10 (55/45 or 60/40) / BGS / CGC border-centering measurements offline.
- **Primary ASO Keyword:** `card centering calculator`
- **Secondary ASO Keywords:** `psa centering grader`, `tcg card grader`, `sports card binder`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **4-Axis Laser Centering Canvas & Submission Ledger**
- **Design Archetype:** Swiss Utility
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F8FAFC` · Dark Surface: `#0E1117`
  - Primary Accent: `#2563EB` · Secondary Accent: `#E11D48`
- **Typography Pairing:** Space Grotesk + JetBrains Mono (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** 4-Axis Laser Alignment Canvas with draggable independent inner/outer border guides, live Left:Right / Top:Bottom percentage badge, and sub-pixel nudge D-pad
- **Native Android Superpower:** Jetpack Glance "Submission Queue & Binder Summary" Widget plus Share-Sheet image intake
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
On-device perspective-corrected 4-axis border-centering caliper (Left/Right & Top/Bottom pixel ratio down to 0.1% precision) mapped deterministically against PSA, BGS, CGC, and SGC centering tolerances plus 4-corner & surface defect deduction rubric and grading-ROI breakeven calculator.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- Unlimited offline 4-axis border-centering ratio caliper with PSA/BGS/CGC/SGC tolerance badges
- Perspective tilt-correction grid and 4-corner macro zoom inspector using CameraX or Photo Picker
- Grading ROI breakeven calculator (raw cost + grading fee + shipping vs target slab value)
- Local Binder Ledger with CSV export and zero ads or scan-count limits

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`slabgauge_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`slabgauge_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`slabgauge_pro_lifetime`): `$49.99`
- **Pro Features:**
- Gemini 2.5 Flash card set/parallel disambiguator and corner/surface defect pre-screen
- Multi-device Cloud Firestore binder & submission-batch sync via Google Sign-In
- PSA/BGS/CGC-ready PDF pre-submission manifest with centering overlays and declared-value totals
- Multi-binder grading ROI analytics and historical submission hit-rate tracker
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash parallel/edition disambiguator & corner-whitening macro triage: identifies exact card set, parallel foil variation, and flags edge silvering/print lines before you spend $20-$75 on slab fees.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`binders`, `card_entries`, `grading_submissions`, `roi_logs`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `e2e-feature-qa`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-border-centering-ratio-calibration.yaml`
- `.maestro/02-grading-roi-and-binder-save.yaml`
- `.maestro/03-pro-ai-parallel-id-and-submission-pdf.yaml`
