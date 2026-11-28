package com.school.pendrivesync

import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.storage.StorageManager
import java.io.File

/**
 * Deletes PDF files from the device's INTERNAL storage.
 *
 * Never touched: pendrives, SD cards (any removable volume), the "Android" folder (app caches / temporary data),
 * and anything reachable only through a shortcut (symlink) that leads outside internal storage.
 * The app's own collected copies are kept unless deleteCollectedToo is set.
 */
object Cleaner {
    private fun canon(f: File): String? = try { f.canonicalPath } catch (_: Exception) { null }
    private fun inside(path: String, root: String) = path == root || path.startsWith("$root/")

    private fun removableRoots(ctx: Context): List<String> {
        val sm = ctx.getSystemService(StorageManager::class.java)
        return sm.storageVolumes.filter { it.isRemovable }.mapNotNull { v ->
            val d = if (Build.VERSION.SDK_INT >= 30) v.directory else v.uuid?.let { File("/storage/$it") }
            d?.let { canon(it) }
        }
    }

    /** Returns how many PDF files were deleted. */
    fun deleteInternalPdfs(ctx: Context, store: Store): Int {
        val blocked = removableRoots(ctx)
        val shared = Environment.getExternalStorageDirectory()
        val sharedCanon = canon(shared) ?: return 0
        val own = store.root()
        val ownCanon = canon(own)
        val keepOwn = if (store.deleteCollectedToo) null else ownCanon
        var n = sweep(shared, sharedCanon, blocked, keepOwn, true)
        if (store.deleteCollectedToo && ownCanon != null) {
            if (!inside(ownCanon, sharedCanon)) n += sweep(own, ownCanon, blocked, null, false)
            store.forgetPdfs()
        }
        return n
    }

    private fun sweep(dir: File, rootCanon: String, blocked: List<String>, keep: String?, top: Boolean): Int {
        val c = canon(dir) ?: return 0
        if (!inside(c, rootCanon)) return 0                          // a shortcut that leads somewhere else
        if (blocked.any { inside(c, it) }) return 0                  // pendrive / SD card
        if (keep != null && inside(c, keep)) return 0                // the app's own collection
        var n = 0
        for (f in dir.listFiles() ?: return 0) {
            if (f.isDirectory) {
                if (top && f.name.equals("Android", ignoreCase = true)) continue   // temporary / app data
                n += sweep(f, rootCanon, blocked, keep, false)
            } else if (f.name.endsWith(".pdf", ignoreCase = true) && f.delete()) {
                n++                                                  // deleting a shortcut removes only the shortcut
            }
        }
        return n
    }
}
