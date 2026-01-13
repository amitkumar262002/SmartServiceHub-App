from flask import Blueprint, jsonify, request
from ..utils.decorators import admin_required
import razorpay
import os

payments_bp = Blueprint('payments', __name__)

# Mock database
mock_payouts = [
    {"id": 1, "provider": "Quick Fix Plumbers", "totalEarnings": 1200, "commission": 120, "netPayout": 1080, "status": "paid", "transactionId": "pay_O123456789"},
    {"id": 2, "provider": "Sparky Electronics", "totalEarnings": 2500, "commission": 250, "netPayout": 2250, "status": "pending"},
]

def get_razorpay_client():
    # In a real app, these would come from the database settings or env
    key_id = os.getenv('RAZORPAY_KEY_ID', 'rzp_test_placeholder')
    key_secret = os.getenv('RAZORPAY_KEY_SECRET', 'secret_placeholder')
    return razorpay.Client(auth=(key_id, key_secret))

@payments_bp.route('/payouts', methods=['GET'])
@admin_required()
def get_payouts():
    return jsonify(mock_payouts), 200

@payments_bp.route('/payouts/<int:payout_id>/process', methods=['POST'])
@admin_required()
def process_payout(payout_id):
    """
    Simulate processing a payout via Razorpay Route or Payouts API
    """
    for p in mock_payouts:
        if p['id'] == payout_id:
            try:
                # client = get_razorpay_client()
                # response = client.payout.create({
                #     "account_number": "78020154214526",
                #     "fund_account_id": "fa_00000000000001",
                #     "amount": p['netPayout'] * 100, # in paise
                #     "currency": "INR",
                #     "mode": "IMPS",
                #     "purpose": "payout",
                #     "queue_if_low_balance": True,
                #     "reference_id": f"payout_{payout_id}"
                # })
                
                p['status'] = 'paid'
                p['transactionId'] = f"pay_razor_{payout_id}ABC"
                return jsonify({"message": "Payout processed successfully via Razorpay", "transactionId": p['transactionId']}), 200
            except Exception as e:
                return jsonify({"error": str(e)}), 500
                
    return jsonify({"error": "Payout not found"}), 404

@payments_bp.route('/stats', methods=['GET'])
@admin_required()
def get_payment_stats():
    return jsonify({
        "totalCommission": 370,
        "pendingPayouts": 2250,
        "processedPayouts": 1080
    }), 200

@payments_bp.route('/verify-payment', methods=['POST'])
@admin_required()
def verify_payment():
    """
    Verify a Razorpay payment signature (used after customer payment)
    """
    data = request.get_json()
    razorpay_order_id = data.get('razorpay_order_id')
    razorpay_payment_id = data.get('razorpay_payment_id')
    razorpay_signature = data.get('razorpay_signature')
    
    client = get_razorpay_client()
    params_dict = {
        'razorpay_order_id': razorpay_order_id,
        'razorpay_payment_id': razorpay_payment_id,
        'razorpay_signature': razorpay_signature
    }
    
    try:
        client.utility.verify_payment_signature(params_dict)
        return jsonify({"status": "success", "message": "Payment verified"}), 200
    except Exception:
        return jsonify({"status": "failure", "message": "Payment verification failed"}), 400
