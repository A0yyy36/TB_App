package com.example.myapplication.data.remote

import com.example.myapplication.auth.AuthManager
import okhttp3.Interceptor
import okhttp3.Response


// API通信を行うたびに、AuthManagerからIDトークンを取得し、HTTPリクエストのヘッダーに自動的に追加する(認証情報)
class TokenInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = AuthManager.idToken()
        val builder = chain.request().newBuilder()
        if (token != null) {
            builder.addHeader("Authorization", token)
        }
        return chain.proceed(builder.build())
    }
}