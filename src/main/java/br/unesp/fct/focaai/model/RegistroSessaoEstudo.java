package br.unesp.fct.focaai.model;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class RegistroSessaoEstudo {

	private int idRegistroSessao;

	private int idSessao;

	private int duracaoRealMinutos;

	private LocalDateTime dataValidacao;

	private ArrayList registrosMateriais;

	public void RegistroSessaoEstudo(int idRegistroSessao, int idSessao, int duracaoRealMinutos, LocalDateTime dataValidacao) {

	}

	public int getIdRegistroSessao() {
		return 0;
	}

	public int getIdSessao() {
		return 0;
	}

	public int getDuracaoRealMinutos() {
		return 0;
	}

	public LocalDateTime getDataValidacao() {
		return null;
	}

	public ArrayList getRegistrosMateriais() {
		return null;
	}

	public void adicionarRegistroMaterial(RegistroEstudoMaterial registro) {

	}

	public void removerRegistroMaterial(int idMaterial) {

	}

}
