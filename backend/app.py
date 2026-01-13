"""
SmartServiceHub Backend API
Connects Customer App, Provider App, and Admin Portal
"""
from flask import Flask, request, jsonify
from flask_cors import CORS
from flask_jwt_extended import JWTManager, create_access_token, jwt_required, get_jwt_identity
import firebase_admin
from firebase_admin import credentials, auth, db, firestore
from datetime import datetime, timedelta
import os
from functools import wraps

# Initialize Flask app
app = Flask(__name__)
CORS(app)

# Configuration
app.config['JWT_SECRET_KEY'] = os.environ.get('JWT_SECRET_KEY', 'your-secret-key-change-in-production')
app.config['JWT_ACCESS_TOKEN_EXPIRES'] = timedelta(days=7)

jwt = JWTManager(app)

# Initialize Firebase Admin SDK
try:
    cred = credentials.Certificate('firebase-adminsdk.json')
    firebase_admin.initialize_app(cred, {
        'databaseURL': 'https://smartservicehub-default-rtdb.firebaseio.com',
        'storageBucket': 'smartservicehub.appspot.com'
    })
    firebase_db = db.reference()
    firestore_db = firestore.client()
    print("✅ Firebase initialized successfully")
except Exception as e:
    print(f"❌ Firebase initialization error: {e}")

# Role-based access control decorator
def role_required(roles):
    def decorator(fn):
        @wraps(fn)
        @jwt_required()
        def wrapper(*args, **kwargs):
            current_user = get_jwt_identity()
            user_role = current_user.get('role', 'customer')
            if user_role not in roles:
                return jsonify({'error': 'Unauthorized access'}), 403
            return fn(*args, **kwargs)
        return wrapper
    return decorator

# ==================== AUTHENTICATION ENDPOINTS ====================

@app.route('/api/auth/register', methods=['POST'])
def register():
    """Register new user (Customer or Provider)"""
    try:
        data = request.get_json()
        email = data.get('email')
        password = data.get('password')
        name = data.get('name')
        role = data.get('role', 'customer')  # customer or provider
        phone = data.get('phone', '')
        
        # Create Firebase Auth user
        user = auth.create_user(
            email=email,
            password=password,
            display_name=name
        )
        
        # Store user data in Firestore
        user_data = {
            'uid': user.uid,
            'email': email,
            'name': name,
            'role': role,
            'phone': phone,
            'created_at': datetime.now().isoformat(),
            'status': 'active',
            'verified': False
        }
        
        # Add role-specific data
        if role == 'provider':
            user_data.update({
                'services': [],
                'rating': 0,
                'total_jobs': 0,
                'earnings': 0,
                'kyc_status': 'pending'
            })
        
        firestore_db.collection('users').document(user.uid).set(user_data)
        
        # Create JWT token
        access_token = create_access_token(identity={'uid': user.uid, 'role': role})
        
        return jsonify({
            'success': True,
            'message': 'Registration successful',
            'user': user_data,
            'token': access_token
        }), 201
        
    except Exception as e:
        return jsonify({'error': str(e)}), 400

@app.route('/api/auth/login', methods=['POST'])
def login():
    """Login with email and password"""
    try:
        data = request.get_json()
        email = data.get('email')
        password = data.get('password')
        
        # Verify Firebase Auth (this is simplified - in production use Firebase Admin SDK properly)
        user = auth.get_user_by_email(email)
        
        # Get user data from Firestore
        user_doc = firestore_db.collection('users').document(user.uid).get()
        
        if not user_doc.exists:
            return jsonify({'error': 'User not found'}), 404
        
        user_data = user_doc.to_dict()
        
        # Create JWT token
        access_token = create_access_token(identity={'uid': user.uid, 'role': user_data.get('role', 'customer')})
        
        return jsonify({
            'success': True,
            'message': 'Login successful',
            'user': user_data,
            'token': access_token
        }), 200
        
    except Exception as e:
        return jsonify({'error': str(e)}), 400

@app.route('/api/auth/google', methods=['POST'])
def google_auth():
    """Authenticate with Google Sign-In"""
    try:
        data = request.get_json()
        id_token = data.get('idToken')
        role = data.get('role', 'customer')
        
        # Verify Google token
        decoded_token = auth.verify_id_token(id_token)
        uid = decoded_token['uid']
        email = decoded_token.get('email')
        name = decoded_token.get('name', '')
        
        # Check if user exists
        user_ref = firestore_db.collection('users').document(uid)
        user_doc = user_ref.get()
        
        if user_doc.exists:
            user_data = user_doc.to_dict()
        else:
            # Create new user
            user_data = {
                'uid': uid,
                'email': email,
                'name': name,
                'role': role,
                'created_at': datetime.now().isoformat(),
                'status': 'active',
                'verified': True
            }
            
            if role == 'provider':
                user_data.update({
                    'services': [],
                    'rating': 0,
                    'total_jobs': 0,
                    'earnings': 0,
                    'kyc_status': 'pending'
                })
            
            user_ref.set(user_data)
        
        # Create JWT token
        access_token = create_access_token(identity={'uid': uid, 'role': user_data.get('role')})
        
        return jsonify({
            'success': True,
            'message': 'Google authentication successful',
            'user': user_data,
            'token': access_token
        }), 200
        
    except Exception as e:
        return jsonify({'error': str(e)}), 400

