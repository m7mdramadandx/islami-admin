package com.islami.data.remote.firebase

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.FirebaseOptions
import dev.gitlive.firebase.apps
import dev.gitlive.firebase.initialize
import kotlinx.browser.window

// Public web client config for the islami-ecc03 project (same values the Flutter web app used).
private val webOptions = FirebaseOptions(
    applicationId = "1:173815807932:web:a1c170fe9f45b5b87935b9",
    apiKey = "AIzaSyDR4C9H78uWJpyhrrMTq_oHckGtHwLsa68",
    projectId = "islami-ecc03",
    storageBucket = "islami-ecc03.appspot.com",
    gcmSenderId = "173815807932",
    authDomain = "islami-ecc03.firebaseapp.com",
    gaTrackingId = "G-CNWNWQKRX9",
)

// Public reCAPTCHA v3 site key registered for this web app under App Check in the Firebase console.
private const val RECAPTCHA_SITE_KEY = "6LdZTksuAAAAAGXQZlgd1Srr8kBDwrZF5Y9PXvwU"

actual fun initializeFirebase() {
    if (Firebase.apps().isEmpty()) {
        Firebase.initialize(options = webOptions)
        setUpAppCheck()
    }
}

// Must run before any Firestore/Storage/Functions call so every request carries a token.
private fun setUpAppCheck() {
    if (window.location.hostname == "localhost") {
        // Local dev: the SDK logs a debug token to the console; register it under App Check → Manage debug tokens.
        window.asDynamic().FIREBASE_APPCHECK_DEBUG_TOKEN = true
    }
    val options = js("{}")
    options.provider = ReCaptchaV3Provider(RECAPTCHA_SITE_KEY)
    options.isTokenAutoRefreshEnabled = true
    initializeAppCheck(getJsFirebaseApp(), options)
}
