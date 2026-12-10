# কোড রিভিউ — Deen Islam (Android + Supabase + Web)

**তারিখ:** ২০২৬-১২-১০ · **ব্রাঞ্চ:** `arena/baa3f628-deen-islam` (base `0c79917`) · **স্কোপ:** পুরো রিপোজিটরি (android/, supabase/, scripts/, web/, .github/)

**পদ্ধতি:** স্ট্যাটিক কোড রিডিং + স্কিমা/ইমপোর্টার ক্রস-চেক + উৎস ডেটাসেট সরাসরি ক্লোন করে যাচাই (HadithBangla ৩৪,২২৯ রেকর্ড, quran-cloud-json ৬,২৩৬ আয়াত, hisnul_muslim ২৭৪ এন্ট্রি)। ডিভাইসে ইনস্টল/বিল্ড চালানো হয়নি — যেসব জায়গায় ডিভাইস টেস্ট দরকার, সেখানে আলাদা করে বলা হয়েছে।

---

## এক নজরে

| এলাকা | রেটিং | মন্তব্য |
|---|---|---|
| آرকিটেকচার ও কোড সংগঠন | ৬/১০ | পরিষ্কার, ছোট স্ক্রিন; কিন্তু ViewModel/Repository লেয়ার নেই |
| যেসব ফিচার দাবি করা হয়েছে বনাম বাস্তবায়ন | ৪/১০ | README/ল্যান্ডিং পেজে ৮টি ফিচার, অ্যাপে আংশিক ৬টি |
| ডেটা/কনটেন্ট নির্ভুলতা | ৬/১০ | আমদানি যাচাই ভালো, কিন্তু হাদিস নম্বরিং ও দোয়া-উৎসে সমস্যা |
| সিকিউরিটি/প্রাইভেসি | ৫/১০ | RLS ভালো; প্রাইভেসি পলিসি কোডের সাথে মেলে না |
| রিলিজ রেডিনেস (Play) | ৩/১০ | targetSdk 34, unsigned, debug APK রিলিজ, আইকন নেই |
| টেস্ট ও CI | ৫/১০ | CI কাজ করে, কিন্তু টেস্ট প্রায় কিছুই যাচাই করে না |

**সারসংক্ষেপ:** ফাউন্ডেশন ভালো — স্কিমা, RLS, ইমপোর্ট ভ্যালিডেশন, ডকুমেন্টেশনের সততা প্রশংসনীয়। তবে **অ্যাপটি এখনো "প্রোডাক্ট" নয়, "স্ক্যাফোল্ড + ডেটা"**। রিলিজের আগে নিচের P0 তালিকা শেষ করা বাধ্যতামূলক। বড় ঝুঁকি দুটি: (১) প্রাইভেসি পলিসি ও মার্কেটিং দাবি কোডের সাথে সাংঘর্ষিক, (২) হাদিস ব্রাউজিংয়ে নম্বরিং ও পেজিনেশনে নির্ভুলতার সমস্যা — ধর্মীয় কনটেন্টে এটি গুরুতর।

---

## 🔴 P0 — রিলিজের আগে অবশ্যই ঠিক করতে হবে

### ১. প্রাইভেসি পলিসি বাস্তবের সাথে সাংঘর্ষিক (আইনি/Play-Compliance ঝুঁকি)
`web/privacy.html` বলছে লোকেশন "শুধু ডিভাইসে, সার্ভারে পাঠানো হয় না"। কিন্তু `android/app/src/main/java/com/deenislam/app/data/PrayerTimesApi.kt:52-55` প্রতিবার নামাজের সময় আনতে `https://api.aladhan.com/v1/timings?latitude=…&longitude=…`-এ **lat/lng তৃতীয় পক্ষের সার্ভারে পাঠায়**।

- পলিসিতে তৃতীয় পক্ষ (Aladhan) ও কী ডেটা যায় তা স্পষ্ট লিখতে হবে, অথবা লোকেশন-ভিত্তিক হিসাব ডিভাইসে করতে হবে।
- পলিসিতে "বুকমার্ক ও প্রগ্রেস Supabase-এ সংরক্ষিত" লেখা আছে, কিন্তু অ্যাপে বুকমার্ক/সিঙ্ক কোডই নেই — ভবিষ্যতের ফিচারকে বর্তমান কালে লেখা যাবে না।