# ==================== SERVICES ENDPOINTS ====================

@app.route('/api/services', methods=['GET'])
def get_services():
    """Get all services (for customers)"""
    try:
        category = request.args.get('category')
        location = request.args.get('location')
        
        services_ref = firestore_db.collection('services')
        
        if category:
            services_ref = services_ref.where('category', '==', category)
        
        services = []
        for doc in services_ref.stream():
            service_data = doc.to_dict()
            service_data['id'] = doc.id
            services.append(service_data)
        
        return jsonify({
            'success': True,
            'services': services,
            'count': len(services)
        }), 200
        
    except Exception as e:
        return jsonify({'error': str(e)}), 400

@app.route('/api/services/<service_id>', methods=['GET'])
def get_service_detail(service_id):
    """Get service details"""
    try:
        service_doc = firestore_db.collection('services').document(service_id).get()
        
        if not service_doc.exists:
            return jsonify({'error': 'Service not found'}), 404
        
        service_data = service_doc.to_dict()
        service_data['id'] = service_doc.id
        
        # Get provider details
        provider_id = service_data.get('provider_id')
        if provider_id:
            provider_doc = firestore_db.collection('users').document(provider_id).get()
            if provider_doc.exists:
                provider_data = provider_doc.to_dict()
                service_data['provider'] = {
                    'name': provider_data.get('name'),
                    'rating': provider_data.get('rating', 0),
                    'total_jobs': provider_data.get('total_jobs', 0)
                }
        
        return jsonify({
            'success': True,
            'service': service_data
        }), 200
        
    except Exception as e:
        return jsonify({'error': str(e)}), 400

@app.route('/api/services/categories', methods=['GET'])
def get_categories():
    """Get all service categories"""
    categories = [
        {'id': 1, 'name': 'Plumbing', 'icon': 'plumbing', 'color': '#FF6B6B'},
        {'id': 2, 'name': 'Electrical', 'icon': 'electrical_services', 'color': '#FFD700'},
        {'id': 3, 'name': 'Cleaning', 'icon': 'cleaning_services', 'color': '#10D5C2'},
        {'id': 4, 'name': 'Painting', 'icon': 'format_paint', 'color': '#9B59B6'},
        {'id': 5, 'name': 'Carpentry', 'icon': 'carpenter', 'color': '#E67E22'},
        {'id': 6, 'name': 'AC Repair', 'icon': 'ac_unit', 'color': '#3498DB'},
    ]
    
    return jsonify({
        'success': True,
        'categories': categories
    }), 200

# ==================== ORDERS/BOOKINGS ENDPOINTS ====================

@app.route('/api/orders', methods=['POST'])
@jwt_required()
def create_order():
    """Create new order (Customer books a service)"""
    try:
        current_user = get_jwt_identity()
        data = request.get_json()
        
        order_data = {
            'customer_id': current_user['uid'],
            'service_id': data.get('service_id'),
            'provider_id': data.get('provider_id'),
            'scheduled_date': data.get('scheduled_date'),
            'scheduled_time': data.get('scheduled_time'),
            'address': data.get('address'),
            'phone': data.get('phone'),
            'notes': data.get('notes', ''),
            'price': data.get('price'),
            'status': 'pending',
            'created_at': datetime.now().isoformat(),
            'updated_at': datetime.now().isoformat()
        }
        
        # Save to Firestore
        order_ref = firestore_db.collection('orders').add(order_data)
        order_id = order_ref[1].id
        
        # Save to Realtime Database for real-time updates
        firebase_db.child('orders').child(order_id).set(order_data)
        
        # Notify provider (in real app, use FCM)
        firebase_db.child('provider_notifications').child(data.get('provider_id')).push({
            'type': 'new_order',
            'order_id': order_id,
            'message': 'New order received',
            'timestamp': datetime.now().isoformat()
        })
        
        order_data['id'] = order_id
        
        return jsonify({
            'success': True,
            'message': 'Order created successfully',
            'order': order_data
        }), 201
        
    except Exception as e:
        return jsonify({'error': str(e)}), 400

