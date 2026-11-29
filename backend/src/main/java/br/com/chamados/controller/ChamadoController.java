package br.com.chamados.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.chamados.dto.AtualizarStatusRequest;
import br.com.chamados.dto.ChamadoRequest;
import br.com.chamados.dto.ChamadoResponse;
import br.com.chamados.dto.ComentarioRequest;
import br.com.chamados.dto.ComentarioResponse;
import br.com.chamados.dto.DashboardResponse;
import br.com.chamados.model.enums.CategoriaChamado;
import br.com.chamados.model.enums.PrioridadeChamado;
import br.com.chamados.model.enums.StatusChamado;
import br.com.chamados.service.ChamadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Chamados", description = "Abertura, consulta, atendimento e indicadores de chamados de TI.")
@RestController
@RequestMapping("/chamados")
public class ChamadoController {

	private final ChamadoService chamadoService;

	public ChamadoController(ChamadoService chamadoService) {
		this.chamadoService = chamadoService;
	}

	@Operation(summary = "Listar chamados", description = "Retorna chamados com filtros combináveis, ordenados pela data de abertura decrescente.")
	@GetMapping
	public List<ChamadoResponse> listar(
			@Parameter(description = "Filtra pelo status do chamado") @RequestParam(required = false) StatusChamado status,
			@Parameter(description = "Filtra pela prioridade do chamado") @RequestParam(required = false) PrioridadeChamado prioridade,
			@Parameter(description = "Filtra pela categoria do chamado") @RequestParam(required = false) CategoriaChamado categoria,
			@Parameter(description = "Filtra pelo ID do técnico responsável") @RequestParam(required = false) Long tecnicoId,
			@Parameter(description = "Busca por protocolo, título ou descrição") @RequestParam(required = false) String busca) {
		return chamadoService.listar(status, prioridade, categoria, tecnicoId, busca);
	}

	@Operation(summary = "Buscar chamado por ID", description = "Retorna os dados do chamado e o histórico de comentários.")
	@GetMapping("/{id}")
	public ChamadoResponse buscarPorId(@PathVariable Long id) {
		return chamadoService.buscarPorId(id);
	}

	@Operation(summary = "Criar chamado", description = "Cria um chamado com status ABERTO e gera protocolo e prazo de SLA automaticamente.")
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ChamadoResponse criar(@Valid @RequestBody ChamadoRequest request) {
		return chamadoService.criar(request);
	}

	@Operation(summary = "Atualizar chamado", description = "Atualiza os dados do chamado e recalcula o prazo de SLA a partir da data de abertura.")
	@PutMapping("/{id}")
	public ChamadoResponse atualizar(@PathVariable Long id, @Valid @RequestBody ChamadoRequest request) {
		return chamadoService.atualizar(id, request);
	}

	@Operation(summary = "Atualizar atendimento", description = "Atualiza status, técnico responsável e solução do chamado.")
	@PatchMapping("/{id}/status")
	public ChamadoResponse atualizarStatus(@PathVariable Long id,
			@Valid @RequestBody AtualizarStatusRequest request) {
		return chamadoService.atualizarStatus(id, request);
	}

	@Operation(summary = "Reabrir chamado", description = "Reabre um chamado RESOLVIDO ou FECHADO, voltando o status para EM_ANDAMENTO.")
	@PatchMapping("/{id}/reabrir")
	public ChamadoResponse reabrir(@PathVariable Long id) {
		return chamadoService.reabrir(id);
	}

	@Operation(summary = "Adicionar comentário", description = "Adiciona uma interação ao histórico do chamado.")
	@PostMapping("/{id}/comentarios")
	@ResponseStatus(HttpStatus.CREATED)
	public ComentarioResponse adicionarComentario(@PathVariable Long id,
			@Valid @RequestBody ComentarioRequest request) {
		return chamadoService.adicionarComentario(id, request);
	}

	@Operation(summary = "Excluir chamado", description = "Exclui o chamado e seus comentários.")
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deletar(@PathVariable Long id) {
		chamadoService.deletar(id);
	}

	@Operation(summary = "Obter indicadores do dashboard", description = "Retorna totais por status, prioridade e categoria, taxa de resolução, violações de SLA e chamados recentes.")
	@GetMapping("/dashboard")
	public DashboardResponse dashboard() {
		return chamadoService.dashboard();
	}
}
