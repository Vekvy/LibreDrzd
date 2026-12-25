package com.libred.data.repository

import com.libred.data.error.AppError
import com.libred.data.error.AppException

class SessionExpiredException : AppException(AppError.SESSION_EXPIRED)
