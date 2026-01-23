package com.example.myapplication

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.myapplication.manager.UpdateManager
import com.example.myapplication.model.VersionInfo
import com.example.myapplication.ui.me.MeFragment
import com.example.myapplication.ui.portal.PortalFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var layoutUpdate: LinearLayout
    private lateinit var pbUpdate: ProgressBar
    private lateinit var tvProgress: TextView

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.INTERNET] == true) {
            checkUpdate()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        layoutUpdate = findViewById(R.id.layout_update_progress)
        pbUpdate = findViewById(R.id.pb_update)
        tvProgress = findViewById(R.id.tv_progress)
        
        val navView: BottomNavigationView = findViewById(R.id.nav_view)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, PortalFragment())
                .commit()
        }

        navView.setOnItemSelectedListener { item ->
            val transaction = supportFragmentManager.beginTransaction()
            when (item.itemId) {
                R.id.navigation_home -> {
                    // Navigate to Home (Left): Enter from Left, Exit to Right
                    transaction.setCustomAnimations(
                        R.anim.slide_in_left, R.anim.slide_out_right
                    )
                    transaction.replace(R.id.nav_host_fragment, PortalFragment())
                    transaction.commit()
                    true
                }
                R.id.navigation_me -> {
                    // Navigate to Me (Right): Enter from Right, Exit to Left
                    transaction.setCustomAnimations(
                        R.anim.slide_in_right, R.anim.slide_out_left
                    )
                    transaction.replace(R.id.nav_host_fragment, MeFragment())
                    transaction.commit()
                    true
                }
                else -> false
            }
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.INTERNET) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(arrayOf(Manifest.permission.INTERNET, Manifest.permission.WRITE_EXTERNAL_STORAGE))
        } else {
            checkUpdate()
        }
    }

    private fun checkUpdate() {
        CoroutineScope(Dispatchers.Main).launch {
            val currentVersionCode = try {
                packageManager.getPackageInfo(packageName, 0).versionCode
            } catch (e: Exception) {
                0
            }

            val versionInfo = UpdateManager.checkUpdate(currentVersionCode)
            if (versionInfo != null) {
                showUpdateDialog(versionInfo)
            }
        }
    }

    private fun showUpdateDialog(info: VersionInfo) {
        val builder = AlertDialog.Builder(this)
            .setTitle("New Version Found: ${info.versionName}")
            .setMessage(info.description)
            .setPositiveButton("Update") { _, _ ->
                startDownload(info)
            }
            .setCancelable(!info.isForceUpdate)

        if (!info.isForceUpdate) {
            builder.setNegativeButton("Later", null)
        }
        
        builder.show()
    }

    private fun startDownload(info: VersionInfo) {
        layoutUpdate.visibility = View.VISIBLE
        
        // Use external files dir for easy file access without storage permission on Android 10+
        val destFile = File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "update.apk")
        
        CoroutineScope(Dispatchers.Main).launch {
            val success = UpdateManager.downloadUpdate(info.updateUrl, destFile) { progress ->
                pbUpdate.progress = progress
                tvProgress.text = "$progress%"
            }
            
            if (success) {
                if (UpdateManager.verifyFile(destFile, info.md5)) {
                    installApk(destFile)
                } else {
                    Toast.makeText(this@MainActivity, "Update file verification failed", Toast.LENGTH_SHORT).show()
                    layoutUpdate.visibility = View.GONE
                }
            } else {
                Toast.makeText(this@MainActivity, "Download failed", Toast.LENGTH_SHORT).show()
                layoutUpdate.visibility = View.GONE
            }
        }
    }

    private fun installApk(file: File) {
        try {
            val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Install failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
