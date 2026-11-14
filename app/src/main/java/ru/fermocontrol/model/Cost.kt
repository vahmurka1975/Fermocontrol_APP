package ru.fermocontrol.model

import kotlin.math.max
import kotlin.math.roundToLong


data class CostResult(
    val rawKop: Long,
    val electricityKop: Long,
    val totalKop: Long,
    /** null у испорченной партии: готового продукта нет. */
    val finalWeightGrams: Double?,
    val finalIsForecast: Boolean,
    val perKgKop: Long?,
    val per100gKop: Long?,
)

object CostCalculator {
    private const val DAY_MS = 86_400_000.0

    /**
     * Электричество = ставка (руб/кг в сутки) x стартовый вес (кг) x полные сутки.
     * Вес готового: итоговый у готовой партии, иначе прогноз start x (1 - цель).
     * Округление до копейки только в итоговых значениях.
     */
    fun calculate(
        batch: Batch,
        cost: BatchCost,
        electricityRubPerKgDay: Double,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): CostResult {
        val rawK = cost.rawWeightGrams / 1000.0 * cost.rawPricePerKgKop
        val endMs = batch.closedAtEpochMs ?: nowEpochMs
        val days = max(0.0, Math.floor((endMs - batch.createdAtEpochMs) / DAY_MS))
        val rate = if (electricityRubPerKgDay.isFinite() && electricityRubPerKgDay > 0.0) electricityRubPerKgDay else 0.0
        val elecK = rate * batch.startWeightGrams / 1000.0 * days * 100.0
        val totalK = rawK + elecK + cost.spicesKop + cost.casingKop + cost.otherKop

        val spoiled = batch.outcome == BatchOutcome.SPOILED
        val forecast = batch.outcome != BatchOutcome.READY
        val finalG = when {
            spoiled -> null
            batch.outcome == BatchOutcome.READY -> batch.finalWeightGrams
            else -> batch.startWeightGrams * (1.0 - batch.targetLossPercent / 100.0)
        }
        val perKg = finalG?.takeIf { it > 0.0 }?.let { totalK / (it / 1000.0) }
        return CostResult(
            rawKop = rawK.roundToLong(),
            electricityKop = elecK.roundToLong(),
            totalKop = totalK.roundToLong(),
            finalWeightGrams = finalG,
            finalIsForecast = forecast && !spoiled,
            perKgKop = perKg?.roundToLong(),
            per100gKop = perKg?.div(10.0)?.roundToLong(),
        )
    }
}
