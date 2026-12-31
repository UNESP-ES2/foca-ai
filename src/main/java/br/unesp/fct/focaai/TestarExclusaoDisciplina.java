package br.unesp.fct.focaai;
import br.unesp.fct.focaai.controller.ControladorDesempenho;
import br.unesp.fct.focaai.controller.ControladorDisciplina;
import br.unesp.fct.focaai.controller.ControladorSessoesEstudo;
import br.unesp.fct.focaai.model.*;
import br.unesp.fct.focaai.view.IndicadoresDesempenho;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
public class TestarExclusaoDisciplina {
    public static void main(String[] args) {

        ControladorDisciplina ctrlDisc = new ControladorDisciplina();
        CatalogoConteudos catCont = new CatalogoConteudos();
        catalogoMateriais catMat = new catalogoMateriais();
        CatalogoCompromisso catComp = new CatalogoCompromisso();
        CatalogoSessoesEstudo catSessoes = new CatalogoSessoesEstudo();
        CatalogoRegistrosEstudo catRegs = new CatalogoRegistrosEstudo();
        ControladorSessoesEstudo ctrlSessao = new ControladorSessoesEstudo();
        ControladorDesempenho ctrlDesempenho = new ControladorDesempenho();

        // 1. Criar 2 disciplinas: uma vazia e outra com conteúdo, material, prova e sessão validada
        ctrlDisc.criarDisciplina("Disciplina Sem Vinculos");
        ctrlDisc.criarDisciplina("Disciplina Com Vinculos");

        Disciplina discSem = ctrlDisc.buscarDisciplina("Disciplina Sem Vinculos");
        Disciplina discCom = ctrlDisc.buscarDisciplina("Disciplina Com Vinculos");

        // Conteúdo + Material
        catCont.registrarConteudo(discCom.getIdDisciplina(), "Conteudo Cascata");
        Conteudo cont = catCont.buscarConteudo(discCom.getIdDisciplina(), "Conteudo Cascata");
        Material mat = catMat.registrarMaterial(cont.getIdConteudo(), "Material Cascata", "Prático", 20, 0);

        // Prova vinculada
        ArrayList<Conteudo> contsProva = new ArrayList<>();
        contsProva.add(cont);
        catComp.cadastrarProva(discCom.getIdDisciplina(), TipoCompromisso.Prova, "Prova Cascata",
                LocalDate.now().plusDays(10), LocalTime.of(10, 0), contsProva);

        // Sessão validada hoje (45 min, 10 exercícios)
        ArrayList<Material> matsSessao = new ArrayList<>();
        matsSessao.add(mat);
        SessaoEstudo sessao = catSessoes.registrarSessaoAgendada(
                discCom.getIdDisciplina(), cont.getIdConteudo(), matsSessao,
                LocalDate.now(), LocalTime.of(14, 0), LocalTime.of(14, 45)
        );
        sessao.setEstado(EstadoSessaoEstudo.Pendente);
        catSessoes.salvarJson();

        ArrayList<RegistroEstudoMaterial> regs = new ArrayList<>();
        regs.add(new RegistroEstudoMaterial(0, 0, mat.getIdMaterial(), 10, 0, NivelAssimilacao.Concluido, LocalDateTime.now()));
        ArrayList<NivelAssimilacao> nivs = new ArrayList<>();
        nivs.add(NivelAssimilacao.Concluido);
        ctrlSessao.confirmarRealizacaoSessao(sessao.getIdSessao(), 45, matsSessao, regs, nivs);

        // 2. Testar verificação de vínculos (RF1.7.1)
        System.out.println("=== VERIFICACAO DE VINCULOS ===");
        System.out.println("Sem vinculos (esperado false): " + ctrlDisc.excluirDisciplina(discSem));
        System.out.println("Com vinculos (esperado true):  " + ctrlDisc.excluirDisciplina(discCom));

        // 3. Excluir disciplina SEM vínculos (RF1.7.3)
        ctrlDisc.confirmarExclusao(discSem, true);
        System.out.println("\n=== APOS EXCLUIR DISCIPLINA SEM VINCULOS ===");
        System.out.println("discSem existe? " + (ctrlDisc.buscarDisciplina("Disciplina Sem Vinculos") != null));
        System.out.println("discCom continua existindo? " + (ctrlDisc.buscarDisciplina("Disciplina Com Vinculos") != null));

        // 4. Excluir disciplina COM vínculos -> cascata (RF1.7.5)
        System.out.println("\n=== ANTES DE EXCLUIR DISCIPLINA COM VINCULOS ===");
        imprimirEstado(ctrlDisc, catCont, catMat, catComp, catSessoes, catRegs, ctrlDesempenho, discCom.getIdDisciplina(), cont.getIdConteudo(), mat.getIdMaterial(), sessao.getIdSessao());

        ctrlDisc.confirmarExclusao(discCom, true);

        System.out.println("\n=== APOS EXCLUIR DISCIPLINA COM VINCULOS (CASCATA) ===");
        imprimirEstado(ctrlDisc, catCont, catMat, catComp, catSessoes, catRegs, ctrlDesempenho, discCom.getIdDisciplina(), cont.getIdConteudo(), mat.getIdMaterial(), sessao.getIdSessao());
    }

    private static void imprimirEstado(ControladorDisciplina ctrlDisc, CatalogoConteudos catCont,
                                       catalogoMateriais catMat, CatalogoCompromisso catComp,
                                       CatalogoSessoesEstudo catSessoes, CatalogoRegistrosEstudo catRegs,
                                       ControladorDesempenho ctrlDesempenho,
                                       int idDisc, int idCont, int idMat, int idSessao) {
        int qtdCompDisc = 0;
        for (Compromisso c : catComp.recuperarCompromissos()) {
            if (c.getDisciplina() == idDisc) qtdCompDisc++;
        }

        IndicadoresDesempenho ind = ctrlDesempenho.gerarIndicadoresDesempenho(PeriodoAnalise.HOJE, "Todas");

        System.out.println("Disciplina existe? " + (ctrlDisc.buscarDisciplina(idDisc) != null));
        System.out.println("Conteudos da disciplina: " + catCont.listarConteudosDisciplina(idDisc).size());
        System.out.println("Material existe? " + (catMat.buscarMaterialPorId(idMat) != null));
        System.out.println("Compromissos da disciplina: " + qtdCompDisc);
        System.out.println("Sessao existe? " + (catSessoes.buscarSessao(idSessao) != null));
        System.out.println("Registros de sessao no JSON: " + catRegs.recuperarRegistrosSessoes().size());
        System.out.println("Desempenho hoje: possuiRegistros=" + ind.isPossuiRegistros()
                + " | " + ind.getTempoTotalMinutos() + " min | " + ind.getTotalExercicios() + " ex");
    }
}
