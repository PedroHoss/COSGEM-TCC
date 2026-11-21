package models;

import java.util.Date;
import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import play.data.validation.Required;
import play.db.jpa.Model;

@Entity
public class HistoricoSolicitacao extends Model {

    @Required
    @ManyToOne
    public Solicitacao solicitacao;

    @Required
    public String evento;

    public String statusAnterior;

    public String statusNovo;

    public String responsavel;

    @Temporal(TemporalType.TIMESTAMP)
    public Date dataHora;

    public HistoricoSolicitacao() {
        this.dataHora = new Date();
    }
}
