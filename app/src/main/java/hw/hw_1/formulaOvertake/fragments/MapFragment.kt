package hw.hw_1.formulaOvertake.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import hw.hw_1.formulaOvertake.R
import hw.hw_1.formulaOvertake.models.Score

class MapFragment : Fragment() {

    private var map_LBL_location: TextView? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.fragment_map,
            container,
            false
        )

        findViews(view)

        return view
    }

    private fun findViews(view: View) {
        map_LBL_location =
            view.findViewById(R.id.map_LBL_location)
    }

    fun showLocation(score: Score) {

        val latitude = score.latitude
        val longitude = score.longitude

        if (latitude == null || longitude == null) {
            map_LBL_location?.text =
                getString(R.string.scores_no_location)
            return
        }

        map_LBL_location?.text = getString(
            R.string.map_coordinates,
            latitude,
            longitude
        )
    }

    override fun onDestroyView() {
        map_LBL_location = null

        super.onDestroyView()
    }
}