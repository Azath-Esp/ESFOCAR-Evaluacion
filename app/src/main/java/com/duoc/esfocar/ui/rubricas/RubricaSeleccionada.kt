package com.duoc.esfocar.ui.rubricas

import com.google.gson.Gson

object RubricaSeleccionada {
    private val gson = Gson()

    fun aJson(rubrica: RubricaItem): String = gson.toJson(rubrica)

    fun desdeJson(json: String?): RubricaItem? {
        if (json.isNullOrBlank()) return null
        val rubrica = runCatching { gson.fromJson(json, RubricaItem::class.java) }.getOrNull() ?: return null
        @Suppress("SENSELESS_COMPARISON")
        val completa = rubrica.id != null && rubrica.titulo != null && rubrica.categoria != null &&
            rubrica.criterios != null && rubrica.criterios.isNotEmpty() &&
            rubrica.criterios.all { it.id != null && it.nombre != null }
        return if (completa) rubrica else null
    }

    fun resolver(json: String?, rubricaId: String?): RubricaItem {
        val locales = RubricasDemoData.obtenerRubricasBase()
        return desdeJson(json)
            ?: locales.find { it.id == rubricaId }
            ?: locales.first()
    }
}
