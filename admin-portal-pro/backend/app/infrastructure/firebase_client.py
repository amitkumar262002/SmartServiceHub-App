import firebase_admin
from firebase_admin import credentials, firestore, auth, db
import os
import logging

class FirebaseClient:
    _instance = None
    
    def __init__(self, credentials_path, database_url):
        self.db_fs = None
        self.auth = None
        self.db_rt = None
        self.initialized = False
        
        if not firebase_admin._apps:
            if os.path.exists(credentials_path):
                try:
                    cred = credentials.Certificate(credentials_path)
                    firebase_admin.initialize_app(cred, {
                        'databaseURL': database_url
                    })
                    self.db_fs = firestore.client()
                    self.auth = auth
                    self.db_rt = db
                    self.initialized = True
                    print(f"Firebase Admin initialized with {credentials_path}")
                except Exception as e:
                    print(f"Failed to initialize Firebase Admin: {e}")
            else:
                print(f"Firebase credentials not found at {credentials_path}. Running in mock mode.")
        
    @classmethod
    def get_instance(cls):
        if cls._instance is None:
            credentials_path = os.environ.get('FIREBASE_CREDENTIALS_PATH', 'serviceAccountKey.json')
            database_url = os.environ.get('FIREBASE_DATABASE_URL')
            cls._instance = cls(credentials_path, database_url)
        return cls._instance

firebase_client = FirebaseClient.get_instance()
