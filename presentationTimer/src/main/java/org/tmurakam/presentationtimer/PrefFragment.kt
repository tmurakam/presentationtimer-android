package org.tmurakam.presentationtimer

import android.content.Intent
import android.os.Bundle
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat

/**
 * 設定画面の中身
 */
class PrefFragment : PreferenceFragmentCompat() {
    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.pref, rootKey)

        for (i in 1..3) {
            bellPreference(i).intent = Intent(requireContext(), TimeSetActivity::class.java)
                .putExtra(TimeSetActivity.EXTRA_KIND, i)
        }
    }

    override fun onResume() {
        super.onResume()
        updateUi()
    }

    private fun bellPreference(kind: Int): Preference = findPreference("_${kind}bell")!!

    private fun updateUi() {
        val prefs = Prefs(requireContext())

        for (i in 1..3) {
            val time = prefs.getBellTime(i)
            val hour = time / 3600
            val min = time / 60 % 60
            val sec = time % 60

            var s = ""
            if (hour > 0) {
                s += hour
                s += getString(R.string.hours)
                s += " "
            }
            if (min > 0) {
                s += min
                s += getString(R.string.minutes)
                s += " "
            }
            if (sec > 0) {
                s += sec
                s += getString(R.string.seconds)
            }

            if (i == prefs.countDownTarget) {
                s += ", "
                s += getString(R.string.end_time)
            }
            bellPreference(i).summary = s
        }
    }
}
