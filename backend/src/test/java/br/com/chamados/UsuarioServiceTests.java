package br.com.chamados;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import br.com.chamados.dto.CadastroRequest;
import br.com.chamados.dto.UsuarioResponse;
import br.com.chamados.exception.RegraDeNegocioException;
import br.com.chamados.repository.UsuarioRepository;
import br.com.chamados.service.UsuarioService;

@SpringBootTest
@Transactional
class UsuarioServiceTests {

	@Autowired
	private UsuarioService usuarioService;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Test
	void deveCadastrarNovoSolicitantePersistido() {
		UsuarioResponse criado = usuarioService.cadastrar(
				new CadastroRequest("  Maria Oliveira  ", "  MARIA.OLIVEIRA@senac.pe.gov.br  ", "  Biblioteca  "));

		assertThat(criado.id()).isNotNull();
		assertThat(criado.nome()).isEqualTo("Maria Oliveira");
		assertThat(criado.email()).isEqualTo("maria.oliveira@senac.pe.gov.br");
		assertThat(criado.setor()).isEqualTo("Biblioteca");
		assertThat(criado.perfil()).isEqualTo("SOLICITANTE");
		assertThat(criado.ativo()).isTrue();
		assertThat(usuarioRepository.findByEmailIgnoreCase("maria.oliveira@senac.pe.gov.br")).isPresent();
	}

	@Test
	void naoDeveCadastrarEmailDuplicadoIgnorandoMaiusculas() {
		assertThatThrownBy(() -> usuarioService.cadastrar(
				new CadastroRequest("Outra Ana", "ANA@SENAC.PE.GOV.BR", "Secretaria")))
				.isInstanceOf(RegraDeNegocioException.class)
				.hasMessageContaining("Ja existe uma conta");
	}
}
