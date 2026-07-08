package br.com.oficina48.application.dto;

import br.com.oficina48.domain.enums.MotivoErro;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;

public record ComunicarErroRequest(@NotNull MotivoErro motivoErro, @Nullable String descricaoAdicional) {
}
