package com.example.myapplication

import android.content.pm.ApplicationInfo
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.FrameLayout
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showVideoAnimation()
    }

    private fun showVideoAnimation() {
        val root = FrameLayout(this)
        root.setBackgroundColor(Color.BLACK)

        val videoView = VideoView(this)
        videoView.layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        val uri = Uri.parse("android.resource://$packageName/${R.raw.lv_0_20261210172556}")
        videoView.setVideoURI(uri)
        videoView.setOnPreparedListener { it.isLooping = false }
        videoView.setOnCompletionListener { showGameList() }
        videoView.setOnErrorListener { _, _, _ ->
            showGameList()
            true
        }

        root.addView(videoView)
        setContentView(root)
        videoView.start()
    }

    private fun showGameList() {
        val pm = packageManager
        val apps = pm.getInstalledApplications(0).filter {
            it.category == ApplicationInfo.CATEGORY_GAME &&
            pm.getLaunchIntentForPackage(it.packageName) != null
        }.sortedBy { pm.getApplicationLabel(it).toString() }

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
