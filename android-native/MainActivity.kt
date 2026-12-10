package com.snapspace.app
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import com.getcapacitor.BridgeActivity
class MainActivity : BridgeActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
   startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
  } else {
   val i = Intent(this, OverlayService::class.java)
   if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
  }
 }
}
