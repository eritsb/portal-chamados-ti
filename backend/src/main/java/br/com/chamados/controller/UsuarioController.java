package br.com.chamados.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.chamados.dto.UsuarioResponse;
import br.com.chamados.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Usuários", description = "Consulta dos usuários disponíveis para login e atribuição de chamados.")
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

	private final UsuarioService usuarioService;

	public UsuarioController(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}

	@Operation(summary = "Listar usuários ativos", description = "Retorna os usuários ativos ordenados por nome.")
	@GetMapping
	public List<UsuarioResponse> listar() {
		return usuarioService.listar();
	}
}
