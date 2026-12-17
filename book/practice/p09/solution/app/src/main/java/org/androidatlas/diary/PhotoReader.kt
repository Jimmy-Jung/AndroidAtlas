// JunyoungJung · 2026-12-17
package org.androidatlas.diary

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri

fun readPhoto(resolver: ContentResolver, uri: String): Bitmap {
    val source = ImageDecoder.createSource(resolver, Uri.parse(uri))
    return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        val longest = maxOf(info.size.width, info.size.height)
        if (longest > 2048) decoder.setTargetSampleSize(1 + (longest - 1) / 2048)
    }
}
