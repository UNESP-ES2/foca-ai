package br.unesp.fct.focaai.controller;

import java.time.LocalDate;
import java.util.ArrayList;

import br.unesp.fct.focaai.model.CatalogoCompromisso;
import br.unesp.fct.focaai.model.CatalogoSessoesEstudo;
import br.unesp.fct.focaai.model.Compromisso;
import br.unesp.fct.focaai.model.ProgramacaoCalendario;
import br.unesp.fct.focaai.model.SessaoEstudo;

public class ControladorCalendario {

	private CatalogoCompromisso catalogoCompromisso;
    private CatalogoSessoesEstudo catalogoSessoesEstudo;
    private ProgramacaoCalendario[] programacaoCalendario;

	public ProgramacaoCalendario consultarProgramacaoCalendario(LocalDate periodo) {
        LocalDate dataRef = (periodo != null) ? periodo : LocalDate.now();

        int diasDesdeDomingo = dataRef.getDayOfWeek().getValue() % 7;
        LocalDate inicioSemana = dataRef.minusDays(diasDesdeDomingo);
        LocalDate fimSemana = inicioSemana.plusDays(6);

        catalogoCompromisso = new CatalogoCompromisso();
        ArrayList<Compromisso> todosCompromissos = catalogoCompromisso.recuperarCompromissos();
        ArrayList<Compromisso> compromissosSemana = new ArrayList<>();

        for (Compromisso c : todosCompromissos) {
            if (c != null && c.getData() != null) {
                LocalDate dataComp = LocalDate.parse(c.getData());
                if (!dataComp.isBefore(inicioSemana) && !dataComp.isAfter(fimSemana)) {
                    compromissosSemana.add(c);
                }
            }
        }

		catalogoSessoesEstudo = new CatalogoSessoesEstudo();
        ArrayList<SessaoEstudo> todasSessoes = catalogoSessoesEstudo.recuperarSessoes();
        ArrayList<SessaoEstudo> sessoesSemana = new ArrayList<>();

        for (SessaoEstudo s : todasSessoes) {
            if (s != null && s.getData() != null) {
                LocalDate dataSessao = LocalDate.parse(s.getData());
                if (!dataSessao.isBefore(inicioSemana) && !dataSessao.isAfter(fimSemana)) {
                    sessoesSemana.add(s);
                }
            }
        }
		ArrayList<Compromisso> compromissosEmAlerta = identificarCompromissosParaAlerta(compromissosSemana);

        return new ProgramacaoCalendario(dataRef, compromissosSemana, sessoesSemana, compromissosEmAlerta);
    }

	 public ArrayList<Compromisso> identificarCompromissosParaAlerta(ArrayList<Compromisso> compromissos) {
        ArrayList<Compromisso> emAlerta = new ArrayList<>();
        if (compromissos == null) {
            return emAlerta;
        }

        LocalDate hoje = LocalDate.now();
        LocalDate limite = hoje.plusDays(7);

        for (Compromisso c : compromissos) {
            if (c != null && c.getData() != null) {
                LocalDate dataComp = LocalDate.parse(c.getData());
                if (!dataComp.isBefore(hoje) && !dataComp.isAfter(limite)) {
                    emAlerta.add(c);
                }
            }
        }

        return emAlerta;
    }

}
