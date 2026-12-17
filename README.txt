# 🛡️ SafeHer — Smart Personal Safety Android Application

> *"Your safety, always with you."*

**SafeHer** is a modern, Kotlin-based Android personal safety application designed to provide immediate emergency assistance, real-time GPS tracking, and preventive safety tools in critical situations.

---

## ✨ Key Features

### 🚨 Multi-Trigger Emergency SOS
* **One-Tap SOS Alert:** Instant emergency trigger with a 5-second accidental cancel window that sends live GPS coordinates via SMS to all trusted contacts.
* **Shake SOS (Accelerometer Sensor):** Shaking the phone 3 times within 2.5 seconds automatically triggers an emergency SOS alert without needing to unlock or look at the screen.
* **Voice SOS (Hands-Free Speech Recognition):** Continuously listens in the background and triggers an instant SOS upon detecting distress keywords such as **"Help"** or **"Bachao"**.

### 📍 Live Tracking & Journey Mode
* **Live Journey Tracking:** Displays the user's real-time GPS location on an interactive in-app map.
* **Safe Arrival Countdown Timer:** Starts a 15-minute journey timer that runs until the user taps **"I Reached Safely"**—automatically triggering an SOS if the timer expires.

### 🧭 Smart Navigation & Nearby Help
* **Safe Route Finder:** Evaluates routes between current location and destination with a safety score and opens turn-by-turn navigation in Google Maps.
* **Safe Places & Helplines:** One-tap navigation to the nearest **Police Station**, **Hospital**, **Pharmacy**, and **Safe Shelter**, along with direct emergency calls to **Police (15)** and **Rescue (1122)**.

### 🛡️ Preventive Safety & Support Tools
* **Fake Call:** Schedules a realistic incoming call (customizable caller name & number) to help exit uncomfortable situations safely.
* **Safety Timer:** Customizable countdown timer for solo travel with automatic SOS fallback.
* **24/7 AI Safety Assistant:** Interactive assistant offering immediate guidance for night travel, taxi rides, harassment, or being followed.
* **Trusted Contacts & History:** Manage emergency contacts, share live location links with a single tap, and view complete logs of past SOS alerts and journeys.

---

## 🛠️ Tech Stack

* **Language:** Kotlin
* **Architecture:** Single-Activity (`MainActivity`) with Modular Fragments & Bottom Navigation
* **UI/UX:** XML Layouts, Material Design Components, Custom Purple-to-Pink Gradient Theme
* **Sensors & APIs:**
  * Android `SensorManager` (`TYPE_ACCELEROMETER`) for Shake Detection
  * Android `SpeechRecognizer` for Hands-Free Voice SOS
  * `LocationManager` & Google Maps Integration for Real-Time GPS Tracking
  * `CountDownTimer` & `SharedPreferences` for Journey Mode and Local Storage

---

## 🚀 How to Run the Project

1. **Clone the Repository:**
   ```bash
   git clone https://github.com
   ```
2. **Open in Android Studio:**
   * Launch Android Studio and select **Open** -> choose the cloned project folder.
3. **Sync Gradle:**
   * Wait for Gradle sync to complete (`compileSdk = 34`, `minSdk = 24`).
4. **Run on Device:**
   * Connect an Android device (recommended for testing Shake & Voice sensors) and click **Run (▶)**.
   * Grant **Location**, **SMS**, and **Microphone** permissions when prompted.

---

## 👩‍💻 Developer

**Hadia Javed**  
GitHub: [@hadia31](https://github.com)
