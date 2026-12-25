package com.libred.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.libred.data.AppContainer

class AppViewModel(application: Application) : AndroidViewModel(application) {
    val container = AppContainer(application)
}
