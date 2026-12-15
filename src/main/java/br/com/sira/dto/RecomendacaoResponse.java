package br.com.sira.dto;

import java.util.List;

public record RecomendacaoResponse(
    Long salaId,
    String nomeSala,
    Integer capacidade,
    Integer pontuacao,
    List<String> justificativas
) {}