### ২. ল্যান্ডিং পেজ ও README যে ফিচার "বিক্রি" করছে, তা অ্যাপে নেই
`web/index.html:41-48` এবং `README.md`-এর ফিচার টেবিলে আছে: তাফসীর, কুরআন অডিও, পারা/পৃষ্ঠা অনুযায়ী পড়া, হিজরি ক্যালেন্ডার, নামাজের নোটিফিকেশন, বুকমার্ক/প্রগ্রেস সিঙ্ক।
কোডে এর কোনোটিই নেই — `grep`-এ `WorkManager`, `DataStore`, নোটিফিকেশন, ক্যালেন্ডার স্ক্রিন, bookmark কোড শূন্য (ডিপেন্ডেন্সি ডিক্লেয়ার করা আছে, ব্যবহার নেই)। এগুলো "শীঘ্রই আসছে" হিসেবে আলাদা করতে হবে; নাহলে Play রিভিউতে misleading-claim এবং ব্যবহারকারীর আস্থার ক্ষতি।

### ৩. `targetSdk = 34` — Play Store আপলোড প্রত্যাখ্যাত হবে
`android/app/build.gradle.kts:10,15`। ২০২৫ সালের পর নতুন অ্যাপ ও আপডেটে API 35+ বাধ্যতামূলক। `compileSdk/targetSdk = 35`, AGP ও Gradle আপগ্রেড (AGP 8.7+/Gradle 8.9+) এবং edge-to-edge আচরণ পুনরায় যাচাই করা লাগবে (`enableEdgeToEdge()` ইতিমধ্যে আছে, `statusBarColor` deprecated)।

### ৪. ট্যাগে প্রকাশিত APK আসলে **debug** বিল্ড
`.github/workflows/android.yml:51` শুধু `assembleDebug` চালায়, আর `Create Release (on tag)` ধাপে সেই debug APK-ই রিলিজে যায় — `debuggable=true`, minify নেই, কোনো signing config নেই (`build.gradle.kts`-এ `signingConfigs` অনুপস্থিত)।

- CI-তে `assembleRelease` + `testDebugUnitTest` চালান, keystore GitHub Secrets থেকে inject করুন, রিলিজে release APK/AAB দিন।
- `isMinifyEnabled = true` কখনো বিল্ডই হয়নি — R8-এ Supabase/Ktor/serialization ভাঙতে পারে; `proguard-rules.pro`-এ `-keep class com.deenislam.app.** { *; }` থাকায় shrinking কার্যত নিষ্ক্রিয়।

### ৫. হাদিস পেজিনেশন: টাই-অর্ডারিং → ডুপ্লিকেট/বাদ পড়া সারি, সম্ভাব্য crash
`HadithScreen.kt:83-87,167` `order("hadith_number")` + `range(offset…)` দিয়ে পেজ করে। কিন্তু:

- `scripts/import_content.py:205` ফ্র্যাকশনাল নম্বরকে (`402.2`) Floor করে `hadith_number = 402` করে; আর `003_hadith_source_keys.sql` পুরনো unique constraint ফেলে দেয়। ফলে **৫৫টি সংখ্যায় টাই** তৈরি হয় (বুখারী ২৫, তিরমিজী ২২, নাসাঈ ৬, ইবনে মাজাহ ২) — উৎস ডেটাসেট ক্লোন করে যাচাই করা।
- টাই থাকলে দুইটি আলাদা request-এ সারির ক্রম স্থিতিশীল নয় → কোনো সারি বাদ পড়তে পারে বা দুইবার আসতে পারে; দ্বিতীয়টি এলে `items(key = { it.id })` **ডুপ্লিকেট key** পেয়ে LazyColumn exception দিতে পারে।
- `pageOffset` ক্লিকেই বাড়ে (`:167`), লোড ব্যর্থ হলেও — রিট্রাই করলে এক পেজ স্কিপ হয়।

**ফিক্স:** নির্দিষ্ট ক্রম (`hadith_number` → `source_number` → `id`) এবং offset না বাড়িয়ে সফল লোডের পর বাড়ানো; আদর্শভাবে keyset pagination (`gt` ফিল্টার)।

### ৬. সহীহ মুসলিমে ভুল হাদিস নম্বর দেখানো হচ্ছে
ইমপোর্টার `sequence_number`-কে `hadith_number`/`source_number` হিসেবে রাখে (`import_content.py:195-206`)। সহীহ মুসলিমে `sequence_number` একটি গ্লোবাল সিরিয়াল (৯৩, ৯৪, ৯৫…) যেখানে আসল নম্বর `hadith_number = 8`, `book_hadith_number = 1,2,3`। যাচাই: Muslim-এর ৭,৩৯৬ রেকর্ডের **৭,২১২টিতেই** `sequence_number ≠ hadith_number`।

