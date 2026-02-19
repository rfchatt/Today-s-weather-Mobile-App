package com.example.api_practice2

import android.os.Bundle
import android.annotation.SuppressLint
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.material.button.MaterialButton
import android.widget.Toast
import org.json.JSONObject
import java.net.URL
import kotlin.concurrent.thread

class MainActivity2 : AppCompatActivity() {

    private lateinit var txt_name: TextView
    private lateinit var txt_email: TextView
    private lateinit var txt_temperature: TextView
    private lateinit var txt_wind: TextView
    private lateinit var txt_humidity: TextView
    private lateinit var txt_rain: TextView

    private lateinit var txt_windRabat: TextView
    private lateinit var txt_humidityRabat: TextView
    private lateinit var txt_rainRabat: TextView

    private lateinit var txt_windCasa: TextView
    private lateinit var txt_humidityCasa: TextView
    private lateinit var txt_rainCasa: TextView

    private lateinit var txt_windMarr: TextView
    private lateinit var txt_humidityMarr: TextView
    private lateinit var txt_rainMarr: TextView
    private lateinit var txt_tempRabat: TextView
    private lateinit var txt_tempCasa: TextView
    private lateinit var txt_tempMarr: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main2)

        val spinner: Spinner = findViewById(R.id.citySpinner)
        val cities = resources.getStringArray(R.array.cities_array)

        val adapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            cities
        ) {
            override fun isEnabled(position: Int): Boolean {
                return position != 0
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getDropDownView(position, convertView, parent)
                val tv = view as TextView
                if (position == 0) {
                    tv.setTextColor(Color.GRAY)
                } else {
                    tv.setTextColor(Color.WHITE)
                }
                return view
            }
        }

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        // Initialize UI elements
        txt_name = findViewById(R.id.txt_name)
        txt_email = findViewById(R.id.txt_email)
        txt_temperature = findViewById(R.id.txt_temperature)
        txt_wind = findViewById(R.id.txt_wind)
        txt_humidity = findViewById(R.id.txt_humidity)
        txt_rain = findViewById(R.id.txt_rain)

        txt_windRabat = findViewById(R.id.txt_windRabat)
        txt_windCasa = findViewById(R.id.txt_windCasa)
        txt_windMarr = findViewById(R.id.txt_windMarr)

        txt_humidityRabat = findViewById(R.id.txt_humidityRabat)
        txt_humidityCasa = findViewById(R.id.txt_humidityCasa)
        txt_humidityMarr = findViewById(R.id.txt_humidityMarr)

        txt_rainRabat = findViewById(R.id.txt_rainRabat)
        txt_rainCasa = findViewById(R.id.txt_rainCasa)
        txt_rainMarr = findViewById(R.id.txt_rainMarr)

        txt_tempRabat = findViewById(R.id.txt_tempRabat)
        txt_tempCasa = findViewById(R.id.txt_tempCasa)
        txt_tempMarr = findViewById(R.id.txt_tempMArr)

        val receivedSac = intent.extras
        if (receivedSac != null) {
            val name = receivedSac.getString("NAME")
            val email = receivedSac.getString("EMAIL")
            txt_name.text = name
            txt_email.text = email
        }

        // Fetch static city data on startup
        fetchWeatherData(34.02, -6.83, txt_windRabat, txt_humidityRabat, txt_rainRabat, txt_tempRabat)
        fetchWeatherData(33.57, -7.58, txt_windCasa, txt_humidityCasa, txt_rainCasa, txt_tempCasa)
        fetchWeatherData(31.63, -7.99, txt_windMarr, txt_humidityMarr, txt_rainMarr, txt_tempMarr)

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedCity = parent?.getItemAtPosition(position).toString()
                if (position > 0) {
                    Toast.makeText(this@MainActivity2, "$selectedCity selected", Toast.LENGTH_SHORT).show()
                    when (selectedCity) {
                        "Tangier" -> fetchWeatherData(35.76, -5.80, txt_wind, txt_humidity, txt_rain, txt_temperature)
                        "Tetouan" -> fetchWeatherData(35.57, -5.36, txt_wind, txt_humidity, txt_rain, txt_temperature)
                        "Casablanca" -> fetchWeatherData(33.57, -7.58, txt_wind, txt_humidity, txt_rain, txt_temperature)
                        "Rabat" -> fetchWeatherData(34.02, -6.83, txt_wind, txt_humidity, txt_rain, txt_temperature)
                        "Marrakech" -> fetchWeatherData(31.63, -7.99, txt_wind, txt_humidity, txt_rain, txt_temperature)
                        "Fes" -> fetchWeatherData(34.03, -5.00, txt_wind, txt_humidity, txt_rain, txt_temperature)
                        "Agadir" -> fetchWeatherData(30.42, -9.60, txt_wind, txt_humidity, txt_rain, txt_temperature)
                        "Meknes" -> fetchWeatherData(33.89, -5.55, txt_wind, txt_humidity, txt_rain, txt_temperature)
                        "Oujda" -> fetchWeatherData(34.68, -1.91, txt_wind, txt_humidity, txt_rain, txt_temperature)
                        "Kenitra" -> fetchWeatherData(34.26, -6.58, txt_wind, txt_humidity, txt_rain, txt_temperature)
                    }
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }


    private fun fetchWeatherData(
        lat: Double,
        lon: Double,
        windView: TextView,
        humidityView: TextView,
        rainView: TextView,
        tempView: TextView
    ) {
        val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,relative_humidity_2m,wind_speed_10m&hourly=precipitation_probability"

        thread {
            try {
                val response = URL(url).readText()
                val jsonObject = JSONObject(response)

                val current = jsonObject.getJSONObject("current")
                val temp = current.getDouble("temperature_2m").toString()
                val humidity = current.getInt("relative_humidity_2m").toString()
                val wind = current.getDouble("wind_speed_10m").toString()

                val hourly = jsonObject.getJSONObject("hourly")
                val rainProbArray = hourly.getJSONArray("precipitation_probability")
                val rainProbability = rainProbArray.getInt(0).toString()

                runOnUiThread {
                    tempView?.text = "${temp} °C"
                    windView.text = "${wind} Km/h"
                    humidityView.text = "${humidity} %"
                    rainView.text = "${rainProbability} %"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    tempView?.text = "Error"
                }
            }
        }
    }
}