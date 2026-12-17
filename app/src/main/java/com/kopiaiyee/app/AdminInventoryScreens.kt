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
internal fun WarehouseStockPage(
    role: String,
    items: List<WarehouseItemDto>,
    movements: List<WarehouseMovementDto>,
    name: String,
    unit: String,
    quantity: String,
    unitPrice: String,
    packageSize: String,
    minimumStock: String,
    criticalStock: String,
    busy: Boolean,
    onName: (String) -> Unit,
    onUnit: (String) -> Unit,
    onQuantity: (String) -> Unit,
    onUnitPrice: (String) -> Unit,
    onPackageSize: (String) -> Unit,
    onMinimumStock: (String) -> Unit,
    onCriticalStock: (String) -> Unit,
    onCreate: () -> Unit,
    onStockIn: (WarehouseItemDto, Double, Double) -> Unit
) {
    val p = LocalCoffeePalette.current
    var unitMenuOpen by remember { mutableStateOf(false) }
    var showAddForm by remember { mutableStateOf(false) }
    var stockItem by remember { mutableStateOf<WarehouseItemDto?>(null) }
    var addedQuantity by remember { mutableStateOf("") }
    var addedPrice by remember { mutableStateOf("") }
    stockItem?.let { selected ->
        val qty = addedQuantity.replace(',', '.').toDoubleOrNull()
        val price = parseMoneyInput(addedPrice)?.toDouble()
        AlertDialog(onDismissRequest = { if (!busy) stockItem = null },
            title = { Text("Tambah stok ${selected.name}") },
            text = { Column {
                Text("Satuan: ${selected.purchaseUnit}. Nama dan satuan mengikuti barang yang dipilih.")
                QuantityField("Jumlah tambahan", addedQuantity, { addedQuantity = sanitizeQuantity(it) })
                Field("Harga beli per ${selected.purchaseUnit} (Rp)", addedPrice, { addedPrice = formatMoneyInput(it) })
                Text("Total pembelian: ${rupiah(((qty ?: 0.0) * (price ?: 0.0)).toLong())}")
                Text("Saldo setelah ditambah: ${formatQuantityDisplay(((selected.currentStock.toDoubleOrNull() ?: 0.0) + (qty ?: 0.0) * (selected.conversionToBase.toDoubleOrNull() ?: 1.0)).toString())} ${selected.baseUnit}")
            } },
            confirmButton = { Button(enabled = !busy && qty != null && qty > 0 && qty.isFinite() && price != null && price >= 0,
                onClick = { onStockIn(selected, qty!!, price!!); stockItem = null }) { Text("Konfirmasi tambah") } },
            dismissButton = { TextButton(onClick = { stockItem = null }, enabled = !busy) { Text("Batal") } })
    }
    var showHistory by remember { mutableStateOf(false) }
    val enteredQuantity = quantity.toDoubleOrNull() ?: 0.0
    val enteredUnitPrice = parseMoneyInput(unitPrice)?.toDouble() ?: 0.0
    val totalPurchase = enteredQuantity * enteredUnitPrice
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 15.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Column {
                Text("Gudang Stok", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = p.ink, fontFamily = CoffeeDisplayFont)
                Text("Catat barang utama satu kali. Stok Gudang berkurang saat barang diambil untuk persediaan siap pakai.", color = p.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp))
            }
        }
        if (role == "admin") {
            item {
                OutlinedButton(
                    onClick = { showAddForm = !showAddForm },
                    modifier = Modifier.fillMaxWidth(),
                    shape = ButtonShape,
                    border = BorderStroke(1.dp, p.accent.copy(alpha = 0.7f))
                ) {
                    Text(if (showAddForm) "▲ Tutup Form Tambah Barang" else "+ Tambah Barang ke Gudang", color = p.accent, fontWeight = FontWeight.Bold)
                }
            }
            if (showAddForm) {
                item {
                    Card(Modifier.fillMaxWidth(), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Text("Tambah barang ke Gudang", color = p.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Field("Nama barang (mis. Cup)", name, onName)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                Box(Modifier.weight(1f)) { QuantityField("Jumlah stok awal", quantity, onQuantity) }
                                Box {
                                    OutlinedButton(onClick = { unitMenuOpen = true }, modifier = Modifier.padding(top = 4.dp), border = BorderStroke(1.dp, p.inputBorder)) { Text(stockUnitShort(unit), color = p.ink) }
                                    DropdownMenu(expanded = unitMenuOpen, onDismissRequest = { unitMenuOpen = false }) {
                                        listOf("gram", "kg", "ml", "liter", "pcs", "dus").forEach { option ->
                                            DropdownMenuItem(text = { Text(stockUnitName(option)) }, onClick = { onUnit(option); unitMenuOpen = false })
                                        }
                                    }
                                }
                            }
                            if (unit == "dus") {
                                QuantityField("Isi per dus (berapa PCS)", packageSize, onPackageSize)
                                Text("Konversi ini dipakai saat stok dus diambil dalam PCS atau sebaliknya.", color = p.muted, fontSize = 10.sp)
                            }
                            Field("Harga beli per ${stockUnitShort(unit)} (Rp)", unitPrice, onUnitPrice)
                            Text("Total harga otomatis: ${rupiah(totalPurchase.toLong())}", color = p.successText, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                Box(Modifier.weight(1f)) { QuantityField("Stok minimum (${stockUnitShort(unit)})", minimumStock, onMinimumStock) }
                                Box(Modifier.weight(1f)) { QuantityField("Stok kritis (${stockUnitShort(unit)})", criticalStock, onCriticalStock) }
                            }
                            Button(onClick = onCreate, enabled = !busy, modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(46.dp), shape = ButtonShape, colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)) { Text("Simpan stok Gudang", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Daftar stok Gudang", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = p.ink, modifier = Modifier.weight(1f))
                Text("${items.size} barang", fontSize = 11.sp, color = p.muted)
            }
        }
        if (items.isEmpty()) item { EmptyCard("Belum ada barang di Gudang.") }
        items(items, key = { it.id }) { item ->
            val factor = item.conversionToBase.toDoubleOrNull() ?: 1.0
            val stockInPurchaseUnit = if (factor > 0) (item.currentStock.toDoubleOrNull() ?: 0.0) / factor else 0.0
            val priceInPurchaseUnit = (item.unitCost.toDoubleOrNull() ?: 0.0) * factor
            Card(Modifier.fillMaxWidth().clickable(enabled = !busy && role in listOf("admin", "supervisor")) {
                stockItem = item; addedQuantity = ""; addedPrice = formatMoneyInput(priceInPurchaseUnit.toLong().toString())
            }, shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                Column(Modifier.fillMaxWidth().padding(13.dp)) {
                    Text(item.name, color = p.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Sisa ${formatQuantityDisplay(stockInPurchaseUnit.toString())} ${item.purchaseUnit} · ${rupiah(priceInPurchaseUnit.toLong())} per ${item.purchaseUnit}", color = p.inkSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 3.dp))
                    Text("Saldo dasar ${formatQuantityDisplay(item.currentStock)} ${item.baseUnit} · HPP ${rupiah(item.unitCost.toDoubleOrNull()?.toLong() ?: 0L)} per ${item.baseUnit} · minimum ${formatQuantityDisplay(item.minimumStock)} ${item.baseUnit} · kritis ${formatQuantityDisplay(item.criticalStock)} ${item.baseUnit}", color = p.muted, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp))
                }
            }
        }
        item {
            TextButton(onClick = { showHistory = !showHistory }, modifier = Modifier.fillMaxWidth()) {
                Text(if (showHistory) "▲ Sembunyikan Riwayat Gudang" else "▼ Lihat Riwayat Stok Gudang (${movements.size})", color = p.accent, fontWeight = FontWeight.Bold)
            }
        }
        if (showHistory) {
            if (movements.isEmpty()) item { EmptyCard("Belum ada barang masuk atau pengambilan stok Gudang.") }
            items(movements.take(25), key = { "wm_${it.id}" }) { movement ->
                val isWithdrawal = movement.movementType == "withdrawal"
                Card(Modifier.fillMaxWidth(), shape = InputShape, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.cardAlt)) {
                    Column(Modifier.padding(11.dp)) {
                        Text("${if (isWithdrawal) "Pengambilan" else "Barang masuk"}: ${movement.itemName ?: "Barang"} · ${formatQuantityDisplay(movement.enteredQuantity)} ${movement.enteredUnit}", color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Text("Nilai ${rupiah(movement.totalCost.toDoubleOrNull()?.toLong() ?: 0L)} · ${movement.occurredAt} · ${if (isWithdrawal) "diambil" else "dimasukkan"} oleh ${movement.userName ?: "akun tidak tersedia"}", color = p.muted, fontSize = 10.sp)
                        Text("Sisa Gudang ${formatQuantityDisplay(movement.stockAfter)} · satuan dasar", color = p.muted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
internal fun StockOpnamePage(
    session: IngredientOpnameSessionDto?,
    history: List<IngredientOpnameSessionDto>,
    ingredients: List<IngredientDto> = emptyList(),
    role: String,
    counts: Map<Long, String>,
    reasons: Map<Long, String>,
    notes: Map<Long, String>,
    busy: Boolean,
    approvalFocusTrigger: Int = 0,
    onCountChange: (Long, String) -> Unit,
    onReasonChange: (Long, String) -> Unit,
    onNoteChange: (Long, String) -> Unit,
    onFillMatchingSystem: (Boolean) -> Unit = {},
    onStart: () -> Unit,
    onSaveCount: (com.kopiaiyee.app.network.OpnameDetailDto) -> Unit,
    onSaveAllDrafts: () -> Unit = {},
    onSubmit: () -> Unit,
    onQuickFinishAndApprove: () -> Unit = {},
    onCancel: () -> Unit,
    onApprove: () -> Unit,
    onReject: (String) -> Unit
) {
    val p = LocalCoffeePalette.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var rejectNote by remember(session?.id) { mutableStateOf("") }
    var opnameFilter by remember(session?.id) { mutableStateOf("all") }
    var searchQuery by remember(session?.id) { mutableStateOf("") }
    var showCancelConfirm by remember(session?.id) { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var expandedHistoryId by remember { mutableStateOf<Long?>(null) }
    val canApprove = role == "admin" || role == "supervisor"
    val activeIngredients = remember(ingredients) { ingredients.filter { it.isActive != 0 } }
    val details = session?.details.orEmpty()

    // Saat sesi sedang berjalan, jika counts lokal masih kosong untuk item yang belum dihitung, kita tetap mempermudah pengecekan
    val filledCount = remember(details, counts) {
        details.count { (parseIndonesianNumber(counts[it.id]) ?: it.physicalStock?.toDoubleOrNull()) != null }
    }
    val savedToServerCount = remember(details) {
        details.count { it.physicalStock != null }
    }
    val unsavedDraftCount = remember(details, counts, reasons, notes) {
        details.count { d ->
            val enteredPhys = parseIndonesianNumber(counts[d.id])
            val savedPhys = d.physicalStock?.toDoubleOrNull()
            val physChanged = enteredPhys != null && (savedPhys == null || kotlin.math.abs(enteredPhys - savedPhys) > 0.000001)
            val reasonChanged = reasons[d.id] != null && reasons[d.id] != (d.reasonCode ?: "")
            val noteChanged = notes[d.id] != null && notes[d.id] != (d.note ?: "")
            physChanged || reasonChanged || noteChanged
        }
    }
    val varianceDetails = remember(details, counts) {
        details.filter { d ->
            val phys = parseIndonesianNumber(counts[d.id]) ?: d.physicalStock?.toDoubleOrNull()
            val sys = d.systemStock?.toDoubleOrNull() ?: 0.0
            phys != null && kotlin.math.abs(phys - sys) > 0.000001
        }
    }
    val filteredDetails = remember(details, varianceDetails, counts, opnameFilter, searchQuery) {
        val byTab = when (opnameFilter) {
            "uncounted" -> details.filter { (parseIndonesianNumber(counts[it.id]) ?: it.physicalStock?.toDoubleOrNull()) == null }
            "variance" -> varianceDetails
            else -> details
        }
        if (searchQuery.isBlank()) byTab
        else byTab.filter { it.ingredientName.contains(searchQuery.trim(), ignoreCase = true) }
    }

    if (showCancelConfirm) {
        AlertDialog(
            onDismissRequest = { showCancelConfirm = false },
            title = { Text("Batalkan Sesi Stock Opname?", fontWeight = FontWeight.Bold) },
            text = { Text("Sesi opname ini akan dibatalkan, stok bahan tidak akan berubah, dan kunci mutasi stok manual akan dibuka kembali. Pesanan pelanggan tetap berjalan normal.") },
            confirmButton = {
                TextButton(onClick = { showCancelConfirm = false; onCancel() }) {
                    Text("Ya, Batalkan Sesi", color = p.dangerText, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelConfirm = false }) { Text("Kembali") }
            }
        )
    }

    LaunchedEffect(approvalFocusTrigger, session?.id, session?.status) {
        if (approvalFocusTrigger > 0 && session?.status == "pending_approval" && canApprove) {
            runCatching { listState.animateScrollToItem(1) }
        }
    }
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().padding(horizontal = 15.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        item {
            Column {
                Text("Stock Opname Bahan Baku", fontSize = 23.sp, fontWeight = FontWeight.Bold, fontFamily = CoffeeDisplayFont, color = p.ink)
                Text("Cek dan sesuaikan stok fisik bahan dengan mudah.", color = p.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
            }
        }
        if (session == null) {
            item {
                Card(Modifier.fillMaxWidth(), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                    Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Cara Mudah Stock Opname:", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = p.ink)
                        Text(
                            "1. Klik Mulai Stock Opname di bawah (semua bahan otomatis terisi sesuai stok sistem).\n" +
                            "2. Anda cukup mengubah angka pada bahan yang jumlah fisiknya berbeda/selisih.\n" +
                            "3. Klik Selesai di bagian bawah (semua angka tersimpan otomatis tanpa perlu simpan satu-satu).",
                            color = p.inkSecondary,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                        Button(
                            onClick = onStart,
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(48.dp),
                            shape = ButtonShape,
                            colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
                        ) {
                            Text("Mulai Stock Opname Sekarang", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
            if (activeIngredients.isNotEmpty()) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Cari bahan di daftar persediaan...") },
                        singleLine = true,
                        shape = InputShape,
                        colors = p.textFieldColors()
                    )
                }
                val previewIngredients = if (searchQuery.isBlank()) activeIngredients else activeIngredients.filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }
                item {
                    Text(
                        "Daftar Persediaan Saat Ini (${previewIngredients.size} bahan)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.ink,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                items(previewIngredients, key = { "op_ref_${it.id}" }) { ing ->
                    val unitCost = (ing.warehouseUnitCost ?: ing.unitCost)?.toDoubleOrNull() ?: 0.0
                    val stockQty = ing.currentStock?.toDoubleOrNull() ?: 0.0
                    val totalValue = (stockQty * unitCost).toLong()
                    Card(Modifier.fillMaxWidth(), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(ing.name, color = p.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    "${ing.categoryName ?: "Bahan"} · Stok sistem: ${formatStockWithEquivalent(ing.currentStock, ing.unit, ing.name)}",
                                    color = p.muted,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${formatIndonesianNumber(stockQty)} ${ing.unit}", color = p.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Nilai ${rupiah(totalValue)}", color = p.inkSecondary, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        } else {
            if (session.status == "pending_approval" && canApprove) {
                item(key = "opname_approval_top_card") {
                    val submitter = session.submittedByName?.takeIf { it.isNotBlank() }
                        ?: session.performedByName?.takeIf { it.isNotBlank() }
                        ?: "Petugas"
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = CardShapeMedium,
                        border = BorderStroke(1.4.dp, p.warningText),
                        colors = CardDefaults.cardColors(containerColor = p.cardHighlight)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = null,
                                        tint = p.warningText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        "Menunggu Persetujuan Anda",
                                        color = p.ink,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                                Box(
                                    Modifier
                                        .background(p.warningBg, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        "PERLU KEPUTUSAN",
                                        color = p.warningText,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                "Diajukan oleh $submitter (${details.size} bahan · ${varianceDetails.size} selisih).",
                                color = p.inkSecondary,
                                fontSize = 12.sp
                            )
                            Button(
                                onClick = onApprove,
                                enabled = !busy,
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                                shape = ButtonShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CoffeeGreen,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("✓ Setujui & Sesuaikan Stok Sekarang", fontWeight = FontWeight.Bold)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = rejectNote,
                                    onValueChange = { rejectNote = it },
                                    modifier = Modifier.weight(1f),
                                    label = { Text("Alasan tolak (opsional)") },
                                    singleLine = true,
                                    shape = InputShape,
                                    colors = p.textFieldColors()
                                )
                                OutlinedButton(
                                    onClick = { onReject(rejectNote.ifBlank { "Ditolak oleh Supervisor/Admin" }) },
                                    enabled = !busy,
                                    modifier = Modifier.height(48.dp).padding(top = 4.dp),
                                    shape = ButtonShape,
                                    border = BorderStroke(1.dp, p.dangerText)
                                ) {
                                    Text("✕ Tolak", color = p.dangerText, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Kartu ringkasan & aksi cepat di bagian atas agar pengguna tidak perlu scroll jauh ke bawah
            item {
                Card(Modifier.fillMaxWidth(), shape = CardShapeMedium, border = BorderStroke(1.dp, CoffeeOutline), colors = CardDefaults.cardColors(containerColor = p.cardHighlight)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(
                                    if (session.status == "counting") "Hitung Stok" else "Menunggu Persetujuan",
                                    color = p.ink,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("Sesi ${session.opnameNumber} · $filledCount dari ${details.size} bahan", color = p.inkSecondary, fontSize = 12.sp)
                            }
                            if (canApprove) {
                                TextButton(onClick = { showCancelConfirm = true }, enabled = !busy) {
                                    Text("✕ Batalkan Sesi", color = p.dangerText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        val progressFraction = if (details.isNotEmpty()) (filledCount.toFloat() / details.size.toFloat()).coerceIn(0f, 1f) else 0f
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(p.card)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progressFraction)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(p.accent)
                            )
                        }
                        Text(
                            text = "Dihitung oleh ${session.performedByName ?: "Petugas"} · area bar",
                            color = p.muted,
                            fontSize = 11.sp
                        )

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.weight(1f).background(p.card, RoundedCornerShape(10.dp)).padding(10.dp)) {
                                Column {
                                    Text("Terisi", color = p.muted, fontSize = 10.sp)
                                    Text("$filledCount / ${details.size} Bahan", color = p.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                            Box(Modifier.weight(1f).background(p.card, RoundedCornerShape(10.dp)).padding(10.dp)) {
                                Column {
                                    Text("Ada Selisih", color = p.muted, fontSize = 10.sp)
                                    Text(
                                        "${varianceDetails.size} Bahan",
                                        color = if (varianceDetails.isEmpty()) p.successText else p.warningText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.card)
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = "Stok sistem tidak berubah sampai disetujui",
                                color = p.inkSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        if (session.status == "counting") {
                            Text(
                                "💡 Tips: Ubah hanya bahan yang jumlah fisiknya berbeda. Semua angka akan otomatis disimpan saat Anda menekan tombol Selesai.",
                                color = p.inkSecondary,
                                fontSize = 11.sp
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onFillMatchingSystem(true) },
                                    enabled = !busy,
                                    modifier = Modifier.weight(1f),
                                    shape = ButtonShape
                                ) {
                                    Text("✓ Isi Sisa = Sistem", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.ink)
                                }
                                OutlinedButton(
                                    onClick = { onFillMatchingSystem(false) },
                                    enabled = !busy,
                                    modifier = Modifier.weight(1f),
                                    shape = ButtonShape
                                ) {
                                    Text("↺ Reset Semua = Sistem", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = p.inkSecondary)
                                }
                            }
                            if (role == "admin") {
                                Button(
                                    onClick = onQuickFinishAndApprove,
                                    enabled = !busy && details.isNotEmpty() && filledCount == details.size,
                                    modifier = Modifier.fillMaxWidth().height(46.dp),
                                    shape = ButtonShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = CoffeeGreen, contentColor = Color.White)
                                ) {
                                    Text("✓ Selesai & Sesuaikan Stok Sekarang", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            } else {
                                Button(
                                    onClick = onSubmit,
                                    enabled = !busy && details.isNotEmpty() && filledCount == details.size,
                                    modifier = Modifier.fillMaxWidth().height(46.dp),
                                    shape = ButtonShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
                                ) {
                                    Text("✓ Simpan Semua & Kirim ke Supervisor", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                            if (unsavedDraftCount > 0 || savedToServerCount < filledCount) {
                                TextButton(
                                    onClick = onSaveAllDrafts,
                                    enabled = !busy,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("💾 Simpan Sementara Draft ($filledCount bahan)", color = p.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Pencarian & Filter cepat
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Cari nama bahan...") },
                        singleLine = true,
                        shape = InputShape,
                        colors = p.textFieldColors()
                    )
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = opnameFilter == "all", onClick = { opnameFilter = "all" }, label = { Text("Semua (${details.size})", fontSize = 11.sp) }, colors = p.chipColors())
                        FilterChip(selected = opnameFilter == "variance", onClick = { opnameFilter = "variance" }, label = { Text("Ada Selisih (${varianceDetails.size})", fontSize = 11.sp) }, colors = p.chipColors())
                        FilterChip(selected = opnameFilter == "uncounted", onClick = { opnameFilter = "uncounted" }, label = { Text("Belum Diisi (${details.size - filledCount})", fontSize = 11.sp) }, colors = p.chipColors())
                    }
                }
            }

            if (filteredDetails.isEmpty()) {
                item { EmptyCard("Tidak ada bahan yang cocok dengan filter/pencarian ini.") }
            }

            items(filteredDetails, key = { it.id }) { detail ->
                val systemQty = detail.systemStock?.toDoubleOrNull() ?: 0.0
                val savedPhysQty = detail.physicalStock?.toDoubleOrNull()
                val entered = counts[detail.id] ?: savedPhysQty?.let { formatIndonesianNumber(it) }.orEmpty()
                val physical = parseIndonesianNumber(entered)
                val unitCost = detail.unitCost?.toDoubleOrNull() ?: 0.0
                val difference = physical?.minus(systemQty)
                val hasVariance = difference != null && kotlin.math.abs(difference) > 0.000001
                val isMatchingSystem = difference != null && !hasVariance
                val selectedReason = (reasons[detail.id] ?: detail.reasonCode).orEmpty().ifBlank { if (hasVariance) "other" else "" }
                var showExtraNote by remember(detail.id) { mutableStateOf(false) }
                val showReasonSection = hasVariance || showExtraNote || !notes[detail.id].isNullOrBlank() || !detail.note.isNullOrBlank()

                Card(
                    Modifier.fillMaxWidth(),
                    shape = CardShapeMedium,
                    border = if (hasVariance) BorderStroke(1.2.dp, p.warningText) else p.cardBorderStroke(),
                    colors = CardDefaults.cardColors(containerColor = p.card)
                ) {
                    Column(Modifier.fillMaxWidth().padding(13.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(detail.ingredientName, color = p.ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    "Sistem ${formatStockWithEquivalent(detail.systemStock, detail.unit, detail.ingredientName)} · HPP ${rupiah(unitCost.toLong())}/${detail.unit}",
                                    color = p.inkSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            when {
                                hasVariance -> Box(Modifier.background(p.dangerBg, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                    val sign = if ((difference ?: 0.0) > 0) "+" else ""
                                    Text("Selisih $sign${formatIndonesianNumber(difference ?: 0.0)}", color = p.dangerText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                isMatchingSystem -> Box(Modifier.background(p.successBg, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                    Text("Selisih 0", color = p.successText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                else -> Box(Modifier.background(p.cardHighlight, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                    Text("BELUM DIISI", color = p.muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (session.status == "counting") {
                            Row(
                                Modifier.fillMaxWidth().padding(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = entered,
                                    onValueChange = { onCountChange(detail.id, it) },
                                    modifier = Modifier.weight(1f),
                                    label = { Text("Stok Fisik (${detail.unit})") },
                                    supportingText = physical?.let { physVal ->
                                        stockEquivalentLabel(physVal, detail.unit, detail.ingredientName)?.let { eq ->
                                            { Text(eq, fontSize = 10.sp, color = p.muted) }
                                        }
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = InputShape,
                                    colors = p.textFieldColors()
                                )
                                OutlinedButton(
                                    onClick = {
                                        onCountChange(detail.id, formatIndonesianNumber(systemQty))
                                    },
                                    enabled = !busy && !isMatchingSystem,
                                    modifier = Modifier.height(50.dp).padding(top = 4.dp),
                                    shape = ButtonShape
                                ) {
                                    Text("= Sistem", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (isMatchingSystem) p.muted else p.accent)
                                }
                            }

                            if (difference != null) {
                                val varianceVal = (difference * unitCost).toLong()
                                Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        if (hasVariance) "Nilai selisih: ${rupiah(varianceVal)}"
                                        else "Stok fisik sama dengan stok sistem",
                                        color = if (!hasVariance) p.muted else p.dangerText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    TextButton(
                                        onClick = { showExtraNote = !showExtraNote },
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                    ) {
                                        Text(if (showExtraNote) "Tutup catatan" else "+ Catatan", fontSize = 11.sp, color = p.accent)
                                    }
                                }
                            }

                            if (showReasonSection) {
                                if (hasVariance) {
                                    Text("Alasan selisih (otomatis 'Lainnya' jika tidak dipilih):", color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        listOf("other" to "Lainnya", "waste" to "Terbuang", "expired" to "Kedaluwarsa", "overportion" to "Takaran lebih", "unrecorded" to "Belum tercatat").forEach { pair ->
                                            FilterChip(
                                                selected = selectedReason == pair.first,
                                                onClick = { onReasonChange(detail.id, pair.first) },
                                                label = { Text(pair.second, fontSize = 10.sp) },
                                                colors = p.chipColors()
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = notes[detail.id] ?: detail.note.orEmpty(),
                                    onValueChange = { onNoteChange(detail.id, it) },
                                    modifier = Modifier.fillMaxWidth().padding(top = 3.dp),
                                    label = { Text("Catatan tambahan (opsional)") },
                                    singleLine = true,
                                    shape = InputShape,
                                    colors = p.textFieldColors()
                                )
                            }
                        } else {
                            Text(
                                "Fisik: ${formatStockWithEquivalent(detail.physicalStock, detail.unit, detail.ingredientName)} · Selisih: ${formatIndonesianNumber(detail.difference?.toDoubleOrNull() ?: 0.0)} ${detail.unit}",
                                color = p.inkSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 5.dp)
                            )
                            if (!detail.reasonCode.isNullOrBlank()) {
                                Text(
                                    "Penyebab: ${when(detail.reasonCode) { "waste" -> "Bahan terbuang"; "expired" -> "Kedaluwarsa"; "overportion" -> "Deviasi takaran"; "unrecorded" -> "Selisih tidak terdaftar"; else -> "Lainnya" }}",
                                    color = p.warningText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(top = 3.dp)
                                )
                            }
                            if (!detail.note.isNullOrBlank()) {
                                Text("Catatan: ${detail.note}", color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                    }
                }
            }

            if (session.status == "counting") {
                item {
                    Card(Modifier.fillMaxWidth(), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.cardHighlight)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Selesai memeriksa semua bahan?",
                                color = p.ink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            if (role == "admin") {
                                Button(
                                    onClick = onQuickFinishAndApprove,
                                    enabled = !busy && details.isNotEmpty() && filledCount == details.size,
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = ButtonShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = CoffeeGreen, contentColor = Color.White)
                                ) {
                                    Text("✓ Selesai & Sesuaikan Stok Sekarang", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = onSubmit,
                                    enabled = !busy && details.isNotEmpty() && filledCount == details.size,
                                    modifier = Modifier.fillMaxWidth().height(44.dp),
                                    shape = ButtonShape
                                ) {
                                    Text("Hanya Kirim untuk Ditinjau Nanti", color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                }
                            } else {
                                Button(
                                    onClick = onSubmit,
                                    enabled = !busy && details.isNotEmpty() && filledCount == details.size,
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = ButtonShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
                                ) {
                                    Text("✓ Simpan Semua & Kirim Persetujuan", fontWeight = FontWeight.Bold)
                                }
                            }
                            if (canApprove) {
                                OutlinedButton(
                                    onClick = { showCancelConfirm = true },
                                    enabled = !busy,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = ButtonShape,
                                    border = BorderStroke(1.dp, p.dangerText)
                                ) {
                                    Text("✕ Batalkan Sesi Stock Opname", color = p.dangerText, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            } else if (session.status == "pending_approval" && !canApprove) {
                item { Text("Sesi menunggu persetujuan Admin/Supervisor.", color = p.warningText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
            }
        }

        if (role == "admin" || role == "supervisor") {
            item {
                TextButton(onClick = { showHistory = !showHistory }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (showHistory) "▲ Sembunyikan Riwayat Opname" else "▼ Lihat Riwayat Stock Opname (${history.size})", color = p.accent, fontWeight = FontWeight.Bold)
                }
            }
            if (showHistory) {
                if (history.isEmpty()) item { EmptyCard("Belum ada riwayat opname bahan baku.") }
                items(history.take(15), key = { "oh_${it.id}" }) { row ->
                    val isExpanded = expandedHistoryId == row.id
                    Card(
                        Modifier.fillMaxWidth().clickable { expandedHistoryId = if (isExpanded) null else row.id },
                        shape = InputShape,
                        border = p.cardBorderStroke(),
                        colors = CardDefaults.cardColors(containerColor = p.card)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(row.opnameNumber, color = p.ink, fontWeight = FontWeight.Bold)
                                Text(if (isExpanded) "Tutup ▲" else "Rincian (${row.details.size}) ▾", color = p.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Text("${row.status.replace('_', ' ').uppercase()} · ${row.startedAt ?: ""}", color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
                            Text("Petugas: ${row.performedByName ?: "-"} · Total nilai selisih: ${rupiah(row.totalVarianceValue?.toDoubleOrNull()?.toLong() ?: 0L)}", color = p.inkSecondary, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
                            if (!row.rejectNote.isNullOrBlank()) Text("Alasan penolakan: ${row.rejectNote}", color = p.dangerText, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
                            if (isExpanded && row.details.isNotEmpty()) {
                                HorizontalDivider(Modifier.padding(vertical = 7.dp), color = p.divider)
                                row.details.forEach { d ->
                                    val unitPrice = d.unitCost?.toDoubleOrNull()?.toLong() ?: 0L
                                    Text(
                                        "${d.ingredientName}: sistem ${formatStockWithEquivalent(d.systemStock, d.unit, d.ingredientName)} · fisik ${formatStockWithEquivalent(d.physicalStock, d.unit, d.ingredientName)} · ${rupiah(unitPrice)}/${d.unit}",
                                        color = p.muted,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun menuRecipeGroup(menu: MenuItemDto): String {
    val cat = menu.categoryName.orEmpty().trim().lowercase(Locale.ROOT)
    val name = menu.name.trim().lowercase(Locale.ROOT)
    val coffeeWords = listOf("kopi", "coffee", "espresso", "americano", "cappucino", "cappuccino", "latte", "macchiato", "mocha", "affogato", "v60", "piccolo", "cold brew", "long black", "ristretto")
    val nonCoffeeWords = listOf("non-kopi", "non kopi", "nonkopi", "matcha", "teh", "tea", "chocolate", "coklat", "cokelat", "red velvet", "taro", "thai", "lemon", "lychee", "leci", "soda", "milkshake", "jus", "juice")
    return when {
        cat.contains("non-kopi") || cat.contains("non kopi") || cat.contains("nonkopi") -> "non_coffee"
        cat.contains("kopi") || cat.contains("coffee") -> "coffee"
        cat.contains("snack") || cat.contains("camil") || cat.contains("cemil") || cat.contains("pastry") || cat.contains("bakery") || cat.contains("dessert") || cat.contains("roti") || cat.contains("kue") -> "snack"
        cat.contains("makan") || cat.contains("food") || cat.contains("berat") || cat.contains("nasi") || cat.contains("mie") || cat.contains("pasta") || cat.contains("meal") -> "food"
        coffeeWords.any { name.contains(it) } && !nonCoffeeWords.any { name.contains(it) && !name.contains("kopi") && !name.contains("espresso") && !name.contains("mocha") } -> "coffee"
        nonCoffeeWords.any { name.contains(it) } -> "non_coffee"
        else -> "food"
    }
}

internal fun menuRecipeGroupLabel(group: String): String = when (group) {
    "coffee" -> "Kopi"
    "non_coffee" -> "Non-Kopi"
    "snack" -> "Snack & Pastry"
    else -> "Makanan"
}

internal fun isIngredientSuggestedForMenu(ingredient: IngredientDto, menu: MenuItemDto): Boolean {
    val group = menuRecipeGroup(menu)
    val menuName = menu.name.trim().lowercase(Locale.ROOT)
    val ingName = ingredient.name.trim().lowercase(Locale.ROOT)
    val ingCat = ingredient.categoryName.orEmpty().trim().lowercase(Locale.ROOT)
    val ingArea = ingredient.area.orEmpty().trim().lowercase(Locale.ROOT)
    val text = "$ingName $ingCat $ingArea"

    // Jika nama bahan muncul langsung di nama menu (mis. "Cheese Coffee" / "Matcha Espresso"), selalu cocok.
    val ingTokens = ingName.split(' ', '-', '/', '_').filter { it.length >= 4 }
    if (ingTokens.any { menuName.contains(it) }) return true

    val foodOnlyWords = listOf(
        "keju", "mozzarella", "mozarella", "cheddar", "mie", "indomie", "nasi", "beras",
        "ayam", "chicken", "telur", "egg", "sosis", "sausage", "bakso", "daging", "beef",
        "ikan", "udang", "minyak", "oil", "garam", "salt", "lada", "pepper", "bawang",
        "kecap", "saus", "saos", "sambal", "cabe", "cabai", "tepung", "flour", "roti",
        "bread", "croissant", "mentega", "butter", "margarin", "kentang", "potato",
        "nugget", "pasta", "sayur", "selada", "tomat", "timun", "bumbu", "kaldu",
        "penyedap", "kornet", "tuna", "mayo", "mayones", "pisang", "singkong", "tahu", "tempe"
    )
    val coffeeOnlyWords = listOf("kopi", "coffee", "espresso", "arabika", "robusta", "beans", "biji")
    val nonCoffeeFlavorWords = listOf("matcha", "green tea", "teh", "tea", "taro", "red velvet", "lemon", "jeruk", "lychee", "leci", "mangga", "mango", "stroberi", "strawberry", "soda", "yakult", "boba", "cincau")
    val drinkBaseWords = listOf(
        "susu", "milk", "uht", "oat", "cream", "krim", "whip", "skm", "kental manis",
        "gula", "sugar", "aren", "sirup", "syrup", "caramel", "karamel", "vanilla", "vanila",
        "hazelnut", "coklat", "cokelat", "cocoa", "choco", "bubuk", "powder",
        "es batu", "ice", "air mineral", "water", "madu", "honey",
        "cup", "gelas", "sedotan", "straw", "lid", "tutup"
    )
    val foodPackagingWords = listOf("box", "kotak", "kertas", "paper", "mangkok", "bowl", "piring", "sendok", "garpu", "wadah", "bungkus")
    val snackSweetWords = listOf("coklat", "cokelat", "cocoa", "gula", "sugar", "susu", "milk", "cream", "krim", "karamel", "caramel", "vanila", "vanilla", "madu", "selai", "jam", "matcha", "keju", "mozzarella", "mozarella", "cheddar")

    val isKitchenCat = ingCat.contains("dapur") || ingCat.contains("makan") || ingCat.contains("food") || ingCat.contains("kitchen") || ingArea.contains("dapur") || ingArea.contains("kitchen")
    val isBarCat = ingCat.contains("bar") || ingCat.contains("kopi") || ingCat.contains("minum") || ingCat.contains("drink") || ingCat.contains("beverage") || ingArea.contains("bar")

    return when (group) {
        "coffee" -> {
            if (foodOnlyWords.any { ingName.contains(it) } || foodPackagingWords.any { ingName.contains(it) }) return false
            if (isKitchenCat && !isBarCat && !coffeeOnlyWords.any { ingName.contains(it) } && !drinkBaseWords.any { ingName.contains(it) }) return false
            if (nonCoffeeFlavorWords.any { ingName.contains(it) }) return false
            coffeeOnlyWords.any { text.contains(it) } || drinkBaseWords.any { text.contains(it) } || isBarCat || ingName.startsWith("es ") || ingName == "es" || ingName.startsWith("air ")
        }
        "non_coffee" -> {
            if (foodOnlyWords.any { ingName.contains(it) } || foodPackagingWords.any { ingName.contains(it) }) return false
            if (coffeeOnlyWords.any { ingName.contains(it) }) return false
            if (isKitchenCat && !isBarCat && !drinkBaseWords.any { ingName.contains(it) } && !nonCoffeeFlavorWords.any { ingName.contains(it) }) return false
            nonCoffeeFlavorWords.any { text.contains(it) } || drinkBaseWords.any { text.contains(it) } || isBarCat || ingName.startsWith("es ") || ingName == "es" || ingName.startsWith("air ")
        }
        "snack" -> {
            if (coffeeOnlyWords.any { ingName.contains(it) }) return false
            if (listOf("cup", "gelas", "sedotan", "straw", "lid", "es batu", "ice", "sirup", "syrup").any { ingName.contains(it) }) return false
            foodOnlyWords.any { text.contains(it) } || snackSweetWords.any { text.contains(it) } || foodPackagingWords.any { text.contains(it) } || isKitchenCat || !isBarCat
        }
        else -> { // food
            if (coffeeOnlyWords.any { ingName.contains(it) }) return false
            if (listOf("cup", "gelas", "sedotan", "straw", "lid", "es batu", "ice", "sirup", "syrup", "matcha", "taro", "red velvet", "hazelnut", "caramel", "karamel", "bubuk coklat").any { ingName.contains(it) }) return false
            foodOnlyWords.any { text.contains(it) } || foodPackagingWords.any { text.contains(it) } || isKitchenCat || !isBarCat
        }
    }
}

@Composable
@Suppress("UNUSED_PARAMETER")
internal fun IngredientRecipePage(
    role: String,
    ingredients: List<IngredientDto>, warehouseItems: List<WarehouseItemDto>, warehouseMovements: List<WarehouseMovementDto>,
    withdrawalInputs: Map<Long, String>, withdrawalUnits: Map<Long, String>,
    ingredientCategories: List<IngredientCategoryDto>, selectedIngredientCategoryId: Long?,
    menus: List<MenuItemDto>, recipes: List<RecipeIngredientDto>, selectedMenuId: Long?,
    recipeQuantities: Map<Long, String>, ingredientName: String, ingredientUnit: String, ingredientType: String, openingStock: String, minimumStock: String, criticalStock: String, unitCost: String, supplierName: String,
    preparationRecipes: List<PreparationRecipeLineDto>, preparationRecipeInputs: Map<Long, Map<Long, String>>,
    productionQuantityInputs: Map<Long, String>, productionNotes: Map<Long, String>, ingredientProductions: List<IngredientProductionDto>,
    stockInInputs: Map<Long, String>, stockInNotes: Map<Long, String>, stockInCosts: Map<Long, String>, stockInSuppliers: Map<Long, String>, stockInInvoices: Map<Long, String>, busy: Boolean,
    requestedSubTab: String? = null,
    focusTrigger: Int = 0,
    focusIngredientId: Long? = null,
    onIngredientName: (String) -> Unit, onIngredientUnit: (String) -> Unit, onIngredientCategory: (Long) -> Unit, onOpeningStock: (String) -> Unit,
    onLinkWarehouseItem: (Long) -> Unit, onWithdrawalQuantity: (Long, String) -> Unit, onWithdrawalUnit: (Long, String) -> Unit, onWithdraw: (IngredientDto) -> Unit,
    onMinimumStock: (String) -> Unit, onCriticalStock: (String) -> Unit, onUnitCost: (String) -> Unit, onSupplierName: (String) -> Unit, onIngredientType: (String) -> Unit,
    onPreparationRecipeQuantity: (Long, Long, String) -> Unit, onSavePreparationRecipe: (Long) -> Unit, onValidatePreparationRecipe: (Long) -> Unit,
    onProductionQuantity: (Long, String) -> Unit, onProductionNote: (Long, String) -> Unit, onProduce: (IngredientDto) -> Unit,
    onStockInQuantity: (Long, String) -> Unit, onStockInNote: (Long, String) -> Unit, onStockInCost: (Long, String) -> Unit,
    onStockInSupplier: (Long, String) -> Unit, onStockInInvoice: (Long, String) -> Unit,
    onCreateIngredient: () -> Unit, onUpdateIngredient: (IngredientDto, IngredientUpdateRequest) -> Unit,
    onStockIn: (IngredientDto) -> Unit, onVerifyCost: (IngredientDto) -> Unit,
    onSelectMenu: (Long) -> Unit, onRecipeQuantity: (Long, String) -> Unit, onSaveRecipe: () -> Unit, onValidateRecipe: () -> Unit,
    reportSummary: String?, reportRows: List<InventoryReportItemDto>, recentPurchases: List<StockPurchaseDto>, reportSnapshots: List<InventoryReportSnapshotDto>,
    selectedSnapshot: InventoryReportSnapshotDto?, onDismissSnapshot: () -> Unit, onOpenSnapshot: (Long) -> Unit,
    onLoadInventoryReport: () -> Unit, onSaveInventorySnapshot: () -> Unit
) {
    val p = LocalCoffeePalette.current
    val listState = rememberLazyListState()
    var editingIngredient by remember { mutableStateOf<IngredientDto?>(null) }
    var warehouseSearchText by remember { mutableStateOf("") }
    var pickedWarehouseItemId by remember { mutableStateOf<Long?>(null) }
    var subTab by remember(role) { mutableStateOf("Persediaan") }
    var ingredientSearch by remember { mutableStateOf("") }
    var expandedIngredientId by remember { mutableStateOf<Long?>(null) }
    var showLinkWarehouseCard by remember { mutableStateOf(false) }
    val menuCategories = remember(menus) {
        listOf("Semua") + menus.mapNotNull { it.categoryName?.trim()?.takeIf { c -> c.isNotEmpty() } }.distinct()
    }
    var selectedRecipeMenuCategory by remember { mutableStateOf("Semua") }
    val visibleMenus = remember(menus, selectedRecipeMenuCategory) {
        if (selectedRecipeMenuCategory == "Semua") menus
        else menus.filter { it.categoryName.equals(selectedRecipeMenuCategory, ignoreCase = true) }
    }
    val canManageIngredients = role == "admin"
    val canReceiveStock = role == "admin" || role == "supervisor"
    val canProduceSemiFinished = role == "admin" || role == "supervisor" || role == "chef"
    val canViewReports = role == "admin" || role == "supervisor"
    val activeIngredientsCount = remember(ingredients) { ingredients.count { it.isActive != 0 } }
    val lowIngredientsCount = remember(ingredients) {
        ingredients.count {
            val cur = it.currentStock?.toDoubleOrNull() ?: 0.0
            val min = it.minimumStock?.toDoubleOrNull() ?: 0.0
            it.isActive != 0 && cur <= min
        }
    }
    val semiFinishedCount = remember(ingredients) { ingredients.count { it.ingredientType == "semi_finished" } }
    val filteredIngredients = remember(ingredients, ingredientSearch) {
        ingredients.filter {
            ingredientSearch.isBlank() || it.name.contains(ingredientSearch, ignoreCase = true) || (it.categoryName?.contains(ingredientSearch, ignoreCase = true) == true)
        }
    }
    val warehouseItemsById = remember(warehouseItems) { warehouseItems.associateBy { it.id } }
    val latestMovementByWarehouseId = remember(warehouseMovements) {
        val map = HashMap<Long, WarehouseMovementDto>()
        for (m in warehouseMovements) {
            if (!map.containsKey(m.warehouseItemId)) map[m.warehouseItemId] = m
        }
        map
    }
    val prepRecipesBySemiId = remember(preparationRecipes) { preparationRecipes.groupBy { it.semiFinishedIngredientId } }
    val activeRawIngredients = remember(ingredients) { ingredients.filter { it.isActive != 0 && it.ingredientType == "raw_material" } }
    LaunchedEffect(focusTrigger, requestedSubTab, focusIngredientId) {
        if (focusTrigger > 0) {
            if (!requestedSubTab.isNullOrBlank()) {
                subTab = requestedSubTab
            }
            if (requestedSubTab == "Resep Menu") {
                selectedRecipeMenuCategory = "Semua"
                runCatching { listState.animateScrollToItem(1) }
            } else if (focusIngredientId != null) {
                ingredientSearch = ""
                expandedIngredientId = focusIngredientId
                val idx = ingredients.indexOfFirst { it.id == focusIngredientId }
                if (idx >= 0) {
                    val baseOffset = if (canManageIngredients) 3 else 2
                    runCatching { listState.animateScrollToItem(baseOffset + idx) }
                }
            }
        }
    }
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().padding(horizontal = 15.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Column {
                Text("Bahan Baku & Resep", fontSize = 23.sp, fontWeight = FontWeight.Bold, fontFamily = CoffeeDisplayFont, color = p.ink)
                Text("Kelola persediaan siap pakai, produksi setengah jadi, dan resep menu.", color = p.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp, bottom = 10.dp))
                Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Card(Modifier.weight(1f), shape = InputShape, border = BorderStroke(1.dp, p.successText.copy(alpha = 0.4f)), colors = CardDefaults.cardColors(containerColor = p.card)) {
                        Column(Modifier.padding(10.dp)) {
                            Text("$activeIngredientsCount", color = p.successText, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            Text("Bahan Aktif", color = p.muted, fontSize = 10.sp)
                        }
                    }
                    Card(Modifier.weight(1f), shape = InputShape, border = BorderStroke(1.dp, p.warningText.copy(alpha = 0.4f)), colors = CardDefaults.cardColors(containerColor = p.card)) {
                        Column(Modifier.padding(10.dp)) {
                            Text("$lowIngredientsCount", color = p.warningText, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            Text("Stok Kritis", color = p.muted, fontSize = 10.sp)
                        }
                    }
                    Card(Modifier.weight(1f), shape = InputShape, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = CoffeeDark)) {
                        Column(Modifier.padding(10.dp)) {
                            Text("$semiFinishedCount", color = CoffeePeach, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            Text("Setengah Jadi", color = CoffeeCaramel, fontSize = 10.sp)
                        }
                    }
                }
                if (canViewReports) {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf("Persediaan", "Resep Menu", "Laporan").forEach { tab ->
                            FilterChip(
                                selected = subTab == tab,
                                onClick = { subTab = tab },
                                label = { Text(tab, fontSize = 12.sp, fontWeight = if (subTab == tab) FontWeight.Bold else FontWeight.Medium) },
                                colors = p.chipColors()
                            )
                        }
                    }
                }
            }
        }

        if (subTab == "Persediaan" || !canViewReports) {
            if (canManageIngredients) {
                item {
                    OutlinedButton(
                        onClick = { showLinkWarehouseCard = !showLinkWarehouseCard },
                        modifier = Modifier.fillMaxWidth(),
                        shape = ButtonShape,
                        border = BorderStroke(1.dp, p.accent.copy(alpha = 0.7f))
                    ) {
                        Text(if (showLinkWarehouseCard) "▲ Tutup Ambil Bahan dari Gudang" else "+ Ambil Bahan Baru dari Gudang", color = p.accent, fontWeight = FontWeight.Bold)
                    }
                }
                if (showLinkWarehouseCard) {
                    item {
                        Card(Modifier.fillMaxWidth(), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                            Column(Modifier.fillMaxWidth().padding(13.dp)) {
                                Text("Ambil bahan dari Gudang", color = p.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Pilih barang gudang yang akan dipakai dalam resep. Nama, satuan, stok, dan HPP mengikuti data Gudang.", color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
                                Field("Cari barang gudang", warehouseSearchText, { warehouseSearchText = it })
                                val matchingWarehouseItems = warehouseItems.filter { it.name.contains(warehouseSearchText, ignoreCase = true) }
                                if (matchingWarehouseItems.isEmpty()) EmptyCard("Barang belum ada di Gudang. Tambahkan dulu melalui menu Gudang Stok.")
                                else Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    matchingWarehouseItems.forEach { item ->
                                        FilterChip(selected = pickedWarehouseItemId == item.id, onClick = { pickedWarehouseItemId = item.id }, label = { Text(item.name, fontSize = 11.sp) }, colors = p.chipColors())
                                    }
                                }
                                val pickedWarehouseItem = matchingWarehouseItems.firstOrNull { it.id == pickedWarehouseItemId }
                                if (pickedWarehouseItem != null) {
                                    Text("Stok Gudang: ${formatQuantityDisplay(pickedWarehouseItem.currentStock)} ${pickedWarehouseItem.baseUnit} · HPP: ${rupiah(pickedWarehouseItem.unitCost.toDoubleOrNull()?.toLong() ?: 0L)} per ${pickedWarehouseItem.baseUnit}", color = p.inkSecondary, fontSize = 11.sp)
                                    Text("Minimum ${formatQuantityDisplay(pickedWarehouseItem.minimumStock)} ${pickedWarehouseItem.baseUnit} · kritis ${formatQuantityDisplay(pickedWarehouseItem.criticalStock)} ${pickedWarehouseItem.baseUnit}", color = p.muted, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp))
                                }
                                Text("Area penyimpanan bahan siap pakai", fontSize = 11.sp, color = p.muted, modifier = Modifier.padding(top = 7.dp))
                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    ingredientCategories.forEach { category -> FilterChip(selected = selectedIngredientCategoryId == category.id, onClick = { onIngredientCategory(category.id) }, label = { Text(category.name, fontSize = 10.sp) }, colors = p.chipColors()) }
                                }
                                Button(onClick = { pickedWarehouseItem?.let { onLinkWarehouseItem(it.id) } }, enabled = !busy && pickedWarehouseItem != null, modifier = Modifier.fillMaxWidth().padding(top = 7.dp), shape = ButtonShape, colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)) { Text("Tambahkan bahan terpilih", fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = ingredientSearch,
                    onValueChange = { ingredientSearch = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Cari bahan baku / kategori...") },
                    shape = InputShape,
                    colors = p.textFieldColors()
                )
            }
            if (filteredIngredients.isEmpty()) item { EmptyCard("Belum ada persediaan yang cocok.") }
            items(filteredIngredients, key = { it.id }) { ingredient ->
                val isExpanded = expandedIngredientId == ingredient.id
                val warehouseItem = ingredient.warehouseItemId?.let { warehouseItemsById[it] }
                val hasActions = (canReceiveStock && warehouseItem != null) || ingredient.ingredientType == "semi_finished" || (canManageIngredients && ingredient.warehouseItemId == null)
                Card(Modifier.fillMaxWidth(), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                    Column(Modifier.fillMaxWidth().padding(13.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(ingredient.name, color = p.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${if (ingredient.ingredientType == "semi_finished") "Setengah jadi" else "Bahan mentah"} · ${ingredient.categoryName ?: "Umum"} · Siap pakai ${formatQuantityDisplay(ingredient.currentStock)} ${ingredient.unit}", color = p.inkSecondary, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                                Text("Gudang ${formatQuantityDisplay(ingredient.warehouseStock ?: "0")} ${ingredient.warehouseUnit ?: ingredient.unit} · HPP ${rupiah((ingredient.warehouseUnitCost ?: ingredient.unitCost)?.toDoubleOrNull()?.toLong() ?: 0L)}/${ingredient.unit}", color = p.muted, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp))
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(Modifier.background(if (ingredient.isActive != 0) p.successBg else p.cardAlt, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                    Text(if (ingredient.isActive != 0) "AKTIF" else "NONAKTIF", color = if (ingredient.isActive != 0) p.successText else p.muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                                if (hasActions) {
                                    TextButton(onClick = { expandedIngredientId = if (isExpanded) null else ingredient.id }, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                                        Text(if (isExpanded) "Tutup ▲" else "Aksi ▾", fontSize = 11.sp, color = p.accent, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        if (isExpanded) {
                            if (canManageIngredients && ingredient.warehouseItemId == null) OutlinedButton(onClick = { editingIngredient = ingredient }, enabled = !busy, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), shape = ButtonShape) { Text("Edit master bahan", color = p.ink) }
                            if (canReceiveStock && warehouseItem != null) {
                                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = p.divider)
                                Text("Ambil Stok dari Gudang", color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Gudang besar → persediaan bar/dapur", color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(p.cardHighlight)
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = "Stok gudang ${formatQuantityDisplay(warehouseItem.currentStock)} ${warehouseItem.baseUnit} · HPP ${rupiah(warehouseItem.unitCost.toDoubleOrNull()?.toLong() ?: 0L)}/${warehouseItem.baseUnit}",
                                        color = p.inkSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                val unitOptions = withdrawalUnitOptions(warehouseItem.baseUnit, warehouseItem.packageSize?.toDoubleOrNull())
                                val selectedUnit = withdrawalUnits[ingredient.id] ?: ingredient.unit
                                val quantity = withdrawalInputs[ingredient.id]?.toDoubleOrNull() ?: 0.0
                                val factor = withdrawalToBaseFactor(warehouseItem.baseUnit, selectedUnit, warehouseItem.packageSize?.toDoubleOrNull())
                                val addedBaseQty = if (factor != null) quantity * factor else 0.0
                                val total = addedBaseQty * (warehouseItem.unitCost.toDoubleOrNull() ?: 0.0)
                                val whStockNow = warehouseItem.currentStock.toDoubleOrNull() ?: 0.0
                                val barStockNow = ingredient.currentStock?.toDoubleOrNull() ?: 0.0
                                val remWh = (whStockNow - addedBaseQty).coerceAtLeast(0.0)
                                val newBar = barStockNow + addedBaseQty

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                                    Box(Modifier.weight(1f)) { QuantityField("JUMLAH DIAMBIL", withdrawalInputs[ingredient.id].orEmpty(), { onWithdrawalQuantity(ingredient.id, it) }) }
                                    unitOptions.forEach { option ->
                                        val isUnitSelected = selectedUnit.equals(option, ignoreCase = true)
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 4.dp)
                                                .height(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (isUnitSelected) p.accent else p.cardAlt)
                                                .border(1.dp, if (isUnitSelected) p.accent else p.inputBorder, RoundedCornerShape(12.dp))
                                                .clickable { onWithdrawalUnit(ingredient.id, option) }
                                                .padding(horizontal = 12.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = option.lowercase(),
                                                color = if (isUnitSelected) p.ctaText else p.inkSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = if (isUnitSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(p.successBg)
                                        .padding(12.dp)
                                ) {
                                    Text("Setelah diambil", color = p.successText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "Gudang ${formatQuantityDisplay(remWh.toString())} ${warehouseItem.baseUnit} · Bar ${formatQuantityDisplay(newBar.toString())} ${warehouseItem.baseUnit} (Nilai ${rupiah(total.toLong())})",
                                        color = p.ink,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                                Button(
                                    onClick = { onWithdraw(ingredient) },
                                    enabled = !busy && quantity > 0 && factor != null,
                                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(46.dp),
                                    shape = ButtonShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
                                ) {
                                    Text("Konfirmasi Ambil Stok", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                latestMovementByWarehouseId[warehouseItem.id]?.let { movement ->
                                    Text("Terakhir diambil ${formatQuantityDisplay(movement.enteredQuantity)} ${movement.enteredUnit} · ${rupiah(movement.totalCost.toDoubleOrNull()?.toLong() ?: 0L)} · ${movement.occurredAt}", color = p.muted, fontSize = 9.sp, modifier = Modifier.padding(top = 4.dp))
                                }
                            }
                            if (ingredient.ingredientType == "semi_finished") {
                                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = p.divider)
                                val prepLines = prepRecipesBySemiId[ingredient.id].orEmpty()
                                Text("Resep produksi · status ${ingredient.preparationRecipeStatus ?: "pending"}", color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Takaran komponen untuk setiap 1 ${ingredient.unit} hasil.", color = p.muted, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp, bottom = 4.dp))
                                if (role == "admin") activeRawIngredients.forEach { raw ->
                                    Field("${raw.name} (${raw.unit}) / 1 ${ingredient.unit}", preparationRecipeInputs[ingredient.id]?.get(raw.id).orEmpty(), { onPreparationRecipeQuantity(ingredient.id, raw.id, it) })
                                }
                                if (role != "admin") prepLines.forEach { line -> Text("${line.ingredientName}: ${line.quantityPerUnit} ${line.unit} / 1 ${ingredient.unit}", color = p.muted, fontSize = 10.sp) }
                                if (role == "admin") Button(onClick = { onSavePreparationRecipe(ingredient.id) }, enabled = !busy, modifier = Modifier.fillMaxWidth().padding(top = 5.dp), shape = ButtonShape, colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)) { Text("Simpan resep produksi", fontWeight = FontWeight.Bold) }
                                if (role == "admin" || role == "supervisor") OutlinedButton(onClick = { onValidatePreparationRecipe(ingredient.id) }, enabled = !busy && prepLines.isNotEmpty() && ingredient.preparationRecipeStatus != "validated", modifier = Modifier.fillMaxWidth().padding(top = 4.dp), shape = ButtonShape) { Text("✓ Validasi resep produksi", color = p.successText) }
                                Text("Produksi barang setengah jadi", color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 7.dp))
                                Field("Jumlah hasil (${ingredient.unit})", productionQuantityInputs[ingredient.id].orEmpty(), { onProductionQuantity(ingredient.id, it) })
                                Field("Catatan batch produksi", productionNotes[ingredient.id].orEmpty(), { onProductionNote(ingredient.id, it) })
                                if (canProduceSemiFinished) Button(onClick = { onProduce(ingredient) }, enabled = !busy && ingredient.preparationRecipeStatus == "validated", modifier = Modifier.fillMaxWidth(), shape = ButtonShape, colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)) { Text("Catat produksi & potong bahan mentah", fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
            }
        }

        if (subTab == "Laporan" && canViewReports) {
            item {
                val activeIngs = remember(ingredients) { ingredients.filter { it.isActive != 0 } }
                val totalStockValue = remember(reportRows, activeIngs) {
                    val fromReport = reportRows.sumOf { it.estimatedValue.toLong() }
                    if (fromReport > 0L) fromReport else activeIngs.sumOf { ing ->
                        val qty = ing.currentStock?.toDoubleOrNull() ?: 0.0
                        val cost = (ing.warehouseUnitCost ?: ing.unitCost)?.toDoubleOrNull() ?: 0.0
                        (qty * cost).toLong()
                    }
                }
                val consumedValue = remember(reportRows) {
                    reportRows.sumOf { row ->
                        val c = row.consumed.toString().toDoubleOrNull() ?: 0.0
                        val curr = row.currentStock.toString().toDoubleOrNull() ?: 1.0
                        val unitVal = if (curr > 0.0) row.estimatedValue / curr else 0.0
                        (c * unitVal).toLong()
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Laporan Stok & Snapshot", fontWeight = FontWeight.Bold, color = p.ink, fontSize = 20.sp, fontFamily = CoffeeDisplayFont)
                    Card(Modifier.fillMaxWidth(), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = reportSummary ?: "Periode aktif · ${activeIngs.size} bahan terdaftar",
                                color = p.ink,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = onLoadInventoryReport,
                                enabled = !busy,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Muat", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }

                    // Stock Value Card (Frame 3186)
                    Card(Modifier.fillMaxWidth(), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("NILAI STOK AKHIR", color = p.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(rupiah(totalStockValue), color = p.ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                            Text("${activeIngs.size} bahan aktif · ${ingredientCategories.size.coerceAtLeast(1)} kategori", color = p.muted, fontSize = 11.sp)
                        }
                    }

                    // 3 Metric cards in a row: Pemakaian, Terbuang, Penyesuaian
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Card(Modifier.weight(1f), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("Pemakaian", color = p.muted, fontSize = 10.sp)
                                Text(rupiah(consumedValue), color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Resep terjual", color = p.muted, fontSize = 10.sp)
                            }
                        }
                        Card(Modifier.weight(1f), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("Terbuang", color = p.muted, fontSize = 10.sp)
                                Text(rupiah(0L), color = p.dangerText, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Waste & rusak", color = p.muted, fontSize = 10.sp)
                            }
                        }
                        Card(Modifier.weight(1f), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("Penyesuaian", color = p.muted, fontSize = 10.sp)
                                Text(rupiah(0L), color = p.warningText, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Hasil opname", color = p.muted, fontSize = 10.sp)
                            }
                        }
                    }

                    if (reportSnapshots.isNotEmpty()) {
                        Text("Snapshot tersimpan", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = p.ink, modifier = Modifier.padding(top = 4.dp))
                        reportSnapshots.take(4).forEach { snapshot ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !busy) { onOpenSnapshot(snapshot.id) },
                                shape = CardShapeMedium,
                                border = p.cardBorderStroke(),
                                colors = CardDefaults.cardColors(containerColor = p.card)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(snapshot.reportNumber, color = p.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("${snapshot.periodStart}–${snapshot.periodEnd} · ${snapshot.itemCount} bahan", color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                                    }
                                    Text("Lihat", color = p.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onSaveInventorySnapshot,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = ButtonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
                    ) {
                        Text("Simpan Snapshot Baru", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
            items(reportRows, key = { "rep_${it.name}_${it.unit}" }) { row ->
                Card(Modifier.fillMaxWidth(), shape = InputShape, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.cardAlt)) {
                    Column(Modifier.padding(10.dp)) {
                        Text("${row.name} · ${row.stockStatus ?: "status tidak diketahui"}", color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Text("Stok ${row.currentStock} ${row.unit} · bertambah ${row.stockIn} · berkurang ${row.consumed} · nilai indikatif ${rupiah(row.estimatedValue.toLong())}", color = p.muted, fontSize = 10.sp)
                    }
                }
            }
            if (ingredientProductions.isNotEmpty()) {
                item { Text("Produksi setengah jadi terbaru", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.ink, modifier = Modifier.padding(top = 6.dp)) }
                items(ingredientProductions.take(5), key = { "prod_${it.id}" }) { batch ->
                    Card(Modifier.fillMaxWidth(), shape = InputShape, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.cardHighlight)) {
                        Column(Modifier.padding(10.dp)) {
                            Text("${batch.batchNumber} · ${batch.ingredientName} ${batch.quantityProduced} ${batch.unit} · HPP ${rupiah(batch.totalCost.toLong())}", color = p.ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            batch.items.forEach { detail -> Text("${detail.ingredientName}: ${detail.quantityUsed} ${detail.unit} × ${rupiah(detail.unitCost.toLong())}", color = p.muted, fontSize = 10.sp) }
                        }
                    }
                }
            }
            if (recentPurchases.isNotEmpty()) {
                item { Text("Pembelian stok terbaru", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.ink, modifier = Modifier.padding(top = 6.dp)) }
                items(recentPurchases.take(5), key = { "pur_${it.id}" }) { purchase ->
                    Card(Modifier.fillMaxWidth(), shape = InputShape, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                        Column(Modifier.padding(10.dp)) {
                            Text("${purchase.purchaseNumber} · ${rupiah(purchase.totalCost.toLong())}", color = p.ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            purchase.items.forEach { line -> Text("${line.ingredientName}: ${line.quantityReceived} ${line.unit} × ${rupiah(line.unitCost.toLong())}", color = p.muted, fontSize = 10.sp) }
                        }
                    }
                }
            }
        }

        if (subTab == "Resep Menu" && canViewReports) {
            item {
                Column {
                    Text("Susun bahan resep per menu", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = p.ink)
                    Text("Pilih kategori & menu, lalu atur hanya bahan yang dibutuhkan untuk 1 porsi menu tersebut.", color = p.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                    if (menuCategories.size > 2) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            menuCategories.forEach { cat ->
                                val isCatSelected = selectedRecipeMenuCategory == cat
                                FilterChip(
                                    selected = isCatSelected,
                                    onClick = {
                                        selectedRecipeMenuCategory = cat
                                        val menusInCat = if (cat == "Semua") menus else menus.filter { it.categoryName.equals(cat, ignoreCase = true) }
                                        if (menusInCat.none { it.id == selectedMenuId }) {
                                            menusInCat.firstOrNull()?.let { onSelectMenu(it.id) }
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = menuCategoryIcon(cat),
                                            contentDescription = null,
                                            tint = if (isCatSelected) p.ctaText else p.accent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    },
                                    label = { Text(cat, fontSize = 11.sp, fontWeight = if (isCatSelected) FontWeight.Bold else FontWeight.Medium) },
                                    colors = p.chipColors()
                                )
                            }
                        }
                    }
                    Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        visibleMenus.forEach { menu ->
                            FilterChip(
                                selected = selectedMenuId == menu.id,
                                onClick = { onSelectMenu(menu.id) },
                                label = { Text(menu.name, fontSize = 11.sp, fontWeight = if (selectedMenuId == menu.id) FontWeight.Bold else FontWeight.Medium) },
                                colors = p.chipColors()
                            )
                        }
                    }
                }
            }
            val selectedMenu = visibleMenus.firstOrNull { it.id == selectedMenuId } ?: menus.firstOrNull { it.id == selectedMenuId }
            if (selectedMenu == null) {
                item { EmptyCard("Tambahkan menu terlebih dahulu sebelum menyiapkan resep.") }
            } else {
                item {
                    Card(Modifier.fillMaxWidth(), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            val currentRecipe = recipes.filter { it.menuItemId == selectedMenu.id }
                            val activeIngredients = ingredients.filter { it.isActive != 0 }
                            val recipeLines = activeIngredients.mapNotNull { ingredient ->
                                val quantity = recipeQuantities[ingredient.id]?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
                                if (quantity <= 0) null else ingredient to quantity
                            }
                            val recipeIngredientIds = recipeLines.map { it.first.id }.toSet()
                            val recipeCost = recipeLines.sumOf { (ingredient, quantity) ->
                                ((ingredient.warehouseUnitCost ?: ingredient.unitCost)?.replace(',', '.')?.toDoubleOrNull() ?: 0.0) * quantity
                            }
                            val savedRecipeQuantities = currentRecipe.associate { line ->
                                line.ingredientId to (line.quantityPerServing?.replace(',', '.')?.toDoubleOrNull() ?: 0.0)
                            }
                            val draftChanged = recipeLines.size != currentRecipe.size || recipeLines.any { (ingredient, quantity) ->
                                savedRecipeQuantities[ingredient.id] != quantity
                            }
                            val costsVerified = recipeLines.all { (ingredient, _) -> !ingredient.costVerifiedAt.isNullOrBlank() || ingredient.warehouseItemId != null }
                            val menuGroup = menuRecipeGroup(selectedMenu)
                            val menuGroupLabel = selectedMenu.categoryName?.takeIf { it.isNotBlank() } ?: menuRecipeGroupLabel(menuGroup)

                            var editingRecipeIngredientId by remember(selectedMenu.id) { mutableStateOf<Long?>(null) }
                            var editingRecipeQuantity by remember(selectedMenu.id) { mutableStateOf("") }
                            var showAddIngredientPanel by remember(selectedMenu.id) { mutableStateOf(recipeLines.isEmpty()) }
                            var ingredientScope by remember(selectedMenu.id) { mutableStateOf("suggested") }
                            var addIngredientSearch by remember(selectedMenu.id) { mutableStateOf("") }
                            var pickedNewIngredientId by remember(selectedMenu.id) { mutableStateOf<Long?>(null) }
                            var pickedNewQuantity by remember(selectedMenu.id) { mutableStateOf("") }

                            val statusBadgeText = when {
                                recipeLines.isEmpty() -> "BELUM ADA RESEP"
                                draftChanged -> "BELUM DISIMPAN"
                                selectedMenu.recipeStatus == "validated" -> "TERVALIDASI"
                                else -> (selectedMenu.recipeStatus ?: "PENDING").uppercase()
                            }
                            val statusBadgeBg = when {
                                recipeLines.isEmpty() -> p.dangerBg
                                draftChanged -> p.warningBg
                                selectedMenu.recipeStatus == "validated" -> p.successBg
                                else -> p.warningBg
                            }
                            val statusBadgeFg = when {
                                recipeLines.isEmpty() -> p.dangerText
                                draftChanged -> p.warningText
                                selectedMenu.recipeStatus == "validated" -> p.successText
                                else -> p.warningText
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(selectedMenu.name, color = p.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        "$menuGroupLabel · ${recipeLines.size} bahan · Stok jual ${selectedMenu.stock ?: 0} porsi",
                                        color = p.muted,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                                Box(
                                    Modifier
                                        .background(statusBadgeBg, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(statusBadgeText, color = statusBadgeFg, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            HorizontalDivider(Modifier.padding(vertical = 10.dp), color = p.divider)

                            // BAGIAN ATAS: Hanya tampilkan bahan yang diperlukan untuk 1 porsi menu terpilih
                            Text(
                                "Resep untuk 1 porsi ${selectedMenu.name}",
                                color = p.ink,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Hanya menampilkan bahan khusus untuk membuat 1 ${selectedMenu.name}.",
                                color = p.muted,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                            )

                            if (recipeLines.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(p.cardAlt, InputShape)
                                        .border(1.dp, p.cardBorder, InputShape)
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        "Belum ada bahan untuk 1 porsi ${selectedMenu.name}. Pilih bahan kategori $menuGroupLabel di bawah untuk menyusun resep.",
                                        color = p.muted,
                                        fontSize = 12.sp
                                    )
                                }
                            } else {
                                recipeLines.forEach { (ingredient, quantity) ->
                                    val unitPrice = (ingredient.warehouseUnitCost ?: ingredient.unitCost)?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
                                    val lineCost = quantity * unitPrice
                                    val isEditingThis = editingRecipeIngredientId == ingredient.id
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .background(if (isEditingThis) p.cardHighlight else p.cardAlt, InputShape)
                                            .border(1.dp, if (isEditingThis) p.accent.copy(alpha = 0.6f) else p.cardBorder, InputShape)
                                            .padding(horizontal = 11.dp, vertical = 9.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                            Column(Modifier.weight(1f)) {
                                                Text(ingredient.name, color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text(
                                                    "${formatQuantityDisplay(quantity.toString())} ${ingredient.unit} × ${rupiah(unitPrice.toLong())} = ${rupiah(lineCost.toLong())}",
                                                    color = p.inkSecondary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    modifier = Modifier.padding(top = 2.dp)
                                                )
                                                Text(
                                                    "Siap pakai: ${formatQuantityDisplay(ingredient.currentStock)} ${ingredient.unit}",
                                                    color = p.muted,
                                                    fontSize = 10.sp,
                                                    modifier = Modifier.padding(top = 1.dp)
                                                )
                                            }
                                            if (role == "admin") {
                                                TextButton(
                                                    onClick = {
                                                        if (isEditingThis) {
                                                            editingRecipeIngredientId = null
                                                            editingRecipeQuantity = ""
                                                        } else {
                                                            editingRecipeIngredientId = ingredient.id
                                                            editingRecipeQuantity = formatQuantityDisplay(quantity.toString())
                                                        }
                                                    },
                                                    enabled = !busy,
                                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                                ) {
                                                    Text(if (isEditingThis) "Batal" else "Ubah", color = p.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                                TextButton(
                                                    onClick = {
                                                        if (isEditingThis) editingRecipeIngredientId = null
                                                        onRecipeQuantity(ingredient.id, "")
                                                    },
                                                    enabled = !busy,
                                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                                ) {
                                                    Text("Hapus", color = p.dangerText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                        }
                                        if (role == "admin" && isEditingThis) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                            ) {
                                                OutlinedTextField(
                                                    value = editingRecipeQuantity,
                                                    onValueChange = { editingRecipeQuantity = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                                                    modifier = Modifier.weight(1f),
                                                    singleLine = true,
                                                    label = { Text("Takaran / 1 porsi (${ingredient.unit})") },
                                                    shape = InputShape,
                                                    colors = p.textFieldColors()
                                                )
                                                Button(
                                                    onClick = {
                                                        val amount = editingRecipeQuantity.replace(',', '.').toDoubleOrNull()
                                                        if (amount != null && amount > 0) {
                                                            onRecipeQuantity(ingredient.id, amount.toString())
                                                            editingRecipeIngredientId = null
                                                            editingRecipeQuantity = ""
                                                        }
                                                    },
                                                    enabled = !busy && (editingRecipeQuantity.replace(',', '.').toDoubleOrNull() ?: 0.0) > 0,
                                                    modifier = Modifier.height(50.dp).padding(top = 4.dp),
                                                    shape = ButtonShape,
                                                    colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
                                                ) {
                                                    Text("Simpan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(8.dp))
                                val salePrice = selectedMenu.salePriceRupiah()
                                val marginPerServing = salePrice - recipeCost.toLong()
                                val marginPct = if (salePrice > 0) ((marginPerServing.toDouble() / salePrice.toDouble()) * 100.0).toInt() else 0
                                val unverifiedCount = recipeLines.count { (ing, _) -> ing.costVerifiedAt.isNullOrBlank() && ing.warehouseItemId == null }

                                // Margin Card sesuai Frame 3264 (Admin - 15 Editor Resep & HPP)
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    border = p.cardBorderStroke(),
                                    colors = CardDefaults.cardColors(containerColor = p.cardAlt)
                                ) {
                                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Column {
                                                Text(
                                                    text = if (costsVerified) "HPP PER CUP" else "ESTIMASI HPP PER CUP",
                                                    color = p.accent,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = rupiah(recipeCost.toLong()),
                                                    color = p.ink,
                                                    fontSize = 22.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(top = 2.dp)
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("Margin kotor", color = p.muted, fontSize = 11.sp)
                                                Text(
                                                    text = "$marginPct%",
                                                    color = if (marginPerServing >= 0) p.successText else p.dangerText,
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(top = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Laba ${rupiah(marginPerServing)} / cup · Harga jual ${rupiah(salePrice)}",
                                            color = p.muted,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(top = 6.dp)
                                        )
                                    }
                                }

                                if (unverifiedCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(p.warningBg)
                                            .padding(horizontal = 12.dp, vertical = 9.dp)
                                    ) {
                                        Text(
                                            text = "$unverifiedCount bahan belum verifikasi harga · cek mutasi pembelian",
                                            color = p.warningText,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // BAGIAN TAMBAH BAHAN: Terpisah & terfilter otomatis sesuai kategori menu
                            if (role == "admin") {
                                Spacer(Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = { showAddIngredientPanel = !showAddIngredientPanel },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = ButtonShape,
                                    border = BorderStroke(1.dp, p.accent.copy(alpha = 0.65f))
                                ) {
                                    Text(
                                        if (showAddIngredientPanel) "▲ Tutup Pilihan Bahan Tambahan" else "+ Tambah Bahan untuk ${selectedMenu.name}",
                                        color = p.accent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (showAddIngredientPanel) {
                                    val availableNotInRecipe = activeIngredients.filter { it.id !in recipeIngredientIds }
                                    val suggestedIngredients = availableNotInRecipe.filter { isIngredientSuggestedForMenu(it, selectedMenu) }
                                    val candidatePool = if (ingredientScope == "suggested") suggestedIngredients else availableNotInRecipe
                                    val displayedCandidates = candidatePool.filter {
                                        addIngredientSearch.isBlank() ||
                                            it.name.contains(addIngredientSearch, ignoreCase = true) ||
                                            (it.categoryName?.contains(addIngredientSearch, ignoreCase = true) == true)
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp)
                                            .background(p.cardAlt, InputShape)
                                            .border(1.dp, p.cardBorder, InputShape)
                                            .padding(11.dp)
                                    ) {
                                        Text(
                                            "Tambah bahan ke resep ${selectedMenu.name}",
                                            color = p.ink,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row(
                                            Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState())
                                                .padding(top = 6.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            FilterChip(
                                                selected = ingredientScope == "suggested",
                                                onClick = {
                                                    ingredientScope = "suggested"
                                                    pickedNewIngredientId = null
                                                    pickedNewQuantity = ""
                                                },
                                                label = { Text("Bahan $menuGroupLabel (${suggestedIngredients.size})", fontSize = 11.sp) },
                                                colors = p.chipColors()
                                            )
                                            FilterChip(
                                                selected = ingredientScope == "all",
                                                onClick = {
                                                    ingredientScope = "all"
                                                    pickedNewIngredientId = null
                                                    pickedNewQuantity = ""
                                                },
                                                label = { Text("Semua Persediaan (${availableNotInRecipe.size})", fontSize = 11.sp) },
                                                colors = p.chipColors()
                                            )
                                        }
                                        OutlinedTextField(
                                            value = addIngredientSearch,
                                            onValueChange = { addIngredientSearch = it },
                                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                            singleLine = true,
                                            placeholder = { Text("Cari bahan $menuGroupLabel...", fontSize = 12.sp) },
                                            shape = InputShape,
                                            colors = p.textFieldColors()
                                        )
                                        if (activeIngredients.isEmpty()) {
                                            Text("Tambahkan bahan di tab Persediaan terlebih dahulu.", color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                                        } else if (displayedCandidates.isEmpty()) {
                                            Text(
                                                if (ingredientScope == "suggested") "Semua bahan $menuGroupLabel sudah ada di resep atau tidak ditemukan. Coba pindah ke tab 'Semua Persediaan'."
                                                else "Tidak ada bahan tambahan yang cocok dengan pencarian.",
                                                color = p.muted,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(top = 8.dp)
                                            )
                                        } else {
                                            Row(
                                                Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState())
                                                    .padding(vertical = 7.dp),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                displayedCandidates.forEach { ingredient ->
                                                    FilterChip(
                                                        selected = pickedNewIngredientId == ingredient.id,
                                                        onClick = {
                                                            pickedNewIngredientId = ingredient.id
                                                            pickedNewQuantity = ""
                                                        },
                                                        label = { Text("${ingredient.name} · ${ingredient.unit}", fontSize = 11.sp) },
                                                        colors = p.chipColors()
                                                    )
                                                }
                                            }
                                            val pickedIngredient = displayedCandidates.firstOrNull { it.id == pickedNewIngredientId }
                                            if (pickedIngredient != null) {
                                                val pickedUnitCost = (pickedIngredient.warehouseUnitCost ?: pickedIngredient.unitCost)?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
                                                Text(
                                                    "Siap pakai ${formatQuantityDisplay(pickedIngredient.currentStock)} ${pickedIngredient.unit} · HPP ${rupiah(pickedUnitCost.toLong())}/${pickedIngredient.unit}",
                                                    color = p.muted,
                                                    fontSize = 10.sp
                                                )
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                                ) {
                                                    OutlinedTextField(
                                                        value = pickedNewQuantity,
                                                        onValueChange = { pickedNewQuantity = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                                                        modifier = Modifier.weight(1f),
                                                        singleLine = true,
                                                        label = { Text("Takaran / 1 porsi (${pickedIngredient.unit})") },
                                                        shape = InputShape,
                                                        colors = p.textFieldColors()
                                                    )
                                                    val amount = pickedNewQuantity.replace(',', '.').toDoubleOrNull() ?: 0.0
                                                    Text(rupiah((amount * pickedUnitCost).toLong()), color = p.successText, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }
                                                Button(
                                                    onClick = {
                                                        val amount = pickedNewQuantity.replace(',', '.').toDoubleOrNull()
                                                        if (amount != null && amount > 0) {
                                                            onRecipeQuantity(pickedIngredient.id, amount.toString())
                                                            pickedNewIngredientId = null
                                                            pickedNewQuantity = ""
                                                        }
                                                    },
                                                    enabled = !busy && (pickedNewQuantity.replace(',', '.').toDoubleOrNull() ?: 0.0) > 0,
                                                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                                    shape = ButtonShape,
                                                    colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
                                                ) {
                                                    Text("Tambah ${pickedIngredient.name} ke resep", fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (role == "admin") Button(onClick = onSaveRecipe, enabled = !busy && recipeLines.isNotEmpty(), modifier = Modifier.fillMaxWidth().padding(top = 12.dp), shape = ButtonShape, colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)) { Text("Simpan resep menu", fontWeight = FontWeight.Bold) }
                            if (role == "admin" || role == "supervisor") Button(onClick = onValidateRecipe, enabled = !busy && currentRecipe.isNotEmpty() && !draftChanged && selectedMenu.recipeStatus != "validated", modifier = Modifier.fillMaxWidth().padding(top = 6.dp), shape = ButtonShape, colors = ButtonDefaults.buttonColors(containerColor = CoffeeGreen, contentColor = Color.White)) { Text("✓ Validasi resep & update stok jual", fontWeight = FontWeight.Bold) }
                            Text("Menu baru tersedia setelah resep disimpan dan divalidasi.", color = p.muted, fontSize = 10.sp, modifier = Modifier.padding(top = 7.dp))
                        }
                    }
                }
            }
        }
    }
    editingIngredient?.let { ingredient ->
        IngredientEditDialog(
            ingredient = ingredient,
            categories = ingredientCategories,
            busy = busy,
            onDismiss = { editingIngredient = null },
            onSave = { request -> onUpdateIngredient(ingredient, request); editingIngredient = null }
        )
    }
    selectedSnapshot?.let { snapshot ->
        AlertDialog(
            onDismissRequest = onDismissSnapshot,
            title = { Text("Snapshot ${snapshot.reportNumber}") },
            text = {
                Column(Modifier.height(420.dp).verticalScroll(rememberScrollState())) {
                    Text("Periode ${snapshot.periodStart}–${snapshot.periodEnd}", fontSize = 12.sp, color = p.muted)
                    snapshot.details.forEach { detail ->
                        Text("${detail.ingredientName} · sistem ${detail.systemStock} ${detail.unit}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = p.ink, modifier = Modifier.padding(top = 10.dp))
                        Text("Bertambah ${detail.stockIn} · berkurang ${detail.consumed} · fisik ${detail.physicalStock ?: "belum dihitung"} · selisih ${detail.difference ?: "—"}", fontSize = 10.sp, color = p.muted)
                        Text("HPP satuan ${rupiah(detail.unitCost.toLong())}", fontSize = 10.sp, color = p.muted)
                    }
                    if (snapshot.details.isEmpty()) Text("Snapshot ini tidak memiliki detail bahan.", fontSize = 12.sp, color = p.muted)
                }
            },
            confirmButton = { TextButton(onClick = onDismissSnapshot) { Text("Tutup") } }
        )
    }
}

@Composable
internal fun IngredientEditDialog(
    ingredient: IngredientDto,
    categories: List<IngredientCategoryDto>,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (IngredientUpdateRequest) -> Unit
) {
    val p = LocalCoffeePalette.current
    var name by remember(ingredient.id) { mutableStateOf(ingredient.name) }
    var unit by remember(ingredient.id) { mutableStateOf(ingredient.unit) }
    var minimum by remember(ingredient.id) { mutableStateOf(ingredient.minimumStock ?: "0") }
    var critical by remember(ingredient.id) { mutableStateOf(ingredient.criticalStock ?: "0") }
    var cost by remember(ingredient.id) { mutableStateOf(ingredient.unitCost ?: "0") }
    var supplier by remember(ingredient.id) { mutableStateOf(ingredient.supplierName.orEmpty()) }
    var categoryId by remember(ingredient.id) { mutableStateOf(ingredient.categoryId) }
    var active by remember(ingredient.id) { mutableStateOf(ingredient.isActive != 0) }
    val minValue = minimum.replace(',', '.').toDoubleOrNull()
    val criticalValue = critical.replace(',', '.').toDoubleOrNull()
    val costValue = parseMoneyInput(cost)
    val canSave = name.isNotBlank() && unit.isNotBlank() && minValue != null && minValue >= 0 && criticalValue != null && criticalValue >= 0 && costValue != null && costValue >= 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit master bahan") },
        text = {
            Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState())) {
                Field("Nama bahan", name, { name = it })
                Field("Satuan", unit, { unit = it })
                Text("Kategori penyimpanan", color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    categories.forEach { category ->
                        FilterChip(selected = categoryId == category.id, onClick = { categoryId = category.id }, label = { Text(category.name, fontSize = 10.sp) }, colors = p.chipColors())
                    }
                }
                Field("Stok minimum", minimum, { minimum = it })
                Field("Stok kritis", critical, { critical = it })
                Field("Harga pokok per satuan (Rp)", cost, { cost = it })
                Field("Pemasok utama (opsional)", supplier, { supplier = it })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Bahan aktif", modifier = Modifier.weight(1f), color = p.ink)
                    Switch(checked = active, onCheckedChange = { active = it })
                }
                if (unit.trim() != ingredient.unit) Text("Perubahan satuan akan menandai resep terkait untuk validasi ulang.", color = p.dangerText, fontSize = 11.sp)
                if (!active && (ingredient.currentStock?.toDoubleOrNull() ?: 0.0) > 0) Text("Bahan dengan stok tersisa tidak dapat dinonaktifkan.", color = p.dangerText, fontSize = 11.sp)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy && canSave,
                onClick = {
                    onSave(IngredientUpdateRequest(
                        name = name.trim(), unit = unit.trim(), minimumStock = minValue!!,
                        unitCost = costValue!!.toDouble(), isActive = active, criticalStock = criticalValue!!,
                        categoryId = categoryId, supplierName = supplier.trim()
                    ))
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Batal") } }
    )
}

@Composable
internal fun StockMovementPage(items: List<IngredientStockMovementDto>) {
    val p = LocalCoffeePalette.current
    var filterType by remember { mutableStateOf("all") }
    val filtered = remember(items, filterType) {
        when (filterType) {
            "opname" -> items.filter { it.movementType.contains("opname", ignoreCase = true) }
            "warehouse" -> items.filter { it.movementType.contains("withdraw", ignoreCase = true) || it.movementType.contains("restock", ignoreCase = true) || it.movementType.contains("stock_in", ignoreCase = true) }
            "production" -> items.filter { it.movementType.contains("produc", ignoreCase = true) }
            "consumption" -> items.filter { it.movementType.contains("consum", ignoreCase = true) }
            else -> items
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 15.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 13.dp)
    ) {
        item {
            Column {
                Text("Riwayat Mutasi Stok", fontSize = 23.sp, fontWeight = FontWeight.Bold, fontFamily = CoffeeDisplayFont, color = p.ink)
                Text("Jejak audit bahan baku, konsumsi resep, pengambilan gudang, dan penyesuaian opname.", fontSize = 12.sp, color = p.muted, modifier = Modifier.padding(top = 2.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = filterType == "all", onClick = { filterType = "all" }, label = { Text("Semua (${items.size})", fontSize = 11.sp) }, colors = p.chipColors())
                    FilterChip(selected = filterType == "opname", onClick = { filterType = "opname" }, label = { Text("Opname", fontSize = 11.sp) }, colors = p.chipColors())
                    FilterChip(selected = filterType == "warehouse", onClick = { filterType = "warehouse" }, label = { Text("Gudang", fontSize = 11.sp) }, colors = p.chipColors())
                    FilterChip(selected = filterType == "production", onClick = { filterType = "production" }, label = { Text("Produksi", fontSize = 11.sp) }, colors = p.chipColors())
                    FilterChip(selected = filterType == "consumption", onClick = { filterType = "consumption" }, label = { Text("Konsumsi", fontSize = 11.sp) }, colors = p.chipColors())
                }
                if (filtered.isEmpty()) EmptyCard("Belum ada riwayat pergerakan stok pada filter ini.")
            }
        }
        items(filtered, key = { it.id }) { movement ->
            val change = movement.changeValue()
            val badgeBg = when {
                change > 0 -> p.successBg
                change < 0 -> p.dangerBg
                else -> p.cardHighlight
            }
            val badgeColor = when {
                change > 0 -> p.successText
                change < 0 -> p.dangerText
                else -> p.accent
            }
            val arrow = when {
                change > 0 -> "↑"
                change < 0 -> "↓"
                else -> "↕"
            }
            Card(Modifier.fillMaxWidth().padding(top = 9.dp), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.Top) {
                    Box(Modifier.size(40.dp).background(badgeBg, CircleShape), contentAlignment = Alignment.Center) { Text(arrow, fontSize = 18.sp, color = badgeColor, fontWeight = FontWeight.Bold) }
                    Column(Modifier.padding(start = 10.dp).weight(1f)) {
                        Text(movement.ingredientName ?: "Bahan baku", fontWeight = FontWeight.Bold, color = p.ink, fontSize = 14.sp)
                        Text("${movement.movementType.uppercase()} · ${if (change > 0) "+" else ""}${formatQuantityDisplay(movement.quantityChange)} ${movement.unit ?: "unit"}", color = badgeColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 3.dp))
                        Text("Stok ${formatQuantityDisplay(movement.stockBefore)} → ${formatQuantityDisplay(movement.stockAfter)} ${movement.unit ?: "unit"}", fontSize = 12.sp, color = p.inkSecondary, modifier = Modifier.padding(top = 4.dp))
                        Text("Oleh: ${movement.staffName ?: "Pengguna tidak tersedia"}", color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                        if (!movement.note.isNullOrBlank()) Text(movement.note, color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
                        if (!movement.createdAt.isNullOrBlank()) Text(movement.createdAt, color = p.muted, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
internal fun WarehouseStockTabContent(
    token: String,
    currentRole: String,
    scope: kotlinx.coroutines.CoroutineScope,
    loading: Boolean,
    warehouseItems: List<WarehouseItemDto>,
    warehouseMovements: List<WarehouseMovementDto>,
    onSetLoading: (Boolean) -> Unit,
    onShowInventoryResult: (String, Boolean) -> Unit,
    onUpdateWarehouseItems: (List<WarehouseItemDto>) -> Unit,
    onUpdateWarehouseMovements: (List<WarehouseMovementDto>) -> Unit
) {
    var warehouseNameInput by remember { mutableStateOf("") }
    var warehouseUnitInput by remember { mutableStateOf("pcs") }
    var warehouseQuantityInput by remember { mutableStateOf("0") }
    var warehouseUnitPriceInput by remember { mutableStateOf("0") }
    var warehousePackageSizeInput by remember { mutableStateOf("") }
    var warehouseMinimumInput by remember { mutableStateOf("0") }
    var warehouseCriticalInput by remember { mutableStateOf("0") }

    if (currentRole in listOf("admin", "supervisor", "chef")) WarehouseStockPage(
        role = currentRole,
        items = warehouseItems,
        movements = warehouseMovements,
        name = warehouseNameInput,
        unit = warehouseUnitInput,
        quantity = warehouseQuantityInput,
        unitPrice = warehouseUnitPriceInput,
        packageSize = warehousePackageSizeInput,
        minimumStock = warehouseMinimumInput,
        criticalStock = warehouseCriticalInput,
        busy = loading,
        onName = { warehouseNameInput = it },
        onUnit = { warehouseUnitInput = it },
        onQuantity = { warehouseQuantityInput = sanitizeQuantity(it) },
        onUnitPrice = { warehouseUnitPriceInput = formatMoneyInput(it) },
        onPackageSize = { warehousePackageSizeInput = sanitizeQuantity(it) },
        onMinimumStock = { warehouseMinimumInput = sanitizeQuantity(it) },
        onCriticalStock = { warehouseCriticalInput = sanitizeQuantity(it) },
        onStockIn = { item, qty, price ->
            scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.addWarehouseStock("Bearer $token", item.id, mapOf("quantity" to qty, "unit_price" to price))
                    onShowInventoryResult(result.message ?: "Stok diperbarui.", !result.success)
                    onUpdateWarehouseItems(ApiClient.service.getWarehouseItems("Bearer $token").data)
                    onUpdateWarehouseMovements(ApiClient.service.getWarehouseMovements("Bearer $token").data)
                } catch (e: Exception) { onShowInventoryResult(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onCreate = {
            val qty = warehouseQuantityInput.toDoubleOrNull() ?: 0.0
            val price = parseMoneyInput(warehouseUnitPriceInput)?.toDouble() ?: 0.0
            val packSize = warehousePackageSizeInput.toDoubleOrNull()
            if (warehouseNameInput.isBlank() || qty <= 0 || price < 0 || (warehouseUnitInput == "dus" && (packSize == null || packSize <= 0))) onShowInventoryResult("Gagal menyimpan: lengkapi nama, jumlah, harga satuan, dan isi per dus bila memilih dus.", true)
            else scope.launch {
                onSetLoading(true)
                try {
                    val response = ApiClient.service.createWarehouseItem("Bearer $token", WarehouseItemCreateRequest(
                        warehouseNameInput.trim(), warehouseUnitInput, qty, price, packSize,
                        warehouseMinimumInput.toDoubleOrNull() ?: 0.0, warehouseCriticalInput.toDoubleOrNull() ?: 0.0
                    ))
                    if (!response.success || response.id == null) throw IllegalStateException(response.message ?: "Server belum mengonfirmasi penyimpanan stok Gudang.")
                    try {
                        val refreshedItems = ApiClient.service.getWarehouseItems("Bearer $token").data
                        if (refreshedItems.none { it.id == response.id }) {
                            throw IllegalStateException("Server belum menampilkan barang yang baru disimpan. Data formulir tetap tersimpan di layar; muat ulang daftar dan coba lagi setelah memeriksa sesi Stock Opname.")
                        } else {
                            onUpdateWarehouseItems(refreshedItems)
                            warehouseNameInput = ""; warehouseUnitInput = "pcs"; warehouseQuantityInput = "0"; warehouseUnitPriceInput = "0"; warehousePackageSizeInput = ""; warehouseMinimumInput = "0"; warehouseCriticalInput = "0"
                            onShowInventoryResult(response.message ?: "Barang Gudang berhasil disimpan.", false)
                            try {
                                onUpdateWarehouseMovements(ApiClient.service.getWarehouseMovements("Bearer $token").data)
                            } catch (refreshError: Exception) {
                                onShowInventoryResult("Barang berhasil disimpan dan sudah masuk daftar. Riwayat belum bisa dimuat: ${apiError(refreshError)}", true)
                            }
                        }
                    } catch (refreshError: Exception) {
                        onShowInventoryResult("Barang tersimpan, tetapi daftar/riwayat belum bisa dimuat: ${apiError(refreshError)}", true)
                    }
                } catch (e: Exception) { onShowInventoryResult("Gagal menyimpan stok Gudang: ${apiError(e)}", true) }
                finally { onSetLoading(false) }
            }
        }
    ) else EmptyCard("Gudang Stok hanya tersedia untuk petugas berwenang.")
}

@Composable
internal fun StockOpnameTabContent(
    token: String,
    currentRole: String,
    currentName: String,
    scope: kotlinx.coroutines.CoroutineScope,
    loading: Boolean,
    opnameApprovalFocusTrigger: Int,
    ingredientOpnameSession: IngredientOpnameSessionDto?,
    ingredientOpnameHistory: List<IngredientOpnameSessionDto>,
    ingredients: List<IngredientDto>,
    ingredientOpnameCounts: Map<Long, String>,
    ingredientOpnameReasons: Map<Long, String>,
    ingredientOpnameNotes: Map<Long, String>,
    onSetLoading: (Boolean) -> Unit,
    onSetMessage: (String, Boolean) -> Unit,
    onUpdateSession: (IngredientOpnameSessionDto?) -> Unit,
    onUpdateHistory: (List<IngredientOpnameSessionDto>) -> Unit,
    onUpdateIngredients: (List<IngredientDto>) -> Unit,
    onUpdateCounts: (Map<Long, String>) -> Unit,
    onUpdateReasons: (Map<Long, String>) -> Unit,
    onUpdateNotes: (Map<Long, String>) -> Unit,
    onIncrementApprovalFocus: () -> Unit,
    onShowLiveOrderAlert: (LiveOrderAlert) -> Unit
) {
    if (currentRole in listOf("admin", "supervisor", "cashier", "waiter", "barista", "chef")) {
        // Auto-isi stok fisik dari angka stok sistem saat sesi counting dibuka agar petugas cukup ubah yang berbeda.
        LaunchedEffect(ingredientOpnameSession?.id, ingredientOpnameSession?.status) {
            val active = ingredientOpnameSession ?: return@LaunchedEffect
            if (active.status != "counting") return@LaunchedEffect
            val nextCounts = ingredientOpnameCounts.toMutableMap()
            var changed = false
            active.details.forEach { d ->
                if (nextCounts[d.id].isNullOrBlank()) {
                    val baseVal = d.physicalStock?.toDoubleOrNull() ?: d.systemStock?.toDoubleOrNull() ?: 0.0
                    nextCounts[d.id] = formatIndonesianNumber(baseVal)
                    changed = true
                }
            }
            if (changed) onUpdateCounts(nextCounts)
        }

        suspend fun syncPendingOpnameDetails(session: IngredientOpnameSessionDto): Boolean {
            for (detail in session.details) {
                val enteredRaw = ingredientOpnameCounts[detail.id]
                val physical = parseIndonesianNumber(enteredRaw)
                    ?: detail.physicalStock?.toDoubleOrNull()
                if (physical == null || physical < 0) {
                    onSetMessage("Masih ada bahan yang belum diisi: ${detail.ingredientName}. Klik 'Samakan Sisa dengan Sistem' atau isi angkanya.", true)
                    return false
                }
                val sys = detail.systemStock?.toDoubleOrNull() ?: 0.0
                val hasVar = kotlin.math.abs(physical - sys) > 0.000001
                val reason = (ingredientOpnameReasons[detail.id] ?: detail.reasonCode).orEmpty().ifBlank {
                    if (hasVar) "other" else null
                }
                val note = ingredientOpnameNotes[detail.id] ?: detail.note
                val savedPhys = detail.physicalStock?.toDoubleOrNull()
                val needSync = savedPhys == null ||
                    kotlin.math.abs(savedPhys - physical) > 0.000001 ||
                    (reason ?: "") != (detail.reasonCode ?: "") ||
                    (note ?: "") != (detail.note ?: "")
                if (needSync) {
                    ApiClient.service.updateIngredientOpnameCount(
                        "Bearer $token",
                        session.id,
                        detail.id,
                        OpnameCountUpdateRequest(physical, reason, note)
                    )
                }
            }
            return true
        }

        StockOpnamePage(
            session = ingredientOpnameSession,
            history = ingredientOpnameHistory,
            ingredients = ingredients,
            role = currentRole,
            counts = ingredientOpnameCounts,
            reasons = ingredientOpnameReasons,
            notes = ingredientOpnameNotes,
            busy = loading,
            approvalFocusTrigger = opnameApprovalFocusTrigger,
            onCountChange = { id, value -> onUpdateCounts(ingredientOpnameCounts + (id to formatIndonesianQuantityInput(value))) },
            onReasonChange = { id, value -> onUpdateReasons(ingredientOpnameReasons + (id to value)) },
            onNoteChange = { id, value -> onUpdateNotes(ingredientOpnameNotes + (id to value)) },
            onFillMatchingSystem = { onlyUnfilled ->
                val currentDetails = ingredientOpnameSession?.details.orEmpty()
                val nextCounts = ingredientOpnameCounts.toMutableMap()
                var filledCount = 0
                currentDetails.forEach { d ->
                    val hasValue = !nextCounts[d.id].isNullOrBlank() || d.physicalStock != null
                    if (!onlyUnfilled || !hasValue) {
                        val sysVal = d.systemStock?.toDoubleOrNull() ?: 0.0
                        nextCounts[d.id] = formatIndonesianNumber(sysVal)
                        filledCount++
                    }
                }
                onUpdateCounts(nextCounts)
                if (filledCount > 0) {
                    onSetMessage("$filledCount bahan disamakan dengan stok sistem. Klik Simpan / Selesai di bawah untuk memproses.", false)
                } else {
                    onSetMessage("Semua bahan sudah terisi.", false)
                }
            },
            onStart = {
                scope.launch {
                    onSetLoading(true)
                    try {
                        val result = ApiClient.service.startIngredientOpname("Bearer $token")
                        onSetMessage(result.message ?: "Stock Opname dimulai.", false)
                        val newSession = ApiClient.service.getActiveIngredientOpname("Bearer $token").data
                        onUpdateSession(newSession)
                        val initialCounts = mutableMapOf<Long, String>()
                        newSession?.details?.forEach { d ->
                            val sysVal = d.systemStock?.toDoubleOrNull() ?: 0.0
                            initialCounts[d.id] = formatIndonesianNumber(sysVal)
                        }
                        onUpdateCounts(initialCounts)
                        onUpdateReasons(emptyMap())
                        onUpdateNotes(emptyMap())
                    } catch (e: Exception) { onSetMessage(apiError(e), true) }
                    finally { onSetLoading(false) }
                }
            },
            onSaveCount = { detail ->
                val physical = parseIndonesianNumber(ingredientOpnameCounts[detail.id])
                    ?: detail.physicalStock?.toDoubleOrNull()
                if (physical == null || physical < 0) onSetMessage("Masukkan jumlah fisik yang valid untuk ${detail.ingredientName}.", true)
                else scope.launch {
                    onSetLoading(true)
                    try {
                        val sys = detail.systemStock?.toDoubleOrNull() ?: 0.0
                        val hasVar = kotlin.math.abs(physical - sys) > 0.000001
                        val reason = (ingredientOpnameReasons[detail.id] ?: detail.reasonCode).orEmpty().ifBlank {
                            if (hasVar) "other" else null
                        }
                        val result = ApiClient.service.updateIngredientOpnameCount(
                            "Bearer $token", ingredientOpnameSession!!.id, detail.id,
                            OpnameCountUpdateRequest(physical, reason, ingredientOpnameNotes[detail.id] ?: detail.note)
                        )
                        onSetMessage(result.message ?: "Hasil hitung ${detail.ingredientName} disimpan.", false)
                        onUpdateSession(ApiClient.service.getActiveIngredientOpname("Bearer $token").data)
                    } catch (e: Exception) { onSetMessage(apiError(e), true) }
                    finally { onSetLoading(false) }
                }
            },
            onSaveAllDrafts = {
                val activeSession = ingredientOpnameSession
                if (activeSession != null) scope.launch {
                    onSetLoading(true)
                    try {
                        var savedCount = 0
                        for (detail in activeSession.details) {
                            val physical = parseIndonesianNumber(ingredientOpnameCounts[detail.id])
                                ?: detail.physicalStock?.toDoubleOrNull() ?: continue
                            if (physical < 0) continue
                            val sys = detail.systemStock?.toDoubleOrNull() ?: 0.0
                            val hasVar = kotlin.math.abs(physical - sys) > 0.000001
                            val reason = (ingredientOpnameReasons[detail.id] ?: detail.reasonCode).orEmpty().ifBlank {
                                if (hasVar) "other" else null
                            }
                            val note = ingredientOpnameNotes[detail.id] ?: detail.note
                            val savedPhys = detail.physicalStock?.toDoubleOrNull()
                            val needSync = savedPhys == null ||
                                kotlin.math.abs(savedPhys - physical) > 0.000001 ||
                                (reason ?: "") != (detail.reasonCode ?: "") ||
                                (note ?: "") != (detail.note ?: "")
                            if (needSync) {
                                ApiClient.service.updateIngredientOpnameCount(
                                    "Bearer $token", activeSession.id, detail.id,
                                    OpnameCountUpdateRequest(physical, reason, note)
                                )
                                savedCount++
                            }
                        }
                        onUpdateSession(ApiClient.service.getActiveIngredientOpname("Bearer $token").data)
                        onSetMessage(if (savedCount > 0) "$savedCount perubahan bahan berhasil disimpan." else "Semua perubahan sudah tersimpan.", false)
                    } catch (e: Exception) { onSetMessage(apiError(e), true) }
                    finally { onSetLoading(false) }
                }
            },
            onSubmit = {
                val activeSession = ingredientOpnameSession
                if (activeSession != null) scope.launch {
                    onSetLoading(true)
                    try {
                        if (!syncPendingOpnameDetails(activeSession)) return@launch
                        val result = ApiClient.service.submitIngredientOpname("Bearer $token", activeSession.id)
                        onSetMessage(result.message ?: "Opname dikirim untuk persetujuan.", false)
                        val updatedSession = ApiClient.service.getActiveIngredientOpname("Bearer $token").data
                        onUpdateSession(updatedSession)
                        if (currentRole == "admin" || currentRole == "supervisor") {
                            onUpdateHistory(ApiClient.service.getIngredientOpnameHistory("Bearer $token").data)
                            onIncrementApprovalFocus()
                            if (updatedSession != null && updatedSession.status.equals("pending_approval", ignoreCase = true)) {
                                val submitter = updatedSession.submittedByName?.takeIf { it.isNotBlank() }
                                    ?: updatedSession.performedByName?.takeIf { it.isNotBlank() }
                                    ?: currentName.ifBlank { "Petugas" }
                                onShowLiveOrderAlert(LiveOrderAlert(
                                    id = updatedSession.id,
                                    isCashierAlert = true,
                                    isPayAtCashier = false,
                                    title = "🔔 Persetujuan Stock Opname Masuk",
                                    message = "Sesi ${updatedSession.opnameNumber} oleh $submitter menunggu persetujuan Admin/Supervisor. Ketuk untuk langsung masuk ke menu Setujui / Tolak.",
                                    actionLabel = "Setujui / Tolak",
                                    targetTab = "Stock Opname"
                                ))
                            }
                        }
                    } catch (e: Exception) { onSetMessage(apiError(e), true) }
                    finally { onSetLoading(false) }
                }
            },
            onQuickFinishAndApprove = {
                val activeSession = ingredientOpnameSession
                if (activeSession != null) scope.launch {
                    onSetLoading(true)
                    try {
                        if (!syncPendingOpnameDetails(activeSession)) return@launch
                        if (activeSession.status == "counting") {
                            ApiClient.service.submitIngredientOpname("Bearer $token", activeSession.id)
                        }
                        val result = ApiClient.service.approveIngredientOpname("Bearer $token", activeSession.id)
                        onSetMessage(result.message ?: "Stock Opname selesai & stok otomatis disesuaikan!", false)
                        onUpdateSession(ApiClient.service.getActiveIngredientOpname("Bearer $token").data)
                        onUpdateIngredients(ApiClient.service.getIngredients("Bearer $token").data)
                        onUpdateHistory(ApiClient.service.getIngredientOpnameHistory("Bearer $token").data)
                        onUpdateCounts(emptyMap()); onUpdateReasons(emptyMap()); onUpdateNotes(emptyMap())
                    } catch (e: Exception) { onSetMessage(apiError(e), true) }
                    finally { onSetLoading(false) }
                }
            },
            onCancel = {
                val activeSession = ingredientOpnameSession
                if (activeSession != null) scope.launch {
                    onSetLoading(true)
                    try {
                        val msg = try {
                            ApiClient.service.cancelIngredientOpname("Bearer $token", activeSession.id).message
                        } catch (_: Exception) {
                            if (activeSession.status == "counting") {
                                for (detail in activeSession.details) {
                                    if (detail.physicalStock == null) {
                                        val sys = detail.systemStock?.toDoubleOrNull() ?: 0.0
                                        ApiClient.service.updateIngredientOpnameCount("Bearer $token", activeSession.id, detail.id, OpnameCountUpdateRequest(sys, null, null))
                                    }
                                }
                                ApiClient.service.submitIngredientOpname("Bearer $token", activeSession.id)
                            }
                            ApiClient.service.rejectIngredientOpname("Bearer $token", activeSession.id, OpnameRejectRequest("Dibatalkan oleh ${currentName.ifBlank { currentRole }}")).message
                        }
                        onSetMessage(msg ?: "Sesi Stock Opname dibatalkan & kunci stok dibuka.", false)
                        onUpdateSession(ApiClient.service.getActiveIngredientOpname("Bearer $token").data)
                        onUpdateHistory(ApiClient.service.getIngredientOpnameHistory("Bearer $token").data)
                        onUpdateCounts(emptyMap()); onUpdateReasons(emptyMap()); onUpdateNotes(emptyMap())
                    } catch (e: Exception) { onSetMessage(apiError(e), true) }
                    finally { onSetLoading(false) }
                }
            },
            onApprove = {
                val sessionId = ingredientOpnameSession?.id
                if (sessionId != null) scope.launch {
                    onSetLoading(true)
                    try {
                        val result = ApiClient.service.approveIngredientOpname("Bearer $token", sessionId)
                        onSetMessage(result.message ?: "Stock Opname disetujui.", false)
                        onUpdateSession(ApiClient.service.getActiveIngredientOpname("Bearer $token").data)
                        onUpdateIngredients(ApiClient.service.getIngredients("Bearer $token").data)
                        onUpdateHistory(ApiClient.service.getIngredientOpnameHistory("Bearer $token").data)
                        onUpdateCounts(emptyMap()); onUpdateReasons(emptyMap()); onUpdateNotes(emptyMap())
                    } catch (e: Exception) { onSetMessage(apiError(e), true) }
                    finally { onSetLoading(false) }
                }
            },
            onReject = { note ->
                val sessionId = ingredientOpnameSession?.id
                if (sessionId != null) scope.launch {
                    onSetLoading(true)
                    try {
                        val result = ApiClient.service.rejectIngredientOpname("Bearer $token", sessionId, OpnameRejectRequest(note))
                        onSetMessage(result.message ?: "Stock Opname ditolak.", false)
                        onUpdateSession(ApiClient.service.getActiveIngredientOpname("Bearer $token").data)
                        onUpdateHistory(ApiClient.service.getIngredientOpnameHistory("Bearer $token").data)
                        onUpdateCounts(emptyMap()); onUpdateReasons(emptyMap()); onUpdateNotes(emptyMap())
                    } catch (e: Exception) { onSetMessage(apiError(e), true) }
                    finally { onSetLoading(false) }
                }
            }
        )
    } else EmptyCard("Stock Opname hanya tersedia bagi petugas yang berwenang.")
}

@Composable
internal fun IngredientRecipeTabContent(
    token: String,
    currentRole: String,
    scope: kotlinx.coroutines.CoroutineScope,
    loading: Boolean,
    ingredientRecipeTargetSubTab: String?,
    ingredientRecipeFocusTrigger: Int,
    ingredientRecipeFocusId: Long?,
    ingredients: List<IngredientDto>,
    warehouseItems: List<WarehouseItemDto>,
    warehouseMovements: List<WarehouseMovementDto>,
    ingredientCategories: List<IngredientCategoryDto>,
    selectedIngredientCategoryId: Long?,
    menuItems: List<MenuItemDto>,
    menuRecipes: List<RecipeIngredientDto>,
    selectedRecipeMenuId: Long?,
    recipeQuantityInputs: Map<Long, String>,
    preparationRecipes: List<PreparationRecipeLineDto>,
    preparationRecipeInputs: Map<Long, Map<Long, String>>,
    ingredientProductions: List<IngredientProductionDto>,
    recentStockPurchases: List<StockPurchaseDto>,
    inventoryReportSnapshots: List<InventoryReportSnapshotDto>,
    onSetLoading: (Boolean) -> Unit,
    onSetMessage: (String, Boolean) -> Unit,
    onShowInventoryResult: (String, Boolean) -> Unit,
    onUpdateIngredients: (List<IngredientDto>) -> Unit,
    onUpdateWarehouseItems: (List<WarehouseItemDto>) -> Unit,
    onUpdateWarehouseMovements: (List<WarehouseMovementDto>) -> Unit,
    onUpdateSelectedIngredientCategoryId: (Long?) -> Unit,
    onUpdateMenuItems: (List<MenuItemDto>) -> Unit,
    onUpdateMenuRecipes: (List<RecipeIngredientDto>) -> Unit,
    onUpdateSelectedRecipeMenuId: (Long?) -> Unit,
    onUpdateRecipeQuantityInputs: (Map<Long, String>) -> Unit,
    onUpdatePreparationRecipes: (List<PreparationRecipeLineDto>) -> Unit,
    onUpdatePreparationRecipeInputs: (Map<Long, Map<Long, String>>) -> Unit,
    onUpdateIngredientProductions: (List<IngredientProductionDto>) -> Unit,
    onUpdateRecentStockPurchases: (List<StockPurchaseDto>) -> Unit,
    onUpdateInventoryReportSnapshots: (List<InventoryReportSnapshotDto>) -> Unit
) {
    var warehouseWithdrawalInputs by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var warehouseWithdrawalUnits by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var inventoryReportSummary by remember { mutableStateOf<String?>(null) }
    var inventoryReportRows by remember { mutableStateOf<List<InventoryReportItemDto>>(emptyList()) }
    var selectedInventorySnapshot by remember { mutableStateOf<InventoryReportSnapshotDto?>(null) }
    var productionQuantityInputs by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var productionNotes by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var ingredientNameInput by remember { mutableStateOf("") }
    var ingredientUnitInput by remember { mutableStateOf("gram") }
    var ingredientTypeInput by remember { mutableStateOf("raw_material") }
    var ingredientOpeningStockInput by remember { mutableStateOf("0") }
    var ingredientMinimumStockInput by remember { mutableStateOf("0") }
    var ingredientCriticalStockInput by remember { mutableStateOf("0") }
    var ingredientUnitCostInput by remember { mutableStateOf("0") }
    var ingredientSupplierInput by remember { mutableStateOf("") }
    var ingredientStockInInputs by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var ingredientStockInNotes by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var ingredientStockInCosts by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var ingredientStockInSuppliers by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var ingredientStockInInvoices by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }

    if (currentRole in listOf("admin", "supervisor", "chef")) IngredientRecipePage(
        role = currentRole,
        ingredients = ingredients,
        warehouseItems = warehouseItems,
        warehouseMovements = warehouseMovements,
        withdrawalInputs = warehouseWithdrawalInputs,
        withdrawalUnits = warehouseWithdrawalUnits,
        ingredientCategories = ingredientCategories,
        selectedIngredientCategoryId = selectedIngredientCategoryId,
        menus = menuItems,
        recipes = menuRecipes,
        selectedMenuId = selectedRecipeMenuId,
        recipeQuantities = recipeQuantityInputs,
        ingredientName = ingredientNameInput,
        ingredientUnit = ingredientUnitInput,
        openingStock = ingredientOpeningStockInput,
        minimumStock = ingredientMinimumStockInput,
        criticalStock = ingredientCriticalStockInput,
        unitCost = ingredientUnitCostInput,
        supplierName = ingredientSupplierInput,
        ingredientType = ingredientTypeInput,
        preparationRecipes = preparationRecipes,
        preparationRecipeInputs = preparationRecipeInputs,
        productionQuantityInputs = productionQuantityInputs,
        productionNotes = productionNotes,
        ingredientProductions = ingredientProductions,
        stockInInputs = ingredientStockInInputs,
        stockInNotes = ingredientStockInNotes,
        stockInCosts = ingredientStockInCosts,
        stockInSuppliers = ingredientStockInSuppliers,
        stockInInvoices = ingredientStockInInvoices,
        busy = loading,
        requestedSubTab = ingredientRecipeTargetSubTab,
        focusTrigger = ingredientRecipeFocusTrigger,
        focusIngredientId = ingredientRecipeFocusId,
        onIngredientName = { ingredientNameInput = it },
        onLinkWarehouseItem = { warehouseId ->
            val categoryId = selectedIngredientCategoryId
            scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.linkIngredientFromWarehouse("Bearer $token", WarehouseLinkIngredientRequest(warehouseId, categoryId))
                    onShowInventoryResult(result.message ?: "Bahan berhasil ditambahkan dari Gudang ke persediaan.", false)
                    onUpdateIngredients(ApiClient.service.getIngredients("Bearer $token").data)
                    onUpdateWarehouseItems(ApiClient.service.getWarehouseItems("Bearer $token").data)
                    onUpdateMenuRecipes(ApiClient.service.getMenuRecipes("Bearer $token").data)
                } catch (e: Exception) { onShowInventoryResult("Gagal menambahkan bahan: ${apiError(e)}", true) }
                finally { onSetLoading(false) }
            }
        },
        onWithdrawalQuantity = { id, value -> warehouseWithdrawalInputs = warehouseWithdrawalInputs + (id to sanitizeQuantity(value)) },
        onWithdrawalUnit = { id, value -> warehouseWithdrawalUnits = warehouseWithdrawalUnits + (id to value) },
        onWithdraw = { ingredient ->
            val warehouseId = ingredient.warehouseItemId
            val qty = warehouseWithdrawalInputs[ingredient.id]?.toDoubleOrNull()
            val unit = warehouseWithdrawalUnits[ingredient.id] ?: ingredient.unit
            if (warehouseId == null || qty == null || qty <= 0) onShowInventoryResult("Gagal mengambil stok: pilih barang Gudang dan isi jumlah yang valid.", true)
            else scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.withdrawWarehouseStock("Bearer $token", warehouseId, WarehouseWithdrawalRequest(ingredient.id, qty, unit))
                    onShowInventoryResult(result.message ?: "Stok berhasil diambil dari Gudang.", false)
                    warehouseWithdrawalInputs = warehouseWithdrawalInputs - ingredient.id
                    onUpdateWarehouseItems(ApiClient.service.getWarehouseItems("Bearer $token").data)
                    onUpdateIngredients(ApiClient.service.getIngredients("Bearer $token").data)
                    onUpdateWarehouseMovements(ApiClient.service.getWarehouseMovements("Bearer $token").data)
                } catch (e: Exception) { onShowInventoryResult("Gagal mengambil stok dari Gudang: ${apiError(e)}", true) }
                finally { onSetLoading(false) }
            }
        },
        onIngredientUnit = { ingredientUnitInput = it },
        onIngredientCategory = { onUpdateSelectedIngredientCategoryId(it) },
        onOpeningStock = { ingredientOpeningStockInput = sanitizeQuantity(it) },
        onMinimumStock = { ingredientMinimumStockInput = sanitizeQuantity(it) },
        onCriticalStock = { ingredientCriticalStockInput = sanitizeQuantity(it) },
        onUnitCost = { ingredientUnitCostInput = formatMoneyInput(it) },
        onSupplierName = { ingredientSupplierInput = it },
        onIngredientType = { ingredientTypeInput = it },
        onPreparationRecipeQuantity = { semiId, rawId, value ->
            val recipe = preparationRecipeInputs[semiId].orEmpty() + (rawId to value.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' })
            onUpdatePreparationRecipeInputs(preparationRecipeInputs + (semiId to recipe))
        },
        onSavePreparationRecipe = { semiId ->
            val items = preparationRecipeInputs[semiId].orEmpty().mapNotNull { (rawId, quantity) ->
                val amount = quantity.replace(',', '.').toDoubleOrNull()
                if (amount != null && amount > 0) PreparationRecipeComponentRequest(rawId, amount) else null
            }
            if (items.isEmpty()) onSetMessage("Isi takaran minimal satu bahan mentah untuk resep produksi.", true)
            else scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.savePreparationRecipe("Bearer $token", semiId, PreparationRecipeSaveRequest(items))
                    onSetMessage(result.message ?: "Resep produksi disimpan.", false)
                    onUpdatePreparationRecipes(ApiClient.service.getPreparationRecipes("Bearer $token").data)
                    onUpdateIngredients(ApiClient.service.getIngredients("Bearer $token").data)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onValidatePreparationRecipe = { semiId ->
            scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.validatePreparationRecipe("Bearer $token", semiId)
                    onSetMessage(result.message ?: "Resep produksi divalidasi.", false)
                    onUpdatePreparationRecipes(ApiClient.service.getPreparationRecipes("Bearer $token").data)
                    onUpdateIngredients(ApiClient.service.getIngredients("Bearer $token").data)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onProductionQuantity = { id, value -> productionQuantityInputs = productionQuantityInputs + (id to value.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }) },
        onProductionNote = { id, value -> productionNotes = productionNotes + (id to value) },
        onProduce = { ingredient ->
            val quantity = productionQuantityInputs[ingredient.id]?.replace(',', '.')?.toDoubleOrNull()
            val note = productionNotes[ingredient.id].orEmpty().trim()
            if (quantity == null || quantity <= 0 || note.length < 3) onSetMessage("Isi jumlah hasil dan catatan produksi minimal 3 karakter.", true)
            else scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.produceIngredient("Bearer $token", ingredient.id, IngredientProductionRequest(quantity, note))
                    onSetMessage(result.message ?: "Produksi barang setengah jadi tersimpan.", false)
                    onUpdateIngredients(ApiClient.service.getIngredients("Bearer $token").data)
                    onUpdateIngredientProductions(ApiClient.service.getIngredientProductions("Bearer $token").data)
                    productionQuantityInputs = productionQuantityInputs - ingredient.id
                    productionNotes = productionNotes - ingredient.id
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onStockInQuantity = { id, value -> ingredientStockInInputs = ingredientStockInInputs + (id to value.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }) },
        onStockInNote = { id, value -> ingredientStockInNotes = ingredientStockInNotes + (id to value) },
        onStockInCost = { id, value -> ingredientStockInCosts = ingredientStockInCosts + (id to formatMoneyInput(value)) },
        onStockInSupplier = { id, value -> ingredientStockInSuppliers = ingredientStockInSuppliers + (id to value) },
        onStockInInvoice = { id, value -> ingredientStockInInvoices = ingredientStockInInvoices + (id to value) },
        onCreateIngredient = {
            val unitFactor = stockInputFactor(ingredientUnitInput)
            val openingStock = (ingredientOpeningStockInput.toDoubleOrNull() ?: 0.0) * unitFactor
            val purchaseTotal = parseMoneyInput(ingredientUnitCostInput) ?: 0L
            if (ingredientNameInput.isBlank() || ingredientUnitInput.isBlank()) onSetMessage("Isi nama dan satuan bahan baku.", true)
            else if (purchaseTotal > 0 && openingStock <= 0) onSetMessage("Isi stok awal agar harga beli total dapat dihitung menjadi harga per satuan.", true)
            else scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.createIngredient("Bearer $token", IngredientCreateRequest(
                        ingredientNameInput.trim(), canonicalStockUnit(ingredientUnitInput), openingStock,
                        (ingredientMinimumStockInput.toDoubleOrNull() ?: 0.0) * unitFactor,
                        if (openingStock > 0) purchaseTotal.toDouble() / openingStock else 0.0,
                        selectedIngredientCategoryId, (ingredientCriticalStockInput.toDoubleOrNull() ?: 0.0) * unitFactor,
                        ingredientSupplierInput.trim().ifBlank { null },
                        ingredientTypeInput
                    ))
                    onSetMessage(result.message ?: "Bahan baku ditambahkan.", false)
                    ingredientNameInput = ""; ingredientUnitInput = "gram"; ingredientOpeningStockInput = "0"; ingredientMinimumStockInput = "0"; ingredientCriticalStockInput = "0"; ingredientUnitCostInput = "0"; ingredientSupplierInput = ""; ingredientTypeInput = "raw_material"
                    onUpdateIngredients(ApiClient.service.getIngredients("Bearer $token").data)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onUpdateIngredient = { ingredient, request ->
            scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.updateIngredient("Bearer $token", ingredient.id, request)
                    onSetMessage(result.message ?: "Master bahan diperbarui.", false)
                    onUpdateIngredients(ApiClient.service.getIngredients("Bearer $token").data)
                    onUpdatePreparationRecipes(ApiClient.service.getPreparationRecipes("Bearer $token").data)
                    onUpdateMenuRecipes(ApiClient.service.getMenuRecipes("Bearer $token").data)
                    onUpdateMenuItems(ApiClient.service.getMenuItems().data)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onStockIn = { ingredient ->
            val quantity = ingredientStockInInputs[ingredient.id]?.replace(',', '.')?.toDoubleOrNull()
            val note = ingredientStockInNotes[ingredient.id].orEmpty().trim()
            val unitCostText = ingredientStockInCosts[ingredient.id].orEmpty().trim()
            val purchaseTotal = if (unitCostText.isBlank()) null else parseMoneyInput(unitCostText)
            val unitCost = if (quantity != null && quantity > 0 && purchaseTotal != null) purchaseTotal.toDouble() / quantity else null
            if (quantity == null || quantity <= 0 || note.isBlank() || (unitCostText.isNotBlank() && (purchaseTotal == null || unitCost == null))) onSetMessage("Isi jumlah tambahan, total harga beli yang valid (jika ada), dan catatan untuk ${ingredient.name}.", true)
            else scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.addIngredientStock("Bearer $token", ingredient.id, IngredientStockInRequest(
                        quantity, note, unitCost,
                        ingredientStockInSuppliers[ingredient.id].orEmpty().trim().ifBlank { null },
                        ingredientStockInInvoices[ingredient.id].orEmpty().trim().ifBlank { null }
                    ))
                    onSetMessage(result.message ?: "Stok bahan ditambahkan.", false)
                    ingredientStockInInputs = ingredientStockInInputs - ingredient.id
                    ingredientStockInNotes = ingredientStockInNotes - ingredient.id
                    ingredientStockInCosts = ingredientStockInCosts - ingredient.id
                    ingredientStockInSuppliers = ingredientStockInSuppliers - ingredient.id
                    ingredientStockInInvoices = ingredientStockInInvoices - ingredient.id
                    onUpdateIngredients(ApiClient.service.getIngredients("Bearer $token").data)
                    onUpdateRecentStockPurchases(ApiClient.service.getStockPurchases("Bearer $token").data)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onVerifyCost = { ingredient ->
            scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.verifyIngredientCost("Bearer $token", ingredient.id, IngredientCostVerificationRequest("invoice", "Harga satuan diperiksa Admin dari nota pemasok."))
                    onSetMessage(result.message ?: "HPP bahan diverifikasi.", false)
                    onUpdateIngredients(ApiClient.service.getIngredients("Bearer $token").data)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onSelectMenu = { menuId ->
            onUpdateSelectedRecipeMenuId(menuId)
            onUpdateRecipeQuantityInputs(menuRecipes.filter { it.menuItemId == menuId }.associate { it.ingredientId to (it.quantityPerServing ?: "") })
        },
        onRecipeQuantity = { ingredientId, value -> onUpdateRecipeQuantityInputs(recipeQuantityInputs + (ingredientId to value.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' })) },
        onSaveRecipe = {
            val menuId = selectedRecipeMenuId
            val lines = recipeQuantityInputs.mapNotNull { (ingredientId, quantity) ->
                val amount = quantity.replace(',', '.').toDoubleOrNull()
                if (amount != null && amount > 0) RecipeLineRequest(ingredientId, amount) else null
            }
            if (menuId == null || lines.isEmpty()) onSetMessage("Pilih menu dan isi takaran minimal satu bahan baku.", true)
            else scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.saveMenuRecipe("Bearer $token", menuId, RecipeSaveRequest(lines))
                    onSetMessage(result.message ?: "Resep menu disimpan.", false)
                    val updatedRecipes = ApiClient.service.getMenuRecipes("Bearer $token").data
                    onUpdateMenuRecipes(updatedRecipes)
                    onUpdateIngredients(ApiClient.service.getIngredients("Bearer $token").data)
                    onUpdateMenuItems(ApiClient.service.getMenuItems().data)
                    onUpdateRecipeQuantityInputs(updatedRecipes.filter { it.menuItemId == menuId }.associate { it.ingredientId to (it.quantityPerServing ?: "") })
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onValidateRecipe = {
            val menuId = selectedRecipeMenuId
            if (menuId == null) onSetMessage("Pilih menu yang resepnya sudah diperiksa cafe.", true)
            else scope.launch {
                onSetLoading(true)
                try {
                    val result = ApiClient.service.validateMenuRecipe("Bearer $token", menuId)
                    onSetMessage(result.message ?: "Resep divalidasi.", false)
                    onUpdateMenuItems(ApiClient.service.getMenuItems().data)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        reportSummary = inventoryReportSummary,
        reportRows = inventoryReportRows,
        recentPurchases = recentStockPurchases,
        reportSnapshots = inventoryReportSnapshots,
        selectedSnapshot = selectedInventorySnapshot,
        onDismissSnapshot = { selectedInventorySnapshot = null },
        onOpenSnapshot = { snapshotId ->
            scope.launch {
                onSetLoading(true)
                try {
                    selectedInventorySnapshot = ApiClient.service.getInventoryReportSnapshot("Bearer $token", snapshotId).data
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onLoadInventoryReport = {
            scope.launch {
                onSetLoading(true)
                try {
                    val date = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(java.util.Date())
                    val rows = ApiClient.service.getInventoryReport("Bearer $token", date, date).data
                    inventoryReportRows = rows
                    val unverified = rows.count { it.stockStatus == "unverified" }
                    val low = rows.count { it.stockStatus == "low" || it.stockStatus == "critical" }
                    inventoryReportSummary = "${rows.size} bahan · $unverified belum diverifikasi · $low stok rendah/kritis · nilai stok indikatif ${rupiah(rows.sumOf { it.estimatedValue }.toLong())}"
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        },
        onSaveInventorySnapshot = {
            scope.launch {
                onSetLoading(true)
                try {
                    val date = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(java.util.Date())
                    val result = ApiClient.service.saveInventoryReportSnapshot("Bearer $token", InventoryReportRequest(date, date))
                    onSetMessage(result.message ?: "Snapshot laporan tersimpan.", false)
                    onUpdateInventoryReportSnapshots(ApiClient.service.getInventoryReportSnapshots("Bearer $token").data)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        }
    ) else EmptyCard("Persediaan tersedia untuk Admin, Supervisor, dan Chef.")
}
