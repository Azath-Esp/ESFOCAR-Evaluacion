package com.duoc.esfocar

import com.duoc.esfocar.data.api.CriterioRemoto
import com.duoc.esfocar.data.api.ErrorApp
import com.duoc.esfocar.data.api.RubricaRemota
import com.duoc.esfocar.data.api.RubricasApi
import com.duoc.esfocar.repository.RubricasServidorRepository
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class RubricasServidorRepositoryTest {

    private val rubricaDeEjemplo = RubricaRemota(
        id = 4,
        codigo = "RUB-IF-02",
        nombre = "Técnicas de Defensa Personal",
        materia = "Instrucción Física",
        descripcion = "Valora la ejecución de técnicas de defensa.",
        version = "2025.1",
        criterios = listOf(
            CriterioRemoto(11, "Control de agarres", 0.30, 2),
            CriterioRemoto(10, "Postura de guardia", 0.70, 1)
        )
    )

    private class ApiFalsa(private val rubricas: List<RubricaRemota>, private val falla: Boolean = false) : RubricasApi {
        var enviada: RubricaRemota? = null
        var eliminada: Long? = null

        override suspend fun listar(): List<RubricaRemota> {
            if (falla) throw IOException("sin red")
            return rubricas
        }

        override suspend fun obtener(id: Long): RubricaRemota = rubricas.first { it.id == id }

        override suspend fun crear(rubrica: RubricaRemota): RubricaRemota {
            enviada = rubrica
            return rubrica.copy(id = 99)
        }

        override suspend fun actualizar(id: Long, rubrica: RubricaRemota): RubricaRemota {
            enviada = rubrica
            return rubrica.copy(id = id)
        }

        override suspend fun eliminar(id: Long) {
            eliminada = id
        }
    }

    @Test
    fun convierteLasRubricasDelServidorAlModeloDeLaPantalla() = runBlocking {
        val resultado = RubricasServidorRepository(ApiFalsa(listOf(rubricaDeEjemplo))).obtener()
        assertNotNull(resultado)
        val item = resultado!!.single()
        assertEquals("rub-4", item.id)
        assertEquals("Técnicas de Defensa Personal", item.titulo)
        assertEquals("Instrucción Física", item.categoria)
        assertEquals(RubricasServidorRepository.MINUTOS_POR_DEFECTO, item.tiempoEstimadoMinutos)
    }

    @Test
    fun ordenaLosCriteriosYConvierteLaPonderacionAPorcentaje() = runBlocking {
        val item = RubricasServidorRepository.aItem(rubricaDeEjemplo)
        assertEquals(listOf("Postura de guardia", "Control de agarres"), item.criterios.map { it.nombre })
        assertEquals(listOf(70, 30), item.criterios.map { it.ponderacion })
        assertEquals(100, item.criterios.sumOf { it.ponderacion })
    }

    @Test(expected = ErrorApp.SinConexion::class)
    fun siElServidorNoRespondeLanzaSinConexion(): Unit = runBlocking {
        RubricasServidorRepository(ApiFalsa(emptyList(), falla = true)).obtener()
    }

    @Test
    fun alEditarEnviaLasPonderacionesComoFraccionYConservaElCodigo() = runBlocking {
        val api = ApiFalsa(listOf(rubricaDeEjemplo))
        val repository = RubricasServidorRepository(api)
        val item = RubricasServidorRepository.aItem(rubricaDeEjemplo)
        val actualizada = repository.actualizar(item.copy(titulo = "Defensa Personal II"))
        val enviada = api.enviada!!
        assertEquals("RUB-IF-02", enviada.codigo)
        assertEquals(4L, enviada.id)
        assertEquals(listOf(0.70, 0.30), enviada.criterios.map { it.ponderacion })
        assertEquals(listOf(1, 2), enviada.criterios.map { it.orden })
        assertEquals("Defensa Personal II", actualizada.titulo)
    }

    @Test
    fun crearYEliminarUsanElIdDelServidor() = runBlocking {
        val api = ApiFalsa(emptyList())
        val repository = RubricasServidorRepository(api)
        val creada = repository.crear(RubricasServidorRepository.aItem(rubricaDeEjemplo).copy(remoteId = null))
        assertEquals(99L, creada.remoteId)
        repository.eliminar(creada)
        assertEquals(99L, api.eliminada)
    }

    @Test
    fun rubricaSinDescripcionNiIdUsaValoresPorDefecto() {
        val item = RubricasServidorRepository.aItem(
            RubricaRemota(codigo = "RUB-X", nombre = "Sin datos", materia = "Otra", descripcion = null, version = null)
        )
        assertEquals("rub-RUB-X", item.id)
        assertEquals("", item.descripcion)
        assertEquals(0, item.criterios.size)
    }
}
