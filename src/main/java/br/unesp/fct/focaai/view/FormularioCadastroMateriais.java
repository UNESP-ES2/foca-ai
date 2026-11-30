package br.unesp.fct.focaai.view;

import java.util.ArrayList;

import br.unesp.fct.focaai.controller.controladorMateriais;
import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.Material;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class FormularioCadastroMateriais {

	private controladorMateriais controladorMateriais;
	private Stage stagePrincipal;
	private Runnable acaoPosCadastro;

	private Stage stageModal;
	private Label labelConteudo;
	private TextField campoTitulo;
	private ComboBox<String> comboTipo;
	private Label labelQuantidade;
	private TextField campoQtdExercicios;
	private TextField campoQtdPaginas;
	private Label labelErro;

	private int idConteudoAtual;

	public FormularioCadastroMateriais(controladorMateriais controlador, Stage stage, Runnable acaoPosCadastro) {
		this.controladorMateriais = controlador;
		this.stagePrincipal = stage;
		this.acaoPosCadastro = acaoPosCadastro;

		criarComponentes();
	}

	private void criarComponentes() {
		stageModal = new Stage();
		stageModal.initOwner(stagePrincipal);
		stageModal.initModality(Modality.APPLICATION_MODAL);
		stageModal.setTitle("Cadastrar Novo Material");

		Label lblTitulo = new Label("Cadastrar Material de Estudo");
		lblTitulo.getStyleClass().add("app-title");
		lblTitulo.setStyle("-fx-font-size: 16px;");

		labelConteudo = new Label("Conteúdo: -");
		labelConteudo.getStyleClass().add("app-subtitle");

		Label lblCampoTitulo = new Label("Título do Material *:");
		lblCampoTitulo.getStyleClass().add("form-label");

		campoTitulo = new TextField();
		campoTitulo.setPromptText("Ex: Lista de Exercícios 01");
		campoTitulo.getStyleClass().add("form-input");

		Label lblTipo = new Label("Tipo de Material *:");
		lblTipo.getStyleClass().add("form-label");

		comboTipo = new ComboBox<>(FXCollections.observableArrayList("Prático", "Teórico"));
		comboTipo.setPromptText("Selecione o tipo...");
		comboTipo.getStyleClass().add("form-combo");
		comboTipo.setMaxWidth(Double.MAX_VALUE);
		comboTipo.setOnAction(e -> {
			alterarTipoMaterial(comboTipo.getValue());
			zerarQuantidadeTipoAnterior();
		});

		labelQuantidade = new Label("Quantidade total *:");
		labelQuantidade.getStyleClass().add("form-label");
		labelQuantidade.setVisible(false);
		labelQuantidade.setManaged(false);

		campoQtdExercicios = new TextField();
		campoQtdExercicios.setPromptText("Ex: 20");
		campoQtdExercicios.getStyleClass().add("form-input");
		campoQtdExercicios.setVisible(false);
		campoQtdExercicios.setManaged(false);

		campoQtdPaginas = new TextField();
		campoQtdPaginas.setPromptText("Ex: 35");
		campoQtdPaginas.getStyleClass().add("form-input");
		campoQtdPaginas.setVisible(false);
		campoQtdPaginas.setManaged(false);

		labelErro = new Label();
		labelErro.getStyleClass().add("form-error");
		labelErro.setWrapText(true);

		Button btnSalvar = new Button("Salvar Material");
		btnSalvar.getStyleClass().add("btn-primary");

		Button btnCancelar = new Button("Cancelar");
		btnCancelar.getStyleClass().add("btn-secondary");

		btnSalvar.setOnAction(e -> processarCadastro());
		btnCancelar.setOnAction(e -> stageModal.close());

		HBox botoes = new HBox(10, btnCancelar, btnSalvar);
		botoes.setAlignment(Pos.CENTER_RIGHT);

		VBox layout = new VBox(10,
				lblTitulo,
				labelConteudo,
				lblCampoTitulo,
				campoTitulo,
				lblTipo,
				comboTipo,
				labelQuantidade,
				campoQtdExercicios,
				campoQtdPaginas,
				labelErro,
				botoes
		);
		layout.getStyleClass().add("modal-pane");

		Scene cenaModal = new Scene(layout, 450, 390);
		var cssUrl = getClass().getResource("/br/unesp/fct/focaai/styles.css");
		if (cssUrl != null) {
			cenaModal.getStylesheets().add(cssUrl.toExternalForm());
		}

		stageModal.setScene(cenaModal);
		stageModal.setResizable(false);
	}

	public void exibirFormularioCadastro(Conteudo conteudo) {
		if (conteudo == null) return;
		this.labelConteudo.setText("Conteúdo: " + conteudo.getTitulo());
		exibirFormularioCadastro(conteudo.getIdConteudo());
	}

	public void exibirFormularioCadastro(int idConteudo) {
		this.idConteudoAtual = idConteudo;
		if (this.labelConteudo.getText() == null || this.labelConteudo.getText().equals("Conteúdo: -")) {
			this.labelConteudo.setText("Conteúdo ID: " + idConteudo);
		}
		this.campoTitulo.clear();
		this.comboTipo.setValue(null);
		this.campoQtdExercicios.clear();
		this.campoQtdPaginas.clear();
		alterarTipoMaterial(null);
		this.labelErro.setText("");
		this.stageModal.showAndWait();
	}

	public void alterarTipoMaterial(String novoTipo) {
		if ("Prático".equals(novoTipo)) {
			labelQuantidade.setText("Quantidade total de exercícios *:");
			labelQuantidade.setVisible(true);
			labelQuantidade.setManaged(true);
			campoQtdExercicios.setVisible(true);
			campoQtdExercicios.setManaged(true);
			campoQtdPaginas.setVisible(false);
			campoQtdPaginas.setManaged(false);
		} else if ("Teórico".equals(novoTipo)) {
			labelQuantidade.setText("Quantidade total de páginas *:");
			labelQuantidade.setVisible(true);
			labelQuantidade.setManaged(true);
			campoQtdPaginas.setVisible(true);
			campoQtdPaginas.setManaged(true);
			campoQtdExercicios.setVisible(false);
			campoQtdExercicios.setManaged(false);
		} else {
			labelQuantidade.setVisible(false);
			labelQuantidade.setManaged(false);
			campoQtdExercicios.setVisible(false);
			campoQtdExercicios.setManaged(false);
			campoQtdPaginas.setVisible(false);
			campoQtdPaginas.setManaged(false);
		}
	}

	public void zerarQuantidadeTipoAnterior() {
		String tipo = comboTipo.getValue();
		if ("Prático".equals(tipo)) {
			campoQtdPaginas.clear();
		} else if ("Teórico".equals(tipo)) {
			campoQtdExercicios.clear();
		} else {
			campoQtdExercicios.clear();
			campoQtdPaginas.clear();
		}
	}

	private void processarCadastro() {
		String titulo = campoTitulo.getText();
		if (validarTituloMaterial(titulo) == false) return;
		if (verificarDuplicidadeTituloMaterial(titulo) == true) return;

		String tipo = comboTipo.getValue();
		if (tipo == null) {
			labelErro.setText("Selecione o tipo do material (Prático ou Teórico).");
			return;
		}

		int qtdExercicios = 0;
		int qtdPaginas = 0;

		if ("Prático".equals(tipo)) {
			String textoQtd = campoQtdExercicios.getText();
			if (textoQtd == null || textoQtd.trim().isEmpty()) {
				labelErro.setText("A quantidade total de exercícios é obrigatória para material prático.");
				return;
			}
			try {
				qtdExercicios = Integer.parseInt(textoQtd.trim());
			} catch (NumberFormatException ex) {
				labelErro.setText("A quantidade de exercícios deve ser um número inteiro maior que zero.");
				return;
			}
		} else {
			String textoQtd = campoQtdPaginas.getText();
			if (textoQtd == null || textoQtd.trim().isEmpty()) {
				labelErro.setText("A quantidade total de páginas é obrigatória para material teórico.");
				return;
			}
			try {
				qtdPaginas = Integer.parseInt(textoQtd.trim());
			} catch (NumberFormatException ex) {
				labelErro.setText("A quantidade de páginas deve ser um número inteiro maior que zero.");
				return;
			}
		}

		if (validarTipoMaterial(tipo, qtdPaginas, qtdExercicios, 0, 0) == false) return;

		cadastrarMaterial(titulo.trim(), tipo, qtdExercicios, qtdPaginas);
	}

	private void cadastrarMaterial(String titulo, String tipo, int qtdExercicios, int qtdPaginas) {
		try {
			controladorMateriais.cadastrarMaterial(idConteudoAtual, titulo, tipo, qtdExercicios, qtdPaginas);
			stageModal.close();
			exibirMensagemSucesso();

			if (acaoPosCadastro != null) {
				acaoPosCadastro.run();
			}
		} catch (Exception e) {
			if (e.getMessage() != null) {
				labelErro.setText(e.getMessage());
			} else {
				labelErro.setText("Erro ao cadastrar o material.");
			}
		}
	}

	private Boolean validarTituloMaterial(String titulo) {
		if (titulo == null || titulo.trim().isEmpty()) {
			labelErro.setText("O título do material é obrigatório.");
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
		labelErro.setText("");
		return true;
	}

	private Boolean verificarDuplicidadeTituloMaterial(String titulo) {
		if (titulo == null) return false;
		String tituloLimpo = titulo.trim();

		// TODO: usar controladorMateriais.verificarDuplicidadeTituloMaterial quando implementado no backend
		ArrayList<Material> materiaisConteudo = controladorMateriais.listarMateriaisConteudo(idConteudoAtual);
		if (materiaisConteudo != null) {
			for (Material m : materiaisConteudo) {
				if (m.getTitulo() != null && m.getTitulo().trim().equalsIgnoreCase(tituloLimpo)) {
					labelErro.setText("Já existe um material cadastrado com este título neste conteúdo.");
					return true;
				}
			}
		}
		return false;
	}

	private Boolean validarTipoMaterial(String tipo, int qtdPaginas, int qtdExercicios, int exerciciosFeitos, int paginasLidas) {
		if ("Prático".equals(tipo)) {
			if (qtdExercicios <= 0) {
				labelErro.setText("A quantidade de exercícios deve ser um número inteiro maior que zero.");
				return false;
			}
		} else if ("Teórico".equals(tipo)) {
			if (qtdPaginas <= 0) {
				labelErro.setText("A quantidade de páginas deve ser um número inteiro maior que zero.");
				return false;
			}
		} else {
			labelErro.setText("Selecione um tipo de material válido.");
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
		alerta.setContentText("Material cadastrado com sucesso!");

		var cssUrl = getClass().getResource("/br/unesp/fct/focaai/styles.css");
		if (cssUrl != null) {
			alerta.getDialogPane().getStylesheets().add(cssUrl.toExternalForm());
		}

		alerta.showAndWait();
	}

}
