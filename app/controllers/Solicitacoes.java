
package controllers;

import java.util.List;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.Date;
import java.util.Map;
import java.util.LinkedHashMap;
import java.text.SimpleDateFormat;
import java.text.ParseException;

import models.Solicitacao;
import models.HistoricoSolicitacao;
import models.Status;
import models.TipoServico;
import models.Prioridade;

import play.data.validation.Valid;
import play.mvc.Controller;
import play.mvc.With;

import security.Administrador;
import security.Seguranca;

@With(Seguranca.class)
public class Solicitacoes extends Controller {

	public static void form() {

		if (!Seguranca.temPerfil("SOLICITANTE")) {
			listarSemFiltros();
			return;
		}

		Solicitacao solicitacao = new Solicitacao();
		List<TipoServico> tiposServicos = TipoServico.findAll();

		render(solicitacao, tiposServicos);
	}

	public static void editar(Long id) {

		if (!Seguranca.temPerfil("SOLICITANTE")) {
			listarSemFiltros();
			return;
		}

		Solicitacao solicitacao = Solicitacao.findById(id);

		if (solicitacao == null || solicitacao.status != Status.ABERTA) {
			listarSemFiltros();
			return;
		}

		List<TipoServico> tiposServicos = TipoServico.findAll();

		renderTemplate("Solicitacoes/form.html", solicitacao, tiposServicos);
	}

	public static void listar(String termo, String protocolo, String statusFiltro, String prioridadeFiltro,
			Long tipoServicoId) {

		String perfil = session.get("perfilUsuario");

		boolean apenasAtivas = !"SOLICITANTE".equals(perfil);

		List<Solicitacao> solicitacoes = pesquisarSolicitacoes(termo, protocolo, statusFiltro, prioridadeFiltro,
				tipoServicoId, apenasAtivas, false);

		String mensagemPesquisa = null;

		boolean possuiFiltros = (termo != null && !termo.trim().isEmpty())
				|| (protocolo != null && !protocolo.trim().isEmpty())
				|| (statusFiltro != null && !statusFiltro.trim().isEmpty())
				|| (prioridadeFiltro != null && !prioridadeFiltro.trim().isEmpty()) || tipoServicoId != null;

		if (solicitacoes.isEmpty() && possuiFiltros) {
			mensagemPesquisa = "NENHUMA SOLICITAÇÃO ENCONTRADA COM OS FILTROS INFORMADOS.";
		}

		List<TipoServico> tiposServicos = TipoServico.findAll();

		boolean exibindoHistorico = false;

		renderTemplate("Solicitacoes/listar.html", solicitacoes, termo, protocolo, statusFiltro, prioridadeFiltro,
				tipoServicoId, tiposServicos, mensagemPesquisa, exibindoHistorico);
	}

	public static void historico(String termo, String protocolo, String statusFiltro, String prioridadeFiltro,
			Long tipoServicoId) {

		List<Solicitacao> solicitacoes = pesquisarSolicitacoes(termo, protocolo, statusFiltro, prioridadeFiltro,
				tipoServicoId, false, true);

		String mensagemPesquisa = null;

		boolean possuiFiltros = (termo != null && !termo.trim().isEmpty())
				|| (protocolo != null && !protocolo.trim().isEmpty())
				|| (statusFiltro != null && !statusFiltro.trim().isEmpty())
				|| (prioridadeFiltro != null && !prioridadeFiltro.trim().isEmpty()) || tipoServicoId != null;

		if (solicitacoes.isEmpty() && possuiFiltros) {
			mensagemPesquisa = "NENHUMA SOLICITAÇÃO ENCONTRADA NO HISTÓRICO COM OS FILTROS INFORMADOS.";
		}

		List<TipoServico> tiposServicos = TipoServico.findAll();

		boolean exibindoHistorico = true;

		renderTemplate("Solicitacoes/listar.html", solicitacoes, termo, protocolo, statusFiltro, prioridadeFiltro,
				tipoServicoId, tiposServicos, mensagemPesquisa, exibindoHistorico);
	}

