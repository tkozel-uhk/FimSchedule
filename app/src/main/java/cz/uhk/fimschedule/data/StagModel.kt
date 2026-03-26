package cz.uhk.fimschedule.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Datový model pro odpověď z API IS/STAG.
 * @JsonClass(generateAdapter = true) instruuje knihovnu Moshi, aby vygenerovala adaptér pro JSON serializaci.
 */
@JsonClass(generateAdapter = true)
data class StagResponse(
    // Mapování JSON pole "rozvrhovaAkce" na seznam objektů StagItem
    @Json(name = "rozvrhovaAkce") val items: List<StagItem> = emptyList()
)

/**
 * Reprezentuje jednu rozvrhovou akci (přednášku, cvičení apod.).
 * Používáme "data class", protože primárním účelem této třídy je držet data.
 */
@JsonClass(generateAdapter = true)
data class StagItem(
    @Json(name = "predmet") val predmet: String?,
    @Json(name = "nazev") val nazev: String?,
    @Json(name = "den") val den: String?,
    // Časové údaje jsou vnořené objekty (viz StagValue níže)
    @Json(name = "hodinaSkutOd") val hodinaOd: StagValue?,
    @Json(name = "hodinaSkutDo") val hodinaDo: StagValue?,
    @Json(name = "typAkce") val typAkce: String?,
    @Json(name = "tydenZkr") val tydenZkr: String?
)

/**
 * Pomocná třída pro hodnoty, které STAG vrací jako objekt s klíčem "value".
 */
@JsonClass(generateAdapter = true)
data class StagValue(
    @Json(name = "value") val value: String?
)
