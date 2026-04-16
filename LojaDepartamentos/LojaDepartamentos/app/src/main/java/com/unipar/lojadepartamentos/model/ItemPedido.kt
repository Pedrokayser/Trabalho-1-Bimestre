package com.unipar.lojadepartamentos.model

data class ItemPedido(
    val itemVenda: ItemVenda,
    val quantidade: Int,
    val valorUnitario: Double
) {
    val subtotal: Double
        get() = quantidade * valorUnitario
}
