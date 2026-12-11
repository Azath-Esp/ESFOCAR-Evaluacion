package com.duoc.esfocar.model

data class DiaPronostico(
    val fecha: String,
    val descripcion: String,
    val maxima: Double,
    val minima: Double,
    val probabilidadLluvia: Int
)

data class Clima(
    val sede: String,
    val temperatura: Double,
    val humedad: Int,
    val viento: Double,
    val descripcion: String,
    val dias: List<DiaPronostico>
) {
    val recomendacion: String
        get() = RecomendacionTerreno.para(this)
}

object RecomendacionTerreno {

    const val LLUVIA_ALTA = 60
    const val VIENTO_FUERTE = 40.0
    const val CALOR_EXTREMO = 30.0
    const val FRIO_EXTREMO = 3.0

    fun para(clima: Clima): String {
        val lluviaHoy = clima.dias.firstOrNull()?.probabilidadLluvia ?: 0
        return when {
            lluviaHoy >= LLUVIA_ALTA -> "Alta probabilidad de lluvia: preferir evaluaciones bajo techo"
            clima.viento >= VIENTO_FUERTE -> "Viento fuerte: extremar precauciones en ejercicios de tiro"
            clima.temperatura >= CALOR_EXTREMO -> "Calor intenso: programar pausas de hidratación"
            clima.temperatura <= FRIO_EXTREMO -> "Frío intenso: considerar calentamiento previo"
            else -> "Condiciones aptas para evaluar en terreno"
        }
    }

    fun describirCodigo(codigo: Int): String = when (codigo) {
        0 -> "Despejado"
        1, 2 -> "Parcialmente nublado"
        3 -> "Nublado"
        45, 48 -> "Neblina"
        in 51..57 -> "Llovizna"
        in 61..67, in 80..82 -> "Lluvia"
        in 71..77, 85, 86 -> "Nieve"
        in 95..99 -> "Tormenta"
        else -> "Sin información"
    }
}
