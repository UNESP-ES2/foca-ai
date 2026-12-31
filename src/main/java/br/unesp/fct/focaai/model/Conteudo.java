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

    public Boolean verificarVinculosConteudo(int idConteudo) {
        // 1. Bloqueia se houver qualquer sessão de estudo vinculada ao conteúdo
        CatalogoSessoesEstudo catSessoes = new CatalogoSessoesEstudo();
        for (SessaoEstudo s : catSessoes.recuperarSessoes()) {
            if (s.getIdConteudo() == idConteudo) {
                return true;
            }
        }

        // 2. Bloqueia se for o único conteúdo associado a uma Prova
        CatalogoCompromisso catCompromisso = new CatalogoCompromisso();
        for (Compromisso comp : catCompromisso.recuperarCompromissos()) {
            if (comp.getTipo() == TipoCompromisso.Prova && comp.getConteudos() != null) {
                boolean contemConteudo = false;
                for (Conteudo c : comp.getConteudos()) {
                    if (c.getIdConteudo() == idConteudo) {
                        contemConteudo = true;
                        break;
                    }
                }
                if (contemConteudo && comp.getConteudos().size() == 1) {
                    return true;
                }
            }
        }

        return false;
    }
}
