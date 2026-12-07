package com.libred.data.network

import com.libred.data.model.auth.DiaryPageContext

object DiaryPageParser {
    fun parse(html: String): DiaryPageContext =
        DiaryPageContext(
            schoolId =
                html.appContextInt("schoolId")
                    ?: error("Diary page does not contain schoolId"),
            yearId =
                html.appContextInt("yearId")
                    ?: error("Diary page does not contain yearId"),
        )

    private fun String.appContextInt(name: String): Int? =
        Regex("""appContext\.$name\s*=\s*(?:"(\d+)"|(\d+))""")
            .find(this)
            ?.let { match ->
                match.groupValues[1].ifEmpty { match.groupValues[2] }
            }?.toIntOrNull()
}
