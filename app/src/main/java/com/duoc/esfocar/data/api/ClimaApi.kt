package com.duoc.esfocar.data.api

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class ClimaActual(
    @SerializedName("temperature_2m") val temperatura: Double,
    @SerializedName("relative_humidity_2m") val humedad: Int,
    @SerializedName("precipitation") val precipitacion: Double,
    @SerializedName("wind_speed_10m") val viento: Double,
    @SerializedName("weather_code") val codigo: Int
)

data class PronosticoDiario(
    @SerializedName("time") val fechas: List<String>,
    @SerializedName("weather_code") val codigos: List<Int>,
    @SerializedName("temperature_2m_max") val maximas: List<Double>,
    @SerializedName("temperature_2m_min") val minimas: List<Double>,
    @SerializedName("precipitation_probability_max") val probabilidadLluvia: List<Int>
)

data class RespuestaClima(
    @SerializedName("current") val actual: ClimaActual,
    @SerializedName("daily") val diario: PronosticoDiario
)

interface ClimaApi {
    @GET("v1/forecast")
    suspend fun pronostico(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") actual: String = "temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m,weather_code",
        @Query("daily") diario: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max",
        @Query("timezone") zonaHoraria: String = "America/Santiago",
        @Query("forecast_days") dias: Int = 3
    ): RespuestaClima
}

object ClimaClient {
    const val URL_BASE = "https://api.open-meteo.com/"

    val api: ClimaApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ClimaApi::class.java)
    }
}
