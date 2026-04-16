package com.unipar.lojadepartamentos.util

import java.text.NumberFormat
import java.util.Locale

object Formatador {
    private val moeda = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    fun moeda(valor: Double): String = moeda.format(valor)
}
