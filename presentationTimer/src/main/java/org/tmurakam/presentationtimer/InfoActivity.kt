package org.tmurakam.presentationtimer

import android.os.Bundle
import android.content.pm.PackageManager
import android.content.Intent
import android.content.pm.PackageInfo
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import org.tmurakam.presentationtimer.databinding.InfoBinding

class InfoActivity : AppCompatActivity() {
    private lateinit var binding: InfoBinding

    public override fun onCreate(savedInstanceState: Bundle?) {
        enableDarkEdgeToEdge()
        super.onCreate(savedInstanceState)

        binding = InfoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarInsets(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.TextAppName.setText(R.string.app_name)
        binding.TextVersion.text = getString(R.string.version, getVersion())
        binding.ButtonHelp.setOnClickListener { openBrowser(getString(R.string.help_url)) }
        binding.ButtonPrivacyPolicy.setOnClickListener {
            openBrowser("https://apps.tmurakam.org/privacy_policy.html")
        }
    }

    private fun getVersion(): String {
        var version = "?"
        try {
            val pkgname = this.packageName
            var pi: PackageInfo
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pi = packageManager.getPackageInfo(pkgname, PackageManager.PackageInfoFlags.of(0))
            } else {
                pi = packageManager.getPackageInfo(pkgname, 0)
            }
            version = pi.versionName ?: "?"
        } catch (e: PackageManager.NameNotFoundException) {
        }
        return version
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun openBrowser(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    }
}
