package com.roamrr.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AppEnvironmentTest {
    @Test
    fun derivesEnvironmentFromApplicationId() {
        assertEquals(AppEnvironment.DEV, AppEnvironment.fromApplicationId("com.roamrr.dev"))
        assertEquals(AppEnvironment.UAT, AppEnvironment.fromApplicationId("com.roamrr.uat"))
        assertEquals(AppEnvironment.PROD, AppEnvironment.fromApplicationId("com.roamrr"))
        assertEquals(AppEnvironment.DEV, AppEnvironment.fromApplicationId("COM.ROAMRR.DEV"))
    }
}
