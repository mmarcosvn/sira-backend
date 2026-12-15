package br.com.sira.service;

import br.com.sira.dto.ReservaRequest;
import br.com.sira.model.Reserva;
import br.com.sira.model.Sala;
import br.com.sira.model.Usuario;
import br.com.sira.repository.ReservaRepository;
import br.com.sira.repository.SalaRepository;
import br.com.sira.repository.UsuarioRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepo;
    private final SalaRepository salaRepo;
    private final UsuarioRepository usuarioRepo;
    private final RegrasReserva regras;

    public ReservaService(
            ReservaRepository reservaRepo,
            SalaRepository salaRepo,
            UsuarioRepository usuarioRepo,
            RegrasReserva regras) {

        this.reservaRepo = reservaRepo;
        this.salaRepo = salaRepo;
        this.usuarioRepo = usuarioRepo;
        this.regras = regras;
    }

    public List<Reserva> listar(Authentication authentication) {
        if (ehAdmin(authentication)) {
            return reservaRepo.findAllByOrderByDataAscInicioAsc();
        }
        return reservaRepo.findByUsuarioEmailOrderByDataAscInicioAsc(authentication.getName());
    }

    @Transactional
    public Reserva criar(ReservaRequest req, Authentication authentication) {

        Usuario usuario = usuarioRepo.findByEmail(authentication.getName())
            .orElseThrow(() -> new IllegalArgumentException("Usuário autenticado não encontrado."));

        regras.validarPeriodo(req.data(), req.inicio(), req.fim());

        // Bloqueia a linha da sala: duas reservas simultâneas não passam juntas pela checagem de conflito.
        Sala sala = salaRepo.buscarPorIdComBloqueio(req.salaId())
            .orElseThrow(() -> new IllegalArgumentException("Sala não encontrada."));

        if (!sala.isAtiva()) {
            throw new IllegalArgumentException("Esta sala está inativa.");
        }

        if (!regras.capacidadeSuficiente(sala, req.participantes())) {
            throw new IllegalArgumentException("A quantidade de participantes excede a capacidade da sala.");
        }

        if (!regras.turnoPermitido(sala, req.inicio(), req.fim())) {
            throw new IllegalArgumentException(
                "A sala não está disponível em todos os turnos do período solicitado.");
        }

        if (!regras.tipoCompativel(sala, req.tipoAtividade())) {
            throw new IllegalArgumentException(
                "O tipo de atividade (" + req.tipoAtividade() + ") não é compatível com esta sala.");
        }

        List<String> faltantes = regras.recursosFaltantes(sala, req.recursos());
        if (!faltantes.isEmpty()) {
            throw new IllegalArgumentException(
                "A sala não possui o(s) recurso(s) exigido(s): " + String.join(", ", faltantes));
        }

        boolean conflito = regras.temConflito(
            reservaRepo.findBySalaIdAndDataAndStatus(sala.getId(), req.data(), "CONFIRMADA"),
            req.inicio(), req.fim());

        if (conflito) {
            throw new IllegalArgumentException(
                "Conflito: esta sala já possui uma reserva confirmada nesse horário.");
        }

        String responsavel = usuario.getNome();

        Reserva r = new Reserva();
        r.setSala(sala);
        r.setUsuario(usuario);
        r.setResponsavel(responsavel);
        r.setAtividade(req.atividade().trim());
        r.setData(req.data());
        r.setInicio(req.inicio());
        r.setFim(req.fim());
        r.setParticipantes(req.participantes());
        r.setTurno(regras.turnoDe(req.inicio())); // derivado do horário, não digitado
        r.setStatus("CONFIRMADA");

        return reservaRepo.save(r);
    }

    @Transactional
    public Reserva cancelar(Long id, Authentication authentication) {

        Reserva r = reservaRepo.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Reserva não encontrada."));

        boolean donoDaReserva = r.getUsuario() != null
            && r.getUsuario().getEmail().equalsIgnoreCase(authentication.getName());

        if (!ehAdmin(authentication) && !donoDaReserva) {
            throw new AccessDeniedException("Você não tem permissão para cancelar esta reserva.");
        }

        if ("CANCELADA".equalsIgnoreCase(r.getStatus())) {
            throw new IllegalArgumentException("Esta reserva já está cancelada.");
        }

        r.setStatus("CANCELADA");
        return reservaRepo.save(r);
    }

    private boolean ehAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
