package br.unesp.fct.focaai.model;

import java.time.LocalDateTime;

public class RegistroEstudoMaterial {

	private int idRegistroMaterial;

	private int idRegistroSessao;

	private int idMaterial;

	private String tipoMaterial;

	private int qtdExerciciosRealizados;

	private int qtdPaginasLidas;

	private NivelAssimilacao nivelAssimilacao;

	private String dataRegistro;

	public RegistroEstudoMaterial() {}

	public RegistroEstudoMaterial(int idRegistroMaterial, int idRegistroSessao, int idMaterial,
                                  int qtdExerciciosRealizados, int qtdPaginasLidas,
                                  NivelAssimilacao nivelAssimilacaoAtual, LocalDateTime dataRegistro) {
        this.idRegistroMaterial = idRegistroMaterial;
        this.idRegistroSessao = idRegistroSessao;
        this.idMaterial = idMaterial;
        this.qtdExerciciosRealizados = qtdExerciciosRealizados;
        this.qtdPaginasLidas = qtdPaginasLidas;
        this.nivelAssimilacao = nivelAssimilacaoAtual;
        this.dataRegistro = (dataRegistro != null) ? dataRegistro.toString() : LocalDateTime.now().toString();
    }

    public int getIdRegistroMaterial() {
        return idRegistroMaterial; 
    }


	public void setIdRegistroMaterial(int idRegistroMaterial) {
        this.idRegistroMaterial = idRegistroMaterial;
    }

    public int getIdRegistroSessao() {
        return idRegistroSessao;
    }

    public void setIdRegistroSessao(int idRegistroSessao) {
        this.idRegistroSessao = idRegistroSessao;
    }

    public int getIdMaterial() {
        return idMaterial;
    }

    public void setIdMaterial(int idMaterial) {
        this.idMaterial = idMaterial;
    }

    public String getTipoMaterial() {
        return tipoMaterial;
    }

    public void setTipoMaterial(String tipoMaterial) {
        this.tipoMaterial = tipoMaterial;
    }

    public int getQtdExerciciosRealizados() {
        return qtdExerciciosRealizados;
    }

    public void setQtdExerciciosRealizados(int qtdExerciciosRealizados) {
        this.qtdExerciciosRealizados = qtdExerciciosRealizados;
    }

    public int getQtdPaginasLidas() {
        return qtdPaginasLidas;
    }

    public void setQtdPaginasLidas(int qtdPaginasLidas) {
        this.qtdPaginasLidas = qtdPaginasLidas;
    }

    public NivelAssimilacao getNivelAssimilacao() {
        return nivelAssimilacao;
    }

    public void setNivelAssimilacao(NivelAssimilacao nivelAssimilacao) {
        this.nivelAssimilacao = nivelAssimilacao;
    }

    public String getDataRegistro() {
        return dataRegistro;
    }

    public void setDataRegistro(String dataRegistro) {
        this.dataRegistro = dataRegistro;
    }

}
