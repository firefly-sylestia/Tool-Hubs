package com.sylestia.toolhubs.fireflypresence.shizuku

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import rikka.shizuku.Shizuku

object ShizukuSpotifyAssist {
    private const val REQUEST_CODE = 7314
    private var pending: ((String) -> Unit)? = null
    private var registered = false
    private var bound = false
    private var appContext: Context? = null
    private var remote: IShizukuMediaControl? = null

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == REQUEST_CODE) {
            if (grantResult == PackageManager.PERMISSION_GRANTED) bindService()
            else finish("Shizuku permission was denied. Approve Firefly in Shizuku and retry.")
        }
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

    @Synchronized
    fun resume(context: Context, callback: (String) -> Unit) {
        pending = callback
        appContext = context.applicationContext
        if (!Shizuku.pingBinder()) {
            finish("Shizuku is not running. Start its service using Wireless Debugging, then retry.")
            return
        }
        if (!registered) {
            Shizuku.addRequestPermissionResultListener(permissionListener)
            registered = true
        }
        try {
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) bindService()
            else {
                finish("Approve the Shizuku permission prompt to continue.")
                Shizuku.requestPermission(REQUEST_CODE)
            }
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
                .daemon(false).processNameSuffix("spotifyassist").version(1)
            Shizuku.bindUserService(args, connection)
            finish("Connecting to Shizuku…")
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
