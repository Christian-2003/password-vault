package de.christian2003.feature.accounts.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import de.christian2003.core.common.domain.abstraction.LandingPlugin
import de.christian2003.feature.accounts.ui.latest.LatestAccountsPlugin


@Module
@InstallIn(SingletonComponent::class)
internal abstract class AccountsBindingsSingletonModule {

    //========================= PLUGINS =========================

    @Binds
    @IntoSet
    abstract fun bindLatestAccountsPlugin(
        impl: LatestAccountsPlugin
    ): LandingPlugin

}
