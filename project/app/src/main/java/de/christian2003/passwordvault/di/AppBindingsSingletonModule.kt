package de.christian2003.passwordvault.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import de.christian2003.core.common.domain.abstraction.LandingPlugin
import de.christian2003.passwordvault.domain.repositories.HelpPagesRepository
import de.christian2003.passwordvault.domain.repositories.LegalPagesRepository
import de.christian2003.passwordvault.domain.repositories.OtherSoftwareRepository
import de.christian2003.passwordvault.domain.repositories.UpdateRepository
import de.christian2003.passwordvault.infrastructure.helppages.RestHelpPagesRepository
import de.christian2003.passwordvault.infrastructure.legal.RestLegalPagesRepository
import de.christian2003.passwordvault.infrastructure.othersoftware.RestOtherSoftwareRepository
import de.christian2003.passwordvault.infrastructure.update.RestUpdateRepository
import de.christian2003.passwordvault.presentation.ui.quickaccess.QuickAccessPlugin


@Module
@InstallIn(SingletonComponent::class)
internal abstract class CommonBindingsSingletonModule {

    //========================= DOMAIN REPOSITORIES =========================

    @Binds
    abstract fun bindOtherSoftwareRepository(
        impl: RestOtherSoftwareRepository
    ): OtherSoftwareRepository

    @Binds
    abstract fun bindHelpPagesRepository(
        impl: RestHelpPagesRepository
    ): HelpPagesRepository

    @Binds
    abstract fun bindLegalPagesRepository(
        impl: RestLegalPagesRepository
    ): LegalPagesRepository

    @Binds
    abstract fun bindUpdateRepository(
        impl: RestUpdateRepository
    ): UpdateRepository



    //========================= PLUGINS =========================

    @Binds
    @IntoSet
    abstract fun bindQuickAccessPlugin(
        impl: QuickAccessPlugin
    ): LandingPlugin

}
