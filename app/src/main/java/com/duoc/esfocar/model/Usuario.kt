package com.duoc.esfocar.model

data class Usuario(
    val correo: String,
    val nombre: String,
    val cargo: String = "Docente",
    val sede: String = Sede.SANTIAGO.nombre
) {
    val rol: Rol
        get() = Rol.desdeNombre(cargo)
}
