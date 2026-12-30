package com.libred.data.storage

interface AuthStorage {
    fun hasStoredAuth(): Boolean

    fun load(): StoredAuth?

    fun save(auth: StoredAuth)

    fun clear()
}
