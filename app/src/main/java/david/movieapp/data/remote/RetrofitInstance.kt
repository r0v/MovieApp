package david.movieapp.data.remote

import david.movieapp.utils.Constants
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val req = chain.request()
            println("HTTP URL → ${req.url}")
            chain.proceed(req)
        }
        .build()


    val api: TmdbApiService by lazy {
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TmdbApiService::class.java)
    }
}
