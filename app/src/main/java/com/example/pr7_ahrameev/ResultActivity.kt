package com.example.pr7_ahrameev

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.pr7_ahrameev.databinding.ActivityResultBinding

class ResultActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_BMI_RECORD = "extra_bmi_record"
    }

    private lateinit var binding: ActivityResultBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val record = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_BMI_RECORD, BmiRecord::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_BMI_RECORD)
        }

        if (record == null) {
            finish()
            return
        }

        val categoryText = getString(record.categoryResId)
        val statusColor = ContextCompat.getColor(this, record.colorResId)

        binding.tvBmiValue.text = getString(R.string.result_bmi_format, record.bmi)
        binding.tvBmiValue.setTextColor(statusColor)

        binding.tvBmiCategory.text = categoryText
        binding.tvBmiCategory.setTextColor(statusColor)

        binding.tvBmiParams.text = getString(
            R.string.result_params_format,
            record.heightCm,
            record.weightKg
        )

        binding.btnShare.setOnClickListener {
            val shareText = getString(
                R.string.share_text_format,
                record.bmi,
                categoryText,
                record.heightCm,
                record.weightKg
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            try {
                startActivity(Intent.createChooser(sendIntent, getString(R.string.share_chooser_title)))
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, R.string.err_no_share_app, Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnBackResult.setOnClickListener {
            finish()
        }
    }
}
