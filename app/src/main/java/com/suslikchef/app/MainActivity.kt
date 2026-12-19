package com.suslikchef.app

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.webkit.ConsoleMessage
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

// ============================================================
//  JS-парсер magnit.ru
// ============================================================

private val PARSER_JS: String = """
(function(){
  try {
    var result = (function() {
      var PRICE_RE = /^(\d{1,4})(?:[.,](\d{1,2}))?\s*(?:₽|руб\.?)/iu;
      var DISCOUNT_RE = /^-\d{1,2}%${'$'}/;
      var RATING_RE = /^[1-5](?:[.,]\d)?${'$'}/;
      var CARD_END = { "В корзину":1, "Нет в наличии":1, "Под заказ":1 };
      var NOISE = {
        "Финальная цена":1, "Разные производители":1, "Разный дизайн":1,
        "Только у нас":1, "Есть комбо":1, "Со скидкой":1, "Хит":1, "Новинка":1,
        "Акция":1, "Товар дня":1, "Цена по карте":1
      };
      function isPrice(s) { return PRICE_RE.test(s); }
      function isDiscount(s) { return DISCOUNT_RE.test(s); }
      function isRating(s) { return RATING_RE.test(s); }
      function isLabel(s) { return NOISE[s] === 1 || s.charAt(0) === "+"; }
      function isProductLike(s) {
        return s.length >= 10 && !isPrice(s) && !isDiscount(s) &&
               !isRating(s) && !isLabel(s) && !CARD_END[s] &&
               !/^[·•]/.test(s) && !/отзыв/i.test(s);
      }
      function parsePrice(s) {
        var m = s.match(PRICE_RE); if (!m) return null;
        var i = parseInt(m[1], 10);
        var f = m[2] ? parseInt((m[2] + "00").slice(0, 2), 10) : 0;
        return +(i + f / 100).toFixed(2);
      }
      function parseWeight(t) {
        var m = t.match(/(\d+)\s*(?:пак[а-яё]*|шт)\s*[*x×х]\s*(\d+(?:[.,]\d+)?)\s*(кг|г|гр|мл|л)(?![а-яёa-z])/iu);
        if (m) {
          var p = parseInt(m[1], 10), w = parseFloat(m[2].replace(",", "."));
          return { weight: p * w, unit: m[3].toLowerCase(), packs: p };
        }
        m = t.match(/(\d+(?:[.,]\d+)?)\s*(кг|г|гр|мл|л)(?![а-яёa-z])/iu);
        if (m) return { weight: parseFloat(m[1].replace(",", ".")), unit: m[2].toLowerCase(), packs: null };
        return { weight: null, unit: null, packs: null };
      }
      var lines = (document.body ? document.body.innerText : "")
        .split("\n").map(function (s) { return s.trim(); }).filter(Boolean);
      var out = [], seen = {};
      for (var i = 0; i < lines.length; i++) {
        if (!isRating(lines[i])) continue;
        var ti = i - 1; if (ti < 1) continue;
        var title = lines[ti];
        if (!isProductLike(title) || seen[title]) continue;
        seen[title] = 1;
        var win = [];
        for (var j = ti - 1; j >= Math.max(0, ti - 8); j--) {
          if (CARD_END[lines[j]]) break;
          win.push(lines[j]);
        }
        var prices = [], discPos = -1;
        for (var k = 0; k < win.length; k++) {
          if (isPrice(win[k])) {
            var v = parsePrice(win[k]);
            if (v !== null) prices.push({ pos: k, value: v });
          } else if (discPos === -1 && isDiscount(win[k])) {
            discPos = k;
          }
        }
        if (!prices.length) continue;
        var finalEntry, oldEntry = null;
        if (discPos !== -1) {
          var beyond = prices.filter(function (e) { return e.pos > discPos; });
          var before = prices.filter(function (e) { return e.pos < discPos; });
          finalEntry = beyond[0] || before[0] || prices[0];
          oldEntry = before[0] || null;
        } else {
          finalEntry = prices[0];
        }
        if (!finalEntry) continue;
        var w = parseWeight(title), ppk = null, pieces = null;
        var low = [];
        for (var j2 = i + 1; j2 < Math.min(lines.length, i + 12); j2++) {
          if (CARD_END[lines[j2]]) break;
          low.push(lines[j2]);
        }
        for (var k2 = 0; k2 < low.length; k2++) {
          var s = low[k2];
          var mk = s.match(/(\d+(?:[.,]\d+)?)\s*(?:₽|руб\.?)\s*[·•]\s*1\s*(кг|л)/iu);
          if (mk && ppk === null) { ppk = parseFloat(mk[1].replace(",", ".")); continue; }
          var mw = s.match(/^(\d+(?:[.,]\d+)?)\s*(кг|г|гр|мл|л)\s*${'$'}/iu);
          if (mw && w.weight === null) {
            w = { weight: parseFloat(mw[1].replace(",", ".")), unit: mw[2].toLowerCase(), packs: null };
          }
        }
        var pm = title.match(/(\d+)\s*шт(?![а-яё])/i);
        if (pm && !w.packs) pieces = parseInt(pm[1], 10);
        out.push({
          title: title,
          price: finalEntry.value,
          oldPrice: oldEntry ? oldEntry.value : null,
          discount: discPos !== -1 ? win[discPos] : null,
          weight: w.weight, unit: w.unit, packs: w.packs || null,
          pricePerKg: ppk,
          pieces: pieces,
          rating: lines[i]
        });
      }
      var q = null;
      try {
        var qm = location.search.match(/[?&]term=([^&]*)/);
        if (qm) q = decodeURIComponent(qm[1].replace(/\+/g, " "));
      } catch (_) {}
      return JSON.stringify({
        href: location.href,
        query: q,
        count: out.length,
        products: out
      });
    })();
    MagnitBridge.onCatalogJsonCollected(result);
  } catch (e) {
    MagnitBridge.onCatalogJsonCollected(JSON.stringify({
      error: String(e),
      href: location.href,
      count: 0,
      products: []
    }));
  }
})();
"""

private object MagnitParseState {
    @Volatile
    var currentCallback: ((String) -> Unit)? = null
}

private class MagnitParserBridgeInstance {
    @JavascriptInterface
    fun onCatalogJsonCollected(rawJson: String) {
        MagnitParseState.currentCallback?.invoke(rawJson)
    }
}

private fun parseDiscountPercent(s: String?): Int? {
    if (s.isNullOrBlank()) return null
    return Regex("""(\d+)""").find(s)?.groupValues?.getOrNull(1)?.toIntOrNull()
}

// ============================================================
//  Модели данных
// ============================================================

data class MagnitStore(
    val id: String,
    val title: String,
    val format: String,
    val city: String,
    val address: String,
    val shopCode: String = "",
    val storeType: String = "express",
    val storeTypeCode: String = "MM",
    val catalogType: String = "3",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)

data class IngredientSlot(
    val slotId: String,
    val displayName: String,
    val emoji: String,
    val accentColor: Long,
    val searchQueries: List<String>,
    val includeRegex: Regex,
    val excludeRegex: Regex
)

data class SlotVariant(
    val title: String,
    val price: Double,
    val oldPrice: Double? = null,
    val discountPercent: Int? = null,
    val weight: Double? = null,
    val unit: String? = null,
    val packs: Int? = null,
    val pricePerKg: Double? = null,
    val pieces: Int? = null,
    val rating: String? = null
) {
    val isPieceCounted: Boolean get() = pieces != null && pieces > 0
    val isWeighted: Boolean
        get() = !isPieceCounted && (pricePerKg != null || weight == null)

    fun comparisonPrice(): Double {
        if (isPieceCounted) return price / pieces!!
        effectivePricePerKg()?.let { return it }
        return price
    }

    fun effectivePricePerKg(): Double? {
        if (pricePerKg != null && pricePerKg > 0) return pricePerKg
        if (weight != null && weight > 0) {
            val kg = when (unit) {
                "кг", "л" -> weight
                else -> weight / 1000.0
            }
            if (kg > 0) return price / kg
        }
        return null
    }
}

data class RecipeIngredientReq(
    val slotId: String,
    val gramsPerServing: Int
)

data class RecipeItem(
    val id: Int,
    val categoryKey: String,
    val categoryTitle: String,
    val title: String,
    val cookMinutes: Int,
    val emoji: String,
    val accentHex: Long,
    val ingredients: List<RecipeIngredientReq>,
    val steps: List<String>
)

data class CalculatedLineItem(
    val slot: IngredientSlot,
    val variant: SlotVariant,
    val neededGrams: Int,
    val recipeAmountLabel: String,
    val buyUnitsCount: Int,
    val purchasedWeightGrams: Int,
    val summaryQuantityLabel: String,
    val unitPriceRub: Double,
    val lineCheckTotalRub: Double,
    val lineOldCheckTotalRub: Double?,
    val linePortionTotalRub: Double
)

data class CalculatedDishOption(
    val recipe: RecipeItem,
    val multiplier: Int,
    val totalCheckRub: Double,
    val totalPortionRub: Double,
    val pricePerServingRub: Double,
    val items: List<CalculatedLineItem>
)

data class CategorySummary(
    val categoryKey: String,
    val categoryTitle: String,
    val emoji: String,
    val accentHex: Long,
    val recipes: List<CalculatedDishOption>,
    val minCheckRub: Double,
    val maxCheckRub: Double
)

enum class DishSortOrder(val label: String) {
    EXPENSIVE_FIRST("Дороже"),
    CHEAP_FIRST("Дешевле"),
    DEFAULT_ORDER("По порядку")
}

enum class SyncStatus {
    IDLE, SYNCING, UPDATED, OFFLINE_FALLBACK
}

// ============================================================
//  Цвета / темы
// ============================================================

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

// ============================================================
//  Логи
// ============================================================

private fun appendSyncLog(context: Context, message: String) {
    val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(Date())
    val line = "[$stamp] $message\n"
    try {
        val internalFile = File(context.filesDir, "magnit_sync_log.txt")
        internalFile.appendText(line)
        if (internalFile.length() > 350_000L) {
            internalFile.writeText(internalFile.readText().takeLast(200_000))
        }
    } catch (_: Exception) {
    }
    try {
        context.getExternalFilesDir(null)?.let {
            File(it, "magnit_sync_log.txt").appendText(line)
        }
    } catch (_: Exception) {
    }
}

private fun readSyncLog(context: Context): String {
    val f = File(context.filesDir, "magnit_sync_log.txt")
    return if (f.exists()) {
        try { f.readText().ifBlank { "Лог пока пуст." } }
        catch (e: Exception) { "Ошибка чтения лога: ${e.message}" }
    } else "Файл лога ещё не создан."
}

private fun clearSyncLog(context: Context) {
    try { File(context.filesDir, "magnit_sync_log.txt").writeText("") } catch (_: Exception) {}
    try {
        context.getExternalFilesDir(null)?.let {
            File(it, "magnit_sync_log.txt").writeText("")
        }
    } catch (_: Exception) {}
}

