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
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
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
import androidx.compose.material.icons.filled.Edit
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
//  Парсер magnit.ru — общие объекты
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

private val SLOT_EXCLUDES: Map<String, Regex> by lazy {
    val I = RegexOption.IGNORE_CASE
    mapOf(
        "buckwheat" to Regex("""пюре|мясо|свинин|говядин|кашей|каша\s+с|готов|завтрак|мюсли|хлопья|ассорти""", I),
        "cheese" to Regex("""сырок|сырный\s+продукт""", I),
        "minced_meat" to Regex("""фрикадел|котлет|купат|чевапч|шашлык|пельмен|голубц|тефтел|люля|паштет|колбас|биточ|зраз|филе|бедр|грудк|окороч""", I),
        "oats" to Regex("""каша|мюсли|завтрак|быстров|без\s+варки|детск|с\s+молоком|фрутонян|порцион""", I),
        "rice" to Regex("""ассорти\s+круп""", I),
        "tomato" to Regex("""паста|соус|кетчуп|маринован|в\s+собственном\s+соку|в\s+томатном\s+соке|протерт|резаные|консервирован|мякоть|фасоль|баклажан|корнишон|сок""", I),
        "chicken_fillet" to Regex("""фарш|печен|сердц|желудк|голов|ноги|крыл|бедро|голень|тушк|окороч|плов|котлет|чевапч|купат|шашлык|фрикадел|шниц|вок|табак|копч|паниров|яйц|макарон|соус|рис|овощ|кус-кус|готов|индейк|индюш|морковн|сливочн""", I),
        "chicken_thigh" to Regex("""копч|варено-копч|фарш|печен|сердц|желудк|голов|крыл|голень|тушк|плов|котлет|чевапч|купат|шашлык|фрикадел|шниц|вок|табак|паниров|яйц|макарон|соус|рис|овощ|кус-кус|готов|индейк|индюш""", I),
        "eggs" to Regex("""перепелин|страус|цесарк|утин|гусин|майонез""", I),
        "oil" to Regex("""сливочн|топлён|топлен|кокосов|льнян|горчичн|кукурузн|оливков|рапсов|кунжутн|арахисов|соев|маргарин|добавлением\s+оливков|смесь\s+масел""", I),
        "pasta" to Regex("""доширак|рамен|чан\s+рамен|фунчоз|биг\s+ланч|говядин|горгонзол|готов|лапша\s+яичная""", I),
        "sour_cream" to Regex("""молокосодержащ|по\s+технологии|продукт\s+молочн|сыр|масло|соус|заправк|паст[аы]""", I),
        "potato" to Regex("""фри|по-деревенски|стрипсы|отварн|пастеризован|пюре|овощи|запеканк|клецк|драник|чипс|соус""", I),
        "onion" to Regex("""зел[её]н|перо|порей|шалот|приправ|специ|смесь|сухая|сухие|чесночн|чипс""", I),
        "carrot" to Regex("""отварн|вакуум|по-корейски|корейск|салат|икра|пюре|сок|детск|фрутонян|заморож""", I),
        "cucumber" to Regex("""маринован|солен|солёные|консервирован|корнишон|дядя\s+ваня|green\s+ribbon|по-французски|по-берлински|кубань\s+продукт|ассорти|патиссон""", I),
        "salt" to Regex("""нитритн|для\s+консерв""", I),
        "pepper" to Regex("""приправ|специ|смесь\s+перцев|4\s+перца|лимонн|душист|чили""", I),
        "cottage_cheese" to Regex("""десерт|взбит|сырник""", I),
        "bread" to Regex("""батончик|лаваш|тортиль|лепёшк|лепешк|хлебц|булочк|роти\b|круассан|пирог|слойк|сушки|баранк|сухар""", I),
        "tomato_paste" to Regex("""кетчуп|соус|паста\s+для|зубн|макаронн""", I),
        "cabbage" to Regex("""квашен|маринован|по-корейски|морской|салат|брокколи|брюссельск|цветн|пекинск|с\s+хреном|с\s+клюквой|корейск|заморож""", I),
        "sausages" to Regex("""сардел|шпикачк|колбас|ветчин""", I),
        "peas" to Regex("""приправ|специ|суп|концентр|бульон""", I),
        "milk" to Regex("""сгущ|сух|смесь|детск""", I),
        "water" to Regex("""газирован|минерал""", I),
        "juice" to Regex("""""", I)
    )
}

private val SLOT_SEARCH_QUERY: Map<String, String> by lazy {
    mapOf(
        "buckwheat" to "гречка",
        "cheese" to "сыр",
        "minced_meat" to "фарш",
        "oats" to "овсяные хлопья",
        "rice" to "рис",
        "tomato" to "томаты",
        "chicken_fillet" to "куриное филе",
        "chicken_thigh" to "бедро куриное",
        "eggs" to "яйца",
        "oil" to "масло подсолнечное",
        "pasta" to "макароны",
        "sour_cream" to "сметана",
        "potato" to "картофель",
        "onion" to "лук репчатый",
        "carrot" to "морковь",
        "cucumber" to "огурцы свежие",
        "salt" to "соль",
        "pepper" to "перец черный молотый",
        "cottage_cheese" to "творог",
        "bread" to "хлеб",
        "tomato_paste" to "томатная паста",
        "cabbage" to "капуста белокочанная",
        "sausages" to "сосиски",
        "peas" to "горох",
        "milk" to "молоко",
        "water" to "вода питьевая",
        "juice" to "сок"
    )
}

private fun parseDiscountPercent(s: String?): Int? {
    if (s.isNullOrBlank()) return null
    return Regex("""(\d+)""").find(s)?.groupValues?.getOrNull(1)?.toIntOrNull()
}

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
    val brandTag: String,
    val badgeEmoji: String,
    val cardAccentColor: Long,
    val shortPackBadge: String,
    val gramsPerUnit: Int,
    val isWeighted: Boolean,
    val minPurchaseGrams: Int = 150,
    val weighStepGrams: Int = 50,
    val isPieceCounted: Boolean = false,
    val gramsPerPiece: Int = 0,
    val searchKeywords: List<String>
)

/**
 * Реальная цена для SKU в выбранном магазине. Заполняется только из синка / SharedPreferences.
 */
data class SkuPriceInfo(
    val price: Double,
    val oldPrice: Double? = null,
    val discountPercent: Int? = null
)

data class RecipeIngredientReq(
    val ingredientSlot: String,
    val gramsPerServing: Int
)

data class RecipeItem(
    val id: Int,
    val dishTypeKey: String,
    val dishTypeTitle: String,
    val subGroupKey: String,
    val subGroupTitle: String,
    val title: String,
    val category: String,
    val cookMinutes: Int,
    val baseServings: Int,
    val dishEmoji: String,
    val dishAccentHex: Long,
    val dishBadge: String,
    val searchAliases: List<String>,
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
    val oldUnitPriceRub: Double?,
    val discountPercent: Int?,
    val lineCheckTotalRub: Double,
    val lineOldCheckTotalRub: Double?,
    val linePortionTotalRub: Double
)

data class CalculatedDishOption(
    val recipe: RecipeItem,
    val modeIndex: Int,
    val multiplier: Int,
    val totalCheckRub: Double,
    val totalPortionRub: Double,
    val pricePerServingRub: Double,
    val items: List<CalculatedLineItem>
)

data class SubDishGroupSummary(
    val subGroupKey: String,
    val subGroupTitle: String,
    val representative: CalculatedDishOption,
    val variants: List<CalculatedDishOption>,
    val minCheckRub: Double,
    val maxCheckRub: Double
)

data class DishTypeCardSummary(
    val dishTypeKey: String,
    val dishTypeTitle: String,
    val representative: CalculatedDishOption,
    val subGroups: List<SubDishGroupSummary>,
    val totalVariantsCount: Int,
    val minCheckRub: Double,
    val maxCheckRub: Double
)

data class ParsedMagnitItemData(
    val priceRub: Double? = null,
    val oldPriceRub: Double? = null,
    val discountPercent: Int? = null
)

enum class DishSortOrder(val label: String) {
    EXPENSIVE_FIRST("Дороже"),
    CHEAP_FIRST("Дешевле"),
    DEFAULT_ORDER("По порядку")
}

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

private fun appendSyncLog(context: Context, message: String) {
    val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(Date())
    val line = "[$stamp] $message\n"
    try {
        val internalFile = File(context.filesDir, "magnit_sync_log.txt")
        internalFile.appendText(line)
        if (internalFile.length() > 350_000L) {
            val tail = internalFile.readText().takeLast(200_000)
            internalFile.writeText(tail)
        }
    } catch (_: Exception) {
    }
    try {
        val extDir = context.getExternalFilesDir(null)
        if (extDir != null) {
            val extFile = File(extDir, "magnit_sync_log.txt")
            extFile.appendText(line)
        }
    } catch (_: Exception) {
    }
}

private fun readSyncLog(context: Context): String {
    val internalFile = File(context.filesDir, "magnit_sync_log.txt")
    return if (internalFile.exists()) {
        try {
            internalFile.readText().ifBlank { "Лог пока пуст." }
        } catch (e: Exception) {
            "Ошибка чтения лога: ${e.message}"
        }
    } else {
        "Файл лога ещё не создан."
    }
}

