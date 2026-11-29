package br.com.chamados.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.chamados.dto.CadastroRequest;
import br.com.chamados.dto.LoginRequest;
import br.com.chamados.dto.UsuarioResponse;
import br.com.chamados.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Autenticação", description = "Login simplificado por e-mail institucional.")
@RestController
@RequestMapping("/auth")
public class AuthController {

	private final UsuarioService usuarioService;

	public AuthController(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}

	@Operation(summary = "Cadastrar solicitante", description = "Cria uma conta de solicitante e persiste no banco de dados.")
	@PostMapping("/registrar")
	@ResponseStatus(HttpStatus.CREATED)
	public UsuarioResponse registrar(@Valid @RequestBody CadastroRequest request) {
		return usuarioService.cadastrar(request);
	}

	@Operation(summary = "Autenticar usuário", description = "Retorna o usuário ativo correspondente ao e-mail informado.")
	@PostMapping("/login")
	public UsuarioResponse login(@Valid @RequestBody LoginRequest request) {
		return usuarioService.autenticar(request.email().trim());
	}
}
