@file:Suppress("SpellCheckingInspection")

package com.kopiaiyee.app

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import com.kopiaiyee.app.network.AdminDashboardDto
import com.kopiaiyee.app.network.AdminExpenseDto
import com.kopiaiyee.app.network.FinanceChartDto
import com.kopiaiyee.app.network.ExpenseCreateRequest
import com.kopiaiyee.app.network.ShoppingListItemDto
import com.kopiaiyee.app.network.ShoppingListCreateRequest
import com.kopiaiyee.app.network.ShoppingListStatusRequest
import com.kopiaiyee.app.network.AdminPaymentDto
import com.kopiaiyee.app.network.ApiClient
import com.kopiaiyee.app.network.CategoryDto
import com.kopiaiyee.app.network.CategorySaveRequest
import com.kopiaiyee.app.network.CategoryUpdateRequest
import com.kopiaiyee.app.network.CoinTransactionDto
import com.kopiaiyee.app.network.CreateOrderItemRequest
import com.kopiaiyee.app.network.CreateOrderRequest
import com.kopiaiyee.app.network.LoginRequest
import com.kopiaiyee.app.network.MenuCreateRequest
import com.kopiaiyee.app.network.MenuItemDto
import com.kopiaiyee.app.network.MenuUpdateRequest
import com.kopiaiyee.app.network.OrderDto
import com.kopiaiyee.app.network.OrderCancelRequest
import com.kopiaiyee.app.network.RegisterRequest
import com.kopiaiyee.app.network.RestockDto
import com.kopiaiyee.app.network.RestockRequest
import com.kopiaiyee.app.network.RestockReviewRequest
import com.kopiaiyee.app.network.StaffCreateRequest
import com.kopiaiyee.app.network.StaffDutyRequest
import com.kopiaiyee.app.network.StaffDto
import com.kopiaiyee.app.network.IngredientStockMovementDto
import com.kopiaiyee.app.network.IngredientDto
import com.kopiaiyee.app.network.WarehouseItemDto
import com.kopiaiyee.app.network.WarehouseItemCreateRequest
import com.kopiaiyee.app.network.WarehouseLinkIngredientRequest
import com.kopiaiyee.app.network.WarehouseWithdrawalRequest
import com.kopiaiyee.app.network.WarehouseMovementDto
import com.kopiaiyee.app.network.IngredientCategoryDto
import com.kopiaiyee.app.network.IngredientCreateRequest
import com.kopiaiyee.app.network.IngredientUpdateRequest
import com.kopiaiyee.app.network.IngredientStockInRequest
import com.kopiaiyee.app.network.IngredientCostVerificationRequest
import com.kopiaiyee.app.network.IngredientProductionDto
import com.kopiaiyee.app.network.IngredientProductionRequest
import com.kopiaiyee.app.network.PreparationRecipeLineDto
import com.kopiaiyee.app.network.PreparationRecipeComponentRequest
import com.kopiaiyee.app.network.PreparationRecipeSaveRequest
import com.kopiaiyee.app.network.StockPurchaseDto
import com.kopiaiyee.app.network.InventoryReportSnapshotDto
import com.kopiaiyee.app.network.InventoryReportItemDto
import com.kopiaiyee.app.network.InventoryReportRequest
import com.kopiaiyee.app.network.IngredientOpnameSessionDto
import com.kopiaiyee.app.network.OpnameCountUpdateRequest
import com.kopiaiyee.app.network.OpnameRejectRequest
import com.kopiaiyee.app.network.RecipeIngredientDto
import com.kopiaiyee.app.network.RecipeLineRequest
import com.kopiaiyee.app.network.RecipeSaveRequest
import com.kopiaiyee.app.network.TransferDestinationDto
import com.kopiaiyee.app.network.TransferDestinationRequest
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CancellationException
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.ImageBitmap
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import retrofit2.HttpException

// Token visual utama didefinisikan di `CoffeeTheme.kt`; helper domain di `CoffeeDomainHelpers.kt`.

