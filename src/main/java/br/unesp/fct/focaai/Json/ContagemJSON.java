/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.unesp.fct.focaai.Json;

/**
 *
 * @author Cauan
 */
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
