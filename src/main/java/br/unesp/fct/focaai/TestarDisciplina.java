package br.unesp.fct.focaai;

import br.unesp.fct.focaai.controller.ControladorDisciplina;
import br.unesp.fct.focaai.model.Disciplina;

import java.util.ArrayList;

public class TestarDisciplina {

    public static void main(String[] args) {

        ControladorDisciplina controladorDisciplina = new ControladorDisciplina();

        Disciplina ret = controladorDisciplina.buscarDisciplina(1);

        controladorDisciplina.confirmarExclusao(ret, true);

        ArrayList<Disciplina> lista = controladorDisciplina.listarDisciplinas();

        for (Disciplina d : lista){
            System.out.println(d.getNome());
        }

    }

}
