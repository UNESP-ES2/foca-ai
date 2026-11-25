package br.unesp.fct.focaai.model;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class Conteudo {

	private int idConteudo;

	private String NomeDisciplina;

	private String titulo;

	private Double percentualDeConclusao;

	private StatusDominio statusDominio;

	private LocalDateTime dataCadastro;

	public Conteudo Conteudo(int idConteudo, String nomeDisciplina, String titulo) {
		return null;
	}

	public int getIdConteudo() {
		return 0;
	}

	public String getNomeDisciplina() {
		return null;
	}

	public String getTitulo() {
		return null;
	}

	public Double getPercentualConclusao() {
		return null;
	}

	public StatusDominio getDominio() {
		return null;
	}

	public LocalDateTime getDataCadastro() {
		return null;
	}

	public void setTitulo(String novoTitulo) {

	}

	public void calcularPercentualConclusao(ArrayList<Material> materiais) {

	}

	public void atualizarStatusDominio(ArrayList<Material> materiais) {

	}

	public Boolean verificarVinculosConteudo(int idConteudo) {
		return null;
	}

}
