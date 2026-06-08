package br.ufpb.dsc.floricultura.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "movimentacao_estoque")
public class MovimentacaoEstoque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id", nullable = false)
    private ProdutoFloral produto;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 10)
    private TipoMovimentacaoEstoque tipo;

    @NotNull
    @Min(1)
    @Column(name = "quantidade", nullable = false)
    private Integer quantidade;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivo", length = 40)
    private MotivoSaidaEstoque motivo;

    @Column(name = "observacoes", length = 1000)
    private String observacoes;

    @NotNull
    @Column(name = "data_movimentacao", nullable = false)
    private LocalDate dataMovimentacao;

    @NotNull
    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @PrePersist
    protected void prePersist() {
        if (this.criadoEm == null) {
            this.criadoEm = Instant.now();
        }
        if (this.dataMovimentacao == null) {
            this.dataMovimentacao = LocalDate.now();
        }
    }

    public Long getId() {
        return id;
    }

    public ProdutoFloral getProduto() {
        return produto;
    }

    public void setProduto(ProdutoFloral produto) {
        this.produto = produto;
    }

    public TipoMovimentacaoEstoque getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimentacaoEstoque tipo) {
        this.tipo = tipo;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public MotivoSaidaEstoque getMotivo() {
        return motivo;
    }

    public void setMotivo(MotivoSaidaEstoque motivo) {
        this.motivo = motivo;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public LocalDate getDataMovimentacao() {
        return dataMovimentacao;
    }

    public void setDataMovimentacao(LocalDate dataMovimentacao) {
        this.dataMovimentacao = dataMovimentacao;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
