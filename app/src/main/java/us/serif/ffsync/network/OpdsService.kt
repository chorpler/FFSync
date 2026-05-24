package us.serif.ffsync.network

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Url

interface OpdsService {
    @GET
    suspend fun getFeed(@Url url: String): Response<ResponseBody>
}