ফলে অ্যাপে "হাদিস নং ৯৩" দেখায়, যেখানে বই/লেকচারে ব্যবহারকারী "মুসলিম ৮" খুঁজবে। ধর্মীয় রেফারেন্স ভুল দেখানো গুরুতর — ইমপোর্টে canonical নম্বর রাখুন এবং UI-তে "মুসলিম ৮ (ক্র. ৯৩)" ধাঁচে দেখান।

### ৭. দুটি আলাদা দোয়া-ডেটাসেট, ডকুমেন্টেশনে শুধু একটি
- অ্যাপ যা দেখায়: বান্ডল করা `android/app/src/main/assets/duas_bn.json` — **৪২১ এন্ট্রি, ১৬ ক্যাটাগরি**, উৎস `riadmonir/dua-api` (`scripts/build_dua_asset.py`)।
- Supabase-এ: **২৭৪ এন্ট্রি**, উৎস `Ikhan/hisnul_muslim` — অ্যাপ এটি পড়েই না (ডেড ডেটা)।
- `docs/CONTENT_SOURCES.md`-এ শুধু Hisnul Muslim উল্লেখ আছে; APK-তে যে ৪২১-এন্ট্রির ডেটাসেট রেডিস্ট্রিবিউট হচ্ছে তার উৎস/লাইসেন্স/অ্যাট্রিবিউশন সেখানে নেই (শুধু `ANDROID_PRODUCT_PLAN.md`-এ আছে)। পাবলিক ডিস্ট্রিবিউশনে এটি লাইসেন্স ঝুঁকি — এবং স্ক্রিনে লেখা "DeenOne Dua API dataset" (`DuasScreen.kt:128`) ডকের সাথে মেলে না।
- সিদ্ধান্ত নিন: একটাই সোর্স অব ট্রুথ। বান্ডল রাখলে CONTENT_SOURCES + privacy/credits-এ পূর্ণ উৎস, লাইসেন্স, পিনড কমিট লিখুন।

### ৮. কিবলা স্ক্রিন কার্যত অসম্পূর্ণ (README দাবির বিপরীতে)
`QiblaScreen.kt:48` — কিবলার কোণ **হার্ডকোডেড চট্টগ্রাম** (`qiblaAngle(22.3569, 91.7832)`), ডিভাইসের আসল লোকেশন থেকে নয়। `heading` পড়া হয় কিন্তু **কোনো তীর/কম্পাস আঁকা হয় না**; `:76`-এ লেখা "সবুজ তীরটি কাবার দিকে ঘুরিয়ে দিন" — অথচ UI-তে তীরই নেই। সেন্সর না থাকলে/ক্যালিব্রেশন দরকার হলে কোনো বার্তা নেই।

প্রয়োজন: লোকেশন (অথবা ম্যানুয়াল শহর) → `qibla`; `relative = (qibla - heading + 360) % 360` দিয়ে তীর ঘোরানো; `TYPE_ROTATION_VECTOR == null` হলে "ডিভাইসে কম্পাস নেই" দেখানো; `event.values.size >= 4` গার্ড; অ্যাকুরেসি কম হলে ক্যালিব্রেশন টিপ।

### ৯. নামাজের সময়: হানাফি আসর নেই, হিজরি পদ্ধতি অনির্দিষ্ট, GPS-এর পরও লেবেল ভুল
- `PrayerTimesApi.kt:52` শুধু `method=1` (করাচি) পাঠায়; `school` প্যারামিটার নেই → ডিফল্ট শাফেঈ হিসাবে **আসরের সময় হানাফিদের জন্য প্রায় ১ ঘণ্টা আগে** দেখাবে। বাংলাদেশের সংখ্যাগরিষ্ঠ ব্যবহারকারীর জন্য `school=1` ডিফল্ট করা উচিত (সেটিংসে বদলানোর সুযোগসহ)।
- `date` ও `timezonestring` পাঠানো হয় না; রেসপন্সের টাইমজোন কোথায় দেখানো হচ্ছে তা নির্দিষ্ট নয়, এবং Aladhan কিছু ক্ষেত্রে সময়ের সাথে `(+06)` টাইমজোন সাফিক্স দেয় — কোডে তা স্ট্রিপ/ফরম্যাট করা হয় না (`PrayerTimesScreen.kt:78-81` কাঁচা স্ট্রিং প্রিন্ট করে)।
- হিজরি তারিখ দেখানো হয় `month.en` দিয়ে (ইংরেজি মাসের নাম, `:59`) এবং **কোন গণনা-পদ্ধতি** তা লেখা নেই — চাঁদ দেখার সাথে ১-২ দিন পার্থক্য হতে পারে; ধর্মীয় অ্যাপে পদ্ধতি উল্লেখ করা দরকার।
- `:74`-এ লেবেল সবসময় "চট্টগ্রাম, বাংলাদেশ (ডিফল্ট)" — GPS দিয়ে লোকেশন নিলেও লেখা বদলায় না; আর রিভার্স-জিওকোডিংও নেই।
- `LaunchedEffect(Unit)`-এ (`:66`) স্ক্রিন খোলার সাথে সাথে পারমিশন চায়, ব্যাখ্যা ছাড়া; শুধু `FINE` চায় (coarse-ও গ্রহণযোগ্য); `lastLocation` null হলে নীরবে চট্টগ্রামে থেকে যায়।

