package com.kienpapai.aronaos.desktop

import java.awt.AWTEvent
import java.awt.Toolkit
import java.awt.event.MouseEvent
import java.io.BufferedInputStream
import java.util.concurrent.Executors
import javax.sound.sampled.AudioSystem

object AronaSoundPlayer {
    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "AronaSoundPlayer").apply { isDaemon = true }
    }
    @Volatile private var initialized = false

    fun initGlobalTapListener() {
        if (initialized) return
        initialized = true
        runCatching {
            Toolkit.getDefaultToolkit().addAWTEventListener({ event ->
                if (event is MouseEvent && event.id == MouseEvent.MOUSE_PRESSED) {
                    play("tap.wav")
                }
            }, AWTEvent.MOUSE_EVENT_MASK)
        }
    }

    fun play(fileName: String) {
        executor.execute {
            runCatching {
                val stream = AronaSoundPlayer::class.java.getResourceAsStream("/sounds/$fileName")
                    ?: return@execute
                AudioSystem.getAudioInputStream(BufferedInputStream(stream)).use { audioIn ->
                    val clip = AudioSystem.getClip()
                    clip.open(audioIn)
                    clip.addLineListener { ev ->
                        if (ev.type == javax.sound.sampled.LineEvent.Type.STOP) {
                            clip.close()
                        }
                    }
                    clip.start()
                }
            }
        }
    }
}
