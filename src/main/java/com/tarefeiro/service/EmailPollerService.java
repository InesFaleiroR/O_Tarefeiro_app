package com.tarefeiro.service;

/**
 * Serviço responsável por verificar caixas de email via IMAP
 * e converter emails em Eventos/Tarefas no sistema.
 */
public interface EmailPollerService {

    /**
     * Executa a verificação periódica de todos os utilizadores com
     * configuração de email ativa.
     */
    void verificarTodosUtilizadores();

    /**
     * Verifica a caixa de email de um utilizador específico.
     *
     * @param utilizadorId ID do utilizador
     * @return número de emails processados nesta verificação
     */
    int verificarUtilizador(Long utilizadorId);
}
