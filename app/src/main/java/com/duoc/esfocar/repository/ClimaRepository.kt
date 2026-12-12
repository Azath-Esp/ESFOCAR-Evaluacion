package com.duoc.esfocar.repository

import com.duoc.esfocar.data.api.ClimaApi
import com.duoc.esfocar.data.api.RespuestaClima
import com.duoc.esfocar.data.api.conErroresApp
import com.duoc.esfocar.model.Clima
import com.duoc.esfocar.model.DiaPronostico
import com.duoc.esfocar.model.RecomendacionTerreno
import com.duoc.esfocar.model.Sede

class ClimaRepository(private val api: ClimaApi) {

    suspend fun obtener(sede: Sede): Clima {
        return aClima(sede, conErroresApp { api.pronostico(sede.latitud, sede.longitud) })
    }

    companion object {
        fun aClima(sede: Sede, respuesta: RespuestaClima): Clima {
            val diario = respuesta.diario
            val dias = diario.fechas.indices.map { i ->
                DiaPronostico(
                    fecha = diario.fechas[i],
                    descripcion = RecomendacionTerreno.describirCodigo(diario.codigos[i]),
                    maxima = diario.maximas[i],
                    minima = diario.minimas[i],
                    probabilidadLluvia = diario.probabilidadLluvia[i]
                )
            }
            return Clima(
                sede = sede.nombre,
                temperatura = respuesta.actual.temperatura,
                humedad = respuesta.actual.humedad,
                viento = respuesta.actual.viento,
                descripcion = RecomendacionTerreno.describirCodigo(respuesta.actual.codigo),
                dias = dias
            )
        }
    }
}
