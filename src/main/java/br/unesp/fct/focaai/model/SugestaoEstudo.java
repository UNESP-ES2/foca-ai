package br.unesp.fct.focaai.model;

import java.time.LocalDate;

public class SugestaoEstudo {

	private Conteudo conteudo;

	private double indicePrioridade;

	private boolean temProvaFutura;

	private LocalDate dataProvaMaisProxima;

	public SugestaoEstudo SugestaoEstudo(Conteudo conteudo, double indicePrioridade, boolean temProvaFutura, LocalDate dataProvaMaisProxima) {
		return null;
	}

	public Conteudo getConteudo() {
		return null;
	}

	public double getIndicePrioridade() {
		return 0;
	}

	public boolean isTemProvaFutura() {
		return false;
	}

	public LocalDate getDataProvaMaisProxima() {
		return null;
	}

}
