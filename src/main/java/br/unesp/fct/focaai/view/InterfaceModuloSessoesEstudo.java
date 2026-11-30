package br.unesp.fct.focaai.view;

import java.io.File;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.unesp.fct.focaai.controller.ControladorCompromisso;
import br.unesp.fct.focaai.controller.ControladorConteudos;
import br.unesp.fct.focaai.controller.ControladorDisciplina;
import br.unesp.fct.focaai.controller.ControladorSessoesEstudo;
import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.Disciplina;
import br.unesp.fct.focaai.model.EstadoSessaoEstudo;
import br.unesp.fct.focaai.model.Material;
import br.unesp.fct.focaai.model.SessaoEstudo;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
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

public class InterfaceModuloSessoesEstudo {

	private static final DateTimeFormatter FORMATO_DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final DateTimeFormatter FORMATO_DIA_MES = DateTimeFormatter.ofPattern("dd/MM");
	private static final DateTimeFormatter FORMATO_HORA_BR = DateTimeFormatter.ofPattern("HH:mm");

	private ControladorSessoesEstudo controladorSessoesEstudo;
	private ControladorDisciplina controladorDisciplina;
	private ControladorConteudos controladorConteudos;
	private ControladorCompromisso controladorCompromisso;
	private Stage stagePrincipal;

	private FormularioAgendamentoSessao formularioAgendamentoSessao;
	private FormularioEdicaoSessao formularioEdicaoSessao;
	private InterfaceApresentacaoSessoesEstudo interfaceApresentacaoSessoesEstudo;

	private Label lblPeriodoSemana;
	private GridPane gradeSemanal;
	private TableView<SessaoEstudo> tabela;

	private LocalDate inicioSemanaAtual;
	private ArrayList<SessaoEstudo> todasSessoes = new ArrayList<>();
	private int idSessaoSelecionada = -1;
	private int idSessaoEmExclusao = -1;

	public InterfaceModuloSessoesEstudo(ControladorSessoesEstudo controladorSessoesEstudo,
			ControladorDisciplina controladorDisciplina,
			ControladorConteudos controladorConteudos,
			ControladorCompromisso controladorCompromisso,
			Stage stage) {
		this.controladorSessoesEstudo = controladorSessoesEstudo;
		this.controladorDisciplina = controladorDisciplina;
		this.controladorConteudos = controladorConteudos;
		this.controladorCompromisso = controladorCompromisso;
		this.stagePrincipal = stage;
		this.inicioSemanaAtual = calcularInicioSemana(LocalDate.now());

		this.formularioAgendamentoSessao = new FormularioAgendamentoSessao(
				controladorSessoesEstudo,
				controladorDisciplina,
				controladorCompromisso,
				this::carregarSessoes,
				stage,
				this::recarregarDados
		);
		this.formularioEdicaoSessao = new FormularioEdicaoSessao(
				controladorSessoesEstudo,
				controladorDisciplina,
				controladorCompromisso,
				this::carregarSessoes,
				stage,
				this::recarregarDados
		);
		this.interfaceApresentacaoSessoesEstudo = new InterfaceApresentacaoSessoesEstudo(this);
	}

