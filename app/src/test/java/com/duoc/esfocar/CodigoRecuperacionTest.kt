package com.duoc.esfocar

import com.duoc.esfocar.viewmodel.CodigoRecuperacion
import com.duoc.esfocar.viewmodel.ResultadoCodigo
import com.duoc.esfocar.viewmodel.ValidadorRecuperacion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CodigoRecuperacionTest {

    private fun codigo() = CodigoRecuperacion("docente@esfocar.cl", "482913", emitidoEn = 0L)

    @Test
    fun aceptaElCodigoCorrectoDentroDelPlazo() {
        assertEquals(ResultadoCodigo.Correcto, codigo().verificar("482913", ahora = 60_000L))
    }

    @Test
    fun cuentaLosIntentosFallidos() {
        val c = codigo()
        assertEquals(ResultadoCodigo.Incorrecto(2), c.verificar("111111", 0L))
        assertEquals(ResultadoCodigo.Incorrecto(1), c.verificar("222222", 0L))
        assertEquals(ResultadoCodigo.SinIntentos, c.verificar("333333", 0L))
        assertEquals(ResultadoCodigo.SinIntentos, c.verificar("482913", 0L))
        assertEquals(3, c.intentos)
    }

    @Test
    fun venceDespuesDeDiezMinutos() {
        assertEquals(ResultadoCodigo.Correcto, codigo().verificar("482913", CodigoRecuperacion.VIGENCIA_MS))
        assertEquals(ResultadoCodigo.Vencido, codigo().verificar("482913", CodigoRecuperacion.VIGENCIA_MS + 1))
    }

    @Test
    fun cadaResultadoTieneSuPropioMensaje() {
        assertNull(ResultadoCodigo.Correcto.mensaje())
        assertEquals("Código incorrecto. Te queda 1 intento", ResultadoCodigo.Incorrecto(1).mensaje())
        assertEquals("Código incorrecto. Te quedan 2 intentos", ResultadoCodigo.Incorrecto(2).mensaje())
        assertEquals("El código venció. Solicita uno nuevo", ResultadoCodigo.Vencido.mensaje())
    }

    @Test
    fun generaCodigosDeSeisDigitos() {
        repeat(50) {
            val nuevo = CodigoRecuperacion.nuevoCodigo()
            assertEquals(6, nuevo.length)
            assertTrue(nuevo.all { it.isDigit() })
        }
    }

    @Test
    fun validaElFormatoDelCodigo() {
        assertEquals("Ingresa el código que llegó en la notificación", ValidadorRecuperacion.validarCodigo(""))
        assertEquals("El código tiene 6 dígitos", ValidadorRecuperacion.validarCodigo("123"))
        assertNull(ValidadorRecuperacion.validarCodigo("123456"))
    }
}
