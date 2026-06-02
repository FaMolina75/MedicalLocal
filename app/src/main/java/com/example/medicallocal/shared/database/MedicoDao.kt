package com.example.medicallocal.shared.database

import androidx.room.*
import com.example.medicallocal.shared.model.Medico
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(medico: Medico): Long

    @Update
    suspend fun update(medico: Medico)

    @Delete
    suspend fun delete(medico: Medico)

    @Query("SELECT * FROM medicos")
    fun getAll(): Flow<List<Medico>>

    @Query("SELECT * FROM medicos WHERE id = :id")
    suspend fun getById(id: Long): Medico?

    @Query("SELECT * FROM medicos WHERE usuarioId = :usuarioId")
    suspend fun getByUsuarioId(usuarioId: Long): Medico?

    @Query("SELECT * FROM medicos WHERE estado = :estado")
    fun getByEstado(estado: String): Flow<List<Medico>>

    @Query("SELECT * FROM medicos WHERE especialidad = :especialidad")
    fun getByEspecialidad(especialidad: String): Flow<List<Medico>>
}
