package com.kopiaiyee.app.network

import com.google.gson.annotations.SerializedName
import com.kopiaiyee.app.BuildConfig
import java.net.URI
import okhttp3.ConnectionPool
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// ---------- Authentication ----------
data class LoginRequest(val identifier: String, val password: String)
data class RegisterRequest(
    val name: String,
    val email: String?,
    val phone: String?,
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String
)
data class UserDto(
    val id: Long? = null,
    val name: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val role: String? = null,
    @SerializedName("coin_balance") val coinBalance: Int = 0
)
data class LoginResponse(
    val success: Boolean = false,
    val message: String? = null,
    val token: String? = null,
    val user: UserDto? = null
)
data class CurrentUserResponse(val success: Boolean = false, val user: UserDto? = null)
data class BasicResponse(val success: Boolean = false, val message: String? = null, val id: Long? = null, val user: UserDto? = null)
data class HealthResponse(val success: Boolean = false, val message: String? = null)

// ---------- Menu ----------
data class CategoryDto(
    val id: Long,
    val name: String,
    @SerializedName("sort_order") val sortOrder: Int? = null,
    @SerializedName("is_active") val isActive: Int? = 1,
    @SerializedName("menu_count") val menuCount: Int? = 0
)
data class CategoryResponse(val success: Boolean = false, val data: List<CategoryDto> = emptyList())
data class CategorySaveRequest(
    val name: String,
    @SerializedName("sort_order") val sortOrder: Int,
    @SerializedName("is_active") val isActive: Boolean = true
)
data class CategoryUpdateRequest(
    val name: String? = null,
    @SerializedName("sort_order") val sortOrder: Int? = null,
    @SerializedName("is_active") val isActive: Boolean? = null
)
data class MenuItemDto(
    val id: Long,
    @SerializedName("category_id") val categoryId: Long,
    @SerializedName("category_name") val categoryName: String? = null,
    val name: String,
    val description: String? = null,
    // DECIMAL MySQL sering dikirim Laravel sebagai string, jadi diterima sebagai String.
    val price: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("image_urls") val imageUrls: List<String> = emptyList(),
    @SerializedName("discount_percent") val discountPercent: Int? = 0,
    val stock: Int? = null,
    @SerializedName("is_available") val isAvailable: Int? = null,
    @SerializedName("is_featured") val isFeatured: Int? = null,
    @SerializedName("temperature_options") val temperatureOptions: List<String> = emptyList(),
    @SerializedName("recipe_status") val recipeStatus: String? = null,
    @SerializedName("reward_coin_cost") val rewardCoinCost: Int? = null
) {
    fun priceRupiah(): Long = price?.toDoubleOrNull()?.toLong() ?: 0L
    fun freeRewardCoinCost(): Int = rewardCoinCost ?: maxOf(1, ((priceRupiah() + 999L) / 1000L).toInt())
    fun discountPercentValue(): Int = (discountPercent ?: 0).coerceIn(0, 100)
    fun salePriceRupiah(): Long {
        val base = priceRupiah()
        return (base * (100 - discountPercentValue()) / 100.0).toLong()
    }
    fun galleryImageUrls(): List<String> = (imageUrls + listOfNotNull(imageUrl))
        .map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(5)
    fun isDrink(): Boolean = categoryName.equals("Kopi", ignoreCase = true) || categoryName.equals("Non-Kopi", ignoreCase = true)
    fun availableTemperatureOptions(): List<String> {
        if (!isDrink()) return emptyList()
        val normalized = listOf("hot", "cold").filter { option ->
            temperatureOptions.any { it.trim().equals(option, ignoreCase = true) }
        }
        return normalized.ifEmpty { listOf("hot", "cold") }
    }
}
data class CupTypeDto(val value: String, val label: String, val extra: Int = 0)
data class TakeawayOptionsDto(@SerializedName("cup_types") val cupTypes: List<CupTypeDto> = emptyList())
data class MenuResponse(
    val success: Boolean = false,
    val data: List<MenuItemDto> = emptyList(),
    @SerializedName("takeaway_options") val takeawayOptions: TakeawayOptionsDto? = null
)

