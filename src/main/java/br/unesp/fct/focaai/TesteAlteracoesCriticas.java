package br.unesp.fct.focaai;

import br.unesp.fct.focaai.controller.ControladorConteudos;
import br.unesp.fct.focaai.controller.ControladorDisciplina;
import br.unesp.fct.focaai.controller.ControladorSessoesEstudo;
import br.unesp.fct.focaai.controller.controladorMateriais;
import br.unesp.fct.focaai.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

public class TesteAlteracoesCriticas {
    public static void main(String[] args) {

        ControladorDisciplina ctrlDisc = new ControladorDisciplina();
        ControladorConteudos ctrlCont = new ControladorConteudos();
        controladorMateriais ctrlMat = new controladorMateriais();
        ControladorSessoesEstudo ctrlSessao = new ControladorSessoesEstudo();

        CatalogoCompromisso catComp = new CatalogoCompromisso();
        CatalogoSessoesEstudo catSessoes = new CatalogoSessoesEstudo();
        catalogoMateriais catMat = new catalogoMateriais();

        // Preparação base
        ctrlDisc.criarDisciplina("Disciplina Testes Criticos");
        Disciplina disc = ctrlDisc.buscarDisciplina("Disciplina Testes Criticos");

        ctrlCont.cadastrarConteudo(disc.getIdDisciplina(), "Conteudo Sessao");
        Conteudo contSessao = ctrlCont.buscarConteudo(disc.getIdDisciplina(), "Conteudo Sessao");
        Material matPratico = catMat.registrarMaterial(contSessao.getIdConteudo(), "Lista 1", "Prático", 20, 0);

        ArrayList<Material> mats = new ArrayList<>();
        mats.add(matPratico);

        LocalDate hoje = LocalDate.now();

        // ============================================================
        // TESTE 1: CONFLITO DE HORÁRIO (SESSÃO + COMPROMISSO + EDIÇÃO)
        // ============================================================
        System.out.println("=== TESTE 1: VERIFICAR CONFLITO ===");
        SessaoEstudo s1 = catSessoes.registrarSessaoAgendada(
                disc.getIdDisciplina(), contSessao.getIdConteudo(), mats,
                hoje, LocalTime.of(10, 0), LocalTime.of(11, 0)
        );
        catComp.registrarCompromisso(disc.getIdDisciplina(), TipoCompromisso.Trabalho,
                "Entrega 14h30", hoje, LocalTime.of(14, 30));

        System.out.println("Sobrepoe sessao 10h-11h (esperado true):           "
                + catSessoes.verificarConflito(hoje, LocalTime.of(10, 30), LocalTime.of(11, 30)));
        System.out.println("Sobrepoe compromisso 14h30 (esperado true):        "
                + catSessoes.verificarConflito(hoje, LocalTime.of(14, 0), LocalTime.of(15, 0)));
        System.out.println("Horario livre 16h-17h (esperado false):            "
                + catSessoes.verificarConflito(hoje, LocalTime.of(16, 0), LocalTime.of(17, 0)));
        System.out.println("Editar propria sessao 10h-11h (esperado false):    "
                + catSessoes.verificarConflito(hoje, LocalTime.of(10, 0), LocalTime.of(11, 0), s1.getIdSessao()));

        // ============================================================
        // TESTE 2: EDIÇÃO DE MATERIAL (MÍNIMO REALIZADO + TROCA DE TIPO)
        // ============================================================
        System.out.println("\n=== TESTE 2: EDICAO DE MATERIAL ===");
        // Valida s1 com 10 exercícios realizados em matPratico
        SessaoEstudo s1Atual = catSessoes.buscarSessao(s1.getIdSessao());
        s1Atual.setEstado(EstadoSessaoEstudo.Pendente);
        catSessoes.salvarJson();
        ArrayList<RegistroEstudoMaterial> regs = new ArrayList<>();
        regs.add(new RegistroEstudoMaterial(0, 0, matPratico.getIdMaterial(), 10, 0, NivelAssimilacao.Revisar, LocalDateTime.now()));
        ArrayList<NivelAssimilacao> nivs = new ArrayList<>();
        nivs.add(NivelAssimilacao.Revisar);
        ctrlSessao.confirmarRealizacaoSessao(s1.getIdSessao(), 60, mats, regs, nivs);

        // 2a) Tenta reduzir total para 5 (< 10 já realizados) -> deve BLOQUEAR (continuar 20)
        ctrlMat.editarMaterial(matPratico.getIdMaterial(), contSessao.getIdConteudo(), "Lista 1", "Prático", 5, 0);
        System.out.println("Apos tentar reduzir para 5 (<10) (esperado 20):    "
                + catMat.buscarMaterialPorId(matPratico.getIdMaterial()).getQtdExercicios());

        // 2b) Reduz total para 15 (>= 10) mantendo mesmo título -> deve PERMITIR
        ctrlMat.editarMaterial(matPratico.getIdMaterial(), contSessao.getIdConteudo(), "Lista 1", "Prático", 15, 0);
        System.out.println("Apos reduzir para 15 (>=10) (esperado 15):         "
                + catMat.buscarMaterialPorId(matPratico.getIdMaterial()).getQtdExercicios());

        // 2c) Troca tipo para Teórico com 30 páginas -> deve zerar exercicios e gravar 30 páginas
        ctrlMat.editarMaterial(matPratico.getIdMaterial(), contSessao.getIdConteudo(), "Apostila 1", "Teórico", 0, 30);
        Material matEditado = catMat.buscarMaterialPorId(matPratico.getIdMaterial());
        System.out.println("Apos trocar para Teorico (esperado Teorico/0/30):  "
                + matEditado.getTipo() + " / ex=" + matEditado.getQtdExercicios() + " / pags=" + matEditado.getQtdPaginas());

        // ============================================================
        // TESTE 3: EXCLUSÃO DE CONTEÚDO (BLOQUEIOS + LIMPEZA DE VÍNCULOS)
        // ============================================================
        System.out.println("\n=== TESTE 3: EXCLUSAO DE CONTEUDO ===");

        // 3a) Conteúdo vinculado a sessão -> deve BLOQUEAR
        ctrlCont.confirmarExclusaoConteudo(contSessao.getIdConteudo(), true);
        System.out.println("Conteudo com sessao ainda existe? (esperado true): "
                + (ctrlCont.buscarConteudo(contSessao.getIdConteudo()) != null));

        // 3b) Conteúdo único de uma Prova -> deve BLOQUEAR
        ctrlCont.cadastrarConteudo(disc.getIdDisciplina(), "Conteudo Unico Prova");
        Conteudo contUnico = ctrlCont.buscarConteudo(disc.getIdDisciplina(), "Conteudo Unico Prova");
        ArrayList<Conteudo> listaUnica = new ArrayList<>();
        listaUnica.add(contUnico);
        catComp.cadastrarProva(disc.getIdDisciplina(), TipoCompromisso.Prova, "Prova Unica",
                hoje.plusDays(5), LocalTime.of(10, 0), listaUnica);

        ctrlCont.confirmarExclusaoConteudo(contUnico.getIdConteudo(), true);
        System.out.println("Conteudo unico de Prova existe? (esperado true):   "
                + (ctrlCont.buscarConteudo(contUnico.getIdConteudo()) != null));

        // 3c) Conteúdo sem sessão e em Prova com 2 conteúdos -> deve EXCLUIR, apagar material e desvincular da Prova
        ctrlCont.cadastrarConteudo(disc.getIdDisciplina(), "Conteudo Livre 1");
        ctrlCont.cadastrarConteudo(disc.getIdDisciplina(), "Conteudo Livre 2");
        Conteudo contLivre1 = ctrlCont.buscarConteudo(disc.getIdDisciplina(), "Conteudo Livre 1");
        Conteudo contLivre2 = ctrlCont.buscarConteudo(disc.getIdDisciplina(), "Conteudo Livre 2");
        Material matLivre = catMat.registrarMaterial(contLivre1.getIdConteudo(), "Material Livre", "Prático", 10, 0);

        ArrayList<Conteudo> listaDupla = new ArrayList<>();
        listaDupla.add(contLivre1);
        listaDupla.add(contLivre2);
        catComp.cadastrarProva(disc.getIdDisciplina(), TipoCompromisso.Prova, "Prova Dupla",
                hoje.plusDays(10), LocalTime.of(10, 0), listaDupla);

        ctrlCont.confirmarExclusaoConteudo(contLivre1.getIdConteudo(), true);

        int qtdConteudosProvaDupla = -1;
        for (Compromisso comp : catComp.recuperarCompromissos()) {
            if ("Prova Dupla".equals(comp.getTitulo())) {
                qtdConteudosProvaDupla = comp.getConteudos().size();
            }
        }

        System.out.println("Conteudo Livre 1 existe? (esperado false):         "
                + (ctrlCont.buscarConteudo(contLivre1.getIdConteudo()) != null));
        System.out.println("Material do Conteudo Livre 1 existe? (esp. false): "
                + (catMat.buscarMaterialPorId(matLivre.getIdMaterial()) != null));
        System.out.println("Conteudos restantes na Prova Dupla (esperado 1):   "
                + qtdConteudosProvaDupla);
    }
}
