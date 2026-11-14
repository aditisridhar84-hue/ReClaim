# ReClaim • Digital Product Passport & Circular Lifecycle Management

> **Verifiable Hardware Identity • Repair Accountability • Zero-Landfill Circular Lifecycle**  
> Built with **Java 24 • Spring Boot 3.3.5 • MySQL 8.0 • ZXing QR • SHA-256 Hash-Linked Audit Trail**

---

## 📖 Overview

**ReClaim** is a full-stack platform that gives every registered electronic product a QR-linked digital passport. It maintains an immutable, chronological record of warranty, authorized repairs, replaced component provenance, customer dispute resolutions, and responsible circular end-of-life outcomes (*repair/refurbish, donation, component recovery, e-waste recycling, and manufacturer take-back*).

### Core Principle
Lifecycle actions are appended as cryptographic blocks to an immutable SHA-256 chain. Earlier records are never overwritten or deleted. Inconsistent hashes or broken links are automatically detected, providing provable **tamper-evidence**.

---

## 🚀 Key Features

* **📱 Verifiable Digital Product Passport (`/passport.html`)**
  * Hardware identity specs, brand, model, and chassis serial number.
  * Real-time manufacturer warranty countdown gauge.
  * Dynamic ZXing optical QR code generator and downloadable badge.
  * **Privacy Filter (Owner vs. Buyer View):** Automatically masks consumer PII (*name, personal email, shipping address, invoices*) for prospective second-hand buyers while keeping 100% of the repair and component provenance visible.
* **🔗 Tamper-Evident SHA-256 Ledger Visualizer & Attack Simulator**
  * Visual block-by-block hash chain explorer displaying Payload Hash, Previous Block Hash, and Block Current Hash.
  * **"Verify Chain Integrity"**: Executes real-time recalculation of the cryptographic hashes.
  * **"Simulate Tamper Attack"**: Controlled simulation of an unauthorized database alteration, triggering an immediate red alarm flagging the exact corrupted block and broken link.
* **👤 Customer Hardware Garage (`/customer.html`)**
  * Virtual garage of registered devices.
  * **Repair Review & Dispute Resolution Center**: Customers approve repairs or lodge formal disputes without erasing technician logs.
  * **Ownership Transfer Hub**: Generates secure transfer codes to safely transfer passports and warranties to prospective buyers.
  * **"I Don't Want To Sell This Product" Wizard**: Guided 3-step circular lifecycle wizard with live status tracking.
* **🔧 Authorized Repair Centre Portal (`/repair-centre.html`)**
  * Hardware serial / QR scanner lookup.
  * Service event logger with dynamic **Component Replacement Provenance** (*Part Name, Serial Number, Condition: New OEM, Refurbished OEM, or Compatible Third-Party*).
  * Submissions are cryptographically signed and chained to the device ledger.
* **♻️ Circular Partner Portal (`/partner.html`)**
  * Real-time intake pipeline (`SUBMITTED` → `ACCEPTED` → `COLLECTED` → `PROCESSING` → `COMPLETED`).
  * Logistics scheduling and cleanroom intake confirmation.
  * **Component Harvesting Logger**: Salvages valuable reusable semiconductors (*RAM, SSDs, display panels*) for certified spare parts inventory.
  * **Issue Certificate of Circular Outcome**: Generates a verifiable outcome certificate with cryptographic evidence hash.
* **📜 Official Outcome Certificate (`/certificate.html`)**
  * Verifiable, printable certificate for responsible recycling, donation, or refurbishment.
  * Includes unique Certificate ID, partner authorization reference (*R2v3 / e-Stewards*), SHA-256 evidence fingerprint, and harvested component manifest.
