# 🔥 Firebase Admin Setup - Step by Step Guide

## 📋 Complete Setup Process

### Step 1: Firebase Console mein Admin User Create Karein

#### 1.1 Firebase Console Open Karein
1. Browser mein jao: https://console.firebase.google.com/
2. Apna project select karein: **SmartServiceHub**

#### 1.2 Authentication Section
1. Left sidebar mein **"Authentication"** par click karein
2. Top mein **"Users"** tab par click karein
3. **"Add user"** button par click karein

#### 1.3 Admin User Details Enter Karein
```
Email: admin@smartservicehub.com
Password: Admin@123456  (ya koi bhi strong password)
```
4. **"Add user"** button click karein
5. **User UID copy kar lein** (ye important hai!) - Example: `xYz123AbC456...`

---

### Step 2: Firestore mein Admin Role Set Karein

#### 2.1 Firestore Database Open Karein
1. Left sidebar mein **"Firestore Database"** par click karein
2. Agar database nahi bana hai, to **"Create database"** click karein
   - **Production mode** select karein
   - Location: **asia-south1** (India)
   - **Enable** click karein

#### 2.2 Users Collection Create/Update Karein
1. **"Start collection"** click karein (ya existing collection select karein)
2. Collection ID enter karein: `users`
3. **Next** click karein

#### 2.3 Admin User Document Create Karein
**Document ID:** (Step 1.3 se copy kiya hua User UID paste karein)

**Fields add karein:**
```
Field 1:
  Field name: email
  Type: string
  Value: admin@smartservicehub.com

Field 2:
  Field name: name
  Type: string
  Value: Admin User

Field 3:
  Field name: role
  Type: string
  Value: admin

Field 4:
  Field name: phone
  Type: string
  Value: +919876543210

Field 5:
  Field name: createdAt
  Type: timestamp
  Value: (current timestamp - auto select)

Field 6:
  Field name: isEmailVerified
  Type: boolean
  Value: true

Field 7:
  Field name: isActive
  Type: boolean
  Value: true
```

4. **Save** button click karein

---

### Step 3: Firestore Security Rules Update Karein (Optional but Recommended)

#### 3.1 Rules Tab Open Karein
1. Firestore Database mein **"Rules"** tab par click karein

#### 3.2 Rules Update Karein
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Users collection
    match /users/{userId} {
      // Allow users to read their own data
      allow read: if request.auth != null && request.auth.uid == userId;
      
      // Allow admins to read all users
      allow read: if request.auth != null && 
                     get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'admin';
      
      // Allow users to update their own data (except role)
      allow update: if request.auth != null && 
                       request.auth.uid == userId && 
                       !request.resource.data.diff(resource.data).affectedKeys().hasAny(['role']);
      
      // Only admins can create users
      allow create: if request.auth != null && 
                       get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'admin';
      
      // Only admins can delete users
      allow delete: if request.auth != null && 
                       get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'admin';
    }
    
    // Allow admins to access all collections
    match /{document=**} {
      allow read, write: if request.auth != null && 
                            get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'admin';
    }
  }
}
```

3. **Publish** button click karein

---

### Step 4: Hardcoded Credentials Remove Karein

#### 4.1 AdminAuthViewModel.kt Open Karein
File location: `admin/src/main/java/com/smartservicehub/admin/viewmodel/AdminAuthViewModel.kt`

#### 4.2 Hardcoded Check Remove Karein
**Lines 76-86 ko delete karein:**
```kotlin
// DELETE THESE LINES:
// Hardcoded admin credentials for testing
// TODO: Remove in production and use Firebase Authentication
if (email == "admin@smartservicehub.com" && password == "Admin@123") {
    _uiState.value = _uiState.value.copy(
        isLoading = false,
        isLoggedIn = true
    )
    return@launch
}
```

#### 4.3 Final Code Should Look Like:
```kotlin
fun login(email: String, password: String) {
    if (email.isBlank() || password.isBlank()) {
        _uiState.value = _uiState.value.copy(error = "Email and password cannot be empty")
        return
    }

    viewModelScope.launch {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        try {
            auth.signInWithEmailAndPassword(email, password).await()
            
            // Check if user is admin
            val currentUser = auth.currentUser
            if (currentUser != null) {
                val userResult = userRepository.getUser(currentUser.uid)
                // ... rest of the code
            }
        } catch (e: Exception) {
            // ... error handling
        }
    }
}
```

---

## ✅ Verification Steps

### Test Admin Login:
1. Admin app run karein
2. Email enter karein: `admin@smartservicehub.com`
3. Password enter karein: (jo Firebase mein set kiya tha)
4. Login button click karein
5. Successfully login hona chahiye!

### Troubleshooting:

#### ❌ "Access denied. Admin privileges required"
**Solution:**
- Firestore mein check karein ki user document mein `role: "admin"` hai
- User UID Firebase Authentication aur Firestore mein same hai

#### ❌ "Invalid email or password"
**Solution:**
- Firebase Authentication mein user create hua hai ya nahi check karein
- Email aur password sahi enter kiye hain

#### ❌ "Failed to verify admin privileges"
**Solution:**
- Firestore rules check karein
- Internet connection check karein
- Firebase project properly configured hai

---

## 🎯 Quick Reference

### Firebase Console URLs:
- **Main Console:** https://console.firebase.google.com/
- **Authentication:** https://console.firebase.google.com/project/YOUR_PROJECT/authentication/users
- **Firestore:** https://console.firebase.google.com/project/YOUR_PROJECT/firestore

### Admin Credentials Structure in Firestore:
```json
{
  "users": {
    "USER_UID_HERE": {
      "email": "admin@smartservicehub.com",
      "name": "Admin User",
      "role": "admin",
      "phone": "+919876543210",
      "createdAt": "timestamp",
      "isEmailVerified": true,
      "isActive": true
    }
  }
}
```

---

## 📝 Summary Checklist

- [ ] Firebase Console mein admin user create kiya
- [ ] User UID copy kiya
- [ ] Firestore mein `users` collection banaya
- [ ] Admin user document create kiya with `role: "admin"`
- [ ] Firestore rules update kiye (optional)
- [ ] Hardcoded credentials remove kiye
- [ ] App test kiya aur successfully login hua

---

**Setup Time:** ~10-15 minutes  
**Difficulty:** Easy  
**Status:** Production-ready ✅
