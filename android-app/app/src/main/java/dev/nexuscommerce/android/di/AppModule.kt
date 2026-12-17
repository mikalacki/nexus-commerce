package dev.nexuscommerce.android.di

import dev.nexuscommerce.android.data.local.TokenManager
import dev.nexuscommerce.android.data.remote.RetrofitClient
import dev.nexuscommerce.android.data.repository.CommerceRepository
import dev.nexuscommerce.android.ui.viewmodel.MainViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { TokenManager(androidContext()) }
    single { RetrofitClient.create(get()) }
    single { CommerceRepository(get(), get()) }
    viewModel { MainViewModel(get()) }
}
