package com.example.cyberguard.utils

import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

class CryptoUtils {

    // Caesar Cipher
    fun caesarEncrypt(text: String, shift: Int): String {
        return text.map { char ->
            when {
                char in 'A'..'Z' -> ((char.code - 'A'.code + shift) % 26 + 'A'.code).toChar()
                char in 'a'..'z' -> ((char.code - 'a'.code + shift) % 26 + 'a'.code).toChar()
                else -> char
            }
        }.joinToString("")
    }

    fun caesarDecrypt(text: String, shift: Int): String {
        return caesarEncrypt(text, 26 - (shift % 26))
    }

    fun getCaesarProcess(text: String, shift: Int): String {
        return text.map { char ->
            when {
                char in 'A'..'Z' -> {
                    val originalPos = char.code - 'A'.code
                    val newPos = (originalPos + shift) % 26
                    "${char}($originalPos)+$shift=${newPos}→${('A'.code + newPos).toChar()}"
                }
                char in 'a'..'z' -> {
                    val originalPos = char.code - 'a'.code
                    val newPos = (originalPos + shift) % 26
                    "${char}($originalPos)+$shift=${newPos}→${('a'.code + newPos).toChar()}"
                }
                else -> char.toString()
            }
        }.joinToString(" ")
    }

    // Rail Fence Cipher
    fun railFenceEncrypt(text: String, rails: Int): String {
        if (rails <= 1) return text

        val fence = Array(rails) { StringBuilder() }
        var rail = 0
        var direction = 1

        for (char in text) {
            fence[rail].append(char)
            rail += direction
            if (rail == 0 || rail == rails - 1) direction = -direction
        }

        return fence.joinToString("")
    }

    fun railFenceDecrypt(cipher: String, rails: Int): String {
        if (rails <= 1) return cipher

        val fence = Array(rails) { CharArray(cipher.length) { ' ' } }
        val pos = IntArray(rails)

        // Mark positions
        var rail = 0
        var direction = 1
        for (i in cipher.indices) {
            pos[rail]++
            rail += direction
            if (rail == 0 || rail == rails - 1) direction = -direction
        }

        // Fill fence
        var index = 0
        for (i in 0 until rails) {
            for (j in 0 until pos[i]) {
                fence[i][j] = cipher[index++]
            }
        }

        // Read diagonally
        val result = StringBuilder()
        rail = 0
        direction = 1
        val counters = IntArray(rails)
        for (i in cipher.indices) {
            result.append(fence[rail][counters[rail]++])
            rail += direction
            if (rail == 0 || rail == rails - 1) direction = -direction
        }

        return result.toString()
    }

    // Columnar Transposition
    fun columnarEncrypt(text: String, key: String): String {
        val cols = key.length
        val rows = (text.length + cols - 1) / cols
        val grid = Array(rows) { CharArray(cols) { 'X' } }

        // Fill grid
        var index = 0
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                if (index < text.length) {
                    grid[i][j] = text[index++]
                }
            }
        }

        // Get column order
        val order = key.mapIndexed { i, c -> i to c }
            .sortedBy { it.second }
            .map { it.first }

        // Read columns
        val result = StringBuilder()
        for (col in order) {
            for (row in 0 until rows) {
                result.append(grid[row][col])
            }
        }

        return result.toString()
    }

    // AES Encryption (Simulated for educational purposes)
    fun aesEncrypt(text: String, key: String): String {
        try {
            val keyBytes = key.take(16).padEnd(16, ' ').toByteArray()
            val secretKey = SecretKeySpec(keyBytes, "AES")
            val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            val encrypted = cipher.doFinal(text.toByteArray())
            return encrypted.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            return "Encryption failed: ${e.message}"
        }
    }

    fun aesDecrypt(hex: String, key: String): String {
        try {
            val keyBytes = key.take(16).padEnd(16, ' ').toByteArray()
            val secretKey = SecretKeySpec(keyBytes, "AES")
            val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey)
            val encrypted = hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
            val decrypted = cipher.doFinal(encrypted)
            return String(decrypted)
        } catch (e: Exception) {
            return "Decryption failed: ${e.message}"
        }
    }

    // Hash Functions
    fun md5(input: String): String {
        val md = MessageDigest.getInstance("MD5")
        val digest = md.digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun sha1(input: String): String {
        val md = MessageDigest.getInstance("SHA-1")
        val digest = md.digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun sha256(input: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}