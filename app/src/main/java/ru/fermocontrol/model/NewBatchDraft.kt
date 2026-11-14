package ru.fermocontrol.model

data class NewBatchDraft(
    val name: String,
    val startWeightGrams: Double,
    val targetLossPercent: Double,
    val category: String = "",
    val rawMaterial: String = "",
    val spices: String = "",
	val spiceItems: List<SpiceItem> = emptyList(),
    val casing: String = "",
	val productTypeId: String? = null,
    val temperatureC: Double? = null,
    val humidityPercent: Double? = null,
    val note: String = "",
	val cost: BatchCost? = null,
)