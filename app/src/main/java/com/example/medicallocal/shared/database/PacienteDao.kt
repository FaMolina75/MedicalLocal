package com.example.medicallocal.shared.database

import androidx.room.*
import com.example.medicallocal.shared.model.Paciente
import kotlinx.coroutines.flow.Flow

@Dao
interface PacienteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(paciente: Paciente): Long

    @Update
    suspend fun update(paciente: Paciente)

    @Delete
    suspend fun delete(paciente: Paciente)

    @Query("SELECT * FROM pacientes")
    fun getAll(): Flow<List<Paciente>>

    @Query("SELECT * FROM pacientes WHERE id = :id")
    suspend fun getById(id: Long): Paciente?

    @Query("SELECT * FROM pacientes WHERE usuarioId = :usuarioId")
    suspend fun getByUsuarioId(usuarioId: Long): Paciente?
}
