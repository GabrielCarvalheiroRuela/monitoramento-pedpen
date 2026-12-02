package com.citel.monitoramento_n8n.model;

import java.util.Locale;

/**
 * Situação de uma integração (CADINT.INT_ATIVO_, char(1)): S ativo, N inativo, D em desenvolvimento, B beta.
 *
 * O código é o que o banco e a API trocam; o rótulo é o que as pessoas leem — a tela e o LOGINT mostram o
 * rótulo, nunca a sigla.
 */
public enum SituacaoIntegracao {
    ATIVO("S", "ATIVO"),
    INATIVO("N", "INATIVO"),
    EM_DESENVOLVIMENTO("D", "EM DESENVOLVIMENTO", true),
    BETA("B", "BETA", true);

    private final String codigo;
    private final String rotulo;
    private final boolean restrita;

    SituacaoIntegracao(String codigo, String rotulo) {
        this(codigo, rotulo, false);
    }

    SituacaoIntegracao(String codigo, String rotulo, boolean restrita) {
        this.codigo = codigo;
        this.rotulo = rotulo;
        this.restrita = restrita;
    }

    public String codigo() {
        return codigo;
    }

    public String rotulo() {
        return rotulo;
    }

    /**
     * Situação que só DEV e ADM definem (e só eles tiram dela): EM DESENVOLVIMENTO e BETA. O perfil USR só alterna
     * entre ATIVO e INATIVO.
     */
    public boolean restrita() {
        return restrita;
    }

    /** O código (S, N, D ou B) sem diferenciar caixa nem espaços; nulo se não for um dos quatro. */
    public static SituacaoIntegracao deCodigo(String codigo) {
        if (codigo == null) {
            return null;
        }
        String normalizado = codigo.trim().toUpperCase(Locale.ROOT);
        for (SituacaoIntegracao situacao : values()) {
            if (situacao.codigo.equals(normalizado)) {
                return situacao;
            }
        }
        return null;
    }
}
