package br.unesp.fct.focaai.view;

import br.unesp.fct.focaai.controller.ControladorConteudos;
import br.unesp.fct.focaai.model.Conteudo;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class FormularioEdicaoConteudo {

	private ControladorConteudos controladorConteudos;
	private Stage stagePrincipal;
	private Runnable acaoPosEdicao;

	private Stage stageModal;
	private TextField campoTitulo;
	private Label labelErro;
	private Conteudo conteudoEmEdicao;

	public FormularioEdicaoConteudo(ControladorConteudos controlador, Stage stage, Runnable acaoPosEdicao) {
		this.controladorConteudos = controlador;
		this.stagePrincipal = stage;
		this.acaoPosEdicao = acaoPosEdicao;

		criarComponentes();
	}

	private void criarComponentes() {
		stageModal = new Stage();
		stageModal.initOwner(stagePrincipal);
		stageModal.initModality(Modality.APPLICATION_MODAL);
		stageModal.setTitle("Editar Conteúdo");

		Label lblTitulo = new Label("Editar Conteúdo");
		lblTitulo.getStyleClass().add("app-title");
		lblTitulo.setStyle("-fx-font-size: 16px;");

		Label lblCampo = new Label("Título do Conteúdo *:");
		lblCampo.getStyleClass().add("form-label");

		campoTitulo = new TextField();
		campoTitulo.getStyleClass().add("form-input");

		labelErro = new Label();
		labelErro.getStyleClass().add("form-error");
		labelErro.setWrapText(true);

		Button btnSalvar = new Button("Salvar Alterações");
		btnSalvar.getStyleClass().add("btn-primary");

		Button btnCancelar = new Button("Cancelar");
		btnCancelar.getStyleClass().add("btn-secondary");

		btnSalvar.setOnAction(e -> {
			if (conteudoEmEdicao != null) {
				editarConteudo(conteudoEmEdicao.getIdConteudo(), campoTitulo.getText());
			}
		});
		btnCancelar.setOnAction(e -> stageModal.close());

		HBox botoes = new HBox(10, btnCancelar, btnSalvar);
		botoes.setAlignment(Pos.CENTER_RIGHT);

		VBox layout = new VBox(10,
				lblTitulo,
				lblCampo,
				campoTitulo,
				labelErro,
				botoes
		);
		layout.getStyleClass().add("modal-pane");

		Scene cenaModal = new Scene(layout, 430, 240);
		var cssUrl = getClass().getResource("/br/unesp/fct/focaai/styles.css");
		if (cssUrl != null) {
			cenaModal.getStylesheets().add(cssUrl.toExternalForm());
		}

		stageModal.setScene(cenaModal);
		stageModal.setResizable(false);
	}

	public void exibirFormularioEdicao(Conteudo conteudo) {
		if (conteudo == null) return;
		this.conteudoEmEdicao = conteudo;
		this.campoTitulo.setText(conteudo.getTitulo());
		this.labelErro.setText("");
		this.stageModal.showAndWait();
	}

	public void exibirFormularioEdicao(int idConteudo, String tituloAtual) {
		Conteudo c = controladorConteudos.buscarConteudo(idConteudo);
		if (c == null) {
			c = new Conteudo();
			c.setIdConteudo(idConteudo);
			c.setIdDisciplina(controladorConteudos.buscarDisciplina(idConteudo));
			c.setTitulo(tituloAtual);
		}
		exibirFormularioEdicao(c);
	}

	public void editarConteudo(int idConteudo, String novoTitulo) {
		if (validarTituloConteudo(novoTitulo) == false) return;

		String tituloLimpo = novoTitulo.trim();

		// TODO: backend verificarDuplicidadeConteudo nao ignora o proprio idConteudo na edicao
		if (conteudoEmEdicao != null && conteudoEmEdicao.getTitulo() != null
				&& conteudoEmEdicao.getTitulo().trim().equals(tituloLimpo)) {
			stageModal.close();
			return;
		}
		if (conteudoEmEdicao != null && conteudoEmEdicao.getTitulo() != null
				&& conteudoEmEdicao.getTitulo().trim().equalsIgnoreCase(tituloLimpo)) {
			labelErro.setText("O backend atual não permite alterar apenas maiúsculas/minúsculas do próprio título.");
			return;
		}

		try {
			controladorConteudos.editarConteudo(idConteudo, tituloLimpo);
			stageModal.close();
			exibirMensagemSucesso();

			if (acaoPosEdicao != null) {
				acaoPosEdicao.run();
			}
		} catch (Exception e) {
			if (e.getMessage() != null) {
				labelErro.setText(e.getMessage());
			} else {
				labelErro.setText("Erro ao editar o conteúdo.");
			}
		}
	}

	public Boolean validarTituloConteudo(String titulo) {
		if (titulo == null || titulo.trim().isEmpty()) {
			labelErro.setText("O título do conteúdo é obrigatório.");
			return false;
		}
		String tituloLimpo = titulo.trim();
		if (tituloLimpo.length() > 100) {
			labelErro.setText("O título não pode exceder 100 caracteres.");
			return false;
		}
		if (!tituloLimpo.matches("[a-zA-Z0-9À-ÖØ-öø-ÿ \\-]+")) {
			labelErro.setText("O título só pode conter caracteres alfanuméricos, hífen e espaços.");
			return false;
		}

		// TODO: usar controladorConteudos.verificarDuplicidadeConteudo quando implementado no backend
		if (conteudoEmEdicao != null) {
			Conteudo existente = controladorConteudos.buscarConteudo(conteudoEmEdicao.getIdDisciplina(), tituloLimpo);
			if (existente != null && existente.getIdConteudo() != conteudoEmEdicao.getIdConteudo()) {
				labelErro.setText("Já existe um conteúdo com este título nesta disciplina.");
				return false;
			}
		}

		labelErro.setText("");
		return true;
	}

	public void exibirMensagemSucesso() {
		Alert alerta = new Alert(Alert.AlertType.INFORMATION);
		alerta.initOwner(stagePrincipal);
		alerta.setTitle("Sucesso");
		alerta.setHeaderText(null);
		alerta.setContentText("Conteúdo editado com sucesso!");

		var cssUrl = getClass().getResource("/br/unesp/fct/focaai/styles.css");
		if (cssUrl != null) {
			alerta.getDialogPane().getStylesheets().add(cssUrl.toExternalForm());
		}

		alerta.showAndWait();
	}

}