// ---------- Order payloads / order history ----------
data class CreateOrderItemRequest(
    @SerializedName("menu_item_id") val menuItemId: Long,
    val quantity: Int,
    val temperature: String? = null,
    @SerializedName("cup_type") val cupType: String? = null,
    @SerializedName("item_notes") val itemNotes: String? = null
)
data class CreateOrderRequest(
    @SerializedName("customer_name") val customerName: String,
    @SerializedName("customer_phone") val customerPhone: String? = null,
    @SerializedName("service_type") val serviceType: String,
    @SerializedName("table_number") val tableNumber: String? = null,
    val notes: String? = null,
    @SerializedName("payment_method") val paymentMethod: String,
    val items: List<CreateOrderItemRequest>,
    @SerializedName("transfer_destination_id") val transferDestinationId: Long? = null,
    @SerializedName("order_channel") val orderChannel: String = "app",
    @SerializedName("coin_reward_type") val coinRewardType: String? = null,
    @SerializedName("redeem_coins") val redeemCoins: Int? = null,
    @SerializedName("free_reward_menu_item_id") val freeRewardMenuItemId: Long? = null,
    @SerializedName("free_reward_temperature") val freeRewardTemperature: String? = null,
    @SerializedName("free_reward_cup_type") val freeRewardCupType: String? = null
)
data class CreatedOrderData(
    val id: Long? = null,
    @SerializedName("order_id") val orderId: Long? = null,
    @SerializedName("order_number") val orderNumber: String? = null,
    @SerializedName("order_channel") val orderChannel: String? = null,
    val subtotal: String? = null,
    @SerializedName("service_fee") val serviceFee: String? = null,
    @SerializedName("discount_amount") val discountAmount: String? = null,
    @SerializedName("total_amount") val totalAmount: String? = null,
    @SerializedName("payment_status") val paymentStatus: String? = null,
    @SerializedName("order_status") val orderStatus: String? = null,
    @SerializedName("coins_spent") val coinsSpent: Int = 0,
    @SerializedName("coin_discount_amount") val coinDiscountAmount: String? = null,
    @SerializedName("coin_reward_type") val coinRewardType: String? = null,
    @SerializedName("coin_reward_summary") val coinRewardSummary: String? = null,
    @SerializedName("coin_balance") val coinBalance: Int? = null
)
data class CreateOrderResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: CreatedOrderData? = null
)
data class OrderItemDto(
    val id: Long? = null,
    @SerializedName("menu_item_id") val menuItemId: Long? = null,
    @SerializedName("item_name_snapshot") val itemName: String? = null,
    @SerializedName("unit_price") val unitPrice: String? = null,
    val quantity: Int = 1,
    @SerializedName("line_total") val lineTotal: String? = null,
    @SerializedName("item_notes") val itemNotes: String? = null,
    val temperature: String? = null,
    @SerializedName("cup_type") val cupType: String? = null,
    @SerializedName("cup_extra") val cupExtra: String? = null,
    @SerializedName("discount_percent") val discountPercent: Int = 0,
    @SerializedName("discount_amount") val discountAmount: String? = null,
    @SerializedName("is_free_reward") val isFreeReward: Int = 0
)
data class OrderDto(
    val id: Long,
    @SerializedName("order_number") val orderNumber: String,
    @SerializedName("customer_name") val customerName: String? = null,
    @SerializedName("customer_phone") val customerPhone: String? = null,
    @SerializedName("service_type") val serviceType: String? = null,
    @SerializedName("table_number") val tableNumber: String? = null,
    val notes: String? = null,
    val subtotal: String? = null,
    @SerializedName("service_fee") val serviceFee: String? = null,
    @SerializedName("discount_amount") val discountAmount: String? = null,
    @SerializedName("total_amount") val totalAmount: String? = null,
    @SerializedName("order_status") val orderStatus: String? = null,
    @SerializedName("payment_status") val paymentStatus: String? = null,
    @SerializedName("payment_method") val paymentMethod: String? = null,
    @SerializedName("order_channel") val orderChannel: String? = null,
    @SerializedName("coins_earned") val coinsEarned: Int = 0,
    @SerializedName("coins_spent") val coinsSpent: Int = 0,
    @SerializedName("coin_discount_amount") val coinDiscountAmount: String? = null,
    @SerializedName("coin_reward_type") val coinRewardType: String? = null,
    @SerializedName("coin_reward_summary") val coinRewardSummary: String? = null,
    @SerializedName("created_by_name") val createdByName: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("paid_at") val paidAt: String? = null,
    @SerializedName("transfer_confirmed") val transferConfirmed: Boolean = false,
    @SerializedName("transfer_proof_note") val transferProofNote: String? = null,
    @SerializedName("receipt_url") val receiptUrl: String? = null,
    val items: List<OrderItemDto> = emptyList()
) {
    fun totalRupiah(): Long = totalAmount?.toDoubleOrNull()?.toLong() ?: 0L
    fun isPaid(): Boolean = paymentStatus.equals("paid", ignoreCase = true)
    fun isCompleted(): Boolean = orderStatus?.lowercase() in listOf("completed", "done", "selesai", "served")
    fun isCancelled(): Boolean = orderStatus?.lowercase() in listOf("cancelled", "canceled", "batal") ||
        paymentStatus?.lowercase() in listOf("failed", "expired", "cancelled")
    fun isReadyForBarista(): Boolean = isPaid() && !isCompleted() && !isCancelled()
}
data class OrderListResponse(val success: Boolean = false, val data: List<OrderDto> = emptyList(), val message: String? = null)

data class CoinTransactionDto(
    val id: Long,
    @SerializedName("order_id") val orderId: Long? = null,
    val type: String = "",
    val coins: Int = 0,
    @SerializedName("balance_after") val balanceAfter: Int = 0,
    val description: String = "",
    @SerializedName("created_at") val createdAt: String? = null
)
data class CoinSummaryDto(
    @SerializedName("coin_balance") val coinBalance: Int = 0,
    @SerializedName("min_order_for_coins") val minOrderForCoins: Long = 100000L,
    @SerializedName("coins_per_threshold") val coinsPerThreshold: Int = 10,
    @SerializedName("rupiah_per_coin") val rupiahPerCoin: Long = 1000L,
    val transactions: List<CoinTransactionDto> = emptyList()
)
data class CoinSummaryResponse(
    val success: Boolean = false,
    val data: CoinSummaryDto? = null,
    val message: String? = null
)

// ---------- Admin / stock / staff ----------
data class OnDutyStaffDto(
    val id: Long,
    val name: String,
    val role: String
)

data class AdminDashboardDto(
    @SerializedName("today_sales") val todaySales: String? = null,
    @SerializedName("week_sales") val weekSales: String? = null,
    @SerializedName("month_sales") val monthSales: String? = null,
    @SerializedName("today_orders") val todayOrders: Int = 0,
    @SerializedName("pending_orders") val pendingOrders: Int = 0,
    @SerializedName("menu_count") val menuCount: Int = 0,
    @SerializedName("low_stock_count") val lowStockCount: Int = 0,
    @SerializedName("staff_count") val staffCount: Int = 0,
    @SerializedName("work_day") val workDay: String? = null,
    @SerializedName("on_duty_count") val onDutyCount: Int = 0,
    @SerializedName("on_duty_by_role") val onDutyByRole: Map<String, Int> = emptyMap(),
    @SerializedName("on_duty_staff") val onDutyStaff: List<OnDutyStaffDto> = emptyList()
)
data class AdminDashboardResponse(val success: Boolean = false, val data: AdminDashboardDto? = null, val message: String? = null)

data class FinanceChartDto(
    val date: String? = null,
    @SerializedName("first_date") val firstDate: String? = null,
    val period: String = "daily",
    val labels: List<String> = emptyList(),
    val sales: List<Double> = emptyList(),
    val expenses: List<Double> = emptyList(),
    val hpp: List<Double> = emptyList(),
    @SerializedName("sales_total") val salesTotal: String? = null,
    @SerializedName("expense_total") val expenseTotal: String? = null,
    @SerializedName("hpp_total") val hppTotal: String? = null,
    @SerializedName("estimated_gross_profit") val estimatedGrossProfit: String? = null,
    @SerializedName("estimated_operating_result") val estimatedOperatingResult: String? = null,
    @SerializedName("uncosted_lines") val uncostedLines: Int = 0,
    @SerializedName("unverified_cost_lines") val unverifiedCostLines: Int = 0
)
data class FinanceChartResponse(val success: Boolean = false, val data: FinanceChartDto? = null, val message: String? = null)
data class AdminExpenseDto(
    val id: Long,
    val title: String,
    val amount: String? = null,
    val category: String? = null,
    val note: String? = null,
    @SerializedName("recorded_by_name") val recordedByName: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
) {
    fun amountRupiah(): Long = amount?.toDoubleOrNull()?.toLong() ?: 0L
}
data class AdminExpenseListResponse(val success: Boolean = false, val data: List<AdminExpenseDto> = emptyList(), val message: String? = null)
data class ExpenseCreateRequest(val title: String, val amount: Long, val note: String? = null, val category: String = "other")
data class OrderCancelRequest(val note: String)
data class StockOpnameDto(
    val id: Long,
    @SerializedName("menu_item_id") val menuItemId: Long,
    @SerializedName("menu_name") val menuName: String? = null,
    @SerializedName("system_stock") val systemStock: Int,
    @SerializedName("physical_stock") val physicalStock: Int,
    val difference: Int,
    val note: String? = null,
    @SerializedName("performed_by_name") val performedByName: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)
