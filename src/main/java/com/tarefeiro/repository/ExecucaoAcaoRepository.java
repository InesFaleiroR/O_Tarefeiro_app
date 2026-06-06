package com.tarefeiro.repository;

import com.tarefeiro.enums.EstadoExecucao;
import com.tarefeiro.model.ExecucaoAcao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExecucaoAcaoRepository extends JpaRepository<ExecucaoAcao, Long> {

    Optional<ExecucaoAcao> findByUuid(UUID uuid);

    Page<ExecucaoAcao> findByUtilizadorIdOrderByIniciadoEmDesc(Long utilizadorId, Pageable pageable);

    List<ExecucaoAcao> findByRegraIdAndEstado(Long regraId, EstadoExecucao estado);

    long countByUtilizadorIdAndEstado(Long utilizadorId, EstadoExecucao estado);

    @Query("SELECT e FROM ExecucaoAcao e WHERE e.utilizador.id = :uid ORDER BY e.iniciadoEm DESC")
    List<ExecucaoAcao> findRecentes(@Param("uid") Long utilizadorId, Pageable pageable);

    long countByEstado(EstadoExecucao estado);

    // CORRIGIDO: JOIN FETCH regra para evitar LazyInitializationException no template admin
    @Query("SELECT e FROM ExecucaoAcao e JOIN FETCH e.regra ORDER BY e.iniciadoEm DESC")
    List<ExecucaoAcao> findTop20WithRegraOrderByIniciadoEmDesc(Pageable pageable);

    // Mantido por compatibilidade — usa JOIN FETCH internamente para evitar lazy load
    @Query("SELECT e FROM ExecucaoAcao e JOIN FETCH e.regra ORDER BY e.iniciadoEm DESC")
    List<ExecucaoAcao> findTop20ByOrderByIniciadoEmDesc();
}
