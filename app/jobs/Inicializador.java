package jobs;

import models.Perfil;
import models.Pessoa;
import models.StatusPessoa;
import models.TipoServico;

import utils.Senhas;

import play.jobs.Job;
import play.jobs.OnApplicationStart;

@OnApplicationStart
public class Inicializador extends Job {

    @Override
    public void doJob() {

        if (TipoServico.count() == 0) {

            TipoServico tipo1 = new TipoServico();
            tipo1.nome = "Manutenção elétrica";
            tipo1.save();

            TipoServico tipo2 = new TipoServico();
            tipo2.nome = "Manutenção hidráulica";
            tipo2.save();

            TipoServico tipo3 = new TipoServico();
            tipo3.nome = "Manutenção predial";
            tipo3.save();

            TipoServico tipo4 = new TipoServico();
            tipo4.nome = "Manutenção de computadores";
            tipo4.save();

            TipoServico tipo5 = new TipoServico();
            tipo5.nome = "Manutenção de equipamentos";
            tipo5.save();

            TipoServico tipo6 = new TipoServico();
            tipo6.nome = "Limpeza";
            tipo6.save();

            TipoServico tipo7 = new TipoServico();
            tipo7.nome = "Climatização";
            tipo7.save();

            TipoServico tipo8 = new TipoServico();
            tipo8.nome = "Serviços gerais";
            tipo8.save();

            TipoServico tipo9 = new TipoServico();
            tipo9.nome = "Outros";
            tipo9.save();
        }

        if (Pessoa.find("matricula", "100001").first() == null) {

            Pessoa admin = new Pessoa();

            admin.matricula = "100001";

            admin.nome = "Administrador";

            admin.senha = Senhas.gerar("admin123");

            admin.perfil = Perfil.ADMINISTRADOR;

            admin.status = StatusPessoa.ATIVO;

            admin.save();
        }
    }
}	