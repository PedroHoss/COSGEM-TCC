
package controllers;

import java.util.List;

import models.HistoricoSolicitacao;
import models.Solicitacao;
import models.Status;

import play.mvc.Controller;
import play.mvc.With;

import security.Administrador;
import security.Seguranca;

@With(Seguranca.class)
public class Dashboard extends Controller {

	@Administrador
	public static void index() {

		if (!Seguranca.temPerfil("ADMINISTRADOR")) {

			flash.error("ACESSO RESTRITO A ADMINISTRADORES!");

			Solicitacoes.listar(null, null, null, null, null);

			return;
		}

		long total = Solicitacao.count();

		long abertas = Solicitacao.count("status = ?1", Status.ABERTA);

		long emAndamento = Solicitacao.count("status = ?1", Status.EM_ANDAMENTO);

		long finalizadas = Solicitacao.count("status = ?1", Status.FINALIZADA);

		long canceladas = Solicitacao.count("status = ?1", Status.CANCELADA);

		long atrasadas = 0;
		long vencemHoje = 0;
		long vencemAmanha = 0;

		List<Solicitacao> solicitacoesComPrazo = Solicitacao
				.find("prazoEstimado is not null " + "and (status = ?1 or status = ?2)", Status.ABERTA,
						Status.EM_ANDAMENTO)
				.fetch();

		for (Solicitacao solicitacao : solicitacoesComPrazo) {

			if (solicitacao == null || solicitacao.prazoEstimado == null) {

				continue;
			}

			String situacao = solicitacao.getSituacaoPrazo();

			if (situacao == null) {
				continue;
			}

			if ("ATRASADO".equals(situacao)) {

				atrasadas++;

			} else if ("VENCE HOJE".equals(situacao)) {

				vencemHoje++;

			} else if ("VENCE AMANHÃ".equals(situacao)) {

				vencemAmanha++;
			}
		}

		List<HistoricoSolicitacao> eventosRecentes = HistoricoSolicitacao.find("order by dataHora desc").fetch(10);

		render(total, abertas, emAndamento, finalizadas, canceladas, atrasadas, vencemHoje, vencemAmanha,
				eventosRecentes);
	}
}
