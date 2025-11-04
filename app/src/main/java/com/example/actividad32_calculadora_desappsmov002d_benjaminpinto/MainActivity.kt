package com.example.actividad32_calculadora_desappsmov002d_benjaminpinto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.actividad32_calculadora_desappsmov002d_benjaminpinto.ui.theme.Actividad32_Calculadora_DesAppsMov002D_BenjaminPintoTheme
import kotlin.math.abs
import kotlin.math.roundToLong

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Actividad32_Calculadora_DesAppsMov002D_BenjaminPintoTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    CalculatorScreen()
                }
            }
        }
    }
}

private enum class Op(val symbol: String, val precedence: Int) {
    ADD("+", 1), SUB("−", 1), MUL("×", 2), DIV("÷", 2)
}

private sealed interface Token {
    data class Number(val value: Double) : Token
    data class Operator(val op: Op) : Token
}

@Composable
private fun CalculatorScreen() {
    val state = remember { CalculatorState() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .systemBarsPadding(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Display area
        DisplayArea(
            expression = state.buildExpressionString(),
            result = state.displayResult(),
            onBackspace = { state.onBackspace() },
            onClear = { state.onClearAll() },
            modifier = Modifier.weight(1f)
        )

        Spacer(Modifier.height(8.dp))

        // Buttons grid
        ButtonsGrid(
            onDigit = { state.onDigit(it) },
            onDecimal = { state.onDecimal() },
            onOperator = { state.onOperator(it) },
            onEquals = { state.onEquals() },
            onClear = { state.onClear() },
            onBackspace = { state.onBackspace() },
            onToggleSign = { state.onToggleSign() },
            onPercent = { state.onPercent() }
        )
    }
}

@Composable
private fun DisplayArea(
    expression: String,
    result: String,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Bottom
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Spacer(Modifier.weight(1f))
            Text(
                expression,
                style = TextStyle(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    fontSize = 22.sp
                ),
                textAlign = TextAlign.End,
                modifier = Modifier.weight(5f)
            )
            Row(modifier = Modifier.weight(2f), verticalAlignment = Alignment.CenterVertically) {
                SmallButton(text = "C", onClick = onClear)
                Spacer(Modifier.width(8.dp))
                SmallButton(text = "DEL", onClick = onBackspace)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            result,
            style = TextStyle(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 46.sp,
                fontWeight = FontWeight.SemiBold
            ),
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SmallButton(text: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
        Text(text)
    }
}

@Composable
private fun ButtonsGrid(
    onDigit: (Int) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (Op) -> Unit,
    onEquals: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onToggleSign: () -> Unit,
    onPercent: () -> Unit
) {
    val gap = 8.dp
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            FunctionButton("C", modifier = Modifier.weight(1f), onClick = onClear)
            FunctionButton("±", modifier = Modifier.weight(1f), onClick = onToggleSign)
            FunctionButton("%", modifier = Modifier.weight(1f), onClick = onPercent)
            OperatorButton("÷", modifier = Modifier.weight(1f)) { onOperator(Op.DIV) }
        }
        Spacer(Modifier.height(gap))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            DigitButton(7, modifier = Modifier.weight(1f), onDigit = onDigit)
            DigitButton(8, modifier = Modifier.weight(1f), onDigit = onDigit)
            DigitButton(9, modifier = Modifier.weight(1f), onDigit = onDigit)
            OperatorButton("×", modifier = Modifier.weight(1f)) { onOperator(Op.MUL) }
        }
        Spacer(Modifier.height(gap))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            DigitButton(4, modifier = Modifier.weight(1f), onDigit = onDigit)
            DigitButton(5, modifier = Modifier.weight(1f), onDigit = onDigit)
            DigitButton(6, modifier = Modifier.weight(1f), onDigit = onDigit)
            OperatorButton("−", modifier = Modifier.weight(1f)) { onOperator(Op.SUB) }
        }
        Spacer(Modifier.height(gap))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            DigitButton(1, modifier = Modifier.weight(1f), onDigit = onDigit)
            DigitButton(2, modifier = Modifier.weight(1f), onDigit = onDigit)
            DigitButton(3, modifier = Modifier.weight(1f), onDigit = onDigit)
            OperatorButton("+", modifier = Modifier.weight(1f)) { onOperator(Op.ADD) }
        }
        Spacer(Modifier.height(gap))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            // 0 takes two cells
            DigitButton(0, modifier = Modifier.weight(2f), onDigit = onDigit)
            FunctionButton(".", modifier = Modifier.weight(1f), onClick = onDecimal)
            PrimaryButton("=", modifier = Modifier.weight(1f), onClick = onEquals)
        }
    }
}

@Composable
private fun DigitButton(digit: Int, modifier: Modifier = Modifier, onDigit: (Int) -> Unit) {
    ElevatedButton(
        onClick = { onDigit(digit) },
        modifier = modifier,
    ) { Text(digit.toString(), fontSize = 22.sp) }
}

@Composable
private fun OperatorButton(symbol: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick, modifier = modifier) { Text(symbol, fontSize = 22.sp) }
}

