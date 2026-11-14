package ru.fermocontrol.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.fermocontrol.model.CostResult
import ru.fermocontrol.ui.theme.LocalAppPalette

fun formatRub(kop: Long): String {
    val rub = kop / 100
    val k = (kop % 100).toString().padStart(2, '0')
    return "%,d".format(java.util.Locale.forLanguageTag("ru"), rub) + "," + k + " \u20BD"
}

@Composable
fun CostCard(r: CostResult) {
    val p = LocalAppPalette.current
    Column(Modifier.padding(top = 4.dp)) {
        Text("Затраты: ${formatRub(r.totalKop)}", fontSize = 14.sp, color = p.muted)
        Text("Электричество: ${formatRub(r.electricityKop)}", fontSize = 12.sp, color = p.muted)
        val perKg = r.perKgKop
        if (perKg == null) {
            Text("Испорчена: себестоимость 1 кг не считается", fontSize = 12.sp, color = p.muted)
        } else {
            val tag = if (r.finalIsForecast) " (прогноз)" else ""
            Text("1 кг готового$tag: ${formatRub(perKg)}", fontSize = 14.sp, color = p.muted)
            Text("100 г: ${formatRub(r.per100gKop ?: 0L)}", fontSize = 12.sp, color = p.muted)
        }
    }
}
