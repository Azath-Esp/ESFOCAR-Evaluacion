package com.duoc.esfocar.repository

import com.duoc.esfocar.data.api.CriterioRemoto
import com.duoc.esfocar.data.api.RubricaRemota
import com.duoc.esfocar.data.api.RubricasApi
import com.duoc.esfocar.data.api.conErroresApp
import com.duoc.esfocar.ui.rubricas.CriterioItem
import com.duoc.esfocar.ui.rubricas.RubricaItem
import kotlin.math.roundToInt

class RubricasServidorRepository(private val api: RubricasApi) {

    suspend fun obtener(): List<RubricaItem> = conErroresApp { api.listar() }.map(::aItem)

    suspend fun crear(rubrica: RubricaItem): RubricaItem = aItem(conErroresApp { api.crear(aRemota(rubrica)) })

    suspend fun actualizar(rubrica: RubricaItem): RubricaItem {
        val id = requireNotNull(rubrica.remoteId) { "La rúbrica no existe en el servidor" }
        return aItem(conErroresApp { api.actualizar(id, aRemota(rubrica)) })
    }

    suspend fun eliminar(rubrica: RubricaItem) {
        val id = requireNotNull(rubrica.remoteId) { "La rúbrica no existe en el servidor" }
        conErroresApp { api.eliminar(id) }
    }

    companion object {
        const val MINUTOS_POR_DEFECTO = 20

        fun aItem(r: RubricaRemota) = RubricaItem(
            id = "rub-${r.id ?: r.codigo}",
            titulo = r.nombre,
            descripcion = r.descripcion.orEmpty(),
            categoria = r.materia,
            tiempoEstimadoMinutos = MINUTOS_POR_DEFECTO,
            criterios = r.criterios.sortedBy { it.orden }.map { c ->
                CriterioItem(
                    id = "crit-${c.id ?: c.orden}",
                    nombre = c.descripcion,
                    descripcion = "Ponderación ${(c.ponderacion * 100).roundToInt()}%",
                    ponderacion = (c.ponderacion * 100).roundToInt()
                )
            },
            remoteId = r.id,
            codigo = r.codigo,
            version = r.version
        )

        fun aRemota(r: RubricaItem) = RubricaRemota(
            id = r.remoteId,
            codigo = r.codigo,
            nombre = r.titulo,
            materia = r.categoria,
            descripcion = r.descripcion,
            version = r.version,
            criterios = r.criterios.mapIndexed { indice, c ->
                CriterioRemoto(
                    descripcion = c.nombre,
                    ponderacion = c.ponderacion / 100.0,
                    orden = indice + 1
                )
            }
        )
    }
}
