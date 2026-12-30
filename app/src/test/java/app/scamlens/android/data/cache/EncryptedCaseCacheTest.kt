package app.scamlens.android.data.cache

import app.scamlens.android.core.AnalysisResult
import app.scamlens.android.core.ArtifactType
import app.scamlens.android.core.Claim
import app.scamlens.android.core.Contradiction
import app.scamlens.android.core.EvaluationSignal
import app.scamlens.android.core.Evidence
import app.scamlens.android.core.PaymentDirection
import app.scamlens.android.core.RuleId
import app.scamlens.android.core.SignalKind
import app.scamlens.android.core.Verdict
import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EncryptedCaseCacheTest {

    private fun sampleResult(): AnalysisResult = AnalysisResult(
        verdict = Verdict.HighRiskContradiction,
        claim = Claim(
            summary = "Refund claim with pipe|char and Hindi नमस्ते",
            claimedEntity = "Example Bank",
            claimedAction = "Receive refund",
            claimedChannel = ArtifactType.QR_UPI,
        ),
        evidence = listOf(
            Evidence(
                sender = "VM-EXMPL-T",
                domain = "example.com",
                paymentDirection = PaymentDirection.OUTGOING_DEBIT,
                amountInr = "2500",
                recipient = "scam@ybl",
                artifactType = ArtifactType.QR_UPI,
                signals = listOf(EvaluationSignal(SignalKind.CAUTION, "Urgent request")),
            )
        ),
        contradictions = listOf(
            Contradiction(
                ruleId = RuleId.C3,
                claimSide = "Incoming refund",
                evidenceSide = "Outgoing debit",
                explanation = "Receiving money never requires approving a debit QR.",
            )
        ),
        saferNextStep = "Do not pay. Call 1930 if money was already sent.",
    )

    @Test
    fun aesGcmCipher_roundTripAndUniqueIvPerEncryption() {
        val cipher = AesGcmTestCipher()
        val plaintext = "ScamLens secret case payload".toByteArray()

        val first = cipher.encrypt(plaintext)
        val second = cipher.encrypt(plaintext)

        assertFalse(first.contentEquals(plaintext))
        assertFalse(first.contentEquals(second))
        assertTrue(cipher.decrypt(first).contentEquals(plaintext))
        assertTrue(cipher.decrypt(second).contentEquals(plaintext))
    }

    @Test
    fun repository_roundTripsPersistedEncryptedCase() {
        val tempDir = Files.createTempDirectory("scamlens-cache-test").toFile()
        try {
            var now = 1_000_000L
            val repo = EncryptedFileCaseCacheRepository(
                cacheDir = tempDir,
                cipher = AesGcmTestCipher(),
                nowEpochMs = { now },
            )
            val saved = repo.save(sampleResult())
            val files = tempDir.listFiles().orEmpty()
            assertEquals(1, files.size)
            // Ensure plaintext does not appear on disk.
            val rawDisk = files.first().readBytes().toString(Charsets.ISO_8859_1)
            assertFalse(rawDisk.contains("scam@ybl"))

            val loaded = repo.getById(saved.id)
            assertEquals(saved.id, loaded?.id)
            assertEquals(saved.result, loaded?.result)
            assertEquals(1, repo.listActive().size)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun repository_expiresEntriesAfterTtl() {
        val tempDir = Files.createTempDirectory("scamlens-cache-ttl").toFile()
        try {
            var now = 1_000L
            val repo = EncryptedFileCaseCacheRepository(
                cacheDir = tempDir,
                cipher = AesGcmTestCipher(),
                nowEpochMs = { now },
            )
            val saved = repo.save(sampleResult(), ttlMs = 5_000L)
            assertEquals(1, repo.listActive().size)

            now = 6_000L
            assertTrue(repo.listActive().isEmpty())
            assertNull(repo.getById(saved.id))
            assertEquals(0, tempDir.listFiles().orEmpty().size)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun repository_deleteAllRemovesAllEntries() {
        val tempDir = Files.createTempDirectory("scamlens-cache-clear").toFile()
        try {
            val repo = EncryptedFileCaseCacheRepository(
                cacheDir = tempDir,
                cipher = AesGcmTestCipher(),
            )
            val first = repo.save(sampleResult())
            val second = repo.save(sampleResult())
            assertNotEquals(first.id, second.id)
            assertEquals(2, repo.listActive().size)

            repo.deleteAll()
            assertTrue(repo.listActive().isEmpty())
            assertEquals(0, tempDir.listFiles().orEmpty().size)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun repository_handlesCorruptedEntryWithoutCrashingAndRemovesIt() {
        val tempDir = Files.createTempDirectory("scamlens-cache-corrupt").toFile()
        try {
            val repo = EncryptedFileCaseCacheRepository(
                cacheDir = tempDir,
                cipher = AesGcmTestCipher(),
            )
            val valid = repo.save(sampleResult())
            File(tempDir, "corrupted-entry.bin").writeBytes(byteArrayOf(1, 2, 3, 4, 5))

            val active = repo.listActive()
            assertEquals(1, active.size)
            assertEquals(valid.id, active.first().id)
            assertFalse(File(tempDir, "corrupted-entry.bin").exists())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun inMemoryFake_supportsSaveExpireAndDeleteAll() {
        var now = 100L
        val fake = InMemoryCaseCacheRepository(nowEpochMs = { now })
        val saved = fake.save(sampleResult(), ttlMs = 1_000L)
        assertEquals(saved.id, fake.getById(saved.id)?.id)
        now = 2_000L
        assertTrue(fake.listActive().isEmpty())
        fake.save(sampleResult())
        fake.deleteAll()
        assertTrue(fake.listActive().isEmpty())
    }
}
