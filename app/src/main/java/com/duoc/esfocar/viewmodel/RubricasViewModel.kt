package com.duoc.esfocar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.esfocar.data.api.ErroresRed
import com.duoc.esfocar.data.api.MicroserviciosClient
import com.duoc.esfocar.repository.RubricasServidorRepository
import com.duoc.esfocar.ui.rubricas.CriterioItem
import com.duoc.esfocar.ui.rubricas.RubricaItem
import com.duoc.esfocar.ui.rubricas.RubricasDemoData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class CriterioFormulario(val nombre: String = "", val ponderacion: String = "")

data class FormularioRubrica(
    val original: RubricaItem? = null,
    val titulo: String = "",
    val categoria: String = "",
    val descripcion: String = "",
    val criterios: List<CriterioFormulario> = listOf(CriterioFormulario()),
    val error: String? = null
) {
    val esNueva: Boolean get() = original == null

    val sumaPonderaciones: Int get() = criterios.sumOf { it.ponderacion.toIntOrNull() ?: 0 }
}

data class EstadoRubricas(
    val rubricas: List<RubricaItem> = RubricasDemoData.obtenerRubricasBase(),
    val cargando: Boolean = false,
    val desdeServidor: Boolean = false,
    val formulario: FormularioRubrica? = null,
    val guardando: Boolean = false,
    val mensaje: String? = null
)

