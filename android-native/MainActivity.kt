package com.example.myapplication

import android.app.AlertDialog
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var selectedPackage: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        showSplashAnimation()
    }

    private fun showSplashAnimation() {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setBackgroundColor(Color.BLACK)

        val video = VideoView(this)
        video.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        val uri = Uri.parse("android.resource://$packageName/${R.raw.lv_0_20261210172556}")
        video.setVideoURI(uri)
        video.setOnCompletionListener { showGameList() }
        video.setOnErrorListener { _, _, _ ->
            showGameList()
            true
        }

        layout.addView(video)
        setContentView(layout)
        video.start()
    }

    private fun showGameList() {
        val pm = packageManager
        val prefs = getSharedPreferences("game_space", MODE_PRIVATE)
        val addedPackages = prefs.getStringSet("added_games", emptySet())?.toList() ?: emptyList()
        val addedApps = addedPackages.mapNotNull {
            try { pm.getApplicationInfo(it, 0) } catch (e: Exception) { null }
        }

        val root = LinearLayout(this)
        root.orientation = LinearLayout.HORIZONTAL
        root.setBackgroundColor(Color.BLACK)

        val leftLayout = LinearLayout(this)
        leftLayout.orientation = LinearLayout.VERTICAL
        leftLayout.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.4f)
        leftLayout.setPadding(30, 30, 30, 30)

        val title = TextView(this)
        title.text = "GAME SPACE"
        title.setTextColor(Color.WHITE)
        title.textSize = 24f
        title.typeface = Typeface.DEFAULT_BOLD
        leftLayout.addView(title)

        val grid = GridView(this)
        grid.numColumns = 3
        grid.verticalSpacing = 20
        grid.horizontalSpacing = 20
        grid.setPadding(0, 30, 0, 30)
        grid.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        )

        grid.adapter = object : BaseAdapter() {
            override fun getCount() = addedApps.size
            override fun getItem(position: Int) = addedApps[position]
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val app = addedApps[position]
                val item = LinearLayout(this@MainActivity)
                item.orientation = LinearLayout.VERTICAL
                item.gravity = Gravity.CENTER
                item.setPadding(10, 10, 10, 10)

                val icon = ImageView(this@MainActivity)
                icon.setImageDrawable(pm.getApplicationIcon(app))
                icon.layoutParams = LinearLayout.LayoutParams(120, 120)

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

        val rightLayout = LinearLayout(this)
        rightLayout.orientation = LinearLayout.VERTICAL
        rightLayout.gravity = Gravity.CENTER
        rightLayout.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        rightLayout.setPadding(30, 30, 30, 30)

        val selectedIcon = ImageView(this)
        selectedIcon.layoutParams = LinearLayout.LayoutParams(180, 180)
        rightLayout.addView(selectedIcon)

        val selectedName = TextView(this)
        selectedName.text = "Pilih Game"
        selectedName.setTextColor(Color.WHITE)
        selectedName.textSize = 28f
        selectedName.typeface = Typeface.DEFAULT_BOLD
        selectedName.gravity = Gravity.CENTER
        selectedName.setPadding(0, 20, 0, 20)
        rightLayout.addView(selectedName)

        val startButton = Button(this)
        startButton.text = "Mulai Game"
        startButton.setOnClickListener {
            val pkg = selectedPackage
            if (pkg != null) {
                val intent = pm.getLaunchIntentForPackage(pkg)
                if (intent != null) {
                    try { startService(Intent(this, OverlayService::class.java)) } catch (e: Exception) {}
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "Game tidak bisa dibuka", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Pilih game dulu", Toast.LENGTH_SHORT).show()
            }
        }
        rightLayout.addView(startButton)

        grid.setOnItemClickListener { _, _, position, _ ->
            val app = addedApps[position]
            selectedPackage = app.packageName
            selectedName.text = pm.getApplicationLabel(app).toString()
            selectedIcon.setImageDrawable(pm.getApplicationIcon(app))
        }

        grid.setOnItemLongClickListener { _, _, position, _ ->
            val app = addedApps[position]
            AlertDialog.Builder(this)
                .setTitle("Hapus Game")
                .setMessage("Hapus " + pm.getApplicationLabel(app) + " dari Game Space?")
                .setPositiveButton("Hapus") { _, _ ->
                    val newSet = prefs.getStringSet("added_games", emptySet())?.toMutableSet() ?: mutableSetOf()
                    newSet.remove(app.packageName)
                    prefs.edit().putStringSet("added_games", newSet).apply()
                    selectedPackage = null
                    showGameList()
                }
                .setNegativeButton("Batal", null)
                .show()
            true
        }

        val addButton = Button(this)
        addButton.text = "Tambah Game"
        addButton.setOnClickListener {
            val allApps = pm.getInstalledApplications(0).filter {
                pm.getLaunchIntentForPackage(it.packageName) != null &&
                it.flags and ApplicationInfo.FLAG_SYSTEM == 0 &&
                it.packageName != packageName
            }.sortedBy { pm.getApplicationLabel(it).toString() }

            val names = allApps.map { pm.getApplicationLabel(it).toString() }.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("Tambah Game")
                .setItems(names) { _, which ->
                    val pkg = allApps[which].packageName
                    val newSet = prefs.getStringSet("added_games", emptySet())?.toMutableSet() ?: mutableSetOf()
                    newSet.add(pkg)
                    prefs.edit().putStringSet("added_games", newSet).apply()
                    showGameList()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
        leftLayout.addView(grid)
        leftLayout.addView(addButton)

        root.addView(leftLayout)
        root.addView(rightLayout)
        setContentView(root)
    }
}
