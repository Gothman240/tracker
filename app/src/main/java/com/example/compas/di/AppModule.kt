package com.example.compas.di

import androidx.room.Room
import com.example.compas.data.local.CompasDatabase
import com.example.compas.data.repository.PreparationProfileRepositoryImpl
import com.example.compas.domain.repository.PreparationProfileRepository
import com.example.compas.feature.profiles.HomeViewModel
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

    // Repository
    single<PreparationProfileRepository> { PreparationProfileRepositoryImpl(get()) }

    // ViewModel
    viewModel { HomeViewModel(get()) }
}
