package io.github.aedev.flow.sync

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncManager
    @Inject
    constructor() {
        val isBusy: Boolean = false
    }
