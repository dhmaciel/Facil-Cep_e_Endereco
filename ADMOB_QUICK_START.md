# AdMob Quick Start Guide 🚀

## What's Been Added

Your app now includes **Google AdMob banner advertisements** at the bottom of the MainActivity!

```
┌─────────────────────────────┐
│      App Toolbar             │
├─────────────────────────────┤
│   CEP   │   ENDEREÇO         │ ← Tabs
├─────────────────────────────┤
│                              │
│    Your Content Here         │
│    (CEP or Address Search)   │
│                              │
│                              │
├─────────────────────────────┤
│  🎯 BANNER AD APPEARS HERE  │ ← Ad always visible
└─────────────────────────────┘
```

## 🔒 Secure Configuration

AdMob IDs are stored in `local.properties` which is:

- ✅ Not committed to Git (in `.gitignore`)
- ✅ Secure and private
- ✅ Can contain different IDs per developer/environment

## Current Setup (Ready to Test!)

### ✅ Debug Build - Test Ads

The app is **ready to run** with Google's test advertisements:

```bash
./gradlew assembleDebug
```

**What you'll see:**

- Test ads labeled "Test Ad"
- Safe to click during development
- No real money involved

Test IDs are configured in `local.properties`:

```properties
ADMOB_APP_ID_DEBUG=ca-app-pub-3940256099942544~3347511713
BANNER_AD_UNIT_ID_DEBUG=ca-app-pub-3940256099942544/6300978111
```

### ⚠️ Release Build - Needs Configuration

Before building for release, you **must** add your own AdMob IDs to `local.properties`:

1. Go to https://admob.google.com/
2. Create an account (if you don't have one)
3. Add your app: `com.example.worlo.cep_mvp`
4. Create a **Banner** ad unit
5. Copy your IDs

## How to Configure Production Ads

### Step 1: Open `local.properties`

This file is in the project root (same level as `build.gradle`).

### Step 2: Add your release AdMob IDs

```properties
# Add these lines (uncomment if already there):
ADMOB_APP_ID_RELEASE=ca-app-pub-1234567890123456~1234567890
BANNER_AD_UNIT_ID_RELEASE=ca-app-pub-1234567890123456/1234567890
```

Replace with your actual IDs from AdMob console.

### Step 3: Build release

```bash
./gradlew assembleRelease
```

**Note**: If you forget to configure the IDs, the build will fail with a helpful error message
telling you exactly what to add!

## What Changed in Your App

### 📱 Minimum Android Version

- **Before**: Android 5.0 (API 21)
- **After**: Android 6.0 (API 23)
- **Why**: Required by Google AdMob SDK

### 📂 Files Modified

| File                        | What Changed                              |
|-----------------------------|-------------------------------------------|
| `app/build.gradle`          | Loads AdMob configs from local.properties |
| `local.properties`          | Contains AdMob IDs (NOT committed)        |
| `local.properties.template` | Template for team setup (committed)       |
| `AndroidManifest.xml`       | Added AdMob App ID                        |
| `activity_main.xml`         | Added banner ad at bottom                 |
| `MainActivity.java`         | Initialized and manages ads               |

## Testing Your Changes

### 1. Run Debug Build

```bash
./gradlew assembleDebug
# or just click "Run" in Android Studio
```

### 2. What to Check

- ✅ App launches successfully
- ✅ Banner ad appears at bottom
- ✅ Ad shows "Test Ad" label
- ✅ Tabs work correctly (CEP/Endereço)
- ✅ Content doesn't overlap with ad

### 3. Check Logs

Look for these messages in Logcat:

```
Using AdMob App ID: ca-app-pub-3940256099942544~3347511713
Using Banner Ad Unit ID: ca-app-pub-3940256099942544/6300978111
AdMob initialized successfully
```

## Common Questions

### Q: Do I need to configure AdMob now?

**A:** No! You can test with debug builds immediately. Only configure production IDs when you're
ready to release.

### Q: Will my AdMob IDs be committed to Git?

**A:** No! `local.properties` is in `.gitignore` and will never be committed. This keeps your IDs
secure.

### Q: What if I try to build release without IDs?

**A:** The build will fail with a clear error message:

```
Release AdMob IDs not configured!
Add the following to local.properties:
ADMOB_APP_ID_RELEASE=...
BANNER_AD_UNIT_ID_RELEASE=...
```

### Q: Can I test real ads in development?

**A:** Not recommended. Always use test ads during development to avoid policy violations.

### Q: What if the ad doesn't appear?

**A:** Check:

1. Internet connection
2. Logcat for error messages
3. Ad unit ID is correct in `local.properties`
4. AdMob account is set up

### Q: How do I remove ads for testing?

**A:** The AdView is in `activity_main.xml`. Comment it out to temporarily disable ads.

### Q: What if I'm a new team member?

**A:** Copy `local.properties.template` to `local.properties` and update the `sdk.dir` path. Debug
IDs are already configured!

## Important Reminders

⚠️ **Never commit local.properties** - It's already in .gitignore  
⚠️ **Never click your own production ads** - Violates AdMob policies  
⚠️ **Always use test IDs in development** - Protects your account  
⚠️ **Backup your keystore file** - Needed for all future updates  
⚠️ **Test on real devices** - Emulators may not show ads correctly

## Need More Help?

📚 **Detailed Documentation:**

- [ADMOB_SETUP.md](ADMOB_SETUP.md) - Complete setup guide
- [RELEASE_CHECKLIST.md](RELEASE_CHECKLIST.md) - Pre-release checklist
- [ADMOB_INTEGRATION_SUMMARY.md](ADMOB_INTEGRATION_SUMMARY.md) - Technical details

🔗 **External Resources:**

- [AdMob Console](https://admob.google.com/)
- [Google AdMob Docs](https://developers.google.com/admob/android)
- [Test Ads Guide](https://developers.google.com/admob/android/test-ads)

## Quick Commands Reference

```bash
# Test with debug build (test ads)
./gradlew assembleDebug

# Build for release (after configuring production IDs in local.properties)
./gradlew assembleRelease

# Clean build
./gradlew clean

# Run tests
./gradlew test
```

---

**Status**: ✅ Ready to test with debug build  
**Next Step**: Run the app and see your test ad!  
**Before Release**: Add production AdMob IDs to `local.properties`
