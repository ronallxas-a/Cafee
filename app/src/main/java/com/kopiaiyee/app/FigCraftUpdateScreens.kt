package com.kopiaiyee.app

import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kopiaiyee.app.network.AdminDashboardDto
import com.kopiaiyee.app.network.AdminExpenseDto
import com.kopiaiyee.app.network.FinanceChartDto
import com.kopiaiyee.app.network.MenuItemDto
import com.kopiaiyee.app.network.OrderDto

private val AdminDarkBg = EspressoBar
private val AdminCardBg = EspressoCard
private val AdminChipBg = Color(0xFF38261A)
private val AdminWarnBg = CoffeeOrangeDarkBg
private val AdminGold = RoastGold
private val AdminCreamText = CoffeePaper
private val AdminMutedText = MutedTextDark
private val AdminGreenText = CoffeeGreenLight
private val AdminRedText = CoffeeRedLight
private val AdminOrangeText = CoffeeOrangeLight

/**
 * Frame 3029 — Customer - 20 Opsi Menu (Sheet) dengan Thermal Atmosphere Signature Move
 */
@Composable
internal fun CustomerMenuOptionsSheetDialog(
    item: MenuItemDto,
    serviceType: String,
    temperature: String,
    cup: String,
    quantity: String,
    itemNote: String = "",
    onTemperature: (String) -> Unit,
    onCup: (String) -> Unit,
    onQuantity: (String) -> Unit,
    onItemNote: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onAdd: () -> Unit
) {
    val p = LocalCoffeePalette.current
    val context = LocalContext.current
    val reduceMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }
    val availableTemperatures = remember(item.id, item.temperatureOptions, item.categoryName) {
        item.availableTemperatureOptions()
    }
    val hotAvailable = "hot" in availableTemperatures
    val coldAvailable = "cold" in availableTemperatures
    LaunchedEffect(item.id, availableTemperatures) {
        if (item.isDrink() && availableTemperatures.isNotEmpty() && temperature !in availableTemperatures) {
            onTemperature(availableTemperatures.first())
        }
    }

    val isColdMood = item.isDrink() && temperature == "cold"
    val moodStart by animateColorAsState(
        targetValue = if (isColdMood) Color(0xFF172C36) else Color(0xFF3B2214),
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 360, easing = FastOutSlowInEasing),
        label = "thermal_start"
    )
    val moodEnd by animateColorAsState(
        targetValue = if (isColdMood) Color(0xFF284A5A) else Color(0xFF6B3E23),
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 360, easing = FastOutSlowInEasing),
        label = "thermal_end"
    )
    val moodAccent by animateColorAsState(
        targetValue = if (isColdMood) Color(0xFF9ED8F0) else CoffeePeach,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 320),
        label = "thermal_accent"
    )
    val thermalTransition = rememberInfiniteTransition(label = "thermal_atmosphere")
    val thermalPhase by thermalTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (reduceMotion) 0f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "thermal_phase"
    )

    val qty = (quantity.toIntOrNull() ?: 1).coerceIn(1, 50)
    val unitPrice = item.salePriceRupiah()
    val cupExtra = if (serviceType == "takeaway" && item.isDrink() && cup == "premium") CUP_PREMIUM_EXTRA else 0L
    val subtotal = (unitPrice + cupExtra) * qty

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(1.dp, p.cardBorder),
            colors = CardDefaults.cardColors(containerColor = p.cardAlt),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Thermal Atmosphere Header (Signature Move KopiAIYee untuk minuman)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (item.isDrink()) {
                                Brush.horizontalGradient(listOf(moodStart, moodEnd))
                            } else {
                                Brush.horizontalGradient(listOf(p.headerBg, p.headerBg))
                            }
                        )
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    if (item.isDrink()) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            if (isColdMood) {
                                // Kristal es mengambang lembut saat mode Dingin
                                val drift = (thermalPhase - 0.5f) * 10f
                                val cubes = listOf(
                                    Triple(size.width * 0.78f, size.height * 0.28f + drift, 18f),
                                    Triple(size.width * 0.88f, size.height * 0.68f - drift * 0.7f, 13f),
                                    Triple(size.width * 0.67f, size.height * 0.74f + drift * 0.5f, 10f)
                                )
                                cubes.forEachIndexed { idx, (cx, cy, s) ->
                                    rotate(degrees = 18f + idx * 14f + drift * 0.6f, pivot = Offset(cx, cy)) {
                                        drawRoundRect(
                                            color = moodAccent.copy(alpha = 0.20f),
                                            topLeft = Offset(cx - s / 2f, cy - s / 2f),
                                            size = Size(s, s),
                                            cornerRadius = CornerRadius(4f, 4f),
                                            style = Stroke(width = 2.2f)
                                        )
                                    }
                                }
                            } else {
                                // Garis uap kopi mengepul pelan saat mode Panas
                                val rise = thermalPhase * 8f
                                listOf(0.74f, 0.81f, 0.88f).forEachIndexed { idx, ratio ->
                                    val x = size.width * ratio
                                    val path = Path().apply {
                                        moveTo(x, size.height * 0.84f - rise)
                                        cubicTo(
                                            x - 10f, size.height * 0.60f - rise,
                                            x + 10f, size.height * 0.42f - rise,
                                            x - 3f, size.height * 0.18f - rise
                                        )
                                    }
                                    drawPath(
                                        path = path,
                                        color = moodAccent.copy(alpha = 0.22f - idx * 0.03f),
                                        style = Stroke(width = 2.6f, cap = StrokeCap.Round)
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(44.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White.copy(alpha = 0.35f))
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Atur Pesanan",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = CoffeeDisplayFont,
                                    color = CoffeePaper
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Text(
                                        text = "${item.name} · ${rupiah(unitPrice)}",
                                        fontSize = 12.sp,
                                        color = moodAccent,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (item.discountPercentValue() > 0) {
                                        Text(
                                            text = rupiah(item.priceRupiah()),
                                            fontSize = 11.sp,
                                            color = CoffeePaper.copy(alpha = 0.65f),
                                            textDecoration = TextDecoration.LineThrough
                                        )
                                    }
                                }
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Tutup pengaturan menu",
                                    tint = CoffeePaper
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    if (item.isDrink()) {
                        Text(
                            text = "Suhu Minuman",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.inkSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val hotSelected = hotAvailable && temperature == "hot"
                            Surface(
                                onClick = { if (hotAvailable) onTemperature("hot") },
                                enabled = hotAvailable,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = if (hotSelected) p.ctaBg else p.card,
                                border = BorderStroke(1.dp, if (hotSelected) p.ctaBg else p.cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val tint = when {
                                        !hotAvailable -> p.muted.copy(alpha = 0.45f)
                                        hotSelected -> p.ctaText
                                        else -> p.inkSecondary
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Panas",
                                        fontSize = 13.sp,
                                        fontWeight = if (hotSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = tint
                                    )
                                }
                            }

                            val coldSelected = coldAvailable && temperature == "cold"
                            val coldSelectedBg = if (p.isDark) Color(0xFF31647A) else Color(0xFF1F4E5F)
                            Surface(
                                onClick = { if (coldAvailable) onTemperature("cold") },
                                enabled = coldAvailable,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = if (coldSelected) coldSelectedBg else p.card,
                                border = BorderStroke(1.dp, if (coldSelected) coldSelectedBg else p.cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val tint = when {
                                        !coldAvailable -> p.muted.copy(alpha = 0.45f)
                                        coldSelected -> Color.White
                                        else -> p.inkSecondary
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.AcUnit,
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Dingin (Es)",
                                        fontSize = 13.sp,
                                        fontWeight = if (coldSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = tint
                                    )
                                }
                            }
                        }

                        if (!hotAvailable || !coldAvailable) {
                            Text(
                                text = if (hotAvailable) "Minuman ini hanya tersedia dalam sajian panas." else "Minuman ini hanya tersedia dalam sajian dingin.",
                                fontSize = 11.sp,
                                color = p.muted,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Kemasan Cup",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.inkSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val regularSelected = cup == "regular"
                        Surface(
                            onClick = { onCup("regular") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = if (regularSelected) p.cardHighlight else p.card,
                            border = BorderStroke(1.dp, if (regularSelected) p.accent else p.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Cup Biasa (Normal)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = p.ink
                                )
                                Text(
                                    text = "Gratis",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = p.successText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val premiumSelected = cup == "premium"
                        Surface(
                            onClick = { onCup("premium") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = if (premiumSelected) p.cardHighlight else p.card,
                            border = BorderStroke(1.dp, if (premiumSelected) p.accent else p.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Cup Premium (Tebal, Reusable)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = p.ink
                                )
                                Text(
                                    text = if (serviceType == "takeaway") "+Rp 2.500" else "Takeaway +Rp 2.500",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = p.inkSecondary
                                )
                            }
                        }
                        if (serviceType != "takeaway") {
                            Text(
                                text = "Biaya Cup Premium hanya dikenakan jika layanan dipilih sebagai Takeaway.",
                                fontSize = 11.sp,
                                color = p.muted,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Jumlah",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.inkSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.card)
                                .border(1.dp, p.cardBorder, RoundedCornerShape(12.dp)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    val next = (qty - 1).coerceAtLeast(1)
                                    onQuantity(next.toString())
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Kurangi jumlah",
                                    tint = p.inkSecondary
                                )
                            }
                            Text(
                                text = qty.toString(),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.ink,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )
                            IconButton(
                                onClick = {
                                    val next = (qty + 1).coerceAtMost(50)
                                    onQuantity(next.toString())
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Tambah jumlah",
                                    tint = p.inkSecondary
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Subtotal",
                                fontSize = 11.sp,
                                color = p.muted
                            )
                            Text(
                                text = rupiah(subtotal),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.inkSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Catatan",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.inkSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = itemNote,
                        onValueChange = onItemNote,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Less ice, tanpa gula", fontSize = 12.sp, color = p.muted)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = p.textFieldColors()
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = onAdd,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = ButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = p.ctaBg,
                            contentColor = p.ctaText
                        )
                    ) {
                        Text(
                            text = "Tambah ke Keranjang · ${rupiah(subtotal)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Frame 3062 — Customer - 21 Pesanan Dibatalkan
 */
@Composable
internal fun CustomerCancelledOrderCard(
    order: OrderDto,
    cancelledTime: String,
    payAtCashier: Boolean,
    paymentMethodLabel: String,
    onReorder: () -> Unit,
    onBackToCatalog: () -> Unit
) {
    val p = LocalCoffeePalette.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = CardShapeLarge,
        border = BorderStroke(1.dp, p.cardBorder),
        colors = CardDefaults.cardColors(containerColor = p.cardAlt)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = "Detail Pesanan",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = CoffeeDisplayFont,
                    color = p.ink
                )
                Text(
                    text = "#${order.orderNumber}",
                    fontSize = 12.sp,
                    color = p.muted,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(p.dangerBg)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(p.dangerText),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Pesanan dibatalkan",
                        tint = if (p.isDark) EspressoCanvas else Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pesanan dibatalkan",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.dangerText
                    )
                    Text(
                        text = "Dibatalkan kasir $cancelledTime · stok dikembalikan",
                        fontSize = 11.sp,
                        color = p.inkSecondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, p.cardBorder),
                colors = CardDefaults.cardColors(containerColor = p.card)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Rincian Pesanan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.ink
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Nomor pesanan", fontSize = 12.sp, color = p.muted)
                        Text("#${order.orderNumber}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = p.ink)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Status", fontSize = 12.sp, color = p.muted)
                        Text("Dibatalkan", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = p.dangerText)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Alasan", fontSize = 12.sp, color = p.muted)
                        Text(
                            text = order.notes?.takeIf { it.isNotBlank() } ?: "Pelanggan batal",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Pembayaran", fontSize = 12.sp, color = p.muted)
                        Text(
                            text = if (payAtCashier) "Bayar di Kasir" else paymentMethodLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.ink
                        )
                    }

                    HorizontalDivider(color = p.divider)

                    order.items.forEach { line ->
                        val savedLineTotal = line.lineTotal?.toDoubleOrNull()?.toLong()
                        val unitPrice = line.unitPrice?.toDoubleOrNull()?.toLong() ?: 0L
                        val cupExtra = line.cupExtra?.toDoubleOrNull()?.toLong() ?: 0L
                        val displayedLineTotal = savedLineTotal ?: ((unitPrice + cupExtra) * line.quantity)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = "${line.quantity}x ${line.itemName ?: "Menu"}",
                                fontSize = 12.sp,
                                color = p.ink,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = rupiah(displayedLineTotal),
                                fontSize = 12.sp,
                                color = p.ink
                            )
                        }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = p.ink)
                        Text(
                            text = rupiah(order.totalRupiah()),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.inkSecondary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(p.warningBg)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Dana belum terpotong",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.warningText
                )
                Text(
                    text = if (payAtCashier) {
                        "Pembayaran tunai di kasir, jadi tidak ada refund."
                    } else {
                        "Pesanan dibatalkan sebelum diproses, tagihan tidak dilanjutkan."
                    },
                    fontSize = 11.sp,
                    color = p.warningText
                )
            }

            Button(
                onClick = onReorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = ButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = p.ctaBg,
                    contentColor = p.ctaText
                )
            ) {
                Text("Pesan Ulang", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onBackToCatalog,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = ButtonShape,
                border = BorderStroke(1.dp, p.cardBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = p.card,
                    contentColor = p.inkSecondary
                )
            ) {
                Text("Kembali ke Katalog", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Frame 3402 — Kasir - 10 Batalkan Pesanan
 */
@Composable
internal fun CashierCancelOrderDialog(
    order: OrderDto,
    serviceDescription: String,
    onDismiss: () -> Unit,
    onConfirmCancel: (String) -> Unit
) {
    val reasons = listOf("Salah input", "Pelanggan batal", "Stok habis", "Lainnya")
    var selectedReason by remember(order.id) { mutableStateOf("Pelanggan batal") }
    var auditNote by remember(order.id) { mutableStateOf("Pelanggan membatalkan sebelum dibayar") }

    val itemsSummary = remember(order.items) {
        if (order.items.isEmpty()) "Belum ada rincian item"
        else order.items.joinToString(" · ") { "${it.quantity}x ${it.itemName ?: "Menu"}" }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, EspressoBorder),
            colors = CardDefaults.cardColors(containerColor = AdminDarkBg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                        text = "Batalkan Pesanan",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = CoffeeDisplayFont,
                        color = AdminCreamText
                    )
                    Text(
                        text = "#${order.orderNumber} · $serviceDescription",
                        fontSize = 12.sp,
                        color = AdminMutedText,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                // Order Summary (#2B1C13)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AdminCardBg)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${order.customerName ?: "Pelanggan"} · $serviceDescription",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AdminCreamText,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(AdminWarnBg)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "BELUM BAYAR",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AdminOrangeText
                                )
                            }
                        }
                        Text(
                            text = itemsSummary,
                            fontSize = 11.sp,
                            color = AdminMutedText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total tagihan",
                                fontSize = 12.sp,
                                color = AdminMutedText
                            )
                            Text(
                                text = rupiah(order.totalRupiah()),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AdminGold
                            )
                        }
                    }
                }

                // Warn Box (#4A2C10)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(AdminWarnBg)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Pesanan belum diproses",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdminOrangeText
                    )
                    Text(
                        text = "Stok dan bahan akan dikembalikan otomatis",
                        fontSize = 11.sp,
                        color = AdminMutedText
                    )
                }

                Text(
                    text = "ALASAN PEMBATALAN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AdminGold
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    reasons.forEach { reason ->
                        val isSelected = selectedReason == reason
                        Surface(
                            onClick = {
                                selectedReason = reason
                                if (auditNote.isBlank() || auditNote.startsWith("Pelanggan ") || auditNote.startsWith("Alasan: ")) {
                                    auditNote = when (reason) {
                                        "Pelanggan batal" -> "Pelanggan membatalkan sebelum dibayar"
                                        "Salah input" -> "Kasir salah input item pesanan"
                                        "Stok habis" -> "Stok menu habis sebelum pembayaran"
                                        else -> "Dibatalkan oleh kasir sebelum diproses"
                                    }
                                }
                            },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) AdminGold else AdminCardBg
                        ) {
                            Text(
                                text = reason,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) AdminDarkBg else AdminMutedText,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "CATATAN UNTUK AUDIT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AdminGold
                )

                OutlinedTextField(
                    value = auditNote,
                    onValueChange = { auditNote = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Pelanggan membatalkan sebelum dibayar", fontSize = 12.sp, color = AdminMutedText)
                    },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AdminCardBg,
                        unfocusedContainerColor = AdminCardBg,
                        focusedBorderColor = AdminGold,
                        unfocusedBorderColor = EspressoBorder,
                        focusedTextColor = AdminCreamText,
                        unfocusedTextColor = AdminCreamText
                    )
                )

                // Audit Note (#38261A)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AdminChipBg)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Pembatalan tercatat dengan nama kasir & waktu",
                        fontSize = 11.sp,
                        color = AdminMutedText
                    )
                }

                Button(
                    onClick = {
                        val combinedReason = "$selectedReason · ${auditNote.trim().ifBlank { "Dibatalkan kasir" }}"
                        onConfirmCancel(combinedReason)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoffeeRed,
                        contentColor = Color.White
                    )
                ) {
                    Text("Batalkan Pesanan", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AdminCardBg,
                        contentColor = AdminMutedText
                    )
                ) {
                    Text("Kembali", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Frame 3103 — Admin - 11 Tutup Hari & Kas
 */
@Composable
internal fun AdminCloseDayDialog(
    dashboard: AdminDashboardDto?,
    financeChart: FinanceChartDto?,
    expenses: List<AdminExpenseDto>,
    onDismiss: () -> Unit,
    onConfirmCloseDay: () -> Unit
) {
    val workDayText = dashboard?.workDay?.takeIf { it.isNotBlank() } ?: "Hari ini"
    val todaySales = dashboard?.todaySales?.toDoubleOrNull()?.toLong()
        ?: financeChart?.salesTotal?.toDoubleOrNull()?.toLong()
        ?: 0L
    val hppSold = financeChart?.hppTotal?.toDoubleOrNull()?.toLong()
        ?: financeChart?.hpp?.lastOrNull()?.toLong()
        ?: 0L
    val grossProfit = todaySales - hppSold
    val todayExpensesTotal = expenses.take(5).sumOf { it.amountRupiah() }.takeIf { it > 0L }
        ?: financeChart?.expenseTotal?.toDoubleOrNull()?.toLong()
        ?: 0L
    val netProfit = grossProfit - todayExpensesTotal
    val paidTransactionsCount = dashboard?.todayOrders ?: 0
    val itemsSoldEstimate = maxOf(paidTransactionsCount * 2, dashboard?.menuCount ?: 0)
    val uncostedCount = (financeChart?.uncostedLines ?: 0) + (financeChart?.unverifiedCostLines ?: 0)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, EspressoBorder),
            colors = CardDefaults.cardColors(containerColor = AdminDarkBg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                        text = "Tutup Hari Operasi",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = CoffeeDisplayFont,
                        color = AdminCreamText
                    )
                    Text(
                        text = "$workDayText · shift tutup 22:00",
                        fontSize = 12.sp,
                        color = AdminMutedText,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                // Sales Card (#2B1C13)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AdminCardBg)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "RINGKASAN PENJUALAN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = AdminGold
                        )
                        Text(
                            text = rupiah(todaySales),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = AdminCreamText
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("HPP terjual", fontSize = 12.sp, color = AdminMutedText)
                            Text(rupiah(hppSold), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AdminCreamText)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Laba kotor", fontSize = 12.sp, color = AdminMutedText)
                            Text(rupiah(grossProfit), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AdminCreamText)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Pengeluaran hari ini", fontSize = 12.sp, color = AdminMutedText)
                            Text("-${rupiah(todayExpensesTotal)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AdminRedText)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Laba bersih", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AdminGold)
                            Text(
                                text = rupiah(netProfit),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (netProfit >= 0) AdminGreenText else AdminRedText
                            )
                        }
                    }
                }

                // Tx Card (#2B1C13)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AdminCardBg)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Transaksi lunas", fontSize = 11.sp, color = AdminMutedText)
                            Text(
                                text = "$paidTransactionsCount pembayaran",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = AdminCreamText,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Item terjual", fontSize = 11.sp, color = AdminMutedText)
                            Text(
                                text = "$itemsSoldEstimate produk",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = AdminCreamText,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                // Warning (#4A2C10)
                if (uncostedCount > 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(AdminWarnBg)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "$uncostedCount baris belum punya HPP",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AdminOrangeText
                        )
                        Text(
                            text = "Lengkapi resep sebelum menutup hari",
                            fontSize = 11.sp,
                            color = AdminMutedText
                        )
                    }
                }

                // Expense Card (#2B1C13)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AdminCardBg)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "RINCIAN PENGELUARAN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = AdminGold
                        )
                        if (expenses.isEmpty()) {
                            Text(
                                text = "Belum ada pengeluaran tercatat hari ini.",
                                fontSize = 11.sp,
                                color = AdminMutedText
                            )
                        } else {
                            expenses.take(4).forEach { exp ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${exp.title} · ${exp.category ?: "Operasional"}",
                                        fontSize = 11.sp,
                                        color = AdminCreamText,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = rupiah(exp.amountRupiah()),
                                        fontSize = 11.sp,
                                        color = AdminCreamText
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = AdminChipBg)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Total pengeluaran",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AdminMutedText
                            )
                            Text(
                                text = rupiah(todayExpensesTotal),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AdminRedText
                            )
                        }
                    }
                }

                // Lock Note (#38261A)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AdminChipBg)
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = "Penutupan tidak bisa diubah setelah disimpan",
                        fontSize = 11.sp,
                        color = AdminMutedText
                    )
                }

                Button(
                    onClick = onConfirmCloseDay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AdminGold,
                        contentColor = AdminDarkBg
                    )
                ) {
                    Text("Simpan Penutupan", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AdminCardBg,
                        contentColor = AdminMutedText
                    )
                ) {
                    Text("Batal", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Frame 3150 — Admin - 12 Catat Pengeluaran
 */
@Composable
internal fun AdminRecordExpenseDialog(
    workDayLabel: String,
    title: String,
    amount: String,
    category: String,
    note: String,
    onTitleChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    val categoryPills = listOf(
        "other" to "Operasional",
        "raw_material" to "Bahan Baku",
        "payroll" to "Gaji",
        "rent" to "Sewa",
        "utilities" to "Utilitas",
        "maintenance" to "Perawatan",
        "marketing" to "Promosi"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, EspressoBorder),
            colors = CardDefaults.cardColors(containerColor = AdminDarkBg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Catat Pengeluaran",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = CoffeeDisplayFont,
                            color = AdminCreamText
                        )
                        Text(
                            text = "Masuk ke kas hari ini · $workDayLabel",
                            fontSize = 12.sp,
                            color = AdminMutedText,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup dialog pengeluaran",
                            tint = AdminMutedText
                        )
                    }
                }

                Text(
                    text = "NAMA PENGELUARAN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AdminGold
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Beli susu UHT 12 pcs", fontSize = 12.sp, color = AdminMutedText) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AdminCardBg,
                        unfocusedContainerColor = AdminCardBg,
                        focusedBorderColor = AdminGold,
                        unfocusedBorderColor = EspressoBorder,
                        focusedTextColor = AdminCreamText,
                        unfocusedTextColor = AdminCreamText
                    )
                )

                Text(
                    text = "NOMINAL",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AdminGold
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = onAmountChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Rp 180.000", fontSize = 13.sp, color = AdminMutedText) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AdminCardBg,
                        unfocusedContainerColor = AdminCardBg,
                        focusedBorderColor = AdminGold,
                        unfocusedBorderColor = EspressoBorder,
                        focusedTextColor = AdminCreamText,
                        unfocusedTextColor = AdminCreamText
                    )
                )

                Text(
                    text = "KATEGORI BIAYA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AdminGold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categoryPills.forEach { (key, label) ->
                        val isSelected = category == key
                        Surface(
                            onClick = { onCategoryChange(key) },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) AdminGold else AdminCardBg
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) AdminDarkBg else AdminMutedText,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "CATATAN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AdminGold
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = onNoteChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "Pembelian susu untuk stok bar minggu ini",
                            fontSize = 12.sp,
                            color = AdminMutedText
                        )
                    },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AdminCardBg,
                        unfocusedContainerColor = AdminCardBg,
                        focusedBorderColor = AdminGold,
                        unfocusedBorderColor = EspressoBorder,
                        focusedTextColor = AdminCreamText,
                        unfocusedTextColor = AdminCreamText
                    )
                )

                // Info Box (#38261A)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AdminChipBg)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Pengeluaran mengurangi laba bersih hari ini",
                        fontSize = 11.sp,
                        color = AdminMutedText
                    )
                }

                Button(
                    onClick = onSave,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AdminGold,
                        contentColor = AdminDarkBg
                    )
                ) {
                    Text("Simpan Pengeluaran", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
