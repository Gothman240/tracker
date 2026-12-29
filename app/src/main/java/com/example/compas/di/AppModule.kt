package com.example.compas.di

import androidx.room.Room
import com.example.compas.data.local.CompasDatabase
import com.example.compas.data.repository.ActiveSessionRepositoryImpl
import com.example.compas.data.repository.PreparationProfileRepositoryImpl
import com.example.compas.domain.repository.ActiveSessionRepository
import com.example.compas.domain.repository.PreparationProfileRepository
import com.example.compas.ui.screens.ActiveSessionViewModel
import com.example.compas.ui.screens.HomeViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    // Room Database
    single {
        Room.databaseBuilder(
            androidContext(),
            CompasDatabase::class.java,
            "compas_database"
        ).fallbackToDestructiveMigration().build()
    }

    // DAO
    single { get<CompasDatabase>().profileDao() }
    single { get<CompasDatabase>().activeSessionDao() }

    // Repository
    single<PreparationProfileRepository> { PreparationProfileRepositoryImpl(get()) }
    single<ActiveSessionRepository> { ActiveSessionRepositoryImpl(get()) }

    // ViewModel
    viewModel { HomeViewModel(get(), get()) }
    viewModel { ActiveSessionViewModel(get()) }
}
