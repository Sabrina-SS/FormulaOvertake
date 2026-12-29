package hw.hw_1.formulaOvertake.utilities

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

class LocationHelper(context: Context) {

    private val appContext = context.applicationContext

    private val locationClient =
        LocationServices.getFusedLocationProviderClient(appContext)

    fun getCurrentLocation(callback: (Location?) -> Unit) {

        val fineLocation = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        val coarseLocation = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (fineLocation != PackageManager.PERMISSION_GRANTED &&
            coarseLocation != PackageManager.PERMISSION_GRANTED
        ) {
            callback(null)
            return
        }

        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setMaxUpdateAgeMillis(5000L)
            .setDurationMillis(10000L)
            .build()

        try {
            locationClient.getCurrentLocation(request, null)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        callback(task.result)
                    } else {
                        callback(null)
                    }
                }
        } catch (e: SecurityException) {
            callback(null)
        }
    }
}