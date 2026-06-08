package br.ufpb.dsc.floricultura.controller;

import br.ufpb.dsc.floricultura.domain.ProdutoFloral;
import br.ufpb.dsc.floricultura.dto.ProdutoEstoqueResponse;
import br.ufpb.dsc.floricultura.service.ProdutoFloralService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/produtos")
public class ApiProdutoController {

    private final ProdutoFloralService produtoFloralService;

    public ApiProdutoController(ProdutoFloralService produtoFloralService) {
        this.produtoFloralService = produtoFloralService;
    }

    @GetMapping("/{id}/estoque")
    public ProdutoEstoqueResponse consultarEstoque(@PathVariable Long id) {
        ProdutoFloral produtoFloral = produtoFloralService.buscarPorId(id);
        return new ProdutoEstoqueResponse(
                produtoFloral.getId(),
                produtoFloral.getQuantidadeEstoque(),
                produtoFloral.getPrecoCusto(),
                produtoFloral.getPreco(),
                produtoFloral.getCategoria().getDescricao());
    }
}
