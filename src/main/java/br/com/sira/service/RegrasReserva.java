package br.com.sira.service;

import br.com.sira.model.Reserva;
import br.com.sira.model.Sala;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Regras de negócio compartilhadas entre a criação de reservas e o motor
 * de recomendação. Centralizar aqui garante que uma sala recomendada
 * nunca seja recusada na hora de reservar (e vice-versa).
 */
@Component
public class RegrasReserva {

    public static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    private static final LocalTime INICIO_TARDE = LocalTime.NOON;
    private static final LocalTime INICIO_NOITE = LocalTime.of(18, 0);

    public LocalDate hoje() {
        return LocalDate.now(FUSO);
    }

    /** Remove acentos, espaços nas pontas e coloca em maiúsculas. */
    public static String normalizar(String valor) {
        if (valor == null) return "";
        String semAcento = Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "");
        return semAcento.toUpperCase(Locale.ROOT);
    }

    /** Converte "A, B, C" em um conjunto normalizado {A, B, C}. */
    public Set<String> conjunto(String valores) {
        if (valores == null || valores.isBlank()) return Set.of();
        return Arrays.stream(valores.split(","))
            .map(RegrasReserva::normalizar)
            .filter(v -> !v.isBlank())
            .collect(Collectors.toSet());
    }

    /** Turno (para exibição) em que o horário informado começa. */
    public String turnoDe(LocalTime horario) {
        if (horario.isBefore(INICIO_TARDE)) return "MANHÃ";
        if (horario.isBefore(INICIO_NOITE)) return "TARDE";
        return "NOITE";
    }

    /** Todos os turnos (normalizados, sem acento) que o período toca. */
    public Set<String> turnosDoPeriodo(LocalTime inicio, LocalTime fim) {
        Set<String> turnos = new LinkedHashSet<>();
        if (inicio.isBefore(INICIO_TARDE)) turnos.add("MANHA");
        if (inicio.isBefore(INICIO_NOITE) && fim.isAfter(INICIO_TARDE)) turnos.add("TARDE");
        if (fim.isAfter(INICIO_NOITE)) turnos.add("NOITE");
        return turnos;
    }

    public void validarPeriodo(LocalDate data, LocalTime inicio, LocalTime fim) {
        if (!fim.isAfter(inicio)) {
            throw new IllegalArgumentException("O horário final deve ser posterior ao horário inicial.");
        }
        if (data.isBefore(hoje())) {
            throw new IllegalArgumentException("Não é possível reservar ou buscar salas em datas passadas.");
        }
    }

    public boolean capacidadeSuficiente(Sala sala, int participantes) {
        return participantes <= sala.getCapacidade();
    }

    /** Sala atende o período se permitir todos os turnos que ele toca. */
    public boolean turnoPermitido(Sala sala, LocalTime inicio, LocalTime fim) {
        return conjunto(sala.getTurnosDisponiveis()).containsAll(turnosDoPeriodo(inicio, fim));
    }

    public boolean tipoExato(Sala sala, String tipoAtividade) {
        return normalizar(sala.getTipoAtividade()).equals(normalizar(tipoAtividade));
    }

    public boolean tipoMultiuso(Sala sala) {
        return normalizar(sala.getTipoAtividade()).equals("MULTIUSO");
    }

    public boolean tipoCompativel(Sala sala, String tipoAtividade) {
        return tipoExato(sala, tipoAtividade) || tipoMultiuso(sala);
    }

    public List<String> recursosFaltantes(Sala sala, List<String> solicitados) {
        if (solicitados == null || solicitados.isEmpty()) return List.of();
        Set<String> disponiveis = conjunto(sala.getRecursos());
        return solicitados.stream()
            .map(RegrasReserva::normalizar)
            .filter(r -> !r.isBlank() && !disponiveis.contains(r))
            .toList();
    }

    public boolean temConflito(List<Reserva> reservasDaSala, LocalTime inicio, LocalTime fim) {
        return reservasDaSala.stream()
            .anyMatch(r -> inicio.isBefore(r.getFim()) && fim.isAfter(r.getInicio()));
    }
}
