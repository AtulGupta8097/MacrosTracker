package app.macrivo.nutrition.core.di

import android.content.Context
import androidx.work.WorkManager
import app.macrivo.nutrition.data.datastore.EncryptedTokenDataStore
import app.macrivo.nutrition.data.datastore.TokenDataStore
import app.macrivo.nutrition.data.local.dao.CustomFoodDao
import app.macrivo.nutrition.data.local.dao.DailySummaryDao
import app.macrivo.nutrition.data.local.dao.FoodDetailDao
import app.macrivo.nutrition.data.local.dao.FoodLogDao
import app.macrivo.nutrition.data.local.dao.FoodSearchDao
import app.macrivo.nutrition.data.local.dao.MacroTargetDao
import app.macrivo.nutrition.data.local.dao.MyMealsDao
import app.macrivo.nutrition.data.local.dao.SavedFoodDao
import app.macrivo.nutrition.data.local.dao.UserProfileDao
import app.macrivo.nutrition.data.local.dao.WeightLogDao
import app.macrivo.nutrition.data.remote.api.FatSecretApiService
import app.macrivo.nutrition.data.repository.AuthRepositoryImp
import app.macrivo.nutrition.data.repository.CustomFoodRepositoryImpl
import app.macrivo.nutrition.data.repository.DailySummaryRepositoryImpl
import app.macrivo.nutrition.data.repository.FoodLogRepositoryImpl
import app.macrivo.nutrition.data.repository.FoodRepositoryImpl
import app.macrivo.nutrition.data.repository.MacroTargetRepositoryImpl
import app.macrivo.nutrition.data.repository.MyMealRepositoryImpl
import app.macrivo.nutrition.data.repository.SavedFoodRepositoryImpl
import app.macrivo.nutrition.data.repository.UserProfileRepositoryImpl
import app.macrivo.nutrition.data.repository.WeightRepositoryImpl
import app.macrivo.nutrition.domain.repository.AuthRepository
import app.macrivo.nutrition.domain.repository.CustomFoodRepository
import app.macrivo.nutrition.domain.repository.DailySummaryRepository
import app.macrivo.nutrition.domain.repository.FoodLogRepository
import app.macrivo.nutrition.domain.repository.FoodRepository
import app.macrivo.nutrition.domain.repository.MacroTargetRepository
import app.macrivo.nutrition.domain.repository.MyMealRepository
import app.macrivo.nutrition.domain.repository.SavedFoodRepository
import app.macrivo.nutrition.domain.repository.UserProfileRepository
import app.macrivo.nutrition.domain.repository.WeightRepository
import app.macrivo.nutrition.domain.session.SessionManager
import app.macrivo.nutrition.domain.session.SessionManagerImpl
import app.macrivo.nutrition.sync.SyncScheduler
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Qualifier
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun provideFirebaseAuth(): FirebaseAuth =
        FirebaseAuth.getInstance()

    @Singleton
    @Provides
    fun provideAuthRepository(auth: FirebaseAuth): AuthRepository =
        AuthRepositoryImp(auth)

    @Singleton
    @Provides
    fun provideSessionManager(auth: FirebaseAuth): SessionManager =
        SessionManagerImpl(auth)

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        val firestore = FirebaseFirestore.getInstance()
        val settings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .setCacheSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
            .build()
        firestore.firestoreSettings = settings
        return firestore
    }

    @Provides
    @Singleton
    fun provideMacroTargetRepository(
        dao: MacroTargetDao,
        firestore: FirebaseFirestore,
        sessionManager: SessionManager,
        syncScheduler: SyncScheduler
    ): MacroTargetRepository =
        MacroTargetRepositoryImpl(
            dao,
            firestore,
            sessionManager,
            syncScheduler
        )

    @Provides
    @Singleton
    fun provideUserProfileRepository(
        dao: UserProfileDao,
        firestore: FirebaseFirestore,
        sessionManager: SessionManager,
        syncScheduler: SyncScheduler,
    ): UserProfileRepository =
        UserProfileRepositoryImpl(
            dao = dao,
            firestore = firestore,
            sessionManager = sessionManager,
            scheduler = syncScheduler
        )

    @Provides
    @Singleton
    fun provideTokenDataStore(@ApplicationContext context: Context): TokenDataStore =
        EncryptedTokenDataStore(context)

    @Provides
    @Singleton
    fun provideFoodRepository(
        foodSearchDao: FoodSearchDao,
        foodDetailDao: FoodDetailDao,
        fatSecretApi: FatSecretApiService,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): FoodRepository =
        FoodRepositoryImpl(foodSearchDao, foodDetailDao, fatSecretApi, ioDispatcher)

    @Provides
    @Singleton
    fun provideFoodLogRepository(
        foodLogDao: FoodLogDao,
        firestore: FirebaseFirestore,
        sessionManager: SessionManager,
    ): FoodLogRepository =
        FoodLogRepositoryImpl(foodLogDao, firestore, sessionManager)

    @Provides
    @Singleton
    fun provideDailySummaryRepository(
        dailySummaryDao: DailySummaryDao,
        firestore: FirebaseFirestore,
        sessionManager: SessionManager,
    ): DailySummaryRepository =
        DailySummaryRepositoryImpl(dailySummaryDao, firestore, sessionManager)

    @Singleton
    @Provides
    fun provideMyMealRepository(
        myMealDao: MyMealsDao,
        firestore: FirebaseFirestore,
        sessionManager: SessionManager,
        scheduler: SyncScheduler
    ): MyMealRepository =
        MyMealRepositoryImpl(
            myMealDao,
            firestore,
            sessionManager,
            scheduler
        )

    @Singleton
    @Provides
    fun provideCustomFoodRepository(
        dao: CustomFoodDao,
        firestore: FirebaseFirestore,
        sessionManager: SessionManager,
        scheduler: SyncScheduler,
    ): CustomFoodRepository =
        CustomFoodRepositoryImpl(dao, firestore, sessionManager, scheduler)

    @IoDispatcher
    @Provides
    fun providesIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @Singleton
    fun provideWorkManager(
        @ApplicationContext context: Context
    ): WorkManager {
        return WorkManager.getInstance(context)
    }

    @Singleton
    @Provides
    fun provideWeightRepository(
        dao: WeightLogDao,
        firestore: FirebaseFirestore,
        sessionManager: SessionManager,
        scheduler: SyncScheduler,
    ): WeightRepository =
        WeightRepositoryImpl(dao, firestore, sessionManager, scheduler)

    @Singleton
    @Provides
    fun provideSavedFoodRepository(
        dao: SavedFoodDao,
        firestore: FirebaseFirestore,
        sessionManager: SessionManager,
        scheduler: SyncScheduler,
    ): SavedFoodRepository =
        SavedFoodRepositoryImpl(dao, firestore, sessionManager, scheduler)

}

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher