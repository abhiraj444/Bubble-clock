package com.example.transparentclock

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("ClockPrefs", Context.MODE_PRIVATE)

        val etBgTop = findViewById<EditText>(R.id.etBgTop)
        val etBgBot = findViewById<EditText>(R.id.etBgBot)
        val etOuterTint = findViewById<EditText>(R.id.etOuterTint)
        val etBondColor = findViewById<EditText>(R.id.etBondColor)
        val etMinuteColor = findViewById<EditText>(R.id.etMinuteColor)
        val etCenterTop = findViewById<EditText>(R.id.etCenterTop)
        val etCenterBot = findViewById<EditText>(R.id.etCenterBot)

        // Load saved values
        etBgTop.setText(prefs.getString("bgTop", "#2b4474"))
        etBgBot.setText(prefs.getString("bgBot", "#df917c"))
        etOuterTint.setText(prefs.getString("outerTint", "#ffffff"))
        etBondColor.setText(prefs.getString("bondColor", "#4052e0"))
        etMinuteColor.setText(prefs.getString("minuteColor", "#052345"))
        etCenterTop.setText(prefs.getString("centerTop", "#253595"))
        etCenterBot.setText(prefs.getString("centerBot", "#f5a682"))

        findViewById<Button>(R.id.btnSaveColors).setOnClickListener {
            prefs.edit().apply {
                putString("bgTop", etBgTop.text.toString())
                putString("bgBot", etBgBot.text.toString())
                putString("outerTint", etOuterTint.text.toString())
                putString("bondColor", etBondColor.text.toString())
                putString("minuteColor", etMinuteColor.text.toString())
                putString("centerTop", etCenterTop.text.toString())
                putString("centerBot", etCenterBot.text.toString())
                apply()
            }
            Toast.makeText(this, "Colors Saved! Wallpaper will update automatically.", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnSetWallpaper).setOnClickListener {
            val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    ComponentName(this@MainActivity, ClockWallpaperService::class.java)
                )
            }
            startActivity(intent)
        }
    }
}
