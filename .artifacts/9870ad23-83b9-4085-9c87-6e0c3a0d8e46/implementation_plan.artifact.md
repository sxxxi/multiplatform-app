# Optimized Database Copy on Android

This plan implements the same optimized database copy logic (SHA-256 sentinel) for the Android platform, mirroring the iOS implementation.

## Proposed Changes

### [Component] Database Driver Factory (Android)

#### [MODIFY] [AndroidDatabaseDriverFactory.kt](file:///Users/ydis/akakabe.dev/Android/KotlinMultiplatform/shared/src/androidMain/kotlin/dev/sxxxi/multiplatform/local/AndroidDatabaseDriverFactory.kt)

- **Sentinel Implementation**:
    - Use `java.security.MessageDigest` to calculate the SHA-256 hash of the database bytes.
    - Store the hash in a sentinel file (`sntdb.db.sha256`) located in the same directory as the database.
- **Update Logic**:
    - Compare the hash of the resource with the stored hash.
    - Only perform the deletion and copy if the hashes differ or files are missing.
- **Logging**:
    - Use `android.util.Log` to log status messages:
        - `[Database] Database is up to date. Skipping copy.`
        - `[Database] Update required...`
        - `[Database] Successfully wrote database to...`

## Verification Plan

### Automated Tests
- Build the `shared` module for Android: `./gradlew :shared:assembleDebug`.

### Manual Verification
- Deploy the app to an Android device/emulator.
- Check Logcat for logs tagged with `Database`.
- Verify that the first run performs a copy and subsequent runs skip it unless the resource is updated.
