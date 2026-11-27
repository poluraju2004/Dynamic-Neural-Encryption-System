# 🔐 DyNES – Dynamic Neural Encryption System

### Where Intelligence Meets Encryption

**DyNES** is a Java-based desktop file encryption and decryption application designed with a futuristic cybersecurity interface. It combines custom educational encryption algorithms, modern authenticated encryption, and animated visual effects.

---

## 📌 1. Project Overview

DyNES (Dynamic Neural Encryption System) is designed to demonstrate file encryption and decryption through a user-friendly desktop application.

The application provides multiple encryption modes, password-based key generation, file processing, and a Matrix-inspired graphical interface.

Its objective is to explore cryptographic concepts while providing an interactive cybersecurity experience.

## ✨ 2. Features

### 🔒 Encryption and Decryption
- AES-256-GCM authenticated encryption.
- Custom Standard DyNES encryption algorithm.
- Custom Chaos DyNES encryption algorithm.
- Password-based encryption.
- File encryption and decryption.
- File integrity and authentication verification.

### 🎨 Advanced Graphical Interface
- Black and neon-green cybersecurity theme.
- Matrix digital-rain animation.
- Animated scanning effects.
- Neon glowing buttons.
- Neural-network-inspired visualization.
- Interactive desktop interface.

### 🛡️ Password Security
- Password input field.
- Show/hide password functionality.
- Password strength indicator.
- Password-based key derivation.
- Wrong-password detection.

### ⚡ Additional Functionality
- Live encryption progress.
- Background file processing.
- File selection and drag-and-drop support.
- Operation history.
- Activity logs.
- Success and error notifications.

---

## 🧰 3. Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Main programming language |
| Java Swing | Desktop graphical interface |
| Java AWT | Graphics, rendering and animations |
| Apache Maven | Dependency and build management |
| Java Cryptography Architecture (JCA) | Cryptographic APIs |
| AES-256-GCM | Authenticated encryption |
| SHA-256 | Cryptographic hashing |
| PBKDF2 | Password-based key derivation |
| Java I/O | File reading and writing |
| SwingWorker | Background processing |

### Development Tools
- Visual Studio Code
- Eclipse IDE
- Apache Maven
- JDK 21

---

## 🔐 4. Encryption Algorithms

### 4.1 AES-256-GCM

AES-256-GCM is the recommended encryption mode for protecting important files.

Features:
- 256-bit encryption key.
- Authenticated encryption.
- Data integrity verification.
- Detection of unauthorized modifications.

### 4.2 Standard DyNES

The Standard DyNES algorithm uses a custom Feistel network structure.

Features:
- 64-bit block processing.
- 32-bit left and right halves.
- Multiple encryption rounds.
- Password-derived round keys.

### 4.3 Chaos DyNES

Chaos DyNES uses a logistic-map-based mathematical transformation as part of its custom Feistel round function.

Features:
- Chaos-based mathematical transformation.
- Iterative logistic-map calculation.
- Configurable encryption rounds.

### 4.4 SHA-256

SHA-256 generates cryptographic hashes for file integrity verification.

### 4.5 PBKDF2

PBKDF2 derives encryption keys from user passwords using a configurable iteration count and salt.

> **Security note:** Standard DyNES and Chaos DyNES are experimental educational algorithms, not independently reviewed cryptographic standards. Use AES-256-GCM for sensitive data.

---

## 🏗️ 5. System Architecture

```text
                 DyNES Application
                         |
                         v
                  Graphical Interface
                     Java Swing
                         |
             +-----------+-----------+
             |           |           |
             v           v           v
          Password    File Input   Animation
          Manager     / Output     System
             |
             v
          Key Derivation
             |
             v
        Encryption Engine
             |
       +-----+------+
       |            |
       v            v
    AES-GCM     Custom DyNES
                    |
              +-----+-----+
              |           |
              v           v
           Standard     Chaos
           Feistel      Feistel
              |           |
              +-----+-----+
                    |
                    v
              Encrypted File
```

---

## 📁 6. Project Structure

```text
DyNES-Java/
│
├── pom.xml
├── README.md
├── run-dynes.bat
├── run-dynes.sh
│
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── dynes/
│                   │
│                   ├── Main.java
│                   │
│                   ├── cipher/
│                   │   ├── DynesCipher.java
│                   │   └── AesGcmFileCipher.java
│                   │
│                   ├── engines/
│                   │   └── CryptoEngine.java
│                   │
│                   ├── key_manager/
│                   │   └── KeyManager.java
│                   │
│                   ├── utils/
│                   │   ├── Padding.java
│                   │   └── OperationHistory.java
│                   │
│                   └── gui/
│                       ├── DynesApp.java
│                       ├── MatrixRainPanel.java
│                       └── NeonButton.java
│
└── target/
    └── DyNES-Java-3.0.0.jar
```

