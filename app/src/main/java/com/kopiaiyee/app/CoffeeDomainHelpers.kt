package com.kopiaiyee.app

import com.kopiaiyee.app.network.MenuItemDto
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import retrofit2.HttpException

internal const val CUP_PREMIUM_EXTRA = 2500L
internal const val COIN_MIN_ORDER_RUPIAH = 100_000L
internal const val COINS_PER_THRESHOLD = 10
internal const val RUPIAH_PER_COIN = 1_000L

internal fun estimateEarnedCoins(payableTotalRupiah: Long): Int =
    if (payableTotalRupiah >= COIN_MIN_ORDER_RUPIAH) {
        ((payableTotalRupiah / COIN_MIN_ORDER_RUPIAH).toInt()) * COINS_PER_THRESHOLD
    } else 0

internal fun maxRedeemableDiscountCoins(coinBalance: Int, payableAfterMenuDiscountRupiah: Long): Int {
    if (coinBalance <= 0 || payableAfterMenuDiscountRupiah < RUPIAH_PER_COIN) return 0
    return minOf(coinBalance, (payableAfterMenuDiscountRupiah / RUPIAH_PER_COIN).toInt())
}

internal fun orderChannelLabel(channel: String?): String = when (channel?.lowercase(Locale.ROOT)) {
    "web" -> "🌐 Pesan Web"
    "staff" -> "🧾 Kasir / Staf"
    else -> "📱 Aplikasi"
}

internal data class CartLine(
    val menu: MenuItemDto,
    val quantity: Int = 1,
    val temperature: String? = null,
    val cupType: String = "regular"
) {
    fun isDrink(): Boolean = menu.isDrink()
    fun cupExtra(serviceType: String): Long =
        if (serviceType == "takeaway" && isDrink() && cupType == "premium") CUP_PREMIUM_EXTRA else 0L
    fun lineTotal(serviceType: String): Long = (menu.salePriceRupiah() + cupExtra(serviceType)) * quantity
}

internal fun sameLine(first: CartLine, second: CartLine): Boolean =
    first.menu.id == second.menu.id && first.temperature == second.temperature && first.cupType == second.cupType

internal val idLocale: Locale = Locale.forLanguageTag("id-ID")
internal val jakartaTimeZone: TimeZone = TimeZone.getTimeZone("Asia/Jakarta")

private val rupiahFormatterThreadLocal = object : ThreadLocal<NumberFormat>() {
    override fun initialValue(): NumberFormat = NumberFormat.getNumberInstance(idLocale).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }
}

private val usMoneyFormatterThreadLocal = object : ThreadLocal<NumberFormat>() {
    override fun initialValue(): NumberFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
        isGroupingUsed = true
    }
}

internal fun rupiah(amount: Long): String {
    val formatter = rupiahFormatterThreadLocal.get() ?: NumberFormat.getNumberInstance(idLocale)
    return "Rp " + formatter.format(amount)
}

/** Format input uang dengan pemisah ribuan koma (contoh: 20000 -> 20,000). */
internal fun formatMoneyInput(raw: String): String {
    val digits = raw.filter { it.isDigit() }.trimStart('0')
    if (digits.isEmpty()) return if (raw.any { it == '0' }) "0" else ""
    val number = digits.toLongOrNull() ?: return raw.filter { it.isDigit() }
    val formatter = usMoneyFormatterThreadLocal.get() ?: NumberFormat.getNumberInstance(Locale.US)
    return formatter.format(number)
}

internal fun parseMoneyInput(raw: String): Long? = raw.filter { it.isDigit() }.toLongOrNull()

internal fun roleTitle(role: String): String = when (role.lowercase()) {
    "admin" -> "Admin Utama"
    "supervisor" -> "Supervisor"
    "cashier" -> "Kasir"
    "waiter" -> "Waiters"
    "barista" -> "Barista"
    "chef", "cook", "koki" -> "Koki"
    "customer" -> "Pelanggan"
    "guest" -> "Tamu"
    else -> role.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
}

internal fun canValidateOrderReady(role: String): Boolean =
    role.trim().lowercase(Locale.ROOT) in setOf("cashier", "kasir", "barista", "chef", "cook", "koki", "admin")

private val invisibleAuthCharsRegex = Regex("[\\u00A0\\u200B-\\u200D\\uFEFF]")

