package com.unipar.lojadepartamentos

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.unipar.lojadepartamentos.databinding.ActivityPedidoBinding
import com.unipar.lojadepartamentos.model.Cliente
import com.unipar.lojadepartamentos.model.ItemPedido
import com.unipar.lojadepartamentos.model.ItemVenda
import com.unipar.lojadepartamentos.model.PagamentoCondicao
import com.unipar.lojadepartamentos.model.Pedido
import com.unipar.lojadepartamentos.repository.LojaRepository
import com.unipar.lojadepartamentos.util.Formatador

class PedidoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPedidoBinding
    private val itensPedido = mutableListOf<ItemPedido>()
    private var carregandoPedido = false
    private var atualizandoCodigo = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPedidoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.topAppBar.setNavigationOnClickListener { finish() }

        configurarSpinners()
        configurarPagamento()
        configurarBuscaPedido()

        binding.btnAdicionarItem.setOnClickListener { adicionarItemAoPedido() }
        binding.btnConcluirPedido.setOnClickListener { concluirPedido() }

        prepararNovoPedido()
    }

    override fun onResume() {
        super.onResume()
        configurarSpinners()
        atualizarResumoPedido()
    }

    private fun configurarSpinners() {
        val clientes = listOf("Selecione um cliente") + LojaRepository.clientes.map { it.toString() }
        binding.spCliente.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, clientes)

        val itens = listOf("Selecione um item") + LojaRepository.itensVenda.map { it.toString() }
        binding.spItem.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, itens)

        binding.spItem.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position <= 0) {
                    binding.etValorUnitarioPedido.setText("")
                } else {
                    val itemSelecionado = LojaRepository.itensVenda[position - 1]
                    binding.etValorUnitarioPedido.setText(itemSelecionado.valorUnitario.toString())
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun configurarPagamento() {
        binding.rgPagamento.setOnCheckedChangeListener { _, checkedId ->
            val mostrarParcelas = checkedId == binding.rbPrazo.id
            binding.layoutParcelas.visibility = if (mostrarParcelas) View.VISIBLE else View.GONE
            atualizarResumoPedido()
        }

        binding.etQuantidadeParcelas.addTextChangedListener(simpleWatcher { atualizarResumoPedido() })
    }

    private fun configurarBuscaPedido() {
        binding.etCodigoPedido.addTextChangedListener(simpleWatcher {
            if (atualizandoCodigo) {
                return@simpleWatcher
            }

            val codigoDigitado = binding.etCodigoPedido.text.toString().trim().toIntOrNull() ?: run {
                carregandoPedido = false
                binding.btnConcluirPedido.isEnabled = true
                limparFormularioPedido(manterCodigo = true)
                return@simpleWatcher
            }

            val pedido = LojaRepository.buscarPedido(codigoDigitado)
            when {
                pedido != null -> preencherPedido(pedido)
                codigoDigitado == LojaRepository.gerarCodigoPedidoAtual() -> {
                    carregandoPedido = false
                    binding.btnConcluirPedido.isEnabled = true
                    limparFormularioPedido(manterCodigo = true)
                }
                else -> {
                    carregandoPedido = false
                    binding.btnConcluirPedido.isEnabled = true
                    limparFormularioPedido(manterCodigo = true)
                }
            }
        })
    }

    private fun adicionarItemAoPedido() {
        if (carregandoPedido) {
            Toast.makeText(this, "Pedido carregado apenas para consulta.", Toast.LENGTH_SHORT).show()
            return
        }

        val itemSelecionado = obterItemSelecionado()
        val quantidade = binding.etQuantidadeItem.text.toString().trim().toIntOrNull()
        val valorUnitario = binding.etValorUnitarioPedido.text.toString().replace(",", ".").toDoubleOrNull()

        if (itemSelecionado == null || quantidade == null || valorUnitario == null) {
            Toast.makeText(this, "Selecione um item e informe quantidade e valor unitario.", Toast.LENGTH_SHORT).show()
            return
        }

        if (quantidade <= 0 || valorUnitario <= 0.0) {
            Toast.makeText(this, "Quantidade e valor unitario devem ser maiores que zero.", Toast.LENGTH_SHORT).show()
            return
        }

        itensPedido.add(ItemPedido(itemSelecionado, quantidade, valorUnitario))
        binding.etQuantidadeItem.text?.clear()
        atualizarResumoPedido()
    }

    private fun concluirPedido() {
        if (carregandoPedido) {
            Toast.makeText(this, "Digite um novo codigo para cadastrar outro pedido.", Toast.LENGTH_SHORT).show()
            return
        }

        val cliente = obterClienteSelecionado()
        val codigo = binding.etCodigoPedido.text.toString().trim().toIntOrNull()
        val parcelas = binding.etQuantidadeParcelas.text.toString().trim().toIntOrNull() ?: 0
        val condicao = if (binding.rbPrazo.isChecked) PagamentoCondicao.APRAZO else PagamentoCondicao.AVISTA

        if (codigo == null || cliente == null || itensPedido.isEmpty()) {
            Toast.makeText(this, "Informe codigo, cliente e pelo menos um item no pedido.", Toast.LENGTH_SHORT).show()
            return
        }

        if (condicao == PagamentoCondicao.APRAZO && parcelas <= 0) {
            Toast.makeText(this, "Informe uma quantidade de parcelas valida.", Toast.LENGTH_SHORT).show()
            return
        }

        val totalBruto = itensPedido.sumOf { it.subtotal }
        val valorFinal = calcularValorFinal(totalBruto, condicao)
        val listaParcelas = calcularParcelas(valorFinal, condicao, parcelas)

        val pedido = Pedido(
            codigo = codigo,
            cliente = cliente,
            itens = itensPedido.toList(),
            totalItens = itensPedido.sumOf { it.quantidade },
            totalBruto = totalBruto,
            condicaoPagamento = condicao,
            quantidadeParcelas = if (condicao == PagamentoCondicao.APRAZO) parcelas else 1,
            valorFinal = valorFinal,
            parcelas = listaParcelas
        )

        LojaRepository.salvarPedido(pedido)
        LojaRepository.avancarCodigoPedido()
        Toast.makeText(this, "Pedido cadastrado com sucesso. Numero: ${pedido.codigo}", Toast.LENGTH_LONG).show()
        prepararNovoPedido()
    }

    private fun preencherPedido(pedido: Pedido) {
        carregandoPedido = true
        binding.btnConcluirPedido.isEnabled = false

        val indiceCliente = LojaRepository.clientes.indexOfFirst { it.cpf == pedido.cliente.cpf }
        if (indiceCliente >= 0) {
            binding.spCliente.setSelection(indiceCliente + 1)
        }

        itensPedido.clear()
        itensPedido.addAll(pedido.itens)

        if (pedido.condicaoPagamento == PagamentoCondicao.APRAZO) {
            binding.rbPrazo.isChecked = true
            binding.etQuantidadeParcelas.setText(pedido.quantidadeParcelas.toString())
        } else {
            binding.rbVista.isChecked = true
            binding.etQuantidadeParcelas.setText("")
        }

        binding.layoutParcelas.visibility =
            if (pedido.condicaoPagamento == PagamentoCondicao.APRAZO) View.VISIBLE else View.GONE

        atualizarResumoPedido(
            totalBrutoForcado = pedido.totalBruto,
            totalFinalForcado = pedido.valorFinal,
            parcelasForcadas = pedido.parcelas
        )
    }

    private fun prepararNovoPedido() {
        carregandoPedido = false
        binding.btnConcluirPedido.isEnabled = true
        atualizarCodigoPedido(LojaRepository.gerarCodigoPedidoAtual())
        limparFormularioPedido(manterCodigo = true)
    }

    private fun limparFormularioPedido(manterCodigo: Boolean) {
        itensPedido.clear()
        binding.spCliente.setSelection(0)
        binding.spItem.setSelection(0)
        binding.etQuantidadeItem.text?.clear()
        binding.etValorUnitarioPedido.text?.clear()
        binding.rbVista.isChecked = true
        binding.etQuantidadeParcelas.text?.clear()
        binding.layoutParcelas.visibility = View.GONE
        if (!manterCodigo) {
            atualizarCodigoPedido(LojaRepository.gerarCodigoPedidoAtual())
        }
        atualizarResumoPedido()
    }

    private fun atualizarResumoPedido(
        totalBrutoForcado: Double? = null,
        totalFinalForcado: Double? = null,
        parcelasForcadas: List<Double>? = null
    ) {
        val totalBruto = totalBrutoForcado ?: itensPedido.sumOf { it.subtotal }
        val totalItens = itensPedido.sumOf { it.quantidade }
        val condicao = if (binding.rbPrazo.isChecked) PagamentoCondicao.APRAZO else PagamentoCondicao.AVISTA
        val quantidadeParcelas = binding.etQuantidadeParcelas.text.toString().trim().toIntOrNull() ?: 0
        val totalFinal = totalFinalForcado ?: calcularValorFinal(totalBruto, condicao)
        val parcelas = parcelasForcadas ?: calcularParcelas(totalFinal, condicao, quantidadeParcelas)

        binding.tvItensPedido.text = if (itensPedido.isEmpty()) {
            "Nenhum item adicionado."
        } else {
            itensPedido.joinToString("\n") { item ->
                "${item.itemVenda.descricao} | Qtd: ${item.quantidade} | Vlr: ${Formatador.moeda(item.valorUnitario)} | Subtotal: ${Formatador.moeda(item.subtotal)}"
            }
        }

        binding.tvTotalItens.text = "Total de itens: $totalItens"
        binding.tvTotalBruto.text = "Valor bruto: ${Formatador.moeda(totalBruto)}"
        binding.tvParcelas.text = if (condicao == PagamentoCondicao.APRAZO && parcelas.isNotEmpty()) {
            parcelas.mapIndexed { index, valor ->
                "Parcela ${index + 1}: ${Formatador.moeda(valor)}"
            }.joinToString("\n")
        } else {
            "Parcelas nao se aplicam para pagamento a vista."
        }
        binding.tvTotalFinal.text = "Valor final do pedido: ${Formatador.moeda(totalFinal)}"
    }

    private fun atualizarCodigoPedido(codigo: Int) {
        atualizandoCodigo = true
        binding.etCodigoPedido.setText(codigo.toString())
        binding.etCodigoPedido.setSelection(binding.etCodigoPedido.text?.length ?: 0)
        atualizandoCodigo = false
    }

    private fun calcularValorFinal(totalBruto: Double, condicao: PagamentoCondicao): Double {
        return when (condicao) {
            PagamentoCondicao.AVISTA -> totalBruto * 0.95
            PagamentoCondicao.APRAZO -> totalBruto * 1.05
        }
    }

    private fun calcularParcelas(
        valorFinal: Double,
        condicao: PagamentoCondicao,
        quantidadeParcelas: Int
    ): List<Double> {
        if (condicao == PagamentoCondicao.AVISTA || quantidadeParcelas <= 0) {
            return emptyList()
        }

        val valorParcela = valorFinal / quantidadeParcelas
        return List(quantidadeParcelas) { valorParcela }
    }

    private fun obterClienteSelecionado(): Cliente? {
        val indice = binding.spCliente.selectedItemPosition - 1
        return LojaRepository.clientes.getOrNull(indice)
    }

    private fun obterItemSelecionado(): ItemVenda? {
        val indice = binding.spItem.selectedItemPosition - 1
        return LojaRepository.itensVenda.getOrNull(indice)
    }

    private fun simpleWatcher(onChanged: () -> Unit): TextWatcher {
        return object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = onChanged()
        }
    }
}
