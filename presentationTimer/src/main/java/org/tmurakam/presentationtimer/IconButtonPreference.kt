package org.tmurakam.presentationtimer

import android.content.Context
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.preference.Preference
import androidx.preference.PreferenceViewHolder

/**
 * 左端に押せるアイコンがある行。アイコン以外を押すと、行を選んだことになる
 *
 * @param value 右端に表示する文字列
 */
class IconButtonPreference(
    context: Context,
    private val iconId: Int,
    private val iconDescription: String,
    private val isOn: Boolean,
    private val iconEnabled: Boolean = true,
    private val value: String? = null,
    private val onIconClick: () -> Unit,
) : Preference(context) {
    init {
        layoutResource = R.layout.preference_icon_button
        isPersistent = false
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)

        val button = holder.findViewById(R.id.iconButton) as ImageButton
        button.setImageResource(iconId)
        button.contentDescription = iconDescription
        button.isSelected = isOn
        button.isEnabled = iconEnabled
        button.setOnClickListener { onIconClick() }

        val valueView = holder.findViewById(R.id.value) as TextView
        valueView.isVisible = value != null
        valueView.text = value
    }
}
