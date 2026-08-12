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

        // Case 1: Empty city name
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

                // Case 2: Invalid city
                if (locations.isNullOrEmpty()) {

                    tvResult.text = "City not found. Please enter a valid city name."

                    return@launch
                }

                val location = locations[0]

                val latitude = location.latitude
                val longitude = location.longitude

                // Step 2: Request weather data
                val weatherResponse =
                    RetrofitClient.weatherApi.getWeather(
                        latitude = latitude,
                        longitude = longitude,
                        hourly = "temperature_2m,weather_code,wind_speed_10m,relative_humidity_2m"
                    )

                // Case 4: API returned an unsuccessful response
                if (!weatherResponse.isSuccessful) {

                    tvResult.text =
                        "Unable to get weather data. Please try again later."

                    return@launch
                }

                val weatherData = weatherResponse.body()

                if (weatherData == null) {

                    tvResult.text =
                        "No weather data was received from the server."

                    return@launch
                }

                // Step 3: Extract weather information
                val temperature =
                    weatherData.hourly.temperature_2m[0]

                val weatherCode =
                    weatherData.hourly.weather_code[0]

                val weatherDescription =
                    getWeatherDescription(weatherCode)

                val humidity =
                    weatherData.hourly.relative_humidity_2m[0]

                val windSpeed =
                    weatherData.hourly.wind_speed_10m[0]

                // Step 4: Display weather information
                tvResult.text = """
                    City: ${location.name}
                    Country: ${location.country ?: "Unknown"}
                    
                    Temperature: $temperature °C
                    
                    Weather: $weatherDescription
                    
                    Humidity: $humidity %
                    
                    Wind Speed: $windSpeed km/h
                """.trimIndent()

            } catch (e: Exception) {

                // Case 3: Network error
                tvResult.text =
                    "Unable to connect to the weather service. Please check your internet connection."

                Toast.makeText(
                    this@MainActivity,
                    "Network error. Please check your connection.",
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