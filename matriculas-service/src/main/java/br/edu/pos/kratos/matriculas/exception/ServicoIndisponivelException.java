package br.edu.pos.kratos.matriculas.exception;

public class ServicoIndisponivelException extends RuntimeException {
    public ServicoIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
