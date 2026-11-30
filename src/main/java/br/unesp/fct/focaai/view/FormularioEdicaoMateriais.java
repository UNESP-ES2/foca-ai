package br.unesp.fct.focaai.view;

import java.util.ArrayList;

import br.unesp.fct.focaai.controller.controladorMateriais;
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

public class FormularioEdicaoMateriais {

	private controladorMateriais controladorMateriais;
	private Stage stagePrincipal;
	private Runnable acaoPosEdicao;

	private Stage stageModal;
	private TextField campoTitulo;
	private ComboBox<String> comboTipo;
	private Label labelQuantidade;
	private TextField campoQtdExercicios;
	private TextField campoQtdPaginas;
	private Label labelErro;

	private Material materialEmEdicao;

	public FormularioEdicaoMateriais(controladorMateriais controlador, Stage stage, Runnable acaoPosEdicao) {
		this.controladorMateriais = controlador;
		this.stagePrincipal = stage;
		this.acaoPosEdicao = acaoPosEdicao;

		criarComponentes();
	}

	private void criarComponentes() {
		stageModal = new Stage();
		stageModal.initOwner(stagePrincipal);
		stageModal.initModality(Modality.APPLICATION_MODAL);
		stageModal.setTitle("Editar Material");

		Label lblTitulo = new Label("Editar Material de Estudo");
		lblTitulo.getStyleClass().add("app-title");
		lblTitulo.setStyle("-fx-font-size: 16px;");

		Label lblCampoTitulo = new Label("Título do Material *:");
		lblCampoTitulo.getStyleClass().add("form-label");

		campoTitulo = new TextField();
		campoTitulo.getStyleClass().add("form-input");

		Label lblTipo = new Label("Tipo de Material *:");
		lblTipo.getStyleClass().add("form-label");

		comboTipo = new ComboBox<>(FXCollections.observableArrayList("Prático", "Teórico"));
		comboTipo.getStyleClass().add("form-combo");
		comboTipo.setMaxWidth(Double.MAX_VALUE);
		comboTipo.setOnAction(e -> {
			alterarTipoMaterial(comboTipo.getValue());
			zerarQuantidadeTipoAnterior();
		});

		labelQuantidade = new Label("Quantidade total *:");
		labelQuantidade.getStyleClass().add("form-label");

		campoQtdExercicios = new TextField();
		campoQtdExercicios.getStyleClass().add("form-input");

		campoQtdPaginas = new TextField();
		campoQtdPaginas.getStyleClass().add("form-input");

		labelErro = new Label();
		labelErro.getStyleClass().add("form-error");
		labelErro.setWrapText(true);

		Button btnSalvar = new Button("Salvar Alterações");
		btnSalvar.getStyleClass().add("btn-primary");

		Button btnCancelar = new Button("Cancelar");
		btnCancelar.getStyleClass().add("btn-secondary");

		btnSalvar.setOnAction(e -> processarEdicao());
		btnCancelar.setOnAction(e -> stageModal.close());

		HBox botoes = new HBox(10, btnCancelar, btnSalvar);
		botoes.setAlignment(Pos.CENTER_RIGHT);

		VBox layout = new VBox(10,
				lblTitulo,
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

		Scene cenaModal = new Scene(layout, 450, 365);
		var cssUrl = getClass().getResource("/br/unesp/fct/focaai/styles.css");
		if (cssUrl != null) {
			cenaModal.getStylesheets().add(cssUrl.toExternalForm());
		}

		stageModal.setScene(cenaModal);
		stageModal.setResizable(false);
	}

	public void exibirFormularioEdicao(Material material) {
		if (material == null) return;
		this.materialEmEdicao = material;
		this.campoTitulo.setText(material.getTitulo());

		String tipoNormalizado = normalizarTipo(material.getTipo());
		this.comboTipo.setValue(tipoNormalizado);
		alterarTipoMaterial(tipoNormalizado);

		if ("Prático".equals(tipoNormalizado)) {
			this.campoQtdExercicios.setText(String.valueOf(material.getQtdExercicios()));
			this.campoQtdPaginas.clear();
		} else {
			this.campoQtdPaginas.setText(String.valueOf(material.getQtdPaginas()));
			this.campoQtdExercicios.clear();
		}

		this.labelErro.setText("");
		this.stageModal.showAndWait();
	}

	private String normalizarTipo(String tipo) {
		if (tipo != null && (tipo.equalsIgnoreCase("Prático") || tipo.equalsIgnoreCase("Prática"))) {
			return "Prático";
		}
		return "Teórico";
	}

	public void alterarTipoMaterial(String novoTipo) {
		if ("Prático".equals(novoTipo)) {
			labelQuantidade.setText("Quantidade total de exercícios *:");
			campoQtdExercicios.setVisible(true);
			campoQtdExercicios.setManaged(true);
			campoQtdPaginas.setVisible(false);
			campoQtdPaginas.setManaged(false);
		} else if ("Teórico".equals(novoTipo)) {
			labelQuantidade.setText("Quantidade total de páginas *:");
			campoQtdPaginas.setVisible(true);
			campoQtdPaginas.setManaged(true);
			campoQtdExercicios.setVisible(false);
			campoQtdExercicios.setManaged(false);
		}
	}

	public void zerarQuantidadeTipoAnterior() {
		String tipo = comboTipo.getValue();
		if ("Prático".equals(tipo)) {
			campoQtdPaginas.clear();
		} else if ("Teórico".equals(tipo)) {
			campoQtdExercicios.clear();
		}
	}

	private void processarEdicao() {
		if (materialEmEdicao == null) return;

		String titulo = campoTitulo.getText();
		if (validarTituloMaterial(titulo) == false) return;
		if (verificarDuplicidadeTituloMaterial(titulo) == true) return;

		String tipo = comboTipo.getValue();
		if (tipo == null) {
			labelErro.setText("Selecione o tipo do material.");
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

		editarMaterial(titulo.trim(), tipo, qtdExercicios, qtdPaginas);
	}

	private void editarMaterial(String titulo, String tipo, int qtdExercicios, int qtdPaginas) {
		try {
			// TODO: backend controladorMateriais.editarMaterial ainda nao persiste a alteracao no catalogoMateriais
			controladorMateriais.editarMaterial(
					materialEmEdicao.getIdMaterial(),
					materialEmEdicao.getIdConteudo(),
					titulo,
					tipo,
					qtdExercicios,
					qtdPaginas
			);

			boolean alteradoNoBackend = confirmarEdicao(titulo, tipo, qtdExercicios, qtdPaginas);
			stageModal.close();

			if (alteradoNoBackend) {
				exibirMensagemSucesso();
			} else {
				exibirAvisoPersistenciaPendente();
			}

			if (acaoPosEdicao != null) {
				acaoPosEdicao.run();
			}
		} catch (Exception e) {
			if (e.getMessage() != null) {
				labelErro.setText(e.getMessage());
			} else {
				labelErro.setText("Erro ao editar o material.");
			}
		}
	}

	public Boolean confirmarEdicao() {
		if (materialEmEdicao == null) return false;
		return true;
	}

	private boolean confirmarEdicao(String tituloEsperado, String tipoEsperado, int qtdExerciciosEsperada, int qtdPaginasEsperada) {
		ArrayList<Material> atualizados = controladorMateriais.listarMateriaisConteudo(materialEmEdicao.getIdConteudo());
		if (atualizados == null) return false;
		for (Material m : atualizados) {
			if (m.getIdMaterial() == materialEmEdicao.getIdMaterial()) {
				boolean mesmoTitulo = m.getTitulo() != null && m.getTitulo().equals(tituloEsperado);
				boolean mesmoTipo = m.getTipo() != null && m.getTipo().equals(tipoEsperado);
				boolean mesmaQtd = m.getQtdExercicios() == qtdExerciciosEsperada && m.getQtdPaginas() == qtdPaginasEsperada;
				return mesmoTitulo && mesmoTipo && mesmaQtd;
			}
		}
		return false;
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
		if (titulo == null || materialEmEdicao == null) return false;
		String tituloLimpo = titulo.trim();

		// TODO: usar controladorMateriais.verificarDuplicidadeTituloMaterial quando implementado no backend
		ArrayList<Material> materiaisConteudo = controladorMateriais.listarMateriaisConteudo(materialEmEdicao.getIdConteudo());
		if (materiaisConteudo != null) {
			for (Material m : materiaisConteudo) {
				if (m.getIdMaterial() != materialEmEdicao.getIdMaterial()
						&& m.getTitulo() != null
						&& m.getTitulo().trim().equalsIgnoreCase(tituloLimpo)) {
					labelErro.setText("Já existe outro material com este título neste conteúdo.");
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
		alerta.setContentText("Material editado com sucesso!");
		aplicarCssAlerta(alerta);
		alerta.showAndWait();
	}

	private void exibirAvisoPersistenciaPendente() {
		Alert alerta = new Alert(Alert.AlertType.WARNING);
		alerta.initOwner(stagePrincipal);
		alerta.setTitle("Edição Pendente no Backend");
		alerta.setHeaderText("Não foi possível persistir a alteração do material");
		alerta.setContentText("Os dados foram validados no formulário, mas o método editarMaterial no backend ainda aguarda conclusão da persistência (dependência de sessões de estudo).");
		aplicarCssAlerta(alerta);
		alerta.showAndWait();
	}

	private void aplicarCssAlerta(Alert alerta) {
		var cssUrl = getClass().getResource("/br/unesp/fct/focaai/styles.css");
		if (cssUrl != null) {
			alerta.getDialogPane().getStylesheets().add(cssUrl.toExternalForm());
		}
	}

}
