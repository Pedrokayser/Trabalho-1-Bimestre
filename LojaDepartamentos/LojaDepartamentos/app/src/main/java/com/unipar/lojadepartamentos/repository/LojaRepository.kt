package com.unipar.lojadepartamentos.repository

import com.unipar.lojadepartamentos.model.Cliente
import com.unipar.lojadepartamentos.model.ItemVenda
import com.unipar.lojadepartamentos.model.Pedido

object LojaRepository {
    val clientes = mutableListOf<Cliente>()
    val itensVenda = mutableListOf<ItemVenda>()
    private val pedidos = mutableMapOf<Int, Pedido>()
    private var proximoCodigoPedido = 1001

    fun gerarCodigoPedidoAtual(): Int = proximoCodigoPedido

    fun avancarCodigoPedido() {
        proximoCodigoPedido++
    }

    fun salvarPedido(pedido: Pedido) {
        pedidos[pedido.codigo] = pedido
    }

    fun buscarPedido(codigo: Int): Pedido? = pedidos[codigo]
}
