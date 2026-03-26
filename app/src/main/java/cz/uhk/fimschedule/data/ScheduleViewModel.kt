package cz.uhk.fimschedule.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cz.uhk.fimschedule.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel spravuje stav uživatelského rozhraní (UI State) nezávisle na životním cyklu Activity.
 * Díky AndroidViewModel máme přístup k aplikačnímu kontextu (např. pro načítání stringů z R).
 */
class ScheduleViewModel(application: Application) : AndroidViewModel(application) {
    // Služba pro síťovou komunikaci (přes Retrofit)
    private val service = RetrofitInstance.stagService
    // Databáze pro ukládání dat do mezipaměti (Room)
    private val db = AppDatabase.getDatabase(application)
    // Repozitář, který zapouzdřuje logiku výběru zdroje dat (DB vs Síť)
    private val repository = ScheduleRepository(db.scheduleDao())

    /**
     * _uiState je "vnitřní" (mutable) proud dat, který měníme uvnitř ViewModelu.
     * StateFlow drží vždy aktuální hodnotu stavu.
     */
    private val _uiState = MutableStateFlow<ScheduleUiState>(ScheduleUiState.Idle)
    /**
     * uiState je "veřejná" verze určená pouze pro čtení v Compose.
     * Tímto oddělením dodržujeme zapouzdření (Encapsulation).
     */
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    // Stav pro kód místnosti (např. J1, J2)
    private val _roomCode = MutableStateFlow("")
    val roomCode: StateFlow<String> = _roomCode.asStateFlow()

    /**
     * Voláno při každém stisku klávesy v poli pro kód místnosti.
     */
    fun onRoomCodeChange(newCode: String) {
        _roomCode.value = newCode
    }

    /**
     * Hlavní asynchronní funkce pro načtení rozvrhu.
     * Používá viewModelScope, který automaticky zruší běžící úkol, pokud je ViewModel zničen.
     */
    fun fetchSchedule() {
        val code = _roomCode.value.trim()
        if (code.isBlank()) return
        
        // Nastavíme stav na Loading (UI zobrazí točící se kolečko)
        _uiState.value = ScheduleUiState.Loading
        
        viewModelScope.launch {
            // 1. Nejprve zkusíme data v lokální DB (cache)
            val cachedItems = repository.getCachedItems(code)
            if (cachedItems != null) {
                _uiState.value = ScheduleUiState.Success(cachedItems)
                return@launch
            }

            // 2. Pokud nejsou v cache, stáhneme je z API
            try {
                val response = service.getSchedule(mistnost = code)
                // Filtrujeme jen relevantní typy akcí (výuka) a zkrácený týden "K" (každý)
                val filteredItems = response.items.filter {
                    (it.typAkce == "Přednáška" || it.typAkce == "Cvičení" || it.typAkce == "Seminář")
                            && it.tydenZkr == "K"
                }
                
                // 3. Uložíme do lokální DB pro příště
                repository.cacheItems(code, filteredItems)

                // 4. Předáme data do UI
                _uiState.value = ScheduleUiState.Success(filteredItems)
            } catch (e: Exception) {
                // V případě chyby (např. výpadek internetu) nastavíme stav Error
                _uiState.value = ScheduleUiState.Error(
                    e.message ?: getApplication<Application>().getString(R.string.error_api_communication)
                )
            }
        }
    }
}

/**
 * Rozhraní (Sealed Interface) pro definici všech možných stavů obrazovky.
 * Sealed interface umožňuje v Compose bezpečně reagovat na každý stav pomocí 'when'.
 */
sealed interface ScheduleUiState {
    data object Idle : ScheduleUiState // Výchozí stav
    data object Loading : ScheduleUiState // Načítání dat
    data class Success(val items: List<StagItem>) : ScheduleUiState // Úspěšně načteno
    data class Error(val message: String) : ScheduleUiState // Chyba při načítání
}