	public static void buscarAjax(String termo, String protocolo, String statusFiltro, String prioridadeFiltro,
			Long tipoServicoId, boolean exibindoHistorico) {

		String perfil = session.get("perfilUsuario");

		boolean apenasAtivas = !exibindoHistorico && !"SOLICITANTE".equals(perfil);

		List<Solicitacao> solicitacoes = pesquisarSolicitacoes(termo, protocolo, statusFiltro, prioridadeFiltro,
				tipoServicoId, apenasAtivas, exibindoHistorico);

		List<Map<String, Object>> resultado = new ArrayList<Map<String, Object>>();

		SimpleDateFormat formatoData = new SimpleDateFormat("dd/MM/yyyy");

		for (Solicitacao solicitacao : solicitacoes) {

			Map<String, Object> item = new LinkedHashMap<String, Object>();

			item.put("id", solicitacao.id);
			item.put("protocolo", solicitacao.protocolo);
			item.put("solicitante", solicitacao.solicitante);
			item.put("local", solicitacao.local);

			item.put("tipoServico", solicitacao.tipoServico == null ? "NÃO INFORMADO" : solicitacao.tipoServico.nome);

			item.put("status", solicitacao.status == null ? "NÃO INFORMADO" : solicitacao.status.name());

			item.put("prioridade", solicitacao.prioridade == null ? "NÃO INFORMADA" : solicitacao.prioridade.name());

			item.put("prazoEstimado",
					solicitacao.prazoEstimado == null ? "NÃO DEFINIDO" : formatoData.format(solicitacao.prazoEstimado));

			resultado.add(item);
		}

		renderJSON(resultado);
	}

	private static List<Solicitacao> pesquisarSolicitacoes(String termo, String protocolo, String statusFiltro,
			String prioridadeFiltro, Long tipoServicoId, boolean apenasAtivas, boolean apenasHistorico) {

		StringBuilder consulta = new StringBuilder("1 = 1");

		List<Object> parametros = new ArrayList<Object>();

		if (apenasHistorico) {

			consulta.append(" and (status = ?1 or status = ?2)");

			parametros.add(Status.FINALIZADA);
			parametros.add(Status.CANCELADA);

		} else if (apenasAtivas) {

			consulta.append(" and (status = ?1 or status = ?2)");

			parametros.add(Status.ABERTA);
			parametros.add(Status.EM_ANDAMENTO);
		}

		if (termo != null && !termo.trim().isEmpty()) {

			int posicao = parametros.size() + 1;

			consulta.append(" and lower(solicitante) like ?" + posicao);

			parametros.add("%" + termo.trim().toLowerCase(Locale.ROOT) + "%");
		}

		if (protocolo != null && !protocolo.trim().isEmpty()) {

			int posicao = parametros.size() + 1;

			consulta.append(" and lower(protocolo) like ?" + posicao);

			parametros.add("%" + protocolo.trim().toLowerCase(Locale.ROOT) + "%");
		}

		if (statusFiltro != null && !statusFiltro.trim().isEmpty()) {

			try {

				Status statusSelecionado = Status.valueOf(statusFiltro.trim());

				int posicao = parametros.size() + 1;

				consulta.append(" and status = ?" + posicao);

				parametros.add(statusSelecionado);

			} catch (IllegalArgumentException e) {

				return new ArrayList<Solicitacao>();
			}
		}

		if (prioridadeFiltro != null && !prioridadeFiltro.trim().isEmpty()) {

			try {

				Prioridade prioridadeSelecionada = Prioridade.valueOf(prioridadeFiltro.trim());

				int posicao = parametros.size() + 1;

				consulta.append(" and prioridade = ?" + posicao);

				parametros.add(prioridadeSelecionada);

			} catch (IllegalArgumentException e) {

				return new ArrayList<Solicitacao>();
			}
		}

		if (tipoServicoId != null) {

			int posicao = parametros.size() + 1;

			consulta.append(" and tipoServico.id = ?" + posicao);

			parametros.add(tipoServicoId);
		}

		consulta.append(" order by id desc");

		return Solicitacao.find(consulta.toString(), parametros.toArray()).fetch();
	}

	private static void listarSemFiltros() {

		listar(null, null, null, null, null);
	}

