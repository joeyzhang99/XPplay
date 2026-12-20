package com.shilapi.xcertplay.airplay

/**
 * Minimal Apple binary property list (bplist00) codec for the CarPlay control channel.
 *
 * It covers the subset the stack emits and reads: dictionaries, arrays, ASCII and UTF-16
 * strings, raw data, non-negative integers, 32/64-bit reals, and booleans. Dictionary keys are
 * serialized in insertion order, matching the reference implementation this stack targets.
 */
object BplistCodec {
    private val magic = "bplist00".toByteArray(Charsets.US_ASCII)

    /**
     * The object count, container counts and references all come from the peer, so every one is
     * checked against the data before it reaches an allocation or a recursion: a hostile plist
     * otherwise ends in an OutOfMemoryError or a StackOverflowError.
     */
    fun decode(bytes: ByteArray): Any? {
        require(bytes.size >= 40) { "bplist: too short" }
        require(bytes.copyOfRange(0, magic.size).contentEquals(magic)) { "bplist: bad magic" }

        val trailer = bytes.size - 32
        val offsetSize = bytes[trailer + 6].toInt() and 0xff
        val refSize = bytes[trailer + 7].toInt() and 0xff
        require(offsetSize in 1..8 && refSize in 1..8) { "bplist: bad offset or reference size" }
        val declaredObjects = readBigEndianLong(bytes, (trailer + 8).toLong(), 8)
        val topObject = readBigEndianLong(bytes, (trailer + 16).toLong(), 8)
        val offsetTable = readBigEndianLong(bytes, (trailer + 24).toLong(), 8)
        // Each object is at least one byte of the data, so no count above its length is real.
        require(declaredObjects in 1..trailer.toLong() && topObject in 0 until declaredObjects) {
            "bplist: bad object count"
        }
        require(declaredObjects <= MAX_READS) { "bplist: too many object offsets" }
        require(offsetTable in magic.size.toLong()..trailer.toLong() &&
            offsetTable + declaredObjects * offsetSize <= trailer) { "bplist: bad offset table" }
        val numObjects = declaredObjects.toInt()

        val offsets = LongArray(numObjects)
        for (index in offsets.indices) {
            val offset = readBigEndianLong(bytes, offsetTable + index.toLong() * offsetSize, offsetSize)
            require(offset in magic.size.toLong() until offsetTable) { "bplist: object offset out of range" }
            offsets[index] = offset
        }
        // Work allowance from the body the peer actually sent: each object read and each copied payload byte spends it.
        val allowance = bytes.size.toLong() * WORK_PER_BYTE + WORK_BASE
        // A shared key or picture is copied once per reference, so the copied bytes get their own cap: a writer
        // that stores each key once must still decode, while a blob pointed at thousands of times must not.
        val limits = Limits(minOf(allowance, MAX_READS), MAX_PAYLOAD_BYTES)
        return readObject(bytes, offsets, refSize, topObject.toInt(), depth = 0, limits = limits)
    }

    fun encode(root: Any?): ByteArray {
        val nodes = ArrayList<Node>()

        fun add(value: Any?): Int {
            val index = nodes.size
            nodes.add(Leaf(ByteArray(0)))
            when (value) {
                is Boolean -> nodes[index] = Leaf(byteArrayOf(if (value) 0x09 else 0x08))
                is java.math.BigInteger -> {
                    require(value.signum() >= 0) { "bplist: negative integers are not supported" }
                    require(value.bitLength() <= 64) { "bplist: integer exceeds 64 bits" }
                    nodes[index] = Leaf(encodeUnsignedInt(value))
                }
                is Byte, is Short, is Int, is Long -> {
                    val number = (value as Number).toLong()
                    nodes[index] = if (number >= 0) {
                        Leaf(encodeInt(number))
                    } else {
                        Leaf(byteArrayOf(0x23) + bigEndian(number.toDouble().toRawBits(), 8))
                    }
                }
                is Float, is Double -> {
                    val number = (value as Number).toDouble()
                    nodes[index] = Leaf(byteArrayOf(0x23) + bigEndian(number.toRawBits(), 8))
                }
                is String -> nodes[index] = Leaf(encodeString(value))
                is ByteArray -> nodes[index] = Leaf(marker(0x4, value.size) + value)
                is List<*> -> {
                    val refs = value.map { add(it) }.toIntArray()
                    nodes[index] = Container(marker(0xa, value.size), refs)
                }
                is Map<*, *> -> {
                    val entries = value.entries.toList()
                    val keyRefs = entries.map { add(it.key.toString()) }.toIntArray()
                    val valueRefs = entries.map { add(it.value) }.toIntArray()
                    nodes[index] = Container(marker(0xd, entries.size), keyRefs + valueRefs)
                }
                else -> throw IllegalArgumentException("bplist: unsupported value $value")
            }
            return index
        }

        val topIndex = add(root)
        val refSize = when {
            nodes.size > 0xffff -> 4
            nodes.size > 0xff -> 2
            else -> 1
        }

        val parts = ArrayList<ByteArray>(nodes.size + 2)
        parts.add(magic)
        var cursor = magic.size
        val offsets = ArrayList<Int>(nodes.size)
        for (node in nodes) {
            offsets.add(cursor)
            val serialized = when (node) {
                is Leaf -> node.body
                is Container -> node.head + refBytes(node.refs, refSize)
            }
            parts.add(serialized)
            cursor += serialized.size
        }

        val offsetTableOffset = cursor
        val offsetSize = when {
            cursor > 0xffff -> 4
            cursor > 0xff -> 2
            else -> 1
        }
        for (offset in offsets) parts.add(bigEndian(offset.toLong(), offsetSize))

        val trailer = ByteArray(32)
        trailer[6] = offsetSize.toByte()
        trailer[7] = refSize.toByte()
        writeBigEndian(trailer, 8, nodes.size.toLong(), 8)
        writeBigEndian(trailer, 16, topIndex.toLong(), 8)
        writeBigEndian(trailer, 24, offsetTableOffset.toLong(), 8)
        parts.add(trailer)
        return concatBytes(*parts.toTypedArray())
    }