internal fun cleanAuthInput(value: String): String =
    value.replace(invisibleAuthCharsRegex, "").trim()

internal fun temperatureLabel(value: String?): String = when (value) {
    "hot" -> "Panas"
    "cold" -> "Dingin"
    else -> "-"
}

internal fun isDrinkCategoryName(name: String?): Boolean =
    name.equals("Kopi", ignoreCase = true) || name.equals("Non-Kopi", ignoreCase = true)

internal fun normalizeTemperatureOptions(options: List<String>): List<String> =
    listOf("hot", "cold").filter { option -> options.any { it.trim().equals(option, ignoreCase = true) } }

internal fun toggleTemperatureOption(current: List<String>, target: String): List<String> {
    val normalized = normalizeTemperatureOptions(current).ifEmpty { listOf("hot", "cold") }
    val next = if (target in normalized) normalized - target else normalized + target
    return if (next.isEmpty()) normalized else normalizeTemperatureOptions(next)
}

internal fun temperatureAvailabilitySummary(options: List<String>): String {
    val normalized = normalizeTemperatureOptions(options).ifEmpty { listOf("hot", "cold") }
    val hasHot = "hot" in normalized
    val hasCold = "cold" in normalized
    return when {
        hasHot && hasCold -> "Aktif: Panas & Dingin (keduanya bisa dipilih)"
        hasHot -> "Aktif: Hanya Panas (pilihan Dingin nonaktif)"
        else -> "Aktif: Hanya Dingin (pilihan Panas nonaktif)"
    }
}

internal fun serviceLabel(value: String?): String = when (value) {
    "takeaway" -> "Takeaway"
    "dine_in" -> "Makan di tempat"
    else -> value ?: "-"
}

internal data class OrderReceiptDateTime(val date: String, val time: String)

private val receiptDateTimeCache = object : LinkedHashMap<String, OrderReceiptDateTime>(64, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, OrderReceiptDateTime>?): Boolean = size > 256
}

/** Format timestamp dari kolom orders.created_at menjadi tanggal dan jam Indonesia. */
internal fun formatOrderReceiptDateTime(rawValue: String?): OrderReceiptDateTime {
    val raw = rawValue?.trim().orEmpty()
    if (raw.isBlank()) return OrderReceiptDateTime("Tanggal tidak tersedia", "Jam tidak tersedia")
    synchronized(receiptDateTimeCache) {
        receiptDateTimeCache[raw]?.let { return it }
    }

    val normalized = raw.replace('T', ' ').substringBefore('.').removeSuffix("Z").trim()
    val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT).apply {
        isLenient = false
        timeZone = jakartaTimeZone
    }
    val parsedDate = runCatching { inputFormat.parse(normalized.take(19)) }.getOrNull()
    val result = if (parsedDate != null) {
        val dateText = SimpleDateFormat("dd MMMM yyyy", idLocale).apply {
            timeZone = jakartaTimeZone
        }.format(parsedDate)
        val timeText = SimpleDateFormat("HH:mm", Locale.ROOT).apply {
            timeZone = jakartaTimeZone
        }.format(parsedDate)
        OrderReceiptDateTime(dateText, timeText)
    } else {
        val parts = normalized.split(' ', limit = 2)
        OrderReceiptDateTime(
            date = parts.firstOrNull().orEmpty().ifBlank { "Tanggal tidak tersedia" },
            time = parts.getOrNull(1)?.take(5).orEmpty().ifBlank { "Jam tidak tersedia" }
        )
    }
    synchronized(receiptDateTimeCache) {
        receiptDateTimeCache[raw] = result
    }
    return result
}

internal fun paymentLabel(value: String?): String = when (value?.lowercase()) {
    "paid" -> "LUNAS / SUKSES"
    "cash_due" -> "BELUM BAYAR"
    "pending" -> "MENUNGGU PEMBAYARAN"
    "failed" -> "GAGAL"
    "refunded" -> "DIKEMBALIKAN"
    else -> value?.uppercase() ?: "-"
}

