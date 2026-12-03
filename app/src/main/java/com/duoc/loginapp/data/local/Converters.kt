package com.duoc.loginapp.data.local

import androidx.room.TypeConverter
import com.duoc.loginapp.model.Rol

class Converters {
    @TypeConverter
    fun fromRol(rol: Rol): String = rol.name

    @TypeConverter
    fun toRol(valor: String): Rol = Rol.valueOf(valor)
}