    private fun readObject(
        bytes: ByteArray,
        offsets: LongArray,
        refSize: Int,
        index: Int,
        depth: Int,
        limits: Limits,
    ): Any? {
        require(depth <= MAX_DEPTH) { "bplist: nested too deep" }
        require(--limits.reads >= 0) { "bplist: expands to more objects than its size allows" }
        require(index in offsets.indices) { "bplist: reference out of range" }
        var position = offsets[index].toInt()
        val markerByte = bytes[position].toInt() and 0xff
        val type = markerByte ushr 4
        val nibble = markerByte and 0x0f
        position++

        fun readCount(): Int {
            if (nibble != 0x0f) {
                require(nibble <= bytes.size - position) { "bplist: count larger than the data" }
                return nibble
            }
            require(position < bytes.size) { "bplist: count marker out of range" }
            val sizeMarker = bytes[position].toInt() and 0xff
            position++
            val intBytes = 1 shl (sizeMarker and 0x0f)
            require(intBytes <= 8 && position + intBytes <= bytes.size) { "bplist: count wider than the data" }
            val count = readBigEndianLong(bytes, position.toLong(), intBytes)
            position += intBytes
            // A count is a length of what follows it, so it cannot exceed the data that is left.
            require(count in 0..(bytes.size - position).toLong()) { "bplist: count larger than the data" }
            return count.toInt()
        }

        return when (type) {
            0x0 -> when (nibble) {
                0x00 -> null
                0x08 -> false
                0x09 -> true
                else -> throw IllegalArgumentException("bplist: unsupported primitive 0x0$nibble")
            }
            0x1 -> {
                require(nibble <= 3) { "bplist: integer wider than 8 bytes" }
                val size = 1 shl nibble
                readBigEndianLong(bytes, position.toLong(), size)
            }
            0x2 -> {
                val size = 1 shl nibble
                when (size) {
                    4 -> Float.fromBits(readBigEndianLong(bytes, position.toLong(), size).toInt())
                    8 -> Double.fromBits(readBigEndianLong(bytes, position.toLong(), size))
                    else -> throw IllegalArgumentException("bplist: unsupported real size $size")
                }
            }
            // Date: 8-byte real, seconds since 2001-01-01 UTC.
            0x3 -> java.util.Date(
                Math.round((Double.fromBits(readBigEndianLong(bytes, position.toLong(), 8)) + APPLE_EPOCH_SECONDS) * 1000),
            )
            0x4 -> {
                val count = readCount()
                charge(limits, count.toLong())
                bytes.copyOfRange(position, position + count)
            }
            // UID (keyed archives): its integer value.
            0x8 -> {
                require(nibble <= 7) { "bplist: uid wider than 8 bytes" }
                readBigEndianLong(bytes, position.toLong(), nibble + 1)
            }
            0x5 -> {
                val count = readCount()
                charge(limits, count.toLong())
                String(bytes, position, count, Charsets.US_ASCII)
            }
            0x6 -> {
                val count = readCount()
                charge(limits, count.toLong() * 2)
                String(bytes, position, count * 2, Charsets.UTF_16BE)
            }
            0xa, 0xc -> {
                val count = readCount()
                // Not sized from the peer's count: a container that refers to itself would allocate it at every level.
                val array = ArrayList<Any?>()
                require(position + count.toLong() * refSize <= bytes.size) { "bplist: references past the data" }
                for (i in 0 until count) {
                    val reference = readBigEndianLong(bytes, position + i.toLong() * refSize, refSize).toInt()
                    array.add(readObject(bytes, offsets, refSize, reference, depth + 1, limits))
                }
                array
            }
            0xd -> {
                val count = readCount()
                val dict = LinkedHashMap<String, Any?>()
                require(position + count.toLong() * 2 * refSize <= bytes.size) { "bplist: references past the data" }
                for (i in 0 until count) {
                    val keyReference = readBigEndianLong(bytes, position + i.toLong() * refSize, refSize).toInt()
                    val valueReference =
                        readBigEndianLong(bytes, position + (count + i).toLong() * refSize, refSize).toInt()
                    val key = readObject(bytes, offsets, refSize, keyReference, depth + 1, limits)
                    require(key is String) { "bplist: dictionary key is not a string" }
                    dict[key] = readObject(bytes, offsets, refSize, valueReference, depth + 1, limits)
                }
                dict
            }
            else -> throw IllegalArgumentException("bplist: unsupported object type 0x${type.toString(16)}")
        }
    }

