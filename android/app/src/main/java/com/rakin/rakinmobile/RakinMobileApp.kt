package com.rakin.rakinmobile

import android.app.Application
import com.rakin.rakinmobile.data.NotificationHelper

class RakinMobileApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannel(this)
    }
}
