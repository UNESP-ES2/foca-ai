package br.unesp.fct.focaai.controller;

import br.unesp.fct.focaai.model.CatalogoConteudos;
import br.unesp.fct.focaai.model.CatalogoRegistrosEstudo;
import br.unesp.fct.focaai.model.Material;
import br.unesp.fct.focaai.model.catalogoMateriais;
import java.util.ArrayList;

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

	// TODO: como ainda não tem sessão de estudo, a função excluirRegistrosDoMaterial() não foi implementada
	public void confirmarExclusaoMaterial(int idMaterial, boolean proceder) {

		CatalogoRegistrosEstudo catalogoRegistrosEstudo = new CatalogoRegistrosEstudo();
		catalogoMateriais catalogoMateriais = new catalogoMateriais();

		if (proceder == true){

			// implementar
			catalogoRegistrosEstudo.excluirRegistrosDoMaterial(idMaterial);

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

	///   // TODO: implementar na sprint de registros
	public void calcularNivelAssimilacao(int idMaterial) {

		///     // Depende de CatalogoRegistrosEstudo.buscarNivelAssimilacaoMaisRecente(idMaterial)
		///     // RF6.26.1 - considera o registro mais recente das sessões validadas
		///     // RF5.15.3 - se não houver registros, retorna "Não compreendido"
	}

	public Boolean verificarTotalMinimoRealizado(String titulo, int novoTotal) {
		return null;
	}

}
