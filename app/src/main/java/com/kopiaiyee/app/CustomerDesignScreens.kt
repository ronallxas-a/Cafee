package com.kopiaiyee.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kopiaiyee.app.network.ApiClient
import com.kopiaiyee.app.network.MenuItemDto
import com.kopiaiyee.app.network.OrderDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun MenuThumbnailBadge(
    item: MenuItemDto,
    size: Dp,
    cornerRadius: Dp = 12.dp
) {
    val p = LocalCoffeePalette.current
    val context = LocalContext.current
    val resolvedUrl = remember(item.imageUrl, item.imageUrls) {
        item.galleryImageUrls().firstOrNull()?.let { ApiClient.resolveMenuImageUrl(it) }
    }
    var bitmap by remember(resolvedUrl) { mutableStateOf(resolvedUrl?.let(MenuImageMemoryCache::get)) }
    LaunchedEffect(resolvedUrl) {
        if (bitmap == null && !resolvedUrl.isNullOrBlank()) {
            bitmap = withContext(Dispatchers.IO) { loadOrFetchMenuImage(context, resolvedUrl) }
        }
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(p.cardHighlight)
            .border(1.dp, p.cardBorder, RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center
    ) {
        val image = bitmap
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = menuCategoryIcon(item.categoryName ?: item.name),
                contentDescription = item.name,
                tint = p.accent,
                modifier = Modifier.size(size * 0.48f)
            )
        }
    }
}

/**
 * Customer - 12 Keranjang Kosong (Frame 2772)
 */
