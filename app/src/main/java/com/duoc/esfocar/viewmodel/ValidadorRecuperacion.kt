package com.duoc.esfocar.viewmodel

object ValidadorRecuperacion {

    fun validarCorreo(correo: String): String? = ValidadorLogin.validarCorreo(correo)

    fun validarCodigo(codigo: String): String? = when {
        codigo.isBlank() -> "Ingresa el código que llegó en la notificación"
        codigo.length != CodigoRecuperacion.LARGO || !codigo.all { it.isDigit() } ->
            "El código tiene ${CodigoRecuperacion.LARGO} dígitos"
        else -> null
    }

    fun validarNuevaContrasena(contrasena: String): String? = ValidadorRegistro.validarContrasena(contrasena)

    fun validarConfirmacion(contrasena: String, confirmacion: String): String? =
        ValidadorRegistro.validarConfirmacion(contrasena, confirmacion)
}
