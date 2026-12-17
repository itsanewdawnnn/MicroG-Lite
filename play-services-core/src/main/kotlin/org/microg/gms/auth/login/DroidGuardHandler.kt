/*
 * SPDX-FileCopyrightText: 2022 microG Project Team
 * SPDX-License-Identifier: Apache-2.0
 */

package org.microg.gms.auth.login

import android.util.Log

private const val TAG = "DroidGuardHandler"

/**
 * Core-only DroidGuard bridge for the sign-in WebView.
 *
 * The sign-in page calls [LoginActivity]'s getDroidGuardResult JavaScript
 * interface and then waits for window.setDgResult(...) before it submits the
 * form. The full DroidGuard service is not part of MicroG Lite, so report a
 * "null" result immediately, matching the upstream fallback for devices where
 * DroidGuard is unavailable.
 */
class DroidGuardHandler(private val activity: LoginActivity) {
    fun start(dg: String) {
        Log.d(TAG, "DroidGuard is unavailable in the core-only build; returning null result")
        activity.runScript("window.setDgResult('null')")
    }
}
