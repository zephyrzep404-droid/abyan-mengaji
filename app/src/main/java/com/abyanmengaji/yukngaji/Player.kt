package com.abyanmengaji.yukngaji

import android.content.Context
import android.media.MediaPlayer

/** Pemutar suara sederhana: satu suara pada satu waktu, bisa berurutan. */
class SoundPlayer(private val context: Context) {
    private var player: MediaPlayer? = null
    private var queue: List<String> = emptyList()

    private fun resId(name: String): Int =
        context.resources.getIdentifier(name, "raw", context.packageName)

    fun play(name: String) {
        queue = emptyList()
        start(name)
    }

    fun playSequence(names: List<String>) {
        if (names.isEmpty()) return
        queue = names.drop(1)
        start(names.first())
    }

    private fun start(name: String) {
        // Hentikan suara lama TANPA mengosongkan antrean urutan
        // (bug batch 1: stop() mengosongkan queue sehingga
        // "Dengarkan Huruf" hanya bunyi huruf pertama).
        releaseCurrent()
        val id = resId(name)
        if (id == 0) return
        val mp = MediaPlayer.create(context, id) ?: return
        player = mp
        mp.setOnCompletionListener {
            it.release()
            if (player === it) player = null
            if (queue.isNotEmpty()) {
                val next = queue.first()
                queue = queue.drop(1)
                start(next)
            }
        }
        mp.start()
    }

    fun stop() {
        queue = emptyList()
        releaseCurrent()
    }

    private fun releaseCurrent() {
        player?.let {
            try { it.stop() } catch (_: IllegalStateException) { }
            it.release()
        }
        player = null
    }
}
