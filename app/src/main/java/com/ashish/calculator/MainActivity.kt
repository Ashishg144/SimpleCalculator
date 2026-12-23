
package com.ashish.calculator

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var display: TextView

    private var currentInput = "0"
    private var storedValue: Double? = null
    private var pendingOperator: String? = null
    private var startNewNumber = true

    private val backgroundColor = Color.rgb(23, 23, 31)
    private val buttonColor = Color.rgb(55, 58, 73)
    private val operatorColor = Color.rgb(170, 55, 66)
    private val textColor = Color.rgb(225, 227, 235)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor

        buildCalculator()
    }

    private fun buildCalculator() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
        }

        // Display section
        val displayPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.BOTTOM
            setPadding(dp(20), dp(20), dp(25), dp(25))
        }

        display = TextView(this).apply {
            text = "0"
            textSize = 60f
            setTextColor(textColor)
            gravity = Gravity.END or Gravity.BOTTOM
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            maxLines = 1
            textDirection = View.TEXT_DIRECTION_LTR
        }

        displayPanel.addView(
            display,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        root.addView(
            displayPanel,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                0.42f
            )
        )

        // Calculator keypad
        val keypad = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        addRow(keypad, listOf("C", "+/−", "⌫", "÷"))
        addRow(keypad, listOf("7", "8", "9", "×"))
        addRow(keypad, listOf("4", "5", "6", "−"))
        addRow(keypad, listOf("1", "2", "3", "+"))
        addRow(keypad, listOf("0", "0", ".", "="), doubleZero = true)

        root.addView(
            keypad,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                0.58f
            )
        )

        setContentView(root)
    }

    private fun addRow(
        parent: LinearLayout,
        keys: List<String>,
        doubleZero: Boolean = false
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        keys.forEachIndexed { index, key ->

            // The two zero positions create one wide button.
            if (doubleZero && index == 1) return@forEachIndexed

            val weight = if (doubleZero && index == 0) 2f else 1f

            val button = TextView(this).apply {
                text = key
                textSize = 30f
                setTextColor(textColor)
                gravity = Gravity.CENTER
                typeface = Typeface.create(
                    "sans-serif-light",
                    Typeface.NORMAL
                )
                background = GradientDrawable().apply {
                    setColor(
                        if (key in listOf("÷", "×", "−", "+", "="))
                            operatorColor
                        else
                            buttonColor
                    )
                    setStroke(dp(1), Color.rgb(18, 19, 26))
                }
                setOnClickListener {
                    handleKey(key)
                }
            }

            row.addView(
                button,
                LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    weight
                )
            )
        }

        parent.addView(
            row,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )
    }

    private fun handleKey(key: String) {
        when (key) {
            in "0".."9" -> inputDigit(key)
            "." -> inputDecimal()
            "C" -> clearCalculator()
            "⌫" -> backspace()
            "+/−" -> toggleSign()
            "+", "−", "×", "÷" -> setOperator(key)
            "=" -> calculateResult()
        }
    }

    private fun inputDigit(digit: String) {
        if (currentInput == "Error") clearCalculator()

        if (startNewNumber) {
            currentInput = digit
            startNewNumber = false
        } else if (currentInput == "0") {
            currentInput = digit
        } else if (currentInput.length < 15) {
            currentInput += digit
        }

        updateDisplay()
    }

    private fun inputDecimal() {
        if (currentInput == "Error") clearCalculator()

        if (startNewNumber) {
            currentInput = "0."
            startNewNumber = false
        } else if (!currentInput.contains(".")) {
            currentInput += "."
        }

        updateDisplay()
    }

    private fun setOperator(operator: String) {
        val number = currentInput.toDoubleOrNull() ?: return

        if (storedValue != null &&
            pendingOperator != null &&
            !startNewNumber
        ) {
            val result = performCalculation(
                storedValue!!,
                number,
                pendingOperator!!
            )

            if (result == null) {
                showError()
                return
            }

            currentInput = formatResult(result)
            storedValue = result
        } else {
            storedValue = number
        }

        pendingOperator = operator
        startNewNumber = true
        updateDisplay()
    }

    private fun calculateResult() {
        val first = storedValue ?: return
        val second = currentInput.toDoubleOrNull() ?: return
        val operator = pendingOperator ?: return

        val result = performCalculation(first, second, operator)

        if (result == null) {
            showError()
            return
        }

        currentInput = formatResult(result)
        storedValue = null
        pendingOperator = null
        startNewNumber = true

        updateDisplay()
    }

    private fun performCalculation(
        first: Double,
        second: Double,
        operator: String
    ): Double? {

        if (operator == "÷" && second == 0.0) {
            return null
        }

        val result = when (operator) {
            "+" -> first + second
            "−" -> first - second
            "×" -> first * second
            "÷" -> first / second
            else -> return null
        }

        return if (result.isFinite()) result else null
    }

    private fun toggleSign() {
        if (currentInput == "Error") return

        if (startNewNumber) {
            currentInput = "-0"
            startNewNumber = false
        } else if (currentInput.startsWith("-")) {
            currentInput = currentInput.drop(1)
        } else {
            currentInput = "-$currentInput"
        }

        updateDisplay()
    }

    private fun backspace() {
        if (startNewNumber || currentInput == "Error") return

        currentInput = if (
            currentInput.length <= 1 ||
            (currentInput.length == 2 && currentInput.startsWith("-"))
        ) {
            "0"
        } else {
            currentInput.dropLast(1)
        }

        updateDisplay()
    }

    private fun clearCalculator() {
        currentInput = "0"
        storedValue = null
        pendingOperator = null
        startNewNumber = true

        updateDisplay()
    }

    private fun showError() {
        currentInput = "Error"
        storedValue = null
        pendingOperator = null
        startNewNumber = true

        updateDisplay()

        Toast.makeText(
            this,
            "Cannot divide by zero or calculate this result.",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun formatResult(value: Double): String {
        return String.format(Locale.US, "%.8f", value)
            .trimEnd('0')
            .trimEnd('.')
    }

    private fun updateDisplay() {

    val displayText = when {
        storedValue != null && pendingOperator != null -> {
            val firstNumber = formatResult(storedValue!!)

            if (startNewNumber) {
                "$firstNumber $pendingOperator"
            } else {
                "$firstNumber $pendingOperator $currentInput"
            }
        }

        else -> currentInput
    }

    display.text = displayText

    display.textSize = if (displayText.length > 12) 38f else 60f
}

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
