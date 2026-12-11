package com.duoc.esfocar

import com.duoc.esfocar.model.Rol
import com.duoc.esfocar.model.Usuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RolTest {

    @Test
    fun existenCuatroRolesConPermisosDistintos() {
        assertEquals(4, Rol.todos.size)
        val permisos = Rol.todos.map {
            listOf(it.puedeEvaluar, it.puedeEditarEvaluaciones, it.puedeEliminarEvaluaciones,
                it.puedeSubirDocumentos, it.puedeGestionarRubricas, it.veTodasLasEvaluaciones)
        }
        assertEquals(4, permisos.distinct().size)
    }

    @Test
    fun soloElAdministradorGestionaRubricas() {
        assertTrue(Rol.Administrador.puedeGestionarRubricas)
        assertFalse(Rol.Docente.puedeGestionarRubricas)
        assertFalse(Rol.Instructor.puedeGestionarRubricas)
        assertFalse(Rol.Estudiante.puedeGestionarRubricas)
    }

    @Test
    fun elInstructorEvaluaPeroNoEliminaNiSubeDocumentos() {
        assertTrue(Rol.Instructor.puedeEvaluar)
        assertTrue(Rol.Instructor.puedeEditarEvaluaciones)
        assertFalse(Rol.Instructor.puedeEliminarEvaluaciones)
        assertFalse(Rol.Instructor.puedeSubirDocumentos)
    }

    @Test
    fun elEstudianteSoloVeSusNotas() {
        assertFalse(Rol.Estudiante.puedeEvaluar)
        assertFalse(Rol.Estudiante.puedeEditarEvaluaciones)
        assertFalse(Rol.Estudiante.veTodasLasEvaluaciones)
    }

    @Test
    fun cadaRolDescribeSusFuncionesDeFormaDistinta() {
        val descripciones = Rol.todos.map { it.descripcion() }
        assertEquals(4, descripciones.distinct().size)
        assertNotEquals(Rol.Docente.descripcion(), Rol.Instructor.descripcion())
    }

    @Test
    fun convierteElCargoGuardadoEnSuRol() {
        assertEquals(Rol.Administrador, Rol.desdeNombre(" administrador "))
        assertEquals(Rol.Estudiante, Usuario("a@esfocar.cl", "Ana", "Estudiante").rol)
        assertEquals(Rol.Docente, Rol.desdeNombre("Desconocido"))
    }
}
