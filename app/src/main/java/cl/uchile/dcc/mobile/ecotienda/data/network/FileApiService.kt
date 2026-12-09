package cl.uchile.dcc.mobile.ecotienda.data.network

import cl.uchile.dcc.mobile.ecotienda.data.network.dto.FileResponseDto
import retrofit2.http.GET
import retrofit2.http.Path

interface FileApiService {
    @GET("files/{fileId}")
    suspend fun getFile(@Path("fileId") fileId: String): FileResponseDto
}
