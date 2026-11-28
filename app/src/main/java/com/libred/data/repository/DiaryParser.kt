package com.libred.data.repository

import com.libred.data.model.diary.DiaryWeek
import kotlinx.serialization.json.Json

object DiaryParser {
    private val json =
        Json {
            ignoreUnknownKeys = true
        }

    fun parse(response: String): DiaryWeek = json.decodeFromString<DiaryWeek>(response)
}