data class StockOpnameListResponse(val success: Boolean = false, val data: List<StockOpnameDto> = emptyList(), val message: String? = null)
data class StockOpnameRequest(
    @SerializedName("menu_item_id") val menuItemId: Long,
    @SerializedName("physical_stock") val physicalStock: Int,
    val note: String? = null
)

// ---------- Bahan baku, resep, dan Stock Opname berbasis persetujuan ----------
data class IngredientDto(
    val id: Long,
    val name: String,
    val unit: String,
    @SerializedName("ingredient_type") val ingredientType: String = "raw_material",
    @SerializedName("preparation_recipe_status") val preparationRecipeStatus: String? = null,
    @SerializedName("current_stock") val currentStock: String? = null,
    @SerializedName("minimum_stock") val minimumStock: String? = null,
    @SerializedName("unit_cost") val unitCost: String? = null,
    @SerializedName("critical_stock") val criticalStock: String? = null,
    @SerializedName("category_id") val categoryId: Long? = null,
    @SerializedName("category_name") val categoryName: String? = null,
    @SerializedName("supplier_name") val supplierName: String? = null,
    val area: String? = null,
    @SerializedName("stock_verified_at") val stockVerifiedAt: String? = null,
    @SerializedName("cost_verified_at") val costVerifiedAt: String? = null,
    @SerializedName("warehouse_item_id") val warehouseItemId: Long? = null,
    @SerializedName("warehouse_stock") val warehouseStock: String? = null,
    @SerializedName("warehouse_unit_cost") val warehouseUnitCost: String? = null,
    @SerializedName("warehouse_unit") val warehouseUnit: String? = null,
    @SerializedName("warehouse_purchase_unit") val warehousePurchaseUnit: String? = null,
    @SerializedName("is_active") val isActive: Int = 1
) {
    fun stockValue(): Double = currentStock?.toDoubleOrNull() ?: 0.0
}
data class IngredientListResponse(val success: Boolean = false, val data: List<IngredientDto> = emptyList(), val message: String? = null)
data class WarehouseItemDto(
    val id: Long,
    val name: String,
    @SerializedName("purchase_unit") val purchaseUnit: String,
    @SerializedName("base_unit") val baseUnit: String,
    @SerializedName("conversion_to_base") val conversionToBase: String,
    @SerializedName("package_size") val packageSize: String? = null,
    @SerializedName("current_stock") val currentStock: String,
    @SerializedName("minimum_stock") val minimumStock: String,
    @SerializedName("critical_stock") val criticalStock: String,
    @SerializedName("unit_cost") val unitCost: String,
    @SerializedName("created_by_name") val createdByName: String? = null
)
data class WarehouseItemListResponse(val success: Boolean = false, val data: List<WarehouseItemDto> = emptyList(), val message: String? = null)
data class WarehouseItemCreateRequest(
    val name: String,
    @SerializedName("purchase_unit") val purchaseUnit: String,
    val quantity: Double,
    @SerializedName("unit_price") val unitPrice: Double,
    @SerializedName("package_size") val packageSize: Double? = null,
    @SerializedName("minimum_stock") val minimumStock: Double = 0.0,
    @SerializedName("critical_stock") val criticalStock: Double = 0.0
)
data class WarehouseLinkIngredientRequest(
    @SerializedName("warehouse_item_id") val warehouseItemId: Long,
    @SerializedName("category_id") val categoryId: Long? = null
)
data class WarehouseWithdrawalRequest(
    @SerializedName("ingredient_id") val ingredientId: Long,
    val quantity: Double,
    val unit: String
)
data class WarehouseMovementDto(
    val id: Long,
    @SerializedName("warehouse_item_id") val warehouseItemId: Long,
    @SerializedName("item_name") val itemName: String? = null,
    @SerializedName("movement_type") val movementType: String,
    @SerializedName("entered_quantity") val enteredQuantity: String,
    @SerializedName("entered_unit") val enteredUnit: String,
    @SerializedName("quantity_change") val quantityChange: String,
    @SerializedName("stock_after") val stockAfter: String,
    @SerializedName("unit_cost") val unitCost: String,
    @SerializedName("total_cost") val totalCost: String,
    @SerializedName("occurred_at") val occurredAt: String,
    @SerializedName("user_name") val userName: String? = null
)
data class WarehouseMovementListResponse(val success: Boolean = false, val data: List<WarehouseMovementDto> = emptyList(), val message: String? = null)
data class IngredientCategoryDto(val id: Long, val name: String, val area: String = "other")
data class IngredientCategoryListResponse(val success: Boolean = false, val data: List<IngredientCategoryDto> = emptyList(), val message: String? = null)
data class IngredientCreateRequest(
    val name: String,
    val unit: String,
    @SerializedName("current_stock") val currentStock: Double,
    @SerializedName("minimum_stock") val minimumStock: Double = 0.0,
    @SerializedName("unit_cost") val unitCost: Double = 0.0,
    @SerializedName("category_id") val categoryId: Long? = null,
    @SerializedName("critical_stock") val criticalStock: Double = 0.0,
    @SerializedName("supplier_name") val supplierName: String? = null,
    @SerializedName("ingredient_type") val ingredientType: String = "raw_material"
)
data class IngredientUpdateRequest(
    val name: String,
    val unit: String,
    @SerializedName("minimum_stock") val minimumStock: Double,
    @SerializedName("unit_cost") val unitCost: Double,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("critical_stock") val criticalStock: Double = 0.0,
    @SerializedName("category_id") val categoryId: Long? = null,
    @SerializedName("supplier_name") val supplierName: String = ""
)
data class IngredientStockInRequest(
    val quantity: Double,
    val note: String,
    @SerializedName("unit_cost") val unitCost: Double? = null,
    @SerializedName("supplier_name") val supplierName: String? = null,
    @SerializedName("invoice_number") val invoiceNumber: String? = null
)
data class IngredientCostVerificationRequest(val source: String, val note: String? = null)
data class RecipeIngredientDto(
    val id: Long? = null,
    @SerializedName("menu_item_id") val menuItemId: Long,
    @SerializedName("menu_name") val menuName: String? = null,
    @SerializedName("ingredient_id") val ingredientId: Long,
    @SerializedName("ingredient_name") val ingredientName: String? = null,
    val unit: String? = null,
    @SerializedName("quantity_per_serving") val quantityPerServing: String? = null
)
data class RecipeListResponse(val success: Boolean = false, val data: List<RecipeIngredientDto> = emptyList(), val message: String? = null)
data class RecipeLineRequest(
    @SerializedName("ingredient_id") val ingredientId: Long,
    @SerializedName("quantity_per_serving") val quantityPerServing: Double
)
data class RecipeSaveRequest(val items: List<RecipeLineRequest>)
data class PreparationRecipeLineDto(
    val id: Long? = null,
    @SerializedName("semi_finished_ingredient_id") val semiFinishedIngredientId: Long,
    @SerializedName("semi_finished_name") val semiFinishedName: String? = null,
    @SerializedName("output_unit") val outputUnit: String? = null,
    @SerializedName("preparation_recipe_status") val preparationRecipeStatus: String? = null,
    @SerializedName("ingredient_id") val ingredientId: Long,
    @SerializedName("ingredient_name") val ingredientName: String? = null,
    val unit: String? = null,
    @SerializedName("quantity_per_unit") val quantityPerUnit: Double = 0.0
)
data class PreparationRecipeListResponse(val success: Boolean = false, val data: List<PreparationRecipeLineDto> = emptyList(), val message: String? = null)
data class PreparationRecipeComponentRequest(
    @SerializedName("ingredient_id") val ingredientId: Long,
    @SerializedName("quantity_per_unit") val quantityPerUnit: Double
)
data class PreparationRecipeSaveRequest(val items: List<PreparationRecipeComponentRequest>)
data class IngredientProductionRequest(val quantity: Double, val note: String)
data class IngredientProductionDto(
    val id: Long,
    @SerializedName("batch_number") val batchNumber: String,
    @SerializedName("ingredient_name") val ingredientName: String,
    val unit: String,
    @SerializedName("quantity_produced") val quantityProduced: Double,
    @SerializedName("unit_cost") val unitCost: Double,
    @SerializedName("total_cost") val totalCost: Double,
    val note: String? = null,
    @SerializedName("produced_by_name") val producedByName: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    val items: List<IngredientProductionDetailDto> = emptyList()
)
data class IngredientProductionDetailDto(
    @SerializedName("ingredient_name") val ingredientName: String,
    val unit: String,
    @SerializedName("quantity_used") val quantityUsed: Double,
    @SerializedName("unit_cost_snapshot") val unitCost: Double,
    @SerializedName("line_total") val lineTotal: Double
)
data class IngredientProductionListResponse(val success: Boolean = false, val data: List<IngredientProductionDto> = emptyList(), val message: String? = null)
data class IngredientProductionResponse(val success: Boolean = false, val message: String? = null, val data: IngredientProductionResultDto? = null)
data class IngredientProductionResultDto(
    @SerializedName("batch_id") val batchId: Long,
    @SerializedName("batch_number") val batchNumber: String,
    @SerializedName("quantity_produced") val quantityProduced: Double,
    @SerializedName("unit_cost") val unitCost: Double,
    @SerializedName("total_cost") val totalCost: Double,
    @SerializedName("cost_verified") val costVerified: Boolean
)
data class InventoryReportItemDto(
    val id: Long,
    val name: String,
    val unit: String,
    @SerializedName("ingredient_type") val ingredientType: String = "raw_material",
    @SerializedName("current_stock") val currentStock: Double = 0.0,
    @SerializedName("stock_in") val stockIn: Double = 0.0,
    val consumed: Double = 0.0,
    @SerializedName("estimated_value") val estimatedValue: Double = 0.0,
    @SerializedName("stock_status") val stockStatus: String? = null
)
data class InventoryReportResponse(val success: Boolean = false, val data: List<InventoryReportItemDto> = emptyList(), val message: String? = null)
data class StockPurchaseItemDto(
    @SerializedName("ingredient_name") val ingredientName: String,
    @SerializedName("quantity_received") val quantityReceived: Double,
    val unit: String,
    @SerializedName("unit_cost") val unitCost: Double,
    @SerializedName("line_total") val lineTotal: Double
)
data class StockPurchaseDto(
    val id: Long,
    @SerializedName("purchase_number") val purchaseNumber: String,
    @SerializedName("supplier_name") val supplierName: String? = null,
    @SerializedName("invoice_number") val invoiceNumber: String? = null,
    @SerializedName("purchased_at") val purchasedAt: String? = null,
    @SerializedName("total_cost") val totalCost: Double = 0.0,
    val note: String? = null,
    val items: List<StockPurchaseItemDto> = emptyList()
)
data class StockPurchaseListResponse(val success: Boolean = false, val data: List<StockPurchaseDto> = emptyList(), val message: String? = null)
data class InventoryReportRequest(
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String,
    val area: String? = null
)
data class InventoryReportSnapshotDto(
    val id: Long,
    @SerializedName("report_number") val reportNumber: String,
    @SerializedName("period_start") val periodStart: String,
    @SerializedName("period_end") val periodEnd: String,
    @SerializedName("snapshot_at") val snapshotAt: String? = null,
    @SerializedName("item_count") val itemCount: Int = 0,
    val details: List<InventoryReportSnapshotDetailDto> = emptyList()
)
data class InventoryReportSnapshotDetailDto(
    @SerializedName("ingredient_name_snapshot") val ingredientName: String,
    @SerializedName("ingredient_type_snapshot") val ingredientType: String = "raw_material",
    @SerializedName("area_snapshot") val area: String? = null,
    @SerializedName("unit_snapshot") val unit: String,
    @SerializedName("system_stock") val systemStock: Double = 0.0,
    @SerializedName("stock_in") val stockIn: Double = 0.0,
    val consumed: Double = 0.0,
    @SerializedName("physical_stock") val physicalStock: Double? = null,
    val difference: Double? = null,
    @SerializedName("unit_cost_snapshot") val unitCost: Double = 0.0,
    val note: String? = null
)
data class InventoryReportSnapshotListResponse(val success: Boolean = false, val data: List<InventoryReportSnapshotDto> = emptyList(), val message: String? = null)
data class InventoryReportSnapshotResponse(val success: Boolean = false, val data: InventoryReportSnapshotDto? = null, val message: String? = null)
data class OpnameDetailDto(
    val id: Long,
    @SerializedName("ingredient_id") val ingredientId: Long,
    @SerializedName("ingredient_name") val ingredientName: String,
    val unit: String,
    @SerializedName("system_stock") val systemStock: String? = null,
    @SerializedName("physical_stock") val physicalStock: String? = null,
    val difference: String? = null,
    @SerializedName("unit_cost") val unitCost: String? = null,
    @SerializedName("variance_value") val varianceValue: String? = null,
    @SerializedName("reason_code") val reasonCode: String? = null,
    val note: String? = null,
    @SerializedName("counted_by") val countedBy: Long? = null,
    @SerializedName("counted_at") val countedAt: String? = null
)
data class IngredientOpnameSessionDto(
    val id: Long,
    @SerializedName("opname_number") val opnameNumber: String,
    val status: String,
    @SerializedName("performed_by") val performedBy: Long? = null,
    @SerializedName("performed_by_name") val performedByName: String? = null,
    @SerializedName("submitted_by_name") val submittedByName: String? = null,
    @SerializedName("approved_by_name") val approvedByName: String? = null,
    @SerializedName("reject_note") val rejectNote: String? = null,
    @SerializedName("total_variance_value") val totalVarianceValue: String? = null,
    @SerializedName("started_at") val startedAt: String? = null,
    @SerializedName("submitted_at") val submittedAt: String? = null,
    @SerializedName("approved_at") val approvedAt: String? = null,
    @SerializedName("rejected_at") val rejectedAt: String? = null,
    val details: List<OpnameDetailDto> = emptyList()
)
data class IngredientOpnameResponse(val success: Boolean = false, val data: IngredientOpnameSessionDto? = null, val message: String? = null, val id: Long? = null)
data class IngredientOpnameHistoryResponse(val success: Boolean = false, val data: List<IngredientOpnameSessionDto> = emptyList(), val message: String? = null)
data class OpnameCountUpdateRequest(
    @SerializedName("physical_stock") val physicalStock: Double,
    @SerializedName("reason_code") val reasonCode: String? = null,
    val note: String? = null
)
data class OpnameRejectRequest(val note: String)