	public static void detalhar(Long id) {

		Solicitacao solicitacao = Solicitacao.findById(id);

		if (solicitacao == null) {
			listarSemFiltros();
			return;
		}

		List<HistoricoSolicitacao> linhaDoTempo = HistoricoSolicitacao
				.find("solicitacao = ?1 order by dataHora desc", solicitacao).fetch();

		renderTemplate("Solicitacoes/detalhar.html", solicitacao, linhaDoTempo);
	}

	public static void salvar(@Valid Solicitacao solicitacao) {

		if (!Seguranca.temPerfil("SOLICITANTE")) {
			listarSemFiltros();
			return;
		}

		if (solicitacao == null) {
			listarSemFiltros();
			return;
		}

		if (solicitacao.solicitante != null) {
			solicitacao.solicitante = solicitacao.solicitante.trim();
		}

		if (solicitacao.local != null) {
			solicitacao.local = solicitacao.local.trim();
		}

		if (solicitacao.descricao != null) {
			solicitacao.descricao = solicitacao.descricao.trim();
		}

		if (solicitacao.solicitante == null || solicitacao.solicitante.length() < 3) {

			validation.addError("solicitacao.solicitante", "INFORME UM NOME COM PELO MENOS 3 CARACTERES!");
		}

		if (solicitacao.local == null || solicitacao.local.length() < 3) {

			validation.addError("solicitacao.local", "INFORME UM LOCAL COM PELO MENOS 3 CARACTERES!");
		}

		if (solicitacao.descricao == null || solicitacao.descricao.length() < 5) {

			validation.addError("solicitacao.descricao", "INFORME UMA DESCRIÇÃO COM PELO MENOS 5 CARACTERES!");
		}

		if (solicitacao.solicitante != null && solicitacao.solicitante.length() > 150) {

			validation.addError("solicitacao.solicitante", "O NOME NÃO PODE ULTRAPASSAR 150 CARACTERES!");
		}

		if (solicitacao.local != null && solicitacao.local.length() > 200) {

			validation.addError("solicitacao.local", "O LOCAL NÃO PODE ULTRAPASSAR 200 CARACTERES!");
		}

		if (solicitacao.descricao != null && solicitacao.descricao.length() > 5000) {

			validation.addError("solicitacao.descricao", "A DESCRIÇÃO NÃO PODE ULTRAPASSAR 5000 CARACTERES!");
		}

		TipoServico tipoValido = null;

		if (solicitacao.tipoServico != null && solicitacao.tipoServico.id != null) {

			tipoValido = TipoServico.findById(solicitacao.tipoServico.id);
		}

		if (tipoValido == null) {

			validation.addError("solicitacao.tipoServico", "SELECIONE UM TIPO DE SERVIÇO VÁLIDO!");
		}

		if (solicitacao.id != null) {

			Solicitacao existente = Solicitacao.findById(solicitacao.id);

			if (existente == null || existente.status != Status.ABERTA) {

				listarSemFiltros();
				return;
			}

			if (validation.hasErrors()) {

				List<TipoServico> tiposServicos = TipoServico.findAll();

				renderTemplate("Solicitacoes/form.html", solicitacao, tiposServicos);

				return;
			}

			existente.solicitante = solicitacao.solicitante;

			existente.local = solicitacao.local;

			existente.descricao = solicitacao.descricao;

			existente.tipoServico = tipoValido;

			existente.prioridade = solicitacao.prioridade != null ? solicitacao.prioridade : Prioridade.MEDIA;

			existente.save();

			registrarEvento(existente, "DADOS DA SOLICITAÇÃO ALTERADOS", existente.status, existente.status);

			flash.success("SOLICITAÇÃO ALTERADA COM SUCESSO!");

			listarSemFiltros();
			return;
		}

		if (validation.hasErrors()) {

			List<TipoServico> tiposServicos = TipoServico.findAll();

			renderTemplate("Solicitacoes/form.html", solicitacao, tiposServicos);

			return;
		}

		solicitacao.tipoServico = tipoValido;

		if (solicitacao.prioridade == null) {
			solicitacao.prioridade = Prioridade.MEDIA;
		}

		solicitacao.status = Status.ABERTA;

		solicitacao.prazoEstimado = null;
		solicitacao.servicoRealizado = null;
		solicitacao.observacoesConclusao = null;
		solicitacao.dataConclusao = null;

		solicitacao.protocolo = null;
		solicitacao.save();

		solicitacao.protocolo = gerarProtocolo(solicitacao.id);

		solicitacao.save();

		registrarEvento(solicitacao, "SOLICITAÇÃO CADASTRADA", null, solicitacao.status);

		flash.success("SOLICITAÇÃO CADASTRADA COM SUCESSO!");

		listarSemFiltros();
	}