---

## 🟠 P1 — গুরুত্বপূর্ণ, কিন্তু ব্লকার নয়

1. **কনফিগারেশন বদল/নেভিগেশনে সব state হারায়।** সব স্ক্রিনে `remember`, কোথাও `rememberSaveable`/ViewModel নেই (`TasbihScreen.kt:31-33`, `QuranScreen.kt:50-54`, `HadithScreen.kt:57-63`)। স্ক্রিন ঘোরালেই তাসবিহ কাউন্ট, পড়ার সূরা/পাতা, সার্চ — সব শূন্য। কাউন্টার অ্যাপে এটি মৌলিক ত্রুটি।
2. **বটম নেভিগেশনে ব্যাকস্ট্যাক জমে।** `DeenIslamNavHost.kt:61` `navigate(route)` — `launchSingleTop`/`popUpTo(startDestination){saveState=true}` নেই; "হোম" বারবার চাপলে স্ট্যাক বাড়ে, ব্যাক চাপলে অদ্ভুতভাবে ঘোরে।
3. **অনুবাদ "flagged" রেকর্ড চিহ্নিত নয়।** উৎস ডেটাসেটেই `translation_check: "flagged"` আছে ৩৩২টি রেকর্ডে (বুখারী ৯৯, নাসাঈ ৮৯, মুসলিম ৫৮, আবু দাউদ ৪০, তিরমিজী ২৬, ইবনে মাজাহ ২০); ইমপোর্টার এই ফিল্ডটাই নেয় না। ধর্মীয় টেক্সটে "যাচাই প্রয়োজন" ব্যাজ দেখানো উচিত।
4. **গ্রেডের ভাষা মিশ্রিত।** `import_content.py:200-202`: `grades` থাকলে ইংরেজি গ্রেডার-লিস্ট দিয়ে `authenticity_bn` (বাংলা) ওভাররাইট হয় → বুখারী/মুসলিমে "মান: সহিহ", কিন্তু আবু দাউদ/তিরমিজী/নাসাঈ/ইবনে মাজাহে "মান: Al-Albani: Sahih" ইত্যাদি। বাংলা UI-তে ইংরেজি গ্রেড; `authenticity_bn` সব রেকর্ডেই আছে।
5. **JSON `null` → non-null ডিক্লেয়ারেশন = ক্র্যাশ ঝুঁকি।** `Json { ignoreUnknownKeys; isLenient }`-এ `coerceInputValues` নেই (`SupabaseClient.kt:29`), অথচ `Ayah.bangla_translation`/`english_translation` ও `Hadith.*` মডেলে non-null, DB-তে nullable। এখন ইমপোর্টার `""` লেখে বলে চলে; তবে একটি null সারি পুরো সূরার লোড/ডিকোড ব্যর্থ করবে। `coerceInputValues = true` বা nullable ফিল্ড।
6. **CI-তে আনপিনড উৎস ক্লোন (supply-chain)।** `import-content.yml:47-49` তিনটি রেপো `--depth 1` (HEAD) ক্লোন করে; `build_dua_asset.py` পিনড কমিট ব্যবহার করে — অসঙ্গতি। ইতিমধ্যে যাচাই করা ব্যাচ-এর সাথে ভবিষ্যতের ক্লোন নাও মিলতে পারে (কাউন্ট-অ্যাসার্ট ধরা দেবে, কনটেন্ট বদল নয়)। কমিট SHA পিন করুন।
7. **RLS/স্কিমা ছোট ফাঁক।** `001_init.sql`: `announcements` পলিসি `USING (true)` → নিষ্ক্রিয় ঘোষণাও পাবলিক (`is_active` ফিল্টার দরকার)। `bookmarks`/`user_progress` FK `profiles`-এ, কিন্তু সাইন-আপে `profiles` রো তৈরির ট্রিগার নেই → ভবিষ্যতের auth-এ ইনসার্ট ব্যর্থ হবে। `updated_at` স্বয়ংক্রিয় আপডেট হয় না। `bookmarks.user_id`, `tasbih_sessions.user_id`-এ ইনডেক্স নেই।
8. **`seed.sql` + মাইগ্রেশন = লাইভ DB নয়।** লাইভে ৪টি স্যাম্পল দোয়া হাতে মুছে ফেলা হয়েছে (`PHASE2_STATUS.md`), কিন্তু মাইগ্রেশনে সেই DELETE নেই — নতুন পরিবেশ বুটস্ট্র্যাপ করলে ৪টি ভুয়া দোয়া ফিরে আসবে। `001`-এ `CREATE POLICY` (IF NOT EXISTS ছাড়া) থাকায় পুনরায় চালানো যায় না, অথচ টেবিলগুলো `IF NOT EXISTS` — অর্ধেক idempotent।
9. **নেটওয়ার্ক রোবাস্টনেস।** `PrayerTimesApi`-এ timeout/retry নেই, `HttpClient` কখনো close হয় না, `Response.code` যাচাই হয় না (`code != 200` হলে খালি স্ক্রিন, কোনো এরর মেসেজ নয়), অফলাইন ক্যাশ নেই — অথচ ল্যান্ডিং পেজে "অফলাইন রিডিং" লেখা।
10. **অব্যবহৃত জিনিস।** Manifest-এ `POST_NOTIFICATIONS`, `VIBRATE` (ব্যবহার নেই → Play রিভিউ প্রশ্ন তুলবে); ডিপেন্ডেন্সিতে `work-runtime-ktx`, `datastore-preferences`, `realtime-kt`, `ktor-client-android` + `ktor-client-okhttp` (দ্বৈত engine), `composeOptions.kotlinCompilerExtensionVersion` (Kotlin 2.0 compose plugin-এ অপ্রয়োজনীয়); `scripts/import_content.py:80`-এর `api()` ফাংশন কোথাও কল হয় না।
11. **`./gradlew` নেই, কিন্তু README বলছে `./gradlew assembleDebug`।** `android/README.md` এই সীমাবদ্ধতা স্বীকার করে, মূল README করে না। wrapper কমিট করলে লোকাল বিল্ড + CI একই Gradle সংস্করণে চলবে।
12. **`versionCode = 1` হার্ডকোড, `SettingsScreen.kt:24`-এ "v1.0.0" হার্ডকোড** (`BuildConfig.VERSION_NAME` ব্যবহার করুন); ট্যাগ-ভিত্তিক রিলিজে versionCode না বাড়ালে Play আপডেট নেবে না।

