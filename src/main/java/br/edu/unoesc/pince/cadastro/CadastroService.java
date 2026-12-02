package br.edu.unoesc.pince.cadastro;

import br.edu.unoesc.pince.Pagina;
import br.edu.unoesc.pince.dominio.*;
import br.edu.unoesc.pince.seguranca.Acesso;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Casos de uso dos cadastros descritos por {@link TipoCadastro}.
 *
 * <p>Cada operação confere o perfil exigido pelo tipo de cadastro antes de validar os campos e
 * delegar a gravação ao {@link CadastroRepository}.
 */
@Service
public class CadastroService {
  private final CadastroRepository repo;
  private final Acesso acesso;

  /**
   * @param repo acesso ao banco
   * @param acesso verificador do perfil do usuário autenticado
   */
  public CadastroService(CadastroRepository repo, Acesso acesso) {
    this.repo = repo;
    this.acesso = acesso;
  }

  /**
   * @return cadastros que o usuário autenticado pode abrir (todos, para o administrador)
   */
  public List<TipoCadastro> permitidos() {
    var u = acesso.atual();
    return Arrays.stream(TipoCadastro.values())
        .filter(t -> u.perfil().equals("ADMINISTRADOR") || u.perfil().equals(t.getPerfil()))
        .toList();
  }

