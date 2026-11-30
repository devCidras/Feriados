package com.example.feriados

// Um feriado. A data é texto no formato AAAA-MM-DD (ex.: "2026-12-25").
data class Feriado(val nome: String, val data: String)

// Lista fixa de exemplo com feriados nacionais de Portugal.
val feriadosExemplo = listOf(
    Feriado("Restauração da Independência", "2026-12-01"),
    Feriado("Imaculada Conceição", "2026-12-08"),
    Feriado("Natal", "2026-12-25"),
    Feriado("Ano Novo", "2027-01-01"),
    Feriado("Sexta-feira Santa", "2027-03-26"),
    Feriado("Páscoa", "2027-03-28"),
    Feriado("Dia da Liberdade", "2027-04-25"),
    Feriado("Dia do Trabalhador", "2027-05-01"),
    Feriado("Corpo de Deus", "2027-05-27"),
    Feriado("Dia de Portugal", "2027-06-10"),
    Feriado("Assunção de Nossa Senhora", "2027-08-15"),
    Feriado("Implantação da República", "2027-10-05"),
    Feriado("Dia de Todos os Santos", "2027-11-01")
)
