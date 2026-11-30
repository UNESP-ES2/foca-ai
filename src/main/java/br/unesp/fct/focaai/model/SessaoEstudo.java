package br.unesp.fct.focaai.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

public class SessaoEstudo {

	private int idSessao;

	private String data;

	private String horarioInicio;

	private String horarioTermino;

	private int idDisciplina;

	private int idConteudo;

	private ArrayList<Material> materiais;

	private EstadoSessaoEstudo estado;

	public SessaoEstudo(){

	}

	public SessaoEstudo(int idSessao, LocalDate data, LocalTime horarioInicio, LocalTime horarioTermino, int disciplina, int idConteudo, ArrayList<Material> materiais) {
		this.idSessao = idSessao;
		this.data = data.toString();
		this.horarioInicio = horarioInicio.toString();
		this.horarioTermino = horarioTermino.toString();
		this.idDisciplina = disciplina;
		this.idConteudo = idConteudo;
		this.materiais = materiais;
		this.estado = EstadoSessaoEstudo.Agendada;
	}

	public void setIdSessao(int idSessao) {
		this.idSessao = idSessao;
	}

	public void setData(String data) {
		this.data = data;
	}

	public void setHorarioInicio(String horarioInicio) {
		this.horarioInicio = horarioInicio;
	}

	public void setHorarioTermino(String horarioTermino) {
		this.horarioTermino = horarioTermino;
	}

	public void setDisciplina(int disciplina) {
		this.idDisciplina = disciplina;
	}

	public int getIdConteudo() {
		return idConteudo;
	}

	public void setIdConteudo(int idConteudo) {
		this.idConteudo = idConteudo;
	}

	public void setMateriais(ArrayList<Material> materiais) {
		this.materiais = materiais;
	}

	public void setEstado(EstadoSessaoEstudo estado) {
		this.estado = estado;
	}

	public int getIdSessao() {
		return idSessao;
	}

	public String getData() {
		return data;
	}

	public String getHorarioInicio() {
		return horarioInicio;
	}

	public String getHorarioTermino() {
		return horarioTermino;
	}

	public int getIdDisciplina() {
		return idDisciplina;
	}

	public void setIdDisciplina(int idDisciplina) {
		this.idDisciplina = idDisciplina;
	}

	public ArrayList<Material> getMateriais() {
		return materiais;
	}

	public EstadoSessaoEstudo getEstado() {
		return estado;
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

	public void editarSessao(int idSessao, int disciplina, int idConteudo, ArrayList<Material> materiais, LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
		this.idSessao = idSessao;
		this.data = data.toString();
		this.horarioInicio = horaInicio.toString();
		this.horarioTermino = horaFim.toString();
		this.idDisciplina = disciplina;
		this.idConteudo = idConteudo;
		this.materiais = materiais;
	}

}
