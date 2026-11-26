/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.unesp.fct.focaai;

import br.unesp.fct.focaai.controller.ControladorConteudos;
import br.unesp.fct.focaai.model.Conteudo;

import java.util.ArrayList;

/**
 *
 * @author Cauan
 */
public class TestarConteudo {
    
    public static void main(String[] args) {
        
        ControladorConteudos c = new ControladorConteudos();

        ArrayList<Conteudo> conts = c.listarConteudosDisciplina("Matematica");

        c.cadastrarConteudo("Matematica", "Calculo 1");

        conts = c.listarConteudosDisciplina("Matematica");

        for (Conteudo cont: conts){
            System.out.println(cont.getTitulo());
        }
    }
    
    
}
