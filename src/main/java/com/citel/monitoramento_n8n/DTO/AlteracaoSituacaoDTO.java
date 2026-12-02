package com.citel.monitoramento_n8n.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Request do PATCH /integracoes/{codigoIntegracao}/{codigoCliente}/situacao.
 *
 * O código vai direto para o CADINT.INT_ATIVO_. Quem pode escolher cada um depende do perfil: USR define S ou N;
 * DEV e ADM também definem D e B.
 */
public record AlteracaoSituacaoDTO(

        @Schema(example = "S", allowableValues = {"S", "N", "D", "B"},
                description = "S = ATIVO, N = INATIVO, D = EM DESENVOLVIMENTO e B = BETA (estas duas só DEV e ADM).")
        @NotNull(message = "situacao é obrigatória")
        @Pattern(regexp = "[SNDBsndb]", message = "situacao deve ser S (ativo), N (inativo), D (em desenvolvimento) ou B (beta)")
        String situacao
) {
}
