package br.com.antoniodev.model

data class Evento(
    val id: String = System.currentTimeMillis().toString() + "IdEventos",
    val titulo: String = "",
    val data: String = "",
    val conteudo: String = ""
)