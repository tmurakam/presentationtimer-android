package org.tmurakam.presentationtimer

//import com.google.firebase.analytics.FirebaseAnalytics
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import org.tmurakam.presentationtimer.TimerLogic.TimerCallback
import org.tmurakam.presentationtimer.databinding.MainBinding
import androidx.core.graphics.toColorInt
import androidx.core.text.inSpans
import androidx.core.view.isVisible

/**
 * メインアクティビティ
 */
class MainActivity : AppCompatActivity(), TimerCallback {
    companion object {
        private val TAG = MainActivity::class.java.simpleName
        private const val KEY_IS_COUNTDOWN = "isCountDown"

        private const val COLOR_T1 = Color.YELLOW
        private val COLOR_T2 = "#ffff33cc".toColorInt()
        private const val COLOR_T3 = Color.RED
    }

    /** View binding */
    private lateinit var binding: MainBinding

    /** 表示モード:カウントダウンモードなら真  */
    private var mIsCountDown = false

    /** プリファレンス　  */
    private lateinit var mPrefs: Prefs

    /** タイマロジック  */
    private val mTimerLogic = TimerLogic(this)

    /** タイマハンドラ  */
    private val mHandler = Handler(Looper.getMainLooper())

    private lateinit var mBellRinger: BellRinger

    /** Called when the activity is first created.  */
    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mPrefs = Prefs(this)
        mBellRinger = BellRinger(this)

        // Firebase Crashlytics
        FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = true

        // Firebase Analytics
        //FirebaseAnalytics.getInstance(this)

        // Edge-to-edge 有効化
        enableDarkEdgeToEdge()

        // View Binding
        binding = MainBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        // ステータスバーを消す
        WindowInsetsControllerCompat(window, binding.root).apply {
            hide(WindowInsetsCompat.Type.statusBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        // ナビゲーションバー、ディスプレイカットアウト分のパディングを追加
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        // 音量ボタンで、Media ボリュームが変わるようにする
        volumeControlStream = AudioManager.STREAM_MUSIC

        // イベントハンドラ設定
        binding.startStop.setOnClickListener { v -> onClickStartStop(v) }
        binding.bell.setOnClickListener { v -> onClickBell(v) }
        binding.reset.setOnClickListener { v -> onClickReset(v) }
        binding.config.setOnClickListener { v -> onClickConfig(v) }
        binding.timeView.setOnClickListener { onClickTime(it) }
        binding.bellTimes.setOnClickListener { onClickConfig(it) }
        // ベルの時刻は、時刻の数字のすぐ下に寄せる
        binding.root.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> moveBellTimes() }

        savedInstanceState?.let { restoreInstanceState(it) }
        updateTimeLabel()
        updateUiStates()
    }

    public override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_IS_COUNTDOWN, mIsCountDown)
        mTimerLogic.onSaveInstanceState(outState)
    }

    private fun restoreInstanceState(st: Bundle) {
        mIsCountDown = st.getBoolean(KEY_IS_COUNTDOWN)
        mTimerLogic.restoreInstanceState(st)
    }

    public override fun onResume() {
        super.onResume()
        updateTimeLabel()
        updateBellTimes()
    }

    public override fun onDestroy() {
        mTimerLogic.stopTimer()
        mBellRinger.release()
        super.onDestroy()
    }

    /**
     * Start or stop timer (toggle)
     */
    private fun onClickStartStop(v: View?) {
        mTimerLogic.toggleTimer()

        /*
        if (mTimerLogic.isTimerWorking) {
            // ナビゲーションバーを隠す
            if (Build.VERSION.SDK_INT >= 11) {
                getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
            }
        }
        */

        updateUiStates()
    }

    /**
     * Reset timer value
     */
    private fun onClickReset(v: View?) {
        mTimerLogic.reset()
        updateTimeLabel()
    }

    /**
     * Ring bell manually
     */
    private fun onClickBell(v: View?) {
        mBellRinger.ringBell(0)
    }

    /**
     * Toggle count down mode
     */
    private fun onClickTime(v: View?) {
        mIsCountDown = !mIsCountDown
        updateTimeLabel()
    }

    /**
     * Timer handler : called for each 1 second.
     */
    override fun onTimerUpdate() {
        mHandler.post { onTimerOnMainThread() }
    }

    private fun onTimerOnMainThread() {
        val currentTime = mTimerLogic.currentTime()

        val times = mPrefs.bellSets.current.times
        for (i in times.indices) {
            if (currentTime == times[i]) {
                mBellRinger.ringBell(i)
                if (mPrefs.vibration) {
                    mBellRinger.vibrate(i)
                }
                break
            }
        }

        updateTimeLabel()
    }

    /**
     * Update button states
     */
    private fun updateUiStates() {
        if (!mTimerLogic.isTimerWorking) {
            updateStartStopButton(R.string.start, R.drawable.ic_play, R.color.button_start)
            binding.reset.isEnabled = true
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            updateStartStopButton(R.string.pause, R.drawable.ic_pause, R.color.button_pause)
            binding.reset.isEnabled = false
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    private fun updateStartStopButton(textId: Int, iconId: Int, colorId: Int) {
        val color = AppCompatResources.getColorStateList(this, colorId)
        binding.startStop.apply {
            setText(textId)
            setIconResource(iconId)
            setTextColor(color)
            iconTint = color
        }
    }

    /**
     * Update time label
     */
    private fun updateTimeLabel() {
        val currentTime = mTimerLogic.currentTime()

        val set = mPrefs.bellSets.current
        var t: Int
        if (!mIsCountDown) {
            t = currentTime
        } else {
            val target = set.times[set.target - 1]
            t = target - currentTime
            if (t < 0) t = -t
        }
        binding.timeView.text = timeText(t)

        val col: Int = when {
            currentTime >= set.times[2] -> {
                COLOR_T3
            }
            currentTime >= set.times[1] -> {
                COLOR_T2
            }
            currentTime >= set.times[0] -> {
                COLOR_T1
            }
            else -> {
                Color.WHITE // 0xffffffff
            }
        }
        binding.timeView.setTextColor(col)
    }

    /** 使っているセットの名前と、ベルの時刻を表示する */
    private fun updateBellTimes() {
        binding.bellTimes.isVisible = mPrefs.showsBellTimes

        val bellSets = mPrefs.bellSets
        val text = SpannableStringBuilder()
        // セットが 1 つだけなら、名前は出さない
        if (bellSets.sets.size > 1) {
            text.append(bellSets.current.name).append("   ")
        }
        // ベルの時刻は、そのベルを過ぎた後の数字と同じ色にする
        bellSets.current.times.zip(listOf(COLOR_T1, COLOR_T2, COLOR_T3)).forEachIndexed { i, (time, color) ->
            if (i > 0) text.append("   ")
            text.inSpans(ForegroundColorSpan(color), StyleSpan(Typeface.BOLD)) { append(timeText(time)) }
        }
        binding.bellTimes.text = text
    }

    private fun moveBellTimes() {
        val time = binding.timeView
        val summary = binding.bellTimes
        if (time.layout == null) return
        val gap = (24 * resources.displayMetrics.density).toInt()
        val wanted = time.top + time.baseline + gap
        summary.translationY = minOf(wanted - summary.top, 0).toFloat()
    }

    private fun onClickConfig(v: View?) {
        val intent = Intent(this, PrefActivity::class.java)
            .putExtra(PrefActivity.EXTRA_TIMER_RUNNING, mTimerLogic.isTimerWorking)
        startActivity(intent)
    }
}