package br.edu.unoesc.pince;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.springframework.stereotype.Service;
import br.edu.unoesc.pince.ResultadosConsulta.*;

@Service
public class ConsultaService {
    public static final int TAMANHO_PAGINA = 20;
    private final ConsultaRepository repository;

    public ConsultaService(ConsultaRepository repository) { this.repository = repository; }
    public String nomeBanco() { return repository.nomeBanco(); }
    public Pagina<Produto> consultarProdutos(String busca, boolean baixo, long pagina) {
        return repository.produtos(normalizarBusca(busca), baixo, Math.max(1, pagina), TAMANHO_PAGINA);
    }
    public Pagina<Fornecedor> consultarFornecedores(String busca, long pagina) {
        return repository.fornecedores(normalizarBusca(busca), Math.max(1, pagina), TAMANHO_PAGINA);
    }
    public Pagina<Categoria> consultarCategorias(long pagina) {
        return repository.categorias(Math.max(1, pagina), TAMANHO_PAGINA);
    }
    public Pagina<Movimentacao> consultarMovimentacoes(String tipo, String inicio, String fim, long pagina) {
        tipo = tipo == null ? "" : tipo.trim();
        if (!tipo.isEmpty() && !tipo.equals("E") && !tipo.equals("S")) {
            throw new IllegalArgumentException("Selecione todos os tipos, entrada ou saída.");
        }
        LocalDate de = lerData(inicio);
        LocalDate ate = lerData(fim);
        validarPeriodo(de, ate);
        return repository.movimentacoes(tipo, de, ate, Math.max(1, pagina), TAMANHO_PAGINA);
    }
    public void validarPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio != null && fim != null && inicio.isAfter(fim)) {
            throw new IllegalArgumentException("A data inicial não pode ser posterior à data final.");
        }
    }
    private LocalDate lerData(String texto) {
        if (texto == null || texto.isBlank()) return null;
        try {
            LocalDate data = LocalDate.parse(texto.trim());
            if (data.getYear() < 1 || data.getYear() > 9999) {
                throw new IllegalArgumentException("Informe datas entre os anos 0001 e 9999.");
            }
            return data;
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Informe datas válidas no formato ano-mês-dia.");
        }
    }
    private String normalizarBusca(String texto) {
        String busca = texto == null ? "" : texto.trim();
        if (busca.length() > 100) throw new IllegalArgumentException("A busca deve ter no máximo 100 caracteres.");
        return busca;
    }
}