// ---------- Daftar belanja bulanan (mandiri, tidak terikat menu_items) ----------
data class ShoppingListItemDto(
    val id: Long,
    @SerializedName("item_name") val itemName: String,
    val quantity: String? = null,
    val unit: String = "pcs",
    @SerializedName("planned_date") val plannedDate: String? = null,
    @SerializedName("estimated_cost") val estimatedCost: String? = null,
    val note: String? = null,
    val status: String = "planned",
    @SerializedName("created_by_name") val createdByName: String? = null,
    @SerializedName("purchased_at") val purchasedAt: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
) {
    fun estimatedCostRupiah(): Long = estimatedCost?.toDoubleOrNull()?.toLong() ?: 0L
    fun isPurchased(): Boolean = status.equals("purchased", ignoreCase = true)
}
data class ShoppingListResponse(val success: Boolean = false, val data: List<ShoppingListItemDto> = emptyList(), val message: String? = null)
data class ShoppingListCreateRequest(
    @SerializedName("item_name") val itemName: String,
    val quantity: Double,
    val unit: String,
    @SerializedName("planned_date") val plannedDate: String? = null,
    @SerializedName("estimated_cost") val estimatedCost: Long? = null,
    val note: String? = null
)
data class ShoppingListStatusRequest(val status: String)
data class MenuCreateRequest(
    @SerializedName("category_id") val categoryId: Long,
    val name: String,
    val description: String? = null,
    val price: Long,
    val stock: Int,
    @SerializedName("is_available") val isAvailable: Boolean = true,
    @SerializedName("is_featured") val isFeatured: Boolean = false,
    @SerializedName("temperature_options") val temperatureOptions: List<String> = emptyList(),
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("image_urls") val imageUrls: List<String> = emptyList(),
    @SerializedName("discount_percent") val discountPercent: Int = 0
)
data class MenuImageUploadData(
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("image_urls") val imageUrls: List<String> = emptyList()
)
data class MenuImageUploadResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: MenuImageUploadData? = null
)
data class MenuUpdateRequest(
    val price: Long,
    @SerializedName("is_available") val isAvailable: Boolean,
    @SerializedName("discount_percent") val discountPercent: Int = 0,
    @SerializedName("category_id") val categoryId: Long? = null,
    val name: String? = null,
    val description: String? = null,
    @SerializedName("temperature_options") val temperatureOptions: List<String>? = null
)
data class RestockRequest(
    @SerializedName("menu_item_id") val menuItemId: Long,
    @SerializedName("quantity_requested") val quantityRequested: Int,
    val note: String? = null
)
data class RestockDto(
    val id: Long,
    @SerializedName("menu_item_id") val menuItemId: Long,
    @SerializedName("menu_name") val menuName: String,
    @SerializedName("current_stock") val currentStock: Int,
    @SerializedName("quantity_requested") val quantityRequested: Int,
    val status: String,
    val note: String? = null,
    @SerializedName("requested_by_name") val requestedByName: String? = null,
    @SerializedName("reviewed_by_name") val reviewedByName: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)
