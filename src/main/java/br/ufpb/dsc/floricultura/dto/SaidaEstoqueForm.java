package br.ufpb.dsc.floricultura.dto;

import br.ufpb.dsc.floricultura.domain.MotivoSaidaEstoque;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record SaidaEstoqueForm(
        @NotNull(message = "Selecione um produto")
        Long produtoId,

        @NotNull(message = "Informe a quantidade")
        @Min(value = 1, message = "A quantidade deve ser no minimo 1")
        Integer quantidade,

        @NotNull(message = "Selecione o motivo da saida")
        MotivoSaidaEstoque motivo,

        @NotNull(message = "Informe a data da saida")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate dataSaida,

        @Size(max = 1000, message = "Observacoes podem ter no maximo 1000 caracteres")
        String observacoes
) {
}
