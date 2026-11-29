package br.com.chamados.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CadastroRequest(
		@NotBlank(message = "O nome e obrigatorio")
		@Size(max = 120, message = "O nome deve ter no maximo 120 caracteres")
		String nome,

		@NotBlank(message = "O e-mail e obrigatorio")
		@Email(message = "Informe um e-mail valido")
		@Size(max = 160, message = "O e-mail deve ter no maximo 160 caracteres")
		String email,

		@NotBlank(message = "O setor e obrigatorio")
		@Size(max = 120, message = "O setor deve ter no maximo 120 caracteres")
		String setor) {
}
