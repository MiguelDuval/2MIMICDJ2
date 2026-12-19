package com.miguenduval.mimicdj2.server

import android.content.Context
import java.security.SecureRandom

internal object Dav {
    fun password(context: Context): String {
        val prefs = context.getSharedPreferences("dav", Context.MODE_PRIVATE)
        return prefs.getString("pin", null) ?: SecureRandom().nextInt(100000000)
            .toString().padStart(8, '0').also { prefs.edit().putString("pin", it).apply() }
    }

    fun path(id: String, name: String) = "/" + encodeHttpPathComponent(id + "-" + name.replace('/', '_'))
    fun xml(s: String) = s.filter { it >= ' ' }.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")

    fun listing(tracks: List<MediaLibrary.Track>, root: Boolean): String = buildString {
        append("""<?xml version="1.0" encoding="utf-8"?><D:multistatus xmlns:D="DAV:">""")
        fun item(href: String, name: String, file: MediaLibrary.Track?) {
            append("<D:response><D:href>$href</D:href><D:propstat><D:prop>")
            append("<D:displayname>${xml(name)}</D:displayname>")
            if (file == null) {
                append("<D:resourcetype><D:collection/></D:resourcetype>")
            } else {
                append("<D:resourcetype/><D:getcontentlength>${file.sizeBytes}</D:getcontentlength>")
                append("<D:getcontenttype>${xml(file.mimeType)}</D:getcontenttype>")
                append("<D:getetag>\"${file.id}-${file.sizeBytes}\"</D:getetag>")
            }
            append("</D:prop><D:status>HTTP/1.1 200 OK</D:status></D:propstat></D:response>")
        }
        if (root) item("/", "MimicDJ", null)
        tracks.forEach { item(path(it.id,it.displayName), it.displayName, it) }
        append("</D:multistatus>")
    }
}
