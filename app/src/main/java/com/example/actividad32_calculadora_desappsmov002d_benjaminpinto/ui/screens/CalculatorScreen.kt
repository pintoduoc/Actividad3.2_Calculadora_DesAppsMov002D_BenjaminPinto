package com.example.actividad32_calculadora_desappsmov002d_benjaminpinto.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.actividad32_calculadora_desappsmov002d_benjaminpinto.ui.theme.Actividad32_Calculadora_DesAppsMov002D_BenjaminPintoTheme
import com.example.actividad32_calculadora_desappsmov002d_benjaminpinto.viewmodel.CalculatorViewModel

@Composable
fun CalculatorScreen(vm: CalculatorViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .systemBarsPadding(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        DisplayArea(
            expression = vm.expression,
            result = vm.result,
            onBackspace = { vm.onBackspace() },
            onClearAll = { vm.onClearAll() },
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.height(8.dp))
        ButtonsGrid(
            onDigit = vm::onDigit,
            onDecimal = vm::onDecimal,
            onAdd = vm::onAdd,
            onSub = vm::onSub,
            onMul = vm::onMul,
            onDiv = vm::onDiv,
            onEquals = vm::onEquals,
            onClear = vm::onClear,
            onBackspace = vm::onBackspace,
            onToggleSign = vm::onToggleSign,
            onPercent = vm::onPercent,
        )
    }
}

@Composable
private fun DisplayArea(
    expression: String,
    result: String,
    onBackspace: () -> Unit,
    onClearAll: () -> Unit,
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
                SmallButton(text = "C", onClick = onClearAll)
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
    onAdd: () -> Unit,
    onSub: () -> Unit,
    onMul: () -> Unit,
    onDiv: () -> Unit,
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
            OperatorButton("÷", modifier = Modifier.weight(1f), onClick = onDiv)
        }
        Spacer(Modifier.height(gap))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            DigitButton(7, modifier = Modifier.weight(1f), onDigit = onDigit)
            DigitButton(8, modifier = Modifier.weight(1f), onDigit = onDigit)
            DigitButton(9, modifier = Modifier.weight(1f), onDigit = onDigit)
            OperatorButton("×", modifier = Modifier.weight(1f), onClick = onMul)
        }
        Spacer(Modifier.height(gap))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            DigitButton(4, modifier = Modifier.weight(1f), onDigit = onDigit)
            DigitButton(5, modifier = Modifier.weight(1f), onDigit = onDigit)
            DigitButton(6, modifier = Modifier.weight(1f), onDigit = onDigit)
            OperatorButton("−", modifier = Modifier.weight(1f), onClick = onSub)
        }
        Spacer(Modifier.height(gap))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            DigitButton(1, modifier = Modifier.weight(1f), onDigit = onDigit)
            DigitButton(2, modifier = Modifier.weight(1f), onDigit = onDigit)
            DigitButton(3, modifier = Modifier.weight(1f), onDigit = onDigit)
            OperatorButton("+", modifier = Modifier.weight(1f), onClick = onAdd)
        }
        Spacer(Modifier.height(gap))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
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

@Preview(showBackground = true)
@Composable
private fun PreviewCalculatorScreen() {
    Actividad32_Calculadora_DesAppsMov002D_BenjaminPintoTheme {
        Surface(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            val vm = remember { CalculatorViewModel() }
            CalculatorScreen(vm)
        }
    }
}
