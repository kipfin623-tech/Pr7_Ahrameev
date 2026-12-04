package com.example.pr7_ahrameev

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.pr7_ahrameev.databinding.ActivityHistoryBinding
import com.google.android.material.card.MaterialCardView

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private val viewModel: BmiViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel.records.observe(this) { records ->
            renderRecords(records)
        }

        viewModel.loadHistory()

        binding.btnClearHistory.setOnClickListener {
            viewModel.clearHistory()
        }

        binding.btnBackHistory.setOnClickListener {
            finish()
        }
    }

    private fun renderRecords(records: List<BmiRecord>) {
        binding.llHistoryContainer.removeAllViews()

        if (records.isEmpty()) {
            binding.tvEmptyHistory.visibility = View.VISIBLE
            binding.btnClearHistory.isEnabled = false
            return
        }

        binding.tvEmptyHistory.visibility = View.GONE
        binding.btnClearHistory.isEnabled = true

        val marginBottom = resources.getDimensionPixelSize(R.dimen.spacing_s)
        val padding = resources.getDimensionPixelSize(R.dimen.spacing_m)
        val radius = resources.getDimension(R.dimen.card_radius)
        val strokeWidth = resources.getDimensionPixelSize(R.dimen.card_stroke_width)

        for (record in records) {
            val card = MaterialCardView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = marginBottom
                }
                this.radius = radius
                this.strokeWidth = strokeWidth
                strokeColor = ContextCompat.getColor(context, R.color.card_stroke)
                setCardBackgroundColor(ContextCompat.getColor(context, R.color.surface))
            }

            val tvItem = TextView(this).apply {
                setPadding(padding, padding, padding, padding)
                textSize = 15f
                setTextColor(ContextCompat.getColor(context, R.color.on_surface))
                val category = getString(record.categoryResId)
                text = getString(
                    R.string.history_item_format,
                    record.dateText,
                    record.bmi,
                    category,
                    record.heightCm,
                    record.weightKg
                )
            }

            card.addView(tvItem)
            binding.llHistoryContainer.addView(card)
        }
    }
}
