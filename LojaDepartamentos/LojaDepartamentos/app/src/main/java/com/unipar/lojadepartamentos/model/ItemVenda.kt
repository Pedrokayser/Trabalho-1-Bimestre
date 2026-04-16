package com.unipar.lojadepartamentos.model

data class ItemVenda(
    val codigo: String,
    val descricao: String,
    val valorUnitario: Double
) {
    override fun toString(): String = "$codigo - $descricao"
}
