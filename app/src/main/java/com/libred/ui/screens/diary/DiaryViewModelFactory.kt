package com.libred.ui.screens.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.libred.data.repository.DiaryRepository
import com.libred.data.storage.AttachmentStore

class DiaryViewModelFactory(
    private val diaryRepository: DiaryRepository,
    private val attachmentStore: AttachmentStore,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DiaryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DiaryViewModel(diaryRepository, attachmentStore) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}",
        )
    }
}
