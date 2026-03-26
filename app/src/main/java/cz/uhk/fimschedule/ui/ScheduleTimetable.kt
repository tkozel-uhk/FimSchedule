package cz.uhk.fimschedule.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.uhk.fimschedule.R
import cz.uhk.fimschedule.data.StagItem
import cz.uhk.fimschedule.ui.theme.FimBlueBackground

/**
 * Zobrazuje rozvrh v podobě klasické tabulky (gridu).
 * Tato komponenta je příkladem složitějšího rozvržení s ručním scrollováním ve dvou osách.
 */
@Composable
fun ScheduleTimetable(items: List<StagItem>) {
    if (items.isEmpty()) {
        EmptyPlaceholder()
        return
    }

    // Definice dní v týdnu pro řádky tabulky
    val days = listOf(
        stringResource(R.string.day_monday),
        stringResource(R.string.day_tuesday),
        stringResource(R.string.day_wednesday),
        stringResource(R.string.day_thursday),
        stringResource(R.string.day_friday)
    )
    // Hodiny rozvrhu (sloupce tabulky)
    val hours = (7..21).toList()
    
    // Konstanty pro definici velikosti buněk
    val hourWidth = 100.dp
    val dayHeight = 100.dp
    val headerHeight = 40.dp
    val dayWidth = 60.dp

    // Stav pro synchronizaci scrollování mezi hlavičkou a obsahem
    val horizontalScrollState = rememberScrollState()
    val verticalScrollState = rememberScrollState()

    Column(modifier = Modifier.fillMaxSize()) {
        // HLAVIČKA: Horní řádek s výpisem hodin (7:00, 8:00, ...)
        Row(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.width(dayWidth)) // odsazení pro sloupec se dny
            Row(modifier = Modifier.horizontalScroll(horizontalScrollState)) {
                hours.forEach { hour ->
                    Box(
                        modifier = Modifier
                            .width(hourWidth)
                            .height(headerHeight)
                            .background(FimBlueBackground)
                            .border(0.5.dp, Color.LightGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${hour}:00", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // TĚLO TABULKY: Seznam dní pod sebou
        Box(modifier = Modifier.weight(1f)) {
            Column(modifier = Modifier.verticalScroll(verticalScrollState)) {
                days.forEach { dayName ->
                    Row(modifier = Modifier.height(dayHeight)) {
                        // LEVÁ ČÁST: Název dne v týdnu (Po, Út, ...)
                        Box(
                            modifier = Modifier
                                .width(dayWidth)
                                .fillMaxHeight()
                                .background(FimBlueBackground)
                                .border(0.5.dp, Color.LightGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(dayName, fontWeight = FontWeight.Bold)
                        }

                        // PRAVÁ ČÁST: Obsah dne s rozvrhovými akcemi (scrollable horizontálně)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .horizontalScroll(horizontalScrollState)
                        ) {
                            // Definice celkové šířky dne podle počtu hodin
                            Box(modifier = Modifier.width(hourWidth * hours.size).fillMaxHeight()) {
                                // Vykreslení vertikálních oddělovacích čar
                                Row {
                                    hours.forEach { _ ->
                                        Box(
                                            modifier = Modifier
                                                .width(hourWidth)
                                                .fillMaxHeight()
                                                .border(0.2.dp, Color.LightGray.copy(alpha = 0.4f))
                                        )
                                    }
                                }

                                // Filtrace a vykreslení položek patřících do aktuálního dne
                                items.filter { item ->
                                    val itemDay = item.den?.trim() ?: ""
                                    itemDay.startsWith(dayName, ignoreCase = true)
                                }.forEach { item ->
                                    TimetableItem(item, hourWidth, hours.first())
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/**
 * Komponenta vykreslující jednu položku v tabulce rozvrhu.
 * Pozice a šířka položky jsou vypočítány na základě času a šířky sloupce hodiny.
 */
@Composable
private fun TimetableItem(item: StagItem, hourWidth: androidx.compose.ui.unit.Dp, startHour: Int) {
    // Parsování času začátku
    val timeFromStr = item.hodinaOd?.value ?: return
    val partsFrom = timeFromStr.split(":")
    val hourFrom = partsFrom.getOrNull(0)?.toIntOrNull() ?: return
    val minuteFrom = partsFrom.getOrNull(1)?.toIntOrNull() ?: 0

    // Parsování času konce
    val timeToStr = item.hodinaDo?.value ?: ""
    val partsTo = timeToStr.split(":")
    val hourTo = partsTo.getOrNull(0)?.toIntOrNull() ?: (hourFrom + 1)
    val minuteTo = partsTo.getOrNull(1)?.toIntOrNull() ?: 0

    // VÝPOČET POZICE: Vypočítáme relativní pozici (desetinné číslo v hodinách)
    val startOffsetDecimal = (hourFrom - startHour) + (minuteFrom / 60f)
    // VÝPOČET ŠÍŘKY: Rozdíl mezi startem a koncem
    val durationDecimal = (hourTo - hourFrom) + ((minuteTo - minuteFrom) / 60f)

    if (startOffsetDecimal < 0) return

    // Logika pro barvu kategorie
    val categoryColor = when (item.typAkce?.lowercase()) {
        "přednáška", "předn." -> Color(0xFFE53935)
        "cvičení", "cv." -> Color(0xFF1E88E5)
        "seminář", "sem." -> Color(0xFFFBC02D)
        else -> Color(0xFF757575)
    }

    Surface(
        modifier = Modifier
            .padding(vertical = 4.dp, horizontal = 1.dp)
            // .offset() posune položku doprava podle vypočítaného času
            .offset(x = hourWidth * startOffsetDecimal)
            // .width() nastaví šířku odpovídající délce výuky
            .width(hourWidth * durationDecimal)
            .fillMaxHeight(),
        color = categoryColor.copy(alpha = 0.2f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, categoryColor.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(6.dp)) {
            Text(
                text = item.predmet ?: item.nazev ?: stringResource(R.string.unknown_activity),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = categoryColor,
                maxLines = 2,
                lineHeight = 12.sp
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${timeFromStr}-${timeToStr}",
                fontSize = 10.sp,
                color = Color.DarkGray,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
