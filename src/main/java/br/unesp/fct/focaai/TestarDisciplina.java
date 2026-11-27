package br.unesp.fct.focaai;

import br.unesp.fct.focaai.controller.ControladorDisciplina;
import br.unesp.fct.focaai.model.Disciplina;

import java.util.ArrayList;

public class TestarDisciplina {

    public static void main(String[] args) {

        ControladorDisciplina controladorDisciplina = new ControladorDisciplina();

        controladorDisciplina.criarDisciplina("Matematica");

        controladorDisciplina.criarDisciplina("Computação");

    }

}
