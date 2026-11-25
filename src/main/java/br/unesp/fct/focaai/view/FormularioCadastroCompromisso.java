package br.unesp.fct.focaai.view;

import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.TipoCompromisso;
import java.time.LocalDate;
import java.time.LocalTime;

import java.util.ArrayList;

public class FormularioCadastroCompromisso {

	public void cadastrarCompromisso(String disciplina, TipoCompromisso tipo, String titulo, LocalDate data, LocalTime horario) {

	}

	public Boolean validarCamposObrigatorios(String disciplina, TipoCompromisso tipo, String titulo, LocalDate data, LocalTime horario) {
		return null;
	}

	public Boolean validarTituloCompromisso(String titulo) {
		return null;
	}

	public Boolean validarDataEHorario(LocalDate data, LocalTime horario) {
		return null;
	}

	public void selecionarDisciplinaETipoProva(String disciplina, TipoCompromisso tipo) {

	}

	public void exibirFormularioCadastro() {

	}

	public void exibirConteudosParaSelecao(ArrayList<Conteudo> conteudos) {

	}

	public void cadastrarCompromissoProva(String disciplina, ArrayList<Conteudo> conteudos, String titulo, LocalDate data, LocalTime horario) {

	}

	public Boolean validarConteudosProva(String disciplina, ArrayList<Conteudo> conteudos) {
		return null;
	}

	public void exibirMensagemSucesso() {

	}

}
