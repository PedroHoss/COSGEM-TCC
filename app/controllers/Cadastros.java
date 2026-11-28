package controllers;

import java.util.Arrays;
import java.util.List;

import models.Pessoa;
import models.Perfil;
import models.StatusPessoa;

import play.mvc.Controller;

import utils.Senhas;

public class Cadastros extends Controller {

    private static final List<String> CURSOS = Arrays.asList(

        "Informática",
        "Administração",
        "Eletrotécnica",
        "Licenciatura em Física",
        "Tecnologia em Energias Renováveis"
    );

    public static void form() {

        List<String> cursos = CURSOS;

        render(cursos);
    }

    public static void salvar(
            String nome,
            String matricula,
            String curso,
            String cep,
            String cidade,
            String uf,
            String senha,
            String confirmacao) {

        if (!"POST".equals(request.method)) {

            forbidden();
        }

        checkAuthenticity();

        nome = nome == null ? "" : nome.trim();

        matricula = matricula == null ? "" : matricula.trim();

        curso = curso == null ? "" : curso.trim();

        cep = cep == null ? "" : cep.replace("-", "").trim();

        cidade = cidade == null ? "" : cidade.trim();

        uf = uf == null ? "" : uf.trim();


        // VALIDAÇÃO DO NOME

        if (nome.isEmpty()) {

            validation.addError(
                "nome",
                "INFORME O NOME COMPLETO!"
            );

        } else if (nome.length() < 3 || nome.length() > 150) {

            validation.addError(
                "nome",
                "INFORME UM NOME VÁLIDO!"
            );
        }


        // VALIDAÇÃO DA MATRÍCULA

        if (matricula.isEmpty()) {

            validation.addError(
                "matricula",
                "INFORME A MATRÍCULA!"
            );

        } else if (!matricula.matches("[0-9]{14}")) {

            validation.addError(
                "matricula",
                "A MATRÍCULA DEVE POSSUIR 14 DÍGITOS!"
            );

        } else if (Pessoa.count(
                "matricula = ?1", matricula) > 0) {

            validation.addError(
                "matricula",
                "MATRÍCULA JÁ CADASTRADA!"
            );
        }


        // VALIDAÇÃO DO CURSO

        if (curso.isEmpty()) {

            validation.addError(
                "curso",
                "SELECIONE UM CURSO!"
            );

        } else if (!CURSOS.contains(curso)) {

            validation.addError(
                "curso",
                "SELECIONE UM CURSO VÁLIDO!"
            );
        }


        // VALIDAÇÃO DO CEP

        if (cep.isEmpty()) {

            validation.addError(
                "cep",
                "INFORME O CEP!"
            );

        } else if (!cep.matches("[0-9]{8}")) {

            validation.addError(
                "cep",
                "O CEP DEVE POSSUIR 8 DÍGITOS!"
            );

        } else if (cidade.isEmpty() || uf.isEmpty()) {

            validation.addError(
                "cep",
                "REALIZE A CONSULTA DO CEP!"
            );

        } else if (cidade.length() > 100
                || !uf.matches(
                    "AC|AL|AP|AM|BA|CE|DF|ES|GO|MA|MT|MS|"
                    + "MG|PA|PB|PR|PE|PI|RJ|RN|RS|RO|RR|"
                    + "SC|SP|SE|TO"
                )) {

            validation.addError(
                "cep",
                "OS DADOS DO CEP SÃO INVÁLIDOS!"
            );
        }


        // VALIDAÇÃO DA SENHA

        if (senha == null || senha.trim().isEmpty()) {

            validation.addError(
                "senha",
                "INFORME UMA SENHA!"
            );

        } else if (senha.length() < 6
                || senha.length() > 128) {

            validation.addError(
                "senha",
                "A SENHA DEVE POSSUIR ENTRE 6 E 128 CARACTERES!"
            );
        }


        // VALIDAÇÃO DA CONFIRMAÇÃO

        if (confirmacao == null
                || confirmacao.trim().isEmpty()) {

            validation.addError(
                "confirmacao",
                "CONFIRME SUA SENHA!"
            );

        } else if (senha == null
                || !senha.equals(confirmacao)) {

            validation.addError(
                "confirmacao",
                "AS SENHAS INFORMADAS NÃO COINCIDEM!"
            );
        }


        // VERIFICAÇÃO DOS ERROS

        if (validation.hasErrors()) {

            List<String> cursos = CURSOS;

            renderTemplate(
                "Cadastros/form.html",
                cursos,
                nome,
                matricula,
                curso,
                cep,
                cidade,
                uf
            );

            return;
        }


        // CADASTRO DO ALUNO

        Pessoa aluno = new Pessoa();

        aluno.nome = nome;

        aluno.matricula = matricula;

        aluno.curso = curso;

        aluno.cep = cep;

        aluno.cidade = cidade;

        aluno.uf = uf;

        aluno.senha = Senhas.gerar(senha);

        aluno.perfil = Perfil.SOLICITANTE;

        aluno.status = StatusPessoa.ATIVO;

        aluno.save();


        flash.success(
            "CADASTRO REALIZADO COM SUCESSO! FAÇA SEU LOGIN."
        );

        Logins.form();
    }
}