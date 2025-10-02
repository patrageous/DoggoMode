package com.patrageous.doggomode

import android.Manifest
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Template

class PermissionScreen(carContext: CarContext) : Screen(carContext) {

    private var permissionRequestInProgress = false
    private var showPermissionsDeclinedMessage = false

    override fun onGetTemplate(): Template {
        if (permissionRequestInProgress) {
            return MessageTemplate.Builder("Please check your phone to grant permissions.")
                .setHeaderAction(Action.APP_ICON)
                .build()
        }

        if (showPermissionsDeclinedMessage) {
            return MessageTemplate.Builder(
                "Location permission is required. Please grant the permission from your phone's settings to use Doggo Mode."
            )
                .setHeaderAction(Action.APP_ICON)
                .build()
        }

        return MessageTemplate.Builder(
            "To show the weather, Doggo Mode needs access to your location."
        )
            .setHeaderAction(Action.APP_ICON)
            .addAction(
                Action.Builder()
                    .setTitle("Grant Access")
                    .setOnClickListener { grantPermissions() }
                    .build()
            )
            .build()
    }

    private fun grantPermissions() {
        permissionRequestInProgress = true
        invalidate()

        val permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        carContext.requestPermissions(permissions) { approved, _ ->
            permissionRequestInProgress = false
            if (approved.isNotEmpty()) {
                screenManager.push(MainScreen(carContext))
            } else {
                showPermissionsDeclinedMessage = true
                invalidate()
            }
        }
    }
}
