package br.com.sira.config;

import br.com.sira.model.Sala;
import br.com.sira.model.Usuario;
import br.com.sira.repository.SalaRepository;
import br.com.sira.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer implements CommandLineRunner {
	private final SalaRepository salaRepo;
	private final UsuarioRepository usuarioRepo;
	private final PasswordEncoder passwordEncoder;

	public DataInitializer(SalaRepository salaRepo, UsuarioRepository usuarioRepo, PasswordEncoder passwordEncoder) {
		this.salaRepo = salaRepo;
		this.usuarioRepo = usuarioRepo;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(String... args) {
		criarSalas();
		criarUsuarios();
		migrarSenhasEmTextoPuro();
	}

	private void criarSalas() {
		if (salaRepo.count() > 0)
			return;

		salaRepo.save(sala("Laboratório de Informática 1", 40, "LABORATORIO", "COMPUTADORES, AR_CONDICIONADO, PROJETOR",
				"Bloco A", "MANHÃ,TARDE,NOITE"));
		salaRepo.save(sala("Sala de Aula 102", 30, "AULA", "QUADRO, PROJETOR", "Bloco A", "MANHÃ,TARDE"));
		salaRepo.save(sala("Auditório Principal", 150, "MULTIUSO", "SOM, PROJETOR, PALCO, AR_CONDICIONADO", "Bloco B",
				"MANHÃ,TARDE,NOITE"));
		System.out.println(">>> SALAS CRIADAS COM SUCESSO! <<<");
	}

	private Sala sala(String nome, int capacidade, String tipo, String recursos, String localizacao, String turnos) {
		Sala s = new Sala();
		s.setNome(nome);
		s.setCapacidade(capacidade);
		s.setTipoAtividade(tipo);
		s.setRecursos(recursos);
		s.setLocalizacao(localizacao);
		s.setTurnosDisponiveis(turnos);
		return s;
	}

	private void criarUsuarios() {
		if (usuarioRepo.count() > 0)
			return;

		usuarioRepo.save(usuario("admin@senai.br", "Administrador", "ADMIN"));
		usuarioRepo.save(usuario("professor@senai.br", "Professor João", "USER"));
		System.out.println(">>> USUÁRIOS CRIADOS (senha de demonstração: 123) <<<");
	}

	private Usuario usuario(String email, String nome, String role) {
		Usuario u = new Usuario();
		u.setEmail(email);
		u.setNome(nome);
		u.setRole(role);
		u.setSenha(passwordEncoder.encode("123")); // nunca salvar senha em texto puro
		return u;
	}

	/** Corrige bancos criados antes desta versão, onde a senha ficou sem hash. */
	private void migrarSenhasEmTextoPuro() {
		for (Usuario u : usuarioRepo.findAll()) {
			String senha = u.getSenha();
			if (senha != null && !senha.startsWith("$2")) {
				u.setSenha(passwordEncoder.encode(senha));
				usuarioRepo.save(u);
				System.out.println(">>> Senha de " + u.getEmail() + " convertida para BCrypt <<<");
			}
		}
	}
}
