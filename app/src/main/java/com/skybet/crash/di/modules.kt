package com.skybet.crash.di

import androidx.room.Room
import com.skybet.crash.data.database.AppDatabase
import com.skybet.crash.data.repository.AudioRepository
import com.skybet.crash.data.repository.GameRepository
import com.skybet.crash.data.repository.UserRepository
import com.skybet.crash.ui.game.GameFragmentViewModel
import com.skybet.crash.ui.game_over.GameOverFragmentViewModel
import com.skybet.crash.ui.loading.LoadingFragmentViewModel
import com.skybet.crash.ui.main_activity.MainActivityViewModel
import com.skybet.crash.ui.main_fragment.MainFragmentViewModel
import com.skybet.crash.ui.next_level_or_try_again.NextLevelOrTryAgainFragmentViewModel
import com.skybet.crash.ui.pause.PauseFragmentViewModel
import com.skybet.crash.ui.profile.ProfileFragmentViewModel
import com.skybet.crash.ui.settings.SettingsFragmentViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModules = module {

    viewModel {
        MainActivityViewModel(get())
    }

    viewModel {
        LoadingFragmentViewModel(get())
    }

    viewModel {
        MainFragmentViewModel(get())
    }

    viewModel {
        ProfileFragmentViewModel(get(), get())
    }

    viewModel {
        SettingsFragmentViewModel(get(), get())
    }

    viewModel {
        PauseFragmentViewModel(get())
    }

    viewModel {
        GameFragmentViewModel(get(), get(), get())
    }

    viewModel {
        NextLevelOrTryAgainFragmentViewModel(get(), get())
    }
    viewModel {
        GameOverFragmentViewModel(get())
    }

}

val dataBaseModule = module {
    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, "sky_bet_crash")
            .build()
    }
    single { get<AppDatabase>().getUserDao }
}

val repositoryModule = module {
    single { AudioRepository(androidContext(), get()) }
    single { UserRepository(get()) }
    single { GameRepository(androidContext(), get()) }
}