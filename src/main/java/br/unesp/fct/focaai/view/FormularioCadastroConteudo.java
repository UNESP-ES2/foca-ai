package br.unesp.fct.focaai.view;

import br.unesp.fct.focaai.controller.ControladorConteudos;
import br.unesp.fct.focaai.controller.ControladorDisciplina;
import br.unesp.fct.focaai.model.Disciplina;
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

public class FormularioCadastroConteudo {

	private ControladorConteudos controladorConteudos;
	private Stage stagePrincipal;
	private Runnable acaoPosCadastro;

	private Stage stageModal;
	private Label labelDisciplina;
	private TextField campoTitulo;
	private Label labelErro;
	private Disciplina disciplinaAtual;

	public FormularioCadastroConteudo(ControladorConteudos controlador, Stage stage, Runnable acaoPosCadastro) {
		this.controladorConteudos = controlador;
		this.stagePrincipal = stage;
		this.acaoPosCadastro = acaoPosCadastro;

		criarComponentes();
	}

	private void criarComponentes() {
		stageModal = new Stage();
		stageModal.initOwner(stagePrincipal);
		stageModal.initModality(Modality.APPLICATION_MODAL);
		stageModal.setTitle("Cadastrar Novo Conteúdo");

		Label lblTitulo = new Label("Cadastrar Conteúdo");
		lblTitulo.getStyleClass().add("app-title");
		lblTitulo.setStyle("-fx-font-size: 16px;");

		labelDisciplina = new Label("Disciplina: -");
		labelDisciplina.getStyleClass().add("app-subtitle");

		Label lblCampo = new Label("Título do Conteúdo *:");
		lblCampo.getStyleClass().add("form-label");

		campoTitulo = new TextField();
		campoTitulo.setPromptText("Ex: Diagramas de Sequência");
		campoTitulo.getStyleClass().add("form-input");

		labelErro = new Label();
		labelErro.getStyleClass().add("form-error");
		labelErro.setWrapText(true);

		Button btnSalvar = new Button("Salvar Conteúdo");
		btnSalvar.getStyleClass().add("btn-primary");

		Button btnCancelar = new Button("Cancelar");
		btnCancelar.getStyleClass().add("btn-secondary");

		btnSalvar.setOnAction(e -> {
			if (disciplinaAtual != null) {
				cadastrarConteudo(disciplinaAtual.getNome(), campoTitulo.getText());
			}
		});
		btnCancelar.setOnAction(e -> stageModal.close());

		HBox botoes = new HBox(10, btnCancelar, btnSalvar);
		botoes.setAlignment(Pos.CENTER_RIGHT);

		VBox layout = new VBox(10,
				lblTitulo,
				labelDisciplina,
				lblCampo,
				campoTitulo,
				labelErro,
				botoes
		);
		layout.getStyleClass().add("modal-pane");

		Scene cenaModal = new Scene(layout, 430, 265);
		var cssUrl = getClass().getResource("/br/unesp/fct/focaai/styles.css");
		if (cssUrl != null) {
			cenaModal.getStylesheets().add(cssUrl.toExternalForm());
		}

		stageModal.setScene(cenaModal);
		stageModal.setResizable(false);
	}

	public void exibirFormularioCadastro(Disciplina disciplina) {
		if (disciplina == null) return;
		this.disciplinaAtual = disciplina;
		this.labelDisciplina.setText("Disciplina: " + disciplina.getNome());
		this.campoTitulo.clear();
		this.labelErro.setText("");
		this.stageModal.showAndWait();
	}

	public void exibirFormularioCadastro(String disciplina) {
		if (disciplina == null) return;
		ControladorDisciplina controladorDisciplina = new ControladorDisciplina();
		Disciplina d = controladorDisciplina.buscarDisciplina(disciplina);
		if (d != null) {
			exibirFormularioCadastro(d);
		}
	}

	public void cadastrarConteudo(String nomeDisciplina, String titulo) {
		if (disciplinaAtual == null && nomeDisciplina != null) {
			ControladorDisciplina controladorDisciplina = new ControladorDisciplina();
			disciplinaAtual = controladorDisciplina.buscarDisciplina(nomeDisciplina);
		}
		if (disciplinaAtual == null) {
			labelErro.setText("Selecione uma disciplina válida.");
			return;
		}

		if (validarTituloConteudo(titulo) == false) return;

		try {
			controladorConteudos.cadastrarConteudo(disciplinaAtual.getIdDisciplina(), titulo.trim());
			stageModal.close();
			exibirMensagemSucesso();

			if (acaoPosCadastro != null) {
				acaoPosCadastro.run();
			}
		} catch (Exception e) {
			if (e.getMessage() != null) {
				labelErro.setText(e.getMessage());
			} else {
				labelErro.setText("Erro ao cadastrar o conteúdo.");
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
		// Permite apenas letras com ou sem acento, números, espaço ou hífen
		if (!tituloLimpo.matches("[a-zA-Z0-9À-ÖØ-öø-ÿ \\-]+")) {
			labelErro.setText("O título só pode conter caracteres alfanuméricos, hífen e espaços.");
			return false;
		}

		// TODO: usar controladorConteudos.verificarDuplicidadeConteudo quando implementado no backend
		if (disciplinaAtual != null && controladorConteudos.buscarConteudo(disciplinaAtual.getIdDisciplina(), tituloLimpo) != null) {
			labelErro.setText("Já existe um conteúdo com este título nesta disciplina.");
			return false;
		}

		labelErro.setText("");
		return true;
	}

	public void exibirMensagemSucesso() {
		Alert alerta = new Alert(Alert.AlertType.INFORMATION);
		alerta.initOwner(stagePrincipal);
		alerta.setTitle("Sucesso");
		alerta.setHeaderText(null);
		alerta.setContentText("Conteúdo cadastrado com sucesso!");

		var cssUrl = getClass().getResource("/br/unesp/fct/focaai/styles.css");
		if (cssUrl != null) {
			alerta.getDialogPane().getStylesheets().add(cssUrl.toExternalForm());
		}

		alerta.showAndWait();
	}

}
