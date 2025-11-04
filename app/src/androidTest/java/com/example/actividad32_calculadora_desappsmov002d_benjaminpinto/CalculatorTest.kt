package com.example.actividad32_calculadora_desappsmov002d_benjaminpinto

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.actividad32_calculadora_desappsmov002d_benjaminpinto.ui.screens.CalculatorScreen
import com.example.actividad32_calculadora_desappsmov002d_benjaminpinto.viewmodel.CalculatorViewModel
import org.junit.Rule
import org.junit.Test

class CalculatorTest {
    @get:Rule
    val rule = createComposeRule()

    val botonUno = hasText("1") and hasClickAction()
    val botonDos = hasText("2") and hasClickAction()
    val botonTres = hasText("3") and hasClickAction()
    val botonSumar = hasText("+") and hasClickAction()
    val botonPorcentaje = hasText("%") and hasClickAction()

    @Test
    fun enterFormula_ShowsFormula() {
        val vm = CalculatorViewModel()
        rule.setContent { CalculatorScreen(vm) }

        rule.onNode(botonUno).performClick()
        rule.onNode(botonSumar).performClick()
        rule.onNode(botonDos).performClick()
        rule.onNode(botonSumar).performClick()
        rule.onNode(botonTres).performClick()

        //Check that the expression is shown correctly
        rule.onNodeWithText("1 + 2 + 3").assertExists()
    }

    @Test
    fun enterInvalid_ShowsError() {
        val vm = CalculatorViewModel()
        rule.setContent { CalculatorScreen(vm) }

        rule.onNode(botonPorcentaje).performClick()

        // Press equals
        rule.onNodeWithText("=").performClick()

        // Check that "Error" is shown
        rule.onNodeWithText("Error").assertExists()
    }
}