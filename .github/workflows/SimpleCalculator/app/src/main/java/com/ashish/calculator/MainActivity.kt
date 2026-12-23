package com.ashish.calculator

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var firstNumber: EditText
    private lateinit var secondNumber: EditText
    private lateinit var resultText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(32), dp(24), dp(24))
            setBackgroundColor(Color.rgb(12, 18, 32))
        }

        val title = TextView(this).apply {
            text = "Simple Calculator"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        root.addView(title, matchWrap())

        val subtitle = TextView(this).apply {
            text = "Enter two numbers and choose an operation"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }
        val subtitleParams = matchWrap()
        subtitleParams.topMargin = dp(8)
        root.addView(subtitle, subtitleParams)

        firstNumber = createNumberInput("First number")
        val firstParams = matchWrap()
        firstParams.topMargin = dp(32)
        root.addView(firstNumber, firstParams)

        secondNumber = createNumberInput("Second number")
        val secondParams = matchWrap()
        secondParams.topMargin = dp(14)
        root.addView(secondNumber, secondParams)

        val operations = listOf(
            listOf("+", "−"),
            listOf("×", "÷")
        )
        operations.forEach { rowLabels ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            val rowParams = matchWrap()
            rowParams.topMargin = dp(16)
            root.addView(row, rowParams)

            rowLabels.forEach { label ->
                val button = Button(this).apply {
                    text = label
                    textSize = 24f
                    setTextColor(Color.WHITE)
                    setBackgroundColor(Color.rgb(22, 163, 144))
                    setOnClickListener { calculate(label) }
                }
                val params = LinearLayout.LayoutParams(0, dp(58), 1f)
                if (label == "−" || label == "÷") params.marginStart = dp(12)
                row.addView(button, params)
            }
        }

        resultText = TextView(this).apply {
            text = "Result: —"
            textSize = 23f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(24), dp(12), dp(24))
        }
        val resultParams = matchWrap()
        resultParams.topMargin = dp(24)
        root.addView(resultText, resultParams)

        val clearButton = Button(this).apply {
            text = "CLEAR"
            textSize = 16f
            setOnClickListener {
                firstNumber.text.clear()
                secondNumber.text.clear()
                resultText.text = "Result: —"
                firstNumber.requestFocus()
            }
        }
        val clearParams = matchWrap()
        clearParams.topMargin = dp(8)
        root.addView(clearButton, clearParams)

        setContentView(root)
    }

    private fun createNumberInput(hintText: String): EditText =
        EditText(this).apply {
            hint = hintText
            textSize = 18f
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or
                android.text.InputType.TYPE_NUMBER_FLAG_SIGNED
            setSingleLine(true)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setBackgroundColor(Color.rgb(31, 41, 59))
        }

    private fun calculate(operation: String) {
        val first = firstNumber.text.toString().trim().toDoubleOrNull()
        val second = secondNumber.text.toString().trim().toDoubleOrNull()

        if (first == null || second == null) {
            Toast.makeText(this, "Please enter both numbers.", Toast.LENGTH_SHORT).show()
            return
        }

        if (operation == "÷" && second == 0.0) {
            Toast.makeText(this, "Cannot divide by zero.", Toast.LENGTH_SHORT).show()
            resultText.text = "Result: Undefined"
            return
        }

        val answer = when (operation) {
            "+" -> first + second
            "−" -> first - second
            "×" -> first * second
            "÷" -> first / second
            else -> return
        }

        val formatted = if (answer.isFinite()) {
            String.format(Locale.getDefault(), "%.8f", answer)
                .trimEnd('0')
                .trimEnd('.')
        } else {
            answer.toString()
        }
        resultText.text = "Result: $formatted"
    }

    private fun matchWrap() =
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
