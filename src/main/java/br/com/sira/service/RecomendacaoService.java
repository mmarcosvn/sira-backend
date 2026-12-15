package br.com.sira.service;

import br.com.sira.dto.RecomendacaoRequest;
import br.com.sira.dto.RecomendacaoResponse;
import br.com.sira.model.Reserva;
import br.com.sira.model.Sala;
import br.com.sira.repository.ReservaRepository;
import br.com.sira.repository.SalaRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RecomendacaoService {

    static final int PONTOS_BASE = 40;
    static final int PONTOS_TIPO_DEDICADO = 25;
    static final int PONTOS_TIPO_MULTIUSO = 10;
    static final int PONTOS_MAX_CAPACIDADE = 35;
    static final double LIMITE_SUBUTILIZACAO = 0.40;

    private final SalaRepository salaRepo;
    private final ReservaRepository reservaRepo;
    private final RegrasReserva regras;

    public RecomendacaoService(
            SalaRepository salaRepo,
            ReservaRepository reservaRepo,
            RegrasReserva regras) {

        this.salaRepo = salaRepo;
        this.reservaRepo = reservaRepo;
        this.regras = regras;
    }

    public List<RecomendacaoResponse> recomendar(RecomendacaoRequest req) {

        regras.validarPeriodo(
            req.data(),
            req.inicio(),
            req.fim()
        );

        validarTurnoSolicitado(req);

        // Normaliza os recursos e remove valores vazios ou nulos.
        List<String> recursosSolicitados = req.recursos() == null
            ? List.of()
            : req.recursos().stream()
                .filter(recurso -> recurso != null && !recurso.isBlank())
                .toList();

        // Consulta as reservas confirmadas do dia uma única vez.
        Map<Long, List<Reserva>> reservasPorSala = reservaRepo
            .findByDataAndStatus(req.data(), "CONFIRMADA")
            .stream()
            .collect(Collectors.groupingBy(
                reserva -> reserva.getSala().getId()
            ));

        List<RecomendacaoResponse> resultados = new ArrayList<>();

        for (Sala sala : salaRepo.findAll()) {

            if (!sala.isAtiva()) continue;

            if (!regras.capacidadeSuficiente(
                    sala, req.participantes())) continue;

            if (!regras.turnoPermitido(
                    sala, req.inicio(), req.fim())) continue;

            if (!regras.tipoCompativel(
                    sala, req.tipoAtividade())) continue;

            if (!regras.recursosFaltantes(
                    sala, recursosSolicitados).isEmpty()) continue;

            List<Reserva> reservasDaSala = reservasPorSala.getOrDefault(
                sala.getId(),
                List.of()
            );

            if (regras.temConflito(
                    reservasDaSala, req.inicio(), req.fim())) continue;

            resultados.add(
                pontuar(sala, req, recursosSolicitados)
            );
        }

        return resultados.stream()
            .sorted(
                Comparator
                    .comparing(RecomendacaoResponse::pontuacao)
                    .reversed()
                    .thenComparing(RecomendacaoResponse::capacidade)
            )
            .toList();
    }

    private void validarTurnoSolicitado(RecomendacaoRequest req) {

        if (req.turno() == null || req.turno().isBlank()) {
            return;
        }

        Set<String> turnosDoPeriodo = regras.turnosDoPeriodo(
            req.inicio(),
            req.fim()
        );

        String turnoInformado = RegrasReserva.normalizar(req.turno());

        if (!turnosDoPeriodo.contains(turnoInformado)) {
            throw new IllegalArgumentException(
                "O turno informado não corresponde ao horário solicitado."
            );
        }
    }

    private RecomendacaoResponse pontuar(
            Sala sala,
            RecomendacaoRequest req,
            List<String> recursosSolicitados) {

        List<String> justificativas = new ArrayList<>();

        int score = PONTOS_BASE;

        // Aproveitamento da capacidade.
        double ocupacao =
            (double) req.participantes() / sala.getCapacidade();

        int pontosCapacidade = (int) Math.round(
            PONTOS_MAX_CAPACIDADE * ocupacao
        );

        score += pontosCapacidade;

        justificativas.add(
            "Capacidade adequada: " + sala.getCapacidade()
            + " lugares para " + req.participantes()
            + " pessoas (" + Math.round(ocupacao * 100)
            + "% de aproveitamento)."
        );

        if (ocupacao < LIMITE_SUBUTILIZACAO) {
            justificativas.add(
                "Atenção: a sala é bem maior que o necessário. "
                + "Uma opção menor otimizaria o uso dos espaços."
            );
        }

        // Compatibilidade do tipo de ambiente.
        if (regras.tipoExato(sala, req.tipoAtividade())) {

            score += PONTOS_TIPO_DEDICADO;

            justificativas.add(
                "Ambiente dedicado a " + req.tipoAtividade() + "."
            );

        } else {

            score += PONTOS_TIPO_MULTIUSO;

            justificativas.add(
                "Ambiente multiuso: atende " + req.tipoAtividade()
                + ", mas não é dedicado a essa atividade."
            );
        }

        justificativas.add("Livre no período solicitado.");

        // Exibe todos os turnos abrangidos pelo período.
        List<String> turnos = regras.turnosDoPeriodo(
            req.inicio(),
            req.fim()
        ).stream()
            .map(turno -> {
                switch (turno) {
                    case "MANHA": return "MANHÃ";
                    case "TARDE": return "TARDE";
                    case "NOITE": return "NOITE";
                    default: return turno;
                }
            })
            .toList();

        justificativas.add(
            "Disponível nos turnos: " + String.join(", ", turnos) + "."
        );

        if (recursosSolicitados.isEmpty()) {

            justificativas.add(
                "Nenhum recurso específico foi exigido."
            );

        } else {

            justificativas.add(
                "Possui todos os recursos solicitados."
            );
        }

        return new RecomendacaoResponse(
            sala.getId(),
            sala.getNome(),
            sala.getCapacidade(),
            Math.min(score, 100),
            justificativas
        );
    }
}
