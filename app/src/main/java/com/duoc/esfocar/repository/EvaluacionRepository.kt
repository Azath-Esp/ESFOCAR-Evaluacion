package com.duoc.esfocar.repository

import com.duoc.esfocar.data.EvaluacionDao
import com.duoc.esfocar.data.EvaluacionEntity
import com.duoc.esfocar.data.api.EvaluacionRemota
import com.duoc.esfocar.data.api.EvaluacionesApi
import kotlinx.coroutines.flow.Flow
import com.duoc.esfocar.data.api.ErrorApp
import com.duoc.esfocar.data.api.conErroresApp

class EvaluacionRepository(
    private val dao: EvaluacionDao,
    private val api: EvaluacionesApi? = null
) {
    val evaluaciones: Flow<List<EvaluacionEntity>> = dao.obtenerTodas()

    fun evaluacionesDe(aspirante: String): Flow<List<EvaluacionEntity>> {
        return dao.obtenerPorAspirante(aspirante.trim())
    }

    suspend fun guardar(evaluacion: EvaluacionEntity): Long {
        val id = dao.insertar(evaluacion)
        enviar(evaluacion.copy(id = id))
        return id
    }

    suspend fun actualizarObservaciones(evaluacion: EvaluacionEntity, observaciones: String): ResultadoOperacion {
        val actualizada = evaluacion.copy(observaciones = observaciones.trim())
        val remoteId = evaluacion.remoteId
        if (remoteId != null && api != null) {
            try {
                conErroresApp { api.actualizar(remoteId, aRemota(actualizada)) }
            } catch (e: ErrorApp) {
                return resultadoDe(e)
            }
        }
        dao.actualizar(actualizada)
        return ResultadoOperacion.EXITO
    }

    suspend fun eliminar(evaluacion: EvaluacionEntity): ResultadoOperacion {
        val remoteId = evaluacion.remoteId
        if (remoteId != null && api != null) {
            try {
                conErroresApp { api.eliminar(remoteId) }
            } catch (e: ErrorApp) {
                return resultadoDe(e)
            }
        }
        dao.eliminarPorId(evaluacion.id)
        return ResultadoOperacion.EXITO
    }

    suspend fun sincronizar(): Int {
        val servidor = api ?: return -1
        var cambios = 0
        try {
            dao.obtenerPendientes().forEach { pendiente ->
                if (enviar(pendiente)) cambios++
            }
            val conocidos = dao.obtenerIdsRemotos().toSet()
            conErroresApp { servidor.listar() }
                .filter { it.id != null && it.id !in conocidos }
                .forEach { remota ->
                    dao.insertar(desdeRemota(remota))
                    cambios++
                }
        } catch (e: ErrorApp) {
            return -1
        }
        return cambios
    }

    private suspend fun enviar(evaluacion: EvaluacionEntity): Boolean {
        val servidor = api ?: return false
        return try {
            val creada = conErroresApp { servidor.crear(aRemota(evaluacion)) }
            dao.actualizar(evaluacion.copy(remoteId = creada.id))
            true
        } catch (e: ErrorApp) {
            false
        }
    }

    private fun resultadoDe(error: ErrorApp): ResultadoOperacion = when (error) {
        is ErrorApp.SinConexion -> ResultadoOperacion.SIN_CONEXION
        is ErrorApp.NoEncontrado, is ErrorApp.ErrorServidor -> ResultadoOperacion.ERROR_SERVIDOR
    }

    companion object {
        fun aRemota(e: EvaluacionEntity) = EvaluacionRemota(
            id = e.remoteId,
            aspirante = e.aspirante,
            rubricaId = e.rubricaId,
            rubricaTitulo = e.rubricaTitulo,
            nota = e.nota,
            observaciones = e.observaciones,
            fecha = e.fecha
        )

        fun desdeRemota(r: EvaluacionRemota) = EvaluacionEntity(
            aspirante = r.aspirante,
            rubricaId = r.rubricaId,
            rubricaTitulo = r.rubricaTitulo,
            nota = r.nota,
            observaciones = r.observaciones,
            fecha = r.fecha,
            remoteId = r.id
        )
    }
}

enum class ResultadoOperacion { EXITO, SIN_CONEXION, ERROR_SERVIDOR }
