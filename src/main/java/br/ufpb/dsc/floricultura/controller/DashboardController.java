package br.ufpb.dsc.floricultura.controller;

import br.ufpb.dsc.floricultura.domain.CategoriaProdutoFloral;
import br.ufpb.dsc.floricultura.domain.ProdutoFloral;
import br.ufpb.dsc.floricultura.service.ProdutoFloralService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final ProdutoFloralService produtoFloralService;

    public DashboardController(ProdutoFloralService produtoFloralService) {
        this.produtoFloralService = produtoFloralService;
    }

    @GetMapping
    public String dashboard(Model model) {
        List<ProdutoFloral> produtos = produtoFloralService.listarTodos();

        List<ProdutoVendaResumo> produtosMaisVendidos = produtos.stream()
            .map(p -> new ProdutoVendaResumo(p.getNome(), valorNaoNulo(p.getQuantidadeVendida()), p.getCategoria()))
                .sorted(Comparator.comparingInt(ProdutoVendaResumo::quantidadeVendida).reversed())
                .limit(5)
                .toList();

        BigDecimal lucroTotal = produtos.stream()
            .map(p -> lucroItem(p.getPreco(), p.getPrecoCusto(), valorNaoNulo(p.getQuantidadeVendida())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal lucroMesAnterior = produtos.stream()
            .map(p -> lucroItem(p.getPreco(), p.getPrecoCusto(), valorNaoNulo(p.getQuantidadeVendidaMesAnterior())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal variacaoPercentual = BigDecimal.ZERO;
        if (lucroMesAnterior.compareTo(BigDecimal.ZERO) > 0) {
            variacaoPercentual = lucroTotal.subtract(lucroMesAnterior)
                    .divide(lucroMesAnterior, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        Map<String, BigDecimal> lucroPorCategoria = calcularLucroPorCategoria(produtos);

        List<ProdutoFloral> estoqueCritico = produtos.stream()
                .filter(p -> p.getQuantidadeEstoque() != null && p.getQuantidadeEstoque() < 5)
                .sorted(Comparator.comparingInt(ProdutoFloral::getQuantidadeEstoque))
                .toList();

        model.addAttribute("titulo", "Dashboard");
        model.addAttribute("lucroTotal", lucroTotal);
        model.addAttribute("variacaoLucro", variacaoPercentual);
        model.addAttribute("produtosMaisVendidos", produtosMaisVendidos);
        model.addAttribute("lucroPorCategoria", lucroPorCategoria);
        model.addAttribute("estoqueCritico", estoqueCritico);

        return "dashboard";
    }

    private Map<String, BigDecimal> calcularLucroPorCategoria(List<ProdutoFloral> produtos) {
        Map<CategoriaProdutoFloral, BigDecimal> acumulado = new EnumMap<>(CategoriaProdutoFloral.class);
        for (CategoriaProdutoFloral categoria : CategoriaProdutoFloral.values()) {
            acumulado.put(categoria, BigDecimal.ZERO);
        }

        for (ProdutoFloral produto : produtos) {
            BigDecimal lucro = lucroItem(produto.getPreco(), produto.getPrecoCusto(), valorNaoNulo(produto.getQuantidadeVendida()));
            acumulado.computeIfPresent(produto.getCategoria(), (k, v) -> v.add(lucro));
        }

        Map<String, BigDecimal> resultado = new LinkedHashMap<>();
        resultado.put("Flores", acumulado.getOrDefault(CategoriaProdutoFloral.FLOR_CORTE, BigDecimal.ZERO));
        resultado.put("Arranjos", acumulado.getOrDefault(CategoriaProdutoFloral.ARRANJO, BigDecimal.ZERO));
        resultado.put("Plantas", acumulado.getOrDefault(CategoriaProdutoFloral.PLANTA, BigDecimal.ZERO));
        resultado.put("Presentes", acumulado.getOrDefault(CategoriaProdutoFloral.PRESENTE, BigDecimal.ZERO));
        resultado.put("Acessórios", acumulado.getOrDefault(CategoriaProdutoFloral.ACESSORIO, BigDecimal.ZERO));
        return resultado;
    }

    private int valorNaoNulo(Integer valor) {
        return valor == null ? 0 : valor;
    }

    private BigDecimal lucroItem(BigDecimal precoVenda, BigDecimal precoCusto, int quantidadeVendida) {
        if (precoVenda == null || precoCusto == null || quantidadeVendida <= 0) {
            return BigDecimal.ZERO;
        }
        return precoVenda.subtract(precoCusto)
                .multiply(new BigDecimal(quantidadeVendida))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public record ProdutoVendaResumo(String nome, int quantidadeVendida, CategoriaProdutoFloral categoria) {
    }
}
