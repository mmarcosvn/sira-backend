package br.com.sira.controller;

import br.com.sira.model.Sala;
import br.com.sira.repository.ReservaRepository;
import br.com.sira.repository.SalaRepository;
import br.com.sira.service.RegrasReserva;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/salas")
public class SalaController {
    private final SalaRepository repo;
    private final ReservaRepository reservaRepo;
    private final RegrasReserva regras;

    public SalaController(SalaRepository repo, ReservaRepository reservaRepo, RegrasReserva regras) {
        this.repo = repo;
        this.reservaRepo = reservaRepo;
        this.regras = regras;
    }

    @GetMapping
    public List<Sala> listar() {
        return repo.findAll();
    }

    @PostMapping
    public Sala criar(@Valid @RequestBody Sala sala) {
        sala.setId(null);
        return repo.save(sala);
    }

    @PutMapping("/{id}")
    @Transactional
    public Sala atualizar(@PathVariable Long id, @Valid @RequestBody Sala dados) {
        Sala sala = repo.buscarPorIdComBloqueio(id)
            .orElseThrow(() -> new IllegalArgumentException("Sala não encontrada."));

        boolean possuiReservasFuturas = reservaRepo.existeReservaFuturaOuEmAndamento(
            id, regras.hoje(), LocalTime.now(RegrasReserva.FUSO), "CONFIRMADA"
        );

        boolean alteraCaracteristicasCriticas =
            !Objects.equals(sala.getCapacidade(), dados.getCapacidade())
            || !Objects.equals(sala.getTipoAtividade(), dados.getTipoAtividade())
            || !Objects.equals(sala.getRecursos(), dados.getRecursos())
            || !Objects.equals(sala.getTurnosDisponiveis(), dados.getTurnosDisponiveis())
            || sala.isAtiva() != dados.isAtiva();

        if (possuiReservasFuturas && alteraCaracteristicasCriticas) {
            throw new IllegalArgumentException(
                "Não é possível alterar capacidade, tipo, recursos, turnos ou situação de uma sala com reservas confirmadas futuras. Cancele ou realoque as reservas primeiro."
            );
        }

        sala.setNome(dados.getNome());
        sala.setCapacidade(dados.getCapacidade());
        sala.setTipoAtividade(dados.getTipoAtividade());
        sala.setRecursos(dados.getRecursos());
        sala.setLocalizacao(dados.getLocalizacao());
        sala.setTurnosDisponiveis(dados.getTurnosDisponiveis());
        sala.setAtiva(dados.isAtiva());
        return repo.save(sala);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public void excluir(@PathVariable Long id) {
        Sala sala = repo.buscarPorIdComBloqueio(id)
            .orElseThrow(() -> new IllegalArgumentException("Sala não encontrada."));

        boolean possuiReservasFuturas = reservaRepo.existeReservaFuturaOuEmAndamento(
            id, regras.hoje(), LocalTime.now(RegrasReserva.FUSO), "CONFIRMADA"
        );
        if (possuiReservasFuturas) {
            throw new IllegalArgumentException(
                "Não é possível desativar uma sala com reservas confirmadas futuras. Cancele ou realoque as reservas primeiro."
            );
        }

        sala.setAtiva(false);
        repo.save(sala);
    }
}