@Composable
private fun PrimaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier) { Text(text, fontSize = 22.sp) }
}

@Composable
private fun FunctionButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier) { Text(text, fontSize = 20.sp) }
}

private class CalculatorState {
    private val tokens = mutableStateListOf<Token>()
    private var current by mutableStateOf("")
    private var justEvaluated by mutableStateOf(false)

    fun onDigit(d: Int) {
        if (justEvaluated) {
            // Start new input after equals
            tokens.clear(); current = ""; justEvaluated = false
        }
        if (current == "0") current = d.toString() else current += d.toString()
        normalizeCurrent()
    }

    fun onDecimal() {
        if (justEvaluated) {
            tokens.clear(); current = ""; justEvaluated = false
        }
        if (current.isEmpty()) current = "0."
        else if (!current.contains('.')) current += "."
    }

    fun onOperator(op: Op) {
        if (current.isNotEmpty()) {
            pushCurrent()
        }
        if (tokens.lastOrNull() is Token.Operator) {
            tokens.removeAt(tokens.lastIndex)
        }
        tokens.add(Token.Operator(op))
        justEvaluated = false
    }

    fun onEquals() {
        if (current.isNotEmpty()) pushCurrent()
        val eval = evaluateTokens(tokens)
        if (eval == null || eval.isNaN() || eval.isInfinite()) {
            // Show error and reset
            tokens.clear(); current = "Error"; justEvaluated = true
        } else {
            tokens.clear(); current = formatNumber(eval); justEvaluated = true
        }
    }

    fun onClear() {
        // Clear current entry (CE)
        current = ""
    }

    fun onClearAll() {
        tokens.clear(); current = ""
        justEvaluated = false
    }

    fun onBackspace() {
        if (justEvaluated) { onClearAll(); return }
        if (current.isNotEmpty()) {
            current = current.dropLast(1)
        } else if (tokens.isNotEmpty()) {
            // Remove last token; if it was a number, put it back into current to edit
            when (val last = tokens.removeAt(tokens.lastIndex)) {
                is Token.Number -> current = stripTrailingZeros(last.value)
                is Token.Operator -> Unit
            }
        }
    }

    fun onToggleSign() {
        if (current == "Error") { onClearAll(); return }
        if (current.isEmpty()) {
            current = "-0"
        } else if (current.startsWith("-")) {
            current = current.removePrefix("-")
        } else {
            current = "-$current"
        }
        normalizeCurrent()
    }

    fun onPercent() {
        if (current.isEmpty()) return
        val x = current.toDoubleOrNull() ?: return
        val last = tokens.lastOrNull()
        val base = (tokens.lastOrNull { it is Token.Number } as? Token.Number)?.value
        val value = if (base != null && last is Token.Operator) {
            // If expression like A op B, convert B% -> A * B / 100
            base * x / 100.0
        } else x / 100.0
        current = formatNumber(value)
    }

    fun buildExpressionString(): String {
        val sb = StringBuilder()
        tokens.forEach { t ->
            when (t) {
                is Token.Number -> sb.append(stripTrailingZeros(t.value))
                is Token.Operator -> sb.append(" ").append(t.op.symbol).append(" ")
            }
        }
        if (current.isNotEmpty() && current != "Error") sb.append(current)
        return sb.toString()
    }

    fun displayResult(): String {
        if (current == "Error") return current
        // Live preview: evaluate tokens + current
        val preview = evaluateTokens(tokens + listOfNotNull(parseCurrentAsTokenOrNull()))
        return if (preview != null && !preview.isNaN() && !preview.isInfinite()) {
            formatNumber(preview)
        } else {
            if (current.isNotEmpty()) current else "0"
        }
    }

    private fun parseCurrentAsTokenOrNull(): Token? =
        current.toDoubleOrNull()?.let { Token.Number(it) }

    private fun pushCurrent() {
        val v = current.toDoubleOrNull()
        if (v != null) tokens.add(Token.Number(v))
        current = ""
    }

    private fun normalizeCurrent() {
        // Avoid multiple leading zeros like 0001 -> 1, keep "0." and "-0."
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
}

private fun evaluateTokens(input: List<Token>): Double? {
    if (input.isEmpty()) return null
    // Shunting-yard to RPN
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

    // Evaluate RPN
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
    // Show integers without decimal, otherwise up to 12 significant digits
    if (value.isNaN() || value.isInfinite()) return "Error"
    val absVal = abs(value)
    // Use scientific notation for very large/small numbers
    return if (absVal != 0.0 && (absVal >= 1e12 || absVal < 1e-6)) {
        java.text.DecimalFormat("0.############E0").format(value)
    } else {
        val rounded = (value * 1_000_000_000_000L).roundToLong() / 1_000_000_000_000.0
        val s = rounded.toString()
        if (s.contains('.')) s.trimEnd('0').trimEnd('.') else s
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun CalculatorPreview() {
    Actividad32_Calculadora_DesAppsMov002D_BenjaminPintoTheme {
        Surface(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            CalculatorScreen()
        }
    }
}