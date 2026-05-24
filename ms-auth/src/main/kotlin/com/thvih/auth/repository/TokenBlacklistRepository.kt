package com.thvih.auth.repository

import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Repository
import java.util.concurrent.TimeUnit

@Repository
class TokenBlacklistRepository(
    private val redisTemplate: StringRedisTemplate
) {

    private val PREFIX = "blacklist:"

    fun saveToken(token: String, expirationInMs: Long) {
        redisTemplate.opsForValue().set(
            PREFIX + token,
            "invalid",
            expirationInMs,
            TimeUnit.MILLISECONDS
        )
    }

    fun isTokenBlacklisted(token: String): Boolean {
        return redisTemplate.hasKey(PREFIX + token)
    }
}
