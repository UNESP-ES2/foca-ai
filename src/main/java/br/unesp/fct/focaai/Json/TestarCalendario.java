package br.unesp.fct.focaai.Json;

import br.unesp.fct.focaai.controller.ControladorCalendario;
import br.unesp.fct.focaai.model.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class TestarCalendario {

    public static void main(String[] args) {

        CatalogoDisciplinas catDisc = new CatalogoDisciplinas();
        catDisc.criarDisciplinas("Engenharia de Software 2");
        Disciplina disc = catDisc.buscarDisciplina("Engenharia de Software 2");

        CatalogoCompromisso catComp = new CatalogoCompromisso();
        CatalogoSessoesEstudo catSessoes = new CatalogoSessoesEstudo();

        LocalDate hoje = LocalDate.now();

        // 1. Compromissos:
        // - Hoje (0 dias): semana atual + EM ALERTA
        catComp.registrarCompromisso(disc.getIdDisciplina(), TipoCompromisso.Trabalho,
                "Entrega Hoje", hoje, LocalTime.of(18, 0));

        // - Daqui a 7 dias exatos: próxima semana + EM ALERTA (limite inclusive — RF4.11)
        catComp.registrarCompromisso(disc.getIdDisciplina(), TipoCompromisso.Apresentacao,
                "Apresentacao 7 dias", hoje.plusDays(7), LocalTime.of(10, 0));

        // - Daqui a 8 dias: próxima semana + FORA DO ALERTA (8 > 7)
        catComp.registrarCompromisso(disc.getIdDisciplina(), TipoCompromisso.Outro,
                "Evento 8 dias", hoje.plusDays(8), LocalTime.of(14, 0));

        // 2. Sessões em diferentes estados (Agendada, Validada, Pendente — RF5.11)
        SessaoEstudo s1 = catSessoes.registrarSessaoAgendada(
                disc.getIdDisciplina(), 1, new ArrayList<>(), hoje, LocalTime.of(9, 0), LocalTime.of(10, 0));

        SessaoEstudo s2 = catSessoes.registrarSessaoAgendada(
                disc.getIdDisciplina(), 1, new ArrayList<>(), hoje, LocalTime.of(11, 0), LocalTime.of(12, 0));
        s2.setEstado(EstadoSessaoEstudo.Validada);
        catSessoes.salvarJson();

        SessaoEstudo s3 = catSessoes.registrarSessaoAgendada(
                disc.getIdDisciplina(), 1, new ArrayList<>(), hoje.plusDays(7), LocalTime.of(15, 0), LocalTime.of(16, 0));
        s3.setEstado(EstadoSessaoEstudo.Pendente);
        catSessoes.salvarJson();

        // 3. Consultar calendário em 3 semanas diferentes
        ControladorCalendario ctrlCal = new ControladorCalendario();

        System.out.println("=== 1) SEMANA ATUAL ===");
        imprimir(ctrlCal.consultarProgramacaoCalendario(hoje));

        System.out.println("\n=== 2) PROXIMA SEMANA (+1 semana) ===");
        imprimir(ctrlCal.consultarProgramacaoCalendario(hoje.plusWeeks(1)));

        System.out.println("\n=== 3) SEMANA VAZIA (+5 semanas) ===");
        imprimir(ctrlCal.consultarProgramacaoCalendario(hoje.plusWeeks(5)));
    }

    private static void imprimir(ProgramacaoCalendario prog) {
        System.out.println("Referencia: " + prog.getPeriodoReferencia());
        System.out.println("Compromissos na semana: " + prog.getCompromissos().size());
        for (Compromisso c : prog.getCompromissos()) {
            System.out.println("  - " + c.getTitulo() + " (" + c.getData() + ")");
        }
        System.out.println("Compromissos EM ALERTA (0..7 dias): " + prog.getCompromissosEmAlerta().size());
        for (Compromisso c : prog.getCompromissosEmAlerta()) {
            System.out.println("  * ALERTA: " + c.getTitulo() + " (" + c.getData() + ")");
        }
        System.out.println("Sessoes na semana: " + prog.getSessoes().size());
        for (SessaoEstudo s : prog.getSessoes()) {
            System.out.println("  - Sessao #" + s.getIdSessao() + " (" + s.getData() + ") | Estado: " + s.getEstado());
        }
    }

}
