# Walkthrough - Optimized Database Copy (iOS & Android)

I have implemented an optimized database copy mechanism for both iOS and Android that uses a SHA-256 sentinel file to detect updates in the bundled database resource.

## Changes Made

### 1. Hash-Based Update Detection
- **iOS**: Uses the native `platform.CoreCrypto.CC_SHA256` API via a `ByteArray.sha256()` extension.
- **Android**: Uses `java.security.MessageDigest` for the same hashing logic.
- On every launch, the app calculates the SHA-256 hash of the `sntdb.db` resource bundled in `composeResources`.

### 2. Sentinel File Logic
- A sentinel file (`sntdb.db.sha256`) is stored in the app's database directory on both platforms.
- The app compares the current resource hash with the hash stored in this file.
- **Copy is skipped** if the hashes match and the database file exists.
- **Update occurs** only if the hashes differ or the database file is missing.

### 3. Improved Lifecycle & Logging
- Both platforms now provide detailed logs in their respective console (NSLog for iOS, Logcat for Android):
    - `[Database] Database is up to date (SHA-256: ...). Skipping copy.`
    - `[Database] Update required. (Current: ..., New: ...)`
- Standardized the deletion of auxiliary SQLite files (`-journal`, `-wal`, `-shm`) to occur only during an actual update.

## Verification

### Build & Syntax
- **iOS**: Successfully compiled for iOS ARM64.
- **Android**: Successfully passed semantic analysis (no syntax or reference errors).

### Performance Benefit
- This approach avoids unnecessary disk writes on every app start, which improves startup performance and reduces flash memory wear.
- It guarantees that any update to the database file in your source code will be automatically deployed to the device on the next run.

> [!TIP]
> You can verify the logic by watching the logs. After the first run (Update required), subsequent runs should show "Skipping copy" until you modify the `sntdb.db` file in your project.
