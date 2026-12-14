package com.suslikchef.app

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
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
        mutableStateOf(prefs.getString("last_sync_${selectedStore.id}", "Базовые цены") ?: "Базовые цены")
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
        lastSyncLabel = prefs.getString("last_sync_${selectedStore.id}", "Синхронизация...") ?: "Синхронизация..."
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
                val updatedLabel = "Обновлено в $nowStr"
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
                        text = "Загружаем актуальные цены с magnit.ru...",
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
                                prefs.edit().putString("last_budget", filtere
