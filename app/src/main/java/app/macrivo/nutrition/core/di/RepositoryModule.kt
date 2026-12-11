package app.macrivo.nutrition.core.di

import app.macrivo.nutrition.data.coordinatior.LogFoodCoordinator
import app.macrivo.nutrition.data.coordinatior.LogFoodCoordinatorImpl
import app.macrivo.nutrition.sync.SyncManager
import app.macrivo.nutrition.sync.SyncManagerImpl
import app.macrivo.nutrition.sync.SyncScheduler
import app.macrivo.nutrition.sync.SyncSchedulerImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindScheduler(
        impl: SyncSchedulerImpl
    ): SyncScheduler

    @Binds
    abstract fun bindSyncManager(
        impl: SyncManagerImpl
    ): SyncManager

    @Binds
    abstract fun bindLogFoodCoordinator(
        impl: LogFoodCoordinatorImpl
    ): LogFoodCoordinator


}