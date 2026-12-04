package com.example.pr7_ahrameev

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.example.pr7_ahrameev.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: BmiViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (viewModel.heightInput.isNotEmpty()) {
            binding.etHeight.setText(viewModel.heightInput)
        }
        if (viewModel.weightInput.isNotEmpty()) {
            binding.etWeight.setText(viewModel.weightInput)
        }

        binding.etHeight.doAfterTextChanged { editable ->
            val text = editable?.toString()?.trim().orEmpty()
            viewModel.heightInput = text
            validateHeight(text)
            updateCalculateButtonState()
        }

        binding.etWeight.doAfterTextChanged { editable ->
            val text = editable?.toString()?.trim().orEmpty()
            viewModel.weightInput = text
            validateWeight(text)
            updateCalculateButtonState()
        }

        updateCalculateButtonState()

        binding.btnCalculate.setOnClickListener {
            val height = binding.etHeight.text.toString().trim().toFloatOrNull() ?: return@setOnClickListener
            val weight = binding.etWeight.text.toString().trim().toFloatOrNull() ?: return@setOnClickListener

            val record = viewModel.calculateAndSave(height, weight)

            val intent = Intent(this, ResultActivity::class.java).apply {
                putExtra(ResultActivity.EXTRA_BMI_RECORD, record)
            }
            startActivity(intent)
        }

        binding.btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }

    private fun validateHeight(text: String): Boolean {
        if (text.isEmpty()) {
            binding.tilHeight.error = null
            return false
        }
        val value = text.toFloatOrNull()
        return if (value == null || value !in 50f..250f) {
            binding.tilHeight.error = getString(R.string.err_height_range)
            false
        } else {
            binding.tilHeight.error = null
            true
        }
    }

    private fun validateWeight(text: String): Boolean {
        if (text.isEmpty()) {
            binding.tilWeight.error = null
            return false
        }
        val value = text.toFloatOrNull()
        return if (value == null || value !in 20f..300f) {
            binding.tilWeight.error = getString(R.string.err_weight_range)
            false
        } else {
            binding.tilWeight.error = null
            true
        }
    }

    private fun updateCalculateButtonState() {
        val hText = binding.etHeight.text?.toString()?.trim().orEmpty()
        val wText = binding.etWeight.text?.toString()?.trim().orEmpty()
        val isHeightValid = hText.toFloatOrNull()?.let { it in 50f..250f } == true
        val isWeightValid = wText.toFloatOrNull()?.let { it in 20f..300f } == true
        binding.btnCalculate.isEnabled = isHeightValid && isWeightValid
    }
}
