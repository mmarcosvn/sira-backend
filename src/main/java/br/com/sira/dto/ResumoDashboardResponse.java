package br.com.sira.dto;

public record ResumoDashboardResponse(
    long salasAtivas,
    long reservasHoje,
    long salasOcupadasHoje,
    long salasDisponiveis,
    int taxaOcupacao
) {}
