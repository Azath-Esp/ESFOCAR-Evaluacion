package com.duoc.esfocar.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.duoc.esfocar.data.EsfocarDatabase
import com.duoc.esfocar.repository.UsuarioRepository

class RecuperarContrasenaViewModel(private val repository: UsuarioRepository) : ViewModel() {

    var correo by mutableStateOf("")
        private set
    var nuevaContrasena by mutableStateOf("")
        private set
    var confirmacion by mutableStateOf("")
        private set
    var errorCorreo by mutableStateOf<String?>(null)
        private set
    var errorContrasena by mutableStateOf<String?>(null)
        private set
    var errorConfirmacion by mutableStateOf<String?>(null)
        private set
    var errorCuenta by mutableStateOf<String?>(null)
        private set
    var procesando by mutableStateOf(false)
        private set

    val botonHabilitado: Boolean
        get() = !procesando &&
                ValidadorRecuperacion.validarCorreo(correo) == null &&
                ValidadorRecuperacion.validarNuevaContrasena(nuevaContrasena) == null &&
                ValidadorRecuperacion.validarConfirmacion(nuevaContrasena, confirmacion) == null

    fun onCorreoChange(valor: String) {
        correo = valor
        errorCorreo = if (valor.isEmpty()) null else ValidadorRecuperacion.validarCorreo(valor)
        errorCuenta = null
    }

    fun onNuevaContrasenaChange(valor: String) {
        nuevaContrasena = valor
        errorContrasena = if (valor.isEmpty()) null else ValidadorRecuperacion.validarNuevaContrasena(valor)
        if (confirmacion.isNotEmpty()) {
            errorConfirmacion = ValidadorRecuperacion.validarConfirmacion(valor, confirmacion)
        }
    }

    fun onConfirmacionChange(valor: String) {
        confirmacion = valor
        errorConfirmacion = if (valor.isEmpty()) null else ValidadorRecuperacion.validarConfirmacion(nuevaContrasena, valor)
    }

    suspend fun restablecer(): Boolean {
        errorCorreo = ValidadorRecuperacion.validarCorreo(correo)
        errorContrasena = ValidadorRecuperacion.validarNuevaContrasena(nuevaContrasena)
        errorConfirmacion = ValidadorRecuperacion.validarConfirmacion(nuevaContrasena, confirmacion)
        if (errorCorreo != null || errorContrasena != null || errorConfirmacion != null) return false

        procesando = true
        try {
            val cambiada = repository.cambiarContrasena(correo, nuevaContrasena)
            if (!cambiada) {
                errorCuenta = "No existe una cuenta con ese correo"
            }
            return cambiada
        } finally {
            procesando = false
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val aplicacion = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                RecuperarContrasenaViewModel(UsuarioRepository(EsfocarDatabase.obtener(aplicacion).usuarioDao()))
            }
        }
    }
}
