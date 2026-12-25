package com.libred.data.model.school

import androidx.annotation.StringRes
import com.libred.R

enum class SchoolLevel(
    val apiName: String,
    val optionsKey: String,
    @StringRes val labelRes: Int,
) {
    COUNTRY("cid", "countries", R.string.school_level_country),
    REGION("sid", "states", R.string.school_level_region),
    DISTRICT("pid", "provinces", R.string.school_level_district),
    CITY("cn", "cities", R.string.school_level_city),
    INSTITUTION_TYPE("sft", "funcs", R.string.school_level_institution_type),
    SCHOOL("scid", "schools", R.string.school_level_school),
    ;

    fun next(): SchoolLevel? = entries.getOrNull(ordinal + 1)
}
