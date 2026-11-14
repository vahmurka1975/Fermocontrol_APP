# Себестоимость: что подключить вручную

Новые файлы (положите в проект как есть): `model/Cost.kt`, `ui/CostCard.kt`, `test/.../CostCalculatorTest.kt`.

## 1. Batch.kt
Добавьте в конец `data class Batch` (после `logs`):
    val cost: BatchCost? = null,

## 2. JournalCodec.kt
encodeBatch, после строки с closeComment:
    batch.cost?.let { c -> put("cost", JSONObject().apply {
        put("rawWeightGrams", c.rawWeightGrams); put("rawPricePerKgKop", c.rawPricePerKgKop)
        put("spicesKop", c.spicesKop); put("casingKop", c.casingKop); put("otherKop", c.otherKop) }) }
decodeBatch, после `closeComment = ...`:
    cost = if (obj.isNull("cost")) null else obj.getJSONObject("cost").let { c -> BatchCost(
        c.getDouble("rawWeightGrams"), c.getLong("rawPricePerKgKop"),
        c.optLong("spicesKop", 0L), c.optLong("casingKop", 0L), c.optLong("otherKop", 0L)) },
Старые журналы читаются без изменений: поле необязательное, формат остаётся 1.

## 3. Ставка электричества (руб за кг в сутки)
SettingsStore.kt:
    var electricity: Double
        get() = prefs.getString("electricity", null)?.toDoubleOrNull() ?: 0.0
        set(v) = prefs.edit().putString("electricity", v.toString()).apply()
JournalViewModel (MainActivity.kt), рядом с `pace`:
    var electricity by mutableStateOf(settingsStore.electricity)
        private set
    fun updateElectricity(v: Double) { electricity = v; settingsStore.electricity = v }
SettingsUiState: `val electricity: Double = 0.0`; SettingsActions: `val onElectricityChange: (Double) -> Unit = {}`;
передайте их в MainActivity.kt (строки с SettingsUiState( и SettingsActions( ).
В ControlParams (SettingsSheet.kt) после строки «Порог внимания»:
    SettingRow("Электричество, руб/кг в сутки", "Ставка камеры на 1 кг продукта",
        s.electricity.toString(), "Ставка электричества", KeyboardType.Decimal) { t ->
        t.replace(',', '.').toDoubleOrNull()?.takeIf { it in 0.0..100.0 }?.let(a.onElectricityChange) }

## 4. Карточка партии
В BatchDetailSheet.kt после `Passport(batch)` (в Compose-коде, где есть `batch`):
    batch.cost?.let { CostCard(CostCalculator.calculate(batch, it, electricity)) }
`electricity` передайте параметром из JournalViewModel (как `photoFile`).

## 5. Ввод затрат и «Дублировать продукт»
- Ввод: в NewBatchDraft добавьте `val cost: BatchCost? = null`, в NewBatchDialog поля «Цена сырья, руб/кг», «Специи, руб», «Оболочка, руб», «Прочее, руб»
  (рубли переводите в копейки через `(x * 100).roundToLong()`). rawWeightGrams по умолчанию равен начальному весу.
  В addBatch и saveEdit добавьте `cost = draft.cost`.
- Дублирование: в JournalViewModel
    fun duplicateBatch() {
        val src = detailBatch ?: return
        if (loading || saving || loadError != null) return
        addBatchFromDraft(NewBatchDraft(src.name, src.startWeightGrams, src.targetLossPercent,
            src.category, src.rawMaterial, src.spices, src.spiceItems, src.casing,
            src.productTypeId, src.temperatureC, src.humidityPercent, src.note, cost = src.cost))
    }
  Копия получает новый номер и пустые взвешивания. Откройте её форму редактирования, чтобы поменять вес.
