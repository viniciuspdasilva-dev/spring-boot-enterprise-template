package br.io.git.template.domain.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record HardwareDTO(
        @NotBlank(message = "A descrição do componente não pode ser vazia.")
        String description,
        @NotBlank(message = "A categoria (ex: GPU, CPU, RAM) é obrigatória.")
        String categoria,
        @NotNull(message = "O preço é obrigatório.")
        @Min(value = 1, message = "O preço deve ser maior que zero.")
        BigDecimal precoBase
) {
}
