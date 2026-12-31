package br.unesp.fct.focaai;

import br.unesp.fct.focaai.controller.ControladorCompromisso;
import br.unesp.fct.focaai.controller.ControladorConteudos;
import br.unesp.fct.focaai.controller.ControladorDisciplina;
import br.unesp.fct.focaai.controller.ControladorSessoesEstudo;
import br.unesp.fct.focaai.controller.ControladorSugestoes;
import br.unesp.fct.focaai.controller.controladorMateriais;
import br.unesp.fct.focaai.model.CatalogoDisciplinas;
import br.unesp.fct.focaai.view.InterfaceModuloInicial;
import javafx.application.Application;
import javafx.stage.Stage;


public class FocaAiApplication extends Application{

    private ControladorSessoesEstudo controladorSessoesEstudo;

    @Override
    public void start(Stage stage) {
        // Instancia o catálogo e dispara a carga dos dados do JSON
        CatalogoDisciplinas catalogo = new CatalogoDisciplinas();
        catalogo.carregarJson();

        // Conecta os controladores disponíveis na Sprint 2
        ControladorDisciplina controladorDisciplina = new ControladorDisciplina(catalogo);
        ControladorConteudos controladorConteudos = new ControladorConteudos();
        controladorMateriais controladorMateriais = new controladorMateriais();
        ControladorCompromisso controladorCompromisso = new ControladorCompromisso();
        ControladorSugestoes controladorSugestoes = new ControladorSugestoes();
        this.controladorSessoesEstudo = new ControladorSessoesEstudo();

        // verificar ao iniciar e repete a verificação a cada 10 min
        this.controladorSessoesEstudo.iniciarVerificacaoPeriodicaSessoes();

        // recálculo das sugestões ao inicializar
        controladorSugestoes.gerarSugestoesEstudo();

        // Inicializa a interface principal com navegação entre os módulos
        InterfaceModuloInicial telaInicial = new InterfaceModuloInicial(
                controladorDisciplina,
                controladorConteudos,
                controladorMateriais,
                controladorCompromisso,
                controladorSessoesEstudo
        );
        telaInicial.exibir(stage);
    }


    // interromper a verificação das sessões pendentes
    @Override
    public void stop() {
        if (this.controladorSessoesEstudo != null) {
            this.controladorSessoesEstudo.pararVerificacaoPeriodicaSessoes();
    }

    }
}
