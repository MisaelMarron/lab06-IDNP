package com.example.sample.models

data class Edificacion(
    val nombre: String,
    val nivel: Int,
    val ambientes: List<Ambiente>
)