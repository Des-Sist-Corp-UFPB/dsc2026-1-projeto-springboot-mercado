-- Adiciona campos financeiros e de vendas para calculo real do dashboard.

ALTER TABLE produto
    ADD COLUMN preco_custo NUMERIC(10,2) NOT NULL DEFAULT 0,
    ADD COLUMN quantidade_vendida INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN quantidade_vendida_mes_anterior INTEGER NOT NULL DEFAULT 0;

ALTER TABLE produto
    ADD CONSTRAINT chk_produto_preco_custo_nonneg CHECK (preco_custo >= 0),
    ADD CONSTRAINT chk_produto_qtd_vendida_nonneg CHECK (quantidade_vendida >= 0),
    ADD CONSTRAINT chk_produto_qtd_vendida_mes_anterior_nonneg CHECK (quantidade_vendida_mes_anterior >= 0);

COMMENT ON COLUMN produto.preco_custo IS 'Preco de custo unitario do item';
COMMENT ON COLUMN produto.quantidade_vendida IS 'Quantidade vendida no mes atual';
COMMENT ON COLUMN produto.quantidade_vendida_mes_anterior IS 'Quantidade vendida no mes anterior';
