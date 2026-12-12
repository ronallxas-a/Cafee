package com.kopiaiyee.app

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.kopiaiyee.app.network.IngredientOpnameSessionDto
import com.kopiaiyee.app.network.OrderDto
import com.kopiaiyee.app.network.RestockDto
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun orderPaymentMethodLabel(method: String?): String = when (method?.trim()?.lowercase(Locale.ROOT)) {
    "cash", "kasir", "tunai" -> "Bayar di Kasir (Tunai)"
    "bank_transfer", "transfer" -> "Transfer"
    "qris" -> "QRIS"
    "e_wallet", "ewallet" -> "E-Wallet"
    else -> "Bayar di Kasir (Tunai)"
}

internal fun isPayAtCashierOrder(order: OrderDto): Boolean {
    val method = order.paymentMethod?.trim()?.lowercase(Locale.ROOT)
    return method.isNullOrBlank() || method == "cash" || method == "kasir" || method == "tunai"
}

internal data class PaymentSuccessCelebration(
    val orderNumber: String,
    val title: String,
    val subtitle: String,
    val totalFormatted: String,
    val paymentMethodText: String,
    val actionLabel: String = "Lihat Pesanan"
)

internal data class LiveOrderAlert(
    val id: Long,
    val isCashierAlert: Boolean,
    val isPayAtCashier: Boolean,
    val title: String,
    val message: String,
    val actionLabel: String,
    val targetTab: String? = null
)

