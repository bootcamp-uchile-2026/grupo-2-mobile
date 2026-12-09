package cl.uchile.dcc.mobile.ecotienda.data.network.dto

data class FileResponseDto(
    val id: String,
    val url: String,
    val mimeType: String? = null,
)