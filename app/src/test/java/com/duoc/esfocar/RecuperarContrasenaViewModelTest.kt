package com.duoc.esfocar

import com.duoc.esfocar.data.UsuarioDaoEnMemoria
import com.duoc.esfocar.repository.UsuarioRepository
import com.duoc.esfocar.viewmodel.CodigoRecuperacion
import com.duoc.esfocar.viewmodel.LoginViewModel
import com.duoc.esfocar.viewmodel.PasoRecuperacion
import com.duoc.esfocar.viewmodel.RecuperarContrasenaViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecuperarContrasenaViewModelTest {

    private val repository = UsuarioRepository(UsuarioDaoEnMemoria())
    private var ahora = 1_000_000L

    private fun nuevoViewModel() = RecuperarContrasenaViewModel(
        repository = repository,
        reloj = { ahora },
        generarCodigo = { "123456" }
    )

    private fun completar(vm: RecuperarContrasenaViewModel, codigo: String, clave: String, confirmacion: String = clave) {
        vm.onCodigoChange(codigo)
        vm.onNuevaContrasenaChange(clave)
        vm.onConfirmacionChange(confirmacion)
    }

    private fun puedeEntrar(correo: String, clave: String): Boolean = runBlocking {
        val login = LoginViewModel(repository)
        login.onCorreoChange(correo)
        login.onContrasenaChange(clave)
        login.iniciarSesion() != null
    }

    @Test
    fun conElCodigoCorrectoCambiaLaContrasenaYSoloFuncionaLaNueva() = runBlocking {
        val recuperar = nuevoViewModel()
        recuperar.onCorreoChange("instructor@esfocar.cl")
        assertEquals("123456", recuperar.solicitarCodigo())
        assertEquals(PasoRecuperacion.CODIGO, recuperar.paso)

        completar(recuperar, "123456", "nueva2026")
        assertTrue(recuperar.botonHabilitado)
        assertTrue(recuperar.restablecer())

        assertFalse(puedeEntrar("instructor@esfocar.cl", "instructor123"))
        assertTrue(puedeEntrar("instructor@esfocar.cl", "nueva2026"))
    }

    @Test
    fun conUnCodigoEquivocadoNoCambiaNadaYAvisaLosIntentos() = runBlocking {
        val recuperar = nuevoViewModel()
        recuperar.onCorreoChange("docente@esfocar.cl")
        recuperar.solicitarCodigo()

        completar(recuperar, "999999", "nueva2026")
        assertFalse(recuperar.restablecer())
        assertEquals("Código incorrecto. Te quedan 2 intentos", recuperar.errorCodigo)
        assertTrue(puedeEntrar("docente@esfocar.cl", "docente123"))
    }

    @Test
    fun despuesDeTresErroresElCodigoCorrectoYaNoSirve() = runBlocking {
        val recuperar = nuevoViewModel()
        recuperar.onCorreoChange("docente@esfocar.cl")
        recuperar.solicitarCodigo()

        repeat(3) {
            completar(recuperar, "000000", "nueva2026")
            recuperar.restablecer()
        }
        completar(recuperar, "123456", "nueva2026")
        assertFalse(recuperar.restablecer())
        assertEquals("Se acabaron los intentos. Solicita un código nuevo", recuperar.errorCodigo)

        recuperar.solicitarCodigo()
        completar(recuperar, "123456", "nueva2026")
        assertTrue(recuperar.restablecer())
    }

    @Test
    fun elCodigoVenceALosDiezMinutos() = runBlocking {
        val recuperar = nuevoViewModel()
        recuperar.onCorreoChange("docente@esfocar.cl")
        recuperar.solicitarCodigo()

        ahora += CodigoRecuperacion.VIGENCIA_MS + 1
        completar(recuperar, "123456", "nueva2026")
        assertFalse(recuperar.restablecer())
        assertEquals("El código venció. Solicita uno nuevo", recuperar.errorCodigo)
    }

    @Test
    fun noEnviaCodigoSiElCorreoNoTieneCuenta() = runBlocking {
        val recuperar = nuevoViewModel()
        recuperar.onCorreoChange("nadie@esfocar.cl")
        assertNull(recuperar.solicitarCodigo())
        assertEquals("No existe una cuenta con ese correo", recuperar.errorCuenta)
        assertEquals(PasoRecuperacion.CORREO, recuperar.paso)
        recuperar.onCorreoChange("otro@esfocar.cl")
        assertNull(recuperar.errorCuenta)
    }

    @Test
    fun sinPedirCodigoNoSePuedeCambiarLaContrasena() = runBlocking {
        val recuperar = nuevoViewModel()
        recuperar.onCorreoChange("docente@esfocar.cl")
        completar(recuperar, "123456", "nueva2026")
        assertFalse(recuperar.botonHabilitado)
        assertFalse(recuperar.restablecer())
        assertTrue(puedeEntrar("docente@esfocar.cl", "docente123"))
    }

    @Test
    fun exigeQueLasContrasenasCoincidan() = runBlocking {
        val recuperar = nuevoViewModel()
        recuperar.onCorreoChange("docente@esfocar.cl")
        recuperar.solicitarCodigo()
        completar(recuperar, "123456", "nueva2026", "otra2026")
        assertFalse(recuperar.botonHabilitado)
        assertFalse(recuperar.restablecer())
        assertEquals("Las contraseñas no coinciden", recuperar.errorConfirmacion)
    }

    @Test
    fun rechazaContrasenaDebilYCorreoInvalido() = runBlocking {
        val recuperar = nuevoViewModel()
        recuperar.onCorreoChange("docente@gmail.com")
        assertNotNull(recuperar.errorCorreo)
        assertFalse(recuperar.botonEnviarHabilitado)
        assertNull(recuperar.solicitarCodigo())

        recuperar.onCorreoChange("docente@esfocar.cl")
        recuperar.solicitarCodigo()
        completar(recuperar, "123456", "abcdef")
        assertEquals("La contraseña debe incluir al menos un número", recuperar.errorContrasena)
        assertFalse(recuperar.restablecer())
    }

    @Test
    fun elCampoDelCodigoSoloAceptaSeisDigitos() {
        val recuperar = nuevoViewModel()
        recuperar.onCodigoChange("12a34-5678")
        assertEquals("123456", recuperar.codigo)
    }

    @Test
    fun usarOtroCorreoVuelveAlPrimerPaso() = runBlocking {
        val recuperar = nuevoViewModel()
        recuperar.onCorreoChange("docente@esfocar.cl")
        recuperar.solicitarCodigo()
        recuperar.usarOtroCorreo()
        assertEquals(PasoRecuperacion.CORREO, recuperar.paso)
        completar(recuperar, "123456", "nueva2026")
        assertFalse(recuperar.restablecer())
    }
}
