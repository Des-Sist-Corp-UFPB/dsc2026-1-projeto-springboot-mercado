(function () {
    function formatarMoeda(valor) {
        if (valor === null || valor === undefined || Number.isNaN(Number(valor))) {
            return "0,00";
        }
        return Number(valor).toLocaleString("pt-BR", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    }

    function initSaidaEstoque() {
        const produtoSelect = document.getElementById("produtoId");
        const quantidadeInput = document.getElementById("quantidade");
        const form = document.getElementById("formSaidaEstoque");
        const metaBox = document.getElementById("produtoMeta");

        if (!produtoSelect || !quantidadeInput || !form) {
            return;
        }

        const metaEstoque = document.getElementById("metaEstoque");
        const metaCusto = document.getElementById("metaCusto");
        const metaVenda = document.getElementById("metaVenda");
        const metaCategoria = document.getElementById("metaCategoria");
        const quantidadeHint = document.getElementById("quantidadeHint");

        let estoqueDisponivel = null;

        function validarQuantidade() {
            if (estoqueDisponivel === null) {
                quantidadeInput.setCustomValidity("");
                return true;
            }
            const valor = Number(quantidadeInput.value || "0");
            if (valor > estoqueDisponivel) {
                quantidadeInput.setCustomValidity("A quantidade nao pode ser maior que o estoque disponivel.");
                quantidadeHint.textContent = "Quantidade maxima permitida: " + estoqueDisponivel + ".";
                return false;
            }
            quantidadeInput.setCustomValidity("");
            quantidadeHint.textContent = "Quantidade maxima permitida: " + estoqueDisponivel + ".";
            return true;
        }

        async function carregarMetaProduto(produtoId) {
            if (!produtoId) {
                metaBox.hidden = true;
                estoqueDisponivel = null;
                quantidadeInput.removeAttribute("max");
                quantidadeInput.setCustomValidity("");
                return;
            }
            try {
                const response = await fetch("/api/produtos/" + produtoId + "/estoque", {
                    headers: { "Accept": "application/json" }
                });
                if (!response.ok) {
                    throw new Error("Falha ao carregar o estoque");
                }
                const data = await response.json();
                estoqueDisponivel = Number(data.estoqueAtual || 0);
                quantidadeInput.max = String(estoqueDisponivel);
                metaEstoque.textContent = String(estoqueDisponivel);
                metaCusto.textContent = formatarMoeda(data.precoCusto);
                metaVenda.textContent = formatarMoeda(data.precoVenda);
                metaCategoria.textContent = data.categoria || "-";
                metaBox.hidden = false;
                validarQuantidade();
            } catch (_err) {
                metaBox.hidden = true;
                estoqueDisponivel = null;
                quantidadeInput.removeAttribute("max");
                quantidadeInput.setCustomValidity("Nao foi possivel validar o estoque agora.");
            }
        }

        produtoSelect.addEventListener("change", function () {
            carregarMetaProduto(produtoSelect.value);
        });

        quantidadeInput.addEventListener("input", validarQuantidade);

        form.addEventListener("submit", function (event) {
            if (!validarQuantidade()) {
                event.preventDefault();
                quantidadeInput.reportValidity();
            }
        });

        if (produtoSelect.value) {
            carregarMetaProduto(produtoSelect.value);
        }
    }

    function initCatalogoFiltros() {
        const buscaInput = document.getElementById("filtroNomeProduto");
        const pills = Array.from(document.querySelectorAll(".catalogo-filtro-pill"));
        const linhas = Array.from(document.querySelectorAll("#lista-produtos-florais tr[data-produto-nome]"));

        if (!buscaInput || pills.length === 0 || linhas.length === 0) {
            return;
        }

        let categoriaAtiva = "TODOS";

        function aplicarFiltros() {
            const termo = (buscaInput.value || "").toLowerCase().trim();
            linhas.forEach(function (linha) {
                const nome = (linha.dataset.produtoNome || "").toLowerCase();
                const categoria = (linha.dataset.produtoCategoria || "").toUpperCase();
                const okNome = termo.length === 0 || nome.includes(termo);
                const okCategoria = categoriaAtiva === "TODOS" || categoria === categoriaAtiva;
                linha.style.display = okNome && okCategoria ? "" : "none";
            });
        }

        buscaInput.addEventListener("input", aplicarFiltros);

        pills.forEach(function (pill) {
            pill.addEventListener("click", function () {
                pills.forEach(function (item) { item.classList.remove("ativo"); });
                pill.classList.add("ativo");
                categoriaAtiva = (pill.dataset.categoria || "TODOS").toUpperCase();
                aplicarFiltros();
            });
        });

        aplicarFiltros();
    }

    document.addEventListener("DOMContentLoaded", function () {
        initSaidaEstoque();
        initCatalogoFiltros();
    });
})();
