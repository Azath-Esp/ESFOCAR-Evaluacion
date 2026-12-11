package com.duoc.esfocar.repository

import com.duoc.esfocar.data.UsuarioDao
import com.duoc.esfocar.data.UsuarioEntity
import com.duoc.esfocar.model.Usuario

class UsuarioRepository(private val dao: UsuarioDao) {

    suspend fun existeCorreo(correo: String): Boolean {
        return dao.buscarPorCorreo(correo.trim()) != null
    }

    suspend fun registrarUsuario(usuario: Usuario, contrasena: String) {
        dao.insertar(UsuarioEntity.crear(usuario.correo, usuario.nombre, contrasena, usuario.cargo, usuario.sede))
    }

    suspend fun buscarUsuario(correo: String, contrasena: String): Usuario? {
        val encontrado = dao.buscarPorCorreo(correo.trim()) ?: return null
        if (!encontrado.contrasenaCorrecta(contrasena)) return null
        return aUsuario(encontrado)
    }

    suspend fun obtenerUsuario(correo: String): Usuario? {
        return dao.buscarPorCorreo(correo.trim())?.let(::aUsuario)
    }

    suspend fun actualizarPerfil(correo: String, nombre: String, sede: String): Boolean {
        val encontrado = dao.buscarPorCorreo(correo.trim()) ?: return false
        return dao.actualizar(encontrado.copy(nombre = nombre.trim(), sede = sede.trim())) > 0
    }

    suspend fun cambiarContrasena(correo: String, nuevaContrasena: String): Boolean {
        val encontrado = dao.buscarPorCorreo(correo.trim()) ?: return false
        return dao.actualizar(encontrado.conNuevaContrasena(nuevaContrasena)) > 0
    }

    private fun aUsuario(entidad: UsuarioEntity) = Usuario(
        correo = entidad.correo,
        nombre = entidad.nombre,
        cargo = entidad.cargo,
        sede = entidad.sede
    )
}
