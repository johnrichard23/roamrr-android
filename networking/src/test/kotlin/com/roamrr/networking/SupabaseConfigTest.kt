package com.roamrr.networking

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SupabaseConfigTest {
    @Test
    fun acceptsHttpsRemoteHost() {
        assertNotNull(SupabaseConfig.parse("https://abc.supabase.co", "anon-key-value"))
    }

    @Test
    fun acceptsHttpLocalHostsForDev() {
        assertNotNull(SupabaseConfig.parse("http://10.0.2.2:54321", "local-anon-key"))
        assertNotNull(SupabaseConfig.parse("http://127.0.0.1:54321", "local-anon-key"))
        assertNotNull(SupabaseConfig.parse("http://localhost:54321", "local-anon-key"))
    }

    @Test
    fun rejectsHttpRemoteHost() {
        assertNull(SupabaseConfig.parse("http://abc.supabase.co", "anon-key-value"))
    }

    @Test
    fun rejectsBlankAndPlaceholderValues() {
        assertNull(SupabaseConfig.parse("", "anon-key"))
        assertNull(SupabaseConfig.parse("https://abc.supabase.co", ""))
        assertNull(SupabaseConfig.parse("https://abc.supabase.co", "paste-local-anon-key"))
        assertNull(SupabaseConfig.parse("$(SUPABASE_URL)", "anon-key"))
    }
}
