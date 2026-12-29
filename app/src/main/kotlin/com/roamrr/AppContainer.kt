package com.roamrr

import com.roamrr.core.AppEnvironment
import com.roamrr.networking.SupabaseConfig

/**
 * Hand-written constructor dependency container. Built once in [RoamrrApplication].
 */
class AppContainer(
    val environment: AppEnvironment,
    val deepLinkScheme: String,
    val mapStyleUrl: String,
    val supabaseConfig: SupabaseConfig?
) {
    companion object {
        fun fromBuildConfig(): AppContainer = AppContainer(
            environment = AppEnvironment.fromApplicationId(BuildConfig.APPLICATION_ID),
            deepLinkScheme = BuildConfig.DEEP_LINK_SCHEME,
            mapStyleUrl = BuildConfig.MAP_STYLE_URL,
            supabaseConfig = SupabaseConfig.parse(
                rawUrl = BuildConfig.SUPABASE_URL,
                rawAnonKey = BuildConfig.SUPABASE_ANON_KEY
            )
        )
    }
}
