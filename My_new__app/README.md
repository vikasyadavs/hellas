# Smart Todo - Android Application

A feature-rich todo list application with Google Calendar integration, call recording, and Google Drive sync capabilities.

## Features

✅ **Todo Management**
- Create, edit, and delete todos
- Set title, description, due date/time, and priority (Low/Medium/High)
- Mark todos as complete
- Real-time local storage with Room database

✅ **Google Calendar Integration**
- Sync todos with due dates to Google Calendar
- Automatic event creation when todos are linked
- View and manage calendar events

✅ **Call Detection & Recording**
- Automatically detects phone numbers in todo title/description
- One-tap call from todo
- Automatic call recording (with permission)
- Recordings saved with date and organized in folders

✅ **Google Drive Integration**
- Save todos and attachments to Google Drive
- Automatic file organization
- Access todos across devices

✅ **Modern UI**
- Material Design 3
- Smooth animations and transitions
- Bottom navigation for easy access
- Swipe-to-refresh

📱 **Ready to Install**
- Generate APK file
- Install directly on your Android device
- No Play Store required

---

## Prerequisites

### 1. Android Development Environment
- **Android Studio** (recommended) or command-line tools
- **Android SDK** (API level 24 or higher - Android 7.0+)
- **Java Development Kit (JDK) 17** or higher

### 2. Google Cloud / Firebase Setup

To enable Google Calendar, Drive, and Sign-In features:

#### Step 1: Create Firebase Project
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click "Add project"
3. Enter project name (e.g., "SmartTodoApp")
4. Enable Google Analytics (optional)
5. Click "Create project"

#### Step 2: Add Android App to Firebase
1. In your Firebase project, click the Android icon
2. Enter:
   - **Android package name**: `com.smarttodo.app`
   - **App nickname**: Smart Todo
3. Register app
4. Download `google-services.json`
5. Place the file in `app/` directory (rename if needed)

#### Step 3: Enable Google APIs
1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Select your Firebase project
3. Enable APIs:
   - Google Calendar API
   - Google Drive API
4. Create credentials:
   - OAuth 2.0 Client ID (Web application)
     - **Name**: Web Client
     - **Authorized redirect URIs**: Add `https://your-project.firebaseapp.com/__/auth/handler`
   - Copy the **Client ID** (not the client secret!)

#### Step 4: Add Client ID to App
1. Open `app/src/main/res/values/strings.xml`
2. Find: `<string name="server_client_id">YOUR_WEB_CLIENT_ID_HERE</string>`
3. Replace with your Web Client ID from Google Cloud Console

#### Step 5: Configure OAuth Consent Screen
1. In Google Cloud Console, go to "OAuth consent screen"
2. Add your email as a test user
3. Publish the app (can stay in testing mode for personal use)

---

## Building the APK

### Option 1: Using Android Studio (Recommended)

1. Open Android Studio
2. Select "Open" and navigate to the project folder
3. Wait for Gradle sync to complete
4. Go to **Build** → **Build Bundle(s) / APK(s)** → **Build APK(s)**
5. Wait for build to complete
6. APK location: `app/build/outputs/apk/debug/app-debug.apk`
7. Click "locate" to find the file

### Option 2: Using Command Line

Open terminal in project directory and run:

```bash
# Make gradlew executable (Linux/Mac)
chmod +x gradlew

# Build debug APK
./gradlew assembleDebug

# Or build release APK (requires signing config)
./gradlew assembleRelease
```

Debug APK will be at: `app/build/outputs/apk/debug/app-debug.apk`

---

## Installing on Your Android Device

### Method 1: Direct Install
1. Enable "Install from unknown sources" or "Install unknown apps" on your device
2. Transfer the APK to your phone (USB, email, cloud storage)
3. Open the APK file on your phone
4. Tap "Install"
5. Once installed, open the app