private fun clearSyncLog(context: Context) {
    try {
        File(context.filesDir, "magnit_sync_log.txt").writeText("")
    } catch (_: Exception) {
    }
    try {
        context.getExternalFilesDir(null)?.let {
            File(it, "magnit_sync_log.txt").writeText("")
        }
    } catch (_: Exception) {
    }
}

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

private fun formatPriceRange(minRub: Double, maxRub: Double): String {
    val a = formatRub(minRub)
    val b = formatRub(maxRub)
    return if (a == b) "от $a ₽" else "от $a до $b ₽"
}

private fun openMagnitProductInBrowser(context: Context, sku: MagnitSku) {
    val queryText = "${sku.baseIngredientName} ${sku.brandTag}".trim()
    val encoded = try {
        URLEncoder.encode(queryText, "UTF-8")
    } catch (_: Exception) {
        sku.baseIngredientName
    }
    val uri = Uri.parse("https://magnit.ru/search?term=$encoded")
    val baseIntent = Intent(Intent.ACTION_VIEW, uri).apply {
        addCategory(Intent.CATEGORY_BROWSABLE)
        if (context !is ComponentActivity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
    try {
        context.startActivity(baseIntent)
    } catch (_: Exception) {
        try {
            val chooser = Intent.createChooser(baseIntent, "Открыть на сайте Магнита").apply {
                if (context !is ComponentActivity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(chooser)
        } catch (_: Exception) {
        }
    }
}

private fun loadAppAvatarBitmap(context: Context): ImageBitmap? {
    val resId = context.resources.getIdentifier("ic_suslik_chef", "drawable", context.packageName)
    if (resId != 0) {
        BitmapFactory.decodeResource(context.resources, resId)?.let { return it.asImageBitmap() }
    }
    val candidatePaths = listOf(
        "1797369245083.png",
        "ic_suslik_chef.png"
    )
    for (name in candidatePaths) {
        try {
            context.assets.open(name).use { stream ->
                BitmapFactory.decodeStream(stream)?.let { return it.asImageBitmap() }
            }
        } catch (_: Exception) {
        }
        val file = File(context.filesDir, name)
        if (file.exists()) {
            BitmapFactory.decodeFile(file.absolutePath)?.let { return it.asImageBitmap() }
        }
    }
    return null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuslikChefApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("suslik_chef_prefs", Context.MODE_PRIVATE) }
    val avatarBitmap = remember { loadAppAvatarBitmap(context) }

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
                val valid = if (list.any { it.skuId == savedSku }) savedSku!! else list.first().skuId
                put(slot, valid)
            }
        }
    }

    // Цены — только реальные, из SharedPreferences (после первого синка).
    val priceInfos = remember { mutableStateMapOf<String, SkuPriceInfo>() }

    val skuImageUrls = remember { mutableStateMapOf<String, String>() }

    var lastSyncLabel by remember {
        mutableStateOf(
            prefs.getString("last_sync_${selectedStore.id}", "Цены не загружены")
                ?: "Цены не загружены"
        )
    }
    var syncStatus by remember { mutableStateOf(SyncStatus.IDLE) }
    var syncTriggerNonce by remember { mutableStateOf(0) }
    var showLogDialog by remember { mutableStateOf(false) }

    var budgetInput by remember { mutableStateOf(prefs.getString("last_budget", "1500") ?: "1500") }
    var servingsMode by remember { mutableStateOf(prefs.getInt("last_servings_mode", 1).coerceIn(1, 3)) }
    val categories = listOf("Все", "Сытное", "Быстрое", "Супы", "Завтрак", "Напитки", "Без мяса")
    var selectedCategory by remember { mutableStateOf("Все") }
    var sortOrder by remember { mutableStateOf(DishSortOrder.EXPENSIVE_FIRST) }
    var searchQuery by remember { mutableStateOf("") }

    var activeDishTypeKey by remember { mutableStateOf<String?>(null) }
    var activeSubGroupKey by remember { mutableStateOf<String?>(null) }
    var activeRecipeId by remember { mutableStateOf<Int?>(null) }
    var showStoreDialog by remember { mutableStateOf(false) }
    var variantPickerSlot by remember { mutableStateOf<String?>(null) }
    var editingSku by remember { mutableStateOf<MagnitSku?>(null) }

    LaunchedEffect(selectedStore.id) {
        allSkus.groupBy { it.ingredientSlot }.forEach { (slot, list) ->
            val savedSku = prefs.getString("sku_${selectedStore.id}_$slot", null)
            val valid = if (list.any { it.skuId == savedSku }) savedSku!! else list.first().skuId
            selectedSkuBySlot[slot] = valid
        }
        priceInfos.clear()
        allSkus.forEach { sku ->
            val key = "price_${selectedStore.id}_${sku.skuId}"
            if (prefs.contains(key)) {
                val price = prefs.getFloat(key, 0f).toDouble()
                val oldPriceKey = "old_price_${selectedStore.id}_${sku.skuId}"
                val discountKey = "discount_${selectedStore.id}_${sku.skuId}"
                val oldPrice = if (prefs.contains(oldPriceKey))
                    prefs.getFloat(oldPriceKey, 0f).toDouble() else null
                val discount = if (prefs.contains(discountKey))
                    prefs.getInt(discountKey, 0) else null
                priceInfos[sku.skuId] = SkuPriceInfo(price, oldPrice, discount)
            }
        }
        lastSyncLabel = prefs.getString("last_sync_${selectedStore.id}", "Цены не загружены")
            ?: "Цены не загружены"
    }

    val budgetRub = budgetInput.replace(',', '.').trim().toDoubleOrNull() ?: 0.0
    val normalizedQuery = searchQuery.trim().lowercase(Locale.getDefault())
    val skusBySlot = remember(allSkus) { allSkus.groupBy { it.ingredientSlot } }
    val effectiveMultiplier = modeMultiplier(servingsMode)

    val dishTypeCards = remember(
        budgetRub,
        servingsMode,
        effectiveMultiplier,
        selectedCategory,
        sortOrder,
        normalizedQuery,
        selectedSkuBySlot.toMap(),
        priceInfos.toMap()
    ) {
        if (budgetRub <= 0.0) {
            emptyList()
        } else {
            val allMatching = recipes
                .asSequence()
                .filter { selectedCategory == "Все" || it.category == selectedCategory }
                .filter { recipe ->
                    if (normalizedQuery.isEmpty()) true
                    else {
                        val inTitle = recipe.title.lowercase(Locale.getDefault()).contains(normalizedQuery)
                        val inSubGroup = recipe.subGroupTitle.lowercase(Locale.getDefault()).contains(normalizedQuery)
                        val inType = recipe.dishTypeTitle.lowercase(Locale.getDefault()).contains(normalizedQuery)
                        val inAliases = recipe.searchAliases.any { it.contains(normalizedQuery) }
                        val inIngredients = recipe.ingredients.any { req ->
                            skusBySlot[req.ingredientSlot]?.any { sku ->
                                sku.baseIngredientName.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                                    sku.fullMagnitTitle.lowercase(Locale.getDefault()).contains(normalizedQuery)
                            } == true
                        }
                        inTitle || inSubGroup || inType || inAliases || inIngredients
                    }
                }
                .mapNotNull { recipe ->
                    calculateRecipeOption(
                        recipe = recipe,
                        modeIndex = servingsMode,
                        multiplier = effectiveMultiplier,
                        allSkus = allSkus,
                        selectedSkuBySlot = selectedSkuBySlot,
                        priceInfos = priceInfos,
                        budgetRub = budgetRub
                    )
                }
                .toList()

            val byType = allMatching.groupBy { it.recipe.dishTypeKey }.map { (typeKey, typeOptions) ->
                val subGroups = typeOptions.groupBy { it.recipe.subGroupKey }.map { (subKey, subOptions) ->
                    val sortedVariants = when (sortOrder) {
                        DishSortOrder.EXPENSIVE_FIRST -> subOptions.sortedByDescending { it.totalCheckRub }
                        DishSortOrder.CHEAP_FIRST -> subOptions.sortedBy { it.totalCheckRub }
                        DishSortOrder.DEFAULT_ORDER -> subOptions.sortedBy { it.recipe.id }
                    }
                    val subRep = sortedVariants.first()
                    SubDishGroupSummary(
                        subGroupKey = subKey,
                        subGroupTitle = subRep.recipe.subGroupTitle,
                        representative = subRep,
                        variants = sortedVariants,
                        minCheckRub = subOptions.minOf { it.totalCheckRub },
                        maxCheckRub = subOptions.maxOf { it.totalCheckRub }
                    )
                }

                val sortedSubGroups = when (sortOrder) {
                    DishSortOrder.EXPENSIVE_FIRST -> subGroups.sortedByDescending { it.representative.totalCheckRub }
                    DishSortOrder.CHEAP_FIRST -> subGroups.sortedBy { it.representative.totalCheckRub }
                    DishSortOrder.DEFAULT_ORDER -> subGroups.sortedBy { it.representative.recipe.id }
                }

                val typeRep = sortedSubGroups.first().representative
                DishTypeCardSummary(
                    dishTypeKey = typeKey,
                    dishTypeTitle = typeRep.recipe.dishTypeTitle,
                    representative = typeRep,
                    subGroups = sortedSubGroups,
                    totalVariantsCount = typeOptions.size,
                    minCheckRub = typeOptions.minOf { it.totalCheckRub },
                    maxCheckRub = typeOptions.maxOf { it.totalCheckRub }
                )
            }

            when (sortOrder) {
                DishSortOrder.EXPENSIVE_FIRST -> byType.sortedByDescending { it.representative.totalCheckRub }
                DishSortOrder.CHEAP_FIRST -> byType.sortedBy { it.representative.totalCheckRub }
                DishSortOrder.DEFAULT_ORDER -> byType.sortedBy { it.representative.recipe.id }
            }
        }
    }

    val activeDishType = remember(activeDishTypeKey, dishTypeCards) {
        dishTypeCards.firstOrNull { it.dishTypeKey == activeDishTypeKey }
    }

    val activeSubGroup = remember(activeDishType, activeSubGroupKey) {
        activeDishType?.subGroups?.firstOrNull { it.subGroupKey == activeSubGroupKey }
    }

    val activeRecipe = remember(activeRecipeId, recipes) {
        recipes.firstOrNull { it.id == activeRecipeId }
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
        onDataParsed = { parsedMap ->
            var updatedPricesCount = 0
            val editor = prefs.edit()
            parsedMap.forEach { (skuId, data) ->
                if (data.priceRub != null && data.priceRub in 5.0..5000.0) {
                    val prev = priceInfos[skuId]?.price
                    if (prev == null || abs(prev - data.priceRub) > 0.001) {
                        updatedPricesCount++
                    }
                    priceInfos[skuId] = SkuPriceInfo(
                        price = data.priceRub,
                        oldPrice = data.oldPriceRub,
                        discountPercent = data.discountPercent
                    )
                    editor.putFloat("price_${selectedStore.id}_$skuId", data.priceRub.toFloat())
                    if (data.oldPriceRub != null) {
                        editor.putFloat("old_price_${selectedStore.id}_$skuId", data.oldPriceRub.toFloat())
                    } else {
                        editor.remove("old_price_${selectedStore.id}_$skuId")
                    }
                    if (data.discountPercent != null) {
                        editor.putInt("discount_${selectedStore.id}_$skuId", data.discountPercent)
                    } else {
                        editor.remove("discount_${selectedStore.id}_$skuId")
                    }
                }
            }
            val nowStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            val updatedLabel = if (priceInfos.isEmpty()) {
                "Цены не загружены"
            } else {
                "Цены от $nowStr • обновлено $updatedPricesCount"
            }
            appendSyncLog(
                context,
                "Итог парсинга: обновлено цен=$updatedPricesCount, статус='$updatedLabel'"
            )
            editor.putString("last_sync_${selectedStore.id}", updatedLabel)
            lastSyncLabel = updatedLabel
            editor.apply()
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
                        SuslikChefAvatarBadge(
                            avatarBitmap = avatarBitmap,
                            sizeDp = 42
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Суслик шеф",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Разделы и чек • ${recipes.size} рецептов",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showLogDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = "Лог обновления цен",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { syncTriggerNonce++ }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Обновить цены Магнита",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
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
                                imageVector = Icons.Default.Home,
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
                        text = "Обходим слоты magnit.ru (пишем в лог)...",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lastSyncLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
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
                                modifier = Modifier.width(136.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(listOf("500", "800", "1500", "5000")) { preset ->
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
                                val isSelected = servingsMode == mode
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        servingsMode = mode
                                        prefs.edit().putInt("last_servings_mode", mode).apply()
                                    },
                                    label = {
                                        Text(
                                            text = modeLabel(mode),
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
                }
            }

            if (priceInfos.isEmpty() && syncStatus != SyncStatus.SYNCING) {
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
                                    "Мы не показываем приблизительные цены — только реальные с сайта. Нажмите кнопку ниже, чтобы загрузить актуальные цены для выбранного магазина. Это займёт 3–5 минут."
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
                            ) {
                                Text("Загрузить цены сейчас")
                            }
                        }
                    }
                }
            }

            if (priceInfos.isNotEmpty() && syncStatus == SyncStatus.OFFLINE_FALLBACK) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "⚠️ Не удалось обновить цены. Используются последние сохранённые.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(onClick = { syncTriggerNonce++ }) {
                                Text("Повторить")
                            }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    placeholder = { Text("Поиск: суп, борщ, бутерброд, чай, плов...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Поиск"
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Очистить поиск"
                                )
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
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(DishSortOrder.entries) { order ->
                        FilterChip(
                            selected = sortOrder == order,
                            onClick = { sortOrder = order },
                            label = {
                                Text(
                                    text = order.label,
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
                        text = if (dishTypeCards.isEmpty()) {
                            "Подходящих блюд пока нет"
                        } else {
                            "Разделы (${dishTypeCards.size})"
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

            if (dishTypeCards.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = when {
                                    priceInfos.isEmpty() -> "Цены ещё не загружены — расчёт блюд недоступен."
                                    normalizedQuery.isNotEmpty() -> "По запросу «$searchQuery» с текущим бюджетом блюд не найдено."
                                    else -> "Для такой суммы и объёма полный чек в магазине вышел выше бюджета."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Попробуйте очистить поиск, увеличить бюджет или выбрать другую категорию.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(dishTypeCards, key = { it.dishTypeKey }) { typeCard ->
                    DishTypeMainCard(
                        card = typeCard,
                        onClick = { activeDishTypeKey = typeCard.dishTypeKey }
                    )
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
            title = {
                Text(
                    text = "Лог цен (magnit_sync_log.txt)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Файл: $logFilePath",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = logText,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        clearSyncLog(context)
                        showLogDialog = false
                    }
                ) {
                    Text("Очистить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogDialog = false }) {
                    Text("Закрыть")
                }
            }
        )
    }

    activeDishType?.let { typeCard ->
        AlertDialog(
            onDismissRequest = { activeDishTypeKey = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "${typeCard.dishTypeTitle} • ${typeCard.totalVariantsCount} вар.",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(typeCard.subGroups, key = { it.subGroupKey }) { sub ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    activeSubGroupKey = sub.subGroupKey
                                }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = sub.subGroupTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Вариантов: ${sub.variants.size} • ~${sub.representative.recipe.cookMinutes} мин",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = formatPriceRange(sub.minCheckRub, sub.maxCheckRub),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        softWrap = false,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activeDishTypeKey = null }) {
                    Text("Закрыть")
                }
            }
        )
    }

    activeSubGroup?.let { sub ->
        AlertDialog(
            onDismissRequest = { activeSubGroupKey = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "${sub.subGroupTitle} (${sub.variants.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(sub.variants, key = { it.recipe.id }) { variant ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    activeSubGroupKey = null
                                    activeDishTypeKey = null
                                    activeRecipeId = variant.recipe.id
                                }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = variant.recipe.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${variant.recipe.category} • ~${variant.recipe.cookMinutes} мин",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${formatRub(variant.totalCheckRub)} ₽",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        softWrap = false,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activeSubGroupKey = null }) {
                    Text("Назад")
                }
            }
        )
    }

    activeRecipe?.let { recipe ->
        FullScreenRecipeAndBasket(
            recipe = recipe,
            servingsMode = servingsMode,
            multiplier = effectiveMultiplier,
            budgetRub = budgetRub,
            allSkus = allSkus,
            selectedSkuBySlot = selectedSkuBySlot,
            priceInfos = priceInfos,
            skuImageUrls = skuImageUrls,
            onClose = { activeRecipeId = null },
            onSelectVariantForSlot = { slot -> variantPickerSlot = slot },
            onEditSkuPrice = { sku -> editingSku = sku },
            onOpenOnMagnitSite = { sku -> openMagnitProductInBrowser(context, sku) }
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
                    text = "Варианты: $slotTitle (${slotVariants.size})",
                    style = MaterialTheme.typography.titleMedium,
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
                        val priceInfo = priceInfos[sku.skuId]
                        val imgUrl = skuImageUrls[sku.skuId]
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
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    MagnitProductCardThumb(
                                        sku = sku,
                                        imageUrl = imgUrl,
                                        sizeDp = 50
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = sku.fullMagnitTitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = if (sku.isWeighted) "${sku.brandTag} • на вес" else "${sku.brandTag} • упаковкой",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    if (priceInfo != null) {
                                        Text(
                                            text = "${formatRub(priceInfo.price)} ₽",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            softWrap = false,
                                            maxLines = 1
                                        )
                                        priceInfo.discountPercent?.let { disc ->
                                            Text(
                                                text = "-$disc%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "Цена не загружена",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            softWrap = false,
                                            maxLines = 1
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
                syncTriggerNonce++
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
                syncTriggerNonce++
            }
        )
    }

    editingSku?.let { sku ->
        val currentPrice = priceInfos[sku.skuId]?.price
        EditSkuPriceDialog(
            sku = sku,
            currentPrice = currentPrice,
            onDismiss = { editingSku = null },
            onSavePrice = { newVal ->
                val existing = priceInfos[sku.skuId]
                priceInfos[sku.skuId] = SkuPriceInfo(
                    price = newVal,
                    oldPrice = existing?.oldPrice,
                    discountPercent = existing?.discountPercent
                )
                prefs.edit().putFloat("price_${selectedStore.id}_${sku.skuId}", newVal.toFloat()).apply()
                editingSku = null
            }
        )
    }
}

@Composable
private fun SuslikChefAvatarBadge(
    avatarBitmap: ImageBitmap?,
    sizeDp: Int
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        modifier = Modifier.size(sizeDp.dp)
    ) {
        if (avatarBitmap != null) {
            Image(
                bitmap = avatarBitmap,
                contentDescription = "Суслик шеф",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "👨‍🍳",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun DishTypeMainCard(
    card: DishTypeCardSummary,
    onClick: () -> Unit
) {
    val rep = card.representative
    val accent = Color(rep.recipe.dishAccentHex)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accent.copy(alpha = 0.20f),
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = rep.recipe.dishEmoji,
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = card.dishTypeTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Вариантов рецепта: ${card.totalVariantsCount}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 7.dp),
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
                        text = formatPriceRange(card.minCheckRub, card.maxCheckRub),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        softWrap = false,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun MagnitProductCardThumb(
    sku: MagnitSku,
    @Suppress("UNUSED_PARAMETER") imageUrl: String?,
    sizeDp: Int
) {
    val baseAccent = Color(sku.cardAccentColor)

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        baseAccent.copy(alpha = 0.28f),
                        baseAccent.copy(alpha = 0.12f)
                    )
                )
            )
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = sku.badgeEmoji,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(2.dp))
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
            ) {
                Text(
                    text = sku.shortPackBadge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun FullScreenRecipeAndBasket(
    recipe: RecipeItem,
    servingsMode: Int,
    multiplier: Int,
    budgetRub: Double,
    allSkus: List<MagnitSku>,
    selectedSkuBySlot: Map<String, String>,
    priceInfos: Map<String, SkuPriceInfo>,
    skuImageUrls: Map<String, String>,
    onClose: () -> Unit,
    onSelectVariantForSlot: (String) -> Unit,
    onEditSkuPrice: (MagnitSku) -> Unit,
    onOpenOnMagnitSite: (MagnitSku) -> Unit
) {
    val removedSlots = remember { mutableStateListOf<String>() }

    val activeIngredients = remember(recipe.ingredients, removedSlots.toList()) {
        recipe.ingredients.filterNot { removedSlots.contains(it.ingredientSlot) }
    }

    val liveOption = remember(
        recipe,
        servingsMode,
        multiplier,
        budgetRub,
        allSkus,
        selectedSkuBySlot.toMap(),
        priceInfos.toMap(),
        activeIngredients
    ) {
        calculateRecipeOption(
            recipe = recipe.copy(ingredients = activeIngredients),
            modeIndex = servingsMode,
            multiplier = multiplier,
            allSkus = allSkus,
            selectedSkuBySlot = selectedSkuBySlot,
            priceInfos = priceInfos,
            budgetRub = max(budgetRub, 999999.0)
        )
    }

    val items = liveOption?.items ?: emptyList()
    val totalCheckRub = liveOption?.totalCheckRub ?: 0.0
    val totalPortionRub = liveOption?.totalPortionRub ?: 0.0
    val pricePerServingRub = liveOption?.pricePerServingRub ?: 0.0

    val recipeIngredientsSummary = remember(items) {
        if (items.isEmpty()) "Все товары из корзины убраны"
        else "Продукты (${items.size}): " + items.joinToString(", ") {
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
                                text = recipe.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Магнит: ${formatRub(totalCheckRub)} ₽ • 1 порция: ~${formatRub(pricePerServingRub)} ₽ • ${modeLabel(servingsMode)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = onClose) {
                            Icon(
                                imageVector = Icons.Default.Close,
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
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Чек на кассе: ${formatRub(totalCheckRub)} ₽",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${modeExpenseLabel(servingsMode)}: ~${formatRub(totalPortionRub)} ₽",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onClose,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Готово", maxLines = 1)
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Корзина в Магните",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (removedSlots.isNotEmpty()) {
                            TextButton(onClick = { removedSlots.clear() }) {
                                Text("Вернуть убранные (${removedSlots.size})")
                            }
                        }
                    }
                }

                items(items, key = { it.sku.skuId }) { line ->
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
                                MagnitProductCardThumb(
                                    sku = line.sku,
                                    imageUrl = skuImageUrls[line.sku.skuId],
                                    sizeDp = 58
                                )

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        line.discountPercent?.let { disc ->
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

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = line.sku.fullMagnitTitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${formatRub(line.lineCheckTotalRub)} ₽",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        softWrap = false,
                                        maxLines = 1
                                    )
                                    line.lineOldCheckTotalRub?.let { oldSum ->
                                        Text(
                                            text = "${formatRub(oldSum)} ₽",
                                            style = MaterialTheme.typography.labelSmall,
                                            textDecoration = TextDecoration.LineThrough,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            softWrap = false,
                                            maxLines = 1
                                        )
                                    }
                                    IconButton(
                                        onClick = { onEditSkuPrice(line.sku) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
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
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                val purchaseModeNote = if (line.sku.isWeighted) {
                                    "На порции: ${line.recipeAmountLabel} (~${formatRub(line.linePortionTotalRub)} ₽) • в чек: ${line.purchasedWeightGrams} г (${formatRub(line.lineCheckTotalRub)} ₽)"
                                } else {
                                    "На порции: ${line.recipeAmountLabel} (~${formatRub(line.linePortionTotalRub)} ₽) • в чек: ${line.buyUnitsCount} уп. (${formatRub(line.lineCheckTotalRub)} ₽)"
                                }
                                Text(
                                    text = purchaseModeNote,
                                    style = MaterialTheme.typography.bodySmall,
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
                                    onClick = { onSelectVariantForSlot(line.sku.ingredientSlot) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Другой вариант",
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clickable { onOpenOnMagnitSite(line.sku) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "🌐",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clickable { removedSlots.add(line.sku.ingredientSlot) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Удалить товар",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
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
                        text = "Пошаговый рецепт (~${recipe.cookMinutes} мин)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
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
    currentPrice: Double?,
    onDismiss: () -> Unit,
    onSavePrice: (Double) -> Unit
) {
    var priceText by remember {
        mutableStateOf(currentPrice?.let { formatRub(it) } ?: "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Цена в Магните") },
        text = {
            Column {
                Text(
                    text = sku.fullMagnitTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                if (currentPrice == null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Цена ещё не загружена. Введите вручную — это значение будет использовано до следующего обновления.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                    singleLine = true,
                    suffix = { Text("₽") },
                    placeholder = { Text("например, 199.99") },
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

// ============================================================
//  Синкер
// ============================================================

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun BackgroundMagnitPriceSyncer(
    store: MagnitStore,
    skus: List<MagnitSku>,
    triggerNonce: Int,
    onStatusChanged: (SyncStatus, String?) -> Unit,
    onDataParsed: (Map<String, ParsedMagnitItemData>) -> Unit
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

        val allPrices = mutableMapOf<String, ParsedMagnitItemData>()
        val webView = createSyncerWebView(context)
        webViewHolder[0] = webView

        appendSyncLog(
            context,
            "Старт синка #$triggerNonce: магазин='${store.city}, ${store.address}'"
        )

        try {
            val uniqueSlots = skus.map { it.ingredientSlot }.distinct()
            val total = uniqueSlots.size

            for ((index, slot) in uniqueSlots.withIndex()) {
                val query = SLOT_SEARCH_QUERY[slot]
                    ?: skus.firstOrNull { it.ingredientSlot == slot }
                        ?.searchKeywords?.firstOrNull()
                    ?: slot
                val encoded = try {
                    URLEncoder.encode(query, "UTF-8")
                } catch (_: Exception) {
                    query
                }
                val url = "https://magnit.ru/search?term=$encoded"

                appendSyncLog(
                    context,
                    "Слот ${index + 1}/$total: '$slot' → запрос '$query'"
                )

                val slotPrices = parseMagnitSlot(
                    webView = webView,
                    url = url,
                    expectedQuery = query,
                    context = context,
                    skus = skus,
                    slot = slot
                )
                allPrices.putAll(slotPrices)

                appendSyncLog(
                    context,
                    "Слот ${index + 1}/$total готов: найдено ${slotPrices.size} цен"
                )

                if (index < total - 1) {
                    delay(1500L)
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

        appendSyncLog(context, "Синк завершён: всего цен=${allPrices.size}")
        onDataParsed(allPrices)
        onStatusChanged(
            if (allPrices.isNotEmpty()) SyncStatus.UPDATED else SyncStatus.OFFLINE_FALLBACK,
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
            "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"

        addJavascriptInterface(MagnitParserBridgeInstance(), "MagnitBridge")

        webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                val msg = consoleMessage?.message() ?: return false
                if (msg.contains("error", ignoreCase = true) ||
                    msg.contains("blocked", ignoreCase = true) ||
                    msg.contains("captcha", ignoreCase = true)
                ) {
                    appendSyncLog(
                        context,
                        "JS console (${consoleMessage.messageLevel()}): $msg"
                    )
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
    skus: List<MagnitSku>,
    slot: String
): Map<String, ParsedMagnitItemData> {
    val expectedLower = expectedQuery.lowercase(Locale.getDefault())

    return suspendCancellableCoroutine { cont ->
        val completed = AtomicBoolean(false)
        val mainHandler = Handler(Looper.getMainLooper())

        fun complete(res: Map<String, ParsedMagnitItemData>) {
            if (!completed.compareAndSet(false, true)) return
            MagnitParseState.currentCallback = null
            try { mainHandler.removeCallbacksAndMessages(null) } catch (_: Exception) {}
            try {
                if (cont.isActive) {
                    cont.resumeWith(Result.success(res))
                }
            } catch (_: Exception) {}
        }

        MagnitParseState.currentCallback = callback@{ rawJson ->
            val root = try { JSONObject(rawJson) } catch (_: Exception) { null }
            val returnedQuery = root?.optString("query")?.lowercase(Locale.getDefault()) ?: ""

            if (returnedQuery.isNotEmpty() && expectedLower.isNotEmpty() &&
                returnedQuery != expectedLower
            ) {
                appendSyncLog(
                    context,
                    "Слот '$slot': пропускаем JSON от другого запроса ('$returnedQuery' != '$expectedLower')"
                )
                return@callback
            }

            appendSyncLog(context, "JS вернул JSON длиной=${rawJson.length} (слот '$slot')")
            val all = extractCatalogDataFromWebDump(context, rawJson, skus, slot)
            complete(all)
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (completed.get()) return
                appendSyncLog(context, "onPageFinished: $url")
                mainHandler.postDelayed({
                    if (!completed.get()) {
                        try { view?.scrollBy(0, 800) } catch (_: Exception) {}
                    }
                }, 1500L)
                mainHandler.postDelayed({
                    if (!completed.get()) {
                        try {
                            view?.evaluateJavascript(PARSER_JS, null)
                        } catch (e: Exception) {
                            appendSyncLog(context, "evaluateJavascript: ${e.message}")
                            complete(emptyMap())
                        }
                    }
                }, 4500L)
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true && !completed.get()) {
                    appendSyncLog(
                        context,
                        "onReceivedError: ${error?.description} (${error?.errorCode})"
                    )
                    complete(emptyMap())
                }
            }
        }

        mainHandler.postDelayed({
            if (!completed.get()) {
                appendSyncLog(context, "Таймаут по слоту '$slot'")
                complete(emptyMap())
            }
        }, 15000L)

        webView.loadUrl(url)

        cont.invokeOnCancellation {
            MagnitParseState.currentCallback = null
            try { mainHandler.removeCallbacksAndMessages(null) } catch (_: Exception) {}
        }
    }
}

private fun extractCatalogDataFromWebDump(
    context: Context,
    rawJson: String,
    skus: List<MagnitSku>,
    targetSlot: String?
): Map<String, ParsedMagnitItemData> {
    if (rawJson.isBlank()) {
        appendSyncLog(context, "Парсер: пустой rawJson")
        return emptyMap()
    }

    val result = mutableMapOf<String, ParsedMagnitItemData>()

    try {
        val root = JSONObject(rawJson)
        val err = root.optString("error")
        if (err.isNotBlank()) {
            appendSyncLog(context, "Парсер: ошибка в JS -> $err")
        }

        val pageHref = root.optString("href")
        val pageQuery = root.optString("query")
        val products = root.optJSONArray("products") ?: JSONArray()

        appendSyncLog(
            context,
            "Страница: query='$pageQuery', href='$pageHref', товаров=${products.length()}"
        )

        data class ParsedProduct(
            val title: String,
            val titleLower: String,
            val price: Double,
            val oldPrice: Double?,
            val discountPercent: Int?
        )
        val parsedProducts = mutableListOf<ParsedProduct>()

        for (i in 0 until products.length()) {
            val prod = products.optJSONObject(i) ?: continue
            val title = prod.optString("title")
            val price = prod.optDouble("price", Double.NaN)

            if (title.isBlank() || price.isNaN() || price < 5.0 || price > 5000.0) continue

            val oldPriceRaw = if (prod.has("oldPrice") && !prod.isNull("oldPrice"))
                prod.optDouble("oldPrice", Double.NaN) else Double.NaN
            val oldPriceVal = if (!oldPriceRaw.isNaN() && oldPriceRaw > 0) oldPriceRaw else null

            val discountStr = prod.optString("discount")
            val discountVal = parseDiscountPercent(discountStr)

            parsedProducts.add(
                ParsedProduct(
                    title = title,
                    titleLower = title.lowercase(Locale.getDefault()),
                    price = price,
                    oldPrice = oldPriceVal,
                    discountPercent = discountVal
                )
            )
        }

        parsedProducts.sortBy { it.price }

        for (sku in skus) {
            if (targetSlot != null && sku.ingredientSlot != targetSlot) continue
            if (result.containsKey(sku.skuId)) continue

            val slotExclude = SLOT_EXCLUDES[sku.ingredientSlot]

            for (prod in parsedProducts) {
                val kwMatched = sku.searchKeywords.any { kw ->
                    prod.titleLower.contains(kw.lowercase(Locale.getDefault()))
                }
                if (!kwMatched) continue

                if (slotExclude != null && slotExclude.containsMatchIn(prod.titleLower)) continue

                result[sku.skuId] = ParsedMagnitItemData(
                    priceRub = prod.price,
                    oldPriceRub = prod.oldPrice,
                    discountPercent = prod.discountPercent
                )
                break
            }
        }
    } catch (e: Exception) {
        appendSyncLog(context, "Парсер: исключение JSON -> ${e.message}")
    }

    return result
}

private fun calculateRecipeOption(
    recipe: RecipeItem,
    modeIndex: Int,
    multiplier: Int,
    allSkus: List<MagnitSku>,
    selectedSkuBySlot: Map<String, String>,
    priceInfos: Map<String, SkuPriceInfo>,
    budgetRub: Double
): CalculatedDishOption? {
    val skusBySlot = allSkus.groupBy { it.ingredientSlot }
    val skusById = allSkus.associateBy { it.skuId }
    val lineItems = mutableListOf<CalculatedLineItem>()
    var totalCheck = 0.0
    var totalPortion = 0.0

    for (req in recipe.ingredients) {
        val chosenId = selectedSkuBySlot[req.ingredientSlot]
        val sku = skusById[chosenId] ?: skusBySlot[req.ingredientSlot]?.firstOrNull() ?: continue
        val priceInfo = priceInfos[sku.skuId] ?: return null
        val neededGrams = max(1, req.gramsPerServing * multiplier)
        val effectiveUnitPrice = priceInfo.price
        val oldPrice = priceInfo.oldPrice

        val recipeAmountStr = if (sku.isPieceCounted && sku.gramsPerPiece > 0) {
            val pieces = max(1, (neededGrams.toDouble() / sku.gramsPerPiece.toDouble()).roundToInt())
            "$pieces шт."
        } else {
            "$neededGrams г"
        }

        val (buyUnitsCount, purchasedGrams, lineCheckCost, lineOldCheckCost, portionCost, summaryLabel) = if (sku.isWeighted) {
            val step = max(50, sku.weighStepGrams)
            val floorMin = max(step, sku.minPurchaseGrams)
            val rawRounded = ceil(neededGrams.toDouble() / step.toDouble()).toInt() * step
            val purchased = max(floorMin, rawRounded)
            val checkRatio = purchased.toDouble() / max(1, sku.gramsPerUnit).toDouble()
            val portionRatio = neededGrams.toDouble() / max(1, sku.gramsPerUnit).toDouble()

            val checkCost = ((effectiveUnitPrice * checkRatio) * 10.0).roundToInt() / 10.0
            val oldCheckCost = oldPrice?.let { oldKg ->
                ((oldKg * checkRatio) * 10.0).roundToInt() / 10.0
            }
            val pCost = ((effectiveUnitPrice * portionRatio) * 10.0).roundToInt() / 10.0

            val label = if (purchased >= 1000) {
                val kgVal = (purchased / 100.0).roundToInt() / 10.0
                "${formatRub(kgVal)} кг"
            } else {
                "$purchased г"
            }
            Sextuple(1, purchased, checkCost, oldCheckCost, pCost, label)
        } else {
            val packs = max(1, ceil(neededGrams.toDouble() / max(1, sku.gramsPerUnit).toDouble()).toInt())
            val checkCost = effectiveUnitPrice * packs
            val oldCheckCost = oldPrice?.let { it * packs }
            val portionRatio = neededGrams.toDouble() / max(1, sku.gramsPerUnit).toDouble()
            val pCost = ((effectiveUnitPrice * portionRatio) * 10.0).roundToInt() / 10.0
            Sextuple(packs, packs * sku.gramsPerUnit, checkCost, oldCheckCost, pCost, "$packs уп.")
        }

        totalCheck += lineCheckCost
        totalPortion += portionCost

        lineItems.add(
            CalculatedLineItem(
                sku = sku,
                neededGrams = neededGrams,
                recipeAmountLabel = recipeAmountStr,
                buyUnitsCount = buyUnitsCount,
                purchasedWeightGrams = purchasedGrams,
                summaryQuantityLabel = summaryLabel,
                unitPriceRub = effectiveUnitPrice,
                oldUnitPriceRub = oldPrice,
                discountPercent = priceInfo.discountPercent,
                lineCheckTotalRub = lineCheckCost,
                lineOldCheckTotalRub = lineOldCheckCost,
                linePortionTotalRub = portionCost
            )
        )
    }

    if (lineItems.isEmpty() || totalCheck > budgetRub + 0.01) {
        return null
    }

    val pricePerServing = totalPortion / max(1, multiplier)

    return CalculatedDishOption(
        recipe = recipe,
        modeIndex = modeIndex,
        multiplier = multiplier,
        totalCheckRub = totalCheck,
        totalPortionRub = totalPortion,
        pricePerServingRub = pricePerServing,
        items = lineItems
    )
}

private data class Sextuple<A, B, C, D, E, F>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E,
    val sixth: F
)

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

// Каталог SKU — без цен. Цены приходят только с magnit.ru (через синк).
private fun buildMagnitSkusCatalog(): List<MagnitSku> = listOf(
    MagnitSku("rice_round_800", "rice", "Рис", "Рис круглозёрный белый шлифованный «Моя цена», 800 г", "Моя цена", "🍚", 0xFF6B8E23, "800 г", 800, false, searchKeywords = listOf("рис круглозёрный", "рис")),
    MagnitSku("rice_long_800", "rice", "Рис", "Рис длиннозёрный пропаренный «Магнит Свежий», 800 г", "Магнит Свежий", "🌾", 0xFFD97706, "800 г", 800, false, searchKeywords = listOf("рис длиннозёрный", "пропаренный")),
    MagnitSku("rice_bags_400", "rice", "Рис", "Рис в пакетиках для варки «Магнит», 400 г (5×80 г)", "Магнит", "🥡", 0xFF2563EB, "400 г", 400, false, searchKeywords = listOf("рис в пакетиках", "пакетиках")),

    MagnitSku("eggs_c1_10", "eggs", "Яйцо", "Яйца куриные столовые категории С1 «Магнит Свежий», 10 шт.", "Магнит Свежий", "🥚", 0xFFD97706, "10 шт.", 550, false, isPieceCounted = true, gramsPerPiece = 55, searchKeywords = listOf("яйца", "яйцо")),
    MagnitSku("eggs_c0_10", "eggs", "Яйцо", "Яйца куриные отборные категории С0 «Магнит Свежий», 10 шт.", "Магнит Свежий", "🥚", 0xFFB45309, "10 шт.", 620, false, isPieceCounted = true, gramsPerPiece = 62, searchKeywords = listOf("яйца с0", "отборные")),
    MagnitSku("eggs_c2_10", "eggs", "Яйцо", "Яйца куриные категории С2 «Моя цена», 10 шт.", "Моя цена", "🥚", 0xFF65A30D, "10 шт.", 480, false, isPieceCounted = true, gramsPerPiece = 48, searchKeywords = listOf("яйца с2")),

    MagnitSku("sour_cream_15_300", "sour_cream", "Сметана", "Сметана термостатная 15% «Магнит», 300 г", "Магнит", "🍨", 0xFF0284C7, "300 г", 300, false, searchKeywords = listOf("сметана")),
    MagnitSku("sour_cream_20_300", "sour_cream", "Сметана", "Сметана классическая 20% «Моя цена», 300 г", "Моя цена", "🍨", 0xFF65A30D, "300 г", 300, false, searchKeywords = listOf("сметана 20")),
    MagnitSku("sour_cream_15_180", "sour_cream", "Сметана", "Сметана 15% «Простоквашино», 180 г", "Простоквашино", "🍨", 0xFF1D4ED8, "180 г", 180, false, searchKeywords = listOf("простоквашино сметана")),

    MagnitSku("tomato_weighted", "tomato", "Томаты", "Томаты красные грунтовые свежие, весовые (1 кг)", "Фреш / Магнит", "🍅", 0xFFDC2626, "на вес", 1000, true, minPurchaseGrams = 150, weighStepGrams = 50, searchKeywords = listOf("томаты", "помидоры")),
    MagnitSku("tomato_plum_500", "tomato", "Томаты", "Томаты сливовидные красные в лотке, 500 г", "Магнит Свежий", "🍅", 0xFFB91C1C, "500 г", 500, false, searchKeywords = listOf("томаты сливовидные")),
    MagnitSku("tomato_cherry_250", "tomato", "Томаты", "Томаты Черри красные в стакане, 250 г", "Магнит Свежий", "🍒", 0xFFE11D48, "250 г", 250, false, searchKeywords = listOf("черри")),

    MagnitSku("cheese_150", "cheese", "Сыр", "Сыр полутвёрдый «Российский» 50% «Магнит», 150 г", "Магнит", "🧀", 0xFFEAB308, "150 г", 150, false, searchKeywords = listOf("сыр российский", "сыр")),
    MagnitSku("cheese_holland_200", "cheese", "Сыр", "Сыр полутвёрдый «Голландский» 45% «Магнит», 200 г", "Магнит", "🧀", 0xFFCA8A04, "200 г", 200, false, searchKeywords = listOf("сыр голландский")),
    MagnitSku("cheese_premium_300", "cheese", "Сыр", "Сыр твёрдый выдержанный нарезка «Магнит», 300 г", "Магнит", "🧀", 0xFFD97706, "300 г", 300, false, searchKeywords = listOf("сыр выдержанный")),

    MagnitSku("oil_900", "oil", "Масло", "Масло подсолнечное рафинированное «Магнит», 900 мл", "Магнит", "🫗", 0xFFD97706, "900 мл", 900, false, searchKeywords = listOf("масло подсолнечное", "подсолнечное")),
    MagnitSku("oil_myprice_900", "oil", "Масло", "Масло подсолнечное рафинированное «Моя цена», 900 мл", "Моя цена", "🫗", 0xFF65A30D, "900 мл", 900, false, searchKeywords = listOf("масло моя цена")),
    MagnitSku("oil_sloboda_1000", "oil", "Масло", "Масло подсолнечное «Слобода» рафинированное, 1 л", "Слобода", "🌻", 0xFF16A34A, "1 л", 1000, false, searchKeywords = listOf("слобода")),

    MagnitSku("potato_weighted", "potato", "Картофель", "Картофель продовольственный свежий, весовой (1 кг)", "Фреш / Магнит", "🥔", 0xFFA16207, "на вес", 1000, true, minPurchaseGrams = 200, weighStepGrams = 100, searchKeywords = listOf("картофель", "картошка")),
    MagnitSku("potato_washed_2000", "potato", "Картофель", "Картофель мытый фасованный в сетке, 2 кг", "Магнит Свежий", "🥔", 0xFF854D0E, "2 кг", 2000, false, searchKeywords = listOf("картофель мытый")),

    MagnitSku("onion_weighted", "onion", "Лук", "Лук репчатый свежий урожай, весовой (1 кг)", "Фреш / Магнит", "🧅", 0xFFB45309, "на вес", 1000, true, minPurchaseGrams = 100, weighStepGrams = 50, searchKeywords = listOf("лук")),
    MagnitSku("onion_red_500", "onion", "Лук", "Лук красный салатный в сетке, 500 г", "Магнит Свежий", "🧅", 0xFF9333EA, "500 г", 500, false, searchKeywords = listOf("лук красный")),

    MagnitSku("carrot_weighted", "carrot", "Морковь", "Морковь столовая мытая, весовая (1 кг)", "Фреш / Магнит", "🥕", 0xFFEA580C, "на вес", 1000, true, minPurchaseGrams = 100, weighStepGrams = 50, searchKeywords = listOf("морковь")),
    MagnitSku("carrot_pack_1000", "carrot", "Морковь", "Морковь мытая в пакете «Магнит Свежий», 1 кг", "Магнит Свежий", "🥕", 0xFFC2410C, "1 кг", 1000, false, searchKeywords = listOf("морковь в пакете")),

    MagnitSku("cabbage_weighted", "cabbage", "Капуста", "Капуста белокочанная свежая, весовая (1 кг)", "Фреш / Магнит", "🥬", 0xFF16A34A, "на вес", 1000, true, minPurchaseGrams = 300, weighStepGrams = 100, searchKeywords = listOf("капуста")),
    MagnitSku("cabbage_peking_weighted", "cabbage", "Капуста", "Капуста пекинская свежая, весовая (1 кг)", "Фреш / Магнит", "🥬", 0xFF22C55E, "на вес", 1000, true, minPurchaseGrams = 300, weighStepGrams = 100, searchKeywords = listOf("капуста пекинская")),

    MagnitSku("cucumber_weighted", "cucumber", "Огурцы", "Огурцы среднеплодные гладкие, весовые (1 кг)", "Фреш / Магнит", "🥒", 0xFF15803D, "на вес", 1000, true, minPurchaseGrams = 150, weighStepGrams = 50, searchKeywords = listOf("огурцы")),
    MagnitSku("cucumber_short_450", "cucumber", "Огурцы", "Огурцы короткоплодные пупырчатые в лотке, 450 г", "Магнит Свежий", "🥒", 0xFF166534, "450 г", 450, false, searchKeywords = listOf("огурцы короткоплодные")),

    MagnitSku("buckwheat_800", "buckwheat", "Гречка", "Крупа гречневая ядрица «Моя цена», 800 г", "Моя цена", "🤎", 0xFF78350F, "800 г", 800, false, searchKeywords = listOf("гречка", "гречневая")),
    MagnitSku("buckwheat_magnit_800", "buckwheat", "Гречка", "Крупа гречневая ядрица экстра «Магнит», 800 г", "Магнит", "🤎", 0xFF92400E, "800 г", 800, false, searchKeywords = listOf("гречка экстра")),

    MagnitSku("oats_400", "oats", "Овсянка", "Хлопья овсяные «Геркулес» «Магнит», 400 г", "Магнит", "🥣", 0xFFD97706, "400 г", 400, false, searchKeywords = listOf("овсяные", "геркулес")),
    MagnitSku("oats_myprice_400", "oats", "Овсянка", "Хлопья овсяные «Моя цена», 400 г", "Моя цена", "🥣", 0xFF65A30D, "400 г", 400, false, searchKeywords = listOf("овсяные моя цена")),

    MagnitSku("peas_700", "peas", "Горох", "Горох колотый шлифованный «Моя цена», 700 г", "Моя цена", "🟡", 0xFFCA8A04, "700 г", 700, false, searchKeywords = listOf("горох")),
    MagnitSku("peas_magnit_800", "peas", "Горох", "Горох жёлтый колотый «Магнит», 800 г", "Магнит", "🟡", 0xFFEAB308, "800 г", 800, false, searchKeywords = listOf("горох жёлтый")),

    MagnitSku("pasta_450", "pasta", "Макароны", "Макаронные изделия «Перья» «Магнит», 450 г", "Магнит", "🍝", 0xFFD97706, "450 г", 450, false, searchKeywords = listOf("макароны", "перья")),
    MagnitSku("pasta_spirals_450", "pasta", "Макароны", "Макаронные изделия «Спирали» «Моя цена», 450 г", "Моя цена", "🌀", 0xFF65A30D, "450 г", 450, false, searchKeywords = listOf("спирали")),
    MagnitSku("pasta_makfa_450", "pasta", "Макароны", "Макаронные изделия «Макфа» витки, 450 г", "Макфа", "🍝", 0xFFDC2626, "450 г", 450, false, searchKeywords = listOf("макфа")),

    MagnitSku("salt_1000", "salt", "Соль", "Соль пищевая выварочная «Моя цена», 1 кг", "Моя цена", "🧂", 0xFF475569, "1 кг", 1000, false, searchKeywords = listOf("соль")),
    MagnitSku("salt_iodized_1000", "salt", "Соль", "Соль пищевая йодированная «Магнит», 1 кг", "Магнит", "🧂", 0xFF0284C7, "1 кг", 1000, false, searchKeywords = listOf("соль йодированная")),
    MagnitSku("pepper_20", "pepper", "Перец", "Перец чёрный молотый «Магнит», 20 г", "Магнит", "🌶️", 0xFF334155, "20 г", 20, false, searchKeywords = listOf("перец молотый", "перец чёрный")),
    MagnitSku("pepper_myprice_20", "pepper", "Перец", "Перец чёрный молотый «Моя цена», 20 г", "Моя цена", "🌶️", 0xFF65A30D, "20 г", 20, false, searchKeywords = listOf("перец моя цена")),

    MagnitSku("chicken_thigh_700", "chicken_thigh", "Куриное бедро", "Бедро цыплёнка-бройлера охлаждённое «Магнит Свежий», 700 г", "Магнит Свежий", "🍗", 0xFFEA580C, "700 г", 700, false, searchKeywords = listOf("бедро куриное", "курица")),
    MagnitSku("chicken_thigh_fillet_650", "chicken_thigh", "Куриное бедро", "Филе бедра цыплёнка без кости «Петелинка», 650 г", "Петелинка", "🍗", 0xFFDC2626, "650 г", 650, false, searchKeywords = listOf("филе бедра")),
    MagnitSku("chicken_fillet_600", "chicken_fillet", "Куриное филе", "Филе грудки цыплёнка охлаждённое «Магнит Свежий», 600 г", "Магнит Свежий", "🥩", 0xFFE11D48, "600 г", 600, false, searchKeywords = listOf("филе куриное", "филе")),
    MagnitSku("chicken_fillet_petelinka_700", "chicken_fillet", "Куриное филе", "Филе грудки цыплёнка «Петелинка», 700 г", "Петелинка", "🥩", 0xFFBE123C, "700 г", 700, false, searchKeywords = listOf("петелинка филе")),
    MagnitSku("chicken_fillet_family_1000", "chicken_fillet", "Куриное филе", "Филе грудки цыплёнка семейная упаковка «Магнит Свежий», 1 кг", "Магнит Свежий", "🥩", 0xFF9F1239, "1 кг", 1000, false, searchKeywords = listOf("филе семейная")),

    MagnitSku("minced_meat_400", "minced_meat", "Фарш", "Фарш мясной «Домашний» охлаждённый «Магнит Свежий», 400 г", "Магнит Свежий", "🍖", 0xFFB91C1C, "400 г", 400, false, searchKeywords = listOf("фарш")),
    MagnitSku("minced_chicken_400", "minced_meat", "Фарш", "Фарш из филе куриной грудки «Магнит Свежий», 400 г", "Магнит Свежий", "🍖", 0xFFEA580C, "400 г", 400, false, searchKeywords = listOf("фарш куриный")),
    MagnitSku("minced_beef_800", "minced_meat", "Фарш", "Фарш говяжий охлаждённый «Магнит Свежий», 800 г", "Магнит Свежий", "🍖", 0xFF7F1D1D, "800 г", 800, false, searchKeywords = listOf("фарш говяжий")),

    MagnitSku("sausages_400", "sausages", "Сосиски", "Сосиски варёные «Молочные» «Магнит», 400 г", "Магнит", "🌭", 0xFFDC2626, "400 г", 400, false, searchKeywords = listOf("сосиски")),
    MagnitSku("sausages_myprice_400", "sausages", "Сосиски", "Сосиски «Классические» «Моя цена», 400 г", "Моя цена", "🌭", 0xFF65A30D, "400 г", 400, false, searchKeywords = listOf("сосиски моя цена")),

    MagnitSku("milk_900", "milk", "Молоко", "Молоко пастеризованное 2.5% «Моя цена», 900 мл", "Моя цена", "🥛", 0xFF0284C7, "900 мл", 900, false, searchKeywords = listOf("молоко")),
    MagnitSku("milk_32_900", "milk", "Молоко", "Молоко ультрапастеризованное 3.2% «Магнит», 950 мл", "Магнит", "🥛", 0xFF1D4ED8, "950 мл", 950, false, searchKeywords = listOf("молоко 3.2")),
    MagnitSku("water_1500", "water", "Вода", "Вода питьевая негазированная «Магнит», 1.5 л", "Магнит", "💧", 0xFF0284C7, "1.5 л", 1500, false, searchKeywords = listOf("вода питьевая", "вода")),
    MagnitSku("water_myprice_1500", "water", "Вода", "Вода питьевая негазированная «Моя цена», 1.5 л", "Моя цена", "💧", 0xFF0EA5E9, "1.5 л", 1500, false, searchKeywords = listOf("вода моя цена")),
    MagnitSku("juice_1000", "juice", "Сок / Морс", "Нектар / морс фруктово-ягодный «Магнит», 1 л", "Магнит", "🧃", 0xFFEA580C, "1 л", 1000, false, searchKeywords = listOf("сок", "нектар", "морс")),
    MagnitSku("cottage_cheese_200", "cottage_cheese", "Творог", "Творог рассыпчатый 5% «Магнит», 200 г", "Магнит", "🧀", 0xFF0369A1, "200 г", 200, false, searchKeywords = listOf("творог")),
    MagnitSku("cottage_cheese_9_200", "cottage_cheese", "Творог", "Творог 9% «Моя цена», 200 г", "Моя цена", "🧀", 0xFF65A30D, "200 г", 200, false, searchKeywords = listOf("творог 9%")),
    MagnitSku("bread_400", "bread", "Хлеб", "Хлеб пшеничный нарезной «Пекарня Магнит», 400 г", "Пекарня Магнит", "🍞", 0xFFB45309, "400 г", 400, false, searchKeywords = listOf("хлеб")),
    MagnitSku("bread_rye_350", "bread", "Хлеб", "Хлеб ржано-пшеничный «Дарницкий» нарезка, 350 г", "Магнит", "🍞", 0xFF78350F, "350 г", 350, false, searchKeywords = listOf("дарницкий")),
    MagnitSku("tomato_paste_250", "tomato_paste", "Томатная паста", "Паста томатная 25% «Магнит», 250 г", "Магнит", "🥫", 0xFFDC2626, "250 г", 250, false, searchKeywords = listOf("томатная паста")),
    MagnitSku("tomato_paste_140", "tomato_paste", "Томатная паста", "Паста томатная «Помидорка» 25%, 140 г", "Помидорка", "🥫", 0xFFB91C1C, "140 г", 140, false, searchKeywords = listOf("помидорка"))
)

private data class DishBaseTemplate(
    val dishTypeKey: String,
    val dishTypeTitle: String,
    val subGroupKey: String,
    val subGroupTitle: String,
    val baseName: String,
    val mainSlot: String,
    val category: String,
    val cookMinutes: Int,
    val baseGrams: Int,
    val emoji: String,
    val accentHex: Long,
    val badge: String,
    val aliases: List<String>,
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
        DishBaseTemplate("soups", "Супы", "borsch", "Борщ", "Борщ", "cabbage", "Супы", 50, 140, "🍲", 0xFFDC2626, "Красный домашний борщ", listOf("борщ", "суп", "красный борщ", "капуста"), "Нашинкуйте капусту, подготовьте овощи с томатной пастой и варите на медленном огне до насыщенного вкуса."),
        DishBaseTemplate("soups", "Супы", "tom_yam", "Том ям", "Том ям", "tomato", "Супы", 30, 140, "🍜", 0xFFEA580C, "Пряный суп том ям", listOf("том ям", "суп", "острый суп", "томаты", "рис"), "Обжарьте томаты, лук и перец, влейте бульон и добавьте основу до яркого кисло-пряного вкуса."),
        DishBaseTemplate("soups", "Супы", "pea_soup", "Гороховый суп", "Гороховый суп", "peas", "Супы", 45, 110, "🥣", 0xFFCA8A04, "Наваристый суп", listOf("суп", "горох", "гороховый"), "Сварите колотый горох в кастрюле с водой, добавьте овощи и томите до мягкости."),
        DishBaseTemplate("sandwiches", "Бутерброды", "sandwich_hot", "Горячие бутерброды", "Горячий бутерброд", "bread", "Быстрое", 10, 90, "🥪", 0xFFD97706, "Быстрый перекус", listOf("бутерброд", "бутерброды", "тост", "хлеб", "сыр"), "Подрумяньте ломтики хлеба, выложите начинку и прогрейте до расплавления сыра."),
        DishBaseTemplate("sandwiches", "Бутерброды", "sandwich_fresh", "Сытные бутерброды", "Сытный бутерброд", "bread", "Завтрак", 8, 95, "🥖", 0xFFCA8A04, "Сытный бутерброд", listOf("бутерброд", "бутерброды", "хлеб", "огурец", "томаты"), "Намажьте хлеб мягкой основой, добавьте свежие овощи и топпинг."),
        DishBaseTemplate("drinks", "Напитки", "drink_milk", "Молочные напитки", "Молочный коктейль / напиток", "milk", "Напитки", 5, 250, "🥛", 0xFF0284C7, "Освежающий напиток", listOf("напиток", "напитки", "молоко", "коктейль"), "Охладите молоко и взбейте или смешайте с добавкой до однородности."),
        DishBaseTemplate("drinks", "Напитки", "drink_juice", "Морсы и соки", "Домашний морс / напиток", "juice", "Напитки", 5, 250, "🧃", 0xFFEA580C, "Фруктовый напиток", listOf("напиток", "напитки", "сок", "морс", "вода"), "Разведите или охладите основу, добавьте воду или кусочки свежих плодов по вкусу."),
        DishBaseTemplate("porridge", "Каши", "buckwheat", "Гречка", "Гречка", "buckwheat", "Сытное", 30, 120, "🍲", 0xFF78350F, "Гречневая каша", listOf("гречка", "гречневая", "каша"), "Промойте крупу и сварите до рассыпчатости в подсоленной воде (1:2)."),
        DishBaseTemplate("porridge", "Каши", "oats", "Овсянка", "Овсянка", "oats", "Завтрак", 12, 90, "🌾", 0xFF65A30D, "Овсяная каша", listOf("овсянка", "геркулес", "каша", "завтрак"), "Всыпьте овсяные хлопья в горячую жидкость и варите 5–7 минут, помешивая."),
        DishBaseTemplate("rice_dishes", "Плов и рис", "plov", "Плов", "Плов", "rice", "Сытное", 35, 130, "🍛", 0xFFD97706, "Домашний плов", listOf("плов", "рис", "морковь", "лук"), "Обжарьте мясо, лук и морковь, всыпьте промытый рис и томите под крышкой до готовности."),
        DishBaseTemplate("pasta", "Макароны", "pasta_classic", "Макароны", "Макароны", "pasta", "Быстрое", 20, 130, "🍝", 0xFFEA580C, "Горячая паста", listOf("макароны", "паста", "перья", "спирали"), "Отварите макароны в кипящей подсоленной воде до состояния al dente."),
        DishBaseTemplate("potato", "Картофель", "potato_home", "Картофель", "Картофель", "potato", "Сытное", 35, 220, "🥔", 0xFFA16207, "Домашний картофель", listOf("картофель", "картошка", "жареная", "пюре"), "Очистите картофель, нарежьте ровными кусочками и обжарьте или отварите."),
        DishBaseTemplate("breakfast", "Завтраки", "eggs_scramble", "Яичница-болтунья", "Яичница-болтунья", "eggs", "Завтрак", 12, 160, "🍳", 0xFFEAB308, "Сковорода на завтрак", listOf("яичница", "яйца", "омлет", "болтунья", "завтрак"), "Взбейте яйца со щепоткой соли и аккуратно прогрейте на сковороде до нежной текстуры."),
        DishBaseTemplate("veggie_stew", "Тушёное", "cabbage_stew", "Капуста тушёная", "Капуста тушёная", "cabbage", "Без мяса", 35, 240, "🥬", 0xFF16A34A, "Овощное тушение", listOf("капуста", "тушёная", "постное", "овощи"), "Нашинкуйте капусту и тушите на слабом огне с добавлением масла и воды.")
    )

    val proteins = listOf(
        ProteinAddon("с куриным бедром", "chicken_thigh", 240, false),
        ProteinAddon("с куриным филе", "chicken_fillet", 260, false),
        ProteinAddon("с мясным фаршем", "minced_meat", 250, false),
        ProteinAddon("с сосисками", "sausages", 160, false),
        ProteinAddon("с яйцом", "eggs", 140, true),
        ProteinAddon("с сыром", "cheese", 90, true),
        ProteinAddon("с творогом", "cottage_cheese", 140, true),
        ProteinAddon("постный вариант", null, 0, true)
    )

    val saucesAndVeggies = listOf(
        VeggieSauceAddon("в томатном соусе с луком", listOf("tomato_paste", "onion", "tomato"), 90),
        VeggieSauceAddon("со сметаной и луком", listOf("sour_cream", "onion", "cheese"), 85),
        VeggieSauceAddon("с морковью и луком", listOf("carrot", "onion", "tomato"), 95),
        VeggieSauceAddon("со свежими томатами и огурцом", listOf("tomato", "cucumber", "cheese"), 110),
        VeggieSauceAddon("на молоке с хрустящим хлебом", listOf("milk", "bread", "cheese"), 95),
        VeggieSauceAddon("с томатами и сыром", listOf("tomato", "cheese", "cucumber"), 100),
        VeggieSauceAddon("с хрустящим хлебом и сметаной", listOf("bread", "sour_cream", "tomato"), 90),
        VeggieSauceAddon("с луком и чёрным перцем", listOf("onion", "pepper", "carrot"), 85)
    )

    val list = ArrayList<RecipeItem>(640)
    var idCounter = 1

    for (b in bases) {
        for (p in proteins) {
            for (s in saucesAndVeggies) {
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

                addIng(b.mainSlot, b.baseGrams)
                if (b.subGroupKey == "borsch") {
                    addIng("potato", 110)
                    addIng("carrot", 70)
                    addIng("onion", 60)
                    addIng("tomato_paste", 35)
                } else if (b.subGroupKey == "tom_yam") {
                    addIng("rice", 80)
                    addIng("onion", 60)
                    addIng("pepper", 4)
                } else if (b.subGroupKey == "plov") {
                    addIng("carrot", 75)
                    addIng("onion", 60)
                } else if (b.dishTypeKey == "drinks") {
                    addIng("water", 150)
                }

                if (p.slot != null && p.grams > 0) {
                    addIng(p.slot, p.grams)
                }
                for (extraSlot in s.extraSlots) {
                    val g = when (extraSlot) {
                        "pepper" -> 3
                        "salt" -> 4
                        "cheese" -> 75
                        "sour_cream" -> 70
                        "tomato_paste" -> 45
                        "bread" -> 80
                        else -> s.extraGrams
                    }
                    addIng(extraSlot, g)
                }
                if (b.dishTypeKey != "drinks") {
                    addIng("oil", 15)
                    addIng("salt", 4)
                }

                val effectiveCategory = when {
                    b.category in listOf("Завтрак", "Супы", "Напитки") -> b.category
                    p.isVegetarian && s.extraSlots.none { it in listOf("chicken_thigh", "chicken_fillet", "minced_meat", "sausages") } -> "Без мяса"
                    b.cookMinutes <= 20 && p.slot in listOf("eggs", "sausages", "cheese", null) -> "Быстрое"
                    else -> b.category
                }

                val title = "${b.baseName} ${p.label}, ${s.label}".replaceFirstChar { it.uppercase() }

                val steps = listOf(
                    b.methodText,
                    if (p.slot != null) {
                        "Подготовьте ингредиент «${p.label.removePrefix("с ").removePrefix("со ")}» и соедините с основой."
                    } else {
                        "Оставьте вариант без лишних добавок и сбалансируйте вкус."
                    },
                    "Добавьте «${s.label}» и доведите до готовности."
                )

                list.add(
                    RecipeItem(
                        id = idCounter++,
                        dishTypeKey = b.dishTypeKey,
                        dishTypeTitle = b.dishTypeTitle,
                        subGroupKey = b.subGroupKey,
                        subGroupTitle = b.subGroupTitle,
                        title = title,
                        category = effectiveCategory,
                        cookMinutes = b.cookMinutes + (s.extraSlots.size * 2),
                        baseServings = 1,
                        dishEmoji = b.emoji,
                        dishAccentHex = b.accentHex,
                        dishBadge = b.badge,
                        searchAliases = b.aliases,
                        ingredients = ingMap.values.toList(),
                        steps = steps
                    )
                )
            }
        }
    }

    return list
}
