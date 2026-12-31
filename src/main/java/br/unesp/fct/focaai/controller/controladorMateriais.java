package br.unesp.fct.focaai.controller;

import java.util.ArrayList;

import br.unesp.fct.focaai.model.CatalogoRegistrosEstudo;
import br.unesp.fct.focaai.model.CatalogoSessoesEstudo;
import br.unesp.fct.focaai.model.Material;
import br.unesp.fct.focaai.model.catalogoMateriais;

public class controladorMateriais {

	public Material abrirMaterial(String titulo) {
		catalogoMateriais c = new catalogoMateriais();

		return c.buscarMaterial(titulo);
	}

	public void cadastrarMaterial(int idConteudo, String titulo, String tipo, int qtdExercicios, int qtdPaginas) {
            catalogoMateriais c = new catalogoMateriais();
            
            boolean verificar = c.verificarDuplicidadeTituloMaterial(titulo, idConteudo);
            
            if (verificar == false){
                
                Material m = c.registrarMaterial(idConteudo, titulo, tipo, qtdExercicios, qtdPaginas);
            }
            
	}

	// TODO: para implementar o restante, precisa da parte de sessões de estudo
	public void editarMaterial(int idMaterial, int idConteudo, String titulo, String tipo, int qtdExercicios, int qtdPaginas) {

		catalogoMateriais c = new catalogoMateriais();

		boolean verificar = c.verificarDuplicidadeTituloMaterial(titulo, idConteudo);

		if (verificar == false){
			boolean verificar2;

			// prático -> verifica se a nova quantidade de exercícios não é menor que a registrada
			if (tipo.equals("Prático")){
				verificar2 = c.verificarTotalMinimoRealizadoPratico(idMaterial, qtdExercicios);
			}

			// teórico -> verifica se a nova quantidade de páginas não é menor que a registrada
			else{
				verificar2 = c.verificarTotalMinimoRealizadoTeorico(idMaterial, qtdPaginas);
			}


		}

	}

	public void confirmarEdicaoMaterial(Boolean confirma) {

	}

	public void confirmarExclusaoMaterial(int idMaterial, boolean proceder) {

		CatalogoRegistrosEstudo catalogoRegistrosEstudo = new CatalogoRegistrosEstudo();
		catalogoMateriais catalogoMateriais = new catalogoMateriais();
		CatalogoSessoesEstudo catalogoSessoesEstudo = new CatalogoSessoesEstudo();

		if (proceder == true){

			catalogoRegistrosEstudo.excluirRegistrosDoMaterial(idMaterial);

			ArrayList<Integer> sessoesExcluidas = catalogoSessoesEstudo.desvincularOuExcluirSessoesDoMaterial(idMaterial);
			for (int idSessaoExcluida : sessoesExcluidas) {
				catalogoRegistrosEstudo.excluirRegistrosDaSessao(idSessaoExcluida);
			}

			catalogoMateriais.excluirMaterial(idMaterial);
		}
	}

	public Boolean verificarDuplicidadeTituloMaterial(String titulo) {
		return null;
	}

	public ArrayList<Material> listarMateriaisConteudo(int idConteudo) {
		catalogoMateriais c = new catalogoMateriais();

		return c.listarMateriais(idConteudo);
	}

	public void excluirMaterial(String titulo) {

	}

	public Boolean validarMateriais(int idConteudo, ArrayList<Material> materiais) {
		catalogoMateriais catalogoMateriais = new catalogoMateriais();

		return catalogoMateriais.validarMateriais(idConteudo, materiais);
	}

	
	public void calcularNivelAssimilacao(int idMaterial) {

		catalogoMateriais catalogo = new catalogoMateriais();
    	catalogo.calcularNivelAssimilacao(idMaterial);
	
	}

	public Boolean verificarTotalMinimoRealizado(String titulo, int novoTotal) {
		return null;
	}

}
