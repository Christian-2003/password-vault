package de.christian2003.core.log.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import de.christian2003.core.log.domain.services.LogWriter
import de.christian2003.core.log.infrastructure.AndroidLogWriter
import de.christian2003.core.log.infrastructure.FileLogWriter


/**
 * DI setup for the :core:log module.
 */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class LogBindingsSingletonModule {

    //========================= DOMAIN SERVICES =========================

    @Binds
    @IntoSet
    abstract fun bindAndroidLogWriter(
        impl: AndroidLogWriter
    ): LogWriter

    @Binds
    @IntoSet
    abstract fun bindFileLogWriter(
        impl: FileLogWriter
    ): LogWriter

}
