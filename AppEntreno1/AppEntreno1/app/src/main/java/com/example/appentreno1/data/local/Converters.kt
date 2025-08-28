// app/src/main/java/com/example/appentreno1/data/local/Converters.kt
package com.example.appentreno1.data.local

import androidx.room.TypeConverter
import com.example.appentreno1.data.model.ActivityType
import com.google.common.reflect.TypeToken
import com.google.gson.Gson


/**
 * Clase con métodos @TypeConverter para que Room convierta
 * List<Int> <-> String (JSON) y List<String> <-> String (JSON).
 * No necesita anotarse con @ProvidedTypeConverter, porque
 * vamos a dejar que Room la instancie automáticamente.
 */
class Converters {

    private val intListType = object : TypeToken<List<Int>>() {}.type
    private val stringListType = object : TypeToken<List<String>>() {}.type

    @TypeConverter
    fun fromIntList(list: List<Int>?): String {
        if (list.isNullOrEmpty()) return "[]"
        return Gson().toJson(list, intListType)
    }

    @TypeConverter
    fun toIntList(json: String?): List<Int> {
        if (json.isNullOrEmpty()) return emptyList()
        return Gson().fromJson(json, intListType)
    }

    @TypeConverter
    fun fromStringList(list: List<String>?): String {
        if (list.isNullOrEmpty()) return "[]"
        return Gson().toJson(list, stringListType)
    }

    @TypeConverter
    fun toStringList(json: String?): List<String> {
        if (json.isNullOrEmpty()) return emptyList()
        return Gson().fromJson(json, stringListType)
    }

    @TypeConverter
    fun fromActivityType(value: ActivityType): String = value.name

    @TypeConverter
    fun toActivityType(value: String): ActivityType = ActivityType.valueOf(value)


}
