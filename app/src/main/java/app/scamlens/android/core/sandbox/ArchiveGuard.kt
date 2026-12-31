package app.scamlens.android.core.sandbox

import java.io.InputStream
import java.io.FilterInputStream
import java.util.zip.ZipInputStream

/** Preflight only. Never extract files. Repeat bounds during any future real decoding. */
internal class ArchiveGuard(
    private val inputLimit: Long = 50L * 1024 * 1024,
    private val expandedLimit: Long = 100L * 1024 * 1024,
    private val entryLimit: Int = 4096
) {
    fun inspect(source: InputStream) {
        val capped = object : FilterInputStream(source) {
            var remaining = inputLimit
            override fun read(): Int = super.read().also { if (it >= 0) require(--remaining >= 0) }
            override fun read(b: ByteArray, off: Int, len: Int): Int {
                val n = super.read(b, off, minOf(len.toLong(), remaining + 1).toInt())
                if (n > 0) remaining -= n
                require(remaining >= 0)
                return n
            }
        }
        ZipInputStream(capped).use { zip ->
            val buffer = ByteArray(8192)
            var left = expandedLimit
            var entries = 0
            while (true) {
                val entry = zip.nextEntry ?: break
                require(++entries <= entryLimit)
                val name = entry.name.replace('\\','/')
                require(!name.startsWith("/") && ".." !in name.split('/'))
                require(name.substringAfterLast('.', "").lowercase() !in setOf("zip","apk","jar","aar"))
                var prefix = 0
                var seen = 0
                while (true) {
                    val n = zip.read(buffer)
                    if (n < 0) break
                    left -= n
                    require(left >= 0)
                    for (i in 0 until minOf(n, 4 - seen)) {
                        prefix = (prefix shl 8) or (buffer[i].toInt() and 255)
                        seen++
                    }
                    require(prefix !in setOf(0x504b0304,0x504b0506,0x504b0708))
                }
            }
            require(entries > 0)
            while (capped.read(buffer) >= 0) { /* count trailing bytes too */ }
        }
    }
}
