package br.unesp.fct.focaai.view;

import br.unesp.fct.focaai.controller.ControladorCompromisso;
import br.unesp.fct.focaai.controller.ControladorConteudos;
import br.unesp.fct.focaai.controller.ControladorDisciplina;
import br.unesp.fct.focaai.controller.ControladorSessoesEstudo;
import br.unesp.fct.focaai.controller.controladorMateriais;
import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.Disciplina;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

public class InterfaceModuloInicial {

	private ControladorDisciplina controladorDisciplina;
	private ControladorConteudos controladorConteudos;
	private controladorMateriais controladorMateriais;
	private ControladorCompromisso controladorCompromisso;
	private ControladorSessoesEstudo controladorSessoesEstudo;

	private InterfaceModuloDisciplinas interfaceModuloDisciplinas;
	private InterfaceModuloConteudos interfaceModuloConteudos;
	private InterfaceModuloMateriais interfaceModuloMateriais;
	private InterfaceModuloCompromissos interfaceModuloCompromissos;
	private InterfaceModuloSessoesEstudo interfaceModuloSessoesEstudo;

	private BorderPane rootLayout;
	private Parent viewDisciplinas;
	private Parent viewConteudos;
	private Parent viewMateriais;
	private Parent viewCompromissos;
	private Parent viewSessoes;

	private Button btnDisciplinas;
	private Button btnConteudos;
	private Button btnMateriais;
	private Button btnCompromissos;
	private Button btnSessoes;

	public InterfaceModuloInicial() {
	}

	public InterfaceModuloInicial(ControladorDisciplina controladorDisciplina,
			ControladorConteudos controladorConteudos,
			controladorMateriais controladorMateriais,
			ControladorCompromisso controladorCompromisso,
			ControladorSessoesEstudo controladorSessoesEstudo) {
		this.controladorDisciplina = controladorDisciplina;
		this.controladorConteudos = controladorConteudos;
		this.controladorMateriais = controladorMateriais;
		this.controladorCompromisso = controladorCompromisso;
		this.controladorSessoesEstudo = controladorSessoesEstudo;
	}

	public void exibir(Stage stage) {
		if (controladorDisciplina == null) controladorDisciplina = new ControladorDisciplina();
		if (controladorConteudos == null) controladorConteudos = new ControladorConteudos();
		if (controladorMateriais == null) controladorMateriais = new controladorMateriais();
		if (controladorCompromisso == null) controladorCompromisso = new ControladorCompromisso();
		if (controladorSessoesEstudo == null) controladorSessoesEstudo = new ControladorSessoesEstudo();

		this.interfaceModuloDisciplinas = new InterfaceModuloDisciplinas(controladorDisciplina, stage,
				this::navegarParaConteudosDaDisciplina);
		this.interfaceModuloConteudos = new InterfaceModuloConteudos(controladorConteudos, controladorDisciplina,
				controladorMateriais, controladorCompromisso, stage, this::navegarParaMateriaisDoConteudo);
		this.interfaceModuloMateriais = new InterfaceModuloMateriais(controladorMateriais, controladorDisciplina,
				controladorConteudos, stage);
		this.interfaceModuloCompromissos = new InterfaceModuloCompromissos(controladorCompromisso,
				controladorDisciplina, stage);
		this.interfaceModuloSessoesEstudo = new InterfaceModuloSessoesEstudo(controladorSessoesEstudo,
				controladorDisciplina, controladorConteudos, controladorCompromisso, stage);

		this.viewDisciplinas = interfaceModuloDisciplinas.abrirModuloDisciplinas();
		this.viewConteudos = interfaceModuloConteudos.abrirModuloConteudos();
		this.viewMateriais = interfaceModuloMateriais.abrirModuloMateriais();
		this.viewCompromissos = interfaceModuloCompromissos.abrirModuloCompromissos();
		this.viewSessoes = interfaceModuloSessoesEstudo.abrirModuloSessoesEstudo();

		rootLayout = new BorderPane();
		rootLayout.setTop(criarBarraNavegacao());

		abrirModuloDisciplinas();

		Scene cena = new Scene(rootLayout, 1200, 740);
		var cssUrl = getClass().getResource("/br/unesp/fct/focaai/styles.css");
		if (cssUrl != null) {
			cena.getStylesheets().add(cssUrl.toExternalForm());
		}

		stage.setTitle("FocaAi - Sistema de Organização de Estudos");
		var iconPng = getClass().getResource("/br/unesp/fct/focaai/images/corujinha-avatar.png");
		if (iconPng != null) {
			stage.getIcons().addAll(
					new Image(iconPng.toExternalForm(), 16, 16, true, true),
					new Image(iconPng.toExternalForm(), 32, 32, true, true),
					new Image(iconPng.toExternalForm(), 64, 64, true, true),
					new Image(iconPng.toExternalForm(), 128, 128, true, true)
			);
		}
		stage.setMinWidth(980);
		stage.setMinHeight(640);
		stage.setScene(cena);
		stage.show();
	}

