package br.unesp.fct.focaai.controller;

import java.util.ArrayList;

import br.unesp.fct.focaai.model.CatalogoDisciplinas;
import br.unesp.fct.focaai.model.Disciplina;

public class ControladorDisciplina {

    private CatalogoDisciplinas catalogoDisciplinas;

	// construtor que inicializa o catalogoDisciplinas
	public ControladorDisciplina() {
		this.catalogoDisciplinas = new CatalogoDisciplinas();
	}

	public ControladorDisciplina(CatalogoDisciplinas catalogo) {
		this.catalogoDisciplinas = catalogo;
	}

    public void editarNomeDisciplina(Disciplina disciplina, String novoNome) {

        if (disciplina == null || novoNome == null) {
            return;
        }

        boolean existe = catalogoDisciplinas.verificarNomeJaExiste(novoNome, disciplina.getIdDisciplina());

        if (existe == false) {
            for (Disciplina d: catalogoDisciplinas.listarDisciplinas()){
                if (d.getIdDisciplina() == disciplina.getIdDisciplina()) {
                    d.setNome(novoNome.trim());
                    break;
                }
            }
            catalogoDisciplinas.salvarJson();
        }
    }

    public boolean validarDisciplina(String Disciplina){
        CatalogoDisciplinas catalogoDisciplinas = new CatalogoDisciplinas();

        return catalogoDisciplinas.validarDisciplina(Disciplina);
    }

    public void criarDisciplina(String nomeDisciplina) {
        catalogoDisciplinas.criarDisciplinas(nomeDisciplina);
    }

    public Disciplina buscarDisciplina(String nomeDisciplina) {
        Disciplina busca = catalogoDisciplinas.buscarDisciplina(nomeDisciplina);

        return busca;
    }

    public Disciplina buscarDisciplina(int idDisciplina){
        Disciplina busca = catalogoDisciplinas.buscarDisciplina(idDisciplina);

        return busca;
    }

    public ArrayList<Disciplina> buscarDisciplinaTrecho(String nomeDisciplina){
        return catalogoDisciplinas.buscarDisciplinaTrecho (nomeDisciplina);
    }

    public ArrayList<Disciplina> listarDisciplinas() {
        return catalogoDisciplinas.getDisciplinas();
    }

    public void confirmarExclusao(Disciplina disciplina, boolean proceder) {
        if (proceder == true && disciplina != null) {
            catalogoDisciplinas.excluirDisciplina(disciplina);
        }
    }

    public boolean excluirDisciplina(Disciplina disciplinaParaExclusao) {
        return catalogoDisciplinas.verificarRegistrosSessoes(disciplinaParaExclusao);
    }

    public boolean verificarNomeJaExiste(String nome){
        return catalogoDisciplinas.verificarNomeJaExiste(nome);
    }
}
