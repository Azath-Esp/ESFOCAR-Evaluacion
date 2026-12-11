package com.duoc.esfocar

import com.duoc.esfocar.data.api.ClimaActual
import com.duoc.esfocar.data.api.ClimaApi
import com.duoc.esfocar.data.api.PronosticoDiario
import com.duoc.esfocar.data.api.RespuestaClima
import com.duoc.esfocar.model.Clima
import com.duoc.esfocar.model.DiaPronostico
import com.duoc.esfocar.model.RecomendacionTerreno
import com.duoc.esfocar.model.Sede
import com.duoc.esfocar.repository.ClimaRepository
import com.duoc.esfocar.viewmodel.ClimaViewModel
import com.duoc.esfocar.viewmodel.EstadoClima
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClimaViewModelTest {

    private class ClimaApiFalsa(var falla: Exception? = null) : ClimaApi {
        var latitudPedida = 0.0

        override suspend fun pronostico(
            latitud: Double,
            longitud: Double,
            actual: String,
            diario: String,
            zonaHoraria: String,
            dias: Int
        ): RespuestaClima {
            latitudPedida = latitud
            falla?.let { throw it }
            return RespuestaClima(
                actual = ClimaActual(temperatura = 18.4, humedad = 55, precipitacion = 0.0, viento = 12.0, codigo = 2),
                diario = PronosticoDiario(
                    fechas = listOf("2026-12-11", "2026-12-12"),
                    codigos = listOf(0, 61),
                    maximas = listOf(27.0, 21.0),
                    minimas = listOf(14.0, 12.0),
                    probabilidadLluvia = listOf(10, 80)
                )
            )
        }
    }

    @Test
    fun muestraElClimaDeLaSedeDelPerfil() = runBlocking {
        val api = ClimaApiFalsa()
        val viewModel = ClimaViewModel(ClimaRepository(api))
        viewModel.cargar("Concepción")
        assertEquals(Sede.CONCEPCION.latitud, api.latitudPedida, 0.0)
        val estado = viewModel.estado.value as EstadoClima.Exito
        assertEquals("Concepción", estado.clima.sede)
        assertEquals("Parcialmente nublado", estado.clima.descripcion)
        assertEquals(listOf("Despejado", "Lluvia"), estado.clima.dias.map { it.descripcion })
        assertEquals("Condiciones aptas para evaluar en terreno", estado.clima.recomendacion)
    }

    @Test
    fun sinInternetMuestraMensajeDeConexion() = runBlocking {
        val viewModel = ClimaViewModel(ClimaRepository(ClimaApiFalsa(IOException("sin red"))))
        viewModel.cargar("Santiago")
        val estado = viewModel.estado.value as EstadoClima.Error
        assertTrue(estado.mensaje.startsWith("Sin conexión"))
    }

    @Test
    fun errorDelServicioMuestraElCodigo() = runBlocking {
        val viewModel = ClimaViewModel(ClimaRepository(ClimaApiFalsa(errorHttp(503))))
        viewModel.cargar("Santiago")
        assertEquals(EstadoClima.Error("El servicio del clima respondió con error 503"), viewModel.estado.value)
    }

    private fun clima(temperatura: Double = 20.0, viento: Double = 10.0, lluvia: Int = 0) = Clima(
        sede = "Santiago", temperatura = temperatura, humedad = 50, viento = viento, descripcion = "Despejado",
        dias = listOf(DiaPronostico("2026-12-11", "Despejado", 25.0, 12.0, lluvia))
    )

    @Test
    fun recomendacionSegunLasCondiciones() {
        assertTrue(RecomendacionTerreno.para(clima(lluvia = 60)).startsWith("Alta probabilidad de lluvia"))
        assertTrue(RecomendacionTerreno.para(clima(viento = 45.0)).startsWith("Viento fuerte"))
        assertTrue(RecomendacionTerreno.para(clima(temperatura = 32.0)).startsWith("Calor intenso"))
        assertTrue(RecomendacionTerreno.para(clima(temperatura = 1.0)).startsWith("Frío intenso"))
        assertEquals("Condiciones aptas para evaluar en terreno", RecomendacionTerreno.para(clima()))
    }

    @Test
    fun describeLosCodigosDelClima() {
        assertEquals("Neblina", RecomendacionTerreno.describirCodigo(45))
        assertEquals("Llovizna", RecomendacionTerreno.describirCodigo(53))
        assertEquals("Nieve", RecomendacionTerreno.describirCodigo(73))
        assertEquals("Tormenta", RecomendacionTerreno.describirCodigo(95))
        assertEquals("Sin información", RecomendacionTerreno.describirCodigo(200))
    }

    @Test
    fun sedeDesconocidaUsaSantiago() {
        assertEquals(Sede.SANTIAGO, Sede.desdeNombre("Lima"))
        assertEquals(Sede.ANTOFAGASTA, Sede.desdeNombre("antofagasta"))
    }
}
