package br.edu.pos.kratos.matriculas.client;

import br.edu.pos.kratos.matriculas.dto.ModalidadeResumoDTO;
import br.edu.pos.kratos.matriculas.dto.PlanoResumoDTO;
import br.edu.pos.kratos.matriculas.exception.RecursoNaoEncontradoException;
import br.edu.pos.kratos.matriculas.exception.RegraNegocioException;
import br.edu.pos.kratos.matriculas.exception.ServicoIndisponivelException;
import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.function.Supplier;

// O Resilience4j aplica as anotações nesta ordem, de fora para dentro:
// Retry -> Circuit Breaker -> Bulkhead -> chamada HTTP.
// O fallback fica na anotação mais externa. Se ficasse no Circuit Breaker, ele
// responderia já na primeira falha, e o Retry nunca faria uma nova tentativa.
@Component
public class PlanoClient {

    public static final String RESILIENCIA = "planosService";

    private static final Logger log = LoggerFactory.getLogger(PlanoClient.class);

    private final RestClient restClient;

    public PlanoClient(@LoadBalanced RestClient.Builder builder) {
        // Nome registrado no Eureka, sem host e porta fixos
        this.restClient = builder.baseUrl("http://planos-service").build();
    }

    @Retry(name = RESILIENCIA, fallbackMethod = "negarPlano")
    @CircuitBreaker(name = RESILIENCIA)
    @Bulkhead(name = RESILIENCIA)
    public PlanoResumoDTO buscarPlano(Long id) {
        return chamar(() -> restClient.get()
                .uri("/planos/{id}", id)
                .retrieve()
                .body(PlanoResumoDTO.class));
    }

    // Sem Retry: se só a resposta se perdeu, repetir ocuparia duas vagas.
    // O planos-service confere o limite e ocupa a vaga em uma única operação.
    @CircuitBreaker(name = RESILIENCIA, fallbackMethod = "negarVaga")
    @Bulkhead(name = RESILIENCIA)
    public ModalidadeResumoDTO reservarVaga(Long modalidadeId) {
        return chamar(() -> restClient.patch()
                .uri("/modalidades/{id}/reservar-vaga", modalidadeId)
                .retrieve()
                .body(ModalidadeResumoDTO.class));
    }

    // Sem Retry, pelo mesmo motivo
    @CircuitBreaker(name = RESILIENCIA, fallbackMethod = "negarVaga")
    @Bulkhead(name = RESILIENCIA)
    public ModalidadeResumoDTO liberarVaga(Long modalidadeId) {
        return chamar(() -> restClient.patch()
                .uri("/modalidades/{id}/liberar-vaga", modalidadeId)
                .retrieve()
                .body(ModalidadeResumoDTO.class));
    }

    private PlanoResumoDTO negarPlano(Long id, RuntimeException causa) {
        throw traduzir(causa);
    }

    private ModalidadeResumoDTO negarVaga(Long modalidadeId, RuntimeException causa) {
        throw traduzir(causa);
    }

    // Fallback: negação segura. Não inventamos plano nem vaga; a operação é recusada com 503.
    // Os demais erros, como 404 e 422, seguem como estão.
    private RuntimeException traduzir(RuntimeException causa) {
        // IllegalStateException: o Eureka não tem nenhuma instância registrada
        boolean indisponivel = causa instanceof RestClientException
                || causa instanceof IllegalStateException
                || causa instanceof CallNotPermittedException
                || causa instanceof BulkheadFullException;
        if (!indisponivel) {
            return causa;
        }
        log.warn("Fallback: planos-service indisponível ({})", causa.getClass().getSimpleName());
        return new ServicoIndisponivelException(
                "O serviço de planos está indisponível. A operação não foi realizada; tente novamente mais tarde.", causa);
    }

    // Separa "o planos-service respondeu não" das falhas de comunicação
    private <T> T chamar(Supplier<T> chamada) {
        try {
            return chamada.get();
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new RecursoNaoEncontradoException(detalhe(ex));
            }
            if (ex.getStatusCode() == HttpStatus.UNPROCESSABLE_CONTENT) {
                throw new RegraNegocioException(detalhe(ex));
            }
            throw ex;
        }
    }

    private String detalhe(HttpClientErrorException ex) {
        ProblemDetail problema = ex.getResponseBodyAs(ProblemDetail.class);
        return problema != null && problema.getDetail() != null
                ? problema.getDetail()
                : "O planos-service recusou a operação.";
    }
}
