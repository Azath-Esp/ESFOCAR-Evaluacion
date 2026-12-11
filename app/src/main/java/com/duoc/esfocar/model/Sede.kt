package com.duoc.esfocar.model

enum class Sede(val nombre: String, val latitud: Double, val longitud: Double) {
    SANTIAGO("Santiago", -33.45, -70.66),
    VALPARAISO("Valparaíso", -33.05, -71.62),
    CONCEPCION("Concepción", -36.83, -73.05),
    TEMUCO("Temuco", -38.74, -72.60),
    ANTOFAGASTA("Antofagasta", -23.65, -70.40);

    companion object {
        fun desdeNombre(nombre: String): Sede {
            return entries.firstOrNull { it.nombre.equals(nombre.trim(), ignoreCase = true) } ?: SANTIAGO
        }

        fun existe(nombre: String): Boolean {
            return entries.any { it.nombre.equals(nombre.trim(), ignoreCase = true) }
        }
    }
}
