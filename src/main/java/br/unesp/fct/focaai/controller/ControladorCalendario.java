package br.unesp.fct.focaai.controller;

import br.unesp.fct.focaai.model.CatalogoCompromisso;
import br.unesp.fct.focaai.model.CatalogoSessoesEstudo;
import br.unesp.fct.focaai.model.ProgramacaoCalendario;

import java.time.LocalDate;
import java.util.ArrayList;

public class ControladorCalendario {

	private CatalogoCompromisso catalogoCompromisso;

	private CatalogoSessoesEstudo catalogoSessoesEstudo;

	private ProgramacaoCalendario[] programacaoCalendario;

	public ProgramacaoCalendario consultarProgramacaoCalendario(LocalDate periodo) {
		return null;
	}

	public ArrayList identificarCompromissosParaAlerta(ArrayList compromissos) {
		return null;
	}

}
