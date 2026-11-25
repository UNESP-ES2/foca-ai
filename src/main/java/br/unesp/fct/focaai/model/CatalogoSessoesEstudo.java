package br.unesp.fct.focaai.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class CatalogoSessoesEstudo {

	private ArrayList sessoesDeEstudo;

	private ArrayList sessoesPendentes;

	public Boolean verificarConflito(LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
		return null;
	}

	public SessaoEstudo registrarSessaoAgendada(String disciplina, int idConteudo, ArrayList<Material> materiais, LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
		return null;
	}

	public ArrayList consultarSessoesPendentes() {
		return null;
	}

	public void validarSessao(int idSessao, int duracaoReal, ArrayList registrosMateriais, ArrayList niveisAssimilacao) {

	}

	public void atualizarSessao(int idSessao, String disciplina, int idConteudo, ArrayList<Material> materiais, LocalDate data, LocalTime horaInicio, LocalTime horaFim) {

	}

	public void excluirSessao(int idSessao) {

	}

	public void verificarEIncluirSessoesEncerradasSemDuplicidade() {

	}

	public Boolean verificarStatusSessaoAgendada(int idSessao) {
		return null;
	}

	public void salvarJson() {

	}

	public void carregarJson() {

	}

}