* **🛡️ Auditor & Admin Control Room (`/admin.html`)**
  * Hardware registration wizard and Genesis Block (Block #0) minting.
  * Global ledger explorer across all registered products.
  * Accredited partner directory management.

---

## 🛠️ Technology Stack

* **Backend:** Java 24, Spring Boot 3.3.5
* **Persistence & Database:** Spring Data JPA, Hibernate, MySQL 8.0
* **Security & Cryptography:** Spring Security, BCrypt, Java `MessageDigest` (SHA-256)
* **Barcodes & Optical Twins:** ZXing (`core` & `javase` 3.5.3)
* **Frontend:** Responsive HTML5, CSS3 Glassmorphism, Vanilla JavaScript
* **Build Tool:** Apache Maven 3.10.0

---

## ⚡ Quick Start & Local Setup

### Prerequisites
* Java JDK 21 or Java 24 installed
* Apache Maven 3.x installed
* MySQL 8.0 running on `localhost:3306`

### 1. Database Setup
```sql
CREATE DATABASE reclaim_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Update your database credentials in `src/main/resources/application.properties` if needed:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/reclaim_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### 2. Build & Package
```bash
mvn clean package -DskipTests
```

### 3. Run the Application
```bash
java -jar target/reclaim-passport-1.0.0.jar
```

Open your browser at:
👉 **`http://localhost:8080`**

---

## ⏱️ 5-Minute Presentation Demo Guide

Use the persistent **Demo Runner Bar** pinned at the top of every page:

| Time | Step | Portal | Action |
| :--- | :--- | :--- | :--- |
| **0:00–0:40** | **1. Register** | `/admin.html#register` | Register a new device. Point out the minted QR code and Genesis Block (Block #0). |
| **0:40–1:15** | **2. Scan & Passport** | `/passport.html` | Inspect active warranty gauge, ZXing QR code, and toggle **Buyer Mode** to demonstrate PII masking. |
| **1:15–2:00** | **3. Log Repair** | `/repair-centre.html` | Log diagnostic findings and record genuine replacement parts with serial numbers and OEM status. |
| **2:00–2:40** | **4. Confirm / Dispute** | `/customer.html` | Show customer approval workflow and the dispute filed by Sarah Miller for an unauthorized battery. |
| **2:40–3:20** | **5. Tamper & Verify** | `/passport.html#ledger` | Run **Verify Integrity** (green). Click **Simulate Tamper Attack** to trigger the red alarm. Click **Restore Chain** to return to green. |
| **3:20–4:20** | **6. Circular EOL** | `/customer.html#circular` | Choose a circular pathway (*E-Waste Recycling*) and submit a pickup request to EcoCycle. |
| **4:20–5:00** | **7. Certificate** | `/certificate.html` | Inspect the official Certificate of Responsible Recycling with cryptographic evidence hash and harvested components. |

---

## 🏛️ REST API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/products` | Register product and mint Genesis block |
| `GET` | `/api/products/{id}` | Fetch digital product passport (`?buyerMode=true/false`) |
| `GET` | `/api/products/{id}/qr-image` | Generate ZXing QR code PNG image |
| `POST` | `/api/products/{id}/repairs` | Log repair event with replacement parts |
| `POST` | `/api/repairs/{id}/confirm` | Customer confirms and approves repair |
| `POST` | `/api/repairs/{id}/disputes` | Customer raises dispute on repair |
| `GET` | `/api/products/{id}/verify` | Recalculate and verify SHA-256 ledger integrity |
| `POST` | `/api/products/{id}/tamper` | Simulate controlled database tampering |
| `POST` | `/api/products/{id}/restore` | Restore tampered block back to original payload |
| `POST` | `/api/products/{id}/lifecycle-requests` | Create circular lifecycle request |
| `PATCH`| `/api/lifecycle-requests/{id}/accept` | Partner accepts and schedules logistics |
| `POST` | `/api/lifecycle-requests/{id}/events` | Record cleanroom milestone & component harvesting |
| `POST` | `/api/lifecycle-requests/{id}/certificate` | Issue official cryptographic outcome certificate |
| `POST` | `/api/demo/reset` | Reset database to pristine showcase state |

---

## 📄 License
This project was developed for academic, demonstration, and research purposes under the MIT License.
