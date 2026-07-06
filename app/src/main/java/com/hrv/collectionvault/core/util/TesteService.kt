package com.hrv.collectionvault.core.util

import jakarta.inject.Inject

class TestService @Inject constructor() {
    fun message(): String = "Hilt funcionando"
}