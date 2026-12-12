package org.hildan.chrome.devtools

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class ChromeDPTest {

    @Test
    fun rejectsWebSocketUrlAndShowsOnlyTheSchemeHostAndPort() {
        val url = "wss://fixture-user:fixture-password@fixture.test:9443/fixture-path?token=fixture-token#fixture-fragment"
        val error = assertFailsWith<IllegalArgumentException> {
            ChromeDP.httpApi(url)
        }

        val message = error.message.orEmpty()
        assertContains(message, "ChromeDP.connect()")
        assertContains(message, "CDP over WebSocket")
        assertContains(message, "(wss://fixture.test:9443)")
        for (secret in listOf("fixture-user", "fixture-password", "fixture-path", "fixture-token", "fixture-fragment")) {
            assertFalse(message.contains(secret))
        }
    }

    @Test
    fun rejectsMalformedWebSocketUrlWithoutEchoingIt() {
        val error = assertFailsWith<IllegalArgumentException> {
            ChromeDP.httpApi("wss://fixture.test:bad-port/fixture-path?token=fixture-token")
        }

        val message = error.message.orEmpty()
        assertContains(message, "ChromeDP.connect()")
        assertFalse(message.contains("fixture.test"))
        assertFalse(message.contains("fixture-path"))
        assertFalse(message.contains("fixture-token"))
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

    @Test
    fun rejectsWebSocketUrlBeforeConfiguringTheHttpClient() {
        val error = assertFailsWith<IllegalArgumentException> {
            ChromeDP.httpApi("wss://fixture.test/?token=fixture-token") {
                error("The Ktor client should not be configured for a rejected URL")
            }
        }

        assertContains(error.message.orEmpty(), "ChromeDP.connect()")
        assertFalse(error.message.orEmpty().contains("fixture-token"))
    }
}
