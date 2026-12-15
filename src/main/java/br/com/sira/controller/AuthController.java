
package br.com.sira.controller;

import br.com.sira.JwtService;
import br.com.sira.model.Usuario;
import br.com.sira.repository.UsuarioRepository;
import br.com.sira.service.CaptchaService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository repo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CaptchaService captchaService;

    public AuthController(
            UsuarioRepository repo,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            CaptchaService captchaService) {

        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.captchaService = captchaService;
    }

    // Gerar CAPTCHA
    @GetMapping("/captcha")
    public Map<String, String> gerarCaptcha() {
        return captchaService.gerar();
    }

    // Login
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody Map<String, String> body) {

        String email = body.get("email");
        String senha = body.get("senha");

        // Verificar campos
        if (email == null || senha == null ||
                email.isBlank() || senha.isBlank()) {

            throw new IllegalArgumentException(
                    "Informe o e-mail e a senha."
            );
        }

        // Validar CAPTCHA
        captchaService.validar(
                body.get("captchaId"),
                body.get("captchaResposta")
        );

        // Procurar usuário
        Usuario user = repo.findByEmail(email.trim().toLowerCase()).orElse(null);

        // Usa a mesma resposta para e-mail inexistente e senha incorreta.
        if (user == null || !passwordEncoder.matches(senha, user.getSenha())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Credenciais inválidas."));
        }

        // Gerar JWT
        String token = jwtService.gerarToken(
                user.getEmail(),
                user.getRole()
        );

        return ResponseEntity.ok(Map.of(
                "token", token,
                "id", user.getId(),
                "nome", user.getNome(),
                "email", user.getEmail(),
                "role", user.getRole()
        ));
    }
}
