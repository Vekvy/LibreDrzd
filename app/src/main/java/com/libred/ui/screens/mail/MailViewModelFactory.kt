package com.libred.ui.screens.mail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.libred.data.repository.MailRepository
import com.libred.data.settings.SettingsRepository

class MailViewModelFactory(
    private val mailRepository: MailRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MailViewModel(mailRepository, settingsRepository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}",
        )
    }
}
