package com.duoc.esfocar

import com.duoc.esfocar.data.api.CriterioRemoto
import com.duoc.esfocar.data.api.RubricaRemota
import com.duoc.esfocar.repository.RubricasServidorRepository
import com.duoc.esfocar.ui.rubricas.RubricaSeleccionada
import com.duoc.esfocar.ui.rubricas.RubricasDemoData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RubricaSeleccionadaTest {
    private val delServidor = RubricasServidorRepository.aItem(
        RubricaRemota(
            id = 3, codigo = "RUB-IF-01", nombre = "Condición Física Operativa",
            materia = "Instrucción Física", descripcion = "Resistencia y fuerza", version = "2025.2",
            criterios = listOf(
                CriterioRemoto(11, "Resistencia aeróbica", 0.6, 1),
                CriterioRemoto(12, "Fuerza de tren superior", 0.4, 2)
            )
        )
    )

    @Test
    fun laRubricaDelServidorLlegaIgualAlFormulario() {
        val json = RubricaSeleccionada.aJson(delServidor)
        val recibida = RubricaSeleccionada.resolver(json, delServidor.id)
        assertEquals(delServidor, recibida)
        assertEquals("Condición Física Operativa", recibida.titulo)
        assertEquals(listOf(60, 40), recibida.criterios.map { it.ponderacion })
    }

    @Test
    fun noSeConfundeConLaLocalQueTieneElMismoId() {
        val local = RubricasDemoData.obtenerRubricasBase().first { it.id == "rub-3" }
        val recibida = RubricaSeleccionada.resolver(RubricaSeleccionada.aJson(delServidor), "rub-3")
        assertEquals("Condición Física Operativa", recibida.titulo)
        assertEquals(false, recibida.titulo == local.titulo)
    }

    @Test
    fun sinJsonUsaLaLocalConEseId() {
        val recibida = RubricaSeleccionada.resolver(null, "rub-2")
        assertEquals("rub-2", recibida.id)
    }

    @Test
    fun sinJsonYConIdDesconocidoUsaLaPrimeraLocal() {
        val recibida = RubricaSeleccionada.resolver(null, "rub-99")
        assertEquals(RubricasDemoData.obtenerRubricasBase().first(), recibida)
    }

    @Test
    fun unJsonIncompletoOInvalidoSeDescarta() {
        assertNull(RubricaSeleccionada.desdeJson("no es json"))
        assertNull(RubricaSeleccionada.desdeJson("{\"id\":\"rub-1\"}"))
        assertNull(RubricaSeleccionada.desdeJson("{\"id\":\"rub-1\",\"titulo\":\"X\",\"categoria\":\"Y\",\"criterios\":[]}"))
        assertEquals("rub-1", RubricaSeleccionada.resolver("{\"id\":\"rub-1\"}", "rub-1").id)
    }
}
