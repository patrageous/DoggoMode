package com.patrageous.doggomode

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.CarIcon
import androidx.car.app.model.Pane
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainScreen(carContext: CarContext) : Screen(carContext) {

    private var weatherText = "Loading weather..."

    init {
        lifecycleScope.launch {
            val weather = WeatherService.getWeather(carContext)
            val tempCelsius = weather.main.temp - 273.15
            weatherText = "The weather outside is %.1f°C".format(tempCelsius)
            invalidate()
        }
    }

    override fun onGetTemplate(): Template {
        val pane = Pane.Builder()
            .setImage(
                CarIcon.Builder(
                    IconCompat.createWithResource(
                        carContext,
                        R.drawable.doggo_in_car
                    )
                ).build()
            )
            .addRow(
                Row.Builder()
                    .setTitle(weatherText)
                    .addText("But don't worry, Climate Control is on")
                    .addText("and my owner will be back soon!")
                    .build()
            )
            .build()

        return PaneTemplate.Builder(pane)
            .setTitle("Doggo Mode Activated!")
            .build()
    }
}
