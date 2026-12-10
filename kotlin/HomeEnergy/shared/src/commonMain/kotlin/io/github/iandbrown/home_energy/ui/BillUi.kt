package io.github.iandbrown.home_energy.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewModelScope
import io.github.iandbrown.home_energy.database.MeterTariff
import io.github.iandbrown.home_energy.database.RawUsage
import io.github.iandbrown.home_energy.logic.DayDate
import io.ktor.utils.io.core.append
import kotlinx.collections.immutable.persistentListOf
import kotlinx.datetime.YearMonth
import org.jetbrains.kotlinx.dataframe.DataFrame
import org.jetbrains.kotlinx.dataframe.api.concat
import org.jetbrains.kotlinx.dataframe.api.toDataFrame
import org.jetbrains.kotlinx.dataframe.io.writeCsv
import org.koin.compose.viewmodel.koinViewModel
import java.time.Year

internal class YearUsage(val year: Short, rawUsage: List<RawUsage>, allMeterTariffs: List<MeterTariff>, dayOffset: Int) {
    private val meterMonthUsage: Map<MeterMonth, ValuePair>
    private val billMonths: List<IntRange> = MONTHS.indices.map {
        val endDate = when (it < 11) {
            true -> DayDate.of(year.toInt(), it + 2, dayOffset).value()
            false -> DayDate.of(year + 1, 1, dayOffset).value()
        }
        DayDate.of(year.toInt(), it + 1, dayOffset).value()..<endDate
    }

    init {
        val periodToPriceByMeter = mutableMapOf<DayPeriod, MutableMap<MeterId, Double>>()
        allMeterTariffs.filter { it.activeAccount }.forEach {
            for (period in toDayPeriod(it.fromHour, it.fromPeriod) until toDayPeriod(it.toHour, it.toPeriod)) {
                val priceMap = periodToPriceByMeter.getOrPut(period.toShort()) { mutableMapOf() }
                priceMap[it.meterId.toShort()] = it.tariff
            }
        }
        meterMonthUsage = rawUsage
            .filter { it.year == year }
            .groupBy { MeterMonth(it.meterId.toShort(), findBillMonth(it.month, it.day)) }
            .mapValues { (_, items) ->
                items.fold(ValuePair(0.0, 0.0)) {acc, rawUsage ->
                    acc.plus(rawUsage.consumption,
                        rawUsage.consumption * (periodToPriceByMeter[rawUsage.period]?.get(rawUsage.meterId.toShort()) ?: 0.0))
                }
            }
    }

    private fun toDayPeriod(hour: Short, period: Short) = hour * 2 + period

    fun get(meterMonth: MeterMonth) : Double = meterMonthUsage[meterMonth]?.cost ?: 0.0

    private fun findBillMonth(month: Short, day: Short) : Short {
        val dayDateValue: Int = DayDate.of(year.toInt(), month.toInt(), day.toInt()).value()
        return billMonths.indexOfFirst { it.contains(dayDateValue) }.toShort()
    }
}

@Composable
internal fun BillUI() {
    val usageViewModel: RawUsageViewModel = koinViewModel()
    val usageState by usageViewModel.getState().collectAsState()
    val meterViewModel: MeterViewModel = koinViewModel()
    val meterState by meterViewModel.getState().collectAsState()
    val tariffViewModel: MeterTariffsViewModel = koinViewModel()
    val tariffState by tariffViewModel.getState().collectAsState()
    var dayOffset by remember { mutableIntStateOf(8) }
    val currentYear = Year.now().value

    ViewCommon("Monthly Bill",
        persistentListOf(usageState, meterState, tariffState),
        bottomBar = {
            BottomBarWithButtons(
                exportButtonSettings(usageViewModel.viewModelScope, "bill", "csv") { buffer ->
                    val yearUsage = YearUsage(currentYear.toShort(), usageState.values(), tariffState.values(), dayOffset)
                    val writer = StringBuilder()

                    MONTHS.indices.fold(DataFrame.emptyOf<Any?>()) {acc, monthIndex ->
                        val monthNumber = 1 + monthIndex
                        val days = YearMonth(currentYear, monthNumber).numberOfDays
                        acc.concat(meterState.values().toDataFrame {
                            "Month" from { MONTHS[monthIndex]}
                            "Meter" from {it.name}
                            "Amount" from { billValue(yearUsage.get(MeterMonth(it.id.toShort(), monthIndex.toShort())) + it.standingCharge * days).substring(1).trim() }
                        })
                    }.writeCsv(writer)
                    buffer.append(writer.toString())
                },
            )
        }) { paddingValues ->
        val yearUsage = YearUsage(currentYear.toShort(), usageState.values(), tariffState.values(), dayOffset)

        Column(Modifier.padding(paddingValues).fillMaxSize()) {
            Row {
                ViewText("Bill day")
                NumericField(dayOffset.toString()) {
                    if (it.toInt() in 1..<29) {
                        dayOffset = it.toInt()
                    }
                }
            }
            TrailingIconLazyVerticalGrid(PaddingValues(), 2 + meterState.values().size, 0) {
                viewTextItems(listOf("Month"))
                viewTextItems(meterState.values().map { it.name })
                viewTextItems(listOf("Total"))

                for (monthIndex in MONTHS.indices) {
                    val monthNumber = 1 + monthIndex
                    val days = YearMonth(currentYear, monthNumber).numberOfDays
                    var total = 0.0
                    viewTextItems(listOf("${MONTHS[monthIndex]} $currentYear"))
                    for ((_, _, _, standingCharge, id) in meterState.values()) {
                        val amount = yearUsage.get(MeterMonth(id.toShort(), monthIndex.toShort())) + standingCharge * days
                        viewTextItems(listOf(billValue(amount)))
                        total += amount
                    }
                    viewTextItems(listOf(billValue(total)))
                }
            }
        }
    }
}
