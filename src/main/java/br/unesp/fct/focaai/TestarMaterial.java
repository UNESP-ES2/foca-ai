package br.unesp.fct.focaai;

import br.unesp.fct.focaai.controller.ControladorConteudos;
import br.unesp.fct.focaai.controller.ControladorDisciplina;
import br.unesp.fct.focaai.controller.controladorMateriais;
import br.unesp.fct.focaai.model.Material;

import java.util.ArrayList;

public class TestarMaterial {

    public static void main(String[] args) {


        ControladorConteudos controladorConteudos = new ControladorConteudos();
        controladorMateriais controladorMateriais = new controladorMateriais();

        // depende de sessão de estudo!
        //controladorMateriais.editarMaterial(1, 1, "", "", 5, 10);

    }


}
