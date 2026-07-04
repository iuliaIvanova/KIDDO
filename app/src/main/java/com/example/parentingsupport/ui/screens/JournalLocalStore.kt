package com.example.parentingsupport.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

private const val JournalPrefsName = "journal_local_store"
private const val JournalPrefsKeyPrefix = "journal_entries_"
private const val JournalDeletedKeyPrefix = "journal_deleted_entries_"

object JournalLocalStore {

    fun saveEntry(context: Context, userId: String, entry: Map<String, Any>) {
        val entries = loadRawEntries(context, userId)
            .filterNot { it.journalString("id") == entry.journalString("id") }
            .toMutableList()

        entries.add(entry)
        saveRawEntries(context, userId, entries)
    }

    fun loadEntries(context: Context, userId: String): List<Map<String, Any>> {
        return loadRawEntries(context, userId)
    }

    fun replaceEntries(context: Context, userId: String, entries: List<Map<String, Any>>) {
        saveRawEntries(context, userId, entries)
    }

    fun deleteEntry(context: Context, userId: String, entryId: String) {
        val entries = loadRawEntries(context, userId)
            .filterNot { it.journalString("id") == entryId }

        saveRawEntries(context, userId, entries)

        val preferences = context.getSharedPreferences(JournalPrefsName, Context.MODE_PRIVATE)
        val deletedIds = preferences
            .getStringSet(JournalDeletedKeyPrefix + userId, emptySet())
            .orEmpty()
            .toMutableSet()
        deletedIds.add(entryId)
        preferences.edit()
            .putStringSet(JournalDeletedKeyPrefix + userId, deletedIds)
            .apply()
    }

    fun deletedEntryIds(context: Context, userId: String): Set<String> {
        return context
            .getSharedPreferences(JournalPrefsName, Context.MODE_PRIVATE)
            .getStringSet(JournalDeletedKeyPrefix + userId, emptySet())
            .orEmpty()
            .toSet()
    }

    fun clearDeletedEntryIds(context: Context, userId: String) {
        context
            .getSharedPreferences(JournalPrefsName, Context.MODE_PRIVATE)
            .edit()
            .remove(JournalDeletedKeyPrefix + userId)
            .apply()
    }

    private fun loadRawEntries(context: Context, userId: String): List<Map<String, Any>> {
        val json = context
            .getSharedPreferences(JournalPrefsName, Context.MODE_PRIVATE)
            .getString(JournalPrefsKeyPrefix + userId, null)
            ?: return emptyList()

        return runCatching {
            val array = JSONArray(json)
            List(array.length()) { index ->
                array.getJSONObject(index).toMap()
            }
        }.getOrDefault(emptyList())
    }

    @SuppressLint("UseKtx")
    private fun saveRawEntries(
        context: Context,
        userId: String,
        entries: List<Map<String, Any>>
    ) {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(entry.toJsonObject())
        }

        context
            .getSharedPreferences(JournalPrefsName, Context.MODE_PRIVATE)
            .edit()
            .putString(JournalPrefsKeyPrefix + userId, array.toString())
            .apply()
    }

    private fun Map<String, Any>.toJsonObject(): JSONObject {
        val json = JSONObject()
        forEach { (key, value) ->
            json.put(key, value.toJsonValue())
        }
        return json
    }

    private fun Any.toJsonValue(): Any {
        return when (this) {
            is List<*> -> JSONArray().also { array ->
                forEach { item ->
                    if (item != null) {
                        array.put(item)
                    }
                }
            }
            else -> this
        }
    }

    private fun JSONObject.toMap(): Map<String, Any> {
        val map = mutableMapOf<String, Any>()
        keys().forEach { key ->
            map[key] = get(key).fromJsonValue()
        }
        return map
    }

    private fun Any.fromJsonValue(): Any {
        return when (this) {
            is JSONArray -> List(length()) { index -> get(index) }
            else -> this
        }
    }
}
