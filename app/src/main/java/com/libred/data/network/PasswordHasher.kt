package com.libred.data.network

import java.security.MessageDigest
import java.util.Locale

data class PasswordHashes(
    val passHash: String,
    val pw: String,
    val pw2: String,
)

object PasswordHasher {
    fun passHash(password: String): String = md5(password)

    fun hash(
        password: String,
        salt: String,
    ): PasswordHashes = fromPassHash(passHash(password), password.length, salt)

    fun fromPassHash(
        passHash: String,
        passwordLength: Int,
        salt: String,
    ): PasswordHashes {
        val passwordHash = md5(salt + passHash)
        val truncatedPasswordHash = passwordHash.take(passwordLength)

        return PasswordHashes(
            passHash = passHash,
            pw = truncatedPasswordHash,
            pw2 = passwordHash,
        )
    }

    private fun md5(text: String): String {
        val bytes =
            text
                .map { char ->
                    customCharCode(char)
                }.toByteArray()

        val digest = MessageDigest.getInstance("MD5").digest(bytes)

        return digest.joinToString("") {
            "%02x".format(Locale.ROOT, it.toInt() and 0xff)
        }
    }

    private fun customCharCode(char: Char): Byte {
        val value =
            when (val code = char.code) {
                in 0..255 -> code
                in 1040..1103 -> code - 848
                1025 -> 168
                1105 -> 184
                8470 -> 185
                else -> 0
            }

        return value.toByte()
    }
}
