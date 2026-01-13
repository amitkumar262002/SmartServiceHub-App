from flask import Blueprint, jsonify, request
from ..utils.decorators import admin_required
import time

users_bp = Blueprint('users', __name__)

# Mock database
mock_users = [
    {"id": 1, "name": "John Doe", "email": "john@example.com", "role": "customer", "status": "active", "createdAt": "2023-10-01"},
    {"id": 2, "name": "Jane Smith", "email": "jane@example.com", "role": "customer", "status": "active", "createdAt": "2023-10-05"},
    {"id": 3, "name": "Bob Wilson", "email": "bob@example.com", "role": "customer", "status": "blocked", "createdAt": "2023-11-12"},
    {"id": 4, "name": "Alice Brown", "email": "alice@example.com", "role": "customer", "status": "active", "createdAt": "2023-12-01"},
]

@users_bp.route('/', methods=['GET'])
@admin_required()
def get_users():
    # In real app: return User.query.filter_by(deleted=False).all()
    search = request.args.get('search', '').lower()
    filtered = [u for u in mock_users if search in u['name'].lower() or search in u['email'].lower()]
    return jsonify(filtered), 200

@users_bp.route('/<int:user_id>/block', methods=['POST'])
@admin_required()
def block_user(user_id):
    for u in mock_users:
        if u['id'] == user_id:
            u['status'] = 'blocked'
            return jsonify({"message": f"User {user_id} blocked"}), 200
    return jsonify({"message": "User not found"}), 404

@users_bp.route('/<int:user_id>/unblock', methods=['POST'])
@admin_required()
def unblock_user(user_id):
    for u in mock_users:
        if u['id'] == user_id:
            u['status'] = 'active'
            return jsonify({"message": f"User {user_id} unblocked"}), 200
    return jsonify({"message": "User not found"}), 404

@users_bp.route('/<int:user_id>', methods=['DELETE'])
@admin_required()
def delete_user(user_id):
    # Soft delete logic
    global mock_users
    mock_users = [u for u in mock_users if u['id'] != user_id]
    return jsonify({"message": f"User {user_id} soft-deleted"}), 200
