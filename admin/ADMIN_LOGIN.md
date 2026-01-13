# 🔐 Admin Panel Login Credentials

## Default Admin Account

### Email:
```
admin@smartservicehub.com
```

### Password:
```
Admin@123
```

## Login Instructions

1. Open the Admin app
2. Enter the email: `admin@smartservicehub.com`
3. Enter the password: `Admin@123`
4. Click "Login"

## Important Notes

⚠️ **Security Notice:**
- These are **hardcoded credentials** for testing purposes only
- **DO NOT use in production**
- For production, create a proper admin account in Firebase Authentication
- Set the user's role to "admin" in Firestore

## Creating Production Admin Account

### Step 1: Create User in Firebase Authentication
1. Go to Firebase Console → Authentication
2. Click "Add User"
3. Enter admin email and password
4. Copy the User UID

### Step 2: Set Admin Role in Firestore
1. Go to Firebase Console → Firestore Database
2. Navigate to `users` collection
3. Create/Update document with the User UID
4. Add field: `role` = `"admin"`

### Step 3: Remove Hardcoded Credentials
1. Open `AdminAuthViewModel.kt`
2. Remove the hardcoded credential check (lines 76-86)
3. Keep only Firebase authentication

## Security Best Practices

✅ **Do:**
- Use strong passwords (min 8 characters, mix of letters, numbers, symbols)
- Enable 2FA in Firebase Console
- Regularly rotate admin passwords
- Monitor admin access logs

❌ **Don't:**
- Share admin credentials
- Use hardcoded credentials in production
- Store passwords in plain text
- Use weak passwords

## Troubleshooting

### "Access denied. Admin privileges required"
- Check if user role is set to "admin" in Firestore
- Verify the user document exists in `users` collection

### "Invalid email or password"
- Check if credentials are correct
- Verify Firebase Authentication is enabled
- Check network connection

### "Failed to verify admin privileges"
- Check Firestore rules allow reading user documents
- Verify internet connection
- Check Firebase project configuration

---

**Current Setup:** Hardcoded credentials (Testing only)  
**Recommended:** Firebase Authentication with role-based access  
**Status:** ✅ Ready for testing
