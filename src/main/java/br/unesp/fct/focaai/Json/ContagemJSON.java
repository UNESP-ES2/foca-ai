package br.unesp.fct.focaai.Json;

public class ContagemJSON {

    public String nome;
    public int contagem;

    public ContagemJSON(){

    }

    public ContagemJSON(String nome, int contagem) {
        this.nome = nome;
        this.contagem = contagem;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getContagem() {
        return contagem;
    }

    public void setContagem(int contagem) {
        this.contagem = contagem;
    }


}
