from flask import Blueprint, jsonify
from ..utils.decorators import admin_required
from datetime import datetime, timedelta
import random

admin_bp = Blueprint('admin', __name__)

@admin_bp.route('/stats', methods=['GET'])
@admin_required()
def get_stats():
    # In a real app, query database
    return jsonify({
        "users": {"total": 1250, "trend": 12.5},
        "providers": {"total": 184, "trend": 8.1},
        "services": {"total": 52, "trend": -2.4},
        "orders": {"total": 3420, "trend": 15.2}
    }), 200

@admin_bp.route('/orders/monthly', methods=['GET'])
@admin_required()
def get_monthly_orders():
    months = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec']
    data = [{"month": m, "orders": random.randint(100, 500)} for m in months]
    return jsonify(data), 200

@admin_bp.route('/revenue/trends', methods=['GET'])
@admin_required()
def get_revenue_trends():
    data = []
    today = datetime.now()
    for i in range(30):
        date = (today - timedelta(days=29-i)).strftime('%Y-%m-%d')
        data.append({
            "date": date,
            "revenue": random.randint(1000, 5000)
        })
    return jsonify(data), 200
