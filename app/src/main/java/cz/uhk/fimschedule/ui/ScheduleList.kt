package cz.uhk.fimschedule.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.uhk.fimschedule.R
import cz.uhk.fimschedule.data.StagItem
import cz.uhk.fimschedule.ui.theme.FimBlue
import cz.uhk.fimschedule.ui.theme.FimBlueDark

/**
 * Zobrazuje seznam rozvrhových akcí ve vertikálním sloupci.
 * Používá LazyColumn, což je obdoba RecyclerView v klasickém Androidu.
 * LazyColumn efektivně vykresluje pouze položky viditelné na obrazovce.
 */
@Composable
fun ScheduleList(items: List<StagItem>) {
    if (items.isEmpty()) {
        EmptyPlaceholder() // Zobrazí zprávu o prázdném rozvrhu
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp), // Okraje kolem celého seznamu
            verticalArrangement = Arrangement.spacedBy(12.dp) // Rozestupy mezi položkami
        ) {
            // iterujeme přes seznam položek z API
            items(items) { item ->
                ScheduleItemCard(item)
            }
        }
    }
}

/**
 * Pomocná komponenta pro zobrazení, když v rozvrhu nic není.
 */
@Composable
fun EmptyPlaceholder() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(stringResource(R.string.empty_schedule))
    }
}

/**
 * Karta zobrazující detail jedné rozvrhové akce.
 * Používá Card z Material3 designu pro stíny a ohraničení.
 */
@Composable
fun ScheduleItemCard(item: StagItem) {
    // Dynamické určení barvy podle typu akce (Přednáška vs Cvičení vs Seminář)
    val categoryColor = when (item.typAkce?.lowercase()) {
        "přednáška", "předn." -> Color(0xFFE53935)
        "cvičení", "cv." -> Color(0xFF1E88E5)
        "seminář", "sem." -> Color(0xFFFBC02D)
        else -> Color(0xFF757575)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            // Barevný proužek na levé straně karty indikující kategorii
            Box(modifier = Modifier.width(6.dp).fillMaxHeight().background(categoryColor))
            
            Column(modifier = Modifier.padding(16.dp)) {
                // Horní řádek s názvem a dnem (Zkrácené zobrazení)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.nazev ?: item.predmet ?: stringResource(R.string.unknown_activity),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = FimBlueDark
                        ),
                        modifier = Modifier.weight(1f) // text vyplní dostupný prostor
                    )
                    Text(
                        text = item.den ?: "",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = FimBlue,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Dolní řádek s časem a štítkem typu akce
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${item.hodinaOd?.value ?: "--:--"} - ${item.hodinaDo?.value ?: "--:--"}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.DarkGray
                    )
                    if (item.typAkce != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        // Malý barevný štítek s typem akce
                        Surface(
                            color = categoryColor.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = item.typAkce,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                color = categoryColor
                            )
                        }
                    }
                }
            }
        }
    }
}
