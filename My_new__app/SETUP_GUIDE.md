# Quick Setup Guide for Windows

## Check What You Have First

### 1. Check if Android Studio is installed:
Look for Android Studio in:
- Start Menu
- Desktop shortcut

If you have it → **Use Option 1 (Android Studio)** - it's easiest!

### 2. Check if Java is installed:
```
Open Command Prompt (cmd) and type:
java -version
```

If you see a version number like "openjdk 17" or "java version "1.8.x"" → Good!
If you see "command not found" → You need JDK

---

## If You DON'T Have Android Studio

### Step 1: Install Required Tools

#### A. Install JDK 17
1. Go to: https://adoptium.net/
2. Download "Temurin 17 (LTS)" for Windows x64
3. Run installer
4. After install, set JAVA_HOME:
   - Right-click "This PC" → Properties → Advanced system settings
   - Environment Variables → New User Variable:
     - Variable name: `JAVA_HOME`
     - Variable value: `C:\Program Files\Eclipse Adoptium\jdk-17.0.x+xxx`
   - Edit Path variable → Add: `%JAVA_HOME%\bin`

#### B. Install Android Command Line Tools (if no Android Studio)
1. Go to: https://developer.android.com/studio#command-tools
2. Download "Command line tools only" for Windows
3. Extract to `C:\Android\cmdline-tools` (create folder if needed)
4. Set environment variable:
   - ANDROID_HOME: `C:\Android\Sdk`
   - Add to Path: `%ANDROID_HOME%\platform-tools` and `%ANDROID_HOME%\cmdline-tools\latest\bin`

5. Install SDK components (in Command Prompt):
```cmd
cd C:\Android\cmdline-tools\latest\bin
sdkmanager.bat "platform-tools" "platforms;android-34" "build-tools;34.0.0"
```

Wait for download to complete.

---

## Build the APK (Command Line Method)

1. Open **Command Prompt** (cmd) as normal user
2. Navigate to your project:
```cmd
cd C:\Users\ADMIN\Desktop\My_new__app
```

3. Make sure gradlew is executable (skip on Windows):
```cmd
gradlew.bat --version
```

4. Clean and build:
```cmd
gradlew.bat clean assembleDebug
```

5. Wait for build (2-5 minutes). At the end you'll see:
```
BUILD SUCCESSFUL
```

---

## Find & Install the APK

### Location of APK:
```
C:\Users\ADMIN\Desktop\My_new__app\app\build\outputs\apk\debug\app-debug.apk
```

### Copy to Phone:

**Method A - USB Cable (Recommended)**
1. Connect phone to PC via USB
2. On phone, tap "Charging this device via USB" → Select "File Transfer" / "MTP"
3. Open File Explorer on PC
4. Navigate to phone storage (usually appears as a drive)
5. Create a folder "SmartTodo" or use Downloads
6. Copy `app-debug.apk` from the location above to phone
7. Disconnect USB safely

**Method B - Email/Cloud**
1. Attach the APK to an email and send to yourself
2. Or upload to Google Drive/Dropbox/OneDrive
3. Open on phone and download

---

## Install on Android Phone

### First-Time Setup (One Time Only)

1. **Enable Install from Unknown Sources**
   - Go to **Settings** → **Apps & notifications** → **Special app access** → **Install unknown apps**
   - Select the app you'll use to open APK (Chrome, Files, Gmail, etc.)
   - Toggle **Allow from this source** ON

2. **Grant Permissions** (the app will ask on first launch)

### Install the APK

1. Open your **File Manager** app (Files by Google, or built-in)
2. Navigate to where you copied the APK
   - Usually: **Internal Storage** → **Downloads** or **SmartTodo** folder
3. Tap on `app-debug.apk`
4. Tap **Install** (bottom right)
5. Wait for installation (10-30 seconds)
6. Tap **Open** when done

---

## Test the App

Once installed:

1. **Grant Permissions** when prompted:
   - Phone
   - Microphone
   - Calendar
   - Storage
   - Notifications
   (Click "Allow all" for full functionality)

2. **Create your first todo:**
   - Tap the **+** floating button
   - Title: "Test Todo"
   - Description: "This is a test"
   - Tap **Set Date** → Select tomorrow 5:00 PM
   - Choose **Medium** priority
   - Tap **Save**

3. **Test Phone Detection:**
   - Tap on your todo → Edit
   - Add a phone number to title: "Call Mom at 555-123-4567"
   - Save
   - You should see 📞 indicator on the todo card

4. **Test Call Button:**
   - Tap the phone icon on the todo
   - It will open dialer with the number

5. **Test Calendar Sync** (if you setup Google APIs):
   - Tap the calendar icon (📅)
   - Sign in with Google if prompted
   - Should show "Synced" status

6. **Swipe to Refresh:**
   - Pull down on the todo list to refresh

---

## Troubleshooting

### "App not installed" error
- Make sure you copied the **entire** APK file (should be ~5-10 MB)
- Disable Play Protect: Play Store → Menu → Play Protect → Settings → Turn OFF "Scan apps"
- Try enabling "Install unknown apps" for your file manager (see above)

### Build fails with "SDK not found"
- Check `local.properties` has correct SDK path:
  ```
  sdk.dir=C:\\Users\\ADMIN\\AppData\\Local\\Android\\Sdk
  ```
  (Adjust if your SDK is elsewhere)

### "Java not found" or "JAVA_HOME not set"
- Install JDK 17 as described above
- Restart Command Prompt after setting environment variables
- Run `java -version` to verify

### Gradle hangs or fails
- Make sure you have internet connection (Gradle downloads dependencies first time)
- Try: `gradlew.bat --stop` then build again
- Or delete `.gradle` folder in project root and rebuild

### Missing Icons / Blank UI
- Clean and rebuild: `gradlew.bat clean`
- Invalidate Android Studio cache: File → Invalidate Caches → Invalidate and Restart

---

## No Android Studio? Try This Simpler Alternative

If setting up Android SDK is too complex:

**Use an online APK builder service** (not recommended for privacy but works):
1. Upload the project to: https://github.com (create free account)
2. Use GitHub Actions to build, or
3. Use: https://www.apkmaker.com/ (upload source files)

---

## Next After Building

Once you have the APK working, you'll need to:

1. **Setup Google APIs** (for Calendar/Drive features)
   - See README.md → "Prerequisites" → "Google Cloud / Firebase Setup"
   - This requires creating a Firebase project and enabling APIs

2. **Test all features**:
   - ✅ Todo CRUD
   - ✅ Phone detection
   - ⏳ Call recording (varies by device/Android version)
   - ⏳ Calendar sync (after API setup)
   - ⏳ Drive save (after API setup)

---

## Quick Checklist

- [ ] Install Android Studio OR set up command-line SDK
- [ ] Build APK (assembleDebug)
- [ ] Copy APK to phone
- [ ] Enable "Install unknown apps" for file manager
- [ ] Install APK
- [ ] Grant all permissions
- [ ] Test creating a todo
- [ ] Test phone number detection
- [ ] Test call button

---

**Need help? Tell me which step you're on and what error you see!**
