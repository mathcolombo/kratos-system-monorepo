package br.edu.pos.kratos.comum;

import br.edu.pos.kratos.comum.exception.GlobalExceptionHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

// O Spring Boot carrega esta classe sozinho em todo serviço que usa a biblioteca
@AutoConfiguration
@Import(GlobalExceptionHandler.class)
public class KratosComumAutoConfiguration {
}
