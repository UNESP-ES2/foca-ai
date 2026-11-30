package br.unesp.fct.focaai.model;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class Conteudo {

    private int idConteudo;

    private int idDisciplina;

    private String titulo;

    private Double percentualDeConclusao;

    private StatusDominio statusDominio;

    private String dataCadastro;

    public Conteudo(){

    }

    public Conteudo(int id, int idDisciplina, String titulo) {
        this.idConteudo = id;
        this.idDisciplina = idDisciplina;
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

    public int getIdDisciplina() {
        return idDisciplina;
    }

    public void setIdDisciplina(int idDisciplina) {
        this.idDisciplina = idDisciplina;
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

        int quantidade_de_materiais_concluido = 0;

        for (Material m: materiais){
            if (m.getNivelAssimilacao() == NivelAssimilacao.Concluido){
                quantidade_de_materiais_concluido += 1;
            }
        }

        if (materiais.size() != 0){
            Double percentual = (double) quantidade_de_materiais_concluido / materiais.size() * 100.0;
            percentual = Math.round(percentual * 100.0) / 100.0;
            setPercentualDeConclusao(percentual);
        }
        else {
            setPercentualDeConclusao(0.0);
        }

    }

    public void atualizarStatusDominio(ArrayList<Material> materiais) {

        NivelAssimilacao n = NivelAssimilacao.Concluido;

        if (materiais.isEmpty()) {
            setStatusDominio(conversaoNivelStatus(NivelAssimilacao.NaoCompreendido));
            return;
        }

        for (Material m: materiais){
            if (m.getNivelAssimilacao() == NivelAssimilacao.Revisar){
                n = NivelAssimilacao.Revisar;
            }
            if (m.getNivelAssimilacao() == NivelAssimilacao.NaoCompreendido){
                n = NivelAssimilacao.NaoCompreendido;
                break;
            }
        }

        setStatusDominio(conversaoNivelStatus(n));
    }

    private StatusDominio conversaoNivelStatus(NivelAssimilacao n){

        if (n == NivelAssimilacao.Revisar){
            return StatusDominio.Revisar;
        }
        if (n == NivelAssimilacao.Concluido){
            return StatusDominio.Concluido;
        }

        return StatusDominio.NaoCompreendido;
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
