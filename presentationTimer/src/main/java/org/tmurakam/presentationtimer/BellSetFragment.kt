package org.tmurakam.presentationtimer

import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.text.buildSpannedString
import androidx.core.text.color
import androidx.preference.EditTextPreference
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceFragmentCompat

/**
 * ベルのセットの編集画面
 */
class BellSetFragment : PreferenceFragmentCompat() {
    companion object {
        private const val ARG_INDEX = "index"

        fun newInstance(index: Int, timerRunning: Boolean) = BellSetFragment().apply {
            arguments = bundleOf(ARG_INDEX to index, PrefActivity.EXTRA_TIMER_RUNNING to timerRunning)
        }
    }

    private val prefs by lazy { Prefs(requireContext()) }
    private val index: Int
        get() = requireArguments().getInt(ARG_INDEX)

    private val set: BellSet
        get() = prefs.bellSets.sets[index]

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.bell_set, rootKey)

        findPreference<EditTextPreference>("name")!!.apply {
            text = set.name
            setOnPreferenceChangeListener { preference, newValue ->
                // 空の名前は保存しない
                val name = (newValue as String).trim()
                if (name.isNotEmpty()) {
                    change { it.copy(name = name) }
                    (preference as EditTextPreference).text = name
                    preference.summary = name
                }
                false
            }
            summary = set.name
        }

        findPreference<Preference>("delete")!!.apply {
            // 削除は赤い文字にする
            title = buildSpannedString {
                color(ContextCompat.getColor(requireContext(), R.color.button_delete)) {
                    append(getString(R.string.delete_set))
                }
            }
            val timerRunning = requireArguments().getBoolean(PrefActivity.EXTRA_TIMER_RUNNING)
            isVisible = prefs.bellSets.canRemove(index, timerRunning)
            setOnPreferenceClickListener {
                confirmDelete()
                true
            }
        }

        childFragmentManager.setFragmentResultListener(TimeDialogFragment.REQUEST_KEY, this) { _, result ->
            val bell = result.getInt(TimeDialogFragment.KEY_BELL)
            val seconds = result.getInt(TimeDialogFragment.KEY_SECONDS)
            change { set -> set.copy(times = set.times.mapIndexed { i, t -> if (i == bell) seconds else t }) }
            updateTimes()
        }

        updateTimes()
    }

    override fun onResume() {
        super.onResume()
        requireActivity().setTitle(R.string.edit_set)
    }

    private fun change(transform: (BellSet) -> BellSet) {
        prefs.bellSets = prefs.bellSets.update(index, transform)
    }

    private fun updateTimes() {
        val category = findPreference<PreferenceCategory>("times")!!
        category.removeAll()

        val set = set
        set.times.forEachIndexed { bell, time ->
            val isTarget = set.target == bell + 1
            val title = getString(R.string.bell_number, bell + 1)
            val row = IconButtonPreference(
                requireContext(),
                iconId = if (isTarget) R.drawable.ic_flag_filled else R.drawable.ic_flag,
                iconDescription = "$title, ${getString(R.string.use_as_end_time)}",
                isOn = isTarget,
                value = timeText(time),
            ) {
                change { it.copy(target = bell + 1) }
                updateTimes()
            }
            row.title = title
            row.setOnPreferenceClickListener {
                TimeDialogFragment.newInstance(bell, time).show(childFragmentManager, null)
                true
            }
            category.addPreference(row)
        }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(requireContext())
            .setMessage(set.name)
            .setPositiveButton(R.string.delete_set) { _, _ ->
                prefs.bellSets = prefs.bellSets.remove(index)
                parentFragmentManager.popBackStack()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}
