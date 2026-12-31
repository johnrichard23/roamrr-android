package com.roamrr.trips

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InviteCodeParserTest {
    @Test
    fun normalizesPlainCodeWithSpacesAndLowercase() {
        assertEquals("SAGA2026", InviteCodeParser.extract("  saga-2026  "))
        assertTrue(InviteCodeParser.isReady("SAGA2026"))
    }

    @Test
    fun extractsCodeFromDeepLinkAndHttpsUrl() {
        assertEquals("SAGA2026", InviteCodeParser.extract("roamrr://join/saga2026"))
        assertEquals("K8M2P9QR", InviteCodeParser.extract("https://roamrr.app/join/k8m2p9qr?ref=1"))
        assertEquals("ABCD2345", InviteCodeParser.extract("https://roamrr.app/?code=abcd2345"))
    }

    @Test
    fun extractsCodeFromSharedMessageText() {
        val msg = "Join my Roamrr trip \"Sagada weekend\" with code SAGA2026"
        assertEquals("SAGA2026", InviteCodeParser.extract(msg))
    }

    @Test
    fun rejectsTooShortCodes() {
        assertFalse(InviteCodeParser.isReady(""))
        assertFalse(InviteCodeParser.isReady("SAGA"))
    }
}
