package br.edu.pos.kratos.matriculas.service;

import br.edu.pos.kratos.matriculas.client.PlanoClient;
import br.edu.pos.kratos.matriculas.dto.MatriculaAtualizacaoDTO;
import br.edu.pos.kratos.matriculas.dto.MatriculaRequestDTO;
import br.edu.pos.kratos.matriculas.dto.MatriculaResponseDTO;
import br.edu.pos.kratos.matriculas.dto.ModalidadeResumoDTO;
import br.edu.pos.kratos.matriculas.dto.PlanoResumoDTO;
import br.edu.pos.kratos.matriculas.exception.RegraNegocioException;
import br.edu.pos.kratos.matriculas.model.Matricula;
import br.edu.pos.kratos.matriculas.model.Mensalidade;
import br.edu.pos.kratos.matriculas.repository.MatriculaRepository;
import br.edu.pos.kratos.matriculas.repository.MensalidadeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class MatriculaService {

    private static final Logger log = LoggerFactory.getLogger(MatriculaService.class);

    private final MatriculaRepository matriculaRepository;
    private final MensalidadeRepository mensalidadeRepository;
    private final PlanoClient planoClient;
    private final TransactionOperations transacao;

    public MatriculaService(MatriculaRepository matriculaRepository,
                            MensalidadeRepository mensalidadeRepository,
                            PlanoClient planoClient,
                            TransactionOperations transacao) {
        this.matriculaRepository = matriculaRepository;
        this.mensalidadeRepository = mensalidadeRepository;
        this.planoClient = planoClient;
        this.transacao = transacao;
    }

    @Transactional(readOnly = true)
    public List<MatriculaResponseDTO> listar(String codigoAluno) {
        List<Matricula> matriculas = codigoAluno == null
                ? matriculaRepository.findAll()
                : matriculaRepository.findByCodigoAluno(codigoAluno);
        return matriculas.stream().map(MatriculaResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public MatriculaResponseDTO buscarPorId(Long id) {
        return MatriculaResponseDTO.fromEntity(matriculaRepository.obter(id));
    }

    // Sem @Transactional: as chamadas ao planos-service ficam fora da transação, para
    // uma resposta lenta não prender uma conexão do banco
    public MatriculaResponseDTO matricular(MatriculaRequestDTO dto) {
        PlanoResumoDTO plano = buscarPlanoAtivo(dto.planoId());
        ModalidadeResumoDTO modalidade = planoClient.reservarVaga(dto.modalidadeId());
        try {
            return transacao.execute(status -> gravarMatricula(dto.codigoAluno(), plano, modalidade));
        } catch (RuntimeException ex) {
            devolverVagaReservada(modalidade.id());
            throw ex;
        }
    }

    private MatriculaResponseDTO gravarMatricula(String codigoAluno, PlanoResumoDTO plano, ModalidadeResumoDTO modalidade) {
        LocalDate inicio = LocalDate.now();
        Matricula matricula = matriculaRepository.save(new Matricula(
                codigoAluno, plano.id(), plano.nome(), modalidade.id(), modalidade.nome(),
                inicio, inicio.plusMonths(plano.duracaoMeses())));
        gerarMensalidades(matricula, plano, inicio, 1);
        return MatriculaResponseDTO.fromEntity(matricula);
    }

    // Trocar de modalidade ocupa uma vaga na nova e devolve a da anterior
    @Transactional
    public MatriculaResponseDTO atualizar(Long id, MatriculaAtualizacaoDTO dto) {
        Matricula matricula = obterNaoCancelada(id);
        matricula.setCodigoAluno(dto.codigoAluno());

        Long modalidadeAnterior = matricula.getModalidadeId();
        if (!modalidadeAnterior.equals(dto.modalidadeId())) {
            ModalidadeResumoDTO nova = planoClient.reservarVaga(dto.modalidadeId());
            try {
                matricula.trocarModalidade(nova.id(), nova.nome());
                matriculaRepository.flush();
                planoClient.liberarVaga(modalidadeAnterior);
            } catch (RuntimeException ex) {
                devolverVagaReservada(nova.id());
                throw ex;
            }
        }
        return MatriculaResponseDTO.fromEntity(matricula);
    }

    // A matrícula fora do prazo ainda ocupa a vaga, por isso renovar não reserva outra
    public MatriculaResponseDTO renovar(Long id) {
        Matricula atual = matriculaRepository.obter(id);
        garantirNaoCancelada(atual);
        PlanoResumoDTO plano = buscarPlanoAtivo(atual.getPlanoId());
        return transacao.execute(status -> gravarRenovacao(id, plano));
    }

    private MatriculaResponseDTO gravarRenovacao(Long id, PlanoResumoDTO plano) {
        // Confere de novo, agora com a linha bloqueada: pode ter sido cancelada nesse meio-tempo
        Matricula matricula = obterNaoCancelada(id);

        // Dentro do prazo, o novo período continua o atual; fora dele, começa hoje
        LocalDate hoje = LocalDate.now();
        LocalDate inicioPeriodo = matricula.estaForaDoPrazo(hoje) ? hoje : matricula.getDataFim();
        matricula.renovar(plano.nome(), inicioPeriodo.plusMonths(plano.duracaoMeses()));

        int proximaParcela = mensalidadeRepository.findByMatriculaIdOrderByNumeroParcela(id).size() + 1;
        gerarMensalidades(matricula, plano, inicioPeriodo, proximaParcela);
        return MatriculaResponseDTO.fromEntity(matricula);
    }

    // Liberar a vaga é o último passo: se falhar, a transação desfaz o cancelamento
    @Transactional
    public void cancelar(Long id) {
        Matricula matricula = obterNaoCancelada(id);
        matricula.cancelar();
        mensalidadeRepository.findByMatriculaIdOrderByNumeroParcela(id).forEach(Mensalidade::cancelarSePendente);
        matriculaRepository.flush();
        planoClient.liberarVaga(matricula.getModalidadeId());
    }

    public PlanoResumoDTO consultarPlano(Long planoId) {
        return planoClient.buscarPlano(planoId);
    }

    private Matricula obterNaoCancelada(Long id) {
        Matricula matricula = matriculaRepository.obterParaAlterar(id);
        garantirNaoCancelada(matricula);
        return matricula;
    }

    private void garantirNaoCancelada(Matricula matricula) {
        if (matricula.estaCancelada()) {
            throw new RegraNegocioException("A matrícula " + matricula.getId() + " está cancelada.");
        }
    }

    private PlanoResumoDTO buscarPlanoAtivo(Long planoId) {
        PlanoResumoDTO plano = planoClient.buscarPlano(planoId);
        if (!Boolean.TRUE.equals(plano.ativo())) {
            throw new RegraNegocioException("O plano '" + plano.nome() + "' não está ativo.");
        }
        return plano;
    }

    private void gerarMensalidades(Matricula matricula, PlanoResumoDTO plano, LocalDate inicio, int primeiraParcela) {
        List<Mensalidade> parcelas = new ArrayList<>();
        for (int mes = 0; mes < plano.duracaoMeses(); mes++) {
            parcelas.add(new Mensalidade(matricula, primeiraParcela + mes, plano.valorMensal(), inicio.plusMonths(mes)));
        }
        mensalidadeRepository.saveAllAndFlush(parcelas);
    }

    // Compensação: a vaga fica em outro banco, e o rollback daqui não a devolve
    private void devolverVagaReservada(Long modalidadeId) {
        try {
            planoClient.liberarVaga(modalidadeId);
            log.warn("Compensação: vaga devolvida na modalidade ID={}", modalidadeId);
        } catch (RuntimeException ex) {
            log.error("Compensação falhou: devolver manualmente 1 vaga na modalidade ID={}", modalidadeId, ex);
        }
    }
}
