package br.edu.pos.kratos.matriculas.repository;

import br.edu.pos.kratos.matriculas.model.Mensalidade;
import br.edu.pos.kratos.matriculas.model.StatusMensalidade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MensalidadeRepository extends JpaRepository<Mensalidade, Long> {

    List<Mensalidade> findByMatriculaIdOrderByNumeroParcela(Long matriculaId);

    Optional<Mensalidade> findByIdAndMatriculaId(Long id, Long matriculaId);

    boolean existsByMatriculaIdAndStatusAndDataVencimentoBefore(
            Long matriculaId, StatusMensalidade status, LocalDate data);
}
