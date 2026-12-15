package br.com.sira.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record ReservaRequest(

    @NotNull
    Long salaId,

    @NotBlank
    @Size(max = 150)
    String atividade,

    @NotNull
    LocalDate data,

    @NotNull
    LocalTime inicio,

    @NotNull
    LocalTime fim,

    @NotNull
    @Min(1)
    Integer participantes,

    @NotBlank
    @Size(max = 50)
    String tipoAtividade,

    @Size(max = 20)
    List<@NotBlank @Size(max = 50) String> recursos

) {}
