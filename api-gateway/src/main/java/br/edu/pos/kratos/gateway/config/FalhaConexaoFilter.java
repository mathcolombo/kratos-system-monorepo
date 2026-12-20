package br.edu.pos.kratos.gateway.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.io.IOException;

// Transforma falhas de conexão com os serviços em 503. Sem isso, o Spring trata uma
// conexão derrubada como se o cliente tivesse desistido e responde 500 sem corpo.
@Component
public class FalhaConexaoFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(FalhaConexaoFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return chain.filter(exchange).onErrorMap(
                erro -> erro instanceof IOException && !exchange.getResponse().isCommitted(),
                erro -> {
                    log.warn("Falha ao chamar o serviço em {}: {}", exchange.getRequest().getPath(), erro.toString());
                    return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
                });
    }

    // Primeiro filtro, para agir só depois que todas as novas tentativas falharem
    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
