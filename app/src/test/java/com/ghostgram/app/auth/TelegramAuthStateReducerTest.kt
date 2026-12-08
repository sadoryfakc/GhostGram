package com.ghostgram.app.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TelegramAuthStateReducerTest {
    @Test fun mapsCodeState() {
        val status = TelegramAuthStateReducer.fromTdlibState("authorizationStateWaitCode")
        assertEquals(TelegramAuthStep.WAITING_FOR_CODE, status.step)
        assertTrue(status.canSubmitCode)
        assertFalse(status.canSubmitPassword)
    }

    @Test fun mapsPasswordAndReadyStates() {
        assertEquals(TelegramAuthStep.WAITING_FOR_PASSWORD, TelegramAuthStateReducer.fromTdlibState("authorizationStateWaitPassword").step)
        assertEquals(TelegramAuthStep.AUTHORIZED, TelegramAuthStateReducer.fromTdlibState("authorizationStateReady").step)
    }

    @Test fun validatesPhoneAndCode() {
        assertTrue(TelegramAuthStateReducer.isValidPhone("+49 123 456789"))
        assertFalse(TelegramAuthStateReducer.isValidPhone("123"))
        assertTrue(TelegramAuthStateReducer.isValidCode("12345"))
        assertFalse(TelegramAuthStateReducer.isValidCode("12a45"))
    }
}
