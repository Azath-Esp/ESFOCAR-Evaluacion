package com.duoc.esfocar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.esfocar.data.api.ClimaClient
import com.duoc.esfocar.model.Clima
import com.duoc.esfocar.model.Sede
import com.duoc.esfocar.repository.ClimaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.duoc.esfocar.data.api.ErrorApp

sealed class EstadoClima {
    data object Cargando : EstadoClima()
    data class Exito(val clima: Clima) : EstadoClima()
    data class Error(val mensaje: String) : EstadoClima()
}

class ClimaViewModel(
    private val repository: ClimaRepository = ClimaRepository(ClimaClient.api)
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoClima>(EstadoClima.Cargando)
    val estado: StateFlow<EstadoClima> = _estado.asStateFlow()

    fun recargar(sede: String) {
        viewModelScope.launch { cargar(sede) }
    }

    suspend fun cargar(sede: String) {
        _estado.value = EstadoClima.Cargando
        _estado.value = try {
            EstadoClima.Exito(repository.obtener(Sede.desdeNombre(sede)))
        } catch (e: ErrorApp) {
            EstadoClima.Error(
                when (e) {
                    is ErrorApp.SinConexion -> "Sin conexión a internet: no se pudo consultar el clima"
                    is ErrorApp.ErrorServidor -> "El servicio del clima respondió con error ${e.codigo}"
                    is ErrorApp.NoEncontrado -> "El servicio del clima no tiene datos para esta sede"
                }
            )
        }
    }
}
