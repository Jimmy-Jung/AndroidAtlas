// JunyoungJung · 2026-12-17
package org.androidatlas.calculator

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import org.androidatlas.calculator.databinding.KeypadBinding

class KotlinXmlActivity : Activity() {
    private lateinit var binding: KeypadBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = KeypadBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.implementation.text = "KeyCalc   /   Kotlin + XML"
        binding.readout.text = savedInstanceState?.getString("display") ?: "0"
        for (i in 0 until binding.rows.childCount) {
            val row = binding.rows.getChildAt(i) as LinearLayout
            for (j in 0 until row.childCount) {
                val button = row.getChildAt(j) as Button
                button.setOnClickListener {
                    val key = button.text.toString()
                    binding.readout.text = press(binding.readout.text.toString(), key)
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("display", binding.readout.text.toString())
    }
}
