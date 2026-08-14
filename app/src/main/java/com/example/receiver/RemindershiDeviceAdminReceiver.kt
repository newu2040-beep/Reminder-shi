package com.example.receiver

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.RemindershiApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RemindershiDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Toast.makeText(context, "Commitment Lock Active: Uninstall protection enabled", Toast.LENGTH_SHORT).show()
        CoroutineScope(Dispatchers.IO).launch {
            RemindershiApplication.instance.preferencesRepository.setCommitmentLock(true)
        }
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        return "Warning: Disabling Commitment Lock removes uninstall protection and reduces your focus accountability."
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Toast.makeText(context, "Commitment Lock Disabled", Toast.LENGTH_SHORT).show()
        CoroutineScope(Dispatchers.IO).launch {
            RemindershiApplication.instance.preferencesRepository.setCommitmentLock(false)
        }
    }
}
