package com.example.calculator

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.calculator.databinding.FragmentMainBinding

class MainFragment : Fragment() {

    private var _binding: FragmentMainBinding? = null
    private val binding get() = _binding!!

    private var currentInput = StringBuilder()
    private var firstOperand = 0.0
    private var secondOperand = 0.0
    private var currentOperator = ""
    private var shouldClearDisplay = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMainBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btn7.setOnClickListener { onNumberButtonClick("7") }
        binding.btn8.setOnClickListener { onNumberButtonClick("8") }
        binding.btn9.setOnClickListener { onNumberButtonClick("9") }
        binding.btn4.setOnClickListener { onNumberButtonClick("4") }
        binding.btn5.setOnClickListener { onNumberButtonClick("5") }
        binding.btn6.setOnClickListener { onNumberButtonClick("6") }
        binding.btn1.setOnClickListener { onNumberButtonClick("1") }
        binding.btn2.setOnClickListener { onNumberButtonClick("2") }
        binding.btn3.setOnClickListener { onNumberButtonClick("3") }
        binding.btn0.setOnClickListener { onNumberButtonClick("0") }

        binding.btnAdd.setOnClickListener { onOperatorClick("+") }
        binding.btnSubtract.setOnClickListener { onOperatorClick("-") }
        binding.btnMultiply.setOnClickListener { onOperatorClick("×") }
        binding.btnDivide.setOnClickListener { onOperatorClick("/") }

        binding.btnEquals.setOnClickListener { calculateResult() }
        binding.btnClear.setOnClickListener { clearAll() }
    }

    private fun onNumberButtonClick(number: String) {
        if (shouldClearDisplay) {
            currentInput.clear()
            shouldClearDisplay = false
        }

        currentInput.append(number)

        val inputStr = currentInput.toString()
        if (inputStr.length > 1 && inputStr.first() == '0' && inputStr[1] != '.') {
            currentInput.delete(0, 1)
        }

        binding.display.text = currentInput.toString()

        binding.display.post {
            val scrollView = binding.display.parent as android.widget.HorizontalScrollView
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
                        binding.display.text = "Error"
                        currentInput.clear()
                        currentOperator = ""
                        shouldClearDisplay = true
                        return
                    }
                }
                else -> 0.0
            }

            val resultText = formatResult(result)

            binding.display.text = resultText
            currentInput.clear()
            currentInput.append(resultText)
            shouldClearDisplay = true

            binding.display.post {
                val scrollView = binding.display.parent as android.widget.HorizontalScrollView
                scrollView.fullScroll(android.widget.HorizontalScrollView.FOCUS_LEFT)
            }
        }
    }

    private fun formatResult(result: Double): String {
        return when {
            result % 1 == 0.0 -> {
                if (kotlin.math.abs(result) > 1e15) {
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
                if (kotlin.math.abs(result) > 1e10 || kotlin.math.abs(result) < 1e-5) {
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
        binding.display.text = "0"
        shouldClearDisplay = false
    }

    companion object {
        @JvmStatic
        fun newInstance() = MainFragment()
    }
}