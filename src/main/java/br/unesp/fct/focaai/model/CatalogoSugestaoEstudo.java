package br.unesp.fct.focaai.model;

import java.time.LocalDate;
import java.util.ArrayList;

public class CatalogoSugestaoEstudo {

	private ArrayList<SugestaoEstudo> sugestoes = new ArrayList<>();

	public void adicionarSugestao(SugestaoEstudo nova) {
        if (nova != null) {
            this.sugestoes.add(nova);
        }
    }

    public void removerSugestao(SugestaoEstudo remover) {
        this.sugestoes.remove(remover);
    }

	public ArrayList<SugestaoEstudo> apresentarSugestoes() {
        return sugestoes;
    }

	public void criarSugestao(Conteudo conteudo, double indicePrioridade, boolean temProvaFutura, LocalDate dataProvaMaisProxima) {
		SugestaoEstudo nova = new SugestaoEstudo(conteudo, indicePrioridade, temProvaFutura, dataProvaMaisProxima);
        
		adicionarSugestao(nova);
	}

}
