package app.scamlens.android.core.updates

import android.content.Context
import androidx.work.*
import java.io.*
import java.net.URL
import java.util.concurrent.TimeUnit
import javax.net.ssl.HttpsURLConnection

/** Implement only in a release with approved public assets and APK-pinned public keys. */
interface UpdateConfig {
    val releaseRoot: String
    val trustedKeys: Map<String,ByteArray>
    val minimumVersion: Long
}

class RuleWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    companion object {
        fun schedule(context: Context) {
            require(context.applicationContext is UpdateConfig)
            val job = PeriodicWorkRequest.Builder(RuleWorker::class.java,24,TimeUnit.HOURS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL,30,TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork("registry",ExistingPeriodicWorkPolicy.KEEP,job)
        }
    }

    private fun download(location: String, cap: Int): ByteArray {
        var url = URL(location)
        repeat(5) {
            require(url.protocol == "https" && url.userInfo == null && url.port in setOf(-1,443))
            require(url.host in setOf("github.com","release-assets.githubusercontent.com","objects.githubusercontent.com"))
            val c = url.openConnection() as HttpsURLConnection
            try {
                c.instanceFollowRedirects = false
                c.useCaches = false
                c.connectTimeout = 5000
                c.readTimeout = 5000
                when (c.responseCode) {
                    301,302,303,307,308 -> url = URL(url,requireNotNull(c.getHeaderField("Location")))
                    200 -> {
                        require(c.contentLengthLong <= cap)
                        val out = ByteArrayOutputStream()
                        c.inputStream.use { input ->
                            val block = ByteArray(4096)
                            while (true) {
                                check(!isStopped)
                                val n = input.read(block)
                                if (n < 0) break
                                require(out.size() + n <= cap)
                                out.write(block,0,n)
                            }
                        }
                        return out.toByteArray()
                    }
                    else -> throw IOException("release unavailable")
                }
            } finally { c.disconnect() }
        }
        throw IOException("too many redirects")
    }

    override fun doWork(): Result {
        val config = applicationContext as? UpdateConfig ?: return Result.failure()
        return try {
            val root = config.releaseRoot.trimEnd('/')
            val store = RuleStore(File(applicationContext.noBackupFilesDir,"rules"),config.trustedKeys,config.minimumVersion)
            val files = mapOf("manifest.json" to 1024, "manifest.sig" to 64, "registry.json" to 1048576)
                .mapValues { (name,limit) -> download("$root/$name",limit) }
            check(!isStopped)
            store.install(files)
            Result.success()
        } catch (_: IOException) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        } catch (_: Exception) { Result.failure() }
    }
}
