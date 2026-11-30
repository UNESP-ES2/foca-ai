package br.unesp.fct.focaai.view;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.Locale;
import java.util.Map;

import br.unesp.fct.focaai.controller.ControladorCompromisso;
import br.unesp.fct.focaai.controller.ControladorDisciplina;
import br.unesp.fct.focaai.model.Compromisso;
import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.Disciplina;
import br.unesp.fct.focaai.model.TipoCompromisso;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class InterfaceModuloCompromissos {

	private static final DateTimeFormatter FORMATO_DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final DateTimeFormatter FORMATO_HORA_BR = DateTimeFormatter.ofPattern("HH:mm");
	private static final Locale LOCALE_PT_BR = Locale.of("pt", "BR");

	private ControladorCompromisso controladorCompromisso;
	private ControladorDisciplina controladorDisciplina;
	private Stage stagePrincipal;

	private FormularioCadastroCompromisso formularioCadastroCompromisso;
	private FormularioEdicaoCompromisso formularioEdicaoCompromisso;
	private InterfaceApresentacaoCompromisso interfaceApresentacaoCompromisso;

	private VBox bannerAlertas;
	private Label lblMesAno;
	private GridPane gridCalendario;
	private Button btnLimparFiltroDia;
	private TableView<Compromisso> tabela;
	private TextField campoBusca;

	private YearMonth mesAtual = YearMonth.now();
	private LocalDate diaFiltroSelecionado = null;
	private ArrayList<Compromisso> todosCompromissos = new ArrayList<>();
	private int idCompromissoEmExclusao = -1;

	public InterfaceModuloCompromissos(ControladorCompromisso controladorCompromisso,
			ControladorDisciplina controladorDisciplina,
			Stage stage) {
		this.controladorCompromisso = controladorCompromisso;
		this.controladorDisciplina = controladorDisciplina;
		this.stagePrincipal = stage;

		this.formularioCadastroCompromisso = new FormularioCadastroCompromisso(controladorCompromisso,
				controladorDisciplina, stage, this::recarregarDados);
		this.formularioEdicaoCompromisso = new FormularioEdicaoCompromisso(controladorCompromisso,
				controladorDisciplina, stage, this::recarregarDados);
		this.interfaceApresentacaoCompromisso = new InterfaceApresentacaoCompromisso(this);
	}

	public Parent abrirModuloCompromissos() {
		BorderPane layout = new BorderPane();
		layout.getStyleClass().add("main-window-root");

		VBox cardContainer = new VBox(12);
		cardContainer.getStyleClass().add("content-card");

		// Cabeçalho padrão FocaAi
		Label lblTitulo = new Label("Compromissos Acadêmicos");
		lblTitulo.getStyleClass().add("app-title");

		Label lblSubtitulo = new Label("Acompanhe provas, trabalhos e entregas importantes no calendário");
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

		Label lblBalaoTitulo = new Label("Fique de olho nos prazos! 🦉✨");
		lblBalaoTitulo.getStyleClass().add("speech-bubble-title");

		Label lblBalaoSub = new Label("Antecipe suas provas e trabalhos!");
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

		// Banner de alertas de vencimento próximo (até 7 dias)
		bannerAlertas = new VBox(4);
		bannerAlertas.getStyleClass().add("alert-banner");
		bannerAlertas.setVisible(false);
		bannerAlertas.setManaged(false);

		// Painel do Calendário Mensal (lado esquerdo)
		Button btnMesAnterior = new Button("<");
		btnMesAnterior.getStyleClass().add("btn-secondary");
		btnMesAnterior.setOnAction(e -> {
			mesAtual = mesAtual.minusMonths(1);
			renderizarCalendario();
		});

		Button btnMesProximo = new Button(">");
		btnMesProximo.getStyleClass().add("btn-secondary");
		btnMesProximo.setOnAction(e -> {
			mesAtual = mesAtual.plusMonths(1);
			renderizarCalendario();
		});

		Button btnHoje = new Button("Hoje");
		btnHoje.getStyleClass().add("btn-secondary");
		btnHoje.setOnAction(e -> {
			mesAtual = YearMonth.now();
			diaFiltroSelecionado = null;
			atualizarBotaoFiltroDia();
			renderizarCalendario();
			aplicarFiltrosTabela();
		});

		btnLimparFiltroDia = new Button("Mostrar todos");
		btnLimparFiltroDia.getStyleClass().add("btn-secondary");
		btnLimparFiltroDia.setVisible(false);
		btnLimparFiltroDia.setManaged(false);
		btnLimparFiltroDia.setOnAction(e -> {
			diaFiltroSelecionado = null;
			atualizarBotaoFiltroDia();
			renderizarCalendario();
			aplicarFiltrosTabela();
		});

		lblMesAno = new Label();
		lblMesAno.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E1B4B;");

		Region spacerCal = new Region();
		HBox.setHgrow(spacerCal, Priority.ALWAYS);

		HBox calHeader = new HBox(8, btnMesAnterior, lblMesAno, btnMesProximo, spacerCal, btnHoje, btnLimparFiltroDia);
		calHeader.getStyleClass().add("calendar-header-bar");

		gridCalendario = new GridPane();
		gridCalendario.setHgap(4);
		gridCalendario.setVgap(4);
		for (int i = 0; i < 7; i++) {
			ColumnConstraints cc = new ColumnConstraints();
			cc.setPercentWidth(100.0 / 7.0);
			gridCalendario.getColumnConstraints().add(cc);
		}

		VBox painelCalendario = new VBox(8, calHeader, gridCalendario);
		painelCalendario.setPrefWidth(460);
		painelCalendario.setMinWidth(420);

		// Painel da Listagem (lado direito)
		Button btnCadastrar = new Button("+ Cadastrar");
		btnCadastrar.getStyleClass().add("btn-primary");
		btnCadastrar.setOnAction(e -> novoCompromisso());

		Button btnEditar = new Button("✏ Editar");
		btnEditar.getStyleClass().add("btn-secondary");
		btnEditar.setOnAction(e -> {
			Compromisso selecionado = tabela.getSelectionModel().getSelectedItem();
			if (selecionado != null) {
				selecionarEdicaoCompromisso(selecionado);
			}
		});

		Button btnExcluir = new Button("🗑 Excluir");
		btnExcluir.getStyleClass().add("btn-danger");
		btnExcluir.setOnAction(e -> {
			Compromisso selecionado = tabela.getSelectionModel().getSelectedItem();
			if (selecionado != null) {
				solicitarExclusaoCompromisso(selecionado.getIdCompromisso());
			}
		});

		campoBusca = new TextField();
		campoBusca.setPromptText("🔍 Buscar por título ou tipo...");
		campoBusca.getStyleClass().add("search-field");
		campoBusca.setMaxWidth(Double.MAX_VALUE);
		HBox.setHgrow(campoBusca, Priority.ALWAYS);
		campoBusca.textProperty().addListener((obs, oldV, newV) -> aplicarFiltrosTabela());

		HBox botoes = new HBox(8, btnCadastrar, btnEditar, btnExcluir);
		HBox toolbar = new HBox(10, botoes, campoBusca);
		toolbar.getStyleClass().add("toolbar-container");
		toolbar.setAlignment(Pos.CENTER_LEFT);

		tabela = new TableView<>();
		tabela.getStyleClass().add("custom-table");
		tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		VBox.setVgrow(tabela, Priority.ALWAYS);

		TableColumn<Compromisso, String> colTitulo = new TableColumn<>("Título");
		colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));

		TableColumn<Compromisso, TipoCompromisso> colTipo = new TableColumn<>("Tipo");
		colTipo.setMinWidth(105);
		colTipo.setMaxWidth(130);
		colTipo.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getTipo()));
		colTipo.setCellFactory(col -> new TableCell<Compromisso, TipoCompromisso>() {
			private final Label badge = new Label();

			@Override
			protected void updateItem(TipoCompromisso tipo, boolean empty) {
				super.updateItem(tipo, empty);
				if (empty || tipo == null) {
					setGraphic(null);
				} else {
					badge.getStyleClass().setAll("badge");
					if (tipo == TipoCompromisso.Prova) {
						badge.setText("Prova");
						badge.getStyleClass().add("badge-prova");
					} else if (tipo == TipoCompromisso.Trabalho) {
						badge.setText("Trabalho");
						badge.getStyleClass().add("badge-trabalho");
					} else if (tipo == TipoCompromisso.Apresentacao) {
						badge.setText("Apresentação");
						badge.getStyleClass().add("badge-apresentacao");
					} else {
						badge.setText("Outro");
						badge.getStyleClass().add("badge-outro");
					}
					setGraphic(badge);
				}
			}
		});

		TableColumn<Compromisso, String> colDisciplina = new TableColumn<>("Disciplina");
		colDisciplina.setCellValueFactory(c -> {
			Disciplina d = controladorDisciplina.buscarDisciplina(c.getValue().getDisciplina());
			return new SimpleStringProperty(d != null ? d.getNome() : "-");
		});

		TableColumn<Compromisso, String> colData = new TableColumn<>("Data");
		colData.setMinWidth(95);
		colData.setMaxWidth(115);
		colData.setCellValueFactory(c -> new SimpleStringProperty(formatarDataBr(c.getValue().getData())));

		TableColumn<Compromisso, String> colHorario = new TableColumn<>("Horário");
		colHorario.setMinWidth(70);
		colHorario.setMaxWidth(90);
		colHorario.setCellValueFactory(c -> new SimpleStringProperty(formatarHoraBr(c.getValue().getHorario())));

		TableColumn<Compromisso, String> colConteudos = new TableColumn<>("Conteúdos");
		colConteudos.setCellValueFactory(c -> new SimpleStringProperty(formatarConteudosResumo(c.getValue())));

		tabela.getColumns().addAll(colTitulo, colTipo, colDisciplina, colData, colHorario, colConteudos);

		VBox placeholder = new VBox(8);
		placeholder.setAlignment(Pos.CENTER);
		Label lblVazioTitulo = new Label("Nenhum compromisso encontrado!");
		lblVazioTitulo.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E1B4B;");
		Label lblVazioSub = new Label("Clique em '+ Cadastrar' para registrar provas, trabalhos ou eventos 🦉");
		lblVazioSub.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
		placeholder.getChildren().addAll(lblVazioTitulo, lblVazioSub);
		tabela.setPlaceholder(placeholder);

		VBox painelLista = new VBox(8, toolbar, tabela);
		HBox.setHgrow(painelLista, Priority.ALWAYS);

		HBox corpoPrincipal = new HBox(16, painelCalendario, painelLista);
		VBox.setVgrow(corpoPrincipal, Priority.ALWAYS);

		cardContainer.getChildren().addAll(header, bannerAlertas, corpoPrincipal);
		layout.setCenter(cardContainer);

		recarregarDados();

		return layout;
	}

	public void recarregarDados() {
		consultarCompromissos();
	}

	public void novoCompromisso() {
		formularioCadastroCompromisso.exibirFormularioCadastro();
	}

	public void consultarCompromissos() {
		ArrayList<Compromisso> lista = controladorCompromisso.recuperarCompromissos();
		this.todosCompromissos = lista != null ? new ArrayList<>(lista) : new ArrayList<>();
		Collections.sort(this.todosCompromissos,
				Comparator.comparing((Compromisso c) -> parseDataSegura(c.getData()),
						Comparator.nullsLast(Comparator.naturalOrder()))
						.thenComparing(c -> parseHoraSegura(c.getHorario()),
								Comparator.nullsLast(Comparator.naturalOrder())));

		atualizarBannerAlertas();
		renderizarCalendario();
		aplicarFiltrosTabela();
	}

	public void exibirListagemCompromissos(ArrayList<Compromisso> compromissos) {
		if (compromissos != null) {
			tabela.setItems(FXCollections.observableArrayList(compromissos));
		} else {
			tabela.getItems().clear();
		}
	}

	private void atualizarBannerAlertas() {
		if (bannerAlertas == null) return;
		bannerAlertas.getChildren().clear();

		LocalDate hoje = LocalDate.now();
		LocalDate limite = hoje.plusDays(7);
		ArrayList<Compromisso> proximos = new ArrayList<>();

		for (Compromisso c : todosCompromissos) {
			LocalDate data = parseDataSegura(c.getData());
			if (data != null && !data.isBefore(hoje) && !data.isAfter(limite)) {
				proximos.add(c);
			}
		}

		if (proximos.isEmpty()) {
			bannerAlertas.setVisible(false);
			bannerAlertas.setManaged(false);
			return;
		}

		Label lblTituloBanner = new Label("🔔 Compromissos nos próximos 7 dias (" + proximos.size() + "):");
		lblTituloBanner.getStyleClass().add("alert-banner-title");
		bannerAlertas.getChildren().add(lblTituloBanner);

		int exibidos = 0;
		for (Compromisso c : proximos) {
			if (exibidos >= 4) {
				Label lblMais = new Label("... e mais " + (proximos.size() - exibidos) + " compromisso(s) próximo(s).");
				lblMais.getStyleClass().add("alert-banner-item");
				bannerAlertas.getChildren().add(lblMais);
				break;
			}
			LocalDate data = parseDataSegura(c.getData());
			long dias = ChronoUnit.DAYS.between(hoje, data);
			String contagem = dias == 0 ? "Hoje" : (dias == 1 ? "Amanhã" : "Em " + dias + " dias");
			String tipoTexto = c.getTipo() == TipoCompromisso.Apresentacao ? "Apresentação"
					: (c.getTipo() != null ? c.getTipo().name() : "");

			Label item = new Label("• [" + contagem + "] " + c.getTitulo() + " (" + tipoTexto + ") — "
					+ formatarDataBr(c.getData()) + " às " + formatarHoraBr(c.getHorario()));
			item.getStyleClass().add("alert-banner-item");
			bannerAlertas.getChildren().add(item);
			exibidos++;
		}

		bannerAlertas.setVisible(true);
		bannerAlertas.setManaged(true);
	}

	private void renderizarCalendario() {
		if (gridCalendario == null) return;
		gridCalendario.getChildren().clear();

		String nomeMes = mesAtual.getMonth().getDisplayName(TextStyle.FULL, LOCALE_PT_BR);
		nomeMes = nomeMes.substring(0, 1).toUpperCase() + nomeMes.substring(1);
		lblMesAno.setText(nomeMes + " de " + mesAtual.getYear());

		String[] diasSemana = { "Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb" };
		for (int col = 0; col < 7; col++) {
			Label lblDia = new Label(diasSemana[col]);
			lblDia.getStyleClass().add("calendar-day-header");
			lblDia.setMaxWidth(Double.MAX_VALUE);
			gridCalendario.add(lblDia, col, 0);
		}

		LocalDate primeiroDiaMes = mesAtual.atDay(1);
		int deslocamentoDomingo = primeiroDiaMes.getDayOfWeek() == DayOfWeek.SUNDAY
				? 0
				: primeiroDiaMes.getDayOfWeek().getValue();
		LocalDate inicioGrade = primeiroDiaMes.minusDays(deslocamentoDomingo);
		LocalDate hoje = LocalDate.now();
		LocalDate limiteAlerta = hoje.plusDays(7);

		for (int linha = 1; linha <= 6; linha++) {
			for (int col = 0; col < 7; col++) {
				LocalDate dataCelula = inicioGrade.plusDays((linha - 1) * 7L + col);
				boolean mesmoMes = dataCelula.getMonth() == mesAtual.getMonth();

				ArrayList<Compromisso> eventosDia = new ArrayList<>();
				for (Compromisso c : todosCompromissos) {
					LocalDate dc = parseDataSegura(c.getData());
					if (dataCelula.equals(dc)) {
						eventosDia.add(c);
					}
				}

				boolean temAlerta = !eventosDia.isEmpty()
						&& !dataCelula.isBefore(hoje)
						&& !dataCelula.isAfter(limiteAlerta);

				VBox celula = new VBox(2);
				celula.getStyleClass().add("calendar-cell");
				if (!mesmoMes) {
					celula.getStyleClass().add("calendar-cell-other-month");
				}
				if (temAlerta) {
					celula.getStyleClass().add("calendar-cell-alert");
				}
				if (dataCelula.equals(hoje)) {
					celula.getStyleClass().add("calendar-cell-today");
				}
				if (dataCelula.equals(diaFiltroSelecionado)) {
					celula.getStyleClass().add("calendar-cell-selected");
				}

				Label lblNumero = new Label(String.valueOf(dataCelula.getDayOfMonth()));
				lblNumero.getStyleClass().add("calendar-day-number");
				celula.getChildren().add(lblNumero);

				int chips = 0;
				for (Compromisso ev : eventosDia) {
					if (chips >= 2) {
						Label lblMais = new Label("+" + (eventosDia.size() - chips));
						lblMais.setStyle("-fx-font-size: 9.5px; -fx-text-fill: #64748B; -fx-font-weight: bold;");
						celula.getChildren().add(lblMais);
						break;
					}
					Label chip = new Label(ev.getTitulo());
					chip.setMaxWidth(Double.MAX_VALUE);
					chip.getStyleClass().add(temAlerta ? "calendar-event-chip-alert" : "calendar-event-chip");
					celula.getChildren().add(chip);
					chips++;
				}

				final LocalDate diaClicado = dataCelula;
				celula.setOnMouseClicked(e -> {
					if (diaClicado.equals(diaFiltroSelecionado)) {
						diaFiltroSelecionado = null;
					} else {
						diaFiltroSelecionado = diaClicado;
					}
					atualizarBotaoFiltroDia();
					renderizarCalendario();
					aplicarFiltrosTabela();
				});

				gridCalendario.add(celula, col, linha);
			}
		}
	}

	private void atualizarBotaoFiltroDia() {
		if (btnLimparFiltroDia == null) return;
		if (diaFiltroSelecionado != null) {
			btnLimparFiltroDia.setText("Dia " + FORMATO_DATA_BR.format(diaFiltroSelecionado) + " ✕");
			btnLimparFiltroDia.setVisible(true);
			btnLimparFiltroDia.setManaged(true);
		} else {
			btnLimparFiltroDia.setVisible(false);
			btnLimparFiltroDia.setManaged(false);
		}
	}

	private void aplicarFiltrosTabela() {
		String termo = campoBusca != null && campoBusca.getText() != null
				? campoBusca.getText().trim().toLowerCase()
				: "";

		ArrayList<Compromisso> filtrados = new ArrayList<>();
		for (Compromisso c : todosCompromissos) {
			if (diaFiltroSelecionado != null) {
				LocalDate dataComp = parseDataSegura(c.getData());
				if (!diaFiltroSelecionado.equals(dataComp)) {
					continue;
				}
			}

			if (!termo.isEmpty()) {
				String titulo = c.getTitulo() != null ? c.getTitulo().toLowerCase() : "";
				String tipo = c.getTipo() != null ? c.getTipo().name().toLowerCase() : "";
				String tipoDisplay = c.getTipo() == TipoCompromisso.Apresentacao ? "apresentação" : tipo;
				if (!titulo.contains(termo) && !tipo.contains(termo) && !tipoDisplay.contains(termo)) {
					continue;
				}
			}

			filtrados.add(c);
		}

		exibirListagemCompromissos(filtrados);
	}

	public void selecionarEdicaoCompromisso(Compromisso compromisso) {
		if (compromisso != null) {
			formularioEdicaoCompromisso.exibirFormularioEdicao(compromisso);
		}
	}

	public void selecionarEdicaoCompromisso(int idCompromisso) {
		for (Compromisso c : todosCompromissos) {
			if (c.getIdCompromisso() == idCompromisso) {
				selecionarEdicaoCompromisso(c);
				break;
			}
		}
	}

	public void solicitarExclusaoCompromisso(int idCompromisso) {
		Compromisso alvo = null;
		for (Compromisso c : todosCompromissos) {
			if (c.getIdCompromisso() == idCompromisso) {
				alvo = c;
				break;
			}
		}
		if (alvo == null) return;
		this.idCompromissoEmExclusao = idCompromisso;

		Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
		alerta.initOwner(stagePrincipal);
		alerta.setTitle("Confirmação de Exclusão");
		alerta.setHeaderText("Excluir o compromisso \"" + alvo.getTitulo() + "\"?");
		alerta.setContentText("Os conteúdos associados não serão excluídos, apenas desvinculados.\nDeseja prosseguir?");
		aplicarCssAlerta(alerta);

		alerta.showAndWait().ifPresent(botaoEscolhido -> {
			boolean proceder = (botaoEscolhido == ButtonType.OK);
			confirmarExclusaoCompromisso(idCompromissoEmExclusao, proceder);
		});
	}

	public void confirmarExclusaoCompromisso(int idCompromisso, boolean proceder) {
		if (proceder) {
			try {
				// TODO: backend CatalogoCompromisso.excluirCompromisso remove em for-each sem break (ConcurrentModificationException)
				controladorCompromisso.confirmarExclusaoCompromisso(idCompromisso, true);
				exibirMensagemSucesso();
				recarregarDados();
			} catch (ConcurrentModificationException e) {
				Alert alertaErro = new Alert(Alert.AlertType.ERROR);
				alertaErro.initOwner(stagePrincipal);
				alertaErro.setTitle("Erro no Backend");
				alertaErro.setHeaderText("Não foi possível concluir a exclusão do compromisso");
				alertaErro.setContentText("O catálogo de compromissos no backend encontrou um erro de iteração ao remover este item (ConcurrentModificationException).");
				aplicarCssAlerta(alertaErro);
				alertaErro.showAndWait();
				recarregarDados();
			}
		}
		this.idCompromissoEmExclusao = -1;
	}

	public void exibirMensagemSucesso() {
		Alert alertaSucesso = new Alert(Alert.AlertType.INFORMATION);
		alertaSucesso.initOwner(stagePrincipal);
		alertaSucesso.setTitle("Sucesso");
		alertaSucesso.setHeaderText(null);
		alertaSucesso.setContentText("Compromisso excluído com sucesso!");
		aplicarCssAlerta(alertaSucesso);
		alertaSucesso.showAndWait();
	}

	private String formatarConteudosResumo(Compromisso c) {
		if (c == null || c.getTipo() != TipoCompromisso.Prova || c.getConteudos() == null || c.getConteudos().isEmpty()) {
			return "-";
		}
		// TODO: backend Compromisso.getConteudos/setConteudos usa ArrayList raw (Jackson desserializa como LinkedHashMap)
		ArrayList<String> titulos = new ArrayList<>();
		for (Object item : c.getConteudos()) {
			if (item instanceof Conteudo) {
				String t = ((Conteudo) item).getTitulo();
				if (t != null) titulos.add(t);
			} else if (item instanceof Map<?, ?>) {
				Object tObj = ((Map<?, ?>) item).get("titulo");
				if (tObj != null) titulos.add(String.valueOf(tObj));
			}
		}
		return titulos.isEmpty() ? "-" : String.join(", ", titulos);
	}

	private LocalDate parseDataSegura(String data) {
		if (data == null || data.trim().isEmpty()) return null;
		try {
			return LocalDate.parse(data.trim());
		} catch (Exception e) {
			return null;
		}
	}

	private LocalTime parseHoraSegura(String hora) {
		if (hora == null || hora.trim().isEmpty()) return null;
		try {
			return LocalTime.parse(hora.trim());
		} catch (Exception e) {
			return null;
		}
	}

	private String formatarDataBr(String data) {
		LocalDate d = parseDataSegura(data);
		return d != null ? FORMATO_DATA_BR.format(d) : "-";
	}

	private String formatarHoraBr(String hora) {
		LocalTime t = parseHoraSegura(hora);
		return t != null ? FORMATO_HORA_BR.format(t) : "-";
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
