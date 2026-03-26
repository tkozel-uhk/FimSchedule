package cz.uhk.fimschedule.data

import androidx.room.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

/**
 * Entita reprezentuje tabulku v lokální SQLite databázi.
 * @Entity definuje jméno tabulky.
 */
@Entity(tableName = "schedule_cache")
data class CachedSchedule(
    // roomCode slouží jako unikátní identifikátor (Primární klíč)
    @PrimaryKey val roomCode: String,
    // Seznam položek ukládáme jako JSON string (jednodušší než relace pro cache)
    val itemsJson: String,
    // Časová značka pro validaci stáří dat (defaultně aktuální čas)
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * DAO (Data Access Object) definuje metody pro přístup k datům v DB.
 */
@Dao
interface ScheduleDao {
    /**
     * Vyhledá rozvrh pro danou místnost.
     */
    @Query("SELECT * FROM schedule_cache WHERE roomCode = :roomCode LIMIT 1")
    suspend fun getSchedule(roomCode: String): CachedSchedule?

    /**
     * Vloží nebo nahradí (OnConflictStrategy.REPLACE) záznam v DB.
     * Tím zajistíme aktualizaci dat i času (timestampu).
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: CachedSchedule)

    /**
     * Smaže celou mezipaměť.
     */
    @Query("DELETE FROM schedule_cache")
    suspend fun clearAll()
}

/**
 * Hlavní třída databáze (Room Database).
 * Instance je nyní spravována pomocí Koin DI v AppModule.kt.
 */
@Database(entities = [CachedSchedule::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun scheduleDao(): ScheduleDao
}

/**
 * Repozitář slouží jako prostředník mezi datovými zdroji a ViewModelu.
 * Zajišťuje logiku cachování a parsování dat.
 * Závislost na DAO a Moshi je nyní vstříknuta pomocí Koin.
 */
class ScheduleRepository(
    private val dao: ScheduleDao,
    private val moshi: Moshi
) {
    // Definice typu pro seznam (List<StagItem>) pro Moshi adaptér
    private val listType = Types.newParameterizedType(List::class.java, StagItem::class.java)
    private val adapter = moshi.adapter<List<StagItem>>(listType)

    companion object {
        // Platnost dat v mezipaměti (10 minut v milisekundách)
        private const val CACHE_EXPIRATION_MS = 10 * 60 * 1000L
    }

    /**
     * Načte data z DB a převede JSON zpět na seznam objektů,
     * pokud jsou data stále aktuální (ne starší než 10 minut).
     */
    suspend fun getCachedItems(roomCode: String): List<StagItem>? {
        val cached = dao.getSchedule(roomCode) ?: return null
        
        // Výpočet stáří záznamu v milisekundách
        val age = System.currentTimeMillis() - cached.timestamp
        
        // Pokud jsou data starší než definovaná mez, považujeme je za neplatná
        if (age > CACHE_EXPIRATION_MS) {
            return null
        }
        
        return try {
            adapter.fromJson(cached.itemsJson)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Převede seznam objektů na JSON a uloží do DB.
     */
    suspend fun cacheItems(roomCode: String, items: List<StagItem>) {
        val json = adapter.toJson(items)
        // Vytvoříme nový objekt CachedSchedule (timestamp se nastaví automaticky na aktuální čas)
        dao.insertSchedule(CachedSchedule(roomCode = roomCode, itemsJson = json))
    }
}
