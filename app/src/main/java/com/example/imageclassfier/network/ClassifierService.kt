package com.example.imageclassfier.network

import com.example.imageclassfier.model.Prediction
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

/**
 *  @Multipart : HTTP 요청을 multipart/form-data 형식으로 전송한다. (파일 업로드에 사용하는 표준 포맷)
 *  @Part image: MultipartBody.Part : image라는 이름으로 MultipartBody.Part 객체를 전송한다.
 *                                    서버측의 upload.single("image")와 명칭이 일치해야한다.
 */
interface ClassifierService {
    @Multipart
    @POST("/predict")
    suspend fun uploadImage(
        @Part image: MultipartBody.Part
    ): Prediction

    /*
    fun uploadImage(
        @Part image: MultipartBody.Part
    ): Call<ResponseBody> // 서버로부터 받을 응답 타입 : 전체 body(JSON)
    */
}