package com.shilapi.xcertplay

import java.io.Closeable
import java.io.File

/** Bounded, private diagnostics. Each write is redacted before touching storage. */
internal class SessionLogFile(val file: File) : Closeable {
    private val lock = Any()
    private var closed = false
    private var lateLines = 0
    fun reset(header: String) = synchronized(lock) {
        if (!closed) {
            file.parentFile?.mkdirs()
            rotate()
            file.writeText("")
            append(header)
        }
    }
    fun append(line: String) = synchronized(lock) {
        if (closed) return@synchronized
        write(line)
    }

    /** Synchronous write for callers that are already off the hot path. */
    fun appendNow(line: String) = synchronized(lock) {
        if (!closed) write(line)
    }

    /**
     * Like [appendNow], but also after [close]: teardown evidence that arrives once the CarPlay screen is gone
     * (a scan pause released, a link handed back after a delay) still lands in this file, so the next report shows it.
     * A newer screen may already own this path, so it only appends: it never rotates or truncates, and stays short.
     */
    fun appendAfterClose(line: String) = synchronized(lock) {
        if (!closed) return@synchronized write(line)
        if (lateLines >= MAX_LATE_LINES) return@synchronized
        val safe = DiagnosticRedactor.redact(line) ?: return@synchronized
        if (runCatching { file.appendBytes((safe + "\n").toByteArray()) }.isSuccess) lateLines++
    }

    private fun write(line: String) {
        val safe = DiagnosticRedactor.redact(line) ?: return
        runCatching {
            if (file.length() > MAX_BYTES) {
                rotate()
                file.writeText("")
            }
            file.appendText(safe + "\n")
        }
    }
    private fun rotate() {
        if (!file.exists() || file.length() == 0L) return
        for (index in ARCHIVE_NAMES.lastIndex downTo 1) {
            val source = File(file.parentFile, ARCHIVE_NAMES[index - 1])
            val destination = File(file.parentFile, ARCHIVE_NAMES[index])
            if (source.exists()) source.copyTo(destination, overwrite = true)
        }
        file.copyTo(File(file.parentFile, ARCHIVE_NAMES.first()), overwrite = true)
    }
    override fun close() = synchronized(lock) { closed = true }
    companion object {
        /**
         * 1 MiB, not 512 KiB: today's logs filled 512 KiB in about 25 minutes, so eight files covered
         * only about three hours. The driver's multi-hour trips lost the earliest part of the session.
         * Eight files at 1 MiB still bound the private log directory at about 8 MiB while covering
         * roughly six to seven hours on this head unit.
         */
        const val MAX_BYTES = 1024 * 1024L
        /** Teardown evidence after close is a handful of lines; anything beyond this is noise. */
        private const val MAX_LATE_LINES = 200
        private val ARCHIVE_NAMES = listOf("previous.log") + (2..7).map { "previous-$it.log" }
        val REPORT_NAMES = ARCHIVE_NAMES.reversed() + "diplay.log"
    }
}
