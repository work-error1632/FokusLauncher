package com.lu4p.fokuslauncher.utils

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.lu4p.fokuslauncher.R
import com.lu4p.fokuslauncher.deviceadmin.LockScreenDeviceAdminReceiver

object DeviceAdminLockHelper {
    private fun adminComponent(context: Context) =
            ComponentName(context, LockScreenDeviceAdminReceiver::class.java)

    private fun devicePolicyManager(context: Context): DevicePolicyManager =
            requireNotNull(context.getSystemService(DevicePolicyManager::class.java)) {
                "DevicePolicyManager is unavailable"
            }

    fun isDeviceAdminActive(context: Context): Boolean {
        return devicePolicyManager(context).isAdminActive(adminComponent(context))
    }

    fun activationIntent(context: Context): Intent =
            Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent(context))
                putExtra(
                        DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                        context.getString(R.string.device_admin_lock_explanation),
                )
            }

    fun openActivationPrompt(context: Context) {
        if (isDeviceAdminActive(context)) return
        context.startActivity(
                activationIntent(context).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    fun removeDeviceAdmin(context: Context) {
        val devicePolicyManager = devicePolicyManager(context)
        val component = adminComponent(context)
        if (devicePolicyManager.isAdminActive(component)) {
            devicePolicyManager.removeActiveAdmin(component)
        }
    }

    fun lockScreenIfPossible(context: Context): Boolean {
        if (!isDeviceAdminActive(context)) return false
        return try {
            devicePolicyManager(context).lockNow()
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
