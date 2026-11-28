
package controllers;

import models.Pessoa;
import models.Perfil;
import models.StatusPessoa;

import play.mvc.Controller;

public class Logins extends Controller {

    public static void form() {

        render();
    }

    public static void logar(String matricula, String senha) {

        if (!"POST".equals(request.method)) {

            forbidden();
        }

        checkAuthenticity();

        if (matricula == null || matricula.trim().isEmpty()
                || senha == null || senha.trim().isEmpty()) {

            flash.error(
                "MATRÍCULA OU SENHA INVÁLIDOS. TENTE NOVAMENTE!"
            );

            form();
            return;
        }

        matricula = matricula.trim();

        Pessoa pessoa = Pessoa.buscarUsuario(matricula, senha);

        if (pessoa == null) {

            flash.error(
                "MATRÍCULA OU SENHA INVÁLIDOS. TENTE NOVAMENTE!"
            );

            form();
            return;
        }

        if (pessoa.status != StatusPessoa.ATIVO) {

            session.clear();

            flash.error("USUÁRIO INATIVO!");

            form();
            return;
        }

        boolean perfilValido =
            pessoa.perfil == Perfil.SOLICITANTE
            || pessoa.perfil == Perfil.ADMINISTRADOR;

        if (!perfilValido) {

            session.clear();

            flash.error(
                "NÃO FOI POSSÍVEL AUTENTICAR O USUÁRIO!"
            );

            form();
            return;
        }

        session.clear();

        session.put("usuarioLogado", pessoa.matricula);

        session.put("perfilUsuario", pessoa.perfil.name());

        session.put("nomeUsuario", pessoa.nome);

        flash.success("LOGIN REALIZADO COM SUCESSO!");

        Solicitacoes.listar(null, null, null, null, null);
    }

    public static void sair() {

        session.clear();

        flash.success("SESSÃO ENCERRADA COM SUCESSO!");

        form();
    }
}