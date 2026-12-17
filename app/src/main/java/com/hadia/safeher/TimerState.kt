package com.hadia.safeher

import android.content.Context
import android.os.CountDownTimer

object TimerState {
    private var t: CountDownTimer? = null
    var tickCb: ((Long) -> Unit)? = null
    var doneCb: ((String) -> Unit)? = null
    val running get() = t != null

    fun start(ctx: Context, ms: Long) {
        stop()
        val app = ctx.applicationContext
        t = object : CountDownTimer(ms, 1000) {
            override fun onTick(left: Long) { tickCb?.invoke(left) }
            override fun onFinish() {
                t = null
                Sos.trigger(app, "Timer Escalation") { s -> doneCb?.invoke(s) }
            }
        }.start()
    }

    fun stop() { t?.cancel(); t = null }
}
