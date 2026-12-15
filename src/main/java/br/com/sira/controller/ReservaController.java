package br.com.sira.controller;

import br.com.sira.dto.ReservaRequest;
import br.com.sira.model.Reserva;
import br.com.sira.service.ReservaService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService service;

    public ReservaController(ReservaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Reserva>> listar(
            Authentication authentication) {

        return ResponseEntity.ok(
            service.listar(authentication)
        );
    }

    @PostMapping
    public ResponseEntity<Reserva> criar(
            @Valid @RequestBody ReservaRequest req,
            Authentication authentication) {

        Reserva reserva = service.criar(req, authentication);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(reserva);
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Reserva> cancelar(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
            service.cancelar(id, authentication)
        );
    }
}
