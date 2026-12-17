package com.kopiaiyee.app

import com.kopiaiyee.app.network.ApiClient
import com.kopiaiyee.app.network.MenuItemDto
import com.kopiaiyee.app.network.OrderDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KopiDomainTest {

    private fun sampleDrink(
        price: String = "25000.00",
        discount: Int = 0,
        temps: List<String> = listOf("hot", "cold")
    ) = MenuItemDto(
        id = 1L,
        categoryId = 1L,
        categoryName = "Kopi",
        name = "Kopi Susu Gula Aren",
        price = price,
        discountPercent = discount,
        temperatureOptions = temps
    )

    private fun sampleSnack(price: String = "18000") = MenuItemDto(
        id = 2L,
        categoryId = 2L,
        categoryName = "Camilan",
        name = "Croissant Butter",
        price = price
    )

    @Test
    fun salePriceRupiah_appliesDiscountAndClampsOutOfRange() {
        assertEquals(25000L, sampleDrink(price = "25000.00", discount = 0).salePriceRupiah())
        assertEquals(20000L, sampleDrink(price = "25000.00", discount = 20).salePriceRupiah())
        assertEquals(0L, sampleDrink(price = "25000", discount = 150).salePriceRupiah())
        assertEquals(25000L, sampleDrink(price = "25000", discount = -10).salePriceRupiah())
    }

    @Test
    fun cartLine_addsPremiumCupExtraOnlyForTakeawayDrinks() {
        val drinkLine = CartLine(menu = sampleDrink(price = "20000"), quantity = 2, temperature = "cold", cupType = "premium")
        assertEquals(CUP_PREMIUM_EXTRA, drinkLine.cupExtra("takeaway"))
        assertEquals(0L, drinkLine.cupExtra("dine_in"))
        assertEquals((20000L + CUP_PREMIUM_EXTRA) * 2, drinkLine.lineTotal("takeaway"))
        assertEquals(40000L, drinkLine.lineTotal("dine_in"))

        val snackLine = CartLine(menu = sampleSnack(price = "18000"), quantity = 2, cupType = "premium")
        assertEquals(0L, snackLine.cupExtra("takeaway"))
        assertEquals(36000L, snackLine.lineTotal("takeaway"))
    }

    @Test
    fun resolveMenuImageUrl_normalizesRelativeAndStoredLocalhostUrls() {
        val base = "http://192.168.1.50:8001/api/"
        assertNull(ApiClient.resolveMenuImageUrl("   ", base))
        assertEquals(
            "http://192.168.1.50:8001/storage/menus/latte.jpg",
            ApiClient.resolveMenuImageUrl("/storage/menus/latte.jpg", base)
        )
        assertEquals(
            "http://192.168.1.50:8001/storage/menus/latte.jpg",
            ApiClient.resolveMenuImageUrl("http://10.0.2.2:8000/storage/menus/latte.jpg", base)
        )
        assertEquals(
            "https://cdn.example.com/images/latte.jpg",
            ApiClient.resolveMenuImageUrl("https://cdn.example.com/images/latte.jpg", base)
        )
    }

    @Test
    fun moneyAndQuantityHelpers_parseAndFormatSafely() {
        assertEquals("20,000", formatMoneyInput("20000"))
        assertEquals(20000L, parseMoneyInput("Rp 20.000"))
        assertEquals("0", formatMoneyInput("000"))
        assertEquals("12.59", sanitizeQuantity("12.5.9abc"))
        assertEquals(1000.0, withdrawalToBaseFactor("gram", "kg", null)!!, 0.0001)
        assertEquals(24.0, withdrawalToBaseFactor("pcs", "dus", 24.0)!!, 0.0001)
        assertNull(withdrawalToBaseFactor("pcs", "dus", 0.0))
    }

    @Test
    fun toggleTemperatureOption_neverLeavesEmptySelection() {
        assertEquals(listOf("cold"), toggleTemperatureOption(listOf("hot", "cold"), "hot"))
        assertEquals(listOf("cold"), toggleTemperatureOption(listOf("cold"), "cold"))
        assertEquals(listOf("hot", "cold"), toggleTemperatureOption(listOf("cold"), "hot"))
    }

    @Test
    fun formatOrderReceiptDateTime_parsesSqlTimestamp() {
        val parsed = formatOrderReceiptDateTime("2026-10-12 09:30:00")
        assertEquals("09:30", parsed.time)
        assertTrue(parsed.date.contains("2026"))
    }

    @Test
    fun nextPollingDelayMillis_appliesBoundedExponentialBackoff() {
        assertEquals(6_000L, nextPollingDelayMillis(isStaffOrManager = true, consecutiveErrors = 0))
        assertEquals(8_000L, nextPollingDelayMillis(isStaffOrManager = false, consecutiveErrors = 0))
        assertEquals(12_000L, nextPollingDelayMillis(isStaffOrManager = true, consecutiveErrors = 1))
        assertEquals(24_000L, nextPollingDelayMillis(isStaffOrManager = true, consecutiveErrors = 2))
        assertEquals(30_000L, nextPollingDelayMillis(isStaffOrManager = true, consecutiveErrors = 5))
    }

    @Test
    fun orderDto_statusHelpersSeparateUnpaidBaristaQueueAndCompleted() {
        val unpaid = OrderDto(id = 1L, orderNumber = "KA-1", orderStatus = "pending", paymentStatus = "cash_due")
        val paidBrewing = OrderDto(id = 2L, orderNumber = "KA-2", orderStatus = "accepted", paymentStatus = "paid")
        val completed = OrderDto(id = 3L, orderNumber = "KA-3", orderStatus = "completed", paymentStatus = "paid")
        val cancelled = OrderDto(id = 4L, orderNumber = "KA-4", orderStatus = "cancelled", paymentStatus = "failed")

        assertFalse(unpaid.isPaid())
        assertFalse(unpaid.isReadyForBarista())
        assertFalse(unpaid.isCompleted())
        assertFalse(unpaid.isCancelled())

        assertTrue(paidBrewing.isPaid())
        assertTrue(paidBrewing.isReadyForBarista())
        assertFalse(paidBrewing.isCompleted())

        assertTrue(completed.isPaid())
        assertFalse(completed.isReadyForBarista())
        assertTrue(completed.isCompleted())

        assertTrue(cancelled.isCancelled())
        assertFalse(cancelled.isReadyForBarista())
    }

    @Test
    fun canValidateOrderReady_allowsCashierBaristaChefAndAdminOnly() {
        assertTrue(canValidateOrderReady("cashier"))
        assertTrue(canValidateOrderReady("CASHIER"))
        assertTrue(canValidateOrderReady("kasir"))
        assertTrue(canValidateOrderReady("barista"))
        assertTrue(canValidateOrderReady("chef"))
        assertTrue(canValidateOrderReady("koki"))
        assertTrue(canValidateOrderReady("admin"))

        assertFalse(canValidateOrderReady("customer"))
        assertFalse(canValidateOrderReady("waiter"))
        assertFalse(canValidateOrderReady("supervisor"))
        assertFalse(canValidateOrderReady("guest"))
        assertFalse(canValidateOrderReady(""))
    }

    @Test
    fun cleanAuthInput_stripsWhitespaceAndInvisibleCopyPasteCharacters() {
        assertEquals("Andre1@gmail.com", cleanAuthInput(" \u00A0Andre1@gmail.com\u200B\uFEFF "))
        assertEquals("0813665919922", cleanAuthInput("\u200C0813665919922\t\n"))
        assertEquals("", cleanAuthInput("  \u00A0\u200B "))
    }

    @Test
    fun indonesianStockFormattingAndUnitEquivalents_renderAndParseCleanly() {
        assertEquals("80.009", formatIndonesianNumber(80009.0))
        assertEquals("60.800", formatIndonesianNumber(60800.0))
        assertEquals("12,5", formatIndonesianNumber(12.5))
        assertEquals("80.009", formatIndonesianQuantityInput("80009"))
        assertEquals("60.500", formatIndonesianQuantityInput("60.500"))
        assertEquals("12,5", formatIndonesianQuantityInput("12,5"))
        assertEquals(80009.0, parseIndonesianNumber("80.009")!!, 0.0001)
        assertEquals(60500.0, parseIndonesianNumber("60.500")!!, 0.0001)
        assertEquals(12.5, parseIndonesianNumber("12,5")!!, 0.0001)

        assertEquals("95.000 ml (= 5 galon)", formatStockWithEquivalent("95000.000", "ml", "Air mineral"))
        assertEquals("50.000 gram (= 50 kg)", formatStockWithEquivalent("50000.000", "gram", "Beras Putih"))
        assertEquals("20.000 ml (= 20 liter)", formatStockWithEquivalent("20000.000", "ml", "Sirup Vanila"))
        assertEquals("171 pcs", formatStockWithEquivalent("171.000", "pcs", "Box Makanan"))
    }

    @Test
    fun loyaltyCoinsAndChannelHelpers_computeThresholdAndRedemptionSafely() {
        assertEquals(0, estimateEarnedCoins(0L))
        assertEquals(0, estimateEarnedCoins(99_999L))
        assertEquals(10, estimateEarnedCoins(100_000L))
        assertEquals(10, estimateEarnedCoins(199_000L))
        assertEquals(20, estimateEarnedCoins(205_000L))

        assertEquals(0, maxRedeemableDiscountCoins(coinBalance = 0, payableAfterMenuDiscountRupiah = 50_000L))
        assertEquals(0, maxRedeemableDiscountCoins(coinBalance = 10, payableAfterMenuDiscountRupiah = 500L))
        assertEquals(10, maxRedeemableDiscountCoins(coinBalance = 10, payableAfterMenuDiscountRupiah = 25_000L))
        assertEquals(15, maxRedeemableDiscountCoins(coinBalance = 40, payableAfterMenuDiscountRupiah = 15_500L))

        assertEquals(8, sampleDrink(price = "8000").freeRewardCoinCost())
        assertEquals(16, sampleDrink(price = "15500").freeRewardCoinCost())
        assertEquals("http://192.168.100.9:8001", ApiClient.webBaseOrigin("http://192.168.100.9:8001/api/"))
        assertEquals("🌐 Pesan Web", orderChannelLabel("web"))
        assertEquals("📱 Aplikasi", orderChannelLabel("app"))
    }

    @Test
    fun syncedDesignPalettes_meetWcagAaNormalTextContrast() {
        val white = androidx.compose.ui.graphics.Color.White
        assertTrue(wcagContrastRatio(white, PurrCaramel) >= 4.5)
        assertTrue(wcagContrastRatio(PurrCaramel, white) >= 4.5)
        assertTrue(wcagContrastRatio(white, PurrBrown) >= 4.5)
        assertTrue(wcagContrastRatio(WarmCreamPalette.muted, CoffeeCream) >= 4.5)
        assertTrue(wcagContrastRatio(QuantroLightPalette.muted, QuantroLightPalette.canvas) >= 4.5)
        assertTrue(wcagContrastRatio(QuantroLightPalette.accent, white) >= 4.5)
        assertTrue(wcagContrastRatio(QuantroDarkPalette.muted, QuantroDarkPalette.card) >= 4.5)
        assertTrue(wcagContrastRatio(QuantroDarkPalette.ctaText, QuantroDarkPalette.ctaBg) >= 4.5)
    }
}
