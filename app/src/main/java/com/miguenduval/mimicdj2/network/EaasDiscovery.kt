package com.miguenduval.mimicdj2.network

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.SecureRandom

/**
 * Minimal EAAS discovery codec used by Engine OS Remote Library.
 *
 * Wire format is based on the public go-stagelinq EAAS implementation:
 * request:  "EAAS" + 0x01 0x00
 * response: "EAAS" + 0x01 0x01 + token(16) +
 *           UTF-16BE hostname + UTF-8 grpc URL + UTF-16BE version +
 *           0x01 + UTF-16BE extra
 */
object EaasDiscovery {
    const val PORT = 11224
    // Preserve the wire identity of the restored Build 452 independently of APK versions.
    const val COMPATIBILITY_VERSION = "1.0.0-debug-t32"

    private val MAGIC = byteArrayOf(
        'E'.code.toByte(),
        'A'.code.toByte(),
        'A'.code.toByte(),
        'S'.code.toByte()
    )

    private val REQUEST = MAGIC + byteArrayOf(0x01, 0x00)
    private val RESPONSE_PREFIX = MAGIC + byteArrayOf(0x01, 0x01)

    private val secureRandom = SecureRandom()

    fun isDiscoveryRequest(data: ByteArray, length: Int = data.size): Boolean {
        if (length < REQUEST.size) return false
        for (i in REQUEST.indices) {
            if (data[i] != REQUEST[i]) return false
        }
        return true
    }

    fun newToken(): ByteArray = ByteArray(16).also(secureRandom::nextBytes)

    fun tokenToHex(token: ByteArray): String =
        token.joinToString(separator = "") { "%02x".format(it) }

    fun tokenFromHex(value: String): ByteArray? {
        if (value.length != 32 || value.any { it !in "0123456789abcdefABCDEF" }) {
            return null
        }
        return runCatching {
            ByteArray(16) { index ->
                value.substring(index * 2, index * 2 + 2).toInt(16).toByte()
            }
        }.getOrNull()
    }

    fun buildResponse(
        token: ByteArray,
        hostname: String,
        grpcHost: String,
        grpcPort: Int,
        softwareVersion: String = COMPATIBILITY_VERSION,
        extra: String = "_"
    ): ByteArray {
        require(token.size == 16) { "EAAS token must contain exactly 16 bytes" }

        val output = ByteArrayOutputStream(128)
        output.write(RESPONSE_PREFIX)
        output.write(token)
        writeNetworkString(output, hostname, Charsets.UTF_16BE)
        writeNetworkString(output, "grpc://$grpcHost:$grpcPort", Charsets.UTF_8)
        writeNetworkString(output, softwareVersion, Charsets.UTF_16BE)
        output.write(0x01)
        writeNetworkString(output, extra, Charsets.UTF_16BE)
        return output.toByteArray()
    }

    private fun writeNetworkString(
        output: ByteArrayOutputStream,
        value: String,
        charset: java.nio.charset.Charset
    ) {
        val encoded = value.toByteArray(charset)
        val length = ByteBuffer.allocate(4)
            .order(ByteOrder.BIG_ENDIAN)
            .putInt(encoded.size)
            .array()
        output.write(length)
        output.write(encoded)
    }
}
