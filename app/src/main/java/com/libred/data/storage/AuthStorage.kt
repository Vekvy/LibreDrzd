package com.libred.data.storage

interface AuthStorage {
    fun load(): StoredAuth?

    fun save(auth: StoredAuth)

    fun clear()
}
