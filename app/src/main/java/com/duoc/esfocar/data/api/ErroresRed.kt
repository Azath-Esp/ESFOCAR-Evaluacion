package com.duoc.esfocar.data.api

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import retrofit2.HttpException
import java.io.IOException

object ErroresRed {

    private val gson = Gson()

    fun mensaje(e: HttpException): String {
        val cuerpo = try {
            e.response()?.errorBody()?.string()
        } catch (io: IOException) {
            null
        }
        val detalle = try {
            cuerpo?.let { gson.fromJson(it, Map::class.java)?.get("error") as? String }
        } catch (json: JsonSyntaxException) {
            null
        }
        return detalle ?: "El servidor respondió con error ${e.code()}"
    }
}