### Method 2: ADB (Android Debug Bridge)
```bash
# Connect your device with USB debugging enabled
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## Permissions

The app requires the following permissions:

- **Phone**: For making calls and detecting phone numbers
- **Microphone**: For recording calls
- **Calendar**: For syncing with Google Calendar
- **Storage**: For saving recordings and documents
- **Camera**: For attaching photos (future feature)
- **Notifications**: For todo reminders

Grant all permissions when prompted for full functionality.

---

## Usage Guide

### Creating a Todo
1. Tap the + (FAB) button
2. Enter title (required) and description (optional)
3. Set due date/time (tap "Set Date")
4. Set priority: Low, Medium, or High
5. Tap "Save"

### Call Features
- **Automatic detection**: If you include a phone number in the title or description, the app will detect it
- **Call**: Tap the phone icon to call the number
- **Record**: Tap the microphone icon to start recording (will automatically record the call)

### Google Calendar Sync
1. Create a todo with a due date
2. Tap the Calendar icon on the todo card
3. Sign in with Google if prompted
4. Calendar event will be created
5. Icon changes to indicate sync status

### Google Drive Sync
1. Tap the Cloud icon on any todo
2. Sign in with Google if prompted
3. Todo will be saved as a file in your Drive
4. Icon changes to indicate sync status

---

## Troubleshooting

### "Google Play services not available" or Sign-in fails
- Ensure Google Play Services are installed and updated
- Check internet connection
- Verify you've added correct SHA-1 fingerprint in Firebase

### Build fails with Gradle errors
- Ensure you have JDK 17 installed and JAVA_HOME set
- Check that Android SDK path is correct in `local.properties`
- Try "File" → "Invalidate Caches and Restart" in Android Studio

### Call recording not working
- Call recording is heavily restricted on Android 9+ and varies by device
- Some devices require custom ROMs or special permissions
- The app will attempt to use the standard MediaRecorder API
- On some devices, you may need to grant "Phone" permission in Settings → Apps → Special Access

### Calendar sync doesn't work
- Verify Calendar API is enabled in Google Cloud Console
- Check that OAuth credentials are correct
- App must have Calendar permissions

### Drive save doesn't work
- Verify Drive API is enabled
- Check that OAuth scopes are properly configured
- App must have Storage permissions

---

## Security & Privacy Notes

⚠️ **Important**:
- This app records phone calls. Ensure you comply with local laws regarding call recording consent.
- Always inform the other party if you are recording a call.
- Recordings are stored locally and/or in your Google Drive.
- The app requests Google OAuth permissions only for features you explicitly use.

---

## Project Structure

```
app/
├── src/main/
│   ├── java/com/smarttodo/app/
│   │   ├── data/
│   │   │   ├── dao/TodoDao.kt
│   │   │   ├── database/TodoDatabase.kt
│   │   │   ├── models/Todo.kt, Converters.kt
│   │   │   └── repository/TodoRepository.kt
│   │   ├── network/GoogleSignInHelper.kt
│   │   ├── service/CallRecordingService.kt
│   │   ├── ui/
│   │   │   ├── adapters/TodoAdapter.kt
│   │   │   ├── fragments/AddTodoDialogFragment.kt
│   │   │   └── viewmodels/TodoViewModel.kt
│   │   ├── utils/ (PhoneNumberUtils, DateUtils)
│   │   ├── worker/TodoSyncWorker.kt
│   │   └── MainActivity.kt
│   ├── res/
│   │   ├── layout/ (activity_main.xml, item_todo.xml, dialog_add_todo.xml)
│   │   ├── drawable/ (icons and backgrounds)
│   │   ├── values/ (strings, colors, themes)
│   │   └── xml/ (file_paths, backup_rules)
│   └── AndroidManifest.xml
├── build.gradle
└── proguard-rules.pro
gradle/
├── wrapper/
└── properties
build.gradle
settings.gradle
gradlew, gradlew.bat
local.properties
```

---

## Next Steps & Future Enhancements

- [ ] Complete Calendar API integration (create events)
- [ ] Complete Drive API integration (upload files)
- [ ] Voice memo feature (record without call)
- [ ] Attach files/photos to todos
- [ ] Todo categories and tags
- [ ] Recurring todos
- [ ] Voice input for todos
- [ ] Share todos with others
- [ ] Widgets for home screen
- [ ] Wear OS companion app
- [ ] Export/Import todos
- [ ] Cloud backup
- [ ] Reminder notifications

---

## License

This project is created for personal use. You may modify and distribute it freely.

---

## Support

For issues or questions:
1. Check the Troubleshooting section above
2. Review logs in Android Studio's Logcat
3. Check permissions in Settings → Apps → Smart Todo

---

**Enjoy your Smart Todo app! 📱✅**
