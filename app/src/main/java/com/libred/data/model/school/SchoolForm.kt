package com.libred.data.model.school

data class SchoolForm(
    val cacheVer: String,
    val options: Map<SchoolLevel, List<SchoolOption>>,
    val selected: Map<SchoolLevel, Int?>,
)
