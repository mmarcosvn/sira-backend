package br.com.sira.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CadastroRequest(
    @NotBlank @Size(max = 120) String nome,
    @NotBlank @Email @Size(max = 160) String email,
    @NotBlank @Size(min = 6, max = 72) String senha,
    @NotBlank String confirmarSenha,
    @NotBlank String captchaId,
    @NotBlank String captchaResposta
) {}
