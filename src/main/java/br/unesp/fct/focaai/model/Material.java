package br.unesp.fct.focaai.model;

public class Material {

    private String titulo;

    private String tipo;

    private int qtdExercicios;

    private int qtdPaginas;

    private int idMaterial;

    private int idConteudo;

    private NivelAssimilacao nivelAssimilacao;

    public Material(){}

    public Material(int idMaterial, int idConteudo, String titulo, String tipo, int qtdExercicios, int qtdPaginas) {
        this.idMaterial = idMaterial;
        this.idConteudo = idConteudo;
        this.titulo = titulo;
        this.tipo = tipo;
        this.qtdExercicios = qtdExercicios;
        this.qtdPaginas = qtdPaginas;
        this.nivelAssimilacao = NivelAssimilacao.NaoCompreendido;
    }
    
    public Material create(int idMaterial, int idConteudo, String titulo, String tipo, int qtdExercicios, int qtdPaginas) {
        return new Material(idMaterial, idConteudo, titulo, tipo, qtdExercicios, qtdPaginas);
    }

    public int getIdConteudo() {
        return idConteudo;
    }

    public void setIdConteudo(int idConteudo) {
        this.idConteudo = idConteudo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public int getQtdExercicios() {
        return qtdExercicios;
    }

    public void setQtdExercicios(int qtdExercicios) {
        this.qtdExercicios = qtdExercicios;
    }

    public int getQtdPaginas() {
        return qtdPaginas;
    }

    public void setQtdPaginas(int qtdPaginas) {
        this.qtdPaginas = qtdPaginas;
    }

    public int getIdMaterial() {
        return idMaterial;
    }

    public void setIdMaterial(int idMaterial) {
        this.idMaterial = idMaterial;
    }

    public NivelAssimilacao getNivelAssimilacao() {
        return nivelAssimilacao;
    }

    public void setNivelAssimilacao(NivelAssimilacao nivelAssimilacao) {
        this.nivelAssimilacao = nivelAssimilacao;
    }

    public void editarMaterial(String titulo, String tipo, int qtdExercicios, int qtdPaginas) {
        this.titulo = titulo;
        this.tipo = tipo;
        if (tipo != null && (tipo.equalsIgnoreCase("Prático") || tipo.equalsIgnoreCase("Pratico"))) {
            this.qtdExercicios = qtdExercicios;
            this.qtdPaginas = 0;
        } else {
            this.qtdExercicios = 0;
            this.qtdPaginas = qtdPaginas;
        }
    }

    public void calcularNivelAssimilacao(int idMaterial) {

    }

    public void zerarQuantidadeRealizadaAnterior() {

    }

}
