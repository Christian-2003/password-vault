package de.christian2003.core.common.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import de.christian2003.core.common.domain.repositories.FaviconRepository
import de.christian2003.core.common.domain.repositories.LogRetentionRepository
import de.christian2003.core.common.domain.services.AppInfoService
import de.christian2003.core.common.domain.services.ClipboardService
import de.christian2003.core.common.domain.services.ConnectivityCheckerService
import de.christian2003.core.common.domain.services.FilesystemService
import de.christian2003.core.common.domain.services.LogWriter
import de.christian2003.core.common.domain.services.LoggerFactory
import de.christian2003.core.common.domain.services.MigrationService
import de.christian2003.core.common.domain.services.WebRequestService
import de.christian2003.core.common.infrastructure.log.AndroidLogWriter
import de.christian2003.core.common.infrastructure.log.FileLogRetentionRepository
import de.christian2003.core.common.infrastructure.log.FileLogWriter
import de.christian2003.core.common.infrastructure.log.PasswordVaultLoggerFactory
import de.christian2003.core.common.infrastructure.migration.PasswordVaultMigrationService
import de.christian2003.core.common.infrastructure.services.AndroidAppInfoService
import de.christian2003.core.common.infrastructure.services.AndroidClipboardService
import de.christian2003.core.common.infrastructure.services.AndroidConnectivityCheckerService
import de.christian2003.core.common.infrastructure.services.AndroidFilesystemService
import de.christian2003.core.common.infrastructure.web.OkHttpWebRequestService
import de.christian2003.core.common.infrastructure.web.WebFaviconRepository


/**
 * DI setup for the :core:common module.
 */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class CommonBindingsSingletonModule {

    //========================= DOMAIN SERVICES =========================

    @Binds
    abstract fun bindClipboardService(
        impl: AndroidClipboardService
    ): ClipboardService

    @Binds
    abstract fun bindConnectivityCheckerService(
        impl: AndroidConnectivityCheckerService
    ): ConnectivityCheckerService

    @Binds
    abstract fun bindFilesystemService(
        impl: AndroidFilesystemService
    ): FilesystemService

    @Binds
    abstract fun bindWebRequestService(
        impl: OkHttpWebRequestService
    ): WebRequestService

    @Binds
    abstract fun bindMigrationService(
        impl: PasswordVaultMigrationService
    ): MigrationService

    @Binds
    abstract fun bindAppInfoService(
        impl: AndroidAppInfoService
    ): AppInfoService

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

    @Binds
    abstract fun bindLoggerFactory(
        impl: PasswordVaultLoggerFactory
    ): LoggerFactory



    //========================= DOMAIN REPOSITORIES =========================

    @Binds
    abstract fun bindFaviconRepository(
        impl: WebFaviconRepository
    ): FaviconRepository

    @Binds
    abstract fun bindRetentionRepository(
        impl: FileLogRetentionRepository
    ): LogRetentionRepository

}