class RubricasViewModel(
    private val repository: RubricasServidorRepository = RubricasServidorRepository(MicroserviciosClient.rubricas)
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoRubricas())
    val estado: StateFlow<EstadoRubricas> = _estado.asStateFlow()

    fun recargar() {
        viewModelScope.launch { cargar() }
    }

    suspend fun cargar() {
        _estado.update { it.copy(cargando = true) }
        try {
            val remotas = repository.obtener()
            _estado.update {
                if (remotas.isEmpty()) it.copy(cargando = false)
                else it.copy(rubricas = remotas, desdeServidor = true, cargando = false)
            }
        } catch (e: IOException) {
            _estado.update {
                it.copy(cargando = false, mensaje = "Sin conexión con el microservicio de rúbricas: se muestran las rúbricas locales")
            }
        } catch (e: HttpException) {
            _estado.update { it.copy(cargando = false, mensaje = ErroresRed.mensaje(e)) }
        }
    }

    fun abrirNueva() {
        _estado.update { it.copy(formulario = FormularioRubrica()) }
    }

    fun abrirEdicion(rubrica: RubricaItem) {
        _estado.update {
            it.copy(
                formulario = FormularioRubrica(
                    original = rubrica,
                    titulo = rubrica.titulo,
                    categoria = rubrica.categoria,
                    descripcion = rubrica.descripcion,
                    criterios = rubrica.criterios.map { c -> CriterioFormulario(c.nombre, c.ponderacion.toString()) }
                        .ifEmpty { listOf(CriterioFormulario()) }
                )
            )
        }
    }

    fun cerrarFormulario() {
        _estado.update { it.copy(formulario = null) }
    }

    private fun editarFormulario(cambio: (FormularioRubrica) -> FormularioRubrica) {
        _estado.update { estado -> estado.copy(formulario = estado.formulario?.let { cambio(it).copy(error = null) }) }
    }

    fun onTituloChange(valor: String) = editarFormulario { it.copy(titulo = valor) }

    fun onCategoriaChange(valor: String) = editarFormulario { it.copy(categoria = valor) }

    fun onDescripcionChange(valor: String) = editarFormulario { it.copy(descripcion = valor) }

    fun onCriterioNombreChange(indice: Int, valor: String) = editarFormulario { f ->
        f.copy(criterios = f.criterios.mapIndexed { i, c -> if (i == indice) c.copy(nombre = valor) else c })
    }

    fun onCriterioPonderacionChange(indice: Int, valor: String) {
        if (valor.any { !it.isDigit() } || valor.length > 3) return
        editarFormulario { f ->
            f.copy(criterios = f.criterios.mapIndexed { i, c -> if (i == indice) c.copy(ponderacion = valor) else c })
        }
    }

    fun agregarCriterio() = editarFormulario { it.copy(criterios = it.criterios + CriterioFormulario()) }

    fun quitarCriterio(indice: Int) = editarFormulario { f ->
        if (f.criterios.size <= 1) f else f.copy(criterios = f.criterios.filterIndexed { i, _ -> i != indice })
    }

    fun construir(formulario: FormularioRubrica): RubricaItem {
        val base = formulario.original
        val criterios = formulario.criterios.mapIndexed { i, c ->
            CriterioItem(
                id = "crit-nuevo-${i + 1}",
                nombre = c.nombre.trim(),
                descripcion = "Ponderación ${c.ponderacion}%",
                ponderacion = c.ponderacion.toIntOrNull() ?: 0
            )
        }
        return RubricaItem(
            id = base?.id ?: "rub-nueva",
            titulo = formulario.titulo.trim(),
            descripcion = formulario.descripcion.trim(),
            categoria = formulario.categoria.trim(),
            tiempoEstimadoMinutos = base?.tiempoEstimadoMinutos ?: RubricasServidorRepository.MINUTOS_POR_DEFECTO,
            criterios = criterios,
            remoteId = base?.remoteId,
            codigo = base?.codigo?.takeIf { it.isNotBlank() } ?: generarCodigo(formulario.categoria),
            version = base?.version ?: "1.0"
        )
    }

    fun guardarFormulario() {
        viewModelScope.launch { guardar() }
    }

    suspend fun guardar(): Boolean {
        val formulario = _estado.value.formulario ?: return false
        val rubrica = construir(formulario)
        val error = ValidadorRubrica.validar(rubrica)
        if (error != null) {
            _estado.update { it.copy(formulario = formulario.copy(error = error)) }
            return false
        }
        if (!formulario.esNueva && rubrica.remoteId == null) {
            _estado.update { it.copy(formulario = formulario.copy(error = "Esta rúbrica es local: conéctate al servidor para editarla")) }
            return false
        }

        _estado.update { it.copy(guardando = true) }
        return try {
            if (formulario.esNueva) repository.crear(rubrica) else repository.actualizar(rubrica)
            cargar()
            _estado.update {
                it.copy(
                    guardando = false,
                    formulario = null,
                    mensaje = if (formulario.esNueva) "Rúbrica creada en el servidor" else "Rúbrica actualizada en el servidor"
                )
            }
            true
        } catch (e: IOException) {
            _estado.update { it.copy(guardando = false, formulario = formulario.copy(error = "Sin conexión con el servidor: la rúbrica no se guardó")) }
            false
        } catch (e: HttpException) {
            _estado.update { it.copy(guardando = false, formulario = formulario.copy(error = ErroresRed.mensaje(e))) }
            false
        }
    }

    fun solicitarEliminacion(rubrica: RubricaItem) {
        viewModelScope.launch { eliminar(rubrica) }
    }

    suspend fun eliminar(rubrica: RubricaItem): Boolean {
        if (rubrica.remoteId == null) {
            _estado.update { it.copy(mensaje = "Solo se pueden eliminar rúbricas guardadas en el servidor") }
            return false
        }
        return try {
            repository.eliminar(rubrica)
            _estado.update {
                it.copy(rubricas = it.rubricas.filterNot { r -> r.remoteId == rubrica.remoteId }, mensaje = "Rúbrica eliminada")
            }
            true
        } catch (e: IOException) {
            _estado.update { it.copy(mensaje = "Sin conexión con el servidor: la rúbrica no se eliminó") }
            false
        } catch (e: HttpException) {
            _estado.update { it.copy(mensaje = ErroresRed.mensaje(e)) }
            false
        }
    }

    fun mensajeMostrado() {
        _estado.update { it.copy(mensaje = null) }
    }

    companion object {
        fun generarCodigo(categoria: String, sufijo: Long = System.currentTimeMillis() % 100000): String {
            val sigla = categoria.filter { it.isLetter() }.take(3).uppercase().ifEmpty { "GEN" }
            return "RUB-$sigla-$sufijo"
        }
    }
}
