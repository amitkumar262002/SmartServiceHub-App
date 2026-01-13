from flask import Blueprint, jsonify, request
from ..utils.decorators import admin_required

orders_bp = Blueprint('orders', __name__)

# Mock database
mock_orders = [
    {
        "id": "ORD-12345", 
        "customer": "John Doe", 
        "service": "House Cleaning", 
        "provider": "Quick Fix Plumbers", 
        "amount": 50, 
        "status": "pending", 
        "createdAt": "2023-12-28 10:00",
        "timeline": [
            {"status": "placed", "time": "2023-12-28 10:00", "desc": "Order placed by customer"}
        ]
    },
    {
        "id": "ORD-12346", 
        "customer": "Jane Smith", 
        "service": "AC Repair", 
        "provider": "Sparky Electronics", 
        "amount": 120, 
        "status": "ongoing", 
        "createdAt": "2023-12-28 11:30",
        "timeline": [
            {"status": "placed", "time": "2023-12-28 11:30", "desc": "Order placed by customer"},
            {"status": "assigned", "time": "2023-12-28 11:45", "desc": "Provider accepted the order"}
        ]
    },
]

@orders_bp.route('/', methods=['GET'])
@admin_required()
def get_orders():
    return jsonify(mock_orders), 200

@orders_bp.route('/<string:oid>/assign', methods=['POST'])
@admin_required()
def assign_order(oid):
    data = request.get_json()
    provider_id = data.get('providerId')
    for o in mock_orders:
        if o['id'] == oid:
            o['status'] = 'assigned'
            o['provider'] = f"Provider {provider_id}"
            o['timeline'].append({"status": "assigned", "time": "Just now", "desc": f"Admin assigned provider {provider_id}"})
            return jsonify({"message": "Provider assigned"}), 200
    return jsonify({"message": "Not found"}), 404

@orders_bp.route('/<string:oid>/cancel', methods=['POST'])
@admin_required()
def cancel_order(oid):
    for o in mock_orders:
        if o['id'] == oid:
            o['status'] = 'cancelled'
            o['timeline'].append({"status": "cancelled", "time": "Just now", "desc": "Order cancelled by admin"})
            return jsonify({"message": "Order cancelled"}), 200
    return jsonify({"message": "Not found"}), 404
