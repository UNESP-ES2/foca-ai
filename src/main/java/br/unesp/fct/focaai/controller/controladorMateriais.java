package br.unesp.fct.focaai.controller;

import br.unesp.fct.focaai.model.Material;
import br.unesp.fct.focaai.model.catalogoMateriais;
import java.util.ArrayList;

public class controladorMateriais {

	public Material abrirMaterial(String titulo) {
		return null;
	}

	public void cadastrarMaterial(int idConteudo, String titulo, String tipo, int qtdExercicios, int qtdPaginas) {
            catalogoMateriais c = new catalogoMateriais();
            
            boolean verificar = c.verificarDuplicidadeTituloMaterial(titulo, idConteudo);
            
            if (verificar == false){
                
                c.registrarMaterial(idConteudo, titulo, tipo, qtdExercicios, qtdPaginas);
            }
            
	}

	public void editarMaterial(String titulo, String tipo, int qtdExercicios, int qtdPaginas) {

	}

	public void confirmarEdicaoMaterial(Boolean confirma) {

	}

	public void confirmarExclusaoMaterial(String titulo, boolean proceder) {

	}

	public Boolean verificarDuplicidadeTituloMaterial(String titulo) {
		return null;
	}

	public ArrayList<Material> listarMateriaisConteudo(int idConteudo) {
		return null;
	}

	public void excluirMaterial(String titulo) {

	}

	public Boolean validarMateriais(ArrayList<Material> materiais) {
		return null;
	}

	public void calcularNivelAssimilacao(int idMaterial) {

	}

	public Boolean verificarTotalMinimoRealizado(String titulo, int novoTotal) {
		return null;
	}

}
