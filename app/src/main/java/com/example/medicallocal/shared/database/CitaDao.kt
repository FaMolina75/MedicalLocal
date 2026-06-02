package com.example.medicallocal.shared.database

import androidx.room.*
import com.example.medicallocal.shared.model.Cita
import kotlinx.coroutines.flow.Flow

@Dao
interface CitaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cita: Cita): Long

    @Update
    suspend fun update(cita: Cita)

    @Delete
    suspend fun delete(cita: Cita)

    @Query("SELECT * FROM citas ORDER BY fecha ASC, hora ASC")
    fun getAll(): Flow<List<Cita>>

    @Query("SELECT * FROM citas WHERE id = :id")
    suspend fun getById(id: Long): Cita?

    @Query("SELECT * FROM citas WHERE medicoId = :medicoId ORDER BY fecha ASC, hora ASC")
    fun getByMedicoId(medicoId: Long): Flow<List<Cita>>

    @Query("SELECT * FROM citas WHERE pacienteId = :pacienteId ORDER BY fecha ASC, hora ASC")
    fun getByPacienteId(pacienteId: Long): Flow<List<Cita>>

    @Query("SELECT * FROM citas WHERE fecha = :fecha")
    fun getByFecha(fecha: String): Flow<List<Cita>>

    @Query("SELECT * FROM citas WHERE estado = :estado")
    fun getByEstado(estado: String): Flow<List<Cita>>
}
