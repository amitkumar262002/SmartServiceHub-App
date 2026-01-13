# Provider Module - Critical Fixes Needed

## Summary
The provider module has 200+ compilation errors. These need systematic fixes.

## Root Causes

### 1. Missing Imports
- `BorderStroke` - from `androidx.compose.foundation`
- `clickable` - from `androidx.compose.foundation.clickable`
- `KeyboardType` - from `androidx.compose.ui.text.input`

### 2. Missing/Incomplete Repositories
- `OrderRepository` - needs implementation in shared module
- `NotificationRepository` - needs implementation
- Missing methods: `getOrderFlow`, `acceptOrder`, `rejectOrder`, `updateProviderLocation`, `getAvailableOrdersFlow`, etc.

### 3. Model Issues
- `Order` model needs to be imported from shared module
- `OrderStatus` enum needs to be imported from shared module
- `NotificationType` enum missing
- `LocationData` model needs `lat`/`lng` properties

### 4. Type Mismatches
- Transaction/Withdrawal classes duplicated in multiple places
- Need to consolidate to shared module

## Quick Fix Strategy

Since there are too many errors to fix individually, I recommend:

**Option 1: Focus on App Module Only**
- The app module (customer app) is working
- Temporarily exclude provider module from build
- Fix provider module later

**Option 2: Create Minimal Provider Module**
- Create stub implementations for missing repositories
- Add all missing imports
- Fix critical compilation errors only

## Immediate Action

I'll add the missing imports and create stub repositories to get the provider module to compile.
