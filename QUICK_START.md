# ⚡ SmartServiceHub - Quick Start Guide

Follow these steps to get the entire SmartServiceHub ecosystem running on your machine in under 30 minutes.

---

## 📋 Prerequisites
*   **Android Studio** (Latest version)
*   **Node.js** (v18 or higher)
*   **Python** (v3.8 or higher)
*   **Firebase Account** (With Firestore and RTDB enabled)

---

## 🛠️ Step 1: Firebase Configuration
1.  Create a new project in the [Firebase Console](https://console.firebase.google.com/).
2.  Enable **Authentication** (Email/Password & Google).
3.  Enable **Cloud Firestore** and **Realtime Database**.
4.  Download `google-services.json` and place it in:
    *   `app/`
    *   `provider/`
5.  Download Service Account JSON from Project Settings and save as `firebase-adminsdk.json` in `backend/`.

---

## ⚙️ Step 2: Backend Setup
1.  Open terminal in `backend/`.
2.  Install dependencies:
    ```bash
    pip install -r requirements.txt
    ```
3.  Start the server:
    ```bash
    python app.py
    ```
    *Server will start at http://localhost:5000*

---

## 🖥️ Step 3: Admin Portal Setup
1.  Open terminal in `admin-portal-pro/frontend/`.
2.  Install dependencies:
    ```bash
    npm install
    ```
3.  Run the development server:
    ```bash
    npm run dev
    ```
    *Portal will be available at http://localhost:3000*

---

## 📱 Step 4: Android App Setup
1.  Open the root `SmartServiceHub` folder in **Android Studio**.
2.  Wait for Gradle sync to complete.
3.  **Run Customer App**: Select `app` configuration and target an emulator/device.
4.  **Run Provider App**: Select `provider` configuration and target another device.

---

## ✅ Step 5: Verification Checklist
- [ ] Can you log in via the Customer App?
- [ ] Are categories loading from the Backend API?
- [ ] Does the Admin Portal show active user statistics?
- [ ] Can you send a message between a Customer and Provider?

---

## 🆘 Common Issues
*   **Gradle Build Error**: Ensure you have the latest Android SDK and Build Tools installed.
*   **Firebase Connection**: Check if your `google-services.json` is correctly placed and SHA-1 is added to Firebase.
*   **API Not Found**: Ensure the Flask Backend is running before starting the apps.

---
**Need Help?** Check the `INTEGRATION_GUIDE.md` for deep-dive technical details.
