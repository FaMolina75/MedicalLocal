package com.example.medicallocal.shared.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.medicallocal.shared.model.*

@Database(
    entities = [
        Usuario::class,
        Medico::class,
        Paciente::class,
        Cita::class,
        SolicitudPostposicion::class,
        HistorialMedico::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MedicalDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun medicoDao(): MedicoDao
    abstract fun pacienteDao(): PacienteDao
    abstract fun citaDao(): CitaDao
    abstract fun solicitudPostposicionDao(): SolicitudPostposicionDao
    abstract fun historialMedicoDao(): HistorialMedicoDao

    companion object {
        @Volatile
        private var INSTANCE: MedicalDatabase? = null

        fun getDatabase(context: Context): MedicalDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MedicalDatabase::class.java,
                    "medical_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
