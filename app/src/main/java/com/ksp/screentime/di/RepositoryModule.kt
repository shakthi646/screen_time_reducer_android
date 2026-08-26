package com.ksp.screentime.di

import com.ksp.screentime.data.repository.AppRuleRepositoryImpl
import com.ksp.screentime.data.repository.ChallengeRepositoryImpl
import com.ksp.screentime.data.repository.FocusRepositoryImpl
import com.ksp.screentime.data.repository.PreferencesRepositoryImpl
import com.ksp.screentime.data.repository.UnlockRepositoryImpl
import com.ksp.screentime.data.repository.UsageRepositoryImpl
import com.ksp.screentime.domain.repository.AppRuleRepository
import com.ksp.screentime.domain.repository.ChallengeRepository
import com.ksp.screentime.domain.repository.FocusRepository
import com.ksp.screentime.domain.repository.PreferencesRepository
import com.ksp.screentime.domain.repository.UnlockRepository
import com.ksp.screentime.domain.repository.UsageRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds abstract fun bindUsageRepo(impl: UsageRepositoryImpl): UsageRepository
    @Binds abstract fun bindUnlockRepo(impl: UnlockRepositoryImpl): UnlockRepository
    @Binds abstract fun bindAppRuleRepo(impl: AppRuleRepositoryImpl): AppRuleRepository
    @Binds abstract fun bindFocusRepo(impl: FocusRepositoryImpl): FocusRepository
    @Binds abstract fun bindChallengeRepo(impl: ChallengeRepositoryImpl): ChallengeRepository
    @Binds abstract fun bindPrefsRepo(impl: PreferencesRepositoryImpl): PreferencesRepository
}
