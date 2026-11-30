package br.unesp.fct.focaai.view;

import br.unesp.fct.focaai.controller.controladorMateriais;
import br.unesp.fct.focaai.model.Material;
import java.util.ArrayList;

public class InterfaceApresentacaoMateriais {

	private InterfaceModuloMateriais interfaceModuloMateriais;

	public InterfaceApresentacaoMateriais() {
	}

	public InterfaceApresentacaoMateriais(InterfaceModuloMateriais interfaceModuloMateriais) {
		this.interfaceModuloMateriais = interfaceModuloMateriais;
	}

	public void listarMateriais() {
		if (interfaceModuloMateriais != null) {
			interfaceModuloMateriais.recarregarDados();
		}
	}

	public void listarMateriais(int idConteudo) {
		if (interfaceModuloMateriais != null) {
			interfaceModuloMateriais.consultarMateriais(idConteudo);
		}
	}

	private void excluirMaterial(String titulo) {
		controladorMateriais cm = new controladorMateriais();
		Material m = cm.abrirMaterial(titulo);
		if (m != null && interfaceModuloMateriais != null) {
			interfaceModuloMateriais.solicitarExclusaoMaterial(m);
		}
	}

	public void editarMaterial(String titulo) {
		solicitarEdicaoMaterial(titulo);
	}

	public void abrirMaterial(String titulo) {
		controladorMateriais cm = new controladorMateriais();
		Material m = cm.abrirMaterial(titulo);
		if (m != null) {
			exibirDetalhesMaterial(m);
		}
	}

	private void edicaoMaterial(String titulo) {
		solicitarEdicaoMaterial(titulo);
	}

	public void exibirListagemMateriais(ArrayList<Material> materiais) {
		if (interfaceModuloMateriais != null) {
			interfaceModuloMateriais.exibirListagemMateriais(materiais);
		}
	}

	public void exibirDetalhesMaterial(Material material) {
		if (interfaceModuloMateriais != null) {
			interfaceModuloMateriais.exibirDetalhesMaterial(material);
		}
	}

	public void solicitarEdicaoMaterial(String titulo) {
		controladorMateriais cm = new controladorMateriais();
		Material m = cm.abrirMaterial(titulo);
		if (m != null && interfaceModuloMateriais != null) {
			interfaceModuloMateriais.editarMaterialSelecionado(m);
		}
	}

	public void exibirConfirmacaoExclusao(String titulo) {
		excluirMaterial(titulo);
	}

	public void confirmarExclusaoMaterial(String titulo, boolean proceder) {
		controladorMateriais cm = new controladorMateriais();
		Material m = cm.abrirMaterial(titulo);
		if (m != null && interfaceModuloMateriais != null) {
			interfaceModuloMateriais.confirmarExclusaoMaterial(m, proceder);
		}
	}

	public void exibirMensagemSucesso() {
		if (interfaceModuloMateriais != null) {
			interfaceModuloMateriais.exibirMensagemSucesso();
		}
	}

}
