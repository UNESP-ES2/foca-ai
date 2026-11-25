package br.unesp.fct.focaai.model;

import java.time.LocalDateTime;

public class RegistroEstudoMaterial {

	private int idRegistroMaterial;

	private int idRegistroSessao;

	private int idMaterial;

	private int qtdExerciciosRealizados;

	private int qtdPaginasLidas;

	private NivelAssimilacao nivelAssimilacao;

	private LocalDateTime dataRegistro;

	public void RegistroEstudoMaterial(int idRegistroMaterial, int idRegistroSessao, int idMaterial, int qtdExerciciosRealizados, int qtdPaginasLidas, NivelAssimilacao nivelAssimilacaoAtual, LocalDateTime dataRegistro) {

	}

	public int getIdRegistroMaterial() {
		return 0;
	}

	public int getIdRegistroSessao() {
		return 0;
	}

	public int getIdMaterial() {
		return 0;
	}

	public int getQtdExerciciosRealizados() {
		return 0;
	}

	public int getQtdPaginasLidas() {
		return 0;
	}

	public NivelAssimilacao getNivelAssimilacao() {
		return null;
	}

	public LocalDateTime getDataRegistro() {
		return null;
	}

}
