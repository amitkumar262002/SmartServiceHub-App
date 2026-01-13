from flask import Blueprint, jsonify, request
from ..utils.decorators import admin_required

providers_bp = Blueprint('providers', __name__)

# Mock database
mock_providers = [
    {
        "id": 1, 
        "name": "Quick Fix Plumbers", 
        "owner": "Sam Wilson", 
        "category": "Plumbing", 
        "status": "pending", 
        "risk": "low", 
        "docs": ["id_proof.pdf", "license.pdf"]
    },
    {
        "id": 2, 
        "name": "Sparky Electronics", 
        "owner": "Sarah Volt", 
        "category": "Electrical", 
        "status": "verified", 
        "risk": "low", 
        "docs": ["id_proof.pdf", "license.pdf"]
    },
    {
        "id": 3, 
        "name": "Heavy Lift Movers", 
        "owner": "Mike Strong", 
        "category": "Logistics", 
        "status": "suspended", 
        "risk": "high", 
        "docs": ["id_proof.pdf", "license.pdf"]
    },
]

@providers_bp.route('/', methods=['GET'])
@admin_required()
def get_providers():
    return jsonify(mock_providers), 200

@providers_bp.route('/<int:pid>/approve', methods=['POST'])
@admin_required()
def approve_provider(pid):
    for p in mock_providers:
        if p['id'] == pid:
            p['status'] = 'verified'
            return jsonify({"message": "Provider approved"}), 200
    return jsonify({"message": "Not found"}), 404

@providers_bp.route('/<int:pid>/reject', methods=['POST'])
@admin_required()
def reject_provider(pid):
    data = request.get_json()
    reason = data.get('reason', 'No reason provided')
    for p in mock_providers:
        if p['id'] == pid:
            p['status'] = 'rejected'
            p['admin_remarks'] = reason
            return jsonify({"message": "Provider rejected"}), 200
    return jsonify({"message": "Not found"}), 404

@providers_bp.route('/<int:pid>/suspend', methods=['POST'])
@admin_required()
def suspend_provider(pid):
    for p in mock_providers:
        if p['id'] == pid:
            p['status'] = 'suspended'
            return jsonify({"message": "Provider suspended"}), 200
    return jsonify({"message": "Not found"}), 404