internal class OrderSoundAndNotifier(private val context: Context) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var ttsReady = false
    private var pendingSpeech: String? = null
    private var tts: TextToSpeech? = null

    init {
        ensureNotificationChannel()
        tts = runCatching {
            TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val indonesian = Locale.forLanguageTag("id-ID")
                    val langResult = tts?.setLanguage(indonesian)
                    if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                        tts?.setLanguage(Locale.getDefault())
                    }
                    tts?.setSpeechRate(0.98f)
                    ttsReady = true
                    pendingSpeech?.let { queued ->
                        pendingSpeech = null
                        speakNow(queued)
                    }
                }
            }
        }.getOrNull()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                val audioAttr = AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build()
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Notifikasi Pesanan Coffee A/I",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Pemberitahuan pesanan baru masuk di kasir dan persetujuan pembayaran pelanggan."
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 260, 140, 260)
                    setSound(soundUri, audioAttr)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    private fun playChime(isSuccess: Boolean) {
        // Putar nada notifikasi sistem + fallback ToneGenerator agar tetap terdengar jelas di emulator maupun HP.
        val playedRingtone = runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(appContext, uri)
            if (ringtone != null) {
                ringtone.play()
                true
            } else false
        }.getOrDefault(false)

        if (!playedRingtone || !isSuccess) {
            runCatching {
                val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 95)
                tone.startTone(
                    if (isSuccess) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_BEEP2,
                    320
                )
                mainHandler.postDelayed({ runCatching { tone.release() } }, 500)
            }
        }
    }

    private fun speakNow(text: String) {
        if (ttsReady) {
            runCatching {
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kopiai_${System.currentTimeMillis()}")
            }
        } else {
            pendingSpeech = text
        }
    }

    private fun postSystemNotification(
        notificationId: Int,
        title: String,
        body: String,
        targetTab: String? = null
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        val intent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (!targetTab.isNullOrBlank()) {
                putExtra(EXTRA_TARGET_TAB, targetTab)
            }
        }
        val pendingFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getActivity(appContext, notificationId, intent, pendingFlags)
        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        runCatching {
            NotificationManagerCompat.from(appContext).notify(notificationId, notification)
        }
    }

    fun notifyCashierNewOrder(order: OrderDto) {
        val payAtCashier = isPayAtCashierOrder(order)
        val customer = order.customerName?.takeIf { it.isNotBlank() } ?: "Pelanggan"
        val title = if (payAtCashier) {
            "Pesanan Baru Masuk · Bayar di Kasir"
        } else {
            "Pesanan Baru Masuk · Transfer"
        }
        val body = if (payAtCashier) {
            "Pesanan ${order.orderNumber} dari $customer (${orderPaymentMethodLabel(order.paymentMethod)}). Tunggu pelanggan membayar dulu di kasir sebelum menyelesaikan pesanan."
        } else {
            "Pesanan ${order.orderNumber} dari $customer (${orderPaymentMethodLabel(order.paymentMethod)}). Silakan periksa pembayaran dan proses pesanan."
        }
        val spoken = if (payAtCashier) {
            "Ada pesanan baru masuk dari $customer. Pembayaran di kasir, harap tunggu pelanggan membayar terlebih dahulu."
        } else {
            "Ada pesanan baru masuk dari $customer dengan metode transfer. Silakan periksa antrean kasir."
        }

        playChime(isSuccess = false)
        mainHandler.postDelayed({ speakNow(spoken) }, 450)
        postSystemNotification((order.id % Int.MAX_VALUE).toInt() + 1000, title, body, targetTab = TARGET_TAB_ORDERS)
    }

    fun notifyManagerOpnameApprovalNeeded(session: IngredientOpnameSessionDto) {
        val submitter = session.submittedByName?.takeIf { it.isNotBlank() }
            ?: session.performedByName?.takeIf { it.isNotBlank() }
            ?: "Petugas"
        val totalItems = session.details.size
        val varianceCount = session.details.count { detail ->
            val diff = detail.difference?.replace(',', '.')?.toDoubleOrNull()
                ?: run {
                    val phys = detail.physicalStock?.replace(',', '.')?.toDoubleOrNull()
                    val sys = detail.systemStock?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
                    phys?.minus(sys)
                }
            diff != null && kotlin.math.abs(diff) > 0.000001
        }
        val title = "Persetujuan Stock Opname · ${session.opnameNumber}"
        val body = "Sesi ${session.opnameNumber} diajukan oleh $submitter ($totalItems bahan, $varianceCount selisih). Ketuk untuk masuk ke menu Setujui / Tolak."
        val spoken = "Ada pengajuan stock opname dari $submitter yang menunggu persetujuan. Silakan tinjau untuk setujui atau tolak."

        playChime(isSuccess = false)
        mainHandler.postDelayed({ speakNow(spoken) }, 450)
        postSystemNotification(
            notificationId = (session.id % Int.MAX_VALUE).toInt() + 9000,
            title = title,
            body = body,
            targetTab = "Stock Opname"
        )
    }

    fun notifyManagerRestockRequest(request: RestockDto, pendingCount: Int) {
        val requester = request.requestedByName?.takeIf { it.isNotBlank() } ?: "Kasir"
        val title = if (pendingCount > 1) {
            "Permintaan Restok Masuk ($pendingCount Menunggu)"
        } else {
            "Permintaan Restok · ${request.menuName}"
        }
        val body = "$requester mengajukan restok ${request.menuName} sebanyak ${request.quantityRequested} unit (stok saat ini ${request.currentStock}). Ketuk untuk masuk ke menu Setujui / Tolak Restok."
        val spoken = "Ada permintaan restok ${request.menuName} dari $requester yang menunggu persetujuan."

        playChime(isSuccess = false)
        mainHandler.postDelayed({ speakNow(spoken) }, 450)
        postSystemNotification(
            notificationId = (request.id % Int.MAX_VALUE).toInt() + 12000,
            title = title,
            body = body,
            targetTab = "Restok"
        )
    }

    fun notifyManagerLowStockAlert(lowIngredientCount: Int, sampleName: String) {
        val title = "Peringatan Stok Bahan Kritis ($lowIngredientCount Bahan)"
        val body = "Stok bahan $sampleName${if (lowIngredientCount > 1) " dan ${lowIngredientCount - 1} bahan lainnya" else ""} berada di batas minimum atau kritis. Ketuk untuk periksa dan ambil stok dari Gudang."
        val spoken = "Perhatian, ada $lowIngredientCount bahan baku dengan stok kritis termasuk $sampleName. Silakan periksa persediaan."

        playChime(isSuccess = false)
        mainHandler.postDelayed({ speakNow(spoken) }, 450)
        postSystemNotification(
            notificationId = 15000 + lowIngredientCount,
            title = title,
            body = body,
            targetTab = TARGET_TAB_LOW_STOCK
        )
    }

    fun notifyManagerRecipeValidationNeeded(totalPending: Int, sampleName: String, isMenuRecipe: Boolean) {
        val title = "Validasi Resep Menunggu ($totalPending Resep)"
        val body = "Resep $sampleName${if (totalPending > 1) " dan ${totalPending - 1} resep lainnya" else ""} menunggu validasi Admin atau Supervisor. Ketuk untuk langsung masuk ke menu Validasi Resep."
        val spoken = "Ada $totalPending resep termasuk $sampleName yang menunggu validasi."

        playChime(isSuccess = false)
        mainHandler.postDelayed({ speakNow(spoken) }, 450)
        postSystemNotification(
            notificationId = 17000 + totalPending,
            title = title,
            body = body,
            targetTab = if (isMenuRecipe) TARGET_TAB_RECIPE_VALIDATION else TARGET_TAB_PREP_VALIDATION
        )
    }

    fun notifyCustomerOrderAccepted(order: OrderDto) {
        val title = "Pembayaran Diterima · Pesanan Dibuat"
        val body = "Pembayaran untuk pesanan ${order.orderNumber} sudah disetujui. Pesananmu sudah diterima dan sedang dibuat!"
        val spoken = "Pembayaran berhasil disetujui. Pesanan kamu sudah diterima dan sedang dibuat."

        playChime(isSuccess = true)
        mainHandler.postDelayed({ speakNow(spoken) }, 420)
        postSystemNotification((order.id % Int.MAX_VALUE).toInt() + 5000, title, body, targetTab = "Pesanan")
    }

    fun notifyBaristaOrderReadyToBrew(order: OrderDto) {
        val customer = order.customerName?.takeIf { it.isNotBlank() } ?: "Pelanggan"
        val title = "Pesanan Lunas Masuk · Siap Diracik"
        val body = "Pesanan ${order.orderNumber} dari $customer sudah dibayar di kasir. Silakan mulai meracik dan konfirmasi selesai."
        val spoken = "Pesanan dari $customer sudah lunas. Silakan segera diracik."

        playChime(isSuccess = false)
        mainHandler.postDelayed({ speakNow(spoken) }, 450)
        postSystemNotification((order.id % Int.MAX_VALUE).toInt() + 3000, title, body, targetTab = TARGET_TAB_ORDERS)
    }

    fun notifyCustomerOrderCompleted(order: OrderDto) {
        val title = "Pesanan Siap · Akan Segera Diantar"
        val body = "Pesanan ${order.orderNumber} sudah siap disajikan. Semua status selesai & pesanan akan segera diantar!"
        val spoken = "Pesanan kamu sudah siap dan akan segera diantar."

        playChime(isSuccess = true)
        mainHandler.postDelayed({ speakNow(spoken) }, 420)
        postSystemNotification((order.id % Int.MAX_VALUE).toInt() + 7000, title, body, targetTab = TARGET_TAB_CUSTOMER_DONE)
    }

    fun playConfirmationSoundOnly() {
        playChime(isSuccess = true)
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
            tts = null
        }
    }

    companion object {
        private const val CHANNEL_ID = "kopiaiyee_order_alerts_v1"
        internal const val EXTRA_TARGET_TAB = "kopiaiyee_target_tab"
        internal const val TARGET_TAB_ORDERS = "kopiaiyee_target_orders"
        internal const val TARGET_TAB_CUSTOMER_DONE = "kopiaiyee_target_customer_done"
        internal const val TARGET_TAB_LOW_STOCK = "kopiaiyee_target_low_stock"
        internal const val TARGET_TAB_RECIPE_VALIDATION = "kopiaiyee_target_recipe_validation"
        internal const val TARGET_TAB_PREP_VALIDATION = "kopiaiyee_target_prep_validation"
    }
}

