package com.unipar.lojadepartamentos.model

data class Cliente(
    val nome: String,
    val cpf: String
) {
    override fun toString(): String = "$nome - CPF: $cpf"
}
