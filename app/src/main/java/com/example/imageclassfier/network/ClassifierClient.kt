package com.example.imageclassfier.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 *  addConverterFactory : Retrofit이 서버 요청/응답을 어떻게 파싱할지 설정
 *  GsonConverterFactory : JSON <-> Kotlin 객체 변환
 */
object ClassifierClient {
    private const val baseUrl = "http://10.0.2.2:3020" // 애뮬레이터 : 10.0.2.2

    val retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val service = retrofit.create(ClassifierService::class.java)
}