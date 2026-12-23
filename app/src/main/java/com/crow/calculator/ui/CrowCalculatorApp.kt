package com.crow.calculator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sqrt

@Composable
fun CrowCalculatorApp() {
    var display by remember { mutableStateOf("0") }
    var expression by remember { mutableStateOf("") }
    var lastResult by remember { mutableStateOf("0") }
    var resetDisplay by remember { mutableStateOf(false) }

    fun onButtonClick(btn: String) {
        when (btn) {
            "C" -> {
                display = "0"
                expression = ""
                resetDisplay = false
            }
            "⌫" -> {
                if (display.length > 1 && !resetDisplay) {
                    display = display.dropLast(1)
                    expression = expression.dropLast(1)
                } else {
                    display = "0"
                    expression = ""
                    resetDisplay = false
                }
            }
            "=" -> {
                try {
                    var expr = expression.ifEmpty { display }
                        .replace("×", "*")
                        .replace("÷", "/")
                        .replace("%", "/100")
                    val result = evaluateExpression(expr)
                    val formatted = formatResult(result)
                    display = formatted
                    lastResult = formatted
                    expression = display
                    resetDisplay = true
                } catch (e: Exception) {
                    display = "خطأ"
                    resetDisplay = true
                }
            }
            else -> {
                if (resetDisplay) {
                    display = btn
                    expression = btn
                    resetDisplay = false
                } else {
                    if (display == "0" && btn != ".") {
                        display = btn
                        expression = btn
                    } else {
                        display += btn
                        expression += btn
                    }
                }
            }
        }
    }

    val darkBg = Color(0xFF1A1A2E)
    val displayBg = Color(0xFF16213E)
    val btnNumber = Color(0xFF233554)
    val btnOp = Color(0xFFE94560)
    val btnFunc = Color(0xFF0F3460)
    val btnEquals = Color(0xFFE94560)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(darkBg)
            .padding(12.dp)
    ) {
        // Display
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.3f),
            shape = RoundedCornerShape(20.dp),
            color = displayBg
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = display,
                    fontSize = if (display.length > 10) 32.sp else 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Buttons
        val buttons = listOf(
            listOf("C", "(", ")", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("%", "0", ".", "⌫"),
            listOf("√", "", "", "=")
        )

        Column(
            modifier = Modifier.weight(0.7f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            buttons.forEachIndexed { rowIndex, row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    row.forEach { label ->
                        if (label.isEmpty()) {
                            Spacer(modifier = Modifier.weight(1f))
                            return@forEach
                        }
                        val isOp = label in listOf("÷", "×", "-", "+")
                        val isFunc = label in listOf("C", "⌫", "%", "√", "(", ")")
                        val isEquals = label == "="

                        val bgColor = when {
                            isEquals -> btnEquals
                            isOp -> btnOp
                            isFunc -> btnFunc
                            else -> btnNumber
                        }

                        val weightMod = if (label == "=" && rowIndex == 5) 3f else 1f

                        Button(
                            onClick = {
                                if (label == "√") {
                                    try {
                                        val num = display.toDoubleOrNull() ?: 0.0
                                        val res = sqrt(num)
                                        display = formatResult(res)
                                        expression = display
                                        resetDisplay = true
                                    } catch (e: Exception) {
                                        display = "خطأ"
                                        resetDisplay = true
                                    }
                                } else {
                                    onButtonClick(label)
                                }
                            },
                            modifier = Modifier
                                .weight(weightMod)
                                .height(64.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = bgColor)
                        ) {
                            Text(
                                text = label,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

fun formatResult(value: Double): String {
    return if (value == value.toLong().toDouble()) {
        value.toLong().toString()
    } else {
        String.format("%.10f", value).trimEnd('0').trimEnd('.')
    }
}

fun evaluateExpression(expr: String): Double {
    val tokens = mutableListOf<String>()
    var i = 0
    while (i < expr.length) {
        when {
            expr[i].isDigit() || expr[i] == '.' -> {
                val start = i
                while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) i++
                tokens.add(expr.substring(start, i))
            }
            expr[i] == '-' && (tokens.isEmpty() || tokens.last() in listOf("(", "+", "-", "*", "/")) -> {
                i++
                val start = i
                while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) i++
                tokens.add("-" + expr.substring(start, i))
            }
            else -> {
                tokens.add(expr[i].toString())
                i++
            }
        }
    }

    fun applyOp(a: Double, b: Double, op: String): Double = when (op) {
        "+" -> a + b
        "-" -> a - b
        "*" -> a * b
        "/" -> a / b
        else -> throw Exception("Invalid")
    }

    val precedence = mapOf("+" to 1, "-" to 1, "*" to 2, "/" to 2)
    val values = mutableListOf<Double>()
    val ops = mutableListOf<String>()

    for (token in tokens) {
        when {
            token.toDoubleOrNull() != null -> values.add(token.toDouble())
            token == "(" -> ops.add(token)
            token == ")" -> {
                while (ops.isNotEmpty() && ops.last() != "(") {
                    val b = values.removeAt(values.lastIndex)
                    val a = values.removeAt(values.lastIndex)
                    values.add(applyOp(a, b, ops.removeAt(ops.lastIndex)))
                }
                ops.removeAt(ops.lastIndex) // remove "("
            }
            token in precedence -> {
                while (ops.isNotEmpty() && ops.last() in precedence && precedence[ops.last()]!! >= precedence[token]!!) {
                    val b = values.removeAt(values.lastIndex)
                    val a = values.removeAt(values.lastIndex)
                    values.add(applyOp(a, b, ops.removeAt(ops.lastIndex)))
                }
                ops.add(token)
            }
        }
    }

    while (ops.isNotEmpty()) {
        val b = values.removeAt(values.lastIndex)
        val a = values.removeAt(values.lastIndex)
        values.add(applyOp(a, b, ops.removeAt(ops.lastIndex)))
    }

    return values.first()
}