---

## 🟡 P2 — পলিশ

- **অ্যাপ আইকন/splash নেই** — `AndroidManifest.xml`-এ `android:icon` নেই, `res/`-এ `mipmap/` বা `drawable/` নেই। ডিফল্ট আইকন দেখাবে।
- **ডার্ক থিম অপ্রাপ্য** — `DeenIslamTheme(darkTheme = false)` ডিফল্ট (`Theme.kt:32`), কেউ true দেয় না, সিস্টেম সেটিংও পড়া হয় না। `Theme.DeenIslam`-ও `Light` parent, `statusBarColor` deprecated।
- **টাইপোগ্রাফি/RTL** — কুরআন/দোয়ার আরবিতে `textAlign = End` ছাড়া RTL `TextDirection` সেট নেই, নিজস্ব আরবি ফন্ট (Amiri/Scheherazade) নেই; বড় আয়াতে line-height কম।
- **সংখ্যা/মাসের নাম** — UI-তে বাংলা সংখ্যা, কিন্তু জেনারেট করা `title_bn` ("দোয়া 139") ও হিজরি মাস ইংরেজিতে; অসামঞ্জস্য।
- **অ্যাক্সেসিবিলিটি** — ইমোজিকে আইকন হিসেবে ব্যবহার (`contentDescription` নেই), কার্ডে `clickable`-এ role নেই, তাসবিহ কাউন্টের সেমান্টিকস নেই; ফন্ট স্কেলিং বড় করলে লেআউট যাচাই হয়নি।
- **লোকালাইজেশন** — সব বাংলা স্ট্রিং Kotlin-এ হার্ডকোড; `strings.xml`-এ শুধু `app_name`। ভবিষ্যতে ইংরেজি/অন্যান্য ভাষার জন্য `values-en/` অসম্ভব।
- **টেস্ট** — মাত্র দুটি টেস্ট, দুটোই serialization round-trip; `qiblaAngle()` (pure function, `QiblaScreen.kt:34`) বা টাইমিং/JSON পার্সিংয়ের একটিও টেস্ট নেই। `api()`-নির্ভর সোর্স যাচাই Python-এ, কিন্তু Python-এর কোনো ইউনিট টেস্ট নেই (CI শুধু অ্যাসেট ভ্যালিডেটর চালায়)।
- **স্ক্রিন টেক্সট** — `DuasScreen.kt:118` "কিছুতে বাংলা অর্থ/উচ্চারণ নেই" — আসলে ৪০৩/৪২১-এ বাংলা অর্থ আছে; বার্তাটি বিভ্রান্তিকর।
- **হোম গ্রিড** — `HomeScreen.kt:46` গ্রিড `weight` ছাড়া Column-এ; ছোট স্ক্রিনে হেডার + গ্রিড উচ্চতা নিয়ে টানাপোড়েন হতে পারে।
- **`PrayerTimesApi` অনুসন্ধান/শহর** — `timingsByCity` বা রিভার্স জিওকোডিং ব্যবহার করলে "চট্টগ্রাম" হার্ডকোড বাদ দেওয়া যায়।
- **`.env.example`** কোনো কোড/বিল্ডে ব্যবহৃত হয় না (Android-এ BuildConfig) — হয় ডকুমেন্ট করুন, নয় বাদ দিন।
- **Action পিনিং** — ওয়ার্কফ্লোতে `actions/*@v4` ট্যাগ-ভিত্তিক; SHA পিন করলে supply-chain ঝুঁকি কমে।