@Composable
internal fun CustomerEmptyCartState(
    frequentItems: List<MenuItemDto>,
    coinBalance: Int = 0,
    onRedeemCoinFreeMenu: () -> Unit = {},
    onExploreMenu: () -> Unit,
    onSeePromo: () -> Unit,
    onQuickAdd: (MenuItemDto) -> Unit
) {
    val p = LocalCoffeePalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Keranjang",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = CoffeeDisplayFont,
                color = p.ink
            )
            Text(
                text = "Belum ada pesanan dipilih",
                fontSize = 12.sp,
                color = p.muted,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(p.cardHighlight)
                .border(1.dp, p.cardBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ShoppingCart,
                contentDescription = "Keranjang kosong",
                tint = p.accent,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Keranjangmu masih kosong",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = CoffeeDisplayFont,
            color = p.ink,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Tambahkan kopi atau camilan favoritmu, lalu lanjutkan ke pembayaran. Pesanan bisa diantar ke meja atau dibungkus.",
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = p.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, start = 8.dp, end = 8.dp)
        )

        Spacer(modifier = Modifier.height(26.dp))

        Button(
            onClick = onExploreMenu,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = ButtonShape,
            colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
        ) {
            Text("Jelajahi Menu", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        if (coinBalance > 0) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onRedeemCoinFreeMenu,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = ButtonShape,
                border = BorderStroke(1.2.dp, RoastGold)
            ) {
                Text("🪙 Punya $coinBalance Koin · Tukar Menu Gratis", color = p.inkSecondary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        TextButton(
            onClick = onSeePromo,
            modifier = Modifier.padding(top = 6.dp)
        ) {
            Text("Lihat promo hari ini", color = p.accent, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(18.dp))

        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Sering dipesan",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = p.ink,
                modifier = Modifier.padding(bottom = 2.dp)
            )
            val quickList = frequentItems.take(2)
            quickList.forEach { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, p.cardBorder),
                    colors = CardDefaults.cardColors(containerColor = p.card)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MenuThumbnailBadge(item = item, size = 44.dp, cornerRadius = 11.dp)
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
                                text = rupiah(item.salePriceRupiah()),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = p.inkSecondary
                            )
                        }
                        Surface(
                            onClick = { onQuickAdd(item) },
                            shape = RoundedCornerShape(10.dp),
                            color = p.cardHighlight,
                            border = BorderStroke(1.dp, p.cardBorder),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = "+ Tambah",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.inkSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Customer - 04 Favorite (Frame 85) & Customer - 13 Favorit Kosong (Frame 2805)
 */
@Composable
internal fun CustomerFavoritesPage(
    menuItems: List<MenuItemDto>,
    favoriteIds: Set<Long>,
    onToggleFavorite: (Long) -> Unit,
    onAddMenu: (MenuItemDto) -> Unit,
    onExploreMenu: () -> Unit,
    onSeeBestSellers: () -> Unit,
    productCardContent: @Composable (MenuItemDto, Modifier) -> Unit
) {
    val p = LocalCoffeePalette.current
    val favoriteItems = remember(menuItems, favoriteIds) {
        menuItems.filter { it.id in favoriteIds }
    }
    if (favoriteItems.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Favorit",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = CoffeeDisplayFont,
                    color = p.ink
                )
                Text(
                    text = "0 menu tersimpan",
                    fontSize = 12.sp,
                    color = p.muted,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(p.cardHighlight)
                    .border(1.dp, p.cardBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.FavoriteBorder,
                    contentDescription = "Belum ada menu favorit",
                    tint = p.accent,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Belum ada menu favorit",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = CoffeeDisplayFont,
                color = p.ink,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Ketuk ikon hati pada kartu menu untuk menyimpannya di sini. Menu favorit membuat pemesanan berikutnya lebih cepat.",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = p.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, start = 8.dp, end = 8.dp)
            )

            Spacer(modifier = Modifier.height(26.dp))

            Button(
                onClick = onExploreMenu,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = ButtonShape,
                colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
            ) {
                Text("Cari Menu Favorit", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            TextButton(
                onClick = onSeeBestSellers,
                modifier = Modifier.padding(top = 6.dp)
            ) {
                Text("Lihat menu terlaris", color = p.accent, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(18.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Cara menyimpan favorit",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.ink,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, p.cardBorder),
                    colors = CardDefaults.cardColors(containerColor = p.card)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("1.  Buka katalog atau detail menu.", fontSize = 12.sp, color = p.muted)
                        Text("2.  Ketuk ikon hati di kanan atas kartu.", fontSize = 12.sp, color = p.muted)
                        Text("3.  Menu tersimpan otomatis di tab Favorit.", fontSize = 12.sp, color = p.muted)
                    }
                }
            }
        }
    } else {
        val chunked = remember(favoriteItems) { favoriteItems.chunked(2) }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 15.dp),
            contentPadding = PaddingValues(vertical = 15.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(bottom = 12.dp)) {
                    Text(
                        text = "Menu Favorit Saya",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = CoffeeDisplayFont,
                        color = p.ink
                    )
                    Text(
                        text = "${favoriteItems.size} menu yang sering kamu pesan ulang",
                        fontSize = 12.sp,
                        color = p.muted,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            items(chunked, key = { row -> "fav_" + row.joinToString("_") { it.id.toString() } }) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { item ->
                        productCardContent(item, Modifier.weight(1f))
                    }
                    if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Customer - 14 Riwayat Kosong (Frame 2828)
 */
@Composable
internal fun CustomerEmptyOrdersState(
    selectedTab: String,
    activeCount: Int,
    doneCount: Int,
    cancelledCount: Int,
    onSelectTab: (String) -> Unit,
    onOrderNow: () -> Unit,
    onCheckOrderCode: () -> Unit
) {
    val p = LocalCoffeePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 9.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(p.cardHighlight)
                .border(1.dp, p.cardBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                contentDescription = "Belum ada pesanan",
                tint = p.accent,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Belum ada pesanan",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = CoffeeDisplayFont,
            color = p.ink,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Pesanan pertamamu akan muncul di sini lengkap dengan status, estimasi siap, dan nota digital.",
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = p.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, start = 12.dp, end = 12.dp)
        )

        Spacer(modifier = Modifier.height(26.dp))

        Button(
            onClick = onOrderNow,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = ButtonShape,
            colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
        ) {
            Text("Pesan Sekarang", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        TextButton(
            onClick = onCheckOrderCode,
            modifier = Modifier.padding(top = 6.dp)
        ) {
            Text("Punya kode pesanan? Cek status", color = p.accent, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}

/**
 * Customer - 15 Hasil Pencarian (Frame 2851)
 */
@Composable
internal fun CustomerSearchResultsSection(
    searchQuery: String,
    results: List<MenuItemDto>,
    onClearSearch: () -> Unit,
    onAddMenu: (MenuItemDto) -> Unit,
    onSeeAllInCatalog: () -> Unit
) {
    val p = LocalCoffeePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${results.size} hasil untuk “$searchQuery”",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = p.muted
            )
            TextButton(onClick = onClearSearch) {
                Text("Reset Pencarian", fontSize = 12.sp, color = p.accent, fontWeight = FontWeight.Bold)
            }
        }

        results.forEachIndexed { index, item ->
            val unavailable = (item.isAvailable ?: 1) == 0 || (item.stock ?: 0) <= 0
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, p.cardBorder),
                colors = CardDefaults.cardColors(containerColor = p.card)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MenuThumbnailBadge(item = item, size = 68.dp, cornerRadius = 14.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if ((item.isFeatured ?: 0) == 1 || index == 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(p.successBg)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "TERLARIS",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = p.successText
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${item.categoryName ?: "Menu"} · ${if (item.isDrink()) "Dingin / Panas" else "Sajian Hangat"}",
                            fontSize = 11.sp,
                            color = p.muted,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = rupiah(item.salePriceRupiah()),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = p.inkSecondary
                            )
                            Surface(
                                onClick = { if (!unavailable) onAddMenu(item) },
                                enabled = !unavailable,
                                shape = RoundedCornerShape(10.dp),
                                color = if (unavailable) p.dangerBg else p.cardHighlight,
                                border = BorderStroke(1.dp, if (unavailable) p.dangerText.copy(alpha = 0.35f) else p.cardBorder),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = if (unavailable) "Kosong" else "+ Tambah",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (unavailable) p.dangerText else p.inkSecondary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        TextButton(
            onClick = onSeeAllInCatalog,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Lihat semua di katalog",
                    color = p.accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = p.accent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Customer - 16 Pencarian Kosong (Frame 2894)
 */
@Composable
internal fun CustomerEmptySearchState(
    searchQuery: String,
    categories: List<String>,
    onSelectCategory: (String) -> Unit,
    onBackToCatalog: () -> Unit
) {
    val p = LocalCoffeePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(p.warningBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.SearchOff,
                contentDescription = "Menu tidak ditemukan",
                tint = p.warningText,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Menu tidak ditemukan",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = CoffeeDisplayFont,
            color = p.ink,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Tidak ada hasil untuk “$searchQuery”. Coba kata kunci lain atau telusuri kategori di bawah.",
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = p.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp, start = 12.dp, end = 12.dp)
        )

        Spacer(modifier = Modifier.height(22.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Coba kategori",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = p.ink,
                modifier = Modifier.padding(bottom = 10.dp)
            )
            val suggestionChips = listOf("Kopi", "Non-Kopi", "Pastry", "Snack")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                suggestionChips.forEach { targetCat ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            val matched = categories.firstOrNull { it.contains(targetCat, ignoreCase = true) } ?: "Semua"
                            onSelectCategory(matched)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = menuCategoryIcon(targetCat),
                                contentDescription = null,
                                tint = p.accent,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = targetCat,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = p.chipColors()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onBackToCatalog,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = ButtonShape,
            colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
        ) {
            Text("Kembali ke Katalog", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

/**
 * Customer - 17 Memuat Katalog (Frame 2923)
 */
@Composable
internal fun CustomerLoadingCatalogSkeleton() {
    val p = LocalCoffeePalette.current
    val skeletonColor = p.cardHighlight
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Katalog Menu",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = CoffeeDisplayFont,
            color = p.ink
        )
        Text(
            text = "Memuat menu terbaru…",
            fontSize = 12.sp,
            color = p.muted
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(p.card)
                .border(1.dp, p.cardBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .width(150.dp)
                    .height(13.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(skeletonColor)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(84.dp, 76.dp, 92.dp, 80.dp).forEach { w ->
                Box(
                    modifier = Modifier
                        .width(w)
                        .height(34.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(p.cardAlt)
                        .border(1.dp, p.cardBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(w - 28.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(skeletonColor)
                    )
                }
            }
        }

        repeat(3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                repeat(2) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(140.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, p.cardBorder),
                        colors = CardDefaults.cardColors(containerColor = p.card)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(skeletonColor)
                            )
                            Box(
                                modifier = Modifier
                                    .width(104.dp)
                                    .height(9.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(skeletonColor)
                            )
                            Box(
                                modifier = Modifier
                                    .width(70.dp)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(skeletonColor)
                            )
                            Box(
                                modifier = Modifier
                                    .width(54.dp)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(skeletonColor)
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = p.accent
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Menyiapkan menu · biasanya 1–2 detik",
                fontSize = 12.sp,
                color = p.muted
            )
        }
    }
}

/**
 * Customer - 18 Pembayaran Kedaluwarsa (Frame 2976)
 */
@Composable
internal fun CustomerExpiredPaymentCard(
    order: OrderDto,
    deadlineTime: String,
    onCreateNewOrder: () -> Unit,
    onContactCashier: () -> Unit
) {
    val p = LocalCoffeePalette.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = CardShapeLarge,
        border = BorderStroke(1.dp, p.dangerText.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(containerColor = p.cardAlt)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(
                        text = "Status Pembayaran",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = CoffeeDisplayFont,
                        color = p.ink
                    )
                    Text(
                        text = "Pesanan ${order.orderNumber}",
                        fontSize = 12.sp,
                        color = p.muted
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(p.dangerBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Pembayaran kedaluwarsa",
                    tint = p.dangerText,
                    modifier = Modifier.size(34.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Pembayaran kedaluwarsa",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = CoffeeDisplayFont,
                color = p.ink,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Batas waktu 15 menit terlewati, jadi pesanan dibatalkan otomatis dan stok dikembalikan ke kedai.",
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = p.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, p.cardBorder),
                colors = CardDefaults.cardColors(containerColor = p.card)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("No. Pesanan", fontSize = 12.sp, color = p.muted)
                        Text(order.orderNumber, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = p.ink)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Batas waktu", fontSize = 12.sp, color = p.muted)
                        Text(deadlineTime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total", fontSize = 12.sp, color = p.muted)
                        Text(rupiah(order.totalRupiah()), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = p.ink)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Status", fontSize = 12.sp, color = p.muted)
                        Text("Dibatalkan · stok kembali", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = p.dangerText)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onCreateNewOrder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = ButtonShape,
                colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
            ) {
                Text("Buat Pesanan Baru", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            OutlinedButton(
                onClick = onContactCashier,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .height(48.dp),
                shape = ButtonShape,
                border = BorderStroke(1.dp, p.cardBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = p.inkSecondary)
            ) {
                Text("Hubungi Kasir untuk bantuan", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }

            Text(
                text = "Dana tidak terpotong. Kamu bisa memesan ulang kapan saja.",
                fontSize = 11.sp,
                color = p.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}

/**
 * Customer - 19 Koneksi Terputus (Frame 3005)
 */
@Composable
internal fun CustomerOfflineConnectionState(
    lastUpdatedTime: String,
    onRetry: () -> Unit,
    onOpenSavedOrders: () -> Unit
) {
    val p = LocalCoffeePalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Koneksi",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = CoffeeDisplayFont,
                color = p.ink
            )
            Text(
                text = "Tidak terhubung ke server kedai",
                fontSize = 12.sp,
                color = p.muted,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(p.warningBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.WifiOff,
                contentDescription = "Tidak ada koneksi",
                tint = p.warningText,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Tidak ada koneksi",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = CoffeeDisplayFont,
            color = p.ink,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Periksa Wi-Fi atau koneksi server lokal. Pesanan yang sudah dibuat tetap tersimpan di perangkat.",
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = p.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, p.cardBorder),
            colors = CardDefaults.cardColors(containerColor = p.card)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = p.warningText,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "Menunggu koneksi",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.ink
                    )
                    Text(
                        text = "Terakhir diperbarui $lastUpdatedTime",
                        fontSize = 11.sp,
                        color = p.muted,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = ButtonShape,
            colors = ButtonDefaults.buttonColors(containerColor = p.ctaBg, contentColor = p.ctaText)
        ) {
            Text("Coba Lagi", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        OutlinedButton(
            onClick = onOpenSavedOrders,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .height(48.dp),
            shape = ButtonShape,
            border = BorderStroke(1.dp, p.cardBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = p.inkSecondary)
        ) {
            Text("Buka pesanan tersimpan", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }

        Text(
            text = "Pembayaran tidak akan diproses selama offline.",
            fontSize = 11.sp,
            color = p.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 14.dp)
        )
    }
}

/**
 * Customer - 09 Detail Pesanan Live Tracker Card (3 tahap: Diterima, Kasir, Barista — tanpa antrian antar)
 */
@Composable
internal fun CustomerActiveOrderTrackerCard(
    order: OrderDto,
    etaText: String,
    baristaAndTableText: String
) {
    val isPaid = order.isPaid()
    val isCompleted = order.isCompleted()
    val step2Done = isPaid || isCompleted
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.2.dp, CoffeeCaramel),
        colors = CardDefaults.cardColors(containerColor = CoffeeDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Status Pesanan Anda",
                        color = CoffeePaper,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = if (isCompleted) "Pesanan sudah siap · Akan segera diantar" else "Pembaruan otomatis langsung dari kedai",
                        color = if (isCompleted) CoffeeGreenLight else CoffeePeach,
                        fontSize = 11.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (step2Done) CoffeeGreen else CoffeeOrange)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = when {
                            isCompleted -> "SELESAI"
                            isPaid -> "PROSES LIVE"
                            else -> "MENUNGGU"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF2E1F16))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        if (isCompleted) "Status" else "Estimasi siap",
                        color = CoffeeCaramel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (isCompleted) "Selesai · Tinggal diantar" else etaText,
                        color = if (isCompleted) CoffeeGreenLight else CoffeePaper,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Barista", color = CoffeeCaramel, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Text(baristaAndTableText, color = CoffeePeach, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF281A12))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val step3Active = isPaid && !isCompleted

                TrackerStepNode(label = "Diterima", status = "Selesai", done = true, active = false)
                TrackerStepNode(
                    label = "Kasir",
                    status = if (step2Done) "Lunas" else "Menunggu",
                    done = step2Done,
                    active = !step2Done
                )
                TrackerStepNode(
                    label = "Barista",
                    status = when {
                        isCompleted -> "Selesai"
                        step3Active -> "Diracik"
                        else -> "Antre"
                    },
                    done = isCompleted,
                    active = step3Active
                )
            }
        }
    }
}

@Composable
private fun TrackerStepNode(
    label: String,
    status: String,
    done: Boolean,
    active: Boolean
) {
    val icon = when {
        done -> Icons.Rounded.CheckCircle
        active -> Icons.Rounded.RadioButtonChecked
        else -> Icons.Rounded.RadioButtonUnchecked
    }
    val tint = when {
        done -> CoffeeGreenLight
        active -> CoffeeOrangeLight
        else -> MutedTextDark
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = "$label: $status",
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Text(label, color = CoffeePaper, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(status, color = tint, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
    }
}


@Composable
internal fun AdminMoreMenuDialog(
    activeTab: String,
    ingredientOpnameSession: com.kopiaiyee.app.network.IngredientOpnameSessionDto?,
    restockRequests: List<com.kopiaiyee.app.network.RestockDto>,
    ingredients: List<com.kopiaiyee.app.network.IngredientDto>,
    menuItems: List<MenuItemDto>,
    menuRecipes: List<com.kopiaiyee.app.network.RecipeIngredientDto>,
    preparationRecipes: List<com.kopiaiyee.app.network.PreparationRecipeLineDto>,
    onDismiss: () -> Unit,
    onSelectTab: (String) -> Unit,
    onOpenOpnameApproval: () -> Unit,
    onOpenRestockApproval: () -> Unit,
    onOpenRecipeValidation: () -> Unit,
    onOpenPrepRecipeValidation: () -> Unit,
    onOpenLowStockIngredients: () -> Unit,
    onOpenWebQr: () -> Unit = {},
    onLogout: () -> Unit
) {
    val palette = LocalCoffeePalette.current
    data class MoreMenuEntry(
        val destination: String,
        val subtitle: String,
        val icon: androidx.compose.ui.graphics.vector.ImageVector
    )
    val groupedDestinations = listOf(
        "Inventaris & Audit" to listOf(
            MoreMenuEntry("Bahan & Resep", "Komposisi menu, HPP & produksi", Icons.Rounded.RestaurantMenu),
            MoreMenuEntry("Stock Opname", "Hitung fisik & validasi selisih stok", androidx.compose.material.icons.Icons.AutoMirrored.Rounded.FactCheck),
            MoreMenuEntry("Riwayat Stok", "Catatan keluar-masuk persediaan", Icons.Rounded.History),
            MoreMenuEntry("Daftar Belanja", "Rencana belanja kebutuhan bulanan", Icons.Rounded.ShoppingCart),
            MoreMenuEntry("Restok", "Persetujuan permintaan restok", Icons.Rounded.Inventory2)
        ),
        "Keuangan & Tim" to listOf(
            MoreMenuEntry("Pembayaran & Tujuan Transfer", "Transaksi & rekening pembayaran", Icons.Rounded.AccountBalanceWallet),
            MoreMenuEntry("QR Pesanan Web", "Cetak & bagikan barcode pesanan Chrome/Safari", Icons.Rounded.QrCode2),
            MoreMenuEntry("Pegawai", "Kelola staf & jadwal bertugas harian", Icons.Rounded.Groups),
            MoreMenuEntry("Akun", "Profil Admin Utama & info sesi", Icons.Rounded.Person)
        )
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        tonalElevation = 0.dp,
        shape = CardShapeLarge,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.cardHighlight)
                        .border(1.dp, palette.cardBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        "Menu Lainnya",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = palette.ink
                    )
                    Text(
                        "Navigasi operasional & manajemen kedai",
                        fontSize = 11.sp,
                        color = palette.muted
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                groupedDestinations.forEachIndexed { index, (groupTitle, entries) ->
                    Text(
                        groupTitle.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = palette.accent,
                        modifier = Modifier.padding(top = if (index == 0) 2.dp else 10.dp, bottom = 2.dp)
                    )
                    entries.forEach { entry ->
                        val isSelected = activeTab == entry.destination
                        val isEntryOpnamePending = entry.destination == "Stock Opname" && ingredientOpnameSession?.status.equals("pending_approval", ignoreCase = true)
                        val entryPendingRestocks = if (entry.destination == "Restok") {
                            restockRequests.count {
                                it.status.equals("pending", ignoreCase = true) ||
                                    it.status.equals("approved", ignoreCase = true)
                            }
                        } else 0
                        val entryLowIngredients = if (entry.destination == "Bahan & Resep") {
                            ingredients.count {
                                val cur = it.currentStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
                                val min = it.minimumStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
                                val crit = it.criticalStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
                                val threshold = maxOf(min, crit)
                                it.isActive != 0 && (cur <= 0.0 || (threshold > 0.0 && cur <= threshold))
                            }
                        } else 0
                        val entryUnvalidatedRecipes = if (entry.destination == "Bahan & Resep") {
                            val menuCount = menuItems.count { m -> m.recipeStatus != "validated" && menuRecipes.any { it.menuItemId == m.id } }
                            val prepCount = ingredients.count { ing -> ing.isActive != 0 && ing.ingredientType == "semi_finished" && ing.preparationRecipeStatus != "validated" && preparationRecipes.any { it.semiFinishedIngredientId == ing.id } }
                            menuCount + prepCount
                        } else 0
                        val hasEntryAlert = isEntryOpnamePending || entryPendingRestocks > 0 || entryLowIngredients > 0 || entryUnvalidatedRecipes > 0
                        val entryBadgeLabel = when {
                            isEntryOpnamePending -> "PERLU DISETUJUI"
                            entryPendingRestocks > 0 -> "$entryPendingRestocks RESTOK"
                            entryUnvalidatedRecipes > 0 -> "$entryUnvalidatedRecipes VALIDASI"
                            entryLowIngredients > 0 -> "$entryLowIngredients STOK KRITIS"
                            else -> ""
                        }
                        val entryAlertSubtitle = when {
                            isEntryOpnamePending -> "Ada request opname menunggu Setujui / Tolak"
                            entryPendingRestocks > 0 -> "Ada $entryPendingRestocks permintaan restok menunggu tindakan"
                            entryUnvalidatedRecipes > 0 && entryLowIngredients > 0 -> "$entryUnvalidatedRecipes resep perlu validasi · $entryLowIngredients bahan stok kritis"
                            entryUnvalidatedRecipes > 0 -> "Ada $entryUnvalidatedRecipes resep menunggu validasi Admin/Supervisor"
                            entryLowIngredients > 0 -> "Ada $entryLowIngredients bahan siap pakai dengan stok menipis/habis"
                            else -> entry.subtitle
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    when {
                                        entry.destination == "Stock Opname" && isEntryOpnamePending -> onOpenOpnameApproval()
                                        entry.destination == "Restok" && entryPendingRestocks > 0 -> onOpenRestockApproval()
                                        entry.destination == "Bahan & Resep" && entryUnvalidatedRecipes > 0 -> {
                                            val hasMenuRecipe = menuItems.any { m -> m.recipeStatus != "validated" && menuRecipes.any { it.menuItemId == m.id } }
                                            if (hasMenuRecipe) onOpenRecipeValidation() else onOpenPrepRecipeValidation()
                                        }
                                        entry.destination == "Bahan & Resep" && entryLowIngredients > 0 -> onOpenLowStockIngredients()
                                        entry.destination == "QR Pesanan Web" -> onOpenWebQr()
                                        else -> onSelectTab(entry.destination)
                                    }
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) palette.cardHighlight else palette.cardAlt,
                            border = BorderStroke(
                                1.dp,
                                if (hasEntryAlert) palette.warningText else if (isSelected) palette.accent else palette.cardBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(if (isSelected) palette.ctaBg else palette.cardHighlight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = entry.icon,
                                        contentDescription = entry.destination,
                                        tint = if (isSelected) palette.ctaText else palette.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            entry.destination,
                                            color = if (isSelected) palette.inkSecondary else palette.ink,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (hasEntryAlert) {
                                            Box(
                                                modifier = Modifier
                                                    .background(CoffeeRed, RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    entryBadgeLabel,
                                                    color = Color.White,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        entryAlertSubtitle,
                                        color = if (hasEntryAlert) palette.warningText else palette.muted,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = if (isSelected) palette.accent else palette.muted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 6.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onLogout),
                    shape = RoundedCornerShape(14.dp),
                    color = palette.dangerBg.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, palette.dangerText.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(palette.dangerText.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "Keluar akun",
                                tint = palette.dangerText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Keluar Akun",
                                color = palette.dangerText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                "Akhiri sesi Admin Utama di perangkat ini",
                                color = palette.dangerText.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = ButtonShape,
                border = BorderStroke(1.dp, palette.cardBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.inkSecondary)
            ) {
                Text("Tutup", fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
internal fun ManagerNotificationCenterDialog(
    currentRole: String,
    ingredientOpnameSession: com.kopiaiyee.app.network.IngredientOpnameSessionDto?,
    restockRequests: List<com.kopiaiyee.app.network.RestockDto>,
    staffOrders: List<OrderDto>,
    menuItems: List<MenuItemDto>,
    menuRecipes: List<com.kopiaiyee.app.network.RecipeIngredientDto>,
    ingredients: List<com.kopiaiyee.app.network.IngredientDto>,
    preparationRecipes: List<com.kopiaiyee.app.network.PreparationRecipeLineDto>,
    warehouseItems: List<com.kopiaiyee.app.network.WarehouseItemDto>,
    onDismiss: () -> Unit,
    onOpenOpnameApproval: () -> Unit,
    onOpenRestockApproval: () -> Unit,
    onOpenOrdersApproval: () -> Unit,
    onOpenRecipeValidation: (Long) -> Unit,
    onOpenPrepRecipeValidation: (Long) -> Unit,
    onOpenLowStockIngredients: (Long) -> Unit,
    onNavigateTarget: (String) -> Unit
) {
    val palette = LocalCoffeePalette.current
    val isAdminUser = currentRole == "admin"
    val pendingSession = ingredientOpnameSession?.takeIf {
        it.status.equals("pending_approval", ignoreCase = true)
    }
    val dialogPendingRestocks = if (isAdminUser) {
        restockRequests.filter {
            it.status.equals("pending", ignoreCase = true) ||
                it.status.equals("approved", ignoreCase = true)
        }
    } else emptyList()
    val dialogUnpaidOrders = if (isAdminUser) {
        staffOrders.filter { !it.isPaid() }
    } else emptyList()
    val dialogUnvalidatedMenus = menuItems.filter { menu ->
        menu.recipeStatus != "validated" && menuRecipes.any { it.menuItemId == menu.id }
    }
    val dialogUnvalidatedPreps = ingredients.filter { ing ->
        ing.isActive != 0 &&
            ing.ingredientType == "semi_finished" &&
            ing.preparationRecipeStatus != "validated" &&
            preparationRecipes.any { it.semiFinishedIngredientId == ing.id }
    }
    val dialogLowIngredients = ingredients.filter {
        val cur = it.currentStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
        val min = it.minimumStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
        val crit = it.criticalStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
        val threshold = maxOf(min, crit)
        it.isActive != 0 && (cur <= 0.0 || (threshold > 0.0 && cur <= threshold))
    }
    val dialogLowWarehouse = warehouseItems.filter {
        val cur = it.currentStock.replace(',', '.').toDoubleOrNull() ?: 0.0
        val min = it.minimumStock.replace(',', '.').toDoubleOrNull() ?: 0.0
        val crit = it.criticalStock.replace(',', '.').toDoubleOrNull() ?: 0.0
        val threshold = maxOf(min, crit)
        cur <= 0.0 || (threshold > 0.0 && cur <= threshold)
    }
    val hasAnyManagerNotif = pendingSession != null ||
        dialogPendingRestocks.isNotEmpty() ||
        dialogUnpaidOrders.isNotEmpty() ||
        dialogUnvalidatedMenus.isNotEmpty() ||
        dialogUnvalidatedPreps.isNotEmpty() ||
        dialogLowIngredients.isNotEmpty() ||
        dialogLowWarehouse.isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        tonalElevation = 0.dp,
        shape = CardShapeLarge,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(palette.warningBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = palette.warningText,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        "Pusat Notifikasi ${roleTitle(currentRole)}",
                        color = palette.ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        "Ketuk notifikasi untuk langsung menuju menu tindakan",
                        color = palette.muted,
                        fontSize = 11.sp
                    )
                }
            }
        },
        text = {
            if (!hasAnyManagerNotif) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Semua aktivitas sudah tertangani. Belum ada permintaan persetujuan, restok, pesanan tertunda, atau peringatan stok kritis saat ini.",
                        color = palette.muted,
                        fontSize = 13.sp
                    )
                    if (ingredientOpnameSession != null) {
                        Text(
                            "Sesi Opname aktif: ${ingredientOpnameSession.opnameNumber} (${ingredientOpnameSession.status.replace('_', ' ').uppercase()})",
                            color = palette.inkSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 430.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!isAdminUser) {
                        val ttsQuote = when {
                            pendingSession != null -> "\"Ada pengajuan stock opname dari ${pendingSession.submittedByName ?: pendingSession.performedByName ?: "Doni"} yang menunggu persetujuan. Silakan tinjau untuk setujui atau tolak.\""
                            dialogUnvalidatedMenus.isNotEmpty() || dialogUnvalidatedPreps.isNotEmpty() -> "\"Ada ${dialogUnvalidatedMenus.size + dialogUnvalidatedPreps.size} resep yang menunggu validasi Supervisor.\""
                            dialogLowIngredients.isNotEmpty() -> "\"Perhatian, ada ${dialogLowIngredients.size} bahan baku dengan stok kritis. Silakan periksa persediaan.\""
                            else -> "\"Perhatian, ada barang gudang yang mendekati batas minimum.\""
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.2.dp, palette.warningText),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF281911))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = null,
                                        tint = CoffeePeach,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Suara Notifikasi Otomatis (TTS Bahasa Indonesia)",
                                        color = CoffeePeach,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                                Text(
                                    text = ttsQuote,
                                    color = CoffeeCream,
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                    if (pendingSession != null) {
                        val submitter = pendingSession.submittedByName?.takeIf { it.isNotBlank() }
                            ?: pendingSession.performedByName?.takeIf { it.isNotBlank() }
                            ?: "Petugas"
                        val totalItems = pendingSession.details.size
                        val varianceCount = pendingSession.details.count { d ->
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
                                .clickable { onOpenOpnameApproval() },
                            shape = CardShapeMedium,
                            border = BorderStroke(1.2.dp, palette.warningText),
                            colors = CardDefaults.cardColors(containerColor = palette.cardHighlight)
                        ) {
                            Column(
                                modifier = Modifier.padding(13.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Stock Opname · ${pendingSession.opnameNumber}",
                                        color = palette.ink,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(palette.warningBg, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 7.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            "SETUJUI / TOLAK",
                                            color = palette.warningText,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    "Diajukan oleh $submitter · $totalItems bahan ($varianceCount selisih)",
                                    color = palette.inkSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Button(
                                    onClick = { onOpenOpnameApproval() },
                                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                                    shape = ButtonShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = CoffeeGreen, contentColor = Color.White)
                                ) {
                                    Text("Buka Menu Setujui / Tolak Opname", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    if (dialogPendingRestocks.isNotEmpty()) {
                        val pendingApproveCount = dialogPendingRestocks.count { it.status.equals("pending", ignoreCase = true) }
                        val approvedReceiveCount = dialogPendingRestocks.count { it.status.equals("approved", ignoreCase = true) }
                        val firstRestock = dialogPendingRestocks.first()
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenRestockApproval() },
                            shape = CardShapeMedium,
                            border = BorderStroke(1.2.dp, palette.warningText),
                            colors = CardDefaults.cardColors(containerColor = palette.cardHighlight)
                        ) {
                            Column(
                                modifier = Modifier.padding(13.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Permintaan Restok (${dialogPendingRestocks.size})",
                                        color = palette.ink,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(palette.warningBg, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 7.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            if (pendingApproveCount > 0) "PERLU DISETUJUI" else "KONFIRMASI TERIMA",
                                            color = palette.warningText,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    "${firstRestock.menuName} (+${firstRestock.quantityRequested} unit oleh ${firstRestock.requestedByName ?: "Kasir"})${if (dialogPendingRestocks.size > 1) " dan ${dialogPendingRestocks.size - 1} permintaan lainnya" else ""}",
                                    color = palette.inkSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "Menunggu persetujuan: $pendingApproveCount · Menunggu diterima: $approvedReceiveCount",
                                    color = palette.muted,
                                    fontSize = 11.sp
                                )
                                Button(
                                    onClick = { onOpenRestockApproval() },
                                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                                    shape = ButtonShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = CoffeeGreen, contentColor = Color.White)
                                ) {
                                    Text("Buka Menu Setujui / Tolak Restok", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    if (dialogUnpaidOrders.isNotEmpty()) {
                        val latestUnpaid = dialogUnpaidOrders.first()
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenOrdersApproval() },
                            shape = CardShapeMedium,
                            border = BorderStroke(1.2.dp, palette.accent),
                            colors = CardDefaults.cardColors(containerColor = palette.cardHighlight)
                        ) {
                            Column(
                                modifier = Modifier.padding(13.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Pesanan Menunggu Bayar (${dialogUnpaidOrders.size})",
                                        color = palette.ink,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(palette.warningBg, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 7.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            "KONFIRMASI BAYAR",
                                            color = palette.warningText,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    "${latestUnpaid.orderNumber} (${latestUnpaid.customerName ?: "Pelanggan"}) · ${rupiah(latestUnpaid.totalRupiah())} (${orderPaymentMethodLabel(latestUnpaid.paymentMethod)})",
                                    color = palette.inkSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Button(
                                    onClick = { onOpenOrdersApproval() },
                                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                                    shape = ButtonShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.ctaBg, contentColor = palette.ctaText)
                                ) {
                                    Text("Buka Menu Setujui Pembayaran Pesanan", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    if (dialogUnvalidatedMenus.isNotEmpty() || dialogUnvalidatedPreps.isNotEmpty()) {
                        val totalPendingRecipes = dialogUnvalidatedMenus.size + dialogUnvalidatedPreps.size
                        val firstMenu = dialogUnvalidatedMenus.firstOrNull()
                        val firstPrep = dialogUnvalidatedPreps.firstOrNull()
                        val sampleTitle = firstMenu?.name ?: firstPrep?.name ?: "Resep"
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (firstMenu != null) onOpenRecipeValidation(firstMenu.id)
                                    else if (firstPrep != null) onOpenPrepRecipeValidation(firstPrep.id)
                                },
                            shape = CardShapeMedium,
                            border = BorderStroke(1.2.dp, palette.warningText),
                            colors = CardDefaults.cardColors(containerColor = palette.cardHighlight)
                        ) {
                            Column(
                                modifier = Modifier.padding(13.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Validasi Resep ($totalPendingRecipes Menunggu)",
                                        color = palette.ink,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(palette.warningBg, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 7.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            "PERLU VALIDASI",
                                            color = palette.warningText,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    "Resep $sampleTitle${if (totalPendingRecipes > 1) " dan ${totalPendingRecipes - 1} resep lainnya" else ""} menunggu validasi Admin/Supervisor.",
                                    color = palette.inkSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Button(
                                    onClick = {
                                        if (firstMenu != null) onOpenRecipeValidation(firstMenu.id)
                                        else if (firstPrep != null) onOpenPrepRecipeValidation(firstPrep.id)
                                    },
                                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                                    shape = ButtonShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = CoffeeGreen, contentColor = Color.White)
                                ) {
                                    Text("Buka Menu Validasi Resep", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    if (dialogLowIngredients.isNotEmpty()) {
                        val firstLow = dialogLowIngredients.first()
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenLowStockIngredients(firstLow.id) },
                            shape = CardShapeMedium,
                            border = BorderStroke(1.2.dp, palette.dangerText),
                            colors = CardDefaults.cardColors(containerColor = palette.cardHighlight)
                        ) {
                            Column(
                                modifier = Modifier.padding(13.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Stok Bahan Kritis (${dialogLowIngredients.size} Bahan)",
                                        color = palette.ink,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(palette.dangerBg, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 7.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            "AMBIL DARI GUDANG",
                                            color = palette.dangerText,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    "${firstLow.name} (sisa ${formatQuantityDisplay(firstLow.currentStock)} ${firstLow.unit})${if (dialogLowIngredients.size > 1) " dan ${dialogLowIngredients.size - 1} bahan lainnya" else ""}",
                                    color = palette.inkSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Button(
                                    onClick = { onOpenLowStockIngredients(firstLow.id) },
                                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                                    shape = ButtonShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.ctaBg, contentColor = palette.ctaText)
                                ) {
                                    Text("Buka Persediaan & Ambil Stok Gudang", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    if (dialogLowWarehouse.isNotEmpty()) {
                        val firstWh = dialogLowWarehouse.first()
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateTarget("Gudang Stok") },
                            shape = CardShapeMedium,
                            border = BorderStroke(1.2.dp, palette.dangerText),
                            colors = CardDefaults.cardColors(containerColor = palette.cardHighlight)
                        ) {
                            Column(
                                modifier = Modifier.padding(13.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Stok Gudang Menipis (${dialogLowWarehouse.size} Barang)",
                                        color = palette.ink,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(palette.dangerBg, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 7.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            "CEK GUDANG",
                                            color = palette.dangerText,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    "${firstWh.name} (saldo ${formatQuantityDisplay(firstWh.currentStock)} ${firstWh.baseUnit})${if (dialogLowWarehouse.size > 1) " dan ${dialogLowWarehouse.size - 1} barang lainnya" else ""}",
                                    color = palette.inkSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Button(
                                    onClick = { onNavigateTarget("Gudang Stok") },
                                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                                    shape = ButtonShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.ctaBg, contentColor = palette.ctaText)
                                ) {
                                    Text("Buka Menu Gudang Stok", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = palette.accent, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}
