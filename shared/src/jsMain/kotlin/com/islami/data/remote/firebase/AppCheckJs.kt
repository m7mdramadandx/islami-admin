@file:JsModule("firebase/app-check")
@file:JsNonModule

package com.islami.data.remote.firebase

// GitLive has no App Check module, so bind the firebase JS SDK it already bundles.
external class ReCaptchaV3Provider(siteKey: String)

external fun initializeAppCheck(app: dynamic, options: dynamic): dynamic
