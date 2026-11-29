package br.com.chamados.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI portalChamadosOpenAPI() {
		return new OpenAPI()
				.info(new Info()
						.title("Portal de Chamados de TI API")
						.description("""
								API REST para abertura, acompanhamento e gestão de chamados de suporte de TI.
								A autenticação é simulada por e-mail institucional; não há senha, token ou
								autorização por perfil no backend nesta versão.
								""")
						.version("1.0.0")
						.contact(new Contact()
								.name("Ericha Tainá e Kennedy Veras")
								.url("https://github.com/eritsb/portal-chamados-ti")))
				.servers(List.of(new Server()
						.url("http://localhost:8080")
						.description("Ambiente local")));
	}
}
