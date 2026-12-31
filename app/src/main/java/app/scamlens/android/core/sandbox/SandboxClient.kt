package app.scamlens.android.core.sandbox

import android.content.*
import android.os.*
import app.scamlens.android.core.*
import java.io.File
import java.util.concurrent.atomic.AtomicLong

sealed interface Scan {
    data class Parsed(val evidence: Evidence) : Scan
    data object Unavailable : Scan
    /** Size checks only. Never treat this as proof of safety. */
    data object ArchiveWithinBounds : Scan
}

class SandboxClient(context: Context) {
    private val app = context.applicationContext
    private val main = Handler(Looper.getMainLooper())
    companion object {
        private val ids = AtomicLong()
        private val busy = java.util.concurrent.atomic.AtomicBoolean()
    }
    fun upi(uri: String, done: (Scan) -> Unit) = start(uri, null, done)

    /** Accept only a private staging file. Caller owns deletion after completion. */
    fun archive(file: File, done: (Scan) -> Unit) = start(null, file, done)

    private fun start(uri: String?, file: File?, done: (Scan) -> Unit) {
        val id = ids.incrementAndGet()
        val until = SystemClock.elapsedRealtime() + TIMEOUT
        if ((uri != null && uri.length !in 1..MAX_URI) || !busy.compareAndSet(false, true)) {
            main.post { done(Scan.Unavailable) }
            return
        }
        main.post {
            var bound = false
            var finished = false
            lateinit var connection: ServiceConnection
            lateinit var timeout: Runnable
            fun finish(result: Scan = Scan.Unavailable) {
                if (finished) return
                finished = true
                main.removeCallbacks(timeout)
                if (bound) runCatching { app.unbindService(connection) }
                busy.set(false)
                done(if (SystemClock.elapsedRealtime() < until) result else Scan.Unavailable)
            }
            timeout = Runnable { finish() }
            val reply = object : IResult.Stub() {
                override fun complete(token: Long, uid: Int, status: String?, direction: String?, amount: String?, mandate: String?) {
                    if (token != id || uid != Binder.getCallingUid() || uid == Process.myUid()) return
                    val result = when {
                        file != null && status == "bounded" -> Scan.ArchiveWithinBounds
                        uri != null && status == "upi" && direction != null &&
                            (amount == null || amount.matches(Regex("[0-9]{1,28}(\\.[0-9]{1,2})?"))) &&
                            (mandate?.length ?: 0) <= 1024 -> runCatching {
                                Scan.Parsed(Evidence(paymentDirection = PaymentDirection.valueOf(direction),
                                    amountInr = amount, mandate = mandate, artifactType = ArtifactType.QR_UPI))
                            }.getOrDefault(Scan.Unavailable)
                        else -> Scan.Unavailable
                    }
                    main.post { finish(result) }
                }
            }
            connection = object : ServiceConnection {
                override fun onServiceConnected(name: ComponentName, binder: IBinder) {
                    if (finished) return
                    Thread {
                        try {
                            val descriptor = file?.let {
                                require(it.isFile && it.length() <= 50L * 1024 * 1024)
                                ParcelFileDescriptor.open(it, ParcelFileDescriptor.MODE_READ_ONLY)
                            }
                            descriptor.use {
                                require(SystemClock.elapsedRealtime() < until)
                                IParser.Stub.asInterface(binder).parse(id, until, uri, it, reply)
                            }
                        } catch (_: Exception) { main.post { finish() } }
                    }.start()
                }
                override fun onServiceDisconnected(name: ComponentName) = finish()
                override fun onBindingDied(name: ComponentName) = finish()
                override fun onNullBinding(name: ComponentName) = finish()
            }
            main.postDelayed(timeout, (until - SystemClock.elapsedRealtime()).coerceAtLeast(0))
            bound = runCatching {
                app.bindService(Intent(app, ParserService::class.java), connection, Context.BIND_AUTO_CREATE)
            }.getOrDefault(false)
            if (!bound) finish()
        }
    }
}
