package br.ufpb.dsc.floricultura.repository;

import br.ufpb.dsc.floricultura.domain.MovimentacaoEstoque;
import br.ufpb.dsc.floricultura.domain.ProdutoFloral;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoque, Long> {

    List<MovimentacaoEstoque> findByProdutoOrderByDataMovimentacaoDescIdDesc(ProdutoFloral produto);
}
