package br.unesp.fct.focaai.controller;

import br.unesp.fct.focaai.model.CatalogoConteudos;
import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.Disciplina;

import java.util.ArrayList;

public class ControladorConteudos {

	public Boolean verificarDuplicidadeConteudo(String disciplina, String titulo) {
		return null;
	}

	public ArrayList<Conteudo> listarConteudosDisciplina(int disciplina) {

		CatalogoConteudos c = new CatalogoConteudos();

		return c.listarConteudosDisciplina(disciplina);
	}

	public Conteudo buscarConteudo(int disciplina, String titulo) {
		CatalogoConteudos c = new CatalogoConteudos();

		return c.buscarConteudo(disciplina, titulo);
	}

	public Conteudo buscarConteudo(int idConteudo){
		CatalogoConteudos c = new CatalogoConteudos();

		return c.buscarConteudo(idConteudo);
	}

	public void editarConteudo(int idConteudo, String novoTitulo) {

            CatalogoConteudos c = new CatalogoConteudos();

			int disciplina = buscarDisciplina(idConteudo);

            boolean verificar = c.verificarDuplicidadeConteudo(disciplina, novoTitulo, idConteudo);

			if (verificar == false){
				c.editarConteudo(idConteudo, novoTitulo);
			}
            
	}

	// função extra para encontrar o id da disciplina daquele conteúdo
	public int buscarDisciplina(int idConteudo){
		CatalogoConteudos c = new CatalogoConteudos();

		return c.buscarDisciplina(idConteudo);
	}


	public void solicitarExclusaoConteudo(int idConteudo) {

		CatalogoConteudos c = new CatalogoConteudos();

		c.verificarVinculosConteudo(idConteudo);
	}

	public void confirmarExclusaoConteudo(int idConteudo, boolean proceder) {

		CatalogoConteudos c = new CatalogoConteudos();

		if (proceder == true){
			c.excluirConteudo(idConteudo);
		}
	}

	public Boolean validarConteudo(int idConteudo, String disciplina) {
		CatalogoConteudos catalogoConteudos = new CatalogoConteudos();

		return catalogoConteudos.validarConteudo(idConteudo, disciplina);
	}

	public void cadastrarConteudo(int idDisciplina, String titulo) {

            CatalogoConteudos c = new CatalogoConteudos();
            
            boolean verificar = c.verificarDuplicidadeConteudo(idDisciplina, titulo);
            
            if (verificar == false){
                
                c.registrarConteudo(idDisciplina, titulo);
            }
            
	}

}
