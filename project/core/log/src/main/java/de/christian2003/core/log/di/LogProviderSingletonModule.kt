package de.christian2003.core.log.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob


@Module
@InstallIn(SingletonComponent::class)
internal class LogProviderSingletonModule {

    @Provides
    fun provideCoroutineScope(): CoroutineScope {
        //Logging relies on file operations heavily, so we can safely assume that the IO dispatcher is best here
        return CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }

}
