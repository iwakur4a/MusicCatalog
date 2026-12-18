package com.example.musiccatalog.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


object RetrofitInstance{
    // Один Retrofit-клієнт створюється для всього застосунку
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://itunes.apple.com/")
        // Gson перетворює JSON-відповіді API на моделі Kotlin
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    // API-інтерфейс створюється Retrofit один раз і повторно використовується в застосунку
    val api: ItunesApi = retrofit.create(ItunesApi::class.java)
}