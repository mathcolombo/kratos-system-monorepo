package br.edu.pos.kratos.planos.repository;

import br.edu.pos.kratos.planos.model.Plano;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanoRepository extends JpaRepository<Plano, Long> {
}
