from flask import Blueprint, jsonify, request
from flask_jwt_extended import create_access_token, create_refresh_token, jwt_required, get_jwt_identity
from ..infrastructure.firebase_client import firebase_client
import firebase_admin.auth as firebase_auth

auth_bp = Blueprint('auth', __name__)

@auth_bp.route('/login', methods=['POST'])
def login():
    data = request.get_json()
    id_token = data.get('idToken')
    
    if not id_token:
        # Fallback for manual login if needed, or error
        return jsonify({"message": "ID Token is required"}), 400
        
    try:
        # Verify Firebase ID Token
        decoded_token = firebase_auth.verify_id_token(id_token)
        uid = decoded_token['uid']
        email = decoded_token.get('email')
        
        # In a real app, you'd check if this user is an admin in your DB
        # For now, let's assume any firebase user with email from a specific list or just one is admin
        # Or check a custom claim in firebase
        
        # For this project, let's just create a JWT for them
        admin_claims = {
            "email": email,
            "uid": uid,
            "role": "admin"
        }
        
        access_token = create_access_token(identity=uid, additional_claims=admin_claims)
        refresh_token = create_refresh_token(identity=uid)
        
        return jsonify({
            "access_token": access_token,
            "refresh_token": refresh_token,
            "user": {
                "uid": uid,
                "email": email,
                "name": decoded_token.get('name', 'Admin User'),
                "role": "admin"
            }
        }), 200
        
    except Exception as e:
        return jsonify({"message": str(e)}), 401

@auth_bp.route('/refresh', methods=['POST'])
@jwt_required(refresh=True)
def refresh():
    identity = get_jwt_identity()
    access_token = create_access_token(identity=identity)
    return jsonify({"access_token": access_token}), 200

@auth_bp.route('/me', methods=['GET'])
@jwt_required()
def me():
    identity = get_jwt_identity()
    # Fetch user from DB or firebase if needed
    return jsonify({"uid": identity, "role": "admin"}), 200
