package br.unesp.fct.focaai.view;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.function.Supplier;

import br.unesp.fct.focaai.controller.ControladorCompromisso;
import br.unesp.fct.focaai.controller.ControladorDisciplina;
import br.unesp.fct.focaai.controller.ControladorSessoesEstudo;
import br.unesp.fct.focaai.model.Compromisso;
import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.Disciplina;
import br.unesp.fct.focaai.model.Material;
import br.unesp.fct.focaai.model.SessaoEstudo;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class FormularioAgendamentoSessao {

	private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
			.withResolverStyle(ResolverStyle.STRICT);
	private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm")
			.withResolverStyle(ResolverStyle.STRICT);

	private ControladorSessoesEstudo controladorSessoesEstudo;
	private ControladorDisciplina controladorDisciplina;
	private ControladorCompromisso controladorCompromisso;
	private Supplier<ArrayList<SessaoEstudo>> carregadorSessoes;
	private Stage stagePrincipal;
	private Runnable acaoPosAgendamento;

	private Stage stageModal;
	private ComboBox<Disciplina> comboDisciplina;
	private ComboBox<Conteudo> comboConteudo;
	private VBox listaCheckboxesMateriais;
	private DatePicker datePicker;
	private TextField campoHoraInicio;
	private TextField campoHoraFim;
	private Label labelErro;

	private ArrayList<CheckBox> checkboxesMateriais = new ArrayList<>();
	private boolean atualizandoCombos = false;

	public FormularioAgendamentoSessao(ControladorSessoesEstudo controladorSessoesEstudo,
			ControladorDisciplina controladorDisciplina,
			ControladorCompromisso controladorCompromisso,
			Supplier<ArrayList<SessaoEstudo>> carregadorSessoes,
			Stage stage,
			Runnable acaoPosAgendamento) {
		this.controladorSessoesEstudo = controladorSessoesEstudo;
		this.controladorDisciplina = controladorDisciplina;
		this.controladorCompromisso = controladorCompromisso;
		this.carregadorSessoes = carregadorSessoes;
		this.stagePrincipal = stage;
		this.acaoPosAgendamento = acaoPosAgendamento;

		criarComponentes();
	}

	private void criarComponentes() {
		stageModal = new Stage();
		stageModal.initOwner(stagePrincipal);
		stageModal.initModality(Modality.APPLICATION_MODAL);
		stageModal.setTitle("Agendar Sessão de Estudo");

		Label lblTituloJanela = new Label("Agendar Sessão de Estudo");
		lblTituloJanela.getStyleClass().add("app-title");
		lblTituloJanela.setStyle("-fx-font-size: 16px;");

		Label lblDisciplina = new Label("Disciplina *:");
		lblDisciplina.getStyleClass().add("form-label");

		comboDisciplina = new ComboBox<>();
		comboDisciplina.setPromptText("Selecione a disciplina...");
		comboDisciplina.getStyleClass().add("form-combo");
		comboDisciplina.setMaxWidth(Double.MAX_VALUE);
		comboDisciplina.setConverter(new StringConverter<Disciplina>() {
			@Override
			public String toString(Disciplina d) {
				return d != null ? d.getNome() : "";
			}

			@Override
			public Disciplina fromString(String s) {
				return null;
			}
		});
		comboDisciplina.setOnAction(e -> {
			if (!atualizandoCombos) {
				carregarConteudosPorDisciplina(comboDisciplina.getValue());
			}
		});

		Label lblConteudo = new Label("Conteúdo *:");
		lblConteudo.getStyleClass().add("form-label");

		comboConteudo = new ComboBox<>();
		comboConteudo.setPromptText("Selecione o conteúdo...");
		comboConteudo.getStyleClass().add("form-combo");
		comboConteudo.setMaxWidth(Double.MAX_VALUE);
		comboConteudo.setConverter(new StringConverter<Conteudo>() {
			@Override
			public String toString(Conteudo c) {
				return c != null ? c.getTitulo() : "";
			}

			@Override
			public Conteudo fromString(String s) {
				return null;
			}
		});
		comboConteudo.setOnAction(e -> {
			if (!atualizandoCombos) {
				carregarMateriaisPorConteudo(comboConteudo.getValue());
			}
		});

		Label lblMateriais = new Label("Materiais de Estudo *:");
		lblMateriais.getStyleClass().add("form-label");

		listaCheckboxesMateriais = new VBox(6);
		ScrollPane scrollMateriais = new ScrollPane(listaCheckboxesMateriais);
		scrollMateriais.setFitToWidth(true);
		scrollMateriais.setPrefHeight(115);
		scrollMateriais.getStyleClass().add("form-checklist-box");

		Label lblData = new Label("Data (DD/MM/AAAA) *:");
		lblData.getStyleClass().add("form-label");

		datePicker = new DatePicker();
		datePicker.setPromptText("DD/MM/AAAA");
		datePicker.getStyleClass().add("form-date-picker");
		datePicker.setMaxWidth(Double.MAX_VALUE);
		datePicker.setConverter(new StringConverter<LocalDate>() {
			@Override
			public String toString(LocalDate date) {
				return date != null ? FORMATO_DATA.format(date) : "";
			}

			@Override
			public LocalDate fromString(String string) {
				if (string == null || string.trim().isEmpty()) return null;
				try {
					return LocalDate.parse(string.trim(), FORMATO_DATA);
				} catch (DateTimeParseException ex) {
					return null;
				}
			}
		});

		Label lblInicio = new Label("Horário de Início (HH:MM) *:");
		lblInicio.getStyleClass().add("form-label");

		campoHoraInicio = new TextField();
		campoHoraInicio.setPromptText("HH:MM");
		campoHoraInicio.getStyleClass().add("form-input");

		Label lblFim = new Label("Horário de Término (HH:MM) *:");
		lblFim.getStyleClass().add("form-label");

		campoHoraFim = new TextField();
		campoHoraFim.setPromptText("HH:MM");
		campoHoraFim.getStyleClass().add("form-input");

		HBox linhaHorarios = new HBox(12,
				new VBox(4, lblInicio, campoHoraInicio),
				new VBox(4, lblFim, campoHoraFim)
		);
		HBox.setHgrow(linhaHorarios.getChildren().get(0), Priority.ALWAYS);
		HBox.setHgrow(linhaHorarios.getChildren().get(1), Priority.ALWAYS);

		labelErro = new Label();
		labelErro.getStyleClass().add("form-error");
		labelErro.setWrapText(true);

		Button btnSalvar = new Button("Agendar Sessão");
		btnSalvar.getStyleClass().add("btn-primary");

		Button btnCancelar = new Button("Cancelar");
		btnCancelar.getStyleClass().add("btn-secondary");

		btnSalvar.setOnAction(e -> processarAgendamento());
		btnCancelar.setOnAction(e -> stageModal.close());

		HBox botoes = new HBox(10, btnCancelar, btnSalvar);
		botoes.setAlignment(Pos.CENTER_RIGHT);

		VBox layout = new VBox(10,
				lblTituloJanela,
				lblDisciplina,
				comboDisciplina,
				lblConteudo,
				comboConteudo,
				lblMateriais,
				scrollMateriais,
				lblData,
				datePicker,
				linhaHorarios,
				labelErro,
				botoes
		);
		layout.getStyleClass().add("modal-pane");

		Scene cenaModal = new Scene(layout, 500, 595);
		var cssUrl = getClass().getResource("/br/unesp/fct/focaai/styles.css");
		if (cssUrl != null) {
			cenaModal.getStylesheets().add(cssUrl.toExternalForm());
		}

		stageModal.setScene(cenaModal);
		stageModal.setResizable(false);
	}

	public void exibirFormularioAgendamento() {
		atualizandoCombos = true;
		comboDisciplina.getItems().clear();
		ArrayList<Disciplina> disciplinas = controladorDisciplina.listarDisciplinas();
		if (disciplinas != null) {
			comboDisciplina.setItems(FXCollections.observableArrayList(disciplinas));
		}
		comboDisciplina.setValue(null);
		comboConteudo.getItems().clear();
		comboConteudo.setValue(null);
		exibirMateriaisParaSelecao(new ArrayList<>());

		datePicker.setValue(null);
		datePicker.getEditor().clear();
		campoHoraInicio.clear();
		campoHoraFim.clear();
		labelErro.setText("");
		atualizandoCombos = false;

		stageModal.showAndWait();
	}

	private void carregarConteudosPorDisciplina(Disciplina disciplina) {
		atualizandoCombos = true;
		comboConteudo.getItems().clear();
		comboConteudo.setValue(null);
		exibirMateriaisParaSelecao(new ArrayList<>());

		if (disciplina != null) {
			ArrayList<Conteudo> conteudos = controladorSessoesEstudo.alterarDisciplina(disciplina.getNome());
			if (conteudos != null) {
				comboConteudo.setItems(FXCollections.observableArrayList(conteudos));
			}
		}
		atualizandoCombos = false;
	}

	private void carregarMateriaisPorConteudo(Conteudo conteudo) {
		if (conteudo == null) {
			exibirMateriaisParaSelecao(new ArrayList<>());
			return;
		}
		ArrayList<Material> materiais = controladorSessoesEstudo.alterarConteudo(conteudo.getIdConteudo());
		exibirMateriaisParaSelecao(materiais);
	}

	private void exibirMateriaisParaSelecao(ArrayList<Material> materiais) {
		listaCheckboxesMateriais.getChildren().clear();
		checkboxesMateriais.clear();

		if (materiais == null || materiais.isEmpty()) {
			Label lblSemMat = new Label("Selecione um conteúdo com materiais cadastrados.");
			lblSemMat.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
			listaCheckboxesMateriais.getChildren().add(lblSemMat);
			return;
		}

		for (Material m : materiais) {
			CheckBox cb = new CheckBox(m.getTitulo() + " (" + normalizarTipo(m.getTipo()) + ")");
			cb.setUserData(m);
			checkboxesMateriais.add(cb);
			listaCheckboxesMateriais.getChildren().add(cb);
		}
	}

	private String normalizarTipo(String tipo) {
		if (tipo != null && (tipo.equalsIgnoreCase("Prático") || tipo.equalsIgnoreCase("Prática"))) {
			return "Prático";
		}
		return "Teórico";
	}

	private void processarAgendamento() {
		Disciplina disciplina = comboDisciplina.getValue();
		Conteudo conteudo = comboConteudo.getValue();
		ArrayList<Material> materiaisSelecionados = obterMateriaisSelecionados();

		String nomeDisciplina = disciplina != null ? disciplina.getNome() : null;
		int idConteudo = conteudo != null ? conteudo.getIdConteudo() : -1;

		if (validarSelecaoConteudoEMateriais(nomeDisciplina, idConteudo, materiaisSelecionados) == false) return;

		String textoData = datePicker.getEditor().getText();
		if (textoData == null || textoData.trim().isEmpty()) {
			labelErro.setText("A data da sessão é obrigatória (DD/MM/AAAA).");
			return;
		}
		LocalDate data = parseDataPicker();
		if (data == null) {
			labelErro.setText("Informe uma data válida no formato DD/MM/AAAA.");
			return;
		}

		String txtInicio = campoHoraInicio.getText();
		String txtFim = campoHoraFim.getText();
		if (txtInicio == null || txtInicio.trim().isEmpty()) {
			labelErro.setText("O horário de início é obrigatório (HH:MM).");
			return;
		}
		if (txtFim == null || txtFim.trim().isEmpty()) {
			labelErro.setText("O horário de término é obrigatório (HH:MM).");
			return;
		}

		LocalTime horaInicio = parseHorario(txtInicio);
		LocalTime horaFim = parseHorario(txtFim);

		if (validarDataEHorario(data, horaInicio, horaFim) == false) return;

		agendarSessao(nomeDisciplina, idConteudo, materiaisSelecionados, data, horaInicio, horaFim);
	}

	private LocalDate parseDataPicker() {
		String textoData = datePicker.getEditor().getText();
		if (textoData != null && !textoData.trim().isEmpty()) {
			try {
				LocalDate parsed = LocalDate.parse(textoData.trim(), FORMATO_DATA);
				datePicker.setValue(parsed);
				return parsed;
			} catch (DateTimeParseException ex) {
				return null;
			}
		}
		return datePicker.getValue();
	}

	private LocalTime parseHorario(String texto) {
		if (texto == null || texto.trim().isEmpty()) return null;
		if (!texto.trim().matches("([01]\\d|2[0-3]):[0-5]\\d")) {
			return null;
		}
		try {
			return LocalTime.parse(texto.trim(), FORMATO_HORA);
		} catch (DateTimeParseException ex) {
			return null;
		}
	}

	private ArrayList<Material> obterMateriaisSelecionados() {
		ArrayList<Material> selecionados = new ArrayList<>();
		for (CheckBox cb : checkboxesMateriais) {
			if (cb.isSelected() && cb.getUserData() instanceof Material) {
				selecionados.add((Material) cb.getUserData());
			}
		}
		return selecionados;
	}

	public SessaoEstudo agendarSessao(String disciplina, int idConteudo, ArrayList<Material> materiais,
			LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
		try {
			controladorSessoesEstudo.agendarSessao(disciplina, idConteudo, materiais, data, horaInicio, horaFim);
			stageModal.close();
			exibirMensagemSucesso();

			if (acaoPosAgendamento != null) {
				acaoPosAgendamento.run();
			}
		} catch (Exception e) {
			labelErro.setText(e.getMessage() != null ? e.getMessage() : "Erro ao agendar a sessão de estudo.");
		}
		return null;
	}

	public Boolean validarSelecaoConteudoEMateriais(String disciplina, int idConteudo, ArrayList<Material> materiais) {
		if (disciplina == null || disciplina.trim().isEmpty()) {
			labelErro.setText("Selecione a disciplina da sessão de estudo.");
			return false;
		}
		if (idConteudo <= 0) {
			labelErro.setText("Selecione o conteúdo da sessão de estudo.");
			return false;
		}
		if (materiais == null || materiais.isEmpty()) {
			labelErro.setText("Selecione pelo menos um material de estudo.");
			return false;
		}
		labelErro.setText("");
		return true;
	}

	public Boolean validarDataEHorario(LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
		if (data == null) {
			labelErro.setText("Informe uma data válida no formato DD/MM/AAAA.");
			return false;
		}
		if (horaInicio == null || horaFim == null) {
			labelErro.setText("Informe horários válidos no formato HH:MM.");
			return false;
		}
		if (!horaFim.isAfter(horaInicio)) {
			labelErro.setText("O horário de término deve ser posterior ao horário de início.");
			return false;
		}
		LocalDateTime inicioDataHora = LocalDateTime.of(data, horaInicio);
		if (!inicioDataHora.isAfter(LocalDateTime.now())) {
			labelErro.setText("A data e o horário de início da sessão devem ser futuros.");
			return false;
		}

		// TODO: delegar verificacao de conflito ao ControladorSessoesEstudo.verificarConflitoHorario quando corrigido no backend
		if (carregadorSessoes != null) {
			ArrayList<SessaoEstudo> sessoesExistentes = carregadorSessoes.get();
			if (sessoesExistentes != null) {
				for (SessaoEstudo s : sessoesExistentes) {
					LocalDate dataSessao = parseDataSegura(s.getData());
					LocalTime inicioExistente = parseHoraSegura(s.getHorarioInicio());
					LocalTime fimExistente = parseHoraSegura(s.getHorarioTermino());
					if (data.equals(dataSessao) && inicioExistente != null && fimExistente != null) {
						boolean sobrepoe = horaInicio.isBefore(fimExistente) && horaFim.isAfter(inicioExistente);
						if (sobrepoe) {
							labelErro.setText("Conflito de horário com outra sessão de estudo já agendada ("
									+ FORMATO_HORA.format(inicioExistente) + " - " + FORMATO_HORA.format(fimExistente) + ").");
							return false;
						}
					}
				}
			}
		}

		if (controladorCompromisso != null) {
			ArrayList<Compromisso> compromissos = controladorCompromisso.recuperarCompromissos();
			if (compromissos != null) {
				for (Compromisso c : compromissos) {
					LocalDate dataComp = parseDataSegura(c.getData());
					LocalTime horaComp = parseHoraSegura(c.getHorario());
					if (data.equals(dataComp) && horaComp != null) {
						if (!horaComp.isBefore(horaInicio) && horaComp.isBefore(horaFim)) {
							labelErro.setText("Conflito de horário com o compromisso \"" + c.getTitulo() + "\" às "
									+ FORMATO_HORA.format(horaComp) + ".");
							return false;
						}
					}
				}
			}
		}

		labelErro.setText("");
		return true;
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

	public void exibirMensagemSucesso() {
		Alert alerta = new Alert(Alert.AlertType.INFORMATION);
		alerta.initOwner(stagePrincipal);
		alerta.setTitle("Sucesso");
		alerta.setHeaderText(null);
		alerta.setContentText("Sessão de estudo agendada com sucesso!");

		var cssUrl = getClass().getResource("/br/unesp/fct/focaai/styles.css");
		if (cssUrl != null) {
			alerta.getDialogPane().getStylesheets().add(cssUrl.toExternalForm());
		}

		alerta.showAndWait();
	}

}
