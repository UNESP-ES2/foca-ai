package br.unesp.fct.focaai;

import br.unesp.fct.focaai.controller.ControladorDesempenho;
import br.unesp.fct.focaai.controller.ControladorSessoesEstudo;
import br.unesp.fct.focaai.model.*;
import br.unesp.fct.focaai.view.IndicadoresDesempenho;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

public class TestarExclusaoSessao {

            public static void main(String[] args) {

                // 1. Cadastrar Disciplina, Conteúdo e 1 Material Prático (30 exercícios)
                CatalogoDisciplinas catDisc = new CatalogoDisciplinas();
                catDisc.criarDisciplinas("Engenharia de Software 2");
                Disciplina disc = catDisc.buscarDisciplina("Engenharia de Software 2");

                CatalogoConteudos catCont = new CatalogoConteudos();
                catCont.registrarConteudo(disc.getIdDisciplina(), "Teste Exclusao Sessao");
                Conteudo cont = catCont.buscarConteudo(disc.getIdDisciplina(), "Teste Exclusao Sessao");

                catalogoMateriais catMat = new catalogoMateriais();
                Material mat = catMat.registrarMaterial(cont.getIdConteudo(), "Lista Teste Exclusao", "Prático", 30, 0);

                ArrayList<Material> mats = new ArrayList<>();
                mats.add(mat);

                CatalogoSessoesEstudo catSessoes = new CatalogoSessoesEstudo();
                ControladorSessoesEstudo ctrlSessao = new ControladorSessoesEstudo();
                ControladorDesempenho ctrlDesempenho = new ControladorDesempenho();

                // 2. Criar e validar Sessão 1 (ontem): 40 min, 10 exercícios, nível Revisar
                SessaoEstudo s1 = catSessoes.registrarSessaoAgendada(
                        disc.getIdDisciplina(), cont.getIdConteudo(), mats,
                        LocalDate.now().minusDays(1), LocalTime.of(10, 0), LocalTime.of(10, 40)
                );
                s1.setEstado(EstadoSessaoEstudo.Pendente);
                catSessoes.salvarJson();

                ArrayList<RegistroEstudoMaterial> reg1 = new ArrayList<>();
                reg1.add(new RegistroEstudoMaterial(0, 0, mat.getIdMaterial(), 10, 0, NivelAssimilacao.Revisar, LocalDateTime.now()));
                ArrayList<NivelAssimilacao> niv1 = new ArrayList<>();
                niv1.add(NivelAssimilacao.Revisar);

                ctrlSessao.confirmarRealizacaoSessao(s1.getIdSessao(), 40, mats, reg1, niv1);

                // 3. Criar e validar Sessão 2 (hoje): 50 min, 15 exercícios, nível Concluido
                SessaoEstudo s2 = catSessoes.registrarSessaoAgendada(
                        disc.getIdDisciplina(), cont.getIdConteudo(), mats,
                        LocalDate.now(), LocalTime.of(14, 0), LocalTime.of(14, 50)
                );
                s2.setEstado(EstadoSessaoEstudo.Pendente);
                catSessoes.salvarJson();

                ArrayList<RegistroEstudoMaterial> reg2 = new ArrayList<>();
                reg2.add(new RegistroEstudoMaterial(0, 0, mat.getIdMaterial(), 15, 0, NivelAssimilacao.Concluido, LocalDateTime.now()));
                ArrayList<NivelAssimilacao> niv2 = new ArrayList<>();
                niv2.add(NivelAssimilacao.Concluido);

                ctrlSessao.confirmarRealizacaoSessao(s2.getIdSessao(), 50, mats, reg2, niv2);

                System.out.println("=== ANTES DE EXCLUIR (S1=Revisar, S2=Concluido) ===");
                imprimirEstado(catMat, catCont, ctrlDesempenho, mat.getIdMaterial(), cont.getIdConteudo());

                // 4. Excluir Sessão 2 (mais recente) -> deve voltar para Revisar (da S1) e 40 min / 10 ex
                ctrlSessao.confirmarExclusaoSessao(s2.getIdSessao(), true);
                System.out.println("\n=== APOS EXCLUIR SESSAO 2 (esperado: Revisar, 0.0%, 40 min, 10 ex) ===");
                imprimirEstado(catMat, catCont, ctrlDesempenho, mat.getIdMaterial(), cont.getIdConteudo());

                // 5. Excluir Sessão 1 (última restante) -> deve voltar para NaoCompreendido e 0 min / 0 ex
                ctrlSessao.confirmarExclusaoSessao(s1.getIdSessao(), true);
                System.out.println("\n=== APOS EXCLUIR SESSAO 1 (esperado: NaoCompreendido, 0.0%, 0 min, 0 ex) ===");
                imprimirEstado(catMat, catCont, ctrlDesempenho, mat.getIdMaterial(), cont.getIdConteudo());
            }

            private static void imprimirEstado(catalogoMateriais catMat, CatalogoConteudos catCont,
                                               ControladorDesempenho ctrlDesempenho, int idMat, int idCont) {
                Material m = catMat.buscarMaterialPorId(idMat);
                Conteudo c = catCont.buscarConteudo(idCont);
                IndicadoresDesempenho ind = ctrlDesempenho.gerarIndicadoresDesempenho(PeriodoAnalise.ESTE_MES, "Engenharia de Software 2");

                System.out.println("Material assimilacao: " + m.getNivelAssimilacao());
                System.out.println("Conteudo percentual:  " + c.getPercentualDeConclusao() + "% | Dominio: " + c.getStatusDominio());
                System.out.println("Desempenho mes:       possuiRegistros=" + ind.isPossuiRegistros()
                        + " | " + ind.getTempoTotalMinutos() + " min | " + ind.getTotalExercicios() + " ex");
            }
}




