package br.com.sira.controller;

import br.com.sira.dto.ResumoDashboardResponse;
import br.com.sira.model.Reserva;
import br.com.sira.repository.ReservaRepository;
import br.com.sira.repository.SalaRepository;
import br.com.sira.service.RegrasReserva;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/**
 * Indicadores globais da unidade. Diferente de GET /api/reservas (que mostra
 * só as reservas do próprio professor), aqui todos veem a ocupação real.
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final SalaRepository salaRepo;
    private final ReservaRepository reservaRepo;
    private final RegrasReserva regras;

    public DashboardController(SalaRepository salaRepo,
                               ReservaRepository reservaRepo,
                               RegrasReserva regras) {
        this.salaRepo = salaRepo;
        this.reservaRepo = reservaRepo;
        this.regras = regras;
    }

    @GetMapping("/resumo")
    public ResumoDashboardResponse resumo() {
        long salasAtivas = salaRepo.findAll().stream().filter(s -> s.isAtiva()).count();

        List<Reserva> hoje = reservaRepo.findByDataAndStatus(regras.hoje(), "CONFIRMADA");
        long salasOcupadas = hoje.stream()
            .map(r -> r.getSala().getId())
            .filter(Objects::nonNull)
            .distinct()
            .count();

        long disponiveis = Math.max(salasAtivas - salasOcupadas, 0);
        int taxa = salasAtivas == 0 ? 0 : (int) Math.round(100.0 * salasOcupadas / salasAtivas);

        return new ResumoDashboardResponse(salasAtivas, hoje.size(), salasOcupadas, disponiveis, taxa);
    }
}
