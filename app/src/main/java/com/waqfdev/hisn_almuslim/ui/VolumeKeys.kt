package com.waqfdev.hisn_almuslim.ui

/**
 * Bridge for the "volume buttons turn pages" setting: the reader
 * registers a handler while it is open (and the setting is on), and
 * MainActivity.dispatchKeyEvent forwards volume up/down to it.
 * [handle] returns true when the key was consumed (reader open +
 * setting on), so volume only stops working in exactly that case.
 */
object ReaderVolumeKeys {
    @Volatile
    private var handler: ((next: Boolean) -> Boolean)? = null

    fun register(handler: (next: Boolean) -> Boolean) {
        this.handler = handler
    }

    fun unregister() {
        handler = null
    }

    fun handle(next: Boolean): Boolean = handler?.invoke(next) ?: false
}
