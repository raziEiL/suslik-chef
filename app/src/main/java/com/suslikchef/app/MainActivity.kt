package com.suslikchef.app

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

private val OlivePrimaryLight = Color(0xFF556B2F)
private val OliveOnPrimaryLight = Color(0xFFF9FAF5)
private val OlivePrimaryContainerLight = Color(0xFFDCE5C8)
private val OliveOnPrimaryContainerLight = Color(0xFF1A240B)
private val SandBackgroundLight = Color(0xFFF6F4EE)
private val SandSurfaceLight = Color(0xFFFBF9F4)
private val SandSurfaceVariantLight = Color(0xFFEAE6DC)
private val EarthTextLight = Color(0xFF23221E)
private val MutedTextLight = Color(0xFF5D5B52)
private val SageOutlineLight = Color(0xFFC8C3B4)

private val OlivePrimaryDark = Color(0xFFB5C98E)
private val OliveOnPrimaryDark = Color(0xFF22300D)
private val OlivePrimaryContainerDark = Color(0xFF374A1B)
private val OliveOnPrimaryContainerDark = Color(0xFFDCE5C8)
private val CharcoalBackgroundDark = Color(0xFF161714)
private val CharcoalSurfaceDark = Color(0xFF1E201B)
private val CharcoalSurfaceVariantDark = Color(0xFF2B2E27)
private val WarmCreamDark = Color(0xFFECE9E0)
private val MutedTextDark = Color(0xFFB3B0A5)
private val SageOutlineDark = Color(0xFF474B40)

private val LightCalmScheme = lightColorScheme(
    primary = OlivePrimaryLight,
    onPrimary = OliveOnPrimaryLight,
    primaryContainer = OlivePrimaryContainerLight,
    onPrimaryContainer = OliveOnPrimaryContainerLight,
    background = SandBackgroundLight,
    onBackground = EarthTextLight,
    surface = SandSurfaceLight,
    onSurface = EarthTextLight,
    surfaceVariant = SandSurfaceVariantLight,
    onSurfaceVariant = MutedTextLight,
    outline = SageOutlineLight
)

private val DarkCalmScheme = darkColorScheme(
    primary = OlivePrimaryDark,
    onPrimary = OliveOnPrimaryDark,
    primaryContainer = OlivePrimaryContainerDark,
    onPrimaryContainer = OliveOnPrimaryContainerDark,
    background = CharcoalBackgroundDark,
    onBackground = WarmCreamDark,
    surface = CharcoalSurfaceDark,
    onSurface = WarmCreamDark,
    surfaceVariant = CharcoalSurfaceVariantDark,
    onSurfaceVariant = MutedTextDark,
    outline = SageOutlineDark
)

data class MagnitStore(
    val id: String,
    val title: String,
    val format: String,
    val city: String,
    val address: String
)

data class MagnitSku(
    val skuId: String,
    val ingredientSlot: String,
    val baseIngredientName: String,
    val fullMagnitTitle: String,
    val imageUrl: String,
    val brandTag: String,
    val badgeEmoji: String,
    val unitLabel: String,
    val gramsPerUnit: Int,
    val isWeighted: Boolean,
    val weighStepGrams: Int,
    val isPieceCounted: Boolean = false,
    val gramsPerPiece: Int = 0,
    val priceRub: Double,
    val oldPriceRub: Double? = null,
    val discountPercent: Int? = null,
    val searchKeywords: List<String>
)

data class RecipeIngredientReq(
    val ingredientSlot: String,
    val gramsPerServing: Int
)

data class RecipeItem(
    val id: Int,
    val title: String,
    val category: String,
    val cookMinutes: Int,
    val baseServings: Int,
    val ingredients: List<RecipeIngredientReq>,
    val steps: List<String>
)

data class CalculatedLineItem(
    val sku: MagnitSku,
    val neededGrams: Int,
    val recipeAmountLabel: String,
    val buyUnitsCount: Int,
    val purchasedWeightGrams: Int,
    val summaryQuantityLabel: String,
    val unitPriceRub: Double,
    val lineTotalRub: Double
)

data class CalculatedDishOption(
    val recipe: RecipeItem,
    val servings: Int,
    val totalReceiptRub: Double,
    val pricePerServingRub: Double,
    val changeRub: Double,
    val items: List<CalculatedLineItem>
)

enum class SyncStatus {
    IDLE, SYNCING, UPDATED, OFFLINE_FALLBACK
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val darkTheme = isSystemInDarkTheme()
            MaterialTheme(
                colorScheme = if (darkTheme) DarkCalmScheme else LightCalmScheme
            ) {
                SuslikChefApp()
            }
        }
    }
}

