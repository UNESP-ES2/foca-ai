package br.unesp.fct.focaai.model;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class RegistroSessaoEstudo {

	private int idRegistroSessao;

	private int idSessao;

	private int duracaoRealMinutos;

	private String dataValidacao;

	private ArrayList<RegistroEstudoMaterial> registrosMateriais = new ArrayList<>();

	public RegistroSessaoEstudo(){
	}

	public RegistroSessaoEstudo(int idRegistroSessao, int idSessao, int duracaoRealMinutos, LocalDateTime dataValidacao) {
        this.idRegistroSessao = idRegistroSessao;
        this.idSessao = idSessao;
        this.duracaoRealMinutos = duracaoRealMinutos;
        this.dataValidacao = (dataValidacao != null) ? dataValidacao.toString() : LocalDateTime.now().toString();
        this.registrosMateriais = new ArrayList<>();
    }

    public int getIdRegistroSessao() {
        return idRegistroSessao;
    }

    public void setIdRegistroSessao(int idRegistroSessao) {
        this.idRegistroSessao = idRegistroSessao;
    }

    public int getIdSessao() {
        return idSessao;
    }

    public void setIdSessao(int idSessao) {
        this.idSessao = idSessao;
    }

    public int getDuracaoRealMinutos() {
        return duracaoRealMinutos;
    }

    public void setDuracaoRealMinutos(int duracaoRealMinutos) {
        this.duracaoRealMinutos = duracaoRealMinutos;
    }

    public String getDataValidacao() {
        return dataValidacao;
    }

    public void setDataValidacao(String dataValidacao) {
        this.dataValidacao = dataValidacao;
    }

    public ArrayList<RegistroEstudoMaterial> getRegistrosMateriais() {
        return registrosMateriais;
    }

    public void setRegistrosMateriais(ArrayList<RegistroEstudoMaterial> registrosMateriais) {
        this.registrosMateriais = (registrosMateriais != null) ? registrosMateriais : new ArrayList<>();
    }

    public void adicionarRegistroMaterial(RegistroEstudoMaterial registro) {
        if (registro != null) {
            this.registrosMateriais.add(registro);
        }
    }

    public void removerRegistroMaterial(int idMaterial) {
        this.registrosMateriais.removeIf(r -> r.getIdMaterial() == idMaterial);
    }

}