class MainActivity : ComponentActivity() {
    private var notificationTargetTab by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleNotificationIntent(intent)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }
        setContent {
            var showSplash by rememberSaveable { mutableStateOf(true) }
            var initialContentReady by rememberSaveable { mutableStateOf(false) }
            Box(modifier = Modifier.fillMaxSize()) {
                KopiAIYeeApp(
                    externalTargetTab = notificationTargetTab,
                    onConsumeExternalTargetTab = { notificationTargetTab = null },
                    onInitialReady = { initialContentReady = true }
                )
                CoffeeSplashOverlay(
                    visible = showSplash,
                    readyToDismiss = initialContentReady,
                    onFinished = { showSplash = false }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val target = intent?.getStringExtra(OrderSoundAndNotifier.EXTRA_TARGET_TAB)
        if (!target.isNullOrBlank()) {
            notificationTargetTab = target
            intent.removeExtra(OrderSoundAndNotifier.EXTRA_TARGET_TAB)
        }
    }
}

@Composable
private fun KopiAIYeeApp(
    externalTargetTab: String? = null,
    onConsumeExternalTargetTab: () -> Unit = {},
    onInitialReady: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val preferences = remember { context.getSharedPreferences("kopiaiyee_session", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    val orderNotifier = remember(context) { OrderSoundAndNotifier(context) }
    DisposableEffect(orderNotifier) {
        onDispose { orderNotifier.release() }
    }
    var liveOrderAlert by remember { mutableStateOf<LiveOrderAlert?>(null) }
    var paymentCelebration by remember { mutableStateOf<PaymentSuccessCelebration?>(null) }
    var unreadStaffOrderCount by remember { mutableIntStateOf(0) }
    var opnameApprovalFocusTrigger by remember { mutableIntStateOf(0) }
    var restockApprovalFocusTrigger by remember { mutableIntStateOf(0) }
    var ordersApprovalFocusTrigger by remember { mutableIntStateOf(0) }
    var customerOrdersDoneFocusTrigger by remember { mutableIntStateOf(0) }
    var ingredientRecipeTargetSubTab by remember { mutableStateOf<String?>(null) }
    var ingredientRecipeFocusTrigger by remember { mutableIntStateOf(0) }
    var ingredientRecipeFocusId by remember { mutableStateOf<Long?>(null) }
    var showManagerNotifDialog by remember { mutableStateOf(false) }

    var token by remember { mutableStateOf(preferences.getString("token", "") ?: "") }
    var currentName by remember { mutableStateOf(preferences.getString("name", "") ?: "") }
    var currentRole by remember { mutableStateOf(preferences.getString("role", "customer") ?: "customer") }
    var currentEmail by remember { mutableStateOf(preferences.getString("email", "") ?: "") }
    var currentPhone by remember { mutableStateOf(preferences.getString("phone", "") ?: "") }
    var dashboardDarkTheme by remember { mutableStateOf(preferences.getBoolean("dashboard_dark_theme", false)) }

    var authScreen by remember { mutableStateOf("welcome") }

    var activeTab by remember(currentRole, token) {
        mutableStateOf(when (currentRole) {
            "admin" -> "Dasbor"
            "supervisor" -> "Stock Opname"
            "cashier", "waiter", "barista", "chef" -> "Antrean"
            else -> "Menu"
        })
    }
    var menuItems by remember { mutableStateOf<List<MenuItemDto>>(emptyList()) }
    var categories by remember { mutableStateOf<List<CategoryDto>>(emptyList()) }
    var myOrders by remember { mutableStateOf<List<OrderDto>>(emptyList()) }
    var staffOrders by remember { mutableStateOf<List<OrderDto>>(emptyList()) }
    var restockRequests by remember { mutableStateOf<List<RestockDto>>(emptyList()) }
    var staffList by remember { mutableStateOf<List<StaffDto>>(emptyList()) }
    var stockMovements by remember { mutableStateOf<List<IngredientStockMovementDto>>(emptyList()) }
    var dashboard by remember { mutableStateOf<AdminDashboardDto?>(null) }
    var adminPayments by remember { mutableStateOf<List<AdminPaymentDto>>(emptyList()) }
    var financePeriod by remember { mutableStateOf("daily") }
    var financeChart by remember { mutableStateOf<FinanceChartDto?>(null) }
    var expenses by remember { mutableStateOf<List<AdminExpenseDto>>(emptyList()) }
    var ingredients by remember { mutableStateOf<List<IngredientDto>>(emptyList()) }
    var warehouseItems by remember { mutableStateOf<List<WarehouseItemDto>>(emptyList()) }
    var warehouseMovements by remember { mutableStateOf<List<WarehouseMovementDto>>(emptyList()) }
    var ingredientCategories by remember { mutableStateOf<List<IngredientCategoryDto>>(emptyList()) }
    var selectedIngredientCategoryId by remember { mutableStateOf<Long?>(null) }
    var recentStockPurchases by remember { mutableStateOf<List<StockPurchaseDto>>(emptyList()) }
    var inventoryReportSnapshots by remember { mutableStateOf<List<InventoryReportSnapshotDto>>(emptyList()) }
    var preparationRecipes by remember { mutableStateOf<List<PreparationRecipeLineDto>>(emptyList()) }
    var ingredientProductions by remember { mutableStateOf<List<IngredientProductionDto>>(emptyList()) }
    var preparationRecipeInputs by remember { mutableStateOf<Map<Long, Map<Long, String>>>(emptyMap()) }
    var menuRecipes by remember { mutableStateOf<List<RecipeIngredientDto>>(emptyList()) }
    var selectedRecipeMenuId by remember { mutableStateOf<Long?>(null) }
    var recipeQuantityInputs by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var ingredientOpnameSession by remember { mutableStateOf<IngredientOpnameSessionDto?>(null) }
    var ingredientOpnameHistory by remember { mutableStateOf<List<IngredientOpnameSessionDto>>(emptyList()) }
    var ingredientOpnameCounts by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var ingredientOpnameReasons by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var ingredientOpnameNotes by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }

    var shoppingListItems by remember { mutableStateOf<List<ShoppingListItemDto>>(emptyList()) }
    var activeTransferDestinations by remember { mutableStateOf<List<TransferDestinationDto>>(emptyList()) }
    var adminTransferDestinations by remember { mutableStateOf<List<TransferDestinationDto>>(emptyList()) }
    var selectedTransferDestinationId by remember { mutableStateOf<Long?>(null) }
    var cart by remember { mutableStateOf<List<CartLine>>(emptyList()) }
    var coinBalance by remember { mutableIntStateOf(0) }
    var coinTransactions by remember { mutableStateOf<List<CoinTransactionDto>>(emptyList()) }
    var coinRewardType by remember { mutableStateOf("none") }
    var redeemCoins by remember { mutableIntStateOf(0) }
    var selectedFreeRewardMenuId by remember { mutableStateOf<Long?>(null) }
    var freeRewardTemperature by remember { mutableStateOf("hot") }

    var customerName by remember { mutableStateOf("") }
    var serviceType by remember { mutableStateOf("takeaway") }
    var tableNumber by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("cash") }
    var orderNotes by remember { mutableStateOf("") }

    var selectedMenu by remember { mutableStateOf<MenuItemDto?>(null) }
    var selectedTemperature by remember { mutableStateOf("hot") }
    var selectedCup by remember { mutableStateOf("regular") }
    var selectedQuantity by remember { mutableStateOf("1") }

    var adminMenuImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var adminCategories by remember { mutableStateOf<List<CategoryDto>>(emptyList()) }
    var replacingMenuImageId by remember { mutableStateOf<Long?>(null) }
    var restockQuantity by remember { mutableStateOf("10") }

    var loading by remember { mutableStateOf(false) }
    var catalogInitialLoading by remember { mutableStateOf(true) }
    var catalogOfflineError by remember { mutableStateOf(false) }
    var lastCatalogSyncTime by remember { mutableStateOf("14:32 WIB") }
    var favoriteMenuIds by remember {
        val raw = preferences.getString("favorite_menu_ids", "").orEmpty()
        val parsed = raw.split(',').mapNotNull { it.trim().toLongOrNull() }.toSet()
        mutableStateOf(parsed)
    }
    fun toggleFavoriteMenu(menuId: Long) {
        val next = if (menuId in favoriteMenuIds) favoriteMenuIds - menuId else favoriteMenuIds + menuId
        favoriteMenuIds = next
        preferences.edit { putString("favorite_menu_ids", next.joinToString(",")) }
    }
    var message by remember { mutableStateOf("") }
    var messageIsError by remember { mutableStateOf(false) }
    var inventoryResultMessage by remember { mutableStateOf("") }
    var inventoryResultIsError by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }

    fun openMenuOptions(item: MenuItemDto) {
        val availableTemps = item.availableTemperatureOptions()
        selectedMenu = item
        selectedTemperature = availableTemps.firstOrNull() ?: "hot"
        selectedCup = "regular"
        selectedQuantity = "1"
    }

    fun setMessage(text: String, isError: Boolean = false) {
        message = text
        messageIsError = isError
    }

    fun showInventoryResult(text: String, isError: Boolean = false) {
        setMessage(text, isError)
        inventoryResultMessage = text
        inventoryResultIsError = isError
    }

    val menuImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        adminMenuImageUris = uris.take(5)
    }
    val replaceMenuImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val menuId = replacingMenuImageId
        replacingMenuImageId = null
        if (uri != null && menuId != null) scope.launch {
            loading = true
            try {
                val (imagePart, tempFile) = prepareMenuImagePart(context, uri)
                try {
                    val response = ApiClient.service.replaceMenuImage(
                        "Bearer $token", imagePart,
                        MultipartBody.Part.createFormData("menu_id", menuId.toString()),
                        MultipartBody.Part.createFormData("position", "0")
                    )
                    if (!response.success) throw IllegalStateException(response.message ?: "Foto gagal diganti.")
                    menuItems = ApiClient.service.getMenuItems().data
                    setMessage(response.message ?: "Foto menu berhasil diganti.")
                } finally { withContext(Dispatchers.IO) { tempFile.delete() } }
            } catch (e: Exception) { setMessage(apiError(e), true) }
            finally { loading = false }
        }
    }

    fun saveSession(newToken: String, name: String, role: String, email: String?, phone: String?) {
        token = newToken
        currentName = name
        currentRole = role.lowercase()
        currentEmail = email.orEmpty()
        currentPhone = phone.orEmpty()
        customerName = if (role.lowercase() == "customer") name else ""
        preferences.edit {
            putString("token", newToken)
            putString("name", name)
            putString("role", role.lowercase())
            putString("email", email.orEmpty())
            putString("phone", phone.orEmpty())
        }
        activeTab = when {
            role.lowercase() == "customer" && cart.isNotEmpty() -> "Keranjang"
            role.lowercase() == "admin" -> "Dasbor"
            role.lowercase() == "supervisor" -> "Stock Opname"
            role.lowercase() in listOf("cashier", "waiter", "barista", "chef") -> "Antrean"
            else -> "Menu"
        }
        authScreen = "welcome"
    }

    fun clearSessionLocally(reason: String, isError: Boolean = false) {
        showMoreMenu = false
        preferences.edit { clear() }
        token = ""
        currentName = ""
        currentEmail = ""
        currentPhone = ""
        currentRole = "customer"
        cart = emptyList()
        coinBalance = 0
        coinTransactions = emptyList()
        coinRewardType = "none"
        redeemCoins = 0
        selectedFreeRewardMenuId = null
        myOrders = emptyList()
        staffOrders = emptyList()
        liveOrderAlert = null
        paymentCelebration = null
        unreadStaffOrderCount = 0
        authScreen = "login"
        setMessage(reason, isError)
    }

    fun doLogout() {
        val oldToken = token
        clearSessionLocally("Anda sudah keluar dari akun.", isError = false)
        if (oldToken.isNotBlank()) {
            scope.launch(Dispatchers.IO) {
                try { ApiClient.service.logout("Bearer $oldToken") } catch (_: Exception) { }
            }
        }
    }

    DisposableEffect(Unit) {
        ApiClient.onSessionExpired = { reason ->
            scope.launch(Dispatchers.Main) {
                if (token.isNotBlank()) {
                    clearSessionLocally(
                        reason ?: "Sesi Anda telah berakhir karena akun masuk di perangkat lain. Silakan login kembali.",
                        isError = true
                    )
                }
            }
        }
        onDispose { ApiClient.onSessionExpired = null }
    }

    fun openOpnameApprovalMenu() {
        showManagerNotifDialog = false
        showMoreMenu = false
        liveOrderAlert = null
        activeTab = "Stock Opname"
        opnameApprovalFocusTrigger += 1
    }

    fun openRestockApprovalMenu() {
        showManagerNotifDialog = false
        showMoreMenu = false
        liveOrderAlert = null
        activeTab = "Restok"
        restockApprovalFocusTrigger += 1
    }

    fun openOrdersApprovalMenu() {
        showManagerNotifDialog = false
        showMoreMenu = false
        liveOrderAlert = null
        unreadStaffOrderCount = 0
        activeTab = if (currentRole.lowercase() == "admin") "Pesanan Admin" else "Antrean"
        ordersApprovalFocusTrigger += 1
        if (currentRole.lowercase() in listOf("barista", "chef")) {
            val pendingBrew = staffOrders.count { it.isReadyForBarista() }
            if (pendingBrew > 0) {
                setMessage("Ada $pendingBrew pesanan lunas menunggu diracik & dikonfirmasi selesai.")
            }
        } else if (currentRole.lowercase() == "cashier") {
            val pendingUnpaid = staffOrders.count { !it.isPaid() && !it.isCancelled() }
            val pendingReady = staffOrders.count { it.isReadyForBarista() }
            if (pendingUnpaid == 0 && pendingReady > 0) {
                setMessage("Ada $pendingReady pesanan lunas yang siap divalidasi untuk diantar.")
            }
        }
    }

    fun openLowStockIngredientsMenu(targetIngredientId: Long? = null) {
        showManagerNotifDialog = false
        showMoreMenu = false
        liveOrderAlert = null
        val firstLow = targetIngredientId ?: ingredients.firstOrNull {
            val cur = it.currentStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
            val min = it.minimumStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
            val crit = it.criticalStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
            val threshold = maxOf(min, crit)
            it.isActive != 0 && (cur <= 0.0 || (threshold > 0.0 && cur <= threshold))
        }?.id
        ingredientRecipeTargetSubTab = "Persediaan"
        ingredientRecipeFocusId = firstLow
        ingredientRecipeFocusTrigger += 1
        activeTab = "Bahan & Resep"
    }

    fun openRecipeValidationMenu(targetMenuId: Long? = null) {
        showManagerNotifDialog = false
        showMoreMenu = false
        liveOrderAlert = null
        val pendingMenu = targetMenuId ?: menuItems.firstOrNull { menu ->
            menu.recipeStatus != "validated" && menuRecipes.any { it.menuItemId == menu.id }
        }?.id ?: menuItems.firstOrNull { it.recipeStatus != "validated" }?.id
        if (pendingMenu != null) {
            selectedRecipeMenuId = pendingMenu
            recipeQuantityInputs = menuRecipes.filter { it.menuItemId == pendingMenu }
                .associate { it.ingredientId to (it.quantityPerServing ?: "") }
        }
        ingredientRecipeTargetSubTab = "Resep Menu"
        ingredientRecipeFocusTrigger += 1
        activeTab = "Bahan & Resep"
    }

    fun openPrepRecipeValidationMenu(targetSemiFinishedId: Long? = null) {
        showManagerNotifDialog = false
        showMoreMenu = false
        liveOrderAlert = null
        val pendingPrep = targetSemiFinishedId ?: ingredients.firstOrNull { ing ->
            ing.isActive != 0 && ing.ingredientType == "semi_finished" && ing.preparationRecipeStatus != "validated"
        }?.id
        ingredientRecipeTargetSubTab = "Persediaan"
        ingredientRecipeFocusId = pendingPrep
        ingredientRecipeFocusTrigger += 1
        activeTab = "Bahan & Resep"
    }

    fun navigateToNotificationTarget(target: String) {
        when (target) {
            "Stock Opname" -> openOpnameApprovalMenu()
            "Restok" -> openRestockApprovalMenu()
            OrderSoundAndNotifier.TARGET_TAB_ORDERS, "Antrean", "Pesanan Admin" -> openOrdersApprovalMenu()
            OrderSoundAndNotifier.TARGET_TAB_CUSTOMER_DONE -> {
                showManagerNotifDialog = false
                showMoreMenu = false
                liveOrderAlert = null
                activeTab = "Pesanan"
                customerOrdersDoneFocusTrigger += 1
            }
            OrderSoundAndNotifier.TARGET_TAB_LOW_STOCK -> openLowStockIngredientsMenu()
            OrderSoundAndNotifier.TARGET_TAB_RECIPE_VALIDATION -> openRecipeValidationMenu()
            OrderSoundAndNotifier.TARGET_TAB_PREP_VALIDATION -> openPrepRecipeValidationMenu()
            "Gudang Stok" -> {
                showManagerNotifDialog = false
                showMoreMenu = false
                liveOrderAlert = null
                activeTab = "Gudang Stok"
            }
            else -> {
                showManagerNotifDialog = false
                showMoreMenu = false
                liveOrderAlert = null
                activeTab = target
            }
        }
    }

    LaunchedEffect(externalTargetTab, token, currentRole) {
        val target = externalTargetTab ?: return@LaunchedEffect
        if (token.isNotBlank()) {
            navigateToNotificationTarget(target)
            onConsumeExternalTargetTab()
        }
    }

    LaunchedEffect(Unit) {
        if (menuItems.isEmpty() || categories.isEmpty()) {
            catalogInitialLoading = true
            try {
                coroutineScope {
                    val deferredMenus = if (menuItems.isEmpty()) async(Dispatchers.IO) { ApiClient.service.getMenuItems().data } else null
                    val deferredCategories = if (categories.isEmpty()) async(Dispatchers.IO) { ApiClient.service.getCategories().data } else null
                    deferredMenus?.await()?.let { menuItems = it }
                    deferredCategories?.await()?.let { categories = it }
                }
                catalogOfflineError = false
                lastCatalogSyncTime = SimpleDateFormat("HH:mm 'WIB'", idLocale).apply { timeZone = jakartaTimeZone }.format(java.util.Date())
            } catch (_: Exception) {
                if (menuItems.isEmpty()) catalogOfflineError = true
            } finally {
                catalogInitialLoading = false
                onInitialReady()
            }
        } else {
            catalogInitialLoading = false
            onInitialReady()
        }
    }

    LaunchedEffect(token, authScreen, activeTab) {
        val isGuestBrowsing = token.isBlank() && authScreen == "guest"
        if (token.isBlank() && !isGuestBrowsing) return@LaunchedEffect
        val bearer = "Bearer $token"
        try {
            when (activeTab) {
                "Menu", "Favorit", "Keranjang", "Menu & Harga", "Buat Pesanan", "Stok" -> {
                    coroutineScope {
                        val deferredMenus = if (menuItems.isEmpty()) async(Dispatchers.IO) { ApiClient.service.getMenuItems().data } else null
                        val deferredCategories = if (categories.isEmpty()) async(Dispatchers.IO) { ApiClient.service.getCategories().data } else null
                        val deferredAdminCategories = if (token.isNotBlank() && activeTab == "Menu & Harga" && currentRole == "admin" && adminCategories.isEmpty()) {
                            async(Dispatchers.IO) { ApiClient.service.getAdminCategories(bearer).data }
                        } else null
                        deferredMenus?.await()?.let {
                            menuItems = it
                            catalogOfflineError = false
                            lastCatalogSyncTime = SimpleDateFormat("HH:mm 'WIB'", idLocale).apply { timeZone = jakartaTimeZone }.format(java.util.Date())
                        }
                        deferredCategories?.await()?.let { categories = it }
                        deferredAdminCategories?.await()?.let { adminCategories = it }
                    }
                }
            }
            if (isGuestBrowsing) {
                if (activeTab == "Keranjang") {
                    val destinations = withContext(Dispatchers.IO) { ApiClient.service.getTransferDestinations().data }
                    activeTransferDestinations = destinations
                    if (destinations.none { it.id == selectedTransferDestinationId }) {
                        selectedTransferDestinationId = null
                    }
                }
                return@LaunchedEffect
            }
            when (activeTab) {
                "Pesanan" -> myOrders = withContext(Dispatchers.IO) { ApiClient.service.getMyOrders(bearer).data }
                "Akun" -> if (currentRole == "customer") {
                    val coinRes = withContext(Dispatchers.IO) { ApiClient.service.getMyCoins(bearer).data }
                    if (coinRes != null) {
                        coinBalance = coinRes.coinBalance
                        coinTransactions = coinRes.transactions
                    }
                }
                "Antrean", "Pesanan Admin" -> staffOrders = withContext(Dispatchers.IO) { ApiClient.service.getCashierOrders(bearer).data }
                "Dasbor" -> {
                    coroutineScope {
                        val dDash = if (currentRole == "admin") async(Dispatchers.IO) { ApiClient.service.getAdminDashboard(bearer).data } else null
                        val dChart = if (currentRole == "admin") async(Dispatchers.IO) { ApiClient.service.getFinanceChart(bearer, financePeriod).data } else null
                        val dExp = if (currentRole == "admin") async(Dispatchers.IO) { ApiClient.service.getAdminExpenses(bearer).data } else null
                        val dOpname = if (currentRole == "admin") async(Dispatchers.IO) { ApiClient.service.getActiveIngredientOpname(bearer).data } else null
                        val dRestock = if (currentRole == "admin") async(Dispatchers.IO) { ApiClient.service.getRestockRequests(bearer).data } else null
                        val dOrders = if (currentRole == "admin") async(Dispatchers.IO) { ApiClient.service.getCashierOrders(bearer).data } else null
                        val dIngs = if (currentRole == "admin" && ingredients.isEmpty()) async(Dispatchers.IO) { ApiClient.service.getIngredients(bearer).data } else null
                        val dMenuRec = if (currentRole == "admin" && menuRecipes.isEmpty()) async(Dispatchers.IO) { ApiClient.service.getMenuRecipes(bearer).data } else null
                        val dPrepRec = if (currentRole == "admin" && preparationRecipes.isEmpty()) async(Dispatchers.IO) { ApiClient.service.getPreparationRecipes(bearer).data } else null
                        val dMenus = if (menuItems.isEmpty()) async(Dispatchers.IO) { ApiClient.service.getMenuItems().data } else null
                        val dCats = if (categories.isEmpty()) async(Dispatchers.IO) { ApiClient.service.getCategories().data } else null
                        if (currentRole == "admin") {
                            dashboard = dDash?.await()
                            financeChart = dChart?.await()
                            expenses = dExp?.await().orEmpty()
                            ingredientOpnameSession = dOpname?.await()
                            dRestock?.await()?.let { restockRequests = it }
                            dOrders?.await()?.let { staffOrders = it }
                            dIngs?.await()?.let { ingredients = it }
                            dMenuRec?.await()?.let { menuRecipes = it }
                            dPrepRec?.await()?.let { preparationRecipes = it }
                        }
                        dMenus?.await()?.let { menuItems = it }
                        dCats?.await()?.let { categories = it }
                    }
                }
                "Bahan & Resep" -> {
                    if (currentRole in listOf("admin", "supervisor", "chef")) {
                        val isManager = currentRole in listOf("admin", "supervisor")
                        coroutineScope {
                            val dIngCats = async(Dispatchers.IO) { ApiClient.service.getIngredientCategories(bearer).data }
                            val dIngs = async(Dispatchers.IO) { ApiClient.service.getIngredients(bearer).data }
                            val dWhItems = async(Dispatchers.IO) { ApiClient.service.getWarehouseItems(bearer).data }
                            val dWhMoves = async(Dispatchers.IO) { ApiClient.service.getWarehouseMovements(bearer).data }
                            val dPrepRec = async(Dispatchers.IO) { ApiClient.service.getPreparationRecipes(bearer).data }
                            val dIngProd = async(Dispatchers.IO) { ApiClient.service.getIngredientProductions(bearer).data }
                            val dMenus = if (menuItems.isEmpty()) async(Dispatchers.IO) { ApiClient.service.getMenuItems().data } else null
                            val dPurchases = if (isManager) async(Dispatchers.IO) { ApiClient.service.getStockPurchases(bearer).data } else null
                            val dSnapshots = if (isManager) async(Dispatchers.IO) { ApiClient.service.getInventoryReportSnapshots(bearer).data } else null
                            val dMenuRecipes = if (isManager) async(Dispatchers.IO) { ApiClient.service.getMenuRecipes(bearer).data } else null

                            val loadedIngredientCategories = dIngCats.await()
                            val loadedIngredients = dIngs.await()
                            val loadedWhItems = dWhItems.await()
                            val loadedWhMoves = dWhMoves.await()
                            val loadedPreparationRecipes = dPrepRec.await()
                            val loadedIngProd = dIngProd.await()
                            val loadedMenus = dMenus?.await() ?: menuItems
                            val loadedPurchases = dPurchases?.await().orEmpty()
                            val loadedSnapshots = dSnapshots?.await().orEmpty()
                            val loadedMenuRecipes = dMenuRecipes?.await().orEmpty()

                            ingredientCategories = loadedIngredientCategories
                            if (selectedIngredientCategoryId == null || loadedIngredientCategories.none { it.id == selectedIngredientCategoryId }) {
                                selectedIngredientCategoryId = loadedIngredientCategories.firstOrNull()?.id
                            }
                            ingredients = loadedIngredients
                            warehouseItems = loadedWhItems
                            warehouseMovements = loadedWhMoves
                            preparationRecipes = loadedPreparationRecipes
                            preparationRecipeInputs = loadedPreparationRecipes.groupBy { it.semiFinishedIngredientId }
                                .mapValues { (_, lines) -> lines.associate { it.ingredientId to it.quantityPerUnit.toString() } }
                            ingredientProductions = loadedIngProd
                            if (loadedMenus !== menuItems) menuItems = loadedMenus
                            recentStockPurchases = loadedPurchases
                            inventoryReportSnapshots = loadedSnapshots
                            menuRecipes = loadedMenuRecipes
                            if (selectedRecipeMenuId == null || loadedMenus.none { it.id == selectedRecipeMenuId }) {
                                selectedRecipeMenuId = loadedMenus.firstOrNull()?.id
                            }
                            selectedRecipeMenuId?.let { menuId ->
                                recipeQuantityInputs = loadedMenuRecipes.filter { it.menuItemId == menuId }
                                    .associate { it.ingredientId to (it.quantityPerServing ?: "") }
                            }
                        }
                    }
                }
                "Gudang Stok" -> {
                    if (currentRole in listOf("admin", "supervisor", "chef")) {
                        coroutineScope {
                            val dItems = async(Dispatchers.IO) { ApiClient.service.getWarehouseItems(bearer).data }
                            val dMoves = async(Dispatchers.IO) { ApiClient.service.getWarehouseMovements(bearer).data }
                            warehouseItems = dItems.await()
                            warehouseMovements = dMoves.await()
                        }
                    }
                }
                "Stock Opname" -> {
                    if (currentRole in listOf("admin", "supervisor", "cashier", "waiter", "barista", "chef")) {
                        val isManager = currentRole == "admin" || currentRole == "supervisor"
                        coroutineScope {
                            val dIngs = async(Dispatchers.IO) { ApiClient.service.getIngredients(bearer).data }
                            val dSession = async(Dispatchers.IO) { ApiClient.service.getActiveIngredientOpname(bearer).data }
                            val dHistory = if (isManager) async(Dispatchers.IO) { ApiClient.service.getIngredientOpnameHistory(bearer).data } else null
                            ingredients = dIngs.await()
                            val loadedSession = dSession.await()
                            ingredientOpnameSession = loadedSession
                            if (loadedSession != null && loadedSession.status == "counting") {
                                val nextCounts = ingredientOpnameCounts.toMutableMap()
                                loadedSession.details.forEach { d ->
                                    if (nextCounts[d.id].isNullOrBlank()) {
                                        val baseVal = d.physicalStock?.toDoubleOrNull() ?: d.systemStock?.toDoubleOrNull() ?: 0.0
                                        nextCounts[d.id] = if (baseVal % 1.0 == 0.0) baseVal.toLong().toString() else baseVal.toString()
                                    }
                                }
                                ingredientOpnameCounts = nextCounts
                            }
                            if (isManager) ingredientOpnameHistory = dHistory?.await().orEmpty()
                        }
                    }
                }
                "Daftar Belanja" -> {
                    if (currentRole == "admin") {
                        coroutineScope {
                            val dShop = async(Dispatchers.IO) { ApiClient.service.getAdminShoppingList(bearer).data }
                            val dWh = async(Dispatchers.IO) { ApiClient.service.getWarehouseItems(bearer).data }
                            shoppingListItems = dShop.await()
                            warehouseItems = dWh.await()
                        }
                    }
                }
                "Pembayaran & Tujuan Transfer" -> {
                    if (currentRole == "admin") {
                        coroutineScope {
                            val dPay = async(Dispatchers.IO) { ApiClient.service.getAdminPayments(bearer).data }
                            val dDest = async(Dispatchers.IO) { ApiClient.service.getAdminTransferDestinations(bearer).data }
                            val loadedDest = dDest.await()
                            adminPayments = dPay.await()
                            adminTransferDestinations = loadedDest
                            activeTransferDestinations = loadedDest.filter { it.isActive != 0 }
                        }
                    }
                }
                "Restok" -> restockRequests = withContext(Dispatchers.IO) { ApiClient.service.getRestockRequests(bearer).data }
                "Pegawai" -> staffList = withContext(Dispatchers.IO) { ApiClient.service.getStaff(bearer).data }
                "Riwayat Stok" -> stockMovements = withContext(Dispatchers.IO) { ApiClient.service.getIngredientStockMovements(bearer).data }
                "Tujuan Transfer" -> {
                    coroutineScope {
                        val dAdminDest = async(Dispatchers.IO) { ApiClient.service.getAdminTransferDestinations(bearer).data }
                        val dActiveDest = async(Dispatchers.IO) { ApiClient.service.getTransferDestinations().data }
                        adminTransferDestinations = dAdminDest.await()
                        activeTransferDestinations = dActiveDest.await()
                    }
                }
            }
            if (activeTab == "Keranjang") {
                val destinations = withContext(Dispatchers.IO) { ApiClient.service.getTransferDestinations().data }
                activeTransferDestinations = destinations
                if (destinations.none { it.id == selectedTransferDestinationId }) {
                    selectedTransferDestinationId = null
                }
            }
            if (currentRole == "customer" && activeTab in listOf("Menu", "Keranjang", "Pesanan")) {
                runCatching { withContext(Dispatchers.IO) { ApiClient.service.getMyCoins(bearer).data } }.getOrNull()?.let { coinRes ->
                    coinBalance = coinRes.coinBalance
                    coinTransactions = coinRes.transactions
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (e: Exception) {
            // Kegagalan memuat satu tab tidak membuat aplikasi crash.
            setMessage(apiError(e), true)
        }
    }

    // Monitor pesanan, pembayaran, persetujuan Stock Opname, Restok, Stok Kritis & Validasi Resep realtime di semua tab
    LaunchedEffect(token, currentRole) {
        if (token.isBlank()) return@LaunchedEffect
        val bearer = "Bearer $token"
        val normalizedRole = currentRole.lowercase()
        val isStaffRole = normalizedRole in listOf("admin", "cashier", "waiter", "barista", "chef")
        val isManagerRole = normalizedRole in listOf("admin", "supervisor")
        val isCustomerRole = normalizedRole == "customer"
        if (!isStaffRole && !isManagerRole && !isCustomerRole) return@LaunchedEffect

        var staffBaselineReady = false
        var knownStaffOrderIds = emptySet<Long>()
        var knownBaristaReadyIds = emptySet<Long>()
        var customerBaselineReady = false
        var knownCustomerPaidIds = emptySet<Long>()
        var knownCustomerCompletedIds = emptySet<Long>()
        var alertedPendingOpnameIds = emptySet<Long>()
        var alertedPendingRestockIds = emptySet<Long>()
        var alertedLowStockIngredientIds = emptySet<Long>()
        var alertedPendingMenuRecipeIds = emptySet<Long>()
        var alertedPendingPrepRecipeIds = emptySet<Long>()
        var managerCycle = 0
        var consecutiveErrors = 0

        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                var cycleFailed = false
                try {
                if (isManagerRole) {
                    val runFullAuditCheck = (managerCycle % 2 == 0)
                    managerCycle += 1
                    coroutineScope {
                        val dOpname = async(Dispatchers.IO) {
                            runCatching { ApiClient.service.getActiveIngredientOpname(bearer).data }.getOrNull()
                        }
                        val dRestock = if (normalizedRole == "admin") {
                            async(Dispatchers.IO) {
                                runCatching { ApiClient.service.getRestockRequests(bearer).data }.getOrNull()
                            }
                        } else null
                        val dIngredients = if (runFullAuditCheck) {
                            async(Dispatchers.IO) {
                                runCatching { ApiClient.service.getIngredients(bearer).data }.getOrNull()
                            }
                        } else null
                        val dWarehouse = if (runFullAuditCheck) {
                            async(Dispatchers.IO) {
                                runCatching { ApiClient.service.getWarehouseItems(bearer).data }.getOrNull()
                            }
                        } else null
                        val dMenus = if (runFullAuditCheck) {
                            async(Dispatchers.IO) {
                                runCatching { ApiClient.service.getMenuItems().data }.getOrNull()
                            }
                        } else null
                        val dMenuRecipes = if (runFullAuditCheck) {
                            async(Dispatchers.IO) {
                                runCatching { ApiClient.service.getMenuRecipes(bearer).data }.getOrNull()
                            }
                        } else null
                        val dPrepRecipes = if (runFullAuditCheck) {
                            async(Dispatchers.IO) {
                                runCatching { ApiClient.service.getPreparationRecipes(bearer).data }.getOrNull()
                            }
                        } else null

                        val activeOpname = dOpname.await()
                        ingredientOpnameSession = activeOpname
                        dRestock?.await()?.let { restockRequests = it }
                        dIngredients?.await()?.let { ingredients = it }
                        dWarehouse?.await()?.let { warehouseItems = it }
                        dMenus?.await()?.let { menuItems = it }
                        dMenuRecipes?.await()?.let { menuRecipes = it }
                        dPrepRecipes?.await()?.let { loadedPrep ->
                            preparationRecipes = loadedPrep
                            if (preparationRecipeInputs.isEmpty()) {
                                preparationRecipeInputs = loadedPrep.groupBy { it.semiFinishedIngredientId }
                                    .mapValues { (_, lines) -> lines.associate { it.ingredientId to it.quantityPerUnit.toString() } }
                            }
                        }
                    }

                    // 1. Cek Stock Opname menunggu persetujuan
                    val activeOpname = ingredientOpnameSession
                    if (activeOpname != null && activeOpname.status.equals("pending_approval", ignoreCase = true)) {
                        if (activeOpname.id !in alertedPendingOpnameIds) {
                            alertedPendingOpnameIds = alertedPendingOpnameIds + activeOpname.id
                            val submitter = activeOpname.submittedByName?.takeIf { it.isNotBlank() }
                                ?: activeOpname.performedByName?.takeIf { it.isNotBlank() }
                                ?: "Petugas"
                            val totalItems = activeOpname.details.size
                            val varianceCount = activeOpname.details.count { d ->
                                val diff = d.difference?.replace(',', '.')?.toDoubleOrNull()
                                    ?: run {
                                        val phys = d.physicalStock?.replace(',', '.')?.toDoubleOrNull()
                                        val sys = d.systemStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
                                        phys?.minus(sys)
                                    }
                                diff != null && kotlin.math.abs(diff) > 0.000001
                            }
                            orderNotifier.notifyManagerOpnameApprovalNeeded(activeOpname)
                            liveOrderAlert = LiveOrderAlert(
                                id = activeOpname.id,
                                isCashierAlert = true,
                                isPayAtCashier = false,
                                title = "🔔 Persetujuan Stock Opname Masuk",
                                message = "Sesi ${activeOpname.opnameNumber} oleh $submitter ($totalItems bahan, $varianceCount selisih) menunggu persetujuan Admin/Supervisor. Ketuk untuk langsung masuk ke menu Setujui / Tolak.",
                                actionLabel = "Setujui / Tolak",
                                targetTab = "Stock Opname"
                            )
                        }
                    }

                    // 2. Cek Permintaan Restok menunggu persetujuan / konfirmasi terima (Admin)
                    if (normalizedRole == "admin") {
                        val pendingRestocks = restockRequests.filter {
                            it.status.equals("pending", ignoreCase = true)
                        }
                        val newPendingRestocks = pendingRestocks.filter { it.id !in alertedPendingRestockIds }
                        if (newPendingRestocks.isNotEmpty()) {
                            alertedPendingRestockIds = alertedPendingRestockIds + newPendingRestocks.map { it.id }
                            val newestRestock = newPendingRestocks.first()
                            val requester = newestRestock.requestedByName?.takeIf { it.isNotBlank() } ?: "Kasir"
                            orderNotifier.notifyManagerRestockRequest(newestRestock, pendingRestocks.size)
                            liveOrderAlert = LiveOrderAlert(
                                id = newestRestock.id + 100000L,
                                isCashierAlert = true,
                                isPayAtCashier = false,
                                title = "🔔 Permintaan Restok Masuk",
                                message = "$requester mengajukan restok ${newestRestock.menuName} (+${newestRestock.quantityRequested} unit, sisa stok ${newestRestock.currentStock}). Ketuk untuk langsung masuk ke menu Setujui / Tolak Restok.",
                                actionLabel = "Setujui / Tolak",
                                targetTab = "Restok"
                            )
                        }
                    }

                    // 3. Cek Validasi Resep Menu / Resep Produksi Setengah Jadi yang menunggu validasi (Admin & Supervisor)
                    val unvalidatedMenus = menuItems.filter { menu ->
                        menu.recipeStatus != "validated" && menuRecipes.any { it.menuItemId == menu.id }
                    }
                    val newUnvalidatedMenus = unvalidatedMenus.filter { it.id !in alertedPendingMenuRecipeIds }
                    val unvalidatedPreps = ingredients.filter { ing ->
                        ing.isActive != 0 &&
                            ing.ingredientType == "semi_finished" &&
                            ing.preparationRecipeStatus != "validated" &&
                            preparationRecipes.any { it.semiFinishedIngredientId == ing.id }
                    }
                    val newUnvalidatedPreps = unvalidatedPreps.filter { it.id !in alertedPendingPrepRecipeIds }

                    if (newUnvalidatedMenus.isNotEmpty()) {
                        alertedPendingMenuRecipeIds = alertedPendingMenuRecipeIds + unvalidatedMenus.map { it.id }
                        val firstMenu = newUnvalidatedMenus.first()
                        if (liveOrderAlert == null) {
                            orderNotifier.notifyManagerRecipeValidationNeeded(
                                totalPending = unvalidatedMenus.size,
                                sampleName = firstMenu.name,
                                isMenuRecipe = true
                            )
                            liveOrderAlert = LiveOrderAlert(
                                id = firstMenu.id + 200000L,
                                isCashierAlert = true,
                                isPayAtCashier = false,
                                title = "🔔 Validasi Resep Menu Menunggu",
                                message = "Resep menu ${firstMenu.name}${if (unvalidatedMenus.size > 1) " (+${unvalidatedMenus.size - 1} menu lainnya)" else ""} perlu divalidasi Admin/Supervisor agar siap dijual. Ketuk untuk masuk ke menu Validasi Resep.",
                                actionLabel = "Validasi Resep",
                                targetTab = OrderSoundAndNotifier.TARGET_TAB_RECIPE_VALIDATION
                            )
                        }
                    } else if (newUnvalidatedPreps.isNotEmpty()) {
                        alertedPendingPrepRecipeIds = alertedPendingPrepRecipeIds + unvalidatedPreps.map { it.id }
                        val firstPrep = newUnvalidatedPreps.first()
                        if (liveOrderAlert == null) {
                            orderNotifier.notifyManagerRecipeValidationNeeded(
                                totalPending = unvalidatedPreps.size,
                                sampleName = firstPrep.name,
                                isMenuRecipe = false
                            )
                            liveOrderAlert = LiveOrderAlert(
                                id = firstPrep.id + 300000L,
                                isCashierAlert = true,
                                isPayAtCashier = false,
                                title = "🔔 Validasi Resep Produksi Menunggu",
                                message = "Resep bahan setengah jadi ${firstPrep.name} menunggu validasi Admin/Supervisor. Ketuk untuk langsung masuk ke menu Validasi Resep Produksi.",
                                actionLabel = "Validasi Produksi",
                                targetTab = OrderSoundAndNotifier.TARGET_TAB_PREP_VALIDATION
                            )
                        }
                    }

                    // 4. Cek Peringatan Stok Bahan Kritis / Habis (Admin & Supervisor)
                    val lowIngredients = ingredients.filter {
                        val cur = it.currentStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
                        val min = it.minimumStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
                        val crit = it.criticalStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
                        val threshold = maxOf(min, crit)
                        it.isActive != 0 && (cur <= 0.0 || (threshold > 0.0 && cur <= threshold))
                    }
                    val newLowIngredients = lowIngredients.filter { it.id !in alertedLowStockIngredientIds }
                    if (newLowIngredients.isNotEmpty()) {
                        alertedLowStockIngredientIds = alertedLowStockIngredientIds + lowIngredients.map { it.id }
                        val sample = newLowIngredients.first()
                        if (liveOrderAlert == null) {
                            orderNotifier.notifyManagerLowStockAlert(lowIngredients.size, sample.name)
                            liveOrderAlert = LiveOrderAlert(
                                id = sample.id + 400000L,
                                isCashierAlert = true,
                                isPayAtCashier = false,
                                title = "⚠️ Peringatan Stok Bahan Kritis (${lowIngredients.size})",
                                message = "Stok ${sample.name} (${formatQuantityDisplay(sample.currentStock)} ${sample.unit})${if (lowIngredients.size > 1) " dan ${lowIngredients.size - 1} bahan lainnya" else ""} sudah menipis/habis. Ketuk untuk ambil stok dari Gudang.",
                                actionLabel = "Periksa & Ambil Stok",
                                targetTab = OrderSoundAndNotifier.TARGET_TAB_LOW_STOCK
                            )
                        }
                    }
                }

                if (isStaffRole) {
                    val latest = withContext(Dispatchers.IO) { ApiClient.service.getCashierOrders(bearer).data }
                    staffOrders = latest
                    if (normalizedRole in listOf("barista", "chef")) {
                        val readyOrders = latest.filter { it.isReadyForBarista() }
                        if (!staffBaselineReady) {
                            knownBaristaReadyIds = readyOrders.map { it.id }.toSet()
                            staffBaselineReady = true
                        } else {
                            val newlyReady = readyOrders.filter { it.id !in knownBaristaReadyIds }
                            knownBaristaReadyIds = knownBaristaReadyIds + readyOrders.map { it.id }
                            if (newlyReady.isNotEmpty()) {
                                val newest = newlyReady.first()
                                if (activeTab != "Antrean") {
                                    unreadStaffOrderCount += newlyReady.size
                                }
                                orderNotifier.notifyBaristaOrderReadyToBrew(newest)
                                liveOrderAlert = LiveOrderAlert(
                                    id = newest.id,
                                    isCashierAlert = true,
                                    isPayAtCashier = false,
                                    title = "Pesanan Lunas Masuk · Siap Diracik",
                                    message = "Pesanan ${newest.orderNumber} dari ${newest.customerName ?: "Pelanggan"} sudah dibayar di kasir. Silakan racik dan konfirmasi selesai.",
                                    actionLabel = "Buka Antrean",
                                    targetTab = "Antrean"
                                )
                            }
                        }
                    } else if (!staffBaselineReady) {
                        knownStaffOrderIds = latest.map { it.id }.toSet()
                        staffBaselineReady = true
                    } else {
                        val incoming = latest.filter { it.id !in knownStaffOrderIds }
                        knownStaffOrderIds = knownStaffOrderIds + latest.map { it.id }
                        if (incoming.isNotEmpty()) {
                            val newest = incoming.first()
                            val payAtCashier = isPayAtCashierOrder(newest)
                            if (activeTab != "Antrean" && activeTab != "Pesanan Admin") {
                                unreadStaffOrderCount += incoming.size
                            }
                            orderNotifier.notifyCashierNewOrder(newest)
                            liveOrderAlert = LiveOrderAlert(
                                id = newest.id,
                                isCashierAlert = true,
                                isPayAtCashier = payAtCashier,
                                title = if (payAtCashier) "Pesanan Baru Masuk · Bayar di Kasir" else "Pesanan Baru Masuk · Transfer",
                                message = if (payAtCashier) {
                                    "Pesanan ${newest.orderNumber} dari ${newest.customerName ?: "Pelanggan"} (${orderPaymentMethodLabel(newest.paymentMethod)}). Tunggu pelanggan membayar dulu di kasir sebelum menyelesaikan pesanan."
                                } else {
                                    "Pesanan ${newest.orderNumber} dari ${newest.customerName ?: "Pelanggan"} (${orderPaymentMethodLabel(newest.paymentMethod)}). Silakan periksa pembayaran dan proses pesanan."
                                },
                                actionLabel = "Buka Antrean Kasir",
                                targetTab = if (normalizedRole == "admin") "Pesanan Admin" else "Antrean"
                            )
                        }
                    }
                } else if (isCustomerRole) {
                    val latest = withContext(Dispatchers.IO) { ApiClient.service.getMyOrders(bearer).data }
                    myOrders = latest
                    runCatching { withContext(Dispatchers.IO) { ApiClient.service.getMyCoins(bearer).data } }.getOrNull()?.let { coinRes ->
                        coinBalance = coinRes.coinBalance
                        coinTransactions = coinRes.transactions
                    }
                    if (!customerBaselineReady) {
                        knownCustomerPaidIds = latest.filter { it.isPaid() }.map { it.id }.toSet()
                        knownCustomerCompletedIds = latest.filter { it.isCompleted() }.map { it.id }.toSet()
                        customerBaselineReady = true
                    } else {
                        val newlyCompleted = latest.filter { it.isCompleted() && it.id !in knownCustomerCompletedIds }
                        val newlyPaid = latest.filter { it.isPaid() && !it.isCompleted() && it.id !in knownCustomerPaidIds }
                        knownCustomerCompletedIds = knownCustomerCompletedIds + newlyCompleted.map { it.id }
                        knownCustomerPaidIds = knownCustomerPaidIds + newlyPaid.map { it.id } + newlyCompleted.map { it.id }
                        if (newlyCompleted.isNotEmpty()) {
                            val finished = newlyCompleted.first()
                            orderNotifier.notifyCustomerOrderCompleted(finished)
                            paymentCelebration = PaymentSuccessCelebration(
                                orderNumber = finished.orderNumber,
                                title = "Pesanan Selesai!",
                                subtitle = "Pesanan ${finished.orderNumber} sudah siap & divalidasi. Semua status selesai & pesanan akan segera diantar.",
                                totalFormatted = rupiah(finished.totalRupiah()),
                                paymentMethodText = orderPaymentMethodLabel(finished.paymentMethod),
                                actionLabel = "Lihat Status Pesanan"
                            )
                            liveOrderAlert = LiveOrderAlert(
                                id = finished.id + 50000L,
                                isCashierAlert = false,
                                isPayAtCashier = isPayAtCashierOrder(finished),
                                title = "Pesanan Siap · Akan Segera Diantar",
                                message = "Pesanan ${finished.orderNumber} sudah siap & divalidasi. Semua status tercentang & akan segera diantar!",
                                actionLabel = "Lihat Pesanan",
                                targetTab = OrderSoundAndNotifier.TARGET_TAB_CUSTOMER_DONE
                            )
                            if (activeTab == "Pesanan") {
                                customerOrdersDoneFocusTrigger += 1
                            }
                        } else if (newlyPaid.isNotEmpty()) {
                            val accepted = newlyPaid.first()
                            orderNotifier.notifyCustomerOrderAccepted(accepted)
                            paymentCelebration = PaymentSuccessCelebration(
                                orderNumber = accepted.orderNumber,
                                title = "Pembayaran Disetujui!",
                                subtitle = "Pesanan ${accepted.orderNumber} sudah diterima & diteruskan ke Barista/Dapur untuk dibuat.",
                                totalFormatted = rupiah(accepted.totalRupiah()),
                                paymentMethodText = orderPaymentMethodLabel(accepted.paymentMethod),
                                actionLabel = "Lihat Status Pesanan"
                            )
                            liveOrderAlert = LiveOrderAlert(
                                id = accepted.id,
                                isCashierAlert = false,
                                isPayAtCashier = isPayAtCashierOrder(accepted),
                                title = "Pembayaran Diterima · Pesanan Dibuat",
                                message = "Pembayaran pesanan ${accepted.orderNumber} sudah disetujui Kasir. Pesananmu sedang diracik Barista!",
                                actionLabel = "Lihat Pesanan"
                            )
                        }
                    }
                }
                consecutiveErrors = 0
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                cycleFailed = true
                consecutiveErrors = (consecutiveErrors + 1).coerceAtMost(5)
            }
            val waitMs = nextPollingDelayMillis(
                isStaffOrManager = isStaffRole || isManagerRole,
                consecutiveErrors = if (cycleFailed) consecutiveErrors else 0
            )
            delay(waitMs)
        }
        }
    }

    val isGuestMode = token.isBlank() && authScreen == "guest"
    val isQuantroWorkspace = token.isNotBlank() && currentRole in listOf("admin", "supervisor")
    val isCustomerSurface = isGuestMode || (token.isNotBlank() && currentRole == "customer")
    val isDarkPalette = isQuantroWorkspace && dashboardDarkTheme
    val palette = when {
        isQuantroWorkspace && dashboardDarkTheme -> QuantroDarkPalette
        isQuantroWorkspace -> QuantroLightPalette
        else -> WarmCreamPalette
    }
    CompositionLocalProvider(LocalCoffeePalette provides palette) {
    MaterialTheme(
        typography = CoffeeTypography,
        colorScheme = if (isDarkPalette) darkColorScheme(
        primary = QuantroAmber,
        onPrimary = QuantroFrame,
        secondary = CoffeeGreenLight,
        background = QuantroDarkCanvas,
        surface = QuantroDarkCard,
        onSurface = Color(0xFFF2F4F8),
        surfaceVariant = QuantroDarkField,
        outline = QuantroDarkLine,
        error = CoffeeRedLight
    ) else lightColorScheme(
        primary = if (isQuantroWorkspace) Color(0xFF17191E) else PurrBrown,
        onPrimary = Color.White,
        secondary = CoffeeGreen,
        background = palette.canvas,
        surface = Color.White,
        onSurface = palette.ink,
        surfaceVariant = palette.cardAlt,
        outline = palette.cardBorder,
        error = CoffeeRed
    )) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = if (isQuantroWorkspace) palette.headerBg else palette.canvas
        ) {
            Box(Modifier.fillMaxSize()) {
                if (isCustomerSurface) {
                    CoffeeDoodleBackground()
                } else if (token.isNotBlank() && !isQuantroWorkspace) {
                    CoffeeBeanPattern()
                }
                if (token.isBlank() && !isGuestMode) {
                    if (authScreen == "welcome") {
                        WelcomeShowcasePage(
                            message = message,
                            messageIsError = messageIsError,
                            onDismissMessage = { setMessage("") },
                            onStartGuest = {
                                setMessage("")
                                activeTab = "Menu"
                                authScreen = "guest"
                            },
                            onGoLogin = {
                                setMessage("")
                                authScreen = "login"
                            }
                        )
                    } else {
                        val isRegisterScreen = authScreen == "register"
                        AuthLoginRegisterTabContent(
                            isRegisterScreen = isRegisterScreen,
                            scope = scope,
                            loading = loading,
                            message = message,
                            messageIsError = messageIsError,
                            onSwitchMode = {
                                authScreen = if (isRegisterScreen) "login" else "register"
                                setMessage("")
                            },
                            onGuestOrder = {
                                setMessage("")
                                activeTab = "Menu"
                                authScreen = "guest"
                            },
                            onSetLoading = { loading = it },
                            onSetMessage = { msg, err -> setMessage(msg, err) },
                            onSaveSession = { tok, nm, rl, em, ph -> saveSession(tok, nm, rl, em, ph) }
                        )
                    }
                } else {
                val effectiveRole = if (isGuestMode) "customer" else currentRole
                val isManagerRole = effectiveRole in listOf("admin", "supervisor")
                val pendingOpnameSession = ingredientOpnameSession?.takeIf {
                    it.status.equals("pending_approval", ignoreCase = true)
                }
                val hasPendingOpnameApproval = isManagerRole && pendingOpnameSession != null
                val pendingRestockItems = remember(restockRequests, effectiveRole) {
                    if (effectiveRole == "admin") {
                        restockRequests.filter {
                            it.status.equals("pending", ignoreCase = true) ||
                                it.status.equals("approved", ignoreCase = true)
                        }
                    } else emptyList()
                }
                val unpaidStaffOrders = remember(staffOrders, effectiveRole) {
                    if (effectiveRole == "admin") staffOrders.filter { !it.isPaid() } else emptyList()
                }
                val lowStockIngredients = remember(ingredients, isManagerRole) {
                    if (isManagerRole) {
                        ingredients.filter {
                            val cur = it.currentStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
                            val min = it.minimumStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
                            val crit = it.criticalStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
                            val threshold = maxOf(min, crit)
                            it.isActive != 0 && (cur <= 0.0 || (threshold > 0.0 && cur <= threshold))
                        }
                    } else emptyList()
                }
                val lowStockWarehouseItems = remember(warehouseItems, isManagerRole) {
                    if (isManagerRole) {
                        warehouseItems.filter {
                            val cur = it.currentStock.replace(',', '.').toDoubleOrNull() ?: 0.0
                            val min = it.minimumStock.replace(',', '.').toDoubleOrNull() ?: 0.0
                            val crit = it.criticalStock.replace(',', '.').toDoubleOrNull() ?: 0.0
                            val threshold = maxOf(min, crit)
                            cur <= 0.0 || (threshold > 0.0 && cur <= threshold)
                        }
                    } else emptyList()
                }
                val unvalidatedMenuRecipes = remember(menuItems, menuRecipes, isManagerRole) {
                    if (isManagerRole) {
                        menuItems.filter { menu ->
                            menu.recipeStatus != "validated" && menuRecipes.any { it.menuItemId == menu.id }
                        }
                    } else emptyList()
                }
                val unvalidatedPrepRecipes = remember(ingredients, preparationRecipes, isManagerRole) {
                    if (isManagerRole) {
                        ingredients.filter { ing ->
                            ing.isActive != 0 &&
                                ing.ingredientType == "semi_finished" &&
                                ing.preparationRecipeStatus != "validated" &&
                                preparationRecipes.any { it.semiFinishedIngredientId == ing.id }
                        }
                    } else emptyList()
                }
                val totalRecipeValidationsCount = unvalidatedMenuRecipes.size + unvalidatedPrepRecipes.size
                val bahanResepActionCount = lowStockIngredients.size + totalRecipeValidationsCount
                val moreMenuActionCount = (if (hasPendingOpnameApproval) 1 else 0) +
                    pendingRestockItems.size +
                    bahanResepActionCount
                val totalManagerNotificationCount = (if (hasPendingOpnameApproval) 1 else 0) +
                    pendingRestockItems.size +
                    unpaidStaffOrders.size +
                    lowStockIngredients.size +
                    lowStockWarehouseItems.size +
                    totalRecipeValidationsCount
                val customerActiveOrdersCount = remember(myOrders, effectiveRole) {
                    if (effectiveRole == "customer") {
                        myOrders.count { !it.isCompleted() && !it.isCancelled() }
                    } else 0
                }
                val staffActiveQueueCount = remember(staffOrders, unreadStaffOrderCount, effectiveRole) {
                    when (effectiveRole) {
                        "barista", "chef" -> maxOf(unreadStaffOrderCount, staffOrders.count { it.isReadyForBarista() })
                        "cashier" -> maxOf(unreadStaffOrderCount, staffOrders.count { !it.isCompleted() && !it.isCancelled() })
                        "waiter" -> maxOf(unreadStaffOrderCount, staffOrders.count { !it.isPaid() })
                        else -> 0
                    }
                }
                val headerNotificationCount = when {
                    isManagerRole -> totalManagerNotificationCount
                    effectiveRole in listOf("cashier", "waiter", "barista", "chef") -> staffActiveQueueCount
                    else -> customerActiveOrdersCount
                }
                val navItems = when (effectiveRole) {
                    "admin" -> listOf(
                        Triple("Dasbor", "Dasbor", "⌂"),
                        Triple("Menu", "Menu & Harga", "☕"),
                        Triple("Pesanan", "Pesanan Admin", "▤"),
                        Triple("Gudang", "Gudang Stok", "▦"),
                        Triple("Lainnya", "Lainnya", "⋯")
                    )
                    "cashier" -> listOf(
                        Triple("Antrean", "Antrean", "▤"),
                        Triple("Buat", "Buat Pesanan", "+"),
                        Triple("Stok", "Stok", "▥"),
                        Triple("Opname", "Stock Opname", "▣"),
                        Triple("Akun", "Akun", "♙")
                    )
                    "waiter" -> listOf(
                        Triple("Antrean", "Antrean", "▤"),
                        Triple("Buat", "Buat Pesanan", "+"),
                        Triple("Stok", "Stok", "▥"),
                        Triple("Opname", "Stock Opname", "▣"),
                        Triple("Akun", "Akun", "♙")
                    )
                    "barista" -> listOf(
                        Triple("Antrean", "Antrean", "▤"),
                        Triple("Buat", "Buat Pesanan", "+"),
                        Triple("Stok", "Stok", "▥"),
                        Triple("Opname", "Stock Opname", "▣"),
                        Triple("Akun", "Akun", "♙")
                    )
                    "chef" -> listOf(
                        Triple("Antrean", "Antrean", "▤"),
                        Triple("Produksi", "Bahan & Resep", "🥣"),
                        Triple("Gudang", "Gudang Stok", "▦"),
                        Triple("Opname", "Stock Opname", "▣"),
                        Triple("Akun", "Akun", "♙")
                    )
                    "supervisor" -> listOf(
                        Triple("Opname", "Stock Opname", "▣"),
                        Triple("Gudang", "Gudang Stok", "▦"),
                        Triple("Resep", "Bahan & Resep", "🍽"),
                        Triple("Riwayat", "Riwayat Stok", "⏱"),
                        Triple("Akun", "Akun", "♙")
                    )
                    else -> listOf(
                        Triple("Beranda", "Menu", "⌂"),
                        Triple("Favorit", "Favorit", "♡"),
                        Triple("Keranjang", "Keranjang", "🛒"),
                        Triple("Pesanan", "Pesanan", "▤"),
                        Triple("Akun", "Akun", "♙")
                    )
                }
                Column(modifier = Modifier.fillMaxSize()) {
                    AppHeader(
                        name = if (isGuestMode) "Tamu Kopi A/I" else currentName,
                        role = if (isGuestMode) "guest" else currentRole,
                        notificationCount = headerNotificationCount,
                        onNotificationClick = {
                            when {
                                isManagerRole -> showManagerNotifDialog = true
                                effectiveRole in listOf("cashier", "waiter", "barista", "chef") -> openOrdersApprovalMenu()
                                else -> activeTab = "Pesanan"
                            }
                        },
                        isDarkTheme = if (isQuantroWorkspace) dashboardDarkTheme else null,
                        onToggleTheme = if (isQuantroWorkspace) {
                            {
                                dashboardDarkTheme = !dashboardDarkTheme
                                preferences.edit { putBoolean("dashboard_dark_theme", dashboardDarkTheme) }
                            }
                        } else null
                    )
                    if (message.isNotBlank()) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                            shape = InputShape,
                            border = BorderStroke(1.dp, if (messageIsError) palette.dangerText.copy(alpha = 0.35f) else palette.successText.copy(alpha = 0.35f)),
                            colors = CardDefaults.cardColors(containerColor = if (messageIsError) palette.dangerBg else palette.successBg)
                        ) {
                            Row(Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(message, modifier = Modifier.weight(1f), color = if (messageIsError) palette.dangerText else palette.successText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                TextButton(onClick = { message = "" }) { Text("Tutup", color = palette.ink, fontSize = 11.sp) }
                            }
                        }
                    }

                    val contentModifier = if (isQuantroWorkspace) {
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                            .background(palette.canvas)
                    } else {
                        Modifier.weight(1f).fillMaxWidth()
                    }
                    Box(modifier = contentModifier) {
                        when (activeTab) {
                            "Menu" -> MenuPage(
                                items = menuItems,
                                categories = categories,
                                isInitialLoading = catalogInitialLoading,
                                isOfflineError = catalogOfflineError,
                                lastUpdatedTime = lastCatalogSyncTime,
                                favoriteIds = favoriteMenuIds,
                                cartItemCount = cart.sumOf { it.quantity },
                                cartTotalRupiah = cart.sumOf { it.lineTotal(serviceType) },
                                coinBalance = coinBalance,
                                isLoggedInCustomer = token.isNotBlank() && currentRole == "customer",
                                onOpenCoins = {
                                    if (token.isNotBlank() && currentRole == "customer") {
                                        activeTab = if (coinBalance > 0) "Keranjang" else "Akun"
                                    } else {
                                        authScreen = "login"
                                    }
                                },
                                onToggleFavorite = { toggleFavoriteMenu(it) },
                                onOpenCart = { activeTab = "Keranjang" },
                                onOpenSavedOrders = { activeTab = "Pesanan" },
                                onRetryLoad = {
                                    scope.launch {
                                        catalogInitialLoading = true
                                        try {
                                            coroutineScope {
                                                val dM = async(Dispatchers.IO) { ApiClient.service.getMenuItems().data }
                                                val dC = async(Dispatchers.IO) { ApiClient.service.getCategories().data }
                                                menuItems = dM.await()
                                                categories = dC.await()
                                            }
                                            catalogOfflineError = false
                                            lastCatalogSyncTime = SimpleDateFormat("HH:mm 'WIB'", idLocale).apply { timeZone = jakartaTimeZone }.format(java.util.Date())
                                        } catch (_: Exception) {
                                            if (menuItems.isEmpty()) catalogOfflineError = true
                                        } finally {
                                            catalogInitialLoading = false
                                        }
                                    }
                                },
                                onAdd = { item -> openMenuOptions(item) }
                            )
                            "Favorit" -> CustomerFavoritesPage(
                                menuItems = menuItems,
                                favoriteIds = favoriteMenuIds,
                                onToggleFavorite = { toggleFavoriteMenu(it) },
                                onAddMenu = { item -> openMenuOptions(item) },
                                onExploreMenu = { activeTab = "Menu" },
                                onSeeBestSellers = { activeTab = "Menu" },
                                productCardContent = { item, mod ->
                                    MenuProductCard(
                                        item = item,
                                        isFavorite = item.id in favoriteMenuIds,
                                        onToggleFavorite = { toggleFavoriteMenu(item.id) },
                                        onAdd = { openMenuOptions(item) },
                                        modifier = mod
                                    )
                                }
                            )
                            "Keranjang" -> CustomerCartTabContent(
                                token = token,
                                currentPhone = currentPhone,
                                scope = scope,
                                loading = loading,
                                cart = cart,
                                menuItems = menuItems,
                                serviceType = serviceType,
                                tableNumber = tableNumber,
                                paymentMethod = paymentMethod,
                                customerName = customerName,
                                orderNotes = orderNotes,
                                activeTransferDestinations = activeTransferDestinations,
                                selectedTransferDestinationId = selectedTransferDestinationId,
                                coinBalance = coinBalance,
                                coinRewardType = coinRewardType,
                                redeemCoins = redeemCoins,
                                selectedFreeRewardMenuId = selectedFreeRewardMenuId,
                                freeRewardTemperature = freeRewardTemperature,
                                onSetLoading = { loading = it },
                                onSetMessage = { msg, err -> setMessage(msg, err) },
                                onSetAuthScreen = { authScreen = it },
                                onSetActiveTab = { activeTab = it },
                                onUpdateCart = { cart = it },
                                onUpdateCustomerName = { customerName = it },
                                onUpdateServiceType = { serviceType = it },
                                onUpdateTableNumber = { tableNumber = it },
                                onUpdatePaymentMethod = { paymentMethod = it },
                                onUpdateOrderNotes = { orderNotes = it },
                                onUpdateSelectedTransferDestinationId = { selectedTransferDestinationId = it },
                                onUpdateCoinRewardType = { coinRewardType = it },
                                onUpdateRedeemCoins = { redeemCoins = it },
                                onUpdateFreeRewardMenu = { menuId, temp ->
                                    selectedFreeRewardMenuId = menuId
                                    freeRewardTemperature = temp
                                },
                                onRefreshCoins = {
                                    if (token.isNotBlank() && currentRole == "customer") {
                                        scope.launch {
                                            runCatching { withContext(Dispatchers.IO) { ApiClient.service.getMyCoins("Bearer $token").data } }.getOrNull()?.let { coinRes ->
                                                coinBalance = coinRes.coinBalance
                                                coinTransactions = coinRes.transactions
                                            }
                                        }
                                    }
                                },
                                onUpdateMyOrders = { myOrders = it },
                                onOpenMenuOptions = { openMenuOptions(it) }
                            )
                            "Pesanan" -> if (isGuestMode) {
                                GuestAuthPromptPage(
                                    title = "Riwayat & Status Pesanan",
                                    subtitle = "Masuk atau daftar akun pelanggan Kopi A/I untuk membuat pesanan dan memantau status penyajian secara langsung.",
                                    onGoLogin = { setMessage(""); authScreen = "login" },
                                    onGoRegister = { setMessage(""); authScreen = "register" },
                                    onBackWelcome = { setMessage(""); authScreen = "welcome" }
                                )
                            } else OrdersPage(
                                orders = myOrders,
                                isStaff = false,
                                role = currentRole,
                                busy = loading,
                                focusDoneTrigger = customerOrdersDoneFocusTrigger,
                                onRefresh = {
                                    scope.launch { try { myOrders = ApiClient.service.getMyOrders("Bearer $token").data } catch (e: Exception) { setMessage(apiError(e), true) } }
                                },
                                onPaid = {},
                                onCancel = { _, _ -> },
                                onOrderNow = { activeTab = "Menu" }
                            )
                            "Antrean", "Pesanan Admin" -> StaffOrdersTabContent(
                                token = token,
                                currentRole = currentRole,
                                scope = scope,
                                loading = loading,
                                ordersApprovalFocusTrigger = ordersApprovalFocusTrigger,
                                staffOrders = staffOrders,
                                orderNotifier = orderNotifier,
                                onSetLoading = { loading = it },
                                onSetMessage = { msg, err -> setMessage(msg, err) },
                                onUpdateStaffOrders = { staffOrders = it },
                                onShowPaymentCelebration = { paymentCelebration = it }
                            )
                            "Buat Pesanan" -> StaffCreateOrderTabContent(
                                token = token,
                                scope = scope,
                                loading = loading,
                                menuItems = menuItems,
                                cart = cart,
                                customerName = customerName,
                                serviceType = serviceType,
                                tableNumber = tableNumber,
                                orderNotes = orderNotes,
                                onSetLoading = { loading = it },
                                onSetMessage = { msg, err -> setMessage(msg, err) },
                                onSetActiveTab = { activeTab = it },
                                onUpdateCart = { cart = it },
                                onUpdateCustomerName = { customerName = it },
                                onUpdateServiceType = { serviceType = it },
                                onUpdateTableNumber = { tableNumber = it },
                                onUpdateOrderNotes = { orderNotes = it },
                                onUpdateStaffOrders = { staffOrders = it },
                                onUpdateMenuItems = { menuItems = it },
                                onOpenMenuOptions = { openMenuOptions(it) }
                            )
                            "Stok" -> StockPage(menuItems, restockQuantity, onQuantity = { restockQuantity = it }, onRequest = { item ->
                                val quantity = restockQuantity.toIntOrNull()
                                if (quantity == null || quantity < 1) { setMessage("Jumlah restok harus angka minimal 1.", true) }
                                else scope.launch {
                                    loading = true
                                    try {
                                        val response = ApiClient.service.requestRestock("Bearer $token", RestockRequest(item.id, quantity, "Permintaan restok dari aplikasi kasir"))
                                        setMessage(response.message ?: "Permintaan dikirim.")
                                    } catch (e: Exception) { setMessage(apiError(e), true) }
                                    finally { loading = false }
                                }
                            })
                            "Dasbor" -> AdminDashboardTabContent(
                                token = token,
                                currentRole = currentRole,
                                scope = scope,
                                dashboard = dashboard,
                                financeChart = financeChart,
                                financePeriod = financePeriod,
                                expenses = expenses,
                                pendingOpnameSession = pendingOpnameSession,
                                pendingRestockCount = pendingRestockItems.size,
                                unpaidOrderCount = unpaidStaffOrders.size,
                                lowStockIngredientCount = lowStockIngredients.size,
                                pendingRecipeValidationCount = totalRecipeValidationsCount,
                                hasUnvalidatedMenuRecipes = unvalidatedMenuRecipes.isNotEmpty(),
                                onOpenPendingOpname = { openOpnameApprovalMenu() },
                                onOpenPendingRestock = { openRestockApprovalMenu() },
                                onOpenUnpaidOrders = { openOrdersApprovalMenu() },
                                onOpenLowStock = { openLowStockIngredientsMenu() },
                                onOpenMenuRecipeValidation = { openRecipeValidationMenu() },
                                onOpenPrepRecipeValidation = { openPrepRecipeValidationMenu() },
                                onSetLoading = { loading = it },
                                onSetMessage = { msg, err -> setMessage(msg, err) },
                                onUpdateDashboard = { dashboard = it },
                                onUpdateFinanceChart = { financeChart = it },
                                onUpdateFinancePeriod = { financePeriod = it },
                                onUpdateExpenses = { expenses = it },
                                onUpdateIngredientOpnameSession = { ingredientOpnameSession = it },
                                onUpdateRestockRequests = { restockRequests = it },
                                onUpdateStaffOrders = { staffOrders = it },
                                onUpdateIngredients = { ingredients = it }
                            )
                            "Pembayaran & Tujuan Transfer" -> if (currentRole == "admin") AdminPaymentsPage(
                                payments = adminPayments,
                                transferDestinations = activeTransferDestinations,
                                onReload = {
                                    scope.launch {
                                        loading = true
                                        try {
                                            adminPayments = ApiClient.service.getAdminPayments("Bearer $token").data
                                            adminTransferDestinations = ApiClient.service.getAdminTransferDestinations("Bearer $token").data
                                            activeTransferDestinations = adminTransferDestinations.filter { it.isActive != 0 }
                                        } catch (e: Exception) { setMessage(apiError(e), true) }
                                        finally { loading = false }
                                    }
                                },
                                onManageDestinations = { activeTab = "Tujuan Transfer" }
                            ) else EmptyCard("Menu pembayaran hanya tersedia untuk Admin Utama.")
                            "Menu & Harga" -> AdminMenuTabContent(
                                context = context,
                                token = token,
                                scope = scope,
                                menuItems = menuItems,
                                categories = categories,
                                adminCategories = adminCategories,
                                adminMenuImageUris = adminMenuImageUris,
                                onPickImages = { menuImagePicker.launch("image/*") },
                                onReplaceImage = { item -> replacingMenuImageId = item.id; replaceMenuImagePicker.launch("image/*") },
                                onSetLoading = { loading = it },
                                onSetMessage = { msg, err -> setMessage(msg, err) },
                                onUpdateMenuItems = { menuItems = it },
                                onUpdateCategories = { categories = it },
                                onUpdateAdminCategories = { adminCategories = it },
                                onUpdateAdminMenuImageUris = { adminMenuImageUris = it }
                            )
                            "Tujuan Transfer" -> TransferDestinationTabContent(
                                token = token,
                                scope = scope,
                                loading = loading,
                                adminTransferDestinations = adminTransferDestinations,
                                selectedTransferDestinationId = selectedTransferDestinationId,
                                onSetLoading = { loading = it },
                                onSetMessage = { msg, err -> setMessage(msg, err) },
                                onSetActiveTab = { activeTab = it },
                                onUpdateAdminDestinations = { adminTransferDestinations = it },
                                onUpdateActiveDestinations = { activeTransferDestinations = it },
                                onUpdateSelectedId = { selectedTransferDestinationId = it }
                            )
                            "Stock Opname" -> StockOpnameTabContent(
                                token = token,
                                currentRole = currentRole,
                                currentName = currentName,
                                scope = scope,
                                loading = loading,
                                opnameApprovalFocusTrigger = opnameApprovalFocusTrigger,
                                ingredientOpnameSession = ingredientOpnameSession,
                                ingredientOpnameHistory = ingredientOpnameHistory,
                                ingredients = ingredients,
                                ingredientOpnameCounts = ingredientOpnameCounts,
                                ingredientOpnameReasons = ingredientOpnameReasons,
                                ingredientOpnameNotes = ingredientOpnameNotes,
                                onSetLoading = { loading = it },
                                onSetMessage = { msg, err -> setMessage(msg, err) },
                                onUpdateSession = { ingredientOpnameSession = it },
                                onUpdateHistory = { ingredientOpnameHistory = it },
                                onUpdateIngredients = { ingredients = it },
                                onUpdateCounts = { ingredientOpnameCounts = it },
                                onUpdateReasons = { ingredientOpnameReasons = it },
                                onUpdateNotes = { ingredientOpnameNotes = it },
                                onIncrementApprovalFocus = { opnameApprovalFocusTrigger += 1 },
                                onShowLiveOrderAlert = { liveOrderAlert = it }
                            )
                            "Gudang Stok" -> WarehouseStockTabContent(
                                token = token,
                                currentRole = currentRole,
                                scope = scope,
                                loading = loading,
                                warehouseItems = warehouseItems,
                                warehouseMovements = warehouseMovements,
                                onSetLoading = { loading = it },
                                onShowInventoryResult = { msg, err -> showInventoryResult(msg, err) },
                                onUpdateWarehouseItems = { warehouseItems = it },
                                onUpdateWarehouseMovements = { warehouseMovements = it }
                            )
                            "Bahan & Resep" -> IngredientRecipeTabContent(
                                token = token,
                                currentRole = currentRole,
                                scope = scope,
                                loading = loading,
                                ingredientRecipeTargetSubTab = ingredientRecipeTargetSubTab,
                                ingredientRecipeFocusTrigger = ingredientRecipeFocusTrigger,
                                ingredientRecipeFocusId = ingredientRecipeFocusId,
                                ingredients = ingredients,
                                warehouseItems = warehouseItems,
                                warehouseMovements = warehouseMovements,
                                ingredientCategories = ingredientCategories,
                                selectedIngredientCategoryId = selectedIngredientCategoryId,
                                menuItems = menuItems,
                                menuRecipes = menuRecipes,
                                selectedRecipeMenuId = selectedRecipeMenuId,
                                recipeQuantityInputs = recipeQuantityInputs,
                                preparationRecipes = preparationRecipes,
                                preparationRecipeInputs = preparationRecipeInputs,
                                ingredientProductions = ingredientProductions,
                                recentStockPurchases = recentStockPurchases,
                                inventoryReportSnapshots = inventoryReportSnapshots,
                                onSetLoading = { loading = it },
                                onSetMessage = { msg, err -> setMessage(msg, err) },
                                onShowInventoryResult = { msg, err -> showInventoryResult(msg, err) },
                                onUpdateIngredients = { ingredients = it },
                                onUpdateWarehouseItems = { warehouseItems = it },
                                onUpdateWarehouseMovements = { warehouseMovements = it },
                                onUpdateSelectedIngredientCategoryId = { selectedIngredientCategoryId = it },
                                onUpdateMenuItems = { menuItems = it },
                                onUpdateMenuRecipes = { menuRecipes = it },
                                onUpdateSelectedRecipeMenuId = { selectedRecipeMenuId = it },
                                onUpdateRecipeQuantityInputs = { recipeQuantityInputs = it },
                                onUpdatePreparationRecipes = { preparationRecipes = it },
                                onUpdatePreparationRecipeInputs = { preparationRecipeInputs = it },
                                onUpdateIngredientProductions = { ingredientProductions = it },
                                onUpdateRecentStockPurchases = { recentStockPurchases = it },
                                onUpdateInventoryReportSnapshots = { inventoryReportSnapshots = it }
                            )
                            "Daftar Belanja" -> ShoppingListTabContent(
                                token = token,
                                currentRole = currentRole,
                                scope = scope,
                                loading = loading,
                                shoppingListItems = shoppingListItems,
                                warehouseItems = warehouseItems,
                                onSetLoading = { loading = it },
                                onSetMessage = { msg, err -> setMessage(msg, err) },
                                onUpdateShoppingListItems = { shoppingListItems = it }
                            )
                            "Restok" -> AdminRestockPage(
                                restockRequests,
                                focusApprovalTrigger = restockApprovalFocusTrigger,
                                onReview = { item, decision ->
                                    scope.launch {
                                        loading = true
                                        try {
                                            val result = ApiClient.service.reviewRestock("Bearer $token", item.id, RestockReviewRequest(decision))
                                            setMessage(result.message ?: "Permintaan ditinjau.")
                                            restockRequests = ApiClient.service.getRestockRequests("Bearer $token").data
                                            menuItems = ApiClient.service.getMenuItems().data
                                        } catch (e: Exception) { setMessage(apiError(e), true) }
                                        finally { loading = false }
                                    }
                                }
                            )
                            "Riwayat Stok" -> StockMovementPage(stockMovements)
                            "Pegawai" -> StaffManagementTabContent(
                                token = token,
                                scope = scope,
                                staffList = staffList,
                                onSetLoading = { loading = it },
                                onSetMessage = { msg, err -> setMessage(msg, err) },
                                onUpdateStaffList = { staffList = it },
                                onUpdateDashboard = { dashboard = it }
                            )
                            "Akun" -> if (isGuestMode) {
                                GuestAuthPromptPage(
                                    title = "Akun Mode Tamu",
                                    subtitle = "Anda sedang menjelajahi menu Kopi A/I sebagai tamu. Masuk atau buat akun untuk menyelesaikan pesanan dan menyimpan riwayat transaksi.",
                                    onGoLogin = { setMessage(""); authScreen = "login" },
                                    onGoRegister = { setMessage(""); authScreen = "register" },
                                    onBackWelcome = { setMessage(""); authScreen = "welcome" }
                                )
                            } else AccountPage(
                                name = currentName,
                                email = currentEmail,
                                phone = currentPhone,
                                role = currentRole,
                                coinBalance = coinBalance,
                                coinTransactions = coinTransactions,
                                onUseCoins = {
                                    if (coinBalance > 0) {
                                        if (cart.isEmpty()) coinRewardType = "free_item"
                                        activeTab = "Keranjang"
                                    } else {
                                        activeTab = "Menu"
                                    }
                                },
                                onLogout = { doLogout() }
                            )
                            else -> MenuPage(
                                items = menuItems,
                                categories = categories,
                                isInitialLoading = catalogInitialLoading,
                                isOfflineError = catalogOfflineError,
                                lastUpdatedTime = lastCatalogSyncTime,
                                favoriteIds = favoriteMenuIds,
                                cartItemCount = cart.sumOf { it.quantity },
                                cartTotalRupiah = cart.sumOf { it.lineTotal(serviceType) },
                                coinBalance = coinBalance,
                                isLoggedInCustomer = token.isNotBlank() && currentRole == "customer",
                                onOpenCoins = {
                                    if (token.isNotBlank() && currentRole == "customer") {
                                        activeTab = if (coinBalance > 0) "Keranjang" else "Akun"
                                    } else {
                                        authScreen = "login"
                                    }
                                },
                                onToggleFavorite = { toggleFavoriteMenu(it) },
                                onOpenCart = { activeTab = "Keranjang" },
                                onOpenSavedOrders = { activeTab = "Pesanan" },
                                onRetryLoad = {},
                                onAdd = { item -> openMenuOptions(item) }
                            )
                        }
                    }
                    if (loading) Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.Center) { CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = palette.accent) }
                    HorizontalDivider(color = palette.divider, thickness = 1.dp)
                    NavigationBar(
                        containerColor = palette.navBg,
                        tonalElevation = 0.dp
                    ) {
                        navItems.forEach { item ->
                            val isMore = item.second == "Lainnya"
                            val isMoreTab = navItems.none { it.second == activeTab }
                            val isStaffQueueTab = item.second == "Antrean" || item.second == "Pesanan Admin"
                            val isOpnameTab = item.second == "Stock Opname"
                            val isBahanResepTab = item.second == "Bahan & Resep"
                            val isGudangTab = item.second == "Gudang Stok"
                            val isCustomerCartTab = item.second == "Keranjang" && effectiveRole == "customer"
                            val isCustomerOrdersTab = item.second == "Pesanan" && effectiveRole == "customer"
                            val queueBadgeCount = if (effectiveRole == "admin") {
                                maxOf(unreadStaffOrderCount, unpaidStaffOrders.size)
                            } else maxOf(unreadStaffOrderCount, staffActiveQueueCount)
                            val badgeCount = when {
                                isStaffQueueTab -> queueBadgeCount
                                isOpnameTab && hasPendingOpnameApproval -> 1
                                isBahanResepTab && isManagerRole -> bahanResepActionCount
                                isGudangTab && isManagerRole -> lowStockWarehouseItems.size
                                isMore && isManagerRole -> moreMenuActionCount
                                isCustomerCartTab -> cart.sumOf { it.quantity }
                                isCustomerOrdersTab -> customerActiveOrdersCount
                                else -> 0
                            }
                            NavigationBarItem(
                                selected = if (isMore) isMoreTab else activeTab == item.second,
                                onClick = {
                                    if (isMore) {
                                        showMoreMenu = true
                                    } else {
                                        activeTab = item.second
                                        if (isStaffQueueTab) {
                                            unreadStaffOrderCount = 0
                                            if (unpaidStaffOrders.isNotEmpty()) ordersApprovalFocusTrigger += 1
                                        }
                                        if (isOpnameTab && hasPendingOpnameApproval) opnameApprovalFocusTrigger += 1
                                    }
                                },
                                icon = {
                                    Box(contentAlignment = Alignment.TopEnd) {
                                        Icon(
                                            imageVector = navTabIcon(item.second),
                                            contentDescription = item.first,
                                            modifier = Modifier.size(21.dp)
                                        )
                                        if (badgeCount > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFFDC2626)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = if (badgeCount > 9) "9+" else "$badgeCount",
                                                    color = Color.White,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                },
                                label = { Text(item.first, fontSize = 10.sp, maxLines = 1, softWrap = false, fontWeight = if ((if (isMore) isMoreTab else activeTab == item.second)) FontWeight.Bold else FontWeight.Medium) },
                                alwaysShowLabel = true,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = palette.navSelected,
                                    selectedTextColor = palette.navSelected,
                                    indicatorColor = palette.navIndicator,
                                    unselectedIconColor = palette.navUnselected,
                                    unselectedTextColor = palette.navUnselected
                                )
                            )
                        }
                    }
                }
                }
                LiveOrderAlertBanner(
                    alert = liveOrderAlert,
                    onAction = {
                        val currentAlert = liveOrderAlert
                        liveOrderAlert = null
                        val targetTab = currentAlert?.targetTab
                        if (!targetTab.isNullOrBlank()) {
                            navigateToNotificationTarget(targetTab)
                        } else if (currentAlert?.isCashierAlert == true) {
                            openOrdersApprovalMenu()
                        } else {
                            activeTab = "Pesanan"
                        }
                    },
                    onDismiss = { liveOrderAlert = null },
                    modifier = Modifier.align(Alignment.TopCenter)
                )
                PaymentSuccessAnimationOverlay(
                    celebration = paymentCelebration,
                    onAction = {
                        val currentCelebration = paymentCelebration
                        paymentCelebration = null
                        if (currentRole == "customer") {
                            activeTab = "Pesanan"
                            if (currentCelebration?.title?.contains("Selesai", ignoreCase = true) == true) {
                                customerOrdersDoneFocusTrigger += 1
                            }
                        } else if (currentRole == "admin") {
                            activeTab = "Pesanan Admin"
                        } else {
                            activeTab = "Antrean"
                        }
                    },
                    onDismiss = { paymentCelebration = null }
                )
            }
        }

        if (showMoreMenu && token.isNotBlank() && currentRole == "admin") {
            AdminMoreMenuDialog(
                activeTab = activeTab,
                ingredientOpnameSession = ingredientOpnameSession,
                restockRequests = restockRequests,
                ingredients = ingredients,
                menuItems = menuItems,
                menuRecipes = menuRecipes,
                preparationRecipes = preparationRecipes,
                onDismiss = { showMoreMenu = false },
                onSelectTab = { dest ->
                    activeTab = dest
                    showMoreMenu = false
                },
                onOpenOpnameApproval = { openOpnameApprovalMenu() },
                onOpenRestockApproval = { openRestockApprovalMenu() },
                onOpenRecipeValidation = { openRecipeValidationMenu() },
                onOpenPrepRecipeValidation = { openPrepRecipeValidationMenu() },
                onOpenLowStockIngredients = { openLowStockIngredientsMenu() },
                onOpenWebQr = {
                    showMoreMenu = false
                    runCatching {
                        val qrIntent = Intent(Intent.ACTION_VIEW, Uri.parse("${ApiClient.webBaseOrigin()}/qr"))
                        context.startActivity(qrIntent)
                    }.onFailure {
                        setMessage("Buka ${ApiClient.webBaseOrigin()}/qr di browser untuk mencetak QR pesanan web.", false)
                    }
                },
                onLogout = {
                    showMoreMenu = false
                    doLogout()
                }
            )
        }

        if (showManagerNotifDialog && token.isNotBlank() && currentRole in listOf("admin", "supervisor")) {
            ManagerNotificationCenterDialog(
                currentRole = currentRole,
                ingredientOpnameSession = ingredientOpnameSession,
                restockRequests = restockRequests,
                staffOrders = staffOrders,
                menuItems = menuItems,
                menuRecipes = menuRecipes,
                ingredients = ingredients,
                preparationRecipes = preparationRecipes,
                warehouseItems = warehouseItems,
                onDismiss = { showManagerNotifDialog = false },
                onOpenOpnameApproval = { openOpnameApprovalMenu() },
                onOpenRestockApproval = { openRestockApprovalMenu() },
                onOpenOrdersApproval = { openOrdersApprovalMenu() },
                onOpenRecipeValidation = { openRecipeValidationMenu(it) },
                onOpenPrepRecipeValidation = { openPrepRecipeValidationMenu(it) },
                onOpenLowStockIngredients = { openLowStockIngredientsMenu(it) },
                onNavigateTarget = { navigateToNotificationTarget(it) }
            )
        }

        if (inventoryResultMessage.isNotBlank()) {
            AlertDialog(
                onDismissRequest = {
                    inventoryResultMessage = ""
                    message = ""
                },
                containerColor = palette.card,
                tonalElevation = 0.dp,
                shape = CardShapeLarge,
                title = {
                    Text(
                        if (inventoryResultIsError) "Gagal" else "Berhasil",
                        color = if (inventoryResultIsError) palette.dangerText else palette.successText,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = { Text(inventoryResultMessage, color = palette.ink) },
                confirmButton = {
                    TextButton(onClick = {
                        inventoryResultMessage = ""
                        message = ""
                    }) { Text("Tutup", color = palette.accent) }
                }
            )
        }

        if (selectedMenu != null && (token.isNotBlank() || authScreen == "guest")) {
            val item = selectedMenu!!
            MenuOptionsDialog(
                item = item, serviceType = serviceType, temperature = selectedTemperature, cup = selectedCup, quantity = selectedQuantity,
                onTemperature = { selectedTemperature = it }, onCup = { selectedCup = it }, onQuantity = { selectedQuantity = it },
                onDismiss = { selectedMenu = null },
                onAdd = {
                    val qty = selectedQuantity.toIntOrNull() ?: 1
                    if (qty !in 1..50) setMessage("Jumlah menu harus 1 sampai 50.", true)
                    else {
                        val availableTemps = item.availableTemperatureOptions()
                        val chosenTemp = if (item.isDrink()) {
                            selectedTemperature.takeIf { it in availableTemps } ?: availableTemps.firstOrNull()
                        } else null
                        val line = CartLine(item, qty, chosenTemp, selectedCup)
                        val existing = cart.firstOrNull { sameLine(it, line) }
                        cart = if (existing == null) cart + line else cart.map { if (sameLine(it, line)) it.copy(quantity = it.quantity + qty) else it }
                        setMessage("${item.name} ditambahkan ke keranjang.")
                        selectedMenu = null
                        if (currentRole == "customer") activeTab = "Keranjang"
                    }
                }
            )
        }
    }
    }
}

private fun navTabIcon(targetTab: String): ImageVector = when (targetTab) {
    "Dasbor" -> Icons.Rounded.BarChart
    "Menu", "Menu & Harga" -> Icons.Rounded.LocalCafe
    "Favorit" -> Icons.Rounded.FavoriteBorder
    "Keranjang" -> Icons.Rounded.ShoppingCart
    "Pesanan", "Pesanan Admin", "Antrean" -> Icons.AutoMirrored.Rounded.ReceiptLong
    "Buat Pesanan" -> Icons.Rounded.AddCircleOutline
    "Gudang Stok", "Stok" -> Icons.Rounded.Inventory2
    "Stock Opname" -> Icons.AutoMirrored.Rounded.FactCheck
    "Bahan & Resep" -> Icons.Rounded.RestaurantMenu
    "Riwayat Stok" -> Icons.Rounded.History
    "Lainnya" -> Icons.Rounded.MoreHoriz
    "Akun" -> Icons.Rounded.Person
    else -> Icons.Rounded.Home
}