data class RestockListResponse(val success: Boolean = false, val data: List<RestockDto> = emptyList())
data class RestockReviewRequest(val decision: String, val note: String? = null)
data class StaffCreateRequest(
    val name: String,
    val email: String?,
    val phone: String?,
    val password: String,
    val role: String
)
data class TransferDestinationDto(
    val id: Long,
    val provider: String,
    @SerializedName("account_name") val accountName: String,
    @SerializedName("account_number") val accountNumber: String,
    @SerializedName("is_active") val isActive: Int = 1
)
data class TransferDestinationListResponse(
    val success: Boolean = false,
    val data: List<TransferDestinationDto> = emptyList(),
    val message: String? = null
)
data class TransferDestinationRequest(
    val provider: String,
    @SerializedName("account_name") val accountName: String,
    @SerializedName("account_number") val accountNumber: String,
    @SerializedName("is_active") val isActive: Boolean = true
)

data class StaffDto(
    val id: Long,
    val name: String,
    val email: String? = null,
    val phone: String? = null,
    val role: String,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("is_on_duty") val isOnDuty: Int = 0
)
data class StaffListResponse(val success: Boolean = false, val data: List<StaffDto> = emptyList())
data class StaffDutyRequest(@SerializedName("is_working") val isWorking: Boolean)
data class StaffWorkReportItemDto(
    val id: Long,
    val name: String,
    val email: String? = null,
    val phone: String? = null,
    val role: String,
    @SerializedName("is_on_duty") val isOnDuty: Boolean = false,
    @SerializedName("started_at") val startedAt: String? = null,
    val hours: Double = 0.0,
    @SerializedName("orders_served") val ordersServed: Int = 0
)
data class StaffWorkReportResponse(
    val success: Boolean = false,
    val data: List<StaffWorkReportItemDto> = emptyList(),
    val note: String? = null,
    val message: String? = null
)
data class StaffPasswordResetRequest(
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String
)

