package com.unipar.lojadepartamentos

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.unipar.lojadepartamentos.databinding.ActivityItemVendaBinding
import com.unipar.lojadepartamentos.model.ItemVenda
import com.unipar.lojadepartamentos.repository.LojaRepository
import com.unipar.lojadepartamentos.util.Formatador

class ItemVendaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityItemVendaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityItemVendaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.topAppBar.setNavigationOnClickListener { finish() }
        binding.btnSalvarItem.setOnClickListener { salvarItem() }

        atualizarListaItens()
    }

    override fun onResume() {
        super.onResume()
        atualizarListaItens()
    }

    private fun salvarItem() {
        val codigo = binding.etCodigoItem.text.toString().trim()
        val descricao = binding.etDescricaoItem.text.toString().trim()
        val valor = binding.etValorUnitarioItem.text.toString().replace(",", ".").toDoubleOrNull()

        if (codigo.isEmpty() || descricao.isEmpty() || valor == null) {
            Toast.makeText(this, "Preencha codigo, descricao e valor do item.", Toast.LENGTH_SHORT).show()
            return
        }

        if (valor <= 0.0) {
            Toast.makeText(this, "O valor unitario deve ser maior que zero.", Toast.LENGTH_SHORT).show()
            return
        }

        LojaRepository.itensVenda.add(ItemVenda(codigo, descricao, valor))
        Toast.makeText(this, "Item cadastrado com sucesso.", Toast.LENGTH_SHORT).show()
        binding.etCodigoItem.text?.clear()
        binding.etDescricaoItem.text?.clear()
        binding.etValorUnitarioItem.text?.clear()
        atualizarListaItens()
    }

    private fun atualizarListaItens() {
        binding.tvListaItens.text = if (LojaRepository.itensVenda.isEmpty()) {
            "Nenhum item cadastrado."
        } else {
            LojaRepository.itensVenda.joinToString("\n") {
                "${it.codigo} - ${it.descricao} - ${Formatador.moeda(it.valorUnitario)}"
            }
        }
    }
}
