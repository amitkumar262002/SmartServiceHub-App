from flask import Flask
from .config import config_by_name
from .extensions import db, jwt, cors, migrate, ma

def create_app(config_name='dev'):
    app = Flask(__name__)
    app.config.from_object(config_by_name[config_name])
    
    # Initialize extensions
    db.init_app(app)
    jwt.init_app(app)
    cors.init_app(app)
    migrate.init_app(app, db)
    ma.init_app(app)
    
    # Register blueprints
    from .api.auth import auth_bp
    from .api.admin import admin_bp
    from .api.users import users_bp
    from .api.providers import providers_bp
    from .api.services import services_bp
    from .api.orders import orders_bp
    from .api.chats import chats_bp
    from .api.payments import payments_bp
    from .api.notifications import notifications_bp
    from .api.settings import settings_bp
    
    app.register_blueprint(auth_bp, url_prefix='/api/auth')
    app.register_blueprint(admin_bp, url_prefix='/api/admin')
    app.register_blueprint(users_bp, url_prefix='/api/users')
    app.register_blueprint(providers_bp, url_prefix='/api/providers')
    app.register_blueprint(services_bp, url_prefix='/api/services')
    app.register_blueprint(orders_bp, url_prefix='/api/orders')
    app.register_blueprint(chats_bp, url_prefix='/api/chats')
    app.register_blueprint(payments_bp, url_prefix='/api/payments')
    app.register_blueprint(notifications_bp, url_prefix='/api/notifications')
    app.register_blueprint(settings_bp, url_prefix='/api/settings')
    
    return app
