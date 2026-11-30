package br.unesp.fct.focaai.view;

import br.unesp.fct.focaai.model.Compromisso;
import java.util.ArrayList;

public class InterfaceApresentacaoCompromisso {

	private InterfaceModuloCompromissos interfaceModuloCompromissos;

	public InterfaceApresentacaoCompromisso() {
	}

	public InterfaceApresentacaoCompromisso(InterfaceModuloCompromissos interfaceModuloCompromissos) {
		this.interfaceModuloCompromissos = interfaceModuloCompromissos;
	}

	public void listarCompromissos() {
		if (interfaceModuloCompromissos != null) {
			interfaceModuloCompromissos.consultarCompromissos();
		}
	}

	public void exibirListagemCompromissos(ArrayList<Compromisso> compromissos) {
		if (interfaceModuloCompromissos != null) {
			interfaceModuloCompromissos.exibirListagemCompromissos(compromissos);
		}
	}

	public void selecionarEdicaoCompromisso(int idCompromisso) {
		if (interfaceModuloCompromissos != null) {
			interfaceModuloCompromissos.selecionarEdicaoCompromisso(idCompromisso);
		}
	}

	public void solicitarExclusaoCompromisso(int idCompromisso) {
		if (interfaceModuloCompromissos != null) {
			interfaceModuloCompromissos.solicitarExclusaoCompromisso(idCompromisso);
		}
	}

	public void exibirConfirmacaoExclusao(int idCompromisso) {
		solicitarExclusaoCompromisso(idCompromisso);
	}

	public void confirmarExclusaoCompromisso(int idCompromisso, boolean proceder) {
		if (interfaceModuloCompromissos != null) {
			interfaceModuloCompromissos.confirmarExclusaoCompromisso(idCompromisso, proceder);
		}
	}

	public void exibirMensagemSucesso() {
		if (interfaceModuloCompromissos != null) {
			interfaceModuloCompromissos.exibirMensagemSucesso();
		}
	}

}
