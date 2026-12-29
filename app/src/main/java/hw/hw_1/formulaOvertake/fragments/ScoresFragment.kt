package hw.hw_1.formulaOvertake.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import hw.hw_1.formulaOvertake.R
import hw.hw_1.formulaOvertake.interfaces.Callback_ScoreClicked
import hw.hw_1.formulaOvertake.models.Score
import hw.hw_1.formulaOvertake.utilities.ScoreManager

class ScoresFragment : Fragment() {

    var callback: Callback_ScoreClicked? = null

    private var scores_LAYOUT_rows: LinearLayoutCompat? = null
    private var scores_LBL_empty: TextView? = null

    private var scores: List<Score> = emptyList()
    private var selectedIndex = -1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.fragment_scores,
            container,
            false
        )

        findViews(view)

        return view
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        selectedIndex =
            savedInstanceState?.getInt("selectedIndex", -1) ?: -1

        initViews()
    }

    private fun findViews(view: View) {
        scores_LAYOUT_rows =
            view.findViewById(R.id.scores_LAYOUT_rows)

        scores_LBL_empty =
            view.findViewById(R.id.scores_LBL_empty)
    }

    private fun initViews() {
        scores = ScoreManager.getInstance().getScores()
        refreshUI()
    }

    private fun refreshUI() {

        val rows = scores_LAYOUT_rows ?: return

        if (scores.isEmpty()) {
            rows.visibility = View.GONE
            scores_LBL_empty?.visibility = View.VISIBLE
            return
        }

        rows.visibility = View.VISIBLE
        scores_LBL_empty?.visibility = View.GONE

        for (index in 0 until rows.childCount) {

            val row = rows.getChildAt(index)

            if (index < scores.size) {

                val score = scores[index]

                row.visibility = View.VISIBLE

                updateRow(row, score, index)

                row.setOnClickListener {
                    selectScore(index)
                }

            } else {
                row.visibility = View.INVISIBLE
            }
        }
    }

    private fun updateRow(
        row: View,
        score: Score,
        index: Int
    ) {
        val rank =
            row.findViewById<TextView>(R.id.row_LBL_rank)

        val distance =
            row.findViewById<TextView>(R.id.row_LBL_distance)

        val coins =
            row.findViewById<TextView>(R.id.row_LBL_coins)

        val points =
            row.findViewById<TextView>(R.id.row_LBL_points)

        rank.text = (index + 1).toString()

        distance.text = getString(
            R.string.score_distance_value,
            score.distanceMeters
        )

        coins.text = score.coins.toString()
        points.text = score.points.toString()

        val isSelected = index == selectedIndex

        val textColor = ContextCompat.getColor(
            requireContext(),
            if (isSelected)
                R.color.leaderboard_selected_text
            else
                R.color.leaderboard_text
        )

        rank.setTextColor(textColor)
        distance.setTextColor(textColor)
        coins.setTextColor(textColor)
        points.setTextColor(textColor)

        if (isSelected) {
            row.setBackgroundResource(
                R.drawable.score_selected_background
            )
        } else {
            row.setBackgroundResource(0)
        }
    }

    private fun selectScore(index: Int) {

        selectedIndex = index

        scores = ScoreManager.getInstance().getScores()

        refreshUI()

        scores.getOrNull(index)?.let { score ->
            callback?.scoreClicked(score)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        outState.putInt("selectedIndex", selectedIndex)
    }

    override fun onDestroyView() {
        scores_LAYOUT_rows = null
        scores_LBL_empty = null

        super.onDestroyView()
    }
}