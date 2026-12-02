package br.edu.unoesc.pince.cadastro;

import br.edu.unoesc.pince.dominio.RegraNegocioException;
import java.util.Arrays;
import java.util.List;

/** Catalogo fechado: nenhum nome de tabela ou coluna vem do navegador. */
public enum TipoCadastro {
  /** Categorias de produto. */
  CATEGORIA(
      "categoria",
      "Categorias",
      true,
      true,
      "ADMINISTRADOR",
      t("nome", "Nome", 60),
      o("descricao", "Descrição", 255)),
  /** Unidades de medida (sigla e nome). */
  UNIDADE(
      "unidade_medida",
      "Unidades de medida",
      true,
      true,
      "ADMINISTRADOR",
      t("sigla", "Sigla", 10),
      t("nome", "Nome", 50)),
  /** Posições físicas no almoxarifado. */
  LOCALIZACAO(
      "localizacao",
      "Localizações",
      false,
      false,
      "ADMINISTRADOR",
      t("galpao", "Galpão", 50),
      t("corredor", "Corredor", 30),
      t("prateleira", "Prateleira", 30),
      t("posicao", "Posição", 30)),
  /** Setores que recebem materiais, com centro de custo. */
  SETOR(
      "setor",
      "Setores",
      false,
      false,
      "ADMINISTRADOR",
      t("nome", "Nome", 100),
      t("centro_custo", "Centro de custo", 10)),
  /** Estados (unidades federativas). */
  ESTADO(
      "estado",
      "Estados",
      false,
      false,
      "ADMINISTRADOR",
      t("nome", "Nome", 50),
      t("sigla", "UF", 2)),
  /** Cidades, ligadas a um estado. */
  CIDADE(
      "cidade",
      "Cidades",
      false,
      false,
      "ADMINISTRADOR",
      t("nome", "Nome", 100),
      fk("id_estado", "Estado", "estado")),
  /** Bairros, ligados a uma cidade. */
  BAIRRO(
      "bairro",
      "Bairros",
      false,
      false,
      "ADMINISTRADOR",
      t("nome", "Nome", 100),
      fk("id_cidade", "Cidade", "cidade")),
  /** Códigos de endereçamento postal; a chave é o próprio CEP. */
  CEP(
      "cep",
      "CEPs",
      false,
      false,
      "ADMINISTRADOR",
      t("codigo_cep", "CEP sem pontuação", 8),
      t("logradouro", "Logradouro", 120),
      fk("id_bairro", "Bairro", "bairro")),
  /** Fornecedores de materiais, identificados por CNPJ. */
  FORNECEDOR(
      "fornecedor",
      "Fornecedores",
      true,
      true,
      "OPERADOR",
      t("cnpj", "CNPJ sem pontuação", 14),
      t("nome", "Nome", 100),
      t("descricao", "Descrição", 500)),
  /** Telefones de contato dos fornecedores. */
  TELEFONE(
      "telefone_fornecedor",
      "Telefones de fornecedores",
      true,
      true,
      "OPERADOR",
      fk("id_fornecedor", "Fornecedor", "fornecedor"),
      t("tipo", "Tipo", 20),
      t("numero", "Número", 20)),
  /** E-mails de contato dos fornecedores. */
  EMAIL(
      "email_fornecedor",
      "E-mails de fornecedores",
      true,
      true,
      "OPERADOR",
      fk("id_fornecedor", "Fornecedor", "fornecedor"),
      t("email", "E-mail", 100)),
  /** Endereços dos fornecedores. */
  ENDERECO(
      "endereco_fornecedor",
      "Endereços de fornecedores",
      true,
      true,
      "OPERADOR",
      fk("id_fornecedor", "Fornecedor", "fornecedor"),
      new Campo("codigo_cep", "CEP", Tipo.TEXTO, true, 8, "cep"),
      o("numero", "Número", 20),
      o("complemento", "Complemento", 50)),
  /** Produtos controlados no estoque, com estoque mínimo e localização padrão. */
  PRODUTO(
      "produto",
      "Produtos",
      true,
      true,
      "OPERADOR",
      t("nome", "Nome", 100),
      t("descricao", "Descrição", 255),
      t("codigo_barras", "Código de barras", 50),
      new Campo("estoque_minimo", "Estoque mínimo", Tipo.QUANTIDADE, true, 0, null),
      fk("id_categoria", "Categoria", "categoria"),
      fk("id_unidade_medida", "Unidade", "unidade_medida"),
      fk("id_localizacao", "Localização padrão", "localizacao")),
  /** Lotes de cada produto, com fabricação, vencimento e posição física. */
  LOTE(
      "lote",
      "Lotes",
      true,
      false,
      "OPERADOR",
      t("numero_lote", "Número do lote", 50),
      new Campo("data_fabricacao", "Fabricação", Tipo.DATA, false, 0, null),
      new Campo("data_de_vencimento", "Vencimento", Tipo.DATA, false, 0, null),
      fk("id_produto", "Produto", "produto"),
      fk("id_localizacao", "Localização física", "localizacao"));