@app.route('/api/orders', methods=['GET'])
@jwt_required()
def get_orders():
    """Get user orders"""
    try:
        current_user = get_jwt_identity()
        role = current_user.get('role', 'customer')
        
        orders_ref = firestore_db.collection('orders')
        
        if role == 'customer':
            orders_ref = orders_ref.where('customer_id', '==', current_user['uid'])
        elif role == 'provider':
            orders_ref = orders_ref.where('provider_id', '==', current_user['uid'])
        
        orders = []
        for doc in orders_ref.stream():
            order_data = doc.to_dict()
            order_data['id'] = doc.id
            orders.append(order_data)
        
        # Sort by created_at descending
        orders.sort(key=lambda x: x.get('created_at', ''), reverse=True)
        
        return jsonify({
            'success': True,
            'orders': orders,
            'count': len(orders)
        }), 200
        
    except Exception as e:
        return jsonify({'error': str(e)}), 400

@app.route('/api/orders/<order_id>/status', methods=['PUT'])
@jwt_required()
def update_order_status(order_id):
    """Update order status (Provider accepts/completes order)"""
    try:
        current_user = get_jwt_identity()
        data = request.get_json()
        new_status = data.get('status')
        
        # Update Firestore
        order_ref = firestore_db.collection('orders').document(order_id)
        order_ref.update({
            'status': new_status,
            'updated_at': datetime.now().isoformat()
        })
        
        # Update Realtime Database
        firebase_db.child('orders').child(order_id).update({
            'status': new_status,
            'updated_at': datetime.now().isoformat()
        })
        
        # Get order data
        order_doc = order_ref.get()
        order_data = order_doc.to_dict()
        
        # Notify customer
        if order_data.get('customer_id'):
            firebase_db.child('customer_notifications').child(order_data['customer_id']).push({
                'type': 'order_status_update',
                'order_id': order_id,
                'status': new_status,
                'message': f'Order status updated to {new_status}',
                'timestamp': datetime.now().isoformat()
            })
        
        return jsonify({
            'success': True,
            'message': 'Order status updated',
            'order': order_data
        }), 200
        
    except Exception as e:
        return jsonify({'error': str(e)}), 400

# ==================== ADMIN ENDPOINTS ====================

@app.route('/api/admin/stats', methods=['GET'])
@role_required(['admin'])
def get_admin_stats():
    """Get admin dashboard statistics"""
    try:
        # Count users
        users = list(firestore_db.collection('users').stream())
        total_users = len(users)
        providers = [u for u in users if u.to_dict().get('role') == 'provider']
        customers = [u for u in users if u.to_dict().get('role') == 'customer']
        
        # Count orders
        orders = list(firestore_db.collection('orders').stream())
        total_orders = len(orders)
        
        # Count services
        services = list(firestore_db.collection('services').stream())
        total_services = len(services)
        
        # Calculate revenue (simplified)
        total_revenue = sum([o.to_dict().get('price', 0) for o in orders])
        
        stats = {
            'users': {
                'total': total_users,
                'trend': 14  # Mock data
            },
            'providers': {
                'total': len(providers),
                'trend': 8
            },
            'services': {
                'total': total_services,
                'trend': 12
            },
            'orders': {
                'total': total_orders,
                'trend': -3
            },
            'revenue': {
                'total': total_revenue,
                'trend': 22
            }
        }
        
        return jsonify(stats), 200
        
    except Exception as e:
        return jsonify({'error': str(e)}), 400

# ==================== HEALTH CHECK ====================

@app.route('/api/health', methods=['GET'])
def health_check():
    """Health check endpoint"""
    return jsonify({
        'status': 'healthy',
        'service': 'SmartServiceHub API',
        'version': '1.0.0',
        'timestamp': datetime.now().isoformat()
    }), 200

@app.route('/', methods=['GET'])
def root():
    """Root endpoint"""
    return jsonify({
        'message': 'SmartServiceHub API',
        'version': '1.0.0',
        'endpoints': {
            'auth': '/api/auth/*',
            'services': '/api/services/*',
            'orders': '/api/orders/*',
            'admin': '/api/admin/*'
        }
    }), 200

# ==================== ERROR HANDLERS ====================

@app.errorhandler(404)
def not_found(error):
    return jsonify({'error': 'Endpoint not found'}), 404

@app.errorhandler(500)
def internal_error(error):
    return jsonify({'error': 'Internal server error'}), 500

if __name__ == '__main__':
    print("\n" + "="*50)
    print("🚀 SmartServiceHub Backend API Starting...")
    print("="*50)
    print("📱 Customer App: Connect to this API")
    print("👷 Provider App: Connect to this API")
    print("💼 Admin Portal: Connect to this API")
    print("="*50 + "\n")
    
    app.run(host='0.0.0.0', port=5000, debug=True)
