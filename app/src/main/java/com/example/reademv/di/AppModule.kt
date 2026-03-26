package com.example.reademv.di


import android.content.Context
import androidx.room.Room
import androidx.work.WorkManager
import com.example.reademv.data.datasource.enrolment.EnrolmentDataSource
import com.example.reademv.data.datasource.enrolment.EnrolmentDataSourceImpl
import com.example.reademv.data.datasource.remoteConfig.RemoteConfigDataSource
import com.example.reademv.data.datasource.remoteConfig.RemoteConfigDataSourceImpl
import com.example.reademv.data.datasource.user.UserDataSource
import com.example.reademv.data.datasource.user.UserDataSourceImpl
import com.example.reademv.data.local.BribankDatabase
import com.example.reademv.data.local.remoteConfig.RemoteConfigDao
import com.example.reademv.data.local.remoteConfig.enrolment.EnrolmentDao
import com.example.reademv.data.local.user.UserDao
import com.example.reademv.data.remote.DynamicRetrofit
import com.example.reademv.data.repository.EnrolmentRepository
import com.example.reademv.data.repository.RemoteConfigurationRepository
import com.example.reademv.data.repository.UserRepository
import com.example.reademv.data.session.SessionStore
import com.example.reademv.data.manager.ConnectionStatusManager
import com.example.reademv.deviceService.DeviceIdProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * @author JOTSA MIKAEL
 * Perform dependency injections here
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideSessionStore(@ApplicationContext ctx: Context) = SessionStore(ctx)

    @Provides @Singleton
    fun provideDeviceIdProvider(@ApplicationContext ctx: Context) = DeviceIdProvider(ctx)

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext app: Context): BribankDatabase =
        Room.databaseBuilder(app, BribankDatabase::class.java, "bribank.db")
            .fallbackToDestructiveMigration()
        .build()

    // ⬇️ NEW: provide DAOs so Hilt can inject them
    @Provides
    fun provideRemoteConfigDao(db: BribankDatabase): RemoteConfigDao = db.remoteConfigDao()

    @Provides
    fun provideEnrolmentDao(db: BribankDatabase): EnrolmentDao = db.enrolmentDao()

    @Provides
    fun provideUserDao(db: BribankDatabase): UserDao = db.userDao()

    @Provides @Singleton
    fun provideRemoteConfigDataSource(
        dynRetrofit: DynamicRetrofit,
        remoteConfigDatabase: BribankDatabase
    ): RemoteConfigDataSource =
        RemoteConfigDataSourceImpl(dynRetrofit, remoteConfigDatabase)

    @Provides @Singleton
    fun providesRemoteConfigurationRepository(
        remoteConfigDataSource: RemoteConfigDataSource
    ): RemoteConfigurationRepository =
        RemoteConfigurationRepository(remoteConfigDataSource)

    @Provides @Singleton
    fun provideUserDataSource(
        dynRetrofit: DynamicRetrofit,
        bribank: BribankDatabase
    ): UserDataSource =
        UserDataSourceImpl(dynRetrofit,bribank)

    @Provides @Singleton
    fun providesUserRepository(
        userDataSource: UserDataSource
    ): UserRepository =
        UserRepository(userDataSource)

    @Provides @Singleton
    fun provideConnectionStatusManager(
        dynamicRetrofit: DynamicRetrofit,
        sessionStore: SessionStore
    ): ConnectionStatusManager = ConnectionStatusManager(dynamicRetrofit, sessionStore)

    // enrolment
    @Provides @Singleton
    fun provideEnrolmentDataSource(
        dynRetrofit: DynamicRetrofit,
        bribank: BribankDatabase,
        deviceIdProvider: DeviceIdProvider
    ): EnrolmentDataSource = EnrolmentDataSourceImpl(dynRetrofit,bribank, deviceIdProvider)


    @Provides @Singleton
    fun providesEnrolmentRepository(
        enrolmentDataSource: EnrolmentDataSource,
        workManager: WorkManager
    ): EnrolmentRepository = EnrolmentRepository(enrolmentDataSource,workManager,)

    //work manager
    @Provides
    @Singleton
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager {
        return WorkManager.getInstance(context)
    }
}