	public Parent abrirModuloSessoesEstudo() {
		BorderPane layout = new BorderPane();
		layout.getStyleClass().add("main-window-root");

		VBox cardContainer = new VBox(12);
		cardContainer.getStyleClass().add("content-card");

		// Cabeçalho padrão FocaAi
		Label lblTitulo = new Label("Sessões de Estudo");
		lblTitulo.getStyleClass().add("app-title");

		Label lblSubtitulo = new Label("Planeje suas sessões na grade semanal e evite conflitos de horário");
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

		Label lblBalaoTitulo = new Label("Hora de estudar! 🦉✨");
		lblBalaoTitulo.getStyleClass().add("speech-bubble-title");

		Label lblBalaoSub = new Label("Organize sua semana com sessões focadas!");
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

		// Barra de ações + navegação semanal
		Button btnAgendar = new Button("+ Agendar Sessão");
		btnAgendar.getStyleClass().add("btn-primary");
		btnAgendar.setOnAction(e -> novaSessaoEstudo());

		Button btnEditar = new Button("✏ Editar");
		btnEditar.getStyleClass().add("btn-secondary");
		btnEditar.setOnAction(e -> {
			SessaoEstudo selecionada = obterSessaoSelecionada();
			if (selecionada != null) {
				abrirEdicaoSessao(selecionada);
			}
		});

		Button btnExcluir = new Button("🗑 Excluir");
		btnExcluir.getStyleClass().add("btn-danger");
		btnExcluir.setOnAction(e -> {
			SessaoEstudo selecionada = obterSessaoSelecionada();
			if (selecionada != null) {
				solicitarExclusaoDeSessao(selecionada.getIdSessao());
			}
		});

		Button btnSemanaAnterior = new Button("< Semana Anterior");
		btnSemanaAnterior.getStyleClass().add("btn-secondary");
		btnSemanaAnterior.setOnAction(e -> {
			inicioSemanaAtual = inicioSemanaAtual.minusWeeks(1);
			renderizarGradeSemanal();
		});

		lblPeriodoSemana = new Label();
		lblPeriodoSemana.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1E1B4B;");

		Button btnProximaSemana = new Button("Próxima Semana >");
		btnProximaSemana.getStyleClass().add("btn-secondary");
		btnProximaSemana.setOnAction(e -> {
			inicioSemanaAtual = inicioSemanaAtual.plusWeeks(1);
			renderizarGradeSemanal();
		});

		Button btnEstaSemana = new Button("Esta Semana");
		btnEstaSemana.getStyleClass().add("btn-secondary");
		btnEstaSemana.setOnAction(e -> {
			inicioSemanaAtual = calcularInicioSemana(LocalDate.now());
			renderizarGradeSemanal();
		});

		Region spacerToolbar = new Region();
		HBox.setHgrow(spacerToolbar, Priority.ALWAYS);

		HBox toolbar = new HBox(8,
				btnAgendar, btnEditar, btnExcluir,
				spacerToolbar,
				btnSemanaAnterior, lblPeriodoSemana, btnProximaSemana, btnEstaSemana);
		toolbar.getStyleClass().add("toolbar-container");
		toolbar.setAlignment(Pos.CENTER_LEFT);

		// Grade semanal (Dom a Sáb)
		gradeSemanal = new GridPane();
		gradeSemanal.setHgap(8);
		gradeSemanal.setVgap(8);
		for (int i = 0; i < 7; i++) {
			ColumnConstraints cc = new ColumnConstraints();
			cc.setPercentWidth(100.0 / 7.0);
			gradeSemanal.getColumnConstraints().add(cc);
		}

		ScrollPane scrollGrade = new ScrollPane(gradeSemanal);
		scrollGrade.setFitToWidth(true);
		scrollGrade.setPrefHeight(215);
		scrollGrade.setMinHeight(195);
		scrollGrade.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

		// Tabela de sessões
		tabela = new TableView<>();
		tabela.getStyleClass().add("custom-table");
		tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		VBox.setVgrow(tabela, Priority.ALWAYS);

		TableColumn<SessaoEstudo, String> colData = new TableColumn<>("Data");
		colData.setMinWidth(95);
		colData.setMaxWidth(115);
		colData.setCellValueFactory(s -> new SimpleStringProperty(formatarDataBr(s.getValue().getData())));

		TableColumn<SessaoEstudo, String> colHorario = new TableColumn<>("Horário");
		colHorario.setMinWidth(115);
		colHorario.setMaxWidth(135);
		colHorario.setCellValueFactory(s -> new SimpleStringProperty(
				formatarHoraBr(s.getValue().getHorarioInicio()) + " - " + formatarHoraBr(s.getValue().getHorarioTermino())
		));

		TableColumn<SessaoEstudo, String> colDisciplina = new TableColumn<>("Disciplina");
		colDisciplina.setCellValueFactory(s -> {
			Disciplina d = controladorDisciplina.buscarDisciplina(s.getValue().getIdDisciplina());
			return new SimpleStringProperty(d != null ? d.getNome() : "-");
		});

		TableColumn<SessaoEstudo, String> colConteudo = new TableColumn<>("Conteúdo");
		colConteudo.setCellValueFactory(s -> {
			Conteudo c = controladorConteudos.buscarConteudo(s.getValue().getIdConteudo());
			return new SimpleStringProperty(c != null ? c.getTitulo() : "-");
		});

		TableColumn<SessaoEstudo, String> colMateriais = new TableColumn<>("Materiais");
		colMateriais.setCellValueFactory(s -> new SimpleStringProperty(formatarMateriaisResumo(s.getValue())));

		TableColumn<SessaoEstudo, EstadoSessaoEstudo> colEstado = new TableColumn<>("Estado");
		colEstado.setMinWidth(110);
		colEstado.setMaxWidth(135);
		colEstado.setCellValueFactory(s -> new SimpleObjectProperty<>(s.getValue().getEstado()));
		colEstado.setCellFactory(col -> new TableCell<SessaoEstudo, EstadoSessaoEstudo>() {
			private final Label badge = new Label();

			@Override
			protected void updateItem(EstadoSessaoEstudo estado, boolean empty) {
				super.updateItem(estado, empty);
				if (empty || estado == null) {
					setGraphic(null);
				} else {
					badge.getStyleClass().setAll("badge");
					if (estado == EstadoSessaoEstudo.Validada) {
						badge.setText("Validada");
						badge.getStyleClass().add("badge-validada");
					} else if (estado == EstadoSessaoEstudo.Pendente) {
						badge.setText("Pendente");
						badge.getStyleClass().add("badge-pendente");
					} else {
						badge.setText("Agendada");
						badge.getStyleClass().add("badge-agendada");
					}
					setGraphic(badge);
				}
			}
		});

		tabela.getColumns().addAll(colData, colHorario, colDisciplina, colConteudo, colMateriais, colEstado);
		tabela.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
			if (newV != null) {
				idSessaoSelecionada = newV.getIdSessao();
				renderizarGradeSemanal();
			}
		});

		VBox placeholder = new VBox(8);
		placeholder.setAlignment(Pos.CENTER);
		Label lblVazioTitulo = new Label("Nenhuma sessão de estudo cadastrada!");
		lblVazioTitulo.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E1B4B;");
		Label lblVazioSub = new Label("Clique em '+ Agendar Sessão' para planejar seus horários de estudo 🦉✨");
		lblVazioSub.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
		placeholder.getChildren().addAll(lblVazioTitulo, lblVazioSub);
		tabela.setPlaceholder(placeholder);

		cardContainer.getChildren().addAll(header, toolbar, scrollGrade, tabela);
		layout.setCenter(cardContainer);

		recarregarDados();

		return layout;
	}

	public void novaSessaoEstudo() {
		formularioAgendamentoSessao.exibirFormularioAgendamento();
	}

	public void consultarSessoesPendentes() {
		// TODO: exibicao de fila de pendencias e validacao pertencem a Sprint 3 (BL-3)
		controladorSessoesEstudo.consultarSessoesPendentes();
	}

	public void recarregarDados() {
		this.todasSessoes = carregarSessoes();
		Collections.sort(this.todasSessoes,
				Comparator.comparing((SessaoEstudo s) -> parseDataSegura(s.getData()),
						Comparator.nullsLast(Comparator.naturalOrder()))
						.thenComparing(s -> parseHoraSegura(s.getHorarioInicio()),
								Comparator.nullsLast(Comparator.naturalOrder())));

		renderizarGradeSemanal();
		if (tabela != null) {
			tabela.setItems(FXCollections.observableArrayList(this.todasSessoes));
		}
	}

	/**
	 * Carrega as sessões persistidas em JSON para exibição na grade semanal e tabela.
	 */
	public ArrayList<SessaoEstudo> carregarSessoes() {
		// TODO: substituir leitura direta de sessoes.json por controladorSessoesEstudo.listarSessoes() quando implementado no backend
		File arquivoJson = new File("src/main/java/br/unesp/fct/focaai/Json", "sessoes.json");
		if (arquivoJson.exists() && arquivoJson.length() > 0) {
			try {
				ObjectMapper mapper = new ObjectMapper();
				ArrayList<SessaoEstudo> lidas = mapper.readValue(arquivoJson,
						new TypeReference<ArrayList<SessaoEstudo>>() {
						});
				return lidas != null ? lidas : new ArrayList<>();
			} catch (IOException e) {
				System.err.println("Erro ao ler sessoes.json: " + e.getMessage());
			}
		}
		return new ArrayList<>();
	}

	private LocalDate calcularInicioSemana(LocalDate referencia) {
		int deslocamento = referencia.getDayOfWeek() == DayOfWeek.SUNDAY
				? 0
				: referencia.getDayOfWeek().getValue();
		return referencia.minusDays(deslocamento);
	}

	private void renderizarGradeSemanal() {
		if (gradeSemanal == null || lblPeriodoSemana == null) return;
		gradeSemanal.getChildren().clear();

		LocalDate fimSemana = inicioSemanaAtual.plusDays(6);
		lblPeriodoSemana.setText(FORMATO_DIA_MES.format(inicioSemanaAtual) + " a " + FORMATO_DATA_BR.format(fimSemana));

		String[] nomesDias = { "Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb" };
		LocalDate hoje = LocalDate.now();

		for (int i = 0; i < 7; i++) {
			LocalDate diaColuna = inicioSemanaAtual.plusDays(i);

			VBox coluna = new VBox(6);
			coluna.getStyleClass().add("week-day-column");
			if (diaColuna.equals(hoje)) {
				coluna.getStyleClass().add("week-day-today");
			}

			Label lblDia = new Label(nomesDias[i] + " " + FORMATO_DIA_MES.format(diaColuna));
			lblDia.getStyleClass().add("week-day-header");
			coluna.getChildren().add(lblDia);

			boolean encontrou = false;
			for (SessaoEstudo s : todasSessoes) {
				LocalDate dataSessao = parseDataSegura(s.getData());
				if (diaColuna.equals(dataSessao)) {
					encontrou = true;
					VBox card = criarCardSessao(s);
					coluna.getChildren().add(card);
				}
			}

			if (!encontrou) {
				Label lblLivre = new Label("Sem sessões");
				lblLivre.setStyle("-fx-font-size: 11px; -fx-text-fill: #94A3B8;");
				coluna.getChildren().add(lblLivre);
			}

			gradeSemanal.add(coluna, i, 0);
		}
	}

	private VBox criarCardSessao(SessaoEstudo s) {
		VBox card = new VBox(2);
		card.getStyleClass().add("session-card");
		if (s.getIdSessao() == idSessaoSelecionada) {
			card.getStyleClass().add("session-card-selected");
		}

		String horario = formatarHoraBr(s.getHorarioInicio()) + " - " + formatarHoraBr(s.getHorarioTermino());
		Label lblHora = new Label(horario);
		lblHora.getStyleClass().add("session-card-time");

		Disciplina d = controladorDisciplina.buscarDisciplina(s.getIdDisciplina());
		Conteudo c = controladorConteudos.buscarConteudo(s.getIdConteudo());

		Label lblDisc = new Label(d != null ? d.getNome() : "Disciplina #" + s.getIdDisciplina());
		lblDisc.getStyleClass().add("session-card-title");

		int qtdMat = s.getMateriais() != null ? s.getMateriais().size() : 0;
		String nomeCont = c != null ? c.getTitulo() : "Conteúdo #" + s.getIdConteudo();
		Label lblCont = new Label(nomeCont + " (" + qtdMat + " mat.)");
		lblCont.getStyleClass().add("session-card-sub");
		lblCont.setWrapText(true);

		Label badgeEstado = new Label();
		badgeEstado.getStyleClass().add("badge");
		if (s.getEstado() == EstadoSessaoEstudo.Validada) {
			badgeEstado.setText("Validada");
			badgeEstado.getStyleClass().add("badge-validada");
		} else if (s.getEstado() == EstadoSessaoEstudo.Pendente) {
			badgeEstado.setText("Pendente");
			badgeEstado.getStyleClass().add("badge-pendente");
		} else {
			badgeEstado.setText("Agendada");
			badgeEstado.getStyleClass().add("badge-agendada");
		}

		card.getChildren().addAll(lblHora, lblDisc, lblCont, badgeEstado);
		card.setOnMouseClicked(e -> {
			idSessaoSelecionada = s.getIdSessao();
			selecionarNaTabela(s.getIdSessao());
			renderizarGradeSemanal();
		});

		return card;
	}

	private void selecionarNaTabela(int idSessao) {
		if (tabela == null || tabela.getItems() == null) return;
		for (SessaoEstudo item : tabela.getItems()) {
			if (item.getIdSessao() == idSessao) {
				tabela.getSelectionModel().select(item);
				break;
			}
		}
	}

	private SessaoEstudo obterSessaoSelecionada() {
		if (tabela != null && tabela.getSelectionModel().getSelectedItem() != null) {
			return tabela.getSelectionModel().getSelectedItem();
		}
		for (SessaoEstudo s : todasSessoes) {
			if (s.getIdSessao() == idSessaoSelecionada) {
				return s;
			}
		}
		return null;
	}

	private void abrirEdicaoSessao(SessaoEstudo selecionada) {
		SessaoEstudo editavel = controladorSessoesEstudo.selecionarEdicaoSessao(selecionada.getIdSessao());
		if (editavel == null) {
			Alert alerta = new Alert(Alert.AlertType.WARNING);
			alerta.initOwner(stagePrincipal);
			alerta.setTitle("Edição Não Permitida");
			alerta.setHeaderText("Esta sessão não pode ser editada");
			alerta.setContentText("Apenas sessões com estado \"Agendada\" podem ser editadas.");
			aplicarCssAlerta(alerta);
			alerta.showAndWait();
			return;
		}
		formularioEdicaoSessao.exibirFormularioEdicao(editavel);
	}

	public void solicitarExclusaoDeSessao(int idSessao) {
		SessaoEstudo alvo = null;
		for (SessaoEstudo s : todasSessoes) {
			if (s.getIdSessao() == idSessao) {
				alvo = s;
				break;
			}
		}
		if (alvo == null) return;
		this.idSessaoEmExclusao = idSessao;

		Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
		alerta.initOwner(stagePrincipal);
		alerta.setTitle("Confirmação de Exclusão");
		alerta.setHeaderText("Excluir a sessão de estudo do dia " + formatarDataBr(alvo.getData()) + " ("
				+ formatarHoraBr(alvo.getHorarioInicio()) + " - " + formatarHoraBr(alvo.getHorarioTermino()) + ")?");
		alerta.setContentText("Esta ação removerá a sessão agendada do calendário.\nDeseja prosseguir?");
		aplicarCssAlerta(alerta);

		alerta.showAndWait().ifPresent(botaoEscolhido -> {
			boolean proceder = (botaoEscolhido == ButtonType.OK);
			confirmarExclusaoSessao(idSessaoEmExclusao, proceder);
		});
	}

	public void confirmarExclusaoSessao(int idSessao, boolean proceder) {
		if (proceder) {
			try {
				// TODO: backend confirmarExclusaoSessao chama excluirRegistrosDaSessao (retorna null) para sessao Validada
				controladorSessoesEstudo.confirmarExclusaoSessao(idSessao, true);
				exibirMensagemSucesso();
				recarregarDados();
			} catch (NullPointerException e) {
				Alert alertaAviso = new Alert(Alert.AlertType.WARNING);
				alertaAviso.initOwner(stagePrincipal);
				alertaAviso.setTitle("Exclusão Pendente no Backend");
				alertaAviso.setHeaderText("Não foi possível excluir a sessão validada");
				alertaAviso.setContentText("A exclusão de sessões já validadas depende da implementação do módulo de Registros de Estudo no backend (próxima sprint).");
				aplicarCssAlerta(alertaAviso);
				alertaAviso.showAndWait();
				recarregarDados();
			}
		}
		this.idSessaoEmExclusao = -1;
	}

	public void exibirMensagemSucesso() {
		Alert alertaSucesso = new Alert(Alert.AlertType.INFORMATION);
		alertaSucesso.initOwner(stagePrincipal);
		alertaSucesso.setTitle("Sucesso");
		alertaSucesso.setHeaderText(null);
		alertaSucesso.setContentText("Sessão de estudo excluída com sucesso!");
		aplicarCssAlerta(alertaSucesso);
		alertaSucesso.showAndWait();
	}

	private String formatarMateriaisResumo(SessaoEstudo s) {
		if (s == null || s.getMateriais() == null || s.getMateriais().isEmpty()) {
			return "-";
		}
		ArrayList<String> titulos = new ArrayList<>();
		for (Material m : s.getMateriais()) {
			if (m.getTitulo() != null) {
				titulos.add(m.getTitulo());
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
