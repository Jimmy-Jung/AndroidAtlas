// JunyoungJung · 2026-12-17
package org.androidatlas.ledger

fun String.wonOrNull(): Long? {
    if (any { it !in '0'..'9' }) return null
    return toLongOrNull()?.takeIf { it > 0L }
}
