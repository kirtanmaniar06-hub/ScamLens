package app.scamlens.android.core.sandbox

import org.junit.Test
import org.junit.Assert.assertThrows
import java.io.ByteArrayOutputStream
import java.util.zip.*

class ArchiveGuardTest {
    private fun fixture() = ByteArrayOutputStream().apply {
        ZipOutputStream(this).use { z ->
            repeat(2) {
                z.putNextEntry(ZipEntry("entry$it"))
                z.write(ByteArray(16))
                z.closeEntry()
            }
        }
    }.toByteArray()
    @Test fun limits() {
        val bytes = fixture()
        ArchiveGuard(bytes.size.toLong(),32,2).inspect(bytes.inputStream())
        for (guard in listOf(ArchiveGuard(1),ArchiveGuard(expandedLimit=31),ArchiveGuard(entryLimit=1))) {
            assertThrows(IllegalArgumentException::class.java) { guard.inspect(bytes.inputStream()) }
        }
    }
}
