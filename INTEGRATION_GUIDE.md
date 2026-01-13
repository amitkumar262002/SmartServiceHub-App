# 🔗 SmartServiceHub - Integration Guide

This document outlines how the various components of the SmartServiceHub ecosystem (Customer App, Provider App, Admin Portal, and Backend) communicate and share data.

---

## 🏗️ System Architecture

SmartServiceHub follows a **Distributed Micro-Frontend & API** architecture:

1.  **Frontend Clients**:
    *   **Android Apps**: Kotlin-based, using Jetpack Compose and Hilt.
    *   **Admin Portal**: React-based, using TypeScript and Vite.
2.  **Backend Services**:
    *   **Flask API**: Handles business logic, authentication, and complex queries.
    *   **Firebase**: Directly handles real-time data sync, authentication, and storage.

---

## 🔄 Data Synchronization

The platform uses a hybrid data model:

### 1. **Firebase Realtime Database (RTDB)**
Used for high-frequency, low-latency updates:
*   **Live Order Pulsing**: Real-time status changes for orders.
*   **Provider Tracking**: Live GPS coordinates of active providers.
*   **Chat Messaging**: Low-latency message delivery between users.
*   **Notifications**: Triggering instant alerts on mobile devices.

### 2. **Firebase Firestore**
Used for persistent, structured data:
*   **User Profiles**: Comprehensive data for customers and providers.
*   **Service Catalog**: Hierarchical data for categories and services.
*   **Historical Orders**: Archives of completed and cancelled jobs.
*   **Reviews & Ratings**: Long-term storage of user feedback.

---

## 🛤️ User Journeys & End-to-End Flow

### Journey 1: Customer Books a Service
1.  **Discovery**: Customer browses categories via `app/` and selects a service.
2.  **Request**: App sends a `POST /api/orders/create` request to the Flask Backend.
3.  **Broadcasting**: Backend writes the order to Firebase RTDB under `/active_orders/`.
4.  **Notification**: Providers in the relevant category receive a push notification via FCM.

### Journey 2: Provider Accepts & Completes Job
1.  **Acceptance**: Provider sees the job in `provider/` and taps "Accept".
2.  **State Sync**: App updates RTDB `/active_orders/{id}/status` to `ACCEPTED`.
3.  **Live Tracking**: Provider enables location; coordinates flow to RTDB `/locations/{provider_id}`.
4.  **Completion**: Provider taps "Finish"; Backend processes the transaction and moves data from RTDB to Firestore for archiving.

---

## 🔑 Authentication Flow

SmartServiceHub uses a unified identity system:
1.  **Social Login**: Google Sign-In via Firebase Auth.
2.  **Identity Token**: The client receives a Firebase `idToken`.
3.  **Backend Verification**: The `idToken` is sent to the Flask Backend in the `Authorization: Bearer <token>` header.
4.  **Session Management**: The Backend verifies the token using `firebase-admin` SDK and returns a structured user object.

---

## 🧪 Testing Integration

### Backend API Testing
Use `curl` or Postman to verify endpoints:
```bash
# Get all services
curl http://localhost:5000/api/services

# Verify user auth
curl -H "Authorization: Bearer <token>" http://localhost:5000/api/auth/verify
```

### Real-time Flow Testing
1.  Open **Firebase Console** -> Realtime Database.
2.  Observe the `/orders` node while booking a service in the Customer App.
3.  Changes should reflect instantly across all connected clients.

---

## 📂 Key Integration Files

| Path | Purpose |
| :--- | :--- |
| `shared/src/main/java/.../network/ApiService.kt` | Retrofit definitions for all Backend APIs. |
| `shared/src/main/java/.../firebase/FirebaseManager.kt` | Wrapper for all Firebase RTDB/Firestore operations. |
| `backend/app.py` | Main entry point for the Flask REST API. |
| `admin-portal-pro/frontend/src/store/apiSlice.ts` | RTK Query setup for Admin-Backend communication. |

---

## 🛡️ Security Rules

All data access is governed by `firebase_rules.json` and `realtime_database.rules.json`. These rules ensure that:
*   Users can only read their own orders.
*   Providers can only see orders within their assigned category.
*   Only Admins can perform bulk deletions or analytics queries.

---

**SmartServiceHub Integration Guide**  
*Version 1.2 | January 2026*
