# SOHAN BIGO LIVE OBSERVER

**SOHAN BIGO LIVE OBSERVER** একটি স্বাধীন নেটিভ Android অ্যাপ্লিকেশন (Kotlin + Jetpack Compose + Material 3), যা কোনো WebView র‍্যাপার বা অফিসিয়াল BIGO LIVE অ্যাপ ছাড়াই পাবলিক BIGO LIVE নিউমেরিক ID, Room ID এবং ইনভাইটেশন URL যাচাই ও রিড-অনলি অবজারভার মোডে দেখার জন্য তৈরি।

---

## প্রধান বৈশিষ্ট্যসমূহ

- **নেটিভ Android UI**: Kotlin, Jetpack Compose এবং Material 3 দিয়ে তৈরি Black + Royal Purple + Neon Violet গ্লাস-স্টাইল ডার্ক থিম।
- **রিয়েল BIGO ID সার্চ ইঞ্জিন (কোনো লিংক বক্স বা ডেমো চিপ নেই)**:
  - নিউমেরিক BIGO ID (যেমন: `1145460024`)
  - কাস্টম আলফানিউমেরিক ও ডটযুক্ত BIGO ID (যেমন: `khan.2......`, `Nirob.Prothik`)
  - নিউমেরিক Room ID (Room ID মোডে)
  - টাইপ করার সাথে সাথে নিজের সংরক্ষিত ইতিহাস ও প্রিয় তালিকা থেকে তাৎক্ষণিক সাজেশন।
  - কোনো ডেমো বা ভুয়া ডেটা নেই — প্রতিটি সার্চ সরাসরি `https://www.bigo.tv/<BIGO-ID>` যাচাই করে।
- **কঠোর রিড-অনলি অবজারভার মোড**:
  - কখনোই স্বয়ংক্রিয়ভাবে গেস্ট সিট রিকোয়েস্ট পাঠায় না।
  - মাইক্রোফোন ও ক্যামেরা পারমিশন নেয় না এবং ব্যবহার করে না।
  - কমেন্ট, গিফট বা রিঅ্যাকশন পাঠানোর কোনো বাটন নেই।
- **লোকাল স্টোরেজ (Room + DataStore)**:
  - সাম্প্রতিক অনুসন্ধান ইতিহাস (Recent Search History)
  - প্রিয় রুমসমূহ (Favourite Rooms)
  - ইতিহাস মুছে ফেলা ও সার্চ/ফিল্টার সুবিধা
  - বাংলা ও ইংরেজি ভাষার তাৎক্ষণিক পরিবর্তন (Instant BN / EN Toggle)
- **উপযোগী টুলস**:
  - BIGO ID কপি, ইনভাইটেশন লিংক শেয়ার, অনুমোদিত HTTPS লিংক ব্রাউজারে খোলা
  - রিয়েল-টাইম ইন্টারনেট সংযোগ স্ট্যাটাস (`Wi-Fi` / `মোবাইল ডেটা` / `অফলাইন`)
  - রিফ্রেশ, লোডিং ও এরর হ্যান্ডলিং।

---

## BIGO ইন্টিগ্রেশন ও স্বচ্ছতা নোট

এই অ্যাপ্লিকেশনটি কোনো **অননুমোদিত বা কাল্পনিক API endpoint** ব্যবহার করে না, কোনো অ্যাক্সেস কন্ট্রোল বাইপাস করে না এবং **কখনোই ভুয়া লাইভ ডেটা দেখায় না**।

**ওপেন-সোর্স যাচাই:** BIGO Open Platform-এর প্রকাশিত উদাহরণে OAuth access token ও BIGO-বরাদ্দ AppID লাগে—তাই সেটি লগইনবিহীন ব্যবহারের জন্য উপযুক্ত নয়। Streamlink-এর BIGO প্লাগইন অভ্যন্তরীণ ওয়েব-প্লেয়ার endpoint-এর ওপর নির্ভরশীল এবং ২০২৬ সালের নভেম্বরেও token failure রিপোর্ট হয়েছে। তাই এই অ্যাপ BIGO-এর নিজস্ব পাবলিক ওয়েব পেজ WebView-তে দেখায়; কোনো HLS URL scraping, private token বা anti-bot bypass করে না। বিস্তারিত: [Open-source integration review](docs/OPEN_SOURCE_BIGO_INTEGRATION_REVIEW.md).


