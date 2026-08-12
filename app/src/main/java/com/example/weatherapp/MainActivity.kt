package com.example.weatherapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var etCity: EditText
    private lateinit var btnSearch: Button
    private lateinit var tvResult: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        etCity = findViewById(R.id.etCity)
        btnSearch = findViewById(R.id.btnSearch)
        tvResult = findViewById(R.id.tvResult)

        btnSearch.setOnClickListener {
            searchWeather()
        }
    }

    private fun searchWeather() {

        val cityName = etCity.text.toString().trim()

        if (cityName.isEmpty()) {
            Toast.makeText(
                this,
                "Please enter a city name",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        lifecycleScope.launch {

            try {

                // Step 1: Find the city's coordinates
                val locationResponse =
                    GeocodingRetrofitClient.geocodingApi.searchCity(cityName)

                val locations = locationResponse.results

                if (locations.isNullOrEmpty()) {

                    tvResult.text = "City not found."

                    return@launch
                }

                val location = locations[0]

                val latitude = location.latitude
                val longitude = location.longitude

                // Step 2: Get weather using the coordinates
                val weatherResponse =
                    RetrofitClient.weatherApi.getWeather(
                        latitude = latitude,
                        longitude = longitude,
                        hourly = "temperature_2m,weather_code,wind_speed_10m,relative_humidity_2m"
                    )

                val temperature =
                    weatherResponse.hourly.temperature_2m[0]

                val weatherCode =
                    weatherResponse.hourly.weather_code[0]

                val weatherDescription =
                    getWeatherDescription(weatherCode)

                val humidity =
                    weatherResponse.hourly.relative_humidity_2m[0]

                val windSpeed =
                    weatherResponse.hourly.wind_speed_10m[0]

                // Step 3: Display the result
                tvResult.text = """
                    City: ${location.name}
                    Country: ${location.country ?: "Unknown"}
                    
                    Temperature: $temperature °C
                    
                    Weather: $weatherDescription
                    
                    Humidity: $humidity %
                    
                    Wind Speed: $windSpeed km/h
                """.trimIndent()

            } catch (e: Exception) {

                Toast.makeText(
                    this@MainActivity,
                    "Failed to get weather data",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun getWeatherDescription(weatherCode: Int): String {

        return when (weatherCode) {

            0 -> "Clear sky ☀️"

            1 -> "Mainly clear 🌤️"
            2 -> "Partly cloudy ⛅"
            3 -> "Overcast ☁️"

            45, 48 -> "Fog 🌫️"

            51, 53, 55 -> "Drizzle 🌦️"

            56, 57 -> "Freezing drizzle 🌧️"

            61, 63, 65 -> "Rain 🌧️"

            66, 67 -> "Freezing rain 🌧️"

            71, 73, 75 -> "Snow 🌨️"

            77 -> "Snow grains 🌨️"

            80, 81, 82 -> "Rain showers 🌦️"

            85, 86 -> "Snow showers 🌨️"

            95 -> "Thunderstorm ⛈️"

            96, 99 -> "Thunderstorm with hail ⛈️"

            else -> "Unknown weather"
        }
    }
}