package br.com.wallmeter.core.model

/** Projeto de pintura criado pelo usuário. */
data class Project(
    val id: Long = 0L,
    val clientName: String,
    val projectName: String,
    val roomName: String,
    val createdAt: Long,
)
