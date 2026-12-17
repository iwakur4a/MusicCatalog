package com.example.musiccatalog.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


object RetrofitInstance{
    // Один Retrofit-клиент создаётся для всего приложения
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://itunes.apple.com/")
        // Gson преобразует JSON ответы API в Kotlin модели
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    // API интерфейс создаётся Retrofit один раз и переиспользуется в приложении
    val api: ItunesApi = retrofit.create(ItunesApi::class.java)
}