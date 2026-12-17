package org.microg.gms.accountsettings.ui

import android.os.Handler
import android.os.Looper

const val KEY_NOTIFICATION_ID = "notificationId"

fun runOnMainLooper(method: () -> Unit) {
    Handler(Looper.getMainLooper()).post(method)
}
