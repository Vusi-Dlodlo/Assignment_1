package com.apimanagement.utils

import java.util.UUID

object ApiKeyGenerator {

    fun generateApiKey(): String {
        return "ak_" + UUID.randomUUID().toString().replace("-", "")
    }

    fun generateSecretKey(): String {
        return "sk_" + UUID.randomUUID().toString().replace("-", "")
    }
}
