package br.edu.pos.kratos.comum.exception;

import org.hibernate.exception.SnapshotIsolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.Map;
import java.util.TreeMap;

// Todos os erros saem no mesmo formato (ProblemDetail, RFC 9457).
// A classe base já converte os erros do Spring MVC, como rota ou método inexistente.
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ProblemDetail handleNaoEncontrado(RecursoNaoEncontradoException ex) {
        return problema(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.getMessage());
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ProblemDetail handleRegraNegocio(RegraNegocioException ex) {
        return problema(HttpStatus.UNPROCESSABLE_CONTENT, "Regra de negócio violada", ex.getMessage());
    }

    // Um serviço do qual dependemos não respondeu: quem chamou pode tentar mais tarde
    @ExceptionHandler(ServicoIndisponivelException.class)
    public ProblemDetail handleIndisponivel(ServicoIndisponivelException ex) {
        return problema(HttpStatus.SERVICE_UNAVAILABLE, "Serviço indisponível", ex.getMessage());
    }

    // Por exemplo: nome repetido ou exclusão de um registro que outro ainda usa
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleIntegridade(DataIntegrityViolationException ex) {
        return problema(HttpStatus.CONFLICT, "Conflito de dados",
                "Registro duplicado ou ainda em uso por outro cadastro.");
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    public ProblemDetail handleConcorrencia(ConcurrencyFailureException ex) {
        return problema(HttpStatus.CONFLICT, "Conflito de dados",
                "O registro foi alterado por outra requisição. Tente novamente.");
    }

    // O MariaDB 11.6+ recusa gravar uma linha que mudou depois de lida, e o Spring
    // ainda não converte esse erro em ConcurrencyFailureException
    @ExceptionHandler(JpaSystemException.class)
    public ProblemDetail handleJpa(JpaSystemException ex) {
        if (ex.getCause() instanceof SnapshotIsolationException) {
            return handleConcorrencia(new ConcurrencyFailureException(ex.getMessage(), ex));
        }
        return handleInesperado(ex);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleInesperado(Exception ex) {
        log.error("Erro inesperado", ex);
        return problema(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno", "Ocorreu um erro inesperado.");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> erros = new TreeMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(erro -> erros.merge(erro.getField(), erro.getDefaultMessage(), (a, b) -> a + "; " + b));
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Erro de validação", "Há campos inválidos na requisição.");
        problema.setProperty("erros", erros);
        return handleExceptionInternal(ex, problema, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Requisição inválida",
                "O corpo da requisição está ausente ou não é um JSON válido.");
        return handleExceptionInternal(ex, problema, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Requisição inválida",
                "O valor '" + ex.getValue() + "' não é válido para este parâmetro.");
        return handleExceptionInternal(ex, problema, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleNoResourceFoundException(NoResourceFoundException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problema = problema(HttpStatus.NOT_FOUND, "Recurso não encontrado", "Esta rota não existe.");
        return handleExceptionInternal(ex, problema, headers, status, request);
    }

    // Garante o timestamp também nos erros montados pela classe base
    @Override
    protected ResponseEntity<Object> createResponseEntity(Object body,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (body instanceof ProblemDetail problema) {
            problema.setProperty("timestamp", Instant.now());
        }
        return super.createResponseEntity(body, headers, status, request);
    }

    private ProblemDetail problema(HttpStatus status, String titulo, String detalhe) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setTitle(titulo);
        problema.setProperty("timestamp", Instant.now());
        return problema;
    }
}
