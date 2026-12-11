package com.duoc.esfocar

import com.duoc.esfocar.data.UsuarioDaoEnMemoria
import com.duoc.esfocar.model.Rol
import com.duoc.esfocar.model.Usuario
import com.duoc.esfocar.repository.UsuarioRepository
import com.duoc.esfocar.viewmodel.PerfilViewModel
import com.duoc.esfocar.viewmodel.ValidadorPerfil
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PerfilViewModelTest {

    private val repository = UsuarioRepository(UsuarioDaoEnMemoria())

    @Test
    fun cargaElPerfilDesdeLaBaseLocal() = runBlocking {
        val perfil = PerfilViewModel(repository)
        perfil.cargar("instructor@esfocar.cl")
        assertEquals("Instructor Demo", perfil.usuario!!.nombre)
        assertEquals(Rol.Instructor, perfil.rol)
        assertEquals("Santiago", perfil.sede)
    }

    @Test
    fun guardaNombreYSedeYQuedanPersistidos() = runBlocking {
        val perfil = PerfilViewModel(repository)
        perfil.cargar("docente@esfocar.cl")
        perfil.onNombreChange("María José Rivas")
        perfil.onSedeChange("Valparaíso")
        assertTrue(perfil.guardar())

        val otraSesion = PerfilViewModel(repository)
        otraSesion.cargar("docente@esfocar.cl")
        assertEquals("María José Rivas", otraSesion.usuario!!.nombre)
        assertEquals("Valparaíso", otraSesion.usuario!!.sede)
        assertEquals(Rol.Docente, otraSesion.rol)
    }

    @Test
    fun noGuardaSiElNombreTieneNumeros() = runBlocking {
        val perfil = PerfilViewModel(repository)
        perfil.cargar("docente@esfocar.cl")
        perfil.onNombreChange("R2D2")
        assertNotNull(perfil.errorNombre)
        assertFalse(perfil.guardar())
        assertEquals("Docente Demo", repository.obtenerUsuario("docente@esfocar.cl")!!.nombre)
    }

    @Test
    fun noGuardaSinUsuarioCargado() = runBlocking {
        assertFalse(PerfilViewModel(repository).guardar())
    }

    @Test
    fun empezarEdicionDescartaLoNoGuardado() {
        val perfil = PerfilViewModel(repository)
        perfil.mostrar(Usuario("x@esfocar.cl", "Ana Soto", "Instructor", "Temuco"))
        perfil.onNombreChange("1")
        perfil.empezarEdicion()
        assertEquals("Ana Soto", perfil.nombre)
        assertEquals("Temuco", perfil.sede)
        assertNull(perfil.errorNombre)
    }

    @Test
    fun validadorDePerfil() {
        assertNull(ValidadorPerfil.validarNombreCompleto("Ana Soto"))
        assertEquals("Ingresa tu nombre", ValidadorPerfil.validarNombreCompleto("  "))
        assertNotNull(ValidadorPerfil.validarNombreCompleto("A".repeat(61)))
        assertNull(ValidadorPerfil.validarSede("concepción"))
        assertEquals("Selecciona una sede", ValidadorPerfil.validarSede(""))
        assertEquals("La sede seleccionada no existe", ValidadorPerfil.validarSede("Marte"))
    }
}
