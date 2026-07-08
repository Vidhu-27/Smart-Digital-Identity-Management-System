# Smart Digital Identity Management System

> A research-grade decentralized identity verification platform built in Java, featuring cryptographic document integrity, behavioral trust scoring, and blockchain-simulated audit ledgers.

---

## Overview

This system provides a complete identity lifecycle management solution where users can progressively build a verifiable digital identity profile through document submissions. Administrators review submissions through a secure dual-tab console with full audit history, native document viewing, and tamper detection capabilities.

---

## Features

### Security & Cryptography
- **SHA-256 Password Hashing** — No plaintext passwords are ever stored
- **Document Fingerprinting** — Every uploaded file is SHA-256 hashed at submission time
- **Tamper Detection** — Hash is recomputed at admin review time; any file modification is automatically flagged as `TAMPERED`
- **Blockchain-Simulated Ledger** — Each approved identity is chained using hash linkage, ensuring an immutable approval history

### Identity Lifecycle
| State | Trigger |
|---|---|
| `UNINITIALIZED` | New user, no documents submitted |
| `PENDING` | Document uploaded, awaiting admin review |
| `APPROVED` | Admin verified the submission |
| `REJECTED` | Admin rejected the submission |
| `TAMPERED` | File was modified after upload |

- Users can **stack supplementary documents** after approval to increase their Trust Score
- `REJECTED` and `TAMPERED` users are redirected to a re-submission workflow

### Behavioral Trust Score Engine
| Action | Score Change |
|---|---|
| Identity Approved | +10 |
| Identity Rejected | -5 |
| Tampered Document | -20 |
| Admin Manual Override | ± Custom |

### User Features
- Context-aware upload dialog (first-time vs returning user)
- **Drag & Drop** file upload or native file browser
- Personal vault history window with native file opener
- QR code identity proof (full document ledger encoded)
- Document expiry alerts on login (30-day threshold)

### Admin Features
- Dual-tab dashboard: **Active Queue** (pending only) + **Global History Ledger** (all users)
- Native document viewer via OS (`java.awt.Desktop`)
- Manual trust score adjustment
- Tamper detection triggers during verification

---

## Tech Stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| UI Framework | Java Swing + FlatDarkLaf |
| Database | SQLite (via JDBC) |
| QR Generation | ZXing (Zebra Crossing) |
| Hashing | Java `MessageDigest` (SHA-256) |
| Build | Custom `build.bat` |

---

## Project Structure

```
Project/
├── src/
│   ├── application/
│   │   ├── Main.java                  # Entry point, FlatLaf init
│   │   └── SystemTestRunner.java      # Automated test suite
│   ├── database/
│   │   ├── DatabaseHelper.java        # SQLite schema init
│   │   ├── UserDAO.java               # User CRUD + trust score
│   │   ├── IdentityDAO.java           # Identity CRUD + history queries
│   │   ├── BlockchainManager.java     # Simulated blockchain ledger
│   │   └── VerificationService.java   # Tamper detection + approval logic
│   ├── models/
│   │   ├── User.java                  # User POJO
│   │   └── Identity.java              # Identity POJO (with docName, docExpiry)
│   ├── ui/
│   │   ├── LoginFrame.java            # Login & registration screen
│   │   ├── UserDashboard.java         # User portal (Trust Score + status cards)
│   │   ├── AdminDashboard.java        # Admin dual-tab console
│   │   ├── UploadDialog.java          # Context-aware pop-up upload with drag & drop
│   │   └── UserVaultHistory.java      # Personal document history viewer
│   └── utils/
│       ├── HashUtils.java             # SHA-256 file + string hashing
│       ├── QRUtils.java               # ZXing QR code generator
│       └── Session.java               # Active user session management
├── lib/
│   ├── sqlite-jdbc-3.45.1.0.jar
│   ├── flatlaf-3.5.2.jar
│   ├── core-3.5.1.jar
│   └── javase-3.5.1.jar
├── db/
│   └── identity_system.db             # Auto-created on first run
├── uploaded_docs/                     # Document vault (auto-created)
├── build.bat                          # Compile all source files
├── run.bat                            # Launch the application
├── test.bat                           # Run automated test suite
└── reset.bat                          # Factory reset (wipe DB + vault)
```

---

## Getting Started

### Prerequisites
- Java 21 or higher installed
- All `.jar` dependencies present in `lib/`

### Run the Application
```bat
run.bat
```

### Build from Source
```bat
build.bat
```

### Run Automated Tests
```bat
test.bat
```

### Factory Reset (Clean Slate)
```bat
reset.bat
```
> ⚠️ This permanently deletes the database and all uploaded documents.

---

## Default Credentials

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| User | Register via UI | User-defined |

---

## Demo Walkthrough

1. **Register** a new user account
2. **Login** → Click **INITIALIZE BASELINE VAULT**
3. In the upload dialog: enter your name, DOB, address, document name and expiry
4. **Drag and drop** a file (or click to browse) → Submit
5. **Logout** → Login as `admin` / `admin123`
6. In **Active Queue** tab → select the pending submission → click **Open Document Natively**
7. Click **Approve Identity** → Trust Score updates to +10
8. **Logout** → Login as user → notice Trust Score is now 10 and status is APPROVED
9. Click **STACK EVIDENCE (+10 TRUST)** → Upload dialog now hides your baseline fields
10. Click **GENERATE QR PROOF** → Scan QR to see full identity ledger

