package com.duoc.esfocar.viewmodel

object ValidadorRecuperacion {

    fun validarCorreo(correo: String): String? = ValidadorLogin.validarCorreo(correo)

    fun validarNuevaContrasena(contrasena: String): String? = ValidadorRegistro.validarContrasena(contrasena)

    fun validarConfirmacion(contrasena: String, confirmacion: String): String? =
        ValidadorRegistro.validarConfirmacion(contrasena, confirmacion)
}
