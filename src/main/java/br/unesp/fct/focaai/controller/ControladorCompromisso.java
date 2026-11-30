package br.unesp.fct.focaai.controller;

import br.unesp.fct.focaai.model.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class ControladorCompromisso {

	private ControladorConteudos controladorConteudos;

	public void cadastrarCompromisso(int idDisciplina, TipoCompromisso tipo, String titulo, LocalDate data, LocalTime horario) {

		CatalogoCompromisso c = new CatalogoCompromisso();

		c.registrarCompromisso(idDisciplina, tipo, titulo, data, horario);

	}

	public ArrayList<Conteudo> selecionarDisciplinaEProva(int idDisciplina) {

		ControladorConteudos controladorConteudos = new ControladorConteudos();

		return controladorConteudos.listarConteudosDisciplina(idDisciplina);
	}

	// RECOMENDAÇÃO
	// use controladorConteudos.buscarConteudo() para encontrar os conteúdos!
	public void cadastrarCompromissoProva(int idDisciplina, TipoCompromisso tipo, String titulo, LocalDate data, LocalTime horario, ArrayList<Conteudo> conteudos) {

		CatalogoCompromisso catalogoCompromisso = new CatalogoCompromisso();

		catalogoCompromisso.cadastrarProva(idDisciplina, tipo, titulo, data, horario, conteudos);

	}

	public ArrayList<Compromisso> recuperarCompromissos() {
		CatalogoCompromisso catalogoCompromisso = new CatalogoCompromisso();

		return catalogoCompromisso.recuperarCompromissos();
	}

	public ArrayList<Conteudo> atualizarConteudosDisponiveis(int idDisciplina) {
		ControladorConteudos controladorConteudos = new ControladorConteudos();

		return controladorConteudos.listarConteudosDisciplina(idDisciplina);
	}

	public void editarCompromisso(int idCompromisso, int idDisciplina, TipoCompromisso tipo, ArrayList<Conteudo> conteudos, String titulo, LocalDate data, LocalTime horario) {
		CatalogoCompromisso catalogoCompromisso = new CatalogoCompromisso();

		catalogoCompromisso.atualizarCompromisso(idCompromisso, idDisciplina, tipo, conteudos, titulo, data, horario);
	}

	public void confirmarExclusaoCompromisso(int idCompromisso, boolean proceder) {
		if (proceder == true){

			CatalogoCompromisso catalogoCompromisso = new CatalogoCompromisso();

			catalogoCompromisso.excluirCompromisso(idCompromisso);


		}
	}

}
