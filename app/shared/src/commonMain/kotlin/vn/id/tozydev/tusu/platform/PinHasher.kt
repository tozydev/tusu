package vn.id.tozydev.tusu.platform

/** Slow, salted hashing for the app lock PIN, so the stored value cannot be read back. */
interface PinHasher {
    fun newSalt(): ByteArray

    fun hash(pin: String, salt: ByteArray): ByteArray
}
