package br.unesp.fct.focaai.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.function.Consumer;

import br.unesp.fct.focaai.controller.ControladorCompromisso;
import br.unesp.fct.focaai.controller.ControladorConteudos;
import br.unesp.fct.focaai.controller.ControladorDisciplina;
import br.unesp.fct.focaai.controller.controladorMateriais;
import br.unesp.fct.focaai.model.Compromisso;
import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.Disciplina;
import br.unesp.fct.focaai.model.Material;
import br.unesp.fct.focaai.model.StatusDominio;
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
import javafx.scene.control.ProgressBar;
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

public class InterfaceModuloConteudos {

	private ControladorConteudos controladorConteudos;
	private ControladorDisciplina controladorDisciplina;
	private controladorMateriais controladorMateriais;
	private ControladorCompromisso controladorCompromisso;
	private Stage stagePrincipal;
	private Consumer<Conteudo> aoAbrirMateriais;

	private FormularioCadastroConteudo formularioCadastroConteudo;
	private FormularioEdicaoConteudo formularioEdicaoConteudo;
	private InterfaceApresentacaoConteudos interfaceApresentacaoConteudos;

	private ComboBox<Disciplina> comboDisciplinas;
	private TableView<Conteudo> tabela;
	private TextField campoBusca;

	private Conteudo conteudoEmExclusao;
	private boolean atualizandoCombo = false;

	public InterfaceModuloConteudos(ControladorConteudos controladorConteudos,
			ControladorDisciplina controladorDisciplina,
			controladorMateriais controladorMateriais,
			ControladorCompromisso controladorCompromisso,
			Stage stage,
			Consumer<Conteudo> aoAbrirMateriais) {
		this.controladorConteudos = controladorConteudos;
		this.controladorDisciplina = controladorDisciplina;
		this.controladorMateriais = controladorMateriais;
		this.controladorCompromisso = controladorCompromisso;
		this.stagePrincipal = stage;
		this.aoAbrirMateriais = aoAbrirMateriais;

		this.formularioCadastroConteudo = new FormularioCadastroConteudo(controladorConteudos, stage,
				this::listarConteudosDisciplinaAtual);
		this.formularioEdicaoConteudo = new FormularioEdicaoConteudo(controladorConteudos, stage,
				this::listarConteudosDisciplinaAtual);
		this.interfaceApresentacaoConteudos = new InterfaceApresentacaoConteudos(this);
	}