---

## ✅ ভালো দিকগুলো (এগুলো ধরে রাখুন)

1. **RLS সব টেবিলে সক্রিয়**, কনটেন্টে public read, ইউজার-টেবিলে `auth.uid() = user_id`; অ্যাপে শুধু anon key, `service_role` শুধু CI secret — সঠিক নকশা (`docs/ARCHITECTURE.md`-এ স্পষ্ট)।
2. **ইমপোর্টার প্রতিরক্ষামূলক** — dry-run, কাউন্ট অ্যাসার্ট (১১৪/৬,২৩৬/৩৪,২২৯/২৭৪), ব্যাচ upsert, `Prefer: resolution=merge-duplicates`, stable `source_id` — প্রশংসনীয়।
3. **মাইগ্রেশন ০০২–০০৬ ছোট, উদ্দেশ্যপূর্ণ, idempotent** (যেমন ফ্র্যাকশনাল হাদিস নম্বরের সমস্যা ধরা ও সমাধান)।
4. **দোয়া অ্যাসেট পিনড কমিট থেকে জেনারেট + ভ্যালিডেটর** (`build_dua_asset.py`, `validate_dua_asset.py`) — রিপ্রোডিউসিবল, ইংরেজি ফিল্ড লিক ঠেকানো।
5. **সততার সাথে সীমাবদ্ধতা লেখা** — `CONTENT_SOURCES.md`, `PHASE2_STATUS.md`-এ ফাঁকা ট্রান্সলেশন, লাইসেন্স অনিশ্চয়তা, ৩০টি ব্যাখ্যামূলক নোট — এই ধরনের স্বচ্ছতা বিরল ও মূল্যবান।
6. **টাইপ-সেফ Navigation Compose রুট**, `Null`-সহনশীল `Dua` মডেল, ত্রুটি-বার্তা বাংলায়, রিট্রাই বাটন — UX ভিত্তি ভালো।
7. **CI-তে বিল্ড-লগ ফিল্টারিং (`::error` annotation)** — ডিবাগিংয়ের চমৎকার কৌশল।

---

## প্রস্তাবিত ফিক্স (কোড-স্কেচ)

