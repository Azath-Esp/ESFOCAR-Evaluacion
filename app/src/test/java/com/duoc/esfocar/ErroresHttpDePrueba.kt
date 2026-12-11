package com.duoc.esfocar

import okhttp3.MediaType
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Response

fun errorHttp(codigo: Int, cuerpo: String = "{\"error\":\"Mensaje del servidor\"}"): HttpException {
    val body = ResponseBody.create(MediaType.get("application/json"), cuerpo)
    return HttpException(Response.error<Any>(codigo, body))
}
