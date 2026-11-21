
package models;

import javax.persistence.Entity;

import play.data.validation.MaxSize;
import play.data.validation.Required;
import play.db.jpa.Model;

@Entity
public class TipoServico extends Model {

    @Required(message = "INFORME O NOME DO TIPO DE SERVIÇO.")
    @MaxSize(
        value = 100,
        message = "O NOME DEVE TER NO MÁXIMO 100 CARACTERES."
    )
    public String nome;

    @Override
    public String toString() {
        return nome;
    }
}
