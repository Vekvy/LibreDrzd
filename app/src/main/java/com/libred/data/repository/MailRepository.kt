package com.libred.data.repository

import com.libred.data.error.AppError
import com.libred.data.model.mail.MailRegistryResponse
import com.libred.data.network.MailApi
import kotlinx.coroutines.CancellationException

class MailRepository(
    private val mailApi: MailApi,
    private val authRepository: AuthRepository,
) {
    @Volatile
    private var mailboxSessionAt: String? = null

    suspend fun loadInbox(
        page: Int,
        pageSize: Int,
    ): MailRegistryResponse =
        authRepository.withAuthorizedSession(AppError.MAIL_LOAD_FAILED) { session ->
            if (mailboxSessionAt != session.at) {
                mailApi.openMailbox(session.at)
                mailboxSessionAt = session.at
            }

            try {
                mailApi.getInbox(
                    at = session.at,
                    page = page,
                    pageSize = pageSize,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (mailboxSessionAt == session.at) {
                    mailboxSessionAt = null
                }
                throw e
            }
        }
}
