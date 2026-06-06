package com.tarefeiro.repository;

import com.tarefeiro.model.Tarefa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TarefaRepository extends JpaRepository<Tarefa, Long> {

    List<Tarefa> findByUtilizadorIdOrderByPrioridadeAscCriadoEmDesc(Long utilizadorId);

    List<Tarefa> findByUtilizadorIdAndEstadoOrderByCriadoEmDesc(Long utilizadorId, String estado);

    List<Tarefa> findByUtilizadorIdAndCategoriaOrderByPrioridadeAscCriadoEmDesc(Long utilizadorId, String categoria);

    long countByUtilizadorIdAndEstado(Long utilizadorId, String estado);

    long countByUtilizadorId(Long utilizadorId);

    @Query("SELECT t FROM Tarefa t WHERE t.utilizador.id = :uid AND t.prazo < CURRENT_DATE AND t.estado != 'CONCLUIDA' ORDER BY t.prazo ASC")
    List<Tarefa> findAtrasadas(@Param("uid") Long utilizadorId);

    @Query("SELECT t FROM Tarefa t WHERE t.utilizador.id = :uid AND (LOWER(t.titulo) LIKE %:q% OR LOWER(t.descricao) LIKE %:q%)")
    List<Tarefa> pesquisar(@Param("uid") Long utilizadorId, @Param("q") String query);
}
