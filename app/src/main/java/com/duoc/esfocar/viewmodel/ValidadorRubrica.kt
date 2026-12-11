package com.duoc.esfocar.viewmodel

import com.duoc.esfocar.ui.rubricas.RubricaItem

object ValidadorRubrica {

    const val LARGO_MINIMO = 3
    const val SUMA_PONDERACIONES = 100

    fun validarTitulo(titulo: String): String? {
        val texto = titulo.trim()
        return when {
            texto.isEmpty() -> "Ingresa el nombre de la rúbrica"
            texto.length < LARGO_MINIMO -> "El nombre debe tener al menos $LARGO_MINIMO caracteres"
            else -> null
        }
    }

    fun validarCategoria(categoria: String): String? {
        val texto = categoria.trim()
        return when {
            texto.isEmpty() -> "Ingresa la materia"
            texto.length < LARGO_MINIMO -> "La materia debe tener al menos $LARGO_MINIMO caracteres"
            else -> null
        }
    }

    fun validarCriterio(nombre: String, ponderacion: Int?): String? {
        return when {
            nombre.isBlank() -> "Describe cada criterio"
            ponderacion == null -> "Ingresa la ponderación de cada criterio"
            ponderacion !in 1..SUMA_PONDERACIONES -> "Cada ponderación debe estar entre 1 y $SUMA_PONDERACIONES"
            else -> null
        }
    }

    fun validarSuma(ponderaciones: List<Int>): String? {
        val suma = ponderaciones.sum()
        return when {
            ponderaciones.isEmpty() -> "Agrega al menos un criterio"
            suma != SUMA_PONDERACIONES -> "Las ponderaciones suman $suma% y deben sumar $SUMA_PONDERACIONES%"
            else -> null
        }
    }

    fun validar(rubrica: RubricaItem): String? {
        return validarTitulo(rubrica.titulo)
            ?: validarCategoria(rubrica.categoria)
            ?: rubrica.criterios.firstNotNullOfOrNull { validarCriterio(it.nombre, it.ponderacion) }
            ?: validarSuma(rubrica.criterios.map { it.ponderacion })
    }
}
