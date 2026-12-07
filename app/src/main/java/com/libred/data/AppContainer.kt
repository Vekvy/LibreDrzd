package com.libred.data

import com.libred.data.model.school.SchoolSelection
import com.libred.data.network.AuthApi
import com.libred.data.network.DiaryApi
import com.libred.data.network.createApiHttpClient
import com.libred.data.repository.AuthRepository
import com.libred.data.repository.DiaryRepository

class AppContainer(
    school: SchoolSelection = SchoolSelection.Placeholder,
) {
    private val httpClient = createApiHttpClient()

    private val authApi = AuthApi(httpClient)
    private val diaryApi = DiaryApi(httpClient)

    val authRepository = AuthRepository(authApi, diaryApi, school)

    val diaryRepository = DiaryRepository(diaryApi, authRepository)
}
