package org.tmurakam.presentationtimer

import android.app.Dialog
import android.os.Bundle
import android.widget.NumberPicker
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import org.tmurakam.presentationtimer.databinding.TimeDialogBinding
import java.util.Locale

/**
 * ベルの時刻 (時:分:秒) を設定するダイアログ
 */
class TimeDialogFragment : DialogFragment() {
    companion object {
        const val REQUEST_KEY = "time"
        const val KEY_BELL = "bell"
        const val KEY_SECONDS = "seconds"

        fun newInstance(bell: Int, seconds: Int) = TimeDialogFragment().apply {
            arguments = bundleOf(KEY_BELL to bell, KEY_SECONDS to seconds)
        }
    }

    private lateinit var binding: TimeDialogBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = TimeDialogBinding.inflate(layoutInflater)

        val seconds = (savedInstanceState ?: requireArguments()).getInt(KEY_SECONDS)
        setup(binding.hour, 23, seconds / 3600)
        setup(binding.minute, 59, seconds / 60 % 60)
        setup(binding.second, 59, seconds % 60)

        return AlertDialog.Builder(requireContext())
            .setTitle(R.string.set_time)
            .setView(binding.root)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                setFragmentResult(
                    REQUEST_KEY,
                    bundleOf(
                        KEY_BELL to requireArguments().getInt(KEY_BELL),
                        // 0 秒のベルは鳴らないので、1 秒にする
                        KEY_SECONDS to maxOf(selectedSeconds(), 1),
                    )
                )
            }
            .setNegativeButton(android.R.string.cancel, null)
            .create()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_SECONDS, selectedSeconds())
    }

    private fun setup(picker: NumberPicker, max: Int, value: Int) {
        picker.minValue = 0
        picker.maxValue = max
        picker.setFormatter { String.format(Locale.getDefault(), "%02d", it) }
        picker.value = value
    }

    private fun selectedSeconds(): Int {
        // キーボードで入力中の値は、フォーカスを外すと反映される
        listOf(binding.hour, binding.minute, binding.second).forEach { it.clearFocus() }
        return binding.hour.value * 3600 + binding.minute.value * 60 + binding.second.value
    }
}
