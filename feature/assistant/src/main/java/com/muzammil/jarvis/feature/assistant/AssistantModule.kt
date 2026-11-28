package com.muzammil.jarvis.feature.assistant

import com.muzammil.jarvis.core.common.model.CommandEngine
import com.muzammil.jarvis.core.common.model.CommandHandler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AssistantModule {
    @Binds
    @Singleton
    abstract fun bindCommandEngine(impl: DefaultCommandEngine): CommandEngine

    /** Ensures Set of CommandHandler is available even before feature modules contribute. */
    @Multibinds
    abstract fun commandHandlers(): Set<CommandHandler>
}
