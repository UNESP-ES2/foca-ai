package br.unesp.fct.focaai.controller;

import br.unesp.fct.focaai.model.CatalogoConteudos;
import br.unesp.fct.focaai.model.Conteudo;
import java.util.ArrayList;

public class ControladorConteudos {

	public Boolean verificarDuplicidadeConteudo(String disciplina, String titulo) {
		return null;
	}

	public ArrayList listarConteudosDisciplina(String disciplina) {

		CatalogoConteudos c = new CatalogoConteudos();

		return c.listarConteudosDisciplina(disciplina);
	}

	public Conteudo buscarConteudo(String disciplina, String titulo) {
		CatalogoConteudos c = new CatalogoConteudos();

		return c.buscarConteudo(disciplina, titulo);
	}

	public void editarConteudo(int idConteudo, String novoTitulo) {

            CatalogoConteudos c = new CatalogoConteudos();

			String disciplina = buscarDisciplina(idConteudo);

            boolean verificar = c.verificarDuplicidadeConteudo(disciplina, novoTitulo);

			if (verificar == false){
				c.editarConteudo(idConteudo, novoTitulo);
			}
            
	}

	// função extra para encontrar o nome da disciplina daquele conteúdo
	public String buscarDisciplina(int idConteudo){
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
		return null;
	}

	public void cadastrarConteudo(String disciplina, String titulo) {

            CatalogoConteudos c = new CatalogoConteudos();
            
            boolean verificar = c.verificarDuplicidadeConteudo(disciplina, titulo);
            
            if (verificar == false){
                
                c.registrarConteudo(disciplina, titulo);
            }
            
	}

}
