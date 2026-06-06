package com.tarefeiro.repository;

import com.tarefeiro.model.ConfiguracaoEmail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConfiguracaoEmailRepository extends JpaRepository<ConfiguracaoEmail, Long> {
    Optional<ConfiguracaoEmail> findByUtilizadorId(Long utilizadorId);
    boolean existsByUtilizadorId(Long utilizadorId);

    /**
     * Retorna todas as configurações de email ativas com host IMAP preenchido.
     * Usado pelo EmailPollerService para saber quais utilizadores monitorar.
     */
    @Query("SELECT c FROM ConfiguracaoEmail c " +
           "WHERE c.ativa = true " +
           "  AND c.imapHost IS NOT NULL " +
           "  AND c.imapUsername IS NOT NULL " +
           "  AND c.imapSenha IS NOT NULL " +
           "  AND c.imapSenha <> ''")
    List<ConfiguracaoEmail> findAllAtivasComImap();
}
