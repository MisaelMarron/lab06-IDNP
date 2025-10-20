package com.example.sample.models

data class Ambiente(
    val id: Int,
    val nombre: String,
    val tipo: String,
    val color: String,
    val vertices: List<Punto>? = null,
    val forma: String? = null,
    val centro: Punto? = null,
    val radio: Float? = null,
    val informacion: InformacionAmbiente
)