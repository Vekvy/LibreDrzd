package com.libred.data.model.school

data class SchoolSelection(
    val cid: Int,
    val sid: Int,
    val pid: Int,
    val cn: Int,
    val sft: Int,
    val scid: Int,
) {
    companion object {
        val Placeholder =
            SchoolSelection(
                cid = 0,
                sid = 0,
                pid = 0,
                cn = 0,
                sft = 0,
                scid = 0,
            )
    }
}
