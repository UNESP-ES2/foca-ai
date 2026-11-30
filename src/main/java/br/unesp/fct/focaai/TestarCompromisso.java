package br.unesp.fct.focaai;

import br.unesp.fct.focaai.controller.ControladorCompromisso;
import br.unesp.fct.focaai.controller.ControladorConteudos;
import br.unesp.fct.focaai.controller.ControladorDisciplina;
import br.unesp.fct.focaai.model.Compromisso;
import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.TipoCompromisso;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class TestarCompromisso {

    public static void main(String[] args) {

        ControladorCompromisso controladorCompromisso = new ControladorCompromisso();
        ControladorDisciplina controladorDisciplina = new ControladorDisciplina();

        controladorCompromisso.confirmarExclusaoCompromisso(4, true);



    }

}
