package br.unesp.fct.focaai.controller;

import br.unesp.fct.focaai.model.*;
import br.unesp.fct.focaai.view.InterfaceApresentacaoPendencias;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class ControladorSessoesEstudo {

	private ControladorConteudos controladorConteudos;

	private Conteudo[] conteudo;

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

		ArrayList<SessaoEstudo> sessoesPendentes = catalogoSessoesEstudo.consultarSessoesPendentes();

		//InterfaceApresentacaoPendencias.apresentarPendencias(sessoesPendentes);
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

		return controladorConteudos1.listarConteudosDisciplina(d.getIdDisciplina());
	}

	// TODO: próxima sprint(registros)
	public void confirmarRealizacaoSessao(int idSessao, int duracaoReal, ArrayList<Material> materiaisEstudados, ArrayList<RegistroEstudoMaterial> registrosMateriais, ArrayList<NivelAssimilacao> niveisAssimilacao) {

		CatalogoRegistrosEstudo catalogoRegistrosEstudo = new CatalogoRegistrosEstudo();

		//catalogoRegistrosEstudo.validarQuantidadesMateriais();
		//catalogoRegistrosEstudo.registrarEstudoSessao();

		CatalogoSessoesEstudo catalogoSessoesEstudo = new CatalogoSessoesEstudo();
		catalogoSessoesEstudo.validarSessao(idSessao, duracaoReal, registrosMateriais, niveisAssimilacao);

		SessaoEstudo s = catalogoSessoesEstudo.buscarSessao(idSessao);

		// função extra para que funcione
		CatalogoConteudos catalogoConteudos = new CatalogoConteudos();
		catalogoConteudos.calcularPercentualAtualizarStatus(s.getIdConteudo(), materiaisEstudados);
	}

	public void registrarSessaoNaoRealizada(int idSessao) {

	}

	public void confirmarExclusaoSessao(int idSessao, boolean proceder) {
		if (proceder == true){

			CatalogoSessoesEstudo catalogoSessoesEstudo = new CatalogoSessoesEstudo();

			// funcao extra criada para se adequar aos diagramas
			SessaoEstudo s = catalogoSessoesEstudo.buscarSessao(idSessao);
			if (s.getEstado() == EstadoSessaoEstudo.Validada){
				CatalogoRegistrosEstudo catalogoRegistrosEstudo = new CatalogoRegistrosEstudo();

				// proxima sprint
				ArrayList<Material> mats = catalogoRegistrosEstudo.excluirRegistrosDaSessao(idSessao);

				for (Material m : mats){
					controladorMateriais controladorMateriais = new controladorMateriais();

					// proxima sprint
					controladorMateriais.calcularNivelAssimilacao(m.getIdMaterial());
				}


				CatalogoConteudos catalogoConteudos = new CatalogoConteudos();
				catalogoConteudos.calcularPercentualAtualizarStatus(s.getIdConteudo(), mats);
			}

			catalogoSessoesEstudo.excluirSessao(idSessao);
		}
	}

}
