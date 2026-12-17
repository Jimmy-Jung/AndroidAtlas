// JunyoungJung · 2026-12-17
package org.androidatlas.calculator

object NativeAdd {
    init { System.loadLibrary("keycalc") }
    external fun add(left: Long, right: Long): Long
}
