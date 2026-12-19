package com.deenislam.app.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices

fun hasLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

/** Reads the last known device location. Never throws a SecurityException. */
@SuppressLint("MissingPermission")
fun fetchLastLocation(
    context: Context,
    onResult: (lat: Double, lng: Double) -> Unit,
    onFailure: () -> Unit = {},
) {
    if (!hasLocationPermission(context)) {
        onFailure()
        return
    }
    try {
        LocationServices.getFusedLocationProviderClient(context).lastLocation
            .addOnSuccessListener { location ->
                if (location != null) onResult(location.latitude, location.longitude) else onFailure()
            }
            .addOnFailureListener { onFailure() }
    } catch (_: SecurityException) {
        onFailure()
    }
}

/** Opens this app's system settings page, e.g. to grant a permanently denied permission. */
fun openAppSettings(context: Context) {
    context.startActivity(
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:" + context.packageName),
        ),
    )
}
