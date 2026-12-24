package com.islami.data.local

/** Small key-value store on this device (localStorage). */
interface LocalDataSource {
    suspend fun saveString(key: String, value: String)

    suspend fun getString(key: String, defaultValue: String = ""): String

    suspend fun delete(key: String)
}