data class AdminPaymentDto(
    val id: Long,
    @SerializedName("order_id") val orderId: Long,
    @SerializedName("order_number") val orderNumber: String? = null,
    @SerializedName("customer_name") val customerName: String? = null,
    val amount: String? = null,
    val method: String? = null,
    val provider: String? = null,
    val status: String? = null,
    @SerializedName("order_payment_status") val orderPaymentStatus: String? = null,
    @SerializedName("destination_provider") val destinationProvider: String? = null,
    @SerializedName("account_name") val accountName: String? = null,
    @SerializedName("account_number") val accountNumber: String? = null,
    @SerializedName("paid_at") val paidAt: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
) {
    fun amountRupiah(): Long = amount?.toDoubleOrNull()?.toLong() ?: 0L
}
data class AdminPaymentListResponse(
    val success: Boolean = false,
    val data: List<AdminPaymentDto> = emptyList(),
    val message: String? = null
)
data class StockMovementDto(
    val id: Long,
    @SerializedName("menu_name") val menuName: String? = null,
    @SerializedName("staff_name") val staffName: String? = null,
    @SerializedName("movement_type") val movementType: String,
    @SerializedName("quantity_change") val quantityChange: Int,
    @SerializedName("stock_before") val stockBefore: Int,
    @SerializedName("stock_after") val stockAfter: Int,
    val note: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)
data class StockMovementListResponse(val success: Boolean = false, val data: List<StockMovementDto> = emptyList())
data class IngredientStockMovementDto(
    val id: Long,
    @SerializedName("ingredient_name") val ingredientName: String? = null,
    val unit: String? = null,
    @SerializedName("staff_name") val staffName: String? = null,
    @SerializedName("movement_type") val movementType: String,
    @SerializedName("quantity_change") val quantityChange: String? = null,
    @SerializedName("stock_before") val stockBefore: String? = null,
    @SerializedName("stock_after") val stockAfter: String? = null,
    val note: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
) {
    fun changeValue(): Double = quantityChange?.toDoubleOrNull() ?: 0.0
}
data class IngredientStockMovementListResponse(val success: Boolean = false, val data: List<IngredientStockMovementDto> = emptyList(), val message: String? = null)

interface ApiService {
    @GET("health") suspend fun health(): HealthResponse
    @GET("categories") suspend fun getCategories(): CategoryResponse
    @GET("menu-items") suspend fun getMenuItems(): MenuResponse
    @GET("admin/categories") suspend fun getAdminCategories(@Header("Authorization") authorization: String): CategoryResponse
    @POST("admin/categories") suspend fun createCategory(@Header("Authorization") authorization: String, @Body request: CategorySaveRequest): BasicResponse
    @PATCH("admin/categories/{categoryId}") suspend fun updateCategory(@Header("Authorization") authorization: String, @Path("categoryId") categoryId: Long, @Body request: CategoryUpdateRequest): BasicResponse
    @DELETE("admin/categories/{categoryId}") suspend fun archiveCategory(@Header("Authorization") authorization: String, @Path("categoryId") categoryId: Long): BasicResponse
    @POST("register") suspend fun register(@Body request: RegisterRequest): LoginResponse
    @POST("login") suspend fun login(@Body request: LoginRequest): LoginResponse
    @GET("user") suspend fun getCurrentUser(@Header("Authorization") authorization: String): CurrentUserResponse
    @GET("coins") suspend fun getMyCoins(@Header("Authorization") authorization: String): CoinSummaryResponse
    @POST("logout") suspend fun logout(@Header("Authorization") authorization: String): BasicResponse

    @POST("orders") suspend fun createCustomerOrder(@Header("Authorization") authorization: String, @Body request: CreateOrderRequest): CreateOrderResponse
    @GET("orders") suspend fun getMyOrders(@Header("Authorization") authorization: String): OrderListResponse

    @GET("cashier/orders") suspend fun getCashierOrders(@Header("Authorization") authorization: String): OrderListResponse
    @POST("staff/orders") suspend fun createStaffOrder(@Header("Authorization") authorization: String, @Body request: CreateOrderRequest): CreateOrderResponse
    @POST("cashier/orders/{orderNumber}/paid") suspend fun markOrderPaid(@Header("Authorization") authorization: String, @Path("orderNumber") orderNumber: String): BasicResponse
    @POST("cashier/orders/{orderNumber}/cancel") suspend fun cancelOrderBeforeProcessing(@Header("Authorization") authorization: String, @Path("orderNumber") orderNumber: String, @Body request: OrderCancelRequest): BasicResponse
    @POST("staff/orders/{orderNumber}/complete") suspend fun markOrderCompleted(@Header("Authorization") authorization: String, @Path("orderNumber") orderNumber: String): BasicResponse
    @POST("cashier/restock-requests") suspend fun requestRestock(@Header("Authorization") authorization: String, @Body request: RestockRequest): BasicResponse

