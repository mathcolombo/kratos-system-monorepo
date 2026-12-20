package br.edu.pos.kratos.matriculas.repository;

import br.edu.pos.kratos.matriculas.model.CheckIn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CheckInRepository extends JpaRepository<CheckIn, Long> {
    List<CheckIn> findByMatriculaIdOrderByDataHoraDesc(Long matriculaId);
}
