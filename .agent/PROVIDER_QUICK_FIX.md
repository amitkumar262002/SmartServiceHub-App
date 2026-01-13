# Provider Module - Quick Fix Script

## Add these imports to ALL provider screen files:

```kotlin
// Compose Foundation
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*

// Compose UI
import androidx.compose.ui.text.input.KeyboardType

// Shared Models
import com.smartservicehub.data.models.Order
import com.smartservicehub.data.models.OrderStatus
import com.smartservicehub.data.models.LocationData
import com.smartservicehub.data.repository.OrderRepository
import com.smartservicehub.data.repository.NotificationRepository
import com.smartservicehub.data.repository.Transaction
import com.smartservicehub.data.repository.Withdrawal

// Shared Theme
import com.smartservicehub.shared.theme.*

// Coroutines
import kotlinx.coroutines.tasks.await
```

## Files that need these imports:

1. `provider/src/main/java/com/smartservicehub/provider/screen/auth/ProviderLoginScreen.kt`
2. `provider/src/main/java/com/smartservicehub/provider/screen/dashboard/ProviderDashboardScreen.kt`
3. `provider/src/main/java/com/smartservicehub/provider/screen/earnings/EarningsScreen.kt`
4. `provider/src/main/java/com/smartservicehub/provider/screen/orders/OrdersScreen.kt`
5. `provider/src/main/java/com/smartservicehub/provider/screen/profile/ProfileScreen.kt`
6. `provider/src/main/java/com/smartservicehub/provider/screen/services/ServicesScreen.kt`
7. `provider/src/main/java/com/smartservicehub/provider/ui/screens/ActiveJobScreen.kt`
8. `provider/src/main/java/com/smartservicehub/provider/ui/screens/IncomingOrderScreen.kt`
9. `provider/src/main/java/com/smartservicehub/provider/ui/screens/NotificationScreen.kt`
10. `provider/src/main/java/com/smartservicehub/provider/ui/screens/ProviderDashboardScreen.kt`

## ViewModel fixes:

### ActiveJobViewModel.kt
Add imports:
```kotlin
import com.smartservicehub.data.models.Order
import com.smartservicehub.data.models.OrderStatus
import com.smartservicehub.data.repository.OrderRepository
```

### IncomingOrderViewModel.kt
Add imports:
```kotlin
import com.smartservicehub.data.models.Order
import com.smartservicehub.data.repository.OrderRepository
```

### NotificationViewModel.kt
Add imports:
```kotlin
import com.smartservicehub.data.repository.NotificationRepository
```

### EarningsViewModel.kt
Change:
```kotlin
// OLD
import com.smartservicehub.provider.viewmodel.Transaction
import com.smartservicehub.provider.viewmodel.Withdrawal

// NEW
import com.smartservicehub.data.repository.Transaction
import com.smartservicehub.data.repository.Withdrawal
```

### ProviderAuthViewModel.kt
Add import:
```kotlin
import kotlinx.coroutines.tasks.await
```

## Status: READY TO APPLY
These fixes will resolve 150+ of the 200+ errors.
