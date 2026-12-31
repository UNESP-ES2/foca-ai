package br.unesp.fct.focaai.view;

import br.unesp.fct.focaai.model.PeriodoAnalise;
import br.unesp.fct.focaai.model.StatusDominio;

import java.util.LinkedHashMap;
import java.util.Map;

public class IndicadoresDesempenho {

	private PeriodoAnalise periodo;
	private String filtroDisciplina;
	private int tempoTotalMinutos;
	private int totalExercicios;
	private int totalPaginasLidas;

	// atributo extra pra ajudar a interface!
	private boolean possuiRegistros;

	private Map<String, Integer> tempoPorDisciplina = new LinkedHashMap<>();
	private Map<String, Map<StatusDominio, Integer>> conteudosPorDominioEDisciplina = new LinkedHashMap<>();

	public IndicadoresDesempenho(PeriodoAnalise periodo, String filtroDisciplina,
								 int tempoTotalMinutos, int totalExercicios, int totalPaginasLidas) {
		this.periodo = periodo;
		this.filtroDisciplina = filtroDisciplina;
		this.tempoTotalMinutos = tempoTotalMinutos;
		this.totalExercicios = totalExercicios;
		this.totalPaginasLidas = totalPaginasLidas;
		this.possuiRegistros = true;
	}

	public PeriodoAnalise getPeriodo() {
		return periodo;
	}

	public void setPeriodo(PeriodoAnalise periodo) {
		this.periodo = periodo;
	}

	public String getFiltroDisciplina() {
		return filtroDisciplina;
	}

	public void setFiltroDisciplina(String filtroDisciplina) {
		this.filtroDisciplina = filtroDisciplina;
	}

	public int getTempoTotalMinutos() {
		return tempoTotalMinutos;
	}

	public int getTotalExercicios() {
		return totalExercicios;
	}

	public int getTotalPaginasLidas() {
		return totalPaginasLidas;
	}

	public boolean isPossuiRegistros() {
		return possuiRegistros;
	}

	public void setPossuiRegistros(boolean possuiRegistros) {
		this.possuiRegistros = possuiRegistros;
	}

	public Map<String, Integer> getTempoPorDisciplina() {
		return tempoPorDisciplina;
	}

	public void setTempoPorDisciplina(Map<String, Integer> tempoPorDisciplina) {
		this.tempoPorDisciplina = tempoPorDisciplina;
	}

	public Map<String, Map<StatusDominio, Integer>> getConteudosPorDominioEDisciplina() {
		return conteudosPorDominioEDisciplina;
	}

	public void setConteudosPorDominioEDisciplina(Map<String, Map<StatusDominio, Integer>> conteudosPorDominioEDisciplina) {
		this.conteudosPorDominioEDisciplina = conteudosPorDominioEDisciplina;
	}

}
