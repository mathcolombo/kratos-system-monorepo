package br.edu.pos.kratos.matriculas.config;

import br.edu.pos.kratos.matriculas.client.PlanoClient;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

// Registra no log cada nova tentativa e cada mudança de estado do circuito
@Configuration
public class ResilienciaLogConfig {

    private static final Logger log = LoggerFactory.getLogger(ResilienciaLogConfig.class);

    public ResilienciaLogConfig(CircuitBreakerRegistry circuitos, RetryRegistry tentativas) {
        circuitos.circuitBreaker(PlanoClient.RESILIENCIA).getEventPublisher()
                .onStateTransition(evento -> log.warn("Circuit Breaker: {}", evento.getStateTransition()));
        tentativas.retry(PlanoClient.RESILIENCIA).getEventPublisher()
                .onRetry(evento -> log.warn("Retry: tentativa {} falhou ({}); nova tentativa em {} ms",
                        evento.getNumberOfRetryAttempts(),
                        evento.getLastThrowable().getClass().getSimpleName(),
                        evento.getWaitInterval().toMillis()));
    }
}
