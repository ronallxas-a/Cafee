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
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Warning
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
import com.kopiaiyee.app.network.StaffPasswordResetRequest
import com.kopiaiyee.app.network.StaffWorkReportItemDto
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
internal fun AdminPaymentsPage(
    payments: List<AdminPaymentDto>,
    transferDestinations: List<TransferDestinationDto>,
    onReload: () -> Unit,
    onManageDestinations: () -> Unit
) {
    val p = LocalCoffeePalette.current
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 15.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 13.dp)
    ) {
        item {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Pembayaran", fontSize = 23.sp, fontWeight = FontWeight.Bold, fontFamily = CoffeeDisplayFont, color = p.ink)
                        Text("Metode pembayaran dan catatan transaksi kedai.", fontSize = 12.sp, color = p.muted)
                    }
                    TextButton(onClick = onReload) { Text("Muat ulang", color = p.accent, fontWeight = FontWeight.SemiBold) }
                }
                Text("Metode tersedia", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.ink, modifier = Modifier.padding(top = 12.dp, bottom = 5.dp))
                PaymentMethodInfoCard("Bayar di Kasir", "Tersedia", "Tunai saat pelanggan membayar langsung.", true)
                PaymentMethodInfoCard("Transfer", "Tersedia", "Pelanggan memilih salah satu tujuan transfer yang aktif.", true)
                PaymentMethodInfoCard("QRIS", "Belum tersedia", "Belum menerima pembayaran QRIS otomatis.", false)
                PaymentMethodInfoCard("E-Wallet", "Belum tersedia", "Pembayaran langsung melalui e-wallet belum diaktifkan.", false)

                Row(Modifier.fillMaxWidth().padding(top = 15.dp, bottom = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Tujuan transfer aktif", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.ink, modifier = Modifier.weight(1f))
                    TextButton(onClick = onManageDestinations) { Text("Kelola", color = p.accent, fontWeight = FontWeight.SemiBold) }
                }
                if (transferDestinations.isEmpty()) {
                    EmptyCard("Belum ada tujuan transfer aktif. Tambahkan melalui Kelola.")
                } else {
                    transferDestinations.forEach { destination ->
                        Card(Modifier.fillMaxWidth().padding(top = 6.dp), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(40.dp).background(p.cardHighlight, CircleShape), contentAlignment = Alignment.Center) {
                                    Text(transferProviderTitle(destination.provider).take(1), color = p.accent, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                                }
                                Column(Modifier.padding(start = 10.dp).weight(1f)) {
                                    Text(transferProviderTitle(destination.provider), color = p.ink, fontWeight = FontWeight.Bold)
                                    Text(destination.accountName, color = p.muted, fontSize = 12.sp)
                                    Text(destination.accountNumber, color = p.accent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }

                Row(Modifier.fillMaxWidth().padding(top = 17.dp, bottom = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Riwayat transaksi pembayaran", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.ink)
                        Text("${payments.size} transaksi terbaru", fontSize = 11.sp, color = p.muted)
                    }
                }
                if (payments.isEmpty()) {
                    EmptyCard("Belum ada transaksi pembayaran yang tercatat.")
                }
            }
        }
        items(payments, key = { it.id }) { item ->
            val timestamp = formatOrderReceiptDateTime(item.paidAt ?: item.createdAt)
            Card(Modifier.fillMaxWidth().padding(top = 7.dp), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                Column(Modifier.fillMaxWidth().padding(13.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(item.orderNumber ?: "Pesanan #${item.orderId}", color = p.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(item.customerName?.ifBlank { "Pelanggan" } ?: "Pelanggan", color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                        Text(rupiah(item.amountRupiah()), color = p.accent, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    HorizontalDivider(color = p.divider, modifier = Modifier.padding(vertical = 8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Metode: ${paymentMethodTitle(item)}", fontWeight = FontWeight.SemiBold, color = p.ink, fontSize = 12.sp)
                            val number = item.accountNumber?.takeIf { item.method.equals("bank_transfer", true) && it.isNotBlank() }
                            if (number != null) Text("Tujuan: ${item.accountName.orEmpty()} · $number", fontSize = 10.sp, color = p.muted, modifier = Modifier.padding(top = 2.dp))
                            Text("${timestamp.date} · ${timestamp.time} WIB", fontSize = 10.sp, color = p.muted, modifier = Modifier.padding(top = 2.dp))
                        }
                        val status = item.status ?: item.orderPaymentStatus
                        val isPaid = status.equals("paid", true)
                        Box(Modifier.background(if (isPaid) p.successBg else p.warningBg, RoundedCornerShape(10.dp)).padding(horizontal = 8.dp, vertical = 5.dp)) {
                            Text(if (isPaid) "✓ LUNAS" else paymentLabel(status), color = if (isPaid) p.successText else p.warningText, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
internal fun PaymentMethodInfoCard(title: String, status: String, description: String, available: Boolean) {
    val p = LocalCoffeePalette.current
    Card(Modifier.fillMaxWidth().padding(top = 6.dp), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).background(if (available) p.successBg else p.cardAlt, CircleShape), contentAlignment = Alignment.Center) {
                Text(if (available) "✓" else "–", color = if (available) p.successText else p.muted, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Column(Modifier.padding(start = 10.dp).weight(1f)) {
                Text(title, color = p.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(description, color = p.muted, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp))
            }
            Text(status, color = if (available) p.successText else p.muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

internal fun transferProviderTitle(provider: String): String = when (provider.lowercase()) {
    "dana" -> "DANA"
    "ovo" -> "OVO"
    "gopay" -> "GoPay"
    "shopeepay" -> "ShopeePay"
    "bank_mandiri" -> "Bank Mandiri"
    else -> provider
}

internal fun paymentMethodTitle(item: AdminPaymentDto): String = when (item.method?.lowercase()) {
    "cash" -> "Bayar di Kasir / Tunai"
    "bank_transfer" -> transferProviderTitle(item.destinationProvider ?: item.provider ?: "Transfer")
    "qris" -> "QRIS"
    "e_wallet" -> "E-Wallet"
    else -> item.method ?: "Tidak diketahui"
}

@Composable
internal fun AdminDashboardPage(
    data: AdminDashboardDto?,
    financeChart: FinanceChartDto?,
    selectedPeriod: String,
    expenses: List<AdminExpenseDto>,
    pendingOpnameSession: IngredientOpnameSessionDto? = null,
    pendingRestockCount: Int = 0,
    unpaidOrderCount: Int = 0,
    lowStockIngredientCount: Int = 0,
    pendingRecipeValidationCount: Int = 0,
    onOpenPendingOpname: () -> Unit = {},
    onOpenPendingRestock: () -> Unit = {},
    onOpenUnpaidOrders: () -> Unit = {},
    onOpenLowStock: () -> Unit = {},
    onOpenRecipeValidation: () -> Unit = {},
    onReload: () -> Unit,
    onPeriodChange: (String) -> Unit,
    onDateChange: (String) -> Unit = {},
    onAddExpense: (String, Long, String?, String) -> Unit,
    onCloseDay: () -> Unit
) {
    val p = LocalCoffeePalette.current
    var showExpenseDialog by remember { mutableStateOf(false) }
    var showCloseConfirmation by remember { mutableStateOf(false) }
    var expenseTitle by remember { mutableStateOf("") }
    var expenseAmount by remember { mutableStateOf("") }
    var expenseNote by remember { mutableStateOf("") }
    var expenseCategory by remember { mutableStateOf("other") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 15.dp, vertical = 13.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f)) {
                Text("Ringkasan", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp, color = p.ink)
                Text("Pantau penjualan, HPP, pengeluaran, dan operasional hari ini.", fontSize = 12.sp, color = p.muted, modifier = Modifier.padding(top = 2.dp))
            }
            Button(
                onClick = onReload,
                shape = RoundedCornerShape(999.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 13.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text("Muat ulang", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (pendingOpnameSession != null) {
            val submitter = pendingOpnameSession.submittedByName?.takeIf { it.isNotBlank() }
                ?: pendingOpnameSession.performedByName?.takeIf { it.isNotBlank() }
                ?: "Petugas"
            val totalItems = pendingOpnameSession.details.size
            val varianceCount = pendingOpnameSession.details.count { d ->
                val diff = d.difference?.replace(',', '.')?.toDoubleOrNull()
                    ?: run {
                        val phys = d.physicalStock?.replace(',', '.')?.toDoubleOrNull()
                        val sys = d.systemStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
                        phys?.minus(sys)
                    }
                diff != null && kotlin.math.abs(diff) > 0.000001
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .clickable(onClick = onOpenPendingOpname),
                shape = CardShapeMedium,
                border = BorderStroke(1.3.dp, p.warningText),
                colors = CardDefaults.cardColors(containerColor = p.warningBg)
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = p.warningText,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            "Permintaan Persetujuan Stock Opname",
                            color = p.warningText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        "Sesi ${pendingOpnameSession.opnameNumber} oleh $submitter ($totalItems bahan, $varianceCount selisih) menunggu persetujuan Admin/Supervisor.",
                        color = p.ink,
                        fontSize = 12.sp
                    )
                    Button(
                        onClick = onOpenPendingOpname,
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                        shape = ButtonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = CoffeeGreen, contentColor = Color.White)
                    ) {
                        Text("Ketuk untuk Setujui / Tolak Sekarang", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
        if (pendingRestockCount > 0 || unpaidOrderCount > 0 || pendingRecipeValidationCount > 0 || lowStockIngredientCount > 0) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                shape = CardShapeMedium,
                border = BorderStroke(1.1.dp, p.accent),
                colors = CardDefaults.cardColors(containerColor = p.cardHighlight)
            ) {
                Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = p.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            "Pemberitahuan Aktivitas Perlu Tindakan",
                            color = p.ink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    if (pendingRestockCount > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.card)
                                .border(1.dp, p.warningText.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenPendingRestock)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Permintaan Restok ($pendingRestockCount)", color = p.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Ketuk untuk langsung ke menu Setujui / Tolak Restok", color = p.warningText, fontSize = 11.sp)
                            }
                            Text("Setujui →", color = p.accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                    if (unpaidOrderCount > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.card)
                                .border(1.dp, p.accent.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenUnpaidOrders)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Pesanan Menunggu Bayar ($unpaidOrderCount)", color = p.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Ketuk untuk langsung ke menu Setujui Pembayaran", color = p.muted, fontSize = 11.sp)
                            }
                            Text("Tinjau →", color = p.accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                    if (pendingRecipeValidationCount > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.card)
                                .border(1.dp, p.warningText.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenRecipeValidation)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Validasi Resep ($pendingRecipeValidationCount Menunggu)", color = p.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Ketuk untuk langsung ke menu Validasi Resep", color = p.warningText, fontSize = 11.sp)
                            }
                            Text("Validasi →", color = p.accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                    if (lowStockIngredientCount > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.card)
                                .border(1.dp, p.dangerText.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenLowStock)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Stok Bahan Kritis ($lowStockIngredientCount Bahan)", color = p.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Ketuk untuk periksa & ambil stok dari Gudang", color = p.dangerText, fontSize = 11.sp)
                            }
                            Text("Ambil Stok →", color = p.dangerText, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        if (data == null) {
            EmptyCard("Data dasbor belum dimuat. Tekan Muat ulang untuk mencoba kembali.")
        } else {
            // Quantro 2x2 Overview KPI Cards (Hero Dark Card 1 + 3 Crisp Icon Cards)
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF16181D), Color(0xFF23262F))
                            )
                        )
                        .border(1.dp, Color(0xFF2B2F3A), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(QuantroAmber.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = QuantroAmberLight, modifier = Modifier.size(17.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(CoffeeGreenDarkBg)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text("Lunas", color = CoffeeGreenLight, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Penjualan hari ini", fontSize = 11.sp, color = Color(0xFFA8B0BF), fontWeight = FontWeight.SemiBold)
                        Text(
                            text = rupiah(data.todaySales?.toDoubleOrNull()?.toLong() ?: 0L),
                            fontSize = 19.sp,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
                QuantroKpiCard(
                    title = "Pesanan hari ini",
                    value = data.todayOrders.toString(),
                    icon = Icons.Rounded.ShoppingCart,
                    iconBg = if (p.isDark) CoffeeInfoDarkBg else CoffeeInfoSoft,
                    iconTint = if (p.isDark) CoffeeInfoLight else CoffeeInfo,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuantroKpiCard(
                    title = "Belum dibayar",
                    value = data.pendingOrders.toString(),
                    icon = Icons.Rounded.Schedule,
                    iconBg = p.warningBg,
                    iconTint = p.warningText,
                    modifier = Modifier.weight(1f)
                )
                QuantroKpiCard(
                    title = "Bahan menipis",
                    value = data.lowStockCount.toString(),
                    icon = Icons.Rounded.Warning,
                    iconBg = if (data.lowStockCount > 0) p.dangerBg else p.cardAlt,
                    iconTint = if (data.lowStockCount > 0) p.dangerText else p.muted,
                    modifier = Modifier.weight(1f)
                )
            }
            Card(Modifier.fillMaxWidth().padding(top = 12.dp), shape = RoundedCornerShape(16.dp), border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Penjualan & biaya", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.ink)
                            Text("Transaksi lunas, HPP resep, dan pengeluaran", fontSize = 11.sp, color = p.muted)
                        }
                        TextButton(onClick = { showExpenseDialog = true }) { Text("+ Pengeluaran", color = p.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("daily" to "Harian", "weekly" to "Mingguan", "monthly" to "Bulanan", "yearly" to "Tahunan").forEach { (key, label) ->
                            FilterChip(
                                selected = selectedPeriod == key,
                                onClick = { if (selectedPeriod != key) onPeriodChange(key) },
                                label = { Text(label, fontSize = 10.sp, maxLines = 1) },
                                colors = p.chipColors()
                            )
                        }
                    }
                    val dateContext = LocalContext.current
                    TextButton(onClick = {
                        val calendar = java.util.Calendar.getInstance()
                        val format = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT)
                        financeChart?.date?.let { value -> runCatching { format.parse(value) }.getOrNull()?.let { calendar.time = it } }
                        android.app.DatePickerDialog(dateContext, { _, year, month, day ->
                            onDateChange(String.format(java.util.Locale.ROOT, "%04d-%02d-%02d", year, month + 1, day))
                        }, calendar.get(java.util.Calendar.YEAR), calendar.get(java.util.Calendar.MONTH), calendar.get(java.util.Calendar.DAY_OF_MONTH)).apply {
                            datePicker.maxDate = System.currentTimeMillis()
                            financeChart?.firstDate?.take(10)?.let { value -> runCatching { format.parse(value) }.getOrNull()?.let { datePicker.minDate = it.time } }
                        }.show()
                    }) { Text("Pilih tanggal / bulan / tahun: ${financeChart?.date ?: "Hari ini"}", color = p.accent) }
                    Text("Harian: per jam · Bulanan: per tanggal · Tahunan: per bulan. Pilih tanggal dalam periode yang ingin dilihat.", color = p.muted, fontSize = 10.sp)
                    if (financeChart == null || financeChart.labels.isEmpty()) {
                        Box(Modifier.fillMaxWidth().height(155.dp), contentAlignment = Alignment.Center) {
                            Text("Data grafik belum tersedia. Periksa tabel pengeluaran dan koneksi API.", color = p.muted, fontSize = 12.sp)
                        }
                    } else {
                        FinanceLineChart(financeChart)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            financeChart.labels.filterIndexed { index, _ -> index % maxOf(1, (financeChart.labels.size - 1) / 4) == 0 || index == financeChart.labels.lastIndex }.forEach { label -> Text(label, color = p.muted, fontSize = 9.sp) }
                        }
                        val peak = financeChart.sales.maxOrNull() ?: 0.0
                        if (peak > 0) Text("Penjualan tertinggi: ${financeChart.labels.getOrNull(financeChart.sales.indexOf(peak)).orEmpty()} · ${rupiah(peak.toLong())}", color = p.chartSales, fontSize = 12.sp)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            financeChart.labels.forEachIndexed { index, label ->
                                Column(Modifier.padding(vertical = 8.dp)) {
                                    Text(label, color = p.muted, fontSize = 10.sp)
                                    Text(rupiah(financeChart.sales.getOrElse(index) { 0.0 }.toLong()), color = p.chartSales, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FinanceMetric("Penjualan", financeChart?.salesTotal, financeChart?.sales?.sumOf { it.toLong() } ?: 0L, p.chartSales, Modifier.weight(1f))
                        FinanceMetric("HPP resep", financeChart?.hppTotal, financeChart?.hpp?.sumOf { it.toLong() } ?: 0L, p.chartHpp, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 7.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FinanceMetric("Biaya operasi", financeChart?.expenseTotal, financeChart?.expenses?.sumOf { it.toLong() } ?: 0L, p.chartExpense, Modifier.weight(1f))
                        FinanceMetric("Estimasi hasil", financeChart?.estimatedOperatingResult, 0L, p.successText, Modifier.weight(1f))
                    }
                    if ((financeChart?.uncostedLines ?: 0) > 0) Text("${financeChart?.uncostedLines} item transaksi belum memiliki snapshot HPP; nilai hasil usaha masih perkiraan.", fontSize = 10.sp, color = p.muted, modifier = Modifier.padding(top = 6.dp))
                    if ((financeChart?.unverifiedCostLines ?: 0) > 0) Text("${financeChart?.unverifiedCostLines} item memakai HPP bahan yang belum diverifikasi; laba kotor masih indikatif.", fontSize = 10.sp, color = p.muted, modifier = Modifier.padding(top = 4.dp))
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                DashboardSmallMetric("Penjualan minggu ini", rupiah(data.weekSales?.toDoubleOrNull()?.toLong() ?: 0L), Modifier.weight(1f))
                DashboardSmallMetric("Penjualan bulan ini", rupiah(data.monthSales?.toDoubleOrNull()?.toLong() ?: 0L), Modifier.weight(1f))
            }
            Text("Operasional", fontWeight = FontWeight.Bold, color = p.ink, fontSize = 16.sp, modifier = Modifier.padding(top = 13.dp, bottom = 2.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                DashboardSmallMetric("Jumlah menu aktif", data.menuCount.toString(), Modifier.weight(1f))
                DashboardSmallMetric("Akun karyawan", data.staffCount.toString(), Modifier.weight(1f))
            }
            Card(Modifier.fillMaxWidth().padding(top = 10.dp), shape = CardShapeLarge, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Karyawan bertugas hari ini", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.ink)
                            Text(data.workDay ?: "Hari ini", fontSize = 12.sp, color = p.muted, modifier = Modifier.padding(top = 2.dp))
                        }
                        Box(Modifier.background(p.cardHighlight, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 7.dp)) {
                            Text("${data.onDutyCount} orang", fontWeight = FontWeight.ExtraBold, color = p.accent, fontSize = 14.sp)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    listOf("cashier" to "Kasir", "waiter" to "Waiters", "barista" to "Barista", "chef" to "Koki").chunked(2).forEach { group ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            group.forEach { (key, label) -> DashboardSmallMetric(label, (data.onDutyByRole[key] ?: 0).toString(), Modifier.weight(1f)) }
                        }
                    }
                    HorizontalDivider(color = p.divider, modifier = Modifier.padding(vertical = 10.dp))
                    Text("Daftar nama", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = p.ink)
                    if (data.onDutyStaff.isEmpty()) {
                        Text("Belum ada karyawan dijadwalkan bertugas hari ini. Atur melalui Lainnya → Pegawai.", fontSize = 12.sp, color = p.muted, modifier = Modifier.padding(top = 6.dp))
                    } else data.onDutyStaff.forEach { person ->
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(34.dp).background(p.cardHighlight, CircleShape), contentAlignment = Alignment.Center) { Text(person.name.firstOrNull()?.uppercase() ?: "K", color = p.accent, fontWeight = FontWeight.Bold) }
                            Column(Modifier.padding(start = 10.dp).weight(1f)) {
                                Text(person.name, color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(roleTitle(person.role), color = p.muted, fontSize = 11.sp)
                            }
                            Text("● Bertugas", color = p.successText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            if (expenses.isNotEmpty()) {
                Card(Modifier.fillMaxWidth().padding(top = 10.dp), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Text("Pengeluaran terbaru", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = p.ink)
                        expenses.take(5).forEach { expense ->
                            Row(Modifier.fillMaxWidth().padding(top = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(expense.title, fontSize = 12.sp, color = p.ink, fontWeight = FontWeight.SemiBold)
                                    Text("${expense.category ?: "other"} · ${expense.recordedByName ?: "Admin"}", fontSize = 10.sp, color = p.muted)
                                }
                                Text(rupiah(expense.amountRupiah()), fontSize = 12.sp, color = p.inkSecondary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = { showCloseConfirmation = true },
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                shape = ButtonShape,
                border = BorderStroke(1.dp, p.accent.copy(alpha = 0.7f))
            ) {
                Text("Tutup & Simpan Laporan Hari Ini", color = p.inkSecondary, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(18.dp))
    }
    if (showExpenseDialog) {
        AdminRecordExpenseDialog(
            workDayLabel = data?.workDay ?: "Hari ini",
            title = expenseTitle,
            amount = expenseAmount,
            category = expenseCategory,
            note = expenseNote,
            onTitleChange = { expenseTitle = it },
            onAmountChange = { expenseAmount = formatMoneyInput(it) },
            onCategoryChange = { expenseCategory = it },
            onNoteChange = { expenseNote = it },
            onDismiss = { showExpenseDialog = false },
            onSave = {
                val amount = parseMoneyInput(expenseAmount)
                if (expenseTitle.isNotBlank() && amount != null && amount >= 1) {
                    onAddExpense(expenseTitle.trim(), amount, expenseNote.trim().ifBlank { null }, expenseCategory)
                    expenseTitle = ""; expenseAmount = ""; expenseNote = ""; expenseCategory = "other"; showExpenseDialog = false
                }
            }
        )
    }
    if (showCloseConfirmation) {
        AdminCloseDayDialog(
            dashboard = data,
            financeChart = financeChart,
            expenses = expenses,
            onDismiss = { showCloseConfirmation = false },
            onConfirmCloseDay = {
                showCloseConfirmation = false
                onCloseDay()
            }
        )
    }
}

@Composable
internal fun FinanceLineChart(data: FinanceChartDto) {
    val p = LocalCoffeePalette.current
    val sales = data.sales.map { it.toFloat() }
    val spend = data.expenses.map { it.toFloat() }
    val hpp = data.hpp.map { it.toFloat() }
    val count = maxOf(sales.size, spend.size, hpp.size)
    if (count < 2) {
        Box(Modifier.fillMaxWidth().height(145.dp), contentAlignment = Alignment.Center) { Text("Belum cukup data untuk grafik.", color = p.muted, fontSize = 12.sp) }
        return
    }
    val maximum = maxOf(sales.maxOrNull() ?: 0f, spend.maxOrNull() ?: 0f, hpp.maxOrNull() ?: 0f, 1f)
    Canvas(Modifier.fillMaxWidth().height(158.dp).padding(horizontal = 5.dp, vertical = 8.dp)) {
        val left = 8f
        val right = size.width - 8f
        val top = 8f
        val bottom = size.height - 8f
        val chartWidth = right - left
        val chartHeight = bottom - top
        repeat(4) { row ->
            val y = top + chartHeight * row / 3f
            drawLine(p.chartGrid, Offset(left, y), Offset(right, y), strokeWidth = 1f)
        }
        fun point(index: Int, value: Float): Offset {
            val x = left + chartWidth * index / (count - 1).toFloat()
            val y = bottom - (value / maximum) * chartHeight
            return Offset(x, y)
        }
        fun drawSeries(values: List<Float>, color: Color, fillArea: Boolean = false) {
            if (values.isEmpty()) return
            val path = Path()
            values.forEachIndexed { index, value ->
                val position = point(index, value)
                if (index == 0) path.moveTo(position.x, position.y) else {
                    val previous = point(index - 1, values[index - 1])
                    val midpoint = (previous.x + position.x) / 2f
                    path.cubicTo(midpoint, previous.y, midpoint, position.y, position.x, position.y)
                }
            }
            if (fillArea && values.size >= 2) {
                val fillPath = Path().apply {
                    addPath(path)
                    lineTo(point(values.lastIndex, values.last()).x, bottom)
                    lineTo(point(0, values.first()).x, bottom)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(color.copy(alpha = 0.28f), color.copy(alpha = 0.01f)),
                        startY = top,
                        endY = bottom
                    )
                )
            }
            drawPath(path, color, style = Stroke(width = if (fillArea) 4f else 3f))
            values.forEachIndexed { index, value -> drawCircle(color, radius = if (fillArea) 4.5f else 3.5f, center = point(index, value)) }
        }
        drawSeries(sales, p.chartSales, fillArea = true)
        drawSeries(spend, p.chartExpense)
        drawSeries(hpp, p.chartHpp)
    }
}

@Composable
private fun QuantroKpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    val p = LocalCoffeePalette.current
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        border = p.cardBorderStroke(),
        colors = CardDefaults.cardColors(containerColor = p.card)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(title, fontSize = 11.sp, color = p.muted, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                text = value,
                fontSize = 20.sp,
                color = p.ink,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
internal fun FinanceMetric(title: String, total: String?, fallback: Long, accent: Color, modifier: Modifier = Modifier) {
    val p = LocalCoffeePalette.current
    Column(modifier.clip(RoundedCornerShape(12.dp)).background(p.cardAlt).border(1.dp, p.cardBorder, RoundedCornerShape(12.dp)).padding(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(Modifier.size(8.dp).background(accent, CircleShape))
            Text(title, fontSize = 10.sp, color = p.muted)
        }
        Text(rupiah(total?.toDoubleOrNull()?.toLong() ?: fallback), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = p.ink, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
internal fun ShoppingListPage(
    items: List<ShoppingListItemDto>,
    warehouseItems: List<WarehouseItemDto>,
    name: String,
    quantity: String,
    unit: String,
    plannedDate: String,
    estimatedCost: String,
    note: String,
    busy: Boolean,
    onSelectWarehouseItem: (WarehouseItemDto) -> Unit,
    onQuantity: (String) -> Unit,
    onPlannedDate: (String) -> Unit,
    onEstimatedCost: (String) -> Unit,
    onNote: (String) -> Unit,
    onCreate: () -> Unit,
    onTogglePurchased: (ShoppingListItemDto) -> Unit,
    onDelete: (ShoppingListItemDto) -> Unit
) {
    val p = LocalCoffeePalette.current
    var deleteTarget by remember { mutableStateOf<ShoppingListItemDto?>(null) }
    var showWarehousePicker by remember { mutableStateOf(false) }
    var warehouseSearch by remember { mutableStateOf("") }
    val selectedWarehouseItem = remember(warehouseItems, name, unit) {
        warehouseItems.firstOrNull { it.name == name && it.purchaseUnit == unit }
    }
    val monthLabel = remember {
        SimpleDateFormat("MMMM yyyy", idLocale).format(java.util.Date())
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 15.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 13.dp)
    ) {
        item {
            Column {
                Text("Daftar Belanja", fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = CoffeeDisplayFont, color = p.ink)
                Text("Rencana belanja $monthLabel. Pilih barang yang sudah terdaftar di Gudang; saldo saat ini ditampilkan sebagai acuan.", color = p.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp, bottom = 10.dp))
                Card(Modifier.fillMaxWidth(), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("Tambah kebutuhan", fontWeight = FontWeight.Bold, color = p.ink, fontSize = 17.sp)
                        OutlinedButton(onClick = { showWarehousePicker = true; warehouseSearch = "" }, enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp), border = BorderStroke(1.dp, p.inputBorder)) {
                            Column(Modifier.fillMaxWidth()) {
                                Text(name.ifBlank { "Pilih nama barang dari Gudang" }, color = p.ink, fontWeight = FontWeight.SemiBold)
                                selectedWarehouseItem?.let { item ->
                                    val factor = item.conversionToBase.toDoubleOrNull() ?: 1.0
                                    val currentInPurchaseUnit = if (factor > 0) (item.currentStock.toDoubleOrNull() ?: 0.0) / factor else 0.0
                                    Text("Saldo gudang: ${formatQuantityDisplay(currentInPurchaseUnit.toString())} ${item.purchaseUnit}", color = p.muted, fontSize = 10.sp)
                                }
                            }
                        }
                        if (warehouseItems.isEmpty()) Text("Belum ada barang di Gudang. Tambahkan barang melalui menu Gudang Stok terlebih dahulu.", color = p.dangerText, fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                            OutlinedTextField(value = quantity, onValueChange = onQuantity, modifier = Modifier.weight(1f), label = { Text("Jumlah") }, singleLine = true, shape = InputShape, colors = p.textFieldColors())
                            OutlinedTextField(value = unit, onValueChange = {}, readOnly = true, modifier = Modifier.weight(1f), label = { Text("Satuan") }, singleLine = true, shape = InputShape, colors = p.textFieldColors())
                        }
                        OutlinedTextField(value = plannedDate, onValueChange = onPlannedDate, modifier = Modifier.fillMaxWidth(), label = { Text("Tanggal rencana (YYYY-MM-DD, opsional)") }, singleLine = true, shape = InputShape, colors = p.textFieldColors())
                        OutlinedTextField(value = estimatedCost, onValueChange = onEstimatedCost, modifier = Modifier.fillMaxWidth(), label = { Text("Perkiraan biaya (opsional, Rp)") }, singleLine = true, shape = InputShape, colors = p.textFieldColors())
                        OutlinedTextField(value = note, onValueChange = onNote, modifier = Modifier.fillMaxWidth(), label = { Text("Catatan (opsional)") }, minLines = 2, shape = InputShape, colors = p.textFieldColors())
                        Button(onClick = onCreate, enabled = !busy, modifier = Modifier.fillMaxWidth().height(46.dp), shape = ButtonShape, colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)) {
                            Text(if (busy) "Menyimpan..." else "Tambah ke daftar belanja", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text("Rencana bulan ini", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = p.ink, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                if (items.isEmpty()) EmptyCard("Belum ada kebutuhan belanja untuk bulan ini. Tambahkan barang pada formulir di atas.")
            }
        }
        items(items, key = { it.id }) { item ->
            Card(Modifier.fillMaxWidth().padding(bottom = 9.dp), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = if (item.isPurchased()) p.cardAlt else p.card)) {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(item.itemName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = p.ink, textDecoration = if (item.isPurchased()) TextDecoration.LineThrough else TextDecoration.None)
                            Text("Jumlah: ${item.quantity ?: "1"} ${item.unit}", color = p.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp))
                            Text("Tanggal: ${item.plannedDate ?: "Belum dijadwalkan"}", color = p.muted, fontSize = 12.sp)
                            if (item.estimatedCostRupiah() > 0) Text("Perkiraan biaya: ${rupiah(item.estimatedCostRupiah())}", color = p.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Box(Modifier.background(if (item.isPurchased()) p.successBg else p.warningBg, RoundedCornerShape(10.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                            Text(if (item.isPurchased()) "✓ DIBELI" else "RENCANA", color = if (item.isPurchased()) p.successText else p.warningText, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (!item.note.isNullOrBlank()) Text(item.note, color = p.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
                    if (!item.createdByName.isNullOrBlank()) Text("Ditambahkan oleh ${item.createdByName}", color = p.muted, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onTogglePurchased(item) }, modifier = Modifier.weight(1f), enabled = !busy, shape = RoundedCornerShape(10.dp)) {
                            Text(if (item.isPurchased()) "Batalkan selesai" else "Tandai dibeli", color = p.ink)
                        }
                        TextButton(onClick = { deleteTarget = item }, enabled = !busy) {
                            Text("Hapus", color = p.dangerText, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
    if (showWarehousePicker) {
        val matchingWarehouseItems = warehouseItems.filter { it.name.contains(warehouseSearch, ignoreCase = true) }
        AlertDialog(
            onDismissRequest = { showWarehousePicker = false },
            title = { Text("Pilih barang Gudang") },
            text = {
                Column {
                    OutlinedTextField(value = warehouseSearch, onValueChange = { warehouseSearch = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Cari barang") }, singleLine = true, colors = p.textFieldColors())
                    Column(Modifier.fillMaxWidth().heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                        if (matchingWarehouseItems.isEmpty()) Text("Barang tidak ditemukan.", color = p.muted, modifier = Modifier.padding(12.dp))
                        matchingWarehouseItems.forEach { item ->
                            val factor = item.conversionToBase.toDoubleOrNull() ?: 1.0
                            val currentInPurchaseUnit = if (factor > 0) (item.currentStock.toDoubleOrNull() ?: 0.0) / factor else 0.0
                            TextButton(onClick = { onSelectWarehouseItem(item); showWarehousePicker = false }, modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.fillMaxWidth()) {
                                    Text(item.name, color = p.ink, fontWeight = FontWeight.SemiBold)
                                    Text("Stok ${formatQuantityDisplay(currentInPurchaseUnit.toString())} ${item.purchaseUnit} · HPP ${rupiah((item.unitCost.toDoubleOrNull()?.times(factor) ?: 0.0).toLong())}/${item.purchaseUnit}", color = p.muted, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showWarehousePicker = false }) { Text("Tutup") } }
        )
    }
    if (deleteTarget != null) {
        val target = deleteTarget!!
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus dari daftar belanja?") },
            text = { Text("Barang ${target.itemName} akan dihapus dari jadwal belanja. Aksi ini tidak mengubah daftar menu atau stok menu.") },
            confirmButton = {
                TextButton(onClick = { deleteTarget = null; onDelete(target) }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Batal") } }
        )
    }
}

@Composable
internal fun DashboardSmallMetric(title: String, value: String, modifier: Modifier = Modifier) {
    val p = LocalCoffeePalette.current
    Card(modifier.padding(top = 7.dp), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.cardAlt)) {
        Column(Modifier.fillMaxWidth().padding(13.dp)) {
            Text(title, color = p.muted, fontSize = 11.sp, minLines = 2, lineHeight = 14.sp)
            Text(value, color = p.accent, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 4.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
internal fun AdminTemperatureSelector(
    selectedOptions: List<String>,
    onChange: (List<String>) -> Unit
) {
    val p = LocalCoffeePalette.current
    val normalized = normalizeTemperatureOptions(selectedOptions).ifEmpty { listOf("hot", "cold") }
    val hotActive = "hot" in normalized
    val coldActive = "cold" in normalized
    Column(Modifier.fillMaxWidth().padding(top = 6.dp)) {
        Text("Pilihan suhu minuman", color = p.muted, fontSize = 12.sp)
        Row(
            modifier = Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = hotActive,
                onClick = { onChange(toggleTemperatureOption(normalized, "hot")) },
                label = {
                    Text(
                        if (hotActive) "✓ Panas" else "Panas (Nonaktif)",
                        fontSize = 11.sp,
                        fontWeight = if (hotActive) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = p.chipColors()
            )
            FilterChip(
                selected = coldActive,
                onClick = { onChange(toggleTemperatureOption(normalized, "cold")) },
                label = {
                    Text(
                        if (coldActive) "✓ Dingin" else "Dingin (Nonaktif)",
                        fontSize = 11.sp,
                        fontWeight = if (coldActive) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = p.chipColors()
            )
        }
        Text(
            text = temperatureAvailabilitySummary(normalized),
            color = p.muted,
            fontSize = 10.sp,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
internal fun AdminMenuPage(
    menuItems: List<MenuItemDto>, categories: List<CategoryDto>,
    editPriceMap: Map<Long, String>, editDiscountMap: Map<Long, String>,
    editAvailabilityMap: Map<Long, Boolean>, editNameMap: Map<Long, String>,
    editDescriptionMap: Map<Long, String>, editCategoryMap: Map<Long, Long>,
    editTemperatureMap: Map<Long, List<String>>,
    onPriceChanged: (Long, String) -> Unit,
    onDiscountChanged: (Long, String) -> Unit, onAvailabilityChanged: (Long, Boolean) -> Unit,
    onNameChanged: (Long, String) -> Unit, onDescriptionChanged: (Long, String) -> Unit,
    onCategoryChanged: (Long, Long) -> Unit,
    onTemperatureOptionsChanged: (Long, List<String>) -> Unit,
    onReplaceImage: (MenuItemDto) -> Unit,
    categoryName: String, categorySortOrder: String, editingCategoryId: Long?,
    onCategoryName: (String) -> Unit, onCategorySortOrder: (String) -> Unit,
    onEditCategory: (CategoryDto) -> Unit, onCancelCategoryEdit: () -> Unit,
    onSaveCategory: () -> Unit, onSetCategoryActive: (CategoryDto, Boolean) -> Unit,
    onSave: (MenuItemDto) -> Unit, onDelete: (MenuItemDto) -> Unit,
    newName: String, newDescription: String, newPrice: String, newDiscountPercent: String, selectedCategoryId: Long?,
    newTemperatureOptions: List<String>,
    selectedImageUris: List<Uri>, onPickImages: () -> Unit,
    onNewName: (String) -> Unit, onNewDescription: (String) -> Unit, onNewPrice: (String) -> Unit,
    onNewDiscountPercent: (String) -> Unit, onSelectedCategory: (Long) -> Unit,
    onNewTemperatureOptions: (List<String>) -> Unit,
    onCreate: () -> Unit
) {
    val p = LocalCoffeePalette.current
    val context = LocalContext.current
    val activeCategories = remember(categories) { categories.filter { it.isActive != 0 } }
    val effectiveNewCategory = remember(activeCategories, selectedCategoryId) {
        activeCategories.firstOrNull { it.id == selectedCategoryId } ?: activeCategories.firstOrNull()
    }
    var previewBitmaps by remember(selectedImageUris) { mutableStateOf<List<Bitmap>>(emptyList()) }
    var deleteTarget by remember { mutableStateOf<MenuItemDto?>(null) }
    var showCategoryManager by remember { mutableStateOf(false) }
    var showAddMenuForm by remember { mutableStateOf(false) }
    LaunchedEffect(editingCategoryId) {
        if (editingCategoryId != null) showCategoryManager = true
    }
    LaunchedEffect(selectedImageUris) {
        previewBitmaps = withContext(Dispatchers.IO) {
            selectedImageUris.take(5).mapNotNull { uri ->
                try { decodeUriThumbnail(context, uri) } catch (_: Exception) { null }
            }
        }
    }
    LazyColumn(Modifier.fillMaxSize().padding(14.dp)) {
        item {
            Column(Modifier.fillMaxWidth()) {
        Text("Menu & Harga", fontSize = 23.sp, fontWeight = FontWeight.Bold, fontFamily = CoffeeDisplayFont, color = p.ink)
        Text("Kelola foto, harga, dan ketersediaan. Stok jual dihitung dari bahan dan resep yang sudah divalidasi.", color = p.muted, fontSize = 12.sp)
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { showCategoryManager = !showCategoryManager },
                modifier = Modifier.weight(1f),
                shape = ButtonShape,
                border = BorderStroke(1.dp, p.inputBorder)
            ) { Text(if (showCategoryManager) "▲ Kategori" else "Kategori (${categories.size})", color = p.ink, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            Button(
                onClick = { showAddMenuForm = !showAddMenuForm },
                modifier = Modifier.weight(1f),
                shape = ButtonShape,
                colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
            ) { Text(if (showAddMenuForm) "▲ Tutup Form" else "+ Tambah Menu", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
        }
        if (showCategoryManager) Card(Modifier.fillMaxWidth().padding(top = 10.dp), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
            Column(Modifier.padding(13.dp)) {
                Text("Kelola kategori", fontWeight = FontWeight.Bold, color = p.ink, fontSize = 15.sp)
                Field("Nama kategori", categoryName, onCategoryName)
                Field("Urutan tampilan", categorySortOrder, onCategorySortOrder)
                Button(onClick = onSaveCategory, modifier = Modifier.fillMaxWidth().padding(top = 4.dp), shape = ButtonShape, colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)) {
                    Text(if (editingCategoryId == null) "Tambah kategori" else "Simpan kategori", fontWeight = FontWeight.Bold)
                }
                if (editingCategoryId != null) TextButton(onClick = onCancelCategoryEdit, modifier = Modifier.fillMaxWidth()) { Text("Batal edit kategori", color = p.accent) }
                categories.forEach { category ->
                    Row(Modifier.fillMaxWidth().padding(top = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(category.name, color = p.ink, fontWeight = FontWeight.SemiBold)
                            Text("${category.menuCount ?: 0} menu aktif · ${if (category.isActive != 0) "Aktif" else "Diarsipkan"}", color = p.muted, fontSize = 11.sp)
                        }
                        TextButton(onClick = { onEditCategory(category) }) { Text("Edit", color = p.accent) }
                        TextButton(onClick = { onSetCategoryActive(category, category.isActive == 0) }) {
                            Text(if (category.isActive == 0) "Munculkan menu" else "Arsipkan", color = if (category.isActive == 0) p.successText else p.dangerText)
                        }
                    }
                }
            }
        }
        if (showAddMenuForm) Card(Modifier.fillMaxWidth().padding(top = 10.dp), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
            Column(Modifier.padding(13.dp)) {
                Text("Tambah menu baru", fontWeight = FontWeight.Bold, color = p.ink, fontSize = 15.sp)
                Field("Nama menu", newName, onNewName)
                Field("Deskripsi (opsional)", newDescription, onNewDescription)
                Text("Foto makanan/minuman (maksimal 5 foto)", fontSize = 12.sp, color = p.muted, modifier = Modifier.padding(top = 7.dp))
                Button(onClick = onPickImages, modifier = Modifier.fillMaxWidth(), shape = ButtonShape, colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)) {
                    Text(if (selectedImageUris.isEmpty()) "Pilih hingga 5 foto dari galeri" else "Pilih/ganti foto (${selectedImageUris.size}/5)", fontWeight = FontWeight.Bold)
                }
                if (previewBitmaps.isNotEmpty()) {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        previewBitmaps.forEachIndexed { index, preview ->
                            Image(
                                preview.asImageBitmap(), contentDescription = "Pratinjau foto ${index + 1}",
                                modifier = Modifier.width(96.dp).aspectRatio(1f).clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                    Text("Geser foto ke samping untuk melihat pilihan. Maksimal 5 foto.", fontSize = 10.sp, color = p.muted, modifier = Modifier.padding(top = 3.dp))
                } else {
                    Box(Modifier.padding(top = 6.dp).width(100.dp).aspectRatio(1f).clip(RoundedCornerShape(14.dp)).background(p.cardHighlight), contentAlignment = Alignment.Center) {
                        Text("Belum ada foto", color = p.accent, fontSize = 11.sp)
                    }
                }
                Text("Foto akan disimpan di server agar dapat dilihat semua perangkat.", fontSize = 10.sp, color = p.muted, modifier = Modifier.padding(top = 4.dp))
                Text("Kategori", fontSize = 12.sp, color = p.muted, modifier = Modifier.padding(top = 5.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    activeCategories.forEach { cat -> FilterChip(selected = effectiveNewCategory?.id == cat.id, onClick = { onSelectedCategory(cat.id) }, label = { Text(cat.name) }, colors = p.chipColors()) }
                }
                if (isDrinkCategoryName(effectiveNewCategory?.name)) {
                    AdminTemperatureSelector(
                        selectedOptions = newTemperatureOptions,
                        onChange = onNewTemperatureOptions
                    )
                }
                Field("Harga (contoh 20,000)", newPrice, onNewPrice)
                Text("Stok jual akan dihitung setelah bahan dimasukkan ke resep dan resep divalidasi.", fontSize = 11.sp, color = p.muted, modifier = Modifier.padding(top = 5.dp))
                Field("Diskon persen (0–100)", newDiscountPercent, onNewDiscountPercent)
                Text("Harga setelah diskon dihitung otomatis untuk pelanggan.", fontSize = 10.sp, color = p.muted)
                Button(onClick = onCreate, modifier = Modifier.fillMaxWidth().padding(top = 4.dp), shape = ButtonShape, colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)) { Text("Simpan menu baru", fontWeight = FontWeight.Bold) }
            }
        }
        Text("Daftar menu saat ini", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = p.ink, modifier = Modifier.padding(top = 14.dp))
            }
        }
        if (menuItems.isEmpty()) item { EmptyCard("Belum ada menu aktif. Tambahkan menu baru menggunakan formulir di atas.") }
        items(menuItems, key = { it.id }) { item ->
            val availability = editAvailabilityMap[item.id] ?: ((item.isAvailable ?: 1) != 0)
            val stock = item.stock ?: 0
            val effectiveCategoryId = editCategoryMap[item.id] ?: item.categoryId
            val effectiveCategoryName = categories.firstOrNull { it.id == effectiveCategoryId }?.name ?: item.categoryName
            val isDrinkMenu = isDrinkCategoryName(effectiveCategoryName)
            val itemTemps = editTemperatureMap[item.id] ?: item.availableTemperatureOptions()
            val statusText = when {
                !availability -> "DINONAKTIFKAN ADMIN"
                stock <= 0 -> "SEDANG KOSONG · STOK 0"
                else -> "TERSEDIA"
            }
            Card(Modifier.fillMaxWidth().padding(top = 8.dp), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                Column(Modifier.padding(13.dp)) {
                    AdminMenuImagePreview(item)
                    OutlinedButton(onClick = { onReplaceImage(item) }, modifier = Modifier.fillMaxWidth().padding(top = 5.dp), shape = ButtonShape, border = BorderStroke(1.dp, p.inputBorder)) { Text("Ganti foto utama", color = p.ink) }
                    Field("Nama menu", editNameMap[item.id] ?: item.name, { onNameChanged(item.id, it) })
                    Field("Deskripsi", editDescriptionMap[item.id] ?: item.description.orEmpty(), { onDescriptionChanged(item.id, it) })
                    Text("Kategori", color = p.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        activeCategories.forEach { category ->
                            FilterChip(selected = effectiveCategoryId == category.id,
                                onClick = { onCategoryChanged(item.id, category.id) }, label = { Text(category.name) }, colors = p.chipColors())
                        }
                    }
                    if (isDrinkMenu) {
                        AdminTemperatureSelector(
                            selectedOptions = itemTemps,
                            onChange = { nextTemps -> onTemperatureOptionsChanged(item.id, nextTemps) }
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = 5.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text("Status pelanggan", fontSize = 12.sp, color = p.muted)
                            Text(statusText, fontSize = 10.sp, color = if (availability && stock > 0) p.successText else p.dangerText, fontWeight = FontWeight.Bold)
                        }
                        Switch(checked = availability, onCheckedChange = { onAvailabilityChanged(item.id, it) })
                    }
                    Field("Harga rupiah", formatMoneyInput(editPriceMap[item.id] ?: item.priceRupiah().toString()), { onPriceChanged(item.id, it) })
                    Text("Stok jual otomatis dari resep dan persediaan bahan: $stock porsi", color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    Field("Diskon (%)", editDiscountMap[item.id] ?: item.discountPercentValue().toString(), { onDiscountChanged(item.id, it) }, modifier = Modifier.fillMaxWidth())
                    if (item.discountPercentValue() > 0) Text("Harga pelanggan: ${rupiah(item.salePriceRupiah())} (hemat ${item.discountPercentValue()}%)", color = p.successText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button(onClick = { onSave(item) }, modifier = Modifier.weight(1f), shape = ButtonShape, colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)) { Text("Simpan perubahan", maxLines = 1, fontWeight = FontWeight.Bold) }
                        TextButton(onClick = { deleteTarget = item }) { Text("Hapus", color = p.dangerText, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus ${target.name}?") },
            text = { Text("Menu akan disembunyikan dari katalog pelanggan. Riwayat penjualan lama tetap disimpan.") },
            confirmButton = {
                TextButton(onClick = { deleteTarget = null; onDelete(target) }) {
                    Text("Hapus menu", color = CoffeeRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Batal") } }
        )
    }
}

@Composable
internal fun AdminMenuImagePreview(item: MenuItemDto) {
    val p = LocalCoffeePalette.current
    val galleryUrls = remember(item.imageUrl, item.imageUrls) { item.galleryImageUrls() }
    MenuPhotoCarousel(
        urls = galleryUrls,
        contentDescription = item.name,
        fallbackIcon = menuCategoryIcon(item.categoryName ?: item.name),
        background = p.cardHighlight,
        modifier = Modifier.width(155.dp).aspectRatio(1f).clip(RoundedCornerShape(15.dp))
    )
}

internal val transferProviders = listOf(
    "dana" to "DANA",
    "ovo" to "OVO",
    "gopay" to "GoPay",
    "shopeepay" to "ShopeePay",
    "bank_mandiri" to "Bank Mandiri"
)

internal fun transferProviderLabel(provider: String): String =
    transferProviders.firstOrNull { it.first == provider.lowercase() }?.second ?: provider

@Composable
internal fun TransferDestinationManagementPage(
    items: List<TransferDestinationDto>,
    provider: String,
    accountName: String,
    accountNumber: String,
    isActive: Boolean,
    editingId: Long?,
    busy: Boolean,
    onProvider: (String) -> Unit,
    onAccountName: (String) -> Unit,
    onAccountNumber: (String) -> Unit,
    onActive: (Boolean) -> Unit,
    onBack: () -> Unit,
    onCancelEdit: () -> Unit,
    onEdit: (TransferDestinationDto) -> Unit,
    onDelete: (TransferDestinationDto) -> Unit,
    onSave: () -> Unit
) {
    val p = LocalCoffeePalette.current
    var deleteTarget by remember { mutableStateOf<TransferDestinationDto?>(null) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 15.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 13.dp)
    ) {
        item {
            Column {
                TextButton(onClick = onBack, modifier = Modifier.padding(start = 0.dp)) { Text("‹ Kembali ke Pembayaran", color = p.accent) }
                Text("Tujuan pembayaran transfer", fontSize = 23.sp, fontWeight = FontWeight.Bold, fontFamily = CoffeeDisplayFont, color = p.ink)
                Text("Hanya Admin Utama yang dapat menambah, mengubah, atau menghapus nomor tujuan.", color = p.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp))
                Card(Modifier.fillMaxWidth().padding(top = 12.dp), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                    Column(Modifier.padding(14.dp)) {
                        Text(if (editingId == null) "Tambah tujuan baru" else "Edit tujuan #$editingId", fontWeight = FontWeight.Bold, color = p.ink, fontSize = 16.sp)
                        Text("Pilih penyedia", color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            transferProviders.chunked(3).forEach { providerRow ->
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    providerRow.forEach { option ->
                                        FilterChip(
                                            selected = provider == option.first,
                                            onClick = { onProvider(option.first) },
                                            label = { Text(option.second, fontSize = 11.sp) },
                                            colors = p.chipColors()
                                        )
                                    }
                                }
                            }
                        }
                        Field("Nama pemilik rekening/akun", accountName, onAccountName)
                        Field("Nomor tujuan transfer", accountNumber, onAccountNumber)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Status tujuan", color = p.ink, fontWeight = FontWeight.SemiBold)
                                Text(if (isActive) "Ditampilkan kepada pelanggan" else "Disembunyikan dari pelanggan", color = p.muted, fontSize = 11.sp)
                            }
                            Switch(checked = isActive, onCheckedChange = onActive)
                        }
                        Button(onClick = onSave, enabled = !busy, modifier = Modifier.fillMaxWidth().height(48.dp), shape = ButtonShape, colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)) {
                            Text(if (editingId == null) "Simpan tujuan" else "Simpan perubahan", fontWeight = FontWeight.Bold)
                        }
                        if (editingId != null) TextButton(onClick = onCancelEdit, modifier = Modifier.fillMaxWidth()) { Text("Batal edit", color = p.accent) }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Daftar tujuan transfer", fontWeight = FontWeight.Bold, color = p.ink, fontSize = 17.sp, modifier = Modifier.weight(1f))
                    Text("${items.size} tujuan", fontSize = 11.sp, color = p.muted)
                }
                if (items.isEmpty()) EmptyCard("Belum ada nomor tujuan transfer. Tambahkan melalui formulir di atas.")
            }
        }
        items(items, key = { it.id }) { destination ->
            Card(Modifier.fillMaxWidth().padding(top = 7.dp), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(transferProviderLabel(destination.provider), fontWeight = FontWeight.Bold, color = p.ink, fontSize = 15.sp)
                            Text("Atas nama ${destination.accountName}", color = p.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                            Text(destination.accountNumber, color = p.accent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                        Box(Modifier.background(if (destination.isActive != 0) p.successBg else p.dangerBg, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                            Text(if (destination.isActive != 0) "AKTIF" else "NONAKTIF", color = if (destination.isActive != 0) p.successText else p.dangerText, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onEdit(destination) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, p.inputBorder)) { Text("Edit", color = p.ink) }
                        TextButton(onClick = { deleteTarget = destination }) { Text("Hapus", color = p.dangerText, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus tujuan ${transferProviderLabel(target.provider)}?") },
            text = { Text("Tujuan ${target.accountNumber} akan dihapus dan tidak dapat dipilih pelanggan.") },
            confirmButton = { TextButton(onClick = { deleteTarget = null; onDelete(target) }) { Text("Hapus", color = CoffeeRed) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Batal") } }
        )
    }
}

@Composable
internal fun AdminRestockPage(
    items: List<RestockDto>,
    focusApprovalTrigger: Int = 0,
    onReview: (RestockDto, String) -> Unit
) {
    val p = LocalCoffeePalette.current
    val listState = rememberLazyListState()
    var statusFilter by remember { mutableStateOf("all") }
    val pendingItemsCount = remember(items) {
        items.count { it.status.equals("pending", ignoreCase = true) || it.status.equals("approved", ignoreCase = true) }
    }
    val sortedItems = remember(items, statusFilter) {
        val base = when (statusFilter) {
            "action_needed" -> items.filter {
                it.status.equals("pending", ignoreCase = true) || it.status.equals("approved", ignoreCase = true)
            }
            else -> items
        }
        base.sortedBy {
            when (it.status.lowercase()) {
                "pending" -> 0
                "approved" -> 1
                else -> 2
            }
        }
    }
    LaunchedEffect(focusApprovalTrigger, pendingItemsCount) {
        if (focusApprovalTrigger > 0 && pendingItemsCount > 0) {
            statusFilter = "action_needed"
            runCatching { listState.animateScrollToItem(1) }
        }
    }
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().padding(horizontal = 15.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 13.dp)
    ) {
        item {
            Column {
                Text("Permintaan Restok", fontSize = 23.sp, fontWeight = FontWeight.Bold, fontFamily = CoffeeDisplayFont, color = p.ink)
                Text("Tinjau pengajuan Kasir sebelum stok diperbarui.", color = p.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                Card(Modifier.fillMaxWidth().padding(top = 12.dp), shape = CardShapeMedium, border = BorderStroke(1.dp, CoffeeOutline), colors = CardDefaults.cardColors(containerColor = p.cardHighlight)) {
                    Text("Alur: Kasir mengajukan → Admin menyetujui → stok bertambah setelah barang benar-benar diterima.", Modifier.padding(13.dp), color = p.ink, fontSize = 12.sp)
                }
                Row(
                    Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    FilterChip(
                        selected = statusFilter == "all",
                        onClick = { statusFilter = "all" },
                        label = { Text("Semua (${items.size})", fontSize = 11.sp) },
                        colors = p.chipColors()
                    )
                    FilterChip(
                        selected = statusFilter == "action_needed",
                        onClick = { statusFilter = "action_needed" },
                        label = { Text("Perlu Tindakan ($pendingItemsCount)", fontSize = 11.sp) },
                        colors = p.chipColors()
                    )
                }
                if (sortedItems.isEmpty()) EmptyCard("Belum ada permintaan restok pada filter ini.")
            }
        }
        items(sortedItems, key = { it.id }) { item ->
            val st = item.status.lowercase()
            val pillBg = when (st) { "approved", "received" -> p.successBg; "rejected" -> p.dangerBg; else -> p.warningBg }
            val pillTxt = when (st) { "approved", "received" -> p.successText; "rejected" -> p.dangerText; else -> p.warningText }
            Card(Modifier.fillMaxWidth().padding(top = 9.dp), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(item.menuName, fontWeight = FontWeight.Bold, color = p.ink, fontSize = 15.sp)
                            Text("Diminta ${item.quantityRequested} unit", fontSize = 12.sp, color = p.muted, modifier = Modifier.padding(top = 3.dp))
                        }
                        Box(Modifier.background(pillBg, RoundedCornerShape(10.dp)).padding(horizontal = 9.dp, vertical = 5.dp)) {
                            Text(item.status.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = pillTxt)
                        }
                    }
                    HorizontalDivider(Modifier.padding(vertical = 9.dp), color = p.divider)
                    InfoLine("Stok saat ini", "${item.currentStock}")
                    InfoLine("Pemohon", item.requestedByName ?: "Kasir")
                    if (!item.note.isNullOrBlank()) Text(item.note, fontSize = 12.sp, color = p.muted, modifier = Modifier.padding(top = 7.dp))
                    when (st) {
                        "pending" -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 11.dp)) {
                            OutlinedButton(onClick = { onReview(item, "reject") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, p.dangerText)) { Text("✕ Tolak", color = p.dangerText, fontWeight = FontWeight.Bold) }
                            Button(onClick = { onReview(item, "approve") }, modifier = Modifier.weight(1.3f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = CoffeeGreen, contentColor = Color.White)) { Text("✓ Setujui Restok", fontWeight = FontWeight.Bold) }
                        }
                        "approved" -> Button(onClick = { onReview(item, "receive") }, modifier = Modifier.fillMaxWidth().padding(top = 11.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)) { Text("Konfirmasi barang diterima", fontWeight = FontWeight.Bold) }
                        else -> Unit
                    }
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
internal fun StaffManagementPage(
    staff: List<StaffDto>,
    reportItems: List<StaffWorkReportItemDto> = emptyList(),
    reportPeriod: String = "daily",
    reportNote: String? = null,
    onReportPeriodChange: (String) -> Unit = {},
    name: String, email: String, phone: String, password: String, role: String,
    onName: (String) -> Unit, onEmail: (String) -> Unit, onPhone: (String) -> Unit, onPassword: (String) -> Unit, onRole: (String) -> Unit,
    onCreate: (Boolean) -> Unit,
    onToggleDuty: (StaffDto, Boolean) -> Unit,
    onResetPassword: (StaffDto, String, String) -> Unit = { _, _, _ -> },
    onDeleteStaff: (StaffDto) -> Unit = {}
) {
    val p = LocalCoffeePalette.current
    val reportById = remember(reportItems) { reportItems.associateBy { it.id } }
    var resetTarget by remember { mutableStateOf<StaffDto?>(null) }
    var deleteTarget by remember { mutableStateOf<StaffDto?>(null) }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var resetError by remember { mutableStateOf("") }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 15.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 13.dp)
    ) {
        item {
            Column {
                Text("Tim & Karyawan", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp, color = p.ink)
                Text("Kelola akun staf, sesi bertugas, jam kerja, pesanan dilayani, dan password.", color = p.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("daily" to "Harian", "weekly" to "Mingguan", "monthly" to "Bulanan").forEach { (key, label) ->
                        FilterChip(
                            selected = reportPeriod == key,
                            onClick = { if (reportPeriod != key) onReportPeriodChange(key) },
                            label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            shape = RoundedCornerShape(999.dp),
                            colors = p.chipColors()
                        )
                    }
                }
                if (!reportNote.isNullOrBlank()) {
                    Text(reportNote, fontSize = 11.sp, color = p.muted, modifier = Modifier.padding(top = 2.dp))
                }
                Card(Modifier.fillMaxWidth().padding(top = 10.dp), shape = CardShapeLarge, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                    var markOnDutyToday by remember { mutableStateOf(true) }
                    val passLen = password.length
                    val strengthScore = when {
                        passLen >= 8 && password.any { it.isDigit() } && password.any { it.isLetter() } -> 3
                        passLen >= 8 -> 2
                        passLen > 0 -> 1
                        else -> 0
                    }
                    Column(Modifier.fillMaxWidth().padding(15.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(38.dp).background(p.cardHighlight, CircleShape), contentAlignment = Alignment.Center) { Text("+", color = p.accent, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
                            Column(Modifier.padding(start = 10.dp)) {
                                Text("Buat Akun Karyawan", fontWeight = FontWeight.Bold, color = p.ink, fontSize = 17.sp)
                                Text("Akun staf dibuat oleh Admin Utama", fontSize = 11.sp, color = p.muted)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Field("NAMA LENGKAP", name, onName)
                        Field("EMAIL (opsional)", email, onEmail)
                        Field("NOMOR HP (opsional)", phone, onPhone)
                        Text(
                            text = "Email atau nomor HP wajib diisi salah satu",
                            fontSize = 10.sp,
                            color = p.muted,
                            modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                        )
                        Field("KATA SANDI", password, onPassword, password = true)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (barIndex in 1..3) {
                                val activeBar = strengthScore >= barIndex
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (activeBar) p.successText else p.cardHighlight)
                                )
                            }
                        }
                        Text(
                            text = when (strengthScore) {
                                3 -> "Kuat · minimal 8 karakter"
                                2 -> "Cukup · minimal 8 karakter terpenuhi"
                                1 -> "Lemah · kurang dari 8 karakter"
                                else -> "Minimal 8 karakter kombinasi huruf & angka"
                            },
                            fontSize = 10.sp,
                            color = if (strengthScore >= 2) p.successText else p.muted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Text("AKSES PERAN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.accent, modifier = Modifier.padding(top = 8.dp))
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            FilterChip(selected = role == "cashier", onClick = { onRole("cashier") }, label = { Text("Kasir") }, colors = p.chipColors())
                            FilterChip(selected = role == "waiter", onClick = { onRole("waiter") }, label = { Text("Waiters") }, colors = p.chipColors())
                            FilterChip(selected = role == "barista", onClick = { onRole("barista") }, label = { Text("Barista") }, colors = p.chipColors())
                            FilterChip(selected = role == "chef", onClick = { onRole("chef") }, label = { Text("Koki") }, colors = p.chipColors())
                            FilterChip(selected = role == "supervisor", onClick = { onRole("supervisor") }, label = { Text("Supervisor") }, colors = p.chipColors())
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.cardAlt)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Tandai bertugas hari ini", color = p.ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Mulai sesi kerja otomatis setelah akun dibuat", color = p.muted, fontSize = 10.sp)
                            }
                            Switch(checked = markOnDutyToday, onCheckedChange = { markOnDutyToday = it })
                        }
                        Button(onClick = { onCreate(markOnDutyToday) }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(48.dp), shape = ButtonShape, colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)) { Text("Buat Akun Karyawan", fontWeight = FontWeight.Bold) }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Aktivitas & akun staf", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = p.ink, modifier = Modifier.weight(1f))
                    Box(Modifier.background(p.cardHighlight, RoundedCornerShape(999.dp)).padding(horizontal = 10.dp, vertical = 3.dp)) {
                        Text("${staff.size} AKUN", color = p.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (staff.isEmpty()) EmptyCard("Belum ada akun staf yang ditampilkan.")
            }
        }
        items(staff, key = { it.id }) { item ->
            val report = reportById[item.id]
            val onDuty = report?.isOnDuty ?: (item.isOnDuty != 0)
            Card(Modifier.fillMaxWidth().padding(top = 8.dp), shape = RoundedCornerShape(16.dp), border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = if (onDuty) p.card else p.cardAlt)) {
                Column(Modifier.fillMaxWidth().padding(13.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).background(p.cardHighlight, CircleShape), contentAlignment = Alignment.Center) { Text(item.name.take(1).uppercase(), color = p.accent, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
                        Column(Modifier.padding(start = 10.dp).weight(1f)) {
                            Text("${item.name} · ${roleTitle(item.role)}", fontWeight = FontWeight.Bold, color = p.ink, fontSize = 13.5.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(item.email ?: item.phone ?: "Tanpa kontak", color = p.muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = if (onDuty) {
                                    val since = report?.startedAt?.takeIf { it.isNotBlank() }
                                    if (since != null) "Bertugas sejak $since" else "Sedang bertugas"
                                } else "Tidak bertugas",
                                color = if (onDuty) p.successText else p.muted,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 3.dp)
                            )
                        }
                        Switch(checked = onDuty, onCheckedChange = { onToggleDuty(item, it) })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(p.cardAlt)
                                .border(1.dp, p.cardBorder, RoundedCornerShape(999.dp))
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.2f jam", report?.hours ?: 0.0),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.ink
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (p.isDark) CoffeeInfoDarkBg else CoffeeInfoSoft)
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${report?.ordersServed ?: 0} pesanan",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (p.isDark) CoffeeInfoLight else CoffeeInfo
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                resetTarget = item
                                newPassword = ""
                                confirmPassword = ""
                                resetError = ""
                            },
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 34.dp)
                        ) {
                            Icon(Icons.Rounded.LockReset, contentDescription = null, modifier = Modifier.size(14.dp), tint = p.ink)
                            Spacer(Modifier.width(4.dp))
                            Text("Ubah password", fontSize = 11.sp, color = p.ink, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { deleteTarget = item },
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, p.dangerText.copy(alpha = 0.55f)),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 34.dp)
                        ) {
                            Icon(Icons.Rounded.PersonRemove, contentDescription = null, modifier = Modifier.size(14.dp), tint = p.dangerText)
                            Spacer(Modifier.width(4.dp))
                            Text("Berhentikan", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = p.dangerText, maxLines = 1)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = p.card,
            title = { Text("Berhentikan ${target.name}?", fontWeight = FontWeight.Bold, color = p.ink) },
            text = {
                Text(
                    "Akun ${target.name} (${roleTitle(target.role)}) akan diberhentikan dan dihapus dari daftar staf aktif. Semua sesi login langsung dicabut, sementara riwayat transaksi dan jam kerja tetap tersimpan.",
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = p.muted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteStaff(target)
                        deleteTarget = null
                    },
                    shape = ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = CoffeeRed, contentColor = Color.White)
                ) { Text("Berhentikan", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Batal", color = p.muted) }
            }
        )
    }
    resetTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { resetTarget = null },
            containerColor = p.card,
            title = { Text("Ubah password ${target.name}", fontWeight = FontWeight.Bold, color = p.ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pekerja akan otomatis keluar dari semua perangkat dan harus masuk dengan password baru.", fontSize = 12.sp, color = p.muted)
                    Field("PASSWORD BARU (min. 8 karakter)", newPassword, { newPassword = it; resetError = "" }, password = true)
                    Field("KONFIRMASI PASSWORD", confirmPassword, { confirmPassword = it; resetError = "" }, password = true)
                    if (resetError.isNotBlank()) {
                        Text(resetError, color = p.dangerText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when {
                            newPassword.length < 8 -> resetError = "Password baru minimal 8 karakter."
                            newPassword != confirmPassword -> resetError = "Konfirmasi password tidak sama."
                            else -> {
                                onResetPassword(target, newPassword, confirmPassword)
                                resetTarget = null
                            }
                        }
                    },
                    shape = ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
                ) { Text("Simpan", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { resetTarget = null }) { Text("Batal", color = p.muted) }
            }
        )
    }
}

@Composable
internal fun AdminDashboardTabContent(
    token: String,
    currentRole: String,
    scope: kotlinx.coroutines.CoroutineScope,
    dashboard: AdminDashboardDto?,
    financeChart: FinanceChartDto?,
    financePeriod: String,
    expenses: List<AdminExpenseDto>,
    pendingOpnameSession: IngredientOpnameSessionDto?,
    pendingRestockCount: Int,
    unpaidOrderCount: Int,
    lowStockIngredientCount: Int,
    pendingRecipeValidationCount: Int,
    hasUnvalidatedMenuRecipes: Boolean,
    onOpenPendingOpname: () -> Unit,
    onOpenPendingRestock: () -> Unit,
    onOpenUnpaidOrders: () -> Unit,
    onOpenLowStock: () -> Unit,
    onOpenMenuRecipeValidation: () -> Unit,
    onOpenPrepRecipeValidation: () -> Unit,
    onSetLoading: (Boolean) -> Unit,
    onSetMessage: (String, Boolean) -> Unit,
    onUpdateDashboard: (AdminDashboardDto?) -> Unit,
    onUpdateFinanceChart: (FinanceChartDto?) -> Unit,
    onUpdateFinancePeriod: (String) -> Unit,
    onUpdateExpenses: (List<AdminExpenseDto>) -> Unit,
    onUpdateIngredientOpnameSession: (IngredientOpnameSessionDto?) -> Unit,
    onUpdateRestockRequests: (List<RestockDto>) -> Unit,
    onUpdateStaffOrders: (List<OrderDto>) -> Unit,
    onUpdateIngredients: (List<IngredientDto>) -> Unit
) {
    var chartDate by remember { mutableStateOf<String?>(null) }
    if (currentRole == "admin") AdminDashboardPage(
        data = dashboard,
        financeChart = financeChart,
        selectedPeriod = financePeriod,
        onDateChange = { date ->
            chartDate = date
            scope.launch { try { onUpdateFinanceChart(ApiClient.service.getFinanceChart("Bearer $token", financePeriod, date).data) } catch (e: Exception) { onSetMessage(apiError(e), true) } }
        },
        expenses = expenses,
        pendingOpnameSession = pendingOpnameSession,
        pendingRestockCount = pendingRestockCount,
        unpaidOrderCount = unpaidOrderCount,
        lowStockIngredientCount = lowStockIngredientCount,
        pendingRecipeValidationCount = pendingRecipeValidationCount,
        onOpenPendingOpname = onOpenPendingOpname,
        onOpenPendingRestock = onOpenPendingRestock,
        onOpenUnpaidOrders = onOpenUnpaidOrders,
        onOpenLowStock = onOpenLowStock,
        onOpenRecipeValidation = {
            if (hasUnvalidatedMenuRecipes) onOpenMenuRecipeValidation()
            else onOpenPrepRecipeValidation()
        },
        onReload = {
            scope.launch {
                try {
                    onUpdateDashboard(ApiClient.service.getAdminDashboard("Bearer $token").data)
                    onUpdateFinanceChart(ApiClient.service.getFinanceChart("Bearer $token", financePeriod, chartDate).data)
                    onUpdateExpenses(ApiClient.service.getAdminExpenses("Bearer $token").data)
                    onUpdateIngredientOpnameSession(ApiClient.service.getActiveIngredientOpname("Bearer $token").data)
                    onUpdateRestockRequests(ApiClient.service.getRestockRequests("Bearer $token").data)
                    onUpdateStaffOrders(ApiClient.service.getCashierOrders("Bearer $token").data)
                    onUpdateIngredients(ApiClient.service.getIngredients("Bearer $token").data)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
            }
        },
        onPeriodChange = { period ->
            onUpdateFinancePeriod(period)
            scope.launch { try { onUpdateFinanceChart(ApiClient.service.getFinanceChart("Bearer $token", period, chartDate).data) } catch (e: Exception) { onSetMessage(apiError(e), true) } }
        },
        onAddExpense = { title, amount, note, category ->
            scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.createAdminExpense("Bearer $token", ExpenseCreateRequest(title, amount, note, category))
                    onSetMessage(result.message ?: "Pengeluaran berhasil dicatat.", false)
                    onUpdateExpenses(ApiClient.service.getAdminExpenses("Bearer $token").data)
                    onUpdateFinanceChart(ApiClient.service.getFinanceChart("Bearer $token", financePeriod, chartDate).data)
                    onUpdateDashboard(ApiClient.service.getAdminDashboard("Bearer $token").data)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onCloseDay = {
            scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.closeDailyBusiness("Bearer $token")
                    onSetMessage(result.message ?: "Penutupan harian tersimpan.", false)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        }
    ) else EmptyCard("Halaman ini hanya tersedia untuk Admin Utama.")
}

@Composable
internal fun TransferDestinationTabContent(
    token: String,
    scope: kotlinx.coroutines.CoroutineScope,
    loading: Boolean,
    adminTransferDestinations: List<TransferDestinationDto>,
    selectedTransferDestinationId: Long?,
    onSetLoading: (Boolean) -> Unit,
    onSetMessage: (String, Boolean) -> Unit,
    onSetActiveTab: (String) -> Unit,
    onUpdateAdminDestinations: (List<TransferDestinationDto>) -> Unit,
    onUpdateActiveDestinations: (List<TransferDestinationDto>) -> Unit,
    onUpdateSelectedId: (Long?) -> Unit
) {
    var editingTransferDestinationId by remember { mutableStateOf<Long?>(null) }
    var transferProviderInput by remember { mutableStateOf("dana") }
    var transferAccountNameInput by remember { mutableStateOf("") }
    var transferAccountNumberInput by remember { mutableStateOf("") }
    var transferDestinationActiveInput by remember { mutableStateOf(true) }

    TransferDestinationManagementPage(
        items = adminTransferDestinations,
        provider = transferProviderInput,
        accountName = transferAccountNameInput,
        accountNumber = transferAccountNumberInput,
        isActive = transferDestinationActiveInput,
        editingId = editingTransferDestinationId,
        busy = loading,
        onProvider = { transferProviderInput = it },
        onAccountName = { transferAccountNameInput = it },
        onAccountNumber = { transferAccountNumberInput = it },
        onActive = { transferDestinationActiveInput = it },
        onCancelEdit = {
            editingTransferDestinationId = null
            transferProviderInput = "dana"
            transferAccountNameInput = ""
            transferAccountNumberInput = ""
            transferDestinationActiveInput = true
        },
        onBack = { onSetActiveTab("Pembayaran & Tujuan Transfer") },
        onEdit = { item ->
            editingTransferDestinationId = item.id
            transferProviderInput = item.provider
            transferAccountNameInput = item.accountName
            transferAccountNumberInput = item.accountNumber
            transferDestinationActiveInput = item.isActive != 0
        },
        onDelete = { item ->
            scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.deleteTransferDestination("Bearer $token", item.id)
                    onSetMessage(result.message ?: "Tujuan transfer dihapus.", false)
                    onUpdateAdminDestinations(ApiClient.service.getAdminTransferDestinations("Bearer $token").data)
                    onUpdateActiveDestinations(ApiClient.service.getTransferDestinations().data)
                    if (selectedTransferDestinationId == item.id) onUpdateSelectedId(null)
                    if (editingTransferDestinationId == item.id) editingTransferDestinationId = null
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onSave = saveDestination@{
            if (transferAccountNameInput.isBlank() || transferAccountNumberInput.isBlank()) {
                onSetMessage("Isi nama pemilik dan nomor tujuan transfer.", true)
                return@saveDestination
            }
            scope.launch {
                onSetLoading(true)
                try {
                    val request = TransferDestinationRequest(
                        provider = transferProviderInput,
                        accountName = transferAccountNameInput.trim(),
                        accountNumber = transferAccountNumberInput.trim(),
                        isActive = transferDestinationActiveInput
                    )
                    val editId = editingTransferDestinationId
                    val result = if (editId == null) {
                        ApiClient.service.createTransferDestination("Bearer $token", request)
                    } else {
                        ApiClient.service.updateTransferDestination("Bearer $token", editId, request)
                    }
                    onSetMessage(result.message ?: "Tujuan transfer disimpan.", false)
                    onUpdateAdminDestinations(ApiClient.service.getAdminTransferDestinations("Bearer $token").data)
                    onUpdateActiveDestinations(ApiClient.service.getTransferDestinations().data)
                    editingTransferDestinationId = null
                    transferProviderInput = "dana"
                    transferAccountNameInput = ""
                    transferAccountNumberInput = ""
                    transferDestinationActiveInput = true
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        }
    )
}

@Composable
internal fun ShoppingListTabContent(
    token: String,
    currentRole: String,
    scope: kotlinx.coroutines.CoroutineScope,
    loading: Boolean,
    shoppingListItems: List<ShoppingListItemDto>,
    warehouseItems: List<WarehouseItemDto>,
    onSetLoading: (Boolean) -> Unit,
    onSetMessage: (String, Boolean) -> Unit,
    onUpdateShoppingListItems: (List<ShoppingListItemDto>) -> Unit
) {
    var shoppingItemName by remember { mutableStateOf("") }
    var shoppingItemQuantity by remember { mutableStateOf("1") }
    var shoppingItemUnit by remember { mutableStateOf("pcs") }
    var shoppingItemPlannedDate by remember { mutableStateOf("") }
    var shoppingItemEstimatedCost by remember { mutableStateOf("") }
    var shoppingItemNote by remember { mutableStateOf("") }

    if (currentRole == "admin") ShoppingListPage(
        items = shoppingListItems,
        warehouseItems = warehouseItems,
        name = shoppingItemName,
        quantity = shoppingItemQuantity,
        unit = shoppingItemUnit,
        plannedDate = shoppingItemPlannedDate,
        estimatedCost = shoppingItemEstimatedCost,
        note = shoppingItemNote,
        busy = loading,
        onSelectWarehouseItem = { item ->
            shoppingItemName = item.name
            shoppingItemUnit = item.purchaseUnit
        },
        onQuantity = { shoppingItemQuantity = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
        onPlannedDate = { shoppingItemPlannedDate = it },
        onEstimatedCost = { shoppingItemEstimatedCost = formatMoneyInput(it) },
        onNote = { shoppingItemNote = it },
        onCreate = {
            val quantity = shoppingItemQuantity.replace(',', '.').toDoubleOrNull()
            val cost = if (shoppingItemEstimatedCost.isBlank()) null else parseMoneyInput(shoppingItemEstimatedCost)
            val dateText = shoppingItemPlannedDate.trim().ifBlank { null }
            val dateValid = dateText == null || Regex("\\d{4}-\\d{2}-\\d{2}").matches(dateText)
            if (shoppingItemName.isBlank() || quantity == null || quantity <= 0 || shoppingItemUnit.isBlank() || !dateValid || (shoppingItemEstimatedCost.isNotBlank() && cost == null)) {
                onSetMessage("Isi nama barang, jumlah, satuan, tanggal YYYY-MM-DD yang valid, dan perkiraan biaya bila ada.", true)
            } else scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.createShoppingListItem(
                        "Bearer $token",
                        ShoppingListCreateRequest(
                            itemName = shoppingItemName.trim(),
                            quantity = quantity,
                            unit = shoppingItemUnit.trim(),
                            plannedDate = dateText,
                            estimatedCost = cost,
                            note = shoppingItemNote.trim().ifBlank { null }
                        )
                    )
                    onSetMessage(result.message ?: "Barang ditambahkan ke daftar belanja bulan ini.", false)
                    shoppingItemName = ""; shoppingItemQuantity = "1"; shoppingItemUnit = "pcs"
                    shoppingItemPlannedDate = ""; shoppingItemEstimatedCost = ""; shoppingItemNote = ""
                    onUpdateShoppingListItems(ApiClient.service.getAdminShoppingList("Bearer $token").data)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onTogglePurchased = { item ->
            scope.launch {
                onSetLoading(true)
                try {
                    val nextStatus = if (item.isPurchased()) "planned" else "purchased"
                    val result = ApiClient.service.updateShoppingListStatus("Bearer $token", item.id, ShoppingListStatusRequest(nextStatus))
                    onSetMessage(result.message ?: "Status daftar belanja diperbarui.", false)
                    onUpdateShoppingListItems(ApiClient.service.getAdminShoppingList("Bearer $token").data)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onDelete = { item ->
            scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.deleteShoppingListItem("Bearer $token", item.id)
                    onSetMessage(result.message ?: "Barang dihapus dari daftar belanja.", false)
                    onUpdateShoppingListItems(ApiClient.service.getAdminShoppingList("Bearer $token").data)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        }
    ) else EmptyCard("Daftar Belanja hanya tersedia untuk Admin Utama.")
}

@Composable
internal fun StaffManagementTabContent(
    token: String,
    scope: kotlinx.coroutines.CoroutineScope,
    staffList: List<StaffDto>,
    onSetLoading: (Boolean) -> Unit,
    onSetMessage: (String, Boolean) -> Unit,
    onUpdateStaffList: (List<StaffDto>) -> Unit,
    onUpdateDashboard: (AdminDashboardDto?) -> Unit
) {
    var staffNameInput by remember { mutableStateOf("") }
    var staffEmailInput by remember { mutableStateOf("") }
    var staffPhoneInput by remember { mutableStateOf("") }
    var staffPasswordInput by remember { mutableStateOf("") }
    var staffRoleInput by remember { mutableStateOf("cashier") }
    var reportPeriod by remember { mutableStateOf("daily") }
    var reportItems by remember { mutableStateOf<List<StaffWorkReportItemDto>>(emptyList()) }
    var reportNote by remember { mutableStateOf<String?>(null) }

    fun reloadStaffReport(period: String = reportPeriod) {
        scope.launch {
            runCatching { ApiClient.service.getStaffReport("Bearer $token", period) }
                .onSuccess { res ->
                    reportItems = res.data
                    reportNote = res.note
                }
        }
    }

    LaunchedEffect(token, reportPeriod) {
        if (token.isNotBlank()) reloadStaffReport(reportPeriod)
    }

    StaffManagementPage(
        staff = staffList,
        reportItems = reportItems,
        reportPeriod = reportPeriod,
        reportNote = reportNote,
        onReportPeriodChange = { reportPeriod = it },
        name = staffNameInput, email = staffEmailInput, phone = staffPhoneInput, password = staffPasswordInput, role = staffRoleInput,
        onName = { staffNameInput = it }, onEmail = { staffEmailInput = it }, onPhone = { staffPhoneInput = it },
        onPassword = { staffPasswordInput = it }, onRole = { staffRoleInput = it },
        onCreate = { markOnDuty ->
            if (staffNameInput.isBlank() || staffPasswordInput.length < 8 || (staffEmailInput.isBlank() && staffPhoneInput.isBlank())) {
                onSetMessage("Isi nama, minimal satu kontak, dan password minimal 8 karakter.", true)
            } else scope.launch {
                onSetLoading(true)
                try {
                    val createdEmail = cleanAuthInput(staffEmailInput).ifBlank { null }
                    val createdPhone = cleanAuthInput(staffPhoneInput).ifBlank { null }
                    val result = ApiClient.service.createStaff("Bearer $token", StaffCreateRequest(staffNameInput.trim(), createdEmail, createdPhone, staffPasswordInput, staffRoleInput))
                    val updatedStaff = ApiClient.service.getStaff("Bearer $token").data
                    if (markOnDuty) {
                        val newest = updatedStaff.firstOrNull { (createdEmail != null && it.email.equals(createdEmail, ignoreCase = true)) || (createdPhone != null && it.phone == createdPhone) }
                        if (newest != null && newest.isOnDuty == 0) {
                            runCatching { ApiClient.service.setStaffDuty("Bearer $token", newest.id, StaffDutyRequest(true)) }
                        }
                    }
                    onSetMessage(result.message ?: "Akun karyawan dibuat.", false)
                    staffNameInput = ""; staffEmailInput = ""; staffPhoneInput = ""; staffPasswordInput = ""
                    onUpdateStaffList(ApiClient.service.getStaff("Bearer $token").data)
                    onUpdateDashboard(ApiClient.service.getAdminDashboard("Bearer $token").data)
                    reloadStaffReport()
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onToggleDuty = { staff, isWorking ->
            scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.setStaffDuty("Bearer $token", staff.id, StaffDutyRequest(isWorking))
                    onSetMessage(result.message ?: if (isWorking) "Karyawan ditandai bertugas hari ini." else "Karyawan diakhiri dari sesi bertugas.", false)
                    onUpdateStaffList(ApiClient.service.getStaff("Bearer $token").data)
                    onUpdateDashboard(ApiClient.service.getAdminDashboard("Bearer $token").data)
                    reloadStaffReport()
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onResetPassword = { staff, newPass, confirmPass ->
            scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.resetStaffPassword("Bearer $token", staff.id, StaffPasswordResetRequest(newPass, confirmPass))
                    onSetMessage(result.message ?: "Password ${staff.name} berhasil diperbarui.", false)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onDeleteStaff = { staff ->
            scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.deleteStaff("Bearer $token", staff.id)
                    onSetMessage(result.message ?: "Akun ${staff.name} berhasil diberhentikan.", false)
                    onUpdateStaffList(ApiClient.service.getStaff("Bearer $token").data)
                    onUpdateDashboard(ApiClient.service.getAdminDashboard("Bearer $token").data)
                    reloadStaffReport()
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        }
    )
}

@Composable
internal fun AdminMenuTabContent(
    context: android.content.Context,
    token: String,
    scope: kotlinx.coroutines.CoroutineScope,
    menuItems: List<MenuItemDto>,
    categories: List<CategoryDto>,
    adminCategories: List<CategoryDto>,
    adminMenuImageUris: List<Uri>,
    onPickImages: () -> Unit,
    onReplaceImage: (MenuItemDto) -> Unit,
    onSetLoading: (Boolean) -> Unit,
    onSetMessage: (String, Boolean) -> Unit,
    onUpdateMenuItems: (List<MenuItemDto>) -> Unit,
    onUpdateCategories: (List<CategoryDto>) -> Unit,
    onUpdateAdminCategories: (List<CategoryDto>) -> Unit,
    onUpdateAdminMenuImageUris: (List<Uri>) -> Unit
) {
    var adminMenuName by remember { mutableStateOf("") }
    var adminMenuDescription by remember { mutableStateOf("") }
    var adminMenuPrice by remember { mutableStateOf("") }
    var adminMenuDiscount by remember { mutableStateOf("0") }
    var adminMenuTemperatures by remember { mutableStateOf(listOf("hot", "cold")) }
    var adminSelectedCategory by remember { mutableStateOf<Long?>(null) }
    var categoryNameInput by remember { mutableStateOf("") }
    var categorySortInput by remember { mutableStateOf("0") }
    var editingCategoryId by remember { mutableStateOf<Long?>(null) }
    var editNameMap by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var editDescriptionMap by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var editCategoryMap by remember { mutableStateOf<Map<Long, Long>>(emptyMap()) }
    var editTemperatureMap by remember { mutableStateOf<Map<Long, List<String>>>(emptyMap()) }
    var editPriceMap by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var editDiscountMap by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var editAvailabilityMap by remember { mutableStateOf<Map<Long, Boolean>>(emptyMap()) }

    AdminMenuPage(
        menuItems = menuItems, categories = adminCategories,
        editPriceMap = editPriceMap, editDiscountMap = editDiscountMap,
        editAvailabilityMap = editAvailabilityMap, editNameMap = editNameMap,
        editDescriptionMap = editDescriptionMap, editCategoryMap = editCategoryMap,
        editTemperatureMap = editTemperatureMap,
        onPriceChanged = { id, value -> editPriceMap = editPriceMap + (id to formatMoneyInput(value)) },
        onDiscountChanged = { id, value -> editDiscountMap = editDiscountMap + (id to value.filter { ch -> ch.isDigit() }.take(3)) },
        onAvailabilityChanged = { id, value -> editAvailabilityMap = editAvailabilityMap + (id to value) },
        onNameChanged = { id, value -> editNameMap = editNameMap + (id to value) },
        onDescriptionChanged = { id, value -> editDescriptionMap = editDescriptionMap + (id to value) },
        onCategoryChanged = { id, value -> editCategoryMap = editCategoryMap + (id to value) },
        onTemperatureOptionsChanged = { id, value -> editTemperatureMap = editTemperatureMap + (id to value) },
        onReplaceImage = onReplaceImage,
        categoryName = categoryNameInput, categorySortOrder = categorySortInput, editingCategoryId = editingCategoryId,
        onCategoryName = { categoryNameInput = it }, onCategorySortOrder = { categorySortInput = it.filter { ch -> ch.isDigit() } },
        onEditCategory = { category -> editingCategoryId = category.id; categoryNameInput = category.name; categorySortInput = (category.sortOrder ?: 0).toString() },
        onCancelCategoryEdit = { editingCategoryId = null; categoryNameInput = ""; categorySortInput = "0" },
        onSaveCategory = {
            val name = categoryNameInput.trim()
            val sortOrder = categorySortInput.toIntOrNull() ?: 0
            if (name.isBlank()) onSetMessage("Nama kategori wajib diisi.", true)
            else scope.launch {
                onSetLoading(true)
                try {
                    val id = editingCategoryId
                    val response = if (id == null) ApiClient.service.createCategory("Bearer $token", CategorySaveRequest(name, sortOrder))
                    else ApiClient.service.updateCategory("Bearer $token", id, CategoryUpdateRequest(name, sortOrder))
                    if (!response.success) throw IllegalStateException(response.message ?: "Kategori gagal disimpan.")
                    onUpdateAdminCategories(ApiClient.service.getAdminCategories("Bearer $token").data)
                    onUpdateCategories(ApiClient.service.getCategories().data)
                    onSetMessage(response.message ?: "Kategori berhasil disimpan.", false)
                    editingCategoryId = null; categoryNameInput = ""; categorySortInput = "0"
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onSetCategoryActive = { category, isActive -> scope.launch {
            onSetLoading(true)
            try {
                val response = ApiClient.service.updateCategory("Bearer $token", category.id, CategoryUpdateRequest(isActive = isActive))
                if (!response.success) throw IllegalStateException(response.message ?: "Status kategori gagal diperbarui.")
                onUpdateAdminCategories(ApiClient.service.getAdminCategories("Bearer $token").data)
                onUpdateCategories(ApiClient.service.getCategories().data)
                onSetMessage(response.message ?: "Status kategori diperbarui.", false)
            } catch (e: Exception) { onSetMessage(apiError(e), true) }
            finally { onSetLoading(false) }
        } },
        onDelete = { item ->
            scope.launch {
                onSetLoading(true)
                try {
                    val response = ApiClient.service.deleteMenuItem("Bearer $token", item.id)
                    onSetMessage(response.message ?: "Menu dihapus dari katalog pelanggan.", false)
                    onUpdateMenuItems(ApiClient.service.getMenuItems().data)
                    editPriceMap = editPriceMap - item.id
                    editDiscountMap = editDiscountMap - item.id
                    editAvailabilityMap = editAvailabilityMap - item.id
                    editNameMap = editNameMap - item.id
                    editDescriptionMap = editDescriptionMap - item.id
                    editCategoryMap = editCategoryMap - item.id
                    editTemperatureMap = editTemperatureMap - item.id
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onSave = { item ->
            val price = parseMoneyInput(editPriceMap[item.id] ?: item.priceRupiah().toString()) ?: item.priceRupiah()
            val discountPercent = editDiscountMap[item.id]?.toIntOrNull() ?: item.discountPercentValue()
            val isAvailable = editAvailabilityMap[item.id] ?: ((item.isAvailable ?: 1) != 0)
            if (price < 0 || discountPercent !in 0..100) onSetMessage("Harga tidak boleh negatif dan diskon harus 0–100%.", true)
            else scope.launch {
                onSetLoading(true)
                try {
                    val categoryId = editCategoryMap[item.id] ?: item.categoryId
                    val allCats = adminCategories.ifEmpty { categories }
                    val categoryName = allCats.firstOrNull { it.id == categoryId }?.name ?: item.categoryName
                    val temperatureOptions = if (isDrinkCategoryName(categoryName)) {
                        normalizeTemperatureOptions(editTemperatureMap[item.id] ?: item.availableTemperatureOptions())
                            .ifEmpty { listOf("hot", "cold") }
                    } else {
                        emptyList()
                    }
                    val response = ApiClient.service.updateMenuItem("Bearer $token", item.id, MenuUpdateRequest(
                        price = price,
                        isAvailable = isAvailable,
                        discountPercent = discountPercent,
                        categoryId = categoryId,
                        name = (editNameMap[item.id] ?: item.name).trim(),
                        description = (editDescriptionMap[item.id] ?: item.description.orEmpty()).trim().ifBlank { null },
                        temperatureOptions = temperatureOptions
                    ))
                    onSetMessage(response.message ?: "Menu diperbarui.", false)
                    onUpdateMenuItems(ApiClient.service.getMenuItems().data)
                    editPriceMap = editPriceMap - item.id
                    editDiscountMap = editDiscountMap - item.id
                    editAvailabilityMap = editAvailabilityMap - item.id
                    editNameMap = editNameMap - item.id
                    editDescriptionMap = editDescriptionMap - item.id
                    editCategoryMap = editCategoryMap - item.id
                    editTemperatureMap = editTemperatureMap - item.id
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        newName = adminMenuName, newDescription = adminMenuDescription, newPrice = adminMenuPrice,
        newDiscountPercent = adminMenuDiscount, selectedCategoryId = adminSelectedCategory,
        newTemperatureOptions = adminMenuTemperatures,
        selectedImageUris = adminMenuImageUris, onPickImages = onPickImages,
        onNewName = { adminMenuName = it }, onNewDescription = { adminMenuDescription = it },
        onNewPrice = { adminMenuPrice = formatMoneyInput(it) },
        onNewDiscountPercent = { adminMenuDiscount = it.filter { ch -> ch.isDigit() }.take(3) },
        onSelectedCategory = { adminSelectedCategory = it },
        onNewTemperatureOptions = { adminMenuTemperatures = it },
        onCreate = {
            val availableCats = adminCategories.ifEmpty { categories }
            val category = adminSelectedCategory?.takeIf { selected -> availableCats.any { it.id == selected && it.isActive != 0 } }
                ?: availableCats.firstOrNull { it.isActive != 0 }?.id
            val price = parseMoneyInput(adminMenuPrice)
            val stock = 0
            val discountPercent = adminMenuDiscount.toIntOrNull() ?: 0
            if (adminMenuName.isBlank() || category == null || price == null || price < 0 || discountPercent !in 0..100) {
                onSetMessage("Lengkapi nama, kategori, harga, dan diskon 0–100% dengan benar.", true)
            } else scope.launch {
                onSetLoading(true)
                try {
                    val catName = availableCats.firstOrNull { it.id == category && it.isActive != 0 }?.name
                    val tempOptions = if (isDrinkCategoryName(catName)) {
                        normalizeTemperatureOptions(adminMenuTemperatures).ifEmpty { listOf("hot", "cold") }
                    } else {
                        emptyList()
                    }
                    val uploadedImageUrls = mutableListOf<String>()
                    adminMenuImageUris.take(5).forEachIndexed { index, selectedPhoto ->
                        val (imagePart, tempFile) = prepareMenuImagePart(context, selectedPhoto)
                        try {
                            val upload = ApiClient.service.uploadMenuImage("Bearer $token", imagePart)
                            val uploadedUrl = upload.data?.imageUrl
                            if (!upload.success || uploadedUrl.isNullOrBlank()) {
                                throw IllegalStateException(upload.message ?: "Foto ke-${index + 1} gagal diunggah.")
                            }
                            uploadedImageUrls += uploadedUrl
                        } finally {
                            withContext(Dispatchers.IO) { tempFile.delete() }
                        }
                    }
                    val response = ApiClient.service.createMenuItem(
                        "Bearer $token",
                        MenuCreateRequest(
                            categoryId = category,
                            name = adminMenuName.trim(),
                            description = adminMenuDescription.trim().ifBlank { null },
                            price = price,
                            stock = stock,
                            temperatureOptions = tempOptions,
                            imageUrl = uploadedImageUrls.firstOrNull(),
                            imageUrls = uploadedImageUrls,
                            discountPercent = discountPercent
                        )
                    )
                    if (!response.success) throw IllegalStateException(response.message ?: "Menu gagal disimpan.")
                    onUpdateMenuItems(ApiClient.service.getMenuItems().data)
                    onSetMessage("Menu berhasil ditambahkan dengan ${uploadedImageUrls.size} foto dan diskon $discountPercent%.", false)
                    adminMenuName = ""; adminMenuDescription = ""; adminMenuPrice = ""; adminMenuDiscount = "0"
                    adminMenuTemperatures = listOf("hot", "cold")
                    onUpdateAdminMenuImageUris(emptyList())
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        }
    )
}
