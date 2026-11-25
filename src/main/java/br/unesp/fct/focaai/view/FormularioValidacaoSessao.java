package br.unesp.fct.focaai.view;

import br.unesp.fct.focaai.model.NivelAssimilacao;
import br.unesp.fct.focaai.model.SessaoEstudo;
import br.unesp.fct.focaai.model.RegistroEstudoMaterial;
import br.unesp.fct.focaai.model.Material;
import java.util.ArrayList;

public class FormularioValidacaoSessao {

	public void confirmarRealizacaoSessao(int idSessao, int duracaoReal, RegistroEstudoMaterial registrosMateriais, NivelAssimilacao nivelAssimilacao) {

	}

	public Boolean validarDuracaoReal(int duracaoReal) {
		return null;
	}

	public Boolean validarNiveisAssimilacao(ArrayList niveisAssimilacao) {
		return null;
	}

	public void exibirFormularioValidacao(SessaoEstudo sessao) {

	}

	public Boolean validarSelecaoMateriaisEstudados(ArrayList<Material> materiaisEstudados) {
		return null;
	}

	public void registrarSessaoNaoRealizada(int idSessao) {

	}

	public void exibirMensagemSucesso() {

	}

}
