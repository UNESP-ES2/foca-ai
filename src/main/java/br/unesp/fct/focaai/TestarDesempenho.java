package br.unesp.fct.focaai;

import br.unesp.fct.focaai.controller.ControladorDesempenho;
import br.unesp.fct.focaai.controller.ControladorSessoesEstudo;
import br.unesp.fct.focaai.model.*;
import br.unesp.fct.focaai.view.IndicadoresDesempenho;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

public class TestarDesempenho {

    public static void main(String[] args) {

        // 1. Cadastrar 2 Disciplinas (uma terá estudo hoje; a outra não terá estudo)
        CatalogoDisciplinas catDisc = new CatalogoDisciplinas();
        catDisc.criarDisciplinas("Engenharia de Software 2");
        catDisc.criarDisciplinas("Banco de Dados");

        Disciplina discES = catDisc.buscarDisciplina("Engenharia de Software 2");
        Disciplina discBD = catDisc.buscarDisciplina("Banco de Dados");

        // 2. Cadastrar Conteúdos e Materiais
        CatalogoConteudos catCont = new CatalogoConteudos();
        catCont.registrarConteudo(discES.getIdDisciplina(), "Desempenho e Relatorios");
        catCont.registrarConteudo(discBD.getIdDisciplina(), "Normalizacao");

        Conteudo contES = catCont.buscarConteudo(discES.getIdDisciplina(), "Desempenho e Relatorios");

        catalogoMateriais catMat = new catalogoMateriais();
        Material matPratico = catMat.registrarMaterial(
                contES.getIdConteudo(), "Lista Exercicios", "Prático", 30, 0
        );
        Material matTeorico = catMat.registrarMaterial(
                contES.getIdConteudo(), "Apostila Teoria", "Teórico", 0, 50
        );

        ArrayList<Material> matsSessao = new ArrayList<>();
        matsSessao.add(matPratico);
        matsSessao.add(matTeorico);

        // 3. Agendar sessão para HOJE, colocar Pendente e Validar (60 min, 10 ex, 25 págs)
        CatalogoSessoesEstudo catSessoes = new CatalogoSessoesEstudo();
        SessaoEstudo sessao = catSessoes.registrarSessaoAgendada(
                discES.getIdDisciplina(),
                contES.getIdConteudo(),
                matsSessao,
                LocalDate.now(),
                LocalTime.of(9, 0),
                LocalTime.of(10, 0)
        );
        sessao.setEstado(EstadoSessaoEstudo.Pendente);
        catSessoes.salvarJson();

        ArrayList<RegistroEstudoMaterial> regs = new ArrayList<>();
        regs.add(new RegistroEstudoMaterial(0, 0, matPratico.getIdMaterial(), 10, 0, NivelAssimilacao.Concluido, LocalDateTime.now()));
        regs.add(new RegistroEstudoMaterial(0, 0, matTeorico.getIdMaterial(), 0, 25, NivelAssimilacao.Revisar, LocalDateTime.now()));

        ArrayList<NivelAssimilacao> niveis = new ArrayList<>();
        niveis.add(NivelAssimilacao.Concluido);
        niveis.add(NivelAssimilacao.Revisar);

        ControladorSessoesEstudo ctrlSessao = new ControladorSessoesEstudo();
        ctrlSessao.confirmarRealizacaoSessao(sessao.getIdSessao(), 60, matsSessao, regs, niveis);

        // 4. Testar as 3 consultas de Desempenho
        ControladorDesempenho ctrlDesempenho = new ControladorDesempenho();

        System.out.println("=== 1) CONSOLIDADO - ESTE MES ===");
        imprimir(ctrlDesempenho.gerarIndicadoresDesempenho(PeriodoAnalise.ESTE_MES, "Todas"));

        System.out.println("\n=== 2) FILTRO ESPECIFICO - HOJE (Engenharia de Software 2) ===");
        imprimir(ctrlDesempenho.gerarIndicadoresDesempenho(PeriodoAnalise.HOJE, "Engenharia de Software 2"));

        System.out.println("\n=== 3) SEM REGISTROS - HOJE (Banco de Dados) ===");
        imprimir(ctrlDesempenho.gerarIndicadoresDesempenho(PeriodoAnalise.HOJE, "Banco de Dados"));
    }

    private static void imprimir(IndicadoresDesempenho ind) {
        System.out.println("Possui registros? " + ind.isPossuiRegistros());
        System.out.println("Tempo total (min): " + ind.getTempoTotalMinutos());
        System.out.println("Total exercicios:  " + ind.getTotalExercicios());
        System.out.println("Total paginas:     " + ind.getTotalPaginasLidas());
        System.out.println("Grafico tempo por disciplina: " + ind.getTempoPorDisciplina());
        System.out.println("Grafico dominio por disciplina: " + ind.getConteudosPorDominioEDisciplina());

    }

}
