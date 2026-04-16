package com.unipar.lojadepartamentos

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.unipar.lojadepartamentos.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnClientes.setOnClickListener {
            startActivity(Intent(this, ClienteActivity::class.java))
        }

        binding.btnItens.setOnClickListener {
            startActivity(Intent(this, ItemVendaActivity::class.java))
        }

        binding.btnPedidos.setOnClickListener {
            startActivity(Intent(this, PedidoActivity::class.java))
        }
    }
}
