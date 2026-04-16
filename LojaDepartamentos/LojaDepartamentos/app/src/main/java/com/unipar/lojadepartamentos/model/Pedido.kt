package com.unipar.lojadepartamentos.model

data class Pedido(
    val codigo: Int,
    val cliente: Cliente,
    val itens: List<ItemPedido>,
    val totalItens: Int,
    val totalBruto: Double,
    val condicaoPagamento: PagamentoCondicao,
    val quantidadeParcelas: Int,
    val valorFinal: Double,
    val parcelas: List<Double>
)
