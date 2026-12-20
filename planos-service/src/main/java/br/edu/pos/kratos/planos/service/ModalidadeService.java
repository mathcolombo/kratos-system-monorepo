package br.edu.pos.kratos.planos.service;

import br.edu.pos.kratos.planos.config.InstanciaInfo;
import br.edu.pos.kratos.planos.dto.ModalidadeRequestDTO;
import br.edu.pos.kratos.planos.dto.ModalidadeResponseDTO;
import br.edu.pos.kratos.planos.exception.RecursoNaoEncontradoException;
import br.edu.pos.kratos.planos.exception.RegraNegocioException;
import br.edu.pos.kratos.planos.model.Instrutor;
import br.edu.pos.kratos.planos.model.Modalidade;
import br.edu.pos.kratos.planos.repository.InstrutorRepository;
import br.edu.pos.kratos.planos.repository.ModalidadeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ModalidadeService {

    private static final Logger log = LoggerFactory.getLogger(ModalidadeService.class);

    private final ModalidadeRepository repository;
    private final InstrutorRepository instrutorRepository;
    private final InstanciaInfo instancia;

    public ModalidadeService(ModalidadeRepository repository,
                             InstrutorRepository instrutorRepository,
                             InstanciaInfo instancia) {
        this.repository = repository;
        this.instrutorRepository = instrutorRepository;
        this.instancia = instancia;
    }

    @Transactional(readOnly = true)
    public List<ModalidadeResponseDTO> listarTodas() {
        return repository.findAll().stream()
                .map(modalidade -> ModalidadeResponseDTO.fromEntity(modalidade, instancia.origem()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ModalidadeResponseDTO buscarPorId(Long id) {
        log.info("[{}] Buscando modalidade ID={}", instancia.origem(), id);
        return ModalidadeResponseDTO.fromEntity(localizar(id), instancia.origem());
    }

    @Transactional
    public ModalidadeResponseDTO criar(ModalidadeRequestDTO dto) {
        Modalidade nova = new Modalidade(dto.nome(), dto.limiteVagas(), localizarInstrutor(dto.instrutorId()));
        return ModalidadeResponseDTO.fromEntity(repository.save(nova), instancia.origem());
    }

    @Transactional
    public ModalidadeResponseDTO atualizar(Long id, ModalidadeRequestDTO dto) {
        Modalidade modalidade = localizarParaAlterar(id);
        if (dto.limiteVagas() < modalidade.getVagasOcupadas()) {
            throw new RegraNegocioException("O limite não pode ser menor que as vagas já ocupadas ("
                    + modalidade.getVagasOcupadas() + ").");
        }
        modalidade.setNome(dto.nome());
        modalidade.setLimiteVagas(dto.limiteVagas());
        modalidade.setInstrutor(localizarInstrutor(dto.instrutorId()));
        return ModalidadeResponseDTO.fromEntity(repository.save(modalidade), instancia.origem());
    }

    @Transactional
    public ModalidadeResponseDTO reservarVaga(Long id) {
        boolean reservou = repository.reservarVaga(id) == 1;
        Modalidade modalidade = localizar(id);
        if (!reservou) {
            throw new RegraNegocioException("A modalidade '" + modalidade.getNome() + "' não tem vagas disponíveis.");
        }
        log.info("[{}] Vaga reservada na modalidade ID={}. Restantes: {}",
                instancia.origem(), id, modalidade.getVagasDisponiveis());
        return ModalidadeResponseDTO.fromEntity(modalidade, instancia.origem());
    }

    @Transactional
    public ModalidadeResponseDTO liberarVaga(Long id) {
        boolean liberou = repository.liberarVaga(id) == 1;
        Modalidade modalidade = localizar(id);
        if (!liberou) {
            throw new RegraNegocioException("A modalidade '" + modalidade.getNome() + "' não tem vagas ocupadas.");
        }
        log.info("[{}] Vaga liberada na modalidade ID={}. Restantes: {}",
                instancia.origem(), id, modalidade.getVagasDisponiveis());
        return ModalidadeResponseDTO.fromEntity(modalidade, instancia.origem());
    }

    @Transactional
    public void deletar(Long id) {
        Modalidade modalidade = localizarParaAlterar(id);
        if (modalidade.getVagasOcupadas() > 0) {
            throw new RegraNegocioException("A modalidade '" + modalidade.getNome()
                    + "' tem alunos matriculados e não pode ser excluída.");
        }
        repository.delete(modalidade);
    }

    private Modalidade localizar(Long id) {
        return repository.findById(id).orElseThrow(() -> naoEncontrada(id));
    }

    private Modalidade localizarParaAlterar(Long id) {
        return repository.buscarParaAlterar(id).orElseThrow(() -> naoEncontrada(id));
    }

    private RecursoNaoEncontradoException naoEncontrada(Long id) {
        return new RecursoNaoEncontradoException("Modalidade não encontrada com ID: " + id);
    }

    private Instrutor localizarInstrutor(Long id) {
        return instrutorRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Instrutor não encontrado com ID: " + id));
    }
}
