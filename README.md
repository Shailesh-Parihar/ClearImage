# DupeCleaner 🧹

**A smart Android app to find and remove duplicate images from your gallery.**

## Features
- 🔍 Scans entire gallery for duplicates using MD5 hash + perceptual hash
- 📁 Moves duplicates to `Pictures/DupeCleaner/Duplicates` folder (safe!)
- ✅ Select All / individual selection per group
- 🗑️ Delete or Move selected duplicates
- 📊 Dashboard with storage wasted stats
- 🌙 Dark mode support
- 🎨 Beautiful Material Design 3 UI

---

## 📱 How to Build the APK (No PC needed!)

### Step 1: Create a GitHub Account
Go to [github.com](https://github.com) and sign up for free.

### Step 2: Create a New Repository
1. Tap the **+** icon → **New repository**
2. Name it: `DupeCleaner`
3. Set to **Public**
4. Tap **Create repository**

### Step 3: Upload the Project Files
#### Option A: Using GitHub Mobile App (Easiest)
1. Install **GitHub** app from Play Store
2. Log in to your account
3. Open your `DupeCleaner` repository
4. Upload all files maintaining the folder structure below

#### Option B: Using GitHub Web on Phone
1. Open your repo on browser
2. Tap **Add file** → **Upload files**
3. Upload files one by one per folder

### Step 4: The APK Builds Automatically! 🎉
- Once files are uploaded, GitHub automatically starts building
- Go to your repo → **Actions** tab
- Wait ~5-10 minutes for the build to complete
- Click on the completed run → **Artifacts** → Download **DupeCleaner-debug-APK**

### Step 5: Install on Your Phone
1. Download the `.zip` from GitHub → extract the `.apk` file
2. On your phone: **Settings → Security → Unknown Sources → Enable**
3. Tap the `.apk` file → **Install**
4. Open **DupeCleaner** and enjoy! 🎉

---

## 📁 Project Structure
```
DupeCleaner/
├── .github/
│   └── workflows/
│       └── build.yml          ← GitHub Actions auto-build
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/dupecleaner/
│       │   ├── DupeCleanerApp.kt
│       │   ├── MainActivity.kt
│       │   ├── data/
│       │   ├── domain/
│       │   ├── presentation/
│       │   └── util/
│       └── res/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── gradlew
```

---

## ⚙️ Technical Details
- **Language**: Kotlin
- **UI**: Jetpack Compose + Material Design 3
- **Architecture**: MVVM + Clean Architecture
- **Database**: Room
- **DI**: Hilt
- **Image Loading**: Coil
- **Duplicate Detection**: MD5 Hash + Perceptual Hash (pHash)
- **Min Android**: 8.0 (API 26)

---

## 🔐 Permissions Required
- `READ_MEDIA_IMAGES` (Android 13+)
- `READ_EXTERNAL_STORAGE` (Android 12 and below)
- `WRITE_EXTERNAL_STORAGE`

---

## 📞 Support
If the build fails on GitHub Actions, check the **Actions** tab for error logs.
