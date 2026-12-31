package br.unesp.fct.focaai.model;

import java.time.LocalDate;

public class SugestaoEstudo {

	private Conteudo conteudo;

	private double indicePrioridade;

	private boolean temProvaFutura;

	private LocalDate dataProvaMaisProxima;

	public SugestaoEstudo(Conteudo conteudo, double indicePrioridade, 
			boolean temProvaFutura, LocalDate dataProvaMaisProxima) {
        this.conteudo = conteudo;
        this.indicePrioridade = indicePrioridade;
        this.temProvaFutura = temProvaFutura;
        this.dataProvaMaisProxima = dataProvaMaisProxima;
    }

	public Conteudo getConteudo() {
        return conteudo;
    }

    public double getIndicePrioridade() {
        return indicePrioridade;
    }

    public boolean isTemProvaFutura() {
        return temProvaFutura;
    }

    public LocalDate getDataProvaMaisProxima() {
        return dataProvaMaisProxima;
    }

}
