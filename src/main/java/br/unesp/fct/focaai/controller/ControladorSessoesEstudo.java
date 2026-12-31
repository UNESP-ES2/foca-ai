package br.unesp.fct.focaai.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import br.unesp.fct.focaai.model.CatalogoConteudos;
import br.unesp.fct.focaai.model.CatalogoDisciplinas;
import br.unesp.fct.focaai.model.CatalogoRegistrosEstudo;
import br.unesp.fct.focaai.model.CatalogoSessoesEstudo;
import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.Disciplina;
import br.unesp.fct.focaai.model.EstadoSessaoEstudo;
import br.unesp.fct.focaai.model.Material;
import br.unesp.fct.focaai.model.NivelAssimilacao;
import br.unesp.fct.focaai.model.RegistroEstudoMaterial;
import br.unesp.fct.focaai.model.SessaoEstudo;
import br.unesp.fct.focaai.model.catalogoMateriais;


public class ControladorSessoesEstudo {

	private ControladorConteudos controladorConteudos;

	private Conteudo[] conteudo;

	// requisito de verificação periíodica de sessões pendentes
	// ao iniciar -> delay 0
	// a cada 10 min
	// FEITO COM AUXÍLIO DE IA!!!!
	private ScheduledExecutorService verificadorPeriodico;

	public void iniciarVerificacaoPeriodicaSessoes() {
    	iniciarVerificacaoPeriodicaSessoes(10, TimeUnit.MINUTES);
	}

