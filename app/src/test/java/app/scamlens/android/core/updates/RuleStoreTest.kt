package app.scamlens.android.core.updates

import org.junit.Test
import org.junit.Assert.*
import java.nio.file.Files
import java.util.Base64

class RuleStoreTest {
    private fun fixture(path: String) = Base64.getDecoder().decode(
        javaClass.getResourceAsStream("/rules/$path")!!.use { it.readBytes() })
    private fun bundle(id: String) = listOf("manifest.json","manifest.sig","registry.json")
        .associateWith { fixture(id + it) }
    @Test fun pythonFixtures() {
        val dir = Files.createTempDirectory("rules").toFile()
        try {
            var time = 150L
            fun store(key: String) = RuleStore(dir,mapOf(key to fixture("$key.pub")),1) { time }
            val s = store("a")
            assertTrue(s.install(bundle("a1")))
            assertFalse(s.install(bundle("a1")))
            for (part in bundle("a2").keys) {
                val bad = bundle("a2")
                bad.getValue(part)[0] = 0
                assertThrows(Exception::class.java) { s.install(bad) }
                assertEquals(1L,store("a").active()!!.version)
            }
            assertThrows(Exception::class.java) { s.install(bundle("b2")) }
            assertTrue(s.install(bundle("a2")))
            assertThrows(Exception::class.java) { s.install(bundle("a1")) }
            assertThrows(Exception::class.java) { store("b").install(bundle("b2")) }
            assertNull(store("b").active())
            time = 200
            assertNull(s.active())
            assertThrows(Exception::class.java) { s.install(bundle("a2")) }
        } finally { dir.deleteRecursively() }
    }
}
