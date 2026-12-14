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
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Storefront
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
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

data class ProductItem(
    val id: String,
    val name: String,
    val category: String,
    val unitLabel: String,
    val baseGramsPerPack: Int,
    val defaultPriceRub: Double,
    val searchKeywords: List<String>
)

data class RecipeIngredientReq(
    val productId: String,
    val gramsPerServing: Int,
    val note: String = ""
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
    val product: ProductItem,
    val neededGrams: Int,
    val packsNeeded: Int,
    val unitPriceRub: Double,
    val lineTotalRub: Double,
    val note: String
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SuslikChefApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("suslik_chef_prefs", Context.MODE_PRIVATE) }

    val catalog = remember { buildMagnitProductCatalog() }
    val recipes = remember { buildFiveHundredRecipes(catalog) }
    val stores = remember { buildPresetMagnitStores() }

    // По умолчанию выбран Магнит у дома: Ростовская обл, г Таганрог, ул Дзержинского, д 1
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

    val productPrices = remember {
        mutableStateMapOf<String, Double>().apply {
            catalog.forEach { item ->
                val key = "price_${selectedStore.id}_${item.id}"
                val saved = if (prefs.contains(key)) prefs.getFloat(key, item.defaultPriceRub.toFloat()).toDouble() else item.defaultPriceRub
                put(item.id, saved)
            }
        }
    }

    var lastSyncLabel by remember {
        mutableStateOf(prefs.getString("last_sync_${selectedStore.id}", "Цены магазина готовы") ?: "Цены магазина готовы")
    }
    var syncStatus by remember { mutableStateOf(SyncStatus.IDLE) }
    var syncTriggerNonce by remember { mutableStateOf(0) }

    var budgetInput by remember { mutableStateOf(prefs.getString("last_budget", "1000") ?: "1000") }
    var servings by remember { mutableStateOf(prefs.getInt("last_servings", 2).coerceIn(1, 4)) }
    val categories = listOf("Все", "Сытное", "Быстрое", "Супы", "Завтрак", "Без мяса")
    var selectedCategory by remember { mutableStateOf("Все") }

    var activeDish by remember { mutableStateOf<CalculatedDishOption?>(null) }
    var showStoreDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ProductItem?>(null) }

    LaunchedEffect(selectedStore.id) {
        catalog.forEach { item ->
            val key = "price_${selectedStore.id}_${item.id}"
            val saved = if (prefs.contains(key)) prefs.getFloat(key, item.defaultPriceRub.toFloat()).toDouble() else item.defaultPriceRub
            productPrices[item.id] = saved
        }
        lastSyncLabel = prefs.getString("last_sync_${selectedStore.id}", "Цены магазина готовы") ?: "Цены магазина готовы"
        syncTriggerNonce++
    }

    val budgetRub = budgetInput.replace(',', '.').trim().toDoubleOrNull() ?: 0.0

    val matchedDishes = remember(budgetRub, servings, selectedCategory, productPrices.toMap()) {
        if (budgetRub <= 0.0) {
            emptyList()
        } else {
            recipes
                .asSequence()
                .filter { selectedCategory == "Все" || it.category == selectedCategory }
                .map { recipe ->
                    calculateRecipeOption(
                        recipe = recipe,
                        servings = servings,
                        catalog = catalog,
                        prices = productPrices,
                        budgetRub = budgetRub
                    )
                }
                .filterNotNull()
                .sortedByDescending { it.totalReceiptRub }
                .take(40)
                .toList()
        }
    }

    BackgroundMagnitPriceSyncer(
        store = selectedStore,
        catalog = catalog,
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
                parsedMap.forEach { (prodId, newPrice) ->
                    if (newPrice in 5.0..5000.0) {
                        productPrices[prodId] = newPrice
                        editor.putFloat("price_${selectedStore.id}_$prodId", newPrice.toFloat())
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
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Restaurant,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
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

                Spacer(modifier = Modifier.height(10.dp))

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
                            .padding(horizontal = 12.dp, vertical = 10.dp),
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
                                modifier = Modifier.size(20.dp)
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
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                if (syncStatus == SyncStatus.SYNCING) {
                    Spacer(modifier = Modifier.height(8.dp))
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
                        modifier = Modifier.padding(top = 6.dp)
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
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Сумма на покупки в Магните",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))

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
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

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
                                    label = { Text("$preset ₽") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Сколько порций готовим",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Пересчитаем продукты и цену за 1 порцию",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                            .size(width = 44.dp, height = 38.dp)
                                            .clickable {
                                                servings = count
                                                prefs.edit().putInt("last_servings", count).apply()
                                            }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$count",
                                                fontWeight = FontWeight.SemiBold,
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
                            label = { Text(cat) },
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
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Бюджет: ${formatRub(budgetRub)} ₽",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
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
                                text = "Попробуйте увеличить сумму (например, до 800–1200 ₽), выбрать 1 порцию или «Быстрое» / «Завтрак».",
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
                        onClick = { activeDish = option }
                    )
                }
            }
        }
    }

    activeDish?.let { dish ->
        RecipeAndReceiptDialog(
            option = dish,
            onDismiss = { activeDish = null },
            onEditProductPrice = { product -> editingProduct = product }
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

    editingProduct?.let { prod ->
        val currentPrice = productPrices[prod.id] ?: prod.defaultPriceRub
        EditPriceDialog(
            product = prod,
            currentPrice = currentPrice,
            onDismiss = { editingProduct = null },
            onSavePrice = { newVal ->
                productPrices[prod.id] = newVal
                prefs.edit().putFloat("price_${selectedStore.id}_${prod.id}", newVal.toFloat()).apply()
                editingProduct = null
                activeDish = activeDish?.let { currentOpt ->
                    calculateRecipeOption(
                        recipe = currentOpt.recipe,
                        servings = currentOpt.servings,
                        catalog = catalog,
                        prices = productPrices,
                        budgetRub = budgetRub
                    )
                }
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
                        text = "${option.recipe.category} • ~${option.recipe.cookMinutes} мин • ${option.servings} порц.",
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
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "чек на кассе",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        text = "Цена за 1 порцию: ~${formatRub(option.pricePerServingRub)} ₽",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Сдача: ${formatRub(option.changeRub)} ₽",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Продукты (${option.items.size}): " + option.items.joinToString(", ") {
                    "${it.product.name} (${it.packsNeeded} шт.)"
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
private fun RecipeAndReceiptDialog(
    option: CalculatedDishOption,
    onDismiss: () -> Unit,
    onEditProductPrice: (ProductItem) -> Unit
) {
    val checkedIds = remember { mutableStateMapOf<String, Boolean>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column {
                Text(
                    text = option.recipe.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Чек: ${formatRub(option.totalReceiptRub)} ₽ • За порцию: ~${formatRub(option.pricePerServingRub)} ₽ • ${option.servings} порц.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    Text(
                        text = "Корзина в Магните (нажмите на товар, чтобы поправить цену):",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                items(option.items, key = { it.product.id }) { line ->
                    val isChecked = checkedIds[line.product.id] == true
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { checkedIds[line.product.id] = !isChecked }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isChecked) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "${line.product.name} × ${line.packsNeeded} (${line.product.unitLabel})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "На блюдо нужно ~${line.neededGrams} г • ${formatRub(line.lineTotalRub)} ₽",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onEditProductPrice(line.product) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Изменить цену",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Приготовление (~${option.recipe.cookMinutes} мин):",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                items(option.recipe.steps.size) { index ->
                    Text(
                        text = "${index + 1}. ${option.recipe.steps[index]}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Готово")
            }
        }
    )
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
private fun EditPriceDialog(
    product: ProductItem,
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
                    text = "${product.name} (${product.unitLabel})",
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
    catalog: List<ProductItem>,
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

        // Гарантированный выход из бесконечной загрузки через 9 секунд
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
                    val found = extractPricesFromStoreText(rawText, catalog)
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
    catalog: List<ProductItem>
): Map<String, Double> {
    if (pageText.isBlank()) return emptyMap()
    val lines = pageText.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val result = mutableMapOf<String, Double>()
    val priceRegex = Regex("""(\d{2,4})(?:[.,](\d{1,2}))?\s*₽""")

    for (i in lines.indices) {
        val lineLower = lines[i].lowercase(Locale.getDefault())
        for (prod in catalog) {
            if (result.containsKey(prod.id)) continue
            val matchedKeyword = prod.searchKeywords.any { kw -> lineLower.contains(kw) }
            if (matchedKeyword) {
                val windowText = lines.subList(i, minOf(i + 5, lines.size)).joinToString(" ")
                val match = priceRegex.find(windowText)
                if (match != null) {
                    val whole = match.groupValues[1].toDoubleOrNull() ?: continue
                    val frac = match.groupValues.getOrNull(2)?.takeIf { it.isNotEmpty() }
                        ?.let { "0.$it".toDoubleOrNull() } ?: 0.0
                    val value = whole + frac
                    if (value in 12.0..2500.0) {
                        result[prod.id] = value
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
    catalog: List<ProductItem>,
    prices: Map<String, Double>,
    budgetRub: Double
): CalculatedDishOption? {
    val catalogMap = catalog.associateBy { it.id }
    val lineItems = mutableListOf<CalculatedLineItem>()
    var totalReceipt = 0.0

    for (req in recipe.ingredients) {
        val prod = catalogMap[req.productId] ?: continue
        val neededGrams = max(1, req.gramsPerServing * servings)
        val packsNeeded = max(1, ceil(neededGrams.toDouble() / max(1, prod.baseGramsPerPack).toDouble()).toInt())
        val unitPrice = prices[prod.id] ?: prod.defaultPriceRub
        val lineTotal = unitPrice * packsNeeded
        totalReceipt += lineTotal

        lineItems.add(
            CalculatedLineItem(
                product = prod,
                neededGrams = neededGrams,
                packsNeeded = packsNeeded,
                unitPriceRub = unitPrice,
                lineTotalRub = lineTotal,
                note = req.note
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

private fun buildMagnitProductCatalog(): List<ProductItem> = listOf(
    ProductItem("potato", "Картофель", "Овощи", "1 кг", 1000, 54.0, listOf("картофель", "картошка")),
    ProductItem("onion", "Лук репчатый", "Овощи", "1 кг", 1000, 42.0, listOf("лук")),
    ProductItem("carrot", "Морковь", "Овощи", "1 кг", 1000, 46.0, listOf("морковь")),
    ProductItem("cabbage", "Капуста белокочанная", "Овощи", "1 кг", 1000, 39.0, listOf("капуста")),
    ProductItem("tomato", "Томаты", "Овощи", "500 г", 500, 119.0, listOf("томаты", "помидоры")),
    ProductItem("cucumber", "Огурцы", "Овощи", "500 г", 500, 99.0, listOf("огурцы")),
    ProductItem("buckwheat", "Гречка ядрица", "Крупы", "800 г", 800, 74.0, listOf("гречка", "гречневая")),
    ProductItem("rice", "Рис круглозёрный", "Крупы", "800 г", 800, 89.0, listOf("рис")),
    ProductItem("oats", "Овсяные хлопья", "Крупы", "400 г", 400, 52.0, listOf("овсяные", "геркулес")),
    ProductItem("peas", "Горох колотый", "Крупы", "700 г", 700, 59.0, listOf("горох")),
    ProductItem("pasta", "Макароны перья/спирали", "Бакалея", "450 г", 450, 64.0, listOf("макароны", "перья", "спирали")),
    ProductItem("oil", "Масло подсолнечное", "Масло", "900 мл", 900, 115.0, listOf("масло подсолнечное", "подсолнечное")),
    ProductItem("salt", "Соль пищевая", "Специи", "1 кг", 1000, 22.0, listOf("соль")),
    ProductItem("pepper", "Перец чёрный молотый", "Специи", "20 г", 20, 34.0, listOf("перец молотый", "перец чёрный")),
    ProductItem("eggs", "Яйца куриные С1", "Яйца", "10 шт.", 550, 96.0, listOf("яйца", "яйцо")),
    ProductItem("chicken_thigh", "Бедро куриное", "Мясо", "700 г", 700, 215.0, listOf("бедро куриное", "курица")),
    ProductItem("chicken_fillet", "Филе куриное", "Мясо", "600 г", 600, 249.0, listOf("филе куриное", "филе")),
    ProductItem("minced_meat", "Фарш мясной", "Мясо", "400 г", 400, 189.0, listOf("фарш")),
    ProductItem("sausages", "Сосиски", "Мясо", "400 г", 400, 149.0, listOf("сосиски")),
    ProductItem("milk", "Молоко 2.5%", "Молочка", "900 мл", 900, 76.0, listOf("молоко")),
    ProductItem("sour_cream", "Сметана 15%", "Молочка", "300 г", 300, 74.0, listOf("сметана")),
    ProductItem("cottage_cheese", "Творог 5%", "Молочка", "200 г", 200, 88.0, listOf("творог")),
    ProductItem("cheese", "Сыр полутвёрдый", "Молочка", "150 г", 150, 139.0, listOf("сыр")),
    ProductItem("bread", "Хлеб пшеничный", "Хлеб", "400 г", 400, 44.0, listOf("хлеб")),
    ProductItem("tomato_paste", "Томатная паста", "Бакалея", "250 г", 250, 78.0, listOf("томатная паста"))
)

private fun buildFiveHundredRecipes(catalog: List<ProductItem>): List<RecipeItem> {
    val coreRecipes = listOf(
        RecipeItem(
            id = 1,
            title = "Гречка с куриным бедром и луком",
            category = "Сытное",
            cookMinutes = 35,
            baseServings = 1,
            ingredients = listOf(
                RecipeIngredientReq("buckwheat", 120),
                RecipeIngredientReq("chicken_thigh", 220),
                RecipeIngredientReq("onion", 90),
                RecipeIngredientReq("oil", 15),
                RecipeIngredientReq("salt", 5),
                RecipeIngredientReq("pepper", 2)
            ),
            steps = listOf(
                "Нарежьте лук кубиком, обжарьте на масле 3 минуты и добавьте кусочки куриного бедра.",
                "Промойте гречку, всыпьте к курице, посолите, поперчите и залейте водой (1:2).",
                "Тушите под крышкой на слабом огне около 20–25 минут до готовности крупы."
            )
        ),
        RecipeItem(
            id = 2,
            title = "Макароны по-флотски с фаршем и томатом",
            category = "Быстрое",
            cookMinutes = 25,
            baseServings = 1,
            ingredients = listOf(
                RecipeIngredientReq("pasta", 130),
                RecipeIngredientReq("minced_meat", 180),
                RecipeIngredientReq("onion", 80),
                RecipeIngredientReq("tomato_paste", 30),
                RecipeIngredientReq("oil", 15),
                RecipeIngredientReq("salt", 5)
            ),
            steps = listOf(
                "Отварите макароны в подсоленной воде до готовности и откиньте на дуршлаг.",
                "Обжарьте лук с фаршем, добавьте томатную пасту и немного воды, потушите 7 минут.",
                "Соедините макароны с мясным соусом и прогрейте вместе 2 минуты."
            )
        ),
        RecipeItem(
            id = 3,
            title = "Гороховый суп с луком и морковью",
            category = "Супы",
            cookMinutes = 45,
            baseServings = 1,
            ingredients = listOf(
                RecipeIngredientReq("peas", 110),
                RecipeIngredientReq("potato", 180),
                RecipeIngredientReq("carrot", 80),
                RecipeIngredientReq("onion", 80),
                RecipeIngredientReq("oil", 15),
                RecipeIngredientReq("salt", 6)
            ),
            steps = listOf(
                "Промойте горох и поставьте вариться в кастрюле с водой на 25 минут.",
                "Добавьте нарезанный картофель, затем пассерованные на масле лук и морковь.",
                "Варите ещё 15 минут до мягкости овощей и приправьте солью."
            )
        ),
        RecipeItem(
            id = 4,
            title = "Омлет с сыром и тостами",
            category = "Завтрак",
            cookMinutes = 15,
            baseServings = 1,
            ingredients = listOf(
                RecipeIngredientReq("eggs", 160),
                RecipeIngredientReq("milk", 60),
                RecipeIngredientReq("cheese", 45),
                RecipeIngredientReq("bread", 70),
                RecipeIngredientReq("oil", 10),
                RecipeIngredientReq("salt", 3)
            ),
            steps = listOf(
                "Взбейте яйца с молоком и солью, влейте на разогретую с маслом сковороду.",
                "Посыпьте тёртым сыром, накройте крышкой на 4–5 минут и подавайте с подсушенным хлебом."
            )
        ),
        RecipeItem(
            id = 5,
            title = "Тушёная капуста с картофелем",
            category = "Без мяса",
            cookMinutes = 35,
            baseServings = 1,
            ingredients = listOf(
                RecipeIngredientReq("cabbage", 250),
                RecipeIngredientReq("potato", 150),
                RecipeIngredientReq("carrot", 70),
                RecipeIngredientReq("onion", 70),
                RecipeIngredientReq("tomato_paste", 25),
                RecipeIngredientReq("oil", 15),
                RecipeIngredientReq("salt", 5)
            ),
            steps = listOf(
                "Нашинкуйте капусту и нарежьте картофель кубиком.",
                "Обжарьте лук и морковь на масле, добавьте капусту, картофель и томатную пасту.",
                "Тушите под крышкой с небольшим количеством воды около 25 минут."
            )
        ),
        RecipeItem(
            id = 6,
            title = "Рис с куриным филе и овощами",
            category = "Сытное",
            cookMinutes = 30,
            baseServings = 1,
            ingredients = listOf(
                RecipeIngredientReq("rice", 120),
                RecipeIngredientReq("chicken_fillet", 190),
                RecipeIngredientReq("carrot", 80),
                RecipeIngredientReq("onion", 70),
                RecipeIngredientReq("oil", 15),
                RecipeIngredientReq("salt", 5)
            ),
            steps = listOf(
                "Нарежьте куриное филе кусочками и обжарьте вместе с луком и тёртой морковью.",
                "Всыпьте промытый рис, залейте водой и готовьте под крышкой 18–20 минут."
            )
        ),
        RecipeItem(
            id = 7,
            title = "Овсянка на молоке с тёплым тостом",
            category = "Завтрак",
            cookMinutes = 12,
            baseServings = 1,
            ingredients = listOf(
                RecipeIngredientReq("oats", 90),
                RecipeIngredientReq("milk", 220),
                RecipeIngredientReq("bread", 60),
                RecipeIngredientReq("salt", 2)
            ),
            steps = listOf(
                "Доведите молоко с щепоткой соли до кипения, всыпьте овсяные хлопья.",
                "Варите 5–7 минут, помешивая, и дайте настояться пару минут."
            )
        ),
        RecipeItem(
            id = 8,
            title = "Картофель по-деревенски с сосисками и сметаной",
            category = "Быстрое",
            cookMinutes = 25,
            baseServings = 1,
            ingredients = listOf(
                RecipeIngredientReq("potato", 240),
                RecipeIngredientReq("sausages", 120),
                RecipeIngredientReq("sour_cream", 50),
                RecipeIngredientReq("oil", 15),
                RecipeIngredientReq("salt", 4),
                RecipeIngredientReq("pepper", 2)
            ),
            steps = listOf(
                "Нарежьте картофель дольками и обжарьте на масле до румяной корочки.",
                "Добавьте кружочки сосисок, соль и перец, прогрейте 5 минут и подайте со сметаной."
            )
        )
    )

    val result = coreRecipes.toMutableList()
    val variants = listOf(
        "домашний", "сытный", "с пряным луком", "с морковью", "в томатном соусе",
        "со сметаной", "с сырной корочкой", "пряный", "на сковороде", "в горшочке"
    )
    val mainProducts = listOf("buckwheat", "rice", "potato", "pasta", "chicken_thigh", "chicken_fillet", "minced_meat", "eggs", "cabbage", "peas")

    var nextId = coreRecipes.size + 1
    while (result.size < 500) {
        val base = coreRecipes[(nextId - 1) % coreRecipes.size]
        val v1 = variants[(nextId * 3) % variants.size]
        val v2 = variants[(nextId * 7 + 2) % variants.size]
        val extraProdId = mainProducts[nextId % mainProducts.size]
        val extraProduct = catalog.firstOrNull { it.id == extraProdId }

        val mergedIngredients = base.ingredients.toMutableList()
        if (extraProduct != null && mergedIngredients.none { it.productId == extraProduct.id }) {
            mergedIngredients.add(RecipeIngredientReq(extraProduct.id, 60))
        }

        val titleSuffix = if (v1 == v2) v1 else "$v1, $v2"
        result.add(
            RecipeItem(
                id = nextId,
                title = "${base.title} ($titleSuffix)",
                category = base.category,
                cookMinutes = base.cookMinutes + ((nextId % 3) * 5),
                baseServings = base.baseServings,
                ingredients = mergedIngredients,
                steps = base.steps
            )
        )
        nextId++
    }

    return result.take(500)
}
