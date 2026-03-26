package cz.uhk.fimschedule.di

import androidx.room.Room
import cz.uhk.fimschedule.data.AppDatabase
import cz.uhk.fimschedule.data.ScheduleRepository
import cz.uhk.fimschedule.data.ScheduleViewModel
import cz.uhk.fimschedule.data.StagService
import com.squareup.moshi.Moshi
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

private const val BASE_URL = "https://stagws.uhk.cz/ws/services/rest2/"

/**
 * Koin modul, který definuje, jak se mají vytvářet závislosti v aplikaci.
 */
val appModule = module {
    // Jediná instance Moshi pro celou aplikaci (Singleton)
    single {
        Moshi.Builder().build()
    }

    // Jediná instance Retrofitu pro celou aplikaci
    single {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create(get()))
            .build()
    }

    // Instance služby StagService vygenerovaná Retrofitem
    single {
        get<Retrofit>().create(StagService::class.java)
    }

    // Jediná instance Room databáze
    single {
        Room.databaseBuilder(
            androidApplication(),
            AppDatabase::class.java,
            "schedule_database"
        ).build()
    }

    // Instance DAO pro přístup k mezipaměti
    single {
        get<AppDatabase>().scheduleDao()
    }

    // Instance repozitáře, kterému Koin automaticky vstříkne DAO a Moshi
    single {
        ScheduleRepository(get(), get())
    }

    /**
     * Definice ViewModelu. Koin automaticky vstříkne repository a service.
     * Používá se specifická DSL funkce 'viewModel'.
     */
    viewModel {
        ScheduleViewModel(androidApplication(), get(), get())
    }
}
