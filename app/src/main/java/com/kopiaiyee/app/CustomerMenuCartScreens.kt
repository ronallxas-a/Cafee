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
import androidx.compose.material.icons.rounded.Stars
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
import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.IconButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.graphics.graphicsLayer
import retrofit2.HttpException


internal fun menuCategoryIcon(category: String): ImageVector {
    val name = category.trim().lowercase(Locale.ROOT)
    return when {
        name == "semua" || name == "all" -> Icons.Rounded.GridView
        name.contains("non-kopi") || name.contains("non kopi") || name.contains("nonkopi") ||
            name.contains("matcha") || name.contains("teh") || name.contains("tea") ||
            name.contains("jus") || name.contains("juice") || name.contains("minum") ||
            name.contains("drink") || name.contains("susu") || name.contains("coklat") -> Icons.Rounded.LocalDrink
        name.contains("kopi") || name.contains("coffee") || name.contains("espresso") ||
            name.contains("latte") || name.contains("arabika") || name.contains("brew") -> Icons.Rounded.LocalCafe
        name.contains("pastry") || name.contains("roti") || name.contains("kue") ||
            name.contains("cake") || name.contains("bakery") || name.contains("dessert") -> Icons.Rounded.BakeryDining
        name.contains("snack") || name.contains("camil") || name.contains("cemil") ||
            name.contains("goreng") || name.contains("kentang") -> Icons.Rounded.Fastfood
        name.contains("makan") || name.contains("food") || name.contains("nasi") ||
            name.contains("mie") || name.contains("pasta") || name.contains("rice") ||
            name.contains("meal") || name.contains("dapur") -> Icons.Rounded.Restaurant
        else -> Icons.Rounded.RestaurantMenu
    }
}

