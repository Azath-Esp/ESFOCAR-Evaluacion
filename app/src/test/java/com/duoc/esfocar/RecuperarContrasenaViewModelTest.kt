package com.duoc.esfocar

import com.duoc.esfocar.data.UsuarioDaoEnMemoria
import com.duoc.esfocar.repository.UsuarioRepository
import com.duoc.esfocar.viewmodel.LoginViewModel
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

    private fun completar(vm: RecuperarContrasenaViewModel, correo: String, clave: String, confirmacion: String = clave) {
        vm.onCorreoChange(correo)
        vm.onNuevaContrasenaChange(clave)
        vm.onConfirmacionChange(confirmacion)
    }

    @Test
    fun cambiaLaContrasenaYSoloFuncionaLaNueva() = runBlocking {
        val recuperar = RecuperarContrasenaViewModel(repository)
        completar(recuperar, "instructor@esfocar.cl", "nueva2026")
        assertTrue(recuperar.botonHabilitado)
        assertTrue(recuperar.restablecer())

        val conAntigua = LoginViewModel(repository)
        conAntigua.onCorreoChange("instructor@esfocar.cl")
        conAntigua.onContrasenaChange("instructor123")
        assertNull(conAntigua.iniciarSesion())

        val conNueva = LoginViewModel(repository)
        conNueva.onCorreoChange("instructor@esfocar.cl")
        conNueva.onContrasenaChange("nueva2026")
        assertNotNull(conNueva.iniciarSesion())
    }

    @Test
    fun avisaSiElCorreoNoTieneCuenta() = runBlocking {
        val recuperar = RecuperarContrasenaViewModel(repository)
        completar(recuperar, "nadie@esfocar.cl", "nueva2026")
        assertFalse(recuperar.restablecer())
        assertEquals("No existe una cuenta con ese correo", recuperar.errorCuenta)
        recuperar.onCorreoChange("otro@esfocar.cl")
        assertNull(recuperar.errorCuenta)
    }

    @Test
    fun exigeQueLasContrasenasCoincidan() = runBlocking {
        val recuperar = RecuperarContrasenaViewModel(repository)
        completar(recuperar, "docente@esfocar.cl", "nueva2026", "otra2026")
        assertFalse(recuperar.botonHabilitado)
        assertFalse(recuperar.restablecer())
        assertEquals("Las contraseñas no coinciden", recuperar.errorConfirmacion)
    }

    @Test
    fun rechazaContrasenaDebilYCorreoInvalido() = runBlocking {
        val recuperar = RecuperarContrasenaViewModel(repository)
        completar(recuperar, "docente@gmail.com", "abcdef")
        assertNotNull(recuperar.errorCorreo)
        assertEquals("La contraseña debe incluir al menos un número", recuperar.errorContrasena)
        assertFalse(recuperar.restablecer())
        recuperar.onNuevaContrasenaChange("abc123")
        assertNotNull(recuperar.errorConfirmacion)
    }
}
