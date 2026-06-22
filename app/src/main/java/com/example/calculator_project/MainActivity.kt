package com.example.calculator_project

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import com.example.calculator_project.databinding.ActivityMainBinding
import kotlin.math.sqrt

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var canAddOperation = false
    private var canAddDecimal = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }

    fun numberAction(view: View) {
        if (view is Button) {
            if (view.text == ".") {
                if (canAddDecimal)
                    binding.workingsTV.append(view.text)
                canAddDecimal = false
            } else {
                binding.workingsTV.append(view.text)
            }
            canAddOperation = true
        }
    }

    fun operatorAction(view: View) {
        if (view is Button && canAddOperation) {
            binding.workingsTV.append(view.text)
            canAddOperation = false
            canAddDecimal = true
        }
    }

    fun allClearAction(view: View) {
        binding.workingsTV.text = ""
        binding.resultsTV.text = ""
    }

    fun backspaceAction(view: View) {
        val length = binding.workingsTV.length()
        if (length > 0)
            binding.workingsTV.text = binding.workingsTV.text.subSequence(0, length - 1)
    }

    fun equalsAction(view: View) {
        try {
            var expression = binding.workingsTV.text.toString()

            // Handle percentage
            expression = handlePercentage(expression)

            // Replace symbols for evaluation
            expression = expression.replace("x", "*").replace("÷", "/")

            val result = evaluateExpression(expression)
            binding.resultsTV.text = result.toString()
        } catch (e: Exception) {
            Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show()
        }
    }

    // ✅ Converts % into decimal (e.g. 10% -> 0.1)
    private fun handlePercentage(expr: String): String {
        var processed = expr
        val regex = Regex("(\\d+(?:\\.\\d+)?)%")
        processed = regex.replace(processed) { match ->
            val number = match.groupValues[1].toDouble()
            (number / 100).toString()
        }
        return processed
    }

    // ✅ Simple expression evaluator (no javax.script)
    private fun evaluateExpression(expression: String): Double {
        // Handle square root (√)
        if (expression.contains("√")) {
            val number = expression.substringAfter("√").toDouble()
            return sqrt(number)
        }

        // Basic input validation
        if (Regex("[+\\-*/]{2,}").containsMatchIn(expression))
            throw Exception("Invalid expression")

        // Tokenize and evaluate manually
        val tokens = Regex("(?<=[*/+-])|(?=[*/+-])").split(expression).filter { it.isNotEmpty() }

        val values = mutableListOf<Double>()
        val operators = mutableListOf<Char>()

        var i = 0
        while (i < tokens.size) {
            val token = tokens[i]
            when {
                token.toDoubleOrNull() != null -> values.add(token.toDouble())
                token[0] in listOf('+', '-', '*', '/') -> operators.add(token[0])
            }
            i++
        }

        // Handle multiplication/division first
        var index = 0
        while (index < operators.size) {
            if (operators[index] == '*' || operators[index] == '/') {
                val result = if (operators[index] == '*')
                    values[index] * values[index + 1]
                else
                    values[index] / values[index + 1]
                values[index] = result
                values.removeAt(index + 1)
                operators.removeAt(index)
            } else {
                index++
            }
        }

        // Handle addition/subtraction
        var result = values[0]
        for (j in operators.indices) {
            when (operators[j]) {
                '+' -> result += values[j + 1]
                '-' -> result -= values[j + 1]
            }
        }

        return result
    }
}
