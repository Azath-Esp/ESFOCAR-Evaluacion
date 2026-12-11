package com.duoc.esfocar.model

sealed class Rol(val nombre: String) {

    open val puedeEvaluar: Boolean = true
    open val puedeEditarEvaluaciones: Boolean = true
    open val puedeEliminarEvaluaciones: Boolean = false
    open val puedeSubirDocumentos: Boolean = false
    open val puedeGestionarRubricas: Boolean = false
    open val veTodasLasEvaluaciones: Boolean = true

    abstract fun descripcion(): String

    data object Administrador : Rol("Administrador") {
        override val puedeEliminarEvaluaciones = true
        override val puedeSubirDocumentos = true
        override val puedeGestionarRubricas = true
        override fun descripcion() = "Administra las rúbricas y tiene acceso completo al sistema"
    }

    data object Docente : Rol("Docente") {
        override val puedeEliminarEvaluaciones = true
        override val puedeSubirDocumentos = true
        override fun descripcion() = "Evalúa aspirantes, corrige y elimina evaluaciones y sube documentos"
    }

    data object Instructor : Rol("Instructor") {
        override fun descripcion() = "Evalúa aspirantes en terreno y corrige la retroalimentación"
    }

    data object Estudiante : Rol("Estudiante") {
        override val puedeEvaluar = false
        override val puedeEditarEvaluaciones = false
        override val veTodasLasEvaluaciones = false
        override fun descripcion() = "Consulta sus notas y la retroalimentación recibida"
    }

    companion object {
        val todos: List<Rol> by lazy { listOf(Administrador, Docente, Instructor, Estudiante) }

        fun desdeNombre(nombre: String): Rol {
            return todos.firstOrNull { it.nombre.equals(nombre.trim(), ignoreCase = true) } ?: Docente
        }
    }
}
