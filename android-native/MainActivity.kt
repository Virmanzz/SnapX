package com.example.myapplication

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.GridView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.widget.BaseAdapter
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showSplashAnimation()
    }

    private fun showSplashAnimation() {
        val root = FrameLayout(this)
        root.setBackgroundColor(Color.BLACK)

        val splash = TextView(this)
        splash.text = "GAME SPACE"
        splash.setTextColor(Color.WHITE)
        splash.textSize = 34f
        splash.typeface = Typeface.DEFAULT_BOLD
        splash.gravity = Gravity.CENTER
        splash.layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        root.addView(splash)
        setContentView(root)

        splash.scaleX = 0.5f
        splash.scaleY = 0.5f
        splash.alpha = 0f

        splash.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(900)
            .setInterpolator(OvershootInterpolator())
            .withEndAction {
                Handler(Looper.getMainLooper()).postDelayed({
                    showGameList()
                }, 600)
            }
            .start()
    }

    private fun showGameList() {
        val pm = packageManager
        val apps = pm.getInstalledApplications(0).filter {
            it.category == ApplicationInfo.CATEGORY_GAME &&
            pm.getLaunchIntentForPackage(it.packageName) != null
        }.sortedBy { pm.getApplicationLabel(it).toString().lowercase() }

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setBackgroundColor(Color.BLACK)

        val title = TextView(this)
        title.text = "GAME SPACE"
        title.setTextColor(Color.WHITE)
        title.textSize = 24f
        title.typeface = Typeface.DEFAULT_BOLD
        title.setPadding(40, 60, 40, 40)
        layout.addView(title)

        val grid = GridView(this)
        grid.numColumns = 4
        grid.verticalSpacing = 30
        grid.horizontalSpacing = 20
        grid.setPadding(30, 20, 30, 30)

        grid.adapter = object : BaseAdapter() {
            override fun getCount() = apps.size
            override fun getItem(position: Int) = apps[position]
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val app = apps[position]
                val item = LinearLayout(this@MainActivity)
                item.orientation = LinearLayout.VERTICAL
                item.gravity = Gravity.CENTER

                val icon = ImageView(this@MainActivity)
                icon.setImageDrawable(pm.getApplicationIcon(app))
                icon.layoutParams = LinearLayout.LayoutParams(140, 140)

                val name = TextView(this@MainActivity)
                name.text = pm.getApplicationLabel(app)
                name.setTextColor(Color.WHITE)
                name.textSize = 12f
                name.gravity = Gravity.CENTER
                name.maxLines = 1

                item.addView(icon)
                item.addView(name)
                return item
            }
        }

        grid.setOnItemClickListener { _, _, position, _ ->
            val pkg = apps[position].packageName
            val intent = pm.getLaunchIntentForPackage(pkg)
            if (intent != null) startActivity(intent)
        }

        layout.addView(grid)
        setContentView(layout)
    }
}
