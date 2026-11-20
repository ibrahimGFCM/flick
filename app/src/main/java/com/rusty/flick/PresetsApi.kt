package com.rusty.flick

import android.content.BroadcastReceiver
import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri

/**
 * A tiny read-only view of the presets for other apps of yours (e.g. Nightfall's Flick tile).
 * Protected by com.rusty.flick.permission.PRESETS, a signature permission: only apps signed with
 * the same key as Flick can read it.
 */
class PresetsProvider : ContentProvider() {
    override fun onCreate() = true

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, args: Array<out String>?, sort: String?): Cursor {
        val ctx = context!!
        Store.load(ctx)
        val st = Store.state.value
        val c = MatrixCursor(arrayOf("id", "name", "emoji", "kind", "active"))
        st.presets.forEach { p -> c.addRow(arrayOf(p.id, p.name, p.emoji, p.kind, if (p.id == st.activeId) 1 else 0)) }
        return c
    }

    override fun getType(uri: Uri) = "vnd.android.cursor.dir/vnd.com.rusty.flick.preset"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, args: Array<out String>?) = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, args: Array<out String>?) = 0
}

/** "Beam this preset" from another of your apps. Extra "id": a preset id, or "" to stop beaming. Same permission. */
class SelectPresetReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action != ACTION) return
        Store.load(ctx)
        val id = intent.getStringExtra("id") ?: return
        if (id.isNotEmpty() && Store.state.value.presets.none { it.id == id }) return
        Store.select(ctx, id)
    }

    companion object { const val ACTION = "com.rusty.flick.SELECT_PRESET" }
}