internal fun orderLineDescription(itemName: String?, temperature: String?, cupType: String?, qty: Int): String {
    val builder = StringBuilder(itemName ?: "Menu")
    if (!temperature.isNullOrBlank()) builder.append(" (${temperatureLabel(temperature).lowercase()})")
    when (cupType) {
        "premium" -> builder.append(" + Cup Premium")
        "regular" -> builder.append(" + Cup Biasa")
    }
    builder.append(" ×").append(qty)
    return builder.toString()
}

internal fun apiError(error: Throwable): String {
    if (error is HttpException) {
        val body = try { error.response()?.errorBody()?.string().orEmpty() } catch (_: Exception) { "" }
        val message = Regex(""""message"\s*:\s*"([^"]+)"""").find(body)?.groupValues?.getOrNull(1)
        if (!message.isNullOrBlank()) return message
        val errors = Regex(""""[a-zA-Z0-9_.]+"\s*:\s*\[\s*"([^"]+)"""").find(body)?.groupValues?.getOrNull(1)
        if (!errors.isNullOrBlank()) return errors
        return "Permintaan gagal (HTTP ${error.code()}). Periksa data dan API Laravel."
    }
    return error.message ?: "Tidak dapat terhubung ke server. Periksa apakah Laravel berjalan di port 8001."
}

internal fun stockInputFactor(unit: String): Double = when (unit.lowercase()) {
    "kg", "liter" -> 1000.0
    else -> 1.0
}

internal fun canonicalStockUnit(unit: String): String = when (unit.lowercase()) {
    "kg" -> "gram"
    "liter" -> "ml"
    else -> unit.lowercase()
}

internal fun stockUnitName(unit: String): String = when (unit.lowercase()) {
    "kg" -> "Kilogram (kg)"
    "g" -> "Gram (g)"
    "gram" -> "Gram (g)"
    "liter" -> "Liter (L)"
    "ml" -> "Mililiter (ml)"
    "pcs" -> "Pcs"
    "dus" -> "Dus"
    else -> unit
}

internal fun stockUnitShort(unit: String): String = when (unit.lowercase()) {
    "gram" -> "GRAM"
    "g" -> "GRAM"
    "kg" -> "KG"
    "liter" -> "LITER"
    "ml" -> "ML"
    "pcs" -> "PCS"
    else -> unit.uppercase()
}

internal fun withdrawalUnitOptions(baseUnit: String, packageSize: Double?): List<String> = when (baseUnit.lowercase()) {
    "gram", "g" -> listOf(baseUnit, "kg")
    "kg" -> listOf("kg", "gram")
    "ml" -> listOf("ml", "liter")
    "liter", "l" -> listOf(baseUnit, "ml")
    "pcs" -> if ((packageSize ?: 0.0) > 0) listOf("pcs", "dus") else listOf("pcs")
    else -> listOf(baseUnit)
}

internal fun withdrawalToBaseFactor(baseUnit: String, selectedUnit: String, packageSize: Double?): Double? {
    val base = baseUnit.lowercase()
    val unit = selectedUnit.lowercase()
    return when (base) {
        "gram", "g" -> when (unit) { "gram", "g" -> 1.0; "kg" -> 1000.0; else -> null }
        "kg" -> when (unit) { "kg" -> 1.0; "gram", "g" -> 0.001; else -> null }
        "ml" -> when (unit) { "ml" -> 1.0; "liter", "l" -> 1000.0; else -> null }
        "liter", "l" -> when (unit) { "liter", "l" -> 1.0; "ml" -> 0.001; else -> null }
        "pcs" -> when (unit) { "pcs" -> 1.0; "dus" -> packageSize?.takeIf { it > 0 }; else -> null }
        else -> if (base == unit) 1.0 else null
    }
}

internal fun sanitizeQuantity(value: String): String {
    val cleaned = value.filter { it.isDigit() || it == '.' }
    val dot = cleaned.indexOf('.')
    return if (dot < 0) cleaned else cleaned.substring(0, dot + 1) + cleaned.substring(dot + 1).replace(".", "")
}

private val quantityFormatThreadLocal = object : ThreadLocal<DecimalFormat>() {
    override fun initialValue(): DecimalFormat = DecimalFormat("#,##0.###", DecimalFormatSymbols(Locale.US))
}

private val indonesianNumberFormatThreadLocal = object : ThreadLocal<DecimalFormat>() {
    override fun initialValue(): DecimalFormat = DecimalFormat("#,##0.###", DecimalFormatSymbols(idLocale))
}

private val indonesianTwoDecimalFormatThreadLocal = object : ThreadLocal<DecimalFormat>() {
    override fun initialValue(): DecimalFormat = DecimalFormat("#,##0.##", DecimalFormatSymbols(idLocale))
}

private val airMineralRegex = Regex("\\bair\\b|galon", RegexOption.IGNORE_CASE)

internal fun formatQuantityDisplay(value: String?): String {
    val number = value?.replace(',', '.')?.toDoubleOrNull() ?: return "0"
    val formatter = quantityFormatThreadLocal.get() ?: DecimalFormat("#,##0.###", DecimalFormatSymbols(Locale.US))
    return formatter.format(number)
}

internal fun formatIndonesianNumber(value: Double, maxFractionDigits: Int = 3): String {
    val normalized = if (kotlin.math.abs(value) < 0.0005) 0.0 else value
    val formatter = if (maxFractionDigits <= 2) {
        indonesianTwoDecimalFormatThreadLocal.get() ?: DecimalFormat("#,##0.##", DecimalFormatSymbols(idLocale))
    } else {
        indonesianNumberFormatThreadLocal.get() ?: DecimalFormat("#,##0.###", DecimalFormatSymbols(idLocale))
    }
    return formatter.format(normalized)
}

internal fun formatIndonesianQuantityInput(raw: String): String {
    val cleaned = raw.filter { it.isDigit() || it == ',' }
    val commaIdx = cleaned.indexOf(',')
    val intRaw = (if (commaIdx >= 0) cleaned.substring(0, commaIdx) else cleaned)
        .replace(Regex("^0+(?=\\d)"), "")
    val decRaw = if (commaIdx >= 0) cleaned.substring(commaIdx + 1).replace(",", "").take(3) else null
    val intFormatted = if (intRaw.isEmpty()) "" else buildString {
        intRaw.forEachIndexed { idx, ch ->
            if (idx > 0 && (intRaw.length - idx) % 3 == 0) append('.')
            append(ch)
        }
    }
    return if (decRaw != null) "${intFormatted.ifEmpty { "0" }},$decRaw" else intFormatted
}

internal fun parseIndonesianNumber(raw: String?): Double? {
    val text = raw?.trim().orEmpty()
    if (text.isBlank()) return null
    return text.replace(".", "").replace(',', '.').toDoubleOrNull()
}

internal fun stockEquivalentLabel(value: Double, unit: String, itemName: String = ""): String? {
    val abs = kotlin.math.abs(value)
    if (abs < 0.0005) return null
    val u = unit.trim().lowercase(Locale.ROOT)
    if (u == "ml" && airMineralRegex.containsMatchIn(itemName)) {
        return when {
            abs >= 19_000.0 -> "= ${formatIndonesianNumber(value / 19_000.0, 2)} galon"
            abs >= 1_000.0 -> "= ${formatIndonesianNumber(value / 1_000.0, 2)} liter (${formatIndonesianNumber(value / 19_000.0, 2)} galon)"
            else -> null
        }
    }
    if (u == "ml" && abs >= 1_000.0) return "= ${formatIndonesianNumber(value / 1_000.0, 2)} liter"
    if ((u == "gram" || u == "g") && abs >= 1_000.0) return "= ${formatIndonesianNumber(value / 1_000.0, 2)} kg"
    return null
}

internal fun formatStockWithEquivalent(value: String?, unit: String, itemName: String = ""): String {
    val number = value?.trim()?.toDoubleOrNull() ?: parseIndonesianNumber(value) ?: 0.0
    val base = "${formatIndonesianNumber(number)} $unit".trim()
    val eq = stockEquivalentLabel(number, unit, itemName)
    return if (eq != null) "$base ($eq)" else base
}

/** Hitung jeda polling berikutnya (ms) dengan backoff bertahap saat koneksi bermasalah. */
internal fun nextPollingDelayMillis(isStaffOrManager: Boolean, consecutiveErrors: Int): Long {
    val baseMs = if (isStaffOrManager) 6_000L else 8_000L
    if (consecutiveErrors <= 0) return baseMs
    val shift = consecutiveErrors.coerceAtMost(3)
    return (baseMs * (1L shl shift)).coerceAtMost(30_000L)
}
