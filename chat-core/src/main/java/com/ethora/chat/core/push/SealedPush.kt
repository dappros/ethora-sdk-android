package com.ethora.chat.core.push

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import org.bouncycastle.crypto.digests.Blake2bDigest
import org.bouncycastle.crypto.engines.Salsa20Engine
import org.bouncycastle.crypto.engines.XSalsa20Engine
import org.bouncycastle.crypto.macs.Poly1305
import org.bouncycastle.crypto.params.KeyParameter
import org.bouncycastle.crypto.params.ParametersWithIV
import org.bouncycastle.crypto.params.X25519PrivateKeyParameters
import org.bouncycastle.crypto.params.X25519PublicKeyParameters
import org.bouncycastle.util.Pack
import org.bouncycastle.util.encoders.Base64
import java.security.MessageDigest

/**
 * libsodium's sealed box (`crypto_box_seal_open`): ephemeral public key (32) || Poly1305 tag (16)
 * || XSalsa20 ciphertext, keyed by HSalsa20 over the X25519 shared secret, nonce =
 * BLAKE2b-192(epk || recipient pk). The push service seals every chat push for a device that
 * registered a key (RN `push/sealedBox.ts`).
 */
object SealedBox {
    const val KEY_BYTES = 32
    private const val TAG_BYTES = 16
    private const val NONCE_BYTES = 24
    const val OVERHEAD_BYTES = KEY_BYTES + TAG_BYTES
    private val SIGMA = "expand 32-byte k".toByteArray(Charsets.US_ASCII)

    fun publicKeyOf(secretKey: ByteArray): ByteArray =
        X25519PrivateKeyParameters(secretKey, 0).generatePublicKey().encoded

    /** The id the service derives: the first 16 hex characters of SHA-256 over the raw public key. */
    fun keyId(publicKey: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(publicKey).joinToString("") { "%02x".format(it) }.take(16)

    /** The plaintext, or null for anything that does not open (another key, a damaged or short box). */
    fun open(sealed: ByteArray, publicKey: ByteArray, secretKey: ByteArray): ByteArray? {
        if (sealed.size < OVERHEAD_BYTES || publicKey.size != KEY_BYTES || secretKey.size != KEY_BYTES) return null
        return try {
            val ephemeral = sealed.copyOfRange(0, KEY_BYTES)
            val tag = sealed.copyOfRange(KEY_BYTES, OVERHEAD_BYTES)
            val cipherText = sealed.copyOfRange(OVERHEAD_BYTES, sealed.size)

            val shared = ByteArray(KEY_BYTES)
            X25519PrivateKeyParameters(secretKey, 0).generateSecret(X25519PublicKeyParameters(ephemeral, 0), shared, 0)
            val key = hsalsa20(shared)
            shared.fill(0)

            val nonce = ByteArray(NONCE_BYTES)
            Blake2bDigest(NONCE_BYTES * 8).apply {
                update(ephemeral, 0, ephemeral.size)
                update(publicKey, 0, publicKey.size)
                doFinal(nonce, 0)
            }

            val stream = XSalsa20Engine().apply { init(false, ParametersWithIV(KeyParameter(key), nonce)) }
            key.fill(0)
            // The first 32 bytes of the key stream are the one-time Poly1305 key.
            val macKey = ByteArray(32)
            stream.processBytes(macKey, 0, macKey.size, macKey, 0)
            val expected = ByteArray(TAG_BYTES)
            Poly1305().apply {
                init(KeyParameter(macKey))
                update(cipherText, 0, cipherText.size)
                doFinal(expected, 0)
            }
            if (!MessageDigest.isEqual(expected, tag)) return null
            ByteArray(cipherText.size).also { stream.processBytes(cipherText, 0, cipherText.size, it, 0) }
        } catch (_: Exception) {
            null
        }
    }

    /** HSalsa20 with a zero input block: the Salsa20 core without its final addition. */
    private fun hsalsa20(key: ByteArray): ByteArray {
        val sigma = IntArray(4) { Pack.littleEndianToInt(SIGMA, it * 4) }
        val k = IntArray(8) { Pack.littleEndianToInt(key, it * 4) }
        val input = intArrayOf(
            sigma[0], k[0], k[1], k[2], k[3], sigma[1], 0, 0, 0, 0, sigma[2], k[4], k[5], k[6], k[7], sigma[3]
        )
        val core = IntArray(16)
        Salsa20Engine.salsaCore(20, input, core)
        val out = ByteArray(KEY_BYTES)
        intArrayOf(0, 5, 10, 15, 6, 7, 8, 9).forEachIndexed { i, word ->
            Pack.intToLittleEndian(core[word] - input[word], out, i * 4)
        }
        return out
    }
}

/**
 * An encrypted chat push (RN `push/sealedPush.ts`): the FCM `data` map carries ids in the clear
 * and everything shown to the user inside `enc`, a sealed box for this device's key.
 */
object SealedPush {
    const val ALG = "sealed-box-x25519"
    const val VERSION = "1"

