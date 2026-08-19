package com.bluemesh.watch

import android.app.Application
import com.bluemesh.android.mesh.PowerManager
import com.bluemesh.watch.notification.WearNotificationCoordinator
import com.bluemesh.watch.ui.WearPeerIdentityState

class BitchatWatchApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        PowerManager.getInstance(applicationContext)
        WearNotificationCoordinator.getInstance(applicationContext)
        WearPeerIdentityState.initialize(applicationContext)
    }
}