---

## ⚙️ 7. System Requirements

- Operating System: Windows 10/11, Linux or macOS.
- Java JDK: Version 21 or newer.
- Apache Maven: Version 3.9 or newer for source builds.
- RAM: 4 GB recommended.
- Disk space: Depends on application and encrypted files.

---

## 🚀 8. Installation and Setup

### Step 1: Install Java

Install JDK 21 or newer.

Verify the installation:

```bash
java -version
javac -version
```

### Step 2: Install Apache Maven

Install Apache Maven 3.9 or newer.

Verify:

```bash
mvn -version
```

### Step 3: Extract the Project

Extract the downloaded DyNES project ZIP.

Open the `DyNES-Java` directory in VS Code, Eclipse, or IntelliJ IDEA.

---

## ▶️ 9. Running the Application

### Method 1: Run the Executable JAR

Open the terminal in the folder containing the JAR file.

Execute:

```bash
java -jar DyNES-Java-3.0.0.jar
```

### Method 2: Run Through Maven

Open a terminal in the project root directory.

Compile:

```bash
mvn clean compile
```

Build the application:

```bash
mvn clean package
```

Run:

```bash
java -jar target/DyNES-Java-3.0.0.jar
```

### Method 3: Run Through an IDE

1. Open the project in VS Code or Eclipse.
2. Locate `Main.java`.
3. Open the file.
4. Click the Run button.

---

## 🔑 10. How to Encrypt a File

1. Launch the DyNES application.
2. Select a file using the Browse button or drag-and-drop.
3. Enter your password in the password field.
4. Select an encryption algorithm.
5. Choose AES-256-GCM for secure file protection.
6. Click the ENCRYPT button.
7. Select the destination for the encrypted file.
8. Wait until encryption is completed.

The encrypted file will be saved in your selected location.

## 🔓 11. How to Decrypt a File

1. Launch DyNES.
2. Select the encrypted file.
3. Enter the original encryption password.
4. Select the same algorithm used during encryption.
5. Click DECRYPT.
6. Select the output location.
7. Wait for decryption to complete.

**Important:** AES-256-GCM decryption requires the correct password and an unmodified authenticated encrypted file.

---

## 🧪 12. Testing

Recommended test cases:

| Test Case | Expected Result |
|---|---|
| Encrypt a text file | Encrypted file generated |
| Decrypt with correct password | Original file recovered |
| Decrypt with incorrect password | Authentication failure |
| Modify encrypted file | Integrity verification failure |
| Encrypt an empty file | Successful encryption |
| Encrypt a large file | Successful processing |
| Standard mode round trip | Original file recovered |
| Chaos mode round trip | Original file recovered |

Always test with sample files before encrypting important documents.

---

## 🔐 13. Security Considerations

- Use AES-256-GCM for sensitive information.
- Choose a strong and unique password.
- Never share your encryption password.
- Keep backups of original files.
- Do not modify encrypted files.
- Remember that forgotten passwords cannot be recovered.
- Use unique nonces for every AES-GCM encryption operation.
- Protect encryption metadata and authenticate it where appropriate.

---

## 🔮 14. Future Enhancements

Possible future improvements include:

- Multiple-file encryption.
- Folder encryption.
- Advanced key management.
- More detailed encryption reports.
- Improved security monitoring.
- Cross-platform installers.
- Enhanced visualization and animation.
- Additional cryptographic modes.

---

## 👨‍💻 15. Project Information

| Detail | Information |
|---|---|
| Project Name | DyNES |
| Full Name | Dynamic Neural Encryption System |
| Version | 3.0 |
| Programming Language | Java |
| Java Version | 21 |
| GUI Framework | Java Swing |
| Build Tool | Apache Maven |
| Project Type | Desktop Application |
| Application Domain | Cybersecurity and Cryptography |

---

## 📜 16. Disclaimer

DyNES is an educational and experimental software project intended to demonstrate cryptographic concepts and desktop application development.

AES-256-GCM is the recommended mode for real-world file protection, subject to correct implementation and secure password handling.

The custom Standard and Chaos algorithms are educational experiments and should not be considered secure replacements for established cryptographic standards.

---

### 🔐 DyNES – Dynamic Neural Encryption System

**Where Intelligence Meets Encryption.**
