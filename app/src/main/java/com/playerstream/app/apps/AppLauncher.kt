package com.playerstream.app.apps

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

class AppLauncher(private val context: Context) : AppOpener {

    fun isInstalled(pkg: String): Boolean = context.packageManager.getLaunchIntentForPackage(pkg) != null

    override fun launch(app: StreamApp, adjacent: Boolean): LaunchTarget {
        val target = resolveLaunchTarget(app, ::isInstalled)
        when (target) {
            LaunchTarget.InApp -> Unit
            is LaunchTarget.Package -> {
                val intent = context.packageManager.getLaunchIntentForPackage(target.pkg) ?: return target
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (adjacent) intent.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
                context.startActivity(intent)
            }
            is LaunchTarget.PlayStore -> openStore(target.pkg)
        }
        return target
    }

    private fun openStore(pkg: String) {
        val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(market)
        } catch (_: ActivityNotFoundException) {
            val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try { context.startActivity(web) } catch (_: ActivityNotFoundException) { }
        }
    }
}
