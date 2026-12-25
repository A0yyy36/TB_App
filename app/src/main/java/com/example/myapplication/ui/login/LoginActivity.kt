package com.example.myapplication.ui.login

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R
import com.example.myapplication.auth.AuthManager
import com.example.myapplication.ui.list.MainActivity
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationService

class LoginActivity : AppCompatActivity() {
    private lateinit var authService: AuthorizationService
    private lateinit var textStatus: TextView

    private val loginLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val data = result.data
            if (data == null) {
                textStatus.text = "ログインがキャンセルされました"
                return@registerForActivityResult
            }

            val response = AuthorizationResponse.fromIntent(data)
            val ex = AuthorizationException.fromIntent(data)
            if (ex != null) {
                Log.e("LoginActivity", "auth error: type=${ex.type} code=${ex.code} error=${ex.error} desc=${ex.errorDescription}")
            }
            AuthManager.onAuthorizationResult(response, ex)

            if (response == null) {
                textStatus.text = "ログインに失敗しました"
                return@registerForActivityResult
            }

            authService.performTokenRequest(response.createTokenExchangeRequest()) { tokenResponse, tokenEx ->
                if (tokenEx != null) {
                    Log.e("LoginActivity", "token error: type=${tokenEx.type} code=${tokenEx.code} error=${tokenEx.error} desc=${tokenEx.errorDescription}")
                }
                AuthManager.onTokenResult(tokenResponse, tokenEx)
                if (AuthManager.isLoggedIn()) {
                    goToMain()
                } else {
                    textStatus.text = "ログインに失敗しました"
                }
            }

        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (AuthManager.isLoggedIn()) {
            goToMain()
            return
        }
        setContentView(R.layout.activity_login)

        authService = AuthorizationService(this)
        textStatus = findViewById(R.id.textLoginStatus)
        findViewById<Button>(R.id.buttonLogin).setOnClickListener {
            val intent = authService.getAuthorizationRequestIntent(AuthManager.buildAuthRequest())
            loginLauncher.launch(intent)
        }
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onDestroy() {
        if (::authService.isInitialized) authService.dispose()
        super.onDestroy()
    }
}