	private HBox criarBarraNavegacao() {
		HBox marcaBox = new HBox(8);
		marcaBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
		marcaBox.setStyle("-fx-cursor: hand;");

		var avatarUrl = getClass().getResource("/br/unesp/fct/focaai/images/corujinha-avatar.png");
		if (avatarUrl != null) {
			ImageView imgLogo = new ImageView(new Image(avatarUrl.toExternalForm(), 64, 64, true, true));
			imgLogo.setFitWidth(32);
			imgLogo.setFitHeight(32);
			imgLogo.setPreserveRatio(true);
			imgLogo.setSmooth(true);
			marcaBox.getChildren().add(imgLogo);
		}

		Label lblMarca = new Label("FocaAi");
		lblMarca.getStyleClass().add("nav-brand-title");
		marcaBox.getChildren().add(lblMarca);
		marcaBox.setOnMouseClicked(e -> abrirModuloDisciplinas());

		btnDisciplinas = new Button("📚 Disciplinas");
		btnConteudos = new Button("📖 Conteúdos");
		btnMateriais = new Button("📄 Materiais");
		btnCompromissos = new Button("📅 Compromissos");
		btnSessoes = new Button("⏱ Sessões");

		btnDisciplinas.setOnAction(e -> abrirModuloDisciplinas());
		btnConteudos.setOnAction(e -> abrirModuloConteudos());
		btnMateriais.setOnAction(e -> abrirModuloMateriais());
		btnCompromissos.setOnAction(e -> abrirModuloCompromissos());
		btnSessoes.setOnAction(e -> abrirModuloSessoesEstudo());

		Region spacer = new Region();
		HBox.setHgrow(spacer, Priority.ALWAYS);

		HBox navBar = new HBox(10, marcaBox, spacer,
				btnDisciplinas, btnConteudos, btnMateriais, btnCompromissos, btnSessoes);
		navBar.getStyleClass().add("nav-bar");
		return navBar;
	}

	private InterfaceModuloDisciplinas abrirModuloDisciplinas() {
		if (interfaceModuloDisciplinas != null && viewDisciplinas != null) {
			interfaceModuloDisciplinas.recarregarDados();
			rootLayout.setCenter(viewDisciplinas);
			atualizarBotaoAtivo(btnDisciplinas);
		}
		return interfaceModuloDisciplinas;
	}

	private void abrirModuloConteudos() {
		if (interfaceModuloConteudos != null && viewConteudos != null) {
			interfaceModuloConteudos.recarregarDados();
			rootLayout.setCenter(viewConteudos);
			atualizarBotaoAtivo(btnConteudos);
		}
	}

	private void abrirModuloMateriais() {
		if (interfaceModuloMateriais != null && viewMateriais != null) {
			interfaceModuloMateriais.recarregarDados();
			rootLayout.setCenter(viewMateriais);
			atualizarBotaoAtivo(btnMateriais);
		}
	}

	private void abrirModuloCompromissos() {
		if (interfaceModuloCompromissos != null && viewCompromissos != null) {
			interfaceModuloCompromissos.recarregarDados();
			rootLayout.setCenter(viewCompromissos);
			atualizarBotaoAtivo(btnCompromissos);
		}
	}

	private void abrirModuloSessoesEstudo() {
		if (interfaceModuloSessoesEstudo != null && viewSessoes != null) {
			interfaceModuloSessoesEstudo.recarregarDados();
			rootLayout.setCenter(viewSessoes);
			atualizarBotaoAtivo(btnSessoes);
		}
	}

	private void navegarParaConteudosDaDisciplina(Disciplina disciplina) {
		if (interfaceModuloConteudos != null && viewConteudos != null) {
			interfaceModuloConteudos.selecionarDisciplina(disciplina);
			rootLayout.setCenter(viewConteudos);
			atualizarBotaoAtivo(btnConteudos);
		}
	}

	private void navegarParaMateriaisDoConteudo(Conteudo conteudo) {
		if (interfaceModuloMateriais != null && viewMateriais != null && conteudo != null) {
			Disciplina d = controladorDisciplina.buscarDisciplina(conteudo.getIdDisciplina());
			interfaceModuloMateriais.selecionarContexto(d, conteudo);
			rootLayout.setCenter(viewMateriais);
			atualizarBotaoAtivo(btnMateriais);
		}
	}

	private void atualizarBotaoAtivo(Button ativo) {
		Button[] botoes = { btnDisciplinas, btnConteudos, btnMateriais, btnCompromissos, btnSessoes };
		for (Button b : botoes) {
			if (b == null) continue;
			b.getStyleClass().removeAll("nav-button", "nav-button-active");
			if (b == ativo) {
				b.getStyleClass().add("nav-button-active");
			} else {
				b.getStyleClass().add("nav-button");
			}
		}
	}

}
