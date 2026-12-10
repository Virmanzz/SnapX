package com.snapspace.app

import android.os.Bundle
import com.getcapacitor.BridgeActivity

class MainActivity : BridgeActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        registerPlugin(GameListPlugin::class.java)
        super.onCreate(savedInstanceState)
    }
}
