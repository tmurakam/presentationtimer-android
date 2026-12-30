package org.tmurakam.presentationtimer

import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf

/**
 * 設定Activity
 */
class PrefActivity : AppCompatActivity() {
    companion object {
        /** タイマーが動作中か。動作中はセットを切り替えられない */
        const val EXTRA_TIMER_RUNNING = "timerRunning"
    }

    public override fun onCreate(savedInstanceState: Bundle?) {
        enableDarkEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContentView(R.layout.preferences)
        applySystemBarInsets(findViewById(R.id.root))
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        if (savedInstanceState == null) {
            val fragment = PrefFragment()
            fragment.arguments = bundleOf(
                EXTRA_TIMER_RUNNING to intent.getBooleanExtra(EXTRA_TIMER_RUNNING, false)
            )
            supportFragmentManager.beginTransaction()
                .replace(R.id.container, fragment)
                .commit()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
