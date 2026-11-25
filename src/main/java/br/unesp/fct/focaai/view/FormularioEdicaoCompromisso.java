package br.unesp.fct.focaai.view;

import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.Compromisso;
import br.unesp.fct.focaai.model.TipoCompromisso;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class FormularioEdicaoCompromisso {

	public void exibirFormularioEdicao(Compromisso compromisso) {

	}

	public void alterarTipoParaProva(String disciplina, TipoCompromisso tipo) {

	}

	public void alterarDisciplinaCompromisso(String novaDisciplina) {

	}

	public void alterarTipoParaNaoProva(TipoCompromisso tipo) {

	}

	public void desabilitarAssociacaoConteudos() {

	}

	public void exibirConteudosParaSelecao(ArrayList<Conteudo> conteudos) {

	}

	public void editarCompromisso(int idCompromisso, String disciplina, TipoCompromisso tipo, ArrayList<Conteudo> conteudos, String titulo, LocalDate data, LocalTime horario) {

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

	public Boolean validarConteudosProva(String disciplina, ArrayList<Conteudo> conteudos) {
		return null;
	}

	public void exibirMensagemSucesso() {

	}

}
