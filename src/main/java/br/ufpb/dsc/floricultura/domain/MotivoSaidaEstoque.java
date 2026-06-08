package br.ufpb.dsc.floricultura.domain;

public enum MotivoSaidaEstoque {
    VENDA("Venda"),
    PERDA_DETERIORACAO("Perda/Deterioracao"),
    DEVOLUCAO_FORNECEDOR("Devolucao ao Fornecedor"),
    USO_INTERNO("Uso interno"),
    AJUSTE_INVENTARIO("Ajuste de inventario");

    private final String descricao;

    MotivoSaidaEstoque(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
