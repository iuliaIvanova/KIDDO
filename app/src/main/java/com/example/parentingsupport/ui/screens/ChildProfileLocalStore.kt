package com.example.parentingsupport.ui.screens

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONArray
import org.json.JSONObject

private const val ChildProfilePrefsName = "child_profile_local_store"
private const val ChildProfilePrefsKey = "primary_child_profile"

object ChildProfileLocalStore {

    fun save(
        context: Context,
        name: String,
        birthDate: String,
        age: Int,
        gender: String,
        description: String,
        imagePath: String?,
        preferences: List<String>,
        imageUrl: String? = null
    ) {
        val key = currentUserProfileKey() ?: return
        saveForKey(context, key, name, birthDate, age, gender, description, imagePath, preferences, imageUrl)
    }

    fun saveForCurrentUser(
        context: Context,
        name: String,
        birthDate: String,
        age: Int,
        gender: String,
        description: String,
        imagePath: String?,
        preferences: List<String>,
        imageUrl: String? = null
    ) {
        save(context, name, birthDate, age, gender, description, imagePath, preferences, imageUrl)
    }

    private fun saveForKey(
        context: Context,
        key: String,
        name: String,
        birthDate: String,
        age: Int,
        gender: String,
        description: String,
        imagePath: String?,
        preferences: List<String>,
        imageUrl: String?
    ) {
        val json = JSONObject().apply {
            put("name", name.trim())
            put("birthDate", birthDate)
            put("age", age)
            put("gender", gender)
            put("description", description)
            put("imagePath", imagePath.orEmpty())
            put("imageUrl", imageUrl.orEmpty())
            put("preferences", JSONArray(preferences))
            put("updatedAt", System.currentTimeMillis())
        }

        context
            .getSharedPreferences(ChildProfilePrefsName, Context.MODE_PRIVATE)
            .edit()
            .putString(key, json.toString())
            .apply()
    }

    fun load(context: Context): Map<String, Any>? {
        val key = currentUserProfileKey() ?: return null
        val raw = context
            .getSharedPreferences(ChildProfilePrefsName, Context.MODE_PRIVATE)
            .getString(key, null)

        if (raw != null) {
            return parseProfile(raw)
        }

        return legacyProfileForCurrentUser(context)?.also { legacy ->
            saveForCurrentUser(
                context = context,
                name = legacy.childStoreString("name"),
                birthDate = legacy.childStoreString("birthDate"),
                age = (legacy["age"] as? Number)?.toInt() ?: 0,
                gender = legacy.childStoreString("gender"),
                description = legacy.childStoreString("description"),
                imagePath = legacy.childStoreString("imagePath"),
                preferences = (legacy["preferences"] as? List<*>)
                    ?.filterIsInstance<String>()
                    .orEmpty(),
                imageUrl = legacy.childStoreString("imageUrl")
            )
            }
    }

    fun updateImageUrl(context: Context, imageUrl: String) {
        val key = currentUserProfileKey() ?: return
        val preferences = context.getSharedPreferences(ChildProfilePrefsName, Context.MODE_PRIVATE)
        val raw = preferences.getString(key, null) ?: return
        val updated = runCatching {
            JSONObject(raw).apply {
                put("imageUrl", imageUrl)
                put("updatedAt", System.currentTimeMillis())
            }.toString()
        }.getOrNull() ?: return
        preferences.edit().putString(key, updated).apply()
    }

    private fun currentUserProfileKey(): String? {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return null
        return "${ChildProfilePrefsKey}_$uid"
    }

    private fun legacyProfileForCurrentUser(context: Context): Map<String, Any>? {
        val email = FirebaseAuth.getInstance().currentUser?.email.orEmpty().lowercase()
        if (email != "ivanovaiulia062@gmail.com") return null

        val raw = context
            .getSharedPreferences(ChildProfilePrefsName, Context.MODE_PRIVATE)
            .getString(ChildProfilePrefsKey, null)
            ?: return null

        return parseProfile(raw)
    }

    private fun parseProfile(raw: String): Map<String, Any>? {
        return runCatching {
            val json = JSONObject(raw)
            buildMap {
                json.keys().forEach { key ->
                    put(key, json.get(key))
                }
            }
        }.getOrNull()
    }

    private fun Map<String, Any>.childStoreString(key: String): String {
        return this[key] as? String ?: ""
    }
}
