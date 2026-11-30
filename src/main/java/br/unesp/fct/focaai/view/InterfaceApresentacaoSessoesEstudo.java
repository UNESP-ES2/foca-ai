package br.unesp.fct.focaai.view;

public class InterfaceApresentacaoSessoesEstudo {

	private InterfaceModuloSessoesEstudo interfaceModuloSessoesEstudo;

	public InterfaceApresentacaoSessoesEstudo() {
	}

	public InterfaceApresentacaoSessoesEstudo(InterfaceModuloSessoesEstudo interfaceModuloSessoesEstudo) {
		this.interfaceModuloSessoesEstudo = interfaceModuloSessoesEstudo;
	}

	public void solicitarExclusaoDeSessao(int idSessao) {
		if (interfaceModuloSessoesEstudo != null) {
			interfaceModuloSessoesEstudo.solicitarExclusaoDeSessao(idSessao);
		}
	}

	public Boolean confirmarExclusao(int idSessao) {
		solicitarExclusaoDeSessao(idSessao);
		return true;
	}

	public void exibirConfirmacaoExclusao(int idSessao) {
		solicitarExclusaoDeSessao(idSessao);
	}

	public void confirmarExclusaoSessao(int idSessao, boolean proceder) {
		if (interfaceModuloSessoesEstudo != null) {
			interfaceModuloSessoesEstudo.confirmarExclusaoSessao(idSessao, proceder);
		}
	}

	public void exibirMensagemSucesso() {
		if (interfaceModuloSessoesEstudo != null) {
			interfaceModuloSessoesEstudo.exibirMensagemSucesso();
		}
	}

}
