package com.example.data

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val DEBUG_META_PREFS = "widgetforge_appcheck_meta"
private const val KEY_DEBUG_TOKEN_FROM_INTENT = "debug_token_from_intent"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

enum class AppCheckMode { DEBUG_TOKEN, RECAPTCHA, DEBUG_AUTO }

@Volatile
private var activeMode: AppCheckMode? = null

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        val appCheck = FirebaseAppCheck.getInstance()
        val intentDebugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)?.takeIf { it.isNotBlank() }
        val metaPrefs = context.getSharedPreferences(DEBUG_META_PREFS, Context.MODE_PRIVATE)
        val hasStoredIntentToken = metaPrefs.getBoolean(KEY_DEBUG_TOKEN_FROM_INTENT, false)
        val siteKey = resolveRecaptchaSiteKey(context)

        when {
            BuildConfig.DEBUG && intentDebugToken != null -> {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val debugPrefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                // Must use commit() synchronously so DebugAppCheckProviderFactory sees the token immediately.
                debugPrefs.edit()
                    .putString(DEBUG_SECRET_KEY, intentDebugToken)
                    .commit()
                metaPrefs.edit()
                    .putBoolean(KEY_DEBUG_TOKEN_FROM_INTENT, true)
                    .commit()

                if (activeMode != AppCheckMode.DEBUG_TOKEN) {
                    appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
                    appCheck.setTokenAutoRefreshEnabled(true)
                    activeMode = AppCheckMode.DEBUG_TOKEN
                }
                Log.d(TAG, "DebugAppCheckProviderFactory installed with Intent debug token.")
            }

            BuildConfig.DEBUG && hasStoredIntentToken -> {
                if (activeMode != AppCheckMode.DEBUG_TOKEN) {
                    appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
                    appCheck.setTokenAutoRefreshEnabled(true)
                    activeMode = AppCheckMode.DEBUG_TOKEN
                }
                Log.d(TAG, "DebugAppCheckProviderFactory installed with previously saved Intent debug token.")
            }

            siteKey != null -> {
                // Standalone sideloaded APKs and release builds lack the emulator harness Intent extra;
                // use the provisioned reCAPTCHA Enterprise site key instead of an unregistered random debug UUID.
                if (activeMode != AppCheckMode.RECAPTCHA) {
                    appCheck.installAppCheckProviderFactory(RecaptchaAppCheckProviderFactory.getInstance(siteKey))
                    appCheck.setTokenAutoRefreshEnabled(true)
                    activeMode = AppCheckMode.RECAPTCHA
                }
                Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
            }

            BuildConfig.DEBUG -> {
                if (activeMode != AppCheckMode.DEBUG_AUTO) {
                    appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
                    appCheck.setTokenAutoRefreshEnabled(true)
                    activeMode = AppCheckMode.DEBUG_AUTO
                }
                Log.w(TAG, "No Intent debug token and no recaptcha_site_key found; falling back to auto DebugAppCheckProviderFactory.")
            }

            else -> {
                Log.e(TAG, "recaptcha_site_key string resource is missing or blank in release build.")
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

private fun resolveRecaptchaSiteKey(context: Context): String? {
    val resId = context.resources.getIdentifier(
        RECAPTCHA_SITE_KEY_RES,
        "string",
        context.packageName
    )
    if (resId == 0) return null
    val key = context.getString(resId).trim()
    if (key.isEmpty() || key.equals("recaptcha-site-key-pending-publish", ignoreCase = true)) {
        return null
    }
    return key
}

fun getCurrentAppCheckMode(): AppCheckMode? = activeMode

fun readLocalDebugSecret(context: Context): String? {
    return try {
        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val prefs = context.getSharedPreferences("$DEBUG_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
        prefs.getString(DEBUG_SECRET_KEY, null)?.takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }
}
