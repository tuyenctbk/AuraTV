package com.soloprono.auratv.feature.ambient.data

import android.content.Context
import com.soloprono.auratv.core.network.AuraNetworkClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos

/**
 * Ported AmbientDeck repository powered exclusively by free public APIs
 * (Open-Meteo, CoinGecko/Binance, OpenSky, MuffinLabs) and on-demand cached 4K artwork
 * plus a built-in zero-egress offline starter pack.
 */
class AmbientRepository(context: Context? = null) {

    private val forecastApi: OpenMeteoForecastApi by lazy {
        AuraNetworkClient.createRetrofitService("https://api.open-meteo.com/", OpenMeteoForecastApi::class.java, context)
    }
    private val airQualityApi: OpenMeteoAirQualityApi by lazy {
        AuraNetworkClient.createRetrofitService("https://air-quality-api.open-meteo.com/", OpenMeteoAirQualityApi::class.java, context)
    }
    private val coinGeckoApi: CoinGeckoApi by lazy {
        AuraNetworkClient.createRetrofitService("https://api.coingecko.com/", CoinGeckoApi::class.java, context)
    }
    private val binanceApi: BinanceApi by lazy {
        AuraNetworkClient.createRetrofitService("https://api.binance.com/", BinanceApi::class.java, context)
    }
    private val openSkyApi: OpenSkyApi by lazy {
        AuraNetworkClient.createRetrofitService("https://opensky-network.org/", OpenSkyApi::class.java, context)
    }
    private val historyApi: MuffinLabsApi by lazy {
        AuraNetworkClient.createRetrofitService("https://history.muffinlabs.com/", MuffinLabsApi::class.java, context)
    }

