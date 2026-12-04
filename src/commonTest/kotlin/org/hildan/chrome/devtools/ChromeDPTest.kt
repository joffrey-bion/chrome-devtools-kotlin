package org.hildan.chrome.devtools

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class ChromeDPTest {

    @Test
    fun rejectsWebSocketUrlWithoutEchoingIt() {
        val url = "wss://fixture.test/devtools/browser/example?token=synthetic"
        val error = assertFailsWith<IllegalArgumentException> {
            ChromeDP.httpApi(url)
        }

        val message = error.message.orEmpty()
        assertContains(message, "ChromeDP.connect()")
        assertFalse(message.contains("fixture.test"))
        assertFalse(message.contains("token=synthetic"))
    }

    @Test
    fun rejectsUnsupportedSchemeWithoutEchoingIt() {
        val error = assertFailsWith<IllegalArgumentException> {
            ChromeDP.httpApi("custom://fixture.test/secret-path")
        }

        val message = error.message.orEmpty()
        assertContains(message, "http:// or https://")
        assertFalse(message.contains("fixture.test"))
        assertFalse(message.contains("secret-path"))
    }
}
