package br.edu.pos.kratos.matriculas.repository;

import br.edu.pos.kratos.matriculas.exception.RecursoNaoEncontradoException;
import br.edu.pos.kratos.matriculas.model.Matricula;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface MatriculaRepository extends JpaRepository<Matricula, Long> {

    List<Matricula> findByCodigoAluno(String codigoAluno);

    // SELECT ... FOR UPDATE: duas alterações na mesma matrícula não acontecem juntas,
    // o que evita, por exemplo, devolver a vaga duas vezes em um cancelamento repetido
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM Matricula m WHERE m.id = :id")
    Optional<Matricula> buscarParaAlterar(Long id);

    default Matricula obter(Long id) {
        return findById(id).orElseThrow(() -> naoEncontrada(id));
    }

    default Matricula obterParaAlterar(Long id) {
        return buscarParaAlterar(id).orElseThrow(() -> naoEncontrada(id));
    }

    private static RecursoNaoEncontradoException naoEncontrada(Long id) {
        return new RecursoNaoEncontradoException("Matrícula não encontrada com ID: " + id);
    }
}
