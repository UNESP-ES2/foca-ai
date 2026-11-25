package br.unesp.fct.focaai.view;

import br.unesp.fct.focaai.model.SessaoEstudo;
import br.unesp.fct.focaai.model.Material;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;


public class FormularioAgendamentoSessao {

	public SessaoEstudo agendarSessao(String disciplina, int idConteudo, ArrayList<Material> materiais, LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
		return null;
	}

	public Boolean validarSelecaoConteudoEMateriais(String disciplina, int idConteudo, ArrayList<Material> materiais) {
		return null;
	}

	public Boolean validarDataEHorario(LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
		return null;
	}

	public void exibirFormularioAgendamento() {

	}

	public void exibirMensagemSucesso() {

	}

}
