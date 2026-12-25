package com.example.myapplication.auth

import android.net.Uri
import com.example.myapplication.BuildConfig
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.ResponseTypeValues
import net.openid.appauth.TokenResponse
import androidx.core.net.toUri

object AuthManager {
    private const val REDIRECT_URI = "bookapp://callback"
    private var authState: AuthState? = null
    private val serviceConfig = AuthorizationServiceConfiguration(
        "https://${BuildConfig.COGNITO_DOMAIN}/oauth2/authorize".toUri(),
        "https://${BuildConfig.COGNITO_DOMAIN}/oauth2/token".toUri()
    )

    fun buildAuthRequest(): AuthorizationRequest =
        AuthorizationRequest.Builder(
            serviceConfig,
            BuildConfig.COGNITO_CLIENT_ID,
            ResponseTypeValues.CODE,
            REDIRECT_URI.toUri()
        )
            .setScope("openid email")
            .setPrompt("login")
            .build()
    fun onAuthorizationResult(
        response: AuthorizationResponse?,
        ex: AuthorizationException?
    ) {
        authState = AuthState(response, ex)
    }

    fun onTokenResult(response: TokenResponse?, ex: AuthorizationException?) {
        authState?.update(response, ex)
    }

    fun clear() {
        authState = null
    }

    fun isLoggedIn(): Boolean = authState?.isAuthorized == true
    fun idToken(): String? = authState?.idToken
}