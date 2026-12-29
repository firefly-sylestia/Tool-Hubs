package com.sylestia.toolhubs.fireflypresence.shizuku

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import rikka.shizuku.Shizuku

data class ShizukuConnectionState(val running: Boolean, val permissionGranted: Boolean) {
    val ready: Boolean get() = running && permissionGranted
    val label: String get() = when {
        !running -> "Shizuku service is not running"
        !permissionGranted -> "Shizuku permission needed"
        else -> "Shizuku connected"
    }
}

object ShizukuSpotifyAssist {
    private const val REQUEST_CODE = 7314
    private var pending: ((String) -> Unit)? = null
    private var resumeAfterPermission = false
    private var registered = false
    private var bound = false
    private var appContext: Context? = null
    private var remote: IShizukuMediaControl? = null

    fun connectionState(): ShizukuConnectionState {
        val running = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        val granted = running && runCatching {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)
        return ShizukuConnectionState(running, granted)
    }

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == REQUEST_CODE) {
            if (grantResult == PackageManager.PERMISSION_GRANTED) {
                if (resumeAfterPermission) bindService()
                else finish("Shizuku connected. Firefly permission is granted.")
            } else {
                finish("Shizuku permission was denied. Approve Firefly in Shizuku and retry.")
            }
        }
    }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        // UI polls connectionState while resumed; this listener keeps the API registered.
    }
    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        remote = null
        bound = false
        finish("Shizuku service stopped. Start it again from Shizuku.")
    }

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, service: IBinder) {
            remote = IShizukuMediaControl.Stub.asInterface(service)
            bound = true
            Thread {
                val result = runCatching { remote?.resumeSpotify() ?: "Shizuku service did not respond." }
                    .getOrElse { "Shizuku error: ${it.message ?: it.javaClass.simpleName}" }
                finish(result)
            }.start()
        }
        override fun onServiceDisconnected(name: ComponentName) {
            remote = null
            bound = false
        }
    }

    private fun registerListeners() {
        if (registered) return
        Shizuku.addRequestPermissionResultListener(permissionListener)
        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        registered = true
    }

    @Synchronized
    fun requestAccess(context: Context, callback: (String) -> Unit) {
        pending = callback
        resumeAfterPermission = false
        appContext = context.applicationContext
        if (!connectionState().running) {
            finish("Shizuku is not running. Start it using Wireless Debugging, then return to Firefly.")
            return
        }
        try {
            registerListeners()
            if (connectionState().permissionGranted) finish("Shizuku connected. Firefly permission is granted.")
            else Shizuku.requestPermission(REQUEST_CODE)
        } catch (error: Exception) {
            finish("Shizuku check failed: ${error.message ?: error.javaClass.simpleName}")
        }
    }

    @Synchronized
    fun resume(context: Context, callback: (String) -> Unit) {
        pending = callback
        resumeAfterPermission = true
        appContext = context.applicationContext
        if (!connectionState().running) {
            finish("Shizuku is not running. Start its service using Wireless Debugging, then retry.")
            return
        }
        try {
            registerListeners()
            if (connectionState().permissionGranted) bindService()
            else Shizuku.requestPermission(REQUEST_CODE)
        } catch (error: Exception) {
            finish("Shizuku is unavailable: ${error.message ?: error.javaClass.simpleName}")
        }
    }

    @Synchronized
    private fun bindService() {
        val context = appContext ?: return finish("Firefly context unavailable. Retry from the app.")
        if (bound && remote != null) {
            Thread {
                finish(runCatching { remote?.resumeSpotify() ?: "Shizuku service unavailable." }
                    .getOrElse { "Shizuku error: ${it.message}" })
            }.start()
            return
        }
        try {
            val args = Shizuku.UserServiceArgs(ComponentName(context, ShizukuMediaControlService::class.java))
                .daemon(false).processNameSuffix("spotifyassist").version(2)
            Shizuku.bindUserService(args, connection)
        } catch (error: Exception) {
            finish("Could not bind Shizuku service: ${error.message ?: error.javaClass.simpleName}")
        }
    }

    @Synchronized
    private fun finish(message: String) {
        val callback = pending
        pending = null
        callback?.invoke(message)
    }
}
