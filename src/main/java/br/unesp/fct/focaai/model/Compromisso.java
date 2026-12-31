package br.unesp.fct.focaai.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class Compromisso {

	private int idCompromisso;

	private String titulo;

	private TipoCompromisso tipo;

	private String data;

	private String horario;

	private int disciplina;

	private ArrayList<Conteudo> conteudos;

	public Compromisso(){

	}

	public Compromisso(int idCompromisso, String titulo, TipoCompromisso tipo, LocalDate data, LocalTime horario, int disciplina, ArrayList <Conteudo> conteudos) {
		this.idCompromisso = idCompromisso;
		this.titulo = titulo;
		this.tipo = tipo;
		this.data = data.toString();
		this.horario = horario.toString();
		this.disciplina = disciplina;
		this.conteudos = conteudos;
	}

	public Compromisso CompromissoProva(String titulo, String tipo, LocalDate data, LocalTime horario, String disciplina, ArrayList conteudos) {
		return null;
	}

	public void atualizarDados(int disciplina, TipoCompromisso tipo, ArrayList<Conteudo> conteudos, String titulo, LocalDate data, LocalTime horario) {
		this.titulo = titulo;
		this.tipo = tipo;
		this.data = data.toString();
		this.horario = horario.toString();
		this.disciplina = disciplina;
		this.conteudos = (tipo == TipoCompromisso.Prova && conteudos != null) ? conteudos : new ArrayList<>();
	}

	public String getData() {
		return data;
	}

	public void setData(String data) {
		this.data = data;
	}

	public int getIdCompromisso() {
		return idCompromisso;
	}

	public void setIdCompromisso(int idCompromisso) {
		this.idCompromisso = idCompromisso;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public TipoCompromisso getTipo() {
		return tipo;
	}

	public void setTipo(TipoCompromisso tipo) {
		this.tipo = tipo;
	}

	public String getHorario() {
		return horario;
	}

	public void setHorario(String horario) {
		this.horario = horario;
	}

	public int getDisciplina() {
		return disciplina;
	}

	public void setDisciplina(int disciplina) {
		this.disciplina = disciplina;
	}

	public ArrayList<Conteudo> getConteudos() {
    	return conteudos;
	}

	public void setConteudos(ArrayList<Conteudo> conteudos) {
		this.conteudos = conteudos;
	}
}