  /**
   * Lista os registros de um cadastro com paginação.
   *
   * @param tipo cadastro consultado
   * @param pagina página desejada
   * @return página de registros
   * @throws org.springframework.security.access.AccessDeniedException se o perfil não permitir
   */
  @Transactional(
      readOnly = true,
      isolation = org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
  public Pagina<Map<String, Object>> listar(TipoCadastro tipo, long pagina) {
    acesso.exigir(tipo.getPerfil());
    return repo.listar(tipo, pagina);
  }

  /**
   * Busca um registro para edição.
   *
   * @param tipo cadastro consultado
   * @param id chave do registro, em texto
   * @return colunas do registro
   * @throws RegraNegocioException se o código for inválido ou o registro não existir
   */
  public Map<String, Object> buscar(TipoCadastro tipo, String id) {
    acesso.exigir(tipo.getPerfil());
    return repo.buscar(tipo, chave(tipo, id), false);
  }

  /**
   * Carrega as opções das listas de seleção dos campos que referenciam outros cadastros.
   *
   * @param tipo cadastro cujo formulário será exibido
   * @return opções ({@code id} e {@code nome}) por nome de campo
   */
  public Map<String, List<Map<String, Object>>> opcoes(TipoCadastro tipo) {
    acesso.exigir(tipo.getPerfil());
    var opcoes = new LinkedHashMap<String, List<Map<String, Object>>>();
    for (var campo : tipo.getCampos())
      if (campo.referencia() != null) opcoes.put(campo.nome(), repo.opcoes(campo.referencia()));
    return opcoes;
  }

  /**
   * Nomes legíveis das referências de cada campo, indexados pelo código em texto, para exibir
   * "Papelaria" em vez de "1" nas listagens.
   */
  /**
   * Nomes legíveis das referências de cada campo, indexados pelo código em texto, para exibir
   * "Papelaria" em vez de "1" nas listagens.
   *
   * @param tipo cadastro exibido
   * @return nomes por campo e por código
   */
  public Map<String, Map<String, Object>> nomesReferencias(TipoCadastro tipo) {
    var nomes = new LinkedHashMap<String, Map<String, Object>>();
    opcoes(tipo)
        .forEach(
            (campo, lista) -> {
              var porId = new HashMap<String, Object>();
              lista.forEach(o -> porId.put(String.valueOf(o.get("id")), o.get("nome")));
              nomes.put(campo, porId);
            });
    return nomes;
  }

  /**
   * Valida e grava um registro novo ou alterado.
   *
   * @param tipo cadastro alterado
   * @param id chave do registro; vazio para inclusão
   * @param formulario valores enviados pelo formulário
   * @throws RegraNegocioException se o cadastro não permitir a operação ou se algum campo for inválido
   */
  @Transactional
  public void salvar(TipoCadastro tipo, String id, Map<String, String> formulario) {
    acesso.exigir(tipo.getPerfil());
    Object chave = id == null || id.isBlank() ? null : chave(tipo, id);
    if (chave != null && !tipo.isEditar())
      throw new RegraNegocioException("Este cadastro permite somente inclusão e consulta.");
    var valores = new LinkedHashMap<String, Object>();
    for (var campo : tipo.getCampos()) {
      String texto = formulario.get(campo.nome());
      Object valor = null;
      if (texto == null || texto.isBlank()) {
        if (campo.obrigatorio())
          throw new RegraNegocioException(campo.rotulo() + " é obrigatório.");
      } else
        try {
          valor =
              switch (campo.tipo()) {
                case TEXTO -> Validacao.texto(texto, campo.rotulo(), campo.limite());
                case INTEIRO -> Validacao.identificador(Integer.valueOf(texto), campo.rotulo());
                case QUANTIDADE ->
                    Validacao.decimal(
                        Validacao.numero(texto, campo.rotulo()), campo.rotulo(), 14, 3, true);
                case DATA -> LocalDate.parse(texto);
              };
        } catch (IllegalArgumentException | java.time.format.DateTimeParseException ex) {
          throw new RegraNegocioException(campo.rotulo() + " possui formato inválido.");
        }
      if (campo.referencia() != null && !repo.existe(campo.referencia(), valor))
        throw new RegraNegocioException(campo.rotulo() + " não encontrado.");
      valores.put(campo.nome(), valor);
    }
    if (tipo == TipoCadastro.ESTADO) {
      String uf = valores.get("sigla").toString().toUpperCase(Locale.ROOT);
      if (!uf.matches("[A-Z]{2}")) throw new RegraNegocioException("UF deve ter duas letras.");
      valores.put("sigla", uf);
    }
    if (tipo == TipoCadastro.CEP && !valores.get("codigo_cep").toString().matches("[0-9]{8}"))
      throw new RegraNegocioException("CEP deve ter oito dígitos.");
    if (tipo == TipoCadastro.EMAIL
        && !valores.get("email").toString().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
      throw new RegraNegocioException("E-mail inválido.");
    if (tipo == TipoCadastro.FORNECEDOR) {
      String cnpj = valores.get("cnpj").toString().toUpperCase(Locale.ROOT);
      validarCnpj(cnpj);
      valores.put("cnpj", cnpj);
    }
    if (tipo == TipoCadastro.LOTE
        && valores.get("data_fabricacao") instanceof LocalDate fabricacao
        && valores.get("data_de_vencimento") instanceof LocalDate vencimento
        && fabricacao.isAfter(vencimento))
      throw new RegraNegocioException(
          "A data de vencimento não pode ser anterior à data de fabricação.");
    if (tipo == TipoCadastro.LOTE)
      Validacao.periodo(
          (LocalDate) valores.get("data_fabricacao"),
          (LocalDate) valores.get("data_de_vencimento"));
    if (chave != null) {
      var anterior = repo.buscar(tipo, chave, true);
      if (tipo == TipoCadastro.PRODUTO
          && !Objects.equals(anterior.get("id_unidade_medida"), valores.get("id_unidade_medida"))
          && repo.temMovimentosProduto((Integer) chave))
        throw new RegraNegocioException(
            "Não é permitido trocar a unidade de um produto com movimentações.");
      if (tipo == TipoCadastro.LOTE
          && !Objects.equals(anterior.get("id_produto"), valores.get("id_produto")))
        throw new RegraNegocioException(
            "Não é permitido trocar o produto de um lote já cadastrado. Crie outro lote.");
    }
    repo.salvar(tipo, chave, valores);
  }

  /**
   * Exclui um registro, se o cadastro permitir exclusão.
   *
   * @param tipo cadastro alterado
   * @param id chave do registro
   * @throws RegraNegocioException se a exclusão não for permitida ou o registro não existir
   */
  @Transactional
  public void excluir(TipoCadastro tipo, String id) {
    acesso.exigir(tipo.getPerfil());
    if (!tipo.isExcluir()) throw new RegraNegocioException("Exclusão não permitida.");
    repo.excluir(tipo, chave(tipo, id));
  }

  private Object chave(TipoCadastro tipo, String id) {
    if (tipo == TipoCadastro.CEP) return id;
    try {
      return Validacao.identificador(Integer.valueOf(id), "Código");
    } catch (NumberFormatException ex) {
      throw new RegraNegocioException("Código inválido.");
    }
  }

  /**
   * Valida um CNPJ de 14 caracteres (inclusive o formato alfanumérico), sem pontuação, conferindo
   * os dois dígitos verificadores.
   *
   * @param cnpj CNPJ em maiúsculas e sem máscara
   * @throws RegraNegocioException se o formato ou os dígitos verificadores forem inválidos
   */
  public static void validarCnpj(String cnpj) {
    if (!cnpj.matches("[A-Z0-9]{12}[0-9]{2}") || cnpj.matches("(.)\\1{13}"))
      throw new RegraNegocioException("CNPJ inválido. Use 14 caracteres sem pontuação.");
    for (int pos = 12; pos < 14; pos++) {
      int soma = 0, peso = 2;
      for (int i = pos - 1; i >= 0; i--) {
        soma += (cnpj.charAt(i) - 48) * peso;
        if (++peso > 9) peso = 2;
      }
      int dig = soma % 11 < 2 ? 0 : 11 - soma % 11;
      if (dig != cnpj.charAt(pos) - 48)
        throw new RegraNegocioException("Dígitos verificadores do CNPJ inválidos.");
    }
  }
}
