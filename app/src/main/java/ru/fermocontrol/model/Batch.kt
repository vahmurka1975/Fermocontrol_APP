package ru.fermocontrol.model

/**
 * Паспорт партии.
 */
data class Batch(
    val id: Long,
    val number: Int,
    val name: String,
    val category: String = "",
    val rawMaterial: String = "",
    val spices: String = "",
    val spiceItems: List<SpiceItem> = emptyList(),
    val casing: String = "",
	val productTypeId: String? = null,
    val startWeightGrams: Double,
    val targetLossPercent: Double,
    val temperatureC: Double? = null,
    val humidityPercent: Double? = null,
    val note: String = "",
    val photoFileName: String? = null,
    val createdAtEpochMs: Long,
    val archived: Boolean = false,
    val outcome: BatchOutcome? = null,
    val closedAtEpochMs: Long? = null,
    val finalWeightGrams: Double? = null,
    val spoilReason: String? = null,
    val closeComment: String = "",
    val logs: List<WeightLog> = emptyList(),
	val cost: BatchCost? = null,
)

/**
 * Запись взвешивания.
 */
data class WeightLog(
    val atEpochMs: Long,
    val weightGrams: Double,
    val smellNote: String = "",
    val surfaceNote: String = "",
    val needsCheck: Boolean = false,
    val photoFileName: String? = null,
)

/** Итог закрытия партии. null у партии, которая в работе. */
enum class BatchOutcome { READY, SPOILED }

val SPOIL_REASONS = listOf(
    "Плесень",
    "Порча или запах",
    "Пересушена, корка",
    "Нарушена температура",
    "Другое",
)

/** Затраты на закладку. Деньги в копейках. */
data class BatchCost(
    val rawWeightGrams: Double,
    val rawPricePerKgKop: Long,
    val spicesKop: Long = 0L,
    val casingKop: Long = 0L,
    val otherKop: Long = 0L,
)