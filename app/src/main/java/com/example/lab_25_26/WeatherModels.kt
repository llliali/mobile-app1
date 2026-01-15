package com.example.lab_25_26

import com.google.gson.annotations.SerializedName

// Модели данных
data class WeatherResponse(
    val list: List<ForecastItem>
)

data class ForecastItem(
    val dt: Long,
    val main: MainData,
    val weather: List<WeatherDescription>,
    @SerializedName("dt_txt") val dtTxt: String
)

data class MainData(
    val temp: Double
)

data class WeatherDescription(
    val description: String,
    val icon: String
)

