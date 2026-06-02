package com.example.medicallocal.shared.database

import androidx.room.*
import com.example.medicallocal.shared.model.HistorialMedico
import kotlinx.coroutines.flow.Flow

@Dao
interface HistorialMedicoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(historial: HistorialMedico): Long

    @Update
    suspend fun update(historial: HistorialMedico)

    @Delete
    suspend fun delete(historial: HistorialMedico)

    @Query("SELECT * FROM historial_medico")
    fun getAll(): Flow<List<HistorialMedico>>

    @Query("SELECT * FROM historial_medico WHERE id = :id")
    suspend fun getById(id: Long): HistorialMedico?

    @Query("SELECT * FROM historial_medico WHERE citaId = :citaId LIMIT 1")
    suspend fun getByCitaId(citaId: Long): HistorialMedico?

    @Query("SELECT * FROM historial_medico WHERE pacienteId = :pacienteId ORDER BY fecha DESC")
    fun getByPacienteId(pacienteId: Long): Flow<List<HistorialMedico>>

    @Query("SELECT * FROM historial_medico WHERE medicoId = :medicoId ORDER BY fecha DESC")
    fun getByMedicoId(medicoId: Long): Flow<List<HistorialMedico>>
}
