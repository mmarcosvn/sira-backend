
package br.com.sira.controller;

import br.com.sira.dto.CadastroRequest;
import br.com.sira.model.Usuario;
import br.com.sira.service.UsuarioService;
import br.com.sira.service.CaptchaService;

import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final CaptchaService captchaService;

    public UsuarioController(
            UsuarioService usuarioService,
            CaptchaService captchaService) {

        this.usuarioService = usuarioService;
        this.captchaService = captchaService;
    }

    @PostMapping("/cadastro")
    public ResponseEntity<?> cadastrar(
            @Valid @RequestBody CadastroRequest request) {

        try {

            // Validar CAPTCHA antes de cadastrar
            captchaService.validar(
                request.captchaId(),
                request.captchaResposta()
            );

            Usuario usuario = usuarioService.cadastrar(request);

            return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                    "mensagem", "Usuário cadastrado com sucesso!",
                    "nome", usuario.getNome(),
                    "email", usuario.getEmail()
                )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(
                Map.of("erro", e.getMessage())
            );
        }
    }
}
