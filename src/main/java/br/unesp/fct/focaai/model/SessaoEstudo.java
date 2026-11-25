package br.unesp.fct.focaai.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

public class SessaoEstudo {

	private int idSessao;

	private LocalDate data;

	private LocalTime horarioInicio;

	private LocalTime horarioTermino;

	private String disciplina;

	private int idConteudo;

	private ArrayList<Material> materiais;

	private EstadoSessaoEstudo estado;

	public void SessaoEstudo(LocalDate data, LocalTime horaInicio, LocalTime horaTermino, String disciplina, int conteudo, ArrayList<Material> materiais) {

	}

	public int getIdSessao() {
		return 0;
	}

	public LocalDate getData() {
		return null;
	}

	public LocalTime getHorarioInicio() {
		return null;
	}

	public LocalTime getHorarioTermino() {
		return null;
	}

	public String getDisciplina() {
		return null;
	}

	public int getConteudo() {
		return 0;
	}

	public ArrayList<Material> getMateriais() {
		return null;
	}

	public EstadoSessaoEstudo getEstado() {
		return null;
	}

	public LocalDateTime getDataHoraInicio() {
		return null;
	}

	public LocalDateTime getDataHoraTermino() {
		return null;
	}

	public void editarAgendamento(LocalDate data, LocalTime horarioInicio, LocalTime horarioTermino, int idDisciplina, int idConteudo, ArrayList<Material> materiais) {

	}

	public void adicionarMaterial(Material novo) {

	}

	public void removerMaterial(int idMaterial) {

	}

	public Boolean possuiMaterial(int idMaterial) {
		return null;
	}

	public int quantidadeMateriais() {
		return 0;
	}

	public void marcarPendente() {

	}

	public void marcarValidacao() {

	}

	public void editarSessao(int idSessao, String disciplina, int idConteudo, ArrayList<Material> materiais, LocalDate data, LocalTime horaInicio, LocalTime horaFim) {

	}

}
