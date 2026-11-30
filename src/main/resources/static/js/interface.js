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
