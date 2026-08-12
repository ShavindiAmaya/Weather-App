data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    val hourly: HourlyData
)

data class HourlyData(
    val time: List<String>,
    val temperature_2m: List<Double>,
    val weather_code: List<Int>,
    val wind_speed_10m: List<Double>,
    val relative_humidity_2m: List<Double>
)