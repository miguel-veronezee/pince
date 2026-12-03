package br.edu.unoesc.pince.persistencia;

import br.edu.unoesc.pince.dominio.Decimal;
import java.sql.Types;
import org.springframework.jdbc.core.SqlParameterValue;

/** Converte decimais da aplicação em parâmetros NUMERIC do PostgreSQL. */
public final class DecimalJdbc {
  private DecimalJdbc() {}

  public static Object parametro(Object valor) {
    if (valor instanceof Decimal decimal)
      return new SqlParameterValue(Types.NUMERIC, decimal.toString());
    return valor;
  }
}