	public void iniciarVerificacaoPeriodicaSessoes(long intervalo, TimeUnit unidade) {
    if (verificadorPeriodico != null && !verificadorPeriodico.isShutdown()) {
        return; // evita iniciar dois agendadores ao mesmo tempo
    }

    verificadorPeriodico = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "verificador-sessoes-pendentes");
        t.setDaemon(true); // não impede o programa de fechar
        return t;
    });

    verificadorPeriodico.scheduleAtFixedRate(() -> {
        try {
            CatalogoSessoesEstudo catalogo = new CatalogoSessoesEstudo();
            catalogo.verificarEIncluirSessoesEncerradasSemDuplicidade();
        } catch (Exception e) {
            System.err.println("Erro na verificação periódica de sessões: " + e.getMessage());
        }
    }, 0, intervalo, unidade);
}

	public void pararVerificacaoPeriodicaSessoes() {
		if (verificadorPeriodico != null && !verificadorPeriodico.isShutdown()) {
			verificadorPeriodico.shutdownNow();
		}
	}


	public Boolean validarSelecaoConteudoEMateriais(String disciplina, int idConteudo, ArrayList<Material> materiais) {
		return null;
	}

	public Boolean verificarConflitoHorario(LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
		return null;
	}

	public void registrarSessaoAgendada(String disciplina, int idConteudo, ArrayList<Material> materiais, LocalDate data, LocalTime horaInicio, LocalTime horaFim) {

	}

	public void consultarSessoesPendentes() {
		CatalogoSessoesEstudo catalogoSessoesEstudo = new CatalogoSessoesEstudo();

		catalogoSessoesEstudo.verificarEIncluirSessoesEncerradasSemDuplicidade();

		ArrayList<SessaoEstudo> sessoesPendentes = catalogoSessoesEstudo.consultarSessoesPendentes();


		// TODO: apresentar sessões pendentes
		// InterfaceApresentacaoPendencias.apresentarSessoes(sessoesPendentes);
	}

	public Boolean validarQuantidadeMateriais(ArrayList registrosMateriais) {
		return null;
	}

	public void registrarEstudoEAtualizarProgresso(int idSessao, int duracaoReal, ArrayList<RegistroEstudoMaterial> registrosMateriais, ArrayList<NivelAssimilacao> niveisAssimilacao) {

	}

	public void removerPendencia(int idSessao) {

	}

	public void editarSessao(int idSessao, String Disciplina, int idConteudo, ArrayList<Material> materiais, LocalDate data, LocalTime horaInicio, LocalTime horaFim) {

		ControladorDisciplina controladorDisciplina = new ControladorDisciplina();
		boolean validacao1 = controladorDisciplina.validarDisciplina(Disciplina);

		CatalogoSessoesEstudo catSessoesCheck = new CatalogoSessoesEstudo();
		if (catSessoesCheck.verificarStatusSessaoAgendada(idSessao) == null) {
			return; // RF5.12.1: não permite editar sessão Pendente ou Validada
		}


		if(validacao1 == true){

			ControladorConteudos controladorConteudos = new ControladorConteudos();
			boolean validacao2 = controladorConteudos.validarConteudo(idConteudo, Disciplina);



			if (validacao2 == true){
				controladorMateriais controladorMateriais = new controladorMateriais();

				boolean validacao3 = controladorMateriais.validarMateriais(idConteudo, materiais);



				if (validacao3 == true){

					CatalogoSessoesEstudo catalogoSessoesEstudo = new CatalogoSessoesEstudo();
					boolean temConflito = catalogoSessoesEstudo.verificarConflito(data, horaInicio, horaFim, idSessao);


					if (temConflito == false){

						Disciplina d = controladorDisciplina.buscarDisciplina(Disciplina);
						catalogoSessoesEstudo.atualizarSessao(idSessao, d.getIdDisciplina(), idConteudo, materiais, data, horaInicio, horaFim);
					}
				}
			}
		}
	}

	public void atualizarSessao(int idSessao, String disciplina, int idConteudo, ArrayList<Material> materiais, LocalDate data, LocalTime horaInicio, LocalTime horaFim) {

	}

	public void solicitarExclusaoDeSessao(int idSessao) {

	}

	public void agendarSessao(String Disciplina, int idConteudo, ArrayList<Material> materiais, LocalDate data, LocalTime horaInicio, LocalTime horaFim) {

		ControladorDisciplina controladorDisciplina = new ControladorDisciplina();
		boolean validacao1 = controladorDisciplina.validarDisciplina(Disciplina);


		if(validacao1 == true){

			ControladorConteudos controladorConteudos = new ControladorConteudos();
			boolean validacao2 = controladorConteudos.validarConteudo(idConteudo, Disciplina);



			if (validacao2 == true){
				controladorMateriais controladorMateriais = new controladorMateriais();

				boolean validacao3 = controladorMateriais.validarMateriais(idConteudo, materiais);



				if (validacao3 == true){

					CatalogoSessoesEstudo catalogoSessoesEstudo = new CatalogoSessoesEstudo();
					boolean temConflito = catalogoSessoesEstudo.verificarConflito(data, horaInicio, horaFim);


					if (temConflito == false){

						Disciplina d = controladorDisciplina.buscarDisciplina(Disciplina);
						catalogoSessoesEstudo.registrarSessaoAgendada(d.getIdDisciplina(), idConteudo, materiais, data, horaInicio, horaFim);
					}
				}
			}
		}
	}

	// alterações necessárias
	// retorna null se a sessão não estiver no estado "Agendada" -> solução encontrada pois foi modelado errado no colaboração
	public SessaoEstudo selecionarEdicaoSessao(int idSessao) {
		CatalogoSessoesEstudo catalogoSessoesEstudo = new CatalogoSessoesEstudo();

		return catalogoSessoesEstudo.verificarStatusSessaoAgendada(idSessao);
	}

	// IMPORTANTE: no diagrama de colaboração está implementado dessa forma, então eu só segui
	public ArrayList<Material> alterarConteudo(int novoConteudo) {
		controladorMateriais controladorMateriais = new controladorMateriais();

		return controladorMateriais.listarMateriaisConteudo(novoConteudo);
	}

	// alterei para se adequar com as implementações anteriores!
	public ArrayList<Conteudo> alterarDisciplina(String novaDisciplina) {
		ControladorConteudos controladorConteudos1 = new ControladorConteudos();

		CatalogoDisciplinas catalogoDisciplinas = new CatalogoDisciplinas();
		Disciplina d = catalogoDisciplinas.buscarDisciplina(novaDisciplina);

		if (d == null) {
			return new ArrayList<>();
		}

		return controladorConteudos1.listarConteudosDisciplina(d.getIdDisciplina());
	}


	public boolean confirmarRealizacaoSessao(int idSessao, int duracaoReal, ArrayList<Material> materiaisEstudados,
 		ArrayList<RegistroEstudoMaterial> registrosMateriais, ArrayList<NivelAssimilacao> niveisAssimilacao) {
		
		CatalogoRegistrosEstudo catalogoRegistrosEstudo = new CatalogoRegistrosEstudo();


		if (!Boolean.TRUE.equals(catalogoRegistrosEstudo.validarQuantidadesMateriais(registrosMateriais))) {
			return false;
		}

		CatalogoSessoesEstudo catalogoSessoesEstudo = new CatalogoSessoesEstudo();
		SessaoEstudo s = catalogoSessoesEstudo.buscarSessao(idSessao);
		if (s == null || s.getEstado() != EstadoSessaoEstudo.Pendente) {
			return false;
		}


		catalogoRegistrosEstudo.registrarEstudoSessao(idSessao, duracaoReal, registrosMateriais);

		catalogoSessoesEstudo.validarSessao(idSessao, duracaoReal, registrosMateriais, niveisAssimilacao);

		
		catalogoMateriais catMateriais = new catalogoMateriais();
		for (int i = 0; i < registrosMateriais.size(); i++) {
			RegistroEstudoMaterial reg = registrosMateriais.get(i);
			NivelAssimilacao nivel = (reg.getNivelAssimilacao() != null)
					? reg.getNivelAssimilacao()
					: niveisAssimilacao.get(i);
			catMateriais.atualizarNivelAssimilacao(reg.getIdMaterial(), nivel);
		}

		
		ArrayList<Material> todosMateriaisDoConteudo = catMateriais.listarMateriais(s.getIdConteudo());
		CatalogoConteudos catalogoConteudos = new CatalogoConteudos();
		catalogoConteudos.calcularPercentualAtualizarStatus(s.getIdConteudo(), todosMateriaisDoConteudo);

		return true;
	}

	public void registrarSessaoNaoRealizada(int idSessao) {

		CatalogoSessoesEstudo s = new CatalogoSessoesEstudo();
		s.excluirSessao(idSessao);
	}

	public void confirmarExclusaoSessao(int idSessao, boolean proceder) {
		if (proceder == true){

			CatalogoSessoesEstudo catalogoSessoesEstudo = new CatalogoSessoesEstudo();

			// funcao extra criada para se adequar aos diagramas
			SessaoEstudo s = catalogoSessoesEstudo.buscarSessao(idSessao);


			if (s == null) {
            	return;
        	}


			if (s.getEstado() == EstadoSessaoEstudo.Validada){
				CatalogoRegistrosEstudo catalogoRegistrosEstudo = new CatalogoRegistrosEstudo();

				
				ArrayList<Material> mats = catalogoRegistrosEstudo.excluirRegistrosDaSessao(idSessao);

				controladorMateriais controladorMateriais = new controladorMateriais();

				for (Material m : mats){
				
					controladorMateriais.calcularNivelAssimilacao(m.getIdMaterial());
				}

				ArrayList<Material> todosMateriaisConteudo = controladorMateriais.listarMateriaisConteudo(s.getIdConteudo());
				CatalogoConteudos catalogoConteudos = new CatalogoConteudos();
				catalogoConteudos.calcularPercentualAtualizarStatus(s.getIdConteudo(), todosMateriaisConteudo);
			}

			catalogoSessoesEstudo.excluirSessao(idSessao);
		}
	}

}