private fun servingLabel(count: Int): String = when (count) {
    1 -> "1 порция"
    2, 3, 4 -> "$count порции"
    else -> "$count порций"
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SuslikChefApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("suslik_chef_prefs", Context.MODE_PRIVATE) }

    val allSkus = remember { buildMagnitSkusCatalog() }
    val recipes = remember { buildFiveHundredRecipes(allSkus) }
    val stores = remember { buildPresetMagnitStores() }

    var selectedStoreId by remember {
        mutableStateOf(prefs.getString("selected_store_id", stores.first().id) ?: stores.first().id)
    }
    var customStores by remember {
        mutableStateOf(loadCustomStores(prefs))
    }
    val allStores = remember(stores, customStores) { customStores + stores }
    val selectedStore = remember(selectedStoreId, allStores) {
        allStores.firstOrNull { it.id == selectedStoreId } ?: stores.first()
    }

    val selectedSkuBySlot = remember {
        mutableStateMapOf<String, String>().apply {
            allSkus.groupBy { it.ingredientSlot }.forEach { (slot, list) ->
                val savedSku = prefs.getString("sku_${selectedStore.id}_$slot", null)
                put(slot, savedSku ?: list.first().skuId)
            }
        }
    }

    val skuPrices = remember {
        mutableStateMapOf<String, Double>().apply {
            allSkus.forEach { sku ->
                val key = "price_${selectedStore.id}_${sku.skuId}"
                val saved = if (prefs.contains(key)) prefs.getFloat(key, sku.priceRub.toFloat()).toDouble() else sku.priceRub
                put(sku.skuId, saved)
            }
        }
    }

    var lastSyncLabel by remember {
        mutableStateOf(prefs.getString("last_sync_${selectedStore.id}", "Цены магазина готовы") ?: "Цены магазина готовы")
    }
    var syncStatus by remember { mutableStateOf(SyncStatus.IDLE) }
    var syncTriggerNonce by remember { mutableStateOf(0) }

    var budgetInput by remember { mutableStateOf(prefs.getString("last_budget", "1500") ?: "1500") }
    var servings by remember { mutableStateOf(prefs.getInt("last_servings", 1).coerceIn(1, 4)) }
    val categories = listOf("Все", "Сытное", "Быстрое", "Супы", "Завтрак", "Без мяса")
    var selectedCategory by remember { mutableStateOf("Все") }

    var activeRecipeId by remember { mutableStateOf<Int?>(null) }
    var showStoreDialog by remember { mutableStateOf(false) }
    var variantPickerSlot by remember { mutableStateOf<String?>(null) }
    var editingSku by remember { mutableStateOf<MagnitSku?>(null) }

    LaunchedEffect(selectedStore.id) {
        allSkus.groupBy { it.ingredientSlot }.forEach { (slot, list) ->
            val savedSku = prefs.getString("sku_${selectedStore.id}_$slot", null)
            selectedSkuBySlot[slot] = savedSku ?: list.first().skuId
        }
        allSkus.forEach { sku ->
            val key = "price_${selectedStore.id}_${sku.skuId}"
            val saved = if (prefs.contains(key)) prefs.getFloat(key, sku.priceRub.toFloat()).toDouble() else sku.priceRub
            skuPrices[sku.skuId] = saved
        }
        lastSyncLabel = prefs.getString("last_sync_${selectedStore.id}", "Цены магазина готовы") ?: "Цены магазина готовы"
        syncTriggerNonce++
    }

    val budgetRub = budgetInput.replace(',', '.').trim().toDoubleOrNull() ?: 0.0

    val matchedDishes = remember(
        budgetRub,
        servings,
        selectedCategory,
        selectedSkuBySlot.toMap(),
        skuPrices.toMap()
    ) {
        if (budgetRub <= 0.0) {
            emptyList()
        } else {
            val allMatching = recipes
                .asSequence()
                .filter { selectedCategory == "Все" || it.category == selectedCategory }
                .mapNotNull { recipe ->
                    calculateRecipeOption(
                        recipe = recipe,
                        servings = servings,
                        allSkus = allSkus,
                        selectedSkuBySlot = selectedSkuBySlot,
                        prices = skuPrices,
                        budgetRub = budgetRub
                    )
                }
                .toList()

            val byPriceBand = allMatching.sortedByDescending { it.totalReceiptRub }
            val interleaved = mutableListOf<CalculatedDishOption>()
            val usedIds = HashSet<Int>()
            val step = max(1, byPriceBand.size / 12)
            for (offset in 0 until step) {
                var idx = offset
                while (idx < byPriceBand.size && interleaved.size < 40) {
                    val candidate = byPriceBand[idx]
                    if (usedIds.add(candidate.recipe.id)) {
                        interleaved.add(candidate)
                    }
                    idx += step
                }
            }
            for (candidate in byPriceBand) {
                if (interleaved.size >= 40) break
                if (usedIds.add(candidate.recipe.id)) {
                    interleaved.add(candidate)
                }
            }
            interleaved
        }
    }

    val activeDish: CalculatedDishOption? = remember(
        activeRecipeId,
        matchedDishes,
        servings,
        budgetRub,
        selectedSkuBySlot.toMap(),
        skuPrices.toMap()
    ) {
        val recipe = recipes.firstOrNull { it.id == activeRecipeId } ?: return@remember null
        matchedDishes.firstOrNull { it.recipe.id == recipe.id }
            ?: calculateRecipeOption(
                recipe = recipe,
                servings = servings,
                allSkus = allSkus,
                selectedSkuBySlot = selectedSkuBySlot,
                prices = skuPrices,
                budgetRub = max(budgetRub, 99999.0)
            )
    }

    BackgroundMagnitPriceSyncer(
        store = selectedStore,
        skus = allSkus,
        triggerNonce = syncTriggerNonce,
        onStatusChanged = { status, label ->
            syncStatus = status
            if (label != null) {
                lastSyncLabel = label
                prefs.edit().putString("last_sync_${selectedStore.id}", label).apply()
            }
        },
        onPricesParsed = { parsedMap ->
            if (parsedMap.isNotEmpty()) {
                val editor = prefs.edit()
                parsedMap.forEach { (skuId, newPrice) ->
                    if (newPrice in 5.0..5000.0) {
                        skuPrices[skuId] = newPrice
                        editor.putFloat("price_${selectedStore.id}_$skuId", newPrice.toFloat())
                    }
                }
                val nowStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                val updatedLabel = "Обновлено с сайта в $nowStr"
                editor.putString("last_sync_${selectedStore.id}", updatedLabel).apply()
                lastSyncLabel = updatedLabel
            }
        }
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Restaurant,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Суслик шеф",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Чек на кассе • 500 рецептов офлайн",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(onClick = { syncTriggerNonce++ }) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Обновить цены Магнита",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showStoreDialog = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Storefront,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "${selectedStore.title} (${selectedStore.format})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${selectedStore.city}, ${selectedStore.address}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Сменить",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                            softWrap = false,
                            maxLines = 1
                        )
                    }
                }

                if (syncStatus == SyncStatus.SYNCING) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer
                    )
                    Text(
                        text = "Проверяем цены магазина...",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                } else {
                    Text(
                        text = "Цены магазина: $lastSyncLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Бюджет в Магните",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            OutlinedTextField(
                                value = budgetInput,
                                onValueChange = { raw ->
                                    val filtered = raw.filter { it.isDigit() || it == '.' || it == ',' }
                                    budgetInput = filtered
                                    prefs.edit().putString("last_budget", filtered).apply()
                                },
                                singleLine = true,
                                suffix = { Text("₽") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.width(124.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf("500", "800", "1000", "1500").forEach { preset ->
                                val selected = budgetInput == preset
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        budgetInput = preset
                                        prefs.edit().putString("last_budget", preset).apply()
                                    },
                                    label = {
                                        Text(
                                            text = "$preset ₽",
                                            softWrap = false,
                                            maxLines = 1
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Количество порций: ${servingLabel(servings)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(1, 2, 4).forEach { count ->
                                val isSelected = servings == count
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .clickable {
                                            servings = count
                                            prefs.edit().putInt("last_servings", count).apply()
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = servingLabel(count),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            softWrap = false,
                                            maxLines = 1,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = {
                                Text(
                                    text = cat,
                                    softWrap = false,
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (matchedDishes.isEmpty()) {
                            "Подходящих блюд пока нет"
                        } else {
                            "Подходящие блюда (${matchedDishes.size})"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Бюджет: ${formatRub(budgetRub)} ₽",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        softWrap = false,
                        maxLines = 1
                    )
                }
            }

            if (matchedDishes.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Для такой суммы и числа порций полный чек в магазине вышел выше бюджета.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Попробуйте увеличить сумму (например, до 800–1500 ₽), выбрать 1 порцию или «Быстрое» / «Завтрак».",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(matchedDishes, key = { it.recipe.id }) { option ->
                    DishOptionCard(
                        option = option,
                        onClick = { activeRecipeId = option.recipe.id }
                    )
                }
            }
        }
    }

    activeDish?.let { dish ->
        FullScreenRecipeAndBasket(
            option = dish,
            onClose = { activeRecipeId = null },
            onSelectVariantForSlot = { slot -> variantPickerSlot = slot },
            onEditSkuPrice = { sku -> editingSku = sku }
        )
    }

    variantPickerSlot?.let { slot ->
        val slotVariants = remember(slot, allSkus) {
            allSkus.filter { it.ingredientSlot == slot }
        }
        val currentSkuId = selectedSkuBySlot[slot]
        val slotTitle = slotVariants.firstOrNull()?.baseIngredientName ?: "товара"

        AlertDialog(
            onDismissRequest = { variantPickerSlot = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Выбор товара: $slotTitle",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(slotVariants, key = { it.skuId }) { sku ->
                        val isChosen = sku.skuId == currentSkuId
                        val actualPrice = skuPrices[sku.skuId] ?: sku.priceRub
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isChosen) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (isChosen) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedSkuBySlot[slot] = sku.skuId
                                    prefs.edit().putString("sku_${selectedStore.id}_$slot", sku.skuId).apply()
                                    variantPickerSlot = null
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    MagnitProductImage(
                                        imageUrl = sku.imageUrl,
                                        badgeEmoji = sku.badgeEmoji,
                                        contentDescription = sku.fullMagnitTitle,
                                        sizeDp = 44
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = sku.fullMagnitTitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${sku.brandTag} • ${sku.unitLabel}" +
                                                if (sku.isWeighted) " (весовой)" else " (фасовка)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${formatRub(actualPrice)} ₽",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    sku.discountPercent?.let { disc ->
                                        Text(
                                            text = "-$disc%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { variantPickerSlot = null }) {
                    Text("Закрыть")
                }
            }
        )
    }

    if (showStoreDialog) {
        StorePickerDialog(
            stores = allStores,
            selectedStoreId = selectedStore.id,
            onDismiss = { showStoreDialog = false },
            onSelectStore = { store ->
                selectedStoreId = store.id
                prefs.edit().putString("selected_store_id", store.id).apply()
                showStoreDialog = false
            },
            onAddCustomStore = { city, address, format ->
                val newStore = MagnitStore(
                    id = "custom_${System.currentTimeMillis()}",
                    title = "Магнит",
                    format = format,
                    city = city.trim(),
                    address = address.trim()
                )
                val updated = listOf(newStore) + customStores
                customStores = updated
                saveCustomStores(prefs, updated)
                selectedStoreId = newStore.id
                prefs.edit().putString("selected_store_id", newStore.id).apply()
                showStoreDialog = false
            }
        )
    }

    editingSku?.let { sku ->
        val currentPrice = skuPrices[sku.skuId] ?: sku.priceRub
        EditSkuPriceDialog(
            sku = sku,
            currentPrice = currentPrice,
            onDismiss = { editingSku = null },
            onSavePrice = { newVal ->
                skuPrices[sku.skuId] = newVal
                prefs.edit().putFloat("price_${selectedStore.id}_${sku.skuId}", newVal.toFloat()).apply()
                editingSku = null
            }
        )
    }
}

@Composable
private fun MagnitProductImage(
    imageUrl: String,
    badgeEmoji: String,
    contentDescription: String,
    sizeDp: Int
) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(imageUrl)
                .setHeader("Referer", "https://magnit.ru/")
                .setHeader("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile)")
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            loading = {
                Text(
                    text = badgeEmoji,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            error = {
                Text(
                    text = badgeEmoji,
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        )
    }
}

@Composable
private fun DishOptionCard(
    option: CalculatedDishOption,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${option.recipe.category} • ~${option.recipe.cookMinutes} мин • ${servingLabel(option.servings)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = option.recipe.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${formatRub(option.totalReceiptRub)} ₽",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        softWrap = false,
                        maxLines = 1
                    )
                    Text(
                        text = "чек на кассе",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        softWrap = false,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "За 1 порцию: ~${formatRub(option.pricePerServingRub)} ₽",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        softWrap = false,
                        maxLines = 1
                    )
                    Text(
                        text = "Сдача: ${formatRub(option.changeRub)} ₽",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        softWrap = false,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Продукты (${option.items.size}): " + option.items.joinToString(", ") {
                    "${it.sku.baseIngredientName} (${it.recipeAmountLabel})"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FullScreenRecipeAndBasket(
    option: CalculatedDishOption,
    onClose: () -> Unit,
    onSelectVariantForSlot: (String) -> Unit,
    onEditSkuPrice: (MagnitSku) -> Unit
) {
    val checkedIds = remember { mutableStateMapOf<String, Boolean>() }

    // Базовые названия ингредиентов с граммами/штуками для рецепта
    val recipeIngredientsSummary = remember(option.items) {
        "Продукты (${option.items.size}): " + option.items.joinToString(", ") {
            "${it.sku.baseIngredientName} (${it.recipeAmountLabel})"
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = true
        )
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.recipe.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Чек: ${formatRub(option.totalReceiptRub)} ₽ • За порцию: ~${formatRub(option.pricePerServingRub)} ₽ • ${servingLabel(option.servings)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = onClose) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Закрыть",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            bottomBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Итого на кассе: ${formatRub(option.totalReceiptRub)} ₽",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Сдача: ${formatRub(option.changeRub)} ₽",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = onClose,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Готово")
                        }
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = recipeIngredientsSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Корзина в Магните",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Нажмите «Другой вариант» на любом товаре, чтобы подобрать замену в каталоге Магнита.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(option.items, key = { it.sku.skuId }) { line ->
                    val isChecked = checkedIds[line.sku.skuId] == true
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.dp,
                            if (isChecked) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MagnitProductImage(
                                    imageUrl = line.sku.imageUrl,
                                    badgeEmoji = line.sku.badgeEmoji,
                                    contentDescription = line.sku.fullMagnitTitle,
                                    sizeDp = 56
                                )

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        line.sku.discountPercent?.let { disc ->
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = "Скидка -$disc%",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = line.sku.brandTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(3.dp))

                                    Text(
                                        text = line.sku.fullMagnitTitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Text(
                                        text = "${line.sku.unitLabel} • цена ${formatRub(line.unitPriceRub)} ₽",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${formatRub(line.lineTotalRub)} ₽",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    line.sku.oldPriceRub?.let { oldP ->
                                        Text(
                                            text = "${formatRub(oldP * line.buyUnitsCount)} ₽",
                                            style = MaterialTheme.typography.labelSmall,
                                            textDecoration = TextDecoration.LineThrough,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { onEditSkuPrice(line.sku) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = "Поправить цену",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (line.sku.isWeighted) Icons.Outlined.Scale
                                        else Icons.Outlined.Inventory2,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    val purchaseModeNote = if (line.sku.isWeighted) {
                                        "В рецепт: ${line.recipeAmountLabel} • берём ${line.purchasedWeightGrams} г"
                                    } else {
                                        "В рецепт: ${line.recipeAmountLabel} • берём ${line.buyUnitsCount} уп."
                                    }
                                    Text(
                                        text = purchaseModeNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { onSelectVariantForSlot(line.sku.ingredientSlot) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.SwapHoriz,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Другой вариант",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isChecked) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .height(40.dp)
                                        .clickable { checkedIds[line.sku.skuId] = !isChecked }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = null,
                                            tint = if (isChecked) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isChecked) "В корзине" else "Отметить",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Пошаговый рецепт (~${option.recipe.cookMinutes} мин)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                items(option.recipe.steps.size) { index ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${index + 1}. ${option.recipe.steps[index]}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun StorePickerDialog(
    stores: List<MagnitStore>,
    selectedStoreId: String,
    onDismiss: () -> Unit,
    onSelectStore: (MagnitStore) -> Unit,
    onAddCustomStore: (city: String, address: String, format: String) -> Unit
) {
    var cityInput by remember { mutableStateOf("Ростовская обл., г. Таганрог") }
    var addressInput by remember { mutableStateOf("") }
    var formatInput by remember { mutableStateOf("Магнит у дома") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Выберите магазин «Магнит»",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    Text(
                        text = "Добавить свой адрес магазина:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = cityInput,
                        onValueChange = { cityInput = it },
                        label = { Text("Город / населённый пункт") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = addressInput,
                        onValueChange = { addressInput = it },
                        label = { Text("Улица и дом") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Магнит у дома", "Магнит Семейный").forEach { fmt ->
                            FilterChip(
                                selected = formatInput == fmt,
                                onClick = { formatInput = fmt },
                                label = { Text(fmt) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            if (cityInput.isNotBlank() && addressInput.isNotBlank()) {
                                onAddCustomStore(cityInput, addressInput, formatInput)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Сохранить и выбрать этот Магнит")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Сохранённые точки:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                items(stores, key = { it.id }) { store ->
                    val isSelected = store.id == selectedStoreId
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectStore(store) }
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "${store.title} • ${store.format}",
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "${store.city}, ${store.address}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть")
            }
        }
    )
}

@Composable
private fun EditSkuPriceDialog(
    sku: MagnitSku,
    currentPrice: Double,
    onDismiss: () -> Unit,
    onSavePrice: (Double) -> Unit
) {
    var priceText by remember { mutableStateOf(formatRub(currentPrice)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Цена в Магните") },
        text = {
            Column {
                Text(
                    text = "${sku.fullMagnitTitle} (${sku.unitLabel})",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                    singleLine = true,
                    suffix = { Text("₽") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = priceText.replace(',', '.').toDoubleOrNull()
                    if (parsed != null && parsed > 0.0) {
                        onSavePrice(parsed)
                    }
                }
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun BackgroundMagnitPriceSyncer(
    store: MagnitStore,
    skus: List<MagnitSku>,
    triggerNonce: Int,
    onStatusChanged: (SyncStatus, String?) -> Unit,
    onPricesParsed: (Map<String, Double>) -> Unit
) {
    val context = LocalContext.current
    var activeWebView by remember { mutableStateOf<WebView?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            activeWebView?.stopLoading()
            activeWebView?.destroy()
        }
    }

    LaunchedEffect(store.id, triggerNonce) {
        var finished = false
        val mainHandler = Handler(Looper.getMainLooper())

        fun completeOnce(status: SyncStatus, label: String?) {
            if (finished) return
            finished = true
            mainHandler.removeCallbacksAndMessages(null)
            onStatusChanged(status, label)
            activeWebView?.stopLoading()
        }

        onStatusChanged(SyncStatus.SYNCING, null)
        activeWebView?.stopLoading()
        activeWebView?.destroy()

        mainHandler.postDelayed({
            completeOnce(SyncStatus.OFFLINE_FALLBACK, "Цены магазина (${store.city})")
        }, 9000L)

        val wv = WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.userAgentString =
                "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"

            val bridge = object : Any() {
                @JavascriptInterface
                fun onPageTextCollected(rawText: String) {
                    val found = extractPricesFromStoreText(rawText, skus)
                    mainHandler.post {
                        if (found.isNotEmpty()) {
                            onPricesParsed(found)
                            completeOnce(SyncStatus.UPDATED, null)
                        } else {
                            completeOnce(SyncStatus.OFFLINE_FALLBACK, "Цены магазина (${store.city})")
                        }
                    }
                }
            }
            addJavascriptInterface(bridge, "MagnitBridge")

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    if (finished) return
                    view?.postDelayed({
                        if (!finished) {
                            view.evaluateJavascript(
                                """
                                (function() {
                                    try {
                                        var text = document.body ? document.body.innerText : '';
                                        MagnitBridge.onPageTextCollected(text.slice(0, 60000));
                                    } catch (e) {
                                        MagnitBridge.onPageTextCollected('');
                                    }
                                })();
                                """.trimIndent(),
                                null
                            )
                        }
                    }, 2500L)
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: android.webkit.WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        mainHandler.post {
                            completeOnce(SyncStatus.OFFLINE_FALLBACK, "Цены магазина (кэш)")
                        }
                    }
                }
            }

            loadUrl("https://magnit.ru/")
        }

        activeWebView = wv
    }

    if (activeWebView != null) {
        Box(modifier = Modifier.size(1.dp)) {
            AndroidView(
                factory = { activeWebView!! },
                modifier = Modifier.size(1.dp)
            )
        }
    }
}

private fun extractPricesFromStoreText(
    pageText: String,
    skus: List<MagnitSku>
): Map<String, Double> {
    if (pageText.isBlank()) return emptyMap()
    val lines = pageText.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val result = mutableMapOf<String, Double>()
    val priceRegex = Regex("""(\d{2,4})(?:[.,](\d{1,2}))?\s*₽""")

    for (i in lines.indices) {
        val lineLower = lines[i].lowercase(Locale.getDefault())
        for (sku in skus) {
            if (result.containsKey(sku.skuId)) continue
            val matchedKeyword = sku.searchKeywords.any { kw -> lineLower.contains(kw) }
            if (matchedKeyword) {
                val windowText = lines.subList(i, minOf(i + 5, lines.size)).joinToString(" ")
                val match = priceRegex.find(windowText)
                if (match != null) {
                    val whole = match.groupValues[1].toDoubleOrNull() ?: continue
                    val frac = match.groupValues.getOrNull(2)?.takeIf { it.isNotEmpty() }
                        ?.let { "0.$it".toDoubleOrNull() } ?: 0.0
                    val value = whole + frac
                    if (value in 12.0..2500.0) {
                        result[sku.skuId] = value
                    }
                }
            }
        }
    }
    return result
}

private fun calculateRecipeOption(
    recipe: RecipeItem,
    servings: Int,
    allSkus: List<MagnitSku>,
    selectedSkuBySlot: Map<String, String>,
    prices: Map<String, Double>,
    budgetRub: Double
): CalculatedDishOption? {
    val skusBySlot = allSkus.groupBy { it.ingredientSlot }
    val skusById = allSkus.associateBy { it.skuId }
    val lineItems = mutableListOf<CalculatedLineItem>()
    var totalReceipt = 0.0

    for (req in recipe.ingredients) {
        val chosenId = selectedSkuBySlot[req.ingredientSlot]
        val sku = skusById[chosenId] ?: skusBySlot[req.ingredientSlot]?.firstOrNull() ?: continue
        val neededGrams = max(1, req.gramsPerServing * servings)
        val effectiveUnitPrice = prices[sku.skuId] ?: sku.priceRub

        val recipeAmountStr = if (sku.isPieceCounted && sku.gramsPerPiece > 0) {
            val pieces = max(1, (neededGrams.toDouble() / sku.gramsPerPiece.toDouble()).roundToInt())
            "$pieces шт."
        } else {
            "$neededGrams г"
        }

        val (buyUnitsCount, purchasedGrams, lineTotal, summaryLabel) = if (sku.isWeighted) {
            val step = max(50, sku.weighStepGrams)
            val roundedGrams = max(step, ceil(neededGrams.toDouble() / step.toDouble()).toInt() * step)
            val pricePerGram = effectiveUnitPrice / max(1, sku.gramsPerUnit).toDouble()
            val cost = ((pricePerGram * roundedGrams) * 10.0).roundToInt() / 10.0
            val label = if (roundedGrams >= 1000) {
                val kgVal = (roundedGrams / 100.0).roundToInt() / 10.0
                "${formatRub(kgVal)} кг"
            } else {
                "$roundedGrams г"
            }
            Quadruple(1, roundedGrams, cost, label)
        } else {
            val packs = max(1, ceil(neededGrams.toDouble() / max(1, sku.gramsPerUnit).toDouble()).toInt())
            val cost = effectiveUnitPrice * packs
            Quadruple(packs, packs * sku.gramsPerUnit, cost, "$packs уп.")
        }

        totalReceipt += lineTotal
        lineItems.add(
            CalculatedLineItem(
                sku = sku,
                neededGrams = neededGrams,
                recipeAmountLabel = recipeAmountStr,
                buyUnitsCount = buyUnitsCount,
                purchasedWeightGrams = purchasedGrams,
                summaryQuantityLabel = summaryLabel,
                unitPriceRub = effectiveUnitPrice,
                lineTotalRub = lineTotal
            )
        )
    }

    if (lineItems.isEmpty() || totalReceipt > budgetRub + 0.01) {
        return null
    }

    val pricePerServing = totalReceipt / max(1, servings)
    val change = max(0.0, budgetRub - totalReceipt)

    return CalculatedDishOption(
        recipe = recipe,
        servings = servings,
        totalReceiptRub = totalReceipt,
        pricePerServingRub = pricePerServing,
        changeRub = change,
        items = lineItems
    )
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

private fun formatRub(amount: Double): String {
    val rounded = (amount * 10.0).roundToInt() / 10.0
    return if (rounded % 1.0 == 0.0) {
        rounded.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", rounded)
    }
}

private fun buildPresetMagnitStores(): List<MagnitStore> = listOf(
    MagnitStore(
        id = "m_taganrog_dzerzhinskogo_1",
        title = "Магнит",
        format = "Магнит у дома",
        city = "Ростовская обл., г. Таганрог",
        address = "ул. Дзержинского, д. 1"
    ),
    MagnitStore(
        id = "m_rnd_1",
        title = "Магнит",
        format = "Магнит у дома",
        city = "Ростов-на-Дону",
        address = "пр. Будённовский, 50"
    ),
    MagnitStore(
        id = "m_perm_1",
        title = "Магнит",
        format = "Магнит у дома",
        city = "Пермь",
        address = "ул. Менжинского, 26"
    ),
    MagnitStore(
        id = "m_msk_1",
        title = "Магнит",
        format = "Магнит у дома",
        city = "Москва",
        address = "ул. Земляной Вал, 33"
    )
)

private fun loadCustomStores(prefs: android.content.SharedPreferences): List<MagnitStore> {
    val jsonStr = prefs.getString("custom_stores_json", "[]") ?: "[]"
    return try {
        val arr = JSONArray(jsonStr)
        (0 until arr.length()).mapNotNull { idx ->
            val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
            MagnitStore(
                id = obj.optString("id"),
                title = obj.optString("title", "Магнит"),
                format = obj.optString("format", "Магнит у дома"),
                city = obj.optString("city"),
                address = obj.optString("address")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveCustomStores(prefs: android.content.SharedPreferences, stores: List<MagnitStore>) {
    val arr = JSONArray()
    stores.forEach { s ->
        arr.put(
            JSONObject().apply {
                put("id", s.id)
                put("title", s.title)
                put("format", s.format)
                put("city", s.city)
                put("address", s.address)
            }
        )
    }
    prefs.edit().putString("custom_stores_json", arr.toString()).apply()
}

private fun buildMagnitSkusCatalog(): List<MagnitSku> = listOf(
    MagnitSku(
        skuId = "rice_round_800",
        ingredientSlot = "rice",
        baseIngredientName = "Рис",
        fullMagnitTitle = "Рис круглозёрный белый шлифованный, 800 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/rice_round_800.jpg",
        brandTag = "Моя цена",
        badgeEmoji = "🍚",
        unitLabel = "800 г",
        gramsPerUnit = 800,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 89.0,
        oldPriceRub = 105.0,
        discountPercent = 15,
        searchKeywords = listOf("рис круглозёрный", "рис")
    ),
    MagnitSku(
        skuId = "rice_long_800",
        ingredientSlot = "rice",
        baseIngredientName = "Рис",
        fullMagnitTitle = "Рис длиннозёрный пропаренный «Магнит Свежий», 800 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/rice_long_800.jpg",
        brandTag = "Магнит Свежий",
        badgeEmoji = "🌾",
        unitLabel = "800 г",
        gramsPerUnit = 800,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 109.0,
        oldPriceRub = 129.0,
        discountPercent = 16,
        searchKeywords = listOf("рис длиннозёрный", "пропаренный")
    ),
    MagnitSku(
        skuId = "rice_bags_400",
        ingredientSlot = "rice",
        baseIngredientName = "Рис",
        fullMagnitTitle = "Рис в пакетиках для варки, 400 г (5 шт. × 80 г)",
        imageUrl = "https://cdn.magnit.ru/img/catalog/rice_bags_400.jpg",
        brandTag = "Магнит",
        badgeEmoji = "🥡",
        unitLabel = "400 г",
        gramsPerUnit = 400,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 79.0,
        oldPriceRub = null,
        discountPercent = null,
        searchKeywords = listOf("рис в пакетиках", "пакетиках")
    ),

    MagnitSku(
        skuId = "eggs_c1_10",
        ingredientSlot = "eggs",
        baseIngredientName = "Яйцо",
        fullMagnitTitle = "Яйца куриные пищевые столовые категории С1, 10 шт.",
        imageUrl = "https://cdn.magnit.ru/img/catalog/eggs_c1_10.jpg",
        brandTag = "Магнит Свежий",
        badgeEmoji = "🥚",
        unitLabel = "10 шт.",
        gramsPerUnit = 550,
        isWeighted = false,
        weighStepGrams = 0,
        isPieceCounted = true,
        gramsPerPiece = 55,
        priceRub = 96.0,
        oldPriceRub = 112.0,
        discountPercent = 14,
        searchKeywords = listOf("яйца", "яйцо")
    ),
    MagnitSku(
        skuId = "eggs_c0_10",
        ingredientSlot = "eggs",
        baseIngredientName = "Яйцо",
        fullMagnitTitle = "Яйца куриные отборные категории С0, 10 шт.",
        imageUrl = "https://cdn.magnit.ru/img/catalog/eggs_c0_10.jpg",
        brandTag = "Магнит Свежий",
        badgeEmoji = "🥚",
        unitLabel = "10 шт.",
        gramsPerUnit = 620,
        isWeighted = false,
        weighStepGrams = 0,
        isPieceCounted = true,
        gramsPerPiece = 62,
        priceRub = 114.0,
        oldPriceRub = 129.0,
        discountPercent = 12,
        searchKeywords = listOf("яйца с0", "отборные")
    ),

    MagnitSku(
        skuId = "sour_cream_15_300",
        ingredientSlot = "sour_cream",
        baseIngredientName = "Сметана",
        fullMagnitTitle = "Сметана термостатная 15% в стаканчике, 300 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/sour_cream_15_300.jpg",
        brandTag = "Магнит",
        badgeEmoji = "🍨",
        unitLabel = "300 г",
        gramsPerUnit = 300,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 74.0,
        oldPriceRub = 86.0,
        discountPercent = 14,
        searchKeywords = listOf("сметана")
    ),
    MagnitSku(
        skuId = "sour_cream_20_300",
        ingredientSlot = "sour_cream",
        baseIngredientName = "Сметана",
        fullMagnitTitle = "Сметана классическая 20% «Моя цена», 300 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/sour_cream_20_300.jpg",
        brandTag = "Моя цена",
        badgeEmoji = "🍨",
        unitLabel = "300 г",
        gramsPerUnit = 300,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 68.0,
        oldPriceRub = null,
        discountPercent = null,
        searchKeywords = listOf("сметана 20")
    ),

    MagnitSku(
        skuId = "potato_weighted",
        ingredientSlot = "potato",
        baseIngredientName = "Картофель",
        fullMagnitTitle = "Картофель продовольственный свежий, весовой (1 кг)",
        imageUrl = "https://cdn.magnit.ru/img/catalog/potato_weighted.jpg",
        brandTag = "Фреш / Магнит",
        badgeEmoji = "🥔",
        unitLabel = "1 кг (весовой)",
        gramsPerUnit = 1000,
        isWeighted = true,
        weighStepGrams = 100,
        priceRub = 54.0,
        oldPriceRub = 64.0,
        discountPercent = 16,
        searchKeywords = listOf("картофель", "картошка")
    ),
    MagnitSku(
        skuId = "onion_weighted",
        ingredientSlot = "onion",
        baseIngredientName = "Лук",
        fullMagnitTitle = "Лук репчатый свежий урожай, весовой (1 кг)",
        imageUrl = "https://cdn.magnit.ru/img/catalog/onion_weighted.jpg",
        brandTag = "Фреш / Магнит",
        badgeEmoji = "🧅",
        unitLabel = "1 кг (весовой)",
        gramsPerUnit = 1000,
        isWeighted = true,
        weighStepGrams = 100,
        priceRub = 42.0,
        oldPriceRub = null,
        discountPercent = null,
        searchKeywords = listOf("лук")
    ),
    MagnitSku(
        skuId = "carrot_weighted",
        ingredientSlot = "carrot",
        baseIngredientName = "Морковь",
        fullMagnitTitle = "Морковь столовая мытая, весовая (1 кг)",
        imageUrl = "https://cdn.magnit.ru/img/catalog/carrot_weighted.jpg",
        brandTag = "Фреш / Магнит",
        badgeEmoji = "🥕",
        unitLabel = "1 кг (весовой)",
        gramsPerUnit = 1000,
        isWeighted = true,
        weighStepGrams = 100,
        priceRub = 46.0,
        oldPriceRub = 55.0,
        discountPercent = 16,
        searchKeywords = listOf("морковь")
    ),
    MagnitSku(
        skuId = "cabbage_weighted",
        ingredientSlot = "cabbage",
        baseIngredientName = "Капуста",
        fullMagnitTitle = "Капуста белокочанная свежая, весовая (1 кг)",
        imageUrl = "https://cdn.magnit.ru/img/catalog/cabbage_weighted.jpg",
        brandTag = "Фреш / Магнит",
        badgeEmoji = "🥬",
        unitLabel = "1 кг (весовой)",
        gramsPerUnit = 1000,
        isWeighted = true,
        weighStepGrams = 100,
        priceRub = 39.0,
        oldPriceRub = null,
        discountPercent = null,
        searchKeywords = listOf("капуста")
    ),
    MagnitSku(
        skuId = "tomato_weighted",
        ingredientSlot = "tomato",
        baseIngredientName = "Томаты",
        fullMagnitTitle = "Томаты красные грунтовые, весовые (1 кг)",
        imageUrl = "https://cdn.magnit.ru/img/catalog/tomato_weighted.jpg",
        brandTag = "Фреш / Магнит",
        badgeEmoji = "🍅",
        unitLabel = "1 кг (весовой)",
        gramsPerUnit = 1000,
        isWeighted = true,
        weighStepGrams = 100,
        priceRub = 199.0,
        oldPriceRub = 239.0,
        discountPercent = 17,
        searchKeywords = listOf("томаты", "помидоры")
    ),
    MagnitSku(
        skuId = "cucumber_weighted",
        ingredientSlot = "cucumber",
        baseIngredientName = "Огурцы",
        fullMagnitTitle = "Огурцы среднеплодные гладкие, весовые (1 кг)",
        imageUrl = "https://cdn.magnit.ru/img/catalog/cucumber_weighted.jpg",
        brandTag = "Фреш / Магнит",
        badgeEmoji = "🥒",
        unitLabel = "1 кг (весовой)",
        gramsPerUnit = 1000,
        isWeighted = true,
        weighStepGrams = 100,
        priceRub = 179.0,
        oldPriceRub = null,
        discountPercent = null,
        searchKeywords = listOf("огурцы")
    ),

    MagnitSku(
        skuId = "buckwheat_800",
        ingredientSlot = "buckwheat",
        baseIngredientName = "Гречка",
        fullMagnitTitle = "Крупа гречневая ядрица быстроразваривающаяся, 800 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/buckwheat_800.jpg",
        brandTag = "Моя цена",
        badgeEmoji = "🤎",
        unitLabel = "800 г",
        gramsPerUnit = 800,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 74.0,
        oldPriceRub = 89.0,
        discountPercent = 17,
        searchKeywords = listOf("гречка", "гречневая")
    ),
    MagnitSku(
        skuId = "oats_400",
        ingredientSlot = "oats",
        baseIngredientName = "Овсянка",
        fullMagnitTitle = "Хлопья овсяные «Геркулес» не требующие варки, 400 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/oats_400.jpg",
        brandTag = "Магнит",
        badgeEmoji = "🥣",
        unitLabel = "400 г",
        gramsPerUnit = 400,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 52.0,
        oldPriceRub = null,
        discountPercent = null,
        searchKeywords = listOf("овсяные", "геркулес")
    ),
    MagnitSku(
        skuId = "peas_700",
        ingredientSlot = "peas",
        baseIngredientName = "Горох",
        fullMagnitTitle = "Горох колотый шлифованный «Моя цена», 700 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/peas_700.jpg",
        brandTag = "Моя цена",
        badgeEmoji = "🟡",
        unitLabel = "700 г",
        gramsPerUnit = 700,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 59.0,
        oldPriceRub = null,
        discountPercent = null,
        searchKeywords = listOf("горох")
    ),
    MagnitSku(
        skuId = "pasta_450",
        ingredientSlot = "pasta",
        baseIngredientName = "Макароны",
        fullMagnitTitle = "Макаронные изделия «Перья» из пшеницы, 450 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/pasta_450.jpg",
        brandTag = "Магнит",
        badgeEmoji = "🍝",
        unitLabel = "450 г",
        gramsPerUnit = 450,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 64.0,
        oldPriceRub = 76.0,
        discountPercent = 16,
        searchKeywords = listOf("макароны", "перья", "спирали")
    ),
    MagnitSku(
        skuId = "pasta_spirals_450",
        ingredientSlot = "pasta",
        baseIngredientName = "Макароны",
        fullMagnitTitle = "Макаронные изделия «Спирали» «Моя цена», 450 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/pasta_spirals_450.jpg",
        brandTag = "Моя цена",
        badgeEmoji = "🌀",
        unitLabel = "450 г",
        gramsPerUnit = 450,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 54.0,
        oldPriceRub = null,
        discountPercent = null,
        searchKeywords = listOf("спирали")
    ),

    MagnitSku(
        skuId = "oil_900",
        ingredientSlot = "oil",
        baseIngredientName = "Масло",
        fullMagnitTitle = "Масло подсолнечное рафинированное дезодорированное, 900 мл",
        imageUrl = "https://cdn.magnit.ru/img/catalog/oil_900.jpg",
        brandTag = "Магнит",
        badgeEmoji = "🫗",
        unitLabel = "900 мл",
        gramsPerUnit = 900,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 115.0,
        oldPriceRub = 135.0,
        discountPercent = 15,
        searchKeywords = listOf("масло подсолнечное", "подсолнечное")
    ),
    MagnitSku(
        skuId = "salt_1000",
        ingredientSlot = "salt",
        baseIngredientName = "Соль",
        fullMagnitTitle = "Соль пищевая выварочная экстра «Моя цена», 1 кг",
        imageUrl = "https://cdn.magnit.ru/img/catalog/salt_1000.jpg",
        brandTag = "Моя цена",
        badgeEmoji = "🧂",
        unitLabel = "1 кг",
        gramsPerUnit = 1000,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 22.0,
        oldPriceRub = null,
        discountPercent = null,
        searchKeywords = listOf("соль")
    ),
    MagnitSku(
        skuId = "pepper_20",
        ingredientSlot = "pepper",
        baseIngredientName = "Перец",
        fullMagnitTitle = "Перец чёрный молотый в пакетике, 20 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/pepper_20.jpg",
        brandTag = "Магнит",
        badgeEmoji = "🌶️",
        unitLabel = "20 г",
        gramsPerUnit = 20,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 34.0,
        oldPriceRub = null,
        discountPercent = null,
        searchKeywords = listOf("перец молотый", "перец чёрный")
    ),

    MagnitSku(
        skuId = "chicken_thigh_700",
        ingredientSlot = "chicken_thigh",
        baseIngredientName = "Куриное бедро",
        fullMagnitTitle = "Бедро цыплёнка-бройлера охлаждённое в лотке, 700 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/chicken_thigh_700.jpg",
        brandTag = "Магнит Свежий",
        badgeEmoji = "🍗",
        unitLabel = "700 г",
        gramsPerUnit = 700,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 215.0,
        oldPriceRub = 249.0,
        discountPercent = 14,
        searchKeywords = listOf("бедро куриное", "курица")
    ),
    MagnitSku(
        skuId = "chicken_fillet_600",
        ingredientSlot = "chicken_fillet",
        baseIngredientName = "Куриное филе",
        fullMagnitTitle = "Филе грудки цыплёнка-бройлера охлаждённое, 600 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/chicken_fillet_600.jpg",
        brandTag = "Магнит Свежий",
        badgeEmoji = "🥩",
        unitLabel = "600 г",
        gramsPerUnit = 600,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 249.0,
        oldPriceRub = 279.0,
        discountPercent = 11,
        searchKeywords = listOf("филе куриное", "филе")
    ),
    MagnitSku(
        skuId = "minced_meat_400",
        ingredientSlot = "minced_meat",
        baseIngredientName = "Фарш",
        fullMagnitTitle = "Фарш мясной «Домашний» охлаждённый в лотке, 400 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/minced_meat_400.jpg",
        brandTag = "Магнит Свежий",
        badgeEmoji = "🍖",
        unitLabel = "400 г",
        gramsPerUnit = 400,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 189.0,
        oldPriceRub = null,
        discountPercent = null,
        searchKeywords = listOf("фарш")
    ),
    MagnitSku(
        skuId = "sausages_400",
        ingredientSlot = "sausages",
        baseIngredientName = "Сосиски",
        fullMagnitTitle = "Сосиски варёные «Молочные» в вакуумной упаковке, 400 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/sausages_400.jpg",
        brandTag = "Магнит",
        badgeEmoji = "🌭",
        unitLabel = "400 г",
        gramsPerUnit = 400,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 149.0,
        oldPriceRub = 175.0,
        discountPercent = 15,
        searchKeywords = listOf("сосиски")
    ),

    MagnitSku(
        skuId = "milk_900",
        ingredientSlot = "milk",
        baseIngredientName = "Молоко",
        fullMagnitTitle = "Молоко питьевое пастеризованное 2.5% «Моя цена», 900 мл",
        imageUrl = "https://cdn.magnit.ru/img/catalog/milk_900.jpg",
        brandTag = "Моя цена",
        badgeEmoji = "🥛",
        unitLabel = "900 мл",
        gramsPerUnit = 900,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 76.0,
        oldPriceRub = null,
        discountPercent = null,
        searchKeywords = listOf("молоко")
    ),
    MagnitSku(
        skuId = "cottage_cheese_200",
        ingredientSlot = "cottage_cheese",
        baseIngredientName = "Творог",
        fullMagnitTitle = "Творог рассыпчатый 5% в брикете, 200 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/cottage_cheese_200.jpg",
        brandTag = "Магнит",
        badgeEmoji = "🧀",
        unitLabel = "200 г",
        gramsPerUnit = 200,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 88.0,
        oldPriceRub = null,
        discountPercent = null,
        searchKeywords = listOf("творог")
    ),
    MagnitSku(
        skuId = "cheese_150",
        ingredientSlot = "cheese",
        baseIngredientName = "Сыр",
        fullMagnitTitle = "Сыр полутвёрдый «Российский» 50% нарезка/брусок, 150 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/cheese_150.jpg",
        brandTag = "Магнит",
        badgeEmoji = "🧀",
        unitLabel = "150 г",
        gramsPerUnit = 150,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 139.0,
        oldPriceRub = 159.0,
        discountPercent = 13,
        searchKeywords = listOf("сыр")
    ),
    MagnitSku(
        skuId = "bread_400",
        ingredientSlot = "bread",
        baseIngredientName = "Хлеб",
        fullMagnitTitle = "Хлеб пшеничный из муки высшего сорта нарезной, 400 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/bread_400.jpg",
        brandTag = "Пекарня Магнит",
        badgeEmoji = "🍞",
        unitLabel = "400 г",
        gramsPerUnit = 400,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 44.0,
        oldPriceRub = null,
        discountPercent = null,
        searchKeywords = listOf("хлеб")
    ),
    MagnitSku(
        skuId = "tomato_paste_250",
        ingredientSlot = "tomato_paste",
        baseIngredientName = "Томатная паста",
        fullMagnitTitle = "Паста томатная концентрированная 25% в банке, 250 г",
        imageUrl = "https://cdn.magnit.ru/img/catalog/tomato_paste_250.jpg",
        brandTag = "Магнит",
        badgeEmoji = "🥫",
        unitLabel = "250 г",
        gramsPerUnit = 250,
        isWeighted = false,
        weighStepGrams = 0,
        priceRub = 78.0,
        oldPriceRub = null,
        discountPercent = null,
        searchKeywords = listOf("томатная паста")
    )
)

private data class DishBaseTemplate(
    val baseName: String,
    val mainSlot: String,
    val category: String,
    val cookMinutes: Int,
    val baseGrams: Int,
    val methodText: String
)

private data class ProteinAddon(
    val label: String,
    val slot: String?,
    val grams: Int,
    val isVegetarian: Boolean
)

private data class VeggieSauceAddon(
    val label: String,
    val extraSlots: List<String>,
    val extraGrams: Int
)

private fun buildFiveHundredRecipes(skus: List<MagnitSku>): List<RecipeItem> {
    val validSlots = skus.map { it.ingredientSlot }.toSet()

    val bases = listOf(
        DishBaseTemplate("Гречка", "rice", "Сытное", 30, 120, "Промойте крупу и сварите до рассыпчатости в подсоленной воде (1:2)."),
        DishBaseTemplate("Рис", "rice", "Сытное", 28, 120, "Промойте рис до прозрачной воды и томите под крышкой до готовности."),
        DishBaseTemplate("Макароны", "pasta", "Быстрое", 20, 130, "Отварите макароны в кипящей подсоленной воде до состояния al dente."),
        DishBaseTemplate("Картофель", "potato", "Сытное", 35, 220, "Очистите картофель, нарежьте ровными кусочками и обжарьте или отварите."),
        DishBaseTemplate("Гороховый суп", "peas", "Супы", 45, 110, "Сварите колотый горох в кастрюле с водой, добавьте овощи и томите до мягкости."),
        DishBaseTemplate("Овсянка", "oats", "Завтрак", 12, 90, "Всыпьте овсяные хлопья в горячую жидкость и варите 5–7 минут, помешивая."),
        DishBaseTemplate("Яичница-болтунья", "eggs", "Завтрак", 12, 160, "Взбейте яйца со щепоткой соли и аккуратно прогрейте на сковороде до нежной текстуры."),
        DishBaseTemplate("Капуста тушёная", "cabbage", "Без мяса", 35, 240, "Нашинкуйте капусту и тушите на слабом огне с добавлением масла и воды.")
    )

    val proteins = listOf(
        ProteinAddon("с куриным бедром", "chicken_thigh", 190, false),
        ProteinAddon("с куриным филе", "chicken_fillet", 180, false),
        ProteinAddon("с мясным фаршем", "minced_meat", 170, false),
        ProteinAddon("с сосисками", "sausages", 120, false),
        ProteinAddon("с яйцом", "eggs", 110, true),
        ProteinAddon("с сыром", "cheese", 55, true),
        ProteinAddon("с творогом", "cottage_cheese", 110, true),
        ProteinAddon("постный вариант", null, 0, true)
    )

    val saucesAndVeggies = listOf(
        VeggieSauceAddon("в томатном соусе с луком", listOf("tomato_paste", "onion"), 70),
        VeggieSauceAddon("со сметаной и луком", listOf("sour_cream", "onion"), 65),
        VeggieSauceAddon("с морковью и луком", listOf("carrot", "onion"), 80),
        VeggieSauceAddon("со свежими томатами и огурцом", listOf("tomato", "cucumber"), 90),
        VeggieSauceAddon("на молоке с хрустящим хлебом", listOf("milk", "bread"), 85),
        VeggieSauceAddon("с томатами и сыром", listOf("tomato", "cheese"), 75),
        VeggieSauceAddon("с хрустящим хлебом и сметаной", listOf("bread", "sour_cream"), 70),
        VeggieSauceAddon("с луком и чёрным перцем", listOf("onion", "pepper"), 65)
    )

    val list = ArrayList<RecipeItem>(500)
    var idCounter = 1

    for (b in bases) {
        for (p in proteins) {
            for (s in saucesAndVeggies) {
                if (list.size >= 500) break

                val ingMap = LinkedHashMap<String, RecipeIngredientReq>()
                fun addIng(slot: String, grams: Int) {
                    if (!validSlots.contains(slot)) return
                    val existing = ingMap[slot]
                    if (existing == null) {
                        ingMap[slot] = RecipeIngredientReq(slot, grams)
                    } else {
                        ingMap[slot] = existing.copy(gramsPerServing = max(existing.gramsPerServing, grams))
                    }
                }

                val actualMainSlot = if (b.baseName == "Гречка") "buckwheat" else b.mainSlot
                addIng(actualMainSlot, b.baseGrams)
                if (p.slot != null && p.grams > 0) {
                    addIng(p.slot, p.grams)
                }
                for (extraSlot in s.extraSlots) {
                    val g = when (extraSlot) {
                        "pepper" -> 2
                        "salt" -> 4
                        "cheese" -> 45
                        "sour_cream" -> 50
                        "tomato_paste" -> 30
                        "bread" -> 60
                        else -> s.extraGrams
                    }
                    addIng(extraSlot, g)
                }
                addIng("oil", 12)
                addIng("salt", 4)

                val effectiveCategory = when {
                    b.category == "Завтрак" || b.category == "Супы" -> b.category
                    p.isVegetarian && s.extraSlots.none { it in listOf("chicken_thigh", "chicken_fillet", "minced_meat", "sausages") } -> "Без мяса"
                    b.cookMinutes <= 20 && p.slot in listOf("eggs", "sausages", "cheese", null) -> "Быстрое"
                    else -> b.category
                }

                val title = "${b.baseName} ${p.label}, ${s.label}"
                    .replaceFirstChar { it.uppercase() }

                val steps = listOf(
                    b.methodText,
                    if (p.slot != null) {
                        "Подготовьте ингредиент «${p.label.removePrefix("с ").removePrefix("со ")}» и соедините с основой."
                    } else {
                        "Оставьте блюдо постным и сбалансируйте вкус овощами."
                    },
                    "Добавьте «${s.label}», приправьте солью и маслом по вкусу и прогрейте вместе 3–5 минут."
                )

                list.add(
                    RecipeItem(
                        id = idCounter++,
                        title = title,
                        category = effectiveCategory,
                        cookMinutes = b.cookMinutes + (s.extraSlots.size * 2),
                        baseServings = 1,
                        ingredients = ingMap.values.toList(),
                        steps = steps
                    )
                )
            }
            if (list.size >= 500) break
        }
        if (list.size >= 500) break
    }

    return list.take(500)
}
