document.addEventListener("DOMContentLoaded", () => {
  const path = location.pathname;
  document.querySelectorAll(".topbar a[href]").forEach((link) => {
    const url = new URL(link.href, location.href);
    if (
      url.pathname === path ||
      (url.pathname === "/cadastros" && path.startsWith("/cadastros/")) ||
      (url.pathname === "/pedidos" && path.startsWith("/pedidos/"))
    ) {
      link.setAttribute("aria-current", "page");
      if (link.closest(".more-menu"))
        document.querySelector(".more summary")?.classList.add("active");
    }
  });
  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape")
      document.querySelectorAll(".more[open]").forEach((menu) => {
        menu.open = false;
        menu.querySelector("summary").focus();
      });
  });
  document.addEventListener("click", (event) => {
    document.querySelectorAll(".more[open]").forEach((menu) => {
      if (!menu.contains(event.target)) menu.open = false;
    });
  });
  restaurarFormulario();
  confirmacoesEEnvioUnico();
  movimentacao();
  pedidoNovo();
  pedidoDetalhe();
  relatorios();

  const search = document.querySelector("[data-busca-vinculos]");
  if (search) {
    const rows = [...document.querySelectorAll("[data-vinculo]")];
    const normalize = (text) =>
      text
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .toLocaleLowerCase("pt-BR");
    search.addEventListener("input", () => {
      const terms = normalize(search.value).trim().split(/\s+/);
      let count = 0;
      rows.forEach((row) => {
        row.hidden = !terms.every((term) =>
          normalize(row.textContent).includes(term),
        );
        if (!row.hidden) count++;
      });
      document.querySelector("[data-total-visivel]").textContent = count;
      document.querySelector("[data-sem-resultado]").hidden = count !== 0;
    });
  }
});

/** Após um erro de validação, devolve ao formulário os valores enviados. */
function restaurarFormulario() {
  const dados = document.getElementById("reenvio-formulario");
  if (!dados) return;
  let campos;
  try {
    campos = JSON.parse(dados.dataset.campos || "{}");
  } catch {
    return;
  }
  const acao = dados.dataset.acao;
  const ocultosIgnorados = new Set(["_csrf", "chave"]);
  const candidatos = [...document.querySelectorAll("form[method='post'], form[method='POST']")]
    .filter((form) => new URL(form.action, location.href).pathname === acao);
  const form =
    candidatos.find((f) =>
      [...f.querySelectorAll("input[type='hidden'][name]")]
        .filter((i) => !ocultosIgnorados.has(i.name))
        .every((i) => !(i.name in campos) || campos[i.name] === i.value),
    ) || candidatos[0];
  if (!form) return;
  for (const [nome, valor] of Object.entries(campos)) {
    const campo = form.elements.namedItem(nome);
    if (!campo || campo.type === "hidden" || campo.type === "password") continue;
    if (campo.type === "checkbox") campo.checked = valor === campo.value;
    else campo.value = valor;
    campo.dispatchEvent(new Event("change", { bubbles: true }));
  }
  if (form.matches("[data-form-item]") && campos.item) iniciarEdicaoItem(form, campos);
  const alerta = document.querySelector(".mensagem-erro");
  alerta?.focus({ preventScroll: true });
  form.scrollIntoView({ block: "center" });
}

/** Pede confirmação em ações irreversíveis e impede o clique duplo em envios. */
function confirmacoesEEnvioUnico() {
  document.addEventListener("submit", (event) => {
    const form = event.target;
    const mensagem = form.dataset.confirmar;
    if (mensagem && !confirm(mensagem)) {
      event.preventDefault();
      return;
    }
    if (form.method.toLowerCase() !== "post" || event.defaultPrevented) return;
    if (form.dataset.enviando) {
      event.preventDefault();
      return;
    }
    form.dataset.enviando = "1";
    form.querySelectorAll("button:not([type='button'])").forEach((b) => (b.disabled = true));
    setTimeout(() => {
      delete form.dataset.enviando;
      form.querySelectorAll("button").forEach((b) => (b.disabled = false));
    }, 8000);
  });
  // Ao voltar pelo histórico, a página restaurada não pode ficar com botões travados.
  window.addEventListener("pageshow", () =>
    document.querySelectorAll("form[data-enviando]").forEach((f) => {
      delete f.dataset.enviando;
      f.querySelectorAll("button").forEach((b) => (b.disabled = false));
    }),
  );
}

/** Entrada/saída: valor só na entrada e aviso de lançamento repetido. */
function movimentacao() {
  const form = document.querySelector("[data-movimentacao]");
  if (!form) return;
  const tipo = form.elements.tipo;
  const rotuloValor = form.querySelector("[data-somente-entrada]");
  const valor = form.elements.valor;
  const atualizar = () => {
    const entrada = tipo.value === "E";
    rotuloValor.hidden = !entrada;
    valor.required = entrada;
    if (!entrada) valor.value = "";
  };
  tipo.addEventListener("change", atualizar);
  atualizar();

  const CHAVE = "pince:ultimaMovimentacao";
  const assinatura = () =>
    ["tipo", "lote", "setor", "quantidade", "valor"].map((n) => form.elements[n].value).join("|");
  form.addEventListener(
    "submit",
    (event) => {
      let anterior = null;
      try {
        anterior = JSON.parse(sessionStorage.getItem(CHAVE) || "null");
      } catch {}
      const atual = assinatura();
      if (
        anterior &&
        anterior.assinatura === atual &&
        Date.now() - anterior.instante < 10 * 60 * 1000 &&
        !confirm(
          "Uma movimentação idêntica (mesmo lote, setor e quantidade) foi registrada há poucos minutos. Registrar novamente?",
        )
      ) {
        event.preventDefault();
        event.stopImmediatePropagation();
        return;
      }
      try {
        sessionStorage.setItem(CHAVE, JSON.stringify({ assinatura: atual, instante: Date.now() }));
      } catch {}
    },
    true,
  );
  // Se o servidor recusou o envio, a tentativa não conta como lançamento.
  if (document.querySelector(".mensagem-erro")) {
    try {
      sessionStorage.removeItem(CHAVE);
    } catch {}
  }
}

