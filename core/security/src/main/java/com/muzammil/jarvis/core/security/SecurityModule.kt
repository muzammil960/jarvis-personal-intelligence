package com.muzammil.jarvis.core.security

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * [SecureCredentialStore] is constructor-injected via [@javax.inject.Singleton].
 * This module exists for future security bindings (e.g. alternative store impls).
 */
@Module
@InstallIn(SingletonComponent::class)
object SecurityModule