  /** Tipo de dado de um campo de formulário. */
  public enum Tipo {
    /** Texto livre, com tamanho máximo. */
    TEXTO,
    /** Número inteiro ou identificador de outro cadastro. */
    INTEIRO,
    /** Quantidade decimal. */
    QUANTIDADE,
    /** Data sem horário. */
    DATA
  }

  /**
   * Descrição de um campo de cadastro.
   *
   * @param nome nome da coluna no banco
   * @param rotulo texto exibido ao usuário
   * @param tipo tipo de dado
   * @param obrigatorio se o preenchimento é obrigatório
   * @param limite tamanho máximo, para campos de texto
   * @param referencia cadastro referenciado, ou {@code null}
   */
  public record Campo(
      String nome, String rotulo, Tipo tipo, boolean obrigatorio, int limite, String referencia) {}

  private final String tabela, titulo, perfil;
  private final boolean editar, excluir;
  private final List<Campo> campos;

  TipoCadastro(
      String tabela,
      String titulo,
      boolean editar,
      boolean excluir,
      String perfil,
      Campo... campos) {
    this.tabela = tabela;
    this.titulo = titulo;
    this.editar = editar;
    this.excluir = excluir;
    this.perfil = perfil;
    this.campos = List.of(campos);
  }

  /**
   * @return nome da tabela no banco
   */
  public String getTabela() {
    return tabela;
  }

  /**
   * @return título exibido ao usuário
   */
  public String getTitulo() {
    return titulo;
  }

  /**
   * @return perfil mínimo exigido para operar o cadastro
   */
  public String getPerfil() {
    return perfil;
  }

  /**
   * @return {@code true} se os registros podem ser alterados
   */
  public boolean isEditar() {
    return editar;
  }

  /**
   * @return {@code true} se os registros podem ser excluídos
   */
  public boolean isExcluir() {
    return excluir;
  }

  /**
   * @return campos do formulário, na ordem de exibição
   */
  public List<Campo> getCampos() {
    return campos;
  }

  /**
   * Agrupamento exibido na página de cadastros.
   *
   * @return nome do grupo
   */
  public String getGrupo() {
    return switch (this) {
      case PRODUTO, LOTE, CATEGORIA, UNIDADE, LOCALIZACAO -> "Estoque";
      case FORNECEDOR, TELEFONE, EMAIL, ENDERECO -> "Fornecedores";
      case SETOR -> "Organização";
      case ESTADO, CIDADE, BAIRRO, CEP -> "Endereços";
    };
  }

  /**
   * Texto curto que explica o cadastro na página inicial de cadastros.
   *
   * @return descrição do cadastro
   */
  public String getDescricao() {
    return switch (this) {
      case PRODUTO -> "Materiais controlados, mínimo e localização padrão.";
      case LOTE -> "Lotes de cada produto, validade e posição física.";
      case CATEGORIA -> "Agrupamentos usados em consultas e relatórios.";
      case UNIDADE -> "Unidades de medida como pacote, litro ou metro.";
      case LOCALIZACAO -> "Galpão, corredor, prateleira e posição.";
      case FORNECEDOR -> "Empresas que fornecem os materiais.";
      case TELEFONE -> "Telefones de contato dos fornecedores.";
      case EMAIL -> "E-mails de contato dos fornecedores.";
      case ENDERECO -> "Endereços dos fornecedores.";
      case SETOR -> "Setores que recebem materiais e seus centros de custo.";
      case ESTADO -> "Unidades federativas.";
      case CIDADE -> "Cidades de cada estado.";
      case BAIRRO -> "Bairros de cada cidade.";
      case CEP -> "CEPs e logradouros.";
    };
  }

  /**
   * @return nome da coluna que identifica o registro
   */
  public String getChave() {
    return this == CEP ? "codigo_cep" : "id";
  }

  /**
   * Localiza um cadastro pelo nome da tabela.
   *
   * @param nome nome da tabela, como aparece na rota
   * @return cadastro correspondente
   * @throws RegraNegocioException se não existir
   */
  public static TipoCadastro porNome(String nome) {
    return Arrays.stream(values())
        .filter(t -> t.tabela.equals(nome))
        .findFirst()
        .orElseThrow(() -> new RegraNegocioException("Cadastro inexistente."));
  }

  private static Campo t(String n, String r, int l) {
    return new Campo(n, r, Tipo.TEXTO, true, l, null);
  }

  private static Campo o(String n, String r, int l) {
    return new Campo(n, r, Tipo.TEXTO, false, l, null);
  }

  private static Campo fk(String n, String r, String ref) {
    return new Campo(n, r, Tipo.INTEIRO, true, 0, ref);
  }
}
