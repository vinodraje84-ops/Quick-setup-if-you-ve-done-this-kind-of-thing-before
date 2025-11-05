package com.vinod.inapptranslator

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.vinod.inapptranslator.databinding.ActivityMainBinding

class MainActivity: AppCompatActivity() {
    private lateinit var b: ActivityMainBinding

    private val notifPerm = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        if (Build.VERSION.SDK_INT >= 33) {
            notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        b.btnStart.setOnClickListener {
            ensureOverlayPermission {
                startService(Intent(this, overlay.OverlayService::class.java))
                Snackbar.make(b.root, "Floating translator enabled", Snackbar.LENGTH_LONG).show()
            }
        }

        // Language toggles for quick demo (stored in prefs)
        b.switchHindi.setOnCheckedChangeListener { _, isChecked ->
            Prefs.setHindi(this, isChecked)
        }
        b.switchHinglish.setOnCheckedChangeListener { _, isChecked ->
            Prefs.setHinglish(this, isChecked)
        }
    }

    private fun ensureOverlayPermission(onGranted: () -> Unit) {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            overlayPermLauncher.launch(intent)
        } else onGranted()
    }

    private val overlayPermLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        if (Settings.canDrawOverlays(this)) {
            startService(Intent(this, overlay.OverlayService::class.java))
        } else {
            Snackbar.make(b.root, "Overlay permission required", Snackbar.LENGTH_LONG).show()
        }
    }
}