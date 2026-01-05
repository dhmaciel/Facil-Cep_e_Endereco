# Android Studio Setup Instructions

## How to Open This Project in Android Studio

### ✅ CORRECT Way (Use This):

1. **Close the project** if it's already open in Android Studio
2. **Open Android Studio**
3. Click **"Open"** (or File → Open)
4. Navigate to and select this directory:
   ```
   /Users/douglasmaciel/AndroidStudioProjects/Facil_Cep_MVP
   ```
   ⚠️ **Important**: Select the `Facil_Cep_MVP` folder (the one containing `settings.gradle`), NOT
   the `app` subfolder!

5. Click **"Open"**
6. Wait for Gradle sync to complete automatically
7. Click the **Sync button** in the toolbar if needed (elephant icon with arrow)

### ❌ WRONG Way (Don't Do This):

- ❌ Don't open the `app` folder as a project
- ❌ Don't open by selecting `app/build.gradle`
- ❌ Don't have Android Studio open to the `app` directory

---

## How to Verify You've Opened Correctly

### Check 1: Project Structure

In the **Project** panel (left side), you should see:

```
Facil Cep MVP
├── app
│   ├── build.gradle
│   └── src
├── build.gradle
├── settings.gradle
└── gradle
```

### Check 2: Build Variants

At the bottom left, you should see **Build Variants** button showing `:app`

### Check 3: Gradle Tasks

In **Gradle** panel (right side), you should see:

```
Facil Cep MVP
├── Tasks
│   ├── android
│   ├── build
│   └── ...
└── app
    └── Tasks
        ├── android
        └── ...
```

---

## Fixing "Task 'wrapper' not found in project ':app'" Error

If you see this error, it means Android Studio opened the wrong directory. Here's how to fix it:

### Option 1: Re-open the Project (Recommended)

1. **File → Close Project**
2. In the Welcome screen, remove the incorrect project from recent projects
3. Click **"Open"** and select `/Users/douglasmaciel/AndroidStudioProjects/Facil_Cep_MVP`

### Option 2: Fix Current Session

1. **File → Invalidate Caches / Restart**
2. Click **"Invalidate and Restart"**
3. After restart, it should recognize the correct project structure

### Option 3: Manual Fix

If the above don't work:

1. Close Android Studio completely
2. Delete these folders:
   ```bash
   rm -rf app/.idea
   ```
3. Open Android Studio and select the correct directory

---

## Using the Sync Button

Once properly configured, the **Sync** button (🐘 with arrows) will:

- ✅ Download dependencies
- ✅ Generate build files
- ✅ Update project structure
- ✅ Run without errors

### Common Sync Issues and Solutions:

#### Issue: "Gradle sync failed"

**Solution**:

```bash
# From project root (Facil_Cep_MVP directory)
./gradlew --stop
./gradlew clean
```

Then click Sync again in Android Studio.

#### Issue: "SDK not found"

**Solution**:

- **File → Project Structure → SDK Location**
- Set Android SDK location (usually `/Users/[username]/Library/Android/sdk`)

#### Issue: "Java version mismatch"

**Solution**:

- **File → Project Structure → SDK Location → JDK location**
- Select JDK 11 or higher (21 recommended)

---

## Build & Run from Android Studio

Once sync is successful, you can:

### 1. Build from Toolbar

- Click **Build → Make Project** (⌘F9 / Ctrl+F9)
- Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**

### 2. Run on Device/Emulator

- Click the **Run** button (▶️) or press **⌃R** / **Shift+F10**
- Select target device
- App will install and launch automatically

### 3. View Gradle Tasks

- Click **Gradle** tab on right sidebar
- Expand **Facil Cep MVP → app → Tasks**
- Double-click any task to run it (e.g., `assembleDebug`, `assembleRelease`)

---

## Current Project Configuration

- **Gradle Version**: 8.2
- **Android Gradle Plugin**: 8.2.2
- **Compile SDK**: 34
- **Target SDK**: 34
- **Min SDK**: 21
- **Java Version**: 11
- **Build Tool**: Gradle Wrapper

---

## Useful Gradle Commands (Terminal Alternative)

If you prefer command line or need to troubleshoot:

```bash
# From project root
./gradlew clean                  # Clean build
./gradlew assembleDebug          # Build debug APK
./gradlew assembleRelease        # Build release APK
./gradlew installDebug           # Install debug on connected device
./gradlew test                   # Run tests
./gradlew lintDebug              # Run lint checks
./gradlew tasks                  # List all available tasks
./gradlew --refresh-dependencies # Refresh cached dependencies
```

---

## Troubleshooting Checklist

If something isn't working:

- [ ] Am I in the correct directory? (`pwd` should show `.../Facil_Cep_MVP`)
- [ ] Does `settings.gradle` exist in my current directory?
- [ ] Did I delete `app/.idea` folder?
- [ ] Did I close and reopen Android Studio?
- [ ] Did I try "Invalidate Caches / Restart"?
- [ ] Is my JDK set to version 11 or higher?
- [ ] Did I run `./gradlew clean` from terminal?

---

## Additional Resources

- **Gradle Wrapper Documentation**: https://docs.gradle.org/current/userguide/gradle_wrapper.html
- **Android Gradle Plugin Release Notes
  **: https://developer.android.com/build/releases/gradle-plugin
- **AndroidX Migration Guide**: https://developer.android.com/jetpack/androidx/migrate

---

## Success Indicators

You'll know everything is working when:

✅ Gradle sync completes without errors  
✅ You can see all Java files without red underlines  
✅ Build Variants shows "debug" and "release"  
✅ You can run `./gradlew tasks` without errors  
✅ The Sync button (🐘) works without "wrapper not found" error  
✅ You can build APK from **Build → Build Bundle(s) / APK(s) → Build APK(s)**

---

**Project is now properly configured for Android Studio! 🎉**
