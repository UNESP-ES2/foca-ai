package br.unesp.fct.focaai.controller;

import br.unesp.fct.focaai.model.*;
import br.unesp.fct.focaai.view.IndicadoresDesempenho;

import java.util.ArrayList;

public class ControladorDesempenho {

	private CatalogoSessoesEstudo catalogoSessoesEstudo;

	private CatalogoRegistrosEstudo catalogoRegistrosEstudo;

	private CatalogoDisciplinas catalogoDisciplinas;

	private CatalogoConteudos catalogoConteudos;

	private IndicadoresDesempenho[] indicadoresDesempenho;

	public ArrayList carregarFiltrosDesempenho() {
		return null;
	}

	public IndicadoresDesempenho gerarIndicadoresDesempenho(PeriodoAnalise periodo, String filtroDisciplina) {
		return null;
	}

	public IndicadoresDesempenho calcularIndicadoresNumericos(ArrayList registrosSessoes, ArrayList registrosMateriais) {
		return null;
	}

	public IndicadoresDesempenho gerarDadosGraficos(ArrayList registrosSessoes, ArrayList sessoes, ArrayList disciplinas, ArrayList conteudos) {
		return null;
	}

	public void filtrarRegistrosResgatados(PeriodoAnalise periodo, String filtroDisciplina, ArrayList<SessaoEstudo> sessoesEstudo, ArrayList registrosSessoes, ArrayList disciplinas, ArrayList<Conteudo> conteudos) {

	}

}
