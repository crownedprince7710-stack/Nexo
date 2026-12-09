
package com.nexo.phone

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var statusText: TextView
    private lateinit var tvAddressInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(48, 60, 48, 30)
            setBackgroundColor(Color.rgb(15, 19, 30))
        }

        val logo = TextView(this).apply {
            text = "NEXO"
            textSize = 36f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(103, 167, 255))
        }

        val heading = TextView(this).apply {
            text = "Connect to your TV"
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }

        tvAddressInput = EditText(this).apply {
            hint = "TV IP address"
            singleLine = true
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
        }

        val connectButton = Button(this).apply {
            text = "Connect to TV"
            isAllCaps = false
            setOnClickListener {
                val address = tvAddressInput.text.toString().trim()

                statusText.text = if (address.isBlank()) {
                    "Please enter the TV IP address."
                } else {
                    "Address entered: $address\nPairing is not implemented yet."
                }
            }
        }

        statusText = TextView(this).apply {
            text = "Not connected"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
        }

        root.addView(logo, matchWrap())
        root.addView(heading, matchWrap())
        root.addView(tvAddressInput, matchWrap())
        root.addView(connectButton, matchWrap())
        root.addView(statusText, matchWrap())

        setContentView(root)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )
}

