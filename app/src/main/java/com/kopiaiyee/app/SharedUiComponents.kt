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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.res.imageResource
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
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


/** Background pola doodle kopi (mengikuti gambar ketiga pada web /order) tanpa menutupi kartu menu. */
@Composable
internal fun CoffeeDoodleBackground() {
    val pattern = ImageBitmap.imageResource(id = R.drawable.bg_menu_coffee)
    val tileBrush = remember(pattern) {
        ShaderBrush(ImageShader(pattern, TileMode.Repeated, TileMode.Repeated))
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(brush = tileBrush)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x5CFBF3E9),
                        Color(0x73F4E5D3)
                    )
                )
            )
        }
    }
}

/** Motif biji kopi tipis sebagai tekstur cadangan pada halaman non-katalog. */
@Composable
internal fun CoffeeBeanPattern() {
    Canvas(Modifier.fillMaxSize()) {
        val beans = listOf(
            Triple(size.width * .87f, size.height * .18f, 28f),
            Triple(size.width * .10f, size.height * .52f, -20f),
            Triple(size.width * .78f, size.height * .73f, 35f),
            Triple(size.width * .21f, size.height * .90f, -38f)
        )
        beans.forEach { (x, y, angle) ->
            rotate(angle, Offset(x, y)) {
                drawOval(
                    color = CoffeeCaramel.copy(alpha = .065f),
                    topLeft = Offset(x - 31.dp.toPx(), y - 18.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(62.dp.toPx(), 36.dp.toPx())
                )
                drawLine(
                    color = CoffeeCaramel.copy(alpha = .09f),
                    start = Offset(x - 22.dp.toPx(), y), end = Offset(x + 22.dp.toPx(), y),
                    strokeWidth = 2.dp.toPx()
                )
            }
        }
    }
}

internal fun roleAreaSubtitle(role: String): String = when (role.lowercase()) {
    "admin" -> "Ruang kerja · Admin"
    "supervisor" -> "Ruang kerja · Supervisor"
    "cashier" -> "Area Kasir & Transaksi Cepat"
    "waiter" -> "Area Lantai 1 & 2 · Layanan Meja"
    "barista" -> "Area Espresso Bar"
    "chef", "cook", "koki" -> "Area Dapur & Pastry"
    "guest" -> "Jelajah Menu & Keranjang"
    else -> "Kopi & Makanan · Harga Aplikasi"
}

@Composable
internal fun AppHeader(
    name: String,
    role: String,
    notificationCount: Int = 0,
    onNotificationClick: (() -> Unit)? = null,
    isDarkTheme: Boolean? = null,
    onToggleTheme: (() -> Unit)? = null
) {
    val p = LocalCoffeePalette.current
    val normalizedRole = role.lowercase()
    val isCustomerSurface = normalizedRole in listOf("customer", "guest")
    val isQuantroSurface = normalizedRole in listOf("admin", "supervisor")
    val displayName = name.ifBlank { "Pengguna" }
    val initials = remember(displayName) {
        displayName.trim().split(Regex("\\s+")).take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifBlank { "K" }
    }

    if (isCustomerSurface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xF5FFF9F2))
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFE28743), Color(0xFFB85A1E))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalCafe,
                        contentDescription = "Kopi A/I",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kopi A/I",
                        color = CoffeeInk,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        letterSpacing = (-0.4).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = displayName,
                        color = MutedText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (onNotificationClick != null) {
                    val notifDesc = if (notificationCount > 0) {
                        "Pesanan & Notifikasi, $notificationCount belum dibaca"
                    } else {
                        "Pesanan & Notifikasi"
                    }
                    IconButton(
                        onClick = onNotificationClick,
                        modifier = Modifier.semantics { contentDescription = notifDesc }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (notificationCount > 0) PurrCaramelSoft else Color.White)
                                .border(1.dp, if (notificationCount > 0) PurrCaramel.copy(alpha = 0.45f) else CoffeeCardBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (notificationCount > 0) Icons.Rounded.NotificationsActive else Icons.Rounded.Notifications,
                                contentDescription = null,
                                tint = if (notificationCount > 0) PurrCaramel else PurrBrownDeep,
                                modifier = Modifier.size(19.dp)
                            )
                            if (notificationCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(PurrCaramel),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (notificationCount > 9) "9+" else "$notificationCount",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = CoffeeCardBorder)
        }
        return
    }

    // Quantro dark charcoal header for Admin/Supervisor & operational staff
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isQuantroSurface) p.headerBg else QuantroFrame)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 11.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(QuantroAmberLight, Color(0xFFD97706))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isQuantroSurface) Icons.Rounded.BarChart else Icons.Rounded.LocalCafe,
                    contentDescription = "Kopi A/I",
                    tint = QuantroFrame,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Kopi A/I",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    letterSpacing = (-0.4).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isQuantroSurface) "Ruang kerja" else roleAreaSubtitle(role),
                    color = Color(0xFF989DA8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            // Quantro profile chip (avatar initials + name + role)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(QuantroFrameSurface)
                    .border(1.dp, QuantroFrameBorder, RoundedCornerShape(999.dp))
                    .padding(start = 5.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(QuantroAmber.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(initials, color = QuantroAmberLight, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
                Column {
                    Text(
                        text = displayName,
                        color = Color(0xFFF4F5F7),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = roleTitle(role),
                        color = Color(0xFF989DA8),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
            if (onToggleTheme != null && isDarkTheme != null) {
                IconButton(onClick = onToggleTheme) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(QuantroFrameSurface)
                            .border(1.dp, QuantroFrameBorder, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = if (isDarkTheme) "Ganti ke tema terang" else "Ganti ke tema gelap",
                            tint = QuantroAmberLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            if (onNotificationClick != null) {
                val staffNotifDesc = if (notificationCount > 0) {
                    "Notifikasi Persetujuan, $notificationCount menunggu"
                } else {
                    "Notifikasi Persetujuan"
                }
                IconButton(
                    onClick = onNotificationClick,
                    modifier = Modifier.semantics { contentDescription = staffNotifDesc }
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (notificationCount > 0) Color(0xFF332613) else QuantroFrameSurface)
                            .border(
                                1.dp,
                                if (notificationCount > 0) QuantroAmber.copy(alpha = 0.65f) else QuantroFrameBorder,
                                RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (notificationCount > 0) Icons.Rounded.NotificationsActive else Icons.Rounded.Notifications,
                            contentDescription = null,
                            tint = if (notificationCount > 0) QuantroAmberLight else Color(0xFFD1D5DB),
                            modifier = Modifier.size(18.dp)
                        )
                        if (notificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(15.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFDC2626)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (notificationCount > 9) "9+" else "$notificationCount",
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AuthMessageBanner(message: String, isError: Boolean, darkSurface: Boolean = false) {
    if (message.isBlank()) return
    val bg = when {
        darkSurface && isError -> CoffeeRedDarkBg
        darkSurface -> CoffeeGreenDarkBg
        isError -> CoffeeRedSoft
        else -> CoffeeGreenSoft
    }
    val fg = when {
        darkSurface && isError -> CoffeeRedLight
        darkSurface -> CoffeeGreenLight
        isError -> CoffeeRed
        else -> CoffeeGreen
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = CoffeeSpacing.Xs)
            .background(bg, RoundedCornerShape(12.dp))
            .padding(horizontal = CoffeeSpacing.Md, vertical = 10.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CoffeeSpacing.Sm)
    ) {
        Icon(
            imageVector = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircleOutline,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(18.dp)
        )
        Text(message, color = fg, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun PrimaryBrownGradientButton(
    text: String,
    loading: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brush = Brush.horizontalGradient(listOf(PurrBrown, PurrBrownDeep))
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(16.dp))
            .alpha(if (loading) 0.72f else 1f)
            .background(brush)
            .clickable(enabled = !loading, role = Role.Button, onClick = onClick)
            .semantics {
                if (loading) contentDescription = "Memproses $text"
            },
        contentAlignment = Alignment.Center
    ) {
        if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
        else Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
internal fun WelcomeShowcasePage(
    message: String,
    messageIsError: Boolean,
    onDismissMessage: () -> Unit,
    onStartGuest: () -> Unit,
    onGoLogin: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EspressoCanvas)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF3A2417).copy(alpha = 0.65f), Color.Transparent),
                    center = Offset(size.width * 0.9f, size.height * 0.12f),
                    radius = size.minDimension * 0.55f
                ),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.9f, size.height * 0.12f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CoffeeBrown.copy(alpha = 0.4f), Color.Transparent),
                    center = Offset(size.width * 0.1f, size.height * 0.85f),
                    radius = size.minDimension * 0.5f
                ),
                radius = size.minDimension * 0.5f,
                center = Offset(size.width * 0.1f, size.height * 0.85f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .background(Color(0xFF2E1F16), RoundedCornerShape(20.dp))
                        .border(1.dp, Color(0xFF6B4830), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("EST. 2026 · ROASTERY & CAFE", color = CoffeePeach, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    Modifier
                        .background(Color(0xFF253322), RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("● BUKA 07–23", color = CoffeeGreenLight, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (message.isNotBlank()) {
                    Box(Modifier.fillMaxWidth().clickable { onDismissMessage() }) {
                        AuthMessageBanner(message = message, isError = messageIsError, darkSurface = true)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_coffee_ai_full),
                        contentDescription = "Logo Coffee A/I Coffee Shop",
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(CoffeePaper),
                        modifier = Modifier
                            .width(236.dp)
                            .aspectRatio(760f / 646f)
                    )
                }
                Text(
                    text = "Racik momen hangatmu, satu cangkir setiap kali. Nikmati espresso artisan & sajian dapur segar langsung dari ponselmu.",
                    color = CoffeePeach,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    listOf("Arabika Pilihan", "Gula Aren Asli", "Dine-in & Takeaway").forEach { pill ->
                        Box(
                            Modifier
                                .background(Color(0xFF2C1D14), RoundedCornerShape(20.dp))
                                .border(1.dp, CoffeeBrown, RoundedCornerShape(20.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(pill, color = CoffeeCream, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFC99762), CoffeeCaramel)))
                        .clickable(onClick = onStartGuest),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Mulai Pesan Sekarang (Mode Tamu)",
                        color = EspressoCanvas,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF2A1C14))
                        .border(1.dp, Color(0xFF78533A), RoundedCornerShape(16.dp))
                        .clickable(onClick = onGoLogin),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Masuk atau Daftar Akun",
                        color = CoffeePaper,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Text(
                    text = "Tamu bisa langsung memesan. Login tersedia untuk Pelanggan, Kasir, Waiters, Barista, Koki, Supervisor & Admin.",
                    color = Color(0xFFA89486),
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
internal fun GuestAuthPromptPage(
    title: String,
    subtitle: String,
    onGoLogin: () -> Unit,
    onGoRegister: () -> Unit,
    onBackWelcome: () -> Unit
) {
    val p = LocalCoffeePalette.current
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, fontSize = 23.sp, fontWeight = FontWeight.Bold, fontFamily = CoffeeDisplayFont, color = p.ink)
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = p.card),
            border = p.cardBorderStroke()
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Mode Tamu Aktif", fontWeight = FontWeight.Bold, color = p.inkSecondary, fontSize = 14.sp)
                Text(subtitle, color = p.muted, fontSize = 13.sp, lineHeight = 19.sp)
                PrimaryBrownGradientButton(text = "Masuk Sekarang", onClick = onGoLogin)
                OutlinedButton(
                    onClick = onGoRegister,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, p.inputBorder)
                ) {
                    Text("Daftar Pelanggan Baru", color = CoffeeBrown, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onBackWelcome, modifier = Modifier.fillMaxWidth()) {
                    Text("← Kembali ke Halaman Welcome", color = p.muted, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
internal fun Field(label: String, value: String, onValue: (String) -> Unit, modifier: Modifier = Modifier, password: Boolean = false) {
    val p = LocalCoffeePalette.current
    var passwordVisible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value, onValueChange = onValue, label = { Text(label) }, modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        singleLine = true,
        shape = InputShape,
        keyboardOptions = if (password) {
            KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false)
        } else {
            KeyboardOptions.Default
        },
        trailingIcon = if (password) {
            {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = if (passwordVisible) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                        tint = p.muted
                    )
                }
            }
        } else null,
        visualTransformation = if (password && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        colors = p.textFieldColors()
    )
}

@Composable
internal fun QuantityField(label: String, value: String, onValue: (String) -> Unit, modifier: Modifier = Modifier) {
    val p = LocalCoffeePalette.current
    OutlinedTextField(
        value = value,
        onValueChange = { onValue(sanitizeQuantity(it)) },
        label = { Text(label) },
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        singleLine = true,
        shape = InputShape,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        visualTransformation = ThousandsSeparatorTransformation,
        colors = p.textFieldColors()
    )
}

internal object ThousandsSeparatorTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val decimalAt = raw.indexOf('.')
        val integerEnd = if (decimalAt >= 0) decimalAt else raw.length
        val formatted = buildString {
            raw.forEachIndexed { index, char ->
                if (index < integerEnd && index > 0 && (integerEnd - index) % 3 == 0) append(',')
                append(char)
            }
        }
        val commasBefore = IntArray(raw.length + 1)
        var count = 0
        for (offset in 0..raw.length) {
            commasBefore[offset] = count
            if (offset < integerEnd && offset > 0 && (integerEnd - offset) % 3 == 0) count++
        }
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safe = offset.coerceIn(0, raw.length)
                return safe + commasBefore[safe]
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safe = offset.coerceIn(0, formatted.length)
                var original = 0
                var transformed = 0
                while (original < raw.length && transformed < safe) {
                    if (transformed < formatted.length && formatted[transformed] == ',') transformed++
                    if (transformed < safe) {
                        transformed++
                        original++
                    }
                }
                return original.coerceIn(0, raw.length)
            }
        }
        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}

@Composable
internal fun InfoLine(label: String, value: String) {
    val p = LocalCoffeePalette.current
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = p.muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
        Text(value, color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun AccountPage(
    name: String,
    email: String,
    phone: String,
    role: String,
    coinBalance: Int = 0,
    coinTransactions: List<CoinTransactionDto> = emptyList(),
    onUseCoins: () -> Unit = {},
    onLogout: () -> Unit
) {
    val p = LocalCoffeePalette.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 15.dp, vertical = 14.dp)) {
        Text("Profil & Sesi Akun", fontSize = 23.sp, fontWeight = FontWeight.Bold, fontFamily = CoffeeDisplayFont, color = p.ink)
        Text("Informasi akun aktif dan hak akses aplikasi Kopi A/I.", fontSize = 12.sp, color = p.muted, modifier = Modifier.padding(top = 2.dp))
        Card(
            Modifier.fillMaxWidth().padding(top = 14.dp),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, CoffeeCaramel.copy(alpha = 0.6f)),
            colors = CardDefaults.cardColors(containerColor = CoffeeBrown)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF6A3F25), Color(0xFF2B180E))))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier
                        .size(80.dp)
                        .background(CoffeeDark, CircleShape)
                        .border(2.dp, CoffeePeach, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(name.take(1).uppercase().ifBlank { "K" }, fontSize = 34.sp, color = CoffeePaper, fontWeight = FontWeight.ExtraBold)
                }
                Text(name.ifBlank { "Pengguna" }, fontWeight = FontWeight.Bold, fontSize = 21.sp, color = CoffeePaper, modifier = Modifier.padding(top = 10.dp), maxLines = 2, overflow = TextOverflow.Ellipsis)
                Box(
                    Modifier
                        .padding(top = 8.dp)
                        .background(CoffeeDark, RoundedCornerShape(20.dp))
                        .border(1.dp, CoffeeCaramel, RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("● ${roleTitle(role).uppercase()}", color = CoffeeGreenLight, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
        if (role.lowercase() == "customer") {
            Card(
                Modifier.fillMaxWidth().padding(top = 12.dp),
                shape = CardShapeLarge,
                border = BorderStroke(1.2.dp, RoastGold),
                colors = CardDefaults.cardColors(containerColor = p.cardHighlight)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("KOIN LOYALITAS APLIKASI", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = p.accent)
                            Text("🪙 $coinBalance Koin", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = p.ink, modifier = Modifier.padding(top = 2.dp))
                            Text(
                                "Setara diskon hingga ${rupiah(coinBalance * RUPIAH_PER_COIN)} atau tukar minuman/makanan gratis.",
                                fontSize = 11.sp,
                                color = p.muted,
                                modifier = Modifier.padding(top = 3.dp)
                            )
                        }
                    }
                    Text(
                        "Setiap pesanan aplikasi min. ${rupiah(COIN_MIN_ORDER_RUPIAH)} mendapatkan +$COINS_PER_THRESHOLD Koin setelah dibayar (khusus aplikasi, tidak berlaku di website).",
                        fontSize = 11.sp,
                        color = p.inkSecondary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Button(
                        onClick = onUseCoins,
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(42.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
                    ) {
                        Text(if (coinBalance > 0) "Tukar Koin di Keranjang" else "Pesan di Aplikasi & Kumpulkan Koin", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    if (coinTransactions.isNotEmpty()) {
                        HorizontalDivider(color = p.divider, modifier = Modifier.padding(vertical = 10.dp))
                        Text("Riwayat Koin Terbaru", fontWeight = FontWeight.Bold, color = p.ink, fontSize = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        coinTransactions.take(8).forEach { tx ->
                            val isGain = tx.coins >= 0
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(tx.description, fontSize = 11.sp, color = p.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    val txTime = formatOrderReceiptDateTime(tx.createdAt)
                                    Text("${txTime.date} · Saldo ${tx.balanceAfter} koin", fontSize = 10.sp, color = p.muted)
                                }
                                Text(
                                    text = if (isGain) "+${tx.coins} Koin" else "${tx.coins} Koin",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isGain) p.successText else p.dangerText,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        Card(Modifier.fillMaxWidth().padding(top = 12.dp), shape = CardShapeLarge, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
            Column(Modifier.padding(16.dp)) {
                Text("Detail akun", fontWeight = FontWeight.Bold, color = p.ink, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                AccountInfoRow("Email", email.ifBlank { "Belum diisi" })
                HorizontalDivider(color = p.divider, modifier = Modifier.padding(vertical = 8.dp))
                AccountInfoRow("Nomor HP", phone.ifBlank { "Belum diisi" })
                HorizontalDivider(color = p.divider, modifier = Modifier.padding(vertical = 8.dp))
                AccountInfoRow("Akses Peran", "${roleTitle(role)} (${role.lowercase()})")
                HorizontalDivider(color = p.divider, modifier = Modifier.padding(vertical = 8.dp))
                AccountInfoRow("Lingkup Fitur", roleAreaSubtitle(role))
            }
        }
        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().padding(top = 15.dp).height(50.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CoffeeRed, contentColor = Color.White)
        ) { Text("Keluar dari Akun", fontWeight = FontWeight.Bold) }
        Text("Terima kasih telah menggunakan A/I Coffee Shop & Food.", color = p.muted, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 12.dp))
    }
}

@Composable
internal fun AccountInfoRow(label: String, value: String) {
    val p = LocalCoffeePalette.current
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = p.muted, fontSize = 11.sp)
        Text(value, color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
internal fun EmptyCard(text: String) {
    val p = LocalCoffeePalette.current
    Card(Modifier.fillMaxWidth().padding(vertical = 12.dp), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
        Text(text, modifier = Modifier.padding(16.dp), color = p.muted, fontSize = 13.sp)
    }
}