/** Novo pedido: só produtos do fornecedor escolhido, com preço sugerido. */
function pedidoNovo() {
  const form = document.querySelector("[data-filtro-fornecedor]");
  if (!form) return;
  const vinculos = (form.dataset.vinculos || "")
    .split(",")
    .filter(Boolean)
    .map((v) => {
      const [produto, fornecedor, preco] = v.split(":");
      return { produto, fornecedor, preco };
    });
  const fornecedor = form.elements.fornecedor;
  const produto = form.elements.produto;
  const preco = form.elements.preco;
  const opcoes = [...produto.options].slice(1);
  const vazio = produto.options[0];
  const filtrar = () => {
    const doFornecedor = vinculos.filter((v) => v.fornecedor === fornecedor.value);
    const ids = new Set(doFornecedor.map((v) => v.produto));
    opcoes.forEach((o) => {
      o.hidden = o.disabled = !ids.has(o.value);
    });
    if (produto.selectedOptions[0]?.disabled) produto.value = "";
    vazio.textContent = !fornecedor.value
      ? "Selecione o fornecedor primeiro"
      : ids.size
        ? "Selecione"
        : "Nenhum produto vinculado a este fornecedor";
  };
  const sugerir = () => {
    const v = vinculos.find((x) => x.fornecedor === fornecedor.value && x.produto === produto.value);
    if (v && !preco.value) preco.value = v.preco.replace(".", ",");
  };
  fornecedor.addEventListener("change", filtrar);
  produto.addEventListener("change", sugerir);
  filtrar();
}

function iniciarEdicaoItem(form, dados) {
  form.elements.namedItem("item").value = dados.item;
  form.elements.produto.value = dados.produto;
  form.elements.quantidade.value = dados.quantidade;
  form.elements.preco.value = dados.preco;
  form.querySelector("[data-titulo-item]").textContent = `Editar item ${dados.item}`;
  form.querySelector("[data-botao-item]").textContent = "Salvar alterações";
  form.querySelector("[data-cancelar-edicao]").hidden = false;
}

/** Detalhe do pedido: edição de itens e lotes compatíveis com o item recebido. */
function pedidoDetalhe() {
  const formItem = document.querySelector("[data-form-item]");
  if (formItem) {
    document.querySelectorAll("[data-editar-item]").forEach((botao) =>
      botao.addEventListener("click", () => {
        iniciarEdicaoItem(formItem, botao.dataset);
        formItem.scrollIntoView({ block: "center" });
        formItem.elements.quantidade.focus();
      }),
    );
    formItem.querySelector("[data-cancelar-edicao]").addEventListener("click", () => {
      formItem.reset();
      formItem.elements.namedItem("item").value = "";
      formItem.querySelector("[data-titulo-item]").textContent = "Adicionar item";
      formItem.querySelector("[data-botao-item]").textContent = "Adicionar item";
      formItem.querySelector("[data-cancelar-edicao]").hidden = true;
    });
    const produto = formItem.elements.produto;
    produto.addEventListener("change", () => {
      const preco = produto.selectedOptions[0]?.dataset.preco;
      if (preco && !formItem.elements.namedItem("item").value) formItem.elements.preco.value = preco;
    });
  }

  const receber = document.querySelector("[data-recebimento]");
  if (receber) {
    const item = receber.elements.namedItem("item");
    const lote = receber.elements.lote;
    const quantidade = receber.elements.quantidade;
    const lotes = [...lote.options].slice(1);
    const atualizar = () => {
      const escolhido = item.selectedOptions[0];
      const produto = escolhido?.dataset.produto;
      let visiveis = 0;
      lotes.forEach((o) => {
        const ok = Boolean(produto) && o.dataset.produto === produto;
        o.hidden = o.disabled = !ok;
        if (ok) visiveis++;
      });
      if (lote.selectedOptions[0]?.disabled) lote.value = "";
      lote.options[0].textContent = !produto
        ? "Selecione o item primeiro"
        : visiveis
          ? "Selecione"
          : "Nenhum lote deste produto: cadastre um lote";
      if (visiveis === 1) lote.value = lotes.find((o) => !o.disabled).value;
      if (produto && !quantidade.value) quantidade.value = escolhido.dataset.pendente;
    };
    item.addEventListener("change", () => {
      quantidade.value = "";
      atualizar();
    });
    atualizar();
  }
}

/** Relatórios: período e setor só aparecem onde se aplicam. */
function relatorios() {
  const codigo = document.querySelector("[data-relatorio]");
  if (!codigo) return;
  const atualizar = () => {
    const periodo = codigo.value === "saidas" || codigo.value === "consumo";
    document.querySelectorAll("[data-somente-periodo]").forEach((rotulo) => {
      rotulo.hidden = !periodo;
      rotulo.querySelectorAll("input, select").forEach((c) => (c.disabled = !periodo));
    });
  };
  codigo.addEventListener("change", atualizar);
  atualizar();
}
