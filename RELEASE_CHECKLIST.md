# Release Checklist for Fácil - CEP e Endereço

## Pre-Release Configuration

### 1. AdMob Setup ✅ Required

Before building the release APK, you **must** configure your production AdMob IDs:

#### Step 1: Get Your AdMob IDs

1. Go to [AdMob Console](https://admob.google.com/)
2. Create/login to your account
3. Add your app (package: `com.example.worlo.cep_mvp`)
4. Create a Banner Ad Unit
5. Copy your IDs:
    - AdMob App ID: `ca-app-pub-XXXXXXXXXXXXXXXX~XXXXXXXXXX`
    - Banner Ad Unit ID: `ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX`

#### Step 2: Update local.properties

Edit `local.properties` (in the project root) and add your production IDs:

```properties
# Add or uncomment these lines:
ADMOB_APP_ID_RELEASE=ca-app-pub-XXXXXXXXXXXXXXXX~XXXXXXXXXX
BANNER_AD_UNIT_ID_RELEASE=ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX
```

Replace the X's with your actual AdMob IDs.

**Important**:

- ✅ `local.properties` is NOT committed to Git (it's in `.gitignore`)
- ✅ Your AdMob IDs remain secure and private
- ✅ Each developer can have their own IDs if needed

If you try to build release without configuring these, the build will fail with a helpful error
message.

### 2. Signing Configuration ✅ Already Configured

- ✅ Keystore file exists
- ✅ `keystore.properties` configured
- ✅ Release signing config set up

### 3. Version Management

Current version in `app/build.gradle`:

- **versionCode**: 2
- **versionName**: "2.0"

Before release, consider updating:

```gradle
defaultConfig {
    versionCode 3  // Increment for each release
    versionName "2.1"  // Update version name
}
```

### 4. Testing Checklist

- [ ] Test debug build with test ads
- [ ] Verify banner ad appears at bottom of MainActivity
- [ ] Test on different screen sizes
- [ ] Test CEP search functionality
- [ ] Test address search functionality
- [ ] Test across different Android versions (API 23+)
- [ ] Verify no crashes in production mode

### 5. Build Commands

#### Debug Build (Test Ads)

```bash
./gradlew assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

#### Release Build (Production Ads)

```bash
./gradlew assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`

### 6. Play Store Preparation

- [ ] Update app description
- [ ] Add/update screenshots
- [ ] Update "What's New" section with:
  ```
  - Added banner advertisements
  - Updated minimum Android version to 6.0 (Marshmallow)
  - Performance improvements
  ```
- [ ] Review app permissions
- [ ] Confirm privacy policy (if required by Play Store)

### 7. Important Notes

⚠️ **Critical**: Never use test ad IDs in production builds
⚠️ **Critical**: Never click on your own production ads (violates AdMob policies)
⚠️ **Critical**: Ensure keystore file is backed up securely

### 8. Post-Release Monitoring

- [ ] Monitor crash reports
- [ ] Check ad impressions in AdMob dashboard
- [ ] Monitor user reviews
- [ ] Verify app rating

## Quick Reference

### Environment Comparison

| Environment | AdMob App ID | Banner Ad Unit ID | Min SDK |
|-------------|--------------|-------------------|---------|
| Debug (Test) | `ca-app-pub-3940256099942544~3347511713` | `ca-app-pub-3940256099942544/6300978111` | 23 |
| Release (Prod) | **Your ID** | **Your ID** | 23 |

### File Locations

- Build config: `app/build.gradle`
- Manifest: `app/src/main/AndroidManifest.xml`
- MainActivity: `app/src/main/java/com/example/worlo/cep_mvp/main/main_mvp/MainActivity.java`
- Layout: `app/src/main/res/layout/activity_main.xml`

### Documentation

- [AdMob Setup Guide](ADMOB_SETUP.md)
- [Signing Setup](SIGNING_SETUP.md)
- [Build Success History](BUILD_SUCCESS.md)

---

## Release Steps Summary

1. ✅ Configure production AdMob IDs in `local.properties`
2. ✅ Update version code and name
3. ✅ Run tests
4. ✅ Build release APK: `./gradlew assembleRelease`
5. ✅ Test release APK on device
6. ✅ Upload to Play Store
7. ✅ Monitor AdMob dashboard

**Ready to release? Double-check all checkboxes above!** ✨
