package br.ufpb.dsc.floricultura.dto;

import java.math.BigDecimal;

public record ProdutoEstoqueResponse(
        Long produtoId,
        Integer estoqueAtual,
        BigDecimal precoCusto,
        BigDecimal precoVenda,
        String categoria
) {
}
