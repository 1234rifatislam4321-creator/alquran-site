package com.rifat.alquranwidget

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private data class AppInfo(
        val name: String,
        val packageName: String
    )

    private fun installedApps(): List<AppInfo> {
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        return packageManager.queryIntentActivities(query, 0)
            .map {
                AppInfo(
                    it.loadLabel(packageManager).toString(),
                    it.activityInfo.packageName
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.name.lowercase() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleRequest(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleRequest(intent)
    }

    private fun handleRequest(intent: Intent?) {
        val name = intent?.data?.getQueryParameter("name")?.trim()

        if (!name.isNullOrBlank()) {
            openApp(name)
        } else {
            showAppList()
        }
    }

    private fun openApp(name: String) {
        val aliases = mapOf(
            "whatsapp" to "com.whatsapp",
            "হোয়াটসঅ্যাপ" to "com.whatsapp",
            "হোয়াটসঅ্যাপ" to "com.whatsapp",
            "facebook" to "com.facebook.katana",
            "ফেসবুক" to "com.facebook.katana",
            "instagram" to "com.instagram.android",
            "ইনস্টাগ্রাম" to "com.instagram.android",
            "youtube" to "com.google.android.youtube",
            "ইউটিউব" to "com.google.android.youtube",
            "messenger" to "com.facebook.orca",
            "মেসেঞ্জার" to "com.facebook.orca",
            "imo" to "com.imo.android.imoim",
            "ইমো" to "com.imo.android.imoim"
        )

        val apps = installedApps()
        val key = name.lowercase()

        val match = apps.firstOrNull {
            it.name.equals(name, ignoreCase = true) ||
            it.packageName.equals(name, ignoreCase = true) ||
            it.packageName == aliases[key]
        } ?: apps.firstOrNull {
            it.name.contains(name, ignoreCase = true)
        }

        if (match != null) {
            val launch = packageManager.getLaunchIntentForPackage(match.packageName)
            if (launch != null) {
                startActivity(launch)
                finish()
                return
            }
        }

        Toast.makeText(this, "$name ইনস্টল করা নেই", Toast.LENGTH_LONG).show()
        val store = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://search?q=" + Uri.encode(name))
        )
        try {
            startActivity(store)
        } catch (_: Exception) {
            startActivity(Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/search?q=" +
                    Uri.encode(name) + "&c=apps")
            ))
        }
        finish()
    }

    private fun showAppList() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }

        root.addView(TextView(this).apply {
            text = "ফোনের ইনস্টল করা অ্যাপ"
            textSize = 22f
            gravity = Gravity.CENTER
            setPadding(8, 12, 8, 20)
        })

        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        installedApps().forEach { app ->
            val item = TextView(this).apply {
                text = "${app.name}\n${app.packageName}"
                textSize = 16f
                setPadding(16, 14, 16, 14)
                setOnClickListener {
                    packageManager.getLaunchIntentForPackage(app.packageName)
                        ?.let { startActivity(it) }
                }
            }
            list.addView(item)
        }

        scroll.addView(list)
        root.addView(scroll)
        setContentView(root)
    }
}
