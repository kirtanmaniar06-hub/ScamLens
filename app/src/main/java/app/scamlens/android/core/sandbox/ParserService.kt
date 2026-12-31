package app.scamlens.android.core.sandbox

import android.app.Service
import android.content.Intent
import android.os.*
import app.scamlens.android.core.upi.*
import java.util.concurrent.*
import java.util.concurrent.atomic.AtomicBoolean

internal const val TIMEOUT = 5000L
internal const val MAX_URI = UpiUriParser.MAX_URI_LENGTH
class ParserService : Service() {
    private val active = AtomicBoolean()
    private val executor = Executors.newSingleThreadExecutor()
    private val timer = Executors.newSingleThreadScheduledExecutor()
    private val binder = object : IParser.Stub() {
        override fun parse(id: Long, deadline: Long, uri: String?, archive: ParcelFileDescriptor?, callback: IResult) {
            val uid = Process.myUid()
            fun fail() = runCatching { callback.complete(id, uid, "unavailable", null, null, null) }
            if (uid == applicationInfo.uid || !active.compareAndSet(false, true)) {
                archive?.close()
                fail()
                return
            }
            val remaining = (deadline - SystemClock.elapsedRealtime()).coerceIn(0, TIMEOUT)
            val watchdog = timer.schedule({
                if (Process.myUid() != applicationInfo.uid) Process.killProcess(Process.myPid())
            }, remaining, TimeUnit.MILLISECONDS)
            executor.execute {
                try {
                    require(remaining > 0 && (uri == null) != (archive == null))
                    if (archive != null) {
                        ParcelFileDescriptor.AutoCloseInputStream(archive).use { ArchiveGuard().inspect(it) }
                        callback.complete(id, uid, "bounded", null, null, null)
                    } else {
                        require(uri != null && uri.length in 1..MAX_URI)
                        val e = (UpiUriParser.parse(uri) as? UpiParseResult.Success)?.evidence
                        require(e != null && (e.mandate?.length ?: 0) <= 1024 && (e.amountInr?.length ?: 0) <= 32)
                        callback.complete(id, uid, "upi", e.paymentDirection?.name, e.amountInr, e.mandate)
                    }
                } catch (_: Exception) {
                    fail()
                } finally {
                    runCatching { archive?.close() }
                    watchdog.cancel(false)
                    active.set(false)
                    if (destroyed) stopWorkers()
                }
            }
        }
    }
    @Volatile private var destroyed = false
    override fun onBind(intent: Intent) = binder
    private fun stopWorkers() { timer.shutdown(); executor.shutdown() }
    override fun onDestroy() {
        destroyed = true
        if (!active.get()) stopWorkers()
        super.onDestroy()
    }
}
