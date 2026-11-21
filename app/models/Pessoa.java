
package models;

import java.util.Locale;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;

import play.data.validation.Email;
import play.data.validation.MaxSize;
import play.data.validation.Required;
import play.db.jpa.Model;

@Entity
public class Pessoa extends Model {

	@Required
	@Email
	@MaxSize(255)
	public String email;

	@Required
	public String senha;

	@Required
	@Enumerated(EnumType.STRING)
	public Perfil perfil;

	@Required
	@Enumerated(EnumType.STRING)
	public StatusPessoa status;

	public Pessoa() {

		this.status = StatusPessoa.ATIVO;

		this.perfil = Perfil.SOLICITANTE;
	}

	public static boolean existeUsuario(String email, String senha) {

		Pessoa pessoa = buscarUsuario(email, senha);

		return pessoa != null;
	}

	public static Pessoa buscarUsuario(String email, String senha) {

		if (email == null || senha == null) {

			return null;
		}

		String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);

		if (emailNormalizado.isEmpty() || senha.trim().isEmpty()) {

			return null;
		}

		Pessoa pessoa = Pessoa
				.find("lower(email) = ?1 and senha = ?2 and status = ?3", emailNormalizado, senha, StatusPessoa.ATIVO)
				.first();

		if (pessoa == null) {
			return null;
		}

		if (pessoa.perfil != Perfil.SOLICITANTE && pessoa.perfil != Perfil.ADMINISTRADOR) {

			return null;
		}

		return pessoa;
	}
}
