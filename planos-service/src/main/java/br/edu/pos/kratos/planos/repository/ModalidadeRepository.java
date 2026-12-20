package br.edu.pos.kratos.planos.repository;

import br.edu.pos.kratos.planos.model.Modalidade;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ModalidadeRepository extends JpaRepository<Modalidade, Long> {

    // Traz o instrutor na mesma consulta, em vez de uma consulta por modalidade
    @Override
    @EntityGraph(attributePaths = "instrutor")
    List<Modalidade> findAll();

    // SELECT ... FOR UPDATE: outras alterações na mesma modalidade esperam esta terminar
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM Modalidade m WHERE m.id = :id")
    Optional<Modalidade> buscarParaAlterar(Long id);

    // Verifica e ocupa a vaga em um único UPDATE. O banco executa um por vez na mesma linha,
    // então dois pedidos simultâneos, mesmo em instâncias diferentes, não ocupam a mesma vaga.
    // Retorna 0 quando a modalidade não existe ou está lotada.
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE Modalidade m SET m.vagasOcupadas = m.vagasOcupadas + 1
            WHERE m.id = :id AND m.vagasOcupadas < m.limiteVagas
            """)
    int reservarVaga(Long id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE Modalidade m SET m.vagasOcupadas = m.vagasOcupadas - 1
            WHERE m.id = :id AND m.vagasOcupadas > 0
            """)
    int liberarVaga(Long id);
}