    @GET("admin/dashboard") suspend fun getAdminDashboard(@Header("Authorization") authorization: String): AdminDashboardResponse
    @GET("admin/finance-chart") suspend fun getFinanceChart(@Header("Authorization") authorization: String, @Query("period") period: String, @Query("date") date: String? = null): FinanceChartResponse
    @GET("admin/expenses") suspend fun getAdminExpenses(@Header("Authorization") authorization: String): AdminExpenseListResponse
    @POST("admin/expenses") suspend fun createAdminExpense(@Header("Authorization") authorization: String, @Body request: ExpenseCreateRequest): BasicResponse
    @POST("admin/daily-closing") suspend fun closeDailyBusiness(@Header("Authorization") authorization: String): BasicResponse
    // Stock Opname bahan baku; POST tanpa body memulai sesi dan mengunci mutasi stok.
    @GET("stock-opname/active") suspend fun getActiveIngredientOpname(@Header("Authorization") authorization: String): IngredientOpnameResponse
    @GET("admin/stock-opnames") suspend fun getIngredientOpnameHistory(@Header("Authorization") authorization: String): IngredientOpnameHistoryResponse
    @POST("admin/stock-opnames") suspend fun startIngredientOpname(@Header("Authorization") authorization: String): IngredientOpnameResponse
    @PATCH("stock-opnames/{sessionId}/details/{detailId}") suspend fun updateIngredientOpnameCount(@Header("Authorization") authorization: String, @Path("sessionId") sessionId: Long, @Path("detailId") detailId: Long, @Body request: OpnameCountUpdateRequest): BasicResponse
    @POST("stock-opnames/{sessionId}/submit") suspend fun submitIngredientOpname(@Header("Authorization") authorization: String, @Path("sessionId") sessionId: Long): BasicResponse
    @POST("admin/stock-opnames/{sessionId}/cancel") suspend fun cancelIngredientOpname(@Header("Authorization") authorization: String, @Path("sessionId") sessionId: Long): BasicResponse
    @POST("admin/stock-opnames/{sessionId}/approve") suspend fun approveIngredientOpname(@Header("Authorization") authorization: String, @Path("sessionId") sessionId: Long): BasicResponse
    @POST("admin/stock-opnames/{sessionId}/reject") suspend fun rejectIngredientOpname(@Header("Authorization") authorization: String, @Path("sessionId") sessionId: Long, @Body request: OpnameRejectRequest): BasicResponse

    @GET("admin/ingredients") suspend fun getIngredients(@Header("Authorization") authorization: String): IngredientListResponse
    @POST("admin/warehouse-items/{id}/stock-in") suspend fun addWarehouseStock(@Header("Authorization") authorization: String, @Path("id") id: Long, @Body request: Map<String, Double>): BasicResponse
    @GET("admin/warehouse-items") suspend fun getWarehouseItems(@Header("Authorization") authorization: String): WarehouseItemListResponse
    @POST("admin/warehouse-items") suspend fun createWarehouseItem(@Header("Authorization") authorization: String, @Body request: WarehouseItemCreateRequest): BasicResponse
    @POST("admin/ingredients/from-warehouse") suspend fun linkIngredientFromWarehouse(@Header("Authorization") authorization: String, @Body request: WarehouseLinkIngredientRequest): BasicResponse
    @POST("admin/warehouse-items/{warehouseItemId}/withdraw") suspend fun withdrawWarehouseStock(@Header("Authorization") authorization: String, @Path("warehouseItemId") warehouseItemId: Long, @Body request: WarehouseWithdrawalRequest): BasicResponse
    @GET("admin/warehouse-movements") suspend fun getWarehouseMovements(@Header("Authorization") authorization: String): WarehouseMovementListResponse
    @GET("admin/ingredient-preparation-recipes") suspend fun getPreparationRecipes(@Header("Authorization") authorization: String): PreparationRecipeListResponse
    @PUT("admin/ingredients/{ingredientId}/preparation-recipe") suspend fun savePreparationRecipe(@Header("Authorization") authorization: String, @Path("ingredientId") ingredientId: Long, @Body request: PreparationRecipeSaveRequest): BasicResponse
    @POST("admin/ingredients/{ingredientId}/preparation-recipe/validate") suspend fun validatePreparationRecipe(@Header("Authorization") authorization: String, @Path("ingredientId") ingredientId: Long): BasicResponse
    @POST("admin/ingredients/{ingredientId}/produce") suspend fun produceIngredient(@Header("Authorization") authorization: String, @Path("ingredientId") ingredientId: Long, @Body request: IngredientProductionRequest): IngredientProductionResponse
    @GET("admin/ingredient-productions") suspend fun getIngredientProductions(@Header("Authorization") authorization: String): IngredientProductionListResponse
    @GET("admin/ingredient-categories") suspend fun getIngredientCategories(@Header("Authorization") authorization: String): IngredientCategoryListResponse
    @POST("admin/ingredients") suspend fun createIngredient(@Header("Authorization") authorization: String, @Body request: IngredientCreateRequest): BasicResponse
    @PATCH("admin/ingredients/{ingredientId}") suspend fun updateIngredient(@Header("Authorization") authorization: String, @Path("ingredientId") ingredientId: Long, @Body request: IngredientUpdateRequest): BasicResponse
    @POST("admin/ingredients/{ingredientId}/verify-cost") suspend fun verifyIngredientCost(@Header("Authorization") authorization: String, @Path("ingredientId") ingredientId: Long, @Body request: IngredientCostVerificationRequest): BasicResponse
    @POST("admin/ingredients/{ingredientId}/stock-in") suspend fun addIngredientStock(@Header("Authorization") authorization: String, @Path("ingredientId") ingredientId: Long, @Body request: IngredientStockInRequest): BasicResponse
    @GET("admin/stock-purchases") suspend fun getStockPurchases(@Header("Authorization") authorization: String): StockPurchaseListResponse
    @GET("admin/menu-recipes") suspend fun getMenuRecipes(@Header("Authorization") authorization: String): RecipeListResponse
    @PUT("admin/menu-items/{menuId}/recipe") suspend fun saveMenuRecipe(@Header("Authorization") authorization: String, @Path("menuId") menuId: Long, @Body request: RecipeSaveRequest): BasicResponse
    @POST("admin/menu-items/{menuId}/recipe/validate") suspend fun validateMenuRecipe(@Header("Authorization") authorization: String, @Path("menuId") menuId: Long): BasicResponse
    @GET("admin/inventory-report") suspend fun getInventoryReport(@Header("Authorization") authorization: String, @Query("start_date") startDate: String, @Query("end_date") endDate: String): InventoryReportResponse
    @POST("admin/inventory-report/snapshots") suspend fun saveInventoryReportSnapshot(@Header("Authorization") authorization: String, @Body request: InventoryReportRequest): BasicResponse
    @GET("admin/inventory-report/snapshots") suspend fun getInventoryReportSnapshots(@Header("Authorization") authorization: String): InventoryReportSnapshotListResponse
    @GET("admin/inventory-report/snapshots/{snapshotId}") suspend fun getInventoryReportSnapshot(@Header("Authorization") authorization: String, @Path("snapshotId") snapshotId: Long): InventoryReportSnapshotResponse