	@Administrador
	public static void iniciar(Long id) {

		if (!Seguranca.temPerfil("ADMINISTRADOR")) {
			listarSemFiltros();
			return;
		}

		Solicitacao solicitacao = Solicitacao.findById(id);

		if (solicitacao == null || solicitacao.status != Status.ABERTA) {

			listarSemFiltros();
			return;
		}

		Status statusAnterior = solicitacao.status;

		solicitacao.status = Status.EM_ANDAMENTO;
		solicitacao.save();

		registrarEvento(solicitacao, "ATENDIMENTO INICIADO", statusAnterior, solicitacao.status);

		flash.success("ATENDIMENTO INICIADO COM SUCESSO!");

		listarSemFiltros();
	}

	@Administrador
	public static void finalizar(Long id) {

		if (!Seguranca.temPerfil("ADMINISTRADOR")) {
			listarSemFiltros();
			return;
		}

		Solicitacao solicitacao = Solicitacao.findById(id);

		if (solicitacao == null) {

			flash.error("SOLICITAÇÃO NÃO ENCONTRADA!");
			listarSemFiltros();
			return;
		}

		if (solicitacao.status != Status.EM_ANDAMENTO) {

			flash.error("APENAS SOLICITAÇÕES EM ANDAMENTO PODEM SER FINALIZADAS!");

			listarSemFiltros();
			return;
		}

		renderTemplate("Solicitacoes/finalizar.html", solicitacao);
	}

	@Administrador
	public static void salvarConclusao(Long id, String servicoRealizado, String observacoesConclusao) {

		if (!Seguranca.temPerfil("ADMINISTRADOR")) {
			listarSemFiltros();
			return;
		}

		Solicitacao solicitacao = Solicitacao.findById(id);

		if (solicitacao == null) {

			flash.error("SOLICITAÇÃO NÃO ENCONTRADA!");
			listarSemFiltros();
			return;
		}

		if (solicitacao.status != Status.EM_ANDAMENTO) {

			flash.error("APENAS SOLICITAÇÕES EM ANDAMENTO PODEM SER FINALIZADAS!");

			listarSemFiltros();
			return;
		}

		if (servicoRealizado == null || servicoRealizado.trim().length() < 5) {

			flash.error("DESCREVA O SERVIÇO REALIZADO COM PELO MENOS 5 CARACTERES!");

			finalizar(id);
			return;
		}

		if (servicoRealizado.trim().length() > 5000) {

			flash.error("A DESCRIÇÃO DO SERVIÇO NÃO PODE ULTRAPASSAR 5000 CARACTERES!");

			finalizar(id);
			return;
		}

		if (observacoesConclusao != null && observacoesConclusao.trim().length() > 5000) {

			flash.error("AS OBSERVAÇÕES NÃO PODEM ULTRAPASSAR 5000 CARACTERES!");

			finalizar(id);
			return;
		}

		Status statusAnterior = solicitacao.status;

		solicitacao.servicoRealizado = servicoRealizado.trim();

		solicitacao.observacoesConclusao = observacoesConclusao == null ? null : observacoesConclusao.trim();

		solicitacao.dataConclusao = new Date();

		solicitacao.status = Status.FINALIZADA;
		solicitacao.save();

		registrarEvento(solicitacao, "SOLICITAÇÃO FINALIZADA COM REGISTRO DO SERVIÇO REALIZADO", statusAnterior,
				solicitacao.status);

		flash.success("SOLICITAÇÃO FINALIZADA COM SUCESSO!");

		listarSemFiltros();
	}

