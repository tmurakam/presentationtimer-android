package org.tmurakam.presentationtimer

import android.content.Intent
import android.os.Bundle
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceFragmentCompat

/**
 * 設定画面の中身
 */
class PrefFragment : PreferenceFragmentCompat() {
    private val prefs by lazy { Prefs(requireContext()) }

    private val timerRunning: Boolean
        get() = arguments?.getBoolean(PrefActivity.EXTRA_TIMER_RUNNING) ?: false

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.pref, rootKey)

        findPreference<Preference>("info")!!.intent = Intent(requireContext(), InfoActivity::class.java)
        findPreference<Preference>("addSet")!!.setOnPreferenceClickListener {
            prefs.bellSets = prefs.bellSets.add { getString(R.string.default_set_name, it) }
            editSet(prefs.bellSets.sets.lastIndex)
            true
        }
    }

    override fun onResume() {
        super.onResume()
        requireActivity().setTitle(R.string.preferences)
        updateSets() // セットの編集画面から戻ったとき
    }

    private fun updateSets() {
        val category = findPreference<PreferenceCategory>("sets")!!
        val add = findPreference<Preference>("addSet")!!
        category.removeAll()

        val bellSets = prefs.bellSets
        bellSets.sets.forEachIndexed { index, set ->
            val isCurrent = index == bellSets.currentIndex
            val row = IconButtonPreference(
                requireContext(),
                iconId = if (isCurrent) R.drawable.ic_check_circle else R.drawable.ic_circle,
                iconDescription = "${set.name}, ${getString(R.string.use_this_set)}",
                isOn = isCurrent,
                iconEnabled = !timerRunning,
            ) {
                prefs.bellSets = prefs.bellSets.select(index)
                updateSets()
            }
            row.order = index
            row.title = set.name
            row.summary = set.times.joinToString(" / ") { timeText(it) }
            row.setOnPreferenceClickListener {
                editSet(index)
                true
            }
            category.addPreference(row)
        }

        add.order = bellSets.sets.size
        category.addPreference(add)

        findPreference<Preference>("setsHint")!!.setSummary(
            if (timerRunning) R.string.cannot_switch_while_running else R.string.switch_sets_hint
        )
    }

    private fun editSet(index: Int) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.container, BellSetFragment.newInstance(index, timerRunning))
            .addToBackStack(null)
            .commit()
    }
}
