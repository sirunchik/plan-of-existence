package com.poe.app.data.db

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.poe.app.data.model.Ingredient

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun stringListToJson(list: List<String>): String = gson.toJson(list)

    @TypeConverter
    fun jsonToStringList(json: String): List<String> =
        gson.fromJson(json, object : TypeToken<List<String>>() {}.type) ?: emptyList()

    @TypeConverter
    fun ingredientListToJson(list: List<Ingredient>): String = gson.toJson(list)

    @TypeConverter
    fun jsonToIngredientList(json: String): List<Ingredient> =
        gson.fromJson(json, object : TypeToken<List<Ingredient>>() {}.type) ?: emptyList()
}