	public Parent abrirModuloConteudos() {
		BorderPane layout = new BorderPane();
		layout.getStyleClass().add("main-window-root");

		VBox cardContainer = new VBox(12);
		cardContainer.getStyleClass().add("content-card");

		// Cabeçalho amigável com mascote FocaAi
		Label lblTitulo = new Label("Conteúdos Programáticos");
		lblTitulo.getStyleClass().add("app-title");

		Label lblSubtitulo = new Label("Acompanhe seus tópicos de estudo e progresso por disciplina");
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

		Label lblBalaoTitulo = new Label("Passo a passo! 🦉✨");
		lblBalaoTitulo.getStyleClass().add("speech-bubble-title");

		Label lblBalaoSub = new Label("Domine cada conteúdo no seu ritmo!");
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

		// Barra de seleção da disciplina
		Label lblSeletor = new Label("Disciplina:");
		lblSeletor.getStyleClass().add("form-label");

		comboDisciplinas = new ComboBox<>();
		comboDisciplinas.getStyleClass().add("form-combo");
		comboDisciplinas.setPrefWidth(320);
		comboDisciplinas.setPromptText("Selecione uma disciplina...");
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
			if (!atualizandoCombo) {
				campoBusca.clear();
				listarConteudosDisciplinaAtual();
			}
		});

		HBox filterBar = new HBox(10, lblSeletor, comboDisciplinas);
		filterBar.getStyleClass().add("filter-bar");

		// Tabela de conteúdos
		tabela = new TableView<>();
		tabela.getStyleClass().add("custom-table");
		tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		VBox.setVgrow(tabela, Priority.ALWAYS);

		TableColumn<Conteudo, String> colunaTitulo = new TableColumn<>("Título do Conteúdo");
		colunaTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));

		TableColumn<Conteudo, Double> colunaProgresso = new TableColumn<>("Conclusão");
		colunaProgresso.setMaxWidth(240);
		colunaProgresso.setMinWidth(180);
		colunaProgresso.setCellValueFactory(c -> {
			Double p = c.getValue().getPercentualDeConclusao();
			return new SimpleObjectProperty<>(p != null ? p : 0.0);
		});
		colunaProgresso.setCellFactory(col -> new TableCell<Conteudo, Double>() {
			private final ProgressBar barra = new ProgressBar();
			private final Label texto = new Label();
			private final HBox box = new HBox(8, barra, texto);

			{
				barra.getStyleClass().add("progress-bar-conteudo");
				barra.setPrefWidth(100);
				box.setAlignment(Pos.CENTER_LEFT);
			}

			@Override
			protected void updateItem(Double valor, boolean empty) {
				super.updateItem(valor, empty);
				if (empty || valor == null) {
					setGraphic(null);
				} else {
					double progresso = Math.max(0.0, Math.min(100.0, valor)) / 100.0;
					barra.setProgress(progresso);
					texto.setText(String.format("%.2f%%", valor));
					texto.setStyle("-fx-font-size: 12px; -fx-font-weight: 600; -fx-text-fill: #334155;");
					setGraphic(box);
				}
			}
		});

		TableColumn<Conteudo, StatusDominio> colunaStatus = new TableColumn<>("Status de Domínio");
		colunaStatus.setMaxWidth(210);
		colunaStatus.setMinWidth(160);
		colunaStatus.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getStatusDominio()));
		colunaStatus.setCellFactory(col -> new TableCell<Conteudo, StatusDominio>() {
			private final Label badge = new Label();

			@Override
			protected void updateItem(StatusDominio status, boolean empty) {
				super.updateItem(status, empty);
				if (empty || status == null) {
					setGraphic(null);
				} else {
					badge.getStyleClass().setAll("badge");
					if (status == StatusDominio.Concluido) {
						badge.setText("Concluído");
						badge.getStyleClass().add("badge-concluido");
					} else if (status == StatusDominio.Revisar) {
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

		tabela.getColumns().addAll(colunaTitulo, colunaProgresso, colunaStatus);

		// Duplo clique na linha abre os materiais do conteúdo selecionado
		tabela.setRowFactory(tv -> {
			TableRow<Conteudo> row = new TableRow<>();
			row.setOnMouseClicked(event -> {
				if (event.getClickCount() == 2 && !row.isEmpty() && aoAbrirMateriais != null) {
					aoAbrirMateriais.accept(row.getItem());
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
		Label lblVazioTitulo = new Label("Nenhum conteúdo encontrado!");
		lblVazioTitulo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E1B4B;");
		Label lblVazioSub = new Label("Selecione uma disciplina e clique em '+ Cadastrar' para adicionar conteúdos 🦉✨");
		lblVazioSub.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #64748B;");
		placeholder.getChildren().addAll(lblVazioTitulo, lblVazioSub);
		tabela.setPlaceholder(placeholder);

		// Campo de busca
		campoBusca = new TextField();
		campoBusca.setPromptText("🔍 Buscar conteúdo por título...");
		campoBusca.getStyleClass().add("search-field");
		campoBusca.setMaxWidth(Double.MAX_VALUE);
		HBox.setHgrow(campoBusca, Priority.ALWAYS);
		campoBusca.textProperty().addListener((obs, oldV, newV) -> pesquisarConteudo(newV));

		// Botões da barra de ferramentas
		Button btnCadastrar = new Button("+ Cadastrar");
		btnCadastrar.getStyleClass().add("btn-primary");

		Button btnEditar = new Button("✏ Editar");
		btnEditar.getStyleClass().add("btn-secondary");

		Button btnExcluir = new Button("🗑 Excluir");
		btnExcluir.getStyleClass().add("btn-danger");

		Button btnMateriais = new Button("📄 Materiais");
		btnMateriais.getStyleClass().add("btn-secondary");

		btnCadastrar.setOnAction(e -> cadastrarConteudo());

		btnEditar.setOnAction(e -> {
			Conteudo selecionado = tabela.getSelectionModel().getSelectedItem();
			if (selecionado != null) {
				selecionarEdicaoConteudo(selecionado);
			}
		});

		btnExcluir.setOnAction(e -> {
			Conteudo selecionado = tabela.getSelectionModel().getSelectedItem();
			if (selecionado != null) {
				solicitarExclusaoConteudo(selecionado.getIdConteudo());
			}
		});

		btnMateriais.setOnAction(e -> {
			Conteudo selecionado = tabela.getSelectionModel().getSelectedItem();
			if (selecionado != null && aoAbrirMateriais != null) {
				aoAbrirMateriais.accept(selecionado);
			}
		});

		HBox botoes = new HBox(10, btnCadastrar, btnEditar, btnExcluir, btnMateriais);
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

		Disciplina selecionadaAnterior = comboDisciplinas.getValue();
		ArrayList<Disciplina> disciplinas = controladorDisciplina.listarDisciplinas();

		atualizandoCombo = true;
		comboDisciplinas.getItems().clear();
		if (disciplinas != null && !disciplinas.isEmpty()) {
			comboDisciplinas.setItems(FXCollections.observableArrayList(disciplinas));

			Disciplina paraSelecionar = null;
			if (selecionadaAnterior != null) {
				for (Disciplina d : disciplinas) {
					if (d.getIdDisciplina() == selecionadaAnterior.getIdDisciplina()) {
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
		atualizandoCombo = false;

		listarConteudosDisciplinaAtual();
	}

	public void selecionarDisciplina(Disciplina disciplina) {
		if (disciplina == null) return;
		recarregarDados();
		if (comboDisciplinas != null && comboDisciplinas.getItems() != null) {
			atualizandoCombo = true;
			for (Disciplina d : comboDisciplinas.getItems()) {
				if (d.getIdDisciplina() == disciplina.getIdDisciplina()) {
					comboDisciplinas.setValue(d);
					break;
				}
			}
			atualizandoCombo = false;
			if (campoBusca != null) {
				campoBusca.clear();
			}
			listarConteudosDisciplinaAtual();
		}
	}

	public void cadastrarConteudo() {
		Disciplina d = comboDisciplinas.getValue();
		if (d == null) {
			Alert alerta = new Alert(Alert.AlertType.WARNING);
			alerta.initOwner(stagePrincipal);
			alerta.setTitle("Atenção");
			alerta.setHeaderText(null);
			alerta.setContentText("Cadastre e selecione uma disciplina antes de adicionar conteúdos.");
			aplicarCssAlerta(alerta);
			alerta.showAndWait();
			return;
		}
		formularioCadastroConteudo.exibirFormularioCadastro(d);
	}

	public void consultarConteudos(int idDisciplina) {
		ArrayList<Conteudo> conteudos = controladorConteudos.listarConteudosDisciplina(idDisciplina);
		exibirListagemConteudos(conteudos);
	}

	private void listarConteudosDisciplinaAtual() {
		Disciplina d = comboDisciplinas != null ? comboDisciplinas.getValue() : null;
		if (d == null) {
			tabela.getItems().clear();
			return;
		}
		String filtro = campoBusca != null ? campoBusca.getText() : "";
		if (filtro != null && !filtro.trim().isEmpty()) {
			pesquisarConteudo(filtro);
		} else {
			consultarConteudos(d.getIdDisciplina());
		}
	}

	public void exibirListagemConteudos(ArrayList<Conteudo> conteudos) {
		if (conteudos != null) {
			ArrayList<Conteudo> ordenados = new ArrayList<>(conteudos);
			Collections.sort(ordenados, Comparator.comparingInt(Conteudo::getIdConteudo).reversed());
			tabela.setItems(FXCollections.observableArrayList(ordenados));
		} else {
			tabela.getItems().clear();
		}
	}

	public void pesquisarConteudo(String titulo) {
		Disciplina d = comboDisciplinas != null ? comboDisciplinas.getValue() : null;
		if (d == null) {
			tabela.getItems().clear();
			return;
		}
		if (titulo == null || titulo.trim().isEmpty()) {
			consultarConteudos(d.getIdDisciplina());
			return;
		}

		// TODO: usar busca por trecho no ControladorConteudos quando implementada no backend
		ArrayList<Conteudo> todos = controladorConteudos.listarConteudosDisciplina(d.getIdDisciplina());
		ArrayList<Conteudo> filtrados = new ArrayList<>();
		String termo = titulo.trim().toLowerCase();
		if (todos != null) {
			for (Conteudo c : todos) {
				if (c.getTitulo() != null && c.getTitulo().toLowerCase().contains(termo)) {
					filtrados.add(c);
				}
			}
		}
		exibirListagemConteudos(filtrados);
	}

	public void selecionarEdicaoConteudo(Conteudo conteudo) {
		if (conteudo == null) return;
		formularioEdicaoConteudo.exibirFormularioEdicao(conteudo);
	}

	public void solicitarExclusaoConteudo(int idConteudo) {
		Conteudo c = controladorConteudos.buscarConteudo(idConteudo);
		if (c == null) return;
		this.conteudoEmExclusao = c;

		// TODO: usar retorno de verificarVinculosConteudo no backend quando implementado
		boolean temMateriais = false;
		ArrayList<Material> materiais = controladorMateriais.listarMateriaisConteudo(idConteudo);
		if (materiais != null && !materiais.isEmpty()) {
			temMateriais = true;
		}

		boolean temProvas = false;
		ArrayList<Compromisso> compromissos = controladorCompromisso.recuperarCompromissos();
		if (compromissos != null) {
			for (Compromisso comp : compromissos) {
				if (compromissoContemConteudo(comp, idConteudo)) {
					temProvas = true;
					break;
				}
			}
		}

		boolean temVinculos = temMateriais || temProvas;
		exibirConfirmacaoComAlertas(true, temVinculos);
	}

	private boolean compromissoContemConteudo(Compromisso comp, int idConteudo) {
		if (comp == null || comp.getConteudos() == null) return false;
		// TODO: backend Compromisso.getConteudos usa ArrayList raw (Jackson desserializa como LinkedHashMap)
		for (Object item : comp.getConteudos()) {
			if (item instanceof Conteudo) {
				if (((Conteudo) item).getIdConteudo() == idConteudo) {
					return true;
				}
			} else if (item instanceof Map<?, ?>) {
				Object idObj = ((Map<?, ?>) item).get("idConteudo");
				if (idObj instanceof Number && ((Number) idObj).intValue() == idConteudo) {
					return true;
				}
			}
		}
		return false;
	}

	public void exibirConfirmacaoComAlertas(boolean podeExcluir, boolean temVinculos) {
		if (conteudoEmExclusao == null || !podeExcluir) return;

		Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
		alerta.initOwner(stagePrincipal);
		alerta.setTitle("Confirmação de Exclusão");
		alerta.setHeaderText("Excluir o conteúdo \"" + conteudoEmExclusao.getTitulo() + "\"?");
		aplicarCssAlerta(alerta);

		if (temVinculos) {
			alerta.setContentText("Atenção: existem materiais, provas ou sessões de estudo vinculados a este conteúdo.\nDeseja realmente continuar?");
		} else {
			alerta.setContentText("Deseja excluir esse conteúdo?");
		}

		alerta.showAndWait().ifPresent(botaoEscolhido -> {
			boolean proceder = (botaoEscolhido == ButtonType.OK);
			confirmarExclusaoConteudo(conteudoEmExclusao.getIdConteudo(), proceder);
		});
	}

	public void confirmarExclusaoConteudo(int idConteudo, boolean proceder) {
		if (proceder) {
			controladorConteudos.confirmarExclusaoConteudo(idConteudo, true);
			exibirMensagemSucesso();
			listarConteudosDisciplinaAtual();
		}
		this.conteudoEmExclusao = null;
	}

	public void exibirMensagemSucesso() {
		Alert alertaSucesso = new Alert(Alert.AlertType.INFORMATION);
		alertaSucesso.initOwner(stagePrincipal);
		alertaSucesso.setTitle("Sucesso");
		alertaSucesso.setHeaderText(null);
		alertaSucesso.setContentText("Conteúdo excluído com sucesso!");
		aplicarCssAlerta(alertaSucesso);
		alertaSucesso.showAndWait();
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
