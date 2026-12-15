
package br.com.sira.service;

import br.com.sira.dto.CadastroRequest;
import br.com.sira.model.Usuario;
import br.com.sira.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario cadastrar(CadastroRequest request) {

        if (request.nome() == null || request.nome().isBlank()) {
            throw new IllegalArgumentException("Informe seu nome completo.");
        }

        if (request.email() == null || request.email().isBlank()) {
            throw new IllegalArgumentException("Informe seu e-mail.");
        }

        if (request.senha() == null || request.senha().length() < 6) {
            throw new IllegalArgumentException("A senha deve ter pelo menos 6 caracteres.");
        }

        if (!request.senha().equals(request.confirmarSenha())) {
            throw new IllegalArgumentException("As senhas não coincidem.");
        }

        String email = request.email().trim().toLowerCase();

        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Este e-mail já está cadastrado.");
        }

        Usuario usuario = new Usuario();

        usuario.setNome(request.nome().trim());
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(request.senha()));
        usuario.setRole("USER");

        return usuarioRepository.save(usuario);
    }
}
