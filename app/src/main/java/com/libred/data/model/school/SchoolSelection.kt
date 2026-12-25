package com.libred.data.model.school

import kotlinx.serialization.Serializable

@Serializable
data class SchoolSelection(
    val cid: Int,
    val sid: Int,
    val pid: Int,
    val cn: Int,
    val sft: Int,
    val scid: Int,
) {
    companion object {
        fun from(selected: Map<SchoolLevel, Int?>): SchoolSelection? {
            val cid = selected[SchoolLevel.COUNTRY] ?: return null
            val sid = selected[SchoolLevel.REGION] ?: return null
            val pid = selected[SchoolLevel.DISTRICT] ?: return null
            val cn = selected[SchoolLevel.CITY] ?: return null
            val sft = selected[SchoolLevel.INSTITUTION_TYPE] ?: return null
            val scid = selected[SchoolLevel.SCHOOL] ?: return null

            return SchoolSelection(
                cid = cid,
                sid = sid,
                pid = pid,
                cn = cn,
                sft = sft,
                scid = scid,
            )
        }
    }
}