### ১) হাদিস পেজিনেশন স্থিতিশীল করা
```kotlin
// HadithScreen.kt
val page = SupabaseClient.client.from("hadiths").select {
    filter { eq("book_id", book.id) }
    order("hadith_number", Order.ASCENDING)
    order("source_number", Order.ASCENDING) // ফ্র্যাকশনাল টাই ভাঙে
    order("id", Order.ASCENDING)            // শেষ টাই-ব্রেকার
    range(pageOffset..(pageOffset + PAGE_SIZE - 1))
}.decodeList<Hadith>()

// ক্লিক হ্যান্ডলারে offset আগে না বাড়িয়ে সফল লোডের পর বাড়ান:
hasMore = page.size == PAGE_SIZE.toInt()
if (pageOffset == 0L) hadiths = page
else hadiths = (hadiths + page).distinctBy { it.id }
```

### ২) সহীহ মুসলিমের আসল নম্বর সংরক্ষণ
`import_content.py`-এ দুটি আলাদা ফিল্ড রাখুন: `sequence_number` (গ্লোবাল ক্রম) এবং `source_number = rec["hadith_number"]` (+ `book_hadith_number`)। UI-তে:
```
"হাদিস ${hadith.source_number ?: hadith.hadith_number}"
```
islamic-reference সংখ্যা ব্যবহারকারীর প্রত্যাশার সাথে মিলবে।

### ৩) state টিকিয়ে রাখা
```kotlin
var count by rememberSaveable { mutableIntStateOf(0) }   // ঘোরালেও থাকবে
var total by rememberSaveable { mutableIntStateOf(0) }
// দীর্ঘমেয়াদে: ViewModel + SavedStateHandle, ডেটা লেয়ার Repository-তে
```

### ৪) কিবলার তীর
```kotlin
val relative = ((qibla - heading) + 360) % 360
Icon(Icons.Filled.Navigation, contentDescription = "কিবলা",
     modifier = Modifier.size(160.dp).rotate(relative.toFloat()),
     tint = MaterialTheme.colorScheme.primary)
if (rotationSensor == null) Text("এই ডিভাইসে কম্পাস সেন্সর পাওয়া যায়নি")
```

### ৫) নামাজের সময়
```kotlin
suspend fun getTimes(lat: Double, lng: Double, method: Int = 1, school: Int = 1) =
    client.get("https://api.aladhan.com/v1/timings") {
        parameter("latitude", lat); parameter("longitude", lng)
        parameter("method", method); parameter("school", school)
        parameter("date", LocalDate.now().toString())
    }.body<Response>()
// রেসপন্সে timezone + hijri.method দেখান; UI-তে "হানাফি (school=1)" লেবেল দিন
```

### ৬) গ্রেড বাংলায়
```python
grade = " · ".join(f"{g['grade']}" for g in grades if g.get("grade")) \
        if grades else (rec.get("authenticity_bn") or rec.get("authenticity") or "")
# পাশে বাংলা authenticity_bn সবসময় রাখুন
```

### ৭) পলিসি/মার্কেটিং সংশোধন
- `privacy.html`: "লোকেশন শুধু ডিভাইসে" → "নামাজের সময় গণনার জন্য lat/lng Aladhan API-তে পাঠানো হয়; অ্যাকাউন্ট ছাড়া কোনো ব্যক্তিগত ডেটা সংরক্ষণ করা হয় না।" বুকমার্ক/সিঙ্ক বাক্য সরান যতক্ষণ ফিচার না আসে।
- `index.html`/`README`: অপ্রস্তুত ফিচারগুলো "শীঘ্রই" সেকশনে সরান।

---

## রিলিজ চেকলিস্ট (প্রস্তাবিত ক্রম)

| ধাপ | কাজ | কেন |
|---|---|---|
| ১ | privacy policy + landing/README দাবি সংশোধন | আইনি ঝুঁকি সবচেয়ে বড় |
| ২ | targetSdk 35, AGP/Gradle আপগ্রেড, signing + `assembleRelease` CI | Play-এ আপলোডই সম্ভব হবে না নাহলে |
| ৩ | হাদিস অর্ডারিং/পেজিনেশন + মুসলিম নম্বরিং + গ্রেড ভাষা | কনটেন্ট নির্ভুলতা |
| ৪ | কিবলা (তীর + লাইভ লোকেশন) ও নামাজ (school/টাইমজোন/লেবেল) | README-র মূল প্রতিশ্রুতি |
| ৫ | rememberSaveable/ViewModel, nav backstack | মৌলিক UX |
| ৬ | আইকন, ডার্ক মোড, স্ট্রিং রিসোর্স, unused permission/dep বাদ | Play রেডিনেস |
| ৭ | qiblaAngle/পার্সিং/ইমপোর্টার টেস্ট, উৎস ক্লোন SHA পিন | ভবিষ্যতের রিগ্রেশন ঠেকাতে |

