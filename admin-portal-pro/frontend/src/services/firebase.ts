import { initializeApp, getApps, FirebaseApp } from "firebase/app";
import { getAuth, GoogleAuthProvider, Auth } from "firebase/auth";
import { getFirestore, Firestore } from "firebase/firestore";
import { getDatabase, Database } from "firebase/database";

const firebaseConfig = {
    apiKey: "AIzaSyDjSez732ZZST3wUv0LMLm6BoHHmJ7daaw",
    authDomain: "smartservicehub-d6fe6.firebaseapp.com",
    databaseURL: "https://smartservicehub-d6fe6-default-rtdb.firebaseio.com",
    projectId: "smartservicehub-d6fe6",
    storageBucket: "smartservicehub-d6fe6.firebasestorage.app",
    messagingSenderId: "954904583700",
    appId: "1:954904583700:web:0efa67177461dc8ca81101"
};

// Initialize Firebase only once
let app: FirebaseApp;
let auth: Auth;
let db: Firestore;
let rtdb: Database;
let googleProvider: GoogleAuthProvider;

try {
    // Check if Firebase is already initialized
    if (!getApps().length) {
        app = initializeApp(firebaseConfig);
        console.log("✅ Firebase initialized successfully");
    } else {
        app = getApps()[0];
        console.log("✅ Using existing Firebase instance");
    }

    // Initialize services
    auth = getAuth(app);
    db = getFirestore(app);
    rtdb = getDatabase(app);
    googleProvider = new GoogleAuthProvider();

} catch (error) {
    console.error("❌ Firebase initialization error:", error);
    throw error;
}

export { auth, db, rtdb, googleProvider, app };
export default app;
