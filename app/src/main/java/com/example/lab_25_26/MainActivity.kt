package com.example.lab_25_26

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import timber.log.Timber

class MainActivity : AppCompatActivity() {
    private lateinit var rView: RecyclerView
    private lateinit var adapter: WeatherAdapter
    private val apiKey = "ff49fcd4d4a08aa6aafb6ea3de826464"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (Timber.treeCount == 0) Timber.plant(Timber.DebugTree())

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        rView = findViewById(R.id.r_view)
        rView.layoutManager = LinearLayoutManager(this)
        adapter = WeatherAdapter(this)
        rView.adapter = adapter

        // 3. Проверка значения WeatherStore.weathers (Task 2)
        if (WeatherStore.weathers != null) {
            Timber.d("Get data from WeatherStore")
            adapter.submitList(WeatherStore.weathers)
        } else {
            // 7. Проверка savedInstanceState (Task 1)
            if (savedInstanceState != null) {
                val json = savedInstanceState.getString("WEATHER_JSON")
                if (json != null) {
                    Timber.d("Get data from savedInstanceState: $json")
                    val weatherResponse = Gson().fromJson(json, WeatherResponse::class.java)
                    WeatherStore.weathers = weatherResponse.list
                    adapter.submitList(weatherResponse.list)
                }
            } else {
                Timber.d("Get data from Network")
                fetchWeather()
            }
        }
    }

    // 6. Переопределите метод onSaveInstanceState
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val currentList = adapter.currentList
        if (currentList.isNotEmpty()) {
            val json = Gson().toJson(WeatherResponse(currentList))
            outState.putString("WEATHER_JSON", json)
            Timber.d("Data saved to savedInstanceState")
        }
    }

    private fun fetchWeather() {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(WeatherApi::class.java)
        api.getForecast("Shklov", apiKey).enqueue(object : Callback<WeatherResponse> {
            override fun onResponse(call: Call<WeatherResponse>, response: Response<WeatherResponse>) {
                if (response.isSuccessful) {
                    val body = response.body()
                    // 3. Логирование получения данных (Task 1)
                    Timber.d("Network Response: ${Gson().toJson(body)}")
                    
                    val forecastList = body?.list
                    WeatherStore.weathers = forecastList
                    adapter.submitList(forecastList)
                }
            }

            override fun onFailure(call: Call<WeatherResponse>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
