package com.duoc.esfocar.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey
    val correo: String,
    val nombre: String,
    val cargo: String = "Docente",
    val hashContrasena: String,
    val sal: String,
    // Mismo valor por defecto que MIGRACION_5_6, para que una instalación nueva y una actualizada tengan igual tabla
    @ColumnInfo(defaultValue = "Santiago")
    val sede: String = "Santiago"
) {
    fun conNuevaContrasena(contrasena: String): UsuarioEntity {
        val nuevaSal = CifradoContrasena.generarSal()
        return copy(hashContrasena = CifradoContrasena.cifrar(contrasena, nuevaSal), sal = nuevaSal)
    }

    fun contrasenaCorrecta(contrasena: String): Boolean {
        return CifradoContrasena.cifrar(contrasena, sal) == hashContrasena
    }

    companion object {
        fun crear(
            correo: String,
            nombre: String,
            contrasena: String,
            cargo: String = "Docente",
            sede: String = "Santiago"
        ): UsuarioEntity {
            val sal = CifradoContrasena.generarSal()
            return UsuarioEntity(
                correo = correo.trim().lowercase(),
                nombre = nombre.trim(),
                cargo = cargo.trim(),
                hashContrasena = CifradoContrasena.cifrar(contrasena, sal),
                sal = sal,
                sede = sede.trim()
            )
        }
    }
}
