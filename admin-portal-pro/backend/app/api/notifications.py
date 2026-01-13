from flask import Blueprint, jsonify, request
from ..utils.decorators import admin_required
from ..infrastructure.firebase_client import firebase_client
from firebase_admin import messaging

notifications_bp = Blueprint('notifications', __name__)

# Mock database
mock_notifications = [
    {"id": 1, "title": "Big Sale!", "body": "Get 50% off on all cleanings", "target": "all", "sentAt": "2023-12-28 12:00"},
    {"id": 2, "title": "New Provider Rules", "body": "Please update your documents", "target": "providers", "sentAt": "2023-12-28 14:00"},
]

@notifications_bp.route('/', methods=['GET'])
@admin_required()
def get_notifications():
    return jsonify(mock_notifications), 200

@notifications_bp.route('/send', methods=['POST'])
@admin_required()
def send_notification():
    data = request.get_json()
    title = data.get('title')
    body = data.get('body')
    target = data.get('target', 'all')
    
    # In real app, you'd use firebase_client to send via FCM
    # message = messaging.Message(
    #     notification=messaging.Notification(title=title, body=body),
    #     topic=target
    # )
    # messaging.send(message)
    
    new_notif = {
        "id": len(mock_notifications) + 1,
        "title": title,
        "body": body,
        "target": target,
        "sentAt": "Just now"
    }
    mock_notifications.append(new_notif)
    
    return jsonify({"message": "Notification sent successfully"}), 200
