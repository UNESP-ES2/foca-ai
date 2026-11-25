package br.unesp.fct.focaai.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class Compromisso {

	private int idCompromisso;

	private String titulo;

	private TipoCompromisso tipo;

	private LocalDate data;

	private LocalTime horario;

	private String disciplina;

	private ArrayList conteudos;

	public Compromisso Compromisso(String titulo, String tipo, LocalDate data, LocalTime horario, String disciplina) {
		return null;
	}

	public Compromisso CompromissoProva(String titulo, String tipo, LocalDate data, LocalTime horario, String disciplina, ArrayList conteudos) {
		return null;
	}

	public void atualizarDados(String disciplina, TipoCompromisso tipo, ArrayList<Conteudo> conteudos, String titulo, LocalDate data, LocalTime horario) {

	}

}
