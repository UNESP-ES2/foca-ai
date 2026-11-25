package br.unesp.fct.focaai.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class CatalogoCompromisso {

	private ArrayList compromissos;

	public void registrarCompromisso(String disciplina, TipoCompromisso tipo, String titulo, LocalDate data, LocalTime horario) {

	}

	public void cadastrarProva(String disciplina, TipoCompromisso tipo, String titulo, LocalDate data, LocalTime horario, ArrayList conteudos) {

	}

	public ArrayList<Compromisso> recuperarCompromissos() {
		return null;
	}

	public void atualizarCompromisso(int idCompromisso, String disciplina, TipoCompromisso tipo, ArrayList<Conteudo> conteudos, String titulo, LocalDate data, LocalTime horario) {

	}

	public void excluirCompromisso(int idCompromisso) {

	}

	public void salvarJson() {

	}

	public void carregarJson() {

	}

}
