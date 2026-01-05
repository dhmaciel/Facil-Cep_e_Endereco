# Android Release Signing Setup Guide

## 🚀 Quick Start (Fix the Error Now)

**The error "Cannot recover key" means you need to provide the correct passwords.**

1. **Open `keystore.properties` in the project root**

2. **Replace the placeholder passwords with your actual passwords:**
   ```properties
   storeFile=/Users/douglasmaciel/android-keys/Facil cep e endereço/facil_key.jks
   storePassword=PUT_YOUR_KEYSTORE_PASSWORD_HERE
   keyAlias=facilkey
   keyPassword=PUT_YOUR_KEY_PASSWORD_HERE
   ```

3. **Save the file and rebuild:**
   ```bash
   ./gradlew assembleRelease
   ```

**⚠️ Important:** The `keyPassword` is usually **different** from `storePassword`!

## Problem

You're getting this error when building a release APK:

```
Failed to read key facilkey from store: Cannot recover key
```

This means the **key password** is incorrect or different from your keystore password.

## Solution

### Step 1: Edit `keystore.properties`

Open the `keystore.properties` file in the project root and replace the placeholder values with your
actual credentials:

```properties
storeFile=/Users/douglasmaciel/android-keys/Facil cep e endereço/facil_key.jks
storePassword=YOUR_ACTUAL_KEYSTORE_PASSWORD
keyAlias=facilkey
keyPassword=YOUR_ACTUAL_KEY_PASSWORD
```

**Important Notes:**

- `storePassword` = Password to open the keystore file (.jks)
- `keyPassword` = Password for the specific key (facilkey) - **This is usually different!**
- If you don't remember your key password, see the recovery section below

### Step 2: Verify Your Passwords

To test if your keystore and key passwords are correct, run:

```bash
keytool -list -v -keystore "/Users/douglasmaciel/android-keys/Facil cep e endereço/facil_key.jks" -alias facilkey
```

It will ask for:

1. Keystore password (to open the file)
2. Key password (to access the specific key)

If both work, you'll see your key details. Use these exact passwords in `keystore.properties`.

### Step 3: Build Your Release APK

After updating the passwords, try building again:

```bash
./gradlew assembleRelease
```

Or in Android Studio: **Build → Generate Signed Bundle / APK**

## Common Issues

### Issue 1: "Cannot recover key"

**Cause:** Wrong key password (not the keystore password)  
**Fix:** Make sure `keyPassword` is the password for the specific key, not the keystore

### Issue 2: "Keystore was tampered with or password was incorrect"

**Cause:** Wrong keystore password  
**Fix:** Make sure `storePassword` is correct

### Issue 3: Forgot your passwords

If you forgot your passwords, you unfortunately cannot recover them. You'll need to:

1. Create a new keystore
2. Generate a new key
3. This will require uploading a new app version with a different signature

**Note:** If this app is already published on Google Play, contact Google Play support before
creating a new keystore.

## Security Notes

- The `keystore.properties` file is **git-ignored** to keep your passwords safe
- Never commit passwords to version control
- Use `keystore.properties.template` as a reference for team members
- Each developer needs their own copy of `keystore.properties` with the correct values

## File Structure

```
project/
├── keystore.properties          # Your actual credentials (git-ignored)
├── keystore.properties.template # Template to show format (safe to commit)
└── app/build.gradle            # References keystore.properties
```

## Keystore Path Note

Your keystore path has a space in the directory name:

```
/Users/douglasmaciel/android-keys/Facil cep e endereço/facil_key.jks
```

This is fine for the properties file, but if you ever need to use it in terminal commands, remember
to quote it:

```bash
"/Users/douglasmaciel/android-keys/Facil cep e endereço/facil_key.jks"
```
