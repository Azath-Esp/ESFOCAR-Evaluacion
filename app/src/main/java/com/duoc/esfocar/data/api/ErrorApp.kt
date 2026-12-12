package com.duoc.esfocar.data.api

import retrofit2.HttpException
import java.io.IOException

sealed class ErrorApp(mensaje: String, causa: Throwable? = null) : Exception(mensaje, causa) {

    abstract fun paraUsuario(servicio: String): String

    class SinConexion(causa: Throwable? = null) : ErrorApp("Sin conexión", causa) {
        override fun paraUsuario(servicio: String) = "Sin conexión con $servicio"
    }

    class NoEncontrado(val detalle: String? = null, causa: Throwable? = null) :
        ErrorApp(detalle ?: "Recurso no encontrado", causa) {
        override fun paraUsuario(servicio: String) = detalle ?: "El registro ya no existe en $servicio"
    }

    class ErrorServidor(val codigo: Int, val detalle: String? = null, causa: Throwable? = null) :
        ErrorApp(detalle ?: "Error $codigo", causa) {
        override fun paraUsuario(servicio: String) = detalle ?: "$servicio respondió con error $codigo"
    }

    companion object {
        fun desde(e: Throwable): ErrorApp = when (e) {
            is ErrorApp -> e
            is IOException -> SinConexion(e)
            is HttpException -> {
                val detalle = ErroresRed.detalle(e)
                if (e.code() == 404) NoEncontrado(detalle, e) else ErrorServidor(e.code(), detalle, e)
            }
            else -> throw e
        }
    }
}

suspend fun <T> conErroresApp(llamada: suspend () -> T): T = try {
    llamada()
} catch (e: IOException) {
    throw ErrorApp.desde(e)
} catch (e: HttpException) {
    throw ErrorApp.desde(e)
}
