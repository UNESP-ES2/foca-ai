package br.unesp.fct.focaai;

import br.unesp.fct.focaai.controller.ControladorSugestoes;
import br.unesp.fct.focaai.model.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class TestarSugestao {

    public static void main(String[] args) {


        // 1. Cadastrar Disciplina e 5 Conteúdos (todos nascem NaoCompreendido e 0%)
        CatalogoDisciplinas catDisc = new CatalogoDisciplinas();
        catDisc.criarDisciplinas("Estrutura de Dados");
        Disciplina disc = catDisc.buscarDisciplina("Estrutura de Dados");

        CatalogoConteudos catCont = new CatalogoConteudos();
        catCont.registrarConteudo(disc.getIdDisciplina(), "Grafos");       // 2 provas (5 dias e 25 dias -> deve usar 5 dias)
        catCont.registrarConteudo(disc.getIdDisciplina(), "Pilhas");       // prova em 20 dias
        catCont.registrarConteudo(disc.getIdDisciplina(), "Filas");        // prova em 40 dias (índice 38.00, tem prova)
        catCont.registrarConteudo(disc.getIdDisciplina(), "Listas");       // sem prova (índice 38.00)
        catCont.registrarConteudo(disc.getIdDisciplina(), "Arvores");      // só prova passada (ontem -> ignorada, índice 38.00)

        Conteudo cGrafos  = catCont.buscarConteudo(disc.getIdDisciplina(), "Grafos");
        Conteudo cPilhas  = catCont.buscarConteudo(disc.getIdDisciplina(), "Pilhas");
        Conteudo cFilas   = catCont.buscarConteudo(disc.getIdDisciplina(), "Filas");
        Conteudo cArvores = catCont.buscarConteudo(disc.getIdDisciplina(), "Arvores");

        // 2. Cadastrar Provas
        CatalogoCompromisso catComp = new CatalogoCompromisso();

        ArrayList<Conteudo> listaGrafos = new ArrayList<>();
        listaGrafos.add(cGrafos);
        catComp.cadastrarProva(disc.getIdDisciplina(), TipoCompromisso.Prova, "P2 Grafos (longe)",
                LocalDate.now().plusDays(25), LocalTime.of(10, 0), listaGrafos);
        catComp.cadastrarProva(disc.getIdDisciplina(), TipoCompromisso.Prova, "P1 Grafos (perto)",
                LocalDate.now().plusDays(5), LocalTime.of(10, 0), listaGrafos);

        ArrayList<Conteudo> listaPilhas = new ArrayList<>();
        listaPilhas.add(cPilhas);
        catComp.cadastrarProva(disc.getIdDisciplina(), TipoCompromisso.Prova, "P1 Pilhas",
                LocalDate.now().plusDays(20), LocalTime.of(10, 0), listaPilhas);

        ArrayList<Conteudo> listaFilas = new ArrayList<>();
        listaFilas.add(cFilas);
        catComp.cadastrarProva(disc.getIdDisciplina(), TipoCompromisso.Prova, "P1 Filas (40 dias)",
                LocalDate.now().plusDays(40), LocalTime.of(10, 0), listaFilas);

        ArrayList<Conteudo> listaArvores = new ArrayList<>();
        listaArvores.add(cArvores);
        catComp.cadastrarProva(disc.getIdDisciplina(), TipoCompromisso.Prova, "Prova Passada",
                LocalDate.now().minusDays(1), LocalTime.of(10, 0), listaArvores);

        // 3. Gerar sugestões ordenadas
        ControladorSugestoes controlador = new ControladorSugestoes();
        ArrayList<SugestaoEstudo> sugestoes = controlador.gerarSugestoesEstudo();

        System.out.println("=== SUGESTÕES DE ESTUDO ===");
        for (int i = 0; i < sugestoes.size(); i++) {
            SugestaoEstudo s = sugestoes.get(i);
            System.out.println((i + 1) + ". " + s.getConteudo().getTitulo()
                    + " | Índice: " + s.getIndicePrioridade()
                    + " | Tem prova? " + s.isTemProvaFutura()
                    + " | Data prova: " + s.getDataProvaMaisProxima());
        }


    }
}