### Tamper Detection Demo
1. Navigate to `uploaded_docs/` in File Explorer
2. Open any uploaded file and modify the content → Save
3. Login as admin → Select the submission → Click **Approve**
4. System flags it as `TAMPERED` with a security alert

---

## Database Schema

### `users` table
| Column | Type | Description |
|---|---|---|
| id | INTEGER | Primary key |
| username | TEXT | Unique login |
| password | TEXT | SHA-256 hashed |
| trust_score | INTEGER | Behavioral score |
| role | TEXT | `user` or `admin` |

### `identities` table
| Column | Type | Description |
|---|---|---|
| id | INTEGER | Primary key |
| user_id | INTEGER | FK → users.id |
| full_name | TEXT | Holder name |
| dob | TEXT | Date of birth |
| address | TEXT | Permanent address |
| document_path | TEXT | Vault file path |
| document_hash | TEXT | SHA-256 fingerprint |
| verification_status | TEXT | PENDING/APPROVED/REJECTED/TAMPERED |
| doc_name | TEXT | Document type (e.g. Passport) |
| doc_expiry | TEXT | Expiry date (YYYY-MM-DD) |

---

## Innovation Highlights

1. **Behavioral Trust Scoring** — Dynamic credibility metric that evolves based on admin decisions and user behavior
2. **SHA-256 Tamper Detection** — Detects post-upload file modifications at review time automatically
3. **Stackable Identity Lifecycle** — Users progressively build identity trust through multiple document submissions
4. **Context-Aware Upload Forms** — UI adapts based on Trust Score; returning users skip redundant fields
5. **Blockchain-Simulated Audit Chain** — Approved identity hashes are immutably chained
6. **QR Decentralized Identity Proof** — Full ledger encoded as a portable, offline-verifiable QR

---

## Future Scope

- Real blockchain integration (Hyperledger Fabric / Ethereum Web3j)
- OCR-based automatic document field extraction (Tesseract)
- REST API layer for third-party KYC integration (Spring Boot)
- Biometric login support
- Email/SMS notifications for verification events
- Cloud deployment with PostgreSQL backend

---

## Current Weak Points & What To Work On First

### 1) Security Hardening (Highest Priority)
- **Password storage uses unsalted SHA-256** (`HashUtils`) which is vulnerable to offline cracking.
  - **Work on:** migrate to salted adaptive hashing (Argon2id/bcrypt/PBKDF2), add gradual re-hash on login.
- **Default admin credential is hardcoded** (`admin/admin123`) and seeded automatically.
  - **Work on:** force password change at first admin login; read seed secret from environment for non-demo setups.
- **Share token replay risk** (`ShareTokenDAO.verifyToken`) because token is validated but not marked as used.
  - **Work on:** atomically mark token as `used=1` after successful verification; add one-time-use guarantee.

### 2) Quality & Correctness
- **Automated test runner currently fails in baseline flow** because new users are `PENDING` until admin activation.
  - **Work on:** align `SystemTestRunner` with account-approval lifecycle (activate test user before login step).
- **Risk submission counter logic is fragile** (`IdentityDAO.recentSubmissionCount` uses string timestamps and contains dead SQL path).
  - **Work on:** simplify query logic, store timestamps in robust format, and add dedicated tests for rapid-fire detection.

### 3) Data & Audit Reliability
- **Schema constraints are minimal** (status/category values are free text, few guardrails).
  - **Work on:** add DB constraints/checks and indexes for `verification_status`, `account_status`, `doc_uid`, and token expiry lookups.
- **Error handling is mostly `printStackTrace()`** across DAO/util classes.
  - **Work on:** centralized structured logging with user-safe error messages and internal diagnostics.

### 4) Product Robustness
- **Upload validation is limited** (no clear file type/size restrictions for submissions).
  - **Work on:** add allowlist-based MIME/type checks and max size limits before copy/hash.
- **Desktop-native file opening trusts DB path values** in admin/user viewers.
  - **Work on:** enforce vault-root path validation before opening files.

### Suggested Implementation Order (Practical)
1. Password hashing migration + admin credential hardening  
2. Share token one-time-use fix + tests  
3. Fix failing system test lifecycle mismatch  
4. Tighten upload/file-open validation  
5. Add DB constraints/indexes and structured logging  

---

## Authors

| Name | Programme | Institution |
|---|---|---|
| Vidhu Preman | BTech CSE Core | MIT World Peace University, Pune |
| Amal Sajeev | BTech CSE Core | MIT World Peace University, Pune |
| Dheer Ramnani | BTech CSE Core | MIT World Peace University, Pune |
| Hussein Ebrahim | BTech CSE Core | MIT World Peace University, Pune |

---

## License

This project was developed for academic research purposes at MIT World Peace University, Pune.
