package br.unesp.fct.focaai.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import br.unesp.fct.focaai.controller.ControladorConteudos;
import br.unesp.fct.focaai.controller.ControladorDisciplina;
import br.unesp.fct.focaai.controller.controladorMateriais;
import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.Disciplina;
import br.unesp.fct.focaai.model.Material;
import br.unesp.fct.focaai.model.NivelAssimilacao;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class InterfaceModuloMateriais {

	private controladorMateriais controladorMateriais;
	private ControladorDisciplina controladorDisciplina;
	private ControladorConteudos controladorConteudos;
	private Stage stagePrincipal;

	private FormularioCadastroMateriais formularioCadastroMateriais;
	private FormularioEdicaoMateriais formularioEdicaoMateriais;
	private InterfaceApresentacaoMateriais interfaceApresentacaoMateriais;

	private ComboBox<Disciplina> comboDisciplinas;
	private ComboBox<Conteudo> comboConteudos;
	private TableView<Material> tabela;
	private TextField campoBusca;

	private boolean atualizandoCombos = false;
	private Material materialEmExclusao;

	public InterfaceModuloMateriais(controladorMateriais controladorMateriais,
			ControladorDisciplina controladorDisciplina,
			ControladorConteudos controladorConteudos,
			Stage stage) {
		this.controladorMateriais = controladorMateriais;
		this.controladorDisciplina = controladorDisciplina;
		this.controladorConteudos = controladorConteudos;
		this.stagePrincipal = stage;

		this.formularioCadastroMateriais = new FormularioCadastroMateriais(controladorMateriais, stage,
				this::listarMateriaisConteudoAtual);
		this.formularioEdicaoMateriais = new FormularioEdicaoMateriais(controladorMateriais, stage,
				this::listarMateriaisConteudoAtual);
		this.interfaceApresentacaoMateriais = new InterfaceApresentacaoMateriais(this);
	}

	public Parent abrirModuloMateriais() {
		BorderPane layout = new BorderPane();
		layout.getStyleClass().add("main-window-root");

		VBox cardContainer = new VBox(12);
		cardContainer.getStyleClass().add("content-card");

		// Cabeçalho amigável com mascote FocaAi
		Label lblTitulo = new Label("Materiais de Estudo");
		lblTitulo.getStyleClass().add("app-title");

		Label lblSubtitulo = new Label("Gerencie livros, resumos e listas de exercícios por conteúdo");
		lblSubtitulo.getStyleClass().add("app-subtitle");

		VBox titulos = new VBox(2, lblTitulo, lblSubtitulo);

		ImageView imgCorujinha = new ImageView();
		Image imgMascote = carregarImagemMascote(80, 80);
		if (imgMascote != null) {
			imgCorujinha.setImage(imgMascote);
			imgCorujinha.setFitWidth(80);
			imgCorujinha.setFitHeight(80);
			imgCorujinha.setPreserveRatio(true);
			imgCorujinha.setSmooth(true);
		}

		Label lblBalaoTitulo = new Label("Mãos à obra! 🦉✨");
		lblBalaoTitulo.getStyleClass().add("speech-bubble-title");

		Label lblBalaoSub = new Label("Organize seus materiais práticos e teóricos!");
		lblBalaoSub.getStyleClass().add("speech-bubble-subtitle");

		VBox speechBubble = new VBox(2, lblBalaoTitulo, lblBalaoSub);
		speechBubble.getStyleClass().add("speech-bubble");
		speechBubble.setAlignment(Pos.CENTER_LEFT);

		HBox mascotBox = new HBox(10, speechBubble, imgCorujinha);
		mascotBox.setAlignment(Pos.CENTER_RIGHT);

		Region spacerHeader = new Region();
		HBox.setHgrow(spacerHeader, Priority.ALWAYS);

		HBox header = new HBox(titulos, spacerHeader, mascotBox);
		header.getStyleClass().add("header-container");
		header.setAlignment(Pos.CENTER_LEFT);

		// Barra de filtros: Disciplina -> Conteúdo
		Label lblDisciplina = new Label("Disciplina:");
		lblDisciplina.getStyleClass().add("form-label");

		comboDisciplinas = new ComboBox<>();
		comboDisciplinas.getStyleClass().add("form-combo");
		comboDisciplinas.setPrefWidth(240);
		comboDisciplinas.setPromptText("Selecione a disciplina...");
		comboDisciplinas.setConverter(new StringConverter<Disciplina>() {
			@Override
			public String toString(Disciplina d) {
				return d != null ? d.getNome() : "";
			}

			@Override
			public Disciplina fromString(String s) {
				return null;
			}
		});
		comboDisciplinas.setOnAction(e -> {
			if (!atualizandoCombos) {
				carregarConteudosDaDisciplina(null);
			}
		});

		Label lblConteudo = new Label("Conteúdo:");
		lblConteudo.getStyleClass().add("form-label");

		comboConteudos = new ComboBox<>();
		comboConteudos.getStyleClass().add("form-combo");
		comboConteudos.setPrefWidth(260);
		comboConteudos.setPromptText("Selecione o conteúdo...");
		comboConteudos.setConverter(new StringConverter<Conteudo>() {
			@Override
			public String toString(Conteudo c) {
				return c != null ? c.getTitulo() : "";
			}

			@Override
			public Conteudo fromString(String s) {
				return null;
			}
		});
		comboConteudos.setOnAction(e -> {
			if (!atualizandoCombos) {
				campoBusca.clear();
				listarMateriaisConteudoAtual();
			}
		});

		HBox filterBar = new HBox(12, lblDisciplina, comboDisciplinas, lblConteudo, comboConteudos);
		filterBar.getStyleClass().add("filter-bar");

		// Tabela de materiais
		tabela = new TableView<>();
		tabela.getStyleClass().add("custom-table");
		tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		VBox.setVgrow(tabela, Priority.ALWAYS);

		TableColumn<Material, String> colunaTitulo = new TableColumn<>("Título do Material");
		colunaTitulo.setCellValueFactory(m -> new SimpleStringProperty(m.getValue().getTitulo()));

		TableColumn<Material, String> colunaTipo = new TableColumn<>("Tipo");
		colunaTipo.setMaxWidth(150);
		colunaTipo.setMinWidth(120);
		colunaTipo.setCellValueFactory(m -> new SimpleStringProperty(m.getValue().getTipo()));
		colunaTipo.setCellFactory(col -> new TableCell<Material, String>() {
			private final Label badge = new Label();

			@Override
			protected void updateItem(String tipo, boolean empty) {
				super.updateItem(tipo, empty);
				if (empty || tipo == null) {
					setGraphic(null);
				} else {
					badge.getStyleClass().setAll("badge");
					if (tipo.equalsIgnoreCase("Prático") || tipo.equalsIgnoreCase("Prática")) {
						badge.setText("Prático");
						badge.getStyleClass().add("badge-pratico");
					} else {
						badge.setText("Teórico");
						badge.getStyleClass().add("badge-teorico");
					}
					setGraphic(badge);
				}
			}
		});

		TableColumn<Material, String> colunaQuantidade = new TableColumn<>("Quantidade Total");
		colunaQuantidade.setMaxWidth(180);
		colunaQuantidade.setMinWidth(140);
		colunaQuantidade.setCellValueFactory(m -> {
			Material mat = m.getValue();
			String tipo = mat.getTipo();
			if (tipo != null && (tipo.equalsIgnoreCase("Prático") || tipo.equalsIgnoreCase("Prática"))) {
				return new SimpleStringProperty(mat.getQtdExercicios() + " exercícios");
			}
			return new SimpleStringProperty(mat.getQtdPaginas() + " páginas");
		});

		TableColumn<Material, NivelAssimilacao> colunaAssimilacao = new TableColumn<>("Assimilação");
		colunaAssimilacao.setMaxWidth(190);
		colunaAssimilacao.setMinWidth(150);
		colunaAssimilacao.setCellValueFactory(m -> new SimpleObjectProperty<>(m.getValue().getNivelAssimilacao()));
		colunaAssimilacao.setCellFactory(col -> new TableCell<Material, NivelAssimilacao>() {
			private final Label badge = new Label();

			@Override
			protected void updateItem(NivelAssimilacao nivel, boolean empty) {
				super.updateItem(nivel, empty);
				if (empty || nivel == null) {
					setGraphic(null);
				} else {
					badge.getStyleClass().setAll("badge");
					if (nivel == NivelAssimilacao.Concluido) {
						badge.setText("Concluído");
						badge.getStyleClass().add("badge-concluido");
					} else if (nivel == NivelAssimilacao.Revisar) {
						badge.setText("Revisar");
						badge.getStyleClass().add("badge-revisar");
					} else {
						badge.setText("Não Compreendido");
						badge.getStyleClass().add("badge-nao-compreendido");
					}
					setGraphic(badge);
				}
			}
		});

		tabela.getColumns().addAll(colunaTitulo, colunaTipo, colunaQuantidade, colunaAssimilacao);

		// Duplo clique exibe detalhes do material
		tabela.setRowFactory(tv -> {
			TableRow<Material> row = new TableRow<>();
			row.setOnMouseClicked(event -> {
				if (event.getClickCount() == 2 && !row.isEmpty()) {
					abrirMaterial(row.getItem());
				}
			});
			return row;
		});

		// Placeholder ilustrado
		VBox placeholder = new VBox(10);
		placeholder.setAlignment(Pos.CENTER);
		Image imgPlaceholderMascote = carregarImagemMascote(96, 96);
		if (imgPlaceholderMascote != null) {
			ImageView imgPlaceholder = new ImageView(imgPlaceholderMascote);
			imgPlaceholder.setFitWidth(96);
			imgPlaceholder.setFitHeight(96);
			imgPlaceholder.setPreserveRatio(true);
			imgPlaceholder.setSmooth(true);
			placeholder.getChildren().add(imgPlaceholder);
		}
		Label lblVazioTitulo = new Label("Nenhum material cadastrado!");
		lblVazioTitulo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E1B4B;");
		Label lblVazioSub = new Label("Selecione um conteúdo e clique em '+ Cadastrar' para adicionar materiais 🦉✨");
		lblVazioSub.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #64748B;");
		placeholder.getChildren().addAll(lblVazioTitulo, lblVazioSub);
		tabela.setPlaceholder(placeholder);

		// Busca por título
		campoBusca = new TextField();
		campoBusca.setPromptText("🔍 Buscar material por título...");
		campoBusca.getStyleClass().add("search-field");
		campoBusca.setMaxWidth(Double.MAX_VALUE);
		HBox.setHgrow(campoBusca, Priority.ALWAYS);
		campoBusca.textProperty().addListener((obs, oldV, newV) -> filtrarMateriaisPorTitulo(newV));

		// Botões da barra de ferramentas
		Button btnCadastrar = new Button("+ Cadastrar");
		btnCadastrar.getStyleClass().add("btn-primary");

		Button btnDetalhes = new Button("👁 Detalhes");
		btnDetalhes.getStyleClass().add("btn-secondary");

		Button btnEditar = new Button("✏ Editar");
		btnEditar.getStyleClass().add("btn-secondary");

		Button btnExcluir = new Button("🗑 Excluir");
		btnExcluir.getStyleClass().add("btn-danger");

		btnCadastrar.setOnAction(e -> {
			Conteudo c = comboConteudos.getValue();
			if (c == null) {
				Alert alerta = new Alert(Alert.AlertType.WARNING);
				alerta.initOwner(stagePrincipal);
				alerta.setTitle("Atenção");
				alerta.setHeaderText(null);
				alerta.setContentText("Cadastre e selecione uma disciplina e um conteúdo antes de adicionar materiais.");
				aplicarCssAlerta(alerta);
				alerta.showAndWait();
				return;
			}
			novoMaterial(c);
		});

		btnDetalhes.setOnAction(e -> {
			Material selecionado = tabela.getSelectionModel().getSelectedItem();
			if (selecionado != null) {
				abrirMaterial(selecionado);
			}
		});

		btnEditar.setOnAction(e -> {
			Material selecionado = tabela.getSelectionModel().getSelectedItem();
			if (selecionado != null) {
				formularioEdicaoMateriais.exibirFormularioEdicao(selecionado);
			}
		});

		btnExcluir.setOnAction(e -> {
			Material selecionado = tabela.getSelectionModel().getSelectedItem();
			if (selecionado != null) {
				solicitarExclusaoMaterial(selecionado);
			}
		});

		HBox botoes = new HBox(10, btnCadastrar, btnDetalhes, btnEditar, btnExcluir);
		HBox toolbar = new HBox(12, botoes, campoBusca);
		toolbar.getStyleClass().add("toolbar-container");
		toolbar.setAlignment(Pos.CENTER_LEFT);

		cardContainer.getChildren().addAll(header, filterBar, toolbar, tabela);
		layout.setCenter(cardContainer);

		recarregarDados();

		return layout;
	}

	public void recarregarDados() {
		if (comboDisciplinas == null) return;

		Disciplina disciplinaAnterior = comboDisciplinas.getValue();
		Conteudo conteudoAnterior = comboConteudos != null ? comboConteudos.getValue() : null;

		ArrayList<Disciplina> disciplinas = controladorDisciplina.listarDisciplinas();
		atualizandoCombos = true;
		comboDisciplinas.getItems().clear();
		if (disciplinas != null && !disciplinas.isEmpty()) {
			comboDisciplinas.setItems(FXCollections.observableArrayList(disciplinas));

			Disciplina paraSelecionar = null;
			if (disciplinaAnterior != null) {
				for (Disciplina d : disciplinas) {
					if (d.getIdDisciplina() == disciplinaAnterior.getIdDisciplina()) {
						paraSelecionar = d;
						break;
					}
				}
			}
			if (paraSelecionar == null) {
				paraSelecionar = disciplinas.get(0);
			}
			comboDisciplinas.setValue(paraSelecionar);
		}
		atualizandoCombos = false;

		carregarConteudosDaDisciplina(conteudoAnterior);
	}

	public void selecionarContexto(Disciplina disciplina, Conteudo conteudo) {
		if (comboDisciplinas == null) return;
		recarregarDados();

		if (disciplina != null && comboDisciplinas.getItems() != null) {
			atualizandoCombos = true;
			for (Disciplina d : comboDisciplinas.getItems()) {
				if (d.getIdDisciplina() == disciplina.getIdDisciplina()) {
					comboDisciplinas.setValue(d);
					break;
				}
			}
			atualizandoCombos = false;
		}
		carregarConteudosDaDisciplina(conteudo);
	}

	private void carregarConteudosDaDisciplina(Conteudo preferencia) {
		if (comboConteudos == null) return;

		Disciplina d = comboDisciplinas.getValue();
		atualizandoCombos = true;
		comboConteudos.getItems().clear();
		if (d != null) {
			ArrayList<Conteudo> conteudos = controladorConteudos.listarConteudosDisciplina(d.getIdDisciplina());
			if (conteudos != null && !conteudos.isEmpty()) {
				comboConteudos.setItems(FXCollections.observableArrayList(conteudos));

				Conteudo paraSelecionar = null;
				if (preferencia != null) {
					for (Conteudo c : conteudos) {
						if (c.getIdConteudo() == preferencia.getIdConteudo()) {
							paraSelecionar = c;
							break;
						}
					}
				}
				if (paraSelecionar == null) {
					paraSelecionar = conteudos.get(0);
				}
				comboConteudos.setValue(paraSelecionar);
			}
		}
		atualizandoCombos = false;

		if (campoBusca != null) {
			campoBusca.clear();
		}
		listarMateriaisConteudoAtual();
	}

	private void novoMaterial(Conteudo conteudo) {
		formularioCadastroMateriais.exibirFormularioCadastro(conteudo);
	}

	private void novoMaterial(int idConteudo) {
		formularioCadastroMateriais.exibirFormularioCadastro(idConteudo);
	}

	public void consultarMateriais(int idConteudo) {
		ArrayList<Material> materiais = controladorMateriais.listarMateriaisConteudo(idConteudo);
		exibirListagemMateriais(materiais);
	}

	private void listarMateriaisConteudoAtual() {
		Conteudo c = comboConteudos != null ? comboConteudos.getValue() : null;
		if (c == null) {
			tabela.getItems().clear();
			return;
		}
		String filtro = campoBusca != null ? campoBusca.getText() : "";
		if (filtro != null && !filtro.trim().isEmpty()) {
			filtrarMateriaisPorTitulo(filtro);
		} else {
			consultarMateriais(c.getIdConteudo());
		}
	}

	public void exibirListagemMateriais(ArrayList<Material> materiais) {
		if (materiais != null) {
			ArrayList<Material> ordenados = new ArrayList<>(materiais);
			Collections.sort(ordenados, Comparator.comparingInt(Material::getIdMaterial).reversed());
			tabela.setItems(FXCollections.observableArrayList(ordenados));
		} else {
			tabela.getItems().clear();
		}
	}

	private void filtrarMateriaisPorTitulo(String titulo) {
		Conteudo c = comboConteudos != null ? comboConteudos.getValue() : null;
		if (c == null) {
			tabela.getItems().clear();
			return;
		}
		if (titulo == null || titulo.trim().isEmpty()) {
			consultarMateriais(c.getIdConteudo());
			return;
		}
		ArrayList<Material> todos = controladorMateriais.listarMateriaisConteudo(c.getIdConteudo());
		ArrayList<Material> filtrados = new ArrayList<>();
		String termo = titulo.trim().toLowerCase();
		if (todos != null) {
			for (Material m : todos) {
				if (m.getTitulo() != null && m.getTitulo().toLowerCase().contains(termo)) {
					filtrados.add(m);
				}
			}
		}
		exibirListagemMateriais(filtrados);
	}

	public void abrirMaterial(Material material) {
		if (material == null) return;
		Material encontrado = controladorMateriais.abrirMaterial(material.getTitulo());
		exibirDetalhesMaterial(encontrado != null ? encontrado : material);
	}

	public void exibirDetalhesMaterial(Material material) {
		if (material == null) return;

		String tipoExibicao = (material.getTipo() != null
				&& (material.getTipo().equalsIgnoreCase("Prático") || material.getTipo().equalsIgnoreCase("Prática")))
				? "Prático"
				: "Teórico";
		String qtdExibicao = "Prático".equals(tipoExibicao)
				? material.getQtdExercicios() + " exercícios"
				: material.getQtdPaginas() + " páginas";
		String assimilacaoExibicao = "Não Compreendido";
		if (material.getNivelAssimilacao() == NivelAssimilacao.Revisar) {
			assimilacaoExibicao = "Revisar";
		} else if (material.getNivelAssimilacao() == NivelAssimilacao.Concluido) {
			assimilacaoExibicao = "Concluído";
		}

		Alert detalhes = new Alert(Alert.AlertType.INFORMATION);
		detalhes.initOwner(stagePrincipal);
		detalhes.setTitle("Detalhes do Material");
		detalhes.setHeaderText(material.getTitulo());
		detalhes.setContentText(
				"Tipo: " + tipoExibicao + "\n"
				+ "Quantidade Total: " + qtdExibicao + "\n"
				+ "Nível de Assimilação: " + assimilacaoExibicao
		);
		aplicarCssAlerta(detalhes);
		detalhes.showAndWait();
	}

	public void solicitarExclusaoMaterial(Material material) {
		if (material == null) return;
		this.materialEmExclusao = material;

		Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
		alerta.initOwner(stagePrincipal);
		alerta.setTitle("Confirmação de Exclusão");
		alerta.setHeaderText("Excluir o material \"" + material.getTitulo() + "\"?");
		alerta.setContentText("Esta ação removerá o material e seus vínculos de sessões.\nDeseja realmente continuar?");
		aplicarCssAlerta(alerta);

		alerta.showAndWait().ifPresent(botaoEscolhido -> {
			boolean proceder = (botaoEscolhido == ButtonType.OK);
			confirmarExclusaoMaterial(materialEmExclusao, proceder);
		});
	}

	public void confirmarExclusaoMaterial(Material material, boolean proceder) {
		if (proceder && material != null) {
			controladorMateriais.confirmarExclusaoMaterial(material.getIdMaterial(), true);
			exibirMensagemSucesso();
			listarMateriaisConteudoAtual();
		}
		this.materialEmExclusao = null;
	}

	public void exibirMensagemSucesso() {
		Alert alertaSucesso = new Alert(Alert.AlertType.INFORMATION);
		alertaSucesso.initOwner(stagePrincipal);
		alertaSucesso.setTitle("Sucesso");
		alertaSucesso.setHeaderText(null);
		alertaSucesso.setContentText("Material excluído com sucesso!");
		aplicarCssAlerta(alertaSucesso);
		alertaSucesso.showAndWait();
	}

	public void editarMaterialSelecionado(Material material) {
		if (material != null) {
			formularioEdicaoMateriais.exibirFormularioEdicao(material);
		}
	}

	private void aplicarCssAlerta(Alert alerta) {
		var cssUrl = getClass().getResource("/br/unesp/fct/focaai/styles.css");
		if (cssUrl != null) {
			alerta.getDialogPane().getStylesheets().add(cssUrl.toExternalForm());
		}
	}

	/**
	 * Carrega a imagem da mascote com supersampling de 2x e filtragem suave acelerada por hardware.
	 */
	private Image carregarImagemMascote(int larguraAlvo, int alturaAlvo) {
		var pngUrl = getClass().getResource("/br/unesp/fct/focaai/images/corujinha-char.png");
		if (pngUrl != null) {
			return new Image(pngUrl.toExternalForm(), larguraAlvo * 2, alturaAlvo * 2, true, true);
		}
		return null;
	}

}