	public static void cancelar(Long id) {

		if (!Seguranca.temAlgumPerfil("SOLICITANTE", "ADMINISTRADOR")) {

			listarSemFiltros();
			return;
		}

		Solicitacao solicitacao = Solicitacao.findById(id);

		if (solicitacao == null || solicitacao.status != Status.ABERTA) {

			listarSemFiltros();
			return;
		}

		Status statusAnterior = solicitacao.status;

		solicitacao.status = Status.CANCELADA;
		solicitacao.save();

		registrarEvento(solicitacao, "SOLICITAÇÃO CANCELADA", statusAnterior, solicitacao.status);

		flash.success("SOLICITAÇÃO CANCELADA COM SUCESSO!");

		listarSemFiltros();
	}

	@Administrador
	public static void definirPrazo(Long id) {

		if (!Seguranca.temPerfil("ADMINISTRADOR")) {
			listarSemFiltros();
			return;
		}

		Solicitacao solicitacao = Solicitacao.findById(id);

		if (solicitacao == null) {

			flash.error("SOLICITAÇÃO NÃO ENCONTRADA!");
			listarSemFiltros();
			return;
		}

		if (solicitacao.status == Status.FINALIZADA || solicitacao.status == Status.CANCELADA) {

			flash.error("NÃO É POSSÍVEL ALTERAR O PRAZO DE UMA SOLICITAÇÃO ENCERRADA!");

			listarSemFiltros();
			return;
		}

		renderTemplate("Solicitacoes/definirPrazo.html", solicitacao);
	}

	@Administrador
	public static void salvarPrazo(Long id, String prazo) {

		if (!Seguranca.temPerfil("ADMINISTRADOR")) {
			listarSemFiltros();
			return;
		}

		Solicitacao solicitacao = Solicitacao.findById(id);

		if (solicitacao == null) {

			flash.error("SOLICITAÇÃO NÃO ENCONTRADA!");
			listarSemFiltros();
			return;
		}

		if (solicitacao.status == Status.FINALIZADA || solicitacao.status == Status.CANCELADA) {

			flash.error("NÃO É POSSÍVEL ALTERAR O PRAZO DE UMA SOLICITAÇÃO ENCERRADA!");

			listarSemFiltros();
			return;
		}

		if (prazo == null || prazo.trim().isEmpty()) {

			flash.error("INFORME UMA DATA PARA O PRAZO!");
			definirPrazo(id);
			return;
		}

		try {

			SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");

			formato.setLenient(false);

			Date dataPrazo = formato.parse(prazo);

			Calendar hoje = Calendar.getInstance();

			hoje.set(Calendar.HOUR_OF_DAY, 0);
			hoje.set(Calendar.MINUTE, 0);
			hoje.set(Calendar.SECOND, 0);
			hoje.set(Calendar.MILLISECOND, 0);

			if (dataPrazo.before(hoje.getTime())) {

				flash.error("O PRAZO NÃO PODE SER ANTERIOR À DATA ATUAL!");

				definirPrazo(id);
				return;
			}

			solicitacao.prazoEstimado = dataPrazo;
			solicitacao.save();

			registrarEvento(solicitacao,
					"PRAZO ESTIMADO DEFINIDO OU ALTERADO PARA " + new SimpleDateFormat("dd/MM/yyyy").format(dataPrazo),
					solicitacao.status, solicitacao.status);

			flash.success("PRAZO ESTIMADO SALVO COM SUCESSO!");

			listarSemFiltros();

		} catch (ParseException e) {

			flash.error("DATA INVÁLIDA!");
			definirPrazo(id);
		}
	}

	private static String gerarProtocolo(Long id) {

		int ano = Calendar.getInstance().get(Calendar.YEAR);

		return String.format(Locale.ROOT, "COSGEM-%d-%04d", ano, id);
	}

	private static void registrarEvento(Solicitacao solicitacao, String evento, Status anterior, Status novoStatus) {

		HistoricoSolicitacao registro = new HistoricoSolicitacao();

		registro.solicitacao = solicitacao;
		registro.evento = evento;

		registro.statusAnterior = anterior == null ? null : anterior.name();

		registro.statusNovo = novoStatus == null ? null : novoStatus.name();

		registro.responsavel = session.get("usuarioLogado");

		registro.save();
	}
}
