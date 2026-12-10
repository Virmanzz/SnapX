package com.snapspace.app

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Base64
import com.getcapacitor.JSArray
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import java.io.ByteArrayOutputStream

@CapacitorPlugin(name = "GameList")
class GameListPlugin : Plugin() {

    @PluginMethod
    fun getInstalledApps(call: PluginCall) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolves = pm.queryIntentActivities(intent, 0)
        val arr = JSArray()
        val seen = HashSet<String>()
        for (r in resolves) {
            val pkg = r.activityInfo.packageName
            if (pkg == context.packageName || seen.contains(pkg)) continue
            seen.add(pkg)
            try {
                val ai = pm.getApplicationInfo(pkg, 0)
                val obj = JSObject()
                obj.put("label", pm.getApplicationLabel(ai).toString())
                obj.put("package", pkg)
                obj.put("icon", "data:image/png;base64," + iconToBase64(pm.getApplicationIcon(ai)))
                arr.put(obj)
            } catch (e: Exception) { }
        }
        val ret = JSObject()
        ret.put("apps", arr)
        call.resolve(ret)
    }

    @PluginMethod
    fun startOverlay(call: PluginCall) {
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(context)) {
            val i = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + context.packageName))
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(i)
            call.resolve()
            return
        }
        val svc = Intent(context, OverlayService::class.java)
        if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(svc) else context.startService(svc)
        call.resolve()
    }

    private fun iconToBase64(d: Drawable): String {
        val bmp = if (d is BitmapDrawable) d.bitmap else {
            val b = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
            val c = Canvas(b)
            d.setBounds(0, 0, c.width, c.height)
            d.draw(c)
            b
        }
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }
}
