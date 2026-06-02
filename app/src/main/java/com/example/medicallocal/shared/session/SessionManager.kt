package com.example.medicallocal.shared.session

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("medical_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_USUARIO_ID = "usuario_id"
        private const val KEY_NOMBRE = "nombre"
        private const val KEY_ROL = "rol"
        private const val KEY_FOTO_PATH = "foto_path"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
    }

    fun guardarSesion(usuarioId: Long, nombre: String, rol: String, fotoPath: String) {
        prefs.edit().apply {
            putLong(KEY_USUARIO_ID, usuarioId)
            putString(KEY_NOMBRE, nombre)
            putString(KEY_ROL, rol)
            putString(KEY_FOTO_PATH, fotoPath)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }

    fun cerrarSesion() {
        prefs.edit().clear().apply()
    }

    fun obtenerRol(): String? = prefs.getString(KEY_ROL, null)

    fun obtenerUsuarioId(): Long = prefs.getLong(KEY_USUARIO_ID, -1L)

    fun obtenerNombre(): String? = prefs.getString(KEY_NOMBRE, null)

    fun obtenerFotoPath(): String? = prefs.getString(KEY_FOTO_PATH, null)

    fun estaLogueado(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
}
