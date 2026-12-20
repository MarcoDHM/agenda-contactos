package org.example.demo1.voz

import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.TargetDataLine

class CapturaAudio : AutoCloseable {
    private val formato = AudioFormat(16_000f, 16, 1, true, false)
    private val linea: TargetDataLine = AudioSystem.getTargetDataLine(formato)

    fun abrir() {
        linea.open(formato)
        linea.start()
    }

    fun leer(buffer: ByteArray): Int = linea.read(buffer, 0, buffer.size)

    override fun close() {
        if (linea.isOpen) {
            linea.stop()
            linea.close()
        }
    }
}