    private fun encodeString(value: String): ByteArray {
        val ascii = value.all { it.code <= 0x7f }
        return if (ascii) {
            marker(0x5, value.length) + value.toByteArray(Charsets.US_ASCII)
        } else {
            marker(0x6, value.length) + value.toByteArray(Charsets.UTF_16BE)
        }
    }

    private fun encodeInt(number: Long): ByteArray {
        val size = when {
            number > 0xffffffffL -> 8
            number > 0xffffL -> 4
            number > 0xffL -> 2
            else -> 1
        }
        val log = when (size) {
            8 -> 3
            4 -> 2
            2 -> 1
            else -> 0
        }
        return byteArrayOf((0x10 or log).toByte()) + bigEndian(number, size)
    }

    private fun encodeUnsignedInt(number: java.math.BigInteger): ByteArray {
        val size = when {
            number.bitLength() > 32 -> 8
            number.bitLength() > 16 -> 4
            number.bitLength() > 8 -> 2
            else -> 1
        }
        val log = when (size) {
            8 -> 3
            4 -> 2
            2 -> 1
            else -> 0
        }
        val raw = number.toByteArray()
        return byteArrayOf((0x10 or log).toByte()) + raw.copyOfRange(raw.size - size, raw.size)
    }

    private fun marker(type: Int, count: Int): ByteArray {
        if (count < 0x0f) return byteArrayOf(((type shl 4) or count).toByte())
        val size = when {
            count > 0xffff -> 4
            count > 0xff -> 2
            else -> 1
        }
        val log = when (size) {
            4 -> 2
            2 -> 1
            else -> 0
        }
        return byteArrayOf(((type shl 4) or 0x0f).toByte(), (0x10 or log).toByte()) +
            bigEndian(count.toLong(), size)
    }

    private fun refBytes(refs: IntArray, refSize: Int): ByteArray {
        val output = ByteArray(refs.size * refSize)
        for (index in refs.indices) writeBigEndian(output, index * refSize, refs[index].toLong(), refSize)
        return output
    }

    private fun bigEndian(value: Long, size: Int): ByteArray {
        val output = ByteArray(size)
        writeBigEndian(output, 0, value, size)
        return output
    }

    private fun writeBigEndian(target: ByteArray, offset: Int, value: Long, size: Int) {
        var current = value
        for (index in size - 1 downTo 0) {
            target[offset + index] = (current and 0xff).toByte()
            current = current ushr 8
        }
    }

    private fun readBigEndianLong(bytes: ByteArray, offset: Long, size: Int): Long {
        var value = 0L
        var base = offset.toInt()
        for (index in 0 until size) {
            value = (value shl 8) or (bytes[base + index].toLong() and 0xffL)
        }
        return value
    }

    private sealed class Node
    private class Leaf(val body: ByteArray) : Node()
    private class Container(val head: ByteArray, val refs: IntArray) : Node()

    private const val APPLE_EPOCH_SECONDS = 978_307_200.0

    /** What one decode may still spend: object reads, and bytes copied into the result. */
    private class Limits(var reads: Long, var payloadBytes: Long)

    private fun charge(limits: Limits, bytes: Long) {
        limits.payloadBytes -= bytes
        require(limits.payloadBytes >= 0) { "bplist: expands to more bytes than its size allows" }
    }

    /** Bounds on a hostile plist: how deeply containers may nest, and the work one body may cause. */
    private const val MAX_DEPTH = 32
    private const val WORK_PER_BYTE = 4L
    private const val WORK_BASE = 1024L
    private const val MAX_READS = 100_000L
    private const val MAX_PAYLOAD_BYTES = 4L * 1024 * 1024
}
