package com.example.medicallocal.shared.repository

import com.example.medicallocal.shared.database.UsuarioDao
import com.example.medicallocal.shared.model.Usuario
import kotlinx.coroutines.flow.Flow

class UsuarioRepository(private val usuarioDao: UsuarioDao) {
    val allUsuarios: Flow<List<Usuario>> = usuarioDao.getAll()

    suspend fun insert(usuario: Usuario) = usuarioDao.insert(usuario)
    suspend fun update(usuario: Usuario) = usuarioDao.update(usuario)
    suspend fun delete(usuario: Usuario) = usuarioDao.delete(usuario)
    suspend fun getById(id: Long) = usuarioDao.getById(id)
    suspend fun getByCorreo(correo: String) = usuarioDao.getByCorreo(correo)
}