> এই রিভিউ কোনো কোড পরিবর্তন করেনি — শুধু বিশ্লেষণ। চাইলে P0 তালিকার প্রথম ৩–৪টি আমি এখনই প্যাচ করে দিতে পারি।

---

## ফিক্স স্ট্যাটাস — ২০২৬-১২-১০

### ✅ এই পাসে যা ঠিক করা হয়েছে (ব্রাঞ্চ `arena/baa3f628-deen-islam`)

| # | সমস্যা | করা কাজ |
|---|---|---|
| ১ | প্রাইভেসি পলিসি ভুল | `web/privacy.html` নতুন করে লেখা: লোকেশন → Aladhan API-তে যায়, অ্যাকাউন্ট নেই, কী সংরক্ষণ হয় না — সব স্পষ্ট; তৃতীয়-পক্ষের টেবিল যোগ |
| ২ | মার্কেটিং/README অতিরঞ্জিত | `web/index.html` + `README.md`: "এখন যা আছে" ও "শীঘ্রই আসছে" আলাদা; প্রতিটি ফিচারের বাস্তব অবস্থা ✅/🚧; সীমাবদ্ধতার সৎ তালিকা |
| ৩ | `targetSdk 34` | `compileSdk`/`targetSdk = 35`, AGP `8.7.3`, CI-এ Gradle `8.9` + SDK platform 35 |
| ৪ | রিলিজে debug APK | `signingConfigs` + `keystore.properties` সাপোর্ট, CI-তে keystore ডিকোড, `assembleRelease` বিল্ড ও signed APK আপলোড/রিলিজ (সিক্রেট না থাকলে স্পষ্ট fallback) |
| ৫ | হাদিস পেজিনেশন | নির্দিষ্ট অর্ডার (`hadith_number` → `source_number` → `id`), ব্যর্থ লোডে পেজ স্কিপ হবে না (retry টোকেন), `distinctBy(id)`, migration 007-এ composite index |
| ৬ | ভুল হাদিস নম্বর (মুসলিম) | `canonical_number` কলাম (৭), ইমপোর্টার এখন printed নম্বর রাখে, অ্যাপ সেটাই দেখায় + `displayNumber()` টেস্ট |
| ৭ | বান্ডল করা দোয়া-ডেটাসেট অপ্রলিখিত | `docs/CONTENT_SOURCES.md`-এ পূর্ণ উৎস, পিনড কমিট, MIT উল্লেখ, কভারেজ সংখ্যা |
| ৮ | `versionCode`/ভার্সন হার্ডকোড | `DEEN_VERSION_CODE`/`DEEN_VERSION_NAME` env, সেটিংস স্ক্রিনে `BuildConfig.VERSION_NAME` |
| ৯ | R8 নিয়ম অসম্পূর্ণ | `proguard-rules.pro`-এ serialization/Supabase/Ktor keep ও `-dontwarn` নিয়ম |
| ১০ | অব্যবহৃত sensitive permission | Manifest থেকে `POST_NOTIFICATIONS` ও `VIBRATE` সরানো (প্রাইভেসি পলিসির সাথে সামঞ্জস্যপূর্ণ) |

### ⏳ এখনো বাকি (অগ্রাধিকার ক্রমে)

1. **🆕 নতুন, তাৎক্ষণিক:** Supabase প্রোজেক্ট `eprpctflkquwapchlsnr` এই মুহূর্তে **INACTIVE/paused** — অ্যাপের কুরআন ও হাদিস স্ক্রিন এখন ফাঁকা দেখাবে। ড্যাশবোর্ড থেকে Restore করতে হবে।
2. মাইগ্রেশন 007 প্রয়োগ + `import-content.yml` (`only: hadith`) চালিয়ে `canonical_number` ব্যাকফিল — নাহলে মুসলিমের নম্বর পুরোনোই থাকবে।
3. কিবলা (লোকেশন + ঘূর্ণায়মান তীর + সেন্সর-অনুপস্থিতি বার্তা) ও নামাজ (হানাফি `school=1`, টাইমজোন, শহরের লেবেল) — P0 বাকি দুটি।
4. `rememberSaveable`/ViewModel, nav backstack, dark mode, অ্যাপ আইকন, অপ্রয়োজনীয় পারমিশন/ডিপেন্ডেন্সি।
5. R8-সহ release APK ডিভাইসে স্মোক-টেস্ট; `gradle wrapper` কমিট; CI-তে উৎস রেপো SHA পিন।
