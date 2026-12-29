package com.roamrr.core

/**
 * The backend environment the app build talks to.
 */
enum class AppEnvironment(val rawValue: String) {
    DEV("dev"),
    UAT("uat"),
    PROD("prod");

    companion object {
        /**
         * Derives the environment from the app's application ID.
         * A `.dev` or `.uat` suffix selects that environment; anything else is production.
         */
        fun fromApplicationId(applicationId: String): AppEnvironment {
            val id = applicationId.lowercase()
            return when {
                id.endsWith(".dev") -> DEV
                id.endsWith(".uat") -> UAT
                else -> PROD
            }
        }
    }
}
