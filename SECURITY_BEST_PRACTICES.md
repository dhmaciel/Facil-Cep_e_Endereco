# Security Best Practices

## 🔒 Secure Configuration Management

This project follows security best practices by keeping sensitive configuration data out of version
control.

## What's Protected

### 1. AdMob IDs (in `local.properties`)

**Why it matters**: While AdMob IDs are not extremely sensitive, keeping them out of public
repositories prevents:

- Unauthorized use of your ad units
- Potential quota/rate limit issues
- Tracking of your monetization strategy
- Spam/abuse of your ad units

**How it's protected**:

- ✅ Stored in `local.properties`
- ✅ `local.properties` is in `.gitignore`
- ✅ Never committed to version control
- ✅ Each developer can have their own IDs

### 2. Keystore Credentials (in `keystore.properties`)

**Why it matters**: Your keystore credentials are **critical** for:

- Signing app updates
- Maintaining app identity on Play Store
- If lost, you cannot update your app!

**How it's protected**:

- ✅ Stored in `keystore.properties`
- ✅ `keystore.properties` is in `.gitignore`
- ✅ Never committed to version control
- ✅ Keystore file itself is also not committed

## Files That Should NEVER Be Committed

```
❌ local.properties           # SDK path, AdMob IDs
❌ keystore.properties         # Keystore credentials
❌ *.jks, *.keystore          # Keystore files
❌ app/google-services.json   # Firebase config (if added)
❌ .idea/workspace.xml        # IDE-specific settings
```

## Files That ARE Safe to Commit

```
✅ local.properties.template   # Template for team setup
✅ keystore.properties.template # Template for team setup
✅ app/build.gradle            # Build config (loads from local files)
✅ .gitignore                  # Ensures protection
```

## Configuration Flow

### Debug Builds

```
1. Developer runs: ./gradlew assembleDebug
2. Gradle reads local.properties
3. Loads ADMOB_APP_ID_DEBUG and BANNER_AD_UNIT_ID_DEBUG
4. Falls back to test IDs if not set
5. Build succeeds with test ads
```

### Release Builds

```
1. Developer runs: ./gradlew assembleRelease
2. Gradle reads local.properties
3. Looks for ADMOB_APP_ID_RELEASE and BANNER_AD_UNIT_ID_RELEASE
4. If missing: Build fails with helpful error message
5. If present: Build succeeds with production ads
```

## Setting Up for New Developers

### Initial Setup

1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   cd Facil_Cep_MVP
   ```

2. **Copy template files**:
   ```bash
   cp local.properties.template local.properties
   cp keystore.properties.template keystore.properties
   ```

3. **Update `local.properties`**:
   ```properties
   sdk.dir=/path/to/your/Android/sdk
   
   # Debug IDs (already configured with test IDs)
   ADMOB_APP_ID_DEBUG=ca-app-pub-3940256099942544~3347511713
   BANNER_AD_UNIT_ID_DEBUG=ca-app-pub-3940256099942544/6300978111
   
   # Release IDs (add when ready to release)
   # ADMOB_APP_ID_RELEASE=your-production-id
   # BANNER_AD_UNIT_ID_RELEASE=your-production-id
   ```

4. **Update `keystore.properties`** (if building release):
   ```properties
   storeFile=../path/to/your/keystore.jks
   storePassword=your-store-password
   keyAlias=your-key-alias
   keyPassword=your-key-password
   ```

5. **You're ready!**
   ```bash
   ./gradlew assembleDebug  # Works immediately
   ```

## Verifying Your Setup

### Check .gitignore

```bash
cat .gitignore | grep -E "(local|keystore)\.properties"
```

Should show:

```
/local.properties
keystore.properties
```

### Check Git Status

```bash
git status
```

Should NOT show:

- `local.properties`
- `keystore.properties`
- `*.jks` or `*.keystore` files

If they appear, **DO NOT COMMIT THEM!**

## What to Do If Secrets Are Committed

### If You Haven't Pushed Yet

```bash
# Remove from staging
git reset HEAD local.properties keystore.properties

# If already committed locally
git reset --soft HEAD~1
```

### If You've Pushed to GitHub

1. **Rotate your credentials immediately**:
    - Generate a new keystore
    - Create new AdMob ad units (if compromised)

2. **Remove from Git history**:
   ```bash
   # This is complex - consider creating a new repository
   git filter-branch --force --index-filter \
     "git rm --cached --ignore-unmatch local.properties" \
     --prune-empty --tag-name-filter cat -- --all
   
   git push origin --force --all
   ```

3. **Better approach**: Create a new private repository and copy files over (excluding sensitive
   data)

## Environment-Specific Configuration

### Development Environment

```properties
# local.properties
ADMOB_APP_ID_DEBUG=ca-app-pub-3940256099942544~3347511713
BANNER_AD_UNIT_ID_DEBUG=ca-app-pub-3940256099942544/6300978111
```

### Staging Environment (if needed)

```properties
# local.properties
ADMOB_APP_ID_RELEASE=ca-app-pub-staging-id~XXXXXXXXXX
BANNER_AD_UNIT_ID_RELEASE=ca-app-pub-staging-id/XXXXXXXXXX
```

### Production Environment

```properties
# local.properties
ADMOB_APP_ID_RELEASE=ca-app-pub-production-id~XXXXXXXXXX
BANNER_AD_UNIT_ID_RELEASE=ca-app-pub-production-id/XXXXXXXXXX
```

## CI/CD Considerations

If using CI/CD (GitHub Actions, Jenkins, etc.):

1. **Store secrets in CI environment variables**:
    - `ADMOB_APP_ID_RELEASE`
    - `BANNER_AD_UNIT_ID_RELEASE`
    - `KEYSTORE_PASSWORD`
    - etc.

2. **Create `local.properties` in CI script**:
   ```bash
   echo "sdk.dir=$ANDROID_HOME" >> local.properties
   echo "ADMOB_APP_ID_RELEASE=$ADMOB_APP_ID_RELEASE" >> local.properties
   echo "BANNER_AD_UNIT_ID_RELEASE=$BANNER_AD_UNIT_ID_RELEASE" >> local.properties
   ```

3. **Never log secrets** in CI output

## Security Checklist

- [ ] `local.properties` is in `.gitignore`
- [ ] `keystore.properties` is in `.gitignore`
- [ ] Keystore files (`*.jks`, `*.keystore`) are in `.gitignore`
- [ ] Template files are provided for team setup
- [ ] No secrets are hardcoded in source files
- [ ] CI/CD uses environment variables for secrets
- [ ] Keystore is backed up securely (offline)
- [ ] AdMob account has 2FA enabled
- [ ] Play Console account has 2FA enabled

## Additional Resources

- [Android Security Best Practices](https://developer.android.com/topic/security/best-practices)
- [Git Secrets Management](https://docs.github.com/en/authentication/keeping-your-account-and-data-secure)
- [AdMob Security](https://support.google.com/admob/answer/6023158)

---

**Remember**: It's easier to keep secrets out than to remove them after they're committed!
