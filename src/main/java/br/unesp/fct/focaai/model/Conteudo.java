package br.unesp.fct.focaai.model;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class Conteudo {

    private int idConteudo;

    private String NomeDisciplina;

    private String titulo;

    private Double percentualDeConclusao;

    private StatusDominio statusDominio;

    private String dataCadastro;

    public Conteudo(){

    }

    public Conteudo(int id, String NomeDisciplina, String titulo) {
        this.idConteudo = id;
        this.NomeDisciplina = NomeDisciplina;
        this.titulo = titulo;
        this.percentualDeConclusao = 0.0;
        this.statusDominio = StatusDominio.NaoCompreendido;
        this.dataCadastro = LocalDateTime.now().toString();
    }

    public int getIdConteudo() {
        return idConteudo;
    }

    public void setIdConteudo(int idConteudo) {
        this.idConteudo = idConteudo;
    }

    public String getNomeDisciplina() {
        return NomeDisciplina;
    }

    public void setNomeDisciplina(String NomeDisciplina) {
        this.NomeDisciplina = NomeDisciplina;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Double getPercentualDeConclusao() {
        return percentualDeConclusao;
    }

    public void setPercentualDeConclusao(Double percentualDeConclusao) {
        this.percentualDeConclusao = percentualDeConclusao;
    }

    public StatusDominio getStatusDominio() {
        return statusDominio;
    }

    public void setStatusDominio(StatusDominio statusDominio) {
        this.statusDominio = statusDominio;
    }

    public String getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(String dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public void calcularPercentualConclusao(ArrayList<Material> materiais) {

    }

    public void atualizarStatusDominio(ArrayList<Material> materiais) {

    }

    // TODO: precisa verificar se há materiais, provas ou sessões de estudo vinculados ao conteúdo
    public Boolean verificarVinculosConteudo(int idConteudo) {

        // materiais
        // if (controladormaterial. ()) return true

        // provas
        // if (controladorprova. ()) return true

        // sessoes
        // if (controladorsessao. ()) return true

        return null;
    }

}
