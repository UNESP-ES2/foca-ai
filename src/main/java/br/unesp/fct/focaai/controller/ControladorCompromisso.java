package br.unesp.fct.focaai.controller;

import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.Compromisso;
import br.unesp.fct.focaai.model.TipoCompromisso;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class ControladorCompromisso {

	private ControladorConteudos controladorConteudos;

	public void cadastrarCompromisso(String disciplina, TipoCompromisso tipo, String titulo, LocalDate data, LocalTime horario) {

	}

	public ArrayList selecionarDisciplinaEProva(String disciplina) {
		return null;
	}

	public void cadastrarCompromissoProva(String disciplina, TipoCompromisso tipo, String titulo, LocalDate data, LocalTime horario, ArrayList conteudos) {

	}

	public ArrayList<Compromisso> recuperarCompromissos() {
		return null;
	}

	public ArrayList<Conteudo> atualizarConteudosDisponiveis(String disciplina) {
		return null;
	}

	public void editarCompromisso(int idCompromisso, String disciplina, TipoCompromisso tipo, ArrayList<Conteudo> conteudos, String titulo, LocalDate data, LocalTime horario) {

	}

	public void confirmarExclusaoCompromisso(int idCompromisso, boolean proceder) {

	}

}
