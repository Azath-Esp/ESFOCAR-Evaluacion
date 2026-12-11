package com.duoc.esfocar.viewmodel

import com.duoc.esfocar.model.Sede

object ValidadorPerfil {

    const val LARGO_MAXIMO_NOMBRE = 60

    fun validarNombreCompleto(nombre: String): String? {
        val texto = nombre.trim()
        return when {
            texto.length > LARGO_MAXIMO_NOMBRE -> "El nombre no puede superar $LARGO_MAXIMO_NOMBRE caracteres"
            else -> ValidadorRegistro.validarNombre(texto)
        }
    }

    fun validarSede(sede: String): String? {
        return when {
            sede.isBlank() -> "Selecciona una sede"
            !Sede.existe(sede) -> "La sede seleccionada no existe"
            else -> null
        }
    }
}