// ============================================================
//  Утилиты
// ============================================================

private fun modeLabel(modeIndex: Int): String = when (modeIndex) {
    1 -> "1 порция"
    2 -> "2 порции"
    else -> "Кастрюля"
}

private fun modeMultiplier(modeIndex: Int): Int = when (modeIndex) {
    1 -> 1
    2 -> 2
    else -> 4
}

private fun modeExpenseLabel(modeIndex: Int): String = when (modeIndex) {
    1 -> "Расход на 1 порцию"
    2 -> "Расход на 2 порции"
    else -> "Расход на кастрюлю"
}

private fun formatRub(amount: Double): String {
    val rounded = (amount * 10.0).roundToInt() / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString()
    else String.format(Locale.US, "%.1f", rounded)
}

private fun formatPriceRange(minRub: Double, maxRub: Double): String {
    val a = formatRub(minRub); val b = formatRub(maxRub)
    return if (a == b) "от $a ₽" else "от $a до $b ₽"
}

private fun formatGrams(g: Int): String =
    if (g >= 1000) {
        val kg = (g / 100.0).roundToInt() / 10.0
        "${formatRub(kg)} кг"
    } else "$g г"

private fun openMagnitProductInBrowser(context: Context, variant: SlotVariant) {
    val encoded = try {
        URLEncoder.encode(variant.title, "UTF-8")
    } catch (_: Exception) { variant.title }
    val uri = Uri.parse("https://magnit.ru/search?term=$encoded")
    val baseIntent = Intent(Intent.ACTION_VIEW, uri).apply {
        addCategory(Intent.CATEGORY_BROWSABLE)
        if (context !is ComponentActivity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try { context.startActivity(baseIntent) } catch (_: Exception) {
        try {
            val chooser = Intent.createChooser(baseIntent, "Открыть на сайте Магнита").apply {
                if (context !is ComponentActivity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: Exception) {}
    }
}

private fun loadAppAvatarBitmap(context: Context): ImageBitmap? {
    val resId = context.resources.getIdentifier("ic_suslik_chef", "drawable", context.packageName)
    if (resId != 0) {
        BitmapFactory.decodeResource(context.resources, resId)?.let { return it.asImageBitmap() }
    }
    listOf("1797369245083.png", "ic_suslik_chef.png").forEach { name ->
        try {
            context.assets.open(name).use { s ->
                BitmapFactory.decodeStream(s)?.let { return it.asImageBitmap() }
            }
        } catch (_: Exception) {}
        val file = File(context.filesDir, name)
        if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.let { return it.asImageBitmap() }
    }
    return null
}

// ============================================================
//  Хранилище вариантов (JSON per slot в SharedPreferences)
// ============================================================

private fun variantToJson(v: SlotVariant): JSONObject = JSONObject().apply {
    put("title", v.title)
    put("price", v.price)
    if (v.oldPrice != null) put("oldPrice", v.oldPrice) else put("oldPrice", JSONObject.NULL)
    if (v.discountPercent != null) put("discountPercent", v.discountPercent) else put("discountPercent", JSONObject.NULL)
    if (v.weight != null) put("weight", v.weight) else put("weight", JSONObject.NULL)
    if (v.unit != null) put("unit", v.unit) else put("unit", JSONObject.NULL)
    if (v.packs != null) put("packs", v.packs) else put("packs", JSONObject.NULL)
    if (v.pricePerKg != null) put("pricePerKg", v.pricePerKg) else put("pricePerKg", JSONObject.NULL)
    if (v.pieces != null) put("pieces", v.pieces) else put("pieces", JSONObject.NULL)
    if (v.rating != null) put("rating", v.rating) else put("rating", JSONObject.NULL)
}

private fun variantFromJson(o: JSONObject): SlotVariant? {
    val title = o.optString("title")
    val price = o.optDouble("price", Double.NaN)
    if (title.isBlank() || price.isNaN()) return null
    return SlotVariant(
        title = title,
        price = price,
        oldPrice = if (o.isNull("oldPrice")) null else o.optDouble("oldPrice", Double.NaN).takeIf { !it.isNaN() },
        discountPercent = if (o.isNull("discountPercent")) null else o.optInt("discountPercent", 0).takeIf { it > 0 },
        weight = if (o.isNull("weight")) null else o.optDouble("weight", Double.NaN).takeIf { !it.isNaN() },
        unit = if (o.isNull("unit")) null else o.optString("unit").takeIf { it.isNotBlank() },
        packs = if (o.isNull("packs")) null else o.optInt("packs", 0).takeIf { it > 0 },
        pricePerKg = if (o.isNull("pricePerKg")) null else o.optDouble("pricePerKg", Double.NaN).takeIf { !it.isNaN() },
        pieces = if (o.isNull("pieces")) null else o.optInt("pieces", 0).takeIf { it > 0 },
        rating = if (o.isNull("rating")) null else o.optString("rating").takeIf { it.isNotBlank() }
    )
}

private fun variantsToJson(list: List<SlotVariant>): String {
    val arr = JSONArray()
    list.forEach { arr.put(variantToJson(it)) }
    return arr.toString()
}

private fun variantsFromJson(s: String?): List<SlotVariant> {
    if (s.isNullOrBlank()) return emptyList()
    return try {
        val arr = JSONArray(s)
        (0 until arr.length()).mapNotNull { i ->
            arr.optJSONObject(i)?.let { variantFromJson(it) }
        }
    } catch (_: Exception) { emptyList() }
}

private fun variantsKey(storeId: String, slotId: String) = "variants_${storeId}_$slotId"
private fun selectedTitleKey(storeId: String, slotId: String) = "sel_title_${storeId}_$slotId"

// ============================================================
//  Слоты
// ============================================================

private fun buildIngredientSlots(): List<IngredientSlot> {
    val I = RegexOption.IGNORE_CASE
    return listOf(
        IngredientSlot("rice", "Рис", "🍚", 0xFFD97706,
            listOf("рис"),
            Regex("""\bрис(?:овый|овая|овое|овые|ов|а|у|ом)?\b""", I),
            Regex("""ассорти\s+круп|плов|рис\s+с\s+|с\s+рисом|по-тайски|соус|приправ""", I)),
        IngredientSlot("eggs", "Яйцо", "🥚", 0xFFD97706,
            listOf("яйца", "яйцо куриное"),
            Regex("""\bяйц|\bяич""", I),
            Regex("""перепелин|страус|цесарк|утин|гусин|майонез|пюре|пирог""", I)),
        IngredientSlot("sour_cream", "Сметана", "🍨", 0xFF0284C7,
            listOf("сметана"),
            Regex("""сметан""", I),
            Regex("""молокосодержащ|по\s+технологии|продукт\s+молочн|сыр|масло|соус|заправк""", I)),
        IngredientSlot("tomato", "Томаты", "🍅", 0xFFDC2626,
            listOf("томаты"),
            Regex("""томат""", I),
            Regex("""паста|соус|кетчуп|маринован|в\s+собственном\s+соку|в\s+томатном\s+соке|протерт|резаные|консервирован|мякоть|фасоль|баклажан|корнишон|сок""", I)),
        IngredientSlot("cheese", "Сыр", "🧀", 0xFFEAB308,
            listOf("сыр"),
            Regex("""\bсыр\b""", I),
            Regex("""сырок|сырный\s+продукт""", I)),
        IngredientSlot("oil", "Масло растительное", "🫗", 0xFFD97706,
            listOf("масло подсолнечное"),
            Regex("""подсолнечн""", I),
            Regex("""сливочн|топлён|топлен|кокосов|льнян|горчичн|кукурузн|оливков|рапсов|кунжутн|арахисов|соев|маргарин|добавлением|смесь\s+масел""", I)),
        IngredientSlot("potato", "Картофель", "🥔", 0xFFA16207,
            listOf("картофель"),
            Regex("""картоф|картош""", I),
            Regex("""фри|по-деревенски|стрипсы|отварн|пастеризован|пюре|овощи|запеканк|клецк|драник|чипс|соус""", I)),
        IngredientSlot("onion", "Лук", "🧅", 0xFFB45309,
            listOf("лук"),
            Regex("""\bлук\b|луков""", I),
            Regex("""зел[её]н|перо|порей|шалот|приправ|специ|смесь|сухая|сухие|чесночн|чипс""", I)),
        IngredientSlot("carrot", "Морковь", "🥕", 0xFFEA580C,
            listOf("морковь"),
            Regex("""морков""", I),
            Regex("""отварн|вакуум|по-корейски|корейск|салат|икра|пюре|сок|детск|фрутонян|заморож""", I)),
        IngredientSlot("cabbage", "Капуста", "🥬", 0xFF16A34A,
            listOf("капуста"),
            Regex("""капуст""", I),
            Regex("""квашен|маринован|по-корейски|морской|салат|брокколи|брюссельск|цветн|пекинск|с\s+хреном|с\s+клюквой|заморож""", I)),
        IngredientSlot("cucumber", "Огурцы", "🥒", 0xFF15803D,
            listOf("огурцы"),
            Regex("""огурц|огурчик""", I),
            Regex("""маринован|солен|солёные|консервирован|корнишон|дядя\s+ваня|green\s+ribbon|по-французски|по-берлински|кубань\s+продукт|ассорти|патиссон""", I)),
        IngredientSlot("buckwheat", "Гречка", "🤎", 0xFF78350F,
            listOf("гречка"),
            Regex("""греч|гречн""", I),
            Regex("""пюре|мясо|свинин|говядин|кашей|каша\s+с|готов|завтрак|мюсли|хлопья|ассорти""", I)),
        IngredientSlot("oats", "Овсянка", "🥣", 0xFF65A30D,
            listOf("овсяные хлопья", "овсянка"),
            Regex("""овсян|геркулес""", I),
            Regex("""каша|мюсли|завтрак|быстров|без\s+варки|детск|с\s+молоком|фрутонян|порцион""", I)),
        IngredientSlot("peas", "Горох", "🟡", 0xFFCA8A04,
            listOf("горох"),
            Regex("""горох|горошек""", I),
            Regex("""приправ|специ|суп|концентр|бульон""", I)),
        IngredientSlot("pasta", "Макароны", "🍝", 0xFFD97706,
            listOf("макароны"),
            Regex("""макарон|лапша""", I),
            Regex("""доширак|рамен|чан\s+рамен|фунчоз|биг\s+ланч|говядин|горгонзол|готов|лапша\s+яичная""", I)),
        IngredientSlot("salt", "Соль", "🧂", 0xFF475569,
            listOf("соль"),
            Regex("""\bсоль\b""", I),
            Regex("""нитритн|для\s+консерв""", I)),
        IngredientSlot("pepper", "Перец", "🌶️", 0xFF334155,
            listOf("перец черный молотый"),
            Regex("""перец""", I),
            Regex("""приправ|специ|смесь\s+перцев|4\s+перца|лимонн|душист|чили|сладк|болгар|палермо|стручков""", I)),
        IngredientSlot("chicken_thigh", "Куриное бедро", "🍗", 0xFFEA580C,
            listOf("бедро куриное", "бедро цыпленка"),
            Regex("""(?=.*(?:кури|цыпл|бройлер|петелин))(?=.*(?:бедр|окороч))""", I),
            Regex("""копч|варено-копч|фарш|печен|сердц|желудк|голов|крыл|голень|тушк|плов|котлет|чевапч|купат|шашлык|фрикадел|шниц|вок|табак|паниров|яйц|макарон|соус|рис|овощ|кус-кус|готов|индейк|индюш""", I)),
        IngredientSlot("chicken_fillet", "Куриное филе", "🥩", 0xFFE11D48,
            listOf("куриное филе", "филе грудки"),
            Regex("""(?=.*(?:кури|цыпл|бройлер|петелин))(?=.*(?:филе|грудк))""", I),
            Regex("""фарш|печен|сердц|желудк|голов|ноги|крыл|бедро|голень|тушк|окороч|плов|котлет|чевапч|купат|шашлык|фрикадел|шниц|вок|табак|копч|паниров|яйц|макарон|соус|рис|овощ|кус-кус|готов|индейк|индюш|морковн|сливочн""", I)),
        IngredientSlot("minced_meat", "Фарш", "🍖", 0xFFB91C1C,
            listOf("фарш"),
            Regex("""фарш""", I),
            Regex("""фрикадел|котлет|купат|чевапч|шашлык|пельмен|голубц|тефтел|люля|паштет|колбас|биточ|зраз|филе|бедр|грудк|окороч""", I)),
        IngredientSlot("sausages", "Сосиски", "🌭", 0xFFDC2626,
            listOf("сосиски"),
            Regex("""сосиск""", I),
            Regex("""сардел|шпикачк|колбас|ветчин""", I)),
        IngredientSlot("cottage_cheese", "Творог", "🧀", 0xFF0369A1,
            listOf("творог"),
            Regex("""творог""", I),
            Regex("""десерт|взбит|сырник""", I)),
        IngredientSlot("bread", "Хлеб", "🍞", 0xFFB45309,
            listOf("хлеб"),
            Regex("""\bхлеб\b|батон\b""", I),
            Regex("""батончик|лаваш|тортиль|лепёшк|лепешк|хлебц|булочк|роти\b|круассан|пирог|слойк|сушки|баранк|сухар""", I)),
        IngredientSlot("tomato_paste", "Томатная паста", "🥫", 0xFFDC2626,
            listOf("томатная паста"),
            Regex("""томатн\w*\s+паст|паста\s+томатн""", I),
            Regex("""кетчуп|соус|паста\s+для|зубн|макаронн""", I)),
        IngredientSlot("milk", "Молоко", "🥛", 0xFF0284C7,
            listOf("молоко"),
            Regex("""молоко""", I),
            Regex("""сгущ|сух|смесь|детск""", I))
    )
}

// ============================================================
//  Рецепты — 28 рукописных
// ============================================================

private fun buildRecipes(): List<RecipeItem> = listOf(
    RecipeItem(1, "soups", "Супы", "Щи из свежей капусты с курицей", 45, "🍲", 0xFFDC2626,
        ingredients = listOf(
            RecipeIngredientReq("cabbage", 200),
            RecipeIngredientReq("potato", 150),
            RecipeIngredientReq("chicken_fillet", 200),
            RecipeIngredientReq("carrot", 80),
            RecipeIngredientReq("onion", 80),
            RecipeIngredientReq("tomato_paste", 40),
            RecipeIngredientReq("oil", 15),
            RecipeIngredientReq("salt", 5),
            RecipeIngredientReq("pepper", 1),
            RecipeIngredientReq("sour_cream", 30)
        ),
        steps = listOf(
            "Куриное филе залейте 1,5 л холодной воды, доведите до кипения и варите 20 минут, снимая пену.",
            "Картофель нарежьте кубиками, капусту нашинкуйте, морковь и лук — мелким кубиком.",
            "Обжарьте лук с морковью на масле 3 минуты, добавьте томатную пасту и потушите ещё 2 минуты.",
            "В бульон положите картофель, варите 10 минут, затем добавьте капусту и зажарку — ещё 10 минут.",
            "Приправьте солью и перцем. Подавайте со сметаной."
        )),
    RecipeItem(2, "soups", "Супы", "Гороховый суп с сосисками", 60, "🥣", 0xFFCA8A04,
        ingredients = listOf(
            RecipeIngredientReq("peas", 150),
            RecipeIngredientReq("potato", 200),
            RecipeIngredientReq("sausages", 150),
            RecipeIngredientReq("carrot", 70),
            RecipeIngredientReq("onion", 70),
            RecipeIngredientReq("oil", 15),
            RecipeIngredientReq("salt", 5),
            RecipeIngredientReq("pepper", 1)
        ),
        steps = listOf(
            "Горох промойте и замочите на 3–4 часа (или на ночь).",
            "Залейте горох 1,5 л воды, доведите до кипения и варите 30 минут на слабом огне.",
            "Картофель нарежьте кубиками, морковь и лук — мелко. Обжарьте лук с морковью на масле.",
            "Добавьте в суп картофель и зажарку, варите 10 минут.",
            "Сосиски нарежьте кружочками, добавьте в суп, варите 5 минут. Приправьте."
        )),
    RecipeItem(3, "soups", "Супы", "Куриный суп с макаронами", 35, "🍜", 0xFFEA580C,
        ingredients = listOf(
            RecipeIngredientReq("chicken_fillet", 200),
            RecipeIngredientReq("pasta", 80),
            RecipeIngredientReq("potato", 150),
            RecipeIngredientReq("carrot", 70),
            RecipeIngredientReq("onion", 70),
            RecipeIngredientReq("oil", 10),
            RecipeIngredientReq("salt", 5),
            RecipeIngredientReq("pepper", 1)
        ),
        steps = listOf(
            "Куриное филе залейте 1,5 л холодной воды, доведите до кипения и варите 15 минут.",
            "Достаньте филе, нарежьте кусочками, верните в бульон.",
            "Картофель нарежьте кубиками, морковь и лук — мелко, обжарьте на масле 3 минуты.",
            "Положите в бульон картофель, варите 10 минут, затем добавьте зажарку и макароны — ещё 7–8 минут.",
            "Приправьте солью и перцем."
        )),
    RecipeItem(4, "soups", "Супы", "Овощной суп с томатами", 30, "🥕", 0xFF16A34A,
        ingredients = listOf(
            RecipeIngredientReq("potato", 200),
            RecipeIngredientReq("cabbage", 150),
            RecipeIngredientReq("carrot", 70),
            RecipeIngredientReq("onion", 70),
            RecipeIngredientReq("tomato", 150),
            RecipeIngredientReq("oil", 15),
            RecipeIngredientReq("salt", 5),
            RecipeIngredientReq("pepper", 1)
        ),
        steps = listOf(
            "Вскипятите 1,5 л воды, положите нарезанный кубиками картофель и варите 10 минут.",
            "Добавьте нашинкованную капусту и варите ещё 7 минут.",
            "Морковь и лук обжарьте на масле 3 минуты, добавьте нарезанные томаты и тушите 3 минуты.",
            "Переложите зажарку в суп, варите 5 минут. Приправьте солью и перцем."
        )),

    RecipeItem(5, "mains", "Вторые", "Плов с курицей", 40, "🍛", 0xFFD97706,
        ingredients = listOf(
            RecipeIngredientReq("rice", 150),
            RecipeIngredientReq("chicken_fillet", 250),
            RecipeIngredientReq("carrot", 100),
            RecipeIngredientReq("onion", 100),
            RecipeIngredientReq("oil", 25),
            RecipeIngredientReq("salt", 5),
            RecipeIngredientReq("pepper", 2)
        ),
        steps = listOf(
            "Куриное филе нарежьте кубиками 2×2 см, обжарьте на масле до румяности.",
            "Добавьте нарезанный лук и морковь соломкой, жарьте 5 минут.",
            "Всыпьте промытый рис, распределите ровным слоем, залейте 350 мл горячей воды.",
            "Варите на слабом огне под крышкой 20 минут, не перемешивая.",
            "Дайте настояться 10 минут, посолите и поперчите перед подачей."
        )),
    RecipeItem(6, "mains", "Вторые", "Макароны по-флотски", 25, "🍝", 0xFFB91C1C,
        ingredients = listOf(
            RecipeIngredientReq("pasta", 200),
            RecipeIngredientReq("minced_meat", 250),
            RecipeIngredientReq("onion", 100),
            RecipeIngredientReq("oil", 20),
            RecipeIngredientReq("salt", 5),
            RecipeIngredientReq("pepper", 1)
        ),
        steps = listOf(
            "Отварите макароны в подсоленной воде согласно инструкции, слейте воду.",
            "Лук нарежьте мелко, обжарьте на масле до прозрачности.",
            "Добавьте фарш, разбивая комки лопаткой, жарьте 10 минут.",
            "Приправьте солью и перцем, соедините с макаронами и прогрейте 1 минуту."
        )),
    RecipeItem(7, "mains", "Вторые", "Макароны с сыром", 20, "🧀", 0xFFEAB308,
        ingredients = listOf(
            RecipeIngredientReq("pasta", 200),
            RecipeIngredientReq("cheese", 100),
            RecipeIngredientReq("oil", 15),
            RecipeIngredientReq("salt", 5),
            RecipeIngredientReq("pepper", 1)
        ),
        steps = listOf(
            "Отварите макароны в подсоленной воде до готовности, слейте воду, оставив 100 мл отвара.",
            "Верните макароны в кастрюлю, добавьте масло и натёртый сыр.",
            "Перемешайте на слабом огне, доливая отвар до кремовой консистенции.",
            "Поперчите и подавайте сразу."
        )),
    RecipeItem(8, "mains", "Вторые", "Картофельное пюре", 30, "🥔", 0xFFA16207,
        ingredients = listOf(
            RecipeIngredientReq("potato", 500),
            RecipeIngredientReq("milk", 100),
            RecipeIngredientReq("oil", 30),
            RecipeIngredientReq("salt", 5)
        ),
        steps = listOf(
            "Картофель очистите, нарежьте крупными кусками, залейте водой и варите 20 минут до мягкости.",
            "Слейте почти всю воду, растолките картофель в пюре.",
            "Влейте горячее молоко и растопленное масло, посолите и хорошо перемешайте."
        )),
    RecipeItem(9, "mains", "Вторые", "Жареная картошка с луком", 25, "🥘", 0xFF78350F,
        ingredients = listOf(
            RecipeIngredientReq("potato", 500),
            RecipeIngredientReq("onion", 120),
            RecipeIngredientReq("oil", 30),
            RecipeIngredientReq("salt", 5),
            RecipeIngredientReq("pepper", 1)
        ),
        steps = listOf(
            "Картофель нарежьте соломкой, обсушите бумажным полотенцем.",
            "Разогрейте масло на сковороде, выложите картофель ровным слоем.",
            "Жарьте на сильном огне 10 минут, периодически переворачивая.",
            "Добавьте нарезанный лук, жарьте ещё 7 минут. Посолите и поперчите."
        )),
    RecipeItem(10, "mains", "Вторые", "Тушёная капуста с сосисками", 35, "🥬", 0xFF16A34A,
        ingredients = listOf(
            RecipeIngredientReq("cabbage", 400),
            RecipeIngredientReq("sausages", 200),
            RecipeIngredientReq("onion", 100),
            RecipeIngredientReq("tomato_paste", 50),
            RecipeIngredientReq("oil", 20),
            RecipeIngredientReq("salt", 5),
            RecipeIngredientReq("pepper", 1)
        ),
        steps = listOf(
            "Капусту нашинкуйте, лук нарежьте полукольцами.",
            "Обжарьте лук на масле до золотистости, добавьте капусту и тушите 15 минут.",
            "Разведите томатную пасту в 100 мл воды, влейте к капусте.",
            "Сосиски нарежьте кружочками, добавьте в сковороду, тушите ещё 10 минут. Приправьте."
        )),
    RecipeItem(11, "mains", "Вторые", "Гречка с курицей", 35, "🍲", 0xFF92400E,
        ingredients = listOf(
            RecipeIngredientReq("buckwheat", 150),
            RecipeIngredientReq("chicken_thigh", 250),
            RecipeIngredientReq("onion", 100),
            RecipeIngredientReq("carrot", 80),
            RecipeIngredientReq("oil", 20),
            RecipeIngredientReq("salt", 5),
            RecipeIngredientReq("pepper", 1)
        ),
        steps = listOf(
            "Куриное бедро нарежьте кусочками, обжарьте на масле до румяности.",
            "Добавьте нарезанные лук и морковь, жарьте 5 минут.",
            "Всыпьте промытую гречку, залейте 300 мл горячей воды.",
            "Варите под крышкой на слабом огне 20 минут. Посолите и поперчите."
        )),
    RecipeItem(12, "mains", "Вторые", "Рис с овощами", 30, "🥘", 0xFF65A30D,
        ingredients = listOf(
            RecipeIngredientReq("rice", 150),
            RecipeIngredientReq("carrot", 100),
            RecipeIngredientReq("onion", 100),
            RecipeIngredientReq("tomato", 150),
            RecipeIngredientReq("oil", 20),
            RecipeIngredientReq("salt", 5),
            RecipeIngredientReq("pepper", 1)
        ),
        steps = listOf(
            "Рис промойте, залейте 300 мл воды, доведите до кипения и варите 15 минут под крышкой.",
            "Морковь и лук нарежьте мелким кубиком, обжарьте на масле 5 минут.",
            "Добавьте нарезанные томаты, тушите 5 минут до мягкости.",
            "Соедините рис с овощами, прогрейте 2 минуты, приправьте."
        )),
    RecipeItem(13, "mains", "Вторые", "Куриные котлеты", 30, "🍖", 0xFFB91C1C,
        ingredients = listOf(
            RecipeIngredientReq("minced_meat", 400),
            RecipeIngredientReq("eggs", 55),
            RecipeIngredientReq("bread", 60),
            RecipeIngredientReq("onion", 100),
            RecipeIngredientReq("oil", 25),
            RecipeIngredientReq("salt", 5),
            RecipeIngredientReq("pepper", 1)
        ),
        steps = listOf(
            "Хлеб замочите в 50 мл воды на 5 минут, отожмите.",
            "Соедините фарш, яйцо, хлеб и мелко нарезанный лук, посолите и поперчите.",
            "Хорошо вымешайте фарш и сформируйте котлеты.",
            "Обжарьте на масле по 4 минуты с каждой стороны до румяной корочки."
        )),
    RecipeItem(14, "mains", "Вторые", "Овощное рагу", 40, "🥬", 0xFF15803D,
        ingredients = listOf(
            RecipeIngredientReq("potato", 300),
            RecipeIngredientReq("cabbage", 200),
            RecipeIngredientReq("carrot", 100),
            RecipeIngredientReq("onion", 100),
            RecipeIngredientReq("tomato", 200),
            RecipeIngredientReq("oil", 25),
            RecipeIngredientReq("salt", 5),
            RecipeIngredientReq("pepper", 1)
        ),
        steps = listOf(
            "Картофель нарежьте кубиками, капусту нашинкуйте, морковь и лук — кубиком.",
            "Обжарьте лук с морковью на масле 3 минуты, добавьте картофель и жарьте 5 минут.",
            "Добавьте капусту и нарезанные томаты, влейте 150 мл воды.",
            "Тушите под крышкой на слабом огне 25 минут. Приправьте."
        )),

    RecipeItem(15, "breakfast", "Завтраки", "Овсянка на молоке", 15, "🥣", 0xFF65A30D,
        ingredients = listOf(
            RecipeIngredientReq("oats", 60),
            RecipeIngredientReq("milk", 250),
            RecipeIngredientReq("oil", 10),
            RecipeIngredientReq("salt", 2)
        ),
        steps = listOf(
            "Доведите молоко до кипения в кастрюле.",
            "Всыпьте овсяные хлопья, варите 5–7 минут, помешивая.",
            "Добавьте масло и щепотку соли, дайте постоять 2 минуты под крышкой."
        )),
    RecipeItem(16, "breakfast", "Завтраки", "Овсянка с творогом", 10, "🍨", 0xFF0369A1,
        ingredients = listOf(
            RecipeIngredientReq("oats", 60),
            RecipeIngredientReq("milk", 200),
            RecipeIngredientReq("cottage_cheese", 100),
            RecipeIngredientReq("sour_cream", 50)
        ),
        steps = listOf(
            "Залейте овсяные хлопья горячим молоком, накройте крышкой на 5 минут.",
            "Добавьте творог и сметану, тщательно перемешайте.",
            "Подавайте сразу, пока тепло."
        )),
    RecipeItem(17, "breakfast", "Завтраки", "Яичница с помидорами", 10, "🍳", 0xFFEAB308,
        ingredients = listOf(
            RecipeIngredientReq("eggs", 110),
            RecipeIngredientReq("tomato", 150),
            RecipeIngredientReq("oil", 15),
            RecipeIngredientReq("salt", 4),
            RecipeIngredientReq("pepper", 1)
        ),
        steps = listOf(
            "Томаты нарежьте тонкими половинками кружочков.",
            "Обжарьте томаты на масле 2 минуты с двух сторон.",
            "Вбейте яйца, посолите и поперчите, жарьте под крышкой 4 минуты до схватывания белка."
        )),
    RecipeItem(18, "breakfast", "Завтраки", "Омлет с сыром", 10, "🍳", 0xFFCA8A04,
        ingredients = listOf(
            RecipeIngredientReq("eggs", 165),
            RecipeIngredientReq("milk", 50),
            RecipeIngredientReq("cheese", 60),
            RecipeIngredientReq("oil", 15),
            RecipeIngredientReq("salt", 4)
        ),
        steps = listOf(
            "Взбейте яйца с молоком и солью до однородности.",
            "Разогрейте сковороду с маслом, вылейте смесь.",
            "Посыпьте натёртым сыром, накройте крышкой, готовьте 4–5 минут на среднем огне."
        )),
    RecipeItem(19, "breakfast", "Завтраки", "Бутерброд с сыром", 5, "🥪", 0xFFD97706,
        ingredients = listOf(
            RecipeIngredientReq("bread", 100),
            RecipeIngredientReq("cheese", 60),
            RecipeIngredientReq("oil", 15)
        ),
        steps = listOf(
            "Хлеб нарежьте ломтиками толщиной 1 см.",
            "Смажьте каждый ломтик маслом, сверху выложите тонкий ломтик сыра."
        )),
    RecipeItem(20, "breakfast", "Завтраки", "Горячий бутерброд с томатами", 10, "🥖", 0xFFB45309,
        ingredients = listOf(
            RecipeIngredientReq("bread", 100),
            RecipeIngredientReq("cheese", 80),
            RecipeIngredientReq("tomato", 100),
            RecipeIngredientReq("oil", 10)
        ),
        steps = listOf(
            "Ломтики хлеба слегка подсушите в тостере или на сухой сковороде.",
            "Выложите кружок томата, затем ломтик сыра.",
            "Прогрейте под крышкой на сковороде 3–4 минуты, пока сыр не расплавится."
        )),
    RecipeItem(21, "breakfast", "Завтраки", "Творог со сметаной", 5, "🧀", 0xFF0369A1,
        ingredients = listOf(
            RecipeIngredientReq("cottage_cheese", 200),
            RecipeIngredientReq("sour_cream", 60)
        ),
        steps = listOf(
            "Переложите творог в миску и разомните вилкой.",
            "Добавьте сметану и перемешайте до однородности."
        )),
    RecipeItem(22, "breakfast", "Завтраки", "Яичница с сосисками", 12, "🌭", 0xFFDC2626,
        ingredients = listOf(
            RecipeIngredientReq("eggs", 110),
            RecipeIngredientReq("sausages", 150),
            RecipeIngredientReq("oil", 15),
            RecipeIngredientReq("salt", 4),
            RecipeIngredientReq("pepper", 1)
        ),
        steps = listOf(
            "Сосиски нарежьте кружочками и обжарьте на масле 3 минуты.",
            "Вбейте яйца прямо к сосискам, посолите и поперчите.",
            "Жарьте под крышкой 4 минуты до готовности белка."
        )),

    RecipeItem(23, "salads", "Салаты", "Салат из огурцов и помидоров", 10, "🥗", 0xFF15803D,
        ingredients = listOf(
            RecipeIngredientReq("cucumber", 200),
            RecipeIngredientReq("tomato", 200),
            RecipeIngredientReq("onion", 50),
            RecipeIngredientReq("oil", 20),
            RecipeIngredientReq("salt", 4),
            RecipeIngredientReq("pepper", 1)
        ),
        steps = listOf(
            "Огурцы и томаты нарежьте полукольцами, лук — тонкими полукольцами.",
            "Соедините в салатнике, посолите и поперчите.",
            "Заправьте маслом и аккуратно перемешайте."
        )),
    RecipeItem(24, "salads", "Салаты", "Салат из капусты с морковью", 10, "🥬", 0xFF16A34A,
        ingredients = listOf(
            RecipeIngredientReq("cabbage", 250),
            RecipeIngredientReq("carrot", 100),
            RecipeIngredientReq("oil", 25),
            RecipeIngredientReq("salt", 4)
        ),
        steps = listOf(
            "Капусту тонко нашинкуйте, морковь натрите на крупной тёрке.",
            "Перетрите капусту с солью руками до мягкости.",
            "Заправьте маслом, перемешайте и дайте постоять 10 минут."
        )),
    RecipeItem(25, "salads", "Салаты", "Салат с яйцом и огурцом", 12, "🥚", 0xFFD97706,
        ingredients = listOf(
            RecipeIngredientReq("eggs", 110),
            RecipeIngredientReq("cucumber", 200),
            RecipeIngredientReq("onion", 50),
            RecipeIngredientReq("sour_cream", 60),
            RecipeIngredientReq("salt", 4),
            RecipeIngredientReq("pepper", 1)
        ),
        steps = listOf(
            "Яйца сварите вкрутую (8 минут), остудите и нарежьте кубиками.",
            "Огурцы нарежьте соломкой, лук — тонкими полукольцами.",
            "Соедините, посолите, поперчите и заправьте сметаной."
        )),

    RecipeItem(26, "sides", "Гарниры", "Отварной рис", 20, "🍚", 0xFFD97706,
        ingredients = listOf(
            RecipeIngredientReq("rice", 150),
            RecipeIngredientReq("oil", 15),
            RecipeIngredientReq("salt", 5)
        ),
        steps = listOf(
            "Промойте рис до прозрачной воды.",
            "Залейте 300 мл воды, доведите до кипения, посолите.",
            "Варите под крышкой на слабом огне 15 минут. Добавьте масло и дайте постоять 5 минут."
        )),
    RecipeItem(27, "sides", "Гарниры", "Отварная гречка", 25, "🤎", 0xFF78350F,
        ingredients = listOf(
            RecipeIngredientReq("buckwheat", 150),
            RecipeIngredientReq("oil", 15),
            RecipeIngredientReq("salt", 5)
        ),
        steps = listOf(
            "Переберите и промойте гречку.",
            "Залейте 300 мл воды, доведите до кипения, посолите.",
            "Варите под крышкой на слабом огне 15–20 минут до впитывания воды.",
            "Добавьте масло, перемешайте и дайте постоять 5 минут."
        )),
    RecipeItem(28, "sides", "Гарниры", "Отварные макароны", 15, "🍝", 0xFFEA580C,
        ingredients = listOf(
            RecipeIngredientReq("pasta", 150),
            RecipeIngredientReq("oil", 15),
            RecipeIngredientReq("salt", 5)
        ),
        steps = listOf(
            "Вскипятите 1,5 л воды, посолите.",
            "Всыпьте макароны и варите согласно инструкции на упаковке.",
            "Слейте воду, добавьте масло и перемешайте."
        ))
)

// ============================================================
//  Магазины — ровно два адреса
// ============================================================

private fun buildPresetMagnitStores(): List<MagnitStore> = listOf(
    MagnitStore(
        id = "m_taganrog_dzerzhinskogo_1",
        title = "Магнит",
        format = "Магнит Экспресс",
        city = "Ростовская обл., г. Таганрог",
        address = "ул. Дзержинского, д. 1",
        shopCode = "840260",
        storeType = "express",
        storeTypeCode = "MM",
        catalogType = "3",
        latitude = 47.221754,
        longitude = 38.916181
    ),
    MagnitStore(
        id = "m_zelenograd_k2019",
        title = "Магнит",
        format = "Магнит Экспресс",
        city = "Москва, г. Зеленоград",
        address = "к. 2019",
        shopCode = "517019",
        storeType = "express",
        storeTypeCode = "MM",
        catalogType = "3",
        latitude = 55.97075,
        longitude = 37.166388
    )
)

// ============================================================
//  Куки магазина для WebView
// ============================================================

private fun applyStoreCookies(store: MagnitStore) {
    if (store.shopCode.isBlank()) return
    val cm = CookieManager.getInstance()
    cm.setAcceptCookie(true)

    val encodedShopCode = try {
        URLEncoder.encode("\"${store.shopCode}\"", "UTF-8")
    } catch (_: Exception) {
        "%22${store.shopCode}%22"
    }
    cm.setCookie("https://magnit.ru", "shopCode=$encodedShopCode")
    cm.setCookie("https://magnit.ru", "x_shop_type=${store.storeTypeCode}")
    cm.setCookie("https://magnit.ru", "nmg_dt=DELIVERY_TYPE_PICKUP")
    cm.setCookie("https://magnit.ru", "nmg_sp=Y")

    val pickupsJson = buildString {
        append("{\"")
        append(store.storeType)
        append("\":{\"storeCode\":\"")
        append(store.shopCode)
        append("\",\"storeType\":\"")
        append(store.storeType)
        append("\",\"service\":\"")
        append(store.storeType)
        append("\",\"type\":\"")
        append(store.storeTypeCode)
        append("\",\"coordinates\":{\"latitude\":")
        append(store.latitude)
        append(",\"longitude\":")
        append(store.longitude)
        append("},\"catalogType\":\"")
        append(store.catalogType)
        append("\"}}}")
    }
    val encodedPickups = try {
        URLEncoder.encode(pickupsJson, "UTF-8")
    } catch (_: Exception) {
        pickupsJson
    }
    cm.setCookie("https://magnit.ru", "mg_search_pickups=$encodedPickups")
    cm.flush()
}

// ============================================================
//  Расчёт
// ============================================================

private data class LineCostResult(
    val buyUnitsCount: Int,
    val purchasedWeightGrams: Int,
    val lineCheckTotalRub: Double,
    val lineOldCheckTotalRub: Double?,
    val linePortionTotalRub: Double,
    val summaryQuantityLabel: String,
    val recipeAmountLabel: String
)

private fun calculateLineCost(variant: SlotVariant, neededGrams: Int): LineCostResult? {
    if (neededGrams <= 0) return null

    if (variant.isPieceCounted) {
        val piecesInPack = variant.pieces!!
        val piecesNeeded = max(1, ceil(neededGrams / 55.0).toInt())
        val packs = max(1, ceil(piecesNeeded.toDouble() / piecesInPack).toInt())
        val checkCost = packs * variant.price
        val oldCheckCost = variant.oldPrice?.let { it * packs }
        val portionCost = (piecesNeeded.toDouble() / piecesInPack) * variant.price
        return LineCostResult(
            buyUnitsCount = packs,
            purchasedWeightGrams = piecesNeeded * 55,
            lineCheckTotalRub = checkCost,
            lineOldCheckTotalRub = oldCheckCost,
            linePortionTotalRub = portionCost,
            summaryQuantityLabel = "$packs уп.",
            recipeAmountLabel = "$piecesNeeded шт."
        )
    }

    if (variant.isWeighted) {
        val step = 50
        val minPurchase = 150
        val purchasedG = max(minPurchase, ceil(neededGrams / step.toDouble()).toInt() * step)

        val perKg: Double = when {
            variant.pricePerKg != null && variant.pricePerKg > 0 -> variant.pricePerKg
            variant.weight != null && variant.weight > 0 -> {
                val kg = when (variant.unit) {
                    "кг", "л" -> variant.weight
                    else -> variant.weight / 1000.0
                }
                if (kg > 0) variant.price / kg else variant.price
            }
            else -> variant.price
        }

        val oldPerKg: Double? = variant.oldPrice?.let { oldP ->
            when {
                variant.weight != null && variant.weight > 0 -> {
                    val kg = when (variant.unit) {
                        "кг", "л" -> variant.weight
                        else -> variant.weight / 1000.0
                    }
                    if (kg > 0) oldP / kg else oldP
                }
                else -> oldP
            }
        }

        val checkCost = ((purchasedG / 1000.0) * perKg * 10).roundToInt() / 10.0
        val oldCheckCost = oldPerKg?.let { ((purchasedG / 1000.0) * it * 10).roundToInt() / 10.0 }
        val portionCost = ((neededGrams / 1000.0) * perKg * 10).roundToInt() / 10.0

        return LineCostResult(
            buyUnitsCount = 1,
            purchasedWeightGrams = purchasedG,
            lineCheckTotalRub = checkCost,
            lineOldCheckTotalRub = oldCheckCost,
            linePortionTotalRub = portionCost,
            summaryQuantityLabel = formatGrams(purchasedG),
            recipeAmountLabel = formatGrams(neededGrams)
        )
    }

    if (variant.weight != null && variant.weight > 0) {
        val weightG: Int = when (variant.unit) {
            "кг" -> (variant.weight * 1000).toInt()
            else -> variant.weight.toInt()
        }
        if (weightG <= 0) return null
        val packs = max(1, ceil(neededGrams.toDouble() / weightG).toInt())
        val checkCost = packs * variant.price
        val oldCheckCost = variant.oldPrice?.let { it * packs }
        val portionCost = ((neededGrams.toDouble() / weightG) * variant.price * 10).roundToInt() / 10.0
        return LineCostResult(
            buyUnitsCount = packs,
            purchasedWeightGrams = packs * weightG,
            lineCheckTotalRub = checkCost,
            lineOldCheckTotalRub = oldCheckCost,
            linePortionTotalRub = portionCost,
            summaryQuantityLabel = "$packs уп.",
            recipeAmountLabel = formatGrams(neededGrams)
        )
    }

    return LineCostResult(
        buyUnitsCount = 1,
        purchasedWeightGrams = neededGrams,
        lineCheckTotalRub = variant.price,
        lineOldCheckTotalRub = variant.oldPrice,
        linePortionTotalRub = variant.price,
        summaryQuantityLabel = "1 уп.",
        recipeAmountLabel = formatGrams(neededGrams)
    )
}

private fun calculateRecipeOption(
    recipe: RecipeItem,
    multiplier: Int,
    slotsBySlotId: Map<String, IngredientSlot>,
    variantsBySlot: Map<String, List<SlotVariant>>,
    selectedTitleBySlot: Map<String, String>,
    budgetRub: Double
): CalculatedDishOption? {
    val lineItems = mutableListOf<CalculatedLineItem>()
    var totalCheck = 0.0
    var totalPortion = 0.0

    for (req in recipe.ingredients) {
        val slot = slotsBySlotId[req.slotId] ?: return null
        val variants = variantsBySlot[req.slotId] ?: return null
        if (variants.isEmpty()) return null

        val selectedTitle = selectedTitleBySlot[req.slotId]
        val variant = variants.firstOrNull { it.title == selectedTitle } ?: variants.first()

        val neededGrams = max(1, req.gramsPerServing * multiplier)
        val cost = calculateLineCost(variant, neededGrams) ?: return null

        totalCheck += cost.lineCheckTotalRub
        totalPortion += cost.linePortionTotalRub

        lineItems.add(CalculatedLineItem(
            slot = slot,
            variant = variant,
            neededGrams = neededGrams,
            recipeAmountLabel = cost.recipeAmountLabel,
            buyUnitsCount = cost.buyUnitsCount,
            purchasedWeightGrams = cost.purchasedWeightGrams,
            summaryQuantityLabel = cost.summaryQuantityLabel,
            unitPriceRub = variant.price,
            lineCheckTotalRub = cost.lineCheckTotalRub,
            lineOldCheckTotalRub = cost.lineOldCheckTotalRub,
            linePortionTotalRub = cost.linePortionTotalRub
        ))
    }

    if (lineItems.isEmpty() || totalCheck > budgetRub + 0.01) return null

    return CalculatedDishOption(
        recipe = recipe,
        multiplier = multiplier,
        totalCheckRub = totalCheck,
        totalPortionRub = totalPortion,
        pricePerServingRub = totalPortion / max(1, multiplier),
        items = lineItems
    )
}

// ============================================================
//  UI
// ============================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuslikChefApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("suslik_chef_prefs", Context.MODE_PRIVATE) }
    val avatarBitmap = remember { loadAppAvatarBitmap(context) }

    val slots = remember { buildIngredientSlots() }
    val slotsBySlotId = remember(slots) { slots.associateBy { it.slotId } }
    val recipes = remember { buildRecipes() }
    val stores = remember { buildPresetMagnitStores() }

    var selectedStoreId by remember {
        mutableStateOf(prefs.getString("selected_store_id", stores.first().id) ?: stores.first().id)
    }
    val selectedStore = remember(selectedStoreId, stores) {
        stores.firstOrNull { it.id == selectedStoreId } ?: stores.first()
    }

    val variantsBySlot = remember { mutableStateMapOf<String, List<SlotVariant>>() }
    val selectedTitleBySlot = remember { mutableStateMapOf<String, String>() }

    var lastSyncLabel by remember {
        mutableStateOf(prefs.getString("last_sync_${selectedStore.id}", "Цены не загружены")
            ?: "Цены не загружены")
    }
    var syncStatus by remember { mutableStateOf(SyncStatus.IDLE) }
    var syncProgress by remember { mutableStateOf(0) }
    var syncProgressLabel by remember { mutableStateOf("") }
    var syncTriggerNonce by remember { mutableStateOf(0) }
    var showLogDialog by remember { mutableStateOf(false) }

    var budgetInput by remember { mutableStateOf(prefs.getString("last_budget", "1500") ?: "1500") }
    var servingsMode by remember { mutableStateOf(prefs.getInt("last_servings_mode", 1).coerceIn(1, 3)) }
    var sortOrder by remember { mutableStateOf(DishSortOrder.DEFAULT_ORDER) }
    var searchQuery by remember { mutableStateOf("") }

    var activeCategoryKey by remember { mutableStateOf<String?>(null) }
    var activeRecipeId by remember { mutableStateOf<Int?>(null) }
    var showStoreDialog by remember { mutableStateOf(false) }
    var variantPickerSlot by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedStore.id) {
        variantsBySlot.clear()
        selectedTitleBySlot.clear()
        slots.forEach { slot ->
            val vs = variantsFromJson(prefs.getString(variantsKey(selectedStore.id, slot.slotId), null))
            variantsBySlot[slot.slotId] = vs
            prefs.getString(selectedTitleKey(selectedStore.id, slot.slotId), null)?.let {
                selectedTitleBySlot[slot.slotId] = it
            }
        }
        lastSyncLabel = prefs.getString("last_sync_${selectedStore.id}", "Цены не загружены")
            ?: "Цены не загружены"
    }

    val budgetRub = budgetInput.replace(',', '.').trim().toDoubleOrNull() ?: 0.0
    val normalizedQuery = searchQuery.trim().lowercase(Locale.getDefault())
    val effectiveMultiplier = modeMultiplier(servingsMode)
    val hasAnyPrices = variantsBySlot.values.any { it.isNotEmpty() }

    val categorySummaries = remember(
        budgetRub, servingsMode, effectiveMultiplier, sortOrder, normalizedQuery,
        variantsBySlot.toMap(), selectedTitleBySlot.toMap()
    ) {
        if (budgetRub <= 0.0) {
            emptyList()
        } else {
            val matching = recipes.asSequence()
                .filter { r ->
                    if (normalizedQuery.isEmpty()) true
                    else r.title.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                        r.categoryTitle.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                        r.ingredients.any { req ->
                            slotsBySlotId[req.slotId]?.displayName
                                ?.lowercase(Locale.getDefault())
                                ?.contains(normalizedQuery) == true
                        }
                }
                .mapNotNull { r ->
                    calculateRecipeOption(
                        recipe = r,
                        multiplier = effectiveMultiplier,
                        slotsBySlotId = slotsBySlotId,
                        variantsBySlot = variantsBySlot,
                        selectedTitleBySlot = selectedTitleBySlot,
                        budgetRub = budgetRub
                    )
                }
                .toList()

            matching.groupBy { it.recipe.categoryKey }.map { (catKey, opts) ->
                val sorted = when (sortOrder) {
                    DishSortOrder.EXPENSIVE_FIRST -> opts.sortedByDescending { it.totalCheckRub }
                    DishSortOrder.CHEAP_FIRST -> opts.sortedBy { it.totalCheckRub }
                    DishSortOrder.DEFAULT_ORDER -> opts.sortedBy { it.recipe.id }
                }
                val rep = sorted.first().recipe
                CategorySummary(
                    categoryKey = catKey,
                    categoryTitle = rep.categoryTitle,
                    emoji = rep.emoji,
                    accentHex = rep.accentHex,
                    recipes = sorted,
                    minCheckRub = opts.minOf { it.totalCheckRub },
                    maxCheckRub = opts.maxOf { it.totalCheckRub }
                )
            }.let { list ->
                when (sortOrder) {
                    DishSortOrder.EXPENSIVE_FIRST -> list.sortedByDescending { it.recipes.first().totalCheckRub }
                    DishSortOrder.CHEAP_FIRST -> list.sortedBy { it.recipes.first().totalCheckRub }
                    DishSortOrder.DEFAULT_ORDER -> list.sortedBy { it.recipes.first().recipe.id }
                }
            }
        }
    }

    val activeCategory = remember(activeCategoryKey, categorySummaries) {
        categorySummaries.firstOrNull { it.categoryKey == activeCategoryKey }
    }
    val activeRecipe = remember(activeRecipeId, recipes) {
        recipes.firstOrNull { it.id == activeRecipeId }
    }

    BackgroundMagnitPriceSyncer(
        store = selectedStore,
        slots = slots,
        triggerNonce = syncTriggerNonce,
        onStatusChanged = { status, label ->
            syncStatus = status
            if (status == SyncStatus.SYNCING) {
                syncProgress = 0
                syncProgressLabel = ""
            }
            if (label != null) {
                lastSyncLabel = label
                prefs.edit().putString("last_sync_${selectedStore.id}", label).apply()
            }
        },
        onProgress = { pct, lbl ->
            syncProgress = pct.coerceIn(0, 100)
            syncProgressLabel = lbl
        },
        onDataParsed = { parsedMap ->
            var updatedTotal = 0
            val editor = prefs.edit()
            parsedMap.forEach { (slotId, variants) ->
                if (variants.isNotEmpty()) {
                    variantsBySlot[slotId] = variants
                    editor.putString(variantsKey(selectedStore.id, slotId), variantsToJson(variants))
                    updatedTotal += variants.size
                }
            }
            val nowStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            val updatedLabel = if (updatedTotal > 0) {
                "Цены от $nowStr • вариантов: $updatedTotal"
            } else {
                "Цены не загружены"
            }
            editor.putString("last_sync_${selectedStore.id}", updatedLabel)
            lastSyncLabel = updatedLabel
            editor.apply()
            appendSyncLog(context, "Итог: вариантов=$updatedTotal")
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        SuslikChefAvatarBadge(avatarBitmap = avatarBitmap, sizeDp = 42)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Суслик шеф",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Рецепты • ${recipes.size} блюд",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showLogDialog = true }) {
                            Icon(Icons.Default.Description, "Лог", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { syncTriggerNonce++ }) {
                            Icon(Icons.Default.Refresh, "Обновить цены", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().clickable { showStoreDialog = true }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Home, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "${selectedStore.title} (${selectedStore.format})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${selectedStore.city}, ${selectedStore.address}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = "Сменить",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium, softWrap = false, maxLines = 1
                        )
                    }
                }

                if (syncStatus == SyncStatus.SYNCING) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (syncProgress / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Загрузка цен: $syncProgress%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (syncProgressLabel.isNotEmpty()) {
                            Text(
                                text = syncProgressLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f).padding(start = 8.dp)
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lastSyncLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Открыть лог",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { showLogDialog = true }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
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
                                modifier = Modifier.width(136.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(listOf("500", "800", "1500", "5000")) { preset ->
                                FilterChip(
                                    selected = budgetInput == preset,
                                    onClick = {
                                        budgetInput = preset
                                        prefs.edit().putString("last_budget", preset).apply()
                                    },
                                    label = { Text("$preset ₽", softWrap = false, maxLines = 1) },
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
                            text = "Объём готовки: ${modeLabel(servingsMode)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(listOf(1, 2, 3)) { mode ->
                                FilterChip(
                                    selected = servingsMode == mode,
                                    onClick = {
                                        servingsMode = mode
                                        prefs.edit().putInt("last_servings_mode", mode).apply()
                                    },
                                    label = { Text(modeLabel(mode), softWrap = false, maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (!hasAnyPrices && syncStatus != SyncStatus.SYNCING) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "💰 Цены с magnit.ru ещё не загружены",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (syncStatus == SyncStatus.OFFLINE_FALLBACK) {
                                    "Не удалось загрузить цены. Проверьте интернет и попробуйте снова."
                                } else {
                                    "Мы не показываем приблизительные цены — только реальные товары с сайта. Нажмите кнопку ниже — загрузим актуальные цены для выбранного магазина."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { syncTriggerNonce++ },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) { Text("Загрузить цены сейчас") }
                        }
                    }
                }
            }

            if (hasAnyPrices && syncStatus == SyncStatus.OFFLINE_FALLBACK) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "⚠️ Не удалось обновить. Показаны последние сохранённые цены.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(onClick = { syncTriggerNonce++ }) { Text("Повторить") }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    placeholder = { Text("Поиск: борщ, плов, овсянка, котлеты...") },
                    leadingIcon = { Icon(Icons.Default.Search, "Поиск") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, "Очистить")
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(DishSortOrder.entries) { order ->
                        FilterChip(
                            selected = sortOrder == order,
                            onClick = { sortOrder = order },
                            label = { Text(order.label, softWrap = false, maxLines = 1) },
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
                        text = if (categorySummaries.isEmpty()) "Подходящих блюд пока нет"
                        else "Разделы (${categorySummaries.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Бюджет: ${formatRub(budgetRub)} ₽",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        softWrap = false, maxLines = 1
                    )
                }
            }

            if (categorySummaries.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = when {
                                    !hasAnyPrices -> "Цены ещё не загружены — расчёт блюд недоступен."
                                    normalizedQuery.isNotEmpty() -> "По запросу «$searchQuery» ничего не найдено."
                                    else -> "В бюджет ничего не укладывается. Попробуйте увеличить бюджет или выбрать «Кастрюля»."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Можно изменить объём готовки или увеличить бюджет.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(categorySummaries, key = { it.categoryKey }) { cat ->
                    CategoryCard(summary = cat, onClick = { activeCategoryKey = cat.categoryKey })
                }
            }
        }
    }

    if (showLogDialog) {
        val logText = remember(showLogDialog, lastSyncLabel) { readSyncLog(context) }
        val logFilePath = remember { File(context.filesDir, "magnit_sync_log.txt").absolutePath }
        AlertDialog(
            onDismissRequest = { showLogDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Лог цен", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth().height(340.dp).verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Файл: $logFilePath",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = logText,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { clearSyncLog(context); showLogDialog = false }) { Text("Очистить") }
            },
            dismissButton = {
                TextButton(onClick = { showLogDialog = false }) { Text("Закрыть") }
            }
        )
    }

    activeCategory?.let { cat ->
        AlertDialog(
            onDismissRequest = { activeCategoryKey = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "${cat.emoji} ${cat.categoryTitle} (${cat.recipes.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(cat.recipes, key = { it.recipe.id }) { opt ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth().clickable {
                                activeCategoryKey = null
                                activeRecipeId = opt.recipe.id
                            }
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                Text(
                                    text = opt.recipe.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2, overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "~${opt.recipe.cookMinutes} мин • ${formatRub(opt.pricePerServingRub)} ₽/порция",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${formatRub(opt.totalCheckRub)} ₽",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        softWrap = false, maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { activeCategoryKey = null }) { Text("Закрыть") } }
        )
    }

    activeRecipe?.let { recipe ->
        FullScreenRecipe(
            recipe = recipe,
            servingsMode = servingsMode,
            multiplier = effectiveMultiplier,
            budgetRub = budgetRub,
            slotsBySlotId = slotsBySlotId,
            variantsBySlot = variantsBySlot,
            selectedTitleBySlot = selectedTitleBySlot,
            onClose = { activeRecipeId = null },
            onSelectVariantForSlot = { slotId -> variantPickerSlot = slotId },
            onOpenOnMagnitSite = { variant -> openMagnitProductInBrowser(context, variant) }
        )
    }

    variantPickerSlot?.let { slotId ->
        val slot = slotsBySlotId[slotId]
        val variants = variantsBySlot[slotId] ?: emptyList()
        val currentTitle = selectedTitleBySlot[slotId]

        AlertDialog(
            onDismissRequest = { variantPickerSlot = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "${slot?.displayName ?: "Товар"} (${variants.size} вариантов)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                if (variants.isEmpty()) {
                    Text("По этому слоту цены не загружены. Нажмите «Обновить» в шапке.")
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(variants, key = { it.title }) { v ->
                            val isChosen = v.title == currentTitle
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isChosen) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (isChosen) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    selectedTitleBySlot[slotId] = v.title
                                    prefs.edit().putString(selectedTitleKey(selectedStore.id, slotId), v.title).apply()
                                    variantPickerSlot = null
                                }
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                    Text(
                                        text = v.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val details = buildString {
                                            v.effectivePricePerKg()?.let { append("${formatRub(it)} ₽/кг") }
                                            if (v.isPieceCounted) {
                                                if (isNotEmpty()) append(" • ")
                                                append("${v.pieces} шт")
                                            }
                                            v.rating?.let {
                                                if (isNotEmpty()) append(" • ")
                                                append("★ $it")
                                            }
                                        }
                                        Text(
                                            text = details,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "${formatRub(v.price)} ₽",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                softWrap = false, maxLines = 1
                                            )
                                            v.discountPercent?.let { d ->
                                                Text(
                                                    text = "-$d%",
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
                    }
                }
            },
            confirmButton = { TextButton(onClick = { variantPickerSlot = null }) { Text("Закрыть") } }
        )
    }

    if (showStoreDialog) {
        StorePickerDialog(
            stores = stores,
            selectedStoreId = selectedStore.id,
            onDismiss = { showStoreDialog = false },
            onSelectStore = { store ->
                selectedStoreId = store.id
                prefs.edit().putString("selected_store_id", store.id).apply()
                showStoreDialog = false
                syncTriggerNonce++
            }
        )
    }
}

@Composable
private fun SuslikChefAvatarBadge(avatarBitmap: ImageBitmap?, sizeDp: Int) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        modifier = Modifier.size(sizeDp.dp)
    ) {
        if (avatarBitmap != null) {
            Image(avatarBitmap, "Суслик шеф", contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize())
        } else {
            Box(contentAlignment = Alignment.Center) {
                Text("👨‍🍳", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun CategoryCard(summary: CategorySummary, onClick: () -> Unit) {
    val accent = Color(summary.accentHex)
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accent.copy(alpha = 0.20f),
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(summary.emoji, style = MaterialTheme.typography.headlineSmall)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.categoryTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Рецептов: ${summary.recipes.size}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Цена чека:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = formatPriceRange(summary.minCheckRub, summary.maxCheckRub),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        softWrap = false, maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun FullScreenRecipe(
    recipe: RecipeItem,
    servingsMode: Int,
    multiplier: Int,
    budgetRub: Double,
    slotsBySlotId: Map<String, IngredientSlot>,
    variantsBySlot: Map<String, List<SlotVariant>>,
    selectedTitleBySlot: Map<String, String>,
    onClose: () -> Unit,
    onSelectVariantForSlot: (String) -> Unit,
    onOpenOnMagnitSite: (SlotVariant) -> Unit
) {
    val removedSlots = remember { mutableStateListOf<String>() }
    val activeIngredients = remember(recipe.ingredients, removedSlots.toList()) {
        recipe.ingredients.filterNot { removedSlots.contains(it.slotId) }
    }
    val liveOption = remember(
        recipe, servingsMode, multiplier, budgetRub,
        variantsBySlot.toMap(), selectedTitleBySlot.toMap(), activeIngredients
    ) {
        calculateRecipeOption(
            recipe = recipe.copy(ingredients = activeIngredients),
            multiplier = multiplier,
            slotsBySlotId = slotsBySlotId,
            variantsBySlot = variantsBySlot,
            selectedTitleBySlot = selectedTitleBySlot,
            budgetRub = max(budgetRub, 999999.0)
        )
    }

    val items = liveOption?.items ?: emptyList()
    val totalCheckRub = liveOption?.totalCheckRub ?: 0.0
    val totalPortionRub = liveOption?.totalPortionRub ?: 0.0
    val pricePerServingRub = liveOption?.pricePerServingRub ?: 0.0

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = recipe.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Чек: ${formatRub(totalCheckRub)} ₽ • 1 порция: ~${formatRub(pricePerServingRub)} ₽ • ${modeLabel(servingsMode)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = onClose) {
                            Icon(Icons.Default.Close, "Закрыть")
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
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Чек на кассе: ${formatRub(totalCheckRub)} ₽",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${modeExpenseLabel(servingsMode)}: ~${formatRub(totalPortionRub)} ₽",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = onClose) { Text("Готово", maxLines = 1) }
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Корзина в Магните",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (removedSlots.isNotEmpty()) {
                            TextButton(onClick = { removedSlots.clear() }) {
                                Text("Вернуть (${removedSlots.size})")
                            }
                        }
                    }
                }

                items(items, key = { it.slot.slotId }) { line ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                SlotEmojiBadge(slot = line.slot, sizeDp = 58)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = line.slot.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = line.variant.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    line.variant.discountPercent?.let { d ->
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = "Скидка -$d%",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${formatRub(line.lineCheckTotalRub)} ₽",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        softWrap = false, maxLines = 1
                                    )
                                    line.lineOldCheckTotalRub?.let { old ->
                                        Text(
                                            text = "${formatRub(old)} ₽",
                                            style = MaterialTheme.typography.labelSmall,
                                            textDecoration = TextDecoration.LineThrough,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            softWrap = false, maxLines = 1
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ShoppingCart, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                val note = buildString {
                                    append("На порции: ${line.recipeAmountLabel} (~${formatRub(line.linePortionTotalRub)} ₽)")
                                    append(" • в чек: ")
                                    if (line.variant.isWeighted) {
                                        append("${line.purchasedWeightGrams} г")
                                    } else {
                                        append("${line.buyUnitsCount} уп.")
                                    }
                                    append(" (${formatRub(line.lineCheckTotalRub)} ₽)")
                                }
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (line.variant.effectivePricePerKg() != null || line.variant.isPieceCounted) {
                                Spacer(modifier = Modifier.height(4.dp))
                                val per = buildString {
                                    line.variant.effectivePricePerKg()?.let { append("${formatRub(it)} ₽/кг") }
                                    if (line.variant.isPieceCounted) {
                                        if (isNotEmpty()) append(" • ")
                                        val perPiece = line.variant.price / (line.variant.pieces ?: 1)
                                        append("${formatRub(perPiece)} ₽/шт")
                                    }
                                    line.variant.rating?.let {
                                        if (isNotEmpty()) append(" • ")
                                        append("★ $it")
                                    }
                                }
                                Text(
                                    text = per,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { onSelectVariantForSlot(line.slot.slotId) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Другой вариант", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.size(40.dp).clickable { onOpenOnMagnitSite(line.variant) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) { Text("🌐", style = MaterialTheme.typography.titleMedium) }
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.size(40.dp).clickable { removedSlots.add(line.slot.slotId) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Delete, "Убрать", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Пошаговый рецепт (~${recipe.cookMinutes} мин)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                items(recipe.steps.size) { index ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${index + 1}. ${recipe.steps[index]}",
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
private fun SlotEmojiBadge(slot: IngredientSlot, sizeDp: Int) {
    val accent = Color(slot.accentColor)
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(
                accent.copy(alpha = 0.28f),
                accent.copy(alpha = 0.12f)
            )))
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(slot.emoji, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun StorePickerDialog(
    stores: List<MagnitStore>,
    selectedStoreId: String,
    onDismiss: () -> Unit,
    onSelectStore: (MagnitStore) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                "Выберите магазин «Магнит»",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(stores, key = { it.id }) { store ->
                    val isSelected = store.id == selectedStoreId
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.fillMaxWidth().clickable { onSelectStore(store) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "${store.title} • ${store.format}",
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "${store.city}, ${store.address}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (store.shopCode.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    "код магазина: ${store.shopCode}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Закрыть") } }
    )
}

// ============================================================
//  Синкер
// ============================================================

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun BackgroundMagnitPriceSyncer(
    store: MagnitStore,
    slots: List<IngredientSlot>,
    triggerNonce: Int,
    onStatusChanged: (SyncStatus, String?) -> Unit,
    onProgress: (Int, String) -> Unit,
    onDataParsed: (Map<String, List<SlotVariant>>) -> Unit
) {
    val context = LocalContext.current
    val webViewHolder = remember { arrayOfNulls<WebView>(1) }

    DisposableEffect(Unit) {
        onDispose {
            MagnitParseState.currentCallback = null
            try { webViewHolder[0]?.stopLoading() } catch (_: Exception) {}
            try { webViewHolder[0]?.destroy() } catch (_: Exception) {}
            webViewHolder[0] = null
        }
    }

    LaunchedEffect(store.id, triggerNonce) {
        if (triggerNonce == 0) return@LaunchedEffect

        onStatusChanged(SyncStatus.SYNCING, null)
        onProgress(0, "Подготовка...")

        val allVariants = mutableMapOf<String, List<SlotVariant>>()
        val webView = createSyncerWebView(context)
        webViewHolder[0] = webView

        applyStoreCookies(store)
        appendSyncLog(
            context,
            "Старт синка #$triggerNonce: магазин='${store.city}, ${store.address}', shopCode='${store.shopCode}', coords=${store.latitude},${store.longitude}"
        )

        suspend fun trySlot(slot: IngredientSlot, maxQueries: Int): List<SlotVariant> {
            for (qIdx in 0 until minOf(maxQueries, slot.searchQueries.size)) {
                val query = slot.searchQueries[qIdx]
                val encoded = try { URLEncoder.encode(query, "UTF-8") } catch (_: Exception) { query }
                val url = "https://magnit.ru/search?term=$encoded"
                appendSyncLog(context, "  слот '${slot.slotId}' запрос [${qIdx + 1}]: '$query'")

                try { webView.stopLoading() } catch (_: Exception) {}
                try { webView.loadUrl("about:blank") } catch (_: Exception) {}
                delay(400L)

                val variants = parseMagnitSlot(
                    webView = webView, url = url, expectedQuery = query, context = context, slot = slot
                )
                if (variants.isNotEmpty()) {
                    appendSyncLog(context, "  → '${slot.slotId}' найдено: ${variants.size} (запрос '$query')")
                    return variants
                }
                delay(1500L)
            }
            return emptyList()
        }

        try {
            val total = slots.size
            val failedSlots = mutableListOf<IngredientSlot>()

            for ((index, slot) in slots.withIndex()) {
                val pctBefore = (index * 85) / max(1, total)
                onProgress(pctBefore, "${slot.displayName} (${index + 1} из $total)")

                appendSyncLog(context, "Слот ${index + 1}/$total: '${slot.slotId}' (${slot.displayName}) [проход 1]")
                val variants = trySlot(slot, maxQueries = 1)
                if (variants.isNotEmpty()) {
                    allVariants[slot.slotId] = variants
                } else {
                    failedSlots.add(slot)
                }

                val pctAfter = ((index + 1) * 85) / max(1, total)
                onProgress(pctAfter, "${slot.displayName} (${index + 1} из $total)")

                if (index % 3 == 2 && index < total - 1) {
                    appendSyncLog(context, "  cooldown 20s...")
                    onProgress(pctAfter, "Пауза 20 с перед следующим слотом...")
                    delay(20000L)
                } else if (index < total - 1) {
                    delay(5000L)
                }
            }

            if (failedSlots.isNotEmpty()) {
                appendSyncLog(context, "Пауза 30s перед ретраем ${failedSlots.size} слотов...")
                onProgress(85, "Пауза перед ретраем...")
                delay(30000L)

                for ((index, slot) in failedSlots.withIndex()) {
                    val pctBefore = 85 + (index * 15) / max(1, failedSlots.size)
                    onProgress(pctBefore, "Ретрай: ${slot.displayName} (${index + 1} из ${failedSlots.size})")

                    appendSyncLog(context, "Ретрай ${index + 1}/${failedSlots.size}: '${slot.slotId}'")
                    val variants = trySlot(slot, maxQueries = 2)
                    if (variants.isNotEmpty()) allVariants[slot.slotId] = variants

                    val pctAfter = 85 + ((index + 1) * 15) / max(1, failedSlots.size)
                    onProgress(pctAfter, "Ретрай: ${slot.displayName} (${index + 1} из ${failedSlots.size})")

                    if (index < failedSlots.size - 1) delay(5000L)
                }
            }
        } catch (e: Exception) {
            appendSyncLog(context, "Синк: исключение -> ${e.message}")
        } finally {
            MagnitParseState.currentCallback = null
            try { webView.stopLoading() } catch (_: Exception) {}
            try { webView.destroy() } catch (_: Exception) {}
            webViewHolder[0] = null
        }

        onProgress(100, "Готово")
        appendSyncLog(context, "Синк завершён: слотов с вариантами=${allVariants.size}/${slots.size}")
        onDataParsed(allVariants)
        onStatusChanged(
            if (allVariants.isNotEmpty()) SyncStatus.UPDATED else SyncStatus.OFFLINE_FALLBACK,
            null
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun createSyncerWebView(context: Context): WebView {
    return WebView(context).apply {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.blockNetworkImage = true
        settings.loadsImagesAutomatically = false
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        settings.userAgentString =
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"

        val cm = CookieManager.getInstance()
        cm.setAcceptCookie(true)
        cm.setAcceptThirdPartyCookies(this, true)

        addJavascriptInterface(MagnitParserBridgeInstance(), "MagnitBridge")

        webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                val msg = consoleMessage?.message() ?: return false
                if (msg.contains("error", ignoreCase = true) ||
                    msg.contains("blocked", ignoreCase = true) ||
                    msg.contains("captcha", ignoreCase = true)
                ) {
                    appendSyncLog(context, "JS console (${consoleMessage.messageLevel()}): $msg")
                }
                return false
            }
        }
    }
}

private suspend fun parseMagnitSlot(
    webView: WebView,
    url: String,
    expectedQuery: String,
    context: Context,
    slot: IngredientSlot
): List<SlotVariant> {
    val expectedLower = expectedQuery.lowercase(Locale.getDefault())

    return suspendCancellableCoroutine { cont ->
        val completed = AtomicBoolean(false)
        val mainHandler = Handler(Looper.getMainLooper())

        fun complete(res: List<SlotVariant>) {
            if (!completed.compareAndSet(false, true)) return
            MagnitParseState.currentCallback = null
            try { mainHandler.removeCallbacksAndMessages(null) } catch (_: Exception) {}
            try {
                webView.post { try { webView.stopLoading() } catch (_: Exception) {} }
            } catch (_: Exception) {}
            try { if (cont.isActive) cont.resumeWith(Result.success(res)) } catch (_: Exception) {}
        }

        MagnitParseState.currentCallback = callback@{ rawJson ->
            val root = try { JSONObject(rawJson) } catch (_: Exception) { null }
            val returnedQuery = root?.optString("query")?.lowercase(Locale.getDefault()) ?: ""
            if (returnedQuery.isNotEmpty() && expectedLower.isNotEmpty() && returnedQuery != expectedLower) {
                appendSyncLog(context, "  пропускаем JSON от другого запроса ('$returnedQuery')")
                return@callback
            }

            val rawCount = root?.optJSONArray("products")?.length() ?: 0
            val variants = extractVariantsForSlot(context, rawJson, slot)
            appendSyncLog(context, "  сырых товаров: $rawCount, после фильтра: ${variants.size}")
            complete(variants)
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (completed.get()) return
                mainHandler.postDelayed({
                    if (!completed.get()) try { view?.scrollBy(0, 800) } catch (_: Exception) {}
                }, 1500L)
                mainHandler.postDelayed({
                    if (!completed.get()) {
                        try { view?.evaluateJavascript(PARSER_JS, null) }
                        catch (e: Exception) {
                            appendSyncLog(context, "  evaluateJavascript: ${e.message}")
                            complete(emptyList())
                        }
                    }
                }, 4500L)
            }

            override fun onReceivedError(
                view: WebView?, request: WebResourceRequest?, error: WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true && !completed.get()) {
                    appendSyncLog(context, "  onReceivedError: ${error?.description} (${error?.errorCode})")
                    complete(emptyList())
                }
            }
        }

        mainHandler.postDelayed({
            if (!completed.get()) {
                appendSyncLog(context, "  ⏱ таймаут по слоту '${slot.slotId}'")
                complete(emptyList())
            }
        }, 25000L)

        webView.loadUrl(url)

        cont.invokeOnCancellation {
            MagnitParseState.currentCallback = null
            try { webView.post { try { webView.stopLoading() } catch (_: Exception) {} } } catch (_: Exception) {}
            try { mainHandler.removeCallbacksAndMessages(null) } catch (_: Exception) {}
        }
    }
}

private fun extractVariantsForSlot(
    context: Context,
    rawJson: String,
    slot: IngredientSlot
): List<SlotVariant> {
    if (rawJson.isBlank()) return emptyList()

    try {
        val root = JSONObject(rawJson)
        val products = root.optJSONArray("products") ?: JSONArray()
        val list = mutableListOf<SlotVariant>()

        for (i in 0 until products.length()) {
            val prod = products.optJSONObject(i) ?: continue
            val title = prod.optString("title")
            val price = prod.optDouble("price", Double.NaN)
            if (title.isBlank() || price.isNaN() || price < 5.0 || price > 5000.0) continue

            if (!slot.includeRegex.containsMatchIn(title)) continue
            if (slot.excludeRegex.containsMatchIn(title)) continue

            val oldPriceRaw = if (prod.has("oldPrice") && !prod.isNull("oldPrice"))
                prod.optDouble("oldPrice", Double.NaN) else Double.NaN
            val oldPrice = if (!oldPriceRaw.isNaN() && oldPriceRaw > price) oldPriceRaw else null

            val discountStr = prod.optString("discount")
            val discountPercent = parseDiscountPercent(discountStr)

            val weightRaw = if (prod.has("weight") && !prod.isNull("weight"))
                prod.optDouble("weight", Double.NaN) else Double.NaN
            val weight = if (!weightRaw.isNaN()) weightRaw else null

            val unitRaw = if (prod.has("unit") && !prod.isNull("unit")) prod.optString("unit") else ""
            val unit = unitRaw.takeIf { it.isNotBlank() }

            val packsRaw = prod.optInt("packs", 0)
            val packs = packsRaw.takeIf { it > 0 }

            val ppkRaw = if (prod.has("pricePerKg") && !prod.isNull("pricePerKg"))
                prod.optDouble("pricePerKg", Double.NaN) else Double.NaN
            val ppk = if (!ppkRaw.isNaN() && ppkRaw > 0) ppkRaw else null

            val piecesRaw = prod.optInt("pieces", 0)
            val pieces = piecesRaw.takeIf { it > 0 }

            val ratingRaw = prod.optString("rating")
            val rating = ratingRaw.takeIf { it.isNotBlank() }

            list.add(SlotVariant(
                title = title,
                price = price,
                oldPrice = oldPrice,
                discountPercent = discountPercent,
                weight = weight,
                unit = unit,
                packs = packs,
                pricePerKg = ppk,
                pieces = pieces,
                rating = rating
            ))
        }

        val unique = list.distinctBy { it.title }
        val sorted = unique.sortedBy { it.comparisonPrice() }
        return sorted.take(10)
    } catch (e: Exception) {
        appendSyncLog(context, "  парсер: ${e.message}")
        return emptyList()
    }
}
