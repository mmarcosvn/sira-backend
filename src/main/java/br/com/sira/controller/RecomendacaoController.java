package br.com.sira.controller;

import br.com.sira.dto.RecomendacaoRequest;
import br.com.sira.dto.RecomendacaoResponse; // <-- Import novo adicionado
import br.com.sira.service.RecomendacaoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
// import java.util.Map; <-- Não precisamos mais disso

@RestController
@RequestMapping("/api/recomendacoes")
public class RecomendacaoController {
    private final RecomendacaoService service;
    
    public RecomendacaoController(RecomendacaoService service) { 
        this.service = service; 
    }

    @PostMapping
    public List<RecomendacaoResponse> recomendar(@Valid @RequestBody RecomendacaoRequest req) {
        return service.recomendar(req);
    }
}