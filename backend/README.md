# SmartServiceHub Backend API

## Setup Instructions

### 1. Install Dependencies
```bash
cd backend
pip install -r requirements.txt
```

### 2. Firebase Configuration
- Download `firebase-adminsdk.json` from Firebase Console
- Place it in the `backend/` directory

### 3. Environment Variables
Create `.env` file:
```
JWT_SECRET_KEY=your-super-secret-key-here
FIREBASE_DATABASE_URL=https://smartservicehub-default-rtdb.firebaseio.com
```

### 4. Run the Server
```bash
python app.py
```

Server will start on: http://localhost:5000

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login with email/password
- `POST /api/auth/google` - Google Sign-In

### Services  
- `GET /api/services` - Get all services
- `GET /api/services/<id>` - Get service details
- `GET /api/services/categories` - Get categories

### Orders
- `POST /api/orders` - Create order (requires auth)
- `GET /api/orders` - Get user orders (requires auth)
- `PUT /api/orders/<id>/status` - Update order status (requires auth)

### Admin
- `GET /api/admin/stats` - Get dashboard stats (requires admin role)

## Testing

### Register Customer
```bash
curl -X POST http://localhost:5000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"customer@test.com","password":"test123","name":"Test Customer","role":"customer"}'
```

### Register Provider
```bash
curl -X POST http://localhost:5000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"provider@test.com","password":"test123","name":"Test Provider","role":"provider"}'
```

### Login
```bash
curl -X POST http://localhost:5000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"customer@test.com","password":"test123"}'
```

## Integration

### Customer App (Android)
Update `app/src/main/java/com/smartservicehub/data/remote/ApiService.kt`:
```kotlin
private const val BASE_URL = "http://10.0.2.2:5000/" // Android emulator
```

### Provider App (Android)
Update `provider/src/main/java/com/smartservicehub/data/remote/ApiService.kt`:
```kotlin
private const val BASE_URL = "http://10.0.2.2:5000/" // Android emulator
```

### Admin Portal (React)
Update `admin-portal-pro/frontend/src/store/api/adminApi.ts`:
```typescript
const baseUrl = 'http://localhost:5000/api';
```

## Production Deployment

### Option 1: Heroku
```bash
heroku create smartservicehub-api
git push heroku main
```

### Option 2: Google Cloud Run
```bash
gcloud run deploy smartservicehub-api --source .
```

### Option 3: AWS Elastic Beanstalk
```bash
eb init -p python-3.11 smartservicehub-api
eb create smartservicehub-api-env
```
