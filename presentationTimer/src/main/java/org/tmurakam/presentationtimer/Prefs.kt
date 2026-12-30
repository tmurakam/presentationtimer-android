package org.tmurakam.presentationtimer

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * プリファレンス
 */
class Prefs(context: Context) {
    companion object {
        private const val KEY_BELL_SETS = "bellSets"
        private const val KEY_CURRENT_BELL_SET = "currentBellSet"
    }

    private val mContext = context
    private val mSharedPrefs: SharedPreferences

    init {
        val c = context.applicationContext
        mSharedPrefs = c.getSharedPreferences(c.packageName + "_preferences", Context.MODE_PRIVATE)
    }

    /** ベルのセット */
    var bellSets: BellSets
        get() = loadBellSets() ?: BellSets(listOf(legacyBellSet()))
        set(value) {
            val array = JSONArray()
            for (set in value.sets) {
                array.put(
                    JSONObject()
                        .put("name", set.name)
                        .put("times", JSONArray(set.times))
                        .put("target", set.target)
                )
            }
            mSharedPrefs.edit {
                putString(KEY_BELL_SETS, array.toString())
                putInt(KEY_CURRENT_BELL_SET, value.currentIndex)
            }
        }

    private fun loadBellSets(): BellSets? {
        val json = mSharedPrefs.getString(KEY_BELL_SETS, null) ?: return null
        return try {
            val array = JSONArray(json)
            val sets = List(array.length()) { i ->
                val o = array.getJSONObject(i)
                val times = o.getJSONArray("times")
                BellSet(
                    o.getString("name"),
                    List(NUM_BELLS) { times.getInt(it) },
                    o.getInt("target").coerceIn(1, NUM_BELLS),
                )
            }
            if (sets.isEmpty()) return null
            BellSets(sets, mSharedPrefs.getInt(KEY_CURRENT_BELL_SET, 0).coerceIn(sets.indices))
        } catch (e: JSONException) {
            null
        }
    }

    /** セットがなかった版 (2.1.x まで) の設定を、1 つ目のセットとして引き継ぐ */
    private fun legacyBellSet(): BellSet = BellSet(
        mContext.getString(R.string.default_set_name, 1),
        List(NUM_BELLS) { mSharedPrefs.getInt("bell${it + 1}Time", BellSet.DEFAULT_TIMES[it]) },
        mSharedPrefs.getInt("countDownTarget", BellSet.DEFAULT_TARGET).coerceIn(1, NUM_BELLS),
    )

    /** バイブレーションオプション (設定画面の SwitchPreferenceCompat が書き込む) */
    val vibration: Boolean
        get() = mSharedPrefs.getBoolean("vibration", true)

    /** メイン画面にベルの時刻を表示するか (設定画面の SwitchPreferenceCompat が書き込む) */
    val showsBellTimes: Boolean
        get() = mSharedPrefs.getBoolean("showsBellTimes", true)
}
