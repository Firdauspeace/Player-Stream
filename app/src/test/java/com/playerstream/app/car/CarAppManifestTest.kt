package com.playerstream.app.car

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Android Auto lists an app in its launcher only when these declarations are present. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35, 36])
class CarAppManifestTest {
    private val ctx: Context = ApplicationProvider.getApplicationContext()

    @Test fun carAppServiceIsExportedWithPoiCategory() {
        val info = ctx.packageManager.getServiceInfo(ComponentName(ctx, PlayerStreamCarAppService::class.java), 0)
        assertTrue(info.exported)
        val found = ctx.packageManager.queryIntentServices(
            Intent("androidx.car.app.CarAppService").addCategory("androidx.car.app.category.POI").setPackage(ctx.packageName), 0,
        )
        assertEquals(PlayerStreamCarAppService::class.java.name, found.single().serviceInfo.name)
    }

    @Test fun declaresTemplateAppForAndroidAuto() {
        val meta = ctx.packageManager.getApplicationInfo(ctx.packageName, PackageManager.GET_META_DATA).metaData
        assertTrue(meta.getInt("com.google.android.gms.car.application") != 0)
        assertEquals(1, meta.getInt("androidx.car.app.minCarApiLevel"))
    }
}
