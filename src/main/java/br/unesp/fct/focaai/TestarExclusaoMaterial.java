package br.unesp.fct.focaai;

import br.unesp.fct.focaai.controller.ControladorDesempenho;
import br.unesp.fct.focaai.controller.ControladorSessoesEstudo;
import br.unesp.fct.focaai.controller.controladorMateriais;
import br.unesp.fct.focaai.model.*;
import br.unesp.fct.focaai.view.IndicadoresDesempenho;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

public class TestarExclusaoMaterial {

    public static void main(String[] args) {

            // 1. Cadastrar Disciplina, Conteúdo e 2 Materiais (matA = Prático, matB = Teórico)
            CatalogoDisciplinas catDisc = new CatalogoDisciplinas();
            catDisc.criarDisciplinas("Engenharia de Software 2");
            Disciplina disc = catDisc.buscarDisciplina("Engenharia de Software 2");

            CatalogoConteudos catCont = new CatalogoConteudos();
            catCont.registrarConteudo(disc.getIdDisciplina(), "Teste Exclusao Material");
            Conteudo cont = catCont.buscarConteudo(disc.getIdDisciplina(), "Teste Exclusao Material");

            catalogoMateriais catMat = new catalogoMateriais();
            Material matA = catMat.registrarMaterial(cont.getIdConteudo(), "Lista A", "Prático", 20, 0);
            Material matB = catMat.registrarMaterial(cont.getIdConteudo(), "Livro B", "Teórico", 0, 40);

            CatalogoSessoesEstudo catSessoes = new CatalogoSessoesEstudo();
            ControladorSessoesEstudo ctrlSessao = new ControladorSessoesEstudo();
            controladorMateriais ctrlMat = new controladorMateriais();
            ControladorDesempenho ctrlDesempenho = new ControladorDesempenho();

            // 2. Sessão 1 (APENAS matA): 30 min, 10 ex, Revisar -> deve ser excluída em cascata
            ArrayList<Material> soMatA = new ArrayList<>();
            soMatA.add(matA);
            SessaoEstudo s1 = catSessoes.registrarSessaoAgendada(
                    disc.getIdDisciplina(), cont.getIdConteudo(), soMatA,
                    LocalDate.now(), LocalTime.of(9, 0), LocalTime.of(9, 30)
            );
            s1.setEstado(EstadoSessaoEstudo.Pendente);
            catSessoes.salvarJson();

            ArrayList<RegistroEstudoMaterial> reg1 = new ArrayList<>();
            reg1.add(new RegistroEstudoMaterial(0, 0, matA.getIdMaterial(), 10, 0, NivelAssimilacao.Revisar, LocalDateTime.now()));
            ArrayList<NivelAssimilacao> niv1 = new ArrayList<>();
            niv1.add(NivelAssimilacao.Revisar);
            ctrlSessao.confirmarRealizacaoSessao(s1.getIdSessao(), 30, soMatA, reg1, niv1);

            // 3. Sessão 2 (matA + matB): 50 min, matA=5 ex (Revisar), matB=40 págs (Concluido)
            //    -> deve continuar existindo só com matB
            ArrayList<Material> ambos = new ArrayList<>();
            ambos.add(matA);
            ambos.add(matB);
            SessaoEstudo s2 = catSessoes.registrarSessaoAgendada(
                    disc.getIdDisciplina(), cont.getIdConteudo(), ambos,
                    LocalDate.now(), LocalTime.of(14, 0), LocalTime.of(14, 50)
            );
            s2.setEstado(EstadoSessaoEstudo.Pendente);
            catSessoes.salvarJson();

            ArrayList<RegistroEstudoMaterial> reg2 = new ArrayList<>();
            reg2.add(new RegistroEstudoMaterial(0, 0, matA.getIdMaterial(), 5, 0, NivelAssimilacao.Revisar, LocalDateTime.now()));
            reg2.add(new RegistroEstudoMaterial(0, 0, matB.getIdMaterial(), 0, 40, NivelAssimilacao.Concluido, LocalDateTime.now()));
            ArrayList<NivelAssimilacao> niv2 = new ArrayList<>();
            niv2.add(NivelAssimilacao.Revisar);
            niv2.add(NivelAssimilacao.Concluido);
            ctrlSessao.confirmarRealizacaoSessao(s2.getIdSessao(), 50, ambos, reg2, niv2);

            System.out.println("=== ANTES DE EXCLUIR matA ===");
            imprimirEstado(catMat, catSessoes, catCont, ctrlDesempenho, matA.getIdMaterial(), s1.getIdSessao(), s2.getIdSessao(), cont.getIdConteudo());

            // 4. Excluir matA
            ctrlMat.confirmarExclusaoMaterial(matA.getIdMaterial(), true);

            System.out.println("\n=== APOS EXCLUIR matA ===");
            imprimirEstado(catMat, catSessoes, catCont, ctrlDesempenho, matA.getIdMaterial(), s1.getIdSessao(), s2.getIdSessao(), cont.getIdConteudo());
        }

        private static void imprimirEstado(catalogoMateriais catMat, CatalogoSessoesEstudo catSessoes,
                CatalogoConteudos catCont, ControladorDesempenho ctrlDesempenho,
        int idMatA, int idS1, int idS2, int idCont) {
            SessaoEstudo s1 = catSessoes.buscarSessao(idS1);
            SessaoEstudo s2 = catSessoes.buscarSessao(idS2);
            Conteudo c = catCont.buscarConteudo(idCont);
            IndicadoresDesempenho ind = ctrlDesempenho.gerarIndicadoresDesempenho(PeriodoAnalise.HOJE, "Engenharia de Software 2");

            System.out.println("matA existe? " + (catMat.buscarMaterialPorId(idMatA) != null));
            System.out.println("Sessao 1 (so matA) existe? " + (s1 != null));
            System.out.println("Sessao 2 (matA+matB) existe? " + (s2 != null)
                    + (s2 != null ? " | qtd materiais: " + s2.getMateriais().size() : ""));
            System.out.println("Conteudo: " + c.getPercentualDeConclusao() + "% | Dominio: " + c.getStatusDominio());
            System.out.println("Desempenho hoje: " + ind.getTempoTotalMinutos() + " min | "
                    + ind.getTotalExercicios() + " ex | " + ind.getTotalPaginasLidas() + " pags");
        }







}
