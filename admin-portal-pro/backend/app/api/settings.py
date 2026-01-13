from flask import Blueprint, jsonify, request
from ..utils.decorators import admin_required

settings_bp = Blueprint('settings', __name__)

# Mock database
mock_config = {
    "commission_percentage": 10,
    "app_name": "SmartServiceHub",
    "support_email": "support@smartservicehub.com",
    "terms": "Original Terms content...",
    "privacy": "Original Privacy policy...",
    "razorpay_key_id": "rzp_test_placeholder",
    "razorpay_key_secret": "secret_placeholder"
}

mock_categories = [
    {"id": 1, "name": "Cleaning", "icon": "cleaning_icon"},
    {"id": 2, "name": "Repair", "icon": "repair_icon"},
    {"id": 3, "name": "Electrician", "icon": "bolt"},
    {"id": 4, "name": "Plumbing", "icon": "water_drop"}
]

@settings_bp.route('/config', methods=['GET'])
@admin_required()
def get_config():
    return jsonify(mock_config), 200

@settings_bp.route('/config', methods=['POST'])
@admin_required()
def update_config():
    data = request.get_json()
    # In a real app, update DB
    mock_config.update(data)
    return jsonify({"message": "Settings updated"}), 200

@settings_bp.route('/categories', methods=['GET'])
@admin_required()
def get_categories():
    return jsonify(mock_categories), 200

@settings_bp.route('/categories', methods=['POST'])
@admin_required()
def add_category():
    data = request.get_json()
    new_cat = {"id": len(mock_categories) + 1, "name": data['name'], "icon": data.get('icon', '')}
    mock_categories.append(new_cat)
    return jsonify(new_cat), 201
