package com.soloprono.auratv.feature.ambient.data

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Query

data class OpenMeteoForecastResponse(
    @Json(name = "current") val current: OpenMeteoCurrent? = null,
    @Json(name = "daily") val daily: OpenMeteoDaily? = null
)

data class OpenMeteoCurrent(
    @Json(name = "temperature_2m") val temperature2m: Double? = null,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: Double? = null,
    @Json(name = "apparent_temperature") val apparentTemperature: Double? = null,
    @Json(name = "is_day") val isDay: Int? = null,
    @Json(name = "weather_code") val weatherCode: Int? = null,
    @Json(name = "wind_speed_10m") val windSpeed10m: Double? = null
)

data class OpenMeteoDaily(
    @Json(name = "time") val time: List<String>? = null,
    @Json(name = "weather_code") val weatherCode: List<Int>? = null,
    @Json(name = "temperature_2m_max") val temperature2mMax: List<Double>? = null,
    @Json(name = "temperature_2m_min") val temperature2mMin: List<Double>? = null
)

data class OpenMeteoAirQualityResponse(
    @Json(name = "current") val current: OpenMeteoAirQualityCurrent? = null
)

data class OpenMeteoAirQualityCurrent(
    @Json(name = "european_aqi") val europeanAqi: Double? = null,
    @Json(name = "us_aqi") val usAqi: Double? = null,
    @Json(name = "pm10") val pm10: Double? = null,
    @Json(name = "pm2_5") val pm25: Double? = null
)

data class BinanceTickerResponse(
    @Json(name = "symbol") val symbol: String,
    @Json(name = "lastPrice") val lastPrice: String? = null,
    @Json(name = "priceChangePercent") val priceChangePercent: String? = null,
    @Json(name = "highPrice") val highPrice: String? = null,
    @Json(name = "lowPrice") val lowPrice: String? = null,
    @Json(name = "openPrice") val openPrice: String? = null,
    @Json(name = "weightedAvgPrice") val weightedAvgPrice: String? = null
)

data class CoinGeckoMarketItem(
    @Json(name = "symbol") val symbol: String? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "current_price") val currentPrice: Double? = null,
    @Json(name = "price_change_percentage_24h") val priceChangePercentage24h: Double? = null,
    @Json(name = "high_24h") val high24h: Double? = null,
    @Json(name = "low_24h") val low24h: Double? = null,
    @Json(name = "sparkline_in_7d") val sparklineIn7d: CoinGeckoSparkline? = null
)

data class CoinGeckoSparkline(
    @Json(name = "price") val price: List<Double>? = null
)

data class OpenSkyResponse(
    @Json(name = "time") val time: Long? = null,
    @Json(name = "states") val states: List<List<Any?>>? = null
)

data class MuffinLabsHistoryResponse(
    @Json(name = "date") val date: String? = null,
    @Json(name = "data") val data: MuffinLabsData? = null
)

data class MuffinLabsData(
    @Json(name = "Events") val events: List<MuffinLabsEventItem>? = null,
    @Json(name = "Births") val births: List<MuffinLabsEventItem>? = null
)

data class MuffinLabsEventItem(
    @Json(name = "year") val year: String? = null,
    @Json(name = "text") val text: String? = null
)

interface OpenMeteoForecastApi {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min",
        @Query("timezone") timezone: String = "auto"
    ): OpenMeteoForecastResponse
}

interface OpenMeteoAirQualityApi {
    @GET("v1/air-quality")
    suspend fun getAirQuality(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "european_aqi,us_aqi,pm10,pm2_5"
    ): OpenMeteoAirQualityResponse
}

interface BinanceApi {
    @GET("api/v3/ticker/24hr")
    suspend fun get24hTickers(@Query("symbols") symbolsJsonArray: String): List<BinanceTickerResponse>
}

interface CoinGeckoApi {
    @GET("api/v3/coins/markets")
    suspend fun getTopCoins(
        @Query("vs_currency") vsCurrency: String = "usd",
        @Query("order") order: String = "market_cap_desc",
        @Query("per_page") perPage: Int = 10,
        @Query("page") page: Int = 1,
        @Query("sparkline") sparkline: Boolean = true,
        @Query("price_change_percentage") priceChangePercentage: String = "24h"
    ): List<CoinGeckoMarketItem>
}

interface OpenSkyApi {
    @GET("api/states/all")
    suspend fun getStates(
        @Query("lamin") lamin: Double,
        @Query("lomin") lomin: Double,
        @Query("lamax") lamax: Double,
        @Query("lomax") lomax: Double
    ): OpenSkyResponse
}

interface MuffinLabsApi {
    @GET("date")
    suspend fun getTodayInHistory(): MuffinLabsHistoryResponse
}
