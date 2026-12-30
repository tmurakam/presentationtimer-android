package org.tmurakam.presentationtimer

import java.util.Locale

/** 秒数を「分:秒」の文字列にする */
fun timeText(seconds: Int): String =
    String.format(Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60)
