package com.duoc.esfocar.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.duoc.esfocar.data.EsfocarDatabase
import com.duoc.esfocar.model.Rol
import com.duoc.esfocar.model.Sede
import com.duoc.esfocar.model.Usuario
import com.duoc.esfocar.repository.UsuarioRepository

class PerfilViewModel(private val repository: UsuarioRepository) : ViewModel() {

    var usuario by mutableStateOf<Usuario?>(null)
        private set

    var nombre by mutableStateOf("")
        private set
    var sede by mutableStateOf(Sede.SANTIAGO.nombre)
        private set
    var errorNombre by mutableStateOf<String?>(null)
        private set
    var errorSede by mutableStateOf<String?>(null)
        private set

    val rol: Rol
        get() = usuario?.rol ?: Rol.Docente

    fun mostrar(datos: Usuario) {
        usuario = datos
        nombre = datos.nombre
        sede = datos.sede
    }

    suspend fun cargar(correo: String) {
        repository.obtenerUsuario(correo)?.let(::mostrar)
    }

    fun empezarEdicion() {
        nombre = usuario?.nombre.orEmpty()
        sede = usuario?.sede ?: Sede.SANTIAGO.nombre
        errorNombre = null
        errorSede = null
    }

    fun onNombreChange(valor: String) {
        nombre = valor
        errorNombre = ValidadorPerfil.validarNombreCompleto(valor)
    }

    fun onSedeChange(valor: String) {
        sede = valor
        errorSede = ValidadorPerfil.validarSede(valor)
    }

    suspend fun guardar(): Boolean {
        val actual = usuario ?: return false
        errorNombre = ValidadorPerfil.validarNombreCompleto(nombre)
        errorSede = ValidadorPerfil.validarSede(sede)
        if (errorNombre != null || errorSede != null) return false

        val guardado = repository.actualizarPerfil(actual.correo, nombre, sede)
        if (guardado) {
            usuario = actual.copy(nombre = nombre.trim(), sede = sede.trim())
        }
        return guardado
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val aplicacion = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                PerfilViewModel(UsuarioRepository(EsfocarDatabase.obtener(aplicacion).usuarioDao()))
            }
        }
    }
}
