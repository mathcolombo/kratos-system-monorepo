package br.edu.pos.kratos.planos.service;

import br.edu.pos.kratos.planos.dto.InstrutorRequestDTO;
import br.edu.pos.kratos.planos.dto.InstrutorResponseDTO;
import br.edu.pos.kratos.planos.exception.RecursoNaoEncontradoException;
import br.edu.pos.kratos.planos.model.Instrutor;
import br.edu.pos.kratos.planos.repository.InstrutorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InstrutorService {

    private final InstrutorRepository repository;

    public InstrutorService(InstrutorRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<InstrutorResponseDTO> listarTodos() {
        return repository.findAll().stream()
                .map(InstrutorResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public InstrutorResponseDTO buscarPorId(Long id) {
        return InstrutorResponseDTO.fromEntity(localizar(id));
    }

    @Transactional
    public InstrutorResponseDTO criar(InstrutorRequestDTO dto) {
        return InstrutorResponseDTO.fromEntity(
                repository.save(new Instrutor(dto.nome(), dto.cref(), dto.especialidade())));
    }

    @Transactional
    public InstrutorResponseDTO atualizar(Long id, InstrutorRequestDTO dto) {
        Instrutor instrutor = localizar(id);
        instrutor.setNome(dto.nome());
        instrutor.setCref(dto.cref());
        instrutor.setEspecialidade(dto.especialidade());
        return InstrutorResponseDTO.fromEntity(repository.save(instrutor));
    }

    @Transactional
    public void deletar(Long id) {
        repository.delete(localizar(id));
    }

    private Instrutor localizar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Instrutor não encontrado com ID: " + id));
    }
}
