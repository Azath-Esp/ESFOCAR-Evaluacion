package com.duoc.esfocar

import com.duoc.esfocar.data.api.CriterioRemoto
import com.duoc.esfocar.data.api.RubricaRemota
import com.duoc.esfocar.data.api.RubricasApi
import com.duoc.esfocar.repository.RubricasServidorRepository
import com.duoc.esfocar.ui.rubricas.RubricasDemoData
import com.duoc.esfocar.viewmodel.RubricasViewModel
import com.duoc.esfocar.viewmodel.ValidadorRubrica
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RubricasViewModelTest {

    private class ServidorFalso : RubricasApi {
        val rubricas = mutableListOf(
            RubricaRemota(
                id = 1, codigo = "RUB-PP-01", nombre = "Control de Personas", materia = "Procedimientos",
                descripcion = "Detención", version = "1.0",
                criterios = listOf(CriterioRemoto(1, "Identificación", 0.6, 1), CriterioRemoto(2, "Esposamiento", 0.4, 2))
            )
        )
        var sinRed = false
        var errorServidor = false
        private var siguienteId = 10L

        private fun revisar() {
            if (sinRed) throw IOException("sin red")
            if (errorServidor) throw errorHttp(400, "{\"error\":\"Ya existe una rúbrica con el código X\"}")
        }

        override suspend fun listar(): List<RubricaRemota> {
            revisar()
            return rubricas.toList()
        }

        override suspend fun obtener(id: Long) = rubricas.first { it.id == id }

        override suspend fun crear(rubrica: RubricaRemota): RubricaRemota {
            revisar()
            val creada = rubrica.copy(id = siguienteId++)
            rubricas.add(creada)
            return creada
        }

        override suspend fun actualizar(id: Long, rubrica: RubricaRemota): RubricaRemota {
            revisar()
            val nueva = rubrica.copy(id = id)
            rubricas.replaceAll { if (it.id == id) nueva else it }
            return nueva
        }

        override suspend fun eliminar(id: Long) {
            revisar()
            rubricas.removeAll { it.id == id }
        }
    }

    private val servidor = ServidorFalso()
    private val viewModel = RubricasViewModel(RubricasServidorRepository(servidor))

    private fun completarNueva() {
        viewModel.abrirNueva()
        viewModel.onTituloChange("Tiro de precisión")
        viewModel.onCategoriaChange("Tiro")
        viewModel.onDescripcionChange("Pauta de polígono")
        viewModel.onCriterioNombreChange(0, "Postura")
        viewModel.onCriterioPonderacionChange(0, "40")
        viewModel.agregarCriterio()
        viewModel.onCriterioNombreChange(1, "Precisión")
        viewModel.onCriterioPonderacionChange(1, "60")
    }

    @Test
    fun cargaLasRubricasDelServidor() = runBlocking {
        viewModel.cargar()
        val estado = viewModel.estado.value
        assertTrue(estado.desdeServidor)
        assertEquals(listOf("Control de Personas"), estado.rubricas.map { it.titulo })
        assertFalse(estado.cargando)
    }

    @Test
    fun sinRedMantieneLasLocalesYAvisa() = runBlocking {
        servidor.sinRed = true
        viewModel.cargar()
        val estado = viewModel.estado.value
        assertFalse(estado.desdeServidor)
        assertEquals(RubricasDemoData.obtenerRubricasBase(), estado.rubricas)
        assertTrue(estado.mensaje!!.startsWith("Sin conexión"))
        viewModel.mensajeMostrado()
        assertNull(viewModel.estado.value.mensaje)
    }

    @Test
    fun creaUnaRubricaNuevaEnElServidor() = runBlocking {
        completarNueva()
        assertEquals(100, viewModel.estado.value.formulario!!.sumaPonderaciones)
        assertTrue(viewModel.guardar())
        assertNull(viewModel.estado.value.formulario)
        assertEquals("Rúbrica creada en el servidor", viewModel.estado.value.mensaje)
        val creada = servidor.rubricas.last()
        assertEquals("Tiro de precisión", creada.nombre)
        assertEquals(listOf(0.4, 0.6), creada.criterios.map { it.ponderacion })
        assertTrue(creada.codigo.startsWith("RUB-TIR-"))
    }

    @Test
    fun noGuardaSiLasPonderacionesNoSuman100() = runBlocking {
        completarNueva()
        viewModel.onCriterioPonderacionChange(1, "50")
        assertFalse(viewModel.guardar())
        assertEquals("Las ponderaciones suman 90% y deben sumar 100%", viewModel.estado.value.formulario!!.error)
        assertEquals(1, servidor.rubricas.size)
        viewModel.onTituloChange("Tiro de precisión II")
        assertNull(viewModel.estado.value.formulario!!.error)
    }

    @Test
    fun ignoraPonderacionesQueNoSonNumeros() {
        viewModel.abrirNueva()
        viewModel.onCriterioPonderacionChange(0, "4a")
        viewModel.onCriterioPonderacionChange(0, "1000")
        assertEquals("", viewModel.estado.value.formulario!!.criterios[0].ponderacion)
    }

    @Test
    fun editaUnaRubricaExistente() = runBlocking {
        viewModel.cargar()
        viewModel.abrirEdicion(viewModel.estado.value.rubricas.first())
        viewModel.onTituloChange("Control y Detención de Personas")
        assertTrue(viewModel.guardar())
        assertEquals("Control y Detención de Personas", servidor.rubricas.single().nombre)
        assertEquals("RUB-PP-01", servidor.rubricas.single().codigo)
        assertEquals("Control y Detención de Personas", viewModel.estado.value.rubricas.single().titulo)
    }

    @Test
    fun noEditaRubricasLocales() = runBlocking {
        viewModel.abrirEdicion(RubricasDemoData.obtenerRubricasBase().first())
        assertFalse(viewModel.guardar())
        assertNotNull(viewModel.estado.value.formulario!!.error)
    }

    @Test
    fun muestraElMensajeDeErrorDelServidor() = runBlocking {
        completarNueva()
        servidor.errorServidor = true
        assertFalse(viewModel.guardar())
        assertEquals("Ya existe una rúbrica con el código X", viewModel.estado.value.formulario!!.error)
    }

    @Test
    fun sinRedNoGuardaYConservaElFormulario() = runBlocking {
        completarNueva()
        servidor.sinRed = true
        assertFalse(viewModel.guardar())
        assertEquals("Tiro de precisión", viewModel.estado.value.formulario!!.titulo)
        assertTrue(viewModel.estado.value.formulario!!.error!!.startsWith("Sin conexión"))
    }

    @Test
    fun eliminaDelServidorYDeLaLista() = runBlocking {
        viewModel.cargar()
        assertTrue(viewModel.eliminar(viewModel.estado.value.rubricas.first()))
        assertTrue(servidor.rubricas.isEmpty())
        assertTrue(viewModel.estado.value.rubricas.isEmpty())
    }

    @Test
    fun noEliminaRubricasLocalesNiSinRed() = runBlocking {
        assertFalse(viewModel.eliminar(RubricasDemoData.obtenerRubricasBase().first()))
        viewModel.cargar()
        servidor.sinRed = true
        assertFalse(viewModel.eliminar(viewModel.estado.value.rubricas.first()))
        assertEquals(1, servidor.rubricas.size)
        servidor.sinRed = false
        servidor.errorServidor = true
        assertFalse(viewModel.eliminar(viewModel.estado.value.rubricas.first()))
    }

    @Test
    fun quitarCriterioNuncaDejaElFormularioVacio() {
        viewModel.abrirNueva()
        viewModel.quitarCriterio(0)
        assertEquals(1, viewModel.estado.value.formulario!!.criterios.size)
        viewModel.agregarCriterio()
        viewModel.quitarCriterio(0)
        assertEquals(1, viewModel.estado.value.formulario!!.criterios.size)
        viewModel.cerrarFormulario()
        assertNull(viewModel.estado.value.formulario)
    }

    @Test
    fun validadorDeRubrica() {
        assertEquals("Ingresa el nombre de la rúbrica", ValidadorRubrica.validarTitulo(" "))
        assertNotNull(ValidadorRubrica.validarTitulo("ab"))
        assertEquals("Ingresa la materia", ValidadorRubrica.validarCategoria(""))
        assertNotNull(ValidadorRubrica.validarCategoria("ab"))
        assertEquals("Describe cada criterio", ValidadorRubrica.validarCriterio("", 50))
        assertEquals("Ingresa la ponderación de cada criterio", ValidadorRubrica.validarCriterio("Postura", null))
        assertNotNull(ValidadorRubrica.validarCriterio("Postura", 0))
        assertEquals("Agrega al menos un criterio", ValidadorRubrica.validarSuma(emptyList()))
        assertNull(ValidadorRubrica.validarSuma(listOf(30, 70)))
        assertEquals("RUB-GEN-7", RubricasViewModel.generarCodigo("123", 7))
    }
}
