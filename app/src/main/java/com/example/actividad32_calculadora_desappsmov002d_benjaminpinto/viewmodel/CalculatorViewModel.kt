package com.example.actividad32_calculadora_desappsmov002d_benjaminpinto.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlin.math.abs
import kotlin.math.roundToLong

class CalculatorViewModel : ViewModel() {
    // Internal tokenization
    private enum class Op(val precedence: Int) { ADD(1), SUB(1), MUL(2), DIV(2) }
    private sealed interface Token {
        data class Number(val value: Double) : Token
        data class Operator(val op: Op) : Token
    }

    private val tokens = mutableStateListOf<Token>()
    private var current by mutableStateOf("")
    private var justEvaluated by mutableStateOf(false)

    // Public-facing properties for UI
    val expression: String
        get() = buildExpressionString()

    val result: String
        get() = displayResult()

    // Input handlers
    fun onDigit(d: Int) {
        if (justEvaluated) { tokens.clear(); current = ""; justEvaluated = false }
        if (current == "0") current = d.toString() else current += d.toString()
        normalizeCurrent()
    }

    fun onDecimal() {
        if (justEvaluated) { tokens.clear(); current = ""; justEvaluated = false }
        if (current.isEmpty()) current = "0." else if (!current.contains('.')) current += "."
    }

    fun onAdd() = onOperator(Op.ADD)
    fun onSub() = onOperator(Op.SUB)
    fun onMul() = onOperator(Op.MUL)
    fun onDiv() = onOperator(Op.DIV)

    fun onEquals() {
        if (current.isNotEmpty()) pushCurrent()
        val eval = evaluateTokens(tokens)
        if (eval == null || eval.isNaN() || eval.isInfinite()) {
            tokens.clear(); current = "Error"; justEvaluated = true
        } else {
            tokens.clear(); current = formatNumber(eval); justEvaluated = true
        }
    }

    fun onClear() { current = "" }

    fun onClearAll() { tokens.clear(); current = ""; justEvaluated = false }

    fun onBackspace() {
        if (justEvaluated) { onClearAll(); return }
        if (current.isNotEmpty()) {
            current = current.dropLast(1)
        } else if (tokens.isNotEmpty()) {
            when (val last = tokens.removeAt(tokens.lastIndex)) {
                is Token.Number -> current = stripTrailingZeros(last.value)
                is Token.Operator -> Unit
            }
        }
    }

    fun onToggleSign() {
        if (current == "Error") { onClearAll(); return }
        current = when {
            current.isEmpty() -> "-0"
            current.startsWith("-") -> current.removePrefix("-")
            else -> "-$current"
        }
        normalizeCurrent()
    }

    fun onPercent() {
        if (current.isEmpty()) return
        val x = current.toDoubleOrNull() ?: return
        val last = tokens.lastOrNull()
        val base = (tokens.lastOrNull { it is Token.Number } as? Token.Number)?.value
        val value = if (base != null && last is Token.Operator) base * x / 100.0 else x / 100.0
        current = formatNumber(value)
    }

    // --- Internals ---
    private fun onOperator(op: Op) {
        if (current.isNotEmpty()) pushCurrent()
        if (tokens.lastOrNull() is Token.Operator) tokens.removeAt(tokens.lastIndex)
        tokens.add(Token.Operator(op))
        justEvaluated = false
    }

    private fun buildExpressionString(): String {
        val sb = StringBuilder()
        tokens.forEach { t ->
            when (t) {
                is Token.Number -> sb.append(stripTrailingZeros(t.value))
                is Token.Operator -> sb.append(' ').append(
                    when (t.op) {
                        Op.ADD -> "+"; Op.SUB -> "−"; Op.MUL -> "×"; Op.DIV -> "÷"
                    }
                ).append(' ')
            }
        }
        if (current.isNotEmpty() && current != "Error") sb.append(current)
        return sb.toString()
    }

    private fun displayResult(): String {
        if (current == "Error") return current
        val extra = parseCurrentAsTokenOrNull()?.let { listOf(it) } ?: emptyList()
        val preview = evaluateTokens(tokens + extra)
        return if (preview != null && !preview.isNaN() && !preview.isInfinite()) {
            formatNumber(preview)
        } else {
            if (current.isNotEmpty()) current else "0"
        }
    }

    private fun parseCurrentAsTokenOrNull(): Token? = current.toDoubleOrNull()?.let { Token.Number(it) }

    private fun pushCurrent() {
        val v = current.toDoubleOrNull()
        if (v != null) tokens.add(Token.Number(v))
        current = ""
    }

    private fun normalizeCurrent() {
        if (current == "-") { current = "-0"; return }
        if (current.startsWith("-")) {
            val rest = current.removePrefix("-")
            if (rest.startsWith("0") && !rest.startsWith("0.")) {
                current = "-" + rest.trimStart('0').ifEmpty { "0" }
            }
        } else {
            if (current.startsWith("0") && !current.startsWith("0.")) {
                current = current.trimStart('0').ifEmpty { "0" }
            }
        }
    }

    private fun evaluateTokens(input: List<Token>): Double? {
        if (input.isEmpty()) return null
        val output = ArrayDeque<Token>()
        val ops = ArrayDeque<Token.Operator>()
        fun precedence(op: Op) = op.precedence
        input.forEach { t ->
            when (t) {
                is Token.Number -> output.addLast(t)
                is Token.Operator -> {
                    while (ops.isNotEmpty() && precedence(ops.last().op) >= precedence(t.op)) {
                        output.addLast(ops.removeLast())
                    }
                    ops.addLast(t)
                }
            }
        }
        while (ops.isNotEmpty()) output.addLast(ops.removeLast())
        val stack = ArrayDeque<Double>()
        output.forEach { t ->
            when (t) {
                is Token.Number -> stack.addLast(t.value)
                is Token.Operator -> {
                    if (stack.size < 2) return null
                    val b = stack.removeLast()
                    val a = stack.removeLast()
                    val r = when (t.op) {
                        Op.ADD -> a + b
                        Op.SUB -> a - b
                        Op.MUL -> a * b
                        Op.DIV -> if (b == 0.0) Double.NaN else a / b
                    }
                    stack.addLast(r)
                }
            }
        }
        return if (stack.size == 1) stack.last() else null
    }

    private fun stripTrailingZeros(value: Double): String = formatNumber(value)

    private fun formatNumber(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        val absVal = abs(value)
        return if (absVal != 0.0 && (absVal >= 1e12 || absVal < 1e-6)) {
            java.text.DecimalFormat("0.############E0").format(value)
        } else {
            val rounded = (value * 1_000_000_000_000L).roundToLong() / 1_000_000_000_000.0
            val s = rounded.toString()
            if (s.contains('.')) s.trimEnd('0').trimEnd('.') else s
        }
    }
}

