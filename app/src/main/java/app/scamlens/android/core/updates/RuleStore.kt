package app.scamlens.android.core.updates

import com.google.crypto.tink.subtle.Ed25519Verify
import java.io.*
import java.nio.file.Files
import java.nio.file.StandardCopyOption.*
import java.security.MessageDigest
import org.json.JSONArray
import org.json.JSONObject

data class RegistryEntry(val kind: String, val entity: String, val value: String)
data class Registry(val version: Long, val entries: List<RegistryEntry>)

/** One store per noBackupFilesDir. Call on a worker thread. All time values are UTC seconds. */
class RuleStore(private val dir: File, trusted: Map<String,ByteArray>, private val floor: Long,
                private val clock: () -> Long = { System.currentTimeMillis()/1000 }) {
    private val keys = trusted.mapValues { Ed25519Verify(it.value.copyOf()) }
    private val current = File(dir, "signed-registry.bin")
    private data class Bundle(val manifest: ByteArray, val signature: ByteArray, val data: ByteArray)
    private val token = Regex("[a-zA-Z0-9_.-]{1,128}")

    private fun verify(b: Bundle): Registry {
        require(b.manifest.size in 1..1024 && b.signature.size == 64 && b.data.size in 1..1048576)
        val m = JSONObject(String(b.manifest, Charsets.UTF_8))
        val key = m.getString("key")
        require(key.matches(Regex("[a-zA-Z0-9_-]{1,32}")))
        keys.getValue(key).verify(b.signature,b.manifest)
        val version = m.getLong("version")
        val issued = m.getLong("issued")
        val expires = m.getLong("expires")
        val now = clock()
        require(version >= floor && version > 0 && issued > 0 && issued <= now && now < expires)
        val hash = MessageDigest.getInstance("SHA-256").digest(b.data).joinToString("") { "%02x".format(it) }
        val canonical = """{"engine":1,"expires":$expires,"file":"registry.json","issued":$issued,"key":"$key","length":${b.data.size},"schema":1,"sha256":"$hash","version":$version}"""
        require(b.manifest.contentEquals(canonical.toByteArray()))
        val raw = JSONArray(String(b.data,Charsets.UTF_8))
        require(raw.length() in 1..5000)
        val seen = mutableSetOf<Pair<String,String>>()
        val rows = List(raw.length()) { i ->
            val r = raw.getJSONObject(i)
            val row = RegistryEntry(r.getString("kind"),r.getString("entity"),r.getString("value"))
            require(row.kind in setOf("domain","header") && token.matches(row.entity) && token.matches(row.value))
            require(seen.add(row.kind to row.value.lowercase()))
            row
        }
        val encoded = rows.joinToString(",", "[", "]") {
            """{"entity":"${it.entity}","kind":"${it.kind}","value":"${it.value}"}"""
        }
        require(b.data.contentEquals(encoded.toByteArray()))
        return Registry(version,rows)
    }

    private fun read() = DataInputStream(current.inputStream()).use { f ->
        fun part(max: Int): ByteArray {
            val n = f.readInt()
            require(n in 1..max)
            return ByteArray(n).also(f::readFully)
        }
        val result = Bundle(part(1024),part(64),part(1048576))
        require(f.read() == -1)
        result
    }
    fun active(): Registry? = try { verify(read()) } catch (_: Exception) { null }

    /** One atomic snapshot includes the high-water mark even after expiration or signer retirement. */
    fun install(files: Map<String,ByteArray>): Boolean = synchronized(RuleStore::class.java) {
        require(files.keys == setOf("manifest.json","manifest.sig","registry.json"))
        fun copy(name: String, max: Int) = files.getValue(name).also { require(it.size <= max) }.copyOf()
        val b = Bundle(copy("manifest.json",1024),copy("manifest.sig",64),copy("registry.json",1048576))
        val next = verify(b)
        require(dir.isDirectory || dir.mkdirs())
        RandomAccessFile(File(dir,"update.lock"),"rw").use { lock ->
            lock.channel.lock().use {
                if (current.exists()) {
                    val prev = read()
                    val highest = JSONObject(String(prev.manifest,Charsets.UTF_8)).getLong("version")
                    require(next.version >= highest)
                    if (next.version == highest) {
                        require(b.manifest.contentEquals(prev.manifest) && b.data.contentEquals(prev.data))
                        return@synchronized false
                    }
                }
                val tmp = File.createTempFile("staged", ".tmp",dir)
                try {
                    FileOutputStream(tmp).use { stream ->
                        val out = DataOutputStream(stream)
                        for (part in listOf(b.manifest,b.signature,b.data)) {
                            out.writeInt(part.size)
                            out.write(part)
                        }
                        out.flush()
                        stream.fd.sync()
                    }
                    Files.move(tmp.toPath(),current.toPath(),ATOMIC_MOVE,REPLACE_EXISTING)
                } finally { tmp.delete() }
                true
            }
        }
    }
}
