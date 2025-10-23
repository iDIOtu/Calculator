package com.example.calculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var display: TextView

    private var currentInput = StringBuilder()
    private var firstOperand = 0.0
    private var secondOperand = 0.0
    private var currentOperator = ""
    private var shouldClearDisplay = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        display = findViewById(R.id.display)

        findViewById<Button>(R.id.btn_0).setOnClickListener { onNumberButtonClick("0") }
        findViewById<Button>(R.id.btn_1).setOnClickListener { onNumberButtonClick("1") }
        findViewById<Button>(R.id.btn_2).setOnClickListener { onNumberButtonClick("2") }
        findViewById<Button>(R.id.btn_3).setOnClickListener { onNumberButtonClick("3") }
        findViewById<Button>(R.id.btn_4).setOnClickListener { onNumberButtonClick("4") }
        findViewById<Button>(R.id.btn_5).setOnClickListener { onNumberButtonClick("5") }
        findViewById<Button>(R.id.btn_6).setOnClickListener { onNumberButtonClick("6") }
        findViewById<Button>(R.id.btn_7).setOnClickListener { onNumberButtonClick("7") }
        findViewById<Button>(R.id.btn_8).setOnClickListener { onNumberButtonClick("8") }
        findViewById<Button>(R.id.btn_9).setOnClickListener { onNumberButtonClick("9") }

        findViewById<Button>(R.id.btn_add).setOnClickListener { onOperatorClick("+") }
        findViewById<Button>(R.id.btn_subtract).setOnClickListener { onOperatorClick("-") }
        findViewById<Button>(R.id.btn_multiply).setOnClickListener { onOperatorClick("×") }
        findViewById<Button>(R.id.btn_divide).setOnClickListener { onOperatorClick("/") }
        findViewById<Button>(R.id.btn_equals).setOnClickListener { calculateResult() }
        findViewById<Button>(R.id.btn_clear).setOnClickListener { clearAll() }
    }


    private fun onNumberButtonClick(number: String) {
        if (shouldClearDisplay) {
            currentInput.clear()
            shouldClearDisplay = false
        }

        if (number == "0" && currentInput.isEmpty()) {
            display.setText("0")
            return
        }

        currentInput.append(number)
        display.setText(currentInput.toString())

        display.post {
            val scrollView = display.parent as android.widget.HorizontalScrollView
            scrollView.fullScroll(android.widget.HorizontalScrollView.FOCUS_RIGHT)
        }
    }

    private fun onOperatorClick(operator: String) {
        if (currentInput.isNotEmpty()) {
            if (currentOperator.isNotEmpty() && !shouldClearDisplay) {
                calculateResult()
            }

            firstOperand = currentInput.toString().toDouble()
            currentOperator = operator
            shouldClearDisplay = true
        }
    }

    private fun calculateResult() {
        if (currentInput.isNotEmpty() && currentOperator.isNotEmpty()) {
            secondOperand = currentInput.toString().toDouble()
            val result = when (currentOperator) {
                "+" -> firstOperand + secondOperand
                "-" -> firstOperand - secondOperand
                "×" -> firstOperand * secondOperand
                "/" -> {
                    if (secondOperand != 0.0) {
                        firstOperand / secondOperand
                    } else {
                        currentInput.clear()
                        return
                    }
                }
                else -> 0.0
            }

            val resultText = formatResult(result)

            display.setText(resultText)
            currentInput.clear()
            currentInput.append(resultText)
            shouldClearDisplay = true

            display.post {
                val scrollView = display.parent as android.widget.HorizontalScrollView
                scrollView.fullScroll(android.widget.HorizontalScrollView.FOCUS_LEFT)
            }
        }
    }

    private fun formatResult(result: Double): String {
        return when {
            result % 1 == 0.0 -> {
                if (abs(result) > 1e15) {
                    String.format("%.6e", result)
                } else {
                    String.format("%.0f", result)
                }
            }
            else -> {
                var formatted = result.toString()
                if (formatted.contains('.')) {
                    formatted = formatted.trimEnd('0').trimEnd('.')
                }
                if (abs(result) > 1e10 || abs(result) < 1e-5) {
                    String.format("%.6e", result)
                } else {
                    formatted
                }
            }
        }
    }

    private fun clearAll() {
        currentInput.clear()
        firstOperand = 0.0
        secondOperand = 0.0
        currentOperator = ""
        display.setText("0")
        shouldClearDisplay = false
    }
}