package br.unesp.fct.focaai.view;

import br.unesp.fct.focaai.controller.ControladorConteudos;
import br.unesp.fct.focaai.controller.ControladorDisciplina;
import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.Disciplina;
import java.util.ArrayList;

public class InterfaceApresentacaoConteudos {

	private InterfaceModuloConteudos interfaceModuloConteudos;
	private FormularioCadastroConteudo formularioCadastroConteudo;

	public InterfaceApresentacaoConteudos() {
	}

	public InterfaceApresentacaoConteudos(InterfaceModuloConteudos interfaceModuloConteudos) {
		this.interfaceModuloConteudos = interfaceModuloConteudos;
	}

	public void cadastrarConteudo(String disciplina) {
		if (interfaceModuloConteudos != null) {
			ControladorDisciplina cd = new ControladorDisciplina();
			Disciplina d = cd.buscarDisciplina(disciplina);
			if (d != null) {
				interfaceModuloConteudos.selecionarDisciplina(d);
			}
			interfaceModuloConteudos.cadastrarConteudo();
		} else if (formularioCadastroConteudo != null) {
			formularioCadastroConteudo.exibirFormularioCadastro(disciplina);
		}
	}

	public void consultarConteudos(String disciplina) {
		if (interfaceModuloConteudos != null) {
			ControladorDisciplina cd = new ControladorDisciplina();
			Disciplina d = cd.buscarDisciplina(disciplina);
			if (d != null) {
				interfaceModuloConteudos.consultarConteudos(d.getIdDisciplina());
			}
		}
	}

	public void pesquisarConteudo(String disciplina, String titulo) {
		if (interfaceModuloConteudos != null) {
			ControladorDisciplina cd = new ControladorDisciplina();
			Disciplina d = cd.buscarDisciplina(disciplina);
			if (d != null) {
				interfaceModuloConteudos.selecionarDisciplina(d);
			}
			interfaceModuloConteudos.pesquisarConteudo(titulo);
		}
	}

	public void editarConteudo(int idConteudo) {
		selecionarEdicaoConteudo(idConteudo);
	}

	public void solicitarExclusaoConteudo(int idConteudo) {
		if (interfaceModuloConteudos != null) {
			interfaceModuloConteudos.solicitarExclusaoConteudo(idConteudo);
		}
	}

	public void exibirListagemConteudos(ArrayList<Conteudo> conteudos) {
		if (interfaceModuloConteudos != null) {
			interfaceModuloConteudos.exibirListagemConteudos(conteudos);
		}
	}

	public void exibirConteudosEncontrados(ArrayList<Conteudo> conteudos) {
		if (interfaceModuloConteudos != null) {
			interfaceModuloConteudos.exibirListagemConteudos(conteudos);
		}
	}

	public void selecionarEdicaoConteudo(int idConteudo) {
		if (interfaceModuloConteudos != null) {
			ControladorConteudos cc = new ControladorConteudos();
			Conteudo c = cc.buscarConteudo(idConteudo);
			if (c != null) {
				interfaceModuloConteudos.selecionarEdicaoConteudo(c);
			}
		}
	}

	public void exibirConfirmacaoComAlertas(boolean podeExcluir, boolean temVinculos) {
		if (interfaceModuloConteudos != null) {
			interfaceModuloConteudos.exibirConfirmacaoComAlertas(podeExcluir, temVinculos);
		}
	}

	public void confirmarExclusaoConteudo(int idConteudo, boolean proceder) {
		if (interfaceModuloConteudos != null) {
			interfaceModuloConteudos.confirmarExclusaoConteudo(idConteudo, proceder);
		}
	}

	public void exibirMensagemSucesso() {
		if (interfaceModuloConteudos != null) {
			interfaceModuloConteudos.exibirMensagemSucesso();
		}
	}

}
