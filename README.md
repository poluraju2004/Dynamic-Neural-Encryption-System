# DyNES Java 3.0

DyNES is a Java Swing desktop application with a black/neon-green cybersecurity interface. It retains the original educational Feistel modes and adds authenticated AES-256-GCM file encryption.

## Requirements

- Java Development Kit (JDK) 21 or later
- Apache Maven 3.9 or later (for the Maven build)
- Windows, macOS, or Linux desktop with a graphical environment

No third-party runtime libraries are required. The encryption features use Java's standard cryptography APIs.

## Open and run

1. Extract the `DyNES-Java` folder.
2. Open that folder in VS Code or Eclipse.
3. Confirm Java 21 is selected.
4. Open a terminal in the folder containing `pom.xml`.
5. Build and launch:

```bash
mvn clean package
java -jar target/DyNES-Java-3.0.0.jar
```

You can also launch from your IDE by running `src/main/java/com/dynes/Main.java`.

### Windows quick launch

Double-click `run-dynes.bat`. It builds the project with Maven and launches the application.

## How to encrypt a file

1. Choose AES-256-GCM (recommended) in **ENCRYPTION ENGINE**.
2. Browse for a file or drag a file onto the target-file field.
3. Enter a password and repeat it in the confirmation field.
4. Press **ENCRYPT FILE**.
5. Choose where to save the encrypted output.
6. Keep the password safe. DyNES does not store it or provide password recovery.

AES-GCM encrypted files use the `.dynes` extension by default. The file contains a format header, a random salt, a random nonce, and authenticated ciphertext. The password is processed with PBKDF2-HMAC-SHA256 (310,000 iterations) to derive an AES-256 key.

## How to decrypt a file

1. Select **AES-256-GCM (recommended)**.
2. Select the `.dynes` file.
3. Enter the exact password used to encrypt it. Confirmation is not needed for decryption.
4. Press **DECRYPT FILE** and choose an output location.

AES-GCM verifies authenticity during decryption. A wrong password or modified encrypted file fails authentication; DyNES does not leave the failed plaintext output in place.

## Other features

- Animated Matrix rain and scanner line
- Animated neural-network visualization
- Neon hover buttons and pulsing system status
- Password show/hide and strength indicator
- Password confirmation on encryption
- Live progress percentage, elapsed time, and processing speed
- Cancel operation button
- Drag-and-drop file selection
- SHA-256 hash of completed output
- Local operation history (metadata only; no passwords or file contents)

The history file is stored at:

- Windows: `%USERPROFILE%\\.dynes\\history.log`
- macOS/Linux: `~/.dynes/history.log`

## Legacy educational modes

`BITWISE_STD` and `CHAOS_LOGISTIC` preserve the original DyNES Feistel implementation and rounds setting for learning and compatibility. These modes are **not secure modern file encryption**: they do not provide authenticated encryption, use a weak password-to-key derivation scheme, and should not be used for sensitive or valuable data. Use AES-256-GCM for new files.

Files encrypted with the old Python/Java Feistel version must be decrypted using the same legacy engine, password, and round count. AES-GCM files are a separate format and cannot be decrypted by the legacy modes.

## Important notes

- If you lose the password for an AES-GCM file, the contents cannot be recovered by DyNES.
- Keep a backup of important original files before encrypting.
- The application never records passwords in its history log.
- SHA-256 displayed after an operation is a checksum of the produced file; it is not a substitute for AES-GCM authentication.
