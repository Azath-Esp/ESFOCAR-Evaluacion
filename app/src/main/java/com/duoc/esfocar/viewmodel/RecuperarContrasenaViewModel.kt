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

enum class PasoRecuperacion { CORREO, CODIGO }

class RecuperarContrasenaViewModel(
    private val repository: UsuarioRepository,
    private val reloj: () -> Long = System::currentTimeMillis,
    private val generarCodigo: () -> String = CodigoRecuperacion::nuevoCodigo
) : ViewModel() {

    var paso by mutableStateOf(PasoRecuperacion.CORREO)
        private set
    var correo by mutableStateOf("")
        private set
    var codigo by mutableStateOf("")
        private set
    var nuevaContrasena by mutableStateOf("")
        private set
    var confirmacion by mutableStateOf("")
        private set
    var errorCorreo by mutableStateOf<String?>(null)
        private set
    var errorCodigo by mutableStateOf<String?>(null)
        private set
    var errorContrasena by mutableStateOf<String?>(null)
        private set
    var errorConfirmacion by mutableStateOf<String?>(null)
        private set
    var errorCuenta by mutableStateOf<String?>(null)
        private set
    var procesando by mutableStateOf(false)
        private set

    private var codigoEmitido: CodigoRecuperacion? = null

    val botonEnviarHabilitado: Boolean
        get() = !procesando && ValidadorRecuperacion.validarCorreo(correo) == null

    val botonHabilitado: Boolean
        get() = !procesando &&
                paso == PasoRecuperacion.CODIGO &&
                ValidadorRecuperacion.validarCodigo(codigo) == null &&
                ValidadorRecuperacion.validarNuevaContrasena(nuevaContrasena) == null &&
                ValidadorRecuperacion.validarConfirmacion(nuevaContrasena, confirmacion) == null

    fun onCorreoChange(valor: String) {
        correo = valor
        errorCorreo = if (valor.isEmpty()) null else ValidadorRecuperacion.validarCorreo(valor)
        errorCuenta = null
    }

    fun onCodigoChange(valor: String) {
        codigo = valor.filter { it.isDigit() }.take(CodigoRecuperacion.LARGO)
        errorCodigo = null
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

    suspend fun solicitarCodigo(): String? {
        errorCorreo = ValidadorRecuperacion.validarCorreo(correo)
        if (errorCorreo != null) return null

        procesando = true
        try {
            if (!repository.existeCorreo(correo.trim())) {
                errorCuenta = "No existe una cuenta con ese correo"
                return null
            }
            val emitido = CodigoRecuperacion(correo.trim(), generarCodigo(), reloj())
            codigoEmitido = emitido
            codigo = ""
            errorCodigo = null
            paso = PasoRecuperacion.CODIGO
            return emitido.codigo
        } finally {
            procesando = false
        }
    }

    fun usarOtroCorreo() {
        codigoEmitido = null
        codigo = ""
        errorCodigo = null
        paso = PasoRecuperacion.CORREO
    }

    suspend fun restablecer(): Boolean {
        val emitido = codigoEmitido ?: return false
        errorCodigo = ValidadorRecuperacion.validarCodigo(codigo)
        errorContrasena = ValidadorRecuperacion.validarNuevaContrasena(nuevaContrasena)
        errorConfirmacion = ValidadorRecuperacion.validarConfirmacion(nuevaContrasena, confirmacion)
        if (errorCodigo != null || errorContrasena != null || errorConfirmacion != null) return false

        val resultado = emitido.verificar(codigo, reloj())
        if (resultado != ResultadoCodigo.Correcto) {
            errorCodigo = resultado.mensaje()
            return false
        }

        procesando = true
        try {
            val cambiada = repository.cambiarContrasena(emitido.correo, nuevaContrasena)
            if (cambiada) {
                codigoEmitido = null
            } else {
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
