package com.duoc.esfocar.viewmodel

import java.security.SecureRandom

sealed class ResultadoCodigo {

    abstract fun mensaje(): String?

    data object Correcto : ResultadoCodigo() {
        override fun mensaje(): String? = null
    }

    data class Incorrecto(val intentosRestantes: Int) : ResultadoCodigo() {
        override fun mensaje() =
            if (intentosRestantes == 1) "Código incorrecto. Te queda 1 intento"
            else "Código incorrecto. Te quedan $intentosRestantes intentos"
    }

    data object Vencido : ResultadoCodigo() {
        override fun mensaje() = "El código venció. Solicita uno nuevo"
    }

    data object SinIntentos : ResultadoCodigo() {
        override fun mensaje() = "Se acabaron los intentos. Solicita un código nuevo"
    }
}

class CodigoRecuperacion(
    val correo: String,
    val codigo: String,
    private val emitidoEn: Long,
    private val vigenciaMs: Long = VIGENCIA_MS,
    private val maxIntentos: Int = MAX_INTENTOS
) {

    var intentos: Int = 0
        private set

    fun verificar(ingresado: String, ahora: Long): ResultadoCodigo {
        if (ahora - emitidoEn > vigenciaMs) return ResultadoCodigo.Vencido
        if (intentos >= maxIntentos) return ResultadoCodigo.SinIntentos
        if (ingresado.trim() == codigo) return ResultadoCodigo.Correcto

        intentos++
        val restantes = maxIntentos - intentos
        return if (restantes <= 0) ResultadoCodigo.SinIntentos else ResultadoCodigo.Incorrecto(restantes)
    }

    companion object {
        const val VIGENCIA_MS = 10 * 60 * 1000L
        const val MAX_INTENTOS = 3
        const val LARGO = 6

        private val aleatorio = SecureRandom()

        fun nuevoCodigo(): String = (0 until LARGO).joinToString("") { aleatorio.nextInt(10).toString() }
    }
}
