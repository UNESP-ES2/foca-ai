package br.unesp.fct.focaai.view;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;

import br.unesp.fct.focaai.controller.ControladorCompromisso;
import br.unesp.fct.focaai.controller.ControladorDisciplina;
import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.Disciplina;
import br.unesp.fct.focaai.model.TipoCompromisso;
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
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class FormularioCadastroCompromisso {

	private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
			.withResolverStyle(ResolverStyle.STRICT);
	private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm")
			.withResolverStyle(ResolverStyle.STRICT);

	private ControladorCompromisso controladorCompromisso;
	private ControladorDisciplina controladorDisciplina;
	private Stage stagePrincipal;
	private Runnable acaoPosCadastro;

	private Stage stageModal;
	private TextField campoTitulo;
	private ComboBox<TipoCompromisso> comboTipo;
	private ComboBox<Disciplina> comboDisciplina;
	private DatePicker datePicker;
	private TextField campoHorario;
	private VBox boxConteudos;
	private VBox listaCheckboxesConteudos;
	private Label labelErro;

	private ArrayList<CheckBox> checkboxesConteudos = new ArrayList<>();
	private boolean atualizandoCombos = false;

	public FormularioCadastroCompromisso(ControladorCompromisso controladorCompromisso,
			ControladorDisciplina controladorDisciplina,
			Stage stage,
			Runnable acaoPosCadastro) {
		this.controladorCompromisso = controladorCompromisso;
		this.controladorDisciplina = controladorDisciplina;
		this.stagePrincipal = stage;
		this.acaoPosCadastro = acaoPosCadastro;

		criarComponentes();
	}

	private void criarComponentes() {
		stageModal = new Stage();
		stageModal.initOwner(stagePrincipal);
		stageModal.initModality(Modality.APPLICATION_MODAL);
		stageModal.setTitle("Cadastrar Compromisso Acadêmico");

		Label lblTituloJanela = new Label("Cadastrar Compromisso");
		lblTituloJanela.getStyleClass().add("app-title");
		lblTituloJanela.setStyle("-fx-font-size: 16px;");

		Label lblTitulo = new Label("Título do Compromisso *:");
		lblTitulo.getStyleClass().add("form-label");

		campoTitulo = new TextField();
		campoTitulo.setPromptText("Ex: Prova P1 de Engenharia de Software");
		campoTitulo.getStyleClass().add("form-input");

		Label lblTipo = new Label("Tipo *:");
		lblTipo.getStyleClass().add("form-label");

		comboTipo = new ComboBox<>(FXCollections.observableArrayList(TipoCompromisso.values()));
		comboTipo.setPromptText("Selecione o tipo...");
		comboTipo.getStyleClass().add("form-combo");
		comboTipo.setMaxWidth(Double.MAX_VALUE);
		comboTipo.setConverter(new StringConverter<TipoCompromisso>() {
			@Override
			public String toString(TipoCompromisso tipo) {
				if (tipo == null) return "";
				if (tipo == TipoCompromisso.Apresentacao) return "Apresentação";
				return tipo.name();
			}

			@Override
			public TipoCompromisso fromString(String s) {
				return null;
			}
		});
		comboTipo.setOnAction(e -> {
			if (!atualizandoCombos) {
				Disciplina d = comboDisciplina.getValue();
				selecionarDisciplinaETipoProva(d != null ? d.getNome() : null, comboTipo.getValue());
			}
		});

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
				Disciplina d = comboDisciplina.getValue();
				selecionarDisciplinaETipoProva(d != null ? d.getNome() : null, comboTipo.getValue());
			}
		});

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

		Label lblHorario = new Label("Horário (HH:MM) *:");
		lblHorario.getStyleClass().add("form-label");

		campoHorario = new TextField();
		campoHorario.setPromptText("HH:MM (ex: 14:30)");
		campoHorario.getStyleClass().add("form-input");

		HBox linhaDataHora = new HBox(12,
				new VBox(4, lblData, datePicker),
				new VBox(4, lblHorario, campoHorario)
		);
		HBox.setHgrow(linhaDataHora.getChildren().get(0), javafx.scene.layout.Priority.ALWAYS);
		HBox.setHgrow(linhaDataHora.getChildren().get(1), javafx.scene.layout.Priority.ALWAYS);

		// Seção de conteúdos para associação exclusiva em compromissos do tipo Prova
		Label lblConteudos = new Label("Conteúdos da Prova *:");
		lblConteudos.getStyleClass().add("form-label");

		listaCheckboxesConteudos = new VBox(6);
		ScrollPane scrollConteudos = new ScrollPane(listaCheckboxesConteudos);
		scrollConteudos.setFitToWidth(true);
		scrollConteudos.setPrefHeight(110);
		scrollConteudos.getStyleClass().add("form-checklist-box");

		boxConteudos = new VBox(6, lblConteudos, scrollConteudos);
		boxConteudos.setVisible(false);
		boxConteudos.setManaged(false);

		labelErro = new Label();
		labelErro.getStyleClass().add("form-error");
		labelErro.setWrapText(true);

		Button btnSalvar = new Button("Salvar Compromisso");
		btnSalvar.getStyleClass().add("btn-primary");

		Button btnCancelar = new Button("Cancelar");
		btnCancelar.getStyleClass().add("btn-secondary");

		btnSalvar.setOnAction(e -> processarCadastro());
		btnCancelar.setOnAction(e -> stageModal.close());

		HBox botoes = new HBox(10, btnCancelar, btnSalvar);
		botoes.setAlignment(Pos.CENTER_RIGHT);

		VBox layout = new VBox(10,
				lblTituloJanela,
				lblTitulo,
				campoTitulo,
				lblTipo,
				comboTipo,
				lblDisciplina,
				comboDisciplina,
				linhaDataHora,
				boxConteudos,
				labelErro,
				botoes
		);
		layout.getStyleClass().add("modal-pane");

		Scene cenaModal = new Scene(layout, 490, 560);
		var cssUrl = getClass().getResource("/br/unesp/fct/focaai/styles.css");
		if (cssUrl != null) {
			cenaModal.getStylesheets().add(cssUrl.toExternalForm());
		}

		stageModal.setScene(cenaModal);
		stageModal.setResizable(false);
	}

	public void exibirFormularioCadastro() {
		atualizandoCombos = true;
		campoTitulo.clear();
		comboTipo.setValue(null);
		comboDisciplina.getItems().clear();
		ArrayList<Disciplina> disciplinas = controladorDisciplina.listarDisciplinas();
		if (disciplinas != null) {
			comboDisciplina.setItems(FXCollections.observableArrayList(disciplinas));
		}
		comboDisciplina.setValue(null);
		datePicker.setValue(null);
		datePicker.getEditor().clear();
		campoHorario.clear();
		boxConteudos.setVisible(false);
		boxConteudos.setManaged(false);
		listaCheckboxesConteudos.getChildren().clear();
		checkboxesConteudos.clear();
		labelErro.setText("");
		atualizandoCombos = false;

		stageModal.showAndWait();
	}

	public void selecionarDisciplinaETipoProva(String disciplina, TipoCompromisso tipo) {
		if (tipo == TipoCompromisso.Prova) {
			boxConteudos.setVisible(true);
			boxConteudos.setManaged(true);

			Disciplina d = comboDisciplina.getValue();
			if (d == null && disciplina != null) {
				d = controladorDisciplina.buscarDisciplina(disciplina);
			}
			if (d != null) {
				ArrayList<Conteudo> conteudos = controladorCompromisso.selecionarDisciplinaEProva(d.getIdDisciplina());
				exibirConteudosParaSelecao(conteudos);
			} else {
				exibirConteudosParaSelecao(new ArrayList<>());
			}
		} else {
			boxConteudos.setVisible(false);
			boxConteudos.setManaged(false);
			listaCheckboxesConteudos.getChildren().clear();
			checkboxesConteudos.clear();
		}
	}

	public void exibirConteudosParaSelecao(ArrayList<Conteudo> conteudos) {
		listaCheckboxesConteudos.getChildren().clear();
		checkboxesConteudos.clear();

		if (conteudos == null || conteudos.isEmpty()) {
			Label lblSemConteudo = new Label("Nenhum conteúdo cadastrado para esta disciplina.");
			lblSemConteudo.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
			listaCheckboxesConteudos.getChildren().add(lblSemConteudo);
			return;
		}

		for (Conteudo c : conteudos) {
			CheckBox cb = new CheckBox(c.getTitulo());
			cb.setUserData(c);
			checkboxesConteudos.add(cb);
			listaCheckboxesConteudos.getChildren().add(cb);
		}
	}

	private void processarCadastro() {
		String titulo = campoTitulo.getText();
		TipoCompromisso tipo = comboTipo.getValue();
		Disciplina disciplina = comboDisciplina.getValue();

		LocalDate data = parseDataPicker();
		LocalTime horario = parseHorario(campoHorario.getText());

		String nomeDisciplina = disciplina != null ? disciplina.getNome() : null;
		if (validarCamposObrigatorios(nomeDisciplina, tipo, titulo, data, horario) == false) return;
		if (validarTituloCompromisso(titulo) == false) return;
		if (validarDataEHorario(data, horario) == false) return;

		if (tipo == TipoCompromisso.Prova) {
			ArrayList<Conteudo> selecionados = obterConteudosSelecionados();
			if (validarConteudosProva(nomeDisciplina, selecionados) == false) return;
			cadastrarCompromissoProva(nomeDisciplina, selecionados, titulo.trim(), data, horario);
		} else {
			cadastrarCompromisso(nomeDisciplina, tipo, titulo.trim(), data, horario);
		}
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

	private ArrayList<Conteudo> obterConteudosSelecionados() {
		ArrayList<Conteudo> selecionados = new ArrayList<>();
		for (CheckBox cb : checkboxesConteudos) {
			if (cb.isSelected() && cb.getUserData() instanceof Conteudo) {
				selecionados.add((Conteudo) cb.getUserData());
			}
		}
		return selecionados;
	}

	public void cadastrarCompromisso(String disciplina, TipoCompromisso tipo, String titulo, LocalDate data, LocalTime horario) {
		Disciplina d = controladorDisciplina.buscarDisciplina(disciplina);
		if (d == null) {
			labelErro.setText("Disciplina selecionada não encontrada.");
			return;
		}
		try {
			controladorCompromisso.cadastrarCompromisso(d.getIdDisciplina(), tipo, titulo, data, horario);
			stageModal.close();
			exibirMensagemSucesso();

			if (acaoPosCadastro != null) {
				acaoPosCadastro.run();
			}
		} catch (Exception e) {
			labelErro.setText(e.getMessage() != null ? e.getMessage() : "Erro ao cadastrar o compromisso.");
		}
	}

	public void cadastrarCompromissoProva(String disciplina, ArrayList<Conteudo> conteudos, String titulo, LocalDate data, LocalTime horario) {
		Disciplina d = controladorDisciplina.buscarDisciplina(disciplina);
		if (d == null) {
			labelErro.setText("Disciplina selecionada não encontrada.");
			return;
		}
		try {
			controladorCompromisso.cadastrarCompromissoProva(d.getIdDisciplina(), TipoCompromisso.Prova, titulo, data, horario, conteudos);
			stageModal.close();
			exibirMensagemSucesso();

			if (acaoPosCadastro != null) {
				acaoPosCadastro.run();
			}
		} catch (Exception e) {
			labelErro.setText(e.getMessage() != null ? e.getMessage() : "Erro ao cadastrar a prova.");
		}
	}

	public Boolean validarCamposObrigatorios(String disciplina, TipoCompromisso tipo, String titulo, LocalDate data, LocalTime horario) {
		if (titulo == null || titulo.trim().isEmpty()) {
			labelErro.setText("O título do compromisso é obrigatório.");
			return false;
		}
		if (tipo == null) {
			labelErro.setText("Selecione o tipo do compromisso.");
			return false;
		}
		if (disciplina == null || disciplina.trim().isEmpty()) {
			labelErro.setText("Selecione a disciplina associada ao compromisso.");
			return false;
		}
		String textoData = datePicker != null && datePicker.getEditor() != null ? datePicker.getEditor().getText() : "";
		if (data == null && (textoData == null || textoData.trim().isEmpty())) {
			labelErro.setText("A data do compromisso é obrigatória (DD/MM/AAAA).");
			return false;
		}
		if (campoHorario != null && (campoHorario.getText() == null || campoHorario.getText().trim().isEmpty())) {
			labelErro.setText("O horário do compromisso é obrigatório (HH:MM).");
			return false;
		}
		labelErro.setText("");
		return true;
	}

	public Boolean validarTituloCompromisso(String titulo) {
		if (titulo == null || titulo.trim().isEmpty()) {
			labelErro.setText("O título do compromisso é obrigatório.");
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

	public Boolean validarDataEHorario(LocalDate data, LocalTime horario) {
		if (data == null) {
			labelErro.setText("Informe uma data válida no formato DD/MM/AAAA.");
			return false;
		}
		if (horario == null) {
			labelErro.setText("Informe um horário válido no formato HH:MM.");
			return false;
		}
		labelErro.setText("");
		return true;
	}

	public Boolean validarConteudosProva(String disciplina, ArrayList<Conteudo> conteudos) {
		if (conteudos == null || conteudos.isEmpty()) {
			labelErro.setText("Associe pelo menos um conteúdo para compromissos do tipo Prova.");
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
		alerta.setContentText("Compromisso cadastrado com sucesso!");

		var cssUrl = getClass().getResource("/br/unesp/fct/focaai/styles.css");
		if (cssUrl != null) {
			alerta.getDialogPane().getStylesheets().add(cssUrl.toExternalForm());
		}

		alerta.showAndWait();
	}

}
