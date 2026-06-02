package com.example.medicallocal.shared.database

import androidx.room.*
import com.example.medicallocal.shared.model.SolicitudPostposicion
import kotlinx.coroutines.flow.Flow

@Dao
interface SolicitudPostposicionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(solicitud: SolicitudPostposicion): Long

    @Update
    suspend fun update(solicitud: SolicitudPostposicion)

    @Delete
    suspend fun delete(solicitud: SolicitudPostposicion)

    @Query("SELECT * FROM solicitudes_postposicion")
    fun getAll(): Flow<List<SolicitudPostposicion>>

    @Query("SELECT * FROM solicitudes_postposicion WHERE id = :id")
    suspend fun getById(id: Long): SolicitudPostposicion?

    @Query("SELECT * FROM solicitudes_postposicion WHERE citaId = :citaId")
    fun getByCitaId(citaId: Long): Flow<List<SolicitudPostposicion>>

    @Query("SELECT * FROM solicitudes_postposicion WHERE medicoId = :medicoId AND estado = 'PENDIENTE'")
    fun getPendientesByMedico(medicoId: Long): Flow<List<SolicitudPostposicion>>
}