@Composable
internal fun LiveOrderAlertBanner(
    alert: LiveOrderAlert?,
    onAction: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "alert_bell_pulse")
    val bellScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bell_scale"
    )

    AnimatedVisibility(
        visible = alert != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(tween(260)),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(tween(220)),
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        alert?.let { current ->
            val containerBg = if (current.isCashierAlert) Color(0xFF281911) else Color(0xFF1B3B22)
            val borderColor = if (current.isCashierAlert) RoastGold else CoffeeGreenLight
            val accentColor = if (current.isCashierAlert) CoffeePeach else CoffeeGreenLight

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onAction),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = containerBg),
                border = BorderStroke(1.2.dp, borderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (current.isCashierAlert) Icons.Rounded.NotificationsActive else Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        scaleX = bellScale
                                        scaleY = bellScale
                                    }
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = current.title,
                                color = CoffeePaper,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = current.message,
                                color = CoffeeCream.copy(alpha = 0.9f),
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                modifier = Modifier.padding(top = 3.dp)
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Tutup notifikasi",
                                tint = CoffeeCream.copy(alpha = 0.75f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Tutup", color = CoffeeCream.copy(alpha = 0.8f), fontSize = 12.sp)
                        }
                        Button(
                            onClick = onAction,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (current.isCashierAlert) RoastGold else CoffeeGreen,
                                contentColor = if (current.isCashierAlert) EspressoCanvas else Color.White
                            )
                        ) {
                            Text(current.actionLabel, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun PaymentSuccessAnimationOverlay(
    celebration: PaymentSuccessCelebration?,
    onAction: () -> Unit,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = celebration != null,
        enter = fadeIn(tween(240)),
        exit = fadeOut(tween(260))
    ) {
        celebration?.let { info ->
            val circleScale = remember(info.orderNumber) { Animatable(0.25f) }
            val checkProgress = remember(info.orderNumber) { Animatable(0f) }
            val burstProgress = remember(info.orderNumber) { Animatable(0f) }
            val contentAlpha = remember(info.orderNumber) { Animatable(0f) }

            val infiniteTransition = rememberInfiniteTransition(label = "paid_ripple")
            val rippleScale by infiniteTransition.animateFloat(
                initialValue = 1.0f,
                targetValue = 1.48f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1400, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "ripple_scale"
            )
            val rippleAlpha by infiniteTransition.animateFloat(
                initialValue = 0.42f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1400, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "ripple_alpha"
            )

            LaunchedEffect(info.orderNumber) {
                launch {
                    circleScale.animateTo(
                        1f,
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                }
                launch {
                    burstProgress.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
                }
                delay(200)
                launch {
                    checkProgress.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
                }
                delay(180)
                launch {
                    contentAlpha.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false) {},
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFAF4)),
                    border = BorderStroke(1.2.dp, Color(0xFFE5D2BE)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Animasi lingkaran centang + ripple + partikel perayaan
                        Box(
                            modifier = Modifier.size(136.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val baseRadius = size.minDimension * 0.30f

                                // Gelombang ripple hijau lembut
                                drawCircle(
                                    color = CoffeeGreen.copy(alpha = rippleAlpha),
                                    radius = baseRadius * rippleScale,
                                    center = center,
                                    style = Stroke(width = 4.dp.toPx())
                                )

                                // Partikel perayaan emas & hijau yang menyebar keluar
                                val particleColors = listOf(
                                    CoffeeGreen,
                                    RoastGold,
                                    CoffeeCaramel,
                                    CoffeeGreenLight,
                                    CoffeeBrown
                                )
                                val pCount = 10
                                val pProgress = burstProgress.value
                                val pFade = (1f - (pProgress * 0.85f)).coerceIn(0f, 1f)
                                for (i in 0 until pCount) {
                                    val angle = (2.0 * PI * i / pCount) - (PI / 2.0)
                                    val dist = baseRadius * (1.05f + 0.72f * pProgress)
                                    val px = center.x + (cos(angle) * dist).toFloat()
                                    val py = center.y + (sin(angle) * dist).toFloat()
                                    val radius = (if (i % 2 == 0) 4.5.dp else 3.2.dp).toPx() * (1f - pProgress * 0.35f)
                                    drawCircle(
                                        color = particleColors[i % particleColors.size].copy(alpha = pFade),
                                        radius = radius.coerceAtLeast(1f),
                                        center = Offset(px, py)
                                    )
                                }

                                // Lingkaran utama centang dengan scale bouncy
                                val mainR = baseRadius * circleScale.value
                                drawCircle(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFF388E3C), Color(0xFF1B5E20))
                                    ),
                                    radius = mainR,
                                    center = center
                                )

                                // Path centang putih tergambar halus (animated path draw)
                                if (checkProgress.value > 0.01f) {
                                    val fullPath = Path().apply {
                                        moveTo(center.x - mainR * 0.36f, center.y + mainR * 0.02f)
                                        lineTo(center.x - mainR * 0.08f, center.y + mainR * 0.30f)
                                        lineTo(center.x + mainR * 0.38f, center.y - mainR * 0.24f)
                                    }
                                    val measure = PathMeasure()
                                    measure.setPath(fullPath, false)
                                    val partial = Path()
                                    measure.getSegment(0f, measure.length * checkProgress.value, partial, true)
                                    drawPath(
                                        path = partial,
                                        color = Color.White,
                                        style = Stroke(
                                            width = 5.dp.toPx(),
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.graphicsLayer { alpha = contentAlpha.value }
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFE8F5E9))
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "🔊 Nada & Suara TTS Aktif",
                                    color = CoffeeGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = info.title,
                                color = CoffeeDark,
                                fontFamily = CoffeeDisplayFont,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = info.subtitle,
                                color = MutedText,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFF3E8DA))
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("No. Pesanan", color = MutedText, fontSize = 12.sp)
                                    Text(info.orderNumber, color = CoffeeDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Metode Bayar", color = MutedText, fontSize = 12.sp)
                                    Text(info.paymentMethodText, color = CoffeeBrown, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Total Bayar", color = MutedText, fontSize = 12.sp)
                                    Text(info.totalFormatted, color = CoffeeGreen, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = onAction,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CoffeeGreen,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(info.actionLabel, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            TextButton(onClick = onDismiss) {
                                Text("Tutup", color = MutedText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
