package ru.fermocontrol.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CostCalculatorTest {
    private val day = 86_400_000L

    private fun batch(startG: Double, target: Double = 35.0) = Batch(
        id = 1, number = 1, name = "t",
        startWeightGrams = startG, targetLossPercent = target, createdAtEpochMs = 0L,
    )

    @Test fun beef_example_from_roadmap() {
        // мясо 1,5 кг по 800 р = 1200, специи 60, оболочка 40, итого 1300 р; готовый вес 975 г
        val r = CostCalculator.calculate(
            batch(1500.0),
            BatchCost(1500.0, 80_000, spicesKop = 6_000, casingKop = 4_000),
            0.0, nowEpochMs = 0L,
        )
        assertEquals(130_000L, r.totalKop)
        assertEquals(975.0, r.finalWeightGrams!!, 1e-9)
        assertEquals(133_333L, r.perKgKop)   // 1333,33 р/кг
        assertEquals(13_333L, r.per100gKop)
    }

    @Test fun pork_neck_2_5kg_at_550() {
        val r = CostCalculator.calculate(batch(2500.0), BatchCost(2500.0, 55_000), 0.0, nowEpochMs = 0L)
        assertEquals(137_500L, r.rawKop)     // 1375 р
        assertEquals(84_615L, r.perKgKop)    // 1375 / 1,625 кг = 846,15 р/кг
    }

    @Test fun electricity_0_8kg_40_days_at_0_30() {
        val b = batch(800.0).copy(
            outcome = BatchOutcome.READY, closedAtEpochMs = 40 * day, finalWeightGrams = 520.0,
        )
        val r = CostCalculator.calculate(b, BatchCost(0.0, 0L), 0.30)
        assertEquals(960L, r.electricityKop) // 9,60 р
        assertEquals(960L, r.totalKop)
    }

    @Test fun spoiled_has_total_but_no_per_kg() {
        val b = batch(1000.0).copy(
            outcome = BatchOutcome.SPOILED, closedAtEpochMs = day, spoilReason = "Плесень",
        )
        val r = CostCalculator.calculate(b, BatchCost(1000.0, 50_000), 0.0)
        assertEquals(50_000L, r.totalKop)
        assertNull(r.perKgKop)
    }
}
