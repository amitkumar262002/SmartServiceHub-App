from flask import Blueprint, jsonify, request
from ..utils.decorators import admin_required

services_bp = Blueprint('services', __name__)

# Mock database
mock_services = [
    {"id": 1, "name": "House Cleaning", "category": "Cleaning", "price": 50, "status": "pending", "isFeatured": False},
    {"id": 2, "name": "AC Repair", "category": "Repair", "price": 120, "status": "approved", "isFeatured": True},
    {"id": 3, "name": "Wedding Photography", "category": "Events", "price": 1500, "status": "approved", "isFeatured": False},
]

@services_bp.route('/', methods=['GET'])
@admin_required()
def get_services():
    return jsonify(mock_services), 200

@services_bp.route('/<int:sid>/approve', methods=['POST'])
@admin_required()
def approve_service(sid):
    for s in mock_services:
        if s['id'] == sid:
            s['status'] = 'approved'
            return jsonify({"message": "Service approved"}), 200
    return jsonify({"message": "Not found"}), 404

@services_bp.route('/<int:sid>/reject', methods=['POST'])
@admin_required()
def reject_service(sid):
    for s in mock_services:
        if s['id'] == sid:
            s['status'] = 'rejected'
            return jsonify({"message": "Service rejected"}), 200
    return jsonify({"message": "Not found"}), 404

@services_bp.route('/<int:sid>/featured', methods=['POST'])
@admin_required()
def toggle_featured(sid):
    data = request.get_json()
    is_featured = data.get('isFeatured', False)
    for s in mock_services:
        if s['id'] == sid:
            s['isFeatured'] = is_featured
            return jsonify({"message": f"Featured status updated to {is_featured}"}), 200
    return jsonify({"message": "Not found"}), 404
