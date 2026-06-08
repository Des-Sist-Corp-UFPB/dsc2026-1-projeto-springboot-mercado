package br.ufpb.dsc.floricultura.controller;

import br.ufpb.dsc.floricultura.domain.MotivoSaidaEstoque;
import br.ufpb.dsc.floricultura.dto.SaidaEstoqueForm;
import br.ufpb.dsc.floricultura.service.ProdutoFloralService;
import jakarta.validation.Valid;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/estoque")
public class EstoqueController {

    private final ProdutoFloralService produtoFloralService;

    public EstoqueController(ProdutoFloralService produtoFloralService) {
        this.produtoFloralService = produtoFloralService;
    }

    @GetMapping("/saida")
    public String formularioSaida(Model model) {
        if (!model.containsAttribute("formSaida")) {
            model.addAttribute("formSaida", new SaidaEstoqueForm(null, null, null, LocalDate.now(), null));
        }
        model.addAttribute("produtos", produtoFloralService.listarTodos());
        model.addAttribute("motivosSaida", MotivoSaidaEstoque.values());
        model.addAttribute("titulo", "Saida de Estoque");
        return "estoque/saida";
    }

    @PostMapping("/saida")
    public String registrarSaida(
            @Valid @ModelAttribute("formSaida") SaidaEstoqueForm formSaida,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!bindingResult.hasFieldErrors("produtoId") && formSaida.produtoId() != null) {
            try {
                Integer estoqueAtual = produtoFloralService.buscarPorId(formSaida.produtoId()).getQuantidadeEstoque();
                if (formSaida.quantidade() != null && estoqueAtual != null && formSaida.quantidade() > estoqueAtual) {
                    bindingResult.rejectValue("quantidade", "saida.quantidade.maior.estoque",
                            "A quantidade informada nao pode ser maior que o estoque disponivel.");
                }
            } catch (Exception ignored) {
                // A validacao de produto inexistente ja sera tratada no service.
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("produtos", produtoFloralService.listarTodos());
            model.addAttribute("motivosSaida", MotivoSaidaEstoque.values());
            model.addAttribute("titulo", "Saida de Estoque");
            return "estoque/saida";
        }

        try {
            produtoFloralService.registrarSaida(formSaida);
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("saida.invalida", ex.getMessage());
            model.addAttribute("produtos", produtoFloralService.listarTodos());
            model.addAttribute("motivosSaida", MotivoSaidaEstoque.values());
            model.addAttribute("titulo", "Saida de Estoque");
            return "estoque/saida";
        }

        redirectAttributes.addFlashAttribute("mensagemSucesso", "Saida registrada com sucesso.");
        return "redirect:/produtos-florais/" + formSaida.produtoId();
    }
}