@Composable
internal fun MenuPage(
    items: List<MenuItemDto>,
    categories: List<CategoryDto>,
    isInitialLoading: Boolean = false,
    isOfflineError: Boolean = false,
    lastUpdatedTime: String = "14:32 WIB",
    favoriteIds: Set<Long> = emptySet(),
    cartItemCount: Int = 0,
    cartTotalRupiah: Long = 0L,
    coinBalance: Int = 0,
    isLoggedInCustomer: Boolean = false,
    onOpenCoins: () -> Unit = {},
    onToggleFavorite: (Long) -> Unit = {},
    onOpenCart: () -> Unit = {},
    onOpenSavedOrders: () -> Unit = {},
    onRetryLoad: () -> Unit = {},
    onAdd: (MenuItemDto) -> Unit
) {
    if (isInitialLoading && items.isEmpty()) {
        CustomerLoadingCatalogSkeleton()
        return
    }
    if (isOfflineError && items.isEmpty()) {
        CustomerOfflineConnectionState(
            lastUpdatedTime = lastUpdatedTime,
            onRetry = onRetryLoad,
            onOpenSavedOrders = onOpenSavedOrders
        )
        return
    }
    val p = LocalCoffeePalette.current
    val context = LocalContext.current
    val reduceMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var searchText by remember { mutableStateOf("") }
    val categoryNames = remember(categories) { listOf("Semua") + categories.map { it.name }.distinct() }
    val categoryCounts = remember(items, categories) {
        val map = mutableMapOf("Semua" to items.size)
        categories.forEach { cat ->
            map[cat.name] = items.count { it.categoryName.equals(cat.name, ignoreCase = true) }
        }
        map
    }
    val signatureItems = remember(items) {
        val available = items.filter { (it.isAvailable ?: 1) != 0 && (it.stock ?: 0) > 0 }
        val featuredOrDiscount = available.filter { (it.isFeatured ?: 0) == 1 || it.discountPercentValue() > 0 }
        (if (featuredOrDiscount.isNotEmpty()) featuredOrDiscount else available).take(5)
    }
    val heroFeaturedItem = remember(signatureItems) {
        signatureItems.firstOrNull { it.galleryImageUrls().isNotEmpty() } ?: signatureItems.firstOrNull()
    }
    val filtered = remember(items, selectedCategory, searchText) {
        items.filter { item ->
            (selectedCategory == "Semua" || item.categoryName == selectedCategory) &&
                    (searchText.isBlank() || item.name.contains(searchText, ignoreCase = true) || (item.description?.contains(searchText, ignoreCase = true) == true))
        }
    }
    val chunkedRows = remember(filtered) { filtered.chunked(2) }
    val isSearching = searchText.isNotBlank()
    val listState = rememberLazyListState()
    val heroParallaxPx by remember(reduceMotion) {
        derivedStateOf {
            if (reduceMotion) 0f
            else if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset.toFloat().coerceAtMost(360f)
            else 360f
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(horizontal = 15.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                top = 13.dp,
                bottom = if (cartItemCount > 0) 92.dp else 18.dp
            )
        ) {
            item(key = "menu_hero_and_search") {
                Column {
                    if (isSearching) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(onClick = { searchText = "" }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Kembali ke katalog",
                                    tint = p.ink
                                )
                            }
                            Column {
                                Text(
                                    text = if (filtered.isNotEmpty()) "Hasil Pencarian" else "Pencarian",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = p.ink,
                                    fontFamily = CoffeeDisplayFont
                                )
                                Text(
                                    text = if (filtered.isNotEmpty()) "${filtered.size} menu cocok dengan kata kunci" else "Tidak ada hasil",
                                    color = p.muted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    } else {
                        Card(
                            onClick = onOpenCoins,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, PurrCaramel.copy(alpha = 0.28f)),
                            colors = CardDefaults.cardColors(containerColor = Color(0xF5FFF5E8)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White)
                                        .border(1.dp, PurrCaramel.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Stars,
                                        contentDescription = null,
                                        tint = PurrCaramel,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isLoggedInCustomer) "Saldo $coinBalance Koin · Khusus Aplikasi" else "Keuntungan Aplikasi · Diskon & Koin",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PurrBrownDeep
                                    )
                                    Text(
                                        text = "Belanja min. ${rupiah(COIN_MIN_ORDER_RUPIAH)} dapat +$COINS_PER_THRESHOLD Koin tukar diskon atau menu gratis.",
                                        fontSize = 11.sp,
                                        color = p.muted,
                                        lineHeight = 15.sp
                                    )
                                }
                                Text(
                                    text = if (coinBalance > 0) "Tukar ›" else "Info ›",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PurrCaramel
                                )
                            }
                        }
                        CustomerLayeredMenuHero(
                            featuredItem = heroFeaturedItem,
                            scrollOffsetPx = heroParallaxPx,
                            reduceMotion = reduceMotion,
                            onAction = { heroFeaturedItem?.let(onAdd) }
                        )
                    }
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        singleLine = true,
                        placeholder = { Text("Cari kopi, non-kopi, makanan...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = p.muted
                            )
                        },
                        trailingIcon = if (searchText.isNotBlank()) {
                            {
                                IconButton(onClick = { searchText = "" }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Hapus pencarian",
                                        tint = p.muted
                                    )
                                }
                            }
                        } else null,
                        shape = RoundedCornerShape(999.dp),
                        colors = p.textFieldColors()
                    )
                    if (!isSearching) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Menu Kopi A/I",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.5).sp,
                                color = p.ink
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color.White.copy(alpha = 0.9f))
                                    .border(1.dp, p.cardBorder, RoundedCornerShape(999.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${filtered.size} menu",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PurrBrownDeep
                                )
                            }
                        }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            categoryNames.forEach { category ->
                                val isSelected = selectedCategory == category
                                val count = categoryCounts[category] ?: 0
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedCategory = category },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = menuCategoryIcon(category),
                                            contentDescription = null,
                                            tint = if (isSelected) Color.White else PurrCaramel,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            if (count > 0) "$category ($count)" else category,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isSelected,
                                        borderColor = p.cardBorder,
                                        selectedBorderColor = PurrCaramel
                                    ),
                                    colors = p.chipColors()
                                )
                            }
                        }
                    }
                }
            }

            // Rak Horizontal Signature (variasi ritme lateral sebelum grid vertikal katalog)
            if (!isSearching && selectedCategory == "Semua" && signatureItems.size >= 2) {
                item(key = "signature_shelf") {
                    Column(modifier = Modifier.padding(top = 2.dp, bottom = 14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = "Pilihan Barista",
                                fontWeight = FontWeight.Bold,
                                color = p.ink,
                                fontSize = 17.sp,
                                fontFamily = CoffeeDisplayFont,
                                modifier = Modifier.weight(1f)
                            )
                            Text("Geser ›", fontSize = 11.sp, color = p.muted, fontWeight = FontWeight.Medium)
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(signatureItems, key = { "sig_${it.id}" }) { sig ->
                                SignatureShelfCard(
                                    item = sig,
                                    onAdd = { onAdd(sig) }
                                )
                            }
                        }
                    }
                }
            }

            if (!isSearching) {
                item(key = "catalog_section_header") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = if (selectedCategory == "Semua") "Katalog Kedai" else selectedCategory,
                            fontWeight = FontWeight.Bold,
                            color = p.ink,
                            fontSize = 17.sp,
                            fontFamily = CoffeeDisplayFont,
                            modifier = Modifier.weight(1f)
                        )
                        Text("${filtered.size} pilihan", fontSize = 11.sp, color = p.muted)
                    }
                }
            }

            if (isSearching) {
                item {
                    if (filtered.isEmpty()) {
                        CustomerEmptySearchState(
                            searchQuery = searchText,
                            categories = categoryNames,
                            onSelectCategory = { cat ->
                                selectedCategory = cat
                                searchText = ""
                            },
                            onBackToCatalog = {
                                searchText = ""
                                selectedCategory = "Semua"
                            }
                        )
                    } else {
                        CustomerSearchResultsSection(
                            searchQuery = searchText,
                            results = filtered,
                            onClearSearch = { searchText = "" },
                            onAddMenu = { item -> onAdd(item) },
                            onSeeAllInCatalog = { searchText = "" }
                        )
                    }
                }
            } else if (filtered.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = CardShapeMedium,
                        border = p.cardBorderStroke(),
                        colors = CardDefaults.cardColors(containerColor = p.card)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(CoffeeSpacing.Lg),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(CoffeeSpacing.Sm)
                        ) {
                            Text(
                                text = if (selectedCategory != "Semua") {
                                    "Belum ada menu pada kategori $selectedCategory."
                                } else {
                                    "Menu belum tersedia saat ini. Coba muat ulang katalog."
                                },
                                color = p.muted,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = {
                                    if (selectedCategory != "Semua") selectedCategory = "Semua"
                                    else onRetryLoad()
                                },
                                shape = ButtonShape,
                                modifier = Modifier.heightIn(min = CoffeeSpacing.TouchMin),
                                colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
                            ) {
                                Text(
                                    text = if (selectedCategory != "Semua") "Tampilkan Semua Menu" else "Muat Ulang Katalog",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                items(chunkedRows, key = { row -> row.joinToString("_") { it.id.toString() } }) { rowItems ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowItems.forEach { item ->
                            MenuProductCard(
                                item = item,
                                isFavorite = item.id in favoriteIds,
                                onToggleFavorite = { onToggleFavorite(item.id) },
                                onAdd = { onAdd(item) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        if (cartItemCount > 0) {
            Surface(
                onClick = onOpenCart,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(999.dp),
                color = p.ctaBg,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCart,
                            contentDescription = null,
                            tint = p.ctaText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "$cartItemCount menu · ${rupiah(cartTotalRupiah)}",
                            color = p.ctaText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Buka Keranjang",
                            color = p.ctaText.copy(alpha = 0.92f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = p.ctaText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dimensional Layered Hero (scroll-craft): 3 bidang gerak terpisah (latar, subjek/uap, tipografi)
 * dengan scrim lokal hanya di belakang teks dan tetap utuh saat reduce-motion aktif.
 */
@Composable
private fun CustomerLayeredMenuHero(
    featuredItem: MenuItemDto?,
    scrollOffsetPx: Float,
    reduceMotion: Boolean,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val featuredPhotoUrl = remember(featuredItem?.imageUrl, featuredItem?.imageUrls) {
        featuredItem?.galleryImageUrls()?.firstOrNull()?.let { ApiClient.resolveMenuImageUrl(it) }
    }
    var heroBitmap by remember(featuredPhotoUrl) {
        mutableStateOf(featuredPhotoUrl?.let(MenuImageMemoryCache::get))
    }
    LaunchedEffect(featuredPhotoUrl) {
        if (heroBitmap == null && !featuredPhotoUrl.isNullOrBlank()) {
            heroBitmap = withContext(Dispatchers.IO) { loadOrFetchMenuImage(context, featuredPhotoUrl) }
        }
    }
    val steamAnim = rememberInfiniteTransition(label = "hero_steam")
    val steamDrift by steamAnim.animateFloat(
        initialValue = if (reduceMotion) 0f else 2f,
        targetValue = if (reduceMotion) 0f else -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_steam_drift"
    )
    val parallaxFactor = if (reduceMotion) 0f else 1f
    val heroProgress = (scrollOffsetPx / 320f).coerceIn(0f, 1f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(172.dp),
        shape = CardShapeLarge,
        border = BorderStroke(1.dp, EspressoBorder),
        colors = CardDefaults.cardColors(containerColor = EspressoCanvas),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Plane 1: Background espresso + ambient warm glow (gerak paling pelan)
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationY = scrollOffsetPx * 0.28f * parallaxFactor
                    }
            ) {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF1F130D), Color(0xFF3A2316), Color(0xFF28180F)),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(RoastGold.copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(size.width * 0.80f, size.height * 0.45f),
                        radius = size.maxDimension * 0.52f
                    ),
                    center = Offset(size.width * 0.80f, size.height * 0.45f),
                    radius = size.maxDimension * 0.52f
                )
            }

            // Plane 2: Subject visual — foto menu unggulan atau logo berlapis (gerak menengah + scale halus)
            val photo = heroBitmap
            if (photo != null) {
                Image(
                    bitmap = photo,
                    contentDescription = featuredItem?.name ?: "Menu unggulan KopiAIYee",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth(0.56f)
                        .fillMaxSize()
                        .graphicsLayer {
                            translationY = scrollOffsetPx * 0.48f * parallaxFactor
                            val s = 1f + (heroProgress * 0.06f * parallaxFactor)
                            scaleX = s
                            scaleY = s
                        }
                )
                // Scrim lokal hanya pada transisi ke area teks kiri (bukan overlay gelap penuh)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to Color(0xFF1F130D),
                                0.48f to Color(0xF01F130D),
                                0.76f to Color(0x551F130D),
                                1.0f to Color.Transparent
                            )
                        )
                )
            } else {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 16.dp)
                        .size(104.dp)
                        .graphicsLayer {
                            translationY = scrollOffsetPx * 0.45f * parallaxFactor
                            val s = 1f + (heroProgress * 0.05f * parallaxFactor)
                            scaleX = s
                            scaleY = s
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_coffee_ai_steam),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(CoffeePeach.copy(alpha = 0.85f)),
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { translationY = steamDrift }
                    )
                    Image(
                        painter = painterResource(id = R.drawable.logo_coffee_ai_cup),
                        contentDescription = "Ilustrasi cangkir KopiAIYee",
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(CoffeePaper),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Plane 3: Foreground typography & direct CTA (tanpa eyebrow/kicker di atas heading)
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(0.68f)
                    .padding(horizontal = 18.dp, vertical = 16.dp)
                    .graphicsLayer {
                        translationY = -scrollOffsetPx * 0.08f * parallaxFactor
                        alpha = (1f - heroProgress * 0.25f * parallaxFactor).coerceIn(0.75f, 1f)
                    },
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Waktunya Rehat\nSejenak",
                        color = CoffeePaper,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 25.sp,
                        fontFamily = CoffeeDisplayFont
                    )
                    Text(
                        text = featuredItem?.let { "${it.name} · ${rupiah(it.salePriceRupiah())}" }
                            ?: "Racikan arabika & sajian dapur hangat dibuat segar.",
                        color = CoffeePeach,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                if (featuredItem != null) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        onClick = onAction,
                        shape = RoundedCornerShape(12.dp),
                        color = RoastGold,
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Pesan Pilihan Ini",
                                color = EspressoCanvas,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SignatureShelfCard(
    item: MenuItemDto,
    onAdd: () -> Unit
) {
    val p = LocalCoffeePalette.current
    Card(
        onClick = onAdd,
        modifier = Modifier.width(232.dp),
        shape = CardShapeMedium,
        border = BorderStroke(1.dp, p.cardBorder),
        colors = CardDefaults.cardColors(containerColor = p.card),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MenuThumbnailBadge(item = item, size = 62.dp, cornerRadius = 13.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.categoryName ?: "Signature",
                    fontSize = 10.sp,
                    color = p.muted,
                    maxLines = 1
                )
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = rupiah(item.salePriceRupiah()),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = p.inkSecondary
                    )
                    if (item.discountPercentValue() > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(p.dangerBg)
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "-${item.discountPercentValue()}%",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.dangerText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun MenuProductArtwork(
    item: MenuItemDto,
    background: Color,
    fallbackIcon: ImageVector = menuCategoryIcon(item.categoryName ?: item.name),
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null
) {
    val p = LocalCoffeePalette.current
    val galleryUrls = remember(item.imageUrl, item.imageUrls) { item.galleryImageUrls() }
    MenuPhotoCarousel(
        urls = galleryUrls,
        contentDescription = item.name,
        fallbackIcon = fallbackIcon,
        background = background,
        modifier = Modifier.fillMaxWidth().aspectRatio(1.15f).padding(start = 8.dp, end = 8.dp, top = 8.dp).clip(RoundedCornerShape(14.dp)),
        overlay = {
            if ((item.isFeatured ?: 0) == 1) {
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp)
                        .background(p.ctaBg, RoundedCornerShape(20.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Favorit", fontSize = 9.sp, color = p.ctaText, fontWeight = FontWeight.Bold)
                }
            }
            if ((item.isAvailable ?: 1) == 0 || (item.stock ?: 0) <= 0) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                        .background(CoffeeRed, RoundedCornerShape(20.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text("SEDANG KOSONG", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                }
            } else if (onToggleFavorite != null) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(p.card.copy(alpha = 0.92f))
                            .border(1.dp, p.cardBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isFavorite) "Hapus ${item.name} dari favorit" else "Simpan ${item.name} ke favorit",
                            tint = if (isFavorite) CoffeeRed else p.inkSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    )
}

@Composable
internal fun MenuPhotoCarousel(
    urls: List<String>,
    contentDescription: String,
    fallbackEmoji: String = "",
    fallbackIcon: ImageVector? = null,
    background: Color,
    modifier: Modifier = Modifier,
    overlay: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit = {}
) {
    val p = LocalCoffeePalette.current
    val context = LocalContext.current
    val resolvedUrls = remember(urls) { urls.mapNotNull { ApiClient.resolveMenuImageUrl(it) }.distinct().take(5) }
    var currentIndex by remember(resolvedUrls) { mutableIntStateOf(0) }
    val currentUrl = resolvedUrls.getOrNull(currentIndex)
    var imageBitmap by remember(currentUrl) { mutableStateOf(currentUrl?.let(MenuImageMemoryCache::get)) }
    LaunchedEffect(currentUrl) {
        val cached = currentUrl?.let(MenuImageMemoryCache::get)
        imageBitmap = if (cached != null) {
            cached
        } else if (currentUrl.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) { loadOrFetchMenuImage(context, currentUrl) }
        }
    }
    val boxModifier = if (resolvedUrls.size > 1) {
        modifier.background(background).pointerInput(resolvedUrls.size) {
            var drag = 0f
            detectHorizontalDragGestures(
                onHorizontalDrag = { _, amount -> drag += amount },
                onDragEnd = {
                    if (drag < -35f) currentIndex = (currentIndex + 1) % resolvedUrls.size
                    else if (drag > 35f) currentIndex = (currentIndex - 1 + resolvedUrls.size) % resolvedUrls.size
                    drag = 0f
                },
                onDragCancel = { drag = 0f }
            )
        }
    } else {
        modifier.background(background)
    }
    Box(
        modifier = boxModifier,
        contentAlignment = Alignment.Center
    ) {
        val image = imageBitmap
        if (image != null) {
            Image(image, contentDescription = contentDescription, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Icon(
                imageVector = fallbackIcon ?: Icons.Rounded.LocalCafe,
                contentDescription = contentDescription,
                tint = p.accent.copy(alpha = 0.78f),
                modifier = Modifier.size(40.dp)
            )
        }
        overlay.invoke(this)
        if (resolvedUrls.size > 1) {
            Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 7.dp).background(Color(0x66000000), CircleShape).padding(horizontal = 7.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                resolvedUrls.indices.forEach { index ->
                    Box(Modifier.size(if (index == currentIndex) 7.dp else 5.dp).background(if (index == currentIndex) Color.White else Color(0x99FFFFFF), CircleShape))
                }
            }
        }
    }
}

@Composable
internal fun MenuProductCard(
    item: MenuItemDto,
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalCoffeePalette.current
    val category = item.categoryName ?: "Menu"
    val artColor = if (p.isDark) p.cardHighlight else Color(0xFFECE5DC)
    val unavailable = (item.isAvailable ?: 1) == 0 || (item.stock ?: 0) <= 0
    val stock = item.stock ?: 0
    val tempOptions = remember(item.categoryName, item.temperatureOptions) {
        if (item.isDrink()) item.availableTemperatureOptions() else emptyList()
    }
    Card(
        modifier = modifier.padding(bottom = 11.dp),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, if (p.isDark) p.cardBorder else Color.White.copy(alpha = 0.95f)),
        colors = CardDefaults.cardColors(containerColor = if (p.isDark) p.card else Color.White.copy(alpha = 0.97f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            MenuProductArtwork(
                item = item,
                background = artColor,
                fallbackIcon = menuCategoryIcon(item.categoryName ?: item.name),
                isFavorite = isFavorite,
                onToggleFavorite = onToggleFavorite
            )
            Column(Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 10.dp)) {
                Text(
                    text = item.name,
                    fontSize = 13.5.sp,
                    color = p.ink,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp
                )
                if (item.discountPercentValue() > 0) {
                    Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(rupiah(item.priceRupiah()), fontSize = 10.sp, color = p.muted, textDecoration = TextDecoration.LineThrough)
                        Text("-${item.discountPercentValue()}%", fontSize = 9.5.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.background(Color(0xFFB92626), RoundedCornerShape(999.dp)).padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                    Text(rupiah(item.salePriceRupiah()), fontSize = 13.5.sp, color = p.inkSecondary, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 2.dp))
                } else {
                    Text(rupiah(item.priceRupiah()), fontSize = 13.5.sp, color = p.inkSecondary, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 3.dp))
                }
                if (!item.description.isNullOrBlank()) {
                    Text(
                        text = item.description,
                        fontSize = 10.5.sp,
                        color = p.muted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 14.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tempOptions.take(2).forEach { temp ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(p.cardHighlight)
                                .border(1.dp, p.cardBorder, RoundedCornerShape(999.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (temp == "hot") "Panas" else "Dingin",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.inkSecondary
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (unavailable || stock <= 5) p.dangerBg else p.cardHighlight)
                            .border(1.dp, if (unavailable || stock <= 5) p.dangerText.copy(alpha = 0.25f) else p.cardBorder, RoundedCornerShape(999.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (unavailable) "Kosong" else "Stok $stock",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (unavailable || stock <= 5) p.dangerText else p.inkSecondary
                        )
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(category, fontSize = 10.5.sp, color = p.muted, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Button(
                        onClick = onAdd,
                        enabled = !unavailable,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.heightIn(min = 36.dp).minimumInteractiveComponentSize(),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
                    ) { Text(if (unavailable) "Kosong" else "+ Tambah", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1) }
                }
            }
        }
    }
}

@Composable
internal fun MenuOptionsDialog(
    item: MenuItemDto, serviceType: String, temperature: String, cup: String, quantity: String,
    onTemperature: (String) -> Unit, onCup: (String) -> Unit, onQuantity: (String) -> Unit,
    onDismiss: () -> Unit, onAdd: () -> Unit
) {
    var itemNote by remember(item.id) { mutableStateOf("") }
    CustomerMenuOptionsSheetDialog(
        item = item,
        serviceType = serviceType,
        temperature = temperature,
        cup = cup,
        quantity = quantity,
        itemNote = itemNote,
        onTemperature = onTemperature,
        onCup = onCup,
        onQuantity = onQuantity,
        onItemNote = { itemNote = it },
        onDismiss = onDismiss,
        onAdd = onAdd
    )
}

@Composable
internal fun CartPage(
    cart: List<CartLine>, menuItems: List<MenuItemDto>, serviceType: String, tableNumber: String,
    paymentMethod: String, customerName: String, orderNotes: String, isStaffOrder: Boolean, busy: Boolean,
    onCustomerName: (String) -> Unit, onServiceType: (String) -> Unit, onTableNumber: (String) -> Unit,
    onPaymentMethod: (String) -> Unit, onNotes: (String) -> Unit, onAddMenu: (MenuItemDto) -> Unit,
    onIncrement: (CartLine) -> Unit, onDecrement: (CartLine) -> Unit, onRemove: (CartLine) -> Unit, onSubmit: () -> Unit,
    transferDestinations: List<TransferDestinationDto> = emptyList(),
    selectedTransferDestinationId: Long? = null,
    onSelectTransferDestination: (Long) -> Unit = {},
    coinBalance: Int = 0,
    coinRewardType: String = "none",
    redeemCoins: Int = 0,
    selectedFreeRewardMenuId: Long? = null,
    freeRewardTemperature: String = "hot",
    onCoinRewardType: (String) -> Unit = {},
    onRedeemCoins: (Int) -> Unit = {},
    onSelectFreeRewardMenu: (MenuItemDto) -> Unit = {},
    onFreeRewardTemperature: (String) -> Unit = {},
    onExploreMenu: () -> Unit = {}
) {
    val selectedFreeMenu = remember(menuItems, selectedFreeRewardMenuId) {
        menuItems.firstOrNull { it.id == selectedFreeRewardMenuId }
    }
    val hasOrderableItems = cart.isNotEmpty() || (!isStaffOrder && coinRewardType == "free_item" && selectedFreeMenu != null)
    if (!isStaffOrder && cart.isEmpty() && coinRewardType != "free_item") {
        CustomerEmptyCartState(
            frequentItems = menuItems,
            coinBalance = coinBalance,
            onRedeemCoinFreeMenu = { onCoinRewardType("free_item") },
            onExploreMenu = onExploreMenu,
            onSeePromo = onExploreMenu,
            onQuickAdd = onAddMenu
        )
        return
    }
    val p = LocalCoffeePalette.current
    val cartTotal = remember(cart, serviceType) { cart.sumOf { it.lineTotal(serviceType) } }
    val maxDiscountCoins = remember(coinBalance, cartTotal) { maxRedeemableDiscountCoins(coinBalance, cartTotal) }
    val effectiveRedeemCoins = if (!isStaffOrder && coinRewardType == "discount") redeemCoins.coerceIn(0, maxDiscountCoins) else 0
    val coinDiscountRupiah = effectiveRedeemCoins * RUPIAH_PER_COIN
    val total = (cartTotal - coinDiscountRupiah).coerceAtLeast(0L)
    val estimatedEarned = if (!isStaffOrder) estimateEarnedCoins(total) else 0
    var rewardCategory by remember { mutableStateOf("Minuman") }
    val rewardMenus = remember(menuItems) {
        menuItems.filter { (it.isAvailable ?: 1) != 0 && (it.stock ?: 0) > 0 }
    }
    val staffQuickMenus = if (isStaffOrder) menuItems else emptyList()
    val chunkedMenus = remember(staffQuickMenus) { staffQuickMenus.chunked(2) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 15.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 15.dp)
    ) {
        item {
            Column {
                Text(
                    if (isStaffOrder) "Buat Pesanan Meja / Walk-in" else "Keranjang & Checkout",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = CoffeeDisplayFont,
                    color = p.ink
                )
                Text(
                    if (isStaffOrder) "Pencatatan cepat pesanan di meja atau kasir." else "Lengkapi detail penyajian & metode pembayaran.",
                    fontSize = 12.sp,
                    color = p.muted,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Field("Nama pelanggan", customerName, onCustomerName)
                Text("Jenis pesanan", fontWeight = FontWeight.SemiBold, color = p.ink, modifier = Modifier.padding(top = 6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = serviceType == "takeaway", onClick = { onServiceType("takeaway") }, label = { Text("Takeaway") }, colors = p.chipColors())
                    FilterChip(selected = serviceType == "dine_in", onClick = { onServiceType("dine_in") }, label = { Text("Makan di tempat") }, colors = p.chipColors())
                }
                if (serviceType == "dine_in") Field("Nomor meja (opsional)", tableNumber, onTableNumber)
                if (!isStaffOrder) {
                    Text("Pembayaran", fontWeight = FontWeight.SemiBold, color = p.ink, modifier = Modifier.padding(top = 8.dp))
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = paymentMethod == "cash", onClick = { onPaymentMethod("cash") }, label = { Text("Bayar di Kasir") }, colors = p.chipColors())
                        FilterChip(selected = paymentMethod == "bank_transfer", onClick = { onPaymentMethod("bank_transfer") }, label = { Text("Transfer") }, colors = p.chipColors())
                        FilterChip(selected = false, onClick = {}, enabled = false, label = { Text("QRIS · Belum tersedia") })
                        FilterChip(selected = false, onClick = {}, enabled = false, label = { Text("E-Wallet · Belum tersedia") })
                    }
                    if (paymentMethod == "bank_transfer") {
                        Text("Pilih tujuan transfer", fontWeight = FontWeight.SemiBold, color = p.ink, modifier = Modifier.padding(top = 10.dp))
                        Text("Tujuan yang tersedia dikelola oleh Admin Utama.", color = p.muted, fontSize = 11.sp)
                        if (transferDestinations.isEmpty()) {
                            EmptyCard("Belum ada tujuan transfer aktif. Silakan hubungi Admin.")
                        } else {
                            transferDestinations.forEach { destination ->
                                val isChosen = selectedTransferDestinationId == destination.id
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp).clickable { onSelectTransferDestination(destination.id) },
                                    shape = InputShape,
                                    border = BorderStroke(if (isChosen) 1.5.dp else 1.dp, if (isChosen) CoffeeBrown else p.cardBorder),
                                    colors = CardDefaults.cardColors(containerColor = if (isChosen) p.cardHighlight else p.card),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = isChosen, onClick = { onSelectTransferDestination(destination.id) })
                                        Column(Modifier.weight(1f)) {
                                            Text(transferProviderLabel(destination.provider), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("Atas nama ${destination.accountName}", color = p.muted, fontSize = 11.sp)
                                            Text(destination.accountNumber, color = p.accent, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Text("QRIS dan E-Wallet belum tersedia untuk simulasi ini.", color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
                    }
                } else Text("Pesanan staf menggunakan pembayaran tunai di kasir.", color = p.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
            }
        }
        if (chunkedMenus.isNotEmpty()) {
            item {
                Text("Tap cepat menu", fontWeight = FontWeight.Bold, color = p.ink, fontSize = 15.sp, modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))
            }
            items(chunkedMenus, key = { row -> "qm_" + row.joinToString("_") { it.id.toString() } }) { rowItems ->
                Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowItems.forEach { item ->
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = InputShape,
                            border = p.cardBorderStroke(),
                            colors = CardDefaults.cardColors(containerColor = p.card)
                        ) {
                            Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(item.name, fontWeight = FontWeight.Bold, color = p.ink, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${rupiah(item.salePriceRupiah())} · Stok ${item.stock ?: 0}", color = p.muted, fontSize = 10.sp)
                                OutlinedButton(
                                    onClick = { onAddMenu(item) },
                                    enabled = (item.stock ?: 0) > 0,
                                    modifier = Modifier.fillMaxWidth().height(34.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) { Text(if ((item.stock ?: 0) > 0) "+ Tambah" else "Habis", fontSize = 11.sp) }
                            }
                        }
                    }
                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        item {
            Text("Rincian pesanan", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = p.ink, modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))
            if (cart.isEmpty()) EmptyCard("Keranjang masih kosong. Tambahkan menu terlebih dahulu.")
        }
        items(cart, key = { line -> "cart_${line.menu.id}_${line.temperature.orEmpty()}_${line.cupType}" }) { line ->
            Card(Modifier.fillMaxWidth().padding(bottom = 8.dp), shape = CardShapeMedium, border = p.cardBorderStroke(), colors = CardDefaults.cardColors(containerColor = p.card)) {
                Column(Modifier.padding(12.dp)) {
                    Text(orderLineDescription(line.menu.name, line.temperature, if (serviceType == "takeaway" && line.isDrink()) line.cupType else null, line.quantity), fontWeight = FontWeight.SemiBold, color = p.ink)
                    Text("Harga ${rupiah(line.menu.salePriceRupiah())} × ${line.quantity}", fontSize = 12.sp, color = p.muted)
                    if (line.menu.discountPercentValue() > 0) Text("Diskon ${line.menu.discountPercentValue()}% · harga normal ${rupiah(line.menu.priceRupiah())}", fontSize = 11.sp, color = p.successText)
                    if (serviceType == "takeaway" && line.isDrink()) Text("Tambahan cup: ${rupiah(line.cupExtra(serviceType))} × ${line.quantity} ${if (line.cupType == "premium") "(premium)" else "(biasa)"}", fontSize = 12.sp, color = p.muted)
                    Row(Modifier.fillMaxWidth().padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(rupiah(line.lineTotal(serviceType)), modifier = Modifier.weight(1f), color = p.accent, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { onDecrement(line) }) { Text("−", color = p.ink) }
                        Text("${line.quantity}", color = p.ink, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { onIncrement(line) }) { Text("+", color = p.ink) }
                        TextButton(onClick = { onRemove(line) }) { Text("Hapus", color = p.dangerText) }
                    }
                }
            }
        }
        item {
            Column {
                Field("Catatan pesanan (opsional)", orderNotes, onNotes)
                if (!isStaffOrder) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                        shape = CardShapeMedium,
                        border = BorderStroke(1.dp, RoastGold.copy(alpha = 0.75f)),
                        colors = CardDefaults.cardColors(containerColor = p.card)
                    ) {
                        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("🪙 Koin Loyalitas Aplikasi", fontWeight = FontWeight.Bold, color = p.ink, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                Box(
                                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(p.cardHighlight).padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Text("$coinBalance Koin", color = p.accent, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                }
                            }
                            Text("1 Koin = ${rupiah(RUPIAH_PER_COIN)} diskon · atau tukar minuman/makanan gratis.", fontSize = 11.sp, color = p.muted)
                            if (coinBalance > 0) {
                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    FilterChip(selected = coinRewardType == "none", onClick = { onCoinRewardType("none") }, label = { Text("Tidak Pakai", fontSize = 11.sp) }, colors = p.chipColors())
                                    FilterChip(selected = coinRewardType == "discount", onClick = { onCoinRewardType("discount") }, enabled = maxDiscountCoins > 0, label = { Text("Tukar Diskon", fontSize = 11.sp) }, colors = p.chipColors())
                                    FilterChip(selected = coinRewardType == "free_item", onClick = { onCoinRewardType("free_item") }, label = { Text("Menu Gratis", fontSize = 11.sp) }, colors = p.chipColors())
                                }
                                if (coinRewardType == "discount" && maxDiscountCoins > 0) {
                                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(5, 10, 20, maxDiscountCoins).distinct().filter { it in 1..maxDiscountCoins }.forEach { preset ->
                                            val lbl = if (preset == maxDiscountCoins) "Maks ($preset)" else "$preset Koin"
                                            FilterChip(selected = effectiveRedeemCoins == preset, onClick = { onRedeemCoins(preset) }, label = { Text(lbl, fontSize = 11.sp) }, colors = p.chipColors())
                                        }
                                    }
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text("Potongan koin: -${rupiah(coinDiscountRupiah)}", color = p.successText, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                        TextButton(onClick = { onRedeemCoins((effectiveRedeemCoins - 1).coerceAtLeast(1)) }, enabled = effectiveRedeemCoins > 1) { Text("−", color = p.ink) }
                                        Text("$effectiveRedeemCoins", fontWeight = FontWeight.Bold, color = p.ink)
                                        TextButton(onClick = { onRedeemCoins((effectiveRedeemCoins + 1).coerceAtMost(maxDiscountCoins)) }, enabled = effectiveRedeemCoins < maxDiscountCoins) { Text("+", color = p.ink) }
                                    }
                                } else if (coinRewardType == "free_item") {
                                    Text("Katalog hadiah koin", fontSize = 15.sp, color = p.ink, fontWeight = FontWeight.Bold)
                                    Text("Pilih hadiah lalu selesaikan checkout untuk menukar koin. Hadiah langsung digunakan pada pesanan ini.", fontSize = 11.sp, color = p.inkSecondary)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("Minuman", "Makanan").forEach { category ->
                                            FilterChip(selected = rewardCategory == category, onClick = { rewardCategory = category }, label = { Text("$category gratis") }, colors = p.chipColors())
                                        }
                                    }
                                    val categoryRewards = rewardMenus.filter { it.isDrink() == (rewardCategory == "Minuman") }
                                    if (categoryRewards.isEmpty()) Text("Hadiah kategori ini sedang tidak tersedia.", color = p.muted, fontSize = 12.sp)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(categoryRewards, key = { "reward_${it.id}" }) { rewardItem ->
                                            val cost = rewardItem.freeRewardCoinCost()
                                            val canAfford = coinBalance >= cost
                                            val isChosen = selectedFreeRewardMenuId == rewardItem.id
                                            Card(
                                                onClick = { if (canAfford) onSelectFreeRewardMenu(rewardItem) },
                                                enabled = canAfford,
                                                modifier = Modifier.width(152.dp),
                                                shape = RoundedCornerShape(13.dp),
                                                border = BorderStroke(if (isChosen) 1.8.dp else 1.dp, if (isChosen) CoffeeBrown else p.cardBorder),
                                                colors = CardDefaults.cardColors(containerColor = if (isChosen) p.cardHighlight else p.cardAlt)
                                            ) {
                                                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    Text(rewardItem.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (canAfford) p.ink else p.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(rewardItem.categoryName ?: "Menu", fontSize = 10.sp, color = p.muted)
                                                    Text(
                                                        if (canAfford) "🎁 GRATIS · $cost Koin" else "Butuh $cost Koin",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (canAfford) p.successText else p.dangerText
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (selectedFreeMenu != null && selectedFreeMenu.isDrink()) {
                                        val temps = selectedFreeMenu.availableTemperatureOptions()
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text("Suhu menu gratis:", fontSize = 11.sp, color = p.muted)
                                            temps.forEach { t ->
                                                FilterChip(
                                                    selected = freeRewardTemperature == t,
                                                    onClick = { onFreeRewardTemperature(t) },
                                                    label = { Text(temperatureLabel(t), fontSize = 11.sp) },
                                                    colors = p.chipColors()
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Text("Belum ada koin. Pesan min. ${rupiah(COIN_MIN_ORDER_RUPIAH)} di aplikasi untuk mulai mengumpulkan koin!", fontSize = 11.sp, color = p.muted)
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (estimatedEarned > 0) p.successBg else p.cardAlt)
                            .border(1.dp, if (estimatedEarned > 0) p.successText.copy(alpha = 0.35f) else p.cardBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = if (estimatedEarned > 0) {
                                "🎉 Pesanan aplikasi ini mendapat +$estimatedEarned Koin setelah pembayaran dikonfirmasi kasir!"
                            } else {
                                "🪙 Tambah ${rupiah((COIN_MIN_ORDER_RUPIAH - total).coerceAtLeast(0L))} lagi di aplikasi untuk mendapat +$COINS_PER_THRESHOLD Koin Reward."
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (estimatedEarned > 0) p.successText else p.inkSecondary
                        )
                    }
                }
                Card(Modifier.fillMaxWidth().padding(vertical = 10.dp), shape = CardShapeMedium, border = BorderStroke(1.dp, CoffeeOutline), colors = CardDefaults.cardColors(containerColor = p.cardHighlight)) {
                    Column(Modifier.padding(15.dp)) {
                        if (coinDiscountRupiah > 0) {
                            Text("Potongan koin: -${rupiah(coinDiscountRupiah)} ($effectiveRedeemCoins Koin)", color = p.successText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        if (!isStaffOrder && coinRewardType == "free_item" && selectedFreeMenu != null) {
                            Text("🎁 Gratis 1× ${selectedFreeMenu.name} (${selectedFreeMenu.freeRewardCoinCost()} Koin)", color = p.successText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("Total sementara", color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(rupiah(total), color = p.accent, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Harga final akan dihitung ulang oleh server.", color = p.muted, fontSize = 11.sp)
                    }
                }
                Button(onClick = onSubmit, enabled = !busy && hasOrderableItems, modifier = Modifier.fillMaxWidth().height(50.dp), shape = ButtonShape, colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)) {
                    Text(if (isStaffOrder) "Simpan & Terbitkan Pesanan" else "Konfirmasi & Buat Pesanan", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(25.dp))
            }
        }
    }
}

@Composable
internal fun CustomerCartTabContent(
    token: String,
    currentPhone: String,
    scope: kotlinx.coroutines.CoroutineScope,
    loading: Boolean,
    cart: List<CartLine>,
    menuItems: List<MenuItemDto>,
    serviceType: String,
    tableNumber: String,
    paymentMethod: String,
    customerName: String,
    orderNotes: String,
    activeTransferDestinations: List<TransferDestinationDto>,
    selectedTransferDestinationId: Long?,
    coinBalance: Int,
    coinRewardType: String,
    redeemCoins: Int,
    selectedFreeRewardMenuId: Long?,
    freeRewardTemperature: String,
    onSetLoading: (Boolean) -> Unit,
    onSetMessage: (String, Boolean) -> Unit,
    onSetAuthScreen: (String) -> Unit,
    onSetActiveTab: (String) -> Unit,
    onUpdateCart: (List<CartLine>) -> Unit,
    onUpdateCustomerName: (String) -> Unit,
    onUpdateServiceType: (String) -> Unit,
    onUpdateTableNumber: (String) -> Unit,
    onUpdatePaymentMethod: (String) -> Unit,
    onUpdateOrderNotes: (String) -> Unit,
    onUpdateSelectedTransferDestinationId: (Long?) -> Unit,
    onUpdateCoinRewardType: (String) -> Unit,
    onUpdateRedeemCoins: (Int) -> Unit,
    onUpdateFreeRewardMenu: (Long?, String) -> Unit,
    onRefreshCoins: () -> Unit,
    onUpdateMyOrders: (List<OrderDto>) -> Unit,
    onOpenMenuOptions: (MenuItemDto) -> Unit
) {
    val cartTotal = remember(cart, serviceType) { cart.sumOf { it.lineTotal(serviceType) } }
    val maxDiscountCoins = remember(coinBalance, cartTotal) { maxRedeemableDiscountCoins(coinBalance, cartTotal) }
    val effectiveRedeemCoins = if (coinRewardType == "discount") redeemCoins.coerceIn(0, maxDiscountCoins) else 0
    val selectedFreeMenu = remember(menuItems, selectedFreeRewardMenuId) { menuItems.firstOrNull { it.id == selectedFreeRewardMenuId } }
    val finalEstimatedTotal = (cartTotal - effectiveRedeemCoins * RUPIAH_PER_COIN).coerceAtLeast(0L)

    CartPage(
        cart = cart, menuItems = menuItems, serviceType = serviceType, tableNumber = tableNumber,
        paymentMethod = paymentMethod, customerName = customerName, orderNotes = orderNotes,
        isStaffOrder = false, busy = loading,
        onCustomerName = { onUpdateCustomerName(it) }, onServiceType = { onUpdateServiceType(it) },
        onTableNumber = { onUpdateTableNumber(it) }, onPaymentMethod = { onUpdatePaymentMethod(it) }, onNotes = { onUpdateOrderNotes(it) },
        transferDestinations = activeTransferDestinations,
        selectedTransferDestinationId = selectedTransferDestinationId,
        onSelectTransferDestination = { onUpdateSelectedTransferDestinationId(it) },
        coinBalance = coinBalance,
        coinRewardType = coinRewardType,
        redeemCoins = effectiveRedeemCoins,
        selectedFreeRewardMenuId = selectedFreeRewardMenuId,
        freeRewardTemperature = freeRewardTemperature,
        onCoinRewardType = { nextMode ->
            onUpdateCoinRewardType(nextMode)
            if (nextMode == "discount") {
                onUpdateRedeemCoins(minOf(10, maxDiscountCoins).coerceAtLeast(if (maxDiscountCoins > 0) 1 else 0))
            } else if (nextMode == "free_item" && selectedFreeRewardMenuId == null) {
                val firstEligible = menuItems.firstOrNull { (it.isAvailable ?: 1) != 0 && (it.stock ?: 0) > 0 && coinBalance >= it.freeRewardCoinCost() }
                if (firstEligible != null) {
                    onUpdateFreeRewardMenu(firstEligible.id, firstEligible.availableTemperatureOptions().firstOrNull() ?: "hot")
                }
            }
        },
        onRedeemCoins = { onUpdateRedeemCoins(it) },
        onSelectFreeRewardMenu = { item ->
            onUpdateFreeRewardMenu(item.id, item.availableTemperatureOptions().firstOrNull() ?: "hot")
        },
        onFreeRewardTemperature = { temp -> onUpdateFreeRewardMenu(selectedFreeRewardMenuId, temp) },
        onExploreMenu = { onSetActiveTab("Menu") },
        onAddMenu = { item -> onOpenMenuOptions(item) },
        onIncrement = { line -> onUpdateCart(cart.map { if (sameLine(it, line)) it.copy(quantity = it.quantity + 1) else it }) },
        onDecrement = { line -> onUpdateCart(cart.mapNotNull { if (sameLine(it, line)) if (it.quantity <= 1) null else it.copy(quantity = it.quantity - 1) else it }) },
        onRemove = { line -> onUpdateCart(cart.filterNot { sameLine(it, line) }) },
        onSubmit = customerSubmit@{
            if (token.isBlank()) {
                onSetMessage("Silakan masuk atau daftar akun untuk mengirim pesanan. Keranjang Anda tetap tersimpan.", false)
                onSetAuthScreen("login")
                return@customerSubmit
            }
            if (customerName.isBlank()) { onSetMessage("Isi nama pelanggan.", true); return@customerSubmit }
            val usingFreeItem = coinRewardType == "free_item" && selectedFreeMenu != null
            val usingDiscount = coinRewardType == "discount" && effectiveRedeemCoins > 0
            if (cart.isEmpty() && !usingFreeItem) { onSetMessage("Keranjang masih kosong.", true); return@customerSubmit }
            if (coinRewardType == "free_item" && selectedFreeMenu == null) {
                onSetMessage("Pilih minuman atau makanan gratis yang ingin ditukar dengan koin.", true)
                return@customerSubmit
            }
            val effectivePaymentMethod = if (finalEstimatedTotal == 0L) "cash" else paymentMethod
            if (effectivePaymentMethod == "bank_transfer" && selectedTransferDestinationId == null) {
                onSetMessage("Pilih tujuan transfer yang tersedia terlebih dahulu.", true)
                return@customerSubmit
            }
            scope.launch {
                onSetLoading(true)
                try {
                    val payload = CreateOrderRequest(
                        customerName = customerName.trim(), customerPhone = currentPhone.ifBlank { null },
                        serviceType = serviceType, tableNumber = tableNumber.trim().ifBlank { null },
                        notes = orderNotes.trim().ifBlank { null }, paymentMethod = effectivePaymentMethod,
                        items = cart.map { line -> CreateOrderItemRequest(line.menu.id, line.quantity, if (line.isDrink()) line.temperature else null, if (serviceType == "takeaway" && line.isDrink()) line.cupType else null) },
                        transferDestinationId = if (effectivePaymentMethod == "bank_transfer") selectedTransferDestinationId else null,
                        orderChannel = "app",
                        coinRewardType = when {
                            usingFreeItem -> "free_item"
                            usingDiscount -> "discount"
                            else -> null
                        },
                        redeemCoins = if (usingDiscount) effectiveRedeemCoins else null,
                        freeRewardMenuItemId = if (usingFreeItem) selectedFreeMenu?.id else null,
                        freeRewardTemperature = if (usingFreeItem && selectedFreeMenu?.isDrink() == true) freeRewardTemperature else null,
                        freeRewardCupType = if (usingFreeItem && serviceType == "takeaway" && selectedFreeMenu?.isDrink() == true) "regular" else null
                    )
                    val response = ApiClient.service.createCustomerOrder("Bearer $token", payload)
                    if (response.success) {
                        val createdOrderNo = response.data?.orderNumber ?: ""
                        val rewardNote = response.data?.coinRewardSummary?.let { " ($it)" }.orEmpty()
                        val orderPrompt = if (effectivePaymentMethod == "bank_transfer") {
                            "Pesanan $createdOrderNo berhasil dibuat$rewardNote. Menunggu persetujuan pembayaran dari Admin/Kasir agar pesanan diterima & dibuat."
                        } else {
                            "Pesanan $createdOrderNo berhasil dibuat$rewardNote. Harap konfirmasi/bayar di kasir agar pesanan diterima & dibuat."
                        }
                        onSetMessage(orderPrompt, false)
                        onUpdateCart(emptyList()); onUpdateOrderNotes("")
                        onUpdateCoinRewardType("none"); onUpdateRedeemCoins(0); onUpdateFreeRewardMenu(null, "hot")
                        onRefreshCoins()
                        onSetActiveTab("Pesanan")
                        onUpdateMyOrders(ApiClient.service.getMyOrders("Bearer $token").data)
                    } else onSetMessage(response.message ?: "Pesanan gagal dibuat.", true)
                } catch (e: Exception) { onSetMessage(apiError(e), true) }
                finally { onSetLoading(false) }
            }
        }
    )
}
