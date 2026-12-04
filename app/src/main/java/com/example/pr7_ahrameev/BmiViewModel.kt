package com.example.pr7_ahrameev

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BmiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BmiRepository(application)

    var heightInput: String = ""
    var weightInput: String = ""

    private val _records = MutableLiveData<List<BmiRecord>>(emptyList())
    val records: LiveData<List<BmiRecord>> = _records

    fun calculateAndSave(heightCm: Float, weightKg: Float): BmiRecord {
        val heightMeters = heightCm / 100f
        val bmi = weightKg / (heightMeters * heightMeters)

        val (categoryResId, colorResId) = when {
            bmi < 18.5f -> R.string.bmi_underweight to R.color.bmi_warning
            bmi < 25.0f -> R.string.bmi_normal to R.color.bmi_normal
            bmi < 30.0f -> R.string.bmi_overweight to R.color.bmi_warning
            else -> R.string.bmi_obesity to R.color.bmi_danger
        }

        val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        val record = BmiRecord(
            heightCm = heightCm,
            weightKg = weightKg,
            bmi = bmi,
            categoryResId = categoryResId,
            colorResId = colorResId,
            dateText = dateFormat.format(Date())
        )

        viewModelScope.launch {
            repository.saveRecord(record)
        }

        return record
    }

    fun loadHistory() {
        viewModelScope.launch {
            _records.value = repository.loadRecords()
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _records.value = emptyList()
        }
    }
}