    @GET("admin/shopping-list") suspend fun getAdminShoppingList(@Header("Authorization") authorization: String): ShoppingListResponse
    @POST("admin/shopping-list") suspend fun createShoppingListItem(@Header("Authorization") authorization: String, @Body request: ShoppingListCreateRequest): BasicResponse
    @PATCH("admin/shopping-list/{itemId}/status") suspend fun updateShoppingListStatus(@Header("Authorization") authorization: String, @Path("itemId") itemId: Long, @Body request: ShoppingListStatusRequest): BasicResponse
    @DELETE("admin/shopping-list/{itemId}") suspend fun deleteShoppingListItem(@Header("Authorization") authorization: String, @Path("itemId") itemId: Long): BasicResponse
    @GET("admin/payments") suspend fun getAdminPayments(@Header("Authorization") authorization: String): AdminPaymentListResponse
    @POST("admin/staff/{staffId}/duty") suspend fun setStaffDuty(@Header("Authorization") authorization: String, @Path("staffId") staffId: Long, @Body request: StaffDutyRequest): BasicResponse
    @GET("admin/staff-report") suspend fun getStaffReport(@Header("Authorization") authorization: String, @Query("period") period: String = "daily", @Query("date") date: String? = null): StaffWorkReportResponse
    @POST("admin/staff/{staffId}/password") suspend fun resetStaffPassword(@Header("Authorization") authorization: String, @Path("staffId") staffId: Long, @Body request: StaffPasswordResetRequest): BasicResponse
    @DELETE("admin/staff/{staffId}") suspend fun deleteStaff(@Header("Authorization") authorization: String, @Path("staffId") staffId: Long): BasicResponse
    @Multipart
    @POST("admin/menu-images") suspend fun uploadMenuImage(@Header("Authorization") authorization: String, @Part image: MultipartBody.Part): MenuImageUploadResponse
    @Multipart
    @POST("admin/menu-images") suspend fun replaceMenuImage(@Header("Authorization") authorization: String, @Part image: MultipartBody.Part, @Part menuId: MultipartBody.Part, @Part position: MultipartBody.Part): MenuImageUploadResponse
    @POST("admin/menu-items") suspend fun createMenuItem(@Header("Authorization") authorization: String, @Body request: MenuCreateRequest): BasicResponse
    @PATCH("admin/menu-items/{menuId}") suspend fun updateMenuItem(@Header("Authorization") authorization: String, @Path("menuId") menuId: Long, @Body request: MenuUpdateRequest): BasicResponse
    @DELETE("admin/menu-items/{menuId}") suspend fun deleteMenuItem(@Header("Authorization") authorization: String, @Path("menuId") menuId: Long): BasicResponse
    @GET("admin/restock-requests") suspend fun getRestockRequests(@Header("Authorization") authorization: String): RestockListResponse
    @POST("admin/restock-requests/{requestId}/review") suspend fun reviewRestock(@Header("Authorization") authorization: String, @Path("requestId") requestId: Long, @Body request: RestockReviewRequest): BasicResponse
    @GET("admin/staff") suspend fun getStaff(@Header("Authorization") authorization: String): StaffListResponse
    @GET("admin/stock-movements") suspend fun getStockMovements(@Header("Authorization") authorization: String): StockMovementListResponse
    @GET("admin/ingredient-stock-movements") suspend fun getIngredientStockMovements(@Header("Authorization") authorization: String): IngredientStockMovementListResponse
    @POST("admin/staff") suspend fun createStaff(@Header("Authorization") authorization: String, @Body request: StaffCreateRequest): BasicResponse

    @GET("transfer-destinations") suspend fun getTransferDestinations(): TransferDestinationListResponse
    @GET("admin/transfer-destinations") suspend fun getAdminTransferDestinations(@Header("Authorization") authorization: String): TransferDestinationListResponse
    @POST("admin/transfer-destinations") suspend fun createTransferDestination(@Header("Authorization") authorization: String, @Body request: TransferDestinationRequest): BasicResponse
    @PATCH("admin/transfer-destinations/{destinationId}") suspend fun updateTransferDestination(@Header("Authorization") authorization: String, @Path("destinationId") destinationId: Long, @Body request: TransferDestinationRequest): BasicResponse
    @DELETE("admin/transfer-destinations/{destinationId}") suspend fun deleteTransferDestination(@Header("Authorization") authorization: String, @Path("destinationId") destinationId: Long): BasicResponse
}

object ApiClient {
    // Dikonfigurasi via BuildConfig.API_BASE_URL (override lewat local.properties: kopiaiyee.apiBaseUrl=...)
    private val BASE_URL: String = BuildConfig.API_BASE_URL.let { if (it.endsWith("/")) it else "$it/" }

    @Volatile
    var onSessionExpired: ((String?) -> Unit)? = null

    val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .connectionPool(ConnectionPool(10, 2, TimeUnit.MINUTES))
            .retryOnConnectionFailure(true)
            .addInterceptor { chain ->
                val request = chain.request()
                val response = chain.proceed(request)
                if (response.code == 401 && !request.header("Authorization").isNullOrBlank()) {
                    val reason = runCatching {
                        val body = response.peekBody(4096).string()
                        Regex(""""message"\s*:\s*"([^"]+)"""").find(body)?.groupValues?.getOrNull(1)
                    }.getOrNull()
                    onSessionExpired?.invoke(reason)
                }
                response
            }
            .build()
    }

    /** Mengambil origin website (tanpa `/api/`) untuk membuka QR / halaman pemesanan browser. */
    fun webBaseOrigin(baseUrl: String = BASE_URL): String {
        val base = runCatching { URI(baseUrl) }.getOrNull() ?: return baseUrl.trimEnd('/').removeSuffix("/api")
        val scheme = base.scheme ?: "http"
        val authority = base.rawAuthority ?: return baseUrl.trimEnd('/').removeSuffix("/api")
        return "$scheme://$authority"
    }

    /** Menormalkan URL gambar yang tersimpan dari emulator/localhost lama. */
    fun resolveMenuImageUrl(rawUrl: String?, baseUrl: String = BASE_URL): String? {
        val value = rawUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val base = runCatching { URI(baseUrl) }.getOrNull() ?: return value
        val baseScheme = base.scheme ?: "http"
        val baseAuthority = base.rawAuthority ?: return value
        val origin = "$baseScheme://$baseAuthority"

        if (!value.contains("://")) {
            return "$origin/${value.trimStart('/')}"
        }
        val parsed = runCatching { URI(value) }.getOrNull() ?: return value
        val path = parsed.rawPath.orEmpty()
        val host = parsed.host?.lowercase()
        val isLocalHost = host == "localhost" || host == "127.0.0.1" || host == "0.0.0.0" || host == "10.0.2.2"
        val isStoredMenuImage = path.startsWith("/storage/menus/")
        if (isStoredMenuImage && (isLocalHost || host != base.host?.lowercase() || parsed.port != base.port)) {
            return origin + path
        }
        return value
    }

    val service: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
