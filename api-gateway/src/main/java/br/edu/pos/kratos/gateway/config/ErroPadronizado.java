package br.edu.pos.kratos.gateway.config;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.webflux.error.DefaultErrorAttributes;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

// Erros do próprio gateway com os mesmos campos dos erros dos serviços
@Component
public class ErroPadronizado extends DefaultErrorAttributes {

    @Override
    public Map<String, Object> getErrorAttributes(ServerRequest request, ErrorAttributeOptions options) {
        Map<String, Object> padrao = super.getErrorAttributes(request, options);
        HttpStatus status = HttpStatus.valueOf((int) padrao.get("status"));

        Map<String, Object> erro = new LinkedHashMap<>();
        erro.put("title", titulo(status));
        erro.put("status", status.value());
        erro.put("detail", detalhe(status));
        erro.put("instance", request.path());
        erro.put("timestamp", Instant.now().toString());
        return erro;
    }

    private String titulo(HttpStatus status) {
        return switch (status) {
            case NOT_FOUND -> "Recurso não encontrado";
            case SERVICE_UNAVAILABLE, GATEWAY_TIMEOUT -> "Serviço indisponível";
            default -> status.is4xxClientError() ? "Requisição inválida" : "Erro interno";
        };
    }

    private String detalhe(HttpStatus status) {
        return switch (status) {
            case NOT_FOUND -> "Esta rota não existe no gateway.";
            case SERVICE_UNAVAILABLE -> "Nenhuma instância do serviço está disponível. Tente novamente mais tarde.";
            case GATEWAY_TIMEOUT -> "O serviço demorou demais para responder.";
            default -> status.is4xxClientError() ? "O gateway recusou a requisição." : "Ocorreu um erro inesperado no gateway.";
        };
    }
}
