package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.math.roundToLong

data class LiveNisabQuote(
    val currencyCode: String,
    val goldNisabAmount: Long,
    val silverNisabAmount: Long,
    val goldPerGramUsd: Double,
    val silverPerGramUsd: Double,
    val usdToCurrencyRate: Double,
    val sourceLabel: String
)

object NisabRateService {
    private const val GRAMS_PER_TROY_OUNCE = 31.1034768
    private const val GOLD_NISAB_GRAMS = 85.0
    private const val SILVER_NISAB_GRAMS = 595.0
    private const val FALLBACK_XAF_PER_USD = 615.0

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun fetchLiveNisab(currencyCode: String): Result<LiveNisabQuote> = withContext(Dispatchers.IO) {
        val targetCurrency = if (currencyCode.equals("USD", ignoreCase = true)) "USD" else "XAF"
        try {
            val goldOzUsd = fetchMetalPriceUsd("XAU")
            val silverOzUsd = fetchMetalPriceUsd("XAG")
            require(goldOzUsd > 0.0 && silverOzUsd > 0.0) { "Invalid metal prices received." }

            val fxResult = if (targetCurrency == "USD") 1.0 to true else fetchUsdToXafRate()
            val fxRate = fxResult.first
            val usedLiveFx = fxResult.second

            val goldPerGramUsd = goldOzUsd / GRAMS_PER_TROY_OUNCE
            val silverPerGramUsd = silverOzUsd / GRAMS_PER_TROY_OUNCE

            val goldNisab = (goldPerGramUsd * GOLD_NISAB_GRAMS * fxRate).roundToLong().coerceAtLeast(100L)
            val silverNisab = (silverPerGramUsd * SILVER_NISAB_GRAMS * fxRate).roundToLong().coerceAtLeast(100L)

            val source = if (targetCurrency == "USD" || usedLiveFx) {
                "Live spot · gold-api.com"
            } else {
                "Live metals · est. FX (~615 XAF/USD)"
            }

            Result.success(
                LiveNisabQuote(
                    currencyCode = targetCurrency,
                    goldNisabAmount = goldNisab,
                    silverNisabAmount = silverNisab,
                    goldPerGramUsd = goldPerGramUsd,
                    silverPerGramUsd = silverPerGramUsd,
                    usdToCurrencyRate = fxRate,
                    sourceLabel = source
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun fetchMetalPriceUsd(symbol: String): Double {
        val req = Request.Builder()
            .url("https://api.gold-api.com/price/$symbol")
            .header("Accept", "application/json")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw IllegalStateException("Metal API HTTP ${resp.code}")
            val body = resp.body?.string() ?: throw IllegalStateException("Empty metal response")
            return JSONObject(body).optDouble("price", 0.0)
        }
    }

    private fun fetchUsdToXafRate(): Pair<Double, Boolean> = try {
        val req = Request.Builder()
            .url("https://open.er-api.com/v6/latest/USD")
            .header("Accept", "application/json")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw IllegalStateException("FX API HTTP ${resp.code}")
            val body = resp.body?.string() ?: throw IllegalStateException("Empty FX response")
            val rate = JSONObject(body).getJSONObject("rates").optDouble("XAF", 0.0)
            if (rate > 100.0) rate to true else FALLBACK_XAF_PER_USD to false
        }
    } catch (_: Exception) {
        FALLBACK_XAF_PER_USD to false
    }
}
