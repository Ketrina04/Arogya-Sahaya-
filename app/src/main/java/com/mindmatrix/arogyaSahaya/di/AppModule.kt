package com.mindmatrix.arogyaSahaya.di

import android.content.Context
import androidx.room.Room
import com.google.ai.client.generativeai.GenerativeModel
import com.mindmatrix.arogyaSahaya.BuildConfig
import com.mindmatrix.arogyaSahaya.data.local.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): SahayaDatabase =
        Room.databaseBuilder(ctx, SahayaDatabase::class.java, "sahaya_db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideProfileDao(db: SahayaDatabase): ProfileDao = db.profileDao()
    @Provides fun provideMedicationDao(db: SahayaDatabase): MedicationDao = db.medicationDao()
    @Provides fun provideVitalDao(db: SahayaDatabase): VitalDao = db.vitalDao()
    @Provides fun provideHealthCampDao(db: SahayaDatabase): HealthCampDao = db.healthCampDao()
    @Provides fun provideDoseLogDao(db: SahayaDatabase): DoseLogDao = db.doseLogDao()

    @Provides @Singleton
    fun provideGemini(): GenerativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )
}
