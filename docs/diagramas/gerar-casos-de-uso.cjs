// Execute: node docs/diagramas/gerar-casos-de-uso.cjs
// Visão agrupada por perfil dos mesmos casos e permissões de casos-de-uso.puml.
const fs = require('node:fs');
const path = require('node:path');
const grupos = [
  ['Usuário', ['UC01 Autenticar usuário', 'UC06 Consultar estoque', 'UC12 Consultar histórico', 'UC13 Encerrar sessão', 'UC14 Alterar própria senha', 'UC18 Preferências pessoais']],
  ['Operador', ['UC03 Produtos e vínculos', 'UC04 Manter fornecedores', 'UC07 Gerenciar lotes', 'UC08 Registrar entrada', 'UC09 Registrar saída']],
  ['Gestor', ['UC10 Gerenciar pedidos', 'UC19 Receber pedido', 'UC11 Consultar relatórios', 'UC15 Exportar relatório', 'UC16 Auditoria de pedidos']],
  ['Administrador', ['UC02 Cadastros de apoio', 'UC05 Gerenciar usuários', 'UC17 Definir custo inicial', 'UC20 Configurar organização']]
];
let svg = '<svg xmlns="http://www.w3.org/2000/svg" width="1160" height="1120" viewBox="0 0 1160 1120" role="img" aria-labelledby="titulo descricao">';
svg += '<title id="titulo">PINCE — casos de uso por perfil</title><desc id="descricao">Todos os perfis possuem os casos comuns de Usuário. Administrador também executa os casos de Operador e Gestor. Exportar estende consultar relatórios; receber pedido estende gerenciar pedidos.</desc>';
svg += '<rect width="1160" height="1120" fill="#f8fafc"/><g font-family="Arial,sans-serif" fill="#16324f">';
svg += '<text x="40" y="45" font-size="28" font-weight="bold">PINCE — casos de uso por perfil</text>';
svg += '<text x="40" y="76" font-size="16">Todos os perfis herdam Usuário. Administrador também herda Operador e Gestor.</text>';
grupos.forEach(([ator, casos], i) => {
  const x = 30 + (i % 2) * 570, y = 110 + Math.floor(i / 2) * 460;
  svg += `<rect x="${x}" y="${y}" width="550" height="440" rx="12" fill="white" stroke="#b8c8d8"/>`;
  svg += `<text x="${x + 25}" y="${y + 35}" font-size="20" font-weight="bold">${ator}</text>`;
  const ax = x + 75, ay = y + 175;
  svg += `<g stroke="#335777" fill="none" stroke-width="2"><circle cx="${ax}" cy="${ay}" r="14"/><path d="M${ax},${ay+14}v48 m-25,-32h50 m-25,32l-23,34 m23,-34l23,34"/></g>`;
  const passo = casos.length > 5 ? 58 : 67;
  casos.forEach((caso,j) => {
    const cy = y + 80 + j * passo;
    svg += `<path d="M${ax+25},${ay+30} L${x+185},${cy}" stroke="#91a7bc" fill="none"/>`;
    svg += `<ellipse cx="${x+355}" cy="${cy}" rx="170" ry="24" fill="#edf5fc" stroke="#335777"/>`;
    svg += `<text x="${x+355}" y="${cy+5}" font-size="15" text-anchor="middle">${caso}</text>`;
  });
});
svg += '<text x="40" y="1065" font-size="16">UC15 «extend» UC11 (ao solicitar CSV). UC19 «extend» UC10 e «include» UC08 Registrar entrada.</text>';
svg += '<text x="40" y="1092" font-size="15">Autenticação é precondição dos casos protegidos. Fonte UML completa: casos-de-uso.puml.</text></g></svg>';
fs.writeFileSync(path.join(__dirname, 'casos-de-uso-perfis.svg'), svg, 'utf8');
