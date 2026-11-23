package com.v2ray.ang.core

import java.io.File
import java.io.RandomAccessFile
import java.security.SecureRandom

/** This identity belongs to one installation and is shared by its UI, test and VPN processes. */
internal object XudpKey {
    private const val SIZE = 32

    @Synchronized
    fun load(noBackupDirectory: File): ByteArray {
        val key = ByteArray(SIZE)
        RandomAccessFile(File(noBackupDirectory, "xudp.key"), "rw").use { file ->
            file.channel.lock().use {
                if (file.length() == SIZE.toLong()) {
                    file.readFully(key)
                } else {
                    SecureRandom().nextBytes(key)
                    file.write(key)
                    file.setLength(SIZE.toLong())
                    file.fd.sync()
                }
            }
        }
        return key
    }
}
