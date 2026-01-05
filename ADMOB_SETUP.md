# AdMob Integration Guide

This app includes Google AdMob banner ads integrated into the MainActivity, visible across all tabs.

## 🎯 Features

- **Banner Ad**: Displayed at the bottom of the MainActivity
- **Environment-based Configuration**: Separate ad units for debug and release builds
- **Lifecycle Management**: Proper AdView lifecycle handling (pause, resume, destroy)
- **Secure Configuration**: AdMob IDs stored in `local.properties` (not committed to Git)

## 📋 Configuration

### Debug (Development) Environment

The debug build uses Google's test ad units (configured in `local.properties`):
- **Banner Ad Unit ID**: `ca-app-pub-3940256099942544/6300978111` (Test ID)
- **AdMob App ID**: `ca-app-pub-3940256099942544~3347511713` (Test ID)

These are already configured and ready to use. You can test immediately!

### Release (Production) Environment

For production, you need to configure your own AdMob IDs in `local.properties`:

1. **Create an AdMob Account**:
   - Go to https://admob.google.com/
   - Create an account if you don't have one

2. **Register Your App**:
   - Add your app to AdMob
   - Package name: `com.example.worlo.cep_mvp`
   - Note your AdMob App ID (format: `ca-app-pub-XXXXXXXXXXXXXXXX~XXXXXXXXXX`)

3. **Create a Banner Ad Unit**:
   - Create a new ad unit of type "Banner"
   - Note your Banner Ad Unit ID (format: `ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX`)

4. **Update local.properties**:

   Open `local.properties` in the project root and add/uncomment:

   ```properties
   ADMOB_APP_ID_RELEASE=ca-app-pub-XXXXXXXXXXXXXXXX~XXXXXXXXXX
   BANNER_AD_UNIT_ID_RELEASE=ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX
   ```

   Replace the X's with your actual AdMob IDs.

## 🔒 Security

**Important**: AdMob IDs are now stored in `local.properties`, which is:

- ✅ Already in `.gitignore`
- ✅ Never committed to version control
- ✅ Local to your machine only
- ✅ Safe from exposure in public repositories

A template file `local.properties.template` is provided for reference and can be safely committed.

## 🔧 Technical Implementation

### Files Modified

1. **app/build.gradle**:
   - Loads AdMob IDs from `local.properties`
   - Falls back to test IDs for debug builds if not specified
   - Validates release IDs are configured before building release
   - Added manifestPlaceholders for dynamic AdMob App ID injection

2. **local.properties** (NOT committed):
   - Contains your actual AdMob IDs
   - Separate IDs for debug and release builds

3. **local.properties.template** (committed):
   - Template file for team members to set up their own `local.properties`

4. **AndroidManifest.xml**:
   - Added `ACCESS_NETWORK_STATE` permission
   - Added AdMob App ID meta-data (uses placeholder from build.gradle)

5. **activity_main.xml**:
   - Added AdView component at the bottom
   - Added margin to ViewPager to prevent content overlap

6. **MainActivity.java**:
   - Added AdMob initialization
   - Added AdView lifecycle management (onPause, onResume, onDestroy)
   - Added BuildConfig usage for environment-specific ad IDs

7. **strings.xml**:
   - Added banner_ad_unit_id string resource

## 🚀 Building the App

### Debug Build (with test ads)
```bash
./gradlew assembleDebug
```

This works immediately - no configuration needed!

### Release Build (with production ads)

First, add your AdMob IDs to `local.properties`:

```properties
ADMOB_APP_ID_RELEASE=ca-app-pub-1234567890123456~1234567890
BANNER_AD_UNIT_ID_RELEASE=ca-app-pub-1234567890123456/1234567890
```

Then build:
```bash
./gradlew assembleRelease
```

**Note**: If you try to build release without configuring the IDs, you'll get a helpful error
message.

## 📱 Testing

### Test Ads (Debug)

When running in debug mode, you'll see test ads with a "Test Ad" label. These are safe to click
during testing.

### Production Ads (Release)

In release mode, real ads will be displayed. **Important**: Do not click on your own production ads,
as this violates AdMob policies.

## ⚠️ Important Notes

1. **Test Ads Only During Development**: Always use test ad units during development
2. **Secure Your IDs**: Never commit `local.properties` to version control
3. **Share the Template**: Share `local.properties.template` with your team
4. **AdMob Policies**: Follow Google AdMob policies to avoid account suspension
5. **Ad Placement**: The banner is placed at the bottom of MainActivity and persists across tab
   changes

## 🔍 Verification

To verify your AdMob configuration is correct:

1. Check the logcat output for:
   ```
   Using AdMob App ID: [your-app-id]
   Using Banner Ad Unit ID: [your-banner-unit-id]
   AdMob initialized successfully
   ```

2. The banner ad should appear at the bottom of the screen
3. In debug builds, you should see a "Test Ad" label

## 🆕 For New Team Members

If you're setting up the project for the first time:

1. Copy `local.properties.template` to `local.properties`:
   ```bash
   cp local.properties.template local.properties
   ```

2. Update the `sdk.dir` path to your Android SDK location

3. For debug builds, the test AdMob IDs are already configured - you're ready to go!

4. For release builds, add your production AdMob IDs when ready

## 📚 Resources

- [Google AdMob Documentation](https://developers.google.com/admob/android/quick-start)
- [AdMob Policy Center](https://support.google.com/admob/answer/6128543)
- [Test Ads](https://developers.google.com/admob/android/test-ads)

