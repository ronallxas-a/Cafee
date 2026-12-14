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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalDrink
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


@Composable
internal fun StaffOrderPage(
    menuItems: List<MenuItemDto>, cart: List<CartLine>, customerName: String, serviceType: String, tableNumber: String, notes: String, busy: Boolean,
    onCustomerName: (String) -> Unit, onServiceType: (String) -> Unit, onTableNumber: (String) -> Unit, onNotes: (String) -> Unit,
    onChooseMenu: (MenuItemDto) -> Unit, onIncrement: (CartLine) -> Unit, onDecrement: (CartLine) -> Unit, onRemove: (CartLine) -> Unit, onSubmit: () -> Unit
) {
    CartPage(
        cart = cart, menuItems = menuItems, serviceType = serviceType, tableNumber = tableNumber, paymentMethod = "cash",
        customerName = customerName, orderNotes = notes, isStaffOrder = true, busy = busy,
        onCustomerName = onCustomerName, onServiceType = onServiceType, onTableNumber = onTableNumber,
        onPaymentMethod = {}, onNotes = onNotes, onAddMenu = onChooseMenu,
        onIncrement = onIncrement, onDecrement = onDecrement, onRemove = onRemove, onSubmit = onSubmit
    )
}

@Composable
internal fun OrdersPage(
    orders: List<OrderDto>,
    isStaff: Boolean,
    role: String = "customer",
    canMarkPaid: Boolean = isStaff,
    canMarkCompleted: Boolean = false,
    busy: Boolean,
    focusUnpaidTrigger: Int = 0,
    focusDoneTrigger: Int = 0,
    onRefresh: () -> Unit,
    onPaid: (OrderDto) -> Unit,
    onComplete: (OrderDto) -> Unit = {},
    onCancel: (OrderDto, String) -> Unit,
    onOrderNow: () -> Unit = {}
) {
    val p = LocalCoffeePalette.current
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var cancelTarget by remember { mutableStateOf<OrderDto?>(null) }
    var confirmPayTarget by remember { mutableStateOf<OrderDto?>(null) }
    var confirmCompleteTarget by remember { mutableStateOf<OrderDto?>(null) }
    val isBaristaQueue = isStaff && role.lowercase() in listOf("barista", "chef", "cook", "koki")
    val isCashierValidator = isStaff && canMarkCompleted && !isBaristaQueue
    var statusFilter by remember(isStaff, isBaristaQueue) {
        mutableStateOf(
            when {
                isBaristaQueue -> "preparing"
                isStaff -> "all"
                else -> "active"
            }
        )
    }
    val unpaidCount = remember(orders) { orders.count { !it.isPaid() } }
    val paidCount = remember(orders) { orders.count { it.isPaid() } }
    val readyForBaristaCount = remember(orders) { orders.count { it.isReadyForBarista() } }
    val staffCompletedCount = remember(orders) { orders.count { it.isCompleted() && !it.isCancelled() } }
    val customerActiveCount = remember(orders) {
        orders.count { !it.isCompleted() && !it.isCancelled() }
    }
    val customerDoneCount = remember(orders) {
        orders.count { it.isCompleted() && !it.isCancelled() }
    }
    val customerCancelledCount = remember(orders) {
        orders.count { it.isCancelled() }
    }
    val filteredOrders = remember(orders, statusFilter, isStaff) {
        if (isStaff) {
            when (statusFilter) {
                "preparing" -> orders.filter { it.isReadyForBarista() }
                "completed" -> orders.filter { it.isCompleted() && !it.isCancelled() }
                "unpaid" -> orders.filter { !it.isPaid() }
                "paid" -> orders.filter { it.isPaid() }
                else -> orders
            }
        } else {
            when (statusFilter) {
                "active" -> orders.filter { !it.isCompleted() && !it.isCancelled() }
                "done" -> orders.filter { it.isCompleted() && !it.isCancelled() }
                "cancelled" -> orders.filter { it.isCancelled() }
                else -> orders
            }
        }
    }
    LaunchedEffect(focusUnpaidTrigger, unpaidCount, readyForBaristaCount, isBaristaQueue, canMarkCompleted) {
        if (focusUnpaidTrigger > 0) {
            if (isBaristaQueue && readyForBaristaCount > 0) {
                statusFilter = "preparing"
                runCatching { listState.animateScrollToItem(0) }
            } else if (!isBaristaQueue && unpaidCount > 0) {
                statusFilter = "unpaid"
                runCatching { listState.animateScrollToItem(1) }
            } else if (!isBaristaQueue && canMarkCompleted && readyForBaristaCount > 0) {
                statusFilter = "preparing"
                runCatching { listState.animateScrollToItem(0) }
            }
        }
    }
    LaunchedEffect(focusDoneTrigger, customerDoneCount, isStaff) {
        if (!isStaff && focusDoneTrigger > 0 && customerDoneCount > 0) {
            statusFilter = "done"
            runCatching { listState.animateScrollToItem(0) }
        }
    }
    val tableOrders = remember(orders, role) {
        if (role.lowercase() == "waiter") orders.filter { !it.tableNumber.isNullOrBlank() }.distinctBy { it.tableNumber }
        else emptyList()
    }
    val heading = when (role.lowercase()) {
        "barista" -> "Antrean Racikan Barista"
        "waiter" -> "Monitor Meja & Antrean"
        "chef", "cook", "koki" -> "Antrean Masak Dapur"
        else -> if (isStaff) "Antrean Pesanan" else "Pesanan"
    }
    val trackedOrder = remember(orders, filteredOrders, statusFilter, isStaff) {
        if (!isStaff && statusFilter != "cancelled") {
            when (statusFilter) {
                "done" -> filteredOrders.firstOrNull()
                else -> orders.firstOrNull { !it.isCompleted() && !it.isCancelled() }
                    ?: orders.firstOrNull { it.isCompleted() && !it.isCancelled() }
            }
        } else null
    }
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().padding(horizontal = 15.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 13.dp)
    ) {
        item {
            Column {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(heading, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = CoffeeDisplayFont, color = p.ink)
                        Text(if (isStaff) "Periksa rincian pesanan & konfirmasi operasional." else "Pantau pesanan aktif & riwayat", color = p.muted, fontSize = 12.sp)
                    }
                    TextButton(onClick = onRefresh, enabled = !busy) { Text("↻", fontSize = 20.sp, color = p.accent) }
                }
                if (isStaff) {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        if (isBaristaQueue) {
                            FilterChip(selected = statusFilter == "preparing", onClick = { statusFilter = "preparing" }, label = { Text("Perlu Diracik ($readyForBaristaCount)", fontSize = 11.sp) }, colors = p.chipColors())
                            FilterChip(selected = statusFilter == "completed", onClick = { statusFilter = "completed" }, label = { Text("Selesai ($staffCompletedCount)", fontSize = 11.sp) }, colors = p.chipColors())
                            FilterChip(selected = statusFilter == "all", onClick = { statusFilter = "all" }, label = { Text("Semua (${orders.size})", fontSize = 11.sp) }, colors = p.chipColors())
                        } else {
                            FilterChip(selected = statusFilter == "all", onClick = { statusFilter = "all" }, label = { Text("Semua (${orders.size})", fontSize = 11.sp) }, colors = p.chipColors())
                            FilterChip(selected = statusFilter == "unpaid", onClick = { statusFilter = "unpaid" }, label = { Text("Belum Bayar ($unpaidCount)", fontSize = 11.sp) }, colors = p.chipColors())
                            if (canMarkCompleted) {
                                FilterChip(selected = statusFilter == "preparing", onClick = { statusFilter = "preparing" }, label = { Text("Perlu Validasi ($readyForBaristaCount)", fontSize = 11.sp) }, colors = p.chipColors())
                                FilterChip(selected = statusFilter == "completed", onClick = { statusFilter = "completed" }, label = { Text("Selesai ($staffCompletedCount)", fontSize = 11.sp) }, colors = p.chipColors())
                            }
                            FilterChip(selected = statusFilter == "paid", onClick = { statusFilter = "paid" }, label = { Text("Lunas ($paidCount)", fontSize = 11.sp) }, colors = p.chipColors())
                        }
                    }
                    if (role.lowercase() == "cashier" && unpaidCount > 0) {
                        val newestUnpaid = orders.firstOrNull { !it.isPaid() }
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.2.dp, Color(0xFFD5C0A8)),
                            colors = CardDefaults.cardColors(containerColor = CoffeePaper)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CoffeeGreenSoft)
                                        .border(1.dp, CoffeeGreen, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🔊", fontSize = 18.sp)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Suara Notifikasi Kasir (Chime + TTS Bahasa Indonesia)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CoffeeDark
                                    )
                                    Text(
                                        text = "\"Ada pesanan baru masuk dari ${newestUnpaid?.customerName ?: "Pelanggan"}. Pembayaran di kasir, harap tunggu pelanggan membayar terlebih dahulu.\"",
                                        fontSize = 10.sp,
                                        lineHeight = 14.sp,
                                        color = CoffeeBrown,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Segmented Tab Bar sesuai Frame 2828 (Sedang Aktif, Selesai, Dibatalkan)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CoffeeCream)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val tabs = listOf(
                            Triple("active", "Sedang Aktif ($customerActiveCount)", customerActiveCount),
                            Triple("done", "Selesai ($customerDoneCount)", customerDoneCount),
                            Triple("cancelled", "Dibatalkan ($customerCancelledCount)", customerCancelledCount)
                        )
                        tabs.forEach { (key, label, _) ->
                            val selected = statusFilter == key
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (selected) Color.White else Color.Transparent)
                                    .clickable { statusFilter = key }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) CoffeeBrown else MutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                if (tableOrders.isNotEmpty()) {
                    Card(
                        Modifier.fillMaxWidth().padding(top = 10.dp),
                        shape = CardShapeMedium,
                        border = p.cardBorderStroke(),
                        colors = CardDefaults.cardColors(containerColor = p.card)
                    ) {
                        Column(Modifier.padding(13.dp)) {
                            Text("Denah Status Meja Aktif", fontWeight = FontWeight.Bold, color = p.ink, fontSize = 13.sp)
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                tableOrders.forEach { ord ->
                                    val ready = ord.isPaid()
                                    Column(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (ready) p.successBg else p.warningBg)
                                            .border(1.dp, if (ready) p.successText.copy(alpha = 0.5f) else p.warningText.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("Meja ${ord.tableNumber}", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = p.ink)
                                        Text(if (ready) "SIAP / LUNAS" else "MENUNGGU", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (ready) p.successText else p.warningText)
                                    }
                                }
                            }
                        }
                    }
                }
                if (!isStaff && trackedOrder != null && statusFilter != "cancelled") {
                    val receiptTime = formatOrderReceiptDateTime(trackedOrder.createdAt)
                    val tableInfo = if (!trackedOrder.tableNumber.isNullOrBlank()) "Meja ${trackedOrder.tableNumber}" else serviceLabel(trackedOrder.serviceType)
                    CustomerActiveOrderTrackerCard(
                        order = trackedOrder,
                        etaText = "${receiptTime.time} WIB",
                        baristaAndTableText = "Doni · $tableInfo"
                    )
                }
                if (!isStaff && statusFilter == "active" && filteredOrders.any { !it.isPaid() }) {
                    Card(
                        Modifier.fillMaxWidth().padding(top = 10.dp),
                        shape = CardShapeMedium,
                        border = BorderStroke(1.dp, CoffeeOutline),
                        colors = CardDefaults.cardColors(containerColor = p.cardHighlight)
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("ⓘ", color = p.accent, fontSize = 20.sp)
                            Text("Harap bayar ke kasir agar pesanan diproses. Status akan berubah setelah pembayaran dikonfirmasi.", color = p.ink, fontSize = 11.sp, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
                if (filteredOrders.isEmpty()) {
                    if (isStaff) {
                        EmptyCard(
                            when {
                                isBaristaQueue && statusFilter == "preparing" -> "Semua pesanan lunas sudah selesai diracik."
                                isCashierValidator && statusFilter == "preparing" -> "Semua pesanan lunas sudah divalidasi siap diantar."
                                else -> "Antrean pada filter ini masih kosong."
                            }
                        )
                    } else {
                        CustomerEmptyOrdersState(
                            selectedTab = statusFilter,
                            activeCount = customerActiveCount,
                            doneCount = customerDoneCount,
                            cancelledCount = customerCancelledCount,
                            onSelectTab = { statusFilter = it },
                            onOrderNow = onOrderNow,
                            onCheckOrderCode = onRefresh
                        )
                    }
                }
            }
        }
        items(filteredOrders, key = { it.id }) { order ->
            val receiptDateTime = formatOrderReceiptDateTime(order.createdAt)
            val isExpiredPayment = !isStaff && order.paymentStatus?.lowercase() == "expired"
            val isCancelledOrder = !isStaff && !isExpiredPayment && (
                order.orderStatus?.lowercase() in listOf("cancelled", "canceled", "batal") ||
                    order.paymentStatus?.lowercase() in listOf("failed", "cancelled")
                )
            if (isExpiredPayment) {
                CustomerExpiredPaymentCard(
                    order = order,
                    deadlineTime = "${receiptDateTime.time} WIB",
                    onCreateNewOrder = onOrderNow,
                    onContactCashier = onRefresh
                )
            } else if (isCancelledOrder) {
                CustomerCancelledOrderCard(
                    order = order,
                    cancelledTime = "${receiptDateTime.time} WIB",
                    payAtCashier = isPayAtCashierOrder(order),
                    paymentMethodLabel = orderPaymentMethodLabel(order.paymentMethod),
                    onReorder = onOrderNow,
                    onBackToCatalog = onOrderNow
                )
            } else {
            Card(
                Modifier.fillMaxWidth().padding(top = 10.dp),
                colors = CardDefaults.cardColors(containerColor = p.card),
                shape = CardShapeLarge,
                border = p.cardBorderStroke(),
                elevation = CardDefaults.cardElevation(defaultElevation = if (p.isDark) 0.dp else 1.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text("NOMOR PESANAN", fontWeight = FontWeight.Bold, color = p.muted, fontSize = 9.sp)
                            Text(order.orderNumber, fontWeight = FontWeight.ExtraBold, color = p.accent, fontSize = 15.sp, modifier = Modifier.padding(top = 2.dp))
                            Text("ID Pesanan: ${order.id}", fontSize = 10.sp, color = p.muted, modifier = Modifier.padding(top = 2.dp))
                            Text(order.customerName ?: "Pelanggan", fontSize = 14.sp, color = p.ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
                        }
                        StatusPill(if (order.isCompleted()) "completed" else order.paymentStatus)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 9.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1.35f).clip(RoundedCornerShape(11.dp)).background(p.cardHighlight).padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text("TANGGAL PESANAN", fontWeight = FontWeight.Bold, color = p.muted, fontSize = 9.sp)
                            Text(receiptDateTime.date, fontWeight = FontWeight.SemiBold, color = p.ink, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
                        }
                        Column(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(11.dp)).background(p.cardHighlight).padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text("JAM PESANAN", fontWeight = FontWeight.Bold, color = p.muted, fontSize = 9.sp)
                            Text("${receiptDateTime.time} WIB", fontWeight = FontWeight.SemiBold, color = p.ink, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
                        }
                    }
                    val payAtCashier = isPayAtCashierOrder(order)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${serviceLabel(order.serviceType)}${if (!order.tableNumber.isNullOrBlank()) " · Meja ${order.tableNumber}" else ""}",
                            color = p.muted,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (!order.orderChannel.isNullOrBlank()) {
                                val isWebOrder = order.orderChannel.equals("web", ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isWebOrder) p.cardAlt else p.cardHighlight)
                                        .border(1.dp, p.cardBorder, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 7.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = orderChannelLabel(order.orderChannel),
                                        color = p.inkSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (payAtCashier) p.warningBg else p.cardHighlight)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (payAtCashier) "💵 Bayar di Kasir" else "🏦 ${orderPaymentMethodLabel(order.paymentMethod)}",
                                    color = if (payAtCashier) p.warningText else p.inkSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    if (isStaff && !order.createdByName.isNullOrBlank()) Text("Dicatat oleh ${order.createdByName}", color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                    HorizontalDivider(Modifier.padding(vertical = 9.dp), color = p.divider)
                    order.items.forEach { line ->
                        val baseLabel = orderLineDescription(line.itemName, line.temperature, line.cupType, line.quantity)
                        val label = if (line.isFreeReward != 0) "$baseLabel · 🎁 GRATIS KOIN" else baseLabel
                        val savedLineTotal = line.lineTotal?.toDoubleOrNull()?.toLong()
                        val unitPrice = line.unitPrice?.toDoubleOrNull()?.toLong() ?: 0L
                        val cupExtra = line.cupExtra?.toDoubleOrNull()?.toLong() ?: 0L
                        val displayedLineTotal = savedLineTotal ?: ((unitPrice + cupExtra) * line.quantity)
                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                            Text(label, modifier = Modifier.weight(1f), fontSize = 12.sp, color = if (line.isFreeReward != 0) p.successText else p.ink, fontWeight = if (line.isFreeReward != 0) FontWeight.Bold else FontWeight.Normal)
                            Text(if (line.isFreeReward != 0 && displayedLineTotal == 0L) "GRATIS" else rupiah(displayedLineTotal), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (line.isFreeReward != 0) p.successText else p.ink)
                        }
                    }
                    if (!order.notes.isNullOrBlank()) Text("Catatan: ${order.notes}", fontSize = 11.sp, color = p.accent, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
                    HorizontalDivider(Modifier.padding(vertical = 9.dp), color = p.divider)
                    val orderDiscount = order.discountAmount?.toDoubleOrNull()?.toLong() ?: 0L
                    val coinDiscount = order.coinDiscountAmount?.toDoubleOrNull()?.toLong() ?: 0L
                    val menuOnlyDiscount = (orderDiscount - coinDiscount).coerceAtLeast(0L)
                    if (menuOnlyDiscount > 0) {
                        Row(Modifier.fillMaxWidth().padding(bottom = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Diskon menu aplikasi", color = p.successText, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            Text("-${rupiah(menuOnlyDiscount)}", color = p.successText, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                    if (!order.coinRewardSummary.isNullOrBlank()) {
                        Row(Modifier.fillMaxWidth().padding(bottom = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("🪙 ${order.coinRewardSummary}", color = p.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            if (coinDiscount > 0) {
                                Text("-${rupiah(coinDiscount)}", color = p.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                    if (order.coinsEarned > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 7.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(p.successBg)
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "🪙 +${order.coinsEarned} Koin Reward diterima dari pesanan ini",
                                color = p.successText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Total pembayaran", fontSize = 11.sp, color = p.muted)
                            Text(rupiah(order.totalRupiah()), fontWeight = FontWeight.ExtraBold, color = p.accent, fontSize = 20.sp)
                        }
                        if (isStaff && canMarkPaid && !order.isPaid()) {
                            Column(horizontalAlignment = Alignment.End) {
                                Button(
                                    onClick = { confirmPayTarget = order },
                                    enabled = !busy,
                                    shape = RoundedCornerShape(13.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CoffeeGreen, contentColor = Color.White)
                                ) {
                                    Text(
                                        if (payAtCashier) "Terima Bayar & Proses" else "Setujui Pembayaran",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                TextButton(onClick = { cancelTarget = order }, enabled = !busy) { Text("Batalkan", color = p.dangerText, fontSize = 11.sp) }
                            }
                        } else if (isStaff && canMarkCompleted && order.isReadyForBarista()) {
                            Button(
                                onClick = { confirmCompleteTarget = order },
                                enabled = !busy,
                                shape = RoundedCornerShape(13.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CoffeeGreen, contentColor = Color.White)
                            ) {
                                Text(
                                    if (isCashierValidator) "✓ Siap & Diantar" else "✓ Selesai Diracik",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    if (isStaff && canMarkPaid && !order.isPaid() && payAtCashier) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(p.warningBg)
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "⏳ Bayar di Kasir: Tunggu pelanggan membayar tunai ${rupiah(order.totalRupiah())} terlebih dahulu sebelum menekan 'Terima Bayar & Proses'.",
                                color = p.warningText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 15.sp
                            )
                        }
                    } else if (isStaff && canMarkPaid && !order.isPaid() && !payAtCashier) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (order.transferConfirmed) p.successBg else p.warningBg)
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = if (order.transferConfirmed) {
                                    val noteSuffix = order.transferProofNote?.takeIf { it.isNotBlank() }?.let { " · Catatan: $it" }.orEmpty()
                                    "✓ Pelanggan sudah menandai transfer selesai$noteSuffix. Cek mutasi lalu klik 'Setujui Pembayaran'."
                                } else {
                                    "⏳ Pelanggan belum menandai transfer selesai. Pastikan dana sudah masuk sebelum menyetujui pembayaran."
                                },
                                color = if (order.transferConfirmed) p.successText else p.warningText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 15.sp
                            )
                        }
                    }
                    if (order.isCompleted()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(p.successBg)
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "✓ Semua status selesai · Pesanan sudah siap & akan segera diantar",
                                color = p.successText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (order.isPaid()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(p.successBg)
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "✓ Pembayaran diterima · Pesanan sudah diterima & sedang diracik",
                                color = p.successText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Text(
                            text = when {
                                !isStaff && payAtCashier -> "⏳ Bayar di Kasir · silakan bayar ke kasir terlebih dahulu agar pesanan diterima & dibuat"
                                !isStaff -> "⏳ Menunggu persetujuan pembayaran transfer oleh Admin/Kasir"
                                payAtCashier -> "⏳ Menunggu pelanggan membayar di kasir · belum diproses"
                                else -> "⏳ Menunggu verifikasi pembayaran transfer · belum diproses"
                            },
                            color = p.dangerText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    val printReceiptUrl = order.receiptUrl?.takeIf { it.isNotBlank() }
                    if (order.isPaid() && printReceiptUrl != null && (!isStaff || canMarkPaid)) {
                        OutlinedButton(
                            onClick = {
                                val target = if (isStaff) {
                                    val sep = if (printReceiptUrl.contains("?")) "&" else "?"
                                    "${printReceiptUrl}${sep}print=1"
                                } else {
                                    printReceiptUrl
                                }
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
                                }
                            },
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, p.accent)
                        ) {
                            Text(
                                text = if (isStaff) "🖨 Cetak Struk untuk Pelanggan" else "🧾 Lihat & Unduh Struk Belanja",
                                color = p.accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            }
        }
        if (isStaff && role.lowercase() == "cashier") {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFD5C0A8)),
                    colors = CardDefaults.cardColors(containerColor = CoffeeCream)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "⚡ Sinkronisasi Notifikasi Real-Time ke Pelanggan & Dapur",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoffeeDark
                        )
                        Text(
                            text = "1. Saat Kasir menekan TERIMA BAYAR, aplikasi Pelanggan otomatis menampilkan animasi PaymentSuccessCelebration & suara TTS.\n2. Pesanan langsung masuk ke Antrean Barista (Minuman) & Antrean Koki (Makanan) dengan indikator bunyi lonceng.\n3. Saat antrean ramai, Kasir dapat langsung menekan SIAP & DIANTAR untuk memvalidasi pesanan sudah siap dan mengirim notifikasi ke pelanggan.",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = CoffeeBrown
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
    confirmPayTarget?.let { order ->
        val payAtCashier = isPayAtCashierOrder(order)
        AlertDialog(
            onDismissRequest = { confirmPayTarget = null },
            title = {
                Text(
                    if (payAtCashier) "Konfirmasi Bayar di Kasir" else "Setujui Pembayaran Transfer?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    if (payAtCashier) {
                        "Pastikan pelanggan (${order.customerName ?: "Pelanggan"}) sudah membayar tunai sebesar ${rupiah(order.totalRupiah())} untuk pesanan ${order.orderNumber}.\n\nSetelah dikonfirmasi, pesanan langsung diterima & mulai dibuat serta pelanggan mendapat notifikasi."
                    } else {
                        "Pastikan pembayaran transfer sebesar ${rupiah(order.totalRupiah())} untuk pesanan ${order.orderNumber} sudah masuk.\n\nSetelah disetujui, pesanan langsung diterima & mulai dibuat serta pelanggan mendapat notifikasi."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmPayTarget = null
                        onPaid(order)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoffeeGreen, contentColor = Color.White)
                ) {
                    Text(if (payAtCashier) "✓ Sudah Dibayar & Proses" else "✓ Setujui & Proses", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmPayTarget = null }) {
                    Text("Tunggu Dulu")
                }
            }
        )
    }
    confirmCompleteTarget?.let { order ->
        AlertDialog(
            onDismissRequest = { confirmCompleteTarget = null },
            title = {
                Text(
                    if (isCashierValidator) "Validasi Pesanan Siap Diantar" else "Konfirmasi Pesanan Selesai",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    if (isCashierValidator) {
                        "Validasi bahwa pesanan ${order.orderNumber} (${order.customerName ?: "Pelanggan"}) sudah siap disajikan dan akan segera diantar.\n\nStatus pemesanan pelanggan akan otomatis tercentang selesai semua dan pelanggan menerima notifikasi bahwa pesanan siap diantar."
                    } else {
                        "Konfirmasi bahwa pesanan ${order.orderNumber} (${order.customerName ?: "Pelanggan"}) sudah selesai diracik.\n\nStatus pemesanan pelanggan akan otomatis tercentang selesai semua dan pelanggan menerima notifikasi bahwa pesanan tinggal diantar."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmCompleteTarget = null
                        onComplete(order)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoffeeGreen, contentColor = Color.White)
                ) {
                    Text(if (isCashierValidator) "✓ Siap & Antar" else "✓ Sudah Selesai", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmCompleteTarget = null }) {
                    Text("Belum")
                }
            }
        )
    }
    cancelTarget?.let { order ->
        val serviceDesc = "${serviceLabel(order.serviceType)}${if (!order.tableNumber.isNullOrBlank()) " · Meja ${order.tableNumber}" else ""}"
        CashierCancelOrderDialog(
            order = order,
            serviceDescription = serviceDesc,
            onDismiss = { cancelTarget = null },
            onConfirmCancel = { reasonNote ->
                cancelTarget = null
                onCancel(order, reasonNote)
            }
        )
    }
}

@Composable
internal fun StatusPill(paymentStatus: String?) {
    val p = LocalCoffeePalette.current
    val normalized = paymentStatus?.lowercase().orEmpty()
    val paid = normalized in listOf("paid", "lunas", "ready", "siap", "completed", "done", "selesai")
    val failed = normalized in listOf("failed", "refunded", "refund", "cancelled", "canceled", "batal", "dibatalkan", "expired")
    val label = when (normalized) {
        "paid", "lunas" -> "✓ LUNAS"
        "accepted", "diterima" -> "DITERIMA"
        "preparing", "processing", "diracik" -> "DIRACIK"
        "ready", "siap" -> "SIAP"
        "completed", "done", "selesai" -> "✓ SELESAI"
        "cancelled", "canceled", "batal", "dibatalkan" -> "DIBATALKAN"
        "refunded", "refund" -> "REFUND"
        else -> paymentLabel(paymentStatus)
    }
    val background = when {
        paid -> p.successBg
        failed -> p.dangerBg
        else -> p.warningBg
    }
    val textColor = when {
        paid -> p.successText
        failed -> p.dangerText
        else -> p.warningText
    }
    Box(Modifier.background(background, CircleShape).padding(horizontal = 10.dp, vertical = 5.dp)) {
        Text(label, color = textColor, fontWeight = FontWeight.Bold, fontSize = 9.sp, maxLines = 1)
    }
}

@Composable
internal fun StockPage(items: List<MenuItemDto>, quantity: String, onQuantity: (String) -> Unit, onRequest: (MenuItemDto) -> Unit) {
    val p = LocalCoffeePalette.current
    val lowStockCount = remember(items) { items.count { (it.stock ?: 0) <= 5 } }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 15.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 13.dp)
    ) {
        item {
            Column {
                Text("Pantau Stok & Minta Restok", fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = CoffeeDisplayFont, color = p.ink)
                Text("Pantau jumlah stok dan ajukan restok kepada Admin Utama.", color = p.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                Card(
                    Modifier.fillMaxWidth().padding(top = 12.dp),
                    shape = CardShapeLarge,
                    border = BorderStroke(1.dp, EspressoBorder),
                    colors = CardDefaults.cardColors(containerColor = CoffeeDark)
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("PERMINTAAN STOK", color = CoffeePeach, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            Text("Perlu tambahan berapa?", color = CoffeePaper, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.padding(top = 4.dp))
                            Text("Stok berubah setelah barang diterima dan dikonfirmasi Admin.", color = MutedTextDark, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
                        }
                        Text("📦", fontSize = 34.sp)
                    }
                }
                if (lowStockCount > 0) {
                    Card(
                        Modifier.fillMaxWidth().padding(top = 10.dp),
                        shape = InputShape,
                        border = BorderStroke(1.dp, p.dangerText.copy(alpha = 0.4f)),
                        colors = CardDefaults.cardColors(containerColor = p.dangerBg)
                    ) {
                        Text("⚠ PERHATIAN: $lowStockCount menu berstatus habis / kritis stok. Segera ajukan restok.", color = p.dangerText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(11.dp))
                    }
                }
                Field("Jumlah yang diminta", quantity, onQuantity)
                Text("Daftar stok", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = p.ink, modifier = Modifier.padding(top = 10.dp, bottom = 3.dp))
                if (items.isEmpty()) EmptyCard("Belum ada data menu untuk dipantau.")
            }
        }
        items(items, key = { it.id }) { item ->
            val stock = item.stock ?: 0
            val isLow = stock <= 5
            Card(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                shape = CardShapeMedium,
                border = BorderStroke(1.dp, if (isLow) p.dangerText.copy(alpha = 0.45f) else p.cardBorder),
                colors = CardDefaults.cardColors(containerColor = p.card)
            ) {
                Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).background(if (isLow) p.dangerBg else p.cardHighlight, CircleShape), contentAlignment = Alignment.Center) {
                        Text(if (isLow) "!" else "☕", color = if (isLow) p.dangerText else p.accent, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                    Column(Modifier.padding(start = 10.dp).weight(1f)) {
                        Text(item.name, fontWeight = FontWeight.Bold, color = p.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(item.categoryName ?: "Menu", color = p.muted, fontSize = 11.sp)
                        Text(
                            if (item.discountPercentValue() > 0) "Harga jual: ${rupiah(item.salePriceRupiah())} (diskon ${item.discountPercentValue()}%)"
                            else "Harga jual: ${rupiah(item.salePriceRupiah())}",
                            color = p.inkSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Text("Stok tersedia: $stock porsi", color = if (isLow) p.dangerText else p.successText, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                    Button(onClick = { onRequest(item) }, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = if (isLow) CoffeeRed else p.ctaBg, contentColor = Color.White)) { Text("+ Minta", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
internal fun StaffOrdersTabContent(
    token: String,
    currentRole: String,
    scope: kotlinx.coroutines.CoroutineScope,
    loading: Boolean,
    ordersApprovalFocusTrigger: Int,
    staffOrders: List<OrderDto>,
    orderNotifier: OrderSoundAndNotifier,
    onSetLoading: (Boolean) -> Unit,
    onSetMessage: (String, Boolean) -> Unit,
    onUpdateStaffOrders: (List<OrderDto>) -> Unit,
    onShowPaymentCelebration: (PaymentSuccessCelebration) -> Unit
) {
    OrdersPage(
        staffOrders,
        isStaff = true,
        role = currentRole,
        canMarkPaid = currentRole == "cashier" || currentRole == "admin",
        canMarkCompleted = canValidateOrderReady(currentRole),
        busy = loading,
        focusUnpaidTrigger = ordersApprovalFocusTrigger,
        onRefresh = {
            scope.launch { try { onUpdateStaffOrders(ApiClient.service.getCashierOrders("Bearer $token").data) } catch (e: Exception) { onSetMessage(apiError(e), true) } }
        },
        onPaid = { order ->
            scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.markOrderPaid("Bearer $token", order.orderNumber)
                    onSetMessage(result.message ?: "Pembayaran dikonfirmasi. Pesanan diterima & mulai dibuat.", false)
                    onUpdateStaffOrders(ApiClient.service.getCashierOrders("Bearer $token").data)
                    orderNotifier.playConfirmationSoundOnly()
                    onShowPaymentCelebration(PaymentSuccessCelebration(
                        orderNumber = order.orderNumber,
                        title = "Pembayaran Dikonfirmasi!",
                        subtitle = "Pesanan ${order.orderNumber} (${order.customerName ?: "Pelanggan"}) sudah diterima & diteruskan untuk dibuat. Pelanggan akan menerima notifikasi.",
                        totalFormatted = rupiah(order.totalRupiah()),
                        paymentMethodText = orderPaymentMethodLabel(order.paymentMethod),
                        actionLabel = "Kembali ke Antrean"
                    ))
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onComplete = { order ->
            scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.markOrderCompleted("Bearer $token", order.orderNumber)
                    val defaultMsg = if (currentRole.lowercase() in listOf("cashier", "kasir", "admin")) {
                        "Pesanan ${order.orderNumber} divalidasi siap & akan segera diantar. Notifikasi dikirim ke pelanggan."
                    } else {
                        "Pesanan ${order.orderNumber} selesai diracik & notifikasi dikirim ke pelanggan."
                    }
                    onSetMessage(result.message ?: defaultMsg, false)
                    onUpdateStaffOrders(ApiClient.service.getCashierOrders("Bearer $token").data)
                    orderNotifier.playConfirmationSoundOnly()
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onCancel = { order, reasonNote ->
            scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.cancelOrderBeforeProcessing("Bearer $token", order.orderNumber, OrderCancelRequest(reasonNote))
                    onSetMessage(result.message ?: "Pesanan dibatalkan.", false)
                    onUpdateStaffOrders(ApiClient.service.getCashierOrders("Bearer $token").data)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        }
    )
}

@Composable
internal fun StaffCreateOrderTabContent(
    token: String,
    scope: kotlinx.coroutines.CoroutineScope,
    loading: Boolean,
    menuItems: List<MenuItemDto>,
    cart: List<CartLine>,
    customerName: String,
    serviceType: String,
    tableNumber: String,
    orderNotes: String,
    onSetLoading: (Boolean) -> Unit,
    onSetMessage: (String, Boolean) -> Unit,
    onSetActiveTab: (String) -> Unit,
    onUpdateCart: (List<CartLine>) -> Unit,
    onUpdateCustomerName: (String) -> Unit,
    onUpdateServiceType: (String) -> Unit,
    onUpdateTableNumber: (String) -> Unit,
    onUpdateOrderNotes: (String) -> Unit,
    onUpdateStaffOrders: (List<OrderDto>) -> Unit,
    onUpdateMenuItems: (List<MenuItemDto>) -> Unit,
    onOpenMenuOptions: (MenuItemDto) -> Unit
) {
    StaffOrderPage(
        menuItems = menuItems, cart = cart, customerName = customerName,
        serviceType = serviceType, tableNumber = tableNumber, notes = orderNotes,
        busy = loading, onCustomerName = { onUpdateCustomerName(it) }, onServiceType = { onUpdateServiceType(it) },
        onTableNumber = { onUpdateTableNumber(it) }, onNotes = { onUpdateOrderNotes(it) },
        onChooseMenu = { item -> onOpenMenuOptions(item) },
        onIncrement = { line -> onUpdateCart(cart.map { if (sameLine(it, line)) it.copy(quantity = it.quantity + 1) else it }) },
        onDecrement = { line -> onUpdateCart(cart.mapNotNull { if (sameLine(it, line)) if (it.quantity <= 1) null else it.copy(quantity = it.quantity - 1) else it }) },
        onRemove = { line -> onUpdateCart(cart.filterNot { sameLine(it, line) }) },
        onSubmit = staffSubmit@{
            if (customerName.isBlank()) { onSetMessage("Nama pelanggan wajib diisi.", true); return@staffSubmit }
            if (cart.isEmpty()) { onSetMessage("Tambahkan minimal satu menu.", true); return@staffSubmit }
            scope.launch {
                onSetLoading(true)
                try {
                    val response = ApiClient.service.createStaffOrder("Bearer $token", CreateOrderRequest(
                        customerName = customerName.trim(), customerPhone = null,
                        serviceType = serviceType, tableNumber = tableNumber.trim().ifBlank { null },
                        notes = orderNotes.trim().ifBlank { null }, paymentMethod = "cash",
                        items = cart.map { line -> CreateOrderItemRequest(line.menu.id, line.quantity, if (line.isDrink()) line.temperature else null, if (serviceType == "takeaway" && line.isDrink()) line.cupType else null) }
                    ))
                    if (response.success) {
                        onSetMessage("Pesanan walk-in ${response.data?.orderNumber ?: ""} berhasil dibuat.", false)
                        onUpdateCart(emptyList()); onUpdateOrderNotes(""); onUpdateCustomerName(""); onSetActiveTab("Antrean")
                        onUpdateStaffOrders(ApiClient.service.getCashierOrders("Bearer $token").data)
                        onUpdateMenuItems(ApiClient.service.getMenuItems().data)
                    } else onSetMessage(response.message ?: "Pesanan gagal dibuat.", true)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        }
    )
}

@Composable
internal fun AuthLoginRegisterTabContent(
    isRegisterScreen: Boolean,
    scope: kotlinx.coroutines.CoroutineScope,
    loading: Boolean,
    message: String,
    messageIsError: Boolean,
    onSwitchMode: () -> Unit,
    onGuestOrder: () -> Unit,
    onSetLoading: (Boolean) -> Unit,
    onSetMessage: (String, Boolean) -> Unit,
    onSaveSession: (String, String, String, String?, String?) -> Unit
) {
    var loginIdentifier by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var registerName by remember { mutableStateOf("") }
    var registerEmail by remember { mutableStateOf("") }
    var registerPhone by remember { mutableStateOf("") }
    var registerPassword by remember { mutableStateOf("") }
    var registerPasswordConfirm by remember { mutableStateOf("") }

    CoffeeLoginPage(
        registerMode = isRegisterScreen,
        loginIdentifier = loginIdentifier,
        loginPassword = loginPassword,
        registerName = registerName,
        registerEmail = registerEmail,
        registerPhone = registerPhone,
        registerPassword = registerPassword,
        registerPasswordConfirm = registerPasswordConfirm,
        loading = loading,
        message = message,
        messageIsError = messageIsError,
        onLoginIdentifier = { loginIdentifier = it },
        onLoginPassword = { loginPassword = it },
        onRegisterName = { registerName = it },
        onRegisterEmail = { registerEmail = it },
        onRegisterPhone = { registerPhone = it },
        onRegisterPassword = { registerPassword = it },
        onRegisterPasswordConfirm = { registerPasswordConfirm = it },
        onSwitchMode = onSwitchMode,
        onGuestOrder = onGuestOrder,
        onSubmit = {
            scope.launch {
                onSetLoading(true)
                try {
                    val response = if (!isRegisterScreen) {
                        ApiClient.service.login(LoginRequest(cleanAuthInput(loginIdentifier), loginPassword))
                    } else {
                        if (registerPassword != registerPasswordConfirm) {
                            onSetMessage("Konfirmasi password tidak sama.", true)
                            onSetLoading(false)
                            return@launch
                        }
                        ApiClient.service.register(RegisterRequest(
                            name = registerName.trim(),
                            email = cleanAuthInput(registerEmail).ifBlank { null },
                            phone = cleanAuthInput(registerPhone).ifBlank { null },
                            password = registerPassword,
                            passwordConfirmation = registerPasswordConfirm
                        ))
                    }
                    if (response.success && !response.token.isNullOrBlank() && response.user != null) {
                        onSaveSession(response.token, response.user.name.orEmpty(), response.user.role ?: "customer", response.user.email, response.user.phone)
                        val welcomeMsg = response.message?.takeIf { it.isNotBlank() && it != "Login berhasil." }
                            ?: "Selamat datang, ${response.user.name.orEmpty()}."
                        onSetMessage(welcomeMsg, false)
                    } else onSetMessage(response.message ?: "Login/registrasi gagal.", true)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        }
    )
}
