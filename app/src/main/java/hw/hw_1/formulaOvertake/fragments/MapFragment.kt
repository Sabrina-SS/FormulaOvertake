package hw.hw_1.formulaOvertake.fragments

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.MapColorScheme
import hw.hw_1.formulaOvertake.R
import hw.hw_1.formulaOvertake.models.Score
import hw.hw_1.formulaOvertake.utilities.ScoreManager

class MapFragment : Fragment(R.layout.fragment_map) {

    private var googleMap: GoogleMap? = null
    private var map_LBL_location: TextView? = null

    private var selectedScore: Score? = null

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        map_LBL_location =
            view.findViewById(R.id.map_LBL_location)

        initMap()
    }

    private fun initMap() {
        val fragmentView = requireView()

        val mapFragment =
            childFragmentManager.findFragmentById(
                R.id.map_FRAME_google
            ) as SupportMapFragment

        mapFragment.getMapAsync { map ->

            if (view !== fragmentView)
                return@getMapAsync

            googleMap = map
            map.mapColorScheme = MapColorScheme.DARK

            map.uiSettings.isZoomControlsEnabled = true
            map.uiSettings.isMapToolbarEnabled = false

            val score = selectedScore

            if (score != null) {
                showLocation(score)
            } else {
                showAllScores()
            }
        }
    }

    private fun showAllScores() {
        val map = googleMap ?: return
        val scores = ScoreManager.getInstance().getScores()

        map.clear()

        var firstLocation: LatLng? = null

        for (score in scores) {

            val latitude = score.latitude ?: continue
            val longitude = score.longitude ?: continue

            val location = LatLng(latitude, longitude)

            if (firstLocation == null)
                firstLocation = location

            map.addMarker(
                MarkerOptions()
                    .position(location)
                    .title(score.points.toString())
            )
        }

        firstLocation?.let {
            map.moveCamera(
                CameraUpdateFactory.newLatLngZoom(it, 12f)
            )
        }
    }

    fun showLocation(score: Score) {

        selectedScore = score

        val latitude = score.latitude
        val longitude = score.longitude

        if (latitude == null || longitude == null) {
            map_LBL_location?.visibility = View.VISIBLE

            showAllScores()
            return
        }

        map_LBL_location?.visibility = View.GONE

        val map = googleMap ?: return

        val location = LatLng(latitude, longitude)

        map.clear()

        val scores = ScoreManager.getInstance().getScores()

        for (currentScore in scores) {

            if (currentScore == score)
                continue

            val lat = currentScore.latitude ?: continue
            val lng = currentScore.longitude ?: continue

            map.addMarker(
                MarkerOptions()
                    .position(LatLng(lat, lng))
                    .title(currentScore.points.toString())
            )
        }

        map.addMarker(
            MarkerOptions()
                .position(location)
                .title(score.points.toString())
                .icon(
                    BitmapDescriptorFactory.defaultMarker(
                        BitmapDescriptorFactory.HUE_YELLOW
                    )
                )
                .zIndex(1f)
        )

        map.animateCamera(
            CameraUpdateFactory.newLatLngZoom(
                location,
                15f
            )
        )
    }

    override fun onDestroyView() {
        googleMap = null
        map_LBL_location = null

        super.onDestroyView()
    }
}