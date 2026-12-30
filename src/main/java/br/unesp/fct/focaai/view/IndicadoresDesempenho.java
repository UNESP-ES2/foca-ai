package br.unesp.fct.focaai.view;

import br.unesp.fct.focaai.model.PeriodoAnalise;

import java.util.Map;

public class IndicadoresDesempenho {

	private PeriodoAnalise periodo;

	private String filtroDisciplina;

	private int tempoTotalMinutos;

	private int totalExercicios;

	private int totalPaginasLidas;

	private Map tempoPorDisciplina;

	private Map conteudosPorDominioEDisciplina;

	public IndicadoresDesempenho IndicadoresDesempenho(PeriodoAnalise periodo, String filtroDisciplina, int tempoTotalMinutos, int totalExercicios, int totalPaginasLidas) {
		return null;
	}

	public int getTempoTotalMinutos() {
		return 0;
	}

	public int getTotalExercicios() {
		return 0;
	}

	public int getTotalPaginasLidas() {
		return 0;
	}

	public Map getTempoPorDisciplina() {
		return null;
	}

	public Map getConteudosPorDominioEDisciplina() {
		return null;
	}

}