| ফিচার | অবস্থা |
| --- | --- |
| ইনভাইট লিংক রিজলভ ও ID/URL শনাক্তকরণ | সক্রিয় (শুধুমাত্র অনুমোদিত HTTPS BIGO ডোমেইন) |
| পাবলিক Open Graph মেটাডেটা (`og:title`, `og:description`, `og:image`) | সক্রিয় (পাবলিক পেজ উপলব্ধ হলে) |
| পাবলিক লাইভ ভিডিও দেখা | ইন-অ্যাপ WebView-তে BIGO-এর অফিসিয়াল পাবলিক পেজ খোলা হয়; BIGO লগইন না চাইলে এবং WebView-তে প্লেব্যাক অনুমোদন করলে চলবে |
| লাইভ অডিও শোনা | BIGO-এর একই পাবলিক ওয়েব প্লেয়ার থেকে; আলাদা অডিও API নেই |
| রিয়েল-টাইম দর্শক সংখ্যা | পাবলিক Open Graph তথ্য থেকে পাওয়া যায় না; তাই দেখানো হয় না |
| পাবলিক লাইভ কমেন্টস | সমর্থিত নয়; অ্যাপটি read-only |
| লাইভ গেস্ট সিট তালিকা | সমর্থিত নয়; অ্যাপটি read-only |

---

## গোপনীয়তা ও ব্যবহৃত পারমিশন

- শুধুমাত্র **`INTERNET`** এবং **`ACCESS_NETWORK_STATE`** (সাধারণ নেটওয়ার্ক অ্যাক্সেস) ব্যবহার করা হয়।
- **Camera, Microphone, Contacts, SMS, Location বা Storage** কোনো পারমিশন চাওয়া হয় না।
- কোনো BIGO পাসওয়ার্ড বা লগইন তথ্য সংগ্রহ করা হয় না।
- সকল পছন্দ, ইতিহাস এবং প্রিয় তালিকা শুধুমাত্র ব্যবহারকারীর ফোনেই সংরক্ষিত থাকে।
- HTTPS-only (`usesCleartextTraffic="false"`) এবং কঠোর ডোমেইন allowlist (`slink.bigovideo.tv`, `bigo.tv`, `www.bigo.tv`, `m.bigo.tv`, `bigovideo.tv`)।

---

## প্রজেক্ট স্ট্রাকচার

- `app/src/main/java/com/example/MainActivity.kt` — নেভিগেশন ও Adaptive UI (`NavigationBar` / `NavigationRail`)
- `app/src/main/java/com/example/data/parser/BigoInputParser.kt` — ID / Room ID / Invite URL পার্সার ও HTTPS allowlist
- `app/src/main/java/com/example/data/network/BigoPublicResolver.kt` — OkHttp পাবলিক লিংক রিজলভার
- `app/src/main/java/com/example/data/network/OpenGraphParser.kt` — স্ট্যান্ডার্ড Open Graph মেটাডেটা পার্সার
- `app/src/main/java/com/example/data/network/NetworkMonitor.kt` — রিয়েল-টাইম ইন্টারনেট মনিটর
- `app/src/main/java/com/example/data/local/` — Room Database (`search_history`, `favorite_rooms`) ও DataStore Preferences
- `app/src/main/java/com/example/ui/i18n/AppStrings.kt` — বাংলা ও ইংরেজি স্ট্রিং সিস্টেম
- `app/src/main/java/com/example/ui/screens/` — Home, Observer, Library ও Settings স্ক্রিন
- `app/src/main/java/com/example/ui/components/GlassComponents.kt` — গ্লাসমর্ফিক UI কম্পোনেন্ট
- `app/src/main/java/com/example/ui/theme/` — Black + Royal Purple + Neon Violet থিম ও কাস্টম ফন্ট

---

## APK বিল্ড নির্দেশনা (Debug ও Release)

### ১. Debug APK তৈরি করুন
টার্মিনালে প্রজেক্টের রুট ফোল্ডারে নিচের কমান্ডটি চালান:

```bash
./gradlew :app:assembleDebug
```

Debug APK পাওয়া যাবে:
`app/build/outputs/apk/debug/app-debug.apk`

### ২. Release APK তৈরি করুন (Android Studio)
1. Android Studio-তে প্রজেক্টটি ওপেন করুন।
2. মেনু থেকে **Build → Generate Signed App Bundle / APK...** নির্বাচন করুন।
3. **APK** সিলেক্ট করে **Next** চাপুন।
4. আপনার Keystore ফাইল নির্বাচন করুন অথবা নতুন একটি Keystore তৈরি করুন (`keyAlias`, `storePassword`, `keyPassword`)।
5. **release** বিল্ড ভ্যারিয়েন্ট নির্বাচন করে **Create** বাটনে ক্লিক করুন।

অথবা কমান্ড লাইন থেকে (সঠিক signing environment variable সেট করে):

```bash
KEYSTORE_PATH=/path/to/your-release.jks \
STORE_PASSWORD=your_store_password \
KEY_PASSWORD=your_key_password \
./gradlew :app:assembleRelease
```

### ৩. ইউনিট টেস্ট চালান

```bash
./gradlew :app:testDebugUnitTest
```
