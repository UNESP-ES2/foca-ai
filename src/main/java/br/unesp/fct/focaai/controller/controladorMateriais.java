package br.unesp.fct.focaai.controller;

import br.unesp.fct.focaai.model.Material;
import br.unesp.fct.focaai.model.catalogoMateriais;
import java.util.ArrayList;

public class controladorMateriais {

	public Material abrirMaterial(String titulo) {
		return null;
	}

	private void cadastrarMaterial(String titulo, String tipo, int qtdExercicios, int qtdPaginas) {
            catalogoMateriais c = new catalogoMateriais();
            
            boolean verificar = c.verificarDuplicidadeTituloMaterial(titulo);
            
            if (verificar == false){
                
                c.registrarMaterial(titulo, tipo, qtdExercicios, qtdPaginas);
            }
            
	}

	private void editarMaterial(String titulo, String tipo, int qtdExercicios, int qtdPaginas) {

	}

	private void confirmarEdicaoMaterial(Boolean confirma) {

	}

	private void confirmarExclusaoMaterial(String titulo, boolean proceder) {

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
