package br.unesp.fct.focaai.controller;

import java.time.LocalDate;
import java.util.ArrayList;

import br.unesp.fct.focaai.model.*;


public class ControladorSugestoes {

	private CatalogoConteudos catalogoConteudos;

	private CatalogoCompromisso catalogoCompromisso;

	private ArrayList<SugestaoEstudo> sugestaoEstudo;

	public ArrayList gerarSugestoesEstudo() {
		return null;
	}

	public double calcularIndicePrioridadeAHP(Conteudo conteudo, LocalDate dataProvaMaisProxima) {
		return 0;
	}

	public ArrayList ordenarSugestoesPorPrioridade(ArrayList sugestoes) {
		return null;
	}

	public ArrayList provasMaisProximas(ArrayList<Conteudo> conteudos, ArrayList<Compromisso> compromissos) {
		return null;
	}

}