    data class Envelope(
        val version: String,
        /** Id of the key the box was sealed for. */
        val kid: String,
        val jid: String,
        val msgId: String,
        /** Recipient. */
        val userJid: String,
        /** `reaction` for an emoji put on the user's message. */
        val type: String?,
        /** Base64 of the sealed box; null when the service could not seal. */
        val enc: String?
    ) {
        val isReaction: Boolean get() = type == "reaction"

        /** One notification per chat; reactions have their own, so they never replace the chat's. */
        val notificationTag: String
            get() = jid.ifEmpty { msgId }.let { if (isReaction && it.isNotEmpty()) "$it#reaction" else it }
    }

    data class Content(
        val title: String,
        val body: String,
        val sender: String,
        val senderJid: String,
        val chat: String,
        val chatJid: String,
        val msgId: String,
        val image: String,
        val reaction: String?
    )

    class Key(val publicKey: ByteArray, val secretKey: ByteArray)

    /** Why a push did not open. */
    enum class Failure { NO_KEY, KEY_MISMATCH, NO_CIPHERTEXT, BAD_CIPHERTEXT, BAD_CONTENT }

    sealed interface Result {
        data class Opened(val content: Content) : Result
        data class Failed(val reason: Failure) : Result
    }

    /** The envelope of a push `data` map, or null when it is not an encrypted push. */
    fun envelopeOf(data: Map<String, String?>?): Envelope? {
        if (data == null || data["alg"] != ALG) return null
        fun str(key: String) = data[key].orEmpty()
        return Envelope(
            version = str("v").ifEmpty { VERSION },
            kid = str("kid"),
            jid = str("jid"),
            msgId = str("msgID"),
            userJid = str("userJid"),
            type = str("type").ifEmpty { null },
            enc = str("enc").ifEmpty { null }
        )
    }

    /** Opens the push with the device key. Never throws: every failure is named. */
    fun open(envelope: Envelope, key: Key?): Result {
        if (key == null) return Result.Failed(Failure.NO_KEY)
        if (envelope.kid.isNotEmpty() && envelope.kid != SealedBox.keyId(key.publicKey)) return Result.Failed(Failure.KEY_MISMATCH)
        val enc = envelope.enc ?: return Result.Failed(Failure.NO_CIPHERTEXT)
        val sealed = try { Base64.decode(enc) } catch (_: Exception) { return Result.Failed(Failure.BAD_CIPHERTEXT) }
        val plain = SealedBox.open(sealed, key.publicKey, key.secretKey) ?: return Result.Failed(Failure.BAD_CIPHERTEXT)
        val json = try {
            JsonParser.parseString(String(plain, Charsets.UTF_8)) as? JsonObject
        } catch (_: Exception) {
            null
        } ?: return Result.Failed(Failure.BAD_CONTENT)
        fun str(name: String): String =
            json.get(name)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }?.asString.orEmpty()
        return Result.Opened(
            Content(
                title = str("title"),
                body = str("body"),
                sender = str("sender"),
                senderJid = str("senderJid"),
                chat = str("chat"),
                chatJid = str("chatJid"),
                msgId = str("msgID"),
                image = str("image"),
                reaction = str("reaction").ifEmpty { null }
            )
        )
    }
}
