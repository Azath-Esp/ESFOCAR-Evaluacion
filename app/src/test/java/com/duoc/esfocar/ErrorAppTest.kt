package com.duoc.esfocar

import com.duoc.esfocar.data.api.ErrorApp
import com.duoc.esfocar.data.api.conErroresApp
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

class ErrorAppTest {

    @Test
    fun unaFallaDeRedSeConvierteEnSinConexion() {
        val error = ErrorApp.desde(IOException("timeout"))
        assertTrue(error is ErrorApp.SinConexion)
        assertEquals("Sin conexión con el servidor", error.paraUsuario("el servidor"))
    }

    @Test
    fun unCodigo404SeConvierteEnNoEncontradoConElDetalleDelServidor() {
        val error = ErrorApp.desde(errorHttp(404, "{\"error\":\"Rúbrica 9 no encontrada\"}"))
        assertTrue(error is ErrorApp.NoEncontrado)
        assertEquals("Rúbrica 9 no encontrada", error.paraUsuario("El servidor"))
    }

    @Test
    fun otrosCodigosSonErrorDelServidorConSuCodigo() {
        val error = ErrorApp.desde(errorHttp(503, "sin json"))
        assertTrue(error is ErrorApp.ErrorServidor)
        assertEquals(503, (error as ErrorApp.ErrorServidor).codigo)
        assertEquals("El servidor respondió con error 503", error.paraUsuario("El servidor"))
    }

    @Test
    fun cadaTipoDeErrorTieneSuPropioMensaje() {
        val errores: List<ErrorApp> = listOf(
            ErrorApp.SinConexion(),
            ErrorApp.NoEncontrado(),
            ErrorApp.ErrorServidor(500)
        )
        val mensajes = errores.map { it.paraUsuario("el microservicio") }
        assertEquals(
            listOf(
                "Sin conexión con el microservicio",
                "El registro ya no existe en el microservicio",
                "el microservicio respondió con error 500"
            ),
            mensajes
        )
    }

    @Test
    fun unErrorAppNoSeVuelveAEnvolver() {
        val original = ErrorApp.SinConexion()
        assertSame(original, ErrorApp.desde(original))
    }

    @Test
    fun conErroresAppDevuelveElResultadoSiNoHayFalla() = runBlocking {
        assertEquals(42, conErroresApp { 42 })
    }

    @Test
    fun conErroresAppTraduceLasExcepcionesDeRetrofit() = runBlocking {
        try {
            conErroresApp<Unit> { throw errorHttp(500) }
            fail("Debía lanzar ErrorApp")
        } catch (e: ErrorApp.ErrorServidor) {
            assertEquals("Mensaje del servidor", e.detalle)
        }
    }
}
