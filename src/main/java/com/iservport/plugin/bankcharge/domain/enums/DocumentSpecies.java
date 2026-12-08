package com.iservport.plugin.bankcharge.domain.enums;

/** Shared business meanings, never provider wire values. Providers map and validate support explicitly. */
public enum DocumentSpecies {
    DUPLICATA_MERCANTIL, DUPLICATA_RURAL, NOTA_PROMISSORIA, NOTA_PROMISSORIA_RURAL,
    NOTA_DE_SEGUROS, RECIBO, LETRA_DE_CAMBIO, NOTA_DE_DEBITO, DUPLICATA_DE_SERVICO,
    OUTROS, BOLETO_PROPOSTA, CARTAO_DE_CREDITO, BOLETO_DEPOSITO
}
