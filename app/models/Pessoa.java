
package models;

import javax.persistence.*;

import play.data.validation.Required;
import play.db.jpa.Model;
import utils.Senhas;

@Entity
public class Pessoa extends Model {

    @Required
    @Column(nullable = false, unique = true, length = 14)
    public String matricula;

    public String nome;

    public String curso;

    public String cep;

    public String cidade;

    public String uf;

    @Required
    public String senha;

    @Required
    @Enumerated(EnumType.STRING)
    public Perfil perfil = Perfil.SOLICITANTE;

    @Required
    @Enumerated(EnumType.STRING)
    public StatusPessoa status = StatusPessoa.ATIVO;

    public static boolean existeUsuario(String matricula, String senha) {

        return buscarUsuario(matricula, senha) != null;
    }

    public static Pessoa buscarUsuario(String matricula, String senha) {

        if (matricula == null || senha == null) {
            return null;
        }

        Pessoa pessoa = Pessoa.find(
            "matricula = ?1 and status = ?2",
            matricula.trim(),
            StatusPessoa.ATIVO
        ).first();

        if (pessoa == null || !Senhas.verificar(senha, pessoa.senha)) {
            return null;
        }

        if (pessoa.perfil == Perfil.ADMINISTRADOR ||
            pessoa.perfil == Perfil.SOLICITANTE) {

            return pessoa;
        }

        return null;
    }
}
