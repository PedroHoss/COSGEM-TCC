
package controllers;

import models.Pessoa;
import models.Perfil;
import models.StatusPessoa;

import play.mvc.Controller;

public class Logins extends Controller {

	public static void form() {

		render();
	}

	public static void logar(String email, String senha) {

		if (email == null || email.trim().isEmpty() || senha == null || senha.trim().isEmpty()) {

			flash.error("E-MAIL OU SENHA INVÁLIDOS. TENTE NOVAMENTE!");

			form();
			return;
		}

		email = email.trim();

		Pessoa pessoa = Pessoa.buscarUsuario(email, senha);

		if (pessoa == null) {

			flash.error("E-MAIL OU SENHA INVÁLIDOS. TENTE NOVAMENTE!");

			form();
			return;
		}

		if (pessoa.status != StatusPessoa.ATIVO) {

			session.clear();

			flash.error("E-MAIL OU SENHA INVÁLIDOS. TENTE NOVAMENTE!");

			form();
			return;
		}

		boolean perfilValido = pessoa.perfil == Perfil.SOLICITANTE || pessoa.perfil == Perfil.ADMINISTRADOR;

		if (!perfilValido) {

			session.clear();

			flash.error("NÃO FOI POSSÍVEL AUTENTICAR O USUÁRIO!");

			form();
			return;
		}

		session.clear();

		session.put("usuarioLogado", pessoa.email);

		session.put("perfilUsuario", pessoa.perfil.name());

		flash.success("LOGIN REALIZADO COM SUCESSO!");

		Solicitacoes.listar(null, null, null, null, null);
	}

	public static void sair() {

		session.clear();

		flash.success("SESSÃO ENCERRADA COM SUCESSO!");

		form();
	}
}
