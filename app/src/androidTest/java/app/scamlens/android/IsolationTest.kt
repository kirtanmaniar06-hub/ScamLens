package app.scamlens.android

import androidx.test.platform.app.InstrumentationRegistry
import app.scamlens.android.core.sandbox.*
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.*

class IsolationTest {
    @Test fun isolatedReplyAndRecovery() {
        val client = SandboxClient(InstrumentationRegistry.getInstrumentation().targetContext)
        fun run(uri: String): Scan? {
            val q = ArrayBlockingQueue<Scan>(1)
            client.upi(uri) { q.offer(it) }
            return q.poll(8, TimeUnit.SECONDS)
        }
        assertSame(Scan.Unavailable, run("x".repeat(2049)))
        assertSame(Scan.Unavailable, run("invalid"))
        val reply = run("upi://pay?pa=fixture@invalid&am=1&cu=INR")
        assertTrue(reply is Scan.Parsed)
        assertEquals("1", (reply as Scan.Parsed).evidence.amountInr)
    }
}
