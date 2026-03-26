package cz.uhk.fimschedule.data

import com.squareup.moshi.Moshi
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

/**
 * Jedináček (Singleton) pro inicializaci knihovny Retrofit.
 * 'object' v Kotlinu zaručuje, že instance bude existovat právě jedna v celé aplikaci.
 */
object RetrofitInstance {
    // Kořenová URL adresa pro volání API
    private const val BASE_URL = "https://stagws.uhk.cz/ws/services/rest2/"

    // Pomocník pro konverzi JSON na Kotlin objekty
    private val moshi = Moshi.Builder()
        .build()

    // Hlavní konfigurace Retrofitu
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        // Registrujeme Moshi jako konvertor pro příchozí a odchozí JSON
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    /**
     * stagService je implementace našeho StagService rozhraní.
     * Retrofit ji vygeneruje dynamicky za běhu aplikace.
     */
    val stagService: StagService = retrofit.create(StagService::class.java)
}
