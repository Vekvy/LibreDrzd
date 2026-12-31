package com.libred.data

import android.content.Context
import com.libred.data.network.AuthApi
import com.libred.data.network.DiaryApi
import com.libred.data.network.MailApi
import com.libred.data.network.createApiHttpClient
import com.libred.data.repository.AuthRepository
import com.libred.data.repository.DiaryRepository
import com.libred.data.repository.MailRepository
import com.libred.data.settings.SettingsRepository
import com.libred.data.storage.AttachmentStore
import com.libred.data.storage.EncryptedAuthStorage
import com.libred.data.storage.PersistentCookiesStorage

class AppContainer(context: Context) {
    val settingsRepository = SettingsRepository(context)

    private val authStorage = EncryptedAuthStorage(context)
    private val cookiesStorage = PersistentCookiesStorage()
    private val httpClient = createApiHttpClient(cookiesStorage)
    val attachmentStore = AttachmentStore(context)

    private val authApi = AuthApi(httpClient)
    private val diaryApi = DiaryApi(httpClient)
    private val mailApi = MailApi(httpClient)

    val authRepository = AuthRepository(authApi, diaryApi, authStorage, cookiesStorage)

    val diaryRepository = DiaryRepository(diaryApi, authRepository)
    val mailRepository = MailRepository(mailApi, authRepository)
}
