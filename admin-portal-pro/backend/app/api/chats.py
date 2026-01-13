from flask import Blueprint, jsonify
from ..utils.decorators import admin_required

chats_bp = Blueprint('chats', __name__)

# Mock database
mock_chats = {
    "ORD-12346": [
        {"id": 1, "sender": "customer", "text": "Hi, when will you arrive?", "time": "11:35"},
        {"id": 2, "sender": "provider", "text": "I will be there in 20 mins.", "time": "11:37"},
        {"id": 3, "sender": "customer", "text": "Okay, thanks.", "time": "11:38"},
    ]
}

@chats_bp.route('/<string:order_id>', methods=['GET'])
@admin_required()
def get_chat(order_id):
    chat = mock_chats.get(order_id, [])
    return jsonify(chat), 200

@chats_bp.route('/', methods=['GET'])
@admin_required()
def get_active_chats():
    # Return list of orders that have active chats
    active = [
        {"orderId": "ORD-12346", "customer": "Jane Smith", "provider": "Sparky Electronics", "lastMessage": "Okay, thanks."}
    ]
    return jsonify(active), 200
