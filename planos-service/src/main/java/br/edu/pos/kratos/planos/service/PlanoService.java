package br.edu.pos.kratos.planos.service;

import br.edu.pos.kratos.planos.config.InstanciaInfo;
import br.edu.pos.kratos.planos.dto.PlanoRequestDTO;
import br.edu.pos.kratos.planos.dto.PlanoResponseDTO;
import br.edu.pos.kratos.planos.exception.RecursoNaoEncontradoException;
import br.edu.pos.kratos.planos.model.Plano;
import br.edu.pos.kratos.planos.repository.PlanoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlanoService {

    private static final Logger log = LoggerFactory.getLogger(PlanoService.class);

    private final PlanoRepository repository;
    private final InstanciaInfo instancia;

    public PlanoService(PlanoRepository repository, InstanciaInfo instancia) {
        this.repository = repository;
        this.instancia = instancia;
    }

    @Transactional(readOnly = true)
    public List<PlanoResponseDTO> listarTodos() {
        log.info("[{}] Listando todos os planos", instancia.origem());
        return repository.findAll().stream()
                .map(plano -> PlanoResponseDTO.fromEntity(plano, instancia.origem()))
                .toList();
    }

    @Transactional(readOnly = true)
    public PlanoResponseDTO buscarPorId(Long id) {
        log.info("[{}] Buscando plano ID={}", instancia.origem(), id);
        return PlanoResponseDTO.fromEntity(localizar(id), instancia.origem());
    }

    @Transactional
    public PlanoResponseDTO criar(PlanoRequestDTO dto) {
        Plano salvo = repository.save(
                new Plano(dto.nome(), dto.valorMensal(), dto.duracaoMeses(), dto.ativo()));
        log.info("[{}] Plano criado com ID={}", instancia.origem(), salvo.getId());
        return PlanoResponseDTO.fromEntity(salvo, instancia.origem());
    }

    @Transactional
    public PlanoResponseDTO atualizar(Long id, PlanoRequestDTO dto) {
        Plano plano = localizar(id);
        plano.setNome(dto.nome());
        plano.setValorMensal(dto.valorMensal());
        plano.setDuracaoMeses(dto.duracaoMeses());
        plano.setAtivo(dto.ativo());
        return PlanoResponseDTO.fromEntity(repository.save(plano), instancia.origem());
    }

    @Transactional
    public void deletar(Long id) {
        repository.delete(localizar(id));
    }

    private Plano localizar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano não encontrado com ID: " + id));
    }
}
