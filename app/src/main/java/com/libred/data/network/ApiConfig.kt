@file:Suppress("FunctionName")

package com.libred.data.network

object ApiConfig {
    const val BASE_URL = "http://drzd.ru"
    const val BASE_API_URL = "$BASE_URL/webapi"
    const val LOGIN_DATA_URL = "$BASE_API_URL/logindata/"
    const val PREPARE_LOGIN_FORM_URL = "$BASE_API_URL/prepareloginform/"
    const val LOGIN_FORM_URL = "$BASE_API_URL/loginform/"
    const val GET_AUTH_DATA_URL = "$BASE_API_URL/auth/getdata/"
    const val LOGIN_URL = "$BASE_API_URL/login/"
    const val MAIN_PAGE_URL = "$BASE_URL/angular/school/main/"
    const val DIARY_PAGE_URL = "$BASE_URL/angular/school/studentdiary/"
    const val DIARY_INIT_URL = "$BASE_API_URL/student/diary/init/"
    const val GET_DIARY_URL = "$BASE_API_URL/student/diary/"
    const val DIARY_PAST_MANDATORY_URL = "$BASE_API_URL/student/diary/pastMandatory/"
    const val DIARY_GET_ATTACHMENTS = "$BASE_API_URL/student/diary/get-attachments/"

    fun DIARY_GET_ASSIGNS(assignmentId: Int) = "$BASE_API_URL/student/diary/assigns/$assignmentId/"

    fun DIARY_DOWNLOAD_ATTACHMENT(attachmentId: Int) = "$BASE_API_URL/attachments/$attachmentId/"

    const val MAILBOX_PAGE_URL = "$BASE_URL/app/popup/mail/mailbox/"
}
