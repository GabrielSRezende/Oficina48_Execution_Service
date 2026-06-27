package br.com.oficina48.domain.saga;

public enum DiagnosticoSagaStatus {
    RECEBIDO,
    EM_PROCESSAMENTO,
    DIAGNOSTICO_CONCLUIDO,
    CALLBACK_PENDENTE,
    CONCLUIDO,
    FALHA_TECNICA,
    FALHA_NEGOCIO
}
