package br.com.gestaomatriculasacademicas.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openApiDoDominio() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Gestao de Matriculas Academicas")
                        .description("API para cadastro de alunos, cursos, disciplinas, turmas e controle de matriculas")
                        .version("1.0.0"));
    }
}