    suspend fun fetchWeather(latitude: Double, longitude: Double): AmbientWeatherData? = withContext(Dispatchers.IO) {
        try {
            coroutineScope {
                val forecastDef = async { forecastApi.getForecast(latitude, longitude) }
                val aqiDef = async {
                    try {
                        airQualityApi.getAirQuality(latitude, longitude)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        null
                    }
                }

                val forecast = forecastDef.await()
                val aqi = aqiDef.await()
                val current = forecast.current ?: return@coroutineScope null

                val currentTemp = current.temperature2m ?: 0.0
                val forecastDays = mutableListOf<AmbientDayForecast>()
                val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
                val cal = Calendar.getInstance()
                val times = forecast.daily?.time ?: emptyList()
                val codes = forecast.daily?.weatherCode ?: emptyList()
                val maxs = forecast.daily?.temperature2mMax ?: emptyList()
                val mins = forecast.daily?.temperature2mMin ?: emptyList()

                for (i in 0 until minOf(times.size, codes.size, maxs.size, mins.size)) {
                    val label = if (i == 0) "" else {
                        cal.add(Calendar.DAY_OF_YEAR, 1)
                        dayFormat.format(cal.time)
                    }
                    forecastDays.add(
                        AmbientDayForecast(
                            isToday = i == 0,
                            dayName = label,
                            weatherCode = codes[i],
                            maxTemp = maxs[i],
                            minTemp = mins[i]
                        )
                    )
                }

                AmbientWeatherData(
                    currentTemp = currentTemp,
                    apparentTemp = current.apparentTemperature ?: currentTemp,
                    humidity = current.relativeHumidity2m?.toInt() ?: 0,
                    windSpeed = current.windSpeed10m ?: 0.0,
                    weatherCode = current.weatherCode ?: 0,
                    isDay = (current.isDay ?: 1) == 1,
                    aqiUs = aqi?.current?.usAqi?.toInt() ?: 0,
                    aqiEu = aqi?.current?.europeanAqi?.toInt() ?: 0,
                    pm25 = aqi?.current?.pm25 ?: 0.0,
                    pm10 = aqi?.current?.pm10 ?: 0.0,
                    dailyMax = forecast.daily?.temperature2mMax?.firstOrNull() ?: currentTemp,
                    dailyMin = forecast.daily?.temperature2mMin?.firstOrNull() ?: currentTemp,
                    forecastDays = forecastDays
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchCryptoTickers(): List<AmbientCryptoTicker> = withContext(Dispatchers.IO) {
        try {
            val stablecoins = setOf("USDT", "USDC", "DAI", "FDUSD", "USDE", "TUSD", "USDS", "PYUSD")
            val items = coinGeckoApi.getTopCoins()
                .filter { (it.symbol ?: "").uppercase() !in stablecoins }
            if (items.isNotEmpty()) {
                return@withContext items.map { item ->
                    val price = item.currentPrice ?: 0.0
                    val change = item.priceChangePercentage24h ?: 0.0
                    val high = item.high24h ?: price
                    val low = item.low24h ?: price
                    val rawSpark = item.sparklineIn7d?.price
                    val spark = if (!rawSpark.isNullOrEmpty()) {
                        normalizeSparkline(rawSpark)
                    } else {
                        val denom = (1.0 + change / 100.0).let { if (abs(it) < 1e-6) 1.0 else it }
                        generateSparkline(price / denom, high, low, (high + low + price) / 3.0, price)
                    }
                    AmbientCryptoTicker(
                        symbol = (item.symbol ?: "COIN").uppercase(),
                        name = item.name ?: item.symbol ?: "Crypto",
                        priceUsd = price,
                        changePercent24h = change,
                        high24h = high,
                        low24h = low,
                        sparkline = spark
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Fallback to Binance public endpoint
        }

        try {
            val symbolsJson = "[\"BTCUSDT\",\"ETHUSDT\",\"SOLUSDT\",\"BNBUSDT\",\"DOGEUSDT\",\"ADAUSDT\",\"AVAXUSDT\",\"XRPUSDT\"]"
            val nameMap = mapOf(
                "BTCUSDT" to "Bitcoin",
                "ETHUSDT" to "Ethereum",
                "SOLUSDT" to "Solana",
                "BNBUSDT" to "BNB Chain",
                "DOGEUSDT" to "Dogecoin",
                "ADAUSDT" to "Cardano",
                "AVAXUSDT" to "Avalanche",
                "XRPUSDT" to "XRP"
            )
            binanceApi.get24hTickers(symbolsJson).map { item ->
                val price = item.lastPrice?.toDoubleOrNull() ?: 0.0
                val change = item.priceChangePercent?.toDoubleOrNull() ?: 0.0
                val high = item.highPrice?.toDoubleOrNull() ?: price
                val low = item.lowPrice?.toDoubleOrNull() ?: price
                val denom = (1.0 + change / 100.0).let { if (abs(it) < 1e-6) 1.0 else it }
                val open = item.openPrice?.toDoubleOrNull() ?: (price / denom)
                val avg = item.weightedAvgPrice?.toDoubleOrNull() ?: ((high + low + price) / 3.0)
                AmbientCryptoTicker(
                    symbol = item.symbol.removeSuffix("USDT"),
                    name = nameMap[item.symbol] ?: item.symbol.removeSuffix("USDT"),
                    priceUsd = price,
                    changePercent24h = change,
                    high24h = high,
                    low24h = low,
                    sparkline = generateSparkline(open, high, low, avg, price)
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchOverheadFlights(latitude: Double, longitude: Double): List<AmbientFlightState> = withContext(Dispatchers.IO) {
        try {
            val delta = 1.3
            val response = openSkyApi.getStates(
                lamin = (latitude - delta).coerceIn(-90.0, 90.0),
                lomin = (longitude - delta * 1.3).coerceIn(-180.0, 180.0),
                lamax = (latitude + delta).coerceIn(-90.0, 90.0),
                lomax = (longitude + delta * 1.3).coerceIn(-180.0, 180.0)
            )
            val parsed = mutableListOf<AmbientFlightState>()
            response.states?.forEach { row ->
                if (row.size >= 12) {
                    val icao = row[0] as? String ?: return@forEach
                    val rawCallsign = (row[1] as? String)?.trim().orEmpty()
                    val callsign = rawCallsign.ifEmpty { "FLT-${icao.takeLast(4).uppercase()}" }
                    val country = row[2] as? String ?: "Unknown"
                    val lon = (row[5] as? Number)?.toDouble() ?: return@forEach
                    val lat = (row[6] as? Number)?.toDouble() ?: return@forEach
                    val altMeters = (row[7] as? Number)?.toDouble() ?: return@forEach
                    val onGround = row[8] as? Boolean ?: false
                    val velMs = (row[9] as? Number)?.toDouble() ?: 0.0
                    val heading = (row[10] as? Number)?.toDouble() ?: 0.0
                    val vertRate = (row[11] as? Number)?.toDouble() ?: 0.0
                    if (!onGround && altMeters > 500.0) {
                        parsed.add(
                            AmbientFlightState(
                                icao24 = icao,
                                callsign = callsign,
                                originCountry = country,
                                altitudeMeters = altMeters,
                                altitudeFeet = altMeters * 3.28084,
                                velocityKmh = velMs * 3.6,
                                velocityKnots = velMs * 1.94384,
                                headingDegrees = heading,
                                latitude = lat,
                                longitude = lon,
                                verticalRate = vertRate
                            )
                        )
                    }
                }
            }
            parsed.sortedBy { flight ->
                val dLat = flight.latitude - latitude
                val dLon = (flight.longitude - longitude) * cos(Math.toRadians(latitude))
                dLat * dLat + dLon * dLon
            }.take(16)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchTodayInHistory(): List<AmbientHistoryItem> = withContext(Dispatchers.IO) {
        try {
            val response = historyApi.getTodayInHistory()
            val sensitiveKeywords = listOf(
                "massacre", "crucif", "behead", "genocide", "slaughter", "assassinat",
                "executed", "hanging", "lynch", "kill", "murder", "battle", "war ",
                "wars ", "bomb", "invasion", "riot", "died", "death", "suicide", "terror"
            )
            fun isFamilyFriendly(text: String): Boolean {
                val lower = text.lowercase()
                return sensitiveKeywords.none { it in lower }
            }
            val list = mutableListOf<AmbientHistoryItem>()
            response.data?.events?.filter { isFamilyFriendly(it.text.orEmpty()) }?.take(10)?.forEach { item ->
                val text = item.text.orEmpty()
                if (text.isNotBlank()) list.add(AmbientHistoryItem(item.year.orEmpty(), text, false))
            }
            response.data?.births?.filter { isFamilyFriendly(it.text.orEmpty()) }?.take(6)?.forEach { item ->
                val text = item.text.orEmpty()
                if (text.isNotBlank()) list.add(AmbientHistoryItem(item.year.orEmpty(), text, true))
            }
            list
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Curated collections. Note: [AmbientLandscapeCollection.OFFLINE_STARTER] renders
     * purely with zero-egress procedural shaders so Aura TV works offline right out of the box.
     * Streamed URLs use capped width (w=1920, q=80) to keep 2 GB RAM sticks fast and disk cache tiny.
     */
    fun getCuratedCollection(collection: AmbientLandscapeCollection): List<AmbientWallpaperItem> {
        return when (collection) {
            AmbientLandscapeCollection.OFFLINE_STARTER -> listOf(
                AmbientWallpaperItem("off1", "Obsidian Aurora Pulse", collection, null, "Built-in Offline Starter", listOf(0xFF0A192F, 0xFF0D2B3E, 0xFF05070B)),
                AmbientWallpaperItem("off2", "Midnight Ember Horizon", collection, null, "Built-in Offline Starter", listOf(0xFF2B1226, 0xFF140C1C, 0xFF050508)),
                AmbientWallpaperItem("off3", "Emerald Borealis Drift", collection, null, "Built-in Offline Starter", listOf(0xFF0A2A22, 0xFF091926, 0xFF04060A))
            )
            AmbientLandscapeCollection.MOUNTAINS -> listOf(
                AmbientWallpaperItem("m1", "Dolomite Alpine Summit", collection, "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=1920&q=80", "Luca Bravo"),
                AmbientWallpaperItem("m2", "Canadian Rocky Peaks", collection, "https://images.unsplash.com/photo-1486870591958-9b9d0d1dda99?auto=format&fit=crop&w=1920&q=80", "Kalen Emsley"),
                AmbientWallpaperItem("m3", "Mount Fuji First Light", collection, "https://images.unsplash.com/photo-1490806843957-31f4c9a91c65?auto=format&fit=crop&w=1920&q=80", "Tomek Baginski"),
                AmbientWallpaperItem("m4", "Patagonia Peaks", collection, "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1920&q=80", "Sean O.")
            )
            AmbientLandscapeCollection.COASTAL -> listOf(
                AmbientWallpaperItem("c1", "Pacific Ocean Sunset", collection, "https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=1920&q=80", "Pietro De Grandi"),
                AmbientWallpaperItem("c2", "Big Sur Cliffs", collection, "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=1920&q=80", "Shifaaz Shamrath"),
                AmbientWallpaperItem("c3", "Biarritz Sunset Tide", collection, "https://images.unsplash.com/photo-1518837695005-2083093ee35b?auto=format&fit=crop&w=1920&q=80", "Frank McKenna")
            )
            AmbientLandscapeCollection.FOREST -> listOf(
                AmbientWallpaperItem("f1", "Misty Alpine Forest", collection, "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=1920&q=80", "Kaley Dykstra"),
                AmbientWallpaperItem("f2", "Ancient Redwood Sunlight", collection, "https://images.unsplash.com/photo-1448375240586-882707db888b?auto=format&fit=crop&w=1920&q=80", "Casey Horner"),
                AmbientWallpaperItem("f3", "Emerald Bamboo Sanctuary", collection, "https://images.unsplash.com/photo-1511497584788-87676104235f?auto=format&fit=crop&w=1920&q=80", "Kazuend")
            )
            AmbientLandscapeCollection.NORDIC_AURORA -> listOf(
                AmbientWallpaperItem("a1", "Nordic Emerald Aurora", collection, "https://images.unsplash.com/photo-1517411032315-54ef2cb783bb?auto=format&fit=crop&w=1920&q=80", "Jonatan Pie"),
                AmbientWallpaperItem("a2", "Lofoten Polar Lights", collection, "https://images.unsplash.com/photo-1531366936337-7c912a4589a7?auto=format&fit=crop&w=1920&q=80", "Vincent Guth"),
                AmbientWallpaperItem("a3", "Tromso Arctic Aurora", collection, "https://images.unsplash.com/photo-1483347756197-71ef80e95f73?auto=format&fit=crop&w=1920&q=80", "Benjamin Davies")
            )
            AmbientLandscapeCollection.DESERT_CANYONS -> listOf(
                AmbientWallpaperItem("d1", "Grand Canyon Light", collection, "https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?auto=format&fit=crop&w=1920&q=80", "Alan Carrillo"),
                AmbientWallpaperItem("d2", "Sahara Sunset Dunes", collection, "https://images.unsplash.com/photo-1509316975850-ff9c5deb0cd9?auto=format&fit=crop&w=1920&q=80", "Jeremy Bishop"),
                AmbientWallpaperItem("d3", "Antelope Sandstone Glow", collection, "https://images.unsplash.com/photo-1473580044384-7ba9967e16a0?auto=format&fit=crop&w=1920&q=80", "Justin Kauffman")
            )
            AmbientLandscapeCollection.LAKES -> listOf(
                AmbientWallpaperItem("l1", "Moraine Lake Turquoise", collection, "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=1920&q=80", "Kalen Emsley"),
                AmbientWallpaperItem("l2", "Lake Bled Morning Mist", collection, "https://images.unsplash.com/photo-1439853941329-a9f1a9dd62ff?auto=format&fit=crop&w=1920&q=80", "Neven Krcmarek"),
                AmbientWallpaperItem("l3", "Mirror Lake Reflection", collection, "https://images.unsplash.com/photo-1470770841072-f978cf4d019e?auto=format&fit=crop&w=1920&q=80", "Luca Bravo")
            )
            AmbientLandscapeCollection.GOLDEN_HOUR -> listOf(
                AmbientWallpaperItem("g1", "Tuscan Hills Sunset", collection, "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=1920&q=80", "Luca Bravo"),
                AmbientWallpaperItem("g2", "Lavender Horizon", collection, "https://images.unsplash.com/photo-1499002238440-d264edd596ec?auto=format&fit=crop&w=1920&q=80", "David Monaghan"),
                AmbientWallpaperItem("g3", "Golden Meadow Twilight", collection, "https://images.unsplash.com/photo-1470240731273-7821a6eeb6bd?auto=format&fit=crop&w=1920&q=80", "Christian Joudrey")
            )
            AmbientLandscapeCollection.AERIAL -> listOf(
                AmbientWallpaperItem("ae1", "Barrier Reef Atoll", collection, "https://images.unsplash.com/photo-1544551763-46a013bb70d5?auto=format&fit=crop&w=1920&q=80", "Caleb Jones"),
                AmbientWallpaperItem("ae2", "Alpine Valley Panorama", collection, "https://images.unsplash.com/photo-1426604966848-d7adac402bff?auto=format&fit=crop&w=1920&q=80", "Andreas Gucklhorn")
            )
        }
    }

    internal fun generateSparkline(open: Double, high: Double, low: Double, avg: Double, last: Double): List<Float> {
        val range = (high - low).coerceAtLeast(0.000001)
        fun norm(v: Double): Float = (((v - low) / range).toFloat()).coerceIn(0.05f, 0.95f)
        return listOf(
            norm(open),
            norm(open * 0.7 + avg * 0.3),
            if (last >= open) norm(low + (avg - low) * 0.5) else norm(high - (high - avg) * 0.5),
            norm(avg),
            if (last >= open) norm(high) else norm(low),
            norm(avg * 0.4 + last * 0.6),
            norm(last * 0.85 + avg * 0.15),
            norm(last)
        )
    }

    internal fun normalizeSparkline(prices: List<Double>): List<Float> {
        if (prices.isEmpty()) return emptyList()
        val targetCount = 14
        val sampled = if (prices.size <= targetCount) {
            prices
        } else {
            val step = prices.size.toDouble() / targetCount
            (0 until targetCount).map { i -> prices[(i * step).toInt().coerceIn(0, prices.size - 1)] }
        }
        val min = sampled.minOrNull() ?: 0.0
        val max = sampled.maxOrNull() ?: 1.0
        val range = if (max > min) max - min else 1.0
        return sampled.map { p -> (0.1f + ((p - min) / range).toFloat() * 0.8f).coerceIn(0.1f, 0.9f) }
    }
}
