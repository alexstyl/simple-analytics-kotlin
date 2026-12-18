package com.alexstyl.simpleanalytics

import android.util.AtomicFile
import java.io.File

/** Keeps the queue in [file]. Unlike [FileQueueStorage] it works before Android 8, which has no `java.nio.file`. */
internal class AtomicFileQueueStorage(file: File) : QueueStorage {
    private val directory = file.parentFile
    private val file = AtomicFile(file)

    override fun read(): String? = if (file.baseFile.exists()) file.readFully().decodeToString() else null

    override fun write(queue: String) {
        directory?.mkdirs()
        val stream = file.startWrite()
        try {
            stream.write(queue.encodeToByteArray())
            file.finishWrite(stream)
        } catch (e: Exception) {
            file.failWrite(stream)
            throw e
        }
    }
}
