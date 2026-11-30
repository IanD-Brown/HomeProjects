package io.github.iandbrown.home_energy.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import io.github.iandbrown.home_energy.database.MeterTariff
import io.github.iandbrown.home_energy.database.RawUsage
import kotlinx.collections.immutable.persistentListOf
import kotlinx.datetime.YearMonth
import org.koin.compose.viewmodel.koinViewModel
import java.time.Year

internal class YearUsage(year: Short, rawUsage: List<RawUsage>, allMeterTariffs: List<MeterTariff>) {
    private val meterMonthUsage: Map<MeterMonth, ValuePair>

    init {
        val periodToPriceByMeter = mutableMapOf<DayPeriod, MutableMap<MeterId, Double>>()
        allMeterTariffs.forEach {
            for (period in toDayPeriod(it.fromHour, it.fromPeriod) until toDayPeriod(it.toHour, it.toPeriod)) {
                val priceMap = periodToPriceByMeter.getOrPut(period.toShort()) { mutableMapOf() }
                priceMap[it.meterId.toShort()] = it.tariff
            }
        }
        meterMonthUsage = rawUsage
            .filter { it.year == year }
            .groupBy { MeterMonth(it.meterId.toShort(), it.month) }
            .mapValues { (_, items) ->
                items.fold(ValuePair(0.0, 0.0)) {acc, rawUsage ->
                    acc.plus(rawUsage.consumption,
                        rawUsage.consumption * (periodToPriceByMeter[rawUsage.period]?.get(rawUsage.meterId.toShort()) ?: 0.0))
                }
            }
    }

    private fun toDayPeriod(hour: Short, period: Short) = hour * 2 + period

    fun get(meterMonth: MeterMonth) : Double =
        meterMonthUsage[meterMonth]?.cost ?: 0.0
}

@Composable
internal fun BillUI() {
    val usageViewModel: RawUsageViewModel = koinViewModel()
    val usageState by usageViewModel.getState().collectAsState()
    val meterViewModel: MeterViewModel = koinViewModel()
    val meterState by meterViewModel.getState().collectAsState()
    val tariffViewModel: MeterTariffsViewModel = koinViewModel()
    val tariffState by tariffViewModel.getState().collectAsState()

    ViewCommon("Monthly Bill",
        persistentListOf(usageState, meterState, tariffState)) { paddingValues ->
        val currentYear = Year.now().value
        val yearUsage = YearUsage(currentYear.toShort(), usageState.values(), tariffState.values())

        TrailingIconLazyVerticalGrid(paddingValues, 2 + meterState.values().size, 0) {
            viewTextItems(listOf("Month"))
            viewTextItems(meterState.values().map { it.name })
            viewTextItems(listOf("Total"))

            for (month in MONTHS) {
                val monthNumber = 1 + MONTHS.indexOf(month)
                val days = YearMonth(currentYear, monthNumber).numberOfDays
                var total = 0.0
                viewTextItems(listOf("$month $currentYear"))
                for ((_, _, _, standingCharge, id) in meterState.values()) {
                    val amount = yearUsage.get(MeterMonth(id.toShort(), monthNumber.toShort())) + standingCharge * days
                    viewTextItems(listOf(billValue(amount)))
                    total += amount
                }
                viewTextItems(listOf(billValue(total)))
            }
        }
    }
}
