package cz.uhk.fimschedule.data

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Rozhraní pro definici koncových bodů (endpoints) API IS/STAG.
 * Každá metoda reprezentuje jeden HTTP dotaz.
 */
interface StagService {
    /**
     * @GET definuje typ HTTP požadavku (v tomto případě GET).
     * @Query přidává k URL parametry za otazník: ?budova=J&mistnost=J1
     * suspend klíčové slovo umožní spouštění metody v Coroutines (v pozadí),
     * aby se nezablokovalo UI vlákno během čekání na odpověď serveru.
     */
    @GET("rozvrhy/getRozvrhByMistnost")
    suspend fun getSchedule(
        @Query("semestr") semestr: String = "LS",
        @Query("budova") budova: String = "J",
        @Query("mistnost") mistnost: String,
        @Query("outputFormat") outputFormat: String = "JSON"
    ): StagResponse
}
