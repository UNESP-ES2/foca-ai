package br.unesp.fct.focaai.controller;

import br.unesp.fct.focaai.model.NivelAssimilacao;
import br.unesp.fct.focaai.model.SessaoEstudo;
import br.unesp.fct.focaai.model.RegistroEstudoMaterial;
import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.Material;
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

	}

	public Boolean validarQuantidadeMateriais(ArrayList registrosMateriais) {
		return null;
	}

	public void registrarEstudoEAtualizarProgresso(int idSessao, int duracaoReal, ArrayList<RegistroEstudoMaterial> registrosMateriais, ArrayList<NivelAssimilacao> niveisAssimilacao) {

	}

	public void removerPendencia(int idSessao) {

	}

	public void editarSessao(int idSessao, String disciplina, int idConteudo, ArrayList<Material> materiais, LocalDate data, LocalTime horaInicio, LocalTime horaFim) {

	}

	public void atualizarSessao(int idSessao, String disciplina, int idConteudo, ArrayList<Material> materiais, LocalDate data, LocalTime horaInicio, LocalTime horaFim) {

	}

	public void solicitarExclusaoDeSessao(int idSessao) {

	}

	public void agendarSessao(String disciplina, int idConteudo, ArrayList<Material> materiais, LocalDate data, LocalTime horaInicio, LocalTime horaFim) {

	}

	public SessaoEstudo selecionarEdicaoSessao(int idSessao) {
		return null;
	}

	public ArrayList<Material> alterarConteudo(int novoConteudo) {
		return null;
	}

	public ArrayList<Conteudo> alterarDisciplina(String novaDisciplina) {
		return null;
	}

	public void confirmarRealizacaoSessao(int idSessao, int duracaoReal, ArrayList<Material> materiaisEstudados, ArrayList<RegistroEstudoMaterial> registrosMateriais, ArrayList<NivelAssimilacao> niveisAssimilacao) {

	}

	public void registrarSessaoNaoRealizada(int idSessao) {

	}

	public void confirmarExclusaoSessao(int idSessao, boolean proceder) {

	}

}
