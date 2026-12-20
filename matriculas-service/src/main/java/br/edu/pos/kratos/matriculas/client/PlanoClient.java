package br.edu.pos.kratos.matriculas.client;

import br.edu.pos.kratos.matriculas.dto.ModalidadeResumoDTO;
import br.edu.pos.kratos.matriculas.dto.PlanoResumoDTO;
import br.edu.pos.kratos.matriculas.exception.RecursoNaoEncontradoException;
import br.edu.pos.kratos.matriculas.exception.RegraNegocioException;
import br.edu.pos.kratos.matriculas.exception.ServicoIndisponivelException;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.function.Supplier;

@Component
public class PlanoClient {

    private final RestClient restClient;

    public PlanoClient(@LoadBalanced RestClient.Builder builder) {
        // Nome registrado no Eureka, sem host e porta fixos
        this.restClient = builder.baseUrl("http://planos-service").build();
    }

    public PlanoResumoDTO buscarPlano(Long id) {
        return chamar(() -> restClient.get()
                .uri("/planos/{id}", id)
                .retrieve()
                .body(PlanoResumoDTO.class));
    }

    // O planos-service confere o limite e ocupa a vaga em uma única operação
    public ModalidadeResumoDTO reservarVaga(Long modalidadeId) {
        return chamar(() -> restClient.patch()
                .uri("/modalidades/{id}/reservar-vaga", modalidadeId)
                .retrieve()
                .body(ModalidadeResumoDTO.class));
    }

    public ModalidadeResumoDTO liberarVaga(Long modalidadeId) {
        return chamar(() -> restClient.patch()
                .uri("/modalidades/{id}/liberar-vaga", modalidadeId)
                .retrieve()
                .body(ModalidadeResumoDTO.class));
    }

    // Separa "o planos-service respondeu não" de "o planos-service não respondeu"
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
            throw indisponivel(ex);
        } catch (RestClientException | IllegalStateException ex) {
            // IllegalStateException: o Eureka não tem nenhuma instância registrada
            throw indisponivel(ex);
        }
    }

    private String detalhe(HttpClientErrorException ex) {
        ProblemDetail problema = ex.getResponseBodyAs(ProblemDetail.class);
        return problema != null && problema.getDetail() != null
                ? problema.getDetail()
                : "O planos-service recusou a operação.";
    }

    private ServicoIndisponivelException indisponivel(Exception causa) {
        return new ServicoIndisponivelException(
                "O serviço de planos está indisponível. A operação não foi realizada; tente novamente mais tarde.", causa);
    }
}
