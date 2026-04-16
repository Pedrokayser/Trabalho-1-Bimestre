package com.unipar.lojadepartamentos

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.unipar.lojadepartamentos.databinding.ActivityClienteBinding
import com.unipar.lojadepartamentos.model.Cliente
import com.unipar.lojadepartamentos.repository.LojaRepository

class ClienteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityClienteBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityClienteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.topAppBar.setNavigationOnClickListener { finish() }
        binding.btnSalvarCliente.setOnClickListener { salvarCliente() }

        atualizarListaClientes()
    }

    override fun onResume() {
        super.onResume()
        atualizarListaClientes()
    }

    private fun salvarCliente() {
        val nome = binding.etNomeCliente.text.toString().trim()
        val cpf = binding.etCpfCliente.text.toString().trim()

        if (nome.isEmpty() || cpf.isEmpty()) {
            Toast.makeText(this, "Preencha nome e CPF do cliente.", Toast.LENGTH_SHORT).show()
            return
        }

        LojaRepository.clientes.add(Cliente(nome, cpf))
        Toast.makeText(this, "Cliente cadastrado com sucesso.", Toast.LENGTH_SHORT).show()
        binding.etNomeCliente.text?.clear()
        binding.etCpfCliente.text?.clear()
        atualizarListaClientes()
    }

    private fun atualizarListaClientes() {
        binding.tvListaClientes.text = if (LojaRepository.clientes.isEmpty()) {
            "Nenhum cliente cadastrado."
        } else {
            LojaRepository.clientes.joinToString("\n") { it.toString() }
        }
    }
